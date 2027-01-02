package com.reminders.app.data

import androidx.room.withTransaction
import com.reminders.app.notify.NotificationHelper
import com.reminders.app.schedule.Occurrences
import com.reminders.app.schedule.ReminderScheduler
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.ZoneId

class ReminderRepository(
    private val db: AppDatabase,
    private val scheduler: ReminderScheduler,
    private val notifications: NotificationHelper,
) {
    private val lists = db.listDao()
    private val reminders = db.reminderDao()
    private val writeLock = Mutex()

    /** Writes run one at a time, and finish even if the screen that started them has closed. */
    private suspend fun <T> write(block: suspend () -> T): T =
        withContext(NonCancellable) { writeLock.withLock { block() } }

    fun observeLists(): Flow<List<ReminderList>> = lists.observeAll()

    fun observeCounts(): Flow<List<ListCount>> = reminders.observeCounts()

    fun observeList(id: Long): Flow<ReminderList?> = lists.observeById(id)

    fun observeReminders(listId: Long): Flow<List<Reminder>> = reminders.observeForList(listId)

    fun observeAllReminders(): Flow<List<Reminder>> = reminders.observeAll()

    /** % and _ are ordinary characters in a search, not SQL wildcards. */
    fun search(query: String): Flow<List<Reminder>> =
        reminders.search(query.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_"))

    suspend fun getReminder(id: Long): Reminder? = reminders.getById(id)

    suspend fun getList(id: Long): ReminderList? = lists.getById(id)

    suspend fun ensureDefaultList(defaultName: String) = write {
        if (lists.count() == 0) {
            lists.insert(ReminderList(name = defaultName, color = ListColor.GREEN, position = 0))
        }
    }

    suspend fun addList(name: String, color: ListColor, icon: String? = null): Long = write {
        lists.insert(
            ReminderList(name = name.trim(), color = color, position = lists.maxPosition() + 1, icon = icon),
        )
    }

    suspend fun updateList(list: ReminderList) = write {
        val stored = lists.getById(list.id) ?: return@write
        lists.update(list.copy(position = stored.position))
    }

    suspend fun moveList(id: Long, targetId: Long) = write {
        db.withTransaction {
            val current = lists.getAll()
            val reordered = current.moving(id, targetId)
            if (reordered === current) return@withTransaction
            reordered.forEachIndexed { position, list ->
                if (list.position != position) lists.setPosition(list.id, position)
            }
        }
    }

    suspend fun deleteList(list: ReminderList) = write {
        val ids = reminders.idsInList(list.id)
        lists.delete(list)
        ids.forEach(::forget)
        scheduler.syncAll()
    }

    suspend fun saveReminder(draft: ReminderDraft, existingId: Long?): Long = write {
        val old = existingId?.let { reminders.getById(it) ?: return@write -1L }
        // The chosen list may have been deleted while the editor was open.
        val listId = lists.getById(draft.listId)?.id
            ?: lists.getAll().firstOrNull()?.id
            ?: return@write -1L
        val merged = Occurrences.applyDraft(old, draft.copy(listId = listId), System.currentTimeMillis())
        val position = if (old != null && old.listId == listId) old.position else reminders.maxPosition(listId) + 1
        val reminder = merged.copy(position = position)
        val id = if (old == null) {
            reminders.insert(reminder)
        } else {
            reminders.update(reminder)
            if (old.dueAt != reminder.dueAt || old.hasTime != reminder.hasTime) notifications.cancel(old.id)
            old.id
        }
        scheduler.syncAll()
        id
    }

    suspend fun deleteReminder(reminder: Reminder) = deleteReminders(listOf(reminder.id))

    suspend fun deleteReminders(ids: List<Long>) = write {
        // Older SQLite versions cap the number of bound ids in one statement.
        ids.chunked(500).forEach { reminders.deleteByIds(it) }
        ids.forEach(::forget)
        scheduler.syncAll()
    }

    suspend fun setCompleted(items: List<Reminder>, completed: Boolean) = write {
        // Re-read each row: the caller's copy can be older than what is stored.
        val current = items.mapNotNull { seen ->
            reminders.getById(seen.id)?.takeIf {
                it.isCompleted != completed && (!completed || it.dueAt == seen.dueAt)
            }
        }
        applyCompletion(current, completed)
    }

    /** The "Completed" button on a notification. [dueAt] is the date the notification was for. */
    suspend fun completeFromNotification(id: Long, dueAt: Long?) = write {
        val reminder = reminders.getById(id)
        if (reminder != null && !reminder.isCompleted && (dueAt == null || reminder.dueAt == dueAt)) {
            applyCompletion(listOf(reminder), true)
        }
        notifications.cancel(id)
    }

    /** An alarm went off. */
    suspend fun fire(id: Long) = write {
        val reminder = reminders.getById(id)
        val now = System.currentTimeMillis()
        if (reminder != null && Occurrences.shouldNotify(reminder, now)) {
            reminders.markNotified(id, maxOf(now, reminder.dueAt ?: now))
            notifications.show(reminder, lists.getById(reminder.listId))
        }
        scheduler.syncAll()
    }

    private suspend fun applyCompletion(items: List<Reminder>, completed: Boolean) {
        if (items.isEmpty()) return
        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        items.forEach { reminder ->
            val updated = Occurrences.withCompletion(reminder, completed, now, zone)
            reminders.update(updated)
            // A repeating reminder moves to its next date. Keep a record of the one just done, as iOS does.
            if (completed && !updated.isCompleted) {
                reminders.insert(
                    reminder.copy(
                        id = 0,
                        repeat = null,
                        repeatEndAt = null,
                        repeatEndCount = null,
                        anchorAt = null,
                        isCompleted = true,
                        completedAt = now,
                    ),
                )
            }
            if (completed) notifications.cancel(reminder.id)
        }
        scheduler.syncAll()
    }

    private fun forget(id: Long) {
        scheduler.cancel(id)
        notifications.cancel(id)
    }
}

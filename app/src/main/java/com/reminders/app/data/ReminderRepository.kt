package com.reminders.app.data

import com.reminders.app.schedule.Occurrences
import com.reminders.app.schedule.ReminderScheduler
import kotlinx.coroutines.flow.Flow
import java.time.ZoneId

class ReminderRepository(
    private val db: AppDatabase,
    private val scheduler: ReminderScheduler,
) {
    private val lists = db.listDao()
    private val reminders = db.reminderDao()

    fun observeLists(): Flow<List<ReminderList>> = lists.observeAll()

    fun observeCounts(): Flow<List<ListCount>> = reminders.observeCounts()

    fun observeList(id: Long): Flow<ReminderList?> = lists.observeById(id)

    fun observeReminders(listId: Long): Flow<List<Reminder>> = reminders.observeForList(listId)

    fun observeAllReminders(): Flow<List<Reminder>> = reminders.observeAll()

    fun search(query: String): Flow<List<Reminder>> = reminders.search(query)

    suspend fun getReminder(id: Long): Reminder? = reminders.getById(id)

    suspend fun getList(id: Long): ReminderList? = lists.getById(id)

    suspend fun ensureDefaultList(defaultName: String) {
        if (lists.count() == 0) {
            lists.insert(ReminderList(name = defaultName, color = ListColor.GREEN, position = 0))
        }
    }

    suspend fun addList(name: String, color: ListColor): Long {
        val id = lists.insert(
            ReminderList(name = name.trim(), color = color, position = lists.maxPosition() + 1),
        )
        return id
    }

    suspend fun updateList(list: ReminderList) {
        lists.update(list)
    }

    suspend fun deleteList(list: ReminderList) {
        lists.delete(list)
        scheduler.syncAll()
    }

    suspend fun saveReminder(draft: ReminderDraft, existingId: Long?): Long {
        val now = System.currentTimeMillis()
        val title = draft.title.trim()
        val notes = draft.notes.trim()
        val id: Long = if (existingId == null) {
            val reminder = Reminder(
                listId = draft.listId,
                title = title,
                notes = notes,
                dueAt = draft.dueAt(),
                hasTime = draft.hasTime,
                zoneId = draft.zoneId,
                repeat = draft.repeat,
                position = reminders.maxPosition(draft.listId) + 1,
            )
            reminders.insert(Occurrences.suppressIfPast(reminder, now))
        } else {
            val old = reminders.getById(existingId) ?: return -1
            val updated = old.copy(
                listId = draft.listId,
                title = title,
                notes = notes,
                dueAt = draft.dueAt(),
                hasTime = draft.hasTime,
                zoneId = draft.zoneId,
                repeat = draft.repeat,
                isCompleted = false,
                completedAt = null,
            )
            reminders.update(Occurrences.suppressIfPast(updated, now))
            existingId
        }
        scheduler.syncAll()
        return id
    }

    suspend fun deleteReminder(reminder: Reminder) {
        reminders.delete(reminder)
        scheduler.syncAll()
    }

    suspend fun deleteReminders(ids: List<Long>) {
        if (ids.isEmpty()) return
        reminders.deleteByIds(ids)
        scheduler.syncAll()
    }

    suspend fun setCompleted(items: List<Reminder>, completed: Boolean) {
        if (items.isEmpty()) return
        val now = System.currentTimeMillis()
        val zone = ZoneId.systemDefault()
        reminders.updateAll(items.map { Occurrences.withCompletion(it, completed, now, zone) })
        scheduler.syncAll()
    }
}

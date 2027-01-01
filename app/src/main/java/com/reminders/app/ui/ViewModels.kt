package com.reminders.app.ui

import android.content.Context
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.reminders.app.data.ListColor
import com.reminders.app.data.Reminder
import com.reminders.app.data.ReminderDraft
import com.reminders.app.data.ReminderList
import com.reminders.app.data.ReminderRepository
import com.reminders.app.data.SortMode
import com.reminders.app.ui.setup.Reliability
import com.reminders.app.ui.setup.ReliabilityState
import com.reminders.app.ui.smart.SmartKind
import com.reminders.app.ui.smart.SmartLists
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.ZoneId

fun sortReminders(items: List<Reminder>, mode: String): List<Reminder> = when (mode) {
    SortMode.DUE_DATE -> items.sortedWith(compareBy<Reminder> { it.dueAt ?: Long.MAX_VALUE }.thenBy { it.position })
    SortMode.CREATED -> items.sortedByDescending { it.createdAt }
    SortMode.TITLE -> items.sortedBy { it.title.lowercase() }
    else -> items
}

class AppViewModel(
    private val repository: ReminderRepository,
    private val appContext: Context,
) : ViewModel() {
    /** Null until first loaded, so "no lists" isn't flashed at startup. */
    val lists: StateFlow<List<ReminderList>?> = repository.observeLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val allReminders: StateFlow<List<Reminder>> = repository.observeAllReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val counts: StateFlow<Map<Long, Int>> = repository.observeCounts()
        .map { counts -> counts.associate { it.listId to it.count } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val manufacturerHint: String? = Reliability.oemHint(Build.MANUFACTURER)

    var reliability by mutableStateOf(Reliability.check(appContext))
        private set

    fun refreshReliability() {
        reliability = Reliability.check(appContext)
    }

    suspend fun addList(name: String, color: ListColor, icon: String?): Long = repository.addList(name, color, icon)
    suspend fun moveList(id: Long, targetId: Long) = repository.moveList(id, targetId)

    suspend fun updateList(list: ReminderList) = repository.updateList(list)

    suspend fun deleteList(list: ReminderList) = repository.deleteList(list)

    suspend fun saveReminder(draft: ReminderDraft, existingId: Long?): Long = repository.saveReminder(draft, existingId)

    suspend fun deleteReminder(reminder: Reminder) = repository.deleteReminder(reminder)

    suspend fun deleteReminders(ids: List<Long>) = repository.deleteReminders(ids)

    suspend fun setCompleted(items: List<Reminder>, completed: Boolean) = repository.setCompleted(items, completed)

    suspend fun getReminder(id: Long): Reminder? = repository.getReminder(id)
}

class ListDetailViewModel(
    private val repository: ReminderRepository,
    listId: Long,
) : ViewModel() {
    private val listFlow = repository.observeList(listId)

    val list: StateFlow<ReminderList?> = listFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    /** True once the database says there is no such list (it was deleted). */
    val missing: StateFlow<Boolean> = listFlow.map { it == null }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** Null until first loaded. */
    val reminders: StateFlow<List<Reminder>?> = combine(
        repository.observeReminders(listId),
        listFlow,
    ) { items, list -> sortReminders(items, list?.sortMode ?: SortMode.MANUAL) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    suspend fun updateList(list: ReminderList) = repository.updateList(list)

    suspend fun deleteList(list: ReminderList) = repository.deleteList(list)

    suspend fun deleteReminder(reminder: Reminder) = repository.deleteReminder(reminder)

    suspend fun deleteReminders(ids: List<Long>) = repository.deleteReminders(ids)

    suspend fun setCompleted(items: List<Reminder>, completed: Boolean) = repository.setCompleted(items, completed)

    suspend fun getReminder(id: Long): Reminder? = repository.getReminder(id)

    fun draftFrom(reminder: Reminder): ReminderDraft = ReminderDraft.from(reminder, ZoneId.systemDefault())
}

class SearchViewModel(private val repository: ReminderRepository) : ViewModel() {
    val lists: StateFlow<List<ReminderList>> = repository.observeLists()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val query = MutableStateFlow("")

    /** Matches tagged with their query, so results for older text are never reported as "none". */
    val results: StateFlow<Pair<String, List<Reminder>>> = query.flatMapLatest { q ->
        val term = q.trim()
        if (term.isEmpty()) flowOf(term to emptyList<Reminder>()) else repository.search(term).map { term to it }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "" to emptyList())

    fun setQuery(value: String) {
        query.value = value
    }

    suspend fun getReminder(id: Long): Reminder? = repository.getReminder(id)
}

class SmartListViewModel(private val repository: ReminderRepository, private val kind: SmartKind) : ViewModel() {
    private val tick = MutableStateFlow(System.currentTimeMillis())

    /** Null until first loaded. */
    val reminders: StateFlow<List<Reminder>?> = combine(repository.observeAllReminders(), tick) { items, now ->
        SmartLists.filter(items, kind, now, ZoneId.systemDefault())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun refresh(now: Long) {
        tick.value = now
    }

    suspend fun setCompleted(items: List<Reminder>, completed: Boolean) = repository.setCompleted(items, completed)

    suspend fun deleteReminder(reminder: Reminder) = repository.deleteReminder(reminder)
}

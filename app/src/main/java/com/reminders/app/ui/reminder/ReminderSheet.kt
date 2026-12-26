package com.reminders.app.ui.reminder

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.activity.compose.BackHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.reminders.app.AppContainer
import com.reminders.app.data.ListColor
import com.reminders.app.data.ReminderDraft
import com.reminders.app.data.ReminderList
import com.reminders.app.data.Repeat
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.Card
import com.reminders.app.ui.components.ConfirmDialog
import com.reminders.app.ui.components.ClockIcon
import com.reminders.app.ui.components.Field
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.components.MonthCalendar
import com.reminders.app.ui.components.RepeatIcon
import com.reminders.app.ui.components.RowDivider
import com.reminders.app.ui.components.SectionHeader
import com.reminders.app.ui.components.SelectorIcon
import com.reminders.app.ui.components.SheetScaffold
import com.reminders.app.ui.components.ToggleRow
import com.reminders.app.ui.components.ValueRow
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.Formats
import com.reminders.app.ui.util.nextWholeHour
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

sealed interface ReminderSheetTarget : java.io.Serializable {
    data class New(val listId: Long, val prefill: String = "") : ReminderSheetTarget
    data class Edit(val reminderId: Long) : ReminderSheetTarget
}

@Composable
fun ReminderSheet(
    target: ReminderSheetTarget,
    container: AppContainer,
    lists: List<ReminderList>,
    onClose: () -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf<ReminderDraft?>(null) }
    LaunchedEffect(target) {
        draft = when (target) {
            is ReminderSheetTarget.New -> ReminderDraft.newIn(target.listId).copy(title = target.prefill)
            is ReminderSheetTarget.Edit ->
                container.repository.getReminder(target.reminderId)
                    ?.let { ReminderDraft.from(it, ZoneId.systemDefault()) }
        }
    }
    val loaded = draft
    if (loaded == null) {
        Box(
            Modifier.fillMaxSize().statusBarsPadding()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(AppTheme.colors.sheetBackground),
        )
        return
    }
    ReminderSheetContent(
        initial = loaded,
        isEdit = target is ReminderSheetTarget.Edit,
        lists = lists,
        onClose = onClose,
        onSave = { container.repository.saveReminder(it, (target as? ReminderSheetTarget.Edit)?.reminderId) },
    )
}

@Composable
private fun ReminderSheetContent(
    initial: ReminderDraft,
    isEdit: Boolean,
    lists: List<ReminderList>,
    onClose: () -> Unit,
    onSave: suspend (ReminderDraft) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val colors = AppTheme.colors
    var draft by rememberSaveable { mutableStateOf(initial) }
    val zone = remember(draft.zoneId) { Formats.zone(draft.zoneId) }
    val now = remember { System.currentTimeMillis() }
    val today = remember { LocalDate.now() }
    var month by remember { mutableStateOf(YearMonth.from(draft.date ?: today)) }
    var repeatMenu by remember { mutableStateOf(false) }
    var repeatDialog by remember { mutableStateOf(false) }
    var discard by remember { mutableStateOf(false) }
    var listMenu by remember { mutableStateOf(false) }
    var calendarOpen by rememberSaveable { mutableStateOf(initial.hasDate && !initial.hasTime) }
    var timeOpen by rememberSaveable { mutableStateOf(initial.hasTime) }
    val titleFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        if (!isEdit) titleFocus.requestFocus()
    }
    val dateOn = draft.hasDate
    val timeOn = draft.hasTime

    fun requestClose() {
        if (draft != initial) discard = true else onClose()
    }
    BackHandler { requestClose() }

    fun setTime(on: Boolean) {
        draft = if (on) {
            calendarOpen = false
            timeOpen = true
            draft.copy(date = draft.date ?: today, time = nextWholeHour())
        } else {
            timeOpen = false
            draft.copy(time = null)
        }
    }
    val dateLabel = draft.date?.let { Formats.sheetDateText(it, now, zone) }
    val timeLabel = if (timeOn) draft.dueAt()?.let { Formats.timeText(it, zone) } else null
    val currentList = lists.firstOrNull { it.id == draft.listId }
    val menuOffset = DpOffset(0.dp, 52.dp)

    SheetScaffold(
        title = if (isEdit) "Edit Reminder" else "New Reminder",
        onClose = { requestClose() },
        onConfirm = {
            scope.launch {
                onSave(draft)
                onClose()
            }
        },
        confirmEnabled = draft.title.isNotBlank(),
    ) {
        Card(Modifier.padding(16.dp), background = colors.sheetCard) {
            Column(Modifier.padding(16.dp)) {
                Field(
                    value = draft.title,
                    onValueChange = { draft = draft.copy(title = it) },
                    placeholder = "Title",
                    modifier = Modifier.fillMaxWidth().focusRequester(titleFocus),
                    textStyle = AppType.reminderTitle,
                    imeAction = ImeAction.Next,
                )
                Spacer(Modifier.height(8.dp))
                Field(
                    value = draft.notes,
                    onValueChange = { draft = draft.copy(notes = it) },
                    placeholder = "Notes",
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = false,
                    maxLines = 5,
                )
            }
        }
        SectionHeader("Date & Time")
        Card(Modifier.padding(horizontal = 16.dp), background = colors.sheetCard) {
            ToggleRow(
                title = "Date",
                subtitle = if (dateOn) dateLabel else null,
                checked = dateOn,
                onCheckedChange = { on ->
                    if (on) {
                        month = YearMonth.from(draft.date ?: today)
                        draft = draft.copy(date = draft.date ?: today)
                        calendarOpen = true
                    } else {
                        calendarOpen = false
                        timeOpen = false
                        draft = draft.copy(date = null, time = null)
                    }
                },
                onClick = { if (dateOn) calendarOpen = !calendarOpen },
                icon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(22.dp)) },
            )
            if (dateOn && calendarOpen) {
                RowDivider(startIndent = 60.dp)
                MonthCalendar(
                    month = month,
                    selected = draft.date,
                    today = today,
                    onSelectMonth = { month = it },
                    onSelectDay = {
                        draft = draft.copy(date = it)
                        calendarOpen = false
                    },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                RowDivider(startIndent = 60.dp)
            }
            ToggleRow(
                title = "Time",
                subtitle = timeLabel,
                checked = timeOn,
                onCheckedChange = { setTime(it) },
                onClick = { if (timeOn) timeOpen = !timeOpen },
                icon = { ClockIcon(colors.textSecondary, size = 22.dp) },
            )
            if (timeOn && timeOpen) {
                RowDivider(startIndent = 60.dp)
                TimeControls(time = draft.time, onChange = { draft = draft.copy(time = it) }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
        }
        if (dateOn) {
            Spacer(Modifier.height(16.dp))
            Card(Modifier.padding(horizontal = 16.dp), background = colors.sheetCard) {
                Box {
                    ValueRow(
                        title = "Repeat",
                        value = Repeat.label(draft.repeat),
                        onClick = { repeatMenu = true },
                        icon = { RepeatIcon(colors.textSecondary, size = 22.dp) },
                        showChevron = false,
                        trailing = { SelectorIcon(colors.textSecondary) },
                        valueColor = colors.textPrimary,
                    )
                    if (repeatMenu) {
                        ActionMenu(
                            items = (listOf<String?>(null) + Repeat.all).map { option ->
                                ActionMenuItem(
                                    label = Repeat.label(option),
                                    onClick = {
                                        draft = draft.copy(repeat = option)
                                        repeatMenu = false
                                    },
                                    trailing = if (option == draft.repeat) ({
                                        Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                                    }) else null,
                                )
                            } + ActionMenuItem(
                                label = "Custom…",
                                onClick = {
                                    repeatMenu = false
                                    repeatDialog = true
                                },
                                trailing = if (Repeat.parse(draft.repeat)?.second?.let { it > 1 } == true) ({
                                    Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                                }) else null,
                            ),
                            onDismiss = { repeatMenu = false },
                            offset = menuOffset,
                        )
                    }
                }
            }
        }
        SectionHeader("More Options")
        Card(Modifier.padding(horizontal = 16.dp), background = colors.sheetCard) {
            Box {
                ValueRow(
                    title = "List",
                    value = currentList?.name ?: "",
                    onClick = { listMenu = true },
                    icon = { ListGlyph(AppTheme.listColor(currentList?.color ?: ListColor.BLUE), 28.dp) },
                )
                if (listMenu) {
                    ActionMenu(
                        items = lists.map { list ->
                            ActionMenuItem(
                                label = list.name,
                                onClick = { draft = draft.copy(listId = list.id) },
                                icon = { ListGlyph(AppTheme.listColor(list.color), 24.dp) },
                                trailing = if (list.id == draft.listId) ({
                                    Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                                }) else null,
                            )
                        },
                        onDismiss = { listMenu = false },
                        offset = menuOffset,
                    )
                }
            }
        }
    }
    if (repeatDialog) {
        RepeatCustomDialog(
            initial = Repeat.parse(draft.repeat),
            onDismiss = { repeatDialog = false },
            onConfirm = { unit, interval ->
                draft = draft.copy(repeat = Repeat.encode(unit, interval))
                repeatDialog = false
            },
        )
    }
    if (discard) {
        ConfirmDialog(
            title = "Discard Changes?",
            message = "The changes you made to this reminder will be lost.",
            confirmText = "Discard",
            onConfirm = {
                discard = false
                onClose()
            },
            onDismiss = { discard = false },
        )
    }
}

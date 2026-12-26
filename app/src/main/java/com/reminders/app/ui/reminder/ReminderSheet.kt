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
import androidx.compose.ui.Modifier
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
import com.reminders.app.ui.components.ClockIcon
import com.reminders.app.ui.components.Field
import com.reminders.app.ui.components.GlobeIcon
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.components.MonthCalendar
import com.reminders.app.ui.components.RepeatIcon
import com.reminders.app.ui.components.RowDivider
import com.reminders.app.ui.components.SectionHeader
import com.reminders.app.ui.components.SelectorIcon
import com.reminders.app.ui.components.SheetScaffold
import com.reminders.app.ui.components.ToggleRow
import com.reminders.app.ui.components.ValueRow
import com.reminders.app.ui.components.WheelPicker
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.Formats
import com.reminders.app.ui.util.nextWholeHour
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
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
    var listMenu by remember { mutableStateOf(false) }
    var zonePicker by remember { mutableStateOf(false) }
    val dateOn = draft.hasDate
    val timeOn = draft.hasTime
    val dateLabel = draft.date?.let { Formats.dateText(it, now, zone) }
    val timeLabel = if (timeOn) draft.dueAt()?.let { Formats.timeText(it, zone) } else null
    val currentList = lists.firstOrNull { it.id == draft.listId }
    val menuOffset = DpOffset(0.dp, 52.dp)

    SheetScaffold(
        title = if (isEdit) "Edit Reminder" else "New Reminder",
        onClose = onClose,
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
                    modifier = Modifier.fillMaxWidth(),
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
        SectionHeader("Date & Time", Modifier.padding(top = 8.dp))
        Card(Modifier.padding(horizontal = 16.dp), background = colors.sheetCard) {
            ToggleRow(
                title = "Date",
                subtitle = if (dateOn) dateLabel else null,
                checked = dateOn,
                onCheckedChange = { on ->
                    if (on) {
                        month = YearMonth.from(today)
                        draft = draft.copy(date = today)
                    } else {
                        draft = draft.copy(date = null, time = null)
                    }
                },
                icon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(22.dp)) },
            )
            if (dateOn) {
                RowDivider(startIndent = 60.dp)
                MonthCalendar(
                    month = month,
                    selected = draft.date,
                    today = today,
                    onSelectMonth = { month = it },
                    onSelectDay = { draft = draft.copy(date = it) },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                RowDivider(startIndent = 60.dp)
            }
            ToggleRow(
                title = "Time",
                subtitle = timeLabel,
                checked = timeOn,
                enabled = dateOn,
                onCheckedChange = { on ->
                    draft = if (on) draft.copy(time = nextWholeHour()) else draft.copy(time = null)
                },
                icon = { ClockIcon(colors.textSecondary, size = 22.dp) },
            )
            if (dateOn && timeOn) {
                RowDivider(startIndent = 60.dp)
                TimeWheel(draft = draft, zone = zone, onChange = { draft = it }, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                RowDivider(startIndent = 60.dp)
                ValueRow(
                    title = "Time Zone",
                    value = Formats.zoneLabel(draft.zoneId),
                    onClick = { zonePicker = true },
                    icon = { GlobeIcon(colors.textSecondary, size = 22.dp) },
                )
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
                                    onClick = { draft = draft.copy(repeat = option) },
                                    dismissOnClick = false,
                                    trailing = if (option == draft.repeat) ({
                                        Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                                    }) else null,
                                )
                            },
                            onDismiss = { repeatMenu = false },
                            offset = menuOffset,
                        )
                    }
                }
            }
        }
        SectionHeader("More Options", Modifier.padding(top = 16.dp))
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
    if (zonePicker) {
        TimeZonePicker(
            current = draft.zoneId,
            onSelect = {
                draft = draft.copy(zoneId = it.id)
                zonePicker = false
            },
            onDismiss = { zonePicker = false },
        )
    }
}

@Composable
private fun TimeWheel(draft: ReminderDraft, zone: ZoneId, onChange: (ReminderDraft) -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    val due = draft.dueAt() ?: return
    val time = Instant.ofEpochMilli(due).atZone(zone).toLocalTime()
    val hour12 = if (time.hour % 12 == 0) 12 else time.hour % 12
    val isPm = time.hour >= 12
    val hours = remember { (1..12).map { it.toString() } }
    val minutes = remember { (0..59).map { it.toString().padStart(2, '0') } }
    val ampm = remember { listOf("AM", "PM") }

    fun set(hour: Int, minute: Int, pm: Boolean) {
        val h = (hour % 12) + if (pm) 12 else 0
        onChange(draft.copy(time = LocalTime.of(h, minute)))
    }

    Box(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(colors.highlight),
        )
        Row(Modifier.fillMaxWidth().padding(horizontal = 56.dp)) {
            WheelPicker(items = hours, selectedIndex = hour12 - 1, onSelected = { set(it + 1, time.minute, isPm) }, modifier = Modifier.weight(1f))
            WheelPicker(items = minutes, selectedIndex = time.minute, onSelected = { set(hour12, it, isPm) }, modifier = Modifier.weight(1f))
            WheelPicker(items = ampm, selectedIndex = if (isPm) 1 else 0, onSelected = { set(hour12, time.minute, it == 1) }, modifier = Modifier.weight(1f))
        }
    }
}

package com.reminders.app.ui.reminder

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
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
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.ClockIcon
import com.reminders.app.ui.components.ConfirmDialog
import com.reminders.app.ui.components.Field
import com.reminders.app.ui.components.FormCard
import com.reminders.app.ui.components.FormDivider
import com.reminders.app.ui.components.FormHeader
import com.reminders.app.ui.components.GlobeIcon
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.components.MonthCalendar
import com.reminders.app.ui.components.RepeatIcon
import com.reminders.app.ui.components.SelectorIcon
import com.reminders.app.ui.components.SheetScaffold
import com.reminders.app.ui.components.ToggleRow
import com.reminders.app.ui.components.ValueRow
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.theme.form
import com.reminders.app.ui.util.Formats
import com.reminders.app.ui.util.LocalIs24Hour
import com.reminders.app.ui.util.LocalNow
import com.reminders.app.ui.util.nextWholeHour
import kotlinx.coroutines.launch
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
    // Loaded once and saved, so "has anything changed?" still compares with the original after rotation.
    var original by rememberSaveable {
        mutableStateOf(
            (target as? ReminderSheetTarget.New)?.let { ReminderDraft.newIn(it.listId).copy(title = it.prefill) },
        )
    }
    val close by rememberUpdatedState(onClose)
    LaunchedEffect(target) {
        if (target is ReminderSheetTarget.Edit && original == null) {
            val found = container.repository.getReminder(target.reminderId)
            // Deleted meanwhile: close rather than show an empty sheet.
            if (found == null) close() else original = ReminderDraft.from(found, ZoneId.systemDefault())
        }
    }
    val loaded = original
    if (loaded == null) {
        Box(
            Modifier.fillMaxSize().statusBarsPadding()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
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

/** A section that unfolds instead of popping in. */
@Composable
private fun ColumnScope.Expandable(visible: Boolean, content: @Composable ColumnScope.() -> Unit) {
    AnimatedVisibility(
        visible = visible,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        Column(content = content)
    }
}

private fun checkmark(tint: Color): @Composable () -> Unit = {
    Icon(AppIcons.Check, contentDescription = "Selected", tint = tint, modifier = Modifier.size(20.dp))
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
    val focus = LocalFocusManager.current
    var draft by rememberSaveable { mutableStateOf(initial) }
    val zone = remember(draft.zoneId) { Formats.zone(draft.zoneId) }
    val now = LocalNow.current
    val is24Hour = LocalIs24Hour.current
    val today = Formats.today(now, zone)
    var month by remember { mutableStateOf(YearMonth.from(draft.date ?: today)) }
    var repeatMenu by remember { mutableStateOf(false) }
    var repeatDialog by rememberSaveable { mutableStateOf(false) }
    var zonePicker by rememberSaveable { mutableStateOf(false) }
    val form = colors.form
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
        if (draft != initial) {
            focus.clearFocus()
            discard = true
        } else {
            onClose()
        }
    }
    BackHandler { requestClose() }

    // Like iOS, only one picker is open at a time and the keyboard makes way for it.
    fun openCalendar() {
        focus.clearFocus()
        calendarOpen = true
        timeOpen = false
    }

    fun openTime() {
        focus.clearFocus()
        timeOpen = true
        calendarOpen = false
    }

    fun setDate(on: Boolean) {
        if (on) {
            val date = draft.date ?: today
            month = YearMonth.from(date)
            draft = draft.copy(date = date)
            openCalendar()
        } else {
            calendarOpen = false
            timeOpen = false
            draft = draft.copy(date = null, time = null, repeat = null, repeatEndAt = null)
        }
    }

    fun setTime(on: Boolean) {
        if (on) {
            val time = nextWholeHour(zone)
            var date = draft.date ?: today
            // Late at night the next hour is past midnight: that means tomorrow, not this morning.
            if (date == today && time.hour < LocalTime.now(zone).hour) date = date.plusDays(1)
            draft = draft.copy(date = date, time = time)
            month = YearMonth.from(date)
            openTime()
        } else {
            timeOpen = false
            draft = draft.copy(time = null)
        }
    }

    val dateLabel = draft.date?.let { Formats.sheetDateText(it, now, zone) }
    val timeLabel = if (timeOn) draft.dueAt()?.let { Formats.timeText(it, zone, is24Hour = is24Hour) } else null
    // Keeps the picker filled while it folds away after Time is switched off.
    val lastTime = remember { arrayOf(draft.time) }
    draft.time?.let { lastTime[0] = it }
    val currentList = lists.firstOrNull { it.id == draft.listId }
    val menuOffset = DpOffset(0.dp, 52.dp)

    SheetScaffold(
        title = if (isEdit) "Details" else "New Reminder",
        onClose = { requestClose() },
        onConfirm = {
            scope.launch {
                onSave(draft)
                onClose()
            }
        },
        confirmEnabled = draft.title.isNotBlank(),
        dirty = draft != initial,
    ) {
        FormCard(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 19.5.dp, bottom = 17.dp)) {
                Field(
                    value = draft.title,
                    onValueChange = { text ->
                        // A long title wraps; Enter moves on to the notes instead of adding a line.
                        if ('\n' in text) focus.moveFocus(FocusDirection.Down)
                        draft = draft.copy(title = text.replace("\n", ""))
                    },
                    placeholder = "Title",
                    modifier = Modifier.fillMaxWidth().focusRequester(titleFocus),
                    textStyle = AppType.reminderTitle,
                    singleLine = false,
                    maxLines = 4,
                    imeAction = ImeAction.Next,
                )
                Spacer(Modifier.height(17.dp))
                Field(
                    value = draft.notes,
                    onValueChange = { draft = draft.copy(notes = it) },
                    placeholder = "Notes",
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = AppType.formRow,
                    singleLine = false,
                    maxLines = 8,
                )
            }
        }
        FormHeader("Date & Time")
        FormCard(Modifier.padding(horizontal = 16.dp)) {
            ToggleRow(
                title = "Date",
                subtitle = if (dateOn) dateLabel else null,
                checked = dateOn,
                onCheckedChange = { setDate(it) },
                onClick = { if (dateOn) { if (calendarOpen) calendarOpen = false else openCalendar() } },
                icon = { Icon(AppIcons.Calendar, contentDescription = null, tint = form.secondary, modifier = Modifier.size(24.dp)) },
            )
            Expandable(dateOn && calendarOpen) {
                FormDivider()
                MonthCalendar(
                    month = month,
                    selected = draft.date,
                    today = today,
                    onSelectMonth = { month = it },
                    onSelectDay = { date ->
                        val end = draft.repeatEndAt?.takeIf { !Formats.today(it, zone).isBefore(date) }
                        draft = draft.copy(date = date, repeatEndAt = end)
                        calendarOpen = false
                    },
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }
            // Full-width under an open picker, lined up with the titles between closed rows.
            FormDivider(start = if (dateOn && calendarOpen) 16.dp else 60.dp)
            ToggleRow(
                title = "Time",
                subtitle = timeLabel,
                checked = timeOn,
                onCheckedChange = { setTime(it) },
                onClick = { if (timeOn) { if (timeOpen) timeOpen = false else openTime() } },
                icon = { ClockIcon(form.secondary) },
            )
            Expandable(timeOn && timeOpen) {
                FormDivider()
                TimeControls(
                    time = draft.time ?: lastTime[0],
                    onChange = { if (timeOn) draft = draft.copy(time = it) },
                )
            }
            Expandable(timeOn) {
                FormDivider(start = if (timeOpen) 16.dp else 60.dp)
                ValueRow(
                    title = "Time Zone",
                    value = Formats.zoneLabel(draft.zoneId),
                    onClick = {
                        focus.clearFocus()
                        zonePicker = true
                    },
                    icon = { GlobeIcon(form.secondary) },
                )
            }
        }
        Expandable(dateOn) {
            Spacer(Modifier.height(8.dp))
            FormCard(Modifier.padding(horizontal = 16.dp)) {
                Box {
                    ValueRow(
                        title = "Repeat",
                        value = Repeat.label(draft.repeat),
                        onClick = { focus.clearFocus(); repeatMenu = true },
                        icon = { RepeatIcon(form.secondary) },
                        showChevron = false,
                        trailing = { SelectorIcon(form.secondary) },
                    )
                    ActionMenu(
                        visible = repeatMenu,
                        items = (listOf<String?>(null) + Repeat.all).map { option ->
                            ActionMenuItem(
                                label = Repeat.label(option),
                                onClick = {
                                    draft = draft.copy(repeat = option)
                                    repeatMenu = false
                                },
                                trailing = if (option == draft.repeat) checkmark(colors.accent) else null,
                            )
                        } + ActionMenuItem(
                            label = "Custom…",
                            onClick = {
                                repeatMenu = false
                                repeatDialog = true
                            },
                            trailing = if (Repeat.parse(draft.repeat)?.second?.let { it > 1 } == true) checkmark(colors.accent) else null,
                        ),
                        onDismiss = { repeatMenu = false },
                        offset = menuOffset,
                    )
                }
                Expandable(draft.repeat != null) {
                    FormDivider()
                    EndRepeatRow(
                        endAt = draft.repeatEndAt,
                        zone = zone,
                        today = today,
                        startDate = draft.date ?: today,
                        onChange = { draft = draft.copy(repeatEndAt = it) },
                    )
                }
            }
        }
        FormHeader("More Options")
        FormCard(Modifier.padding(horizontal = 16.dp)) {
            Box {
                ValueRow(
                    title = "List",
                    value = currentList?.name ?: "",
                    onClick = { focus.clearFocus(); listMenu = true },
                    icon = {
                        ListGlyph(AppTheme.listColor(currentList?.color ?: ListColor.BLUE), 24.dp, icon = currentList?.icon)
                    },
                )
                ActionMenu(
                    visible = listMenu,
                    items = lists.map { list ->
                        ActionMenuItem(
                            label = list.name,
                            onClick = { draft = draft.copy(listId = list.id) },
                            icon = { ListGlyph(AppTheme.listColor(list.color), 24.dp, icon = list.icon) },
                            trailing = if (list.id == draft.listId) checkmark(colors.accent) else null,
                        )
                    },
                    onDismiss = { listMenu = false },
                    offset = menuOffset,
                )
            }
        }
    }
    AnimatedVisibility(
        visible = zonePicker,
        enter = slideInHorizontally { it },
        exit = slideOutHorizontally { it },
    ) {
        TimeZonePicker(
            selected = draft.zoneId,
            onPick = { id ->
                // The clock time stays as picked; an end date stays on the same calendar day.
                val end = draft.repeatEndAt?.let {
                    Formats.today(it, zone).atStartOfDay(ZoneId.of(id)).toInstant().toEpochMilli()
                }
                draft = draft.copy(zoneId = id, repeatEndAt = end)
                zonePicker = false
            },
            onClose = { zonePicker = false },
        )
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

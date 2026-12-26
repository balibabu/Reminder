package com.reminders.app.ui.listdetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.reminders.app.data.ListColor
import com.reminders.app.data.ReminderDraft
import com.reminders.app.data.ReminderList
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.ClockIcon
import com.reminders.app.ui.components.CompletionCircle
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.Formats
import com.reminders.app.ui.util.nextWholeHour
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek

private enum class QuickMenu { DATE, LIST }

@Stable
class QuickAddState(val listId: Long, initialActive: Boolean) {
    var active by mutableStateOf(initialActive)
        private set
    var text by mutableStateOf("")
        private set
    var date by mutableStateOf<LocalDate?>(null)
        private set
    var time by mutableStateOf<LocalTime?>(null)
        private set
    var targetListId by mutableStateOf<Long?>(null)

    fun onTextChange(value: String) {
        text = value
    }

    fun pickDate(value: LocalDate?) {
        date = value
        if (value == null) time = null
    }

    fun toggleTime(today: LocalDate) {
        if (time == null) {
            time = nextWholeHour()
            if (date == null) date = today
        } else {
            time = null
        }
    }

    fun open() {
        active = true
    }

    fun draft(): ReminderDraft? {
        val title = text.trim()
        if (title.isEmpty()) return null
        return ReminderDraft(title = title, listId = targetListId ?: listId, date = date, time = time)
    }

    fun commit(save: (ReminderDraft) -> Unit): Boolean {
        val draft = draft() ?: return false
        save(draft)
        text = ""
        return true
    }

    fun close(save: (ReminderDraft) -> Unit) {
        commit(save)
        active = false
        text = ""
        date = null
        time = null
        targetListId = null
    }

    fun takeTitle(): String {
        val title = text.trim()
        close {}
        return title
    }

    companion object {
        fun saver(ownerListId: Long): Saver<QuickAddState, List<Any>> = Saver(
            save = { listOf(it.active, it.text, it.date?.toEpochDay() ?: -1L, it.time?.toSecondOfDay()?.toLong() ?: -1L, it.targetListId ?: -1L) },
            restore = { values ->
                QuickAddState(ownerListId, values[0] as Boolean).apply {
                    text = values[1] as String
                    date = (values[2] as Long).takeIf { it >= 0 }?.let(LocalDate::ofEpochDay)
                    time = (values[3] as Long).takeIf { it >= 0 }?.let(LocalTime::ofSecondOfDay)
                    targetListId = (values[4] as Long).takeIf { it >= 0 }
                }
            },
        )
    }
}

@Composable
fun rememberQuickAddState(listId: Long, initialActive: Boolean): QuickAddState {
    val saver = remember(listId) { QuickAddState.saver(listId) }
    return rememberSaveable(listId, saver = saver) { QuickAddState(listId, initialActive) }
}

@Composable
fun QuickAddComposer(
    state: QuickAddState,
    lists: List<ReminderList>,
    currentList: ReminderList?,
    onSave: (ReminderDraft) -> Unit,
    onDetails: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    AnimatedVisibility(
        visible = state.active,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
        modifier = modifier,
    ) {
        val zone = remember { ZoneId.systemDefault() }
        val today = remember { LocalDate.now() }
        val now = remember { System.currentTimeMillis() }
        val selectedList = lists.firstOrNull { it.id == (state.targetListId ?: state.listId) } ?: currentList
        val color = AppTheme.listColor(selectedList?.color ?: ListColor.GREEN)
        val weekend = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
        var menu by remember { mutableStateOf<QuickMenu?>(null) }
        val focusRequester = remember { FocusRequester() }
        LaunchedEffect(state.active) {
            if (state.active) focusRequester.requestFocus() else keyboard?.hide()
        }

        fun submit() {
            if (!state.commit(onSave)) state.close(onSave)
        }

        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(AppTheme.colors.card),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CompletionCircle(completed = false, color = color, onClick = { submit() })
                Spacer(Modifier.width(12.dp))
                BasicTextField(
                    value = state.text,
                    onValueChange = state::onTextChange,
                    modifier = Modifier.weight(1f).focusRequester(focusRequester).padding(vertical = 10.dp),
                    textStyle = AppType.body.copy(color = AppTheme.colors.textPrimary),
                    singleLine = true,
                    cursorBrush = SolidColor(AppTheme.colors.accent),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    decorationBox = { inner ->
                        Box(contentAlignment = Alignment.CenterStart) {
                            if (state.text.isEmpty()) Text("New Reminder", style = AppType.body, color = AppTheme.colors.textTertiary)
                            inner()
                        }
                    },
                )
                Box {
                    Icon(
                        Icons.Default.KeyboardArrowUp,
                        contentDescription = "Details",
                        tint = AppTheme.colors.textSecondary,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .clickable {
                                keyboard?.hide()
                                onDetails(state.takeTitle())
                            }
                            .padding(10.dp),
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f)) {
                    ToolButton(label = selectedList?.name.orEmpty(), onClick = { menu = QuickMenu.LIST }) { ListGlyph(color, 22.dp) }
                    if (menu == QuickMenu.LIST) {
                        ActionMenu(
                            items = lists.map { option ->
                                ActionMenuItem(
                                    label = option.name,
                                    onClick = { state.targetListId = option.id; menu = null },
                                    icon = { ListGlyph(AppTheme.listColor(option.color), 24.dp) },
                                    trailing = if (option.id == (state.targetListId ?: state.listId)) ({
                                        Icon(Icons.Default.Check, contentDescription = null, tint = AppTheme.colors.accent, modifier = Modifier.size(20.dp))
                                    }) else null,
                                )
                            },
                            onDismiss = { menu = null },
                        )
                    }
                }
                ToolDivider()
                Box(Modifier.weight(1f)) {
                    ToolButton(label = state.date?.let { Formats.dateText(it, now, zone) } ?: "Date", onClick = { menu = QuickMenu.DATE }) {
                        Icon(Icons.Default.DateRange, contentDescription = null, tint = AppTheme.colors.textSecondary, modifier = Modifier.size(20.dp))
                    }
                    if (menu == QuickMenu.DATE) {
                        val options = listOf(
                            Triple("None", state.date == null, { state.pickDate(null) }),
                            Triple("Today", state.date == today, { state.pickDate(today) }),
                            Triple("Tomorrow", state.date == today.plusDays(1), { state.pickDate(today.plusDays(1)) }),
                            Triple("Weekend", state.date == weekend, { state.pickDate(weekend) }),
                        )
                        ActionMenu(
                            items = options.map { (label, selected, action) ->
                                ActionMenuItem(
                                    label,
                                    onClick = { action(); menu = null },
                                    trailing = if (selected) ({
                                        Icon(Icons.Default.Check, contentDescription = null, tint = AppTheme.colors.accent, modifier = Modifier.size(20.dp))
                                    }) else null,
                                )
                            },
                            onDismiss = { menu = null },
                        )
                    }
                }
                ToolDivider()
                Box(Modifier.weight(1f)) {
                    ToolButton(
                        label = state.time?.let { Formats.timeText(it.atDate(today).atZone(zone).toInstant().toEpochMilli(), zone) } ?: "Time",
                        onClick = { state.toggleTime(today) },
                    ) {
                        ClockIcon(AppTheme.colors.textSecondary, size = 20.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolButton(label: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(Modifier.width(6.dp))
        Text(label, style = AppType.footnote, color = AppTheme.colors.textSecondary, maxLines = 1)
    }
}

@Composable
private fun ToolDivider() {
    Box(Modifier.width(1.dp).height(24.dp).background(AppTheme.colors.divider))
}

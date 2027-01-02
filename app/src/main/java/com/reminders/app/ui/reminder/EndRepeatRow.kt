package com.reminders.app.ui.reminder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.FlagIcon
import com.reminders.app.ui.components.MonthCalendar
import com.reminders.app.ui.components.NumberStepper
import com.reminders.app.ui.components.SelectorIcon
import com.reminders.app.ui.components.ValueRow
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.theme.form
import com.reminders.app.ui.util.Formats
import com.reminders.app.ui.util.LocalNow
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

private const val DEFAULT_COUNT = 5

@Composable
fun EndRepeatRow(
    endAt: Long?,
    endCount: Int?,
    zone: ZoneId,
    today: LocalDate,
    startDate: LocalDate,
    onChange: (endAt: Long?, endCount: Int?) -> Unit,
) {
    val colors = AppTheme.colors
    var menu by remember { mutableStateOf(false) }
    var calendarOpen by rememberSaveable { mutableStateOf(false) }
    var countOpen by rememberSaveable { mutableStateOf(false) }
    val endDate = endAt?.let { Formats.today(it, zone) }
    var month by remember { mutableStateOf(YearMonth.from(endDate ?: startDate)) }
    val now = LocalNow.current
    val label = when {
        endCount != null -> if (endCount == 1) "After 1 Occurrence" else "After $endCount Occurrences"
        endDate != null -> Formats.dateText(endDate, now, zone)
        else -> "Never"
    }

    Column {
        Box {
            ValueRow(
                title = "End Repeat",
                value = label,
                onClick = { menu = true },
                icon = { FlagIcon(colors.form.secondary) },
                showChevron = false,
                trailing = { SelectorIcon(colors.form.secondary) },
            )
            ActionMenu(
                visible = menu,
                items = listOf(
                    ActionMenuItem(
                        label = "Never",
                        onClick = {
                            calendarOpen = false
                            countOpen = false
                            onChange(null, null)
                        },
                        trailing = if (endDate == null && endCount == null) check(colors.accent) else null,
                    ),
                    ActionMenuItem(
                        label = "On Date…",
                        onClick = {
                            countOpen = false
                            month = YearMonth.from(endDate ?: startDate)
                            calendarOpen = true
                        },
                        trailing = if (endDate != null) check(colors.accent) else null,
                    ),
                    ActionMenuItem(
                        label = "After X Occurrences…",
                        onClick = {
                            calendarOpen = false
                            onChange(null, endCount ?: DEFAULT_COUNT)
                            countOpen = true
                        },
                        trailing = if (endCount != null) check(colors.accent) else null,
                    ),
                ),
                onDismiss = { menu = false },
                offset = DpOffset(0.dp, 52.dp),
            )
        }
        AnimatedVisibility(
            visible = calendarOpen,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            MonthCalendar(
                month = month,
                selected = endDate,
                today = today,
                // A series can't end before it starts.
                minDate = startDate,
                onSelectMonth = { month = it },
                onSelectDay = { date ->
                    onChange(date.atStartOfDay(zone).toInstant().toEpochMilli(), null)
                    calendarOpen = false
                },
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        AnimatedVisibility(
            visible = countOpen,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NumberStepper(endCount ?: DEFAULT_COUNT, onChange = { onChange(null, it) })
                Spacer(Modifier.width(12.dp))
                Text("Occurrences", style = AppType.body, color = colors.textSecondary)
            }
        }
    }
}

private fun check(tint: Color): @Composable () -> Unit = {
    Icon(AppIcons.Check, contentDescription = "Selected", tint = tint, modifier = Modifier.size(20.dp))
}

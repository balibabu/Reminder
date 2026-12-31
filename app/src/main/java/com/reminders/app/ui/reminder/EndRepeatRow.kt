package com.reminders.app.ui.reminder

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.FlagIcon
import com.reminders.app.ui.components.MonthCalendar
import com.reminders.app.ui.components.SelectorIcon
import com.reminders.app.ui.components.ValueRow
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.util.Formats
import com.reminders.app.ui.util.LocalNow
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

@Composable
fun EndRepeatRow(
    endAt: Long?,
    zone: ZoneId,
    today: LocalDate,
    startDate: LocalDate,
    onChange: (Long?) -> Unit,
) {
    val colors = AppTheme.colors
    var menu by remember { mutableStateOf(false) }
    var calendarOpen by rememberSaveable { mutableStateOf(false) }
    val endDate = endAt?.let { Formats.today(it, zone) }
    var month by remember { mutableStateOf(YearMonth.from(endDate ?: startDate)) }
    val now = LocalNow.current
    val label = endDate?.let { Formats.dateText(it, now, zone) } ?: "Never"

    Column {
        Box {
            ValueRow(
                title = "End Repeat",
                value = label,
                onClick = { menu = true },
                icon = { FlagIcon(colors.textSecondary, size = 22.dp) },
                showChevron = false,
                trailing = { SelectorIcon(colors.textSecondary) },
                valueColor = colors.textPrimary,
            )
            ActionMenu(
                visible = menu,
                items = listOf(
                    ActionMenuItem(
                        label = "Never",
                        onClick = {
                            calendarOpen = false
                            onChange(null)
                        },
                        trailing = if (endDate == null) check(colors.accent) else null,
                    ),
                    ActionMenuItem(
                        label = "On Date…",
                        onClick = {
                            month = YearMonth.from(endDate ?: startDate)
                            calendarOpen = true
                        },
                        trailing = if (endDate != null) check(colors.accent) else null,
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
                    onChange(date.atStartOfDay(zone).toInstant().toEpochMilli())
                    calendarOpen = false
                },
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
    }
}

private fun check(tint: Color): @Composable () -> Unit = {
    Icon(AppIcons.Check, contentDescription = "Selected", tint = tint, modifier = Modifier.size(20.dp))
}

package com.reminders.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle as JavaTextStyle
import java.util.Locale

@Composable
fun MonthCalendar(
    month: YearMonth,
    selected: LocalDate?,
    today: LocalDate,
    onSelectMonth: (YearMonth) -> Unit,
    onSelectDay: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val locale = Locale.getDefault()
    val firstDay = DayOfWeek.from(java.time.temporal.WeekFields.of(locale).firstDayOfWeek)
    val leading = (month.atDay(1).dayOfWeek.value - firstDay.value + 7) % 7
    val length = month.lengthOfMonth()
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(Modifier.clickable(onClick = { onSelectMonth(YearMonth.from(today)) }, indication = null, interactionSource = null)) {
                Text(
                    "${month.month.getDisplayName(JavaTextStyle.FULL, locale)} ${month.year}",
                    style = AppType.headline,
                    color = colors.textPrimary,
                )
                Spacer(Modifier.size(4.dp))
                ChevronIcon(colors.accent, size = 16.dp, strokeWidth = 2.2.dp)
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.size(32.dp).clip(CircleShape).clickable(onClick = { onSelectMonth(month.minusMonths(1)) }, indication = null, interactionSource = null),
                contentAlignment = Alignment.Center,
            ) {
                ChevronIcon(colors.accent, direction = ChevronDirection.LEFT, size = 20.dp, strokeWidth = 2.4.dp)
            }
            Spacer(Modifier.size(16.dp))
            Box(
                Modifier.size(32.dp).clip(CircleShape).clickable(onClick = { onSelectMonth(month.plusMonths(1)) }, indication = null, interactionSource = null),
                contentAlignment = Alignment.Center,
            ) {
                ChevronIcon(colors.accent, direction = ChevronDirection.RIGHT, size = 20.dp, strokeWidth = 2.4.dp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            var dow = firstDay
            repeat(7) {
                Box(Modifier.weight(1f).height(24.dp), contentAlignment = Alignment.Center) {
                    Text(
                        dow.getDisplayName(JavaTextStyle.SHORT, locale).uppercase(locale),
                        style = AppType.weekday,
                        color = colors.textSecondary,
                    )
                }
                dow = dow.plus(1)
            }
        }
        repeat(6) { row ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                repeat(7) { col ->
                    val dayNumber = row * 7 + col - leading + 1
                    val date = if (dayNumber in 1..length) month.atDay(dayNumber) else null
                    Box(Modifier.weight(1f).height(40.dp), contentAlignment = Alignment.Center) {
                        if (date != null) {
                            val isSelected = date == selected
                            Box(
                                Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) colors.accent else Color.Transparent)
                                    .clickable(onClick = { onSelectDay(date) }, indication = null, interactionSource = null),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    dayNumber.toString(),
                                    style = AppType.calendarDay,
                                    color = when {
                                        isSelected -> Color.White
                                        date == today -> colors.accent
                                        else -> colors.textPrimary
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.reminders.app.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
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
    minDate: LocalDate? = null,
) {
    val colors = AppTheme.colors
    val locale = Locale.getDefault()
    val firstDay = DayOfWeek.from(java.time.temporal.WeekFields.of(locale).firstDayOfWeek)
    val shownMonth by rememberUpdatedState(month)
    val changeMonth by rememberUpdatedState(onSelectMonth)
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
        // Months slide sideways, by the arrows or by swiping the grid.
        AnimatedContent(
            targetState = month,
            transitionSpec = {
                val way = if (targetState > initialState) 1 else -1
                (slideInHorizontally { it * way } + fadeIn()) togetherWith (slideOutHorizontally { -it * way } + fadeOut())
            },
            modifier = Modifier.pointerInput(Unit) {
                var dragged = 0f
                detectHorizontalDragGestures(
                    onDragStart = { dragged = 0f },
                    onDragEnd = {
                        if (dragged < -48.dp.toPx()) changeMonth(shownMonth.plusMonths(1))
                        if (dragged > 48.dp.toPx()) changeMonth(shownMonth.minusMonths(1))
                    },
                ) { change, delta ->
                    change.consume()
                    dragged += delta
                }
            },
            label = "month",
        ) { shown ->
            val leading = (shown.atDay(1).dayOfWeek.value - firstDay.value + 7) % 7
            val length = shown.lengthOfMonth()
            Column {
                repeat(6) { row ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
                        repeat(7) { col ->
                            val dayNumber = row * 7 + col - leading + 1
                            val date = if (dayNumber in 1..length) shown.atDay(dayNumber) else null
                            Box(Modifier.weight(1f).height(40.dp), contentAlignment = Alignment.Center) {
                                if (date != null) {
                                    DayCell(
                                        date = date,
                                        selected = date == selected,
                                        isToday = date == today,
                                        enabled = minDate == null || !date.isBefore(minDate),
                                        onClick = { onSelectDay(date) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, selected: Boolean, isToday: Boolean, enabled: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    // iOS: a chosen day is tinted; today, when chosen, is solid.
    val fill by animateColorAsState(
        when {
            selected && isToday -> colors.accent
            selected -> colors.accent.copy(alpha = 0.2f)
            else -> Color.Transparent
        },
        label = "day",
    )
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(fill)
            .clickable(enabled = enabled, onClick = onClick, indication = null, interactionSource = null),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            date.dayOfMonth.toString(),
            style = AppType.calendarDay,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = when {
                !enabled -> colors.textTertiary
                selected && isToday -> Color.White
                selected || isToday -> colors.accent
                else -> colors.textPrimary
            },
        )
    }
}

package com.reminders.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.data.Reminder
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.Formats

private data class Pill(val label: String, val background: Color, val onClick: () -> Unit)

@Composable
fun CompletionCircle(
    completed: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val progress by animateFloatAsState(
        targetValue = if (completed) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "completion",
    )
    val ring = colors.circleOutline.copy(alpha = (1f - progress).coerceIn(0f, 1f))
    Box(
        modifier
            .size(size)
            .clip(CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick, indication = null, interactionSource = null) else Modifier)
            .border(1.5.dp, if (progress > 0.01f) ring else colors.circleOutline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (progress > 0.01f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .scale(progress)
                    .background(color, CircleShape),
            )
            CheckMark(
                Color.White.copy(alpha = progress),
                size = size * 0.6f,
                strokeWidth = 2.dp,
                modifier = Modifier.scale(0.7f + 0.3f * progress),
            )
        }
    }
}

@Composable
fun ReminderRow(
    reminder: Reminder,
    listColor: Color,
    onClick: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    onDelete: (() -> Unit)? = null,
    onDetails: (() -> Unit)? = null,
    revealed: Boolean = false,
    onRevealedChange: (Boolean) -> Unit = {},
    subtitleOverride: String? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val zone = remember(reminder.zoneId) { Formats.zone(reminder.zoneId) }
    val now = remember { System.currentTimeMillis() }
    val dueText = remember(reminder.dueAt, reminder.hasTime) {
        reminder.dueAt?.let { Formats.dueText(it, reminder.hasTime, zone, now) }
    }
    val overdue = remember(reminder.dueAt, reminder.isCompleted) {
        !reminder.isCompleted && reminder.dueAt?.let { Formats.isOverdue(it, reminder.hasTime, now, zone) } == true
    }
    val pills = listOfNotNull(
        onDetails?.let { Pill("Details", colors.actionButton, it) },
        onDelete?.let { Pill("Delete", colors.red, it) },
    )
    SwipeableRow(
        modifier = modifier,
        leftRevealWidth = (pills.size * 86 + 16).dp,
        revealed = revealed,
        onRevealedChange = onRevealedChange,
        onSwipeRight = if (!reminder.isCompleted) onComplete else null,
        resetKey = reminder.isCompleted,
        leftActions = if (pills.isEmpty()) null else {
            {
                Row(
                    Modifier.align(Alignment.CenterEnd).padding(end = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    pills.forEach { pill ->
                        ActionPill(
                            text = pill.label,
                            onClick = pill.onClick,
                            background = pill.background,
                            contentColor = if (pill.background == colors.red) Color.White else colors.textPrimary,
                        )
                    }
                }
            }
        },
        rightHint = if (!reminder.isCompleted) {
            { progress ->
                Box(Modifier.align(Alignment.CenterStart).padding(start = 16.dp).alpha(progress)) {
                    CompletionCircle(completed = true, color = listColor, size = 22.dp)
                }
            }
        } else null,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(colors.background)
                .clickable(onClick = onClick, indication = null, interactionSource = null)
                .heightIn(min = 60.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) {
                leading()
            } else {
                CompletionCircle(reminder.isCompleted, listColor, onClick = onComplete)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    reminder.title,
                    style = AppType.body,
                    color = if (reminder.isCompleted) colors.textSecondary else colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (dueText != null) {
                    Text(
                        dueText,
                        style = AppType.subheadline,
                        color = if (overdue) colors.red else colors.textSecondary,
                    )
                }
                if (subtitleOverride != null) {
                    Text(subtitleOverride, style = AppType.subheadline, color = colors.textSecondary)
                }
            }
        }
    }
}

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = AppType.subheadline,
        color = AppTheme.colors.textSecondary,
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

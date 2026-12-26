package com.reminders.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.data.Reminder
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.Formats

@Composable
fun CompletionCircle(
    completed: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val base = Modifier
        .size(size)
        .clip(CircleShape)
        .then(if (onClick != null) Modifier.clickable(onClick = onClick, indication = null, interactionSource = null) else Modifier)
    Box(
        if (completed) base.background(color) else base.border(1.5.dp, colors.circleOutline, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (completed) {
            CheckMark(Color.White, size = size * 0.62f, strokeWidth = 2.dp)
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
    SwipeableRow(
        modifier = modifier,
        leftRevealWidth = 76.dp,
        revealed = revealed,
        onRevealedChange = onRevealedChange,
        onSwipeRight = if (!reminder.isCompleted) onComplete else null,
        resetKey = reminder.isCompleted,
        leftActions = onDelete?.let { delete ->
            {
                Box(Modifier.align(Alignment.CenterEnd).padding(end = 16.dp)) {
                    CircleButton(onClick = delete, background = colors.red) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
            }
        },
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

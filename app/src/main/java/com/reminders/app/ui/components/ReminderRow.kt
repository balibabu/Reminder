package com.reminders.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.data.Reminder
import com.reminders.app.data.Repeat
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.Formats
import com.reminders.app.ui.util.LocalIs24Hour
import com.reminders.app.ui.util.LocalNow
import java.time.ZoneId

private data class Pill(val label: String, val background: Color, val onClick: () -> Unit)

/** A ring that fills with a dot of the list's colour when ticked. */
@Composable
fun CompletionCircle(
    checked: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 22.dp,
) {
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "completion",
    )
    val ring by animateColorAsState(if (checked) color else AppTheme.colors.circleOutline, label = "ring")
    Canvas(modifier.size(size)) {
        val stroke = 1.6.dp.toPx()
        drawCircle(ring, radius = (this.size.minDimension - stroke) / 2f, style = Stroke(stroke))
        if (progress > 0.01f) {
            drawCircle(color, radius = (this.size.minDimension / 2f - 3.5.dp.toPx()) * progress)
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
    checked: Boolean = reminder.isCompleted,
    onDelete: (() -> Unit)? = null,
    onDetails: (() -> Unit)? = null,
    revealed: Boolean = false,
    onRevealedChange: (Boolean) -> Unit = {},
    listName: String? = null,
    leading: (@Composable () -> Unit)? = null,
) {
    val colors = AppTheme.colors
    val now = LocalNow.current
    val is24Hour = LocalIs24Hour.current
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    // Timed reminders show when they ring here; a date-only one keeps the date it was given.
    val zone = if (reminder.hasTime) ZoneId.systemDefault() else Formats.zone(reminder.zoneId)
    val dueText = reminder.dueAt?.let { Formats.dueText(it, reminder.hasTime, zone, now, is24Hour = is24Hour) }
    val overdue = !reminder.isCompleted && reminder.dueAt?.let { Formats.isOverdue(it, reminder.hasTime, now, zone) } == true
    val pills = listOfNotNull(
        onDetails?.let { Pill("Details", colors.actionButton, it) },
        onDelete?.let { Pill("Delete", colors.red, it) },
    )
    // While selecting, swipes are off: a stray one must not complete anything.
    val canSwipe = leading == null
    SwipeableRow(
        modifier = modifier,
        leftRevealWidth = (pills.size * 86 + 16).dp,
        revealed = revealed,
        onRevealedChange = onRevealedChange,
        onSwipeRight = if (canSwipe && !checked) onComplete else null,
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
                            onClick = {
                                onRevealedChange(false)
                                pill.onClick()
                            },
                            background = pill.background,
                            contentColor = if (pill.background == colors.red) Color.White else colors.textPrimary,
                        )
                    }
                }
            }
        },
        rightHint = { progress ->
            CompletionCircle(
                checked = progress >= 1f,
                color = listColor,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 16.dp)
                    .graphicsLayer {
                        alpha = progress
                        scaleX = 0.6f + 0.4f * progress
                        scaleY = 0.6f + 0.4f * progress
                    },
            )
        },
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(colors.background)
                .highlightClickable(
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Reminder title", reminder.title))
                        Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
                    },
                ) { if (revealed) onRevealedChange(false) else onClick() },
        ) {
            Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(start = 8.dp, end = 16.dp)) {
                // The touch area is larger than the circle drawn in it.
                Box(
                    Modifier
                        .padding(top = 3.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .then(if (leading == null) Modifier.clickable(onClick = onComplete, indication = null, interactionSource = null) else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    if (leading != null) leading() else CompletionCircle(checked, listColor)
                }
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f).padding(vertical = 11.dp)) {
                    Text(
                        reminder.title,
                        style = AppType.body,
                        color = if (reminder.isCompleted) colors.textSecondary else colors.textPrimary,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (reminder.notes.isNotBlank()) {
                        Text(
                            reminder.notes,
                            style = AppType.subheadline,
                            color = colors.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (dueText != null) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // The date rolls over when a repeating reminder moves on.
                            AnimatedContent(
                                targetState = dueText,
                                transitionSpec = {
                                    (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                                },
                                label = "due",
                            ) { text ->
                                Text(text, style = AppType.subheadline, color = if (overdue) colors.red else colors.textSecondary)
                            }
                            if (reminder.repeat != null) {
                                Spacer(Modifier.width(8.dp))
                                RepeatIcon(colors.textSecondary, size = 13.dp)
                                Spacer(Modifier.width(3.dp))
                                Text(Repeat.label(reminder.repeat), style = AppType.subheadline, color = colors.textSecondary)
                            }
                        }
                    }
                    if (listName != null) {
                        Text(listName, style = AppType.footnote, color = colors.textSecondary)
                    }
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

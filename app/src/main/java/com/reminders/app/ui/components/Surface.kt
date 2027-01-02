package com.reminders.app.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.theme.form
import kotlin.math.roundToInt

/** A tap target that turns grey while held, like a row on iOS. */
@Composable
fun Modifier.highlightClickable(enabled: Boolean = true, onLongClick: (() -> Unit)? = null, onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val alpha by animateFloatAsState(if (pressed) 1f else 0f, tween(if (pressed) 0 else 300), label = "press")
    val highlight = AppTheme.colors.highlight
    val click = if (onLongClick == null) {
        Modifier.clickable(enabled = enabled, onClick = onClick, indication = null, interactionSource = interaction)
    } else {
        Modifier.combinedClickable(enabled = enabled, onClick = onClick, onLongClick = onLongClick, indication = null, interactionSource = interaction)
    }
    return this
        .drawBehind { if (alpha > 0f) drawRect(highlight, alpha = alpha) }
        .then(click)
}

@Composable
fun Card(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    background: Color = AppTheme.colors.card,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(background),
        content = content,
    )
}

@Composable
fun RowDivider(modifier: Modifier = Modifier, startIndent: Dp = 0.dp, endIndent: Dp = 0.dp) {
    HorizontalDivider(
        modifier
            .fillMaxWidth()
            .padding(start = startIndent, end = endIndent),
        thickness = 0.6.dp,
        color = AppTheme.colors.divider,
    )
}

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        style = AppType.label,
        color = AppTheme.colors.textSecondary,
        modifier = modifier.padding(start = 36.dp, end = 32.dp, top = 22.dp, bottom = 6.dp),
    )
}

@Composable
fun IosSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = AppTheme.colors
    val progress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 600f),
        label = "switch",
    )
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    // The knob stretches while held, as on iOS.
    val knobWidth by animateDpAsState(if (pressed) 44.dp else 38.dp, label = "knob")
    val track = lerpColor(colors.toggleOff, colors.form.switchOn, progress.coerceIn(0f, 1f))
    val haptics = LocalHapticFeedback.current
    Box(
        modifier
            .size(64.dp, 28.dp)
            .clip(CircleShape)
            .background(track)
            .clickable(
                enabled = enabled,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(!checked)
                },
                indication = null,
                interactionSource = interaction,
            ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .padding(horizontal = 2.dp)
                .offset { IntOffset(((60.dp - knobWidth).toPx() * progress).roundToInt(), 0) }
                .size(knobWidth, 24.dp)
                .shadow(2.dp, CircleShape)
                .background(Color.White, CircleShape),
        )
    }
}

private fun lerpColor(from: Color, to: Color, fraction: Float): Color = Color(
    red = from.red + (to.red - from.red) * fraction,
    green = from.green + (to.green - from.green) * fraction,
    blue = from.blue + (to.blue - from.blue) * fraction,
    alpha = from.alpha + (to.alpha - from.alpha) * fraction,
)

@Composable
fun ToggleRow(
    title: String,
    subtitle: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: @Composable () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val colors = AppTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            // The row grows smoothly when the chosen date or time appears under the title.
            .animateContentSize()
            // Fixed iOS heights; text line heights can't be relied on for these.
            .heightIn(min = if (subtitle != null) 65.dp else 52.dp)
            .then(if (onClick != null) Modifier.highlightClickable(enabled = enabled, onClick = onClick) else Modifier)
            .padding(start = 18.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(18.dp))
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(title, style = AppType.formRow, color = if (enabled) colors.textPrimary else colors.textTertiary)
            if (subtitle != null) {
                Spacer(Modifier.height(2.dp))
                Text(subtitle, style = AppType.formDetail, color = colors.accent)
            }
        }
        IosSwitch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
fun ValueRow(
    title: String,
    value: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit,
    trailing: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier,
    showChevron: Boolean = true,
    valueColor: Color? = null,
) {
    val colors = AppTheme.colors
    Row(
        modifier
            .fillMaxWidth()
            .height(52.dp)
            .highlightClickable(onClick = onClick)
            .padding(start = 18.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(18.dp))
        Text(title, style = AppType.formRow, color = colors.textPrimary, modifier = Modifier.weight(1f))
        Text(
            value,
            style = AppType.formRow,
            color = valueColor ?: colors.form.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 180.dp),
        )
        if (trailing != null) {
            Spacer(Modifier.width(6.dp))
            trailing()
        }
        if (showChevron) {
            Spacer(Modifier.width(8.dp))
            ChevronIcon(colors.form.chevron, size = 16.dp, strokeWidth = 2.dp)
        }
    }
}

/** A rounded group of rows on the reminder sheet. */
@Composable
fun FormCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier.fillMaxWidth(), cornerRadius = 26.dp, background = AppTheme.colors.sheetCard, content = content)
}

/** A title above a group on the reminder sheet. */
@Composable
fun FormHeader(text: String) {
    Text(
        text,
        style = AppType.formHeader,
        color = AppTheme.colors.form.secondary,
        modifier = Modifier.padding(start = 32.dp, end = 32.dp, top = 25.dp, bottom = 11.5.dp),
    )
}

/** A separator inset from both edges: [start] 60 lines it up with the row titles. */
@Composable
fun FormDivider(start: Dp = 60.dp) {
    HorizontalDivider(
        modifier = Modifier.padding(start = start, end = 16.dp),
        thickness = 1.dp,
        color = AppTheme.colors.form.divider,
    )
}

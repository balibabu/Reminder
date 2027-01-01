package com.reminders.app.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

@Composable
fun Modifier.pressScale(interaction: MutableInteractionSource): Modifier {
    val pressed by interaction.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }
    LaunchedEffect(pressed) {
        if (pressed) {
            scale.animateTo(0.88f, spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessHigh))
        } else {
            scale.animateTo(1f, spring(dampingRatio = 0.38f, stiffness = Spring.StiffnessMediumLow))
        }
    }
    return graphicsLayer {
        scaleX = scale.value
        scaleY = scale.value
    }
}

@Composable
fun CircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    background: Color = AppTheme.colors.button,
    enabled: Boolean = true,
    outline: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    val tint = if (enabled) AppTheme.colors.textPrimary else AppTheme.colors.textTertiary
    val interaction = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalContentColor provides tint) {
        Box(
            modifier
                .size(size)
                .pressScale(interaction)
                .clip(CircleShape)
                .background(background)
                .then(if (outline) Modifier.border(1.dp, glassRim(), CircleShape) else Modifier)
                .clickable(enabled = enabled, onClick = onClick, indication = null, interactionSource = interaction),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

/** The lit edge of an iOS glass button: brightest at the top, faint at the sides. */
@Composable
private fun glassRim(): Brush {
    val edge = if (AppTheme.colors.isDark) Color.White else Color.Black
    val strength = if (AppTheme.colors.isDark) 1f else 0.4f
    return Brush.verticalGradient(
        listOf(edge.copy(alpha = 0.2f * strength), edge.copy(alpha = 0.04f * strength), edge.copy(alpha = 0.14f * strength)),
    )
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    background: Color = AppTheme.colors.button,
    contentColor: Color = AppTheme.colors.textPrimary,
) {
    val interaction = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Row(
            modifier
                .height(44.dp)
                .pressScale(interaction)
                .clip(RoundedCornerShape(22.dp))
                .background(background)
                .clickable(enabled = enabled, onClick = onClick, indication = null, interactionSource = interaction)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(text, style = AppType.body, color = if (enabled) contentColor else AppTheme.colors.textTertiary)
        }
    }
}

@Composable
fun PillActions(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    CompositionLocalProvider(LocalContentColor provides AppTheme.colors.textPrimary) {
        Row(
            modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AppTheme.colors.button)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
    }
}

@Composable
fun IconSlot(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 44.dp,
    content: @Composable BoxScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(width, 44.dp)
            .pressScale(interaction)
            .clickable(onClick = onClick, indication = null, interactionSource = interaction),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun ActionPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    background: Color = AppTheme.colors.actionButton,
    contentColor: Color = AppTheme.colors.textPrimary,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .height(36.dp)
            .pressScale(interaction)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(onClick = onClick, indication = null, interactionSource = interaction)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = AppType.subheadline, color = contentColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun Fab(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    val interaction = remember { MutableInteractionSource() }
    Box(
        modifier
            .size(size)
            .pressScale(interaction)
            .shadow(6.dp, CircleShape, clip = false, ambientColor = Color.Black.copy(alpha = 0.4f), spotColor = Color.Black.copy(alpha = 0.5f))
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick, indication = null, interactionSource = interaction),
        contentAlignment = Alignment.Center,
    ) {
        Icon(AppIcons.Plus, contentDescription = "New reminder", tint = Color.White, modifier = Modifier.size(30.dp))
    }
}

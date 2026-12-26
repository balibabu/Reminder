package com.reminders.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

@Composable
fun CircleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    background: Color = AppTheme.colors.button,
    enabled: Boolean = true,
    content: @Composable BoxScope.() -> Unit,
) {
    val tint = if (enabled) AppTheme.colors.textPrimary else AppTheme.colors.textTertiary
    CompositionLocalProvider(LocalContentColor provides tint) {
        Box(
            modifier
                .size(size)
                .clip(CircleShape)
                .background(background)
                .clickable(enabled = enabled, onClick = onClick, indication = null, interactionSource = null),
            contentAlignment = Alignment.Center,
            content = content,
        )
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    CompositionLocalProvider(LocalContentColor provides AppTheme.colors.textPrimary) {
        Row(
            modifier
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(AppTheme.colors.button)
                .clickable(enabled = enabled, onClick = onClick, indication = null, interactionSource = null)
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text, style = AppType.body, color = if (enabled) AppTheme.colors.textPrimary else AppTheme.colors.textTertiary)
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
    Box(
        modifier
            .size(width, 44.dp)
            .clickable(onClick = onClick, indication = null, interactionSource = null),
        contentAlignment = Alignment.Center,
        content = content,
    )
}

@Composable
fun Fab(
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
) {
    Box(
        modifier
            .size(size)
            .shadow(8.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick, indication = null, interactionSource = null),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
    }
}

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

class ActionMenuItem(
    val label: String,
    val onClick: () -> Unit,
    val subtitle: String? = null,
    val tint: Color? = null,
    val icon: (@Composable () -> Unit)? = null,
    val trailing: (@Composable () -> Unit)? = null,
    val dismissOnClick: Boolean = true,
)

@Composable
fun ActionMenu(
    items: List<ActionMenuItem>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 52.dp),
    width: Dp = 250.dp,
) {
    val colors = AppTheme.colors
    val offsetPx = with(LocalDensity.current) { IntOffset(offset.x.roundToPx(), offset.y.roundToPx()) }
    Popup(
        alignment = Alignment.TopEnd,
        offset = offsetPx,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        Column(
            modifier
                .width(width)
                .shadow(24.dp, RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
                .background(colors.menu)
                .padding(vertical = 8.dp),
        ) {
            items.forEach { item ->
                val tint = item.tint ?: colors.textPrimary
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(if (item.subtitle == null) 44.dp else 58.dp)
                        .clickable(
                            onClick = {
                                item.onClick()
                                if (item.dismissOnClick) onDismiss()
                            },
                            indication = null,
                            interactionSource = null,
                        )
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                        CompositionLocalProvider(LocalContentColor provides tint) {
                            item.icon?.invoke()
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.label, style = AppType.body, color = tint)
                        if (item.subtitle != null) {
                            Text(item.subtitle, style = AppType.subheadline, color = colors.textSecondary)
                        }
                    }
                    if (item.trailing != null) {
                        Spacer(Modifier.width(8.dp))
                        item.trailing.invoke()
                    }
                }
            }
        }
    }
}

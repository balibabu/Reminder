package com.reminders.app.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import kotlin.math.max

class ActionMenuItem(
    val label: String,
    val onClick: () -> Unit,
    val subtitle: String? = null,
    val tint: Color? = null,
    val icon: (@Composable () -> Unit)? = null,
    val trailing: (@Composable () -> Unit)? = null,
    val dismissOnClick: Boolean = true,
)

/** Empty space around the menu so the popup window doesn't cut off its shadow. */
private val ShadowRoom = 12.dp

/** Opens under its anchor, or above it when there isn't room below. */
private class MenuPosition(
    private val offset: IntOffset,
    private val room: Int,
    private val margin: Int,
    private val onFlip: (Boolean) -> Unit,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = (anchorBounds.right + offset.x + room - popupContentSize.width)
            .coerceIn(-room, max(-room, windowSize.width - popupContentSize.width + room))
        val below = anchorBounds.top + offset.y - room
        val flip = below + popupContentSize.height - room > windowSize.height - margin
        onFlip(flip)
        val y = if (flip) max(margin - room, anchorBounds.top - popupContentSize.height + room) else below
        return IntOffset(x, y)
    }
}

@Composable
fun ActionMenu(
    visible: Boolean,
    items: List<ActionMenuItem>,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 52.dp),
    width: Dp = 250.dp,
) {
    // Stays composed until the closing animation has finished, showing the last items.
    val state = remember { MutableTransitionState(false) }
    state.targetState = visible
    val last = remember { arrayOf(items) }
    if (visible) last[0] = items
    if (!state.currentState && !state.targetState) return

    val colors = AppTheme.colors
    var opensUp by remember { mutableStateOf(false) }
    val position = with(LocalDensity.current) {
        MenuPosition(
            IntOffset(offset.x.roundToPx(), offset.y.roundToPx()),
            ShadowRoom.roundToPx(),
            margin = 8.dp.roundToPx(),
        ) { opensUp = it }
    }
    val origin = TransformOrigin(0.85f, if (opensUp) 1f else 0f)
    val shape = RoundedCornerShape(20.dp)
    Popup(
        popupPositionProvider = position,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true),
    ) {
        AnimatedVisibility(
            visibleState = state,
            enter = fadeIn(tween(120)) +
                scaleIn(spring(dampingRatio = 0.75f, stiffness = 600f), initialScale = 0.5f, transformOrigin = origin),
            exit = fadeOut(tween(140)) + scaleOut(tween(140), targetScale = 0.8f, transformOrigin = origin),
        ) {
            Column(
                modifier
                    .padding(ShadowRoom)
                    .width(width)
                    .shadow(10.dp, shape)
                    .clip(shape)
                    .background(colors.menu)
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
            ) {
                last[0].forEachIndexed { index, item ->
                    val tint = item.tint ?: colors.textPrimary
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(if (item.subtitle == null) 46.dp else 58.dp)
                            .highlightClickable {
                                item.onClick()
                                if (item.dismissOnClick) onDismiss()
                            }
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
                            Text(item.label, style = AppType.body, color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (item.subtitle != null) {
                                Text(item.subtitle, style = AppType.subheadline, color = colors.textSecondary)
                            }
                        }
                        if (item.trailing != null) {
                            Spacer(Modifier.width(8.dp))
                            item.trailing.invoke()
                        }
                    }
                    if (index < last[0].lastIndex) RowDivider(startIndent = 56.dp)
                }
            }
        }
    }
}

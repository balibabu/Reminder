package com.reminders.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val SwipeSpring = spring<Float>(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)

/** How far across the row a rightward swipe has to go to count. */
private const val COMPLETE_AT = 0.3f

@Composable
fun SwipeableRow(
    modifier: Modifier = Modifier,
    leftRevealWidth: Dp = 0.dp,
    revealed: Boolean = false,
    onRevealedChange: (Boolean) -> Unit = {},
    onSwipeRight: (() -> Unit)? = null,
    leftActions: (@Composable BoxScope.() -> Unit)? = null,
    rightHint: (@Composable BoxScope.(progress: Float) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current
    val revealPx = if (leftActions == null) 0f else with(LocalDensity.current) { leftRevealWidth.toPx() }
    var widthPx by remember { mutableIntStateOf(1) }
    var armed by remember { mutableStateOf(false) }
    // Gesture callbacks must always see the latest row, not the one from the first composition.
    val swipeRight by rememberUpdatedState(onSwipeRight)
    val revealedChange by rememberUpdatedState(onRevealedChange)
    val isRevealed by rememberUpdatedState(revealed)
    // Draw what's behind the row only while it is uncovered, so it never shows through a fading row.
    val showLeft by remember { derivedStateOf { offsetX.value < -0.5f } }
    val showRight by remember { derivedStateOf { offsetX.value > 0.5f } }

    LaunchedEffect(revealed, revealPx) {
        offsetX.animateTo(if (revealed) -revealPx else 0f, SwipeSpring)
    }

    Box(modifier) {
        if (showLeft && leftActions != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = (-offsetX.value / (revealPx * 0.6f)).coerceIn(0f, 1f) },
                content = leftActions,
            )
        }
        if (showRight && rightHint != null) {
            Box(Modifier.matchParentSize()) {
                rightHint((offsetX.value / (widthPx * COMPLETE_AT)).coerceIn(0f, 1f))
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width }
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .draggable(
                    orientation = Orientation.Horizontal,
                    enabled = revealPx > 0f || onSwipeRight != null,
                    state = rememberDraggableState { delta ->
                        scope.launch {
                            val x = offsetX.value
                            // Past the buttons the row drags with resistance.
                            val step = if (x < -revealPx && delta < 0f) delta * 0.25f else delta
                            val min = if (revealPx > 0f) -widthPx * 0.9f else 0f
                            val max = if (swipeRight != null) widthPx * 0.6f else 0f
                            val next = (x + step).coerceIn(min, max)
                            offsetX.snapTo(next)
                            val nowArmed = swipeRight != null && next > widthPx * COMPLETE_AT
                            if (nowArmed && !armed) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            armed = nowArmed
                        }
                    },
                    onDragStopped = { velocity ->
                        val x = offsetX.value
                        armed = false
                        if (x < 0f) {
                            val open = revealPx > 0f && (velocity < -900f || (-x > revealPx / 2f && velocity < 900f))
                            // Keep the caller's "which row is open" in step in both directions.
                            if (open != isRevealed) revealedChange(open)
                            offsetX.animateTo(if (open) -revealPx else 0f, SwipeSpring)
                        } else {
                            val action = swipeRight
                            val far = x > widthPx * COMPLETE_AT || (velocity > 1800f && x > widthPx * 0.12f)
                            if (action != null && far && velocity > -900f) action()
                            if (isRevealed) revealedChange(false)
                            // Always spring back: a repeating reminder stays in the list after completing.
                            offsetX.animateTo(0f, SwipeSpring)
                        }
                    },
                ),
        ) {
            content()
        }
    }
}

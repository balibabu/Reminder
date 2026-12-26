package com.reminders.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SwipeableRow(
    modifier: Modifier = Modifier,
    leftRevealWidth: Dp = 0.dp,
    revealed: Boolean = false,
    onRevealedChange: (Boolean) -> Unit = {},
    onSwipeRight: (() -> Unit)? = null,
    resetKey: Any? = null,
    leftActions: (@Composable BoxScope.() -> Unit)? = null,
    rightHint: (@Composable BoxScope.(progress: Float) -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val offsetX = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val revealPx = if (leftActions == null) 0f else with(density) { leftRevealWidth.toPx() }
    var widthPx by remember { mutableIntStateOf(1) }

    LaunchedEffect(revealed, resetKey) {
        if (revealed && revealPx > 0f) offsetX.animateTo(-revealPx) else offsetX.animateTo(0f)
    }

    fun settle() {
        scope.launch {
            val x = offsetX.value
            when {
                x < 0f -> {
                    val open = -x >= revealPx / 2f && revealPx > 0f
                    if (open) onRevealedChange(true)
                    offsetX.animateTo(if (open) -revealPx else 0f)
                }
                x > 0f && onSwipeRight != null -> {
                    if (x >= widthPx * 0.3f) {
                        offsetX.animateTo(widthPx.toFloat())
                        onSwipeRight()
                    } else {
                        offsetX.animateTo(0f)
                    }
                }
                else -> offsetX.animateTo(0f)
            }
        }
    }

    BoxWithConstraints(modifier) {
        Box(Modifier.matchParentSize()) {
            leftActions?.invoke(this)
            if (rightHint != null) {
                val progress = (offsetX.value / (widthPx * 0.3f)).coerceIn(0f, 1f)
                rightHint(progress)
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width }
                .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                .pointerInput(revealPx, onSwipeRight != null) {
                    detectHorizontalDragGestures(
                        onDragEnd = { settle() },
                        onDragCancel = { settle() },
                    ) { change, delta ->
                        change.consume()
                        val max = if (onSwipeRight != null) widthPx.toFloat() else 0f
                        val target = (offsetX.value + delta).coerceIn(-revealPx, max)
                        scope.launch { offsetX.snapTo(target) }
                    }
                },
        ) {
            content()
        }
    }
}

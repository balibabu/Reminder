package com.reminders.app.ui.reminder

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.calculateTargetValue
import androidx.compose.animation.core.spring
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.theme.form
import com.reminders.app.ui.util.LocalIs24Hour
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import java.time.LocalTime
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

// The wheel is a drum seen from the front. These are measured from the iOS picker.
private val WheelHeight = 216.dp
private val Spacing = 32.dp
private val Radius = 86.dp
private const val STEP = 0.375f // radians between neighbouring numbers
private const val HALF_PI = 1.5707964f

private enum class Slot { HOUR, MINUTE }

@Composable
fun TimeControls(time: LocalTime?, onChange: (LocalTime) -> Unit, modifier: Modifier = Modifier) {
    if (time == null) return
    val colors = AppTheme.colors
    val is24Hour = LocalIs24Hour.current
    // Five-minute steps as on iOS. An exact minute that was typed or saved stays on the wheel too.
    var typedMinute by remember { mutableStateOf(time.minute) }
    val minutes = ((0..55 step 5) + typedMinute + time.minute).distinct().sorted()
    var editing by remember { mutableStateOf<Slot?>(null) }
    val hourLabel = { hour: Int ->
        if (is24Hour) hour.toString().padStart(2, '0') else ((hour + 11) % 12 + 1).toString()
    }

    fun type(slot: Slot, text: String) {
        val typed = text.toIntOrNull() ?: return
        onChange(
            when {
                slot == Slot.MINUTE -> time.withMinute(typed.coerceIn(0, 59).also { typedMinute = it })
                is24Hour -> time.withHour(typed.coerceIn(0, 23))
                else -> time.withHour(typed.coerceIn(1, 12) % 12 + if (time.hour >= 12) 12 else 0)
            },
        )
    }

    Box(modifier.fillMaxWidth().height(WheelHeight).clipToBounds(), contentAlignment = Alignment.Center) {
        // The pill that marks the chosen row.
        Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(34.dp).background(colors.form.band, CircleShape))
        // All 24 hours go round, so spinning past 11 turns AM into PM, as on iOS.
        Wheel(
            count = 24,
            selected = time.hour,
            label = hourLabel,
            name = "Hour",
            onSelect = { onChange(time.withHour(it)) },
            onTapSelected = { editing = Slot.HOUR },
            textAlign = TextAlign.End,
            modifier = Modifier.offset(x = if (is24Hour) (-56).dp else (-93.5).dp).width(100.dp),
            endPadding = 16,
        )
        key(minutes) {
            Wheel(
                count = minutes.size,
                selected = minutes.indexOf(time.minute),
                label = { minutes[it].toString().padStart(2, '0') },
                name = "Minute",
                onSelect = { onChange(time.withMinute(minutes[it])) },
                onTapSelected = { editing = Slot.MINUTE },
                modifier = Modifier.offset(x = if (is24Hour) 38.dp else (-4).dp).width(84.dp),
            )
        }
        if (!is24Hour) {
            Wheel(
                count = 2,
                selected = time.hour / 12,
                label = { if (it == 0) "AM" else "PM" },
                name = "AM or PM",
                loop = false,
                onSelect = { onChange(time.withHour(time.hour % 12 + it * 12)) },
                modifier = Modifier.offset(x = 58.dp).width(60.dp),
            )
        }
        // Tapping the chosen number types an exact value over it.
        editing?.let { slot ->
            key(slot) {
                TypeBox(
                    current = if (slot == Slot.MINUTE) time.minute.toString().padStart(2, '0') else hourLabel(time.hour),
                    onType = { type(slot, it) },
                    onDone = { if (editing == slot) editing = null },
                    modifier = Modifier.offset(
                        x = when {
                            slot == Slot.HOUR -> if (is24Hour) (-36).dp else (-76).dp
                            else -> if (is24Hour) 38.dp else (-4).dp
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun Wheel(
    count: Int,
    selected: Int,
    label: (Int) -> String,
    name: String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    loop: Boolean = true,
    onTapSelected: () -> Unit = {},
    textAlign: TextAlign = TextAlign.Center,
    endPadding: Int = 0,
) {
    val colors = AppTheme.colors
    val itemPx = with(LocalDensity.current) { Spacing.toPx() }
    val radiusPx = with(LocalDensity.current) { Radius.toPx() }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val decay = rememberSplineBasedDecay<Float>()
    // Scroll position in pixels: number n rests at n * itemPx.
    val position = remember { Animatable(selected * itemPx) }
    // True while a finger or a fling is moving this wheel.
    var busy by remember { mutableStateOf(false) }
    val center by remember(itemPx) { derivedStateOf { (position.value / itemPx).roundToInt() } }
    val report by rememberUpdatedState(onSelect)

    fun valueAt(index: Int) = if (loop) index.mod(count) else index.coerceIn(0, count - 1)

    suspend fun settle(index: Int, velocity: Float) {
        position.animateTo(index * itemPx, spring(dampingRatio = 1f, stiffness = 90f), initialVelocity = velocity)
        report(valueAt(index))
        busy = false
    }

    LaunchedEffect(Unit) {
        snapshotFlow { center }.drop(1).collect {
            if (busy) {
                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                report(valueAt(it))
            }
        }
    }
    // Follow changes made elsewhere: another wheel, or typing.
    LaunchedEffect(selected) {
        if (busy) return@LaunchedEffect
        val here = (position.value / itemPx).roundToInt()
        var steps = selected - valueAt(here)
        if (loop) steps = steps.mod(count).let { if (it > count / 2) it - count else it }
        val target = (here + steps) * itemPx
        // No motion when the number shown stays the same (the hour, after AM/PM is switched).
        if (label(selected) == label(valueAt(here))) {
            position.snapTo(target)
        } else {
            position.animateTo(target, spring(stiffness = Spring.StiffnessMediumLow))
        }
    }

    val drag = rememberDraggableState { delta ->
        scope.launch {
            var next = position.value - delta
            // A wheel that doesn't go round resists past its ends.
            if (!loop && (next < 0f || next > (count - 1) * itemPx)) next = position.value - delta * 0.3f
            position.snapTo(next)
        }
    }

    Box(
        modifier
            .fillMaxHeight()
            .draggable(
                state = drag,
                orientation = Orientation.Vertical,
                startDragImmediately = position.isRunning,
                onDragStarted = {
                    busy = true
                    position.stop()
                },
                onDragStopped = { velocity ->
                    var index = (decay.calculateTargetValue(position.value, -velocity) / itemPx).roundToInt()
                    if (!loop) index = index.coerceIn(0, count - 1)
                    settle(index, -velocity)
                },
            )
            .semantics {
                contentDescription = name
                stateDescription = label(selected)
            },
    ) {
        for (index in center - 4..center + 4) {
            if (!loop && index !in 0 until count) continue
            key(index) {
                Text(
                    label(valueAt(index)),
                    style = AppType.wheel,
                    color = colors.textPrimary,
                    textAlign = textAlign,
                    maxLines = 1,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .padding(end = endPadding.dp)
                        // Each number moves, flattens and fades as it turns away round the drum.
                        .graphicsLayer {
                            val turns = index - position.value / itemPx
                            val angle = (turns * STEP).coerceIn(-HALF_PI, HALF_PI)
                            val away = abs(turns)
                            translationY = radiusPx * sin(angle)
                            val lens = 1f - 0.13f * min(away, 1f)
                            scaleX = lens
                            scaleY = lens * cos(angle)
                            alpha = when {
                                away >= HALF_PI / STEP -> 0f
                                away < 1f -> 0.94f - 0.52f * away
                                else -> max(0.42f - 0.07f * (away - 1f), 0f)
                            }
                        }
                        .clickable(indication = null, interactionSource = null) {
                            if (index == center) {
                                onTapSelected()
                            } else {
                                scope.launch {
                                    busy = true
                                    settle(index, 0f)
                                }
                            }
                        },
                )
            }
        }
    }
}

@Composable
private fun TypeBox(current: String, onType: (String) -> Unit, onDone: () -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    var buffer by remember { mutableStateOf("") }
    var hadFocus by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(Unit) { focus.requestFocus() }
    BasicTextField(
        value = buffer,
        // Applied as typed, so tapping Done on the sheet can't throw it away.
        onValueChange = {
            buffer = it.filter(Char::isDigit).takeLast(2)
            onType(buffer)
        },
        modifier = modifier
            .width(52.dp)
            .height(34.dp)
            .background(colors.form.band)
            .focusRequester(focus)
            .onFocusChanged { if (it.isFocused) hadFocus = true else if (hadFocus) onDone() },
        textStyle = AppType.wheel.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
        singleLine = true,
        cursorBrush = SolidColor(colors.accent),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = {
            onDone()
            keyboard?.hide()
        }),
        decorationBox = { inner ->
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (buffer.isEmpty()) Text(current, style = AppType.wheel, color = colors.textTertiary)
                inner()
            }
        },
    )
}

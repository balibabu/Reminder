package com.reminders.app.ui.reminder

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.ChevronDirection
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.LocalIs24Hour
import java.time.LocalTime

private enum class Slot { HOUR, MINUTE }

@Composable
fun TimeControls(time: LocalTime?, onChange: (LocalTime) -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    if (time == null) return
    val is24Hour = LocalIs24Hour.current
    val haptics = LocalHapticFeedback.current
    val pm = time.hour >= 12
    var editing by remember { mutableStateOf<Slot?>(null) }
    var buffer by remember { mutableStateOf("") }

    fun finish() {
        editing = null
        buffer = ""
    }

    // Typed digits apply at once, so tapping Done on the sheet can't throw them away.
    fun type(slot: Slot, text: String) {
        buffer = text
        val typed = text.toIntOrNull() ?: return
        onChange(
            when {
                slot == Slot.MINUTE -> time.withMinute(typed.coerceIn(0, 59))
                is24Hour -> time.withHour(typed.coerceIn(0, 23))
                else -> time.withHour(typed.coerceIn(1, 12) % 12 + if (pm) 12 else 0)
            },
        )
    }

    fun step(slot: Slot, delta: Int) {
        finish()
        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onChange(
            when {
                slot == Slot.MINUTE -> time.withMinute((time.minute + 60 + delta) % 60)
                is24Hour -> time.withHour((time.hour + 24 + delta) % 24)
                else -> time.withHour((time.hour % 12 + 12 + delta) % 12 + if (pm) 12 else 0)
            },
        )
    }

    fun switchPeriod(toPm: Boolean) {
        finish()
        onChange(time.withHour(time.hour % 12 + if (toPm) 12 else 0))
    }

    fun edit(slot: Slot) {
        editing = slot
        buffer = ""
    }

    Row(
        modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        ValueBox(
            value = if (is24Hour) time.hour.toString().padStart(2, '0') else ((time.hour + 11) % 12 + 1).toString(),
            position = time.hour,
            editing = editing == Slot.HOUR,
            buffer = buffer,
            onEdit = { edit(Slot.HOUR) },
            onType = { type(Slot.HOUR, it) },
            onDone = { if (editing == Slot.HOUR) finish() },
            onStep = { step(Slot.HOUR, it) },
            longStep = 1,
        )
        Text(":", style = AppType.timeValue, color = colors.textPrimary, modifier = Modifier.padding(horizontal = 10.dp))
        ValueBox(
            value = time.minute.toString().padStart(2, '0'),
            position = time.minute,
            editing = editing == Slot.MINUTE,
            buffer = buffer,
            onEdit = { edit(Slot.MINUTE) },
            onType = { type(Slot.MINUTE, it) },
            onDone = { if (editing == Slot.MINUTE) finish() },
            onStep = { step(Slot.MINUTE, it) },
            longStep = 5,
        )
        if (!is24Hour) {
            Spacer(Modifier.width(24.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PeriodLabel("AM", selected = !pm, onClick = { switchPeriod(false) })
                Spacer(Modifier.height(4.dp))
                PeriodLabel("PM", selected = pm, onClick = { switchPeriod(true) })
            }
        }
    }
}

@Composable
private fun ValueBox(
    value: String,
    position: Int,
    editing: Boolean,
    buffer: String,
    onEdit: () -> Unit,
    onType: (String) -> Unit,
    onDone: () -> Unit,
    onStep: (Int) -> Unit,
    longStep: Int,
) {
    val colors = AppTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        StepArrow(ChevronDirection.UP, onClick = { onStep(1) }, onLongClick = { onStep(longStep) })
        Box(
            Modifier
                .width(72.dp)
                .height(44.dp)
                .background(colors.field, RoundedCornerShape(10.dp))
                .then(if (editing) Modifier else Modifier.clickable(onClick = onEdit)),
            contentAlignment = Alignment.Center,
        ) {
            if (editing) {
                val focus = remember { FocusRequester() }
                val keyboard = LocalSoftwareKeyboardController.current
                var hadFocus by remember { mutableStateOf(false) }
                LaunchedEffect(Unit) { focus.requestFocus() }
                BasicTextField(
                    value = buffer,
                    onValueChange = { onType(it.filter(Char::isDigit).takeLast(2)) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focus)
                        .onFocusChanged {
                            if (it.isFocused) hadFocus = true else if (hadFocus) onDone()
                        },
                    textStyle = AppType.timeValue.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
                    singleLine = true,
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        onDone()
                        keyboard?.hide()
                    }),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            if (buffer.isEmpty()) Text(value, style = AppType.timeValue, color = colors.textTertiary)
                            inner()
                        }
                    },
                )
            } else {
                // Digits roll up or down, like an iOS picker wheel.
                AnimatedContent(
                    targetState = position to value,
                    transitionSpec = {
                        val way = if (targetState.first > initialState.first) 1 else -1
                        (slideInVertically { it * way } + fadeIn()) togetherWith (slideOutVertically { -it * way } + fadeOut())
                    },
                    label = "digits",
                ) { (_, text) ->
                    Text(text, style = AppType.timeValue, color = colors.textPrimary, fontWeight = FontWeight.Medium)
                }
            }
        }
        StepArrow(ChevronDirection.DOWN, onClick = { onStep(-1) }, onLongClick = { onStep(-longStep) })
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StepArrow(direction: ChevronDirection, onClick: () -> Unit, onLongClick: () -> Unit) {
    Box(
        Modifier
            .width(56.dp)
            .height(32.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center,
    ) {
        ChevronIcon(AppTheme.colors.textSecondary, direction = direction, size = 20.dp, strokeWidth = 2.2.dp)
    }
}

@Composable
private fun PeriodLabel(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val fill by animateColorAsState(if (selected) colors.field else colors.sheetCard, label = "period")
    Box(
        Modifier
            .width(56.dp)
            .height(32.dp)
            .background(fill, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = AppType.body,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colors.textPrimary else colors.textTertiary,
        )
    }
}

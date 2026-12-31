package com.reminders.app.ui.reminder

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.reminders.app.data.Repeat
import com.reminders.app.ui.components.ChevronDirection
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.PillButton
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

@Composable
fun RepeatCustomDialog(
    initial: Pair<String, Int>?,
    onDismiss: () -> Unit,
    onConfirm: (unit: String, interval: Int) -> Unit,
) {
    val colors = AppTheme.colors
    var unit by rememberSaveable { mutableStateOf(initial?.first ?: Repeat.WEEKLY) }
    var interval by rememberSaveable { mutableStateOf(initial?.second ?: 1) }
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val appear = remember { Animatable(0f) }
        LaunchedEffect(Unit) { appear.animateTo(1f, spring(dampingRatio = 0.85f, stiffness = 500f)) }
        Column(
            Modifier
                .padding(24.dp)
                .graphicsLayer {
                    val scale = 0.9f + 0.1f * appear.value
                    scaleX = scale
                    scaleY = scale
                    alpha = appear.value.coerceIn(0f, 1f)
                }
                .clip(RoundedCornerShape(24.dp))
                .background(colors.sheetCard)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("Custom Repeat", style = AppType.title3, color = colors.textPrimary)
            Spacer(Modifier.height(20.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                IntervalStepper(interval, onChange = { interval = it })
                Spacer(Modifier.width(20.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Repeat.units.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { (value, name) ->
                                UnitOption(name, selected = unit == value, onClick = { unit = value })
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth()) {
                PillButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(12.dp))
                PillButton("OK", onClick = { onConfirm(unit, interval) }, modifier = Modifier.weight(1f), background = colors.accent)
            }
        }
    }
}

@Composable
private fun UnitOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val fill by animateColorAsState(if (selected) colors.accent.copy(alpha = 0.22f) else colors.field, label = "unit")
    Box(
        Modifier
            .width(76.dp)
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(fill)
            .border(1.dp, if (selected) colors.accent else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = AppType.subheadline,
            color = if (selected) colors.accent else colors.textPrimary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun IntervalStepper(value: Int, onChange: (Int) -> Unit) {
    val colors = AppTheme.colors
    var editing by remember { mutableStateOf(false) }
    var buffer by remember { mutableStateOf("") }

    fun finish() {
        editing = false
        buffer = ""
    }

    fun step(delta: Int) {
        finish()
        onChange((value + delta).coerceIn(1, 999))
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        StepArrow(ChevronDirection.UP, onClick = { step(1) })
        Box(
            Modifier
                .width(84.dp)
                .height(48.dp)
                .background(colors.field, RoundedCornerShape(10.dp))
                .then(if (editing) Modifier else Modifier.clickable {
                    editing = true
                    buffer = ""
                }),
            contentAlignment = Alignment.Center,
        ) {
            if (editing) {
                val focus = remember { FocusRequester() }
                val keyboard = LocalSoftwareKeyboardController.current
                LaunchedEffect(Unit) { focus.requestFocus() }
                BasicTextField(
                    value = buffer,
                    // Applied as typed, so pressing OK can't lose the number.
                    onValueChange = { text ->
                        buffer = text.filter(Char::isDigit).take(3)
                        buffer.toIntOrNull()?.let { onChange(it.coerceIn(1, 999)) }
                    },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    textStyle = AppType.timeValue.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
                    singleLine = true,
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        finish()
                        keyboard?.hide()
                    }),
                    decorationBox = { inner ->
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            if (buffer.isEmpty()) Text(value.toString(), style = AppType.timeValue, color = colors.textTertiary)
                            inner()
                        }
                    },
                )
            } else {
                Text(value.toString(), style = AppType.timeValue, color = colors.textPrimary, fontWeight = FontWeight.Medium)
            }
        }
        StepArrow(ChevronDirection.DOWN, onClick = { step(-1) })
    }
}

@Composable
private fun StepArrow(direction: ChevronDirection, onClick: () -> Unit) {
    Box(
        Modifier
            .width(64.dp)
            .height(32.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        ChevronIcon(AppTheme.colors.textSecondary, direction = direction, size = 20.dp, strokeWidth = 2.2.dp)
    }
}

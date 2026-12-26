package com.reminders.app.ui.reminder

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import java.time.LocalTime

private enum class Slot { HOUR, MINUTE }

@Composable
fun TimeControls(time: LocalTime?, onChange: (LocalTime) -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    if (time == null) return
    val pm = time.hour >= 12
    var editing by remember { mutableStateOf<Slot?>(null) }
    var buffer by remember { mutableStateOf("") }

    fun commit(): LocalTime {
        val slot = editing ?: return time
        val typed = buffer.toIntOrNull()
        editing = null
        buffer = ""
        val updated = when {
            typed == null -> time
            slot == Slot.HOUR -> time.withHour(typed.coerceIn(1, 12) % 12 + if (pm) 12 else 0)
            else -> time.withMinute(typed.coerceIn(0, 59))
        }
        if (updated != time) onChange(updated)
        return updated
    }

    fun step(base: LocalTime, slot: Slot, delta: Int) {
        val updated = when (slot) {
            Slot.HOUR -> base.withHour((base.hour % 12 + 12 + delta) % 12 + if (base.hour >= 12) 12 else 0)
            Slot.MINUTE -> base.withMinute((base.minute + 60 + delta) % 60)
        }
        onChange(updated)
    }

    fun switchPeriod(toPm: Boolean) {
        val base = commit()
        val hour12 = base.hour % 12
        onChange(base.withHour(hour12 + if (toPm) 12 else 0))
    }

    Row(
        modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        ValueBox(
            value = ((time.hour + 11) % 12 + 1).toString(),
            editing = editing == Slot.HOUR,
            buffer = buffer,
            onEdit = { commit(); editing = Slot.HOUR; buffer = "" },
            onBuffer = { buffer = it },
            onCommit = { commit() },
            onStep = { delta -> step(commit(), Slot.HOUR, delta) },
            longStep = 1,
        )
        Text(":", style = AppType.timeValue, color = colors.textPrimary, modifier = Modifier.padding(horizontal = 10.dp))
        ValueBox(
            value = time.minute.toString().padStart(2, '0'),
            editing = editing == Slot.MINUTE,
            buffer = buffer,
            onEdit = { commit(); editing = Slot.MINUTE; buffer = "" },
            onBuffer = { buffer = it },
            onCommit = { commit() },
            onStep = { delta -> step(commit(), Slot.MINUTE, delta) },
            longStep = 5,
        )
        Spacer(Modifier.width(24.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PeriodLabel("AM", selected = !pm, onClick = { switchPeriod(false) })
            Spacer(Modifier.height(4.dp))
            PeriodLabel("PM", selected = pm, onClick = { switchPeriod(true) })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ValueBox(
    value: String,
    editing: Boolean,
    buffer: String,
    onEdit: () -> Unit,
    onBuffer: (String) -> Unit,
    onCommit: () -> Unit,
    onStep: (Int) -> Unit,
    longStep: Int,
) {
    val colors = AppTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        StepArrow(Icons.Default.KeyboardArrowUp, onClick = { onStep(1) }, onLongClick = { onStep(longStep) })
        Box(
            Modifier
                .width(72.dp)
                .height(40.dp)
                .background(colors.field, RoundedCornerShape(8.dp))
                .then(if (editing) Modifier else Modifier.clickable(onClick = onEdit)),
            contentAlignment = Alignment.Center,
        ) {
            if (editing) {
                val focus = remember { FocusRequester() }
                val keyboard = LocalSoftwareKeyboardController.current
                LaunchedEffect(Unit) { focus.requestFocus() }
                BasicTextField(
                    value = buffer,
                    onValueChange = { onBuffer(it.filter(Char::isDigit).take(2)) },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    textStyle = AppType.timeValue.copy(color = colors.textPrimary, textAlign = TextAlign.Center),
                    singleLine = true,
                    cursorBrush = SolidColor(colors.accent),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        onCommit()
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
                Text(value, style = AppType.timeValue, color = colors.textPrimary, fontWeight = FontWeight.Medium)
            }
        }
        StepArrow(Icons.Default.KeyboardArrowDown, onClick = { onStep(-1) }, onLongClick = { onStep(-longStep) })
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StepArrow(icon: ImageVector, onClick: () -> Unit, onLongClick: () -> Unit) {
    Box(
        Modifier
            .width(56.dp)
            .height(30.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = AppTheme.colors.textSecondary, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun PeriodLabel(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(
        Modifier
            .width(56.dp)
            .height(32.dp)
            .background(if (selected) colors.field else colors.sheetCard, RoundedCornerShape(8.dp))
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

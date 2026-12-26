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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import java.time.LocalTime

@Composable
fun TimeControls(time: LocalTime?, onChange: (LocalTime) -> Unit, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    if (time == null) return
    val pm = time.hour >= 12
    Row(
        modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        StepSpinner(
            value = ((time.hour + 11) % 12 + 1).toString(),
            onStep = { onChange(time.plusHours(it.toLong())) },
            longStep = 1,
        )
        Text(":", style = AppType.timeValue, color = colors.textPrimary, modifier = Modifier.padding(horizontal = 10.dp))
        StepSpinner(
            value = time.minute.toString().padStart(2, '0'),
            onStep = { onChange(time.plusMinutes(it.toLong())) },
            longStep = 5,
        )
        Spacer(Modifier.width(24.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            PeriodLabel("AM", selected = !pm, onClick = { if (pm) onChange(time.minusHours(12)) })
            Spacer(Modifier.height(4.dp))
            PeriodLabel("PM", selected = pm, onClick = { if (!pm) onChange(time.plusHours(12)) })
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StepSpinner(value: String, onStep: (Int) -> Unit, longStep: Int) {
    val colors = AppTheme.colors
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        StepArrow(Icons.Default.KeyboardArrowUp, onClick = { onStep(1) }, onLongClick = { onStep(longStep) })
        Box(
            Modifier
                .width(68.dp)
                .height(40.dp)
                .background(colors.field, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(value, style = AppType.timeValue, color = colors.textPrimary, fontWeight = FontWeight.Medium)
        }
        StepArrow(Icons.Default.KeyboardArrowDown, onClick = { onStep(-1) }, onLongClick = { onStep(-longStep) })
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun StepArrow(icon: ImageVector, onClick: () -> Unit, onLongClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(
        Modifier
            .width(56.dp)
            .height(30.dp)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(26.dp))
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

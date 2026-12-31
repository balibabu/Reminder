package com.reminders.app.ui.listdetail

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.scale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.CheckMark
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

@Composable
fun SelectionCircle(selected: Boolean, color: Color, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val fill by animateColorAsState(if (selected) colors.accent else colors.circleOutline.copy(alpha = 0.6f), label = "select")
    val tick by animateFloatAsState(if (selected) 1f else 0f, spring(dampingRatio = 0.6f), label = "tick")
    Box(
        Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(fill)
            .clickable(onClick = onClick, indication = null, interactionSource = null),
        contentAlignment = Alignment.Center,
    ) {
        if (tick > 0.01f) CheckMark(Color.White, modifier = Modifier.scale(tick), size = 12.dp)
    }
}

@Composable
fun SelectionBar(count: Int, onDelete: () -> Unit, onComplete: () -> Unit) {
    val colors = AppTheme.colors
    val enabled = count > 0
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.card)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Delete",
            style = AppType.body,
            color = if (enabled) colors.red else colors.textTertiary,
            modifier = Modifier.clickable(enabled = enabled, onClick = onDelete, indication = null, interactionSource = null).padding(8.dp),
        )
        Spacer(Modifier.weight(1f))
        Text(
            if (count == 0) "Select reminders" else "$count selected",
            style = AppType.subheadline,
            color = colors.textSecondary,
        )
        Spacer(Modifier.weight(1f))
        Text(
            "Complete",
            style = AppType.body,
            color = if (enabled) colors.accent else colors.textTertiary,
            modifier = Modifier.clickable(enabled = enabled, onClick = onComplete, indication = null, interactionSource = null).padding(8.dp),
        )
    }
}

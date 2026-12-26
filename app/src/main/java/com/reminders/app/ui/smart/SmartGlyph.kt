package com.reminders.app.ui.smart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.ClockIcon

@Composable
fun SmartGlyph(kind: SmartKind, size: Dp, modifier: Modifier = Modifier) {
    val icon: ImageVector? = when (kind) {
        SmartKind.TODAY -> Icons.Default.DateRange
        SmartKind.SCHEDULED -> null
        SmartKind.ALL -> Icons.Default.List
        SmartKind.COMPLETED -> Icons.Default.CheckCircle
    }
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size / 4))
            .background(kind.color.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = kind.color, modifier = Modifier.size(size * 0.56f))
        } else {
            ClockIcon(kind.color, size = size * 0.56f)
        }
    }
}

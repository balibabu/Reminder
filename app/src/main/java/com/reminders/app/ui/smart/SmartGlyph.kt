package com.reminders.app.ui.smart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.theme.AppFonts
import com.reminders.app.ui.util.LocalNow
import java.time.Instant
import java.time.ZoneId

/** A solid colour disc with a white symbol. The Today one carries today's date. */
@Composable
fun SmartGlyph(kind: SmartKind, size: Dp, modifier: Modifier = Modifier) {
    val icon = when (kind) {
        SmartKind.TODAY -> AppIcons.CalendarBlank
        SmartKind.SCHEDULED -> AppIcons.CalendarDots
        SmartKind.ALL -> AppIcons.Tray
        SmartKind.COMPLETED -> AppIcons.Check
    }
    Box(modifier.size(size).clip(CircleShape).background(kind.color), contentAlignment = Alignment.Center) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.64f))
        if (kind == SmartKind.TODAY) {
            val day = Instant.ofEpochMilli(LocalNow.current).atZone(ZoneId.systemDefault()).dayOfMonth
            // Sized from the disc, so a large system font can't push it out of the calendar.
            val fontSize = with(LocalDensity.current) { (size * 0.27f).toSp() }
            Text(
                day.toString(),
                color = Color.White,
                fontFamily = AppFonts.inter,
                fontWeight = FontWeight.Bold,
                fontSize = fontSize,
                lineHeight = fontSize,
                modifier = Modifier.offset(y = size * 0.07f),
            )
        }
    }
}

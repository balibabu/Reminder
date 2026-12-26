package com.reminders.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

@Composable
fun ConfirmDialog(
    title: String,
    message: String?,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    destructive: Boolean = true,
) {
    val colors = AppTheme.colors
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .width(280.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.menu),
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(title, style = AppType.headline, color = colors.textPrimary, textAlign = TextAlign.Center)
                if (!message.isNullOrBlank()) {
                    Text(
                        message,
                        style = AppType.footnote,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 6.dp),
                    )
                }
            }
            Row(Modifier.fillMaxWidth().height(44.dp)) {
                Box(
                    Modifier.weight(1f).fillMaxHeight().clickable(onClick = onDismiss, indication = null, interactionSource = null),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Cancel", style = AppType.body, color = colors.accent)
                }
                VerticalDivider(thickness = 1.dp, color = colors.divider)
                Box(
                    Modifier.weight(1f).fillMaxHeight().clickable(onClick = onConfirm, indication = null, interactionSource = null),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(confirmText, style = AppType.body, color = if (destructive) colors.red else colors.accent)
                }
            }
        }
    }
}

package com.reminders.app.ui.setup

import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.PillButton
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType

@Composable
fun ReliabilityBanner(
    state: ReliabilityState,
    manufacturerHint: String?,
    onRequestNotifications: () -> Unit,
    onOpenExactAlarms: () -> Unit,
    onOpenBattery: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.allGranted) return
    val colors = AppTheme.colors
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.card)
            .padding(vertical = 12.dp),
    ) {
        Text(
            "Finish setup so reminders fire even when the app is closed",
            style = AppType.subheadline,
            color = colors.textPrimary,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(4.dp))
        if (!state.notifications) {
            PermissionRow("Allow notifications", onRequestNotifications)
        }
        if (!state.exactAlarms) {
            PermissionRow("Allow alarms & reminders (exact timing)", onOpenExactAlarms)
        }
        if (!state.battery) {
            PermissionRow("Remove battery restriction", onOpenBattery)
        }
        if (manufacturerHint != null) {
            Text(
                manufacturerHint,
                style = AppType.footnote,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
private fun PermissionRow(label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(RoundedCornerShape(4.dp)).background(AppTheme.colors.red))
        Spacer(Modifier.width(10.dp))
        Text(label, style = AppType.footnote, color = AppTheme.colors.textSecondary, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        PillButton("Allow", onClick)
    }
}

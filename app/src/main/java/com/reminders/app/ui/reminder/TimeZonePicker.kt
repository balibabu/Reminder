package com.reminders.app.ui.reminder

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.CircleButton
import com.reminders.app.ui.components.RowDivider
import com.reminders.app.ui.components.SearchPill
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.Formats
import java.time.ZoneId

@Composable
fun TimeZonePicker(
    current: String,
    onSelect: (ZoneId) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = AppTheme.colors
    val zones = remember {
        ZoneId.getAvailableZoneIds()
            .filter { it.contains('/') && !it.startsWith("Etc") }
            .map { ZoneId.of(it) }
            .sortedBy { Formats.zoneLabel(it.id) }
    }
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) zones
        else zones.filter { Formats.zoneLabel(it.id).contains(query, ignoreCase = true) || it.id.contains(query, ignoreCase = true) }
    }
    BackHandler(onBack = onDismiss)
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(colors.scrim).clickable(onClick = onDismiss))
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(colors.sheetBackground)
                .windowInsetsPadding(WindowInsets.ime)
                .windowInsetsPadding(WindowInsets.navigationBars),
        ) {
            Box(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 16.dp)) {
                CircleButton(onClick = onDismiss, modifier = Modifier.align(Alignment.CenterStart)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
                }
                Text("Time Zone", style = AppType.headline, color = colors.textPrimary, modifier = Modifier.align(Alignment.Center))
            }
            SearchPill(
                value = query,
                onValueChange = { query = it },
                onClear = { query = "" },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
                autoFocus = true,
            )
            LazyColumn(Modifier.fillMaxSize()) {
                items(filtered.size, key = { filtered[it].id }) { index ->
                    val zone = filtered[index]
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable(onClick = { onSelect(zone) }, indication = null, interactionSource = null)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(Formats.zoneLabel(zone.id), style = AppType.body, color = colors.textPrimary, modifier = Modifier.weight(1f))
                        if (zone.id == current) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                        }
                    }
                    RowDivider(startIndent = 16.dp)
                }
            }
        }
    }
}

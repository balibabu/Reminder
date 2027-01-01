package com.reminders.app.ui.reminder

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.ChevronDirection
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.CircleButton
import com.reminders.app.ui.components.FormDivider
import com.reminders.app.ui.components.SearchPill
import com.reminders.app.ui.components.highlightClickable
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.theme.form
import com.reminders.app.ui.util.Formats
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs

/** The system also lists old aliases ("US/Alaska", "Australia/ACT"); offer only real places. */
private val Areas = setOf("Africa", "America", "Antarctica", "Arctic", "Asia", "Atlantic", "Australia", "Europe", "Indian", "Pacific")
private val Aliases = setOf("ACT", "LHI", "NSW", "North", "South", "West", "Queensland", "Tasmania", "Victoria", "Yancowinna")

private fun zoneDetail(id: String, now: Instant): String {
    val seconds = ZoneId.of(id).rules.getOffset(now).totalSeconds
    val sign = if (seconds < 0) "-" else "+"
    val hours = abs(seconds) / 3600
    val minutes = abs(seconds) % 3600 / 60
    val offset = "GMT$sign$hours" + if (minutes == 0) "" else ":" + minutes.toString().padStart(2, '0')
    return id.substringBefore('/') + ", " + offset
}

/** The list of cities that opens from the Time Zone row, covering the sheet. */
@Composable
fun TimeZonePicker(selected: String, onPick: (String) -> Unit, onClose: () -> Unit) {
    val colors = AppTheme.colors
    var query by remember { mutableStateOf("") }
    val now = remember { Instant.now() }
    val all = remember {
        ZoneId.getAvailableZoneIds()
            .filter { it.substringBefore('/') in Areas && '/' in it && it.substringAfterLast('/') !in Aliases }
            .sortedBy { Formats.zoneLabel(it) }
    }
    val shown = remember(query) { all.filter { it.replace('_', ' ').contains(query.trim(), ignoreCase = true) } }
    BackHandler(onBack = onClose)
    Column(
        Modifier
            .fillMaxSize()
            .padding(top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding())
            .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))
            .background(colors.sheetBackground)
            // Nothing underneath should receive touches.
            .pointerInput(Unit) {}
            .windowInsetsPadding(WindowInsets.ime)
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
        Box(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 8.dp).height(44.dp)) {
            CircleButton(onClick = onClose, modifier = Modifier.align(Alignment.CenterStart), outline = true) {
                ChevronIcon(colors.textPrimary, direction = ChevronDirection.LEFT, size = 26.dp, strokeWidth = 2.2.dp)
            }
            Text("Time Zone", style = AppType.headline, color = colors.textPrimary, modifier = Modifier.align(Alignment.Center))
        }
        SearchPill(
            value = query,
            onValueChange = { query = it },
            onClear = { query = "" },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            items(shown, key = { it }) { id ->
                Column(Modifier.fillMaxWidth().highlightClickable { onPick(id) }) {
                    Row(
                        Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                Formats.zoneLabel(id),
                                style = AppType.body,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(zoneDetail(id, now), style = AppType.footnote, color = colors.form.secondary)
                        }
                        if (id == selected) {
                            Icon(AppIcons.Check, contentDescription = "Selected", tint = colors.accent, modifier = Modifier.size(22.dp))
                        }
                    }
                    FormDivider(start = 24.dp)
                }
            }
        }
    }
}

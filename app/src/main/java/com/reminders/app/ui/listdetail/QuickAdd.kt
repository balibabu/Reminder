package com.reminders.app.ui.listdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.ClockIcon
import com.reminders.app.ui.components.CompletionCircle
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import java.time.LocalDate
import java.time.LocalTime

private enum class QuickMenu { DATE, LIST }

@Composable
fun QuickAddBar(
    text: String,
    onTextChange: (String) -> Unit,
    listName: String,
    listColor: Color,
    dateLabel: String,
    timeLabel: String,
    dateOptions: List<Triple<String, Boolean, () -> Unit>>,
    listOptions: List<ActionMenuItem>,
    onToggleTime: () -> Unit,
    onDetails: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    var menu by remember { mutableStateOf<QuickMenu?>(null) }

    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(colors.card),
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompletionCircle(completed = false, color = listColor, onClick = onDone)
            Spacer(Modifier.width(16.dp))
            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                modifier = Modifier.weight(1f).focusRequester(focusRequester).padding(vertical = 8.dp),
                textStyle = AppType.body.copy(color = colors.textPrimary),
                singleLine = true,
                cursorBrush = SolidColor(colors.accent),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onDone() }),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (text.isEmpty()) Text("New Reminder", style = AppType.body, color = colors.textTertiary)
                        inner()
                    }
                },
            )
            Box {
                Icon(
                    Icons.Default.KeyboardArrowUp,
                    contentDescription = "Details",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(28.dp).clickable(onClick = onDetails),
                )
            }
        }
        Row(
            Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                ToolButton(label = listName, onClick = { menu = QuickMenu.LIST }) { ListGlyph(listColor, 22.dp) }
                if (menu == QuickMenu.LIST) ActionMenu(items = listOptions, onDismiss = { menu = null })
            }
            ToolDivider()
            Box(Modifier.weight(1f)) {
                ToolButton(label = dateLabel, onClick = { menu = QuickMenu.DATE }) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(20.dp))
                }
                if (menu == QuickMenu.DATE) {
                    ActionMenu(
                        items = dateOptions.map { (label, selected, action) ->
                            ActionMenuItem(label, onClick = { action(); menu = null }, trailing = if (selected) ({ Icon(Icons.Default.Check, null, tint = colors.accent, modifier = Modifier.size(20.dp)) }) else null)
                        },
                        onDismiss = { menu = null },
                    )
                }
            }
            ToolDivider()
            Box(Modifier.weight(1f)) {
                ToolButton(label = timeLabel, onClick = onToggleTime) {
                    ClockIcon(colors.textSecondary, size = 20.dp)
                }
            }
        }
    }
}

@Composable
private fun ToolButton(label: String, onClick: () -> Unit, icon: @Composable () -> Unit) {
    val colors = AppTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        icon()
        Spacer(Modifier.width(6.dp))
        Text(label, style = AppType.footnote, color = colors.textSecondary, maxLines = 1)
    }
}

@Composable
private fun ToolDivider() {
    Box(Modifier.width(1.dp).height(24.dp).background(AppTheme.colors.divider))
}

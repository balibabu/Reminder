package com.reminders.app.ui.listdetail

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.reminders.app.data.SortMode
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.EyeIcon
import com.reminders.app.ui.components.SelectIcon
import com.reminders.app.ui.components.SortIcon
import com.reminders.app.ui.theme.AppTheme

@Composable
fun mainItems(
    showCompleted: Boolean,
    currentSort: String,
    onInfo: () -> Unit,
    onSelect: () -> Unit,
    onSort: () -> Unit,
    onShowCompleted: () -> Unit,
    onDelete: () -> Unit,
): List<ActionMenuItem> {
    val colors = AppTheme.colors
    return listOf(
        ActionMenuItem("Show List Info", onInfo, icon = { Icon(Icons.Default.Info, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(22.dp)) }),
        ActionMenuItem("Select Reminders", onSelect, icon = { SelectIcon(colors.textPrimary, size = 22.dp) }),
        ActionMenuItem(
            "Sort By",
            onSort,
            subtitle = currentSort,
            dismissOnClick = false,
            icon = { SortIcon(colors.textPrimary, size = 22.dp) },
            trailing = { ChevronIcon(colors.textPrimary, size = 18.dp, strokeWidth = 2.dp) },
        ),
        ActionMenuItem(
            "Show Completed",
            onShowCompleted,
            icon = { EyeIcon(colors.textPrimary, size = 22.dp) },
            trailing = if (showCompleted) ({ Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp)) }) else null,
        ),
        ActionMenuItem(
            "Delete List",
            onDelete,
            tint = colors.red,
            icon = { Icon(Icons.Default.Delete, contentDescription = null, tint = colors.red, modifier = Modifier.size(22.dp)) },
        ),
    )
}

@Composable
fun sortItems(current: String, onSelect: (String) -> Unit): List<ActionMenuItem> {
    val colors = AppTheme.colors
    return SortMode.all.map { mode ->
        ActionMenuItem(
            SortMode.label(mode),
            { onSelect(mode) },
            trailing = if (mode == current) ({ Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp)) }) else null,
        )
    }
}

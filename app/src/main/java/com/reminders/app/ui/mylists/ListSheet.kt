package com.reminders.app.ui.mylists

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.reminders.app.data.ListColor
import com.reminders.app.ui.AppViewModel
import com.reminders.app.ui.Navigator
import com.reminders.app.ui.Screen
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.Card
import com.reminders.app.ui.components.ConfirmDialog
import com.reminders.app.ui.components.Field
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.components.ListIcons
import com.reminders.app.ui.components.SheetScaffold
import com.reminders.app.ui.components.highlightClickable
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import kotlinx.coroutines.launch

@Composable
fun ListSheet(
    target: ListSheetTarget,
    vm: AppViewModel,
    navigator: Navigator,
    onClose: () -> Unit,
    onDeleted: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val editing = target as? ListSheetTarget.Edit
    var name by rememberSaveable { mutableStateOf(editing?.list?.name ?: "") }
    var color by rememberSaveable { mutableStateOf(editing?.list?.color ?: ListColor.BLUE) }
    var icon by rememberSaveable { mutableStateOf(editing?.list?.icon ?: ListIcons.all.first().first) }
    var confirmDelete by remember { mutableStateOf(false) }
    val nameFocus = remember { FocusRequester() }
    // A new list starts with the keyboard up, ready for its name.
    LaunchedEffect(Unit) { if (editing == null) nameFocus.requestFocus() }
    val shown by animateColorAsState(AppTheme.listColor(color), label = "listColor")

    SheetScaffold(
        title = editing?.list?.name ?: "New List",
        onClose = onClose,
        onConfirm = {
            scope.launch {
                val existing = editing?.list
                if (existing != null) {
                    vm.updateList(existing.copy(name = name.trim(), color = color, icon = icon))
                } else {
                    val id = vm.addList(name, color, icon)
                    navigator.push(Screen.ListDetail(id))
                }
                onClose()
            }
        },
        confirmEnabled = name.isNotBlank(),
    ) {
        Card(Modifier.padding(16.dp), background = AppTheme.colors.sheetCard) {
            Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                ListGlyph(shown, 94.dp, icon = icon)
            }
            Field(
                value = name,
                onValueChange = { name = it },
                placeholder = "List Name",
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).focusRequester(nameFocus),
                textStyle = AppType.fieldName,
                background = AppTheme.colors.field,
                cornerRadius = 12.dp,
                contentPadding = 16.dp,
                imeAction = ImeAction.Done,
            )
            Spacer(Modifier.height(16.dp))
        }
        Card(Modifier.padding(horizontal = 16.dp), background = AppTheme.colors.sheetCard) {
            Column(Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
                ListColor.entries.chunked(6).forEach { rowColors ->
                    Row(Modifier.fillMaxWidth()) {
                        rowColors.forEach { option ->
                            ColorOption(option, selected = option == color) { color = option }
                        }
                        repeat(6 - rowColors.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        Card(Modifier.padding(horizontal = 16.dp).padding(top = 16.dp), background = AppTheme.colors.sheetCard) {
            Column(Modifier.padding(horizontal = 8.dp, vertical = 12.dp)) {
                ListIcons.all.chunked(6).forEach { rowIcons ->
                    Row(Modifier.fillMaxWidth()) {
                        rowIcons.forEach { (key, image) ->
                            IconOption(image, key, selected = key == icon) { icon = key }
                        }
                        repeat(6 - rowIcons.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        if (editing != null) {
            Spacer(Modifier.height(24.dp))
            Card(Modifier.padding(horizontal = 16.dp), background = AppTheme.colors.sheetCard) {
                Row(
                    Modifier.fillMaxWidth().height(52.dp).highlightClickable { confirmDelete = true }.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(AppIcons.Trash, contentDescription = null, tint = AppTheme.colors.red, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.size(16.dp))
                    Text("Delete List", style = AppType.body, color = AppTheme.colors.red)
                }
            }
        }
    }
    if (confirmDelete && editing != null) {
        val list = editing.list
        ConfirmDialog(
            title = "Delete \"${list.name}\"?",
            message = "This will delete all reminders in this list.",
            confirmText = "Delete List",
            onConfirm = {
                confirmDelete = false
                scope.launch {
                    vm.deleteList(list)
                    onClose()
                    onDeleted()
                }
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun RowScope.ColorOption(color: ListColor, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(Modifier.weight(1f).height(52.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(48.dp)
                .then(if (selected) Modifier.border(2.5.dp, colors.selectedRing, CircleShape) else Modifier)
                .padding(6.dp)
                .clip(CircleShape)
                .background(AppTheme.listColor(color))
                .clickable(onClick = onClick, indication = null, interactionSource = null),
        )
    }
}

@Composable
private fun RowScope.IconOption(image: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(Modifier.weight(1f).height(52.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(48.dp)
                .then(if (selected) Modifier.border(2.5.dp, colors.selectedRing, CircleShape) else Modifier)
                .padding(6.dp)
                .clip(CircleShape)
                .background(colors.field)
                .clickable(onClick = onClick, indication = null, interactionSource = null),
            contentAlignment = Alignment.Center,
        ) {
            Icon(image, contentDescription = label, tint = colors.textPrimary, modifier = Modifier.size(22.dp))
        }
    }
}

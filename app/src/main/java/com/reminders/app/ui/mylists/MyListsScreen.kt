package com.reminders.app.ui.mylists

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reminders.app.data.ReminderList
import com.reminders.app.ui.AppViewModel
import com.reminders.app.ui.Navigator
import com.reminders.app.ui.Screen
import com.reminders.app.ui.components.AddListIcon
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.CircleButton
import com.reminders.app.ui.components.ConfirmDialog
import com.reminders.app.ui.components.Fab
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.components.PillButton
import com.reminders.app.ui.components.RowDivider
import com.reminders.app.ui.components.SheetHost
import com.reminders.app.ui.components.SwipeableRow
import com.reminders.app.ui.setup.Reliability
import com.reminders.app.ui.setup.ReliabilityBanner
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.startActivitySafely
import kotlinx.coroutines.launch

sealed interface ListSheetTarget : java.io.Serializable {
    data object New : ListSheetTarget
    data class Edit(val list: ReminderList) : ListSheetTarget
}

@Composable
fun MyListsScreen(vm: AppViewModel, navigator: Navigator) {
    val lists by vm.lists.collectAsStateWithLifecycle()
    val counts by vm.counts.collectAsStateWithLifecycle()
    val colors = AppTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf(false) }
    var revealedId by remember { mutableStateOf<Long?>(null) }
    var sheet by rememberSaveable { mutableStateOf<ListSheetTarget?>(null) }
    var pendingDelete by remember { mutableStateOf<ReminderList?>(null) }
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.refreshReliability()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshReliability() }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleButton(onClick = { sheet = ListSheetTarget.New }) {
                    AddListIcon(tint = colors.textPrimary, background = colors.button, size = 24.dp)
                }
                Spacer(Modifier.weight(1f))
                PillButton(if (editing) "Done" else "Edit", onClick = {
                    editing = !editing
                    revealedId = null
                })
                Spacer(Modifier.size(12.dp))
                CircleButton(onClick = { navigator.push(Screen.Search) }) {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
                }
            }
            Text(
                "My Lists",
                style = AppType.largeTitle,
                color = colors.textPrimary,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
            )
            if (!vm.reliability.allGranted) {
                ReliabilityBanner(
                    state = vm.reliability,
                    manufacturerHint = vm.manufacturerHint,
                    onRequestNotifications = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    },
                    onOpenExactAlarms = { context.startActivitySafely(Reliability.exactAlarmIntent(context)) },
                    onOpenBattery = {
                        context.startActivitySafely(Reliability.batteryIntent(context), Reliability.batteryListIntent())
                    },
                    modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 8.dp),
                )
            }
            LazyColumn(
                Modifier
                    .weight(1f, fill = false)
                    .navigationBarsPadding()
                    .padding(bottom = 96.dp)
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(colors.card),
            ) {
                itemsIndexed(lists, key = { _, list -> list.id }) { index, list ->
                    ListRow(
                        list = list,
                        count = counts[list.id] ?: 0,
                        editing = editing,
                        revealed = revealedId == list.id,
                        onRevealedChange = { revealedId = if (it) list.id else null },
                        onClick = { if (!editing) navigator.push(Screen.ListDetail(list.id)) },
                        onDelete = { revealedId = null; pendingDelete = list },
                        onInfo = { revealedId = null; sheet = ListSheetTarget.Edit(list) },
                    )
                    if (index < lists.lastIndex) {
                        RowDivider(startIndent = 64.dp)
                    }
                }
            }
        }
        Fab(
            color = colors.accent,
            onClick = {
                lists.firstOrNull()
                    ?.let { navigator.push(Screen.ListDetail(it.id, quickAdd = true)) }
                    ?: run { sheet = ListSheetTarget.New }
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 24.dp, bottom = 24.dp)
                .navigationBarsPadding(),
        )
    }
    SheetHost(sheet = sheet, onClose = { sheet = null }) { target ->
        ListSheet(target = target, vm = vm, navigator = navigator, onClose = { sheet = null })
    }
    pendingDelete?.let { list ->
        ConfirmDialog(
            title = "Delete \"${list.name}\"?",
            message = "This will delete all reminders in this list.",
            confirmText = "Delete List",
            onConfirm = {
                scope.launch { vm.deleteList(list) }
                pendingDelete = null
            },
            onDismiss = { pendingDelete = null },
        )
    }
}

@Composable
private fun ListRow(
    list: ReminderList,
    count: Int,
    editing: Boolean,
    revealed: Boolean,
    onRevealedChange: (Boolean) -> Unit,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    onInfo: () -> Unit,
) {
    val colors = AppTheme.colors
    val color = AppTheme.listColor(list.color)
    SwipeableRow(
        leftRevealWidth = 132.dp,
        revealed = revealed,
        onRevealedChange = onRevealedChange,
        leftActions = {
            Row(
                Modifier.align(Alignment.CenterEnd).padding(end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleButton(onClick = onInfo, background = colors.actionButton) {
                    Icon(Icons.Default.Info, contentDescription = "Info", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.size(12.dp))
                CircleButton(onClick = onDelete, background = colors.red) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.White, modifier = Modifier.size(22.dp))
                }
            }
        },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(colors.card)
                .clickable(enabled = !editing, onClick = onClick, indication = null, interactionSource = null)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ListGlyph(color, 32.dp)
            Spacer(Modifier.size(16.dp))
            Text(
                list.name,
                style = AppType.body,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (editing) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = colors.red,
                    modifier = Modifier.size(24.dp).clickable(onClick = onDelete),
                )
            } else {
                Text(count.toString(), style = AppType.body, color = colors.textSecondary)
                Spacer(Modifier.size(10.dp))
                ChevronIcon(colors.textSecondary, size = 18.dp, strokeWidth = 2.dp)
            }
        }
    }
}

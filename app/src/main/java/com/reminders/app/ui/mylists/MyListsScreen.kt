package com.reminders.app.ui.mylists

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reminders.app.AppContainer
import com.reminders.app.data.ReminderList
import com.reminders.app.ui.AppViewModel
import com.reminders.app.ui.Navigator
import com.reminders.app.ui.Screen
import com.reminders.app.ui.components.ActionPill
import com.reminders.app.ui.components.AddListIcon
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.Card
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.CircleButton
import com.reminders.app.ui.components.ConfirmDialog
import com.reminders.app.ui.components.Fab
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.components.PillButton
import com.reminders.app.ui.components.SectionHeader
import com.reminders.app.ui.components.SheetHost
import com.reminders.app.ui.components.SwipeableRow
import com.reminders.app.ui.components.highlightClickable
import com.reminders.app.ui.components.pressScale
import com.reminders.app.ui.reminder.ReminderSheet
import com.reminders.app.ui.reminder.ReminderSheetTarget
import com.reminders.app.ui.setup.Reliability
import com.reminders.app.ui.setup.ReliabilityBanner
import com.reminders.app.ui.smart.SmartGlyph
import com.reminders.app.ui.smart.SmartKind
import com.reminders.app.ui.smart.SmartLists
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.LocalNow
import com.reminders.app.ui.util.startActivitySafely
import kotlinx.coroutines.launch
import java.time.ZoneId

sealed interface ListSheetTarget : java.io.Serializable {
    data object New : ListSheetTarget
    data class Edit(val list: ReminderList) : ListSheetTarget
}

@Composable
fun MyListsScreen(container: AppContainer, vm: AppViewModel, navigator: Navigator) {
    val loadedLists by vm.lists.collectAsStateWithLifecycle()
    val lists = loadedLists.orEmpty()
    val counts by vm.counts.collectAsStateWithLifecycle()
    val all by vm.allReminders.collectAsStateWithLifecycle()
    val colors = AppTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val now = LocalNow.current
    val smartCounts = remember(all, now) {
        val zone = ZoneId.systemDefault()
        SmartKind.entries.associateWith { SmartLists.filter(all, it, now, zone).size }
    }
    var editing by rememberSaveable { mutableStateOf(false) }
    var revealedId by remember { mutableStateOf<Long?>(null) }
    var sheet by rememberSaveable { mutableStateOf<ListSheetTarget?>(null) }
    var newReminder by rememberSaveable { mutableStateOf<ReminderSheetTarget?>(null) }
    var pendingDelete by remember { mutableStateOf<ReminderList?>(null) }
    val listState = rememberLazyListState()
    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.refreshReliability()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshReliability() }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect { if (it) revealedId = null }
    }
    BackHandler(enabled = editing || revealedId != null) {
        editing = false
        revealedId = null
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding(),
            state = listState,
            contentPadding = PaddingValues(bottom = if (editing) 16.dp else 96.dp),
        ) {
            stickyHeader(key = "bar") {
                Row(
                    Modifier.fillMaxWidth().background(colors.background).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircleButton(onClick = { sheet = ListSheetTarget.New }) {
                        AddListIcon(tint = colors.textPrimary, size = 24.dp)
                    }
                    Spacer(Modifier.weight(1f))
                    PillButton(if (editing) "Done" else "Edit", onClick = {
                        editing = !editing
                        revealedId = null
                    })
                    Spacer(Modifier.size(12.dp))
                    CircleButton(onClick = { navigator.push(Screen.Search) }) {
                        Icon(AppIcons.Search, contentDescription = "Search", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
                    }
                }
            }
            item(key = "title") {
                Text(
                    "My Lists",
                    style = AppType.largeTitle,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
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
                        onOpenBattery = { context.startActivitySafely(Reliability.batteryIntent(context), Reliability.batteryListIntent()) },
                        modifier = Modifier.padding(horizontal = 16.dp).padding(top = 8.dp),
                    )
                }
            }
            item(key = "smart") {
                SectionHeader("Smart Lists")
                Column(
                    Modifier.padding(horizontal = 16.dp).padding(top = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    SmartKind.entries.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            pair.forEach { kind ->
                                SmartTile(kind, smartCounts[kind] ?: 0, Modifier.weight(1f)) { navigator.push(Screen.Smart(kind)) }
                            }
                        }
                    }
                }
            }
            item(key = "lists-label") { SectionHeader("All Lists") }
            item(key = "lists") {
                // The card grows and shrinks smoothly as lists come and go.
                Card(Modifier.padding(horizontal = 16.dp).padding(top = 8.dp).animateContentSize()) {
                    if (loadedLists?.isEmpty() == true) {
                        Text(
                            "No lists yet. Tap the button above to add one.",
                            style = AppType.subheadline,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(16.dp),
                        )
                    }
                    ReorderableLists(
                        lists = lists,
                        editing = editing,
                        listState = listState,
                        onMove = { id, targetId -> scope.launch { vm.moveList(id, targetId) } },
                    ) { list ->
                            ListRow(
                                list = list,
                                count = counts[list.id] ?: 0,
                                editing = editing,
                                revealed = revealedId == list.id,
                                onRevealedChange = { revealedId = if (it) list.id else null },
                                onClick = { navigator.push(Screen.ListDetail(list.id)) },
                                onDelete = { revealedId = null; pendingDelete = list },
                                onInfo = { revealedId = null; sheet = ListSheetTarget.Edit(list) },
                            )
                    }
                }
            }
        }
        if (!editing) {
            Fab(
                color = colors.accent,
                onClick = {
                    val loaded = loadedLists ?: return@Fab
                    loaded.firstOrNull()
                        ?.let { newReminder = ReminderSheetTarget.New(it.id) }
                        ?: run { sheet = ListSheetTarget.New }
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 24.dp, bottom = 24.dp)
                    .navigationBarsPadding(),
            )
        }
    }
    SheetHost(sheet = sheet, onClose = { sheet = null }) { target ->
        ListSheet(target = target, vm = vm, navigator = navigator, onClose = { sheet = null })
    }
    SheetHost(sheet = newReminder, onClose = { newReminder = null }) { target ->
        ReminderSheet(target = target, container = container, lists = lists, onClose = { newReminder = null })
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
private fun SmartTile(kind: SmartKind, count: Int, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val colors = AppTheme.colors
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier
            .pressScale(interaction)
            .clip(RoundedCornerShape(20.dp))
            .background(colors.card)
            .clickable(onClick = onClick, indication = null, interactionSource = interaction)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SmartGlyph(kind, 34.dp)
            Spacer(Modifier.weight(1f))
            AnimatedContent(
                targetState = count,
                transitionSpec = {
                    val way = if (targetState > initialState) 1 else -1
                    (slideInVertically { it * way } + fadeIn()) togetherWith (slideOutVertically { -it * way } + fadeOut())
                },
                label = "count",
            ) { value ->
                Text(value.toString(), style = AppType.largeTitle.copy(fontSize = 28.sp, lineHeight = 34.sp), color = colors.textPrimary)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(kind.title, style = AppType.headline, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
        leftRevealWidth = 188.dp,
        revealed = revealed,
        onRevealedChange = onRevealedChange,
        leftActions = if (editing) null else {
            {
                Row(
                    Modifier.align(Alignment.CenterEnd).padding(end = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ActionPill("Details", onInfo)
                    ActionPill("Delete", onDelete, background = colors.red, contentColor = Color.White)
                }
            }
        },
    ) {
        Row(
            Modifier
                .fillMaxSize()
                .background(colors.card)
                .highlightClickable {
                    when {
                        revealed -> onRevealedChange(false)
                        editing -> onInfo()
                        else -> onClick()
                    }
                }
                .padding(start = 16.dp, end = if (editing) 4.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // As on iOS: a red minus slides in on the left while editing.
            AnimatedVisibility(visible = editing) {
                Row {
                    Box(
                        Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(colors.red)
                            .clickable(onClick = onDelete),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(AppIcons.Minus, contentDescription = "Delete ${list.name}", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.size(12.dp))
                }
            }
            ListGlyph(color, 30.dp, icon = list.icon)
            Spacer(Modifier.size(16.dp))
            Text(
                list.name,
                style = AppType.body,
                color = colors.textPrimary,
                maxLines = if (editing) 2 else 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (editing) {
                Icon(AppIcons.Info, contentDescription = "List info", tint = colors.accent, modifier = Modifier.size(24.dp))
            } else {
                Text(count.toString(), style = AppType.body, color = colors.textSecondary)
                Spacer(Modifier.size(10.dp))
                ChevronIcon(colors.textTertiary, size = 16.dp, strokeWidth = 2.dp)
            }
        }
    }
}

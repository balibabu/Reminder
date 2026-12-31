package com.reminders.app.ui.listdetail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reminders.app.AppContainer
import com.reminders.app.data.ListColor
import com.reminders.app.data.Reminder
import com.reminders.app.data.SortMode
import com.reminders.app.ui.AppViewModel
import com.reminders.app.ui.ListDetailViewModel
import com.reminders.app.ui.Navigator
import com.reminders.app.ui.Screen
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.ChevronDirection
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.CircleButton
import com.reminders.app.ui.components.ConfirmDialog
import com.reminders.app.ui.components.EmptyState
import com.reminders.app.ui.components.Fab
import com.reminders.app.ui.components.IconSlot
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.components.PillActions
import com.reminders.app.ui.components.PillButton
import com.reminders.app.ui.components.ReminderRow
import com.reminders.app.ui.components.SheetHost
import com.reminders.app.ui.mylists.ListSheet
import com.reminders.app.ui.mylists.ListSheetTarget
import com.reminders.app.ui.reminder.ReminderSheet
import com.reminders.app.ui.reminder.ReminderSheetTarget
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ListDetailScreen(
    container: AppContainer,
    appViewModel: AppViewModel,
    listId: Long,
    navigator: Navigator,
) {
    val vm: ListDetailViewModel = viewModel(key = "list-$listId") { ListDetailViewModel(container.repository, listId) }
    val list by vm.list.collectAsStateWithLifecycle()
    val loaded by vm.reminders.collectAsStateWithLifecycle()
    val missing by vm.missing.collectAsStateWithLifecycle()
    val lists by appViewModel.lists.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val colors = AppTheme.colors
    val haptics = LocalHapticFeedback.current
    val completions = container.completions
    val screen = Screen.ListDetail(listId)
    val listColor = AppTheme.listColor(list?.color ?: ListColor.GREEN)
    // Deleted from here, or an old notification pointed at a list that is already gone.
    LaunchedEffect(missing) { if (missing) navigator.pop(screen) }
    var menu by remember { mutableStateOf(false) }
    var sortMenu by remember { mutableStateOf(false) }
    var selecting by rememberSaveable { mutableStateOf(false) }
    var selected by rememberSaveable { mutableStateOf(setOf<Long>()) }
    var sheet by rememberSaveable { mutableStateOf<ReminderSheetTarget?>(null) }
    var listInfo by rememberSaveable { mutableStateOf(false) }
    var confirmDeleteList by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var confirmDeleteSelected by remember { mutableStateOf(false) }
    var revealedId by remember { mutableStateOf<Long?>(null) }
    val reminders = loaded.orEmpty()
    val active = reminders.filter { !it.isCompleted }
    val completed = reminders.filter { it.isCompleted }.sortedByDescending { it.completedAt ?: 0L }
    val showCompleted = list?.showCompleted == true
    val empty = loaded != null && active.isEmpty() && !(showCompleted && completed.isNotEmpty())
    val listState = rememberLazyListState()
    // The large title scrolls with the list; the small one appears once it has gone.
    val titleGone = with(LocalDensity.current) { 40.dp.roundToPx() }
    val collapsed by remember(titleGone) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > titleGone }
    }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect { if (it) revealedId = null }
    }

    fun stopSelecting() {
        selecting = false
        selected = emptySet()
    }
    BackHandler(enabled = selecting) { stopSelecting() }

    fun toggleSelection(id: Long) {
        selected = if (id in selected) selected - id else selected + id
    }

    val row: @Composable LazyItemScope.(Reminder) -> Unit = { reminder ->
        ReminderRow(
            reminder = reminder,
            listColor = listColor,
            modifier = Modifier.animateItem(),
            checked = completions.isChecked(reminder),
            onClick = { if (selecting) toggleSelection(reminder.id) else sheet = ReminderSheetTarget.Edit(reminder.id) },
            onComplete = {
                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                completions.toggle(reminder)
            },
            onDelete = if (selecting) null else ({ scope.launch { vm.deleteReminder(reminder) } }),
            onDetails = if (selecting) null else ({ sheet = ReminderSheetTarget.Edit(reminder.id) }),
            revealed = revealedId == reminder.id,
            onRevealedChange = { revealedId = if (it) reminder.id else null },
            leading = if (selecting) ({
                SelectionCircle(reminder.id in selected, listColor) { toggleSelection(reminder.id) }
            }) else null,
        )
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleButton(onClick = { navigator.pop(screen) }) {
                    ChevronIcon(colors.textPrimary, direction = ChevronDirection.LEFT, size = 26.dp, strokeWidth = 2.4.dp)
                }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    androidx.compose.animation.AnimatedVisibility(visible = collapsed, enter = fadeIn(), exit = fadeOut()) {
                        Text(
                            list?.name.orEmpty(),
                            style = AppType.headline,
                            color = listColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        )
                    }
                }
                if (selecting) {
                    PillButton("Done", onClick = { stopSelecting() })
                } else {
                    PillActions {
                        Box {
                            IconSlot(onClick = { menu = true }) {
                                Icon(AppIcons.More, contentDescription = "More", tint = colors.textPrimary, modifier = Modifier.size(24.dp))
                            }
                            ActionMenu(
                                visible = menu,
                                items = if (sortMenu) sortItems(list?.sortMode ?: SortMode.MANUAL, onSelect = { mode ->
                                    scope.launch { vm.updateList(list?.copy(sortMode = mode) ?: return@launch) }
                                    menu = false
                                    sortMenu = false
                                }) else mainItems(
                                    showCompleted = showCompleted,
                                    currentSort = SortMode.label(list?.sortMode ?: SortMode.MANUAL),
                                    onInfo = { listInfo = true },
                                    onSelect = {
                                        menu = false
                                        revealedId = null
                                        selecting = true
                                    },
                                    onSort = { sortMenu = true },
                                    onShowCompleted = {
                                        menu = false
                                        scope.launch { vm.updateList(list?.copy(showCompleted = !showCompleted) ?: return@launch) }
                                    },
                                    onDelete = {
                                        menu = false
                                        confirmDeleteList = true
                                    },
                                ),
                                onDismiss = {
                                    menu = false
                                    sortMenu = false
                                },
                            )
                        }
                        IconSlot(onClick = { navigator.push(Screen.Search) }) {
                            Icon(AppIcons.Search, contentDescription = "Search", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                item(key = "title") {
                    Text(
                        list?.name.orEmpty(),
                        style = AppType.largeTitle,
                        color = listColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                    )
                }
                if (empty) {
                    item(key = "empty") {
                        Box(Modifier.animateItem().fillParentMaxHeight(0.75f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                            EmptyState(
                                title = if (completed.isEmpty()) "No Reminders" else "All Done",
                                message = if (completed.isEmpty()) {
                                    "Tap + to add one. Swipe right on a reminder to complete it."
                                } else {
                                    "Completed reminders are hidden. Turn on Show Completed to see them."
                                },
                                icon = { ListGlyph(listColor, 44.dp, icon = list?.icon) },
                            )
                        }
                    }
                }
                items(active, key = { it.id }) { row(it) }
                if (showCompleted && completed.isNotEmpty()) {
                    stickyHeader(key = "completed") {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(colors.background)
                                .padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${completed.size} Completed",
                                style = AppType.label,
                                color = colors.textSecondary,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                "Clear",
                                style = AppType.subheadline,
                                color = colors.accent,
                                modifier = Modifier
                                    .clickable(onClick = { confirmClear = true }, indication = null, interactionSource = null)
                                    .padding(8.dp),
                            )
                        }
                    }
                    items(completed, key = { it.id }) { row(it) }
                }
            }
            AnimatedVisibility(visible = selecting) {
                SelectionBar(
                    count = selected.size,
                    onDelete = { confirmDeleteSelected = true },
                    onComplete = {
                        val chosen = reminders.filter { it.id in selected }
                        scope.launch { vm.setCompleted(chosen, true) }
                        selected = emptySet()
                    },
                )
            }
        }
        AnimatedVisibility(
            visible = !selecting,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = fadeIn() + scaleIn(initialScale = 0.6f),
            exit = fadeOut() + scaleOut(targetScale = 0.6f),
        ) {
            Fab(
                color = listColor,
                onClick = { sheet = ReminderSheetTarget.New(listId) },
                modifier = Modifier
                    .padding(end = 24.dp, bottom = 24.dp)
                    .navigationBarsPadding(),
            )
        }
    }
    SheetHost(sheet = sheet, onClose = { sheet = null }) { target ->
        ReminderSheet(target = target, container = container, lists = lists.orEmpty(), onClose = { sheet = null })
    }
    SheetHost(
        sheet = if (listInfo) list?.let { ListSheetTarget.Edit(it) } else null,
        onClose = { listInfo = false },
    ) { target ->
        ListSheet(target = target, vm = appViewModel, navigator = navigator, onClose = { listInfo = false })
    }
    if (confirmDeleteList) {
        list?.let { target ->
            ConfirmDialog(
                title = "Delete \"${target.name}\"?",
                message = "This will delete all reminders in this list.",
                confirmText = "Delete List",
                onConfirm = {
                    confirmDeleteList = false
                    scope.launch { vm.deleteList(target) }
                },
                onDismiss = { confirmDeleteList = false },
            )
        }
    }
    if (confirmClear) {
        ConfirmDialog(
            title = "Clear Completed?",
            message = if (completed.size == 1) "1 reminder will be deleted." else "${completed.size} reminders will be deleted.",
            confirmText = "Clear",
            onConfirm = {
                confirmClear = false
                val ids = completed.map { it.id }
                scope.launch { vm.deleteReminders(ids) }
            },
            onDismiss = { confirmClear = false },
        )
    }
    if (confirmDeleteSelected) {
        ConfirmDialog(
            title = if (selected.size == 1) "Delete Reminder?" else "Delete ${selected.size} Reminders?",
            message = null,
            confirmText = "Delete",
            onConfirm = {
                confirmDeleteSelected = false
                val ids = selected.toList()
                selected = emptySet()
                scope.launch { vm.deleteReminders(ids) }
            },
            onDismiss = { confirmDeleteSelected = false },
        )
    }
}

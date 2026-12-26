package com.reminders.app.ui.listdetail

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reminders.app.AppContainer
import com.reminders.app.data.ListColor
import com.reminders.app.data.Reminder
import com.reminders.app.data.ReminderDraft
import com.reminders.app.data.SortMode
import com.reminders.app.ui.AppViewModel
import com.reminders.app.ui.ListDetailViewModel
import com.reminders.app.ui.Navigator
import com.reminders.app.ui.Screen
import com.reminders.app.ui.components.ActionMenu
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
    startQuickAdd: Boolean = false,
) {
    val vm: ListDetailViewModel = viewModel(key = "list-$listId") { ListDetailViewModel(container.repository, listId) }
    val list by vm.list.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val lists by appViewModel.lists.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val colors = AppTheme.colors
    val haptics = LocalHapticFeedback.current
    val listColor = AppTheme.listColor(list?.color ?: ListColor.GREEN)
    var seen by remember { mutableStateOf(false) }
    LaunchedEffect(list) {
        if (list != null) seen = true else if (seen) navigator.pop()
    }
    var menu by remember { mutableStateOf(false) }
    var sortMenu by remember { mutableStateOf(false) }
    var selecting by rememberSaveable { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<Long>() }
    var sheet by rememberSaveable { mutableStateOf<ReminderSheetTarget?>(null) }
    var listInfo by remember { mutableStateOf(false) }
    var confirmDeleteList by remember { mutableStateOf(false) }
    var revealedId by remember { mutableStateOf<Long?>(null) }
    val active = reminders.filter { !it.isCompleted }
    val completed = reminders.filter { it.isCompleted }
    val showCompleted = list?.showCompleted == true
    val listState = rememberLazyListState()
    val collapsed by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 32 }
    }
    val quick = rememberQuickAddState(listId, startQuickAdd)

    val saveNew: (ReminderDraft) -> Unit = { draft -> scope.launch { container.repository.saveReminder(draft, null) } }
    BackHandler(enabled = quick.active) { quick.close(saveNew) }
    LaunchedEffect(quick.active) {
        if (quick.active) {
            val total = listState.layoutInfo.totalItemsCount
            if (total > 0) listState.animateScrollToItem(total - 1)
        }
    }

    fun toggleSelection(id: Long) {
        if (selected.contains(id)) selected.remove(id) else selected.add(id)
    }

    fun complete(reminder: Reminder) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        scope.launch { vm.setCompleted(listOf(reminder), !reminder.isCompleted) }
    }

    val bottomInsets =
        if (quick.active) Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)) else Modifier
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().statusBarsPadding().then(bottomInsets)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleButton(onClick = { navigator.pop() }) {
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
                    PillButton("Done", onClick = {
                        selecting = false
                        selected.clear()
                    })
                } else {
                    PillActions {
                        Box {
                            IconSlot(onClick = { menu = true }, width = 56.dp) {
                                Icon(Icons.Default.MoreVert, contentDescription = "More", tint = colors.textPrimary)
                            }
                            if (menu) {
                                ActionMenu(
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
                        }
                        IconSlot(onClick = { navigator.push(Screen.Search) }, width = 44.dp) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = colors.textPrimary, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
            }
            AnimatedVisibility(visible = !collapsed, enter = expandVertically(), exit = shrinkVertically()) {
                Text(
                    list?.name.orEmpty(),
                    style = AppType.largeTitle,
                    color = listColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                )
            }
            if (reminders.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    EmptyState(
                        title = "No Reminders",
                        message = "Tap + to add one. Swipe right on a reminder to complete it.",
                        icon = { ListGlyph(listColor, 40.dp) },
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = if (quick.active) 16.dp else 96.dp),
                ) {
                    items(active, key = { it.id }) { reminder ->
                        ReminderRow(
                            reminder = reminder,
                            listColor = listColor,
                            onClick = { if (selecting) toggleSelection(reminder.id) else sheet = ReminderSheetTarget.Edit(reminder.id) },
                            onComplete = { complete(reminder) },
                            onDelete = if (selecting) null else ({ scope.launch { vm.deleteReminder(reminder) } }),
                            onDetails = if (selecting) null else ({ sheet = ReminderSheetTarget.Edit(reminder.id) }),
                            revealed = revealedId == reminder.id,
                            onRevealedChange = { revealedId = if (it) reminder.id else null },
                            leading = if (selecting) ({
                                SelectionCircle(selected.contains(reminder.id), listColor) { toggleSelection(reminder.id) }
                            }) else null,
                        )
                    }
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
                                    modifier = Modifier.clickable(
                                        onClick = { scope.launch { vm.deleteReminders(completed.map { it.id }) } },
                                        indication = null,
                                        interactionSource = null,
                                    ).padding(8.dp),
                                )
                            }
                        }
                        items(completed, key = { it.id }) { reminder ->
                            ReminderRow(
                                reminder = reminder,
                                listColor = listColor,
                                onClick = { if (selecting) toggleSelection(reminder.id) else sheet = ReminderSheetTarget.Edit(reminder.id) },
                                onComplete = { complete(reminder) },
                                onDelete = if (selecting) null else ({ scope.launch { vm.deleteReminder(reminder) } }),
                                onDetails = if (selecting) null else ({ sheet = ReminderSheetTarget.Edit(reminder.id) }),
                                revealed = revealedId == reminder.id,
                                onRevealedChange = { revealedId = if (it) reminder.id else null },
                                leading = if (selecting) ({
                                    SelectionCircle(selected.contains(reminder.id), listColor) { toggleSelection(reminder.id) }
                                }) else null,
                            )
                        }
                    }
                }
            }
            QuickAddComposer(
                state = quick,
                lists = lists,
                currentList = list,
                onSave = saveNew,
                onDetails = { title -> sheet = ReminderSheetTarget.New(listId, title) },
            )
            if (selecting) {
                SelectionBar(
                    count = selected.size,
                    onDelete = {
                        scope.launch {
                            vm.deleteReminders(reminders.filter { selected.contains(it.id) }.map { it.id })
                            selected.clear()
                        }
                    },
                    onComplete = {
                        scope.launch {
                            vm.setCompleted(reminders.filter { selected.contains(it.id) }, true)
                            selected.clear()
                        }
                    },
                )
            }
        }
        AnimatedVisibility(
            visible = !selecting && !quick.active,
            modifier = Modifier.align(Alignment.BottomEnd),
            enter = fadeIn() + scaleIn(initialScale = 0.6f),
            exit = fadeOut() + scaleOut(targetScale = 0.6f),
        ) {
            Fab(
                color = listColor,
                onClick = { quick.open() },
                modifier = Modifier
                    .padding(end = 24.dp, bottom = 24.dp)
                    .navigationBarsPadding(),
            )
        }
    }
    SheetHost(sheet = sheet, onClose = { sheet = null }) { target ->
        ReminderSheet(target = target, container = container, lists = lists, onClose = { sheet = null })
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
                    scope.launch {
                        vm.deleteList(target)
                        navigator.pop()
                    }
                },
                onDismiss = { confirmDeleteList = false },
            )
        }
    }
}

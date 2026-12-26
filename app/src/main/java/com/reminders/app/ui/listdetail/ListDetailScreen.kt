package com.reminders.app.ui.listdetail

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reminders.app.AppContainer
import com.reminders.app.data.ListColor
import com.reminders.app.data.ReminderDraft
import com.reminders.app.data.SortMode
import com.reminders.app.ui.AppViewModel
import com.reminders.app.ui.ListDetailViewModel
import com.reminders.app.ui.Navigator
import com.reminders.app.ui.Screen
import com.reminders.app.ui.components.ActionMenu
import com.reminders.app.ui.components.ActionMenuItem
import com.reminders.app.ui.components.CheckMark
import com.reminders.app.ui.components.ChevronDirection
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.CircleButton
import com.reminders.app.ui.components.ConfirmDialog
import com.reminders.app.ui.components.EyeIcon
import com.reminders.app.ui.components.Fab
import com.reminders.app.ui.components.IconSlot
import com.reminders.app.ui.components.ListGlyph
import com.reminders.app.ui.components.PillActions
import com.reminders.app.ui.components.PillButton
import com.reminders.app.ui.components.ReminderRow
import com.reminders.app.ui.components.SelectIcon
import com.reminders.app.ui.components.SheetHost
import com.reminders.app.ui.components.SortIcon
import com.reminders.app.ui.mylists.ListSheet
import com.reminders.app.ui.mylists.ListSheetTarget
import com.reminders.app.ui.reminder.ReminderSheet
import com.reminders.app.ui.reminder.ReminderSheetTarget
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.Formats
import com.reminders.app.ui.util.nextWholeHour
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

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
    val keyboard = LocalSoftwareKeyboardController.current
    var quickAdd by rememberSaveable { mutableStateOf(startQuickAdd) }
    var quickText by rememberSaveable { mutableStateOf("") }
    var quickDate by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var quickTime by rememberSaveable { mutableStateOf<LocalTime?>(null) }
    var quickListId by rememberSaveable { mutableStateOf<Long?>(null) }
    val quickZone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now() }

    fun commitQuickAdd(): Boolean {
        val title = quickText.trim()
        if (title.isEmpty()) return false
        val draft = ReminderDraft(title = title, listId = quickListId ?: listId, date = quickDate, time = quickTime)
        scope.launch { container.repository.saveReminder(draft, null) }
        quickText = ""
        return true
    }

    fun finishQuickAdd() {
        commitQuickAdd()
        quickAdd = false
        quickDate = null
        quickTime = null
        quickListId = null
        keyboard?.hide()
    }

    BackHandler(enabled = quickAdd) { finishQuickAdd() }
    LaunchedEffect(quickAdd) {
        if (quickAdd) {
            val total = listState.layoutInfo.totalItemsCount
            if (total > 0) listState.animateScrollToItem(total - 1)
        }
    }

    fun toggleSelection(id: Long) {
        if (selected.contains(id)) selected.remove(id) else selected.add(id)
    }

    Box(Modifier.fillMaxSize()) {
        val bottomInsets =
            if (quickAdd) Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime)) else Modifier
        Column(Modifier.fillMaxSize().statusBarsPadding().then(bottomInsets)) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircleButton(onClick = { navigator.pop() }) {
                    ChevronIcon(colors.textPrimary, direction = ChevronDirection.LEFT, size = 26.dp, strokeWidth = 2.4.dp)
                }
                Spacer(Modifier.weight(1f))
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
                                        onSelect = { selecting = true },
                                        onSort = { sortMenu = true },
                                        onShowCompleted = {
                                            scope.launch { vm.updateList(list?.copy(showCompleted = !showCompleted) ?: return@launch) }
                                        },
                                        onDelete = { confirmDeleteList = true },
                                    ),
                                    onDismiss = {
                                        menu = false
                                        sortMenu = false
                                    },
                                )
                            }
                        }
                        IconSlot(onClick = { navigator.push(Screen.Search) }, width = 44.dp) {
                            Icon(Icons.Default.Search, contentDescription = "Search", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
            Text(
                list?.name.orEmpty(),
                style = AppType.largeTitle,
                color = listColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            )
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = if (quickAdd) 16.dp else 96.dp),
            ) {
                items(active, key = { it.id }) { reminder ->
                    ReminderRow(
                        reminder = reminder,
                        listColor = listColor,
                        onClick = { if (selecting) toggleSelection(reminder.id) else sheet = ReminderSheetTarget.Edit(reminder.id) },
                        onComplete = { scope.launch { vm.setCompleted(listOf(reminder), true) } },
                        onDelete = if (selecting) null else ({ scope.launch { vm.deleteReminder(reminder) } }),
                        revealed = revealedId == reminder.id,
                        onRevealedChange = { revealedId = if (it) reminder.id else null },
                        leading = if (selecting) ({
                            SelectionCircle(selected.contains(reminder.id), listColor) { toggleSelection(reminder.id) }
                        }) else null,
                    )
                }
                if (showCompleted && completed.isNotEmpty()) {
                    item {
                        Row(
                            Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${completed.size} Completed",
                                style = AppType.subheadline,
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
                            onComplete = { scope.launch { vm.setCompleted(listOf(reminder), false) } },
                            onDelete = if (selecting) null else ({ scope.launch { vm.deleteReminder(reminder) } }),
                            revealed = revealedId == reminder.id,
                            onRevealedChange = { revealedId = if (it) reminder.id else null },
                            leading = if (selecting) ({
                                SelectionCircle(selected.contains(reminder.id), listColor) { toggleSelection(reminder.id) }
                            }) else null,
                        )
                    }
                }
            }
            if (selecting) {
                SelectionBar(
                    count = selected.size,
                    onDelete = {
                        scope.launch {
                            val items = reminders.filter { selected.contains(it.id) }
                            vm.deleteReminders(items.map { it.id })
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
            if (quickAdd) {
                val now = remember { System.currentTimeMillis() }
                val quickList = lists.firstOrNull { it.id == (quickListId ?: listId) }
                val weekend = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY))
                QuickAddBar(
                    text = quickText,
                    onTextChange = { quickText = it },
                    listName = quickList?.name ?: list?.name.orEmpty(),
                    listColor = AppTheme.listColor(quickList?.color ?: list?.color ?: ListColor.GREEN),
                    dateLabel = quickDate?.let { Formats.dateText(it, now, quickZone) } ?: "Date",
                    timeLabel = quickTime?.let { Formats.timeText(it.atDate(today).atZone(quickZone).toInstant().toEpochMilli(), quickZone) } ?: "Time",
                    dateOptions = listOf(
                        Triple("None", quickDate == null, { quickDate = null; quickTime = null }),
                        Triple("Today", quickDate == today, { quickDate = today }),
                        Triple("Tomorrow", quickDate == today.plusDays(1), { quickDate = today.plusDays(1) }),
                        Triple("Weekend", quickDate == weekend, { quickDate = weekend }),
                    ),
                    listOptions = lists.map { option ->
                        ActionMenuItem(
                            label = option.name,
                            onClick = { quickListId = option.id },
                            icon = { ListGlyph(AppTheme.listColor(option.color), 24.dp) },
                            trailing = if (option.id == (quickListId ?: listId)) ({
                                Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                            }) else null,
                        )
                    },
                    onToggleTime = {
                        if (quickTime == null) {
                            quickTime = nextWholeHour()
                            if (quickDate == null) quickDate = today
                        } else {
                            quickTime = null
                        }
                    },
                    onDetails = {
                        val prefill = quickText.trim()
                        quickText = ""
                        quickAdd = false
                        keyboard?.hide()
                        sheet = ReminderSheetTarget.New(listId, prefill)
                    },
                    onDone = { if (!commitQuickAdd()) finishQuickAdd() },
                )
            }
        }
        if (!selecting && !quickAdd) {
            Fab(
                color = listColor,
                onClick = { quickAdd = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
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

@Composable
private fun SelectionCircle(selected: Boolean, color: Color, onClick: () -> Unit) {
    val colors = AppTheme.colors
    Box(
        Modifier
            .size(22.dp)
            .clip(CircleShape)
            .background(if (selected) colors.accent else colors.circleOutline.copy(alpha = 0.6f))
            .clickable(onClick = onClick, indication = null, interactionSource = null),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) CheckMark(Color.White, size = 12.dp)
    }
}

@Composable
private fun SelectionBar(count: Int, onDelete: () -> Unit, onComplete: () -> Unit) {
    val colors = AppTheme.colors
    val enabled = count > 0
    Row(
        Modifier
            .fillMaxWidth()
            .background(colors.card)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "Delete",
            style = AppType.body,
            color = if (enabled) colors.red else colors.textTertiary,
            modifier = Modifier.clickable(enabled = enabled, onClick = onDelete, indication = null, interactionSource = null).padding(8.dp),
        )
        Spacer(Modifier.weight(1f))
        Text(
            if (count == 0) "Select reminders" else "$count selected",
            style = AppType.subheadline,
            color = colors.textSecondary,
        )
        Spacer(Modifier.weight(1f))
        Text(
            "Complete",
            style = AppType.body,
            color = if (enabled) colors.accent else colors.textTertiary,
            modifier = Modifier.clickable(enabled = enabled, onClick = onComplete, indication = null, interactionSource = null).padding(8.dp),
        )
    }
}

@Composable
private fun mainItems(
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
private fun sortItems(current: String, onSelect: (String) -> Unit): List<ActionMenuItem> {
    val colors = AppTheme.colors
    return SortMode.all.map { mode ->
        ActionMenuItem(
            SortMode.label(mode),
            { onSelect(mode) },
            trailing = if (mode == current) ({ Icon(Icons.Default.Check, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp)) }) else null,
        )
    }
}

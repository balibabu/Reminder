package com.reminders.app.ui.smart

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.reminders.app.ui.AppViewModel
import com.reminders.app.ui.Navigator
import com.reminders.app.ui.Screen
import com.reminders.app.ui.SmartListViewModel
import com.reminders.app.ui.components.AppIcons
import com.reminders.app.ui.components.ChevronDirection
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.CircleButton
import com.reminders.app.ui.components.EmptyState
import com.reminders.app.ui.components.IconSlot
import com.reminders.app.ui.components.PillActions
import com.reminders.app.ui.components.ReminderRow
import com.reminders.app.ui.components.SheetHost
import com.reminders.app.ui.reminder.ReminderSheet
import com.reminders.app.ui.reminder.ReminderSheetTarget
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import com.reminders.app.ui.util.LocalNow
import kotlinx.coroutines.launch

@Composable
fun SmartListScreen(
    container: AppContainer,
    appViewModel: AppViewModel,
    kind: SmartKind,
    navigator: Navigator,
) {
    val vm: SmartListViewModel = viewModel(key = "smart-${kind.name}") { SmartListViewModel(container.repository, kind) }
    val loaded by vm.reminders.collectAsStateWithLifecycle()
    val lists by appViewModel.lists.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val colors = AppTheme.colors
    val haptics = LocalHapticFeedback.current
    val completions = container.completions
    val now = LocalNow.current
    var sheet by rememberSaveable { mutableStateOf<ReminderSheetTarget?>(null) }
    var revealedId by remember { mutableStateOf<Long?>(null) }
    LaunchedEffect(now) { vm.refresh(now) }
    val reminders = loaded.orEmpty()
    val titleColor = if (kind == SmartKind.ALL) colors.textPrimary else kind.color
    val listState = rememberLazyListState()
    val titleGone = with(LocalDensity.current) { 40.dp.roundToPx() }
    val collapsed by remember(titleGone) {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > titleGone }
    }
    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }.collect { if (it) revealedId = null }
    }

    val emptyMessage = when (kind) {
        SmartKind.TODAY -> "Nothing due today."
        SmartKind.SCHEDULED -> "Reminders with a date show up here."
        SmartKind.ALL -> "Everything you add shows up here."
        SmartKind.COMPLETED -> "Completed reminders show up here."
    }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleButton(onClick = { navigator.pop(Screen.Smart(kind)) }) {
                ChevronIcon(colors.textPrimary, direction = ChevronDirection.LEFT, size = 26.dp, strokeWidth = 2.4.dp)
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                androidx.compose.animation.AnimatedVisibility(visible = collapsed, enter = fadeIn(), exit = fadeOut()) {
                    Text(kind.title, style = AppType.headline, color = titleColor)
                }
            }
            PillActions {
                IconSlot(onClick = { navigator.push(Screen.Search) }) {
                    Icon(AppIcons.Search, contentDescription = "Search", tint = colors.textPrimary, modifier = Modifier.size(22.dp))
                }
            }
        }
        LazyColumn(Modifier.weight(1f), state = listState, contentPadding = PaddingValues(bottom = 32.dp)) {
            item(key = "title") {
                Text(
                    kind.title,
                    style = AppType.largeTitle,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
                )
            }
            if (loaded != null && reminders.isEmpty()) {
                item(key = "empty") {
                    Box(Modifier.animateItem().fillParentMaxHeight(0.75f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        EmptyState(title = "Nothing Here", message = emptyMessage, icon = { SmartGlyph(kind, 44.dp) })
                    }
                }
            }
            items(reminders, key = { it.id }) { reminder ->
                val list = lists?.firstOrNull { it.id == reminder.listId }
                ReminderRow(
                    reminder = reminder,
                    listColor = AppTheme.listColor(list?.color ?: ListColor.BLUE),
                    modifier = Modifier.animateItem(),
                    checked = completions.isChecked(reminder),
                    onClick = { sheet = ReminderSheetTarget.Edit(reminder.id) },
                    onComplete = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        completions.toggle(reminder)
                    },
                    onDelete = { scope.launch { vm.deleteReminder(reminder) } },
                    onDetails = { sheet = ReminderSheetTarget.Edit(reminder.id) },
                    revealed = revealedId == reminder.id,
                    onRevealedChange = { revealedId = if (it) reminder.id else null },
                    listName = list?.name,
                )
            }
        }
    }
    SheetHost(sheet = sheet, onClose = { sheet = null }) { target ->
        ReminderSheet(target = target, container = container, lists = lists.orEmpty(), onClose = { sheet = null })
    }
}

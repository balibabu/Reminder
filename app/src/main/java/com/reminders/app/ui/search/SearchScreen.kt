package com.reminders.app.ui.search

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reminders.app.AppContainer
import com.reminders.app.data.ListColor
import com.reminders.app.ui.Navigator
import com.reminders.app.ui.SearchViewModel
import com.reminders.app.ui.components.ChevronDirection
import com.reminders.app.ui.components.EmptyState
import com.reminders.app.ui.components.ChevronIcon
import com.reminders.app.ui.components.CircleButton
import com.reminders.app.ui.components.ReminderRow
import com.reminders.app.ui.components.SearchPill
import com.reminders.app.ui.components.SheetHost
import com.reminders.app.ui.reminder.ReminderSheet
import com.reminders.app.ui.reminder.ReminderSheetTarget
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.theme.AppType
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(container: AppContainer, navigator: Navigator) {
    val vm: SearchViewModel = viewModel { SearchViewModel(container.repository) }
    val results by vm.results.collectAsStateWithLifecycle()
    val lists by vm.lists.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val colors = AppTheme.colors
    var query by rememberSaveable { mutableStateOf("") }
    var sheet by rememberSaveable { mutableStateOf<Long?>(null) }
    BackHandler(enabled = query.isNotEmpty(), onBack = {
        query = ""
        vm.setQuery("")
    })
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircleButton(onClick = { navigator.pop() }) {
                ChevronIcon(colors.textPrimary, direction = ChevronDirection.LEFT, size = 26.dp, strokeWidth = 2.4.dp)
            }
            Spacer(Modifier.size(12.dp))
            SearchPill(
                value = query,
                onValueChange = {
                    query = it
                    vm.setQuery(it)
                },
                onClear = {
                    query = ""
                    vm.setQuery("")
                },
                modifier = Modifier.weight(1f),
                autoFocus = true,
            )
        }
        if (query.isNotBlank() && results.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(top = 64.dp), contentAlignment = Alignment.Center) {
                EmptyState(
                    title = "No Results",
                    message = "No reminders match \"${query.trim()}\".",
                    icon = { Icon(Icons.Default.Search, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(32.dp)) },
                )
            }
        }
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 96.dp)) {
            items(results, key = { it.id }) { reminder ->
                val list = lists.firstOrNull { it.id == reminder.listId }
                ReminderRow(
                    reminder = reminder,
                    listColor = AppTheme.listColor(list?.color ?: ListColor.BLUE),
                    subtitleOverride = list?.name,
                    onClick = { sheet = reminder.id },
                    onComplete = { scope.launch { container.repository.setCompleted(listOf(reminder), !reminder.isCompleted) } },
                    onDetails = { sheet = reminder.id },
                )
            }
        }
    }
    SheetHost(sheet = sheet, onClose = { sheet = null }) { id ->
        ReminderSheet(target = ReminderSheetTarget.Edit(id), container = container, lists = lists, onClose = { sheet = null })
    }
}

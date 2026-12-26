package com.reminders.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reminders.app.AppContainer
import com.reminders.app.ui.listdetail.ListDetailScreen
import com.reminders.app.ui.mylists.MyListsScreen
import com.reminders.app.ui.search.SearchScreen
import com.reminders.app.ui.smart.SmartKind
import com.reminders.app.ui.smart.SmartListScreen
import com.reminders.app.ui.theme.AppTheme

sealed interface Screen {
    data object MyLists : Screen
    data class ListDetail(val listId: Long, val quickAdd: Boolean = false) : Screen
    data class Smart(val kind: SmartKind) : Screen
    data object Search : Screen
}

enum class SlideDirection { FORWARD, BACK }

class Navigator(initial: List<Screen>) {
    val stack = mutableStateListOf(*initial.toTypedArray())
    var direction: SlideDirection by mutableStateOf(SlideDirection.FORWARD)
        private set

    val current: Screen get() = stack.last()

    fun push(screen: Screen) {
        direction = SlideDirection.FORWARD
        stack.add(screen)
    }

    fun pop(): Boolean {
        if (stack.size <= 1) return false
        direction = SlideDirection.BACK
        stack.removeAt(stack.lastIndex)
        return true
    }

    fun popToRoot() {
        while (pop()) Unit
    }
}

@Composable
fun AppRoot(container: AppContainer, openListId: Long?, onOpenListConsumed: () -> Unit) {
    val navViewModel: NavViewModel = viewModel { NavViewModel(createSavedStateHandle(), openListId) }
    val navigator = navViewModel.navigator
    LaunchedEffect(navigator.stack.size, navigator.current) { navViewModel.save(navigator.stack) }
    LaunchedEffect(openListId) {
        if (openListId != null && openListId >= 0 && navigator.current != Screen.ListDetail(openListId)) {
            navigator.push(Screen.ListDetail(openListId))
        }
        onOpenListConsumed()
    }
    BackHandler(enabled = navigator.stack.size > 1) { navigator.pop() }
    val appViewModel: AppViewModel = viewModel { AppViewModel(container.repository, container.appContext) }
    AnimatedContent(
        targetState = navigator.current,
        transitionSpec = {
            val sign = if (navigator.direction == SlideDirection.FORWARD) 1 else -1
            (slideInHorizontally { it * sign } + fadeIn()) togetherWith
                (slideOutHorizontally { -it * sign / 4 } + fadeOut())
        },
        label = "screen",
    ) { screen ->
        ScreenBackground {
            when (screen) {
                Screen.MyLists -> MyListsScreen(appViewModel, navigator)
                is Screen.ListDetail -> ListDetailScreen(container, appViewModel, screen.listId, navigator, screen.quickAdd)
                is Screen.Smart -> SmartListScreen(container, appViewModel, screen.kind, navigator)
                Screen.Search -> SearchScreen(container, navigator)
            }
        }
    }
}

@Composable
fun ScreenBackground(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().background(AppTheme.colors.background)) {
        content()
    }
}

package com.reminders.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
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
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reminders.app.AppContainer
import com.reminders.app.ui.listdetail.ListDetailScreen
import com.reminders.app.ui.mylists.MyListsScreen
import com.reminders.app.ui.search.SearchScreen
import com.reminders.app.ui.smart.SmartKind
import com.reminders.app.ui.smart.SmartListScreen
import com.reminders.app.ui.theme.AppTheme
import com.reminders.app.ui.util.ProvideClock

sealed interface Screen {
    data object MyLists : Screen
    data class ListDetail(val listId: Long) : Screen
    data class Smart(val kind: SmartKind) : Screen
    data object Search : Screen
}

enum class SlideDirection { FORWARD, BACK }

class Navigator(initial: List<Screen>) {
    val stack = mutableStateListOf(*initial.toTypedArray())
    var direction: SlideDirection by mutableStateOf(SlideDirection.FORWARD)
        private set

    val current: Screen get() = stack.last()

    /** Goes to [screen]. If it is already open further down, returns to it instead of stacking a copy. */
    fun push(screen: Screen) {
        val open = stack.indexOf(screen)
        when {
            open == stack.lastIndex -> Unit
            open >= 0 -> {
                direction = SlideDirection.BACK
                stack.removeRange(open + 1, stack.size)
            }
            else -> {
                direction = SlideDirection.FORWARD
                stack.add(screen)
            }
        }
    }

    /** [from] stops a screen that is still sliding away from closing the one underneath. */
    fun pop(from: Screen? = null): Boolean {
        if (stack.size <= 1 || (from != null && from != current)) return false
        direction = SlideDirection.BACK
        stack.removeAt(stack.lastIndex)
        return true
    }

    fun popToRoot() {
        while (pop()) Unit
    }

    /** Shows [screen] directly on top of My Lists, as tapping a notification should. */
    fun open(screen: Screen) {
        if (current == screen) return
        popToRoot()
        push(screen)
    }
}

private const val SLIDE_MILLIS = 400
private val SlideEasing = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)

@Composable
fun AppRoot(container: AppContainer, openListId: Long?, onOpenListConsumed: () -> Unit) {
    val navViewModel: NavViewModel = viewModel { NavViewModel(createSavedStateHandle(), openListId) }
    val navigator = navViewModel.navigator
    // Keeps each open screen's scroll position and inputs while another screen covers it.
    val screens = rememberSaveableStateHolder()
    val kept = remember { mutableSetOf<String>() }
    val stack = navigator.stack.toList()
    LaunchedEffect(stack) {
        navViewModel.save(stack)
        val open = stack.map { it.toString() }.toSet()
        (kept - open).forEach(screens::removeState)
        kept.clear()
        kept.addAll(open)
    }
    LaunchedEffect(openListId) {
        if (openListId != null && openListId >= 0) navigator.open(Screen.ListDetail(openListId))
        onOpenListConsumed()
    }
    BackHandler(enabled = navigator.stack.size > 1) { navigator.pop() }
    val appViewModel: AppViewModel = viewModel { AppViewModel(container.repository, container.appContext) }
    ProvideClock {
        AnimatedContent(
            targetState = navigator.current,
            transitionSpec = {
                // As on iOS, the deeper screen stays on top and the one under it moves a third as far.
                val slide = tween<IntOffset>(SLIDE_MILLIS, easing = SlideEasing)
                val transform = if (navigator.direction == SlideDirection.FORWARD) {
                    slideInHorizontally(slide) { it } togetherWith slideOutHorizontally(slide) { -it / 3 }
                } else {
                    slideInHorizontally(slide) { -it / 3 } togetherWith slideOutHorizontally(slide) { it }
                }
                transform.apply { targetContentZIndex = navigator.stack.size.toFloat() }
            },
            label = "screen",
        ) { screen ->
            ScreenBackground(Modifier.ignoreInput(screen != navigator.current)) {
                screens.SaveableStateProvider(screen.toString()) {
                    when (screen) {
                        Screen.MyLists -> MyListsScreen(container, appViewModel, navigator)
                        is Screen.ListDetail -> ListDetailScreen(container, appViewModel, screen.listId, navigator)
                        is Screen.Smart -> SmartListScreen(container, appViewModel, screen.kind, navigator)
                        Screen.Search -> SearchScreen(container, navigator)
                    }
                }
            }
        }
    }
}

/** A screen that is sliding away takes no more taps, so a quick double tap can't act twice. */
private fun Modifier.ignoreInput(ignore: Boolean): Modifier = if (!ignore) {
    this
} else {
    pointerInput(Unit) {
        awaitPointerEventScope {
            while (true) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
        }
    }
}

@Composable
fun ScreenBackground(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.fillMaxSize().background(AppTheme.colors.background)) {
        content()
    }
}

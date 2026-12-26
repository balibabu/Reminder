package com.reminders.app.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.reminders.app.ui.Screen

class NavViewModel(private val savedState: SavedStateHandle, initialListId: Long?) : ViewModel() {
    val navigator: Navigator = Navigator(
        savedState.get<ArrayList<String>>(KEY_STACK)
            ?.mapNotNull(::screenFromKey)
            ?.takeIf { it.isNotEmpty() }
            ?: if (initialListId != null && initialListId >= 0) {
                listOf(Screen.MyLists, Screen.ListDetail(initialListId))
            } else {
                listOf(Screen.MyLists)
            },
    )

    fun save(stack: List<Screen>) {
        savedState[KEY_STACK] = ArrayList(stack.map(::screenKey))
    }

    private companion object {
        const val KEY_STACK = "nav_stack"
    }
}

private fun screenKey(screen: Screen): String = when (screen) {
    Screen.MyLists -> "m"
    Screen.Search -> "s"
    is Screen.ListDetail -> if (screen.quickAdd) "d:${screen.listId}:q" else "d:${screen.listId}"
}

private fun screenFromKey(key: String): Screen? = when {
    key == "m" -> Screen.MyLists
    key == "s" -> Screen.Search
    key.startsWith("d:") -> key.removePrefix("d:").removeSuffix(":q").toLongOrNull()?.let {
        Screen.ListDetail(it, quickAdd = key.endsWith(":q"))
    }
    else -> null
}

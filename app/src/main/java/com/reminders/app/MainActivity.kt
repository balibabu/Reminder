package com.reminders.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.reminders.app.schedule.WatchdogWorker
import com.reminders.app.ui.AppRoot
import com.reminders.app.ui.theme.ReminderTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val openListId = MutableStateFlow<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as ReminderApp).container
        // Only a fresh tap on a notification opens its list. A rotation, or reopening from
        // Recents, hands us the same old intent and must not jump there again.
        val fromHistory = (intent?.flags ?: 0) and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (savedInstanceState == null && !fromHistory) {
            openListId.value = intent?.getLongExtra(EXTRA_LIST_ID, -1L)?.takeIf { it >= 0 }
        }
        container.applicationScope.launch {
            container.repository.ensureDefaultList(getString(R.string.default_list_name))
            container.scheduler.syncAll()
        }
        WatchdogWorker.schedule(this)
        setContent {
            ReminderTheme {
                val pendingList by openListId.collectAsStateWithLifecycle()
                AppRoot(container, pendingList, onOpenListConsumed = { openListId.value = null })
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getLongExtra(EXTRA_LIST_ID, -1L).takeIf { it >= 0 }?.let { openListId.value = it }
    }

    companion object {
        const val EXTRA_LIST_ID = "com.reminders.app.extra.LIST_ID"
    }
}

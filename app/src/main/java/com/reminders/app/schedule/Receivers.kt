package com.reminders.app.schedule

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.reminders.app.ReminderApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FIRE) return
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        if (id < 0) return
        val pending = goAsync()
        val container = (context.applicationContext as ReminderApp).container
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                container.repository.fire(id)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_FIRE = "com.reminders.app.action.FIRE"
        const val EXTRA_ID = "com.reminders.app.extra.REMINDER_ID"
    }
}

class CompleteReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_COMPLETE) return
        val id = intent.getLongExtra(EXTRA_ID, -1L)
        if (id < 0) return
        val dueAt = intent.getLongExtra(EXTRA_DUE, -1L).takeIf { it >= 0 }
        val pending = goAsync()
        val container = (context.applicationContext as ReminderApp).container
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                container.repository.completeFromNotification(id, dueAt)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_COMPLETE = "com.reminders.app.action.COMPLETE"
        const val EXTRA_ID = "com.reminders.app.extra.COMPLETE_ID"
        const val EXTRA_DUE = "com.reminders.app.extra.COMPLETE_DUE"
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        val container = (context.applicationContext as ReminderApp).container
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                container.scheduler.syncAll()
            } finally {
                pending.finish()
            }
        }
    }
}

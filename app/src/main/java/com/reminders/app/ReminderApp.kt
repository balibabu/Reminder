package com.reminders.app

import android.app.Application
import android.content.Context
import com.reminders.app.data.AppDatabase
import com.reminders.app.data.ReminderRepository
import com.reminders.app.notify.NotificationHelper
import com.reminders.app.schedule.ReminderScheduler
import com.reminders.app.ui.PendingCompletions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val db = AppDatabase.build(context)
    val scheduler = ReminderScheduler(context.applicationContext, db.reminderDao())
    val notifications = NotificationHelper(context.applicationContext)
    val repository = ReminderRepository(db, scheduler, notifications)
    val completions = PendingCompletions(CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)) {
        repository.setCompleted(listOf(it), !it.isCompleted)
    }
}

class ReminderApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notifications.ensureChannel()
    }
}

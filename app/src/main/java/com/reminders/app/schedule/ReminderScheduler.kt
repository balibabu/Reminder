package com.reminders.app.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.reminders.app.data.ReminderDao
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.ZoneId
import kotlin.math.max

class ReminderScheduler(private val context: Context, private val reminderDao: ReminderDao) {
    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    private val lock = Mutex()

    val canScheduleExact: Boolean
        get() = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    /** Serialised, so an older snapshot can never overwrite the alarms of a newer one. */
    suspend fun syncAll() = lock.withLock {
        val now = System.currentTimeMillis()
        val reminders = reminderDao.getAll()
        reminders.forEach { alarmManager.cancel(pendingIntent(it.id)) }
        val zone = ZoneId.systemDefault()
        reminders.forEach { reminder ->
            val at = Occurrences.nextAlarmTime(reminder, now, zone) ?: return@forEach
            schedule(reminder.id, max(at, now + 1_000L))
        }
    }

    fun schedule(id: Long, at: Long) {
        val pendingIntent = pendingIntent(id)
        try {
            if (canScheduleExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent)
            }
        } catch (e: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pendingIntent)
        }
    }

    fun cancel(id: Long) {
        alarmManager.cancel(pendingIntent(id))
    }

    private fun pendingIntent(id: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        id.toInt(),
        Intent(context, AlarmReceiver::class.java)
            .setAction(AlarmReceiver.ACTION_FIRE)
            .putExtra(AlarmReceiver.EXTRA_ID, id),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

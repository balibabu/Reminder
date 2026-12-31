package com.reminders.app.notify

import android.Manifest
import android.content.Intent
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.reminders.app.MainActivity
import com.reminders.app.R
import com.reminders.app.data.Reminder
import com.reminders.app.data.ReminderList
import com.reminders.app.schedule.CompleteReceiver

class NotificationHelper(private val context: Context) {
    private val manager = NotificationManagerCompat.from(context)

    fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.channel_reminders),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = context.getString(R.string.channel_reminders_description)
            enableVibration(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
        }
        runCatching { manager.createNotificationChannel(channel) }
    }

    fun canNotify(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun show(reminder: Reminder, list: ReminderList?) {
        if (!canNotify()) return
        ensureChannel()
        val id = reminder.id.toInt()
        val contextText = when {
            reminder.notes.isNotBlank() -> reminder.notes
            else -> list?.name ?: context.getString(R.string.app_name)
        }
        val open = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java)
                .putExtra(MainActivity.EXTRA_LIST_ID, reminder.listId)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val complete = PendingIntent.getBroadcast(
            context,
            id,
            Intent(context, CompleteReceiver::class.java)
                .setAction(CompleteReceiver.ACTION_COMPLETE)
                .putExtra(CompleteReceiver.EXTRA_ID, reminder.id)
                .putExtra(CompleteReceiver.EXTRA_DUE, reminder.dueAt ?: -1L),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val accent = list?.color?.let { if (isDark()) it.dark else it.light }?.toInt()
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_reminder)
            .setContentTitle(reminder.title)
            .setContentText(contextText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contextText))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(open)
            .setColor(accent ?: 0)
            .addAction(0, context.getString(R.string.action_completed), complete)
            .build()
        runCatching { manager.notify(id, notification) }
    }

    fun cancel(id: Long) {
        manager.cancel(id.toInt())
    }

    private fun isDark(): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    companion object {
        const val CHANNEL_ID = "reminders"
    }
}

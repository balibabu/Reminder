package com.reminders.app.ui.setup

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.content.ContextCompat

data class ReliabilityState(
    val notifications: Boolean = true,
    val exactAlarms: Boolean = true,
    val battery: Boolean = false,
) {
    val allGranted: Boolean get() = notifications && exactAlarms && battery
}

object Reliability {
    fun check(context: Context): ReliabilityState {
        val notifications = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        val power = context.getSystemService(PowerManager::class.java)
        val battery = power.isIgnoringBatteryOptimizations(context.packageName)
        return ReliabilityState(notifications, exact, battery)
    }

    fun exactAlarmIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).setData(Uri.parse("package:${context.packageName}"))

    fun batteryIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}"))

    fun batteryListIntent(): Intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)

    fun oemHint(manufacturer: String): String? {
        val name = manufacturer.lowercase()
        return when {
            name.contains("xiaomi") || name.contains("redmi") || name.contains("poco") ->
                "On Xiaomi/Redmi/Poco, also open Security app → Permissions → Autostart and allow this app."
            name.contains("oppo") || name.contains("realme") ->
                "On Oppo/Realme, also allow Autostart for this app in Settings → Apps → this app → Battery usage."
            name.contains("vivo") || name.contains("iqoo") ->
                "On Vivo/iQoo, also enable Autostart for this app in i Manager → App manager."
            name.contains("huawei") || name.contains("honor") ->
                "On Huawei/Honor, also set App launch → this app → Manage manually → allow all in Settings → Apps."
            name.contains("samsung") ->
                "On Samsung, remove this app from Sleeping apps in Settings → Battery → Background usage limits."
            name.contains("oneplus") ->
                "On OnePlus, set Battery → this app → Don't optimize and allow Autostart."
            else -> null
        }
    }
}

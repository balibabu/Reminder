package com.reminders.app.ui.smart

import androidx.compose.ui.graphics.Color
import com.reminders.app.data.Reminder
import java.time.Instant
import java.time.ZoneId

enum class SmartKind(val title: String, val color: Color) {
    TODAY("Today", Color(0xFF0A84FF)),
    SCHEDULED("Scheduled", Color(0xFFFF453A)),
    ALL("All", Color(0xFF5E5CE6)),
    COMPLETED("Completed", Color(0xFF8E8E93)),
}

object SmartLists {
    fun filter(items: List<Reminder>, kind: SmartKind, now: Long, zone: ZoneId): List<Reminder> = when (kind) {
        SmartKind.TODAY -> {
            val endOfToday = endOfDay(now, zone)
            items.filter { !it.isCompleted && it.dueAt != null && it.dueAt < endOfToday }.sortedBy { it.dueAt }
        }
        SmartKind.SCHEDULED -> items.filter { !it.isCompleted && it.dueAt != null }.sortedBy { it.dueAt }
        SmartKind.ALL -> items.filter { !it.isCompleted }.sortedByDescending { it.createdAt }
        SmartKind.COMPLETED -> items.filter { it.isCompleted }.sortedByDescending { it.completedAt ?: 0L }
    }

    fun endOfDay(now: Long, zone: ZoneId): Long =
        Instant.ofEpochMilli(now).atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
}

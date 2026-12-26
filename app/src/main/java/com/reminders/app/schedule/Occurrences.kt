package com.reminders.app.schedule

import com.reminders.app.data.Reminder
import com.reminders.app.data.Repeat
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

object Occurrences {
    fun zoneOf(zoneId: String?, fallback: ZoneId): ZoneId =
        zoneId?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: fallback

    fun nextAfter(from: Long, repeat: String?, zone: ZoneId, after: Long): Long? {
        val (unit, interval) = Repeat.parse(repeat) ?: return null
        val step = interval.toLong()
        var time: ZonedDateTime = Instant.ofEpochMilli(from).atZone(zone)
        val anchorDay = time.dayOfMonth
        repeat(10_000) {
            time = when (unit) {
                Repeat.DAILY -> time.plusDays(step)
                Repeat.WEEKLY -> time.plusWeeks(step)
                Repeat.MONTHLY -> time.plusMonths(step).let { next ->
                    if (anchorDay <= next.month.length(next.toLocalDate().isLeapYear)) next.withDayOfMonth(anchorDay) else next
                }
                else -> time.plusYears(step)
            }
            val millis = time.toInstant().toEpochMilli()
            if (millis > after) return millis
        }
        return null
    }

    fun nextAlarmTime(reminder: Reminder, now: Long, fallbackZone: ZoneId): Long? {
        if (reminder.isCompleted || !reminder.hasTime) return null
        val due = reminder.dueAt ?: return null
        val notified = (reminder.lastNotifiedAt ?: 0L) >= due
        if (due > now) return due
        if (!notified) return due
        val repeat = reminder.repeat ?: return null
        return nextAfter(due, repeat, zoneOf(reminder.zoneId, fallbackZone), now)
    }

    fun shouldNotify(reminder: Reminder, now: Long, toleranceMillis: Long = 60_000L): Boolean {
        if (reminder.isCompleted || !reminder.hasTime) return false
        val due = reminder.dueAt ?: return false
        return due <= now + toleranceMillis
    }

    fun withCompletion(reminder: Reminder, completed: Boolean, now: Long, fallbackZone: ZoneId): Reminder {
        if (!completed) {
            val overdue = reminder.dueAt != null && reminder.dueAt <= now
            return reminder.copy(
                isCompleted = false,
                completedAt = null,
                lastNotifiedAt = if (overdue) now else reminder.lastNotifiedAt,
            )
        }
        val due = reminder.dueAt
        val repeat = reminder.repeat
        if (due != null && repeat != null) {
            val next = nextAfter(due, repeat, zoneOf(reminder.zoneId, fallbackZone), now)
            if (next != null) {
                return reminder.copy(dueAt = next, lastNotifiedAt = null, isCompleted = false, completedAt = null)
            }
        }
        return reminder.copy(isCompleted = true, completedAt = now)
    }

    fun suppressIfPast(reminder: Reminder, now: Long): Reminder {
        val due = reminder.dueAt ?: return reminder.copy(lastNotifiedAt = null)
        return reminder.copy(lastNotifiedAt = if (due <= now) now else null)
    }
}

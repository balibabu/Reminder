package com.reminders.app.schedule

import com.reminders.app.data.Reminder
import com.reminders.app.data.ReminderDraft
import com.reminders.app.data.Repeat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

object Occurrences {
    fun zoneOf(zoneId: String?, fallback: ZoneId): ZoneId =
        zoneId?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: fallback

    /**
     * The first occurrence later than both [from] and [after]. Occurrences are counted from
     * [anchorAt] (the start of the series), so a reminder on the 31st returns to the 31st after
     * February, and a time skipped by daylight saving only moves on that one day.
     */
    fun nextAfter(
        from: Long,
        repeat: String?,
        zone: ZoneId,
        after: Long,
        repeatEndAt: Long? = null,
        anchorAt: Long? = null,
        repeatEndCount: Int? = null,
    ): Long? {
        val (unit, interval) = Repeat.parse(repeat) ?: return null
        val chrono = when (unit) {
            Repeat.MINUTELY -> ChronoUnit.MINUTES
            Repeat.HOURLY -> ChronoUnit.HOURS
            Repeat.DAILY -> ChronoUnit.DAYS
            Repeat.WEEKLY -> ChronoUnit.WEEKS
            Repeat.MONTHLY -> ChronoUnit.MONTHS
            else -> ChronoUnit.YEARS
        }
        val anchor = Instant.ofEpochMilli(anchorAt ?: from).atZone(zone).toLocalDateTime()
        val floor = maxOf(from, after)
        val floorLocal = Instant.ofEpochMilli(floor).atZone(zone).toLocalDateTime()
        val lastDay = repeatEndAt?.let { dayOf(it, zone) }
        // Jump close to the answer, then walk forward.
        var n = (chrono.between(anchor, floorLocal) / interval - 1).coerceAtLeast(0)
        while (true) {
            if (repeatEndCount != null && n + 1 > repeatEndCount) return null
            val next = anchor.plus(n * interval, chrono).atZone(zone)
            if (lastDay != null && next.toLocalDate().isAfter(lastDay)) return null
            val millis = next.toInstant().toEpochMilli()
            if (millis > floor) return millis
            n++
        }
    }

    fun nextAlarmTime(reminder: Reminder, now: Long, fallbackZone: ZoneId): Long? {
        if (reminder.isCompleted || !reminder.hasTime) return null
        val due = reminder.dueAt ?: return null
        val notified = (reminder.lastNotifiedAt ?: 0L) >= due
        if (due > now) return due
        if (!notified) return due
        val repeat = reminder.repeat ?: return null
        val zone = zoneOf(reminder.zoneId, fallbackZone)
        return nextAfter(due, repeat, zone, now, reminder.repeatEndAt, reminder.anchorAt, reminder.repeatEndCount)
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
        if (due != null && reminder.repeat != null) {
            val zone = zoneOf(reminder.zoneId, fallbackZone)
            // A date-only reminder is due all day, so today's occurrence still counts.
            val after = if (reminder.hasTime) {
                now
            } else {
                dayOf(now, zone).atStartOfDay(zone).toInstant().toEpochMilli() - 1
            }
            val anchor = reminder.anchorAt ?: due
            val next = nextAfter(due, reminder.repeat, zone, after, reminder.repeatEndAt, anchor, reminder.repeatEndCount)
            if (next != null) {
                return reminder.copy(
                    dueAt = next,
                    anchorAt = anchor,
                    lastNotifiedAt = null,
                    isCompleted = false,
                    completedAt = null,
                )
            }
        }
        return reminder.copy(isCompleted = true, completedAt = now)
    }

    /**
     * The row to store when the editor saves [draft] over [old] (null for a new reminder).
     * Completion is left alone, so fixing a typo in a finished reminder keeps it finished.
     */
    fun applyDraft(old: Reminder?, draft: ReminderDraft, now: Long): Reminder {
        val dueAt = draft.dueAt()
        val zone = zoneOf(draft.zoneId, ZoneId.systemDefault())
        val repeat = draft.repeat.takeIf { dueAt != null }
        // An end date before the due date would silently stop the series, so drop it.
        val repeatEndAt = draft.repeatEndAt?.takeIf {
            repeat != null && dueAt != null && !dayOf(it, zone).isBefore(dayOf(dueAt, zone))
        }
        val repeatEndCount = draft.repeatEndCount?.takeIf { repeat != null && it > 0 }
        val rescheduled = old == null || old.dueAt != dueAt || old.hasTime != draft.hasTime
        val base = old ?: Reminder(listId = draft.listId, title = "", createdAt = now)
        val merged = base.copy(
            listId = draft.listId,
            title = draft.title.trim(),
            notes = draft.notes.trim(),
            dueAt = dueAt,
            hasTime = draft.hasTime,
            zoneId = draft.zoneId,
            repeat = repeat,
            repeatEndAt = repeatEndAt,
            repeatEndCount = repeatEndCount,
            anchorAt = when {
                repeat == null -> null
                rescheduled || old?.repeat != repeat -> dueAt
                else -> old?.anchorAt ?: dueAt
            },
        )
        // Only a new time resets the alert; renaming must not swallow one that is still coming.
        return if (rescheduled) suppressIfPast(merged, now) else merged
    }

    fun suppressIfPast(reminder: Reminder, now: Long): Reminder {
        val due = reminder.dueAt ?: return reminder.copy(lastNotifiedAt = null)
        return reminder.copy(lastNotifiedAt = if (due <= now) now else null)
    }

    private fun dayOf(millis: Long, zone: ZoneId): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()
}

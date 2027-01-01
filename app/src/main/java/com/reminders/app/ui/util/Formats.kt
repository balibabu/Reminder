package com.reminders.app.ui.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.chrono.IsoChronology
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeFormatterBuilder
import java.time.format.FormatStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

fun nextWholeHour(zone: ZoneId = ZoneId.systemDefault()): LocalTime =
    LocalTime.now(zone).plusHours(1).truncatedTo(ChronoUnit.HOURS)

object Formats {
    fun zone(zoneId: String?, fallback: ZoneId = ZoneId.systemDefault()): ZoneId =
        zoneId?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: fallback

    fun today(now: Long, zone: ZoneId): LocalDate = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()

    fun dateText(date: LocalDate, now: Long, zone: ZoneId, locale: Locale = Locale.getDefault()): String {
        val today = today(now, zone)
        val day = when {
            date == today -> "Today"
            date == today.plusDays(1) -> "Tomorrow"
            date == today.minusDays(1) -> "Yesterday"
            else -> null
        }
        if (day != null) return day
        return if (date.year == today.year) {
            date.format(DateTimeFormatter.ofPattern("MMM d", locale))
        } else {
            date.format(DateTimeFormatter.ofPattern("MMM d, yyyy", locale))
        }
    }

    fun sheetDateText(date: LocalDate, now: Long, zone: ZoneId, locale: Locale = Locale.getDefault()): String {
        val today = today(now, zone)
        return when {
            date == today -> "Today"
            date == today.plusDays(1) -> "Tomorrow"
            date == today.minusDays(1) -> "Yesterday"
            else -> date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", locale))
        }
    }

    fun listDateText(date: LocalDate, now: Long, zone: ZoneId, locale: Locale = Locale.getDefault()): String {
        val today = today(now, zone)
        return when {
            date == today -> "Today"
            date == today.plusDays(1) -> "Tomorrow"
            date == today.minusDays(1) -> "Yesterday"
            !date.isBefore(today) && date.isBefore(today.plusWeeks(1)) -> date.dayOfWeek.getDisplayName(java.time.format.TextStyle.FULL, locale)
            else -> date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT).withLocale(locale))
        }
    }

    /** [is24Hour] is the phone's clock setting; null keeps the locale's usual style. */
    fun timeText(dueAt: Long, zone: ZoneId, locale: Locale = Locale.getDefault(), is24Hour: Boolean? = null): String {
        val usual = DateTimeFormatterBuilder.getLocalizedDateTimePattern(null, FormatStyle.SHORT, IsoChronology.INSTANCE, locale)
        val usualIs24 = usual.contains('H') || usual.contains('k')
        val formatter = when {
            is24Hour == null || is24Hour == usualIs24 -> DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).withLocale(locale)
            is24Hour -> DateTimeFormatter.ofPattern("HH:mm", locale)
            else -> DateTimeFormatter.ofPattern("h:mm a", locale)
        }
        return Instant.ofEpochMilli(dueAt).atZone(zone).toLocalTime().format(formatter).replace('\u202F', ' ')
    }

    fun dueText(
        dueAt: Long,
        hasTime: Boolean,
        zone: ZoneId,
        now: Long,
        locale: Locale = Locale.getDefault(),
        is24Hour: Boolean? = null,
    ): String {
        val zoned = Instant.ofEpochMilli(dueAt).atZone(zone)
        val datePart = listDateText(zoned.toLocalDate(), now, zone, locale)
        return if (hasTime) "$datePart, ${timeText(dueAt, zone, locale, is24Hour)}" else datePart
    }

    fun isOverdue(dueAt: Long, hasTime: Boolean, now: Long, zone: ZoneId): Boolean {
        if (hasTime) return dueAt < now
        val dueDate = Instant.ofEpochMilli(dueAt).atZone(zone).toLocalDate()
        return dueDate.isBefore(today(now, zone))
    }

    fun zoneLabel(zoneId: String): String = zoneId.substringAfterLast('/').replace('_', ' ')

    fun timeParts(dueAt: Long, zone: ZoneId): Pair<Int, Int> {
        val time = Instant.ofEpochMilli(dueAt).atZone(zone).toLocalTime()
        return time.hour to time.minute
    }
}

package com.reminders.app.ui.smart

import com.reminders.app.data.Reminder
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class SmartListsTest {
    private val zone = ZoneId.of("Asia/Kathmandu")

    private fun at(date: String, time: String): Long =
        ZonedDateTime.of(LocalDate.parse(date), LocalTime.parse(time), zone).toInstant().toEpochMilli()

    private fun reminder(id: Long, dueAt: Long?, completed: Boolean = false, completedAt: Long? = null) =
        Reminder(id = id, listId = 1, title = "r$id", dueAt = dueAt, hasTime = dueAt != null, isCompleted = completed, completedAt = completedAt, createdAt = id)

    @Test
    fun todayIncludesOverdueAndExcludesTomorrowAndCompleted() {
        val now = at("2026-12-26", "10:00")
        val items = listOf(
            reminder(1, at("2026-12-25", "18:00")),
            reminder(2, at("2026-12-26", "23:30")),
            reminder(3, at("2026-12-27", "00:30")),
            reminder(4, at("2026-12-26", "09:00"), completed = true),
            reminder(5, null),
        )
        assertEquals(listOf(1L, 2L), SmartLists.filter(items, SmartKind.TODAY, now, zone).map { it.id })
    }

    @Test
    fun scheduledAndCompletedFilters() {
        val now = at("2026-12-26", "10:00")
        val items = listOf(
            reminder(1, at("2027-01-01", "09:00")),
            reminder(2, null),
            reminder(3, at("2026-12-26", "09:00"), completed = true, completedAt = 30L),
            reminder(4, null, completed = true, completedAt = 40L),
        )
        assertEquals(listOf(1L), SmartLists.filter(items, SmartKind.SCHEDULED, now, zone).map { it.id })
        assertEquals(listOf(4L, 3L), SmartLists.filter(items, SmartKind.COMPLETED, now, zone).map { it.id })
        assertEquals(listOf(2L, 1L), SmartLists.filter(items, SmartKind.ALL, now, zone).map { it.id })
    }

    @Test
    fun endOfDayIsLocalMidnight() {
        val now = at("2026-12-26", "10:00")
        assertEquals(at("2026-12-27", "00:00"), SmartLists.endOfDay(now, zone))
    }
}

package com.reminders.app.schedule

import com.reminders.app.data.Reminder
import com.reminders.app.data.Repeat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class OccurrencesTest {
    private val kathmandu = ZoneId.of("Asia/Kathmandu")
    private val newYork = ZoneId.of("America/New_York")

    private fun at(date: String, time: String, zone: ZoneId = kathmandu): Long =
        ZonedDateTime.of(LocalDate.parse(date), LocalTime.parse(time), zone).toInstant().toEpochMilli()

    private fun reminder(
        dueAt: Long?,
        repeat: String? = null,
        hasTime: Boolean = true,
        completed: Boolean = false,
        completedAt: Long? = null,
        lastNotifiedAt: Long? = null,
        zone: String = "Asia/Kathmandu",
    ) = Reminder(
        id = 1,
        listId = 1,
        title = "test",
        dueAt = dueAt,
        hasTime = hasTime,
        repeat = repeat,
        isCompleted = completed,
        completedAt = completedAt,
        lastNotifiedAt = lastNotifiedAt,
        zoneId = zone,
    )

    @Test
    fun dailyNextKeepsLocalTime() {
        val start = at("2026-12-26", "09:00")
        assertEquals(at("2026-12-27", "09:00"), Occurrences.nextAfter(start, Repeat.DAILY, kathmandu, start))
    }

    @Test
    fun dailyAcrossSpringForwardDstKeepsWallClock() {
        val start = at("2026-03-07", "09:00", newYork)
        val next = Occurrences.nextAfter(start, Repeat.DAILY, newYork, start)
        assertEquals(at("2026-03-08", "09:00", newYork), next)
        assertEquals(Duration.ofHours(23), Duration.ofMillis(next!! - start))
    }

    @Test
    fun weeklyAndYearlyAdvance() {
        val start = at("2026-12-26", "09:00")
        assertEquals(at("2027-01-02", "09:00"), Occurrences.nextAfter(start, Repeat.WEEKLY, kathmandu, start))
        assertEquals(at("2027-12-26", "09:00"), Occurrences.nextAfter(start, Repeat.YEARLY, kathmandu, start))
    }

    @Test
    fun monthlyClampsToEndOfMonth() {
        assertEquals(at("2027-02-28", "10:00"), Occurrences.nextAfter(at("2027-01-31", "10:00"), Repeat.MONTHLY, kathmandu, 0L))
    }

    @Test
    fun monthlyReturnsToAnchorDayAfterShortMonth() {
        val start = at("2027-01-31", "10:00")
        assertEquals(at("2027-03-31", "10:00"), Occurrences.nextAfter(start, Repeat.MONTHLY, kathmandu, at("2027-03-01", "00:00")))
        assertEquals(at("2028-02-29", "10:00"), Occurrences.nextAfter(at("2027-12-31", "10:00"), Repeat.MONTHLY, kathmandu, at("2028-02-01", "00:00")))
        assertEquals(at("2028-03-31", "10:00"), Occurrences.nextAfter(at("2027-12-31", "10:00"), Repeat.MONTHLY, kathmandu, at("2028-03-01", "00:00")))
    }

    @Test
    fun yearlyFromLeapDayClamps() {
        assertEquals(at("2029-02-28", "10:00"), Occurrences.nextAfter(at("2028-02-29", "10:00"), Repeat.YEARLY, kathmandu, 0L))
    }

    @Test
    fun nextAfterSkipsOccurrencesBeforeCutoff() {
        val start = at("2026-12-20", "09:00")
        val cutoff = at("2026-12-26", "12:00")
        assertEquals(at("2026-12-27", "09:00"), Occurrences.nextAfter(start, Repeat.DAILY, kathmandu, cutoff))
    }

    @Test
    fun nextAfterWithoutRepeatIsNull() {
        assertNull(Occurrences.nextAfter(at("2026-12-20", "09:00"), null, kathmandu, 0L))
    }

    @Test
    fun upcomingReminderSchedulesAtDueTime() {
        val due = at("2026-12-26", "09:00")
        assertEquals(due, Occurrences.nextAlarmTime(reminder(due), at("2026-12-26", "08:00"), kathmandu))
    }

    @Test
    fun overdueNeverNotifiedFiresImmediately() {
        val due = at("2026-12-26", "08:00")
        assertEquals(due, Occurrences.nextAlarmTime(reminder(due), at("2026-12-26", "09:00"), kathmandu))
    }

    @Test
    fun overdueAlreadyNotifiedNonRepeatingIsFinished() {
        val due = at("2026-12-26", "08:00")
        assertNull(Occurrences.nextAlarmTime(reminder(due, lastNotifiedAt = due), at("2026-12-26", "09:00"), kathmandu))
    }

    @Test
    fun overdueAlreadyNotifiedRepeatingAdvancesToNext() {
        val due = at("2026-12-26", "08:00")
        val next = Occurrences.nextAlarmTime(reminder(due, repeat = Repeat.DAILY, lastNotifiedAt = due), at("2026-12-26", "09:00"), kathmandu)
        assertEquals(at("2026-12-27", "08:00"), next)
    }

    @Test
    fun completedOrAllDayRemindersHaveNoAlarm() {
        val due = at("2026-12-26", "09:00")
        assertNull(Occurrences.nextAlarmTime(reminder(due, completed = true), at("2026-12-26", "08:00"), kathmandu))
        assertNull(Occurrences.nextAlarmTime(reminder(due, hasTime = false), at("2026-12-26", "08:00"), kathmandu))
        assertNull(Occurrences.nextAlarmTime(reminder(null), at("2026-12-26", "08:00"), kathmandu))
    }

    @Test
    fun shouldNotifyOnlyWhenDueIsReached() {
        val due = at("2026-12-26", "09:00")
        assertTrue(Occurrences.shouldNotify(reminder(due), at("2026-12-26", "09:00")))
        assertTrue(Occurrences.shouldNotify(reminder(due), at("2026-12-26", "09:00") + 30_000))
        assertFalse(Occurrences.shouldNotify(reminder(due), at("2026-12-26", "09:00") - 120_000))
        assertFalse(Occurrences.shouldNotify(reminder(due, completed = true), at("2026-12-26", "09:00")))
    }

    @Test
    fun completingNonRepeatingMarksCompleted() {
        val due = at("2026-12-26", "09:00")
        val now = at("2026-12-26", "10:00")
        val result = Occurrences.withCompletion(reminder(due), true, now, kathmandu)
        assertTrue(result.isCompleted)
        assertEquals(now, result.completedAt)
    }

    @Test
    fun completingRepeatingEarlyAdvancesToNextOccurrence() {
        val due = at("2026-12-26", "09:00")
        val result = Occurrences.withCompletion(reminder(due, repeat = Repeat.DAILY), true, at("2026-12-26", "08:00"), kathmandu)
        assertFalse(result.isCompleted)
        assertEquals(at("2026-12-27", "09:00"), result.dueAt)
        assertNull(result.lastNotifiedAt)
    }

    @Test
    fun completingRepeatingAfterItFiredDoesNotSkipAnOccurrence() {
        val due = at("2026-12-26", "09:00")
        val result = Occurrences.withCompletion(reminder(due, repeat = Repeat.DAILY, lastNotifiedAt = due + 300_000), true, at("2026-12-26", "09:10"), kathmandu)
        assertEquals(at("2026-12-27", "09:00"), result.dueAt)
        assertNull(result.lastNotifiedAt)
    }

    @Test
    fun uncompletingOverdueReminderSuppressesStaleAlert() {
        val due = at("2026-12-26", "09:00")
        val now = at("2026-12-26", "10:00")
        val result = Occurrences.withCompletion(reminder(due, completed = true, completedAt = now), false, now, kathmandu)
        assertFalse(result.isCompleted)
        assertEquals(now, result.lastNotifiedAt)
    }

    @Test
    fun uncompletingFutureReminderKeepsSchedule() {
        val due = at("2026-12-27", "09:00")
        val now = at("2026-12-26", "10:00")
        val result = Occurrences.withCompletion(reminder(due, completed = true), false, now, kathmandu)
        assertEquals(due, Occurrences.nextAlarmTime(result, now, kathmandu))
    }

    @Test
    fun invalidZoneFallsBackToProvidedZone() {
        assertEquals(kathmandu, Occurrences.zoneOf("Not/AZone", kathmandu))
        assertEquals(newYork, Occurrences.zoneOf(null, newYork))
    }

    @Test
    fun suppressIfPastMarksNotifiedOnlyForPastTimes() {
        val past = at("2026-12-26", "08:00")
        val future = at("2026-12-27", "08:00")
        val now = at("2026-12-26", "09:00")
        assertEquals(now, Occurrences.suppressIfPast(reminder(past), now).lastNotifiedAt)
        assertNull(Occurrences.suppressIfPast(reminder(future), now).lastNotifiedAt)
    }
}

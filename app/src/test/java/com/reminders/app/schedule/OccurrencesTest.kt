package com.reminders.app.schedule

import com.reminders.app.data.Reminder
import com.reminders.app.data.ReminderDraft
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

    @Test
    fun `completing after the end date keeps the reminder completed`() {
        val due = at("2026-12-26", "09:00")
        val ended = reminder(due, repeat = "DAILY").copy(repeatEndAt = at("2026-12-26", "00:00"))
        val result = Occurrences.withCompletion(ended, completed = true, now = at("2026-12-26", "09:05"), fallbackZone = kathmandu)
        assertTrue(result.isCompleted)
        assertNull(Occurrences.nextAlarmTime(result, at("2026-12-26", "09:05"), kathmandu))
    }

    @Test
    fun `completing before the end date advances to the next occurrence`() {
        val due = at("2026-12-26", "09:00")
        val ended = reminder(due, repeat = "DAILY").copy(repeatEndAt = at("2026-12-27", "00:00"))
        val result = Occurrences.withCompletion(ended, completed = true, now = at("2026-12-26", "09:05"), fallbackZone = kathmandu)
        assertFalse(result.isCompleted)
        assertEquals(at("2026-12-27", "09:00"), result.dueAt)
    }

    @Test
    fun `a month-end reminder keeps the 31st after being completed through February`() {
        var item = reminder(at("2027-01-31", "09:00"), repeat = "MONTHLY")
        item = Occurrences.withCompletion(item, true, at("2027-01-31", "09:05"), kathmandu)
        assertEquals(at("2027-02-28", "09:00"), item.dueAt)
        item = Occurrences.withCompletion(item, true, at("2027-02-28", "09:05"), kathmandu)
        assertEquals(at("2027-03-31", "09:00"), item.dueAt)
    }

    @Test
    fun `completing an overdue all-day reminder keeps today's occurrence`() {
        val item = reminder(at("2026-12-29", "00:00"), repeat = "DAILY", hasTime = false)
        val result = Occurrences.withCompletion(item, true, at("2026-12-30", "10:00"), kathmandu)
        assertEquals(at("2026-12-30", "00:00"), result.dueAt)
    }

    @Test
    fun `editing a completed reminder leaves it completed`() {
        val old = reminder(at("2026-12-26", "09:00"), completed = true, completedAt = 5L)
        val draft = ReminderDraft.from(old, kathmandu).copy(title = "renamed")
        val result = Occurrences.applyDraft(old, draft, at("2026-12-30", "10:00"))
        assertTrue(result.isCompleted)
        assertEquals(5L, result.completedAt)
    }

    @Test
    fun `renaming keeps the series start and a pending alert`() {
        val old = reminder(at("2027-02-28", "09:00"), repeat = "MONTHLY")
            .copy(anchorAt = at("2027-01-31", "09:00"))
        val draft = ReminderDraft.from(old, kathmandu).copy(title = "renamed")
        val result = Occurrences.applyDraft(old, draft, at("2027-02-28", "09:00") + 5_000)
        assertEquals(old.anchorAt, result.anchorAt)
        assertNull(result.lastNotifiedAt)
    }

    @Test
    fun `completing the last counted occurrence keeps the reminder completed`() {
        val anchor = at("2026-12-24", "09:00")
        val limited = reminder(at("2026-12-26", "09:00"), repeat = "DAILY").copy(anchorAt = anchor, repeatEndCount = 3)
        val result = Occurrences.withCompletion(limited, completed = true, now = at("2026-12-26", "09:05"), fallbackZone = kathmandu)
        assertTrue(result.isCompleted)
        assertNull(Occurrences.nextAlarmTime(result, at("2026-12-26", "09:05"), kathmandu))
    }

    @Test
    fun `completing before the count is used up advances to the next occurrence`() {
        val anchor = at("2026-12-24", "09:00")
        val limited = reminder(at("2026-12-25", "09:00"), repeat = "DAILY").copy(anchorAt = anchor, repeatEndCount = 3)
        val result = Occurrences.withCompletion(limited, completed = true, now = at("2026-12-25", "09:05"), fallbackZone = kathmandu)
        assertFalse(result.isCompleted)
        assertEquals(at("2026-12-26", "09:00"), result.dueAt)
    }

    @Test
    fun `the count is measured from the series start across month ends`() {
        var item = reminder(at("2027-01-31", "09:00"), repeat = "MONTHLY").copy(repeatEndCount = 2)
        item = Occurrences.withCompletion(item, true, at("2027-01-31", "09:05"), kathmandu)
        assertEquals(at("2027-02-28", "09:00"), item.dueAt)
        item = Occurrences.withCompletion(item, true, at("2027-02-28", "09:05"), kathmandu)
        assertTrue(item.isCompleted)
    }

    @Test
    fun `an end count survives only on a repeating reminder with a whole number`() {
        val draft = ReminderDraft(
            title = "x", listId = 1, date = LocalDate.parse("2027-01-10"), zoneId = kathmandu.id,
            repeat = "DAILY", repeatEndCount = 4,
        )
        assertEquals(4, Occurrences.applyDraft(null, draft, 0L).repeatEndCount)
        assertNull(Occurrences.applyDraft(null, draft.copy(repeatEndCount = 0), 0L).repeatEndCount)
        assertNull(Occurrences.applyDraft(null, draft.copy(repeat = null), 0L).repeatEndCount)
    }

    @Test
    fun `an end date before the due date is dropped`() {
        val draft = ReminderDraft(
            title = "x", listId = 1, date = LocalDate.parse("2027-01-10"), zoneId = kathmandu.id,
            repeat = "DAILY", repeatEndAt = at("2027-01-01", "00:00"),
        )
        assertNull(Occurrences.applyDraft(null, draft, 0L).repeatEndAt)
    }
}

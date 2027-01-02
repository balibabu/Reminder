package com.reminders.app.schedule

import com.reminders.app.data.Repeat
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class RepeatTest {
    private val zone = ZoneId.of("Asia/Kathmandu")

    private fun at(date: String): Long = ZonedDateTime.of(LocalDate.parse(date), LocalTime.of(9, 0), zone).toInstant().toEpochMilli()

    private fun day(millis: Long): String = ZonedDateTime.ofInstant(java.time.Instant.ofEpochMilli(millis), zone).toLocalDate().toString()

    @Test
    fun `encode drops the interval when it is one`() {
        assertEquals("DAILY", Repeat.encode("DAILY", 1))
        assertEquals("WEEKLY:3", Repeat.encode("WEEKLY", 3))
    }

    @Test
    fun `custom repeat offers every unit`() {
        assertEquals(Repeat.all, Repeat.units.map { it.first })
    }

    @Test
    fun `labels describe the interval`() {
        assertEquals("Never", Repeat.label(null))
        assertEquals("Every Minute", Repeat.label("MINUTELY"))
        assertEquals("Every 5 Minutes", Repeat.label("MINUTELY:5"))
        assertEquals("Hourly", Repeat.label("HOURLY"))
        assertEquals("Every 3 Hours", Repeat.label("HOURLY:3"))
        assertEquals("Daily", Repeat.label("DAILY"))
        assertEquals("Every 3 Days", Repeat.label("DAILY:3"))
        assertEquals("Every 2 Weeks", Repeat.label("WEEKLY:2"))
        assertEquals("Every 6 Months", Repeat.label("MONTHLY:6"))
        assertEquals("Yearly", Repeat.label("YEARLY:1"))
    }

    @Test
    fun `malformed values fall back safely`() {
        assertEquals("Never", Repeat.label("SECONDLY:3"))
        assertEquals("Never", Repeat.label(""))
        assertEquals("Monthly", Repeat.label("MONTHLY:x"))
        assertEquals("Daily", Repeat.label("DAILY:0"))
        assertNull(Repeat.parse(null))
        assertNull(Repeat.parse("BOGUS"))
    }

    @Test
    fun `every third day skips two days`() {
        val start = at("2026-12-01")
        val next = Occurrences.nextAfter(start, "DAILY:3", zone, start)
        assertEquals("2026-12-04", day(next!!))
        assertEquals("2026-12-07", day(Occurrences.nextAfter(start, "DAILY:3", zone, next)!!))
    }

    @Test
    fun `every other week adds fourteen days`() {
        val start = at("2026-12-01")
        assertEquals("2026-12-15", day(Occurrences.nextAfter(start, "WEEKLY:2", zone, start)!!))
    }

    @Test
    fun `every other month keeps the anchor day`() {
        val start = at("2026-01-31")
        val next = Occurrences.nextAfter(start, "MONTHLY:2", zone, start)
        assertEquals("2026-03-31", day(next!!))
        assertEquals("2026-05-31", day(Occurrences.nextAfter(start, "MONTHLY:2", zone, next)!!))
    }

    @Test
    fun `every other year adds two years`() {
        val start = at("2026-06-15")
        assertEquals("2028-06-15", day(Occurrences.nextAfter(start, "YEARLY:2", zone, start)!!))
    }

    @Test
    fun `the repeat menu leaves fine intervals to custom`() {
        assertEquals(listOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY"), Repeat.quick)
    }

    @Test
    fun `minute repeats stay on the minute`() {
        val start = at("2026-12-01")
        assertEquals(start + 15 * 60_000L, Occurrences.nextAfter(start, "MINUTELY:15", zone, start))
        assertEquals(start + 30 * 60_000L, Occurrences.nextAfter(start, "MINUTELY:15", zone, start + 15 * 60_000L))
    }

    @Test
    fun `hourly repeats on the hour`() {
        val start = at("2026-12-01")
        val next = Occurrences.nextAfter(start, "HOURLY", zone, start)
        assertEquals(at("2026-12-01") + 3_600_000L, next)
        assertEquals(at("2026-12-01") + 7_200_000L, Occurrences.nextAfter(start, "HOURLY", zone, next!!))
    }

    @Test
    fun `every third hour stays aligned to the start`() {
        val start = at("2026-12-01")
        assertEquals(start + 3 * 3_600_000L, Occurrences.nextAfter(start, "HOURLY:3", zone, start))
        val threeDaysLater = start + 72 * 3_600_000L
        assertEquals(threeDaysLater + 3 * 3_600_000L, Occurrences.nextAfter(start, "HOURLY:3", zone, threeDaysLater))
    }

    @Test
    fun `unknown unit never repeats`() {
        val start = at("2026-12-01")
        assertNull(Occurrences.nextAfter(start, "SECONDLY:3", zone, start))
    }
}

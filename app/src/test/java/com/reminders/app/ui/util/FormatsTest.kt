package com.reminders.app.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

class FormatsTest {
    private val zone = ZoneId.of("Asia/Kathmandu")
    private val us = Locale.US

    private fun at(date: String, time: String): Long =
        ZonedDateTime.of(LocalDate.parse(date), LocalTime.parse(time), zone).toInstant().toEpochMilli()

    @Test
    fun sheetDateTextUsesRelativeDaysAndFullWeekdayOtherwise() {
        val now = at("2026-12-26", "09:52")
        assertEquals("Today", Formats.sheetDateText(LocalDate.parse("2026-12-26"), now, zone, us))
        assertEquals("Tomorrow", Formats.sheetDateText(LocalDate.parse("2026-12-27"), now, zone, us))
        assertEquals("Wednesday, 30 December 2026", Formats.sheetDateText(LocalDate.parse("2026-12-30"), now, zone, us))
    }

    @Test
    fun dueTextCombinesRelativeDateAndTime() {
        val now = at("2026-12-26", "09:52")
        assertEquals("Tomorrow, 9:00 AM", Formats.dueText(at("2026-12-27", "09:00"), true, zone, now, us))
        assertEquals("Today, 10:00 AM", Formats.dueText(at("2026-12-26", "10:00"), true, zone, now, us))
    }

    @Test
    fun allDayDueTextShowsOnlyDate() {
        val now = at("2026-12-26", "09:52")
        assertEquals("Tomorrow", Formats.dueText(at("2026-12-27", "00:00"), false, zone, now, us))
    }

    @Test
    fun withinAWeekUsesWeekdayNameThenShortDate() {
        val now = at("2026-12-26", "09:52")
        assertEquals("Monday", Formats.listDateText(LocalDate.parse("2026-12-28"), now, zone, us))
        assertEquals("1/2/27", Formats.listDateText(LocalDate.parse("2027-01-02"), now, zone, us))
    }

    @Test
    fun sheetDateLabelUsesMonthName() {
        val now = at("2026-12-26", "09:52")
        assertEquals("Today", Formats.dateText(LocalDate.parse("2026-12-26"), now, zone, us))
        assertEquals("Dec 30", Formats.dateText(LocalDate.parse("2026-12-30"), now, zone, us))
        assertEquals("Jan 2, 2027", Formats.dateText(LocalDate.parse("2027-01-02"), now, zone, us))
    }

    @Test
    fun overdueRulesForTimedAndAllDay() {
        val now = at("2026-12-26", "09:52")
        assertTrue(Formats.isOverdue(at("2026-12-26", "09:00"), true, now, zone))
        assertFalse(Formats.isOverdue(at("2026-12-26", "10:00"), true, now, zone))
        assertTrue(Formats.isOverdue(at("2026-12-25", "00:00"), false, now, zone))
        assertFalse(Formats.isOverdue(at("2026-12-26", "00:00"), false, now, zone))
    }

    @Test
    fun zoneLabelUsesCityName() {
        assertEquals("Kathmandu", Formats.zoneLabel("Asia/Kathmandu"))
        assertEquals("New York", Formats.zoneLabel("America/New_York"))
    }

    @Test
    fun zoneFallsBackForUnknownIds() {
        assertEquals(zone, Formats.zone("Mars/Olympus", zone))
        assertEquals(zone, Formats.zone(null, zone))
    }
}

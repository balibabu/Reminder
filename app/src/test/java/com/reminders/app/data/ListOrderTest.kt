package com.reminders.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class ListOrderTest {
    private val lists = listOf(
        ReminderList(9, "Home", ListColor.GREEN, 0),
        ReminderList(2, "Work", ListColor.RED, 3),
        ReminderList(6, "Home", ListColor.BLUE, 5),
    )

    @Test
    fun `move in either direction uses displayed order even after deletions`() {
        val moved = lists.moving(9, 6)
        assertEquals(listOf(lists[1], lists[2], lists[0]), moved)
        assertEquals(lists, moved.moving(9, 2))
    }

    @Test
    fun `dropping in place or moving a deleted list leaves order untouched`() {
        assertSame(lists, lists.moving(2, 2))
        assertSame(lists, lists.moving(8, 2))
        assertSame(lists, lists.moving(9, 8))
    }
}

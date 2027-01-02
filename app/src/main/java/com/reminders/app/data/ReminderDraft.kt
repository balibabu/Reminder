package com.reminders.app.data

import com.reminders.app.schedule.Occurrences
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

data class ReminderDraft(
    val title: String = "",
    val notes: String = "",
    val listId: Long = 0,
    val date: LocalDate? = null,
    val time: LocalTime? = null,
    val zoneId: String = ZoneId.systemDefault().id,
    val repeat: String? = null,
    val repeatEndAt: Long? = null,
    val repeatEndCount: Int? = null,
) : java.io.Serializable {
    val hasDate: Boolean get() = date != null
    val hasTime: Boolean get() = time != null

    fun dueAt(): Long? = date?.let { date ->
        date.atTime(time ?: LocalTime.MIDNIGHT).atZone(ZoneId.of(zoneId)).toInstant().toEpochMilli()
    }

    companion object {
        fun from(reminder: Reminder, fallbackZone: ZoneId): ReminderDraft {
            val zone = Occurrences.zoneOf(reminder.zoneId, fallbackZone)
            val due = reminder.dueAt?.let { Instant.ofEpochMilli(it).atZone(zone) }
            return ReminderDraft(
                title = reminder.title,
                notes = reminder.notes,
                listId = reminder.listId,
                date = due?.toLocalDate(),
                time = if (reminder.hasTime) due?.toLocalTime() else null,
                zoneId = zone.id,
                repeat = reminder.repeat,
                repeatEndAt = reminder.repeatEndAt,
                repeatEndCount = reminder.repeatEndCount,
            )
        }

        fun newIn(listId: Long): ReminderDraft = ReminderDraft(listId = listId)
    }
}

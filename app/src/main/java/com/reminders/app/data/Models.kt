package com.reminders.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

object SortMode {
    const val MANUAL = "MANUAL"
    const val DUE_DATE = "DUE_DATE"
    const val CREATED = "CREATED"
    const val TITLE = "TITLE"

    val all = listOf(MANUAL, DUE_DATE, CREATED, TITLE)

    fun label(mode: String): String = when (mode) {
        DUE_DATE -> "Due Date"
        CREATED -> "Creation Date"
        TITLE -> "Title"
        else -> "Manual"
    }
}

object Repeat {
    const val DAILY = "DAILY"
    const val WEEKLY = "WEEKLY"
    const val MONTHLY = "MONTHLY"
    const val YEARLY = "YEARLY"

    val all = listOf(DAILY, WEEKLY, MONTHLY, YEARLY)

    fun label(repeat: String?): String = when (repeat) {
        DAILY -> "Daily"
        WEEKLY -> "Weekly"
        MONTHLY -> "Monthly"
        YEARLY -> "Yearly"
        else -> "Never"
    }
}

enum class ListColor(val dark: Long, val light: Long) {
    RED(0xFFFF453A, 0xFFFF3B30),
    ORANGE(0xFFFF9F0A, 0xFFFF9500),
    YELLOW(0xFFFFD60A, 0xFFFFCC00),
    GREEN(0xFF34C759, 0xFF34C759),
    BLUE(0xFF0A84FF, 0xFF007AFF),
    PURPLE(0xFFBF5AF2, 0xFFAF52DE),
    TAN(0xFFAC8E68, 0xFFA2845E),
}

@Entity(tableName = "lists")
data class ReminderList(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val color: ListColor,
    val position: Int,
    val sortMode: String = SortMode.MANUAL,
    val showCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
) : java.io.Serializable

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = ReminderList::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("listId")],
)
data class Reminder(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val listId: Long,
    val title: String,
    val notes: String = "",
    val dueAt: Long? = null,
    val hasTime: Boolean = false,
    val zoneId: String? = null,
    val repeat: String? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val lastNotifiedAt: Long? = null,
    val position: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
)

data class ListCount(val listId: Long, val count: Int)

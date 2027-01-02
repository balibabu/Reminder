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
    const val MINUTELY = "MINUTELY"
    const val HOURLY = "HOURLY"
    const val DAILY = "DAILY"
    const val WEEKLY = "WEEKLY"
    const val MONTHLY = "MONTHLY"
    const val YEARLY = "YEARLY"

    val all = listOf(MINUTELY, HOURLY, DAILY, WEEKLY, MONTHLY, YEARLY)
    val quick = listOf(DAILY, WEEKLY, MONTHLY, YEARLY)
    val units = listOf(MINUTELY to "Minute", HOURLY to "Hour", DAILY to "Day", WEEKLY to "Week", MONTHLY to "Month", YEARLY to "Year")

    fun encode(unit: String, interval: Int): String = if (interval <= 1) unit else "$unit:$interval"

    fun parse(repeat: String?): Pair<String, Int>? {
        if (repeat == null) return null
        val unit = repeat.substringBefore(':')
        if (unit !in all) return null
        val interval = repeat.substringAfter(':', "1").toIntOrNull() ?: 1
        return unit to interval.coerceAtLeast(1)
    }

    fun label(repeat: String?): String {
        val (unit, interval) = parse(repeat) ?: return "Never"
        val (singular, plural) = when (unit) {
            MINUTELY -> "Every Minute" to "Minutes"
            HOURLY -> "Hourly" to "Hours"
            DAILY -> "Daily" to "Days"
            WEEKLY -> "Weekly" to "Weeks"
            MONTHLY -> "Monthly" to "Months"
            else -> "Yearly" to "Years"
        }
        return if (interval <= 1) singular else "Every $interval $plural"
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
    PINK(0xFFFF375F, 0xFFFF2D55),
    TEAL(0xFF64D2FF, 0xFF30B0C7),
    INDIGO(0xFF5E5CE6, 0xFF5856D6),
    MINT(0xFF66D4CF, 0xFF00C7BE),
    GRAY(0xFF8E8E93, 0xFF8E8E93),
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
    val icon: String? = null,
) : java.io.Serializable

internal fun List<ReminderList>.moving(id: Long, targetId: Long): List<ReminderList> {
    val from = indexOfFirst { it.id == id }
    val to = indexOfFirst { it.id == targetId }
    if (from == to || from < 0 || to < 0) return this
    return toMutableList().apply { add(to, removeAt(from)) }
}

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
    val repeatEndAt: Long? = null,
    val repeatEndCount: Int? = null,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val lastNotifiedAt: Long? = null,
    val position: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    /** Where a repeating series started. Later dates are counted from here so they never drift. */
    val anchorAt: Long? = null,
)

data class ListCount(val listId: Long, val count: Int)

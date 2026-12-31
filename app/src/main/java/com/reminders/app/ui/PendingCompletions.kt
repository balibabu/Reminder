package com.reminders.app.ui

import androidx.compose.runtime.mutableStateMapOf
import com.reminders.app.data.Reminder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Holds a tapped circle for a moment before saving, as iOS does: the fill is seen, a second tap
 * undoes it, and only then does the row leave the list. Lives in the app container so that
 * scrolling or leaving the screen doesn't lose the tap.
 */
class PendingCompletions(
    private val scope: CoroutineScope,
    private val commit: suspend (Reminder) -> Unit,
) {
    private val held = mutableStateMapOf<Long, Reminder>()
    private val jobs = HashMap<Long, Job>()

    /** What the circle should show for this row right now. */
    fun isChecked(reminder: Reminder): Boolean {
        val tapped = held[reminder.id]
        val flipped = tapped != null &&
            tapped.isCompleted == reminder.isCompleted && tapped.dueAt == reminder.dueAt
        return if (flipped) !reminder.isCompleted else reminder.isCompleted
    }

    fun toggle(reminder: Reminder) {
        val id = reminder.id
        val undo = isChecked(reminder) != reminder.isCompleted
        jobs.remove(id)?.cancel()
        held.remove(id)
        if (undo) return
        held[id] = reminder
        jobs[id] = scope.launch {
            delay(HOLD_MILLIS)
            commit(reminder)
            // Stay checked until the database change has reached the screen.
            delay(SETTLE_MILLIS)
            if (held[id] === reminder) held.remove(id)
        }
    }

    private companion object {
        const val HOLD_MILLIS = 1_100L
        const val SETTLE_MILLIS = 500L
    }
}

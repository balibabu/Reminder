package com.reminders.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderListDao {
    @Query("SELECT * FROM lists ORDER BY position, id")
    fun observeAll(): Flow<List<ReminderList>>

    @Query("SELECT * FROM lists ORDER BY position, id")
    suspend fun getAll(): List<ReminderList>

    @Query("SELECT * FROM lists WHERE id = :id")
    suspend fun getById(id: Long): ReminderList?

    @Query("SELECT * FROM lists WHERE id = :id")
    fun observeById(id: Long): Flow<ReminderList?>

    @Query("SELECT COUNT(*) FROM lists")
    suspend fun count(): Int

    @Query("SELECT COALESCE(MAX(position), -1) FROM lists")
    suspend fun maxPosition(): Int

    @Insert
    suspend fun insert(list: ReminderList): Long

    @Query("UPDATE lists SET position = :position WHERE id = :id")
    suspend fun setPosition(id: Long, position: Int)

    @Update
    suspend fun update(list: ReminderList)

    @Delete
    suspend fun delete(list: ReminderList)
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders WHERE listId = :listId ORDER BY position, id")
    fun observeForList(listId: Long): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders")
    suspend fun getAll(): List<Reminder>

    @Query("SELECT * FROM reminders ORDER BY listId, position, id")
    fun observeAll(): Flow<List<Reminder>>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): Reminder?

    @Query("SELECT listId, COUNT(*) AS count FROM reminders WHERE isCompleted = 0 GROUP BY listId")
    fun observeCounts(): Flow<List<ListCount>>

    @Query(
        "SELECT * FROM reminders WHERE isCompleted = 0 AND " +
            "(title LIKE '%' || :query || '%' ESCAPE '\\' OR notes LIKE '%' || :query || '%' ESCAPE '\\') " +
            "ORDER BY COALESCE(dueAt, 9223372036854775807), createdAt",
    )
    fun search(query: String): Flow<List<Reminder>>

    @Query("SELECT COALESCE(MAX(position), -1) FROM reminders WHERE listId = :listId")
    suspend fun maxPosition(listId: Long): Int

    @Query("SELECT id FROM reminders WHERE listId = :listId")
    suspend fun idsInList(listId: Long): List<Long>

    @Query("UPDATE reminders SET lastNotifiedAt = :at WHERE id = :id")
    suspend fun markNotified(id: Long, at: Long)

    @Query("DELETE FROM reminders WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)

    @Insert
    suspend fun insert(reminder: Reminder): Long

    @Update
    suspend fun update(reminder: Reminder)

    @Update
    suspend fun updateAll(reminders: List<Reminder>)

    @Delete
    suspend fun delete(reminder: Reminder)
}

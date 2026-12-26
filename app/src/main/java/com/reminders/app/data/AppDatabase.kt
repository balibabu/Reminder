package com.reminders.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ReminderList::class, Reminder::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun listDao(): ReminderListDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        fun build(context: Context): AppDatabase = Room.databaseBuilder(
            context.createDeviceProtectedStorageContext(),
            AppDatabase::class.java,
            "reminders.db",
        ).build()
    }
}

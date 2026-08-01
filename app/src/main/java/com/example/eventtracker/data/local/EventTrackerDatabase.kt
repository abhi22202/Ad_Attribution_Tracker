package com.example.eventtracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [PendingEventEntity::class, ProcessedEventEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class EventTrackerDatabase : RoomDatabase() {
    abstract fun pendingEventDao(): PendingEventDao
    abstract fun processedEventDao(): ProcessedEventDao

    companion object {
        @Volatile
        private var instance: EventTrackerDatabase? = null

        fun getInstance(context: Context): EventTrackerDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    EventTrackerDatabase::class.java,
                    "event_tracker.db",
                ).build().also { instance = it }
            }
        }
    }
}

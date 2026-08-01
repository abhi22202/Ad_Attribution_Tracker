package com.example.eventtracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProcessedEventDao {

    @Insert
    suspend fun insert(event: ProcessedEventEntity): Long

    @Query("SELECT * FROM processed_events ORDER BY processedAt DESC")
    fun observeAll(): Flow<List<ProcessedEventEntity>>

    @Query("SELECT COUNT(*) FROM processed_events")
    fun observeTotalCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM processed_events WHERE type = :type")
    fun observeCountByType(type: String): Flow<Int>

    @Query("SELECT COUNT(DISTINCT sessionId) FROM processed_events WHERE type = 'VISIT'")
    fun observeUniqueVisitSessions(): Flow<Int>

    @Query("SELECT COUNT(*) FROM processed_events WHERE type = :type")
    suspend fun countByType(type: String): Int

    @Query("SELECT COUNT(*) FROM processed_events WHERE type = :type AND sessionId = :sessionId")
    suspend fun countByTypeAndSession(type: String, sessionId: String): Int
}

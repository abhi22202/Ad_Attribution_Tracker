package com.example.eventtracker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingEventDao {

    @Insert
    suspend fun insert(event: PendingEventEntity): Long

    @Query("SELECT * FROM pending_events WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PendingEventEntity?

    @Query(
        """
        SELECT * FROM pending_events
        WHERE status IN ('PENDING', 'FAILED')
          AND nextAttemptAt <= :now
        ORDER BY timestamp ASC
        LIMIT 1
        """
    )
    suspend fun getNextReady(now: Long): PendingEventEntity?

    @Query(
        """
        SELECT * FROM pending_events
        WHERE status IN ('PENDING', 'PROCESSING')
        ORDER BY timestamp DESC
        """
    )
    fun observeInProgress(): Flow<List<PendingEventEntity>>

    @Query(
        """
        SELECT * FROM pending_events
        WHERE status = 'FAILED'
        ORDER BY nextAttemptAt ASC
        """
    )
    fun observeFailed(): Flow<List<PendingEventEntity>>

    @Query("SELECT COUNT(*) FROM pending_events WHERE type = :type")
    suspend fun countByType(type: String): Int

    @Query("SELECT COUNT(*) FROM pending_events WHERE type = :type AND sessionId = :sessionId")
    suspend fun countByTypeAndSession(type: String, sessionId: String): Int

    @Query(
        """
        UPDATE pending_events
        SET status = :status
        WHERE id = :id
        """
    )
    suspend fun updateStatus(id: Long, status: String)

    @Query(
        """
        UPDATE pending_events
        SET status = 'FAILED',
            retryCount = retryCount + 1,
            nextAttemptAt = :nextAttemptAt
        WHERE id = :id
        """
    )
    suspend fun markFailed(id: Long, nextAttemptAt: Long)

    @Query("DELETE FROM pending_events WHERE id = :id")
    suspend fun deleteById(id: Long)

    // After a crash midProcess, put those rows back into the retry pipeline.
    @Query(
        """
        UPDATE pending_events
        SET status = 'FAILED', nextAttemptAt = :now
        WHERE status = 'PROCESSING'
        """
    )
    suspend fun recoverStuckProcessing(now: Long)
}

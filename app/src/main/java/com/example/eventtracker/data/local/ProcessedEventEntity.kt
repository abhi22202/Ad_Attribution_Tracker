package com.example.eventtracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.eventtracker.data.model.EventType

/**
 * Successfully ingested events — source of truth for the Statistics screen.
 */
@Entity(tableName = "processed_events")
data class ProcessedEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val timestamp: Long,
    val sessionId: String,
    val processedAt: Long,
)

fun ProcessedEventEntity.eventType(): EventType =
    EventType.fromRaw(type) ?: EventType.VISIT

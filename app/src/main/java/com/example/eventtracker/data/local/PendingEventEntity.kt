package com.example.eventtracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.eventtracker.data.model.EventStatus
import com.example.eventtracker.data.model.EventType


 //Events that are not yet successfully ingested.
 //Survives process death

@Entity(tableName = "pending_events")
data class PendingEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val timestamp: Long,
    val sessionId: String,
    val status: String = EventStatus.PENDING.name,
    val retryCount: Int = 0,
    val nextAttemptAt: Long = 0L,
)

fun PendingEventEntity.eventType(): EventType =
    EventType.fromRaw(type) ?: EventType.VISIT

fun PendingEventEntity.eventStatus(): EventStatus =
    runCatching { EventStatus.valueOf(status) }.getOrDefault(EventStatus.PENDING)

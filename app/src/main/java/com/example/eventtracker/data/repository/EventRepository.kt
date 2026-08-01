package com.example.eventtracker.data.repository

import com.example.eventtracker.data.local.PendingEventDao
import com.example.eventtracker.data.local.PendingEventEntity
import com.example.eventtracker.data.local.ProcessedEventDao
import com.example.eventtracker.data.local.ProcessedEventEntity
import com.example.eventtracker.data.model.EventStatus
import com.example.eventtracker.data.model.EventType
import com.example.eventtracker.domain.EventJsonParser
import com.example.eventtracker.domain.SessionManager
import kotlinx.coroutines.flow.Flow

sealed class ReportResult {
    data class Accepted(val id: Long, val type: EventType) : ReportResult()
    data class Rejected(val type: EventType, val reason: String) : ReportResult()
}

data class BatchReportResult(
    val results: List<ReportResult>,
) {
    val acceptedCount: Int get() = results.count { it is ReportResult.Accepted }
    val rejectedCount: Int get() = results.count { it is ReportResult.Rejected }
}

class EventRepository(
    private val pendingDao: PendingEventDao,
    private val processedDao: ProcessedEventDao,
    private val sessionManager: SessionManager,
) {

    val sessionId: String get() = sessionManager.sessionId

    fun observeInProgress(): Flow<List<PendingEventEntity>> = pendingDao.observeInProgress()

    fun observeFailed(): Flow<List<PendingEventEntity>> = pendingDao.observeFailed()

    fun observeProcessed(): Flow<List<ProcessedEventEntity>> = processedDao.observeAll()

    fun observeTotalProcessed(): Flow<Int> = processedDao.observeTotalCount()

    fun observeUniqueVisits(): Flow<Int> = processedDao.observeUniqueVisitSessions()

    fun observeCount(type: EventType): Flow<Int> = processedDao.observeCountByType(type.name)

    //Api
    suspend fun reportEventsFromJson(json: String): Result<BatchReportResult> {
        val types = EventJsonParser.parse(json).getOrElse { return Result.failure(it) }
        val results = types.map { type -> reportEvent(type) }
        return Result.success(BatchReportResult(results))
    }

    suspend fun reportEvent(type: EventType): ReportResult {
        val rejection = dedupeReason(type)
        if (rejection != null) {
            return ReportResult.Rejected(type, rejection)
        }

        val now = System.currentTimeMillis()
        val id = pendingDao.insert(
            PendingEventEntity(
                type = type.name,
                timestamp = now,
                sessionId = sessionManager.sessionId,
                status = EventStatus.PENDING.name,
                retryCount = 0,
                nextAttemptAt = now,
            ),
        )
        return ReportResult.Accepted(id, type)
    }


     //Install → once ever (check pending + processed).
     // Visit  → once per cold-start sessionId.
     //Others  → always allowed.

    private suspend fun dedupeReason(type: EventType): String? {
        return when (type) {
            EventType.INSTALL -> {
                val pending = pendingDao.countByType(EventType.INSTALL.name)
                val processed = processedDao.countByType(EventType.INSTALL.name)
                if (pending + processed > 0) {
                    "INSTALL already recorded — skipped"
                } else {
                    null
                }
            }

            EventType.VISIT -> {
                val session = sessionManager.sessionId
                val pending = pendingDao.countByTypeAndSession(EventType.VISIT.name, session)
                val processed = processedDao.countByTypeAndSession(EventType.VISIT.name, session)
                if (pending + processed > 0) {
                    "VISIT already recorded for this session — skipped"
                } else {
                    null
                }
            }

            EventType.ADD_TO_CART, EventType.PURCHASE -> null
        }
    }
}

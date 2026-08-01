package com.example.eventtracker.worker

import com.example.eventtracker.data.local.PendingEventDao
import com.example.eventtracker.data.local.ProcessedEventDao
import com.example.eventtracker.data.local.ProcessedEventEntity
import com.example.eventtracker.data.model.EventStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Simulates backend ingestion:
 * - random delay 1–5 seconds
 * - 20% failure rate
 * - continuous retry until success
 *
 * Runs in the Application coroutine scope so work continues while the app is alive.
 * Pending rows live in Room, so a force-stop still keeps events for the next launch.
 */
class EventIngestionWorker(
    private val pendingDao: PendingEventDao,
    private val processedDao: ProcessedEventDao,
    private val scope: CoroutineScope,
) {
    @Volatile
    private var started = false

    fun start() {
        if (started) return
        started = true

        scope.launch {
            // If the process died while status was PROCESSING, recover those rows.
            pendingDao.recoverStuckProcessing(System.currentTimeMillis())

            while (isActive) {
                val now = System.currentTimeMillis()
                val event = pendingDao.getNextReady(now)
                if (event == null) {
                    delay(POLL_IDLE_MS)
                    continue
                }

                pendingDao.updateStatus(event.id, EventStatus.PROCESSING.name)

                // Assignment: random delay between ingestion calls (1–5 seconds).
                delay(Random.nextLong(MIN_DELAY_MS, MAX_DELAY_MS + 1))

                val success = Random.nextFloat() >= FAILURE_RATE
                if (success) {
                    processedDao.insert(
                        ProcessedEventEntity(
                            type = event.type,
                            timestamp = event.timestamp,
                            sessionId = event.sessionId,
                            processedAt = System.currentTimeMillis(),
                        ),
                    )
                    pendingDao.deleteById(event.id)
                } else {
                    // Stay on Failed / Retrying long enough to be visible in the UI.
                    pendingDao.markFailed(
                        id = event.id,
                        nextAttemptAt = System.currentTimeMillis() + RETRY_BACKOFF_MS,
                    )
                }
            }
        }
    }

    companion object {
        private const val MIN_DELAY_MS = 1_000L
        private const val MAX_DELAY_MS = 5_000L
        /** Assignment: ~20% random failure rate. */
        private const val FAILURE_RATE = 0.20f
        /** How long a failed event stays on the Failed tab before retry. */
        private const val RETRY_BACKOFF_MS = 6_000L
        private const val POLL_IDLE_MS = 400L
    }
}

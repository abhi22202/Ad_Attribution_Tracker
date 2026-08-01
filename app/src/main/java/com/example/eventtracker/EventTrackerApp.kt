package com.example.eventtracker

import android.app.Application
import com.example.eventtracker.data.local.EventTrackerDatabase
import com.example.eventtracker.data.repository.EventRepository
import com.example.eventtracker.domain.SessionManager
import com.example.eventtracker.worker.EventIngestionWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob


class EventTrackerApp : Application() {

    private val appJob = SupervisorJob()
    val applicationScope = CoroutineScope(appJob + Dispatchers.IO)

    lateinit var sessionManager: SessionManager
        private set
    lateinit var repository: EventRepository
        private set
    lateinit var ingestionWorker: EventIngestionWorker
        private set

    override fun onCreate() {
        super.onCreate()

        sessionManager = SessionManager()
        val db = EventTrackerDatabase.getInstance(this)
        repository = EventRepository(
            pendingDao = db.pendingEventDao(),
            processedDao = db.processedEventDao(),
            sessionManager = sessionManager,
        )
        ingestionWorker = EventIngestionWorker(
            pendingDao = db.pendingEventDao(),
            processedDao = db.processedEventDao(),
            scope = applicationScope,
        )
        ingestionWorker.start()
    }
}

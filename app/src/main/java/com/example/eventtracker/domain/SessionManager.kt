package com.example.eventtracker.domain

import java.util.UUID

/**
 * Cold-start session: one UUID for the lifetime of this process.
 *
 * Created once in [com.example.eventtracker.EventTrackerApp] so every event
 * reported during this run shares the same sessionId (VISIT dedup uses this).
 */
class SessionManager {
    val sessionId: String = UUID.randomUUID().toString()
}

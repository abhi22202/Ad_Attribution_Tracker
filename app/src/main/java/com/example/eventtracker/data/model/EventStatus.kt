package com.example.eventtracker.data.model

/**
 * Lifecycle of an event inside the local ingestion pipeline.
 *
 * PENDING     → accepted, waiting to be sent
 * PROCESSING  → mock network call in flight (1–5s delay)
 * FAILED      → mock failure; will retry (shown under Failed / Retrying)
 *
 * Successful events leave the pending table and move to processed_events.
 */
enum class EventStatus {
    PENDING,
    PROCESSING,
    FAILED
}

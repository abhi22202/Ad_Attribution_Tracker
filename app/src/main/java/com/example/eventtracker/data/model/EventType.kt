package com.example.eventtracker.data.model

enum class EventType {
    INSTALL,
    VISIT,
    ADD_TO_CART,
    PURCHASE;

    companion object {
        fun fromRaw(value: String): EventType? =
            entries.firstOrNull { it.name.equals(value.trim(), ignoreCase = true) }
    }
}

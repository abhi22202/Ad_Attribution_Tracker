package com.example.eventtracker.domain

import com.example.eventtracker.data.model.EventType
import org.json.JSONArray
import org.json.JSONObject

/**
 * Parses assignment-style JSON into event types.
 *
 * Accepted shapes:
 * 1) { "events": [ { "type": "INSTALL" }, { "type": "VISIT" } ] }
 * 2) [ { "type": "INSTALL" }, { "type": "VISIT" } ]
 * 3) { "type": "PURCHASE" }  (single event object)
 */
object EventJsonParser {

    fun parse(raw: String): Result<List<EventType>> = runCatching {
        val trimmed = raw.trim()
        require(trimmed.isNotEmpty()) { "JSON is empty" }

        when {
            trimmed.startsWith("[") -> parseArray(JSONArray(trimmed))
            else -> {
                val obj = JSONObject(trimmed)
                when {
                    obj.has("events") -> parseArray(obj.getJSONArray("events"))
                    obj.has("type") -> listOf(requireType(obj.getString("type")))
                    else -> error("Expected 'events' array or a single object with 'type'")
                }
            }
        }
    }

    private fun parseArray(array: JSONArray): List<EventType> {
        require(array.length() > 0) { "events array is empty" }
        return buildList {
            for (i in 0 until array.length()) {
                val item = array.getJSONObject(i)
                add(requireType(item.getString("type")))
            }
        }
    }

    private fun requireType(raw: String): EventType =
        EventType.fromRaw(raw)
            ?: error("Unknown event type: $raw. Use INSTALL, VISIT, ADD_TO_CART, PURCHASE")
}

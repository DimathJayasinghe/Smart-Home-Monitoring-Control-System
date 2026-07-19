package com.smarthome.app.data.dto

import com.smarthome.app.data.asLong
import com.smarthome.app.data.asString

enum class UsageEvent(val wire: String) {
    ON("ON"), OFF("OFF"), AUTO_CUTOFF("AUTO_CUTOFF"),
    SCHEDULED_ON("SCHEDULED_ON"), SCHEDULED_OFF("SCHEDULED_OFF");

    companion object {
        fun fromWire(value: String?): UsageEvent =
            entries.firstOrNull { it.wire == value } ?: ON
    }
}

data class UsageLog(
    val id: String = "",
    val deviceId: String = "",
    val floorId: String = "",
    val event: UsageEvent = UsageEvent.ON,
    val timestamp: Long = 0
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "deviceId" to deviceId,
        "floorId" to floorId,
        "event" to event.wire,
        "timestamp" to timestamp
    )

    companion object {
        fun fromMap(id: String, data: Map<String, Any?>): UsageLog = UsageLog(
            id = id,
            deviceId = data.asString("deviceId"),
            floorId = data.asString("floorId"),
            event = UsageEvent.fromWire(data["event"] as? String),
            timestamp = data.asLong("timestamp") ?: 0L
        )
    }
}

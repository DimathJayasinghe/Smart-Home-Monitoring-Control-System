package com.smarthome.app.data.dto

import com.smarthome.app.data.asBoolean
import com.smarthome.app.data.asString

data class DeviceSchedule(
    val startTime: String = "00:00",
    val endTime: String = "00:00",
    val enabled: Boolean = false
) {
    fun toMap(): Map<String, Any?> =
        mapOf("startTime" to startTime, "endTime" to endTime, "enabled" to enabled)

    companion object {
        fun fromMap(data: Map<String, Any?>): DeviceSchedule = DeviceSchedule(
            startTime = data.asString("startTime", "00:00"),
            endTime = data.asString("endTime", "00:00"),
            enabled = data.asBoolean("enabled")
        )
    }
}

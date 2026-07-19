package com.smarthome.app.data.dto

import com.smarthome.app.data.asBoolean
import com.smarthome.app.data.asLong
import com.smarthome.app.data.asString

data class Alert(
    val id: String = "",
    val deviceId: String = "",
    val floorId: String = "",
    val message: String = "",
    val triggeredAt: Long = 0,
    val acknowledged: Boolean = false
) {
    companion object {
        fun fromMap(id: String, data: Map<String, Any?>): Alert = Alert(
            id = id,
            deviceId = data.asString("deviceId"),
            floorId = data.asString("floorId"),
            message = data.asString("message"),
            triggeredAt = data.asLong("triggeredAt") ?: 0L,
            acknowledged = data.asBoolean("acknowledged")
        )
    }
}

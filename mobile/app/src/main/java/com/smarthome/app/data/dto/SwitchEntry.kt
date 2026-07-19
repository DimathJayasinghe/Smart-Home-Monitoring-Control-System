package com.smarthome.app.data.dto

import com.smarthome.app.data.asString

data class SwitchEntry(
    val id: String = "",
    val label: String = "",
    val status: DeviceStatus = DeviceStatus.OFF
) {
    fun toMap(): Map<String, Any?> = mapOf("id" to id, "label" to label, "status" to status.wire)

    companion object {
        fun fromMap(data: Map<String, Any?>): SwitchEntry = SwitchEntry(
            id = data.asString("id"),
            label = data.asString("label"),
            status = DeviceStatus.fromWire(data["status"] as? String)
        )
    }
}

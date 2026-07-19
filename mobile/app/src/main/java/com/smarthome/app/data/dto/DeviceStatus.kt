package com.smarthome.app.data.dto

enum class DeviceStatus(val wire: String) {
    ON("ON"), OFF("OFF"), ERROR("ERROR"), DISCONNECTED("DISCONNECTED");

    companion object {
        fun fromWire(value: String?): DeviceStatus =
            entries.firstOrNull { it.wire == value } ?: OFF
    }
}

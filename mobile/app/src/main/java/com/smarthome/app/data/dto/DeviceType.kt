package com.smarthome.app.data.dto

enum class DeviceType(val wire: String) {
    OUTLET("outlet"), MULTISWITCH("multiswitch"), SAFETY("safety"), CAMERA("camera");

    companion object {
        fun fromWire(value: String?): DeviceType =
            entries.firstOrNull { it.wire == value } ?: OUTLET
    }
}

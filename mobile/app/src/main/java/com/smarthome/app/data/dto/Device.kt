package com.smarthome.app.data.dto

import com.smarthome.app.data.asInt
import com.smarthome.app.data.asLong
import com.smarthome.app.data.asMapList
import com.smarthome.app.data.asString
import com.smarthome.app.data.asStringList

data class Device(
    val id: String = "",
    val type: DeviceType = DeviceType.OUTLET,
    val name: String = "",
    val row: Int = 0,
    val col: Int = 0,
    val status: DeviceStatus = DeviceStatus.OFF,
    val maxOnDurationSec: Long? = null,
    val turnedOnAt: Long? = null,
    val switches: List<SwitchEntry> = emptyList(),
    val schedule: DeviceSchedule? = null,
    val mockStreamUrl: String? = null,
    val snapshotUrls: List<String> = emptyList(),
    val currentSnapshotIndex: Int = 0
) {
    fun toMap(): Map<String, Any?> = buildMap {
        put("type", type.wire)
        put("name", name)
        put("row", row.toLong())
        put("col", col.toLong())
        put("status", status.wire)
        maxOnDurationSec?.let { put("maxOnDurationSec", it) }
        put("turnedOnAt", turnedOnAt)
        if (switches.isNotEmpty()) put("switches", switches.map { it.toMap() })
        schedule?.let { put("schedule", it.toMap()) }
        mockStreamUrl?.let { put("mockStreamUrl", it) }
        if (snapshotUrls.isNotEmpty()) put("snapshotUrls", snapshotUrls)
        put("currentSnapshotIndex", currentSnapshotIndex.toLong())
    }

    companion object {
        fun fromMap(id: String, data: Map<String, Any?>): Device = Device(
            id = id,
            type = DeviceType.fromWire(data["type"] as? String),
            name = data.asString("name"),
            row = data.asInt("row"),
            col = data.asInt("col"),
            status = DeviceStatus.fromWire(data["status"] as? String),
            maxOnDurationSec = data.asLong("maxOnDurationSec"),
            turnedOnAt = data.asLong("turnedOnAt"),
            switches = data.asMapList("switches").map { SwitchEntry.fromMap(it) },
            schedule = (data["schedule"] as? Map<String, Any?>)?.let { DeviceSchedule.fromMap(it) },
            mockStreamUrl = data["mockStreamUrl"] as? String,
            snapshotUrls = data.asStringList("snapshotUrls"),
            currentSnapshotIndex = data.asInt("currentSnapshotIndex")
        )
    }
}

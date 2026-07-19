package com.smarthome.app.data.dto

import com.smarthome.app.data.asInt
import com.smarthome.app.data.asString

data class Floor(
    val id: String = "",
    val name: String = "",
    val gridRows: Int = 1,
    val gridCols: Int = 1,
    val backgroundImageUrl: String = "",
    val order: Int = 0
) {
    companion object {
        fun fromMap(id: String, data: Map<String, Any?>): Floor = Floor(
            id = id,
            name = data.asString("name"),
            gridRows = data.asInt("gridRows", 1),
            gridCols = data.asInt("gridCols", 1),
            backgroundImageUrl = data.asString("backgroundImageUrl"),
            order = data.asInt("order")
        )
    }
}

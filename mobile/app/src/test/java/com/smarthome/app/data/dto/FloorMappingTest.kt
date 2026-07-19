package com.smarthome.app.data.dto

import org.junit.Assert.assertEquals
import org.junit.Test

class FloorMappingTest {
    @Test
    fun `fromMap reads floor fields`() {
        val floor = Floor.fromMap(
            "floor-1",
            mapOf("name" to "Ground Floor", "gridRows" to 8L, "gridCols" to 8L,
                "backgroundImageUrl" to "https://img", "order" to 0L)
        )
        assertEquals("floor-1", floor.id)
        assertEquals("Ground Floor", floor.name)
        assertEquals(8, floor.gridRows)
        assertEquals(8, floor.gridCols)
    }
}

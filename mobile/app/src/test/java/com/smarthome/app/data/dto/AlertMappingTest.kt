package com.smarthome.app.data.dto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AlertMappingTest {
    @Test
    fun `fromMap reads alert fields`() {
        val alert = Alert.fromMap(
            "alert-1",
            mapOf("deviceId" to "iron-1", "floorId" to "floor-1",
                "message" to "cutoff", "triggeredAt" to 1_700_000_000_000L, "acknowledged" to false)
        )
        assertEquals("iron-1", alert.deviceId)
        assertEquals(1_700_000_000_000L, alert.triggeredAt)
        assertFalse(alert.acknowledged)
    }
}

package com.smarthome.app.data.dto

import org.junit.Assert.assertEquals
import org.junit.Test

class UsageLogMappingTest {
    @Test
    fun `fromMap reads AUTO_CUTOFF event`() {
        val log = UsageLog.fromMap(
            "log-1",
            mapOf("deviceId" to "iron-1", "floorId" to "floor-1",
                "event" to "AUTO_CUTOFF", "timestamp" to 1_700_000_000_000L)
        )
        assertEquals(UsageEvent.AUTO_CUTOFF, log.event)
    }

    @Test
    fun `toMap writes wire event string`() {
        val log = UsageLog(deviceId = "d1", floorId = "f1", event = UsageEvent.ON, timestamp = 5L)
        assertEquals("ON", log.toMap()["event"])
    }
}

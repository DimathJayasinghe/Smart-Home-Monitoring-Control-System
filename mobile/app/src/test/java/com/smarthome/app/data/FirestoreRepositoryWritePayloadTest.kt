package com.smarthome.app.data

import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.data.dto.DeviceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FirestoreRepositoryWritePayloadTest {

    @Test
    fun `safetyTogglePayload sets turnedOnAt when turning on`() {
        val payload = safetyTogglePayload(turningOn = true, nowMs = 1_700_000_000_000L)
        assertEquals("ON", payload["status"])
        assertEquals(1_700_000_000_000L, payload["turnedOnAt"])
    }

    @Test
    fun `safetyTogglePayload clears turnedOnAt when turning off`() {
        val payload = safetyTogglePayload(turningOn = false, nowMs = 1_700_000_000_000L)
        assertEquals("OFF", payload["status"])
        assertNull(payload["turnedOnAt"])
    }

    @Test
    fun `switchesPayload flips only the targeted switch`() {
        val device = Device(
            type = DeviceType.MULTISWITCH,
            switches = listOf(
                com.smarthome.app.data.dto.SwitchEntry("sw1", "Left", DeviceStatus.OFF),
                com.smarthome.app.data.dto.SwitchEntry("sw2", "Right", DeviceStatus.OFF)
            )
        )
        val updated = switchesPayload(device.switches, targetId = "sw1", newStatus = DeviceStatus.ON)
        assertEquals(DeviceStatus.ON, updated.first { it.id == "sw1" }.status)
        assertEquals(DeviceStatus.OFF, updated.first { it.id == "sw2" }.status)
    }
}

package com.smarthome.app.data.dto

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeviceMappingTest {

    @Test
    fun `fromMap reads an outlet device with only base fields`() {
        val data = mapOf(
            "type" to "outlet",
            "name" to "Kitchen Outlet",
            "row" to 2L,
            "col" to 3L,
            "status" to "ON"
        )
        val device = Device.fromMap("outlet-1", data)

        assertEquals("outlet-1", device.id)
        assertEquals(DeviceType.OUTLET, device.type)
        assertEquals("Kitchen Outlet", device.name)
        assertEquals(2, device.row)
        assertEquals(3, device.col)
        assertEquals(DeviceStatus.ON, device.status)
        assertNull(device.turnedOnAt)
    }

    @Test
    fun `fromMap reads a safety device with turnedOnAt and maxOnDurationSec`() {
        val data = mapOf(
            "type" to "safety",
            "name" to "Iron",
            "row" to 0L,
            "col" to 0L,
            "status" to "ON",
            "maxOnDurationSec" to 120L,
            "turnedOnAt" to 1_700_000_000_000L
        )
        val device = Device.fromMap("iron-1", data)

        assertEquals(DeviceType.SAFETY, device.type)
        assertEquals(120L, device.maxOnDurationSec)
        assertEquals(1_700_000_000_000L, device.turnedOnAt)
    }

    @Test
    fun `fromMap reads a multiswitch device with switches array`() {
        val data = mapOf(
            "type" to "multiswitch",
            "name" to "Gang Box",
            "row" to 1L,
            "col" to 1L,
            "status" to "OFF",
            "switches" to listOf(
                mapOf("id" to "sw1", "label" to "Left", "status" to "ON"),
                mapOf("id" to "sw2", "label" to "Right", "status" to "OFF")
            )
        )
        val device = Device.fromMap("ms-1", data)

        assertEquals(2, device.switches.size)
        assertEquals(SwitchEntry("sw1", "Left", DeviceStatus.ON), device.switches[0])
        assertEquals(SwitchEntry("sw2", "Right", DeviceStatus.OFF), device.switches[1])
    }

    @Test
    fun `fromMap reads a camera device with snapshotUrls`() {
        val data = mapOf(
            "type" to "camera",
            "name" to "Front Door",
            "row" to 0L,
            "col" to 0L,
            "status" to "ON",
            "snapshotUrls" to listOf("https://a", "https://b"),
            "currentSnapshotIndex" to 1L
        )
        val device = Device.fromMap("cam-1", data)

        assertEquals(listOf("https://a", "https://b"), device.snapshotUrls)
        assertEquals(1, device.currentSnapshotIndex)
    }

    @Test
    fun `toMap round-trips a device`() {
        val device = Device(
            id = "outlet-1",
            type = DeviceType.OUTLET,
            name = "Kitchen Outlet",
            row = 2,
            col = 3,
            status = DeviceStatus.ON
        )
        val map = device.toMap()

        assertEquals("outlet", map["type"])
        assertEquals("Kitchen Outlet", map["name"])
        assertEquals(2L, map["row"])
        assertEquals("ON", map["status"])
    }
}

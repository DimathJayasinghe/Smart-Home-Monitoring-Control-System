package com.smarthome.app.ui.reports

import com.smarthome.app.data.dto.UsageEvent
import com.smarthome.app.data.dto.UsageLog
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneOffset

class UsageAggregationTest {

    private fun epochMillisFor(year: Int, month: Int, day: Int, hour: Int): Long =
        java.time.LocalDateTime.of(year, month, day, hour, 0)
            .toInstant(ZoneOffset.UTC).toEpochMilli()

    @Test
    fun `pairs ON then OFF into on-time for the same device and day`() {
        val logs = listOf(
            UsageLog("l1", "iron-1", "f1", UsageEvent.ON, epochMillisFor(2026, 7, 1, 8)),
            UsageLog("l2", "iron-1", "f1", UsageEvent.OFF, epochMillisFor(2026, 7, 1, 9))
        )
        val result = aggregateOnTimeByDeviceAndDay(logs, ZoneOffset.UTC)
        val secondsOn = result.getValue("iron-1").getValue(java.time.LocalDate.of(2026, 7, 1))
        assertEquals(3600L, secondsOn)
    }

    @Test
    fun `an unmatched ON with no following OFF contributes zero`() {
        val logs = listOf(UsageLog("l1", "iron-1", "f1", UsageEvent.ON, epochMillisFor(2026, 7, 1, 8)))
        val result = aggregateOnTimeByDeviceAndDay(logs, ZoneOffset.UTC)
        assertEquals(emptyMap<java.time.LocalDate, Long>(), result["iron-1"] ?: emptyMap<java.time.LocalDate, Long>())
    }

    @Test
    fun `AUTO_CUTOFF closes an open ON interval like an OFF would`() {
        val logs = listOf(
            UsageLog("l1", "iron-1", "f1", UsageEvent.ON, epochMillisFor(2026, 7, 1, 8)),
            UsageLog("l2", "iron-1", "f1", UsageEvent.AUTO_CUTOFF, epochMillisFor(2026, 7, 1, 8) + 120_000)
        )
        val result = aggregateOnTimeByDeviceAndDay(logs, ZoneOffset.UTC)
        assertEquals(120L, result.getValue("iron-1").getValue(java.time.LocalDate.of(2026, 7, 1)))
    }
}

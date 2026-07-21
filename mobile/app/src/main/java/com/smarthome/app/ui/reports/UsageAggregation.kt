package com.smarthome.app.ui.reports

import com.smarthome.app.data.dto.UsageEvent
import com.smarthome.app.data.dto.UsageLog
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// ON/SCHEDULED_ON open an interval; OFF/AUTO_CUTOFF/SCHEDULED_OFF close it. An ON with
// no matching close event contributes nothing (still-open interval, not yet resolved) —
// this only aggregates completed on-time, matching what the Reports screen can show
// without guessing a device's current live state.
fun aggregateOnTimeByDeviceAndDay(
    logs: List<UsageLog>,
    zone: ZoneId = ZoneId.systemDefault()
): Map<String, Map<LocalDate, Long>> {
    val result = mutableMapOf<String, MutableMap<LocalDate, Long>>()
    val openStart = mutableMapOf<String, Long>()

    logs.sortedBy { it.timestamp }.forEach { log ->
        when (log.event) {
            UsageEvent.ON, UsageEvent.SCHEDULED_ON -> openStart[log.deviceId] = log.timestamp
            UsageEvent.OFF, UsageEvent.AUTO_CUTOFF, UsageEvent.SCHEDULED_OFF -> {
                val start = openStart.remove(log.deviceId) ?: return@forEach
                val seconds = (log.timestamp - start) / 1000
                val day = Instant.ofEpochMilli(start).atZone(zone).toLocalDate()
                val perDay = result.getOrPut(log.deviceId) { mutableMapOf() }
                perDay[day] = (perDay[day] ?: 0L) + seconds
            }
        }
    }
    return result
}

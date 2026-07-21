package com.smarthome.app.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smarthome.app.data.dto.UsageLog

@Composable
fun ReportsScreen(viewModel: ReportsViewModel = viewModel()) {
    val onTimeByDeviceAndDay by viewModel.onTimeByDeviceAndDay.collectAsState()
    val devices by viewModel.allDevices.collectAsState()
    val usageLogs by viewModel.usageLogs.collectAsState()

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Total ON-time by device", style = MaterialTheme.typography.titleMedium)
        val totalsByDevice = onTimeByDeviceAndDay.mapValues { (_, byDay) -> byDay.values.sum() }
        val maxSeconds = (totalsByDevice.values.maxOrNull() ?: 1L).coerceAtLeast(1L)

        Column(modifier = Modifier.padding(vertical = 8.dp)) {
            totalsByDevice.forEach { (deviceId, totalSeconds) ->
                val label = devices.firstOrNull { it.id == deviceId }?.name ?: deviceId
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(label, modifier = Modifier.width(96.dp))
                    val fraction = totalSeconds.toFloat() / maxSeconds
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                            .height(16.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text("${totalSeconds}s", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }

        Text("Recent events", style = MaterialTheme.typography.titleMedium)
        LazyColumn {
            items(usageLogs.take(50)) { log: UsageLog ->
                val deviceName = devices.firstOrNull { it.id == log.deviceId }?.name ?: log.deviceId
                Text("${log.event.wire} — $deviceName")
            }
        }
    }
}

package com.smarthome.app.ui.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smarthome.app.data.dto.UsageLog
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.MonoFont
import com.smarthome.app.theme.Volt

@Composable
fun ReportsScreen(viewModel: ReportsViewModel = viewModel()) {
    val onTimeByDeviceAndDay by viewModel.onTimeByDeviceAndDay.collectAsState()
    val devices by viewModel.allDevices.collectAsState()
    val usageLogs by viewModel.usageLogs.collectAsState()

    Column(modifier = Modifier.padding(20.dp)) {
        Text("USAGE REPORT", fontWeight = FontWeight.Black, fontSize = 22.sp)

        Text(
            "TOTAL ON-TIME BY DEVICE",
            fontFamily = MonoFont,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 20.dp, bottom = 12.dp)
        )
        val totalsByDevice = onTimeByDeviceAndDay.mapValues { (_, byDay) -> byDay.values.sum() }
        val maxSeconds = (totalsByDevice.values.maxOrNull() ?: 1L).coerceAtLeast(1L)

        Column {
            totalsByDevice.forEach { (deviceId, totalSeconds) ->
                val label = devices.firstOrNull { it.id == deviceId }?.name ?: deviceId
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(label.uppercase(), fontWeight = FontWeight.Bold, modifier = Modifier.width(96.dp), fontSize = 12.sp)
                    val fraction = totalSeconds.toFloat() / maxSeconds
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction.coerceIn(0.04f, 1f))
                            .height(18.dp)
                            .background(Volt)
                            .border(2.dp, Ink)
                    )
                    Text(
                        "${totalSeconds}S",
                        fontFamily = MonoFont,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }

        Text(
            "RECENT EVENTS",
            fontFamily = MonoFont,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
        )
        HorizontalDivider(thickness = 2.dp, color = Ink)
        LazyColumn {
            items(usageLogs.take(50)) { log: UsageLog ->
                val deviceName = devices.firstOrNull { it.id == log.deviceId }?.name ?: log.deviceId
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
                    Text(
                        log.event.wire.uppercase(),
                        fontFamily = MonoFont,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.width(64.dp)
                    )
                    Text(deviceName)
                }
                HorizontalDivider(thickness = 1.dp, color = Ink.copy(alpha = 0.15f))
            }
        }
    }
}

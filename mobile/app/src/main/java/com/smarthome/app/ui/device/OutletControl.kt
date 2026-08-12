package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.app.data.FirestoreRepository
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceSchedule
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.theme.MonoFont
import com.smarthome.app.theme.StatusError
import com.smarthome.app.theme.StatusOn
import com.smarthome.app.ui.components.BrutalToggle
import com.smarthome.app.ui.components.StatusChip
import com.smarthome.app.ui.components.statusColor
import kotlinx.coroutines.launch

@Composable
fun OutletControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()
    val checked = device.status == DeviceStatus.ON
    var pending by remember(device.id) { mutableStateOf(false) }
    var errorMessage by remember(device.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(device.status) {
        errorMessage = null
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(device.name.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp)
        StatusChip(device.status.wire, color = statusColor(device.status))
        errorMessage?.let {
            Text(it, fontFamily = MonoFont, fontWeight = FontWeight.Bold, color = StatusError)
        }
        BrutalToggle(
            checked = checked,
            onColor = StatusOn,
            enabled = !pending,
            onCheckedChange = onCheckedChange@ { newValue ->
                val newStatus = if (newValue) DeviceStatus.ON else DeviceStatus.OFF
                if (pending || newStatus == device.status) return@onCheckedChange

                pending = true
                errorMessage = null
                scope.launch {
                    try {
                        FirestoreRepository.toggleDevice(floorId, device.id, newStatus)
                    } catch (error: Exception) {
                        errorMessage = "UPDATE FAILED: ${error.message ?: "unknown error"}"
                    } finally {
                        pending = false
                    }
                }
            }
        )
        device.schedule?.let { schedule ->
            ScheduleEditor(device = device, floorId = floorId, schedule = schedule)
        }
    }
}

@Composable
private fun ScheduleEditor(device: Device, floorId: String, schedule: DeviceSchedule) {
    val scope = rememberCoroutineScope()
    var startTime by remember(device.id, schedule) { mutableStateOf(schedule.startTime) }
    var endTime by remember(device.id, schedule) { mutableStateOf(schedule.endTime) }
    var enabled by remember(device.id, schedule) { mutableStateOf(schedule.enabled) }
    var pending by remember(device.id) { mutableStateOf(false) }
    var errorMessage by remember(device.id) { mutableStateOf<String?>(null) }
    val valid = isHHMM(startTime) && isHHMM(endTime)
    val unchanged = startTime == schedule.startTime && endTime == schedule.endTime && enabled == schedule.enabled

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("SCHEDULE", fontFamily = MonoFont, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = startTime,
                onValueChange = { startTime = it },
                label = { Text("START") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = endTime,
                onValueChange = { endTime = it },
                label = { Text("END") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        BrutalToggle(
            checked = enabled,
            onColor = StatusOn,
            enabled = !pending,
            onCheckedChange = { enabled = it }
        )
        if (!valid) {
            Text("USE HH:MM 24-HOUR TIME", fontFamily = MonoFont, fontWeight = FontWeight.Bold, color = StatusError)
        }
        errorMessage?.let {
            Text(it, fontFamily = MonoFont, fontWeight = FontWeight.Bold, color = StatusError)
        }
        Button(
            enabled = !pending && valid && !unchanged,
            onClick = {
                pending = true
                errorMessage = null
                scope.launch {
                    try {
                        FirestoreRepository.updateDeviceSchedule(
                            floorId,
                            device.id,
                            DeviceSchedule(startTime = startTime, endTime = endTime, enabled = enabled)
                        )
                    } catch (error: Exception) {
                        errorMessage = "SCHEDULE UPDATE FAILED: ${error.message ?: "unknown error"}"
                    } finally {
                        pending = false
                    }
                }
            }
        ) {
            Text("SAVE SCHEDULE")
        }
    }
}

private fun isHHMM(value: String): Boolean =
    Regex("""^([01]\d|2[0-3]):[0-5]\d$""").matches(value)

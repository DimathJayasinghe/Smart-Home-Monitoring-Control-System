package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smarthome.app.data.FirestoreRepository
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SafetyControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()
    var elapsedSec by remember(device.id) { mutableStateOf(0L) }
    var checked by remember(device.id) { mutableStateOf(device.status == DeviceStatus.ON) }

    LaunchedEffect(device.turnedOnAt) {
        val startedAt = device.turnedOnAt ?: return@LaunchedEffect
        while (true) {
            elapsedSec = (System.currentTimeMillis() - startedAt) / 1000
            delay(1000)
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(device.name)
        Text("Max on-duration: ${device.maxOnDurationSec ?: 0}s")
        if (device.status == DeviceStatus.ON) {
            Text("Elapsed: ${elapsedSec}s (server auto-cutoff enforces the limit)")
        }
        Switch(
            checked = checked,
            onCheckedChange = { newValue ->
                checked = newValue
                scope.launch { FirestoreRepository.toggleSafetyDevice(floorId, device.id, newValue) }
            }
        )
    }
}

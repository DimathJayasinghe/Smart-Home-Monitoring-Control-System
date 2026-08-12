package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.theme.Hazard
import com.smarthome.app.theme.MonoFont
import com.smarthome.app.theme.StatusError
import com.smarthome.app.ui.components.StatusChip
import com.smarthome.app.ui.components.BrutalToggle
import com.smarthome.app.ui.components.statusColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SafetyControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()
    var elapsedSec by remember(device.id) { mutableStateOf(0L) }
    val checked = device.status == DeviceStatus.ON
    var pending by remember(device.id) { mutableStateOf(false) }
    var errorMessage by remember(device.id) { mutableStateOf<String?>(null) }
    var limitText by remember(device.id, device.maxOnDurationSec) {
        mutableStateOf((device.maxOnDurationSec ?: 120L).toString())
    }
    var limitPending by remember(device.id) { mutableStateOf(false) }
    var limitErrorMessage by remember(device.id) { mutableStateOf<String?>(null) }
    val parsedLimit = limitText.toLongOrNull()
    val validLimit = parsedLimit != null && parsedLimit in 1L..86_400L
    val unchangedLimit = parsedLimit == device.maxOnDurationSec

    LaunchedEffect(device.status, device.turnedOnAt) {
        val startedAt = device.turnedOnAt
        if (device.status != DeviceStatus.ON || startedAt == null) {
            elapsedSec = 0L
            return@LaunchedEffect
        }
        while (true) {
            elapsedSec = (System.currentTimeMillis() - startedAt) / 1000
            delay(1000)
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(device.name.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp)
        StatusChip(device.status.wire, color = statusColor(device.status))
        Text(
            "MAX ON-DURATION: ${device.maxOnDurationSec ?: 0}S",
            fontFamily = MonoFont,
            fontWeight = FontWeight.Bold
        )
        OutlinedTextField(
            value = limitText,
            onValueChange = {
                limitText = it
                limitErrorMessage = null
            },
            label = { Text("AUTO-OFF LIMIT SECONDS") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        if (!validLimit) {
            Text("ENTER 1 TO 86400 SECONDS", fontFamily = MonoFont, fontWeight = FontWeight.Bold, color = StatusError)
        }
        limitErrorMessage?.let {
            Text(it, fontFamily = MonoFont, fontWeight = FontWeight.Bold, color = StatusError)
        }
        Button(
            enabled = !limitPending && validLimit && !unchangedLimit,
            onClick = {
                val limit = parsedLimit ?: return@Button
                limitPending = true
                limitErrorMessage = null
                scope.launch {
                    try {
                        FirestoreRepository.updateSafetyLimit(floorId, device.id, limit)
                    } catch (error: Exception) {
                        limitErrorMessage = "LIMIT UPDATE FAILED: ${error.message ?: "unknown error"}"
                    } finally {
                        limitPending = false
                    }
                }
            }
        ) {
            Text("SAVE LIMIT")
        }
        if (device.status == DeviceStatus.ON) {
            Text(
                "ELAPSED: ${elapsedSec}S — server auto-cutoff enforces the limit",
                fontFamily = MonoFont,
                fontWeight = FontWeight.Bold,
                color = StatusError
            )
        }
        errorMessage?.let {
            Text(it, fontFamily = MonoFont, fontWeight = FontWeight.Bold, color = StatusError)
        }
        BrutalToggle(
            checked = checked,
            onColor = Hazard,
            enabled = !pending,
            onCheckedChange = onCheckedChange@ { newValue ->
                val newStatus = if (newValue) DeviceStatus.ON else DeviceStatus.OFF
                if (pending || newStatus == device.status) return@onCheckedChange

                pending = true
                errorMessage = null
                scope.launch {
                    try {
                        FirestoreRepository.toggleSafetyDevice(floorId, device.id, newValue)
                    } catch (error: Exception) {
                        errorMessage = "UPDATE FAILED: ${error.message ?: "unknown error"}"
                    } finally {
                        pending = false
                    }
                }
            }
        )
    }
}

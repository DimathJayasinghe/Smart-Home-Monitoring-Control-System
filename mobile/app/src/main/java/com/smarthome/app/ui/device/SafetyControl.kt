package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.smarthome.app.ui.components.BrutalToggle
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

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(device.name.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp)
        Text(
            "MAX ON-DURATION: ${device.maxOnDurationSec ?: 0}S",
            fontFamily = MonoFont,
            fontWeight = FontWeight.Bold
        )
        if (device.status == DeviceStatus.ON) {
            Text(
                "ELAPSED: ${elapsedSec}S — server auto-cutoff enforces the limit",
                fontFamily = MonoFont,
                fontWeight = FontWeight.Bold,
                color = StatusError
            )
        }
        BrutalToggle(
            checked = checked,
            onColor = Hazard,
            onCheckedChange = { newValue ->
                checked = newValue
                scope.launch { FirestoreRepository.toggleSafetyDevice(floorId, device.id, newValue) }
            }
        )
    }
}

package com.smarthome.app.ui.device

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smarthome.app.data.FirestoreRepository
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.MonoFont
import com.smarthome.app.theme.StatusError
import com.smarthome.app.theme.StatusOn
import com.smarthome.app.ui.components.BrutalToggle
import com.smarthome.app.ui.components.StatusChip
import com.smarthome.app.ui.components.statusColor
import kotlinx.coroutines.launch

// Snapshot index lives in Firestore (the simulator "hardware" cycles it) —
// this composable just renders whatever the current index is, reactively,
// so the mobile feed always matches the web simulator's feed. No local
// timer here: two independent clocks would drift and desync the two UIs.
@Composable
fun CameraControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()
    val checked = device.status == DeviceStatus.ON
    var pending by remember(device.id) { mutableStateOf(false) }
    var errorMessage by remember(device.id) { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(device.name.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp)
        StatusChip(device.status.wire, color = statusColor(device.status))
        BrutalToggle(
            checked = checked,
            onColor = StatusOn,
            enabled = !pending,
            onCheckedChange = cameraToggle@ { newValue ->
                val newStatus = if (newValue) DeviceStatus.ON else DeviceStatus.OFF
                if (pending || newStatus == device.status) return@cameraToggle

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
        errorMessage?.let {
            Text(it, fontFamily = MonoFont, fontWeight = FontWeight.Bold, color = StatusError)
        }
        if (device.status != DeviceStatus.ON) {
            Text("CAMERA ${device.status.wire}", fontFamily = MonoFont, fontWeight = FontWeight.Bold)
        } else if (device.snapshotUrls.isEmpty()) {
            Text("NO SNAPSHOTS CONFIGURED", fontFamily = MonoFont, fontWeight = FontWeight.Bold)
        } else {
            val index = device.currentSnapshotIndex.coerceIn(0, device.snapshotUrls.lastIndex)
            AsyncImage(
                model = device.snapshotUrls[index],
                contentDescription = "${device.name} snapshot",
                modifier = Modifier.size(260.dp).border(3.dp, Ink)
            )
            Text(
                "FEED ${index + 1} / ${device.snapshotUrls.size}",
                fontFamily = MonoFont,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

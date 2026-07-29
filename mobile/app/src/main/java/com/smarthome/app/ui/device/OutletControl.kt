package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.smarthome.app.data.FirestoreRepository
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.theme.StatusOn
import com.smarthome.app.ui.components.BrutalToggle
import com.smarthome.app.ui.components.StatusChip
import com.smarthome.app.ui.components.statusColor
import kotlinx.coroutines.launch

@Composable
fun OutletControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()
    var checked by remember(device.id) { mutableStateOf(device.status == DeviceStatus.ON) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(device.name.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp)
        StatusChip(device.status.wire, color = statusColor(device.status))
        BrutalToggle(
            checked = checked,
            onColor = StatusOn,
            onCheckedChange = { newValue ->
                checked = newValue
                scope.launch {
                    FirestoreRepository.toggleDevice(
                        floorId, device.id, if (newValue) DeviceStatus.ON else DeviceStatus.OFF
                    )
                }
            }
        )
    }
}

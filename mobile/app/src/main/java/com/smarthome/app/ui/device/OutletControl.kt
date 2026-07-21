package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import kotlinx.coroutines.launch

@Composable
fun OutletControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()
    var checked by remember(device.id) { mutableStateOf(device.status == DeviceStatus.ON) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(device.name)
        Text(device.status.wire)
        Switch(
            checked = checked,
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

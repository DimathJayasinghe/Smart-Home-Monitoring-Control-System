package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
fun MultiSwitchControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()
    var switches by remember(device.id) { mutableStateOf(device.switches) }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(device.name)
        switches.forEach { sw ->
            Row {
                Text(sw.label, modifier = Modifier.padding(end = 8.dp))
                Switch(
                    checked = sw.status == DeviceStatus.ON,
                    onCheckedChange = { newValue ->
                        val newStatus = if (newValue) DeviceStatus.ON else DeviceStatus.OFF
                        val currentSwitches = switches
                        switches = currentSwitches.map {
                            if (it.id == sw.id) it.copy(status = newStatus) else it
                        }
                        scope.launch {
                            FirestoreRepository.setSwitch(
                                floorId, device.id, currentSwitches, sw.id, newStatus
                            )
                        }
                    }
                )
            }
        }
    }
}

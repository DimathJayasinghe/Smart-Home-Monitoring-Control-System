package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smarthome.app.data.FirestoreRepository
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceStatus
import kotlinx.coroutines.launch

@Composable
fun MultiSwitchControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()

    Column(modifier = Modifier.padding(16.dp)) {
        Text(device.name)
        device.switches.forEach { sw ->
            Row {
                Text(sw.label, modifier = Modifier.padding(end = 8.dp))
                Switch(
                    checked = sw.status == DeviceStatus.ON,
                    onCheckedChange = { newValue ->
                        scope.launch {
                            FirestoreRepository.setSwitch(
                                floorId, device.id, device.switches, sw.id,
                                if (newValue) DeviceStatus.ON else DeviceStatus.OFF
                            )
                        }
                    }
                )
            }
        }
    }
}

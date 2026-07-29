package com.smarthome.app.ui.device

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.app.data.FirestoreRepository
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.StatusOn
import com.smarthome.app.ui.components.BrutalToggle
import kotlinx.coroutines.launch

@Composable
fun MultiSwitchControl(device: Device, floorId: String) {
    val scope = rememberCoroutineScope()
    var switches by remember(device.id) { mutableStateOf(device.switches) }

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(device.name.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp)
        switches.forEach { sw ->
            Row(
                modifier = Modifier.fillMaxWidth().border(1.dp, Ink).padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(sw.label, fontWeight = FontWeight.Bold, modifier = Modifier.padding(end = 12.dp))
                BrutalToggle(
                    checked = sw.status == DeviceStatus.ON,
                    onColor = StatusOn,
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

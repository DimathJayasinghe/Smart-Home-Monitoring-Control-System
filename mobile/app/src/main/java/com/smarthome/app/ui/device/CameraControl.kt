package com.smarthome.app.ui.device

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.smarthome.app.data.dto.Device
import kotlinx.coroutines.delay

@Composable
fun CameraControl(device: Device) {
    var index by remember(device.id) { mutableIntStateOf(0) }

    LaunchedEffect(device.id, device.snapshotUrls) {
        if (device.snapshotUrls.isEmpty()) return@LaunchedEffect
        while (true) {
            delay(5000)
            index = (index + 1) % device.snapshotUrls.size
        }
    }

    Column(modifier = Modifier.padding(16.dp)) {
        Text(device.name)
        if (device.snapshotUrls.isEmpty()) {
            Text("No snapshots configured")
        } else {
            AsyncImage(
                model = device.snapshotUrls[index],
                contentDescription = "${device.name} snapshot",
                modifier = Modifier.size(240.dp)
            )
            Text("Snapshot ${index + 1} of ${device.snapshotUrls.size}")
        }
    }
}

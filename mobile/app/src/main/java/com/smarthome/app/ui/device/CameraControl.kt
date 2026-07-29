package com.smarthome.app.ui.device

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smarthome.app.data.dto.Device
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.MonoFont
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

    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(device.name.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp)
        if (device.snapshotUrls.isEmpty()) {
            Text("NO SNAPSHOTS CONFIGURED", fontFamily = MonoFont, fontWeight = FontWeight.Bold)
        } else {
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

package com.smarthome.app.ui.device

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.smarthome.app.data.dto.Device
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.MonoFont

// Snapshot index lives in Firestore (the simulator "hardware" cycles it) —
// this composable just renders whatever the current index is, reactively,
// so the mobile feed always matches the web simulator's feed. No local
// timer here: two independent clocks would drift and desync the two UIs.
@Composable
fun CameraControl(device: Device) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(device.name.uppercase(), fontWeight = FontWeight.Black, fontSize = 22.sp)
        if (device.snapshotUrls.isEmpty()) {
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

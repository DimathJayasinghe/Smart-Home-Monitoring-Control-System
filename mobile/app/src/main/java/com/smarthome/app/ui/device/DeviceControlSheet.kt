package com.smarthome.app.ui.device

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smarthome.app.data.FirestoreRepository
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceType
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.PanelWhite

// The dashboard passes in whatever `device` it had at tap-time, which never
// changes again on its own. Re-subscribing here keeps the sheet showing the
// live Firestore doc for as long as it's open — the camera feed (and any
// externally-driven status change) tracks server state in real time instead
// of freezing at whatever it was when the sheet opened.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceControlSheet(device: Device, floorId: String, onDismiss: () -> Unit) {
    // remember() is load-bearing: FirestoreRepository.devices() returns a new
    // Flow instance per call, and collectAsState keys its internal collection
    // coroutine on that Flow's identity. Without remember, every recomposition
    // creates a new Flow, tearing down the listener and resetting `devices`
    // back to `initial` before it ever gets a live snapshot.
    val devicesFlow = remember(floorId) { FirestoreRepository.devices(floorId) }
    val devices by devicesFlow.collectAsState(initial = listOf(device))
    val liveDevice = devices.firstOrNull { it.id == device.id } ?: device

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = PanelWhite,
        dragHandle = {
            Box(Modifier.fillMaxWidth().padding(top = 12.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.width(48.dp).height(4.dp).background(Ink, RoundedCornerShape(2.dp)))
            }
        }
    ) {
        when (liveDevice.type) {
            DeviceType.OUTLET -> OutletControl(liveDevice, floorId)
            DeviceType.MULTISWITCH -> MultiSwitchControl(liveDevice, floorId)
            DeviceType.SAFETY -> SafetyControl(liveDevice, floorId)
            DeviceType.CAMERA -> CameraControl(liveDevice, floorId)
        }
    }
}

package com.smarthome.app.ui.device

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceControlSheet(device: Device, floorId: String, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState()) {
        when (device.type) {
            DeviceType.OUTLET -> OutletControl(device, floorId)
            DeviceType.MULTISWITCH -> MultiSwitchControl(device, floorId)
            DeviceType.SAFETY -> SafetyControl(device, floorId)
            else -> Text("Unsupported device type: ${device.type}")
        }
    }
}

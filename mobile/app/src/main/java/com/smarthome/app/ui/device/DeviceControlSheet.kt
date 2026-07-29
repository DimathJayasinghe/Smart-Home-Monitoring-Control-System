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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceType
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.PanelWhite

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceControlSheet(device: Device, floorId: String, onDismiss: () -> Unit) {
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
        when (device.type) {
            DeviceType.OUTLET -> OutletControl(device, floorId)
            DeviceType.MULTISWITCH -> MultiSwitchControl(device, floorId)
            DeviceType.SAFETY -> SafetyControl(device, floorId)
            DeviceType.CAMERA -> CameraControl(device)
        }
    }
}

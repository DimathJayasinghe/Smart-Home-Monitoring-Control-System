package com.smarthome.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.theme.StatusDisconnected
import com.smarthome.app.theme.StatusError
import com.smarthome.app.theme.StatusOff
import com.smarthome.app.theme.StatusOn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onDeviceClick: (Device) -> Unit,
    onReportsClick: () -> Unit,
    onFloorSelected: (String) -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val floors by viewModel.floors.collectAsState()
    val selectedFloorId by viewModel.selectedFloorId.collectAsState()
    val devices by viewModel.devices.collectAsState()

    LaunchedEffect(floors) {
        if (selectedFloorId == null && floors.isNotEmpty()) viewModel.selectFloor(floors.first().id)
    }

    LaunchedEffect(selectedFloorId) {
        selectedFloorId?.let(onFloorSelected)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Home") },
                actions = {
                    IconButton(onClick = onReportsClick) {
                        Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Reports")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            val selectedIndex = floors.indexOfFirst { it.id == selectedFloorId }.coerceAtLeast(0)
            if (floors.isNotEmpty()) {
                TabRow(selectedTabIndex = selectedIndex) {
                    floors.forEach { floor ->
                        Tab(
                            selected = floor.id == selectedFloorId,
                            onClick = { viewModel.selectFloor(floor.id) },
                            text = { Text(floor.name) }
                        )
                    }
                }
            }

            val floor = floors.getOrNull(selectedIndex)
            if (floor != null) {
                FloorGrid(gridRows = floor.gridRows, gridCols = floor.gridCols, devices = devices, onDeviceClick = onDeviceClick)
            }
        }
    }
}

@Composable
private fun FloorGrid(
    gridRows: Int,
    gridCols: Int,
    devices: List<Device>,
    onDeviceClick: (Device) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(gridCols.toFloat() / gridRows.toFloat())
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        val cellWidth = maxWidth / gridCols
        val cellHeight = maxHeight / gridRows
        devices.forEach { device ->
            DeviceIcon(
                device = device,
                modifier = Modifier
                    .padding(start = cellWidth * device.col, top = cellHeight * device.row)
                    .size(cellWidth.coerceAtMost(cellHeight)),
                onClick = { onDeviceClick(device) }
            )
        }
    }
}

@Composable
private fun DeviceIcon(device: Device, modifier: Modifier, onClick: () -> Unit) {
    val color = when (device.status) {
        DeviceStatus.ON -> StatusOn
        DeviceStatus.OFF -> StatusOff
        DeviceStatus.ERROR -> StatusError
        DeviceStatus.DISCONNECTED -> StatusDisconnected
    }
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(device.name.take(1), color = Color.White)
    }
}

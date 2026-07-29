package com.smarthome.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.smarthome.app.data.dto.Device
import com.smarthome.app.theme.GridLine
import com.smarthome.app.theme.Ink
import com.smarthome.app.theme.MonoFont
import com.smarthome.app.theme.PanelWhite
import com.smarthome.app.theme.Volt
import com.smarthome.app.ui.components.BrutalBorderWidth
import com.smarthome.app.ui.components.BrutalTab
import com.smarthome.app.ui.components.statusColor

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
        topBar = { DashboardTopBar(onReportsClick) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            val selectedIndex = floors.indexOfFirst { it.id == selectedFloorId }.coerceAtLeast(0)
            if (floors.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(12.dp),
                ) {
                    floors.forEachIndexed { i, floor ->
                        if (i > 0) Box(Modifier.size(8.dp))
                        BrutalTab(
                            label = floor.name,
                            selected = floor.id == selectedFloorId,
                            onClick = { viewModel.selectFloor(floor.id) }
                        )
                    }
                }
            }

            val floor = floors.getOrNull(selectedIndex)
            if (floor != null) {
                FloorGrid(
                    gridRows = floor.gridRows,
                    gridCols = floor.gridCols,
                    devices = devices,
                    onDeviceClick = onDeviceClick,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}

@Composable
private fun DashboardTopBar(onReportsClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Volt)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "SMART HOME",
            color = PanelWhite,
            fontWeight = FontWeight.Black,
            fontSize = MaterialTheme.typography.titleLarge.fontSize,
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .background(PanelWhite)
                .border(BrutalBorderWidth, Ink)
                .clickable(onClick = onReportsClick)
                .padding(10.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Reports", tint = Ink)
        }
    }
    Box(Modifier.fillMaxWidth().size(BrutalBorderWidth).background(Ink))
}

@Composable
private fun FloorGrid(
    gridRows: Int,
    gridCols: Int,
    devices: List<Device>,
    onDeviceClick: (Device) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(gridCols.toFloat() / gridRows.toFloat())
            .background(PanelWhite)
            .border(BrutalBorderWidth, Ink)
    ) {
        val cellWidth = maxWidth / gridCols
        val cellHeight = maxHeight / gridRows

        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val cw = size.width / gridCols
            val ch = size.height / gridRows
            for (c in 1 until gridCols) {
                drawLine(GridLine, Offset(cw * c, 0f), Offset(cw * c, size.height), strokeWidth = 1.dp.toPx())
            }
            for (r in 1 until gridRows) {
                drawLine(GridLine, Offset(0f, ch * r), Offset(size.width, ch * r), strokeWidth = 1.dp.toPx())
            }
        }

        devices.forEach { device ->
            DeviceIcon(
                device = device,
                modifier = Modifier
                    .padding(start = cellWidth * device.col, top = cellHeight * device.row)
                    .size(cellWidth.coerceAtMost(cellHeight))
                    .padding(6.dp),
                onClick = { onDeviceClick(device) }
            )
        }
    }
}

@Composable
private fun DeviceIcon(device: Device, modifier: Modifier, onClick: () -> Unit) {
    val color = statusColor(device.status)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 3.dp, start = 3.dp)
                .background(Ink)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(color)
                .border(2.dp, Ink)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                device.name.take(1).uppercase(),
                color = Color.White,
                fontFamily = MonoFont,
                fontWeight = FontWeight.Black
            )
        }
    }
}

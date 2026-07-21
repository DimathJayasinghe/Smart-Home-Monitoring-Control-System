package com.smarthome.app.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.smarthome.app.data.dto.Device
import com.smarthome.app.ui.auth.LoginScreen
import com.smarthome.app.ui.dashboard.DashboardScreen
import com.smarthome.app.ui.device.DeviceControlSheet
import com.smarthome.app.ui.reports.ReportsScreen

@Composable
fun SmartHomeNavHost(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(onLoginSuccess = {
                navController.navigate("dashboard") {
                    popUpTo("login") { inclusive = true }
                }
            })
        }
        composable("dashboard") {
            var selectedDevice by remember { mutableStateOf<Device?>(null) }
            var selectedFloorId by remember { mutableStateOf("") }

            DashboardScreen(
                onDeviceClick = { device -> selectedDevice = device },
                onReportsClick = { navController.navigate("reports") },
                onFloorSelected = { floorId -> selectedFloorId = floorId }
            )

            selectedDevice?.let { device ->
                DeviceControlSheet(
                    device = device,
                    floorId = selectedFloorId,
                    onDismiss = { selectedDevice = null }
                )
            }
        }
        composable("reports") { ReportsScreen() }
    }
}

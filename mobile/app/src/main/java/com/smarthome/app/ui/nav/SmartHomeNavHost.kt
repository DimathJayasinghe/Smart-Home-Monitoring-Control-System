package com.smarthome.app.ui.nav

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.smarthome.app.ui.auth.LoginScreen
import com.smarthome.app.ui.dashboard.DashboardScreen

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
            DashboardScreen(
                onDeviceClick = { /* wired in Task 6 */ },
                onReportsClick = { navController.navigate("reports") },
                onFloorSelected = { /* wired in Task 6, once the control sheet needs it */ }
            )
        }
        composable("reports") { Text("Reports") }
    }
}

package com.smarthome.app

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.smarthome.app.theme.SmartHomeTheme
import com.smarthome.app.ui.nav.SmartHomeNavHost

@Composable
fun SmartHomeApp() {
    SmartHomeTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            SmartHomeNavHost()
        }
    }
}

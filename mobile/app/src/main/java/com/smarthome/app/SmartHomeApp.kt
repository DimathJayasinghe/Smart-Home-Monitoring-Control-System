package com.smarthome.app

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.smarthome.app.data.ALERTS_TOPIC
import com.smarthome.app.data.FirebaseModule
import com.smarthome.app.theme.SmartHomeTheme
import com.smarthome.app.ui.nav.SmartHomeNavHost

@Composable
fun SmartHomeApp() {
    LaunchedEffect(Unit) {
        FirebaseModule.messaging.subscribeToTopic(ALERTS_TOPIC)
    }

    SmartHomeTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            SmartHomeNavHost()
        }
    }
}

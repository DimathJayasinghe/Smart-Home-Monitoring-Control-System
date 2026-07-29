package com.smarthome.app

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.smarthome.app.data.ALERTS_TOPIC
import com.smarthome.app.data.FirebaseModule
import com.smarthome.app.theme.SmartHomeTheme
import com.smarthome.app.ui.nav.SmartHomeNavHost
import kotlinx.coroutines.tasks.await

@Composable
fun SmartHomeApp() {
    var ready by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (FirebaseModule.auth.currentUser == null) {
            FirebaseModule.auth.signInAnonymously().await()
        }
        FirebaseModule.messaging.subscribeToTopic(ALERTS_TOPIC).await()
        ready = true
    }

    SmartHomeTheme {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (ready) {
                SmartHomeNavHost()
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}

package com.smarthome.app.data

import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.messaging
import com.smarthome.app.BuildConfig

const val HOUSEHOLD_ID = "demo-household"
const val ALERTS_TOPIC = "household_alerts"

object FirebaseModule {
    val db: FirebaseFirestore by lazy {
        Firebase.firestore.apply {
            if (BuildConfig.USE_EMULATOR) {
                useEmulator("10.0.2.2", 8080)
            }
        }
    }

    val messaging: FirebaseMessaging by lazy { Firebase.messaging }
}

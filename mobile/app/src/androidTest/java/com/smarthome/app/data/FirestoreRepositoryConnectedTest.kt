package com.smarthome.app.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.smarthome.app.data.dto.DeviceStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class FirestoreRepositoryConnectedTest {

    private val floorId = "mobile-test-floor-${UUID.randomUUID()}"
    private val deviceId = "mobile-test-outlet"

    @Before
    fun signIn() {
        runBlocking {
            try {
                FirebaseModule.auth.createUserWithEmailAndPassword("mobile-test@example.com", "test-password-123").await()
            } catch (_: Exception) {
                // already exists from a prior run against the same emulator instance
            }
            FirebaseModule.auth.signInWithEmailAndPassword("mobile-test@example.com", "test-password-123").await()
        }
    }

    @Test
    fun toggleDevice_reflectsThroughTheListenerFlow() {
        runBlocking {
            val floorRef = FirebaseModule.db.collection("households").document(HOUSEHOLD_ID)
                .collection("floors").document(floorId)
            val deviceRef = floorRef.collection("devices").document(deviceId)

            floorRef.set(mapOf("name" to "Test Floor", "gridRows" to 4L, "gridCols" to 4L, "backgroundImageUrl" to "", "order" to 99L)).await()
            deviceRef.set(mapOf("type" to "outlet", "name" to "Test Outlet", "row" to 0L, "col" to 0L, "status" to "OFF")).await()

            FirestoreRepository.toggleDevice(floorId, deviceId, DeviceStatus.ON)

            val devices = FirestoreRepository.devices(floorId).first { it.any { d -> d.status == DeviceStatus.ON } }
            assertEquals(DeviceStatus.ON, devices.first { it.id == deviceId }.status)

            deviceRef.delete().await()
            floorRef.delete().await()
        }
    }
}

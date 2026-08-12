package com.smarthome.app.data

import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FirebaseFirestoreException
import com.smarthome.app.data.dto.Alert
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.DeviceStatus
import com.smarthome.app.data.dto.DeviceSchedule
import com.smarthome.app.data.dto.Floor
import com.smarthome.app.data.dto.SwitchEntry
import com.smarthome.app.data.dto.UsageEvent
import com.smarthome.app.data.dto.UsageLog
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

// Pure functions extracted so write semantics are unit-testable without a live
// Firestore instance — see FirestoreRepositoryWritePayloadTest.
fun safetyTogglePayload(turningOn: Boolean, nowMs: Long): Map<String, Any?> = mapOf(
    "status" to if (turningOn) "ON" else "OFF",
    "turnedOnAt" to if (turningOn) nowMs else null
)

fun switchesPayload(
    switches: List<SwitchEntry>,
    targetId: String,
    newStatus: DeviceStatus
): List<SwitchEntry> = switches.map { if (it.id == targetId) it.copy(status = newStatus) else it }

fun aggregateSwitchStatus(switches: List<SwitchEntry>): DeviceStatus =
    if (switches.any { it.status == DeviceStatus.ON }) DeviceStatus.ON else DeviceStatus.OFF

fun safetyLimitPayload(maxOnDurationSec: Long): Map<String, Any?> =
    mapOf("maxOnDurationSec" to maxOnDurationSec)

fun schedulePayload(schedule: DeviceSchedule): Map<String, Any?> =
    mapOf("schedule" to schedule.toMap())

object FirestoreRepository {

    private fun householdRef() = FirebaseModule.db.collection("households").document(HOUSEHOLD_ID)
    private fun floorsRef(): CollectionReference = householdRef().collection("floors")
    private fun devicesRef(floorId: String): CollectionReference =
        floorsRef().document(floorId).collection("devices")
    private fun alertsRef(): CollectionReference = householdRef().collection("alerts")
    private fun usageLogsRef(): CollectionReference = householdRef().collection("usageLogs")

    fun floors(): Flow<List<Floor>> = callbackFlow {
        val registration = floorsRef().addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            val floors = snapshot?.documents
                ?.mapNotNull { doc -> doc.data?.let { Floor.fromMap(doc.id, it) } }
                ?.sortedBy { it.order }
                ?: emptyList()
            trySend(floors)
        }
        awaitClose { registration.remove() }
    }

    fun devices(floorId: String): Flow<List<Device>> = callbackFlow {
        val registration = devicesRef(floorId).addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            val devices = snapshot?.documents
                ?.mapNotNull { doc -> doc.data?.let { Device.fromMap(doc.id, it) } }
                ?: emptyList()
            trySend(devices)
        }
        awaitClose { registration.remove() }
    }

    fun alerts(): Flow<List<Alert>> = callbackFlow {
        val registration = alertsRef().addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            val alerts = snapshot?.documents
                ?.mapNotNull { doc -> doc.data?.let { Alert.fromMap(doc.id, it) } }
                ?.sortedByDescending { it.triggeredAt }
                ?: emptyList()
            trySend(alerts)
        }
        awaitClose { registration.remove() }
    }

    fun usageLogs(): Flow<List<UsageLog>> = callbackFlow {
        val registration = usageLogsRef().addSnapshotListener { snapshot, error ->
            if (error != null) { close(error); return@addSnapshotListener }
            val logs = snapshot?.documents
                ?.mapNotNull { doc -> doc.data?.let { UsageLog.fromMap(doc.id, it) } }
                ?.sortedByDescending { it.timestamp }
                ?: emptyList()
            trySend(logs)
        }
        awaitClose { registration.remove() }
    }

    suspend fun toggleDevice(floorId: String, deviceId: String, newStatus: DeviceStatus) {
        devicesRef(floorId).document(deviceId).update("status", newStatus.wire).await()
        appendUsageLog(deviceId, floorId, if (newStatus == DeviceStatus.ON) UsageEvent.ON else UsageEvent.OFF)
    }

    suspend fun setSwitch(
        floorId: String,
        deviceId: String,
        currentSwitches: List<SwitchEntry>,
        targetSwitchId: String,
        newStatus: DeviceStatus
    ) {
        val updated = switchesPayload(currentSwitches, targetSwitchId, newStatus)
        devicesRef(floorId).document(deviceId)
            .update(
                mapOf(
                    "switches" to updated.map { it.toMap() },
                    "status" to aggregateSwitchStatus(updated).wire
                )
            ).await()
        appendUsageLog(deviceId, floorId, if (newStatus == DeviceStatus.ON) UsageEvent.ON else UsageEvent.OFF)
    }

    suspend fun toggleSafetyDevice(floorId: String, deviceId: String, turningOn: Boolean) {
        val payload = safetyTogglePayload(turningOn, System.currentTimeMillis())
        devicesRef(floorId).document(deviceId).update(payload).await()
        appendUsageLog(deviceId, floorId, if (turningOn) UsageEvent.ON else UsageEvent.OFF)
    }

    suspend fun updateSafetyLimit(floorId: String, deviceId: String, maxOnDurationSec: Long) {
        devicesRef(floorId).document(deviceId).update(safetyLimitPayload(maxOnDurationSec)).await()
    }

    suspend fun updateDeviceSchedule(floorId: String, deviceId: String, schedule: DeviceSchedule) {
        devicesRef(floorId).document(deviceId).update(schedulePayload(schedule)).await()
    }

    suspend fun appendUsageLog(deviceId: String, floorId: String, event: UsageEvent) {
        val log = UsageLog(deviceId = deviceId, floorId = floorId, event = event, timestamp = System.currentTimeMillis())
        usageLogsRef().add(log.toMap()).await()
    }
}

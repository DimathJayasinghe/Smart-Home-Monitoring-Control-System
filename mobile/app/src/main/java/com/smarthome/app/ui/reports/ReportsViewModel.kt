package com.smarthome.app.ui.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smarthome.app.data.FirestoreRepository
import com.smarthome.app.data.dto.Device
import com.smarthome.app.data.dto.UsageLog
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ReportsViewModel : ViewModel() {
    val usageLogs: StateFlow<List<UsageLog>> = FirestoreRepository.usageLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val floors = FirestoreRepository.floors()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Flattened devices across every floor, kept fresh via flatMapLatest over the
    // floor list so a device rename/add is reflected without a manual refresh.
    val allDevices: StateFlow<List<Device>> = floors
        .flatMapLatest { floorList ->
            if (floorList.isEmpty()) flowOf(emptyList())
            else combine(floorList.map { FirestoreRepository.devices(it.id) }) { arrays -> arrays.toList().flatten() }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val onTimeByDeviceAndDay = usageLogs
        .map { logs -> aggregateOnTimeByDeviceAndDay(logs) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())
}

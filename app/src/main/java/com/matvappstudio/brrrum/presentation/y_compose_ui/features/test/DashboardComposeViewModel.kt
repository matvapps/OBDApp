package com.matvappstudio.brrrum.presentation.y_compose_ui.features.test

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.ObdService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for Compose-based dashboard.
 * Aggregates OBD data and connection status for reactive UI updates.
 */
class DashboardComposeViewModel : ViewModel() {

    // Map of PID code to its current value string
    private val _obdValues = MutableStateFlow<Map<String, String>>(emptyMap())
    val obdValues = _obdValues.asStateFlow()

    // Current OBD connection state (device name or null)
    val connectionState = ObdService.connectionFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    init {
        // Collect real-time OBD data
        viewModelScope.launch {
            ObdService.obdDataFlow.collect { (pid, value) ->
                val currentMap = _obdValues.value.toMutableMap()
                currentMap[pid] = value
                _obdValues.value = currentMap
            }
        }

        // Reset values on disconnect
        viewModelScope.launch {
            connectionState.collect { deviceName ->
                if (deviceName == null) {
                    _obdValues.value = emptyMap()
                }
            }
        }
    }
}
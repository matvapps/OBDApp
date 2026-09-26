package com.matvappstudio.brrrum.presentation.features.presale.check_connection

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.ObdSessionManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class ConnectionCheckStatus {
    IDLE,
    CHECKING,
    CONNECTED,
    NOT_CONNECTED
}

class CheckConnectionViewModel(
    private val obdSessionManager: ObdSessionManager
) : ViewModel() {

    val obdVin = obdSessionManager.vin

    private val _status = MutableStateFlow(ConnectionCheckStatus.IDLE)
    val status = _status.asStateFlow()

    private val _connectedDeviceName = MutableStateFlow<String?>(null)
    val connectedDeviceName = _connectedDeviceName.asStateFlow()

    fun startChecking(withAnimation: Boolean = true) {
        viewModelScope.launch {
            if (withAnimation) {
                _status.value = ConnectionCheckStatus.CHECKING
                delay(3000) // Correct animation delay as requested
            }
            
            val device = obdSessionManager.connectionState.value
            if (device != null) {
                _connectedDeviceName.value = device
                _status.value = ConnectionCheckStatus.CONNECTED
            } else {
                _status.value = ConnectionCheckStatus.NOT_CONNECTED
            }
        }
    }

    fun quickCheck() {
        val device = obdSessionManager.connectionState.value
        if (device != null) {
            _connectedDeviceName.value = device
            _status.value = ConnectionCheckStatus.CONNECTED
        } else {
            // Keep current status if not connected yet, 
            // but if we were previously checking, we might want to update to NOT_CONNECTED
            if (_status.value != ConnectionCheckStatus.CHECKING) {
                _status.value = ConnectionCheckStatus.NOT_CONNECTED
            }
        }
    }
}

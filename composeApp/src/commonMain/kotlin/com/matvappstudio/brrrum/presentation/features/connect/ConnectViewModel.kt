package com.matvappstudio.brrrum.presentation.features.connect

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.models.ConnectableDevice
import com.matvappstudio.brrrum.obd.DeviceScanner
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.components.ads.AdManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ConnectViewModel(
    private val obdReader: KmpObdReader,
    private val deviceScanner: DeviceScanner,
    private val adManager: AdManager
) : ViewModel() {

    private val _connectionStatus = MutableStateFlow(ConnectionStatus.IDLE)
    val connectionStatus: StateFlow<ConnectionStatus> = _connectionStatus.asStateFlow()

    private val _selectedDevice = MutableStateFlow<ConnectableDevice?>(null)
    val selectedDevice: StateFlow<ConnectableDevice?> = _selectedDevice.asStateFlow()

    val foundDevices = deviceScanner.foundDevices
    val isScanning = deviceScanner.isScanning

    val connectionState = obdReader.connectionState.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    init {
        viewModelScope.launch {
            obdReader.events.collect { event ->
                when (event) {
                    is KmpObdReader.ObdEvent.Connecting -> {
                        _connectionStatus.value = ConnectionStatus.LOADING
                    }
                    is KmpObdReader.ObdEvent.Connected -> {
                        _connectionStatus.value = ConnectionStatus.INIT
                    }
                    is KmpObdReader.ObdEvent.Ready -> {
                        _connectionStatus.value = ConnectionStatus.SUCCESS
                    }
                    is KmpObdReader.ObdEvent.Disconnected -> {
                        _connectionStatus.value = ConnectionStatus.IDLE
                    }
                    is KmpObdReader.ObdEvent.Error -> {
                        _connectionStatus.value = ConnectionStatus.ERROR
                    }
                    else -> {}
                }
            }
        }
    }

    fun startDiscovery(type: ConnectionType) {
        val scannerType = if (type == ConnectionType.BLUETOOTH) {
            ConnectableDevice.DeviceType.BLUETOOTH
        } else {
            ConnectableDevice.DeviceType.WIFI
        }
        deviceScanner.startScan(scannerType)
    }

    fun stopDiscovery() {
        deviceScanner.stopScan()
    }

    fun connectToDevice(device: ConnectableDevice) {
        _selectedDevice.value = device
        _connectionStatus.value = ConnectionStatus.LOADING
        obdReader.connect(device.address)
    }

    fun disconnect() {
        obdReader.disconnect()
        _connectionStatus.value = ConnectionStatus.IDLE
        _selectedDevice.value = null
    }

    fun retry() {
        _selectedDevice.value?.let {
            connectToDevice(it)
        }
    }

    fun showConnectionInterstitial(onFinished: () -> Unit) {
        adManager.showInterstitialIfAllowed {
            onFinished()
        }
    }
}

package com.matvappstudio.brrrum.obd

import com.matvappstudio.brrrum.obd.models.ConnectableDevice
import kotlinx.coroutines.flow.StateFlow

interface DeviceScanner {
    val foundDevices: StateFlow<List<ConnectableDevice>>
    val isScanning: StateFlow<Boolean>

    fun startScan(type: ConnectableDevice.DeviceType)
    fun stopScan()
}

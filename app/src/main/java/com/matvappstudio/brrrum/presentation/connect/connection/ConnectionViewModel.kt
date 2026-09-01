package com.matvappstudio.brrrum.presentation.connect.connection

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Intent
import androidx.lifecycle.ViewModel
import com.matvappstudio.brrrum.obd.OBDReader
import com.matvappstudio.brrrum.obd.ObdService

class ConnectionViewModel(private val obdReader: OBDReader) : ViewModel() {

    val connectionState = ObdService.connectionFlow
    val readyState = ObdService.readyFlow
    val errorState = ObdService.errorFlow

    @SuppressLint("MissingPermission")
    fun connectToDevice(device: BluetoothDevice) {
        val intent = Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_CONNECT_BT
            putExtra(ObdService.EXTRA_ADDRESS, device.address)
            putExtra(ObdService.EXTRA_NAME, device.name)
        }
        obdReader.context.startService(intent)
    }

    fun connectToWifi() {
        val intent = Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_CONNECT_WIFI
        }
        obdReader.context.startService(intent)
    }
}

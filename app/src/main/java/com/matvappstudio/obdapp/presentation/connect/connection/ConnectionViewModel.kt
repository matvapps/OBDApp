package com.matvappstudio.obdapp.presentation.connect.connection

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Intent
import androidx.lifecycle.ViewModel
import com.matvappstudio.obdapp.obd.OBDReader
import com.matvappstudio.obdapp.obd.ObdService

class ConnectionViewModel(private val obdReader: OBDReader) : ViewModel() {

    val connectionState = ObdService.connectionFlow

    @SuppressLint("MissingPermission")
    fun connectToDevice(device: BluetoothDevice) {
        val intent = Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_CONNECT_BT
            putExtra(ObdService.EXTRA_ADDRESS, device.address)
            putExtra(ObdService.EXTRA_NAME, device.name)
        }
        obdReader.context.startService(intent)
    }
}

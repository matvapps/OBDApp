package com.matvappstudio.obdapp.presentation.main.home

import androidx.lifecycle.ViewModel
import com.matvappstudio.obdapp.obd.OBDReader
import com.matvappstudio.obdapp.obd.ObdService

class HomeViewModel(private val obdReader: OBDReader) : ViewModel() {

    val obdData = ObdService.obdDataFlow
    val voltageData = ObdService.voltageFlow
    val connectionState = ObdService.connectionFlow

    fun disconnect() = obdReader.disconnect()
}

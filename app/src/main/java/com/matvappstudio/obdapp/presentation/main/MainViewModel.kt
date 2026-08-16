package com.matvappstudio.obdapp.presentation.main

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.obdapp.models.DashboardDevice
import com.matvappstudio.obdapp.obd.OBDReader
import com.matvappstudio.obdapp.obd.ObdService
import com.matvappstudio.obdapp.obd.models.PidObj
import com.matvappstudio.obdapp.repo.dashboard_device.IDashboardDeviceRepo
import com.matvappstudio.obdapp.repo.pids.IPidsRepo
import com.matvappstudio.obdapp.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

class MainViewModel(
    private val dashboardDeviceRepo: IDashboardDeviceRepo,
    private val pidsRepo: IPidsRepo,
    private val obdReader: OBDReader
) : ViewModel() {

    private val disposables = CompositeDisposable()
    
    private val _dashboardDevices = MutableStateFlow<List<DashboardDevice>>(emptyList())
    val dashboardDevices = _dashboardDevices.asStateFlow()

    private val _defaultPids = MutableStateFlow<List<PidObj>>(emptyList())
    val defaultPids = _defaultPids.asStateFlow()

    val obdData = ObdService.obdDataFlow
    val voltageData = ObdService.voltageFlow
    val connectionState = ObdService.connectionFlow

    fun getPids() {
        pidsRepo.getPids()
            .applySchedulers()
            .subscribe({
                _defaultPids.value = it
                obdReader.setDefaultPidCommands(it)
            }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun getDevices() {
        dashboardDeviceRepo.getAllDashboardDevices()
            .applySchedulers()
            .subscribe({
                _dashboardDevices.value = it
            }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun updateDevice(device: DashboardDevice) {
        dashboardDeviceRepo.update(device).applySchedulers().subscribe().addTo(disposables)
    }

    fun addDevice(device: DashboardDevice) {
        dashboardDeviceRepo.add(device).applySchedulers().subscribe().addTo(disposables)
    }

    fun deleteDevice(device: DashboardDevice) {
        dashboardDeviceRepo.delete(device).applySchedulers().subscribe().addTo(disposables)
    }

    fun setVisiblePids(items: List<String>) {
        obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_UPDATE_DYNAMIC_PIDS
            putStringArrayListExtra(ObdService.EXTRA_PIDS, ArrayList(items))
        })
    }

    fun disconnect() = obdReader.disconnect()
    fun isConnected() = obdReader.isConnected()

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

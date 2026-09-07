package com.matvappstudio.brrrum.presentation.main

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import com.matvappstudio.brrrum.domain.repository.ICarsRepo
import com.matvappstudio.brrrum.domain.repository.IDashboardDeviceRepo
import com.matvappstudio.brrrum.domain.repository.IPidsRepo
import com.matvappstudio.brrrum.domain.util.IResourceManager
import com.matvappstudio.brrrum.obd.OBDReader
import com.matvappstudio.brrrum.obd.ObdService
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class MainViewModel(
    private val dashboardDeviceRepo: IDashboardDeviceRepo,
    private val pidsRepo: IPidsRepo,
    private val carsRepo: ICarsRepo,
    private val prefsRepo: PrefsRepo,
    private val resourceManager: IResourceManager,
    val obdReader: OBDReader
) : ViewModel() {

    private val disposables = CompositeDisposable()
    
    private val _dashboardDevices = MutableStateFlow<List<DashboardDevice>>(emptyList())
    val dashboardDevices = _dashboardDevices.asStateFlow()

    private val _allPidsMap = MutableStateFlow<Map<String, PidObj>>(emptyMap())
    val allPidsMap = _allPidsMap.asStateFlow()

    private val _selectedCar = MutableStateFlow<CarEntity?>(null)
    val selectedCar = _selectedCar.asStateFlow()

    val obdData = ObdService.obdDataFlow
    val obdCommandSent = ObdService.commandSentFlow
    val connectionState = ObdService.connectionFlow
    val defaultPids = MutableStateFlow<List<PidObj>>(emptyList())

    val isOptimizePerformance = prefsRepo.optimizePerformanceFlow
    val isHistoryEnabled = prefsRepo.historyEnableFlow
    val isMetric = prefsRepo.isMetricFlow

    init {
        getPids()
        getDevices()
        checkAutorun()
        loadSelectedCar()
        
        viewModelScope.launch {
            prefsRepo.selectedCarIdFlow.collect {
                loadSelectedCar()
            }
        }

        viewModelScope.launch {
            prefsRepo.defaultCarFlow.collect {
                if (prefsRepo.selectedCarId == -1L) {
                    loadSelectedCar()
                }
            }
        }
    }

    private fun checkAutorun() {
        if (prefsRepo.isAutoRun && !isConnected()) {
            obdReader.protocolNum = prefsRepo.lastProtocol
            when (prefsRepo.lastConnectionType) {
                "BT" -> {
                    val addr = prefsRepo.lastBtAddress
                    val name = prefsRepo.lastBtName
                    if (addr != null) {
                        obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
                            action = ObdService.ACTION_CONNECT_BT
                            putExtra(ObdService.EXTRA_ADDRESS, addr)
                            putExtra(ObdService.EXTRA_NAME, name ?: "Device")
                        })
                    }
                }
                "WIFI" -> {
                    obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
                        action = ObdService.ACTION_CONNECT_WIFI
                    })
                }
            }
        }
    }

    fun getPids() {
        pidsRepo.getPids()
            .applySchedulers()
            .subscribe({ pids ->
                Timber.d("MainViewModel: Received ${pids.size} PIDs from repo")
                defaultPids.value = pids
                _allPidsMap.value = pids.associateBy { it.pidCode }
                obdReader.setDefaultPidCommands(pids)
            }, { 
                Timber.e(it, "MainViewModel: Error getting PIDs")
            })
            .addTo(disposables)
    }

    private var devicesDisposable: io.reactivex.disposables.Disposable? = null

    fun getDevices() {
        devicesDisposable?.dispose()
        devicesDisposable = dashboardDeviceRepo.getAllDashboardDevices()
            .applySchedulers()
            .subscribe({
                _dashboardDevices.value = it
            }, { Timber.e(it) })
        devicesDisposable?.addTo(disposables)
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

    fun setStaticPids(items: List<String>) {
        obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_UPDATE_STATIC_PIDS
            putStringArrayListExtra(ObdService.EXTRA_PIDS, ArrayList(items))
        })
    }

    fun setVisiblePids(items: List<String>) {
        obdReader.context.startService(Intent(obdReader.context, ObdService::class.java).apply {
            action = ObdService.ACTION_UPDATE_DYNAMIC_PIDS
            putStringArrayListExtra(ObdService.EXTRA_PIDS, ArrayList(items))
        })
    }

    fun loadSelectedCar() {
        val carId = prefsRepo.selectedCarId
        if (carId == -1L) {
            _selectedCar.value = prefsRepo.defaultCar ?: getDefaultCar()
        } else {
            carsRepo.getCarById(carId)
                .applySchedulers()
                .subscribe({ car ->
                    _selectedCar.value = car
                }, { error ->
                    Timber.e(error)
                    _selectedCar.value = prefsRepo.defaultCar ?: getDefaultCar()
                })
                .addTo(disposables)
        }
    }

    private fun getDefaultCar() = CarEntity(
        id = -1,
        name = resourceManager.getString(R.string.car_label_default),
        vin = "---"
    )

    fun disconnect() = obdReader.disconnect()
    fun isConnected() = obdReader.isConnected()

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

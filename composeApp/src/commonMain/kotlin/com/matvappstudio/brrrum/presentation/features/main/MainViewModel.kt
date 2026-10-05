package com.matvappstudio.brrrum.presentation.features.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import com.matvappstudio.brrrum.domain.repository.DashboardDeviceRepository
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.obd.ObdSessionManager
import com.matvappstudio.brrrum.obd.SelfTestResult
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.domain.model.UserProfile
import com.matvappstudio.brrrum.presentation.features.ai_agent.AnalysisLauncher
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class VinEvent {
    data class SuggestChangeProfile(val car: CarEntity, val vin: String) : VinEvent()
    data class SuggestSaveVin(val car: CarEntity, val vin: String) : VinEvent()
}

class MainViewModel(
    private val dashboardDeviceRepository: DashboardDeviceRepository,
    private val pidsRepository: PidsRepository,
    private val carsRepository: CarsRepository,
    private val prefsRepo: PrefsRepo,
    private val historyRepository: HistoryRepository,
    private val sessionManager: ObdSessionManager,
    val obdReader: KmpObdReader,
    private val analysisLauncher: AnalysisLauncher,
    private val monetizationRepository: MonetizationRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = monetizationRepository.userProfile

    private val _dashboardDevices = MutableStateFlow<List<DashboardDevice>>(emptyList())
    val dashboardDevices = _dashboardDevices.asStateFlow()

    private val _allPidsMap = MutableStateFlow<Map<String, PidObj>>(emptyMap())
    val allPidsMap = _allPidsMap.asStateFlow()

    private val _selectedCar = MutableStateFlow<CarEntity?>(null)
    val selectedCar = _selectedCar.asStateFlow()

    private val _testObdData = MutableSharedFlow<KmpObdReader.ObdData>(replay = 0)
    private val _testConnectionState = MutableStateFlow<String?>(null)
    val obdData = merge(obdReader.data, _testObdData.asSharedFlow())
    val connectionState = merge(obdReader.connectionState)
    val defaultPids = MutableStateFlow<List<PidObj>>(emptyList())

    val isOptimizePerformance = prefsRepo.optimizePerformanceFlow
    val isHistoryEnabled = prefsRepo.historyEnableFlow
    val isMetric = prefsRepo.isMetricFlow

    val monitorStatus = obdReader.monitorStatus
    val vin = obdReader.vin

    val analysisProgresses: StateFlow<List<Float>> = analysisLauncher.activeAnalysisProgress

    private val _currentFaults = MutableStateFlow<Map<String, FaultStatus>>(emptyMap())
    val currentFaults = _currentFaults.asStateFlow()

    private val _isScanningFaults = MutableStateFlow(false)
    val isScanningFaults = _isScanningFaults.asStateFlow()

    private val _selfTestResults = MutableStateFlow<List<SelfTestResult>>(emptyList())
    val selfTestResults = _selfTestResults.asStateFlow()

    private val _selfTestsHasRun = MutableStateFlow(false)
    val selfTestsHasRun = _selfTestsHasRun.asStateFlow()
    private var selfTestsPending = false

    private val _vinEvent = Channel<VinEvent>(Channel.BUFFERED)
    val vinEvent = _vinEvent.receiveAsFlow()

    private var lastReceivedVin: String? = null
    private var isVinHandledForCurrentSession = false

    init {
        getPids()
        getDevices()
        loadSelectedCar()

        viewModelScope.launch {
            prefsRepo.selectedCarIdFlow.collect {
                loadSelectedCar()
            }
        }

        obdReader.data.onEach { data ->
            when (data) {
                is KmpObdReader.ObdData.Faults -> {
                    if (data.codes.isEmpty()) {
                        _currentFaults.value = emptyMap()
                    } else {
                        _currentFaults.update { it + data.codes.toMap() }
                    }
                }
                is KmpObdReader.ObdData.Vin -> {
                    val vin = data.vin
                    if (vin.length >= 17 && vin != "---") {
                        if (vin != lastReceivedVin && !isVinHandledForCurrentSession) {
                            lastReceivedVin = vin
                            isVinHandledForCurrentSession = true
                            handleVinReceived(vin)
                        }
                    }
                }
                is KmpObdReader.ObdData.SelfTests -> {
                    _selfTestResults.value = data.results
                    _selfTestsHasRun.value = true
                    selfTestsPending = false
                }
                else -> {}
            }
        }.launchIn(viewModelScope)

        obdReader.events.onEach { event ->
            when (event) {
                is KmpObdReader.ObdEvent.ScanningState -> {
                    _isScanningFaults.value = event.isScanning
                    if (event.isScanning) {
                        _currentFaults.value = emptyMap()
                    }
                    if (!event.isScanning && selfTestsPending) {
                        _selfTestsHasRun.value = true
                        selfTestsPending = false
                    }
                }
                is KmpObdReader.ObdEvent.Connected -> {
                    _currentFaults.value = emptyMap()
                    _selfTestResults.value = emptyList()
                    _selfTestsHasRun.value = false
                    selfTestsPending = false
                }
                is KmpObdReader.ObdEvent.Disconnected -> {
                    _currentFaults.value = emptyMap()
                    _selfTestResults.value = emptyList()
                    _selfTestsHasRun.value = false
                    selfTestsPending = false
                    isVinHandledForCurrentSession = false
                    lastReceivedVin = null
                }
                else -> {}
            }
        }.launchIn(viewModelScope)
    }

    private fun handleVinReceived(vin: String) {
        viewModelScope.launch {
            val currentCar = selectedCar.value
            val allCars = carsRepository.getAllCars().first()
            val carWithVin = allCars.find { it.vin == vin }

            if (carWithVin != null) {
                if (carWithVin.id != currentCar?.id) {
                    _vinEvent.send(VinEvent.SuggestChangeProfile(carWithVin, vin))
                }
            } else if (currentCar != null && currentCar.id != -1L &&
                (currentCar.vin.isBlank() || currentCar.vin == "---")) {
                _vinEvent.send(VinEvent.SuggestSaveVin(currentCar, vin))
            }
        }
    }

    fun updateCarVin(car: CarEntity, vin: String) {
        viewModelScope.launch {
            val updatedCar = car.copy(vin = vin)
            carsRepository.updateCar(updatedCar)
            loadSelectedCar()
        }
    }

    fun selectCar(car: CarEntity) {
        prefsRepo.selectedCarId = car.id
        loadSelectedCar()
    }

    fun getPids() {
        viewModelScope.launch {
            pidsRepository.getPids()
                .collect { pids ->
                val pidsMap = withContext(Dispatchers.Default) { pids.associateBy { it.pidCode } }
                defaultPids.value = pids
                _allPidsMap.value = pidsMap
                obdReader.setDefaultPidCommands(pids)
            }
        }
    }

    private val _customPagesCount = MutableStateFlow(4)
    val customPagesCount: StateFlow<Int> = _customPagesCount.asStateFlow()

    fun addCustomPage() {
        _customPagesCount.update { it + 1 }
    }

    fun getDevices() {
        dashboardDeviceRepository.getAllDashboardDevices()
            .onEach { devices ->
                _dashboardDevices.value = devices
                val maxPage = (devices.maxOfOrNull { it.pageNum } ?: 0).coerceAtLeast(4)
                if (maxPage > _customPagesCount.value) {
                    _customPagesCount.value = maxPage
                }
            }
            .launchIn(viewModelScope)
    }

    fun updateDevice(device: DashboardDevice) {
        viewModelScope.launch { dashboardDeviceRepository.update(device) }
    }

    fun addDevice(device: DashboardDevice) {
        viewModelScope.launch { dashboardDeviceRepository.add(device) }
    }

    fun deleteDevice(device: DashboardDevice) {
        viewModelScope.launch { dashboardDeviceRepository.delete(device) }
    }

    fun setStaticPids(items: List<String>) {
        obdReader.setStaticPids(items)
    }

    fun setVisiblePids(items: List<String>) {
        Napier.d("MainViewModel: setting visible PIDs to $items")
        obdReader.setDynamicPids(items)
    }

    fun loadSelectedCar() {
        viewModelScope.launch {
            val carId = prefsRepo.selectedCarId
            if (carId == -1L) {
                _selectedCar.value = prefsRepo.defaultCar ?: CarEntity.DEFAULT
            } else {
                carsRepository.getCarById(carId).collect { car ->
                    _selectedCar.value = car ?: prefsRepo.defaultCar ?: CarEntity.DEFAULT
                }
            }
        }
    }

    fun disconnect() = obdReader.disconnect()
    fun startSelfTests() {
        selfTestsPending = true
        obdReader.startSelfTests()
    }
    fun isConnected() = obdReader.isConnected()

//    private fun startCoolantTest() {
//        viewModelScope.launch {
//            delay(5000) // Wait for app to settle
//            _testConnectionState.value = "Test Mode"
//
//            // Phase 1: Low (5 sec)
////            repeat(5) {
////                _testObdData.emit(KmpObdReader.ObdData.PidValue("0105", "50.0"))
////                delay(1000)
////            }
////            // Phase 2: Normal (5 sec)
////            repeat(5) {
////                _testObdData.emit(KmpObdReader.ObdData.PidValue("0105", "90.0"))
////                delay(1000)
////            }
//            // Phase 3: High (50 sec)
//            repeat(50) {
//                _testObdData.emit(KmpObdReader.ObdData.PidValue("0105", "125.0"))
//                delay(1000)
//            }
//
//            _testConnectionState.value = null
//        }
//    }
}

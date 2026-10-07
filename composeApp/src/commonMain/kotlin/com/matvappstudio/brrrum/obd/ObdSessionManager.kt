package com.matvappstudio.brrrum.obd

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_connected_status
import brrrum.composeapp.generated.resources.car_label_default
import brrrum.composeapp.generated.resources.label_adapter
import brrrum.composeapp.generated.resources.label_default_profile
import com.matvappstudio.brrrum.data.local.db.dao.ChatDao
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.utils.analytics.AnalyticsManager
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.PlatformUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

class ObdSessionManager(
    private val obdReader: KmpObdReader,
    private val historyRepository: HistoryRepository,
    private val prefsRepo: PrefsRepo,
    private val chatDao: ChatDao,
    private val carsRepo: CarsRepository,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
) {
    private val chartPidsMap = mutableMapOf<Long, List<String>>()
    private val activeChartPids = mutableSetOf<String>()
    private var lastConnectionMessageState: Boolean? = null
    private val _activeChartIds = MutableStateFlow<Set<Long>>(emptySet())
    val activeChartIds = _activeChartIds.asStateFlow()

    val connectionState = obdReader.connectionState
    val vin = obdReader.vin

    private val _newPointFlow = MutableSharedFlow<ObdDataPointEntity>(replay = 1, extraBufferCapacity = 64)
    val newPointFlow = _newPointFlow.asSharedFlow()

    init {
        observeObdData()
        observeConnectionState()
    }

    fun startChartCollection(chartId: Long, pids: List<String>) {
        chartPidsMap[chartId] = pids
        val current = _activeChartIds.value.toMutableSet()
        if (current.add(chartId)) {
            _activeChartIds.value = current
            refreshActivePids()
        }
    }

    fun stopChartCollection(chartId: Long) {
        val current = _activeChartIds.value.toMutableSet()
        if (current.remove(chartId)) {
            _activeChartIds.value = current
            refreshActivePids()
        }
    }

    private fun refreshActivePids() {
        val activeIds = _activeChartIds.value
        val newPids = mutableSetOf<String>()
        activeIds.forEach { id ->
            chartPidsMap[id]?.let { pids ->
                pids.forEach { pid ->
                    newPids.add(PidUtility.toFullPid(pid))
                }
            }
        }
        
        activeChartPids.clear()
        activeChartPids.addAll(newPids)
        obdReader.setExtraPids(activeChartPids.toList())
    }

    private fun observeObdData() {
        obdReader.data.onEach { data ->
            when (data) {
                is KmpObdReader.ObdData.PidValue -> {
                    if (data.pid.startsWith("02")) return@onEach // Extra safety check

                    val floatValue = data.value.replace(",", ".").toFloatOrNull()
                    val value = floatValue ?: 0f
                    val formatted = if (floatValue == null) data.value else null
                    
                    historyRepository.addDataPoint(
                        pid = data.pid,
                        value = value,
                        formatted = formatted,
                        raw = data.raw,
                        forceSave = false
                    )

                    if (activeChartPids.contains(data.pid)) {
                        _newPointFlow.tryEmit(
                            ObdDataPointEntity(
                                sessionId = historyRepository.getCurrentSessionId() ?: 0,
                                carId = prefsRepo.selectedCarId,
                                pid = data.pid,
                                value = value,
                                formattedValue = formatted,
                                rawValue = data.raw,
                                timestamp = PlatformUtils.currentTimeMillis()
                            )
                        )
                    }
                }
                is KmpObdReader.ObdData.Voltage -> {
                    val value = data.voltage
                    historyRepository.addDataPoint(
                        pid = "ATRV",
                        value = value,
                        formatted = "${value}V",
                        forceSave = false
                    )
                    
                    if (activeChartPids.contains("ATRV")) {
                        _newPointFlow.tryEmit(
                            ObdDataPointEntity(
                                sessionId = historyRepository.getCurrentSessionId() ?: 0,
                                carId = prefsRepo.selectedCarId,
                                pid = "ATRV",
                                value = value,
                                formattedValue = "${value}V",
                                timestamp = PlatformUtils.currentTimeMillis()
                            )
                        )
                    }
                }
                is KmpObdReader.ObdData.Vin -> {
                    historyRepository.addDataPoint(
                        pid = "0902",
                        value = 0f,
                        formatted = data.vin,
                        raw = data.raw,
                        forceSave = false
                    )
                }
                is KmpObdReader.ObdData.Monitor -> {
                    historyRepository.addDataPoint(
                        pid = "0101",
                        value = data.status.dtcCount.toFloat(),
                        formatted = data.status.toString(),
                        raw = data.raw,
                        forceSave = false
                    )
                }
                is KmpObdReader.ObdData.Faults -> {
                    val codes = data.codes.map { it.first }
                    AnalyticsManager.logDtcScanned(codes.size, codes)
                    if (prefsRepo.isHistoryEnabled) {
                        data.codes.forEach { (code, status) ->
                            historyRepository.addFault(code, status)
                        }
                    }
                }
                is KmpObdReader.ObdData.FreezeFrameData -> {
                    AnalyticsManager.logFreezeFrameLoaded(data.dtc)
                    if (prefsRepo.isHistoryEnabled) {
                        historyRepository.addFault(data.dtc, freezeFrameData = data.pids)
                    }
                }
                is KmpObdReader.ObdData.SelfTests -> {
                    historyRepository.addSelfTestResults(data.results)
                }
                else -> {}
            }
        }.launchIn(scope)
    }

    private fun observeConnectionState() {
        obdReader.events.onEach { event ->
            when (event) {
                is KmpObdReader.ObdEvent.Connected -> {
                    if (lastConnectionMessageState == true) return@onEach
                    lastConnectionMessageState = true
                    val carId = prefsRepo.selectedCarId
                    
                    scope.launch {
                        historyRepository.clearAllTemporaryPoints()
                    }
                    
                    historyRepository.startSession(carId, event.type)

                    // Once fetch all errors if history is enabled
                    if (prefsRepo.isHistoryEnabled) {
                        obdReader.startFaultScan()
                    }
                    
                    // Show "Connected" message in chat
                    scope.launch {
                        val (carName, isPro) = getCarDetails(carId)
                        val deviceName = obdReader.connectionState.value ?: getString(Res.string.label_adapter)
                        AnalyticsManager.logObdConnected(deviceName, carName, isPro)
                        insertSystemMessage(
                            resId = Res.string.ai_agent_connected_status,
                            formatArgs = listOf(deviceName, carName)
                        )
                    }
                }
                is KmpObdReader.ObdEvent.Disconnected -> {
                    if (lastConnectionMessageState == false) return@onEach
                    lastConnectionMessageState = false
                    historyRepository.endSession()
                    _activeChartIds.value = emptySet()
                    activeChartPids.clear()
                    chartPidsMap.clear()
                    obdReader.setExtraPids(emptyList())

//                    insertSystemMessage(Res.string.ai_agent_no_connection)
                }
                else -> {}
            }
        }.launchIn(scope)
    }

    private suspend fun getCarDetails(carId: Long): Pair<String, Boolean> {
        return if (carId != -1L) {
            try {
                val car = carsRepo.getCarById(carId).first()
                Pair(car?.name ?: getString(Res.string.car_label_default), car?.isProfessionalMode == true)
            } catch (_: Exception) {
                Pair(getString(Res.string.car_label_default), false)
            }
        } else {
            val defCar = prefsRepo.defaultCar
            Pair(getString(Res.string.label_default_profile), defCar?.isProfessionalMode == true)
        }
    }

    private fun insertSystemMessage(resId: StringResource, formatArgs: List<String>? = null) {
        scope.launch {
            val now = PlatformUtils.currentTimeMillis()
            val lastInDb = chatDao.getLastMessage()

            val recentDuplicate = chatDao.getRecentSystemMessages(now - 5_000L).any {
                it.resId?.key == resId.key && it.formatArgs == formatArgs
            }
            if (recentDuplicate ||
                (lastInDb?.sender == MessageSender.SYSTEM &&
                    lastInDb.resId?.key == resId.key &&
                    lastInDb.formatArgs == formatArgs &&
                    isSameDay(lastInDb.timestamp, now))
            ) {
                return@launch
            }
            
            if (lastInDb == null || !isSameDay(lastInDb.timestamp, now)) {
                val dateText = DateTimeUtils.formatDate(now, prefsRepo.language)
                chatDao.insertMessage(ChatMessage(sender = MessageSender.SYSTEM, text = dateText, timestamp = now - 1))
            }

            chatDao.insertMessage(ChatMessage(
                sender = MessageSender.SYSTEM,
                resId = resId,
                formatArgs = formatArgs,
                timestamp = now
            ))
        }
    }

    private fun isSameDay(t1: Long, t2: Long): Boolean {
        return DateTimeUtils.formatDate(t1, "en") == DateTimeUtils.formatDate(t2, "en")
    }
}

package com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PidSample
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.StringResource
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

class DynamicColdViewModel(
    private val obdReader: KmpObdReader,
    private val onAnalysisComplete: (ColdAnalysisType, AnalysisResultData) -> Unit
) : ViewModel() {

    companion object {
        private const val MAX_CHART_POINTS = 30
    }

    private val _items = MutableStateFlow(
        ColdAnalysisType.entries.map { ColdAnalysisItem(it) }
    )
    val items = _items.asStateFlow()

    private val _isAnyRunning = MutableStateFlow(false)
    val isAnyRunning = _isAnyRunning.asStateFlow()

    private val _isAllComplete = MutableStateFlow(false)
    val isAllComplete = _isAllComplete.asStateFlow()

    private val _liveData = MutableStateFlow<Map<String, Float>>(emptyMap())
    val liveData = _liveData.asStateFlow()

    private val _chartHistory = MutableStateFlow<Map<String, List<ChartPoint>>>(emptyMap())
    val chartHistory = _chartHistory.asStateFlow()

    private val throttlePidSamples = mutableListOf<PidSample>()
    private var throttleSyncStartTime = 0L

    init {
        observeObdData()
    }

    private fun observeObdData() {
        viewModelScope.launch {
            obdReader.data.collect { data ->
                if (data is KmpObdReader.ObdData.PidValue) {
                    val value = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull() ?: 0f
                    _liveData.update { it + (data.pid to value) }

                    val throttleSyncItem = _items.value.find { it.type == ColdAnalysisType.THROTTLE_SYNC }
                    if (throttleSyncItem?.status == AnalysisStatus.RUNNING && ColdAnalysisType.THROTTLE_SYNC.targetPids.contains(data.pid)) {
                        val timestamp = PlatformUtils.currentTimeMillis() - throttleSyncStartTime
                        val point = ChartPoint(timestamp, value)
                        _chartHistory.update { history ->
                            val list = history[data.pid] ?: emptyList()
                            history + (data.pid to (list.takeLast(MAX_CHART_POINTS) + point))
                        }
                    }

                    if (_isAnyRunning.value) {
                        checkPedalLogic(data.pid, value)
                    }
                }
            }
        }
    }

    private var pedalPressed = false
    private val pedalDataPoints = mutableListOf<Pair<Float, Float>>() // Pedal vs Throttle

    private var throttleSyncJob: Job? = null
    private var lastDataReceivedTime = 0L
    private var lastUserActionTime = 0L
    private var userReminderShown = false

    private fun checkPedalLogic(pid: String, value: Float) {
        val currentItem = _items.value.find { it.type == ColdAnalysisType.THROTTLE_SYNC }
        if (currentItem?.status == AnalysisStatus.RUNNING && currentItem.pedalPressesLeft > 0) {
            if (ColdAnalysisType.THROTTLE_SYNC.targetPids.contains(pid)) {
                lastDataReceivedTime = PlatformUtils.currentTimeMillis()

                val now = PlatformUtils.currentTimeMillis() - throttleSyncStartTime
                ColdAnalysisType.THROTTLE_SYNC.targetPids.forEach { p ->
                    val v = _liveData.value[p]
                    if (v != null && v != 0f) {
                        throttlePidSamples.add(PidSample(now, p, v))
                    }
                }

                val pedal = _liveData.value["0149"] ?: 0f
                val throttle = _liveData.value["0111"] ?: 0f
                if (pedal > 5f) pedalDataPoints.add(pedal to throttle)

                if (value > 15f || pedalPressed) {
                    lastUserActionTime = PlatformUtils.currentTimeMillis()
                    userReminderShown = false
                }

                if (value > 30f && !pedalPressed) {
                    pedalPressed = true
                } else if (value < 10f && pedalPressed) {
                    pedalPressed = false
                    decrementPedalCount()
                }
            }
        }
    }

    private fun decrementPedalCount() {
        lastUserActionTime = PlatformUtils.currentTimeMillis()
        userReminderShown = false

        _items.update { current ->
            current.map {
                if (it.type == ColdAnalysisType.THROTTLE_SYNC) {
                    val newCount = (it.pedalPressesLeft - 1).coerceAtLeast(0)
                    it.copy(pedalPressesLeft = newCount)
                } else it
            }
        }

        val syncItem = _items.value.find { it.type == ColdAnalysisType.THROTTLE_SYNC }
        if (syncItem?.pedalPressesLeft == 0) {
            throttleSyncJob?.cancel()
            viewModelScope.launch {
                delay(1000)
                val result = analyzeThrottleSync()
                val samplesJson = AnalysisResultData.encodeSamples(throttlePidSamples)
                completeAnalysis(ColdAnalysisType.THROTTLE_SYNC, result.status, result.message, mapOf("samples" to samplesJson))
                startGeneratorStep()
            }
        }
    }

    private fun startThrottleSyncMonitoring() {
        throttleSyncJob?.cancel()
        val now = PlatformUtils.currentTimeMillis()
        throttleSyncStartTime = now
        lastDataReceivedTime = now
        lastUserActionTime = now
        userReminderShown = false

        throttleSyncJob = viewModelScope.launch {
            while (isActive) {
                delay(500.milliseconds)
                val syncItem = _items.value.find { it.type == ColdAnalysisType.THROTTLE_SYNC }
                if (syncItem?.status != AnalysisStatus.RUNNING) {
                    break
                }

                val current = PlatformUtils.currentTimeMillis()
                val timeSinceData = current - lastDataReceivedTime
                val timeSinceAction = current - lastUserActionTime

                if (timeSinceData >= 10_000L) {
                    val samplesJson = AnalysisResultData.encodeSamples(throttlePidSamples)
                    completeAnalysis(
                        ColdAnalysisType.THROTTLE_SYNC,
                        AnalysisStatus.COMPLETED_ERROR,
                        "Аналіз скасовано: не отримано даних від датчиків (таймаут 10 с)",
                        mapOf("samples" to samplesJson)
                    )
                    startGeneratorStep()
                    break
                }

                if (timeSinceAction >= 10_000L) {
                    if (!userReminderShown) {
                        userReminderShown = true
                        lastUserActionTime = current
                        ToastManager.show(
                            "Натисніть та відпустіть педаль газу для продовження аналізу!",
                            ToastType.WARNING
                        )
                    } else {
                        val samplesJson = AnalysisResultData.encodeSamples(throttlePidSamples)
                        completeAnalysis(
                            ColdAnalysisType.THROTTLE_SYNC,
                            AnalysisStatus.COMPLETED_ERROR,
                            "Аналіз не пройдено: відсутня реакція педалі газу",
                            mapOf("samples" to samplesJson)
                        )
                        startGeneratorStep()
                        break
                    }
                }
            }
        }
    }

    private fun analyzeThrottleSync(): DiagnosticResult {
        if (pedalDataPoints.isEmpty()) return DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Тест завершено (проблем із синхронізацією не виявлено).")

        val diffs = pedalDataPoints.map { abs(it.first - it.second) }
        val maxDiff = diffs.maxOrNull() ?: 0f
        val avgDiff = diffs.average().toFloat()

        return when {
            maxDiff > 15f -> DiagnosticResult(AnalysisStatus.COMPLETED_ERROR, "Критичне розходження педалі та заслінки! Макс різниця: ${maxDiff.toInt()}%.")
            maxDiff > 7f -> DiagnosticResult(AnalysisStatus.COMPLETED_WARNING, "Помірне розходження педалі та заслінки (Сер: ${avgDiff.toInt()}%).")
            else -> DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Ідеальна синхронізація педалі та дроселя (Макс різниця: ${maxDiff.toInt()}%).")
        }
    }

    fun startSequence() {
        if (_isAnyRunning.value || _isAllComplete.value) return

        viewModelScope.launch {
            _isAnyRunning.value = true
            _chartHistory.value = emptyMap()

            // 1. Secondary Air
            runAnalysis(ColdAnalysisType.SECONDARY_AIR)
            obdReader.setDynamicPids(ColdAnalysisType.SECONDARY_AIR.targetPids)

            val result = analyzeSecondaryAir()
            completeAnalysis(ColdAnalysisType.SECONDARY_AIR, result.status, result.message, result.rawData)
            delay(1000.milliseconds)

            // 2. Throttle Sync
            pedalDataPoints.clear()
            throttlePidSamples.clear()
            _chartHistory.value = emptyMap()
            throttleSyncStartTime = PlatformUtils.currentTimeMillis()
            runAnalysis(ColdAnalysisType.THROTTLE_SYNC)
            obdReader.setDynamicPids(ColdAnalysisType.THROTTLE_SYNC.targetPids)
            startThrottleSyncMonitoring()
        }
    }

    private suspend fun analyzeSecondaryAir(): DiagnosticResult {
        val status = withTimeoutOrNull(5000.milliseconds) {
            obdReader.data
                .filter { it is KmpObdReader.ObdData.PidValue && it.pid == "0112" }
                .map { (it as KmpObdReader.ObdData.PidValue).value }
                .first()
        }

        val samples = mutableListOf<PidSample>()
        ColdAnalysisType.SECONDARY_AIR.targetPids.forEach { p ->
            val v = _liveData.value[p]
            if (v != null && v != 0f) {
                samples.add(PidSample(0, p, v))
            }
        }
        val rawData = mapOf("samples" to AnalysisResultData.encodeSamples(samples))

        return when {
            status == null -> DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Перевірку помпа ВД пропущено (PID не підтримується).", rawData)
            status.contains("OFF", true) -> DiagnosticResult(AnalysisStatus.COMPLETED_WARNING, "Насос неактивний.", rawData)
            status.contains("ERROR", true) -> DiagnosticResult(AnalysisStatus.COMPLETED_ERROR, "Виявлено несправність системи Secondary Air!", rawData)
            else -> DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Система Secondary Air активна та справна.", rawData)
        }
    }

    private fun startGeneratorStep() {
        // Keep _isAnyRunning = true until generator test completes
        updateItem(ColdAnalysisType.GENERATOR_LOAD) {
            it.copy(status = AnalysisStatus.IDLE, isExpanded = true)
        }
    }

    fun toggleLoadAction(action: StringResource) {
        _items.update { current ->
            current.map { item ->
                if (item.type == ColdAnalysisType.GENERATOR_LOAD) {
                    val newSet = if (item.selectedLoadActions.contains(action)) {
                        item.selectedLoadActions - action
                    } else {
                        item.selectedLoadActions + action
                    }
                    item.copy(selectedLoadActions = newSet)
                } else item
            }
        }
    }

    fun startGeneratorAnalysis() {
        val genItem = _items.value.find { it.type == ColdAnalysisType.GENERATOR_LOAD } ?: return
        if (genItem.selectedLoadActions.isEmpty()) return

        viewModelScope.launch {
            runAnalysis(ColdAnalysisType.GENERATOR_LOAD)
            obdReader.setDynamicPids(ColdAnalysisType.GENERATOR_LOAD.targetPids)

            val vInitial = _liveData.value["0142"] ?: 13.8f
            delay(3000.milliseconds)
            val vLoaded = _liveData.value["0142"] ?: vInitial
            val drop = vInitial - vLoaded

            val samples = mutableListOf<PidSample>()
            ColdAnalysisType.GENERATOR_LOAD.targetPids.forEach { p ->
                val v = _liveData.value[p] ?: if (p == "0142") vLoaded else null
                if (v != null && v != 0f) {
                    samples.add(PidSample(0, p, if (p == "0142") vInitial else v))
                    samples.add(PidSample(3000, p, v))
                }
            }
            val samplesJson = AnalysisResultData.encodeSamples(samples)

            val result = when {
                vLoaded < 12.8f -> DiagnosticResult(
                    AnalysisStatus.COMPLETED_ERROR,
                    "Критичне просідання напруги під навантаженням (${vLoaded}V). Регулятор або генератор несправний.",
                    mapOf("samples" to samplesJson)
                )
                drop > 0.8f -> DiagnosticResult(
                    AnalysisStatus.COMPLETED_WARNING,
                    "Значне просідання напруги під навантаженням (початкова: ${vInitial}V, під навантаженням: ${vLoaded}V).",
                    mapOf("samples" to samplesJson)
                )
                else -> DiagnosticResult(
                    AnalysisStatus.COMPLETED_SUCCESS,
                    "Генератор чудово утримує напругу під навантаженням (${vLoaded}V).",
                    mapOf("samples" to samplesJson)
                )
            }

            completeAnalysis(ColdAnalysisType.GENERATOR_LOAD, result.status, result.message, result.rawData)
            _isAnyRunning.value = false
            _isAllComplete.value = true
            obdReader.setDynamicPids(emptyList())
        }
    }

    private fun runAnalysis(type: ColdAnalysisType) {
        updateItem(type) { it.copy(status = AnalysisStatus.RUNNING, isExpanded = true) }
    }

    private fun completeAnalysis(
        type: ColdAnalysisType,
        status: AnalysisStatus,
        message: String? = null,
        rawData: Map<String, String> = emptyMap()
    ) {
        val resultData = AnalysisResultData(status, message, rawData)
        updateItem(type) { it.copy(status = status, isExpanded = false, resultMessage = message) }
        onAnalysisComplete(type, resultData)
    }

    private fun updateItem(
        type: ColdAnalysisType,
        transform: (ColdAnalysisItem) -> ColdAnalysisItem
    ) {
        _items.update { current ->
            current.map { if (it.type == type) transform(it) else it }
        }
    }

    private data class DiagnosticResult(
        val status: AnalysisStatus,
        val message: String? = null,
        val rawData: Map<String, String> = emptyMap()
    )
}

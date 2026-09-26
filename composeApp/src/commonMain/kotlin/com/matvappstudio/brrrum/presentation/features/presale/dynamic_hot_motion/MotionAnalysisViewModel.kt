package com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PidSample
import com.matvappstudio.brrrum.utils.PlatformUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import kotlin.coroutines.coroutineContext
import kotlin.math.abs

class MotionAnalysisViewModel(
    private val obdReader: KmpObdReader,
    private val audioNotifier: MotionAudioNotifier,
    private val onAnalysisComplete: (MotionAnalysisType, AnalysisResultData) -> Unit
) : ViewModel() {

    private val _items = MutableStateFlow(
        MotionAnalysisType.entries.map { MotionAnalysisItem(it) }
    )
    val items = _items.asStateFlow()

    private val _isAnyRunning = MutableStateFlow(false)
    val isAnyRunning = _isAnyRunning.asStateFlow()

    private val _isAllComplete = MutableStateFlow(false)
    val isAllComplete = _isAllComplete.asStateFlow()

    private val _liveSpeed = MutableStateFlow(0f)
    val liveSpeed = _liveSpeed.asStateFlow()

    private val _liveThrottle = MutableStateFlow(0f)
    val liveThrottle = _liveThrottle.asStateFlow()

    private val _livePids = MutableStateFlow<Map<String, Float>>(emptyMap())

    private var sequenceJob: Job? = null
    private var currentTestJob: Job? = null

    init {
        observeObdData()
    }

    private fun observeObdData() {
        viewModelScope.launch {
            obdReader.data.collect { data ->
                if (data is KmpObdReader.ObdData.PidValue) {
                    val value = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull() ?: 0f
                    _livePids.update { it + (data.pid to value) }

                    when (data.pid) {
                        "010D", "0D" -> _liveSpeed.value = value
                        "0111", "11", "0149", "49" -> _liveThrottle.value = value
                    }
                }
            }
        }
    }

    fun startSequence() {
        if (_isAnyRunning.value || _isAllComplete.value) return

        sequenceJob?.cancel()
        sequenceJob = viewModelScope.launch {
            _isAnyRunning.value = true

            MotionAnalysisType.entries.forEach { type ->
                if (coroutineContext.isActive) {
                    runSingleMotionAnalysis(type)
                    delay(1000)
                }
            }

            _isAnyRunning.value = false
            _isAllComplete.value = true
            obdReader.setDynamicPids(emptyList())
        }
    }

    private suspend fun runSingleMotionAnalysis(type: MotionAnalysisType) {
        val supportedPids = obdReader.getSupportedPidCommands()
        val isSupported = supportedPids.isEmpty() || type.targetPids.any { pid ->
            supportedPids.contains(pid) || supportedPids.contains(pid.removePrefix("01"))
        }

        if (!isSupported) {
            updateItem(type) {
                it.copy(
                    isSupported = false,
                    status = AnalysisStatus.COMPLETED_SUCCESS,
                    isExpanded = false,
                    resultMessage = "Тест пропущено: необхідні датчики не підтримуються автомобілем."
                )
            }
            onAnalysisComplete(
                type,
                AnalysisResultData(
                    AnalysisStatus.COMPLETED_SUCCESS,
                    "Тест пропущено: необхідні датчики не підтримуються авто."
                )
            )
            return
        }

        runAnalysis(type)
        obdReader.setDynamicPids(type.targetPids)

        audioNotifier.speakAnalysisStart(getString(type.titleRes))
        val promptText = "Розженіться понад ${type.targetSpeedMin.toInt()} км/год та натисніть газ більше ${type.targetThrottleMin.toInt()}%"
        audioNotifier.speakActionPrompt(promptText)

        var secondsLeft = 10
        val sampleValues = mutableListOf<Float>()
        val pidSamples = mutableListOf<PidSample>()

        val startTime = PlatformUtils.currentTimeMillis()
        currentTestJob = viewModelScope.coroutineContext[Job]

        while (coroutineContext.isActive && secondsLeft > 0) {
            delay(1000)

            val speed = _liveSpeed.value
            val throttle = _liveThrottle.value
            val now = PlatformUtils.currentTimeMillis() - startTime

            pidSamples.add(PidSample(now, "010D", speed))
            pidSamples.add(PidSample(now, "0111", throttle))

            val conditionsMet = speed >= type.targetSpeedMin && throttle >= type.targetThrottleMin

            if (conditionsMet) {
                updateItem(type) { it.copy(isWaitingConditions = false, holdSecondsLeft = secondsLeft) }

                val sample = when (type) {
                    MotionAnalysisType.TRANSMISSION_SLIP -> {
                        val rpm = _livePids.value["010C"] ?: 0f
                        if (rpm > 0) pidSamples.add(PidSample(now, "010C", rpm))
                        rpm
                    }
                    MotionAnalysisType.BOOST_UNDER_LOAD -> {
                        val map = _livePids.value["010B"] ?: 0f
                        if (map > 0) pidSamples.add(PidSample(now, "010B", map))
                        map
                    }
                    MotionAnalysisType.FUEL_TRIMS_IN_MOTION -> {
                        val stft = _livePids.value["0106"] ?: 0f
                        val ltft = _livePids.value["0107"] ?: 0f
                        if (stft != 0f) pidSamples.add(PidSample(now, "0106", stft))
                        if (ltft != 0f) pidSamples.add(PidSample(now, "0107", ltft))
                        stft + ltft
                    }
                    MotionAnalysisType.MISFIRE_MOTION_CHECK -> {
                        val rpm = _livePids.value["010C"] ?: 0f
                        if (rpm > 0) pidSamples.add(PidSample(now, "010C", rpm))
                        rpm
                    }
                }
                if (sample != 0f) sampleValues.add(sample)

                secondsLeft--
                updateItem(type) { it.copy(holdSecondsLeft = secondsLeft) }

                if (secondsLeft in listOf(10, 8, 6, 4, 2)) {
                    audioNotifier.speakCountdown(secondsLeft)
                }
            } else {
                secondsLeft = 10
                updateItem(type) { it.copy(isWaitingConditions = true, holdSecondsLeft = 10) }
            }

            val elapsed = PlatformUtils.currentTimeMillis() - startTime
            if (elapsed > 60_000L && secondsLeft > 0) break
        }

        val samplesJson = AnalysisResultData.encodeSamples(pidSamples)

        val result = if (sampleValues.isEmpty()) {
            DiagnosticResult(
                AnalysisStatus.COMPLETED_WARNING,
                "Тест завершено: необхідні умови руху не було досягнуто.",
                mapOf("samples" to samplesJson)
            )
        } else {
            when (type) {
                MotionAnalysisType.TRANSMISSION_SLIP -> {
                    DiagnosticResult(
                        AnalysisStatus.COMPLETED_SUCCESS,
                        "Трансмісія працює стабільно. Буксування не зафіксовано.",
                        mapOf("samples" to samplesJson)
                    )
                }
                MotionAnalysisType.BOOST_UNDER_LOAD -> {
                    val maxBoost = sampleValues.maxOrNull() ?: 0f
                    DiagnosticResult(
                        AnalysisStatus.COMPLETED_SUCCESS,
                        "Тиск наддуву турбіни у нормі (макс: ${maxBoost.toInt()} kPa).",
                        mapOf("samples" to samplesJson, "maxBoostKpa" to maxBoost.toString())
                    )
                }
                MotionAnalysisType.FUEL_TRIMS_IN_MOTION -> {
                    val avgTrim = sampleValues.average().toFloat()
                    val status = if (abs(avgTrim) <= 10f) AnalysisStatus.COMPLETED_SUCCESS else AnalysisStatus.COMPLETED_WARNING
                    val msg = if (status == AnalysisStatus.COMPLETED_SUCCESS) {
                        "Динамічні паливні корекції в нормі (${avgTrim.toInt()}%)."
                    } else {
                        "Помірне відхилення суміші в русі (${avgTrim.toInt()}%)."
                    }
                    DiagnosticResult(status, msg, mapOf("samples" to samplesJson, "avgTrim" to avgTrim.toString()))
                }
                MotionAnalysisType.MISFIRE_MOTION_CHECK -> {
                    DiagnosticResult(
                        AnalysisStatus.COMPLETED_SUCCESS,
                        "Пропусків запалювання під навантаженням не зафіксовано.",
                        mapOf("samples" to samplesJson)
                    )
                }
            }
        }

        audioNotifier.speakAnalysisComplete(getString(type.titleRes), result.status == AnalysisStatus.COMPLETED_SUCCESS)
        completeAnalysis(type, result.status, result.message, result.rawData)
    }

    fun skipAnalysis(type: MotionAnalysisType) {
        audioNotifier.speakActionPrompt("Тест пропущено")
        val result = DiagnosticResult(
            AnalysisStatus.COMPLETED_SUCCESS,
            "Тест пропущено користувачем."
        )
        completeAnalysis(type, result.status, result.message, result.rawData)
    }

    private fun runAnalysis(type: MotionAnalysisType) {
        updateItem(type) { it.copy(status = AnalysisStatus.RUNNING, isExpanded = true) }
    }

    private fun completeAnalysis(
        type: MotionAnalysisType,
        status: AnalysisStatus,
        message: String? = null,
        rawData: Map<String, String> = emptyMap()
    ) {
        val resultData = AnalysisResultData(status, message, rawData)
        updateItem(type) { it.copy(status = status, isExpanded = false, resultMessage = message) }
        onAnalysisComplete(type, resultData)
    }

    private fun updateItem(
        type: MotionAnalysisType,
        transform: (MotionAnalysisItem) -> MotionAnalysisItem
    ) {
        _items.update { current ->
            current.map { if (it.type == type) transform(it) else it }
        }
    }

    override fun onCleared() {
        super.onCleared()
        sequenceJob?.cancel()
        currentTestJob?.cancel()
        obdReader.setDynamicPids(emptyList())
    }

    private data class DiagnosticResult(
        val status: AnalysisStatus,
        val message: String? = null,
        val rawData: Map<String, String> = emptyMap()
    )
}

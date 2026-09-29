package com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.evaluator.DiagnosticEvaluators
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_test_skipped_dpf
import brrrum.composeapp.generated.resources.presale_test_skipped_dpf_short
import kotlin.coroutines.coroutineContext
import kotlin.math.abs

class StationaryHotViewModel(
    private val obdReader: KmpObdReader,
    private val pidsRepository: PidsRepository,
    private val onAnalysisComplete: (StationaryHotAnalysisType, AnalysisResultData) -> Unit
) : ViewModel() {

    private val _items = MutableStateFlow(
        StationaryHotAnalysisType.entries.map { StationaryHotAnalysisItem(it) }
    )
    val items = _items.asStateFlow()

    private val _isAnyRunning = MutableStateFlow(false)
    val isAnyRunning = _isAnyRunning.asStateFlow()

    private val _isAllComplete = MutableStateFlow(false)
    val isAllComplete = _isAllComplete.asStateFlow()

    private val _liveRpm = MutableStateFlow(0f)
    val liveRpm = _liveRpm.asStateFlow()

    private val _rpmMax = MutableStateFlow(8000f)
    val rpmMax = _rpmMax.asStateFlow()

    private val _livePids = MutableStateFlow<Map<String, Float>>(emptyMap())

    private var activeAnalysisJob: Job? = null

    init {
        observePids()
        observeObdData()
    }

    private fun observePids() {
        viewModelScope.launch {
            pidsRepository.getPids().collect { pids ->
                val rpmPid = pids.find { it.pid == "0C" || it.pid == "010C" }
                if (rpmPid != null && rpmPid.maxValue > 0 && rpmPid.maxValue <= 12000) {
                    _rpmMax.value = rpmPid.maxValue.toFloat()
                }
            }
        }
    }

    private fun observeObdData() {
        viewModelScope.launch {
            obdReader.data.collect { data ->
                if (data is KmpObdReader.ObdData.PidValue) {
                    val value = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull() ?: 0f
                    _livePids.update { it + (data.pid to value) }

                    if (data.pid == "010C" || data.pid == "0C") {
                        _liveRpm.value = value
                    }
                }
            }
        }
    }

    fun startSequence() {
        if (_isAnyRunning.value || _isAllComplete.value) return

        activeAnalysisJob?.cancel()
        activeAnalysisJob = viewModelScope.launch {
            _isAnyRunning.value = true

            // 1. Idle Stability Analysis
            runIdleStabilityAnalysis()
            delay(800)

            // 2. Catalyst Efficiency Analysis
            runCatalystEfficiencyAnalysis()
            delay(800)

            // 3. Knock Sensor Analysis
            runKnockSensorAnalysis()
            delay(800)

            // 4. Step Load Analysis
            runStepLoadAnalysis()
            delay(800)

            // 5. DPF Differential Analysis
            runDpfDifferentialAnalysis()

            _isAnyRunning.value = false
            _isAllComplete.value = true
            obdReader.setDynamicPids(emptyList())
        }
    }

    private suspend fun runIdleStabilityAnalysis() {
        val type = StationaryHotAnalysisType.IDLE_STABILITY
        runAnalysis(type)
        obdReader.setDynamicPids(type.targetPids)

        val pidSamples = mutableListOf<PidSample>()
        val rpmSamples = mutableListOf<Float>()

        val startTime = PlatformUtils.currentTimeMillis()
        while (PlatformUtils.currentTimeMillis() - startTime < 4000L) {
            delay(300)
            val now = PlatformUtils.currentTimeMillis() - startTime

            type.targetPids.forEach { pid ->
                val v = _livePids.value[pid] ?: if (pid == "010C" || pid == "0C") _liveRpm.value else null
                if (v != null && v > 0f) {
                    pidSamples.add(PidSample(now, pid, v))
                    if (pid == "010C" || pid == "0C") rpmSamples.add(v)
                }
            }
        }

        val samplesJson = AnalysisResultData.encodeSamples(pidSamples)
        val rawData = mapOf("samples" to samplesJson)
        val eval = DiagnosticEvaluators.evaluateIdleStability(rpmSamples, rawData)
        val result = DiagnosticResult(eval.status, eval.message, eval.rawData)

        completeAnalysis(type, result.status, result.message, result.rawData)
    }

    private suspend fun runCatalystEfficiencyAnalysis() {
        val type = StationaryHotAnalysisType.CATALYST_EFFICIENCY
        runAnalysis(type)
        obdReader.setDynamicPids(type.targetPids)

        val pidSamples = mutableListOf<PidSample>()
        val o2Sensor2Values = mutableListOf<Float>()
        val startTime = PlatformUtils.currentTimeMillis()

        while (PlatformUtils.currentTimeMillis() - startTime < 4000L) {
            delay(400)
            val now = PlatformUtils.currentTimeMillis() - startTime

            type.targetPids.forEach { pid ->
                val v = _livePids.value[pid] ?: if (pid == "010C" || pid == "0C") _liveRpm.value else null
                if (v != null && v > 0f) {
                    pidSamples.add(PidSample(now, pid, v))
                    if (pid == "0115") o2Sensor2Values.add(v)
                }
            }
        }

        val samplesJson = AnalysisResultData.encodeSamples(pidSamples)
        val rawData = mapOf("samples" to samplesJson)
        val eval = DiagnosticEvaluators.evaluateCatalystEfficiency(o2Sensor2Values, rawData)
        val result = DiagnosticResult(eval.status, eval.message, eval.rawData)

        completeAnalysis(type, result.status, result.message, result.rawData)
    }

    private suspend fun runKnockSensorAnalysis() {
        val type = StationaryHotAnalysisType.KNOCK_SENSOR
        runAnalysis(type)
        obdReader.setDynamicPids(type.targetPids)

        val pidSamples = mutableListOf<PidSample>()
        val timingValues = mutableListOf<Float>()
        var revsDetected = false
        val startTime = PlatformUtils.currentTimeMillis()

        while (coroutineContext.isActive) {
            delay(200)
            val now = PlatformUtils.currentTimeMillis() - startTime
            val rpm = _liveRpm.value

            type.targetPids.forEach { pid ->
                val v = _livePids.value[pid] ?: if (pid == "010C" || pid == "0C") rpm else null
                if (v != null && v > 0f) {
                    pidSamples.add(PidSample(now, pid, v))
                }
            }

            val timing = _livePids.value["010E"] ?: 0f

            if (rpm >= 2200f) {
                revsDetected = true
                if (timing != 0f) timingValues.add(timing)
                if (timingValues.size >= 12) break
            }

            val elapsed = PlatformUtils.currentTimeMillis() - startTime
            if (elapsed > 15_000L) {
                if (!revsDetected) {
                    ToastManager.show(
                        "Підніміть оберти двигуна вище 2500 RPM!",
                        ToastType.WARNING
                    )
                } else {
                    break
                }
            }
            if (elapsed > 25_000L) break
        }

        val samplesJson = AnalysisResultData.encodeSamples(pidSamples)
        val rawData = mapOf("samples" to samplesJson)
        val eval = DiagnosticEvaluators.evaluateKnockControl(revsDetected, timingValues, rawData)
        val result = DiagnosticResult(eval.status, eval.message, eval.rawData)

        completeAnalysis(type, result.status, result.message, result.rawData)
    }

    private suspend fun runStepLoadAnalysis() {
        val type = StationaryHotAnalysisType.STEP_LOAD
        runAnalysis(type)
        obdReader.setDynamicPids(type.targetPids)

        var secondsLeft = 10
        val pidSamples = mutableListOf<PidSample>()
        val stftSamples = mutableListOf<Float>()
        val ltftSamples = mutableListOf<Float>()

        val startTime = PlatformUtils.currentTimeMillis()

        while (coroutineContext.isActive && secondsLeft > 0) {
            delay(1000)
            val now = PlatformUtils.currentTimeMillis() - startTime
            val rpm = _liveRpm.value

            type.targetPids.forEach { pid ->
                val v = _livePids.value[pid] ?: if (pid == "010C" || pid == "0C") rpm else null
                if (v != null) {
                    pidSamples.add(PidSample(now, pid, v))
                }
            }

            if (rpm >= 1800f) {
                updateItem(type) { it.copy(isRpmTargetReached = true, holdSecondsLeft = secondsLeft) }
                val stft = _livePids.value["0106"] ?: 0f
                val ltft = _livePids.value["0107"] ?: 0f
                if (stft != 0f) stftSamples.add(stft)
                if (ltft != 0f) ltftSamples.add(ltft)

                secondsLeft--
                updateItem(type) { it.copy(holdSecondsLeft = secondsLeft) }
            } else {
                secondsLeft = 10
                updateItem(type) { it.copy(isRpmTargetReached = false, holdSecondsLeft = 10) }
            }

            val elapsed = PlatformUtils.currentTimeMillis() - startTime
            if (elapsed > 25_000L && secondsLeft > 0) break
        }

        val samplesJson = AnalysisResultData.encodeSamples(pidSamples)
        val rawData = mapOf("samples" to samplesJson)
        val eval = DiagnosticEvaluators.evaluateStepLoad(secondsLeft, stftSamples, ltftSamples, rawData)
        val result = DiagnosticResult(eval.status, eval.message, eval.rawData)

        completeAnalysis(type, result.status, result.message, result.rawData)
    }

    private suspend fun runDpfDifferentialAnalysis() {
        val type = StationaryHotAnalysisType.DPF_DIFFERENTIAL

        val supportedPids = obdReader.getSupportedPidCommands()
        val isDpfSupported = supportedPids.isNotEmpty() && supportedPids.any { pid ->
            pid.endsWith("7A", ignoreCase = true) || pid.endsWith("7C", ignoreCase = true)
        }

        if (!isDpfSupported) {
            val msgDpf1 = getString(Res.string.presale_test_skipped_dpf)
            val msgDpf2 = getString(Res.string.presale_test_skipped_dpf_short)
            updateItem(type) {
                it.copy(
                    isSupported = false,
                    status = AnalysisStatus.COMPLETED_SUCCESS,
                    isExpanded = false,
                    resultMessage = msgDpf1
                )
            }
            onAnalysisComplete(
                type,
                AnalysisResultData(
                    AnalysisStatus.COMPLETED_SUCCESS,
                    msgDpf2
                )
            )
            return
        }

        runAnalysis(type)
        obdReader.setDynamicPids(type.targetPids)

        var secondsLeft = 10
        val pidSamples = mutableListOf<PidSample>()
        val dpfPressures = mutableListOf<Float>()
        val startTime = PlatformUtils.currentTimeMillis()

        while (coroutineContext.isActive && secondsLeft > 0) {
            delay(1000)
            val now = PlatformUtils.currentTimeMillis() - startTime
            val rpm = _liveRpm.value

            type.targetPids.forEach { pid ->
                val v = _livePids.value[pid] ?: if (pid == "010C" || pid == "0C") rpm else null
                if (v != null) {
                    pidSamples.add(PidSample(now, pid, v))
                }
            }

            if (rpm >= 1800f) {
                updateItem(type) { it.copy(isRpmTargetReached = true, holdSecondsLeft = secondsLeft) }
                val dpfP = _livePids.value["017A"] ?: 0f
                if (dpfP > 0) {
                    dpfPressures.add(dpfP)
                }

                secondsLeft--
                updateItem(type) { it.copy(holdSecondsLeft = secondsLeft) }
            } else {
                secondsLeft = 10
                updateItem(type) { it.copy(isRpmTargetReached = false, holdSecondsLeft = 10) }
            }

            val elapsed = PlatformUtils.currentTimeMillis() - startTime
            if (elapsed > 25_000L && secondsLeft > 0) break
        }

        val samplesJson = AnalysisResultData.encodeSamples(pidSamples)
        val rawData = mapOf("samples" to samplesJson)
        val eval = DiagnosticEvaluators.evaluateDpf(dpfPressures, rawData)
        val result = DiagnosticResult(eval.status, eval.message, eval.rawData)

        completeAnalysis(type, result.status, result.message, result.rawData)
    }

    fun retryAnalysis(type: StationaryHotAnalysisType) {
        if (_isAnyRunning.value) return
        activeAnalysisJob?.cancel()
        activeAnalysisJob = viewModelScope.launch {
            _isAnyRunning.value = true
            updateItem(type) { it.copy(status = AnalysisStatus.IDLE, isExpanded = true, resultMessage = null, holdSecondsLeft = 10, isRpmTargetReached = false) }

            when (type) {
                StationaryHotAnalysisType.IDLE_STABILITY -> runIdleStabilityAnalysis()
                StationaryHotAnalysisType.CATALYST_EFFICIENCY -> runCatalystEfficiencyAnalysis()
                StationaryHotAnalysisType.KNOCK_SENSOR -> runKnockSensorAnalysis()
                StationaryHotAnalysisType.STEP_LOAD -> runStepLoadAnalysis()
                StationaryHotAnalysisType.DPF_DIFFERENTIAL -> runDpfDifferentialAnalysis()
            }

            _isAnyRunning.value = false
            _isAllComplete.value = _items.value.all { it.status == AnalysisStatus.COMPLETED_SUCCESS || it.status == AnalysisStatus.COMPLETED_WARNING || it.status == AnalysisStatus.COMPLETED_ERROR }
        }
    }

    private fun runAnalysis(type: StationaryHotAnalysisType) {
        updateItem(type) { it.copy(status = AnalysisStatus.RUNNING, isExpanded = true) }
    }

    private fun completeAnalysis(
        type: StationaryHotAnalysisType,
        status: AnalysisStatus,
        message: String? = null,
        rawData: Map<String, String> = emptyMap()
    ) {
        val resultData = AnalysisResultData(status, message, rawData)
        updateItem(type) { it.copy(status = status, isExpanded = false, resultMessage = message) }
        onAnalysisComplete(type, resultData)
    }

    private fun updateItem(
        type: StationaryHotAnalysisType,
        transform: (StationaryHotAnalysisItem) -> StationaryHotAnalysisItem
    ) {
        _items.update { current ->
            current.map { if (it.type == type) transform(it) else it }
        }
    }

    override fun onCleared() {
        super.onCleared()
        activeAnalysisJob?.cancel()
        obdReader.setDynamicPids(emptyList())
    }

    private data class DiagnosticResult(
        val status: AnalysisStatus,
        val message: String? = null,
        val rawData: Map<String, String> = emptyMap()
    )
}

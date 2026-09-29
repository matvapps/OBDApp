package com.matvappstudio.brrrum.presentation.features.presale.multianalysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.evaluator.DiagnosticEvaluators
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PidSample
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

class MultiAnalysisViewModel(
    private val obdReader: KmpObdReader,
    private val onAnalysisComplete: (AnalysisType, AnalysisResultData) -> Unit
) : ViewModel() {

    private val _items = MutableStateFlow(
        AnalysisType.entries.map { AnalysisItem(it) }
    )
    val items = _items.asStateFlow()

    private val _isAllComplete = MutableStateFlow(false)
    val isAllComplete = _isAllComplete.asStateFlow()

    private val _isAnyRunning = MutableStateFlow(false)
    val isAnyRunning = _isAnyRunning.asStateFlow()

    private val _showBatteryActionDialog = MutableStateFlow(false)
    val showBatteryActionDialog = _showBatteryActionDialog.asStateFlow()

    fun startSequence() {
        if (_isAnyRunning.value || _isAllComplete.value) return

        viewModelScope.launch {
            _isAnyRunning.value = true

            // 1. Anti Scam
            runAnalysis(AnalysisType.ANTI_SCAM)
            val antiScamResult = performAntiScamCheck()
            completeAnalysis(AnalysisType.ANTI_SCAM, antiScamResult)
            delay(800)

            // 2. Battery Static
            confirmBatteryAction()
        }
    }

    fun confirmBatteryAction() {
        _showBatteryActionDialog.value = false
        viewModelScope.launch {
            runAnalysis(AnalysisType.BATTERY_STATIC)
            val batteryResult = performBatteryCheck()
            completeAnalysis(AnalysisType.BATTERY_STATIC, batteryResult)
            delay(800)

            // 3. Atmospheric Correlation
            runAnalysis(AnalysisType.ATMOSPHERIC_CORRELATION)
            val atmosphericResult = performAtmosphericCheck()
            completeAnalysis(AnalysisType.ATMOSPHERIC_CORRELATION, atmosphericResult)
            delay(800)

            // 4. CAN Topology
            runAnalysis(AnalysisType.CAN_TOPOLOGY)
            val canResult = performCanCheck()
            completeAnalysis(AnalysisType.CAN_TOPOLOGY, canResult)

            _isAnyRunning.value = false
            _isAllComplete.value = true
            obdReader.setExtraPids(emptyList())
        }
    }

    private suspend fun performAntiScamCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0131"))

        val distance = withTimeoutOrNull(3000.milliseconds) {
            obdReader.data
                .filter { it is KmpObdReader.ObdData.PidValue && it.pid == "0131" }
                .map { (it as KmpObdReader.ObdData.PidValue).value.replace(Regex("[^0-9.]"), "").toFloatOrNull() }
                .filter { it != null }
                .first()
        }
        obdReader.setExtraPids(emptyList())

        val rawData = if (distance != null) {
            val samples = listOf(PidSample(0, "0131", distance))
            mapOf("samples" to AnalysisResultData.encodeSamples(samples), "distanceKm" to distance.toString())
        } else emptyMap()

        return DiagnosticEvaluators.evaluateAntiScam(distance, rawData)
    }

    private suspend fun performBatteryCheck(): AnalysisResultData {
        val voltage = withTimeoutOrNull(3000.milliseconds) {
            obdReader.data
                .filter { it is KmpObdReader.ObdData.Voltage }
                .map { (it as KmpObdReader.ObdData.Voltage).voltage }
                .first()
        }

        val rawData = if (voltage != null) {
            val samples = listOf(PidSample(0, "0142", voltage))
            mapOf("samples" to AnalysisResultData.encodeSamples(samples), "voltageV" to voltage.toString())
        } else emptyMap()

        return DiagnosticEvaluators.evaluateBattery(voltage, rawData)
    }

    private suspend fun performAtmosphericCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("010B", "0133"))

        var mapVal: Float? = null
        var baroVal: Float? = null

        withTimeoutOrNull(5000.milliseconds) {
            obdReader.data.filter { data ->
                if (data is KmpObdReader.ObdData.PidValue) {
                    if (data.pid == "010B") mapVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull()
                    if (data.pid == "0133") baroVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull()
                }
                mapVal != null && baroVal != null
            }.first()
        }
        obdReader.setExtraPids(emptyList())

        val rawData = if (mapVal != null && baroVal != null) {
            val samples = listOf(
                PidSample(0, "010B", mapVal!!),
                PidSample(0, "0133", baroVal!!)
            )
            mapOf("samples" to AnalysisResultData.encodeSamples(samples), "diffPressure" to abs(mapVal!! - baroVal!!).toString())
        } else emptyMap()

        return DiagnosticEvaluators.evaluateAtmospheric(mapVal, baroVal, rawData)
    }

    private suspend fun performCanCheck(): AnalysisResultData {
        delay(1000.milliseconds)
        val supportedCount = obdReader.getSupportedPidCommands().size
        return DiagnosticEvaluators.evaluateCan(supportedCount)
    }

    private fun runAnalysis(type: AnalysisType) {
        updateItem(type) { it.copy(status = AnalysisStatus.RUNNING) }
    }

    private fun completeAnalysis(
        type: AnalysisType,
        resultData: AnalysisResultData
    ) {
        updateItem(type) { it.copy(status = resultData.status, resultMessage = null) }
        onAnalysisComplete(type, resultData)
    }

    private fun updateItem(
        type: AnalysisType,
        transform: (AnalysisItem) -> AnalysisItem
    ) {
        _items.update { current ->
            current.map { if (it.type == type) transform(it) else it }
        }
    }
}

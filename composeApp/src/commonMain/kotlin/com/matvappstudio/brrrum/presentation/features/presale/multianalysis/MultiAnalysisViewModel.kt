package com.matvappstudio.brrrum.presentation.features.presale.multianalysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.KmpObdReader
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
            completeAnalysis(AnalysisType.ANTI_SCAM, antiScamResult.status, antiScamResult.message, antiScamResult.rawData)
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
            completeAnalysis(AnalysisType.BATTERY_STATIC, batteryResult.status, batteryResult.message, batteryResult.rawData)
            delay(800)

            // 3. Atmospheric Correlation
            runAnalysis(AnalysisType.ATMOSPHERIC_CORRELATION)
            val atmosphericResult = performAtmosphericCheck()
            completeAnalysis(AnalysisType.ATMOSPHERIC_CORRELATION, atmosphericResult.status, atmosphericResult.message, atmosphericResult.rawData)
            delay(800)

            // 4. CAN Topology
            runAnalysis(AnalysisType.CAN_TOPOLOGY)
            val canResult = performCanCheck()
            completeAnalysis(AnalysisType.CAN_TOPOLOGY, canResult.status, canResult.message, canResult.rawData)

            _isAnyRunning.value = false
            _isAllComplete.value = true
            obdReader.setExtraPids(emptyList())
        }
    }

    private suspend fun performAntiScamCheck(): DiagnosticResult {
        obdReader.setExtraPids(listOf("0131"))

        val distance = withTimeoutOrNull(3000) {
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

        return when {
            distance == null -> DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Перевірку скидання помилок пропущено (PID 0131 не підтримується).", rawData)
            distance == 0f -> DiagnosticResult(AnalysisStatus.COMPLETED_ERROR, "Помилки DTC було скинуто прямо зараз! Історія прихована продавцем.", rawData)
            distance < 100f -> DiagnosticResult(AnalysisStatus.COMPLETED_WARNING, "Помилки DTC скидалися нещодавно (${distance.toInt()} км тому).", rawData)
            else -> DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Скидання DTC за останній час не зафіксовано (${distance.toInt()} км тому).", rawData)
        }
    }

    private suspend fun performBatteryCheck(): DiagnosticResult {
        val voltage = withTimeoutOrNull(3000) {
            obdReader.data
                .filter { it is KmpObdReader.ObdData.Voltage }
                .map { (it as KmpObdReader.ObdData.Voltage).voltage }
                .first()
        }

        val rawData = if (voltage != null) {
            val samples = listOf(PidSample(0, "0142", voltage))
            mapOf("samples" to AnalysisResultData.encodeSamples(samples), "voltageV" to voltage.toString())
        } else emptyMap()

        return when {
            voltage == null -> DiagnosticResult(AnalysisStatus.COMPLETED_WARNING, "Таймаут зчитування напруги АКБ.", rawData)
            voltage > 12.45f -> DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "АКБ у відмінному стані (${voltage}V).", rawData)
            voltage > 12.0f -> DiagnosticResult(AnalysisStatus.COMPLETED_WARNING, "Низький заряд АКБ (${voltage}V). Потрібна підзарядка.", rawData)
            else -> DiagnosticResult(AnalysisStatus.COMPLETED_ERROR, "Критичний розряд АКБ (${voltage}V)! Можливий відмов запуску.", rawData)
        }
    }

    private suspend fun performAtmosphericCheck(): DiagnosticResult {
        obdReader.setExtraPids(listOf("010B", "0133"))

        var mapVal: Float? = null
        var baroVal: Float? = null

        withTimeoutOrNull(5000) {
            obdReader.data.filter { data ->
                if (data is KmpObdReader.ObdData.PidValue) {
                    if (data.pid == "010B") mapVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull()
                    if (data.pid == "0133") baroVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull()
                }
                mapVal != null && baroVal != null
            }.first()
        }
        obdReader.setExtraPids(emptyList())

        if (mapVal == null || baroVal == null) {
            return DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Перевірку тиску пропущено (необхідні PIDs відсутні).")
        }

        val diff = abs(mapVal!! - baroVal!!)
        val samples = listOf(
            PidSample(0, "010B", mapVal!!),
            PidSample(0, "0133", baroVal!!)
        )
        val rawData = mapOf("samples" to AnalysisResultData.encodeSamples(samples), "diffPressure" to diff.toString())

        return when {
            diff < 5 -> DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Датчики тиску MAP та BARO вирівняні (різниця: ${diff.toInt()} kPa).", rawData)
            diff < 10 -> DiagnosticResult(AnalysisStatus.COMPLETED_WARNING, "Невелике розходження датчиків тиску (різниця: ${diff.toInt()} kPa).", rawData)
            else -> DiagnosticResult(AnalysisStatus.COMPLETED_ERROR, "Помилка кореляції датчиків тиску! (різниця: ${diff.toInt()} kPa).", rawData)
        }
    }

    private suspend fun performCanCheck(): DiagnosticResult {
        delay(1000)
        val supportedCount = obdReader.getSupportedPidCommands().size
        return when {
            supportedCount > 15 -> DiagnosticResult(AnalysisStatus.COMPLETED_SUCCESS, "Шина CAN працює стабільно. $supportedCount PIDs/модулів відповідають.")
            else -> DiagnosticResult(AnalysisStatus.COMPLETED_WARNING, "Шина CAN відповідає, але підтримується обмежена кількість PIDs ($supportedCount).")
        }
    }

    private fun runAnalysis(type: AnalysisType) {
        updateItem(type) { it.copy(status = AnalysisStatus.RUNNING) }
    }

    private fun completeAnalysis(
        type: AnalysisType,
        status: AnalysisStatus,
        message: String? = null,
        rawData: Map<String, String> = emptyMap()
    ) {
        val resultData = AnalysisResultData(status, message, rawData)
        updateItem(type) { it.copy(status = status, resultMessage = message) }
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

    private data class DiagnosticResult(
        val status: AnalysisStatus,
        val message: String? = null,
        val rawData: Map<String, String> = emptyMap()
    )
}

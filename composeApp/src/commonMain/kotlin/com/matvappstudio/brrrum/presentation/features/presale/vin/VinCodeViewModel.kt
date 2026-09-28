package com.matvappstudio.brrrum.presentation.features.presale.vin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.remote.api.KmpGeminiRepo
import com.matvappstudio.brrrum.domain.repository.NhtsaRepository
import com.matvappstudio.brrrum.domain.repository.VinDecodeResult
import com.matvappstudio.brrrum.presentation.features.presale.models.VinAnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.models.VinCoreResult
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.VinReportData
import com.matvappstudio.brrrum.utils.ToastManager
import com.matvappstudio.brrrum.utils.ToastType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class VinCodeViewModel(
    private val nhtsaRepository: NhtsaRepository,
    private val geminiRepo: KmpGeminiRepo,
    private val onVinConfirmed: (VinReportData, AnalysisResultData) -> Unit
) : ViewModel() {

    private val _uiState = MutableStateFlow(VinCoreResult(""))
    val uiState = _uiState.asStateFlow()

    private val _isManualInputMode = MutableStateFlow(false)
    val isManualInputMode = _isManualInputMode.asStateFlow()

    private var decodeJob: Job? = null

    fun toggleInputMode(isManual: Boolean) {
        Napier.d("VinCoreViewModel: Toggle manual mode = $isManual")
        _isManualInputMode.value = isManual
    }

    fun onVinCodeDetected(vinCode: String) {
        val sanitized = winCodeClean(vinCode)
        val currentStatus = _uiState.value.status
        if (currentStatus == VinAnalysisStatus.DECODING || currentStatus == VinAnalysisStatus.SUCCESS) return 

        if (sanitized.length == 17 && sanitized != _uiState.value.vin) {
            Napier.i("VinCoreViewModel: Camera detected new VIN: $sanitized")
            decodeVinData(sanitized)
        }
    }

    fun onManualVinSubmit(vinCode: String) {
        val sanitized = winCodeClean(vinCode)
        if (sanitized.length == 17) {
            decodeVinData(sanitized)
        } else {
            triggerErrorState("VIN-код повинен складатися з 17 символів")
        }
    }

    fun retryAnalysis() {
        decodeJob?.cancel()
        _uiState.value = VinCoreResult("")
        _isManualInputMode.value = false
    }

    fun confirmVin(isError: Boolean = false) {
        val res = _uiState.value
        if (res.status == VinAnalysisStatus.SUCCESS) {
            val analysis = if (isError) {
                AnalysisResultData(AnalysisStatus.COMPLETED_ERROR, "User reported VIN data discrepancy / mismatch")
            } else {
                AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "User verified VIN data successfully")
            }
            onVinConfirmed(
                VinReportData(
                    vin = res.vin,
                    brand = res.brand,
                    model = res.model,
                    year = res.year,
                    fuelType = res.fuelType,
                    engineCapacity = res.engineCapacity,
                    power = res.power,
                    specs = res.allProperties
                ),
                analysis
            )
        }
    }

    private fun winCodeClean(vin: String): String = vin.uppercase().replace(Regex("[^A-HJ-NPR-Z0-9]"), "")

    private fun triggerErrorState(message: String) {
        decodeJob?.cancel()
        viewModelScope.launch {
            ToastManager.show(message, ToastType.WARNING)
            _uiState.update { it.copy(status = VinAnalysisStatus.FLASH_ERROR, errorMessage = message) }
            delay(1000)
            if (_uiState.value.status == VinAnalysisStatus.FLASH_ERROR) {
                _uiState.update { it.copy(status = VinAnalysisStatus.FAILED) }
            }
        }
    }

    private fun decodeVinData(vin: String) {
        decodeJob?.cancel()
        _uiState.update { it.copy(vin = vin, status = VinAnalysisStatus.DECODING, errorMessage = null) }
        
        decodeJob = viewModelScope.launch {
            try {
                // Parallel fetching from 3 different sources for maximum enrichment
                val nhtsaDef = async { try { nhtsaRepository.decodeVin(vin) } catch (e: Exception) { null } }
                val dbVinDef = async { try { nhtsaRepository.decodeVinDbVin(vin) } catch (e: Exception) { null } }
                val geminiDef = async { decodeVinViaAiInternal(vin) }

                val nhtsaResult = nhtsaDef.await()
                val dbVinResult = dbVinDef.await()
                val geminiResult = geminiDef.await()

                val finalResult = mergeResults(vin, listOfNotNull(nhtsaResult, dbVinResult, geminiResult))

                if (finalResult != null && !finalResult.brand.isNullOrBlank()) {
                    _uiState.update { finalResult.copy(status = VinAnalysisStatus.SUCCESS) }
                } else {
                    triggerErrorState("Не вдалося отримати дані авто")
                }
            } catch (e: Exception) {
                Napier.e("VinCoreViewModel: Global decode error", e)
                triggerErrorState("Помилка при спробі отримати дані")
            }
        }
    }

    private fun mergeResults(vin: String, results: List<Any>): VinCoreResult? {
        if (results.isEmpty()) return null
        
        val properties = mutableMapOf<String, String>()
        var brand: String? = null
        var model: String? = null
        var year: String? = null
        var fuel: String? = null
        var capacity: String? = null
        var power: String? = null

        results.forEach { res ->
            when (res) {
                is VinDecodeResult -> {
                    if (brand == null) brand = res.make
                    if (model == null) model = res.model
                    if (year == null) year = res.year
                    if (fuel == null) fuel = res.fuelType
                    if (capacity == null) capacity = res.engineCapacity
                    if (power == null) power = res.power
                    properties.putAll(res.allProperties)
                }
                is VinCoreResult -> {
                    if (brand == null) brand = res.brand
                    if (model == null) model = res.model
                    if (year == null) year = res.year
                    if (fuel == null) fuel = res.fuelType
                    if (capacity == null) capacity = res.engineCapacity
                    if (power == null) power = res.power
                    properties.putAll(res.allProperties)
                }
            }
        }

        return VinCoreResult(
            vin = vin,
            brand = brand,
            model = model,
            year = year,
            fuelType = fuel,
            engineCapacity = capacity,
            power = power,
            allProperties = properties
        )
    }

    private suspend fun decodeVinViaAiInternal(vin: String): VinCoreResult? {
        try {
            val prompt = """
                Decode vehicle VIN: $vin. 
                STRICTLY return raw single-line JSON. No markdown formatting.
                Fields:
                - "brand", "model", "year", "fuelType", "engineCapacity", "power"
                - "additional": flat JSON object with any other found info (transmission, airbags, body style, origin, etc.)
                Example structure: {"brand":"Audi","model":"A4","year":"2018","fuelType":"Diesel","engineCapacity":"2.0","power":"190 HP","additional":{"Transmission":"Automatic","Drive":"AWD"}}
            """.trimIndent()

            when (val result = geminiRepo.analyze(prompt)) {
                is KmpGeminiRepo.AnalysisResult.Success -> {
                    val json = Json.parseToJsonElement(extractJsonFromResponse(result.text)).jsonObject
                    val additional = json["additional"]?.jsonObject?.mapValues { it.value.jsonPrimitive.content } ?: emptyMap()
                    
                    return VinCoreResult(
                        vin = vin,
                        brand = json["brand"]?.jsonPrimitive?.contentOrNull,
                        model = json["model"]?.jsonPrimitive?.contentOrNull,
                        year = json["year"]?.jsonPrimitive?.contentOrNull,
                        fuelType = json["fuelType"]?.jsonPrimitive?.contentOrNull,
                        engineCapacity = json["engineCapacity"]?.jsonPrimitive?.contentOrNull,
                        power = json["power"]?.jsonPrimitive?.contentOrNull,
                        allProperties = additional
                    )
                }
                else -> return null
            }
        } catch (e: Exception) {
            return null
        }
    }

    private fun extractJsonFromResponse(response: String): String {
        val trimmed = response.trim()
        val start = trimmed.indexOf("{")
        val end = trimmed.lastIndexOf("}")
        return if (start in 0 until end) trimmed.substring(start, end + 1) else "{}"
    }
}

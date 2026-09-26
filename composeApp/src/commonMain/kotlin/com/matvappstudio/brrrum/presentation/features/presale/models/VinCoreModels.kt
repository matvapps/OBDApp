package com.matvappstudio.brrrum.presentation.features.presale.models

import kotlinx.serialization.Serializable

@Serializable
enum class VinAnalysisStatus {
    NOT_STARTED,
    SCANNING,
    DECODING,
    SUCCESS,
    FAILED,
    FLASH_ERROR // Status to temporarily blink custom red frames
}

@Serializable
data class VinCoreResult(
    val vin: String,
    val brand: String? = null,
    val model: String? = null,
    val year: String? = null,
    val fuelType: String? = null,
    val engineCapacity: String? = null,
    val power: String? = null,
    val allProperties: Map<String, String> = emptyMap(),
    val rawInfo: String? = null,
    val status: VinAnalysisStatus = VinAnalysisStatus.NOT_STARTED,
    val errorMessage: String? = null
)

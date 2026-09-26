package com.matvappstudio.brrrum.domain.repository

import kotlinx.serialization.Serializable

@Serializable
data class VinDecodeResult(
    val make: String?,
    val model: String?,
    val year: String?,
    val fuelType: String?,
    val engineCapacity: String? = null,
    val power: String? = null,
    val allProperties: Map<String, String> = emptyMap()
)

interface NhtsaRepository {
    suspend fun getMakes(): List<String>
    suspend fun getModels(make: String): List<String>
    suspend fun decodeVin(vin: String): VinDecodeResult?
    suspend fun decodeVinDbVin(vin: String): VinDecodeResult?
}

package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.domain.repository.NhtsaRepository
import com.matvappstudio.brrrum.domain.repository.VinDecodeResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

class KmpNhtsaRepository : NhtsaRepository {

    private var cachedMakes: List<String>? = null
    private val cachedModels = mutableMapOf<String, List<String>>()

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { 
                ignoreUnknownKeys = true 
                coerceInputValues = true
            })
        }
    }

    override suspend fun getMakes(): List<String> {
        cachedMakes?.let { return it }
        return try {
            withTimeoutOrNull(3000L) {
                val response: NhtsaMakesResponse = client.get("https://vpic.nhtsa.dot.gov/api/vehicles/GetAllMakes?format=json").body()
                val list = response.Results.mapNotNull { it.Make_Name }.filter { it.isNotBlank() }
                if (list.isNotEmpty()) {
                    cachedMakes = list
                }
                list
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getModels(make: String): List<String> {
        val trimmed = make.trim()
        if (trimmed.isBlank()) return emptyList()
        cachedModels[trimmed.lowercase()]?.let { return it }
        return try {
            withTimeoutOrNull(3000L) {
                val response: NhtsaModelsResponse = client.get("https://vpic.nhtsa.dot.gov/api/vehicles/GetModelsForMake/$trimmed?format=json").body()
                val list = response.Results.mapNotNull { it.Model_Name }.filter { it.isNotBlank() }
                if (list.isNotEmpty()) {
                    cachedModels[trimmed.lowercase()] = list
                }
                list
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun decodeVin(vin: String): VinDecodeResult? {
        val url = "https://vpic.nhtsa.dot.gov/api/vehicles/decodevin/$vin?format=json"
        val response: NhtsaDecodeResponse = client.get(url).body()
        
        var make: String? = null
        var model: String? = null
        var year: String? = null
        var fuelType: String? = null
        var displacement: String? = null
        var power: String? = null
        val properties = mutableMapOf<String, String>()

        response.Results.forEach { element ->
            val variable = element.Variable ?: return@forEach
            val value = element.Value ?: return@forEach
            if (value.isBlank() || value.lowercase() == "not applicable") return@forEach
            
            properties[variable] = value

            when (variable) {
                "Make" -> make = value
                "Model" -> model = value
                "Model Year" -> year = value
                "Fuel Type - Primary" -> fuelType = value
                "Displacement (L)" -> displacement = value
                "Engine Brake (HP)" -> if (power == null) power = "$value HP"
                "Engine Power (kW)" -> power = "$value kW"
            }
        }

        if (make.isNullOrBlank() && model.isNullOrBlank()) return null

        return VinDecodeResult(
            make = make,
            model = model,
            year = year,
            fuelType = fuelType,
            engineCapacity = displacement,
            power = power,
            allProperties = properties
        )
    }

    override suspend fun decodeVinDbVin(vin: String): VinDecodeResult? {
        return try {
            val url = "https://db.vin/api/v1/vin/$vin"
            val response: JsonObject = client.get(url).body()
            
            // Extract core fields from db.vin response format
            val make = response["make"]?.jsonPrimitive?.content
            val model = response["model"]?.jsonPrimitive?.content
            val year = response["year"]?.jsonPrimitive?.content
            val fuel = response["fuel"]?.jsonPrimitive?.content
            val displacement = response["engine_displacement"]?.jsonPrimitive?.content
            val power = response["engine_power"]?.jsonPrimitive?.content
            
            val props = mutableMapOf<String, String>()
            response.forEach { (key, value) ->
                val v = value.jsonPrimitive.content
                if (v.isNotBlank()) props[key] = v
            }

            if (make.isNullOrBlank()) return null

            VinDecodeResult(
                make = make,
                model = model,
                year = year,
                fuelType = fuel,
                engineCapacity = displacement,
                power = power,
                allProperties = props
            )
        } catch (e: Exception) {
            null
        }
    }

    @Serializable
    private data class NhtsaMakesResponse(val Results: List<NhtsaMakeResult>)
    @Serializable
    private data class NhtsaMakeResult(val Make_Name: String?)

    @Serializable
    private data class NhtsaModelsResponse(val Results: List<NhtsaModelResult>)
    @Serializable
    private data class NhtsaModelResult(val Model_Name: String?)

    @Serializable
    private data class NhtsaDecodeResponse(val Results: List<NhtsaDecodeResultItem>)
    @Serializable
    private data class NhtsaDecodeResultItem(
        val Variable: String?,
        val Value: String?
    )
}

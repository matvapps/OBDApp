package com.matvappstudio.brrrum.data.repository

import com.matvappstudio.brrrum.domain.repository.NhtsaRepository
import com.matvappstudio.brrrum.domain.repository.VinDecodeResult
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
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
                val list = response.results.mapNotNull { it.makeName }.filter { it.isNotBlank() }
                if (list.isNotEmpty()) {
                    cachedMakes = list
                }
                list
            } ?: emptyList()
        } catch (_: Exception) {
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
                val list = response.results.mapNotNull { it.modelName }.filter { it.isNotBlank() }
                if (list.isNotEmpty()) {
                    cachedModels[trimmed.lowercase()] = list
                }
                list
            } ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    override suspend fun decodeVin(vin: String): VinDecodeResult? {
        val cleanVin = vin.trim()
        if (cleanVin.isBlank()) return null
        return try {
            val url = "https://vpic.nhtsa.dot.gov/api/vehicles/decodevinvaluesextended/$cleanVin?format=json"
            val root: JsonObject = client.get(url).body()
            val resultsArray = root["Results"]?.jsonArray ?: root["results"]?.jsonArray ?: return null
            val firstObj = resultsArray.firstOrNull()?.jsonObject ?: return null

            var make: String? = null
            var model: String? = null
            var year: String? = null
            var fuelType: String? = null
            var displacement: String? = null
            var power: String? = null
            val properties = mutableMapOf<String, String>()

            // Check if response is flat object format (e.g. decodevinvaluesextended)
            if (firstObj.containsKey("Make") || firstObj.containsKey("Model") || firstObj.containsKey("ModelYear")) {
                firstObj.forEach { (key, jsonElem) ->
                    val valStr = jsonElem.jsonPrimitive.contentOrNull?.trim().orEmpty()
                    if (valStr.isNotBlank() && !valStr.equals("Not Applicable", ignoreCase = true)) {
                        properties[key] = valStr
                    }
                }

                make = properties["Make"]
                model = properties["Model"]
                year = properties["ModelYear"]
                fuelType = properties["FuelTypePrimary"]
                displacement = properties["DisplacementL"]
                val hp = properties["EngineHP"]
                val kw = properties["EngineKW"]
                power = when {
                    !hp.isNullOrBlank() -> "$hp HP"
                    !kw.isNullOrBlank() -> "$kw kW"
                    else -> null
                }
            } else {
                // Fallback for Variable / Value array format
                resultsArray.forEach { elem ->
                    val obj = elem.jsonObject
                    val variable = obj["Variable"]?.jsonPrimitive?.contentOrNull?.trim() ?: return@forEach
                    val value = obj["Value"]?.jsonPrimitive?.contentOrNull?.trim() ?: return@forEach
                    if (value.isBlank() || value.equals("Not Applicable", ignoreCase = true)) return@forEach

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
            }

            if (make.isNullOrBlank() && model.isNullOrBlank()) return null

            VinDecodeResult(
                make = make,
                model = model,
                year = year,
                fuelType = fuelType,
                engineCapacity = displacement,
                power = power,
                allProperties = properties
            )
        } catch (_: Exception) {
            null
        }
    }

    override suspend fun decodeVinDbVin(vin: String): VinDecodeResult? {
        return try {
            val url = "https://db.vin/api/v1/vin/$vin"
            val response: JsonObject = client.get(url).body()
            
            val make = response["make"]?.jsonPrimitive?.contentOrNull
            val model = response["model"]?.jsonPrimitive?.contentOrNull
            val year = response["year"]?.jsonPrimitive?.contentOrNull
            val fuel = response["fuel"]?.jsonPrimitive?.contentOrNull
            val displacement = response["engine_displacement"]?.jsonPrimitive?.contentOrNull
            val power = response["engine_power"]?.jsonPrimitive?.contentOrNull
            
            val props = mutableMapOf<String, String>()
            response.forEach { (key, value) ->
                val v = value.jsonPrimitive.contentOrNull.orEmpty()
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
        } catch (_: Exception) {
            null
        }
    }

    @Serializable
    private data class NhtsaMakesResponse(
        @SerialName("Results") val results: List<NhtsaMakeResult> = emptyList()
    )
    @Serializable
    private data class NhtsaMakeResult(
        @SerialName("Make_Name") val makeName: String? = null
    )

    @Serializable
    private data class NhtsaModelsResponse(
        @SerialName("Results") val results: List<NhtsaModelResult> = emptyList()
    )
    @Serializable
    private data class NhtsaModelResult(
        @SerialName("Model_Name") val modelName: String? = null
    )
}

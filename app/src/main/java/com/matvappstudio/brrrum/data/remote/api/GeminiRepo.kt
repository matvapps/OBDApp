package com.matvappstudio.brrrum.data.remote.api

import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

class GeminiRepo(private val apiKey: String) {

    private val gson = Gson()
    private val modelName = "gemini-3.5-flash-lite"
    private val apiUrl = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

    suspend fun analyze(prompt: String): String? = withContext(Dispatchers.IO) {
        try {
            Timber.d("Gemini (REST): Starting request to $modelName (v1beta)...")
            
            val url = URL(apiUrl)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "POST"
            connection.setRequestProperty("Content-Type", "application/json")
            connection.doOutput = true

            val payload = mapOf(
                "contents" to listOf(
                    mapOf(
                        "parts" to listOf(
                            mapOf("text" to prompt)
                        )
                    )
                ),
                "safetySettings" to listOf(
                    mapOf("category" to "HARM_CATEGORY_HARASSMENT", "threshold" to "BLOCK_NONE"),
                    mapOf("category" to "HARM_CATEGORY_HATE_SPEECH", "threshold" to "BLOCK_NONE"),
                    mapOf("category" to "HARM_CATEGORY_SEXUALLY_EXPLICIT", "threshold" to "BLOCK_NONE"),
                    mapOf("category" to "HARM_CATEGORY_DANGEROUS_CONTENT", "threshold" to "BLOCK_NONE")
                )
            )

            val jsonPayload = gson.toJson(payload)
            
            OutputStreamWriter(connection.outputStream).use { 
                it.write(jsonPayload)
                it.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val responseText = connection.inputStream.bufferedReader().use { it.readText() }
                parseResponse(responseText)
            } else {
                val errorText = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "No error body"
                Timber.e("Gemini (REST): Error $responseCode: $errorText")
                null
            }
        } catch (e: Exception) {
            Timber.e(e, "Gemini (REST): Exception during API call")
            null
        }
    }

    private fun parseResponse(json: String): String? {
        return try {
            val root = gson.fromJson(json, JsonObject::class.java)
            val candidates = root.getAsJsonArray("candidates")
            val firstCandidate = candidates.get(0).asJsonObject
            val content = firstCandidate.getAsJsonObject("content")
            val parts = content.getAsJsonArray("parts")
            val firstPart = parts.get(0).asJsonObject
            firstPart.get("text").asString
        } catch (e: Exception) {
            Timber.e(e, "Gemini (REST): Error parsing response JSON")
            null
        }
    }
}

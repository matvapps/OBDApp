package com.matvappstudio.brrrum.data.remote.api

import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logger
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

@Serializable
data class UsageMetadata(
    val promptTokenCount: Int = 0,
    val candidatesTokenCount: Int = 0,
    val totalTokenCount: Int = 0
)

class KmpGeminiRepo(private val apiKeyProvider: ApiKeyProvider) {

    sealed interface AnalysisResult {
        data class Success(val text: String, val usageMetadata: UsageMetadata? = null) : AnalysisResult
        data class Failure(val error: AnalysisError) : AnalysisResult
    }

    sealed interface AnalysisError {
        data object MissingApiKey : AnalysisError
        data object EmptyResponse : AnalysisError
        data object Timeout : AnalysisError
        data object Serialization : AnalysisError
        data class Http(val statusCode: Int, val body: String) : AnalysisError
        data class Unexpected(val cause: Throwable) : AnalysisError
    }

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json { 
                ignoreUnknownKeys = true 
            })
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 60000
            connectTimeoutMillis = 60000
            socketTimeoutMillis = 60000
        }
        install(Logging) {
            level = LogLevel.INFO
            logger = object : Logger {
                override fun log(message: String) {
                    Napier.i("Ktor: $message")
                }
            }
        }
    }

    private val modelName = "gemini-3.5-flash-lite"
    private val apiKey: String
        get() = apiKeyProvider.getApiKey()

    private val apiUrl: String
        get() = "https://generativelanguage.googleapis.com/v1beta/models/$modelName:generateContent?key=$apiKey"

    suspend fun analyze(prompt: String): AnalysisResult {
        Napier.d("Gemini: Starting analysis with prompt length: ${prompt.length}")
        if (apiKey == "YOUR_API_KEY" || apiKey.isBlank()) {
            Napier.e("Gemini: API key is not configured")
            return AnalysisResult.Failure(AnalysisError.MissingApiKey)
        }

        return try {
            val response: HttpResponse = client.post(apiUrl) {
                contentType(ContentType.Application.Json)
                setBody(GeminiRequest(
                    contents = listOf(
                        Content(parts = listOf(Part(text = prompt)))
                    ),
                    safetySettings = listOf(
                        SafetySetting("HARM_CATEGORY_HARASSMENT", "BLOCK_NONE"),
                        SafetySetting("HARM_CATEGORY_HATE_SPEECH", "BLOCK_NONE"),
                        SafetySetting("HARM_CATEGORY_SEXUALLY_EXPLICIT", "BLOCK_NONE"),
                        SafetySetting("HARM_CATEGORY_DANGEROUS_CONTENT", "BLOCK_NONE")
                    )
                ))
            }

            if (response.status == HttpStatusCode.OK) {
                val geminiResponse: GeminiResponse = response.body()
                val text = geminiResponse.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (text != null) {
                    Napier.d("Gemini: Success, received ${text.length} chars, usage: ${geminiResponse.usageMetadata}")
                    AnalysisResult.Success(text, geminiResponse.usageMetadata)
                } else {
                    Napier.w("Gemini: Received empty response (no text in parts). Body: ${response.bodyAsText()}")
                    AnalysisResult.Failure(AnalysisError.EmptyResponse)
                }
            } else {
                val body = response.bodyAsText()
                Napier.e("Gemini: API Error ${response.status}")
                AnalysisResult.Failure(AnalysisError.Http(response.status.value, body))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpRequestTimeoutException) {
            Napier.e("Gemini: Request timed out", e)
            AnalysisResult.Failure(AnalysisError.Timeout)
        } catch (e: SerializationException) {
            Napier.e("Gemini: Failed to decode response", e)
            AnalysisResult.Failure(AnalysisError.Serialization)
        } catch (e: Exception) {
            Napier.e("Gemini: Exception during API call", e)
            AnalysisResult.Failure(AnalysisError.Unexpected(e))
        }
    }

    @Serializable
    private data class GeminiRequest(
        val contents: List<Content>,
        val safetySettings: List<SafetySetting>
    )

    @Serializable
    private data class Content(val parts: List<ContentPart>)

    @Serializable
    private data class ContentPart(val text: String)

    // Alias Part for backward compatibility if needed, but ContentPart is used
    private typealias Part = ContentPart

    @Serializable
    private data class SafetySetting(val category: String, val threshold: String)

    @Serializable
    private data class GeminiResponse(
        val candidates: List<Candidate>? = null,
        val usageMetadata: UsageMetadata? = null
    )

    @Serializable
    private data class Candidate(val content: Content? = null)
}

package com.matvappstudio.brrrum.data.remote.api

import com.matvappstudio.brrrum.domain.repository.TranslationRepository
import com.matvappstudio.brrrum.domain.repository.TranslationResult
import io.github.aakira.napier.Napier
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import io.ktor.http.URLBuilder
import io.ktor.http.appendPathSegments
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class LingvaTranslationRepository(
    private val client: HttpClient = createClient(),
    private val baseUrl: String = "https://lingva.ml/api/v1"
) : TranslationRepository {

    override suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): TranslationResult {
        if (text.isBlank()) return TranslationResult.EmptyText

        return try {
            val response: HttpResponse = client.get {
                url(
                    URLBuilder(baseUrl).apply {
                        appendPathSegments(
                            sourceLanguage.trim().lowercase(),
                            targetLanguage.trim().lowercase(),
                            text
                        )
                    }.build()
                )
            }

            if (response.status != HttpStatusCode.OK) {
                Napier.w("Lingva: translation request failed with HTTP ${response.status.value}")
                TranslationResult.HttpError(response.status.value)
            } else {
                val body = response.body<LingvaResponse>()
                body.translation?.takeIf { it.isNotBlank() }?.let {
                    TranslationResult.Success(it)
                } ?: TranslationResult.EmptyResponse
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpRequestTimeoutException) {
            Napier.w("Lingva: translation request timed out")
            TranslationResult.Timeout
        } catch (e: Exception) {
            Napier.w("Lingva: translation request failed", e)
            TranslationResult.NetworkError(e)
        }
    }

    @Serializable
    private data class LingvaResponse(
        val translation: String? = null
    )

    private companion object {
        fun createClient(): HttpClient = HttpClient {
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true })
            }
            install(HttpTimeout) {
                requestTimeoutMillis = 15_000
                connectTimeoutMillis = 10_000
                socketTimeoutMillis = 15_000
            }
        }
    }
}

package com.matvappstudio.brrrum.domain.repository

interface TranslationRepository {
    suspend fun translate(
        text: String,
        sourceLanguage: String,
        targetLanguage: String
    ): TranslationResult
}

sealed interface TranslationResult {
    data class Success(val text: String) : TranslationResult
    data object EmptyText : TranslationResult
    data object EmptyResponse : TranslationResult
    data object Timeout : TranslationResult
    data class HttpError(val statusCode: Int) : TranslationResult
    data class NetworkError(val cause: Throwable) : TranslationResult
}

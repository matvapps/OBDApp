package com.matvappstudio.brrrum.data.remote.api

interface ApiKeyProvider {
    fun getApiKey(): String
}

class DefaultApiKeyProvider(private val defaultKey: String) : ApiKeyProvider {
    override fun getApiKey(): String = defaultKey
}

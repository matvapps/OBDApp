package com.matvappstudio.brrrum.data.remote.api

import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings

class FirebaseApiKeyProvider : ApiKeyProvider {
//    private val fallbackKey = defaultKey

    init {
        val remoteConfig = Firebase.remoteConfig
        val configSettings = remoteConfigSettings {
            minimumFetchIntervalInSeconds = 3600
        }
        remoteConfig.setConfigSettingsAsync(configSettings)
//        remoteConfig.setDefaultsAsync(mapOf("gemini_api_key" to defaultKey))
        remoteConfig.fetchAndActivate()
    }

    override fun getApiKey(): String {
        val remoteConfig = Firebase.remoteConfig
        val key = remoteConfig.getString("gemini_api_key")
        return key
    }
}

package com.matvappstudio.brrrum.data.repository

import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.matvappstudio.brrrum.presentation.components.ads.ActivityLifecycleTracker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidGoogleAuthHandler {
    suspend fun getGoogleIdToken(): Result<String> = withContext(Dispatchers.IO) {
        try {
            val activity = ActivityLifecycleTracker.getCurrentActivity()
                ?: return@withContext Result.failure(Exception("No active activity found"))

            val resId = activity.resources.getIdentifier("default_web_client_id", "string", activity.packageName)
            val serverClientId = if (resId != 0) {
                activity.getString(resId)
            } else {
                return@withContext Result.failure(Exception("default_web_client_id not found in resources. Ensure google-services.json is applied."))
            }

            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(serverClientId)
                .setAutoSelectEnabled(true)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val credentialManager = CredentialManager.create(activity)
            val result = credentialManager.getCredential(activity, request)
            val credential = result.credential

            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                Result.success(googleIdTokenCredential.idToken)
            } else {
                Result.failure(Exception("Invalid credential type"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

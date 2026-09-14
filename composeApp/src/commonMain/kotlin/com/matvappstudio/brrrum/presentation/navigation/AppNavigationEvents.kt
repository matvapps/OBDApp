package com.matvappstudio.brrrum.presentation.navigation

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class AppNavigationRequest(
    val destination: Destination,
    val messageId: Long? = null
) {
    enum class Destination {
        AI_AGENT,
        ANALYSIS_RESULT
    }
}

object AppNavigationEvents {
    private val _request = MutableStateFlow<AppNavigationRequest?>(null)
    val request = _request.asStateFlow()

    fun publish(request: AppNavigationRequest) {
        _request.value = request
    }

    fun clear(request: AppNavigationRequest) {
        _request.compareAndSet(request, null)
    }
}

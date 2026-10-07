package com.matvappstudio.brrrum.utils.analytics

expect object PlatformAnalytics {
    fun logEvent(name: String, params: Map<String, Any?>)
    fun setUserId(userId: String)
}

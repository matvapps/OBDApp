package com.matvappstudio.brrrum.utils.analytics

actual object PlatformAnalytics {
    actual fun logEvent(name: String, params: Map<String, Any?>) {}
    actual fun setUserId(userId: String) {}
}

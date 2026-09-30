package com.matvappstudio.brrrum.utils

import platform.Foundation.NSDate
import platform.Foundation.timeIntervalSince1970
import kotlin.math.pow
import kotlin.math.round

actual object PlatformUtils {
    actual fun formatDouble(value: Double, decimals: Int): String {
        val factor = 10.0.pow(decimals)
        return (round(value * factor) / factor).toString()
    }

    actual fun currentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

    actual fun setLocale(languageCode: String) {
        // On iOS, system locale is usually preferred. 
        // In-app language change is handled via CompositionLocal.
    }

    actual fun setScreenOrientation(orientation: ScreenOrientation) {
        // Implementation for iOS orientation change if needed
    }

    actual fun getSystemLanguage(): String {
        return "en" // Simplified for now
    }

    actual fun openEmailClient(recipient: String, subject: String, body: String) {
        // iOS implementation for later
    }

    actual fun isBlurSupported(): Boolean = true
}

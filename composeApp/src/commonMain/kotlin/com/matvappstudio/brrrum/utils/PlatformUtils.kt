package com.matvappstudio.brrrum.utils

expect object PlatformUtils {
    fun formatDouble(value: Double, decimals: Int): String
    fun currentTimeMillis(): Long
    fun setScreenOrientation(orientation: ScreenOrientation)
    fun setLocale(languageCode: String)
    fun getSystemLanguage(): String

    fun openEmailClient(recipient: String, subject: String = "", body: String = "")

    fun isBlurSupported(): Boolean
}

enum class ScreenOrientation {
    PORTRAIT, LANDSCAPE, UNSPECIFIED
}

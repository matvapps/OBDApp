package com.matvappstudio.brrrum.utils

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import java.util.Locale

actual object PlatformUtils {
    actual fun formatDouble(value: Double, decimals: Int): String {
        return String.format(Locale.US, "%.${decimals}f", value)
    }

    actual fun currentTimeMillis(): Long = System.currentTimeMillis()
    
    // We'll set this from MainActivity
    var onOrientationChange: ((ScreenOrientation) -> Unit)? = null
    var onOpenEmail: ((String, String, String) -> Unit)? = null

    actual fun setScreenOrientation(orientation: ScreenOrientation) {
        onOrientationChange?.invoke(orientation)
    }

    actual fun setLocale(languageCode: String) {
        val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(languageCode)
        AppCompatDelegate.setApplicationLocales(appLocale)
    }

    actual fun getSystemLanguage(): String {
        val locales = AppCompatDelegate.getApplicationLocales()
        if (!locales.isEmpty) {
            return locales.get(0)?.language ?: Locale.getDefault().language
        }
        return Locale.getDefault().language
    }

    actual fun openEmailClient(recipient: String, subject: String, body: String) {
        onOpenEmail?.invoke(recipient, subject, body)
    }
}

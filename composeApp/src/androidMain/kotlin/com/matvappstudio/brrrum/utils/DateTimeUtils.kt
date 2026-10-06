package com.matvappstudio.brrrum.utils

import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

actual object DateTimeUtils {
    actual fun getCurrentTimeMillis(): Long = System.currentTimeMillis()

    actual fun formatTime(millis: Long, showSeconds: Boolean, languageCode: String?): String {
        val format = if (showSeconds) "HH:mm:ss" else "HH:mm"
        val locale = languageCode?.let { Locale(it) } ?: Locale.getDefault()
        return SimpleDateFormat(format, locale).format(Date(millis))
    }

    actual fun formatDate(millis: Long, languageCode: String?): String {
        val locale = languageCode?.let { Locale(it) } ?: Locale.getDefault()
        return DateFormat.getDateInstance(DateFormat.MEDIUM, locale).format(Date(millis))
    }

    actual fun getTodayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(System.currentTimeMillis()))
    }
}

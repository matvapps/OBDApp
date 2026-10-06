package com.matvappstudio.brrrum.utils

expect object DateTimeUtils {
    fun getCurrentTimeMillis(): Long
    fun formatTime(millis: Long, showSeconds: Boolean, languageCode: String? = null): String
    fun formatDate(millis: Long, languageCode: String? = null): String
    fun getTodayDateString(): String
}

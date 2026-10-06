package com.matvappstudio.brrrum.utils

import platform.Foundation.NSDate
import platform.Foundation.NSDateFormatter
import platform.Foundation.NSDateFormatterMediumStyle
import platform.Foundation.NSLocale
import platform.Foundation.localeWithLocaleIdentifier
import platform.Foundation.timeIntervalSince1970

actual object DateTimeUtils {
    actual fun getCurrentTimeMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

    actual fun formatTime(millis: Long, showSeconds: Boolean, languageCode: String?): String {
        val date = NSDate(millis.toDouble() / 1000.0)
        val formatter = NSDateFormatter()
        languageCode?.let { formatter.locale = NSLocale.localeWithLocaleIdentifier(it) }
        formatter.dateFormat = if (showSeconds) "HH:mm:ss" else "HH:mm"
        return formatter.stringFromDate(date)
    }

    actual fun formatDate(millis: Long, languageCode: String?): String {
        val date = NSDate(millis.toDouble() / 1000.0)
        val formatter = NSDateFormatter()
        languageCode?.let { formatter.locale = NSLocale.localeWithLocaleIdentifier(it) }
        formatter.dateStyle = NSDateFormatterMediumStyle
        return formatter.stringFromDate(date)
    }

    actual fun getTodayDateString(): String {
        val date = NSDate()
        val formatter = NSDateFormatter().apply {
            dateFormat = "yyyy-MM-dd"
        }
        return formatter.stringFromDate(date)
    }
}

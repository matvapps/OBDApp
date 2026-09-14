package com.matvappstudio.brrrum.utils

actual fun formatTimestamp(timestamp: Long): String {
    return DateTimeUtils.formatTime(timestamp, showSeconds = false)
}

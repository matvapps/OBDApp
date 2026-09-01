package com.matvappstudio.brrrum.utils

import timber.log.Timber
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale


fun Date.format(format: String, locale: Locale = Locale.getDefault()): String {
    Timber.d("format string \"$format\"")
    val sdf = SimpleDateFormat(format, locale)
    Timber.d("result = ${sdf.format(this)}")
    return sdf.format(this)
}

fun Date.toCalendar(): Calendar {
    val calendar = Calendar.getInstance()
    calendar.time = this
    return calendar
}

fun Date.format(locale: Locale = Locale.getDefault()): String {
    val sdf = SimpleDateFormat("HH:mm dd.MM.yyyy", locale)
    return sdf.format(this)
}

fun Date.formatTime(): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(this)
}

fun String.toDate(format: String, locale: Locale = Locale.getDefault()): Date {
    val sdf = SimpleDateFormat(format, locale)
    return sdf.parse(this)
}

fun String.toDate(): Date {
    return this.toDate("dd.MM.yyyy")
}


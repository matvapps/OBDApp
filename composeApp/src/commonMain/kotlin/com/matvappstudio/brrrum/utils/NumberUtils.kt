package com.matvappstudio.brrrum.utils

fun Float.sanitize(): Float {
    return if (this.isNaN() || this.isInfinite()) 0f else this
}

fun Double.sanitize(): Double {
    return if (this.isNaN() || this.isInfinite()) 0.0 else this
}

fun String?.toSafeFloat(defaultValue: Float = 0f): Float {
    if (this == null) return defaultValue
    return try {
        val sanitized = this.replace(",", ".")
        sanitized.toFloatOrNull()?.sanitize() ?: defaultValue
    } catch (e: Exception) {
        defaultValue
    }
}

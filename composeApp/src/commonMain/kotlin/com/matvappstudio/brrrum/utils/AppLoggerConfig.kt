package com.matvappstudio.brrrum.utils

import io.github.aakira.napier.Antilog
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.LogLevel

object AppLoggerConfig {
    var isLoggingEnabled: Boolean = true
}

class ConditionalAntilog(
    private val delegate: Antilog = DebugAntilog()
) : Antilog() {
    override fun performLog(
        priority: LogLevel,
        tag: String?,
        throwable: Throwable?,
        message: String?
    ) {
        if (AppLoggerConfig.isLoggingEnabled) {
            delegate.log(priority, tag, throwable, message)
        }
    }
}

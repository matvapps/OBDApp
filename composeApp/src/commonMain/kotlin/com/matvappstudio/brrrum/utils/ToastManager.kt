package com.matvappstudio.brrrum.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import org.jetbrains.compose.resources.StringResource

enum class ToastType {
    INFO, SUCCESS, ERROR, WARNING
}

data class ToastEvent(
    val message: String = "",
    val messageRes: StringResource? = null,
    val type: ToastType = ToastType.INFO,
    val duration: Long = 3000L
)

object ToastManager {
    private val _events = MutableSharedFlow<ToastEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    fun show(message: String, type: ToastType = ToastType.INFO) {
        _events.tryEmit(ToastEvent(message = message, type = type))
    }

    fun show(messageRes: StringResource, type: ToastType = ToastType.INFO) {
        _events.tryEmit(ToastEvent(messageRes = messageRes, type = type))
    }
}

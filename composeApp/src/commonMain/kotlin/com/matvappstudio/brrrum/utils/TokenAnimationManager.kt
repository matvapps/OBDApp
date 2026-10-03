package com.matvappstudio.brrrum.utils

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

data class TokenChangeEvent(
    val amount: Int
)

object TokenAnimationManager {
    private val _events = MutableSharedFlow<TokenChangeEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    fun show(amount: Int) {
        if (amount != 0) {
            _events.tryEmit(TokenChangeEvent(amount))
        }
    }
}

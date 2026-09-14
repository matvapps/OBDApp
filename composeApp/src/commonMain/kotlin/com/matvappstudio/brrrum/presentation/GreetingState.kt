package com.matvappstudio.brrrum.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

object GreetingState {
    var hasPlayedGreeting by mutableStateOf(false)
    var startTime by mutableStateOf(0L)
}

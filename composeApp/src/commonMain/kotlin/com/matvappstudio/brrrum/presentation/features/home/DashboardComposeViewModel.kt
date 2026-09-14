package com.matvappstudio.brrrum.presentation.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.repository.ObdRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DashboardComposeViewModel(
    private val obdRepository: ObdRepository
) : ViewModel() {

    private val _obdValues = MutableStateFlow<Map<String, String>>(emptyMap())
    val obdValues = _obdValues.asStateFlow()

    val connectionState = obdRepository.connectionState.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    init {
        viewModelScope.launch {
            obdRepository.obdDataFlow.collect { (pid, value) ->
                val currentMap = _obdValues.value.toMutableMap()
                currentMap[pid] = value
                _obdValues.value = currentMap
            }
        }

        viewModelScope.launch {
            connectionState.collect { deviceName ->
                if (deviceName == null) {
                    _obdValues.value = emptyMap()
                }
            }
        }
    }
}



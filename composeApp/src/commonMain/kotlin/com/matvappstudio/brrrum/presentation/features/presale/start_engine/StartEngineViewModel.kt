package com.matvappstudio.brrrum.presentation.features.presale.start_engine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.KmpObdReader
import io.github.aakira.napier.Napier
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StartEngineViewModel(
    private val obdReader: KmpObdReader,
    private val onEngineStarted: () -> Unit
) : ViewModel() {

    private val _isEngineRunning = MutableStateFlow(false)
    val isEngineRunning = _isEngineRunning.asStateFlow()

    private val _currentRpm = MutableStateFlow(0f)
    val currentRpm = _currentRpm.asStateFlow()

    init {
        startMonitoring()
    }

    private fun startMonitoring() {
        // Ensure we are polling RPM
        obdReader.setDynamicPids(listOf("010C"))

        viewModelScope.launch {
            obdReader.data.collect { data ->
                if (data is KmpObdReader.ObdData.PidValue && data.pid == "010C") {
                    val rpm = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull() ?: 0f
                    _currentRpm.value = rpm
                    
                    if (rpm > 450f && !_isEngineRunning.value) {
                        Napier.i("StartEngineViewModel: Engine start detected! RPM: $rpm")
                        _isEngineRunning.value = true
                        handleEngineStart()
                    }
                }
            }
        }
    }

    private fun handleEngineStart() {
        viewModelScope.launch {
            // Give it a moment to stabilize and let the user see the success
            delay(1500)
            obdReader.setDynamicPids(emptyList())
            onEngineStarted()
        }
    }

    override fun onCleared() {
        super.onCleared()
        obdReader.setDynamicPids(emptyList())
    }
}

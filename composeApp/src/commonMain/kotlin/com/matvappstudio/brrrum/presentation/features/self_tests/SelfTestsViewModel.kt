package com.matvappstudio.brrrum.presentation.features.self_tests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.obd.SelfTestCatalog
import com.matvappstudio.brrrum.obd.SelfTestResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SelfTestsUiState(
    val isRunning: Boolean = false,
    val hasRun: Boolean = false,
    val results: List<SelfTestResult> = emptyList(),
    val error: String? = null
)

class SelfTestsViewModel(
    private val reader: KmpObdReader
) : ViewModel() {
    private val _uiState = MutableStateFlow(SelfTestsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            reader.events.collect { event ->
                when (event) {
                    is KmpObdReader.ObdEvent.ScanningState ->
                        _uiState.update {
                            it.copy(
                                isRunning = event.isScanning,
                                hasRun = if (event.isScanning) it.hasRun else it.hasRun || it.isRunning
                            )
                        }
                    is KmpObdReader.ObdEvent.Error ->
                        _uiState.update { it.copy(isRunning = false, error = event.message) }
                    else -> Unit
                }
            }
        }
        viewModelScope.launch {
            reader.data.collect { data ->
                if (data is KmpObdReader.ObdData.SelfTests) {
                    _uiState.update {
                        it.copy(isRunning = false, hasRun = true, results = data.results, error = null)
                    }
                }
            }
        }
    }

    fun runAll() {
        _uiState.update { it.copy(isRunning = true, hasRun = false, error = null) }
        reader.startSelfTests()
    }

    fun definition(testId: String): String {
        return SelfTestCatalog.definitions.firstOrNull { it.first == testId }?.second
            ?: "ECU-specific monitor"
    }
}

package com.matvappstudio.brrrum.presentation.features.freeze_frame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FreezeFrameViewModel(
    private val obdReader: KmpObdReader,
    private val historyRepository: HistoryRepository,
    private val dtc: String,
    private val sessionId: Long? = null,
    initialData: Map<String, String>? = null
) : ViewModel() {

    private val _data = MutableStateFlow<Map<String, String>>(initialData ?: emptyMap())
    val data = _data.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    init {
        if (initialData != null && initialData.isNotEmpty()) {
            // Already have data
        } else if (sessionId != null && sessionId != -1L) {
            // Fetch from history
            fetchFromHistory(sessionId)
        } else {
            // Live mode
            observeLiveScan()
            fetchFreezeFrameData()
        }
    }

    private fun observeLiveScan() {
        viewModelScope.launch {
            obdReader.data.collect { obdData ->
                if (obdData is KmpObdReader.ObdData.FreezeFrameData && obdData.dtc == dtc) {
                    _data.value = obdData.pids
                }
            }
        }

        viewModelScope.launch {
            obdReader.events.collect { event ->
                if (event is KmpObdReader.ObdEvent.ScanningState) {
                    _isLoading.value = event.isScanning
                }
            }
        }
    }

    private fun fetchFromHistory(sessionId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            val fault = historyRepository.getFault(sessionId, dtc)
            fault?.freezeFrameData?.let {
                _data.value = it
            }
            _isLoading.value = false
        }
    }

    fun fetchFreezeFrameData() {
        obdReader.startFreezeFrameScan(dtc)
    }
}

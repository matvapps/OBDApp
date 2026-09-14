package com.matvappstudio.brrrum.presentation.features.history.pid_data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HistoryPidDataUiState(
    val points: List<ObdDataPointEntity> = emptyList(),
    val pidName: String = "",
    val isLoading: Boolean = true
)

class HistoryPidDataViewModel(
    private val sessionId: Long,
    private val pid: String,
    private val historyRepository: HistoryRepository,
    private val pidsRepository: PidsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistoryPidDataUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val allPids = pidsRepository.getPids().first()
            val pidObj = allPids.find { it.pidCode == pid }
            val name = pidObj?.shortName ?: pidObj?.name ?: pid
            
            historyRepository.getPointsForSessionAndPid(sessionId, pid)
                .onEach { points ->
                    _uiState.update { it.copy(
                        points = points.reversed(), // Latest first
                        pidName = name,
                        isLoading = false
                    ) }
                }
                .launchIn(viewModelScope)
        }
    }
}

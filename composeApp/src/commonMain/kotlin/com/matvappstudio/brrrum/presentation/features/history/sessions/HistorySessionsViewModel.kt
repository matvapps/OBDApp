package com.matvappstudio.brrrum.presentation.features.history.sessions

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.model.ObdSessionEntity
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

data class HistorySessionsUiState(
    val sessions: List<ObdSessionEntity> = emptyList(),
    val isLoading: Boolean = true
)

class HistorySessionsViewModel(
    private val carId: Long,
    private val historyRepository: HistoryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorySessionsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSessions()
    }

    private fun loadSessions() {
        historyRepository.getSessionsForCar(carId)
            .onEach { sessions ->
                _uiState.value = HistorySessionsUiState(sessions = sessions, isLoading = false)
            }
            .launchIn(viewModelScope)
    }

    fun deleteSession(session: ObdSessionEntity) {
        viewModelScope.launch {
            historyRepository.deleteSession(session.id)
        }
    }
}

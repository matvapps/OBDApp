package com.matvappstudio.brrrum.presentation.features.history.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.model.SessionFaultEntity
import com.matvappstudio.brrrum.domain.model.SelfTestResultEntity
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.models.Fault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SelectionModeType {
    AI, CHART
}

data class HistorySessionDetailsUiState(
    val pidCounts: List<PidCountInfo> = emptyList(),
    val faults: List<Fault> = emptyList(),
    val sessionFaults: List<SessionFaultEntity> = emptyList(), // Keep original for FF data
    val selfTests: List<SelfTestResultEntity> = emptyList(),
    val isLoading: Boolean = true,
    val isSelectionMode: Boolean = false,
    val selectionModeType: SelectionModeType = SelectionModeType.AI,
    val selectedPids: Set<String> = emptySet(),
    val selectedFaultCodes: Set<String> = emptySet()
)

data class PidCountInfo(
    val pid: String,
    val name: String,
    val count: Int
)

class HistorySessionDetailsViewModel(
    private val sessionId: Long,
    private val historyRepository: HistoryRepository,
    private val pidsRepository: PidsRepository,
    private val faultsRepository: FaultsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorySessionDetailsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadDetails()
    }

    private fun loadDetails() {
        combine(
            historyRepository.getPidCountsForSession(sessionId),
            historyRepository.getFaultsForSession(sessionId),
            historyRepository.getSelfTestResultsForSession(sessionId),
            pidsRepository.getPids()
        ) { counts, sessionFaults, selfTests, allPids ->
            val pidMap = allPids.associateBy { it.pidCode }
            val pidInfos = counts.map { count ->
                val pidObj = pidMap[count.pid]
                PidCountInfo(
                    pid = count.pid,
                    name = pidObj?.shortName ?: pidObj?.name ?: count.pid,
                    count = count.count
                )
            }

            val initialFaults = sessionFaults.map { sf ->
                Fault(
                    id = 0,
                    code = sf.code,
                    title = "",
                    titleRu = "",
                    description = "",
                    descriptionRu = "",
                    status = sf.status,
                    hasFreezeFrame = sf.freezeFrameData != null
                )
            }

            Quadruple(pidInfos, initialFaults, sessionFaults, selfTests)
        }.onEach { (infos, faults, sessionFaults, selfTests) ->
            _uiState.update { it.copy(
                pidCounts = infos, 
                faults = faults, 
                sessionFaults = sessionFaults,
                selfTests = selfTests,
                isLoading = false
            ) }

            viewModelScope.launch {
                val codes = sessionFaults.map { it.code }
                val fetchedFaults = faultsRepository.getFaults(codes)
                val detailedFaults = fetchedFaults.mapIndexed { index, fault ->
                    val sf = sessionFaults.getOrNull(index)
                    fault.copy().apply {
                        if (sf != null) {
                            status = sf.status
                            hasFreezeFrame = sf.freezeFrameData != null
                        }
                    }
                }
                _uiState.update { it.copy(faults = detailedFaults) }
            }
        }.launchIn(viewModelScope)
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    fun toggleSelectionMode(type: SelectionModeType = SelectionModeType.AI) {
        if (_uiState.value.isSelectionMode && _uiState.value.selectionModeType == type) {
            clearSelectionMode()
        } else {
            _uiState.update { it.copy(
                isSelectionMode = true,
                selectionModeType = type,
                selectedPids = emptySet(),
                selectedFaultCodes = emptySet()
            ) }
        }
    }

    fun clearSelectionMode() {
        _uiState.update { it.copy(
            isSelectionMode = false,
            selectedPids = emptySet(),
            selectedFaultCodes = emptySet()
        ) }
    }

    fun toggleFaultSelection(code: String) {
        _uiState.update { state ->
            val current = state.selectedFaultCodes
            val next = if (current.contains(code)) {
                current - code
            } else {
                current + code
            }
            state.copy(selectedFaultCodes = next)
        }
    }

    fun togglePidSelection(pid: String) {
        _uiState.update { state ->
            val current = state.selectedPids
            val next = if (current.contains(pid)) {
                current - pid
            } else {
                current + pid
            }
            state.copy(selectedPids = next)
        }
    }
}

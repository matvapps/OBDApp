package com.matvappstudio.brrrum.presentation.features.history.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.model.SessionFaultEntity
import com.matvappstudio.brrrum.domain.model.SelfTestResultEntity
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.models.Fault
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.label_error_prefix
import org.jetbrains.compose.resources.getString
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

data class HistorySessionDetailsUiState(
    val pidCounts: List<PidCountInfo> = emptyList(),
    val faults: List<Fault> = emptyList(),
    val sessionFaults: List<SessionFaultEntity> = emptyList(), // Keep original for FF data
    val selfTests: List<SelfTestResultEntity> = emptyList(),
    val isLoading: Boolean = true,
    val isSelectionMode: Boolean = false,
    val selectedPids: Set<String> = emptySet()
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

            val detailedFaults = sessionFaults.map { sf ->
                val dictionaryFault = faultsRepository.getFault(sf.code)
                dictionaryFault?.copy()?.apply { 
                    status = sf.status
                    hasFreezeFrame = sf.freezeFrameData != null
                } ?: Fault(
                    id = 0,
                    code = sf.code,
                    title = getString(Res.string.label_error_prefix, sf.code),
                    titleRu = "",
                    description = "",
                    descriptionRu = "",
                    status = sf.status,
                    hasFreezeFrame = sf.freezeFrameData != null
                )
            }

            Quadruple(pidInfos, detailedFaults, sessionFaults, selfTests)
        }.onEach { (infos, faults, sessionFaults, selfTests) ->
            _uiState.update { it.copy(
                pidCounts = infos, 
                faults = faults, 
                sessionFaults = sessionFaults,
                selfTests = selfTests,
                isLoading = false
            ) }
        }.launchIn(viewModelScope)
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    fun toggleSelectionMode() {
        _uiState.update { it.copy(
            isSelectionMode = !it.isSelectionMode,
            selectedPids = emptySet()
        ) }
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

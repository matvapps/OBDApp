package com.matvappstudio.brrrum.presentation.features.charts.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.db.dao.ObdChartDao
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.ObdChartEntity
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.ObdSessionManager
import com.matvappstudio.brrrum.obd.models.PidObj
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class ChartsDetailUiState(
    val chart: ObdChartEntity? = null,
    val historyData: Map<String, List<ObdDataPointEntity>> = emptyMap(),
    val allPids: List<PidObj> = emptyList(),
    val isConnected: Boolean = false
)

class ChartsDetailViewModel(
    private val chartId: Long,
    private val initialPids: List<String>? = null,
    private val initialSessionId: Long? = null,
    private val sessionManager: ObdSessionManager,
    private val chartDao: ObdChartDao,
    private val historyRepository: HistoryRepository,
    private val pidsRepository: PidsRepository,
    private val prefs: PrefsRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChartsDetailUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadChart()
        loadPids()
        observeNewPoints()
    }

    private fun loadPids() {
        viewModelScope.launch {
            pidsRepository.getPids().collect { pids ->
                _uiState.update { it.copy(allPids = pids) }
            }
        }
    }

    private fun loadChart() {
        viewModelScope.launch {
            if (chartId != -1L) {
                val chart = chartDao.getChartById(chartId)
                _uiState.update { it.copy(chart = chart) }
                
                if (chart != null) {
                    sessionManager.startChartCollection(chartId, chart.pids)
                    loadSessionData(chart.pids, historyRepository.getCurrentSessionId())
                }
            } else if (initialPids != null) {
                // Virtual chart
                val virtualChart = ObdChartEntity(title = "History Chart", pids = initialPids)
                _uiState.update { it.copy(chart = virtualChart) }
                loadSessionData(initialPids, initialSessionId ?: historyRepository.getCurrentSessionId())
            }
        }
    }

    private suspend fun loadSessionData(pids: List<String>, sessionId: Long?) {
        if (sessionId == null) return
        
        val isHistorySession = initialSessionId != null
        val initialData = mutableMapOf<String, List<ObdDataPointEntity>>()
        pids.forEach { pid ->
            val fullPid = if (pid.length == 2) "01$pid" else pid
            val points = if (isHistorySession) {
                historyRepository.getPointsForSessionAndPid(sessionId, fullPid).first()
            } else {
                historyRepository.getTemporaryPointsForSessionAndPid(sessionId, fullPid).first().map {
                    ObdDataPointEntity(
                        id = it.id,
                        sessionId = it.sessionId,
                        carId = it.carId,
                        pid = it.pid,
                        value = it.value,
                        formattedValue = it.formattedValue,
                        rawValue = it.rawValue,
                        timestamp = it.timestamp
                    )
                }
            }
            initialData[pid] = points // Load all points for detailed view
        }
        _uiState.update { it.copy(historyData = initialData) }
    }

    private fun observeNewPoints() {
        val mutex = Mutex()
        val pendingPoints = mutableListOf<ObdDataPointEntity>()

        sessionManager.newPointFlow
            .onEach { point ->
                mutex.withLock {
                    pendingPoints.add(point)
                }
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            while (isActive) {
                delay(100) // Faster updates for smoother feel
                val batch = mutex.withLock {
                    if (pendingPoints.isEmpty()) null
                    else {
                        val tmp = pendingPoints.toList()
                        pendingPoints.clear()
                        tmp
                    }
                }

                if (batch != null) {
                    _uiState.update { state ->
                        val chart = state.chart ?: return@update state
                        val newHistoryData = state.historyData.toMutableMap()
                        
                        batch.forEach { point ->
                            val chartPidKey = chart.pids.find { pid ->
                                val fullPid = if (pid.length == 2) "01$pid" else pid
                                fullPid == point.pid
                            }
                            
                            if (chartPidKey != null) {
                                val currentList = newHistoryData[chartPidKey] ?: emptyList()
                                val newList = currentList + point
                                newHistoryData[chartPidKey] = newList
                            }
                        }
                        state.copy(historyData = newHistoryData)
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        sessionManager.stopChartCollection(chartId)
    }
}

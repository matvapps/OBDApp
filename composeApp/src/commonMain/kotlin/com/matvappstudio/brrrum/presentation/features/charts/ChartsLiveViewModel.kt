package com.matvappstudio.brrrum.presentation.features.charts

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

data class ChartsLiveUiState(
    val charts: List<ObdChartEntity> = emptyList(),
    val activeChartIds: Set<Long> = emptySet(),
    val chartData: Map<Long, Map<String, List<ObdDataPointEntity>>> = emptyMap(),
    val allPids: List<PidObj> = emptyList(),
    val isConnected: Boolean = false
)

class ChartsLiveViewModel(
    private val sessionManager: ObdSessionManager,
    private val chartDao: ObdChartDao,
    private val pidsRepository: PidsRepository,
    private val historyRepository: HistoryRepository,
    private val prefs: PrefsRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChartsLiveUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeCharts()
        observeActiveCharts()
        observeNewPoints()
        observeConnection()
        loadPids()
    }

    private fun observeConnection() {
        sessionManager.connectionState.onEach { state ->
            _uiState.update { it.copy(isConnected = state != null) }
        }.launchIn(viewModelScope)
    }



    private fun observeCharts() {
        chartDao.getAllCharts().onEach { charts ->
            _uiState.update { it.copy(charts = charts) }
        }.launchIn(viewModelScope)
    }

    private fun observeActiveCharts() {
        sessionManager.activeChartIds.onEach { activeIds ->
            val prevActiveIds = _uiState.value.activeChartIds
            _uiState.update { it.copy(activeChartIds = activeIds) }
            
            if (activeIds.isEmpty()) {
                _uiState.update { it.copy(chartData = emptyMap()) }
            } else {
                // Load initial data for newly activated charts
                val newlyActive = activeIds - prevActiveIds
                if (newlyActive.isNotEmpty()) {
                    loadInitialData(newlyActive)
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun loadInitialData(chartIds: Set<Long>) {
        viewModelScope.launch {
            val sessionId = historyRepository.getCurrentSessionId() ?: return@launch
            
            // Wait until charts are loaded if they are empty
            if (_uiState.value.charts.isEmpty()) {
                _uiState.first { it.charts.isNotEmpty() }
            }
            
            val charts = _uiState.value.charts.filter { chartIds.contains(it.id) }
            
            val newChartData = _uiState.value.chartData.toMutableMap()
            charts.forEach { chart ->
                val chartMap = mutableMapOf<String, List<ObdDataPointEntity>>()
                chart.pids.forEach { pid ->
                    val fullPid = if (pid.length == 2) "01$pid" else pid
                    val points = historyRepository.getTemporaryPointsForSessionAndPid(sessionId, fullPid).first().map {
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
                    chartMap[pid] = points.takeLast(50)
                }
                newChartData[chart.id] = chartMap
            }
            _uiState.update { it.copy(chartData = newChartData) }
        }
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
                        val newChartData = state.chartData.toMutableMap()
                        batch.forEach { point ->
                            val relevantCharts = state.charts.filter { chart ->
                                state.activeChartIds.contains(chart.id) && chart.pids.any { pid ->
                                    val fullPid = if (pid.length == 2) "01$pid" else pid
                                    fullPid == point.pid
                                }
                            }

                            relevantCharts.forEach { chart ->
                                val currentMap = newChartData[chart.id] ?: emptyMap()
                                val chartPidKey = chart.pids.find { pid ->
                                    val fullPid = if (pid.length == 2) "01$pid" else pid
                                    fullPid == point.pid
                                } ?: point.pid

                                val currentList = currentMap[chartPidKey] ?: emptyList()
                                val newList = (currentList + point).takeLast(50)
                                newChartData[chart.id] = currentMap + (chartPidKey to newList)
                            }
                        }
                        state.copy(chartData = newChartData)
                    }
                }
            }
        }
    }

    private fun loadPids() {
        viewModelScope.launch {
            pidsRepository.getPids().collect { pids ->
                _uiState.update { it.copy(allPids = pids) }
            }
        }
    }

    fun addChart(title: String, pids: List<String>) {
        viewModelScope.launch {
            chartDao.insertChart(ObdChartEntity(title = title, pids = pids))
        }
    }

    fun deleteChart(chart: ObdChartEntity) {
        viewModelScope.launch {
            stopCollection(chart)
            chartDao.deleteChart(chart)
        }
    }

    fun startCollection(chart: ObdChartEntity) {
        sessionManager.startChartCollection(chart.id, chart.pids)
    }

    fun stopCollection(chart: ObdChartEntity) {
        sessionManager.stopChartCollection(chart.id)
    }
}

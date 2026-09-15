package com.matvappstudio.brrrum.presentation.features.charts.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.label_history_chart
import com.matvappstudio.brrrum.domain.model.ChartPoint
import com.matvappstudio.brrrum.domain.model.ObdChart
import com.matvappstudio.brrrum.domain.model.toChartPoint
import com.matvappstudio.brrrum.domain.repository.ChartsRepository
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.ObdSessionManager
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.features.charts.ChartDetailPointUi
import com.matvappstudio.brrrum.presentation.features.charts.ChartDetailSeriesUi
import com.matvappstudio.brrrum.presentation.features.charts.ChartSeriesColors
import com.matvappstudio.brrrum.presentation.features.charts.ChartsDetailUiState
import com.matvappstudio.brrrum.utils.PidUtility
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.jetbrains.compose.resources.getString

class ChartsDetailViewModel(
    private val chartId: Long,
    private val initialPids: List<String>? = null,
    private val initialSessionId: Long? = null,
    private val sessionManager: ObdSessionManager,
    private val chartsRepository: ChartsRepository,
    private val historyRepository: HistoryRepository,
    private val pidsRepository: PidsRepository
) : ViewModel() {

    private val source = MutableStateFlow(DetailSource())

    val uiState = source
        .map { it.toUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ChartsDetailUiState()
        )

    init {
        loadChart()
        loadPids()
        if (chartId != -1L) {
            observeNewPoints()
        }
    }

    private fun loadPids() {
        pidsRepository.getPids().onEach { pids ->
            source.update { it.copy(allPids = pids) }
        }.launchIn(viewModelScope)
    }

    private fun loadChart() {
        viewModelScope.launch {
            if (chartId != -1L) {
                val chart = chartsRepository.getChart(chartId)
                source.update { it.copy(chart = chart) }

                if (chart != null) {
                    sessionManager.startChartCollection(chartId, chart.pids)
                    loadSessionData(chart.pids, historyRepository.getCurrentSessionId())
                }
            } else if (initialPids != null) {
                val virtualChart = ObdChart(
                    title = getString(Res.string.label_history_chart),
                    pids = initialPids
                )
                source.update { it.copy(chart = virtualChart) }
                loadSessionData(initialPids, initialSessionId ?: historyRepository.getCurrentSessionId())
            }
        }
    }

    private suspend fun loadSessionData(pids: List<String>, sessionId: Long?) {
        if (sessionId == null) return

        val isHistorySession = initialSessionId != null
        val initialData = pids.associateWith { pid ->
            val fullPid = PidUtility.toFullPid(pid)
            if (isHistorySession) {
                historyRepository.getPointsForSessionAndPid(sessionId, fullPid).first()
                    .map { it.toChartPoint() }
            } else {
                historyRepository.getTemporaryPointsForSessionAndPid(sessionId, fullPid).first()
                    .map { it.toChartPoint() }
            }
        }
        source.update { it.copy(historyData = initialData) }
    }

    private fun observeNewPoints() {
        val mutex = Mutex()
        val pendingPoints = mutableListOf<ChartPoint>()

        sessionManager.newPointFlow
            .onEach { point ->
                mutex.withLock {
                    pendingPoints.add(point.toChartPoint())
                }
            }
            .launchIn(viewModelScope)

        viewModelScope.launch {
            while (isActive) {
                delay(100)
                val batch = mutex.withLock {
                    if (pendingPoints.isEmpty()) null
                    else {
                        val tmp = pendingPoints.toList()
                        pendingPoints.clear()
                        tmp
                    }
                } ?: continue

                source.update { state ->
                    val chart = state.chart ?: return@update state
                    val newHistoryData = state.historyData.toMutableMap()

                    batch.forEach { point ->
                        val chartPidKey = PidUtility.findChartPidKey(chart.pids, point.pid)
                            ?: return@forEach
                        val currentList = newHistoryData[chartPidKey] ?: emptyList()
                        newHistoryData[chartPidKey] = currentList + point
                    }
                    state.copy(historyData = newHistoryData)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        sessionManager.stopChartCollection(chartId)
    }
}

private data class DetailSource(
    val chart: ObdChart? = null,
    val historyData: Map<String, List<ChartPoint>> = emptyMap(),
    val allPids: List<PidObj> = emptyList()
) {
    fun toUiState(): ChartsDetailUiState {
        val chart = chart ?: return ChartsDetailUiState()
        val pidByCode = allPids.associateBy { it.pidCode }

        val timestamps = historyData.values.flatten()
            .map { it.timestamp }
            .distinct()
            .sorted()

        val minTimestamp = timestamps.firstOrNull() ?: 0L
        val maxTimestamp = timestamps.lastOrNull() ?: 0L

        val series = chart.pids.mapIndexed { index, pid ->
            val points = historyData[pid].orEmpty()
            val label = pidByCode[PidUtility.toFullPid(pid)]?.let { it.shortName ?: it.name } ?: pid

            ChartDetailSeriesUi(
                id = pid,
                label = label,
                color = ChartSeriesColors.getOrElse(index) { ChartSeriesColors.last() },
                points = points.map { pt ->
                    ChartDetailPointUi(
                        x = (pt.timestamp - minTimestamp).toFloat(),
                        y = pt.value,
                        timestamp = pt.timestamp,
                        formattedValue = pt.formattedValue
                    )
                }
            )
        }

        return ChartsDetailUiState(
            title = chart.title,
            series = series,
            timestamps = timestamps,
            minTimestamp = minTimestamp,
            maxTimestamp = maxTimestamp,
            hasData = timestamps.isNotEmpty()
        )
    }
}

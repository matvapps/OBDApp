package com.matvappstudio.brrrum.presentation.features.charts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.model.ChartPoint
import com.matvappstudio.brrrum.domain.model.ObdChart
import com.matvappstudio.brrrum.domain.model.toChartPoint
import com.matvappstudio.brrrum.domain.repository.ChartsRepository
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.obd.ObdSessionManager
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.utils.PidUtility
import com.matvappstudio.brrrum.utils.analytics.AnalyticsManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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

private const val LiveVisiblePoints = 25
private const val LiveBufferPoints = 50

class ChartsLiveViewModel(
    private val sessionManager: ObdSessionManager,
    private val chartsRepository: ChartsRepository,
    private val pidsRepository: PidsRepository,
    private val historyRepository: HistoryRepository,
    private val obdReader: KmpObdReader,
    private val monetizationRepository: MonetizationRepository
) : ViewModel() {

    private val source = MutableStateFlow(ChartsLiveSource())

    private val _showLimitDialog = MutableStateFlow(false)
    val showLimitDialog: StateFlow<Boolean> = _showLimitDialog.asStateFlow()

    fun dismissLimitDialog() {
        _showLimitDialog.value = false
    }

    val uiState = source
        .map { it.toUiState() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ChartsLiveUiState()
        )

    init {
        observeCharts()
        observeActiveCharts()
        observeNewPoints()
        observeConnection()
        loadPids()
    }

    private fun observeConnection() {
        sessionManager.connectionState.onEach { state ->
            val isConn = state != null
            val supported = if (isConn) obdReader.getSupportedPidCommands().toSet() else emptySet()
            source.update { it.copy(isConnected = isConn, supportedPids = supported) }
        }.launchIn(viewModelScope)

        obdReader.data.onEach { data ->
            if (data is KmpObdReader.ObdData.SupportedPids) {
                val supported = data.pids.toSet()
                source.update { it.copy(supportedPids = supported) }
            }
        }.launchIn(viewModelScope)
    }

    private fun observeCharts() {
        chartsRepository.observeCharts().onEach { charts ->
            source.update { it.copy(charts = charts) }
        }.launchIn(viewModelScope)
    }

    private fun observeActiveCharts() {
        sessionManager.activeChartIds.onEach { activeIds ->
            val prevActiveIds = source.value.activeChartIds
            source.update { it.copy(activeChartIds = activeIds) }

            if (activeIds.isEmpty()) {
                source.update { it.copy(chartData = emptyMap()) }
            } else {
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

            if (source.value.charts.isEmpty()) {
                source.first { it.charts.isNotEmpty() }
            }
            val charts = source.value.charts.filter { chartIds.contains(it.id) }
            val loaded = charts.associate { chart ->
                val chartMap = chart.pids.associateWith { pid ->
                    historyRepository
                        .getTemporaryPointsForSessionAndPid(sessionId, PidUtility.toFullPid(pid))
                        .first()
                        .map { it.toChartPoint() }
                        .takeLast(LiveBufferPoints)
                }
                chart.id to chartMap
            }
            source.update { it.copy(chartData = it.chartData + loaded) }
        }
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
                    val newChartData = state.chartData.toMutableMap()
                    batch.forEach { point ->
                        val relevantCharts = state.charts.filter { chart ->
                            state.activeChartIds.contains(chart.id) &&
                                PidUtility.findChartPidKey(chart.pids, point.pid) != null
                        }

                        relevantCharts.forEach { chart ->
                            val chartPidKey = PidUtility.findChartPidKey(chart.pids, point.pid)
                                ?: return@forEach
                            val currentMap = newChartData[chart.id] ?: emptyMap()
                            val currentList = currentMap[chartPidKey] ?: emptyList()
                            newChartData[chart.id] = currentMap +
                                (chartPidKey to (currentList + point).takeLast(LiveBufferPoints))
                        }
                    }
                    state.copy(chartData = newChartData)
                }
            }
        }
    }

    private fun loadPids() {
        pidsRepository.getPids().onEach { pids ->
            source.update { it.copy(pids = pids) }
        }.launchIn(viewModelScope)
    }

    fun addChart(title: String, pids: List<String>) {
        viewModelScope.launch {
            val currentChartsCount = source.value.charts.size
            val maxCharts = monetizationRepository.userProfile.value.subscription.tier.maxCharts
            if (currentChartsCount >= maxCharts) {
                _showLimitDialog.value = true
                return@launch
            }
            chartsRepository.addChart(title, pids)
            AnalyticsManager.logAddChart(title, pids)
        }
    }

    fun deleteChart(chartId: Long) {
        viewModelScope.launch {
            sessionManager.stopChartCollection(chartId)
            chartsRepository.deleteChart(chartId)
        }
    }

    fun startCollection(chartId: Long) {
        val chart = source.value.charts.find { it.id == chartId } ?: return
        sessionManager.startChartCollection(chart.id, chart.pids)
    }
}

private data class ChartsLiveSource(
    val charts: List<ObdChart> = emptyList(),
    val activeChartIds: Set<Long> = emptySet(),
    val chartData: Map<Long, Map<String, List<ChartPoint>>> = emptyMap(),
    val pids: List<PidObj> = emptyList(),
    val isConnected: Boolean = false,
    val supportedPids: Set<String> = emptySet()
) {
    fun toUiState(): ChartsLiveUiState {
        val pidByCode = pids.associateBy { it.pidCode }
        val filteredPids = pids.filter { pid ->
            !pid.isInternal &&
                    pid.pidCode != "0101" &&
                    pid.pidCode != "0102" &&
                    pid.pidCode != "0141" &&
                    pid.mode != "03" && pid.mode != "07" && pid.mode != "0A" &&
                    pid.isNumeric
        }
        val pidOptions = filteredPids.map { pid ->
            val pidCode = pid.pidCode
            val isSupported = isConnected && supportedPids.contains(pidCode)
            val pidDimension = pid.getUnitLabel(true)
            val title = (if (pid.name.isNullOrBlank()) pid.shortName else pid.name) +
                    (if (pidDimension.isNotBlank()) " ($pidDimension)" else "")
            PidOptionUi(
                id = pidCode,
                title = title,
                subtitle = pid.shortName,
                isSupported = isSupported
            )
        }.sortedByDescending { it.isSupported }

        return ChartsLiveUiState(
            charts = charts.map { it.toCardUi(pidByCode) },
            pidOptions = pidOptions,
            isConnected = isConnected
        )
    }

    private fun ObdChart.toCardUi(pidByCode: Map<String, PidObj>): ChartCardUi {
        val isActive = id in activeChartIds
        val dataMap = chartData[id].orEmpty()
        val minTimestamp = dataMap.values.flatten().minOfOrNull { it.timestamp } ?: 0L
        val series = pids.mapIndexed { index, pid ->
            val points = dataMap[pid].orEmpty().takeLast(LiveVisiblePoints)
            ChartSeriesUi(
                id = pid,
                label = pidByCode[PidUtility.toFullPid(pid)]?.let { it.shortName ?: it.name } ?: pid,
                color = ChartSeriesColors.getOrElse(index) { AppOrange },
                points = points.map { pt ->
                    ChartPointUi(
                        x = (pt.timestamp - minTimestamp).toFloat(),
                        y = pt.value
                    )
                }
            )
        }.filter { it.points.isNotEmpty() }

        val status = when {
            isActive && isConnected && series.isNotEmpty() -> ChartCardStatus.Ready
            !isConnected -> ChartCardStatus.NoConnection
            isActive -> ChartCardStatus.Waiting
            else -> ChartCardStatus.Stopped
        }

        return ChartCardUi(
            id = id,
            title = title,
            isActive = isActive,
            showStartButton = !isActive && isConnected,
            canOpenDetails = status == ChartCardStatus.Ready,
            status = status,
            series = series
        )
    }
}

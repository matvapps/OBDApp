package com.matvappstudio.brrrum.presentation.main.charts.detail

import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.db.app.dao.ObdChartDao
import com.matvappstudio.brrrum.data.db.app.entities.ObdChartEntity
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.local.session.ObdSessionManager
import com.matvappstudio.brrrum.domain.repository.IPidsRepo
import com.matvappstudio.brrrum.obd.ObdService
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import timber.log.Timber

class ChartsDetailViewModel(
    private val sessionManager: ObdSessionManager,
    private val chartDao: ObdChartDao,
    private val pidsRepo: IPidsRepo,
    private val prefsRepo: PrefsRepo
) : ViewModel() {

    private val disposables = CompositeDisposable()
    private val _pids = MutableStateFlow<List<PidObj>>(emptyList())
    val pids = _pids.asStateFlow()

    val charts: Flow<List<ObdChartEntity>> = chartDao.getAllCharts()
    val newPointFlow = sessionManager.newPointFlow

    val activeChartIds = MutableStateFlow<Set<Long>>(emptySet())
    val isConnected = ObdService.connectionFlow.map { it != null }

    init {
        loadPids()
        viewModelScope.launch {
            activeChartIds.value = prefsRepo.activeChartIds.mapNotNull { it.toLongOrNull() }.toSet()
            syncActivePidsWithService()
        }
    }

    private fun loadPids() {
        pidsRepo.getPids()
            .applySchedulers()
            .subscribe({ _pids.value = it }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun addChart(title: String, pids: List<String>) {
        viewModelScope.launch {
            chartDao.insertChart(ObdChartEntity(title = title, pids = pids))
        }
    }

    fun deleteChart(chart: ObdChartEntity) {
        viewModelScope.launch {
            stopCollection(chart.id)
            chartDao.deleteChart(chart)
        }
    }

    fun startCollection(chartId: Long) {
        viewModelScope.launch {
            val current = activeChartIds.value.toMutableSet()
            if (current.add(chartId)) {
                activeChartIds.value = current
                prefsRepo.activeChartIds = current.map { it.toString() }.toSet()
                syncActivePidsWithService()
            }
        }
    }

    fun stopCollection(chartId: Long) {
        viewModelScope.launch {
            val current = activeChartIds.value.toMutableSet()
            if (current.remove(chartId)) {
                activeChartIds.value = current
                prefsRepo.activeChartIds = current.map { it.toString() }.toSet()
                syncActivePidsWithService()
            }
        }
    }

    private suspend fun syncActivePidsWithService() {
        val allCharts = charts.first()
        val activePids = allCharts
            .filter { activeChartIds.value.contains(it.id) }
            .flatMap { it.pids }
            .distinct()

        val context = prefsRepo.context
        context.startService(Intent(context, ObdService::class.java).apply {
            action = ObdService.ACTION_UPDATE_CHART_PIDS
            putStringArrayListExtra(ObdService.EXTRA_PIDS, ArrayList(activePids))
        })
    }

    suspend fun getHistoryOnce(pid: String) = sessionManager.getHistoryPoints(pid)

    suspend fun getSessionHistoryPoints(sessionId: Long, pid: String): List<com.github.mikephil.charting.data.Entry> {
        return chartDao.getPointsForPidOnce(pid)
            .filter { it.sessionId == sessionId }
            .mapIndexed { index, point ->
                com.github.mikephil.charting.data.Entry(index.toFloat(), point.value)
            }
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

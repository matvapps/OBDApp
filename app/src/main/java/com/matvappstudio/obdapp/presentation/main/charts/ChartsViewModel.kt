package com.matvappstudio.obdapp.presentation.main.charts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.obdapp.data.db.app.dao.ObdChartDao
import com.matvappstudio.obdapp.data.db.app.entities.ObdChartEntity
import com.matvappstudio.obdapp.obd.models.PidObj
import com.matvappstudio.obdapp.domain.repository.IPidsRepo
import com.matvappstudio.obdapp.data.local.session.ObdSessionManager
import com.matvappstudio.obdapp.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class ChartsViewModel(
    private val sessionManager: ObdSessionManager,
    private val chartDao: ObdChartDao,
    private val pidsRepo: IPidsRepo
) : ViewModel() {

    private val disposables = CompositeDisposable()
    private val _pids = MutableStateFlow<List<PidObj>>(emptyList())
    val pids = _pids.asStateFlow()

    val charts: Flow<List<ObdChartEntity>> = chartDao.getAllCharts()
    val newPointFlow = sessionManager.newPointFlow

    init {
        loadPids()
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
            chartDao.deleteChart(chart)
        }
    }

    suspend fun getHistoryOnce(pid: String) = sessionManager.getHistoryPoints(pid)

    fun addMockPoint(pidCode: String, value: Float) {
        viewModelScope.launch {
            sessionManager.addDataPoint(pidCode, value)
        }
    }

    fun addMockData() {
        viewModelScope.launch {
            val pids1 = listOf("010C", "010D")
            val pids2 = listOf("0105")

            addChart("Engine RPM & Speed", pids1)
            addChart("Coolant Temp", pids2)

            repeat(100) {
                pids1.forEach { pid -> sessionManager.addDataPoint(pid, (2000..3000).random().toFloat()) }
                pids2.forEach { pid -> sessionManager.addDataPoint(pid, (80..100).random().toFloat()) }
            }
        }
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

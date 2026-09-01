package com.matvappstudio.brrrum.presentation.main.garage.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.db.app.dao.ObdChartDao
import com.matvappstudio.brrrum.data.db.app.dao.PidCount
import com.matvappstudio.brrrum.domain.repository.IPidsRepo
import com.matvappstudio.brrrum.obd.models.PidObj
import com.matvappstudio.brrrum.utils.RxExtensions.applySchedulers
import io.reactivex.disposables.CompositeDisposable
import io.reactivex.rxkotlin.addTo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class HistoryViewModel(
    private val chartDao: ObdChartDao,
    private val pidsRepo: IPidsRepo
) : ViewModel() {

    private val disposables = CompositeDisposable()
    private val _pids = MutableStateFlow<List<PidObj>>(emptyList())
    val pids = _pids.asStateFlow()

    init {
        loadPids()
    }

    private fun loadPids() {
        pidsRepo.getPids()
            .applySchedulers()
            .subscribe({ _pids.value = it }, { Timber.e(it) })
            .addTo(disposables)
    }

    fun getSessionsForCar(carId: Long) = chartDao.getSessionsWithCountsForCar(carId)

    fun getPointsForSessionAndPid(sessionId: Long, pid: String) = chartDao.getPointsForSessionAndPid(sessionId, pid)

    suspend fun getPidsInSession(sessionId: Long): List<PidCount> {
        return chartDao.getPidCountsInSession(sessionId)
    }

    fun deleteSession(sessionId: Long) {
        viewModelScope.launch {
            chartDao.deleteSession(sessionId)
            chartDao.deletePointsBySession(sessionId)
        }
    }

    override fun onCleared() {
        disposables.clear()
        super.onCleared()
    }
}

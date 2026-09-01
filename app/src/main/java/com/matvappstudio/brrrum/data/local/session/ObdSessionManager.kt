package com.matvappstudio.brrrum.data.local.session

import com.github.mikephil.charting.data.Entry
import com.matvappstudio.brrrum.data.db.app.dao.ObdChartDao
import com.matvappstudio.brrrum.data.db.app.entities.ObdDataPointEntity
import com.matvappstudio.brrrum.data.db.app.entities.ObdSessionEntity
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

class ObdSessionManager(
    private val chartDao: ObdChartDao,
    private val prefsRepo: PrefsRepo
) {

    private val _newPointFlow = MutableSharedFlow<ObdDataPointEntity>(replay = 1, extraBufferCapacity = 64)
    val newPointFlow = _newPointFlow.asSharedFlow()

    private val _activeChartIds = MutableStateFlow<Set<Long>>(emptySet())
    val activeChartIds = _activeChartIds.asStateFlow()

    private var currentSessionId: Long? = null
    private var currentCarId: Long = -1

    suspend fun checkAndPrepareSession() {
    }

    suspend fun startSession(carId: Long, connectionType: String) {
        Timber.d("Starting new session for car $carId via $connectionType")
        currentCarId = carId
        _activeChartIds.value = emptySet() // Clear active charts for new session
        val session = ObdSessionEntity(carId = carId, connectionType = connectionType)
        currentSessionId = chartDao.insertSession(session)
    }

    suspend fun endSession() {
        val sessionId = currentSessionId ?: return
        Timber.d("Ending session $sessionId")
        
        chartDao.endSession(sessionId)
        _activeChartIds.value = emptySet()
        
        if (!prefsRepo.isHistoryEnabled) {
            Timber.d("History disabled. Cleaning up temporary session data for $sessionId")
            chartDao.deletePointsBySession(sessionId)
            chartDao.deleteSession(sessionId)
        }
        
        currentSessionId = null
    }

    fun startChartCollection(chartId: Long) {
        val current = _activeChartIds.value.toMutableSet()
        if (current.add(chartId)) {
            _activeChartIds.value = current
        }
    }

    fun updateCarId(carId: Long) {
        currentCarId = carId
    }

    suspend fun addDataPoint(pid: String, value: Float, formatted: String? = null, raw: String? = null, forceSave: Boolean = false) {
        val sessionId = currentSessionId ?: return
        
        // We only save/emit if history is enabled OR there's an active chart for this PID (via forceSave)
        if (!prefsRepo.isHistoryEnabled && !forceSave) return

        val point = ObdDataPointEntity(
            sessionId = sessionId,
            carId = currentCarId,
            pid = pid,
            value = value,
            formattedValue = formatted,
            rawValue = raw
        )
        
        chartDao.insertPoint(point)
        _newPointFlow.emit(point)
    }

    suspend fun getHistoryPoints(pid: String): List<Entry> {
        val sessionId = currentSessionId ?: return emptyList()
        return chartDao.getPointsForPidOnce(pid).filter { it.sessionId == sessionId }.mapIndexed { index, point ->
            Entry(index.toFloat(), point.value)
        }
    }

    suspend fun clearSession() {
        chartDao.clearSessionData()
    }
}

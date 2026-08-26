package com.matvappstudio.obdapp.data.local.session

import com.github.mikephil.charting.data.Entry
import com.matvappstudio.obdapp.data.db.app.dao.ObdChartDao
import com.matvappstudio.obdapp.data.db.app.entities.ObdDataPointEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class ObdSessionManager(private val chartDao: ObdChartDao) {

    // private val SESSION_TIMEOUT = 30 * 60 * 1000 // 30 minutes
    
    private val _newPointFlow = MutableSharedFlow<ObdDataPointEntity>(replay = 1, extraBufferCapacity = 64)
    val newPointFlow = _newPointFlow.asSharedFlow()

    /**
     * Clears old data points on app start or service creation.
     */
    suspend fun checkAndPrepareSession() {
        // For now, we clear data on every cold start of the service/app
        chartDao.clearSessionData()
        
        /* 
        val lastTimestamp = chartDao.getLastTimestamp() ?: 0
        if (System.currentTimeMillis() - lastTimestamp > SESSION_TIMEOUT) {
            chartDao.clearSessionData()
        }
        */
    }

    suspend fun addDataPoint(pid: String, value: Float) {
        val point = ObdDataPointEntity(pid = pid, value = value)
        chartDao.insertPoint(point)
        _newPointFlow.emit(point)
    }

    suspend fun getHistoryPoints(pid: String): List<Entry> {
        return chartDao.getPointsForPidOnce(pid).mapIndexed { index, point ->
            Entry(index.toFloat(), point.value)
        }
    }

    suspend fun clearSession() {
        chartDao.clearSessionData()
    }
}

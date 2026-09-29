package com.matvappstudio.brrrum.domain.repository

import com.matvappstudio.brrrum.data.local.db.dao.HistoryDao
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.domain.model.TemporaryDataPointEntity
import com.matvappstudio.brrrum.domain.model.ObdSessionEntity
import com.matvappstudio.brrrum.domain.model.PidCount
import com.matvappstudio.brrrum.domain.model.SessionFaultEntity
import com.matvappstudio.brrrum.domain.model.SelfTestResultEntity
import com.matvappstudio.brrrum.obd.SelfTestResult
import com.matvappstudio.brrrum.obd.models.FaultStatus
import com.matvappstudio.brrrum.utils.PlatformUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HistoryRepository(
    private val historyDao: HistoryDao,
    private val prefsRepo: PrefsRepo
) {
    private var currentSessionId: Long? = null
    private var currentCarId: Long = -1

    fun getCurrentSessionId(): Long? = currentSessionId

    suspend fun startSession(carId: Long, connectionType: String) {
        currentCarId = carId
        val session = ObdSessionEntity(
            carId = carId,
            connectionType = connectionType,
            startTime = PlatformUtils.currentTimeMillis()
        )
        currentSessionId = historyDao.insertSession(session)
    }

    suspend fun endSession() {
        val sessionId = currentSessionId ?: return
        val endTime = PlatformUtils.currentTimeMillis()
        
        historyDao.endSession(sessionId, endTime)
        
        // Тимчасові точки сесії видаляємо ЗАВЖДИ
        historyDao.deleteTemporaryPointsBySession(sessionId)
        
        if (!prefsRepo.isHistoryEnabled) {
            historyDao.deletePointsBySession(sessionId)
            historyDao.deleteFaultsBySession(sessionId)
            historyDao.deleteSelfTestResultsBySession(sessionId)
            historyDao.deleteSession(sessionId)
        }
        
        currentSessionId = null
    }

    suspend fun addDataPoint(pid: String, value: Float, formatted: String? = null, raw: String? = null, forceSave: Boolean = false) {
        val sessionId = currentSessionId ?: return
        val timestamp = PlatformUtils.currentTimeMillis()

        // 1. ЗАВЖДИ записуємо в тимчасову таблицю для забезпечення поточної роботи графіків та аналітики
        val tempPoint = TemporaryDataPointEntity(
            sessionId = sessionId,
            carId = currentCarId,
            pid = pid,
            value = value,
            formattedValue = formatted,
            rawValue = raw,
            timestamp = timestamp
        )
        historyDao.insertTemporaryPoint(tempPoint)

        // 2. В основну історію пишемо ТІЛЬКИ якщо історія увімкнена користувачем
        if (prefsRepo.isHistoryEnabled) {
            val point = ObdDataPointEntity(
                sessionId = sessionId,
                carId = currentCarId,
                pid = pid,
                value = value,
                formattedValue = formatted,
                rawValue = raw,
                timestamp = timestamp
            )
            historyDao.insertPoint(point)
        }
    }

    suspend fun getSession(sessionId: Long): ObdSessionEntity? {
        return historyDao.getSession(sessionId)
    }

    fun getSessionsForCar(carId: Long): Flow<List<ObdSessionEntity>> {
        return historyDao.getSessionsForCar(carId)
    }

    fun hasAnyHistory(): Flow<Boolean> {
        return historyDao.getTotalSessionsWithDataCount().map { it > 0 }
    }

    fun getPointsForSessionAndPid(sessionId: Long, pid: String): Flow<List<ObdDataPointEntity>> {
        return historyDao.getPointsForSessionAndPid(sessionId, pid)
    }

    fun getTemporaryPointsForSessionAndPid(sessionId: Long, pid: String): Flow<List<TemporaryDataPointEntity>> {
        return historyDao.getTemporaryPointsForSessionAndPid(sessionId, pid)
    }

    fun getPidCountsForSession(sessionId: Long): Flow<List<PidCount>> {
        return historyDao.getPidCountsForSession(sessionId)
    }

    suspend fun addFault(code: String, status: FaultStatus = FaultStatus.CONFIRMED, freezeFrameData: Map<String, String>? = null) {
        val sessionId = currentSessionId ?: return
        if (!prefsRepo.isHistoryEnabled) return

        val existing = historyDao.getFault(sessionId, code)
        if (existing != null) {
            // Update if status changed or we got FF data
            if (existing.status != status || (freezeFrameData != null && existing.freezeFrameData == null)) {
                val finalFF = freezeFrameData ?: existing.freezeFrameData
                historyDao.updateFaultDetails(sessionId, code, status, finalFF)
            }
        } else {
            // New fault in this session
            val fault = SessionFaultEntity(
                sessionId = sessionId,
                code = code,
                status = status,
                timestamp = PlatformUtils.currentTimeMillis(),
                freezeFrameData = freezeFrameData
            )
            historyDao.insertFault(fault)
        }
    }

    fun getFaultsForSession(sessionId: Long): Flow<List<SessionFaultEntity>> {
        return historyDao.getFaultsForSession(sessionId)
    }

    suspend fun getFault(sessionId: Long, code: String): SessionFaultEntity? {
        return historyDao.getFault(sessionId, code)
    }

    suspend fun addSelfTestResults(results: List<SelfTestResult>) {
        val sessionId = currentSessionId ?: return
        if (!prefsRepo.isHistoryEnabled || results.isEmpty()) return
        historyDao.insertSelfTestResults(
            results.map {
                SelfTestResultEntity(
                    sessionId = sessionId,
                    testId = it.testId,
                    componentId = it.componentId,
                    measuredValue = it.measuredValue,
                    minimumValue = it.minimumValue,
                    maximumValue = it.maximumValue,
                    status = it.status.name,
                    rawRecord = it.rawRecord,
                    timestamp = PlatformUtils.currentTimeMillis()
                )
            }
        )
    }

    fun getSelfTestResultsForSession(sessionId: Long): Flow<List<SelfTestResultEntity>> {
        return historyDao.getSelfTestResultsForSession(sessionId)
    }

    suspend fun deleteSession(sessionId: Long) {
        historyDao.deletePointsBySession(sessionId)
        historyDao.deleteFaultsBySession(sessionId)
        historyDao.deleteSelfTestResultsBySession(sessionId)
        historyDao.deleteTemporaryPointsBySession(sessionId)
        historyDao.deleteSession(sessionId)
    }

    suspend fun clearAllTemporaryPoints() {
        historyDao.clearAllTemporaryPoints()
    }
}

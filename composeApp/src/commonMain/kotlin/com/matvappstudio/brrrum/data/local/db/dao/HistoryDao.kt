package com.matvappstudio.brrrum.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.matvappstudio.brrrum.domain.model.AnalysisDataPointEntity
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.domain.model.TemporaryDataPointEntity
import com.matvappstudio.brrrum.domain.model.ObdSessionEntity
import com.matvappstudio.brrrum.domain.model.PidCount
import com.matvappstudio.brrrum.domain.model.SessionFaultEntity
import com.matvappstudio.brrrum.domain.model.SelfTestResultEntity
import com.matvappstudio.brrrum.obd.models.FaultStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {
    @Insert
    suspend fun insertSession(session: ObdSessionEntity): Long

    @Update
    suspend fun updateSession(session: ObdSessionEntity)

    @Query("UPDATE obd_sessions SET endTime = :endTime WHERE id = :sessionId")
    suspend fun endSession(sessionId: Long, endTime: Long)

    @Insert
    suspend fun insertPoint(point: ObdDataPointEntity)

    @Query("SELECT * FROM obd_sessions WHERE id = :sessionId LIMIT 1")
    suspend fun getSession(sessionId: Long): ObdSessionEntity?

    @Query("""
        SELECT * FROM obd_sessions 
        WHERE carId = :carId 
        AND (
            EXISTS (SELECT 1 FROM obd_session_points WHERE sessionId = obd_sessions.id)
            OR EXISTS (SELECT 1 FROM obd_session_faults WHERE sessionId = obd_sessions.id)
            OR EXISTS (SELECT 1 FROM obd_session_self_tests WHERE sessionId = obd_sessions.id)
        )
        ORDER BY startTime DESC
    """)
    fun getSessionsForCar(carId: Long): Flow<List<ObdSessionEntity>>

    @Query("""
        SELECT COUNT(*) FROM obd_sessions 
        WHERE EXISTS (SELECT 1 FROM obd_session_points WHERE sessionId = obd_sessions.id)
        OR EXISTS (SELECT 1 FROM obd_session_faults WHERE sessionId = obd_sessions.id)
        OR EXISTS (SELECT 1 FROM obd_session_self_tests WHERE sessionId = obd_sessions.id)
    """)
    fun getTotalSessionsWithDataCount(): Flow<Int>

    @Query("SELECT * FROM obd_session_points WHERE sessionId = :sessionId AND pid = :pid ORDER BY timestamp ASC")
    fun getPointsForSessionAndPid(sessionId: Long, pid: String): Flow<List<ObdDataPointEntity>>

    @Query("SELECT * FROM obd_session_points WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getPointsForSession(sessionId: Long): Flow<List<ObdDataPointEntity>>

    @Query("SELECT pid, COUNT(*) as count FROM obd_session_points WHERE sessionId = :sessionId GROUP BY pid")
    fun getPidCountsForSession(sessionId: Long): Flow<List<PidCount>>

    @Insert
    suspend fun insertFault(fault: SessionFaultEntity)

    @Query("SELECT * FROM obd_session_faults WHERE sessionId = :sessionId AND code = :code LIMIT 1")
    suspend fun getFault(sessionId: Long, code: String): SessionFaultEntity?

    @Query("UPDATE obd_session_faults SET freezeFrameData = :data WHERE sessionId = :sessionId AND code = :code")
    suspend fun updateFaultFreezeFrame(sessionId: Long, code: String, data: Map<String, String>)

    @Query("UPDATE obd_session_faults SET status = :status, freezeFrameData = :data WHERE sessionId = :sessionId AND code = :code")
    suspend fun updateFaultDetails(sessionId: Long, code: String, status: FaultStatus, data: Map<String, String>?)

    @Query("SELECT * FROM obd_session_faults WHERE sessionId = :sessionId")
    fun getFaultsForSession(sessionId: Long): Flow<List<SessionFaultEntity>>

    @Insert
    suspend fun insertSelfTestResults(results: List<SelfTestResultEntity>)

    @Query("SELECT * FROM obd_session_self_tests WHERE sessionId = :sessionId ORDER BY timestamp ASC, testId ASC")
    fun getSelfTestResultsForSession(sessionId: Long): Flow<List<SelfTestResultEntity>>

    @Query("DELETE FROM obd_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("DELETE FROM obd_session_points WHERE sessionId = :sessionId")
    suspend fun deletePointsBySession(sessionId: Long)

    @Query("DELETE FROM obd_session_faults WHERE sessionId = :sessionId")
    suspend fun deleteFaultsBySession(sessionId: Long)

    @Query("DELETE FROM obd_session_self_tests WHERE sessionId = :sessionId")
    suspend fun deleteSelfTestResultsBySession(sessionId: Long)

    @Query("DELETE FROM obd_session_points")
    suspend fun clearAllPoints()

    // Temporary session points for live charts and session functionality
    @Insert
    suspend fun insertTemporaryPoint(point: TemporaryDataPointEntity)

    @Query("SELECT * FROM temporary_session_points WHERE sessionId = :sessionId AND pid = :pid ORDER BY timestamp ASC")
    fun getTemporaryPointsForSessionAndPid(sessionId: Long, pid: String): Flow<List<TemporaryDataPointEntity>>

    @Query("SELECT * FROM temporary_session_points WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getTemporaryPointsForSession(sessionId: Long): Flow<List<TemporaryDataPointEntity>>

    @Query("SELECT pid, COUNT(*) as count FROM temporary_session_points WHERE sessionId = :sessionId GROUP BY pid")
    fun getTemporaryPidCountsForSession(sessionId: Long): Flow<List<PidCount>>

    @Query("DELETE FROM temporary_session_points WHERE sessionId = :sessionId")
    suspend fun deleteTemporaryPointsBySession(sessionId: Long)

    @Query("DELETE FROM temporary_session_points")
    suspend fun clearAllTemporaryPoints()

    // Analysis Data
    @Insert
    suspend fun insertAnalysisPoint(point: AnalysisDataPointEntity)

    @Query("SELECT * FROM analysis_data_points WHERE analysisId = :analysisId ORDER BY timestamp ASC")
    suspend fun getPointsForAnalysis(analysisId: Long): List<AnalysisDataPointEntity>

    @Query("DELETE FROM analysis_data_points WHERE analysisId = :analysisId")
    suspend fun clearAnalysisData(analysisId: Long)
}

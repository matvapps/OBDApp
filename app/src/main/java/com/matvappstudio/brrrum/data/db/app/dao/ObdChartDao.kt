package com.matvappstudio.brrrum.data.db.app.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.Query
import com.matvappstudio.brrrum.data.db.app.entities.ObdChartEntity
import com.matvappstudio.brrrum.data.db.app.entities.ObdDataPointEntity
import com.matvappstudio.brrrum.data.db.app.entities.ObdSessionEntity
import kotlinx.coroutines.flow.Flow

data class ObdSessionWithCount(
    @Embedded val session: ObdSessionEntity,
    val pidsCount: Int
)

data class PidCount(
    val pid: String,
    val count: Int
)

@Dao
interface ObdChartDao {
    @Insert
    suspend fun insertChart(chart: ObdChartEntity)

    @Query("SELECT * FROM obd_charts")
    fun getAllCharts(): Flow<List<ObdChartEntity>>

    @Delete
    suspend fun deleteChart(chart: ObdChartEntity)

    @Insert
    suspend fun insertPoint(point: ObdDataPointEntity)

    @Insert
    suspend fun insertSession(session: ObdSessionEntity): Long

    @Query("UPDATE obd_sessions SET endTime = :endTime WHERE id = :sessionId")
    suspend fun endSession(sessionId: Long, endTime: Long = System.currentTimeMillis())

    @Query("SELECT * FROM obd_sessions WHERE carId = :carId ORDER BY startTime DESC")
    fun getSessionsForCar(carId: Long): Flow<List<ObdSessionEntity>>

    @Query("""
        SELECT s.*, COUNT(DISTINCT p.pid) as pidsCount 
        FROM obd_sessions s 
        INNER JOIN obd_session_points p ON s.id = p.sessionId 
        WHERE s.carId = :carId 
        AND p.pid NOT IN ('0100', '0120', '0140', '0160', '0180', '01A0', '01C0')
        GROUP BY s.id 
        ORDER BY s.startTime DESC
    """)
    fun getSessionsWithCountsForCar(carId: Long): Flow<List<ObdSessionWithCount>>

    @Query("SELECT * FROM obd_session_points WHERE sessionId = :sessionId AND pid = :pid ORDER BY timestamp ASC")
    fun getPointsForSessionAndPid(sessionId: Long, pid: String): Flow<List<ObdDataPointEntity>>

    @Query("SELECT * FROM obd_session_points WHERE pid = :pid ORDER BY timestamp ASC")
    suspend fun getPointsForPidOnce(pid: String): List<ObdDataPointEntity>

    @Query("SELECT * FROM obd_session_points WHERE pid = :pid ORDER BY timestamp ASC")
    fun getPointsForPid(pid: String): Flow<List<ObdDataPointEntity>>

    @Query("SELECT DISTINCT pid FROM obd_session_points WHERE sessionId = :sessionId")
    suspend fun getPidsInSession(sessionId: Long): List<String>

    @Query("""
        SELECT pid, COUNT(*) as count 
        FROM obd_session_points 
        WHERE sessionId = :sessionId 
        AND pid NOT IN ('0100', '0120', '0140', '0160', '0180', '01A0', '01C0')
        GROUP BY pid
    """)
    suspend fun getPidCountsInSession(sessionId: Long): List<PidCount>

    @Query("SELECT MAX(timestamp) FROM obd_session_points")
    suspend fun getLastTimestamp(): Long?

    @Query("DELETE FROM obd_session_points WHERE sessionId = :sessionId")
    suspend fun deletePointsBySession(sessionId: Long)

    @Query("DELETE FROM obd_session_points")
    suspend fun clearAllPoints()

    @Query("DELETE FROM obd_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("DELETE FROM obd_session_points")
    suspend fun clearSessionData()
}

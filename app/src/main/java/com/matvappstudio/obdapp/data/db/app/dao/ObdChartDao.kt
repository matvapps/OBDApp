package com.matvappstudio.obdapp.data.db.app.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.matvappstudio.obdapp.data.db.app.entities.ObdChartEntity
import com.matvappstudio.obdapp.data.db.app.entities.ObdDataPointEntity
import kotlinx.coroutines.flow.Flow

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

    @Query("SELECT * FROM obd_session_points WHERE pid = :pid ORDER BY timestamp ASC")
    suspend fun getPointsForPidOnce(pid: String): List<ObdDataPointEntity>

    @Query("SELECT * FROM obd_session_points WHERE pid = :pid ORDER BY timestamp ASC")
    fun getPointsForPid(pid: String): Flow<List<ObdDataPointEntity>>

    @Query("SELECT MAX(timestamp) FROM obd_session_points")
    suspend fun getLastTimestamp(): Long?

    @Query("DELETE FROM obd_session_points")
    suspend fun clearSessionData()
}

package com.matvappstudio.brrrum.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.matvappstudio.brrrum.domain.model.ObdChartEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ObdChartDao {
    @Query("SELECT * FROM obd_charts")
    fun getAllCharts(): Flow<List<ObdChartEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChart(chart: ObdChartEntity): Long

    @Delete
    suspend fun deleteChart(chart: ObdChartEntity)

    @Query("DELETE FROM obd_charts WHERE id = :id")
    suspend fun deleteChartById(id: Long)

    @Query("SELECT * FROM obd_charts WHERE id = :id")
    suspend fun getChartById(id: Long): ObdChartEntity?
}

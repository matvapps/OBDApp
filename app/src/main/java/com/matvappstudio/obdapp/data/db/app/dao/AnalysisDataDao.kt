package com.matvappstudio.obdapp.data.db.app.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.matvappstudio.obdapp.data.db.app.entities.AnalysisDataPointEntity

@Dao
interface AnalysisDataDao {
    @Insert
    suspend fun insert(point: AnalysisDataPointEntity)

    @Query("SELECT * FROM analysis_data_points WHERE analysisId = :analysisId ORDER BY timestamp ASC")
    suspend fun getPointsForAnalysis(analysisId: Long): List<AnalysisDataPointEntity>

    @Query("DELETE FROM analysis_data_points WHERE analysisId = :analysisId")
    suspend fun clearAnalysisData(analysisId: Long)
}

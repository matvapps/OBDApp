package com.matvappstudio.brrrum.data.db.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "analysis_data_points")
data class AnalysisDataPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val analysisId: Long,
    val pid: String,
    val value: String,
    val timestamp: Long = System.currentTimeMillis()
)

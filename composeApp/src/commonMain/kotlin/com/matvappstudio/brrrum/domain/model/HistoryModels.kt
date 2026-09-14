package com.matvappstudio.brrrum.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

import com.matvappstudio.brrrum.obd.models.FaultStatus

@Entity(tableName = "obd_charts")
@Serializable
data class ObdChartEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val pids: List<String>
)

@Entity(tableName = "obd_sessions")
@Serializable
data class ObdSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val carId: Long,
    val startTime: Long = 0, // Will be set in repo
    var endTime: Long? = null,
    val connectionType: String
)

@Entity(tableName = "obd_session_points")
@Serializable
data class ObdDataPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val carId: Long,
    val pid: String,
    val value: Float,
    val formattedValue: String? = null,
    val rawValue: String? = null,
    val timestamp: Long = 0 // Will be set in repo
)

@Entity(tableName = "temporary_session_points")
@Serializable
data class TemporaryDataPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val carId: Long,
    val pid: String,
    val value: Float,
    val formattedValue: String? = null,
    val rawValue: String? = null,
    val timestamp: Long = 0
)

@Entity(tableName = "analysis_data_points")
@Serializable
data class AnalysisDataPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val analysisId: Long,
    val pid: String,
    val value: String,
    val timestamp: Long = 0 // Will be set in repo
)

@Entity(tableName = "obd_session_faults")
@Serializable
data class SessionFaultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val code: String,
    val status: FaultStatus = FaultStatus.CONFIRMED,
    val timestamp: Long = 0,
    val freezeFrameData: Map<String, String>? = null
)

@Entity(tableName = "obd_session_self_tests")
@Serializable
data class SelfTestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val testId: Int,
    val componentId: Int,
    val measuredValue: Int,
    val minimumValue: Int,
    val maximumValue: Int,
    val status: String,
    val rawRecord: String,
    val timestamp: Long = 0
)

@Serializable
data class PidCount(
    val pid: String,
    val count: Int
)

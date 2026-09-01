package com.matvappstudio.brrrum.data.db.app.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatStepId

@Entity(tableName = "obd_charts")
data class ObdChartEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val pids: List<String>
)

@Entity(tableName = "obd_sessions")
data class ObdSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val carId: Long,
    val startTime: Long = System.currentTimeMillis(),
    var endTime: Long? = null,
    val connectionType: String
)

@Entity(tableName = "obd_session_points")
data class ObdDataPointEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val carId: Long,
    val pid: String,
    val value: Float,
    val formattedValue: String? = null,
    val rawValue: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

class ChartTypeConverters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.let { gson.toJson(it) }
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.let {
            val listType = object : TypeToken<List<String>>() {}.type
            gson.fromJson(it, listType)
        }
    }

    @TypeConverter
    fun fromAnalysisWorkflow(value: AnalysisWorkflow?): String? {
        return value?.name
    }

    @TypeConverter
    fun toAnalysisWorkflow(value: String?): AnalysisWorkflow? {
        return value?.let { AnalysisWorkflow.valueOf(it) }
    }

    @TypeConverter
    fun fromChatStepId(value: ChatStepId?): String? {
        return value?.name
    }

    @TypeConverter
    fun fromDeviceType(value: DeviceType?): String? {
        return value?.name
    }

    @TypeConverter
    fun toDeviceType(value: String?): DeviceType? {
        return value?.let { DeviceType.valueOf(it) }
    }

    @TypeConverter
    fun toChatStepId(value: String?): ChatStepId? {
        return value?.let {
            try {
                ChatStepId.valueOf(it)
            } catch (e: IllegalArgumentException) {
                // Handle migration from old string-based IDs
                when (it) {
                    "start" -> ChatStepId.LIST_ANALYSIS
                    "analysis_time" -> ChatStepId.ANALYSIS_DURATION
                    "dtc_fetching" -> ChatStepId.DTC_FETCHING
                    "input_data_selection" -> ChatStepId.INPUT_DATA_SELECTION
                    "dtc_selection" -> ChatStepId.DTC_SELECTION
                    "interrupted_analysis" -> ChatStepId.INTERRUPTED_ANALYSIS
                    else -> ChatStepId.LIST_ANALYSIS // Default fallback
                }
            }
        }
    }
}

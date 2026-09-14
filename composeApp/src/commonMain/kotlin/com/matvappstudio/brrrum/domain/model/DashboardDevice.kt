package com.matvappstudio.brrrum.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.matvappstudio.brrrum.dashboarddevices.base.DeviceType
import kotlinx.serialization.Serializable

@Entity(tableName = "dashboard_device_table")
@Serializable
data class DashboardDevice(
    @PrimaryKey val id: Long,
    val title: String,
    val height: Int,
    val width: Int,
    val positionX: Int,
    val positionY: Int,
    val deviceType: DeviceType,
    val pageNum: Int,
    val deviceId: String,
    val unit: String
)

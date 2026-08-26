package com.matvappstudio.obdapp.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.matvappstudio.obdapp.dashboarddevices.base.DeviceType

@Entity(tableName = "dashboard_device_table")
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
package com.matvappstudio.obdapp.data.db.app

import androidx.room.Database
import androidx.room.RoomDatabase
import com.matvappstudio.obdapp.data.db.app.dao.DashboardDeviceDao
import com.matvappstudio.obdapp.models.DashboardDevice

@Database(entities = [DashboardDevice::class], version = 1)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dashboardDeviceDao(): DashboardDeviceDao
}
package com.matvappstudio.brrrum.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.matvappstudio.brrrum.data.db.app.kmp.dao.CarDao
import com.matvappstudio.brrrum.data.db.app.kmp.dao.DashboardDeviceDao
import com.matvappstudio.brrrum.data.db.app.kmp.dao.FaultsDao
import com.matvappstudio.brrrum.data.local.db.dao.ChatDao
import com.matvappstudio.brrrum.data.local.db.dao.HistoryDao
import com.matvappstudio.brrrum.data.local.db.dao.ObdChartDao
import com.matvappstudio.brrrum.domain.model.AnalysisDataPointEntity
import com.matvappstudio.brrrum.domain.model.CarEntity
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.DashboardDevice
import com.matvappstudio.brrrum.domain.model.ObdChartEntity
import com.matvappstudio.brrrum.domain.model.ObdDataPointEntity
import com.matvappstudio.brrrum.domain.model.ObdSessionEntity
import com.matvappstudio.brrrum.domain.model.SelfTestResultEntity
import com.matvappstudio.brrrum.domain.model.SessionFaultEntity
import com.matvappstudio.brrrum.domain.model.TemporaryDataPointEntity
import com.matvappstudio.brrrum.obd.models.Fault

@Database(
    entities = [
        CarEntity::class, 
        DashboardDevice::class, 
        Fault::class, 
        ChatMessage::class,
        ObdSessionEntity::class,
        ObdDataPointEntity::class,
        ObdChartEntity::class,
        AnalysisDataPointEntity::class,
        SessionFaultEntity::class,
        SelfTestResultEntity::class,
        TemporaryDataPointEntity::class
    ], 
    version = 29
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun carDao(): CarDao
    abstract fun dashboardDeviceDao(): DashboardDeviceDao
    abstract fun faultsDao(): FaultsDao
    abstract fun chatDao(): ChatDao
    abstract fun historyDao(): HistoryDao
    abstract fun obdChartDao(): ObdChartDao
}

interface DBFactory {
    fun create(): AppDatabase
}

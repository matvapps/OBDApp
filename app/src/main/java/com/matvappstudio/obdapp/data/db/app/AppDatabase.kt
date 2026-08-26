package com.matvappstudio.obdapp.data.db.app

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.matvappstudio.obdapp.data.db.app.dao.AnalysisDataDao
import com.matvappstudio.obdapp.data.db.app.dao.CarDao
import com.matvappstudio.obdapp.data.db.app.dao.ChatDao
import com.matvappstudio.obdapp.data.db.app.dao.DashboardDeviceDao
import com.matvappstudio.obdapp.data.db.app.dao.ObdChartDao
import com.matvappstudio.obdapp.data.db.app.entities.AnalysisDataPointEntity
import com.matvappstudio.obdapp.data.db.app.entities.CarEntity
import com.matvappstudio.obdapp.data.db.app.entities.ChartTypeConverters
import com.matvappstudio.obdapp.data.db.app.entities.ChatMessage
import com.matvappstudio.obdapp.data.db.app.entities.ObdChartEntity
import com.matvappstudio.obdapp.data.db.app.entities.ObdDataPointEntity
import com.matvappstudio.obdapp.domain.model.DashboardDevice

@Database(entities = [DashboardDevice::class, ObdChartEntity::class, ObdDataPointEntity::class, CarEntity::class, ChatMessage::class, AnalysisDataPointEntity::class], version = 16)
@TypeConverters(ChartTypeConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun dashboardDeviceDao(): DashboardDeviceDao
    abstract fun obdChartDao(): ObdChartDao
    abstract fun carDao(): CarDao
    abstract fun chatDao(): ChatDao
    abstract fun analysisDataDao(): AnalysisDataDao

    companion object {
        val MIGRATION_11_12 = object : Migration(11, 12) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN resId INTEGER")
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN formatArgs TEXT")
            }
        }

        val MIGRATION_12_13 = object : Migration(12, 13) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN remainingTime INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_13_14 = object : Migration(13, 14) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE cars_table ADD COLUMN initString TEXT")
            }
        }

        val MIGRATION_14_15 = object : Migration(14, 15) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE cars_table ADD COLUMN isProfessionalMode INTEGER NOT NULL DEFAULT 0")
            }
        }

        val MIGRATION_15_16 = object : Migration(15, 16) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE cars_table ADD COLUMN carColor INTEGER NOT NULL DEFAULT -1")
            }
        }
    }
}

package com.matvappstudio.brrrum.data.db.app

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.matvappstudio.brrrum.data.db.app.dao.AnalysisDataDao
import com.matvappstudio.brrrum.data.db.app.dao.CarDao
import com.matvappstudio.brrrum.data.db.app.dao.ChatDao
import com.matvappstudio.brrrum.data.db.app.dao.DashboardDeviceDao
import com.matvappstudio.brrrum.data.db.app.dao.ObdChartDao
import com.matvappstudio.brrrum.data.db.app.entities.AnalysisDataPointEntity
import com.matvappstudio.brrrum.data.db.app.entities.CarEntity
import com.matvappstudio.brrrum.data.db.app.entities.ChartTypeConverters
import com.matvappstudio.brrrum.data.db.app.entities.ChatMessage
import com.matvappstudio.brrrum.data.db.app.entities.ObdChartEntity
import com.matvappstudio.brrrum.data.db.app.entities.ObdDataPointEntity
import com.matvappstudio.brrrum.data.db.app.entities.ObdSessionEntity
import com.matvappstudio.brrrum.domain.model.DashboardDevice

@Database(entities = [DashboardDevice::class, ObdChartEntity::class, ObdDataPointEntity::class, ObdSessionEntity::class, CarEntity::class, ChatMessage::class, AnalysisDataPointEntity::class], version = 20)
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

        val MIGRATION_16_17 = object : Migration(16, 17) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Create obd_sessions table
                database.execSQL("CREATE TABLE IF NOT EXISTS `obd_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `carId` INTEGER NOT NULL, `startTime` INTEGER NOT NULL, `endTime` INTEGER, `connectionType` TEXT NOT NULL)")

                // Recreate obd_session_points to add sessionId and carId
                database.execSQL("CREATE TABLE IF NOT EXISTS `obd_session_points_new` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, `carId` INTEGER NOT NULL, `pid` TEXT NOT NULL, `value` REAL NOT NULL, `timestamp` INTEGER NOT NULL)")

                // We drop old data because it doesn't have session/car associations
                database.execSQL("DROP TABLE `obd_session_points`")
                database.execSQL("ALTER TABLE `obd_session_points_new` RENAME TO `obd_session_points`")
            }
        }

        val MIGRATION_17_18 = object : Migration(17, 18) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE obd_session_points ADD COLUMN formattedValue TEXT")
            }
        }

        val MIGRATION_18_19 = object : Migration(18, 19) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE obd_session_points ADD COLUMN rawValue TEXT")
            }
        }

        val MIGRATION_19_20 = object : Migration(19, 20) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE chat_messages ADD COLUMN carName TEXT")
            }
        }
    }
}

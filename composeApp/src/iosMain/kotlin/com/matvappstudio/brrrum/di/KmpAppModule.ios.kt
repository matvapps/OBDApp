package com.matvappstudio.brrrum.di

import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.matvappstudio.brrrum.data.local.db.AppDatabase
import com.matvappstudio.brrrum.data.local.db.ObdDatabase
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.remote.api.ApiKeyProvider
import com.matvappstudio.brrrum.data.remote.api.DefaultApiKeyProvider
import com.matvappstudio.brrrum.obd.ConnectionState
import com.matvappstudio.brrrum.obd.ObdTransport
import com.russhwolf.multiplatform.settings.NSUserDefaultsSettings
import com.russhwolf.multiplatform.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.core.module.Module
import org.koin.dsl.module
import platform.Foundation.NSUserDefaults
import com.matvappstudio.brrrum.utils.FileUtils
import brrrum.composeapp.generated.resources.Res
import org.jetbrains.compose.resources.ExperimentalResourceApi
import kotlinx.coroutines.runBlocking

import com.matvappstudio.brrrum.presentation.features.ai_agent.AnalysisLauncher
import com.matvappstudio.brrrum.presentation.features.ai_agent.AnalysisProgressReporter
import com.matvappstudio.brrrum.presentation.features.ai_agent.IosAnalysisProgressReporter
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow

class IosObdTransport : ObdTransport {
    override val connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Idle).asStateFlow()
    override suspend fun connect(address: String?) = false
    override suspend fun disconnect() {}
    override suspend fun write(command: String) = false
    override suspend fun read(): String? = null
    override fun isConnected() = false
}

class IosAnalysisLauncher : AnalysisLauncher {
    override fun executeAnalysis(
        messageId: Long, 
        workflow: AnalysisWorkflow, 
        selectedIds: List<String>?, 
        duration: Long,
        sessionId: Long?
    ) {}
    override fun stopAnalysis(messageId: Long) {}
}

actual fun platformModule(): Module = module {
    single<ApiKeyProvider> { DefaultApiKeyProvider("AQ.Ab8RN6LglWncnkLPDiwmRPNq0Pn6n8FjFdbaEqqPBJ0dGRNwdQ") }
    single<ObdTransport> { IosObdTransport() }
    single<AnalysisProgressReporter> { IosAnalysisProgressReporter() }
    
    single<Settings> { NSUserDefaultsSettings(NSUserDefaults.standardUserDefaults) }
    
    single { PrefsRepo(get()) }
    
    single {
        val path = FileUtils.getDatabasePath("app_kmp.db")
        val selfTestsMigration = Migration(26, 27) { connection ->
            connection.execSQL(
                "CREATE TABLE IF NOT EXISTS `obd_session_self_tests` " +
                    "(`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `sessionId` INTEGER NOT NULL, " +
                    "`testId` INTEGER NOT NULL, `componentId` INTEGER NOT NULL, `measuredValue` INTEGER NOT NULL, " +
                    "`minimumValue` INTEGER NOT NULL, `maximumValue` INTEGER NOT NULL, `status` TEXT NOT NULL, " +
                    "`rawRecord` TEXT NOT NULL, `timestamp` INTEGER NOT NULL)"
            )
        }
        val analysisSessionMigration = object : Migration(28, 29) {
            override fun migrate(connection: SQLiteConnection) {
                connection.execSQL("ALTER TABLE chat_messages ADD COLUMN analysisSessionId INTEGER NOT NULL DEFAULT 0")
            }
        }
        Room.databaseBuilder<AppDatabase>(
            name = path
        ).setDriver(BundledSQLiteDriver())
         .addMigrations(selfTestsMigration, analysisSessionMigration)
         .fallbackToDestructiveMigration(true)
         .build()
    }
    
    @OptIn(ExperimentalResourceApi::class)
    single {
        val dbName = "obd_kmp.db"
        val path = FileUtils.getDatabasePath(dbName)
        if (!FileUtils.exists(path)) {
            runBlocking {
                try {
                    val bytes = Res.readBytes("files/databases/obd.db")
                    FileUtils.writeBytes(path, bytes)
                } catch (e: Exception) {
                    println("Error copying database: ${e.message}")
                }
            }
        }
        Room.databaseBuilder<ObdDatabase>(
            name = path
        ).setDriver(BundledSQLiteDriver())
         .build()
    }
    
    single { get<ObdDatabase>().troubleCodesDao() }
    
    single { get<AppDatabase>().carDao() }
    single { get<AppDatabase>().dashboardDeviceDao() }
    single { get<AppDatabase>().faultsDao() }
    single { get<AppDatabase>().chatDao() }
    single { get<AppDatabase>().historyDao() }
    single { get<AppDatabase>().obdChartDao() }
}

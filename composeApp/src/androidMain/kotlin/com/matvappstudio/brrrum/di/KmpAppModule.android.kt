package com.matvappstudio.brrrum.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import brrrum.composeapp.generated.resources.Res
import com.matvappstudio.brrrum.data.local.db.AppDatabase
import com.matvappstudio.brrrum.data.local.db.ObdDatabase
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.remote.api.ApiKeyProvider
import com.matvappstudio.brrrum.data.remote.api.FirebaseApiKeyProvider
import com.matvappstudio.brrrum.data.remote.firestore.FirestoreDataSource
import com.matvappstudio.brrrum.data.remote.firestore.RemoteTokenDataSource
import com.matvappstudio.brrrum.data.repository.FirebaseAuthRepository
import com.matvappstudio.brrrum.domain.repository.AuthRepository
import com.matvappstudio.brrrum.obd.AndroidDeviceScanner
import com.matvappstudio.brrrum.obd.AndroidObdTransport
import com.matvappstudio.brrrum.obd.DeviceScanner
import com.matvappstudio.brrrum.obd.ObdTransport
import com.matvappstudio.brrrum.presentation.components.ads.AndroidPlatformAdProvider
import com.matvappstudio.brrrum.presentation.components.ads.PlatformAdProvider
import com.matvappstudio.brrrum.presentation.components.billing.AndroidBillingProvider
import com.matvappstudio.brrrum.presentation.components.billing.BillingManager
import com.matvappstudio.brrrum.presentation.components.billing.BillingProvider
import com.matvappstudio.brrrum.presentation.features.ai_agent.AnalysisProgressReporter
import com.matvappstudio.brrrum.presentation.features.ai_agent.AndroidAnalysisProgressReporter
import com.matvappstudio.brrrum.utils.FileUtils
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings
import kotlinx.coroutines.runBlocking
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.koin.core.module.Module
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single<ApiKeyProvider> { FirebaseApiKeyProvider() }
    single<AuthRepository> { FirebaseAuthRepository() }
    single<RemoteTokenDataSource> { FirestoreDataSource() }
    single<PlatformAdProvider> { AndroidPlatformAdProvider(get()) }
    single { BillingManager(get(), get(), get()) }
    single<BillingProvider> { AndroidBillingProvider(get()) }
    single<DeviceScanner> { AndroidDeviceScanner(get()) }
    single<ObdTransport> { AndroidObdTransport(get()) }
    single<AnalysisProgressReporter> { AndroidAnalysisProgressReporter(get(), get()) }
    
    single<Settings> { 
        SharedPreferencesSettings(
            get<Context>().getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
        )
    }
    
    single { PrefsRepo(get()) }
    
    single {
        val dbFile = get<Context>().getDatabasePath("app_kmp.db")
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
            context = get<Context>(),
            name = dbFile.absolutePath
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
                    e.printStackTrace()
                }
            }
        }
        Room.databaseBuilder<ObdDatabase>(
            context = get<Context>(),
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

package com.matvappstudio.brrrum.di

import androidx.room.Room
import androidx.work.WorkManager
import com.matvappstudio.brrrum.BuildConfig
import com.matvappstudio.brrrum.data.db.app.AppDatabase
import com.matvappstudio.brrrum.data.db.obd.ObdDatabase
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.local.session.ObdSessionManager
import com.matvappstudio.brrrum.data.remote.api.GeminiRepo
import com.matvappstudio.brrrum.data.repository.CarsRepo
import com.matvappstudio.brrrum.data.repository.DashboardDeviceRepo
import com.matvappstudio.brrrum.data.repository.FaultsRepo
import com.matvappstudio.brrrum.data.repository.PidsRepo
import com.matvappstudio.brrrum.data.util.ResourceManager
import com.matvappstudio.brrrum.domain.repository.ICarsRepo
import com.matvappstudio.brrrum.domain.repository.IDashboardDeviceRepo
import com.matvappstudio.brrrum.domain.repository.IFaultsRepo
import com.matvappstudio.brrrum.domain.repository.IPidsRepo
import com.matvappstudio.brrrum.domain.util.IResourceManager
import com.matvappstudio.brrrum.obd.OBDReader
import com.matvappstudio.brrrum.presentation.aiagent.AiAgentViewModel
import com.matvappstudio.brrrum.presentation.aiagent.AiDecisionTree
import com.matvappstudio.brrrum.presentation.connect.connection.ConnectionViewModel
import com.matvappstudio.brrrum.presentation.diagnostic.fault_list.FaultListViewModel
import com.matvappstudio.brrrum.presentation.main.MainViewModel
import com.matvappstudio.brrrum.presentation.main.charts.ChartLiveViewModel
import com.matvappstudio.brrrum.presentation.main.charts.detail.ChartsDetailViewModel
import com.matvappstudio.brrrum.presentation.main.garage.MyGarageViewModel
import com.matvappstudio.brrrum.presentation.main.garage.history.HistoryViewModel
import com.matvappstudio.brrrum.presentation.main.home.HomeViewModel
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.garage.GarageViewModel
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.garage.add_car.AddCarViewModel
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings.SettingsViewModel
import com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings.pid_sets.PidSetsViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single { PrefsRepo(get()) }
    single { 
        Room.databaseBuilder(get(), AppDatabase::class.java, "app_db")
            .addMigrations(
                AppDatabase.MIGRATION_11_12, 
                AppDatabase.MIGRATION_12_13,
                AppDatabase.MIGRATION_13_14,
                AppDatabase.MIGRATION_14_15,
                AppDatabase.MIGRATION_15_16,
                AppDatabase.MIGRATION_16_17,
                AppDatabase.MIGRATION_17_18,
                AppDatabase.MIGRATION_18_19,
                AppDatabase.MIGRATION_19_20
            )
            .build() 
    }
    single { get<AppDatabase>().dashboardDeviceDao() }
    single { get<AppDatabase>().obdChartDao() }
    single { get<AppDatabase>().carDao() }
    single { get<AppDatabase>().chatDao() }
    single { get<AppDatabase>().analysisDataDao() }

    single { ObdSessionManager(get(), get()) }
    single { GeminiRepo(BuildConfig.GEMINI_API_KEY) }


    single {
        Room.databaseBuilder(get(), ObdDatabase::class.java, "obd.db")
            .createFromAsset("databases/obd.db").build()
    }
    single { get<ObdDatabase>().troubleCodesDao() }


    single<IDashboardDeviceRepo> { DashboardDeviceRepo(get()) }
    single<IFaultsRepo> { FaultsRepo(get()) }
    single<IPidsRepo> { PidsRepo(get(), get(), get()) }
    single<ICarsRepo> { CarsRepo(get()) }


    single { OBDReader(get()) }
    single { WorkManager.getInstance(get()) }
    single<IResourceManager> { ResourceManager(get(), get()) }
    single { AiDecisionTree(get()) }

    viewModel { MainViewModel(get(), get(), get(), get(), get(), get()) }
    viewModel { FaultListViewModel(get(), get()) }
    viewModel { ConnectionViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get()) }
    viewModel { ChartLiveViewModel(get(), get(), get(), get()) }
    viewModel { ChartsDetailViewModel(get(), get(), get(), get()) }
    viewModel { MyGarageViewModel(get(), get(), get()) }
    viewModel { AiAgentViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { HistoryViewModel(get(), get()) }

//    compose
    viewModel { SettingsViewModel(get()) }
    viewModel { GarageViewModel(get(), get(), get()) }
    viewModel { AddCarViewModel(get(), get(), get()) }
    viewModel { PidSetsViewModel(get()) }
}

package com.matvappstudio.obdapp.di

import androidx.room.Room
import androidx.work.WorkManager
import com.matvappstudio.obdapp.BuildConfig
import com.matvappstudio.obdapp.data.db.app.AppDatabase
import com.matvappstudio.obdapp.data.db.obd.ObdDatabase
import com.matvappstudio.obdapp.obd.OBDReader
import com.matvappstudio.obdapp.presentation.aiagent.AiAgentViewModel
import com.matvappstudio.obdapp.presentation.aiagent.AiDecisionTree
import com.matvappstudio.obdapp.presentation.connect.connection.ConnectionViewModel
import com.matvappstudio.obdapp.presentation.diagnostic.fault_list.FaultListViewModel
import com.matvappstudio.obdapp.presentation.main.MainViewModel
import com.matvappstudio.obdapp.presentation.main.charts.ChartsViewModel
import com.matvappstudio.obdapp.presentation.main.garage.MyGarageViewModel
import com.matvappstudio.obdapp.presentation.main.home.HomeViewModel
import com.matvappstudio.obdapp.data.local.prefs.PrefsRepo
import com.matvappstudio.obdapp.data.local.session.ObdSessionManager
import com.matvappstudio.obdapp.data.remote.api.GeminiRepo
import com.matvappstudio.obdapp.data.repository.CarsRepo
import com.matvappstudio.obdapp.data.repository.DashboardDeviceRepo
import com.matvappstudio.obdapp.data.repository.FaultsRepo
import com.matvappstudio.obdapp.data.repository.PidsRepo
import com.matvappstudio.obdapp.data.util.ResourceManager
import com.matvappstudio.obdapp.domain.repository.ICarsRepo
import com.matvappstudio.obdapp.domain.repository.IDashboardDeviceRepo
import com.matvappstudio.obdapp.domain.repository.IFaultsRepo
import com.matvappstudio.obdapp.domain.repository.IPidsRepo
import com.matvappstudio.obdapp.domain.util.IResourceManager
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
                AppDatabase.MIGRATION_15_16
            )
            .build() 
    }
    single { get<AppDatabase>().dashboardDeviceDao() }
    single { get<AppDatabase>().obdChartDao() }
    single { get<AppDatabase>().carDao() }
    single { get<AppDatabase>().chatDao() }
    single { get<AppDatabase>().analysisDataDao() }

    single { ObdSessionManager(get()) }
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

    viewModel { MainViewModel(get(), get(), get(), get()) }
    viewModel { FaultListViewModel(get(), get()) }
    viewModel { ConnectionViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get()) }
    viewModel { ChartsViewModel(get(), get(), get()) }
    viewModel { MyGarageViewModel(get(), get(), get()) }
    viewModel { AiAgentViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get()) }
}

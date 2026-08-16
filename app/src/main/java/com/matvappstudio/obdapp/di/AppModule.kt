package com.matvappstudio.obdapp.di

import androidx.room.Room
import com.matvappstudio.obdapp.data.db.app.AppDatabase
import com.matvappstudio.obdapp.data.db.obd.ObdDatabase
import com.matvappstudio.obdapp.obd.OBDReader
import com.matvappstudio.obdapp.presentation.connect.connection.ConnectionViewModel
import com.matvappstudio.obdapp.presentation.diagnostic.fault_list.FaultListViewModel
import com.matvappstudio.obdapp.presentation.main.MainViewModel
import com.matvappstudio.obdapp.presentation.main.home.HomeViewModel
import com.matvappstudio.obdapp.repo.dashboard_device.DashboardDeviceRepo
import com.matvappstudio.obdapp.repo.dashboard_device.IDashboardDeviceRepo
import com.matvappstudio.obdapp.repo.faults.FaultsRepo
import com.matvappstudio.obdapp.repo.faults.IFaultsRepo
import com.matvappstudio.obdapp.repo.pids.IPidsRepo
import com.matvappstudio.obdapp.repo.pids.PidsRepo
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val appModule = module {

    single { Room.databaseBuilder(get(), AppDatabase::class.java, "app_db").build() }
    single { get<AppDatabase>().dashboardDeviceDao() }


    single {
        Room.databaseBuilder(get(), ObdDatabase::class.java, "obd.db")
            .createFromAsset("databases/obd.db").build()
    }
    single { get<ObdDatabase>().pidDao() }
    single { get<ObdDatabase>().troubleCodesDao() }


    single<IDashboardDeviceRepo> { DashboardDeviceRepo(get()) }
    single<IFaultsRepo> { FaultsRepo(get()) }
    single<IPidsRepo> { PidsRepo(get()) }


    single { OBDReader(get()) }

    viewModel { MainViewModel(get(), get(), get()) }
    viewModel { FaultListViewModel(get(), get()) }
    viewModel { ConnectionViewModel(get()) }
    viewModel { HomeViewModel(get()) }
}

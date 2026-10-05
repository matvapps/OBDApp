package com.matvappstudio.brrrum.di

import com.matvappstudio.brrrum.data.remote.api.KmpGeminiRepo
import com.matvappstudio.brrrum.data.remote.api.LingvaTranslationRepository
import com.matvappstudio.brrrum.data.repository.KmpCarsRepository
import com.matvappstudio.brrrum.data.repository.KmpChartsRepository
import com.matvappstudio.brrrum.data.repository.KmpDashboardDeviceRepository
import com.matvappstudio.brrrum.data.repository.KmpFaultsRepository
import com.matvappstudio.brrrum.data.repository.KmpNhtsaRepository
import com.matvappstudio.brrrum.data.repository.KmpPidsRepository
import com.matvappstudio.brrrum.data.repository.MonetizationRepositoryImpl
import com.matvappstudio.brrrum.domain.repository.CarsRepository
import com.matvappstudio.brrrum.domain.repository.ChartsRepository
import com.matvappstudio.brrrum.domain.repository.DashboardDeviceRepository
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.domain.repository.HistoryRepository
import com.matvappstudio.brrrum.domain.repository.MonetizationRepository
import com.matvappstudio.brrrum.domain.repository.NhtsaRepository
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import com.matvappstudio.brrrum.domain.repository.TranslationRepository
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.obd.ObdSessionManager
import com.matvappstudio.brrrum.presentation.components.ads.AdManager
import com.matvappstudio.brrrum.presentation.components.ads.DefaultPlatformAdProvider
import com.matvappstudio.brrrum.presentation.components.billing.BillingProvider
import com.matvappstudio.brrrum.presentation.components.billing.DefaultBillingProvider
import com.matvappstudio.brrrum.presentation.features.ai_agent.AiAgentViewModel
import com.matvappstudio.brrrum.presentation.features.ai_agent.AiDecisionTree
import com.matvappstudio.brrrum.presentation.features.ai_agent.AnalysisLauncher
import com.matvappstudio.brrrum.presentation.features.ai_agent.KmpAnalysisManager
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.runner.LocalAnalysisRunner
import com.matvappstudio.brrrum.presentation.features.ai_agent.result.AnalysisResultViewModel
import com.matvappstudio.brrrum.presentation.features.charts.ChartsLiveViewModel
import com.matvappstudio.brrrum.presentation.features.charts.details.ChartsDetailViewModel
import com.matvappstudio.brrrum.presentation.features.connect.ConnectViewModel
import com.matvappstudio.brrrum.presentation.features.fault_list.FaultListViewModel
import com.matvappstudio.brrrum.presentation.features.fault_list.detail.FaultDetailViewModel
import com.matvappstudio.brrrum.presentation.features.freeze_frame.FreezeFrameViewModel
import com.matvappstudio.brrrum.presentation.features.garage.GarageViewModel
import com.matvappstudio.brrrum.presentation.features.garage.add_car.AddCarViewModel
import com.matvappstudio.brrrum.presentation.features.history.details.HistorySessionDetailsViewModel
import com.matvappstudio.brrrum.presentation.features.history.pid_data.HistoryPidDataViewModel
import com.matvappstudio.brrrum.presentation.features.history.sessions.HistorySessionsViewModel
import com.matvappstudio.brrrum.presentation.features.main.MainViewModel
import com.matvappstudio.brrrum.presentation.features.presale.check_connection.CheckConnectionViewModel
import com.matvappstudio.brrrum.presentation.features.presale.check_temp.CheckTempViewModel
import com.matvappstudio.brrrum.presentation.features.presale.dtc.DtcStaticAnalysisViewModel
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.DynamicColdViewModel
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.DefaultMotionAudioNotifier
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisViewModel
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAudioNotifier
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotViewModel
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.MultiAnalysisViewModel
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.DtcReportData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PhotoReportData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleViewModel
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.VinReportData
import com.matvappstudio.brrrum.presentation.features.presale.photo.VisualPhotoViewModel
import com.matvappstudio.brrrum.presentation.features.presale.start_engine.StartEngineViewModel
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeViewModel
import com.matvappstudio.brrrum.presentation.features.profile.ProfileViewModel
import com.matvappstudio.brrrum.presentation.features.self_tests.SelfTestsViewModel
import com.matvappstudio.brrrum.presentation.features.settings.SettingsViewModel
import com.matvappstudio.brrrum.presentation.features.settings.pid_sets.PidSetsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

val commonModule = module {
    single(named("appScope")) { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    single<CarsRepository> { KmpCarsRepository(get()) }
    single<DashboardDeviceRepository> { KmpDashboardDeviceRepository(get()) }
    single<FaultsRepository> { KmpFaultsRepository(get(), get()) }
    single<PidsRepository> { KmpPidsRepository(get(), get()) }
    single<ChartsRepository> { KmpChartsRepository(get()) }
    single<TranslationRepository> { LingvaTranslationRepository() }
    single<NhtsaRepository> { KmpNhtsaRepository() }
    
    single { HistoryRepository(get(), get()) }
    single { ObdSessionManager(get(), get(), get(), get(), get(), get(named("appScope"))) }
    single { KmpGeminiRepo("AQ.Ab8RN6JhRirY5YdoGbarJ4g7WFNKnuNFrC71yt52aCm_Nvmb_w") } // TODO: get from safe place
    single { KmpObdReader(get(), get(named("appScope"))) }
    single { LocalAnalysisRunner(get()) }
    single<AnalysisLauncher> { KmpAnalysisManager(get(), get(), get(), get(), get(), get(), get(), get(), get(), get(named("appScope"))) }
    single { AiDecisionTree() }
    
    single<MonetizationRepository> { MonetizationRepositoryImpl(get(), get(), get()) }
    single { AdManager(get(), DefaultPlatformAdProvider()) }
    single<BillingProvider> { DefaultBillingProvider() }

    factory { MainViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    factory { FaultListViewModel(get(), get()) }
    factory { (code: String) -> FaultDetailViewModel(code, get(), get(), get()) }
    factory { SettingsViewModel(get()) }
    factory { ProfileViewModel(get(), get(), get(), get()) }
    factory { PidSetsViewModel() }
    factory { SelfTestsViewModel(get()) }
    factory { GarageViewModel(get(), get(), get()) }
    factory { AddCarViewModel(get(), get(), get(), get()) }
    factory { (onConfirmed: (VinReportData, AnalysisResultData) -> Unit) -> VinCodeViewModel(get(), get(), onConfirmed) }
    factory { (onConfirmed: (List<PhotoReportData>) -> Unit) -> VisualPhotoViewModel(onConfirmed) }
    factory { CheckConnectionViewModel(get()) }
    single<MotionAudioNotifier> { DefaultMotionAudioNotifier() }

    factory { (onStarted: () -> Unit) -> StartEngineViewModel(get(), onStarted) }
    factory { (onComplete: (DtcReportData) -> Unit) -> DtcStaticAnalysisViewModel(get(), get(), onComplete) }
    factory { (onComplete: (AnalysisType, AnalysisResultData) -> Unit) -> MultiAnalysisViewModel(get(), onComplete) }
    factory { (onComplete: (ColdAnalysisType, AnalysisResultData) -> Unit) -> DynamicColdViewModel(get(), onComplete) }
    factory { (onComplete: (StationaryHotAnalysisType, AnalysisResultData) -> Unit) -> StationaryHotViewModel(get(), get(), onComplete) }
    factory { (onComplete: (MotionAnalysisType, AnalysisResultData) -> Unit) -> MotionAnalysisViewModel(get(), get(), onComplete) }
    factory { CheckTempViewModel(get()) }
    factory { (sessionId: Long?) -> PreSaleViewModel(get(), get(), sessionId) }
    factory { AiAgentViewModel(get(), get(), get(), get(), get(), get(), get(), get(), get(), get()) }
    factory { (messageId: Long) -> AnalysisResultViewModel(get(), messageId) }
    factory { ConnectViewModel(get(), get()) }
    factory { ChartsLiveViewModel(get(), get(), get(), get(), get(), get()) }
    factory { (chartId: Long, pids: List<String>?, sessionId: Long?) ->
        ChartsDetailViewModel(chartId, pids, sessionId, get(), get(), get(), get())
    }
    
    factory { (dtc: String, sessionId: Long?, initialData: Map<String, String>?) -> 
        FreezeFrameViewModel(get(), get(), dtc, sessionId, initialData) 
    }
    
    factory { (carId: Long) -> HistorySessionsViewModel(carId, get()) }
    factory { (sessionId: Long) -> HistorySessionDetailsViewModel(sessionId, get(), get(), get()) }
    factory { (sessionId: Long, pid: String) -> HistoryPidDataViewModel(sessionId, pid, get(), get()) }
}

expect fun platformModule(): Module

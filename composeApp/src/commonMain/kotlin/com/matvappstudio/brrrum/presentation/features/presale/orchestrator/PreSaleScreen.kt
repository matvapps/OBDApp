package com.matvappstudio.brrrum.presentation.features.presale.orchestrator

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.app_bg_2
import brrrum.composeapp.generated.resources.btn_cancel
import brrrum.composeapp.generated.resources.btn_connect
import brrrum.composeapp.generated.resources.html_car_default
import brrrum.composeapp.generated.resources.html_passport_brand_model
import brrrum.composeapp.generated.resources.html_passport_dtc
import brrrum.composeapp.generated.resources.html_passport_header
import brrrum.composeapp.generated.resources.html_passport_specs
import brrrum.composeapp.generated.resources.html_passport_vin
import brrrum.composeapp.generated.resources.html_specs_missing
import brrrum.composeapp.generated.resources.html_vin_not_scanned
import brrrum.composeapp.generated.resources.ic_cancel_action
import brrrum.composeapp.generated.resources.ic_share_action
import brrrum.composeapp.generated.resources.presale_btn_exit
import brrrum.composeapp.generated.resources.presale_connection_lost_subtitle
import brrrum.composeapp.generated.resources.presale_connection_lost_title
import brrrum.composeapp.generated.resources.presale_dialog_exit_subtitle
import brrrum.composeapp.generated.resources.presale_dialog_exit_title
import brrrum.composeapp.generated.resources.presale_exit_analysis_desc
import brrrum.composeapp.generated.resources.presale_pdf_generating
import brrrum.composeapp.generated.resources.presale_share_report_desc
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.presentation.components.ActionIconButton
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.AppToolbar
import com.matvappstudio.brrrum.presentation.components.BlurryScene
import com.matvappstudio.brrrum.presentation.features.presale.before_start.PrepareToDriveScreen
import com.matvappstudio.brrrum.presentation.features.presale.check_connection.CheckConnectionScreen
import com.matvappstudio.brrrum.presentation.features.presale.check_connection.CheckConnectionViewModel
import com.matvappstudio.brrrum.presentation.features.presale.check_temp.CheckTempScreen
import com.matvappstudio.brrrum.presentation.features.presale.check_temp.CheckTempViewModel
import com.matvappstudio.brrrum.presentation.features.presale.dtc.DtcStaticAnalysisScreen
import com.matvappstudio.brrrum.presentation.features.presale.dtc.DtcStaticAnalysisViewModel
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.DynamicColdScreen
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.DynamicColdViewModel
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisScreen
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisViewModel
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotScreen
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotViewModel
import com.matvappstudio.brrrum.presentation.features.presale.final_summary.FinalAiReportScreen
import com.matvappstudio.brrrum.presentation.features.presale.final_summary.FinalSummaryScreen
import com.matvappstudio.brrrum.presentation.features.presale.final_summary.manager.PreSaleHtmlManager.wrapPreSaleHtmlReport
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.MultiAnalysisScreen
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.MultiAnalysisViewModel
import com.matvappstudio.brrrum.presentation.features.presale.photo.VisualPhotoScreen
import com.matvappstudio.brrrum.presentation.features.presale.photo.VisualPhotoViewModel
import com.matvappstudio.brrrum.presentation.features.presale.start_engine.StartEngineScreen
import com.matvappstudio.brrrum.presentation.features.presale.start_engine.StartEngineViewModel
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeScreen
import com.matvappstudio.brrrum.presentation.features.presale.vin.VinCodeViewModel
import com.matvappstudio.brrrum.presentation.theme.AppBackgroundTop
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppTheme
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.FileUtils
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.rememberShareManager
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeSourceSelection
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.hazeBlur
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun PreSaleScreen(
    viewModel: PreSaleViewModel,
    onFinish: () -> Unit,
    onExit: () -> Unit,
    onConnectClick: () -> Unit,
    onOpenFaultDetail: (String) -> Unit,
    onOpenFreezeFrame: (String, Map<String, String>) -> Unit
) {
    val currentStepIndex by viewModel.currentStepIndex.collectAsState()
    val maxStepIndexReached by viewModel.maxStepIndexReached.collectAsState()
    val reportData by viewModel.reportData.collectAsState()
    val isConnected by viewModel.isConnected.collectAsState()
    val currentStep = remember(currentStepIndex) { PreSaleStep.fromGlobalIndex(currentStepIndex) }
    val hazeState = rememberHazeState()

    val shareManager = rememberShareManager()
    val prefs = koinInject<PrefsRepo>()
    var onShareClick by remember { mutableStateOf<(() -> Unit)?>(null) }

    var showExitDialog by remember { mutableStateOf(false) }
    var isExportingPdf by remember { mutableStateOf(false) }

    AppTheme {
        BlurryScene {
            Box(Modifier.fillMaxSize()) {
                // 1. Content Layer
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .hazeSource(hazeState)
                ) {
                    Image(
                        painter = painterResource(Res.drawable.app_bg_2),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                    ) {
                        key(currentStepIndex) {
                            when (currentStep) {
                                PreSaleStep.VinCore -> {
                                    VinCodeScreen(
                                        viewModel = koinViewModel<VinCodeViewModel>(
                                            parameters = { parametersOf({ data: VinReportData, analysis: AnalysisResultData -> 
                                                viewModel.updateVinData(data)
                                                viewModel.updateManualVinAnalysis(analysis)
                                            }) }
                                        ),
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }

                                PreSaleStep.VisualPhoto -> {
                                    VisualPhotoScreen(
                                        viewModel = koinViewModel<VisualPhotoViewModel>(
                                            parameters = { parametersOf({ photos: List<PhotoReportData> -> viewModel.updatePhotos(photos) }) }
                                        ),
                                        onBack = { viewModel.previousStep() },
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }

                                PreSaleStep.CheckConnection -> {
                                    CheckConnectionScreen(
                                        viewModel = koinViewModel<CheckConnectionViewModel>(),
                                        userVin = reportData.vinInfo?.vin,
                                        onBack = { viewModel.previousStep() },
                                        onConnectClick = onConnectClick,
                                        onContinue = { viewModel.nextStep() },
                                        onRecordObdVinAnalysis = { result -> viewModel.updateObdVinMatchAnalysis(result) },
                                        onResetToVinScan = { viewModel.resetToVinScanKeepPhotos() }
                                    )
                                }
                                
                                PreSaleStep.StartEngine -> {
                                    StartEngineScreen(
                                        viewModel = koinViewModel<StartEngineViewModel>(
                                            parameters = { parametersOf({ viewModel.nextStep() }) }
                                        )
                                    )
                                }

                                PreSaleStep.DtcStatic -> {
                                    DtcStaticAnalysisScreen(
                                        viewModel = koinViewModel<DtcStaticAnalysisViewModel>(
                                            parameters = { parametersOf({ data: DtcReportData -> viewModel.updateDtcData(data) }) }
                                        ),
                                        onBack = { viewModel.previousStep() },
                                        onContinue = { viewModel.nextStep() },
                                        onOpenFaultDetail = onOpenFaultDetail,
                                        onOpenFreezeFrame = onOpenFreezeFrame
                                    )
                                }

                                PreSaleStep.MultiAnalysis -> {
                                    MultiAnalysisScreen(
                                        viewModel = koinViewModel<MultiAnalysisViewModel>(
                                            parameters = {
                                                parametersOf({ type: AnalysisType, result: AnalysisResultData ->
                                                    viewModel.updateMultiAnalysis(type, result)
                                                })
                                            }
                                        ),
                                        onBack = { viewModel.previousStep() },
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }

                                PreSaleStep.DynamicCold -> {
                                    DynamicColdScreen(
                                        viewModel = koinViewModel<DynamicColdViewModel>(
                                            parameters = {
                                                parametersOf({ type: ColdAnalysisType, result: AnalysisResultData ->
                                                    viewModel.updateDynamicCold(type, result)
                                                })
                                            }
                                        ),
                                        onBack = { viewModel.previousStep() },
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }
                                
                                PreSaleStep.CheckTemp -> {
                                    CheckTempScreen(
                                        viewModel = koinViewModel<CheckTempViewModel>(),
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }

                                PreSaleStep.DynamicHotStationary -> {
                                    StationaryHotScreen(
                                        viewModel = koinViewModel<StationaryHotViewModel>(
                                            parameters = {
                                                parametersOf({ type: StationaryHotAnalysisType, result: AnalysisResultData ->
                                                    viewModel.updateDynamicHotStationary(type, result)
                                                })
                                            }
                                        ),
                                        onBack = { viewModel.previousStep() },
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }
                                
                                PreSaleStep.BeforeStart -> {
                                    PrepareToDriveScreen(
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }

                                PreSaleStep.DynamicHotMotion -> {
                                    MotionAnalysisScreen(
                                        viewModel = koinViewModel<MotionAnalysisViewModel>(
                                            parameters = {
                                                parametersOf({ type: MotionAnalysisType, result: AnalysisResultData ->
                                                    viewModel.updateDynamicHotMotion(type, result)
                                                })
                                            }
                                        ),
                                        onBack = { viewModel.previousStep() },
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }

                                PreSaleStep.FinalSummary -> {
                                    val scope = rememberCoroutineScope()
                                    onShareClick = {
                                        isExportingPdf = true
                                        scope.launch {
                                            val timestampStr = DateTimeUtils.formatDate(PlatformUtils.currentTimeMillis(), prefs.language)
                                            val summaryHtml = generateSummaryHtml(reportData, timestampStr)
                                            shareManager.sharePdf(summaryHtml, "PreSale_Summary_Report") {
                                                isExportingPdf = false
                                            }
                                        }
                                    }
                                    val reportPath = remember(reportData.vinInfo?.vin, reportData.sessionId) {
                                        FileUtils.getDatabasePath("presale_ai_report_${reportData.vinInfo?.vin ?: "default"}_${reportData.sessionId}.html")
                                    }
                                    val hasAiReport = remember(reportPath) { FileUtils.exists(reportPath) }
                                    FinalSummaryScreen(
                                        reportData = reportData,
                                        hasExistingAiReport = hasAiReport,
                                        onContinue = { viewModel.nextStep() }
                                    )
                                }

                                PreSaleStep.FinalAiReport -> {
                                    var aiShareTrigger by remember { mutableStateOf<(() -> Unit)?>(null) }
                                    onShareClick = { aiShareTrigger?.invoke() }
                                    FinalAiReportScreen(
                                        reportData = reportData,
                                        onFinish = onFinish,
                                        onShareReady = { trigger -> aiShareTrigger = trigger },
                                        onExportStart = { isExportingPdf = true },
                                        onExportDone = { isExportingPdf = false }
                                    )
                                }
                            }
                        }
                    }
                }

                // 2. Header Layer (Unified blur / background for Toolbar + ProgressBar)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (PlatformUtils.isBlurSupported()) {
                                Modifier.hazeBlur(
                                    input = HazeInput.Sources(
                                        state = hazeState,
                                        selection = HazeSourceSelection.All
                                    ),
                                    style = HazeBlurStyle { blurRadius(12.dp) }
                                )
                            } else {
                                Modifier.background(
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            AppBackgroundTop,AppBackgroundTop,AppBackgroundTop,
                                            AppBackgroundTop.copy(alpha = 0.95f),
                                            AppBackgroundTop.copy(alpha = 0.5f),
                                            AppBackgroundTop.copy(alpha = 0.25f),
                                            AppBackgroundTop.copy(alpha = 0.15f),
                                            )
                                    )
                                )
                            }
                        )
                ) {
                    AppToolbar(
                        title = stringResource(currentStep.phase.titleRes),
                        onNavigationClick = {
                            if (currentStepIndex == 0) {
                                showExitDialog = true
                            } else {
                                viewModel.previousStep()
                            }
                        },
                        showBackBtn = currentStep == PreSaleStep.FinalAiReport,
                        onForwardClick = if (currentStep == PreSaleStep.FinalSummary) {
                            { viewModel.nextStep() }
                        } else null,
                        actions = {
                            if (/*currentStep == PreSaleStep.FinalSummary ||*/ currentStep == PreSaleStep.FinalAiReport) {
                                ActionIconButton(
                                    painter = painterResource(Res.drawable.ic_share_action),
                                    contentDescription = stringResource(Res.string.presale_share_report_desc)
                                ) {
                                    onShareClick?.invoke()
                                }
                            }

                            // action 1: Exit button
                            ActionIconButton(
                                painter = painterResource(Res.drawable.ic_cancel_action),
                                contentDescription = stringResource(Res.string.presale_exit_analysis_desc)
                            ) {
                                onExit()
                            }
                        },
                        hazeState = null
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = 4.dp)
                    ) {
                        PreSalePhaseProgressBar(
                            currentGlobalIndex = currentStepIndex,
                            maxGlobalIndexReached = maxStepIndexReached,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Exit Confirmation Dialog
                if (showExitDialog) {
                    AppAlertDialog(
                        title = stringResource(Res.string.presale_dialog_exit_title),
                        subtitle = stringResource(Res.string.presale_dialog_exit_subtitle),
                        onDismissRequest = { showExitDialog = false }
                    ) {
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            AppTealButton(
                                text = stringResource(Res.string.btn_cancel),
                                onClick = { showExitDialog = false },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            AppOrangeButton(
                                text = stringResource(Res.string.presale_btn_exit),
                                onClick = {
                                    showExitDialog = false
                                    onExit()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Connection Lost Dialog
                val showConnectionLostDialog = !isConnected && currentStepIndex >= 4 && currentStepIndex < 11
                if (showConnectionLostDialog) {
                    AppAlertDialog(
                        title = stringResource(Res.string.presale_connection_lost_title),
                        subtitle = stringResource(Res.string.presale_connection_lost_subtitle),
                        onDismissRequest = {}
                    ) {
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            AppOrangeButton(
                                text = stringResource(Res.string.presale_btn_exit),
                                onClick = {
                                    onExit()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            AppTealButton(
                                text = stringResource(Res.string.btn_connect),
                                onClick = {
                                    onConnectClick()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // PDF Export Loading Overlay
                if (isExportingPdf) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.6f))
                            .zIndex(100f),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = AppTeal)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(Res.string.presale_pdf_generating),
                                color = AppWhite,
                                fontFamily = Montserrat,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private suspend fun generateSummaryHtml(data: PreSaleReportData, timestamp: String): String {
    val brandModel = listOfNotNull(data.vinInfo?.brand, data.vinInfo?.model).joinToString(" ").ifEmpty { getString(Res.string.html_car_default) }
    val vin = data.vinInfo?.vin ?: getString(Res.string.html_vin_not_scanned)
    val year = data.vinInfo?.year ?: "—"
    val specsStr = data.vinInfo?.specs?.entries?.joinToString("<br>") { "${it.key}: <b>${it.value}</b>" } ?: getString(Res.string.html_specs_missing)
    val dtcCount = data.dtcScan?.faults?.size ?: 0

    val sb = StringBuilder()
    sb.append("<div class=\"passport-card\">")
    sb.append("<div class=\"passport-header\">${getString(Res.string.html_passport_header)}</div>")
    sb.append("<div class=\"passport-list\">")
    sb.append("<div class=\"passport-item\"><span class=\"passport-label\">${getString(Res.string.html_passport_brand_model)}</span><span class=\"passport-value\">$brandModel ($year р.)</span></div>")
    sb.append("<div class=\"passport-item\"><span class=\"passport-label\">${getString(Res.string.html_passport_vin)}</span><span class=\"passport-value highlight-val\">$vin</span></div>")
    sb.append("<div class=\"passport-item\"><span class=\"passport-label\">${getString(Res.string.html_passport_specs)}</span><span class=\"passport-value\">$specsStr</span></div>")
    sb.append("<div class=\"passport-item\"><span class=\"passport-label\">${getString(Res.string.html_passport_dtc)}</span><span class=\"passport-value\">$dtcCount</span></div>")
    sb.append("</div></div>")

    sb.append("<h2>1. Первинний збір (VIN & Фото)</h2>")
    sb.append("<p>Кількість фотографій у звіті: ${data.visualPhotos.size}</p>")
    data.obdVinMatchAnalysis?.let { res ->
        val badgeClass = when (res.status) {
            AnalysisStatus.COMPLETED_SUCCESS -> "status-success"
            AnalysisStatus.COMPLETED_WARNING -> "status-warning"
            else -> "status-error"
        }
        sb.append("<p><b>OBD VIN Match Verification:</b> <span class=\"status-badge $badgeClass\">${res.message ?: res.status.name}</span></p>")
    }
    data.manualVinAnalysis?.let { res ->
        val badgeClass = when (res.status) {
            AnalysisStatus.COMPLETED_SUCCESS -> "status-success"
            AnalysisStatus.COMPLETED_WARNING -> "status-warning"
            else -> "status-error"
        }
        sb.append("<p><b>Manual VIN Verification:</b> <span class=\"status-badge $badgeClass\">${res.message ?: res.status.name}</span></p>")
    }

    sb.append("<h2>2. Статичний та Холодний тест</h2>")
    data.multiAnalysis.forEach { (type, res) ->
        sb.append("<p><b>${getAnalysisTitleName(type)}:</b> ${res.message ?: res.status.name}</p>")
    }
    data.dynamicCold.forEach { (type, res) ->
        sb.append("<p><b>${getAnalysisTitleName(type)}:</b> ${res.message ?: res.status.name}</p>")
    }

    if (data.dynamicHotStationary.isNotEmpty()) {
        sb.append("<h2>3. Гарячий Статичний Тест</h2>")
        data.dynamicHotStationary.forEach { (type, res) ->
            sb.append("<p><b>${getAnalysisTitleName(type)}:</b> ${res.message ?: res.status.name}</p>")
        }
    }

    if (data.dynamicHotMotion.isNotEmpty()) {
        sb.append("<h2>4. Тести в русі</h2>")
        data.dynamicHotMotion.forEach { (type, res) ->
            sb.append("<p><b>${getAnalysisTitleName(type)}:</b> ${res.message ?: res.status.name}</p>")
        }
    }

    return wrapPreSaleHtmlReport("Підсумок Pre-Sale Діагностики", timestamp, sb.toString(), data)
}

private fun getAnalysisTitleName(type: Any): String {
    return when (type) {
        is AnalysisType -> type.name
        is ColdAnalysisType -> type.name
        is StationaryHotAnalysisType -> type.name
        is MotionAnalysisType -> type.name
        else -> type.toString()
    }
}

@Composable
fun PreSalePhaseProgressBar(
    currentGlobalIndex: Int,
    maxGlobalIndexReached: Int,
    modifier: Modifier = Modifier
) {
    val phases = PreSalePhase.entries
    val allSteps = PreSaleStep.entries

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        phases.forEach { phase ->
            val phaseSteps = allSteps.filter { it.phase == phase }
            val phaseLastIdx = allSteps.indexOf(phaseSteps.last())
            val isPhaseComplete = currentGlobalIndex > phaseLastIdx

            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                phaseSteps.forEach { step ->
                    val globalIdx = allSteps.indexOf(step)
                    val isCurrent = globalIdx == currentGlobalIndex
                    val isPast = globalIdx < currentGlobalIndex
                    val isCompletedFuture = globalIdx > currentGlobalIndex && globalIdx <= maxGlobalIndexReached

                    val color = when {
                        isPhaseComplete -> AppGreen
                        isCurrent -> AppTeal
                        isPast -> AppTeal
                        isCompletedFuture -> AppTeal.copy(alpha = 0.6f)
                        else -> Color.White.copy(alpha = 0.15f)
                    }

                    if (step.isIntermediate) {
                        // Draw Circle for intermediate steps
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                    } else {
                        // Draw Bar for full steps
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                    }
                }
            }
        }
    }
}

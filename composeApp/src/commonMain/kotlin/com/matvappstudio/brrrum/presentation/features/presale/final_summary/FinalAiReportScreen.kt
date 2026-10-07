package com.matvappstudio.brrrum.presentation.features.presale.final_summary

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.btn_try_again
import brrrum.composeapp.generated.resources.ic_ai_agent
import brrrum.composeapp.generated.resources.presale_ai_analyzing_progress
import brrrum.composeapp.generated.resources.presale_ai_gen_error
import brrrum.composeapp.generated.resources.presale_btn_finish_diagnosis
import brrrum.composeapp.generated.resources.presale_car_state_score_ai
import brrrum.composeapp.generated.resources.presale_pdf_export_subtitle
import brrrum.composeapp.generated.resources.presale_pdf_export_title
import brrrum.composeapp.generated.resources.presale_pdf_light_print
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.data.remote.api.KmpGeminiRepo
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.presentation.components.AppAlertDialog
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.AppTealButton
import com.matvappstudio.brrrum.presentation.components.AppWebView
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.presale.final_summary.manager.PreSaleAiPromptManager
import com.matvappstudio.brrrum.presentation.features.presale.final_summary.manager.PreSaleHtmlManager
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleReportData
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.DateTimeUtils
import com.matvappstudio.brrrum.utils.FileUtils
import com.matvappstudio.brrrum.utils.PlatformUtils
import com.matvappstudio.brrrum.utils.analytics.AnalyticsManager
import com.matvappstudio.brrrum.utils.rememberShareManager
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun FinalAiReportScreen(
    reportData: PreSaleReportData,
    onFinish: () -> Unit,
    onShareReady: ((() -> Unit) -> Unit)? = null,
    onExportStart: (() -> Unit)? = null,
    onExportDone: (() -> Unit)? = null
) {
    val geminiRepo = koinInject<KmpGeminiRepo>()
    val prefs = koinInject<PrefsRepo>()
    val faultsRepo = koinInject<FaultsRepository>()
    val scope = rememberCoroutineScope()
    val shareManager = rememberShareManager()

    var aiTextResult by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showExportDialog by remember { mutableStateOf(false) }

    val reportPath = remember(reportData.vinInfo?.vin, reportData.sessionId) {
        FileUtils.getDatabasePath("presale_ai_report_${reportData.vinInfo?.vin ?: "default"}_${reportData.sessionId}.html")
    }

    val errGenStr = stringResource(Res.string.presale_ai_gen_error)

    fun runAiAnalysis() {
        if (FileUtils.exists(reportPath)) {
            val cachedText = FileUtils.readFileBytes(reportPath)?.decodeToString()
            if (!cachedText.isNullOrBlank()) {
                aiTextResult = cachedText
                isLoading = false
                return
            }
        }

        isLoading = true
        errorMessage = null
        scope.launch {
            val dtcCodes = reportData.dtcScan?.faults?.map { it.code }?.filter { it.isNotBlank() }.orEmpty()
            val knownFaults = if (dtcCodes.isNotEmpty()) faultsRepo.getFaults(dtcCodes) else emptyList()
            val prompt = PreSaleAiPromptManager.buildPreSaleAiPrompt(reportData, prefs.language, knownFaults)
            when (val res = geminiRepo.analyze(prompt)) {
                is KmpGeminiRepo.AnalysisResult.Success -> {
                    aiTextResult = res.text
                    isLoading = false
                    val score = PreSaleAiPromptManager.calculateOverallScore(reportData)
                    AnalyticsManager.logPreSaleReportGenerated(score)
                    try {
                        FileUtils.writeBytes(reportPath, res.text.encodeToByteArray())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                is KmpAiResultFailure -> {
                    errorMessage = errGenStr
                    isLoading = false
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        onShareReady?.invoke { showExportDialog = true }
        runAiAnalysis()
    }

    var htmlReport by remember { mutableStateOf("") }

    LaunchedEffect(aiTextResult, reportData, prefs.language) {
        if (!aiTextResult.isNullOrBlank()) {
            val cleanHtml = aiTextResult!!
                .removePrefix("```html")
                .removePrefix("```")
                .removeSuffix("```")
                .trim()
            var processedCleanHtml = cleanHtml.replace(Regex("(?i)^\\s*(?:<!DOCTYPE[^>]*>)?\\s*(?:<html[^>]*>)?\\s*(?:<body[^>]*>)?", RegexOption.IGNORE_CASE), "")
            processedCleanHtml = processedCleanHtml.replace(Regex("(?i)\\s*(?:</html>)?\\s*(?:</body>)?\\s*$", RegexOption.IGNORE_CASE), "")
            processedCleanHtml = processedCleanHtml.trim()

            val timestampStr = DateTimeUtils.formatDate(PlatformUtils.currentTimeMillis(), prefs.language)
            val wrapped = PreSaleHtmlManager.wrapPreSaleHtmlReport("Звіт Pre-Sale Діагностики", timestampStr, processedCleanHtml, reportData)
            htmlReport = PreSaleHtmlManager.enhanceScoreBadgeInHtml(wrapped)
        }
    }

    if (showExportDialog) {
        AppAlertDialog(
            title = stringResource(Res.string.presale_pdf_export_title),
            subtitle = stringResource(Res.string.presale_pdf_export_subtitle),
            onDismissRequest = { showExportDialog = false },
            buttons = {
                AppTealButton(
                    text = stringResource(Res.string.presale_pdf_light_print),
                    modifier = Modifier.weight(1f),
                    onClick = {
                        showExportDialog = false
                        scope.launch {
                            val timestampStr = DateTimeUtils.formatDate(PlatformUtils.currentTimeMillis(), prefs.language)
                            val cleanHtml = (aiTextResult ?: "").removePrefix("```html").removePrefix("```").removeSuffix("```").trim()
                            var processedCleanHtml = cleanHtml.replace(Regex("(?i)^\\s*(?:<!DOCTYPE[^>]*>)?\\s*(?:<html[^>]*>)?\\s*(?:<body[^>]*>)?", RegexOption.IGNORE_CASE), "")
                            processedCleanHtml = processedCleanHtml.replace(Regex("(?i)\\s*(?:</html>)?\\s*(?:</body>)?\\s*$", RegexOption.IGNORE_CASE), "")
                            processedCleanHtml = processedCleanHtml.trim()

                            val lightHtml = PreSaleHtmlManager.wrapPreSaleHtmlReport("Звіт Pre-Sale Діагностики", timestampStr, processedCleanHtml, reportData, isPrintLight = true)
                            val enhancedLight = PreSaleHtmlManager.enhanceScoreBadgeInHtml(lightHtml)
                            onExportStart?.invoke()
                            shareManager.sharePdf(enhancedLight, "PreSale_Inspection_Report") {
                                onExportDone?.invoke()
                            }
                        }
                    }
                )
//                AppOrangeButton(
//                    text = stringResource(Res.string.presale_pdf_dark_presentation),
//                    modifier = Modifier.weight(1f),
//                    onClick = {
//                        showExportDialog = false
//                        val enhancedDark = PreSaleHtmlManager.enhanceScoreBadgeInHtml(htmlReport)
//                        onExportStart?.invoke()
//                        shareManager.sharePdf(enhancedDark, "PreSale_Inspection_Report") {
//                            onExportDone?.invoke()
//                        }
//                    }
//                )
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppBackground)
    ) {
        // Layer 1: WebView takes full screen behind header and floating button
        if (!isLoading && errorMessage == null && htmlReport.isNotEmpty()) {
            AppWebView(
                htmlContent = htmlReport,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 0.dp, bottom = 0.dp)
                    .background(Color.Transparent)
            )
        }

        // Layer 2: Loading or Error States
        if (isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = FullToolbarHeight + 4.dp, bottom = 100.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_ai_agent),
                    contentDescription = null,
                    tint = AppTeal,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                CircularProgressIndicator(color = AppTeal)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(Res.string.presale_ai_analyzing_progress),
                    color = AppWhite,
                    fontSize = 15.sp,
                    fontFamily = Montserrat,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        } else if (errorMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = FullToolbarHeight + 4.dp, bottom = 100.dp, start = 16.dp, end = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(AppCardBg)
                        .border(1.dp, AppRed.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMessage ?: "Помилка",
                        color = AppRed,
                        fontSize = 15.sp,
                        fontFamily = Montserrat,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AppTealButton(
                        text = stringResource(Res.string.btn_try_again),
                        onClick = { runAiAnalysis() },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Layer 3: Floating Bottom Action Bar (Score + Button)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent,  AppBackground.copy(alpha = 0.95f), AppBackground.copy(alpha = 0.95f), AppBackground),
                    )
                )
                .padding(horizontal = 20.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val parsedAiScore = PreSaleHtmlManager.extractAiScore(aiTextResult)
                val displayScore = parsedAiScore ?: PreSaleAiPromptManager.calculateOverallScore(reportData)
                val scoreColor = PreSaleHtmlManager.getScoreColor(displayScore)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AppCardBg.copy(alpha = 0.2f))
                        .border(1.dp, scoreColor, RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.presale_car_state_score_ai),
                        color = AppWhite,
                        fontSize = 15.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (parsedAiScore != null) "$parsedAiScore" else (if (isLoading) "..." else "$displayScore"),
                        color = scoreColor,
                        fontSize = 20.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = " / 100",
                        color = AppWhite,
                        fontSize = 15.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold
                    )
                }

                AppOrangeButton(
                    text = stringResource(Res.string.presale_btn_finish_diagnosis),
                    enabled = !isLoading,
                    onClick = onFinish,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private typealias KmpAiResultFailure = KmpGeminiRepo.AnalysisResult.Failure

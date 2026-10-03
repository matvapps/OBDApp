package com.matvappstudio.brrrum.presentation.features.presale.final_summary

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.eval_anti_scam_no_recent_reset
import brrrum.composeapp.generated.resources.eval_anti_scam_recent_reset
import brrrum.composeapp.generated.resources.eval_anti_scam_reset_now
import brrrum.composeapp.generated.resources.eval_anti_scam_skipped
import brrrum.composeapp.generated.resources.eval_atmospheric_aligned
import brrrum.composeapp.generated.resources.eval_atmospheric_error
import brrrum.composeapp.generated.resources.eval_atmospheric_skipped
import brrrum.composeapp.generated.resources.eval_atmospheric_small_diff
import brrrum.composeapp.generated.resources.eval_battery_critical
import brrrum.composeapp.generated.resources.eval_battery_excellent
import brrrum.composeapp.generated.resources.eval_battery_low
import brrrum.composeapp.generated.resources.eval_battery_timeout
import brrrum.composeapp.generated.resources.eval_can_limited
import brrrum.composeapp.generated.resources.eval_can_stable
import brrrum.composeapp.generated.resources.eval_catalyst_error
import brrrum.composeapp.generated.resources.eval_catalyst_skipped
import brrrum.composeapp.generated.resources.eval_catalyst_success
import brrrum.composeapp.generated.resources.eval_catalyst_warning
import brrrum.composeapp.generated.resources.eval_dpf_error
import brrrum.composeapp.generated.resources.eval_dpf_skipped
import brrrum.composeapp.generated.resources.eval_dpf_success
import brrrum.composeapp.generated.resources.eval_dpf_warning
import brrrum.composeapp.generated.resources.eval_generator_critical
import brrrum.composeapp.generated.resources.eval_generator_ok
import brrrum.composeapp.generated.resources.eval_generator_significant
import brrrum.composeapp.generated.resources.eval_idle_critical_high
import brrrum.composeapp.generated.resources.eval_idle_high
import brrrum.composeapp.generated.resources.eval_idle_low
import brrrum.composeapp.generated.resources.eval_idle_ok
import brrrum.composeapp.generated.resources.eval_idle_small_fluctuation
import brrrum.composeapp.generated.resources.eval_idle_stable
import brrrum.composeapp.generated.resources.eval_idle_unstable
import brrrum.composeapp.generated.resources.eval_knock_detected
import brrrum.composeapp.generated.resources.eval_knock_none
import brrrum.composeapp.generated.resources.eval_knock_ok
import brrrum.composeapp.generated.resources.eval_knock_skipped
import brrrum.composeapp.generated.resources.eval_motion_boost_ok
import brrrum.composeapp.generated.resources.eval_motion_misfire_ok
import brrrum.composeapp.generated.resources.eval_motion_skipped
import brrrum.composeapp.generated.resources.eval_motion_success
import brrrum.composeapp.generated.resources.eval_motion_transmission_ok
import brrrum.composeapp.generated.resources.eval_motion_trims_ok
import brrrum.composeapp.generated.resources.eval_motion_trims_warning
import brrrum.composeapp.generated.resources.eval_secondary_air_error
import brrrum.composeapp.generated.resources.eval_secondary_air_inactive
import brrrum.composeapp.generated.resources.eval_secondary_air_ok
import brrrum.composeapp.generated.resources.eval_secondary_air_skipped
import brrrum.composeapp.generated.resources.eval_step_load_error
import brrrum.composeapp.generated.resources.eval_step_load_failed
import brrrum.composeapp.generated.resources.eval_step_load_success
import brrrum.composeapp.generated.resources.eval_step_load_warning
import brrrum.composeapp.generated.resources.eval_throttle_critical
import brrrum.composeapp.generated.resources.eval_throttle_moderate
import brrrum.composeapp.generated.resources.eval_throttle_ok
import brrrum.composeapp.generated.resources.eval_throttle_perfect
import brrrum.composeapp.generated.resources.presale_ai_report_already_generated
import brrrum.composeapp.generated.resources.presale_ai_report_prompt_desc
import brrrum.composeapp.generated.resources.presale_approx_score_format
import brrrum.composeapp.generated.resources.presale_btn_analyze_with_ai
import brrrum.composeapp.generated.resources.presale_btn_view_ai_analysis
import brrrum.composeapp.generated.resources.presale_car_passport_title
import brrrum.composeapp.generated.resources.presale_dtc_found_errors_format
import brrrum.composeapp.generated.resources.presale_dtc_no_errors
import brrrum.composeapp.generated.resources.presale_dtc_scan_label
import brrrum.composeapp.generated.resources.presale_manual_vin_verification
import brrrum.composeapp.generated.resources.presale_obd_vin_match_verification
import brrrum.composeapp.generated.resources.presale_phase1_header
import brrrum.composeapp.generated.resources.presale_phase2_header
import brrrum.composeapp.generated.resources.presale_phase3_header
import brrrum.composeapp.generated.resources.presale_phase4_header
import brrrum.composeapp.generated.resources.presale_score_out_of_100
import brrrum.composeapp.generated.resources.presale_status_error
import brrrum.composeapp.generated.resources.presale_status_normal
import brrrum.composeapp.generated.resources.presale_status_skipped
import brrrum.composeapp.generated.resources.presale_status_warning
import brrrum.composeapp.generated.resources.presale_vin_val_format
import brrrum.composeapp.generated.resources.presale_visual_inspection_format
import brrrum.composeapp.generated.resources.token
import coil3.compose.AsyncImage
import com.matvappstudio.brrrum.presentation.components.AppOrangeButton
import com.matvappstudio.brrrum.presentation.components.FullToolbarHeight
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PhotoReportData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PreSaleReportData
import com.matvappstudio.brrrum.presentation.theme.AppBackground
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.AppYellow
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FinalSummaryScreen(
    reportData: PreSaleReportData,
    hasExistingAiReport: Boolean = false,
    onContinue: () -> Unit
) {
    val overallScore = calculateOverallScore(reportData)
    val scoreColor = when {
        overallScore >= 80 -> AppGreen
        overallScore >= 50 -> AppYellow
        else -> AppRed
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = FullToolbarHeight + 16.dp,
                bottom = 200.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Phase 1: VIN & Photos
            item {
                SectionHeader(stringResource(Res.string.presale_phase1_header))
            }

            reportData.vinInfo?.let { vin ->
                item {
                    SummaryVinCard(
                        vin = vin.vin,
                        brand = vin.brand,
                        model = vin.model,
                        year = vin.year
                    )
                }
            }

            reportData.manualVinAnalysis?.let { res ->
                item {
                    SummaryResultCard(stringResource(Res.string.presale_manual_vin_verification), rememberEvaluatorMessage(res), res.status)
                }
            }

            reportData.obdVinMatchAnalysis?.let { res ->
                item {
                    SummaryResultCard(stringResource(Res.string.presale_obd_vin_match_verification), rememberEvaluatorMessage(res), res.status)
                }
            }

            if (reportData.visualPhotos.isNotEmpty()) {
                item {
                    SummaryPhotosGrid(reportData.visualPhotos)
                }
            }

            // Phase 2: Static OBD & Multi-Analysis
            item {
                SectionHeader(stringResource(Res.string.presale_phase2_header))
            }

            reportData.dtcScan?.let { dtc ->
                item {
                    val faultCount = dtc.faults.size
                    val status = if (faultCount == 0) AnalysisStatus.COMPLETED_SUCCESS else AnalysisStatus.COMPLETED_WARNING
                    val msg = if (faultCount == 0) stringResource(Res.string.presale_dtc_no_errors) else stringResource(Res.string.presale_dtc_found_errors_format, faultCount, dtc.faults.joinToString { it.code })
                    SummaryResultCard(stringResource(Res.string.presale_dtc_scan_label), msg, status)
                }
            }

            items(reportData.multiAnalysis.entries.toList()) { (type, res) ->
                SummaryResultCard(stringResource(type.titleRes), rememberEvaluatorMessage(res), res.status)
            }

            items(reportData.dynamicCold.entries.toList()) { (type, res) ->
                SummaryResultCard(stringResource(type.titleRes), rememberEvaluatorMessage(res), res.status)
            }

            // Phase 3: Hot Stationary
            if (reportData.dynamicHotStationary.isNotEmpty()) {
                item {
                    SectionHeader(stringResource(Res.string.presale_phase3_header))
                }

                items(reportData.dynamicHotStationary.entries.toList()) { (type, res) ->
                    SummaryResultCard(stringResource(type.titleRes), rememberEvaluatorMessage(res), res.status)
                }
            }

            // Phase 4: Hot Motion
            if (reportData.dynamicHotMotion.isNotEmpty()) {
                item {
                    SectionHeader(stringResource(Res.string.presale_phase4_header))
                }

                items(reportData.dynamicHotMotion.entries.toList()) { (type, res) ->
                    SummaryResultCard(stringResource(type.titleRes), rememberEvaluatorMessage(res), res.status)
                }
            }
        }

        // Bottom Action Overlay
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, AppBackground.copy(alpha = 0.95f), AppBackground)
                    )
                )
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Approximate Score Text
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(Res.string.presale_approx_score_format),
                    color = AppWhite,
                    fontSize = 17.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$overallScore",
                    color = scoreColor,
                    fontSize = 22.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = stringResource(Res.string.presale_score_out_of_100),
                    color = AppWhite,
                    fontSize = 17.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Text before button
            Text(
                text = if (hasExistingAiReport) 
                    stringResource(Res.string.presale_ai_report_already_generated)
                else 
                    stringResource(Res.string.presale_ai_report_prompt_desc),
                color = AppGray,
                fontSize = 12.sp,
                fontFamily = Montserrat,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (!hasExistingAiReport) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(Res.drawable.token),
                        contentDescription = "Token",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "60",
                        color = AppTeal,
                        fontSize = 13.sp,
                        fontFamily = Montserrat,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            AppOrangeButton(
                text = if (hasExistingAiReport) stringResource(Res.string.presale_btn_view_ai_analysis) else stringResource(Res.string.presale_btn_analyze_with_ai),
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = AppTeal,
        fontSize = 16.sp,
        fontFamily = Montserrat,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp)
    )
}

@Composable
private fun SummaryVinCard(
    vin: String,
    brand: String?,
    model: String?,
    year: String?
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(1.dp, AppTeal.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(Res.string.presale_car_passport_title),
            color = AppWhite,
            fontSize = 15.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = stringResource(Res.string.presale_vin_val_format, vin),
            color = AppTeal,
            fontSize = 14.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.SemiBold
        )
        if (!brand.isNullOrEmpty() || !model.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${brand.orEmpty()} ${model.orEmpty()} ${year.orEmpty()}".trim(),
                color = AppGray,
                fontSize = 13.sp,
                fontFamily = Montserrat
            )
        }
    }
}

@Composable
private fun SummaryPhotosGrid(photos: List<PhotoReportData>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .padding(16.dp)
    ) {
        Text(
            text = stringResource(Res.string.presale_visual_inspection_format, photos.size),
            color = AppWhite,
            fontSize = 15.sp,
            fontFamily = Montserrat,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        val chunkedPhotos = photos.chunked(4)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            chunkedPhotos.forEach { rowPhotos ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowPhotos.forEach { photo ->
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(AppCardBg)
                                .border(1.dp, AppTeal.copy(alpha = 0.4f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (photo.path.isNotEmpty()) {
                                AsyncImage(
                                    model = photo.path,
                                    contentDescription = photo.category,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = photo.category.take(4).uppercase(),
                                    color = AppTeal,
                                    fontSize = 11.sp,
                                    fontFamily = Montserrat,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryResultCard(
    title: String,
    message: String?,
    status: AnalysisStatus
) {
    val progressColor = status.getProgressColor()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(1.dp, progressColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                color = AppWhite,
                fontSize = 15.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(progressColor.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = when (status) {
                        AnalysisStatus.COMPLETED_SUCCESS -> stringResource(Res.string.presale_status_normal)
                        AnalysisStatus.COMPLETED_WARNING -> stringResource(Res.string.presale_status_warning)
                        AnalysisStatus.COMPLETED_ERROR -> stringResource(Res.string.presale_status_error)
                        else -> stringResource(Res.string.presale_status_skipped)
                    },
                    color = progressColor,
                    fontSize = 11.sp,
                    fontFamily = Montserrat,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        message?.let { msg ->
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = msg,
                color = AppGray,
                fontSize = 13.sp,
                fontFamily = Montserrat,
                lineHeight = 18.sp
            )
        }
    }
}

/**
 * Calculates the overall car condition score (0 to 100) based on diagnostic inspection data:
 * ...
 */
private fun calculateOverallScore(data: PreSaleReportData): Int {
    var score = 100f

    if (data.obdVinMatchAnalysis?.status == AnalysisStatus.COMPLETED_ERROR) {
        score -= 30f
    }
    if (data.manualVinAnalysis?.status == AnalysisStatus.COMPLETED_WARNING || data.manualVinAnalysis?.status == AnalysisStatus.COMPLETED_ERROR) {
        score -= 15f
    }

    // 1. DTC Faults penalty considering difficulty, diy_possible, and status
    data.dtcScan?.let { dtc ->
        dtc.faults.forEach { fault ->
            var faultPenalty = 15f

            val statusFactor = when (fault.status.uppercase()) {
                "PERMANENT" -> 1.25f
                "CONFIRMED" -> 1.0f
                "PENDING" -> 0.6f
                "HISTORY" -> 0.3f
                else -> 1.0f
            }
            faultPenalty *= statusFactor

            val diff = fault.difficulty?.lowercase()
            val diy = fault.diyPossible == true
            val difficultyFactor = when {
                diff == "easy" && diy -> 0.4f // minor/insignificant fault
                diff == "medium" -> 1.0f
                diff == "hard" || diff == "high" -> if (fault.diyPossible == false) 1.4f else 1.1f
                else -> 1.0f
            }
            faultPenalty *= difficultyFactor

            score -= faultPenalty
        }
    }

    // 2. Critical Powertrain & Emission Tests (High importance: Catalyst, DPF, Turbo Boost, Transmission Slip)
    val criticalTests = listOf<Any>(
        ColdAnalysisType.THROTTLE_SYNC,
        StationaryHotAnalysisType.CATALYST_EFFICIENCY,
        StationaryHotAnalysisType.DPF_DIFFERENTIAL,
        MotionAnalysisType.BOOST_UNDER_LOAD,
        MotionAnalysisType.TRANSMISSION_SLIP,
        MotionAnalysisType.MISFIRE_MOTION_CHECK
    )
    criticalTests.forEach { type ->
        val status = when (type) {
            is ColdAnalysisType -> data.dynamicCold[type]?.status
            is StationaryHotAnalysisType -> data.dynamicHotStationary[type]?.status
            is MotionAnalysisType -> data.dynamicHotMotion[type]?.status
            else -> null
        }
        when (status) {
            AnalysisStatus.COMPLETED_ERROR -> score -= 14f
            AnalysisStatus.COMPLETED_WARNING -> score -= 6f
            else -> {}
        }
    }

    // 3. Standard Engine & Fuel Tests (Medium importance)
    val standardTests = listOf<Any>(
        StationaryHotAnalysisType.IDLE_STABILITY,
        StationaryHotAnalysisType.STEP_LOAD,
        StationaryHotAnalysisType.KNOCK_SENSOR,
        MotionAnalysisType.FUEL_TRIMS_IN_MOTION
    )
    standardTests.forEach { type ->
        val status = when (type) {
            is StationaryHotAnalysisType -> data.dynamicHotStationary[type]?.status
            is MotionAnalysisType -> data.dynamicHotMotion[type]?.status
            else -> null
        }
        when (status) {
            AnalysisStatus.COMPLETED_ERROR -> score -= 10f
            AnalysisStatus.COMPLETED_WARNING -> score -= 4f
            else -> {}
        }
    }

    // 4. Secondary Checks / Battery / Multi-analysis
    data.multiAnalysis.values.forEach { res ->
        when (res.status) {
            AnalysisStatus.COMPLETED_ERROR -> score -= 5f
            AnalysisStatus.COMPLETED_WARNING -> score -= 2f
            else -> {}
        }
    }

    return score.toInt().coerceIn(0, 100)
}

@Composable
fun rememberEvaluatorMessage(res: AnalysisResultData): String {
    return when (res.messageKey) {
        "eval_anti_scam_skipped" -> stringResource(Res.string.eval_anti_scam_skipped)
        "eval_anti_scam_reset_now" -> stringResource(Res.string.eval_anti_scam_reset_now)
        "eval_anti_scam_recent_reset" -> stringResource(Res.string.eval_anti_scam_recent_reset, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_anti_scam_no_recent_reset" -> stringResource(Res.string.eval_anti_scam_no_recent_reset, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_battery_excellent" -> stringResource(Res.string.eval_battery_excellent, res.formatArgs.getOrNull(0) ?: "")
        "eval_battery_low" -> stringResource(Res.string.eval_battery_low, res.formatArgs.getOrNull(0) ?: "")
        "eval_battery_critical" -> stringResource(Res.string.eval_battery_critical, res.formatArgs.getOrNull(0) ?: "")
        "eval_battery_timeout" -> stringResource(Res.string.eval_battery_timeout)
        "eval_atmospheric_skipped" -> stringResource(Res.string.eval_atmospheric_skipped)
        "eval_atmospheric_aligned" -> stringResource(Res.string.eval_atmospheric_aligned, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_atmospheric_small_diff" -> stringResource(Res.string.eval_atmospheric_small_diff, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_atmospheric_error" -> stringResource(Res.string.eval_atmospheric_error, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_can_stable" -> stringResource(Res.string.eval_can_stable, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_can_limited" -> stringResource(Res.string.eval_can_limited, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_secondary_air_skipped" -> stringResource(Res.string.eval_secondary_air_skipped)
        "eval_secondary_air_inactive" -> stringResource(Res.string.eval_secondary_air_inactive)
        "eval_secondary_air_error" -> stringResource(Res.string.eval_secondary_air_error)
        "eval_secondary_air_ok" -> stringResource(Res.string.eval_secondary_air_ok)
        "eval_throttle_ok" -> stringResource(Res.string.eval_throttle_ok)
        "eval_throttle_critical" -> stringResource(Res.string.eval_throttle_critical, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_throttle_moderate" -> stringResource(Res.string.eval_throttle_moderate, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_throttle_perfect" -> stringResource(Res.string.eval_throttle_perfect, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_generator_critical" -> stringResource(Res.string.eval_generator_critical, res.formatArgs.getOrNull(0) ?: "")
        "eval_generator_significant" -> stringResource(Res.string.eval_generator_significant, res.formatArgs.getOrNull(0) ?: "", res.formatArgs.getOrNull(1) ?: "")
        "eval_generator_ok" -> stringResource(Res.string.eval_generator_ok, res.formatArgs.getOrNull(0) ?: "")
        "eval_idle_ok" -> stringResource(Res.string.eval_idle_ok)
        "eval_idle_critical_high" -> stringResource(Res.string.eval_idle_critical_high, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_idle_high" -> stringResource(Res.string.eval_idle_high, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_idle_low" -> stringResource(Res.string.eval_idle_low, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_idle_unstable" -> stringResource(Res.string.eval_idle_unstable, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0, res.formatArgs.getOrNull(1)?.toIntOrNull() ?: 0)
        "eval_idle_small_fluctuation" -> stringResource(Res.string.eval_idle_small_fluctuation, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0, res.formatArgs.getOrNull(1)?.toIntOrNull() ?: 0)
        "eval_idle_stable" -> stringResource(Res.string.eval_idle_stable, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0, res.formatArgs.getOrNull(1)?.toIntOrNull() ?: 0)
        "eval_catalyst_skipped" -> stringResource(Res.string.eval_catalyst_skipped)
        "eval_catalyst_success" -> stringResource(Res.string.eval_catalyst_success)
        "eval_catalyst_warning" -> stringResource(Res.string.eval_catalyst_warning)
        "eval_catalyst_error" -> stringResource(Res.string.eval_catalyst_error)
        "eval_knock_skipped" -> stringResource(Res.string.eval_knock_skipped)
        "eval_knock_ok" -> stringResource(Res.string.eval_knock_ok)
        "eval_knock_detected" -> stringResource(Res.string.eval_knock_detected, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_knock_none" -> stringResource(Res.string.eval_knock_none, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_step_load_failed" -> stringResource(Res.string.eval_step_load_failed)
        "eval_step_load_success" -> stringResource(Res.string.eval_step_load_success, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_step_load_warning" -> stringResource(Res.string.eval_step_load_warning, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_step_load_error" -> stringResource(Res.string.eval_step_load_error, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_dpf_skipped" -> stringResource(Res.string.eval_dpf_skipped)
        "eval_dpf_success" -> stringResource(Res.string.eval_dpf_success, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_dpf_warning" -> stringResource(Res.string.eval_dpf_warning, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_dpf_error" -> stringResource(Res.string.eval_dpf_error, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_motion_skipped" -> stringResource(Res.string.eval_motion_skipped)
        "eval_motion_transmission_ok" -> stringResource(Res.string.eval_motion_transmission_ok)
        "eval_motion_boost_ok" -> stringResource(Res.string.eval_motion_boost_ok, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_motion_trims_ok" -> stringResource(Res.string.eval_motion_trims_ok, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_motion_trims_warning" -> stringResource(Res.string.eval_motion_trims_warning, res.formatArgs.getOrNull(0)?.toIntOrNull() ?: 0)
        "eval_motion_misfire_ok" -> stringResource(Res.string.eval_motion_misfire_ok)
        "eval_motion_success" -> stringResource(Res.string.eval_motion_success)
        else -> res.message ?: res.status.name
    }
}

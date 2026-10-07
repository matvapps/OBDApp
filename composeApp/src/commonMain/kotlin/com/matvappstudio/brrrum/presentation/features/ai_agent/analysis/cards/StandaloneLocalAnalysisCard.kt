package com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.cards

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_vin_brand_label
import brrrum.composeapp.generated.resources.presale_vin_engine_cap_label
import brrrum.composeapp.generated.resources.presale_vin_fuel_label
import brrrum.composeapp.generated.resources.presale_vin_identification_result
import brrrum.composeapp.generated.resources.presale_vin_label
import brrrum.composeapp.generated.resources.presale_vin_model_label
import brrrum.composeapp.generated.resources.presale_vin_power_label
import brrrum.composeapp.generated.resources.presale_vin_undefined
import brrrum.composeapp.generated.resources.presale_vin_year_label
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.LocalAnalysisCategory
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.toColdType
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.toHotStationaryType
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.toLocalCategory
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.toMotionType
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model.toMultiType
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.AiRating
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.cleanRatingTag
import com.matvappstudio.brrrum.presentation.features.ai_agent.ui.components.parseRatingFromString
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ChartPoint
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisItem
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.DynamicColdAnalysisCard
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisCard
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisItem
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisCard
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisItem
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisCard
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisItem
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.VinReportData
import com.matvappstudio.brrrum.presentation.theme.AppCardBg
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import com.matvappstudio.brrrum.presentation.theme.AppWhite
import com.matvappstudio.brrrum.presentation.theme.Montserrat
import com.matvappstudio.brrrum.utils.PlatformUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject

@Composable
fun StandaloneLocalAnalysisCard(
    workflow: AnalysisWorkflow,
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val obdReader: KmpObdReader = koinInject()
    var liveData by remember { mutableStateOf<Map<String, Float>>(emptyMap()) }
    var chartHistory by remember { mutableStateOf<Map<String, List<ChartPoint>>>(emptyMap()) }
    var liveRpm by remember { mutableStateOf(0f) }
    var liveSpeed by remember { mutableStateOf(0f) }
    var liveThrottle by remember { mutableStateOf(0f) }
    var pedalPressesLeft by remember { mutableStateOf(3) }
    var pedalPressed by remember { mutableStateOf(false) }

    val startTime = remember { PlatformUtils.currentTimeMillis() }
    val isRunning = message.status == MessageStatus.ANALYZING

    DisposableEffect(workflow, isRunning) {
        if (isRunning && workflow.requiredPids.isNotEmpty()) {
            obdReader.setExtraPids(workflow.requiredPids)
        }
        val job = if (isRunning) {
            CoroutineScope(Dispatchers.Default).launch {
                obdReader.data.collect { data ->
                    when (data) {
                        is KmpObdReader.ObdData.PidValue -> {
                            val numVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull() ?: return@collect
                            val rawPid = data.pid.uppercase()
                            val pidCode = if (rawPid.length == 2) "01$rawPid" else rawPid

                            liveData = liveData + (pidCode to numVal)
                            if (pidCode == "010C") liveRpm = numVal
                            if (pidCode == "010D") liveSpeed = numVal
                            if (pidCode == "0111") liveThrottle = numVal

                            if (workflow == AnalysisWorkflow.COLD_THROTTLE_SYNC && (pidCode == "0111" || pidCode == "0149")) {
                                if (numVal > 30f && !pedalPressed) {
                                    pedalPressed = true
                                } else if (numVal < 10f && pedalPressed) {
                                    pedalPressed = false
                                    if (pedalPressesLeft > 0) pedalPressesLeft--
                                }
                            }

                            val time = PlatformUtils.currentTimeMillis() - startTime
                            chartHistory = chartHistory.toMutableMap().apply {
                                val list = this[pidCode].orEmpty().toMutableList()
                                list.add(ChartPoint(time, numVal))
                                if (list.size > 100) list.removeAt(0)
                                this[pidCode] = list
                            }
                        }
                        is KmpObdReader.ObdData.Voltage -> {
                            liveData = liveData + ("0142" to data.voltage)
                        }
                        else -> {}
                    }
                }
            }
        } else {
            null
        }
        onDispose {
            job?.cancel()
            if (isRunning) {
                obdReader.setExtraPids(emptyList())
            }
        }
    }

    val status = when (message.status) {
        MessageStatus.ANALYZING -> AnalysisStatus.RUNNING
        MessageStatus.COMPLETED -> {
            val text = message.fullAnalysis ?: message.text
            val rating = parseRatingFromString(text)
            when (rating) {
                AiRating.CRITICAL -> AnalysisStatus.COMPLETED_ERROR
                AiRating.WARNING -> AnalysisStatus.COMPLETED_WARNING
                else -> AnalysisStatus.COMPLETED_SUCCESS
            }
        }
        MessageStatus.FAILED -> AnalysisStatus.COMPLETED_ERROR
        else -> AnalysisStatus.IDLE
    }
    val category = workflow.toLocalCategory() ?: return

    Box(modifier = modifier) {
        when (category) {
            LocalAnalysisCategory.MULTI -> {
                val multiType = workflow.toMultiType() ?: return@Box
                AnalysisCard(
                    item = AnalysisItem(
                        type = multiType,
                        status = status,
                        resultMessage = message.text.cleanRatingTag().ifBlank { null }
                    )
                )
            }

            LocalAnalysisCategory.COLD -> {
                val coldType = workflow.toColdType() ?: return@Box
                var selectedLoadActions by remember { mutableStateOf<Set<StringResource>>(emptySet()) }

                DynamicColdAnalysisCard(
                    item = ColdAnalysisItem(
                        type = coldType,
                        status = status,
                        resultMessage = message.text.ifBlank { null },
                        pedalPressesLeft = pedalPressesLeft,
                        selectedLoadActions = selectedLoadActions,
                        isExpanded = status == AnalysisStatus.RUNNING,
                        hideChartWhenCompleted = true
                    ),
                    liveData = liveData,
                    chartHistory = chartHistory,
                    onToggleLoad = { actionRes ->
                        selectedLoadActions = if (selectedLoadActions.contains(actionRes)) {
                            selectedLoadActions - actionRes
                        } else {
                            selectedLoadActions + actionRes
                        }
                    },
                    onStartGenerator = {}
                )
            }

            LocalAnalysisCategory.HOT_STATIONARY -> {
                val hotType = workflow.toHotStationaryType() ?: return@Box
                StationaryHotAnalysisCard(
                    item = StationaryHotAnalysisItem(
                        type = hotType,
                        status = status,
                        resultMessage = message.text.ifBlank { null },
                        isExpanded = status == AnalysisStatus.RUNNING
                    ),
                    liveRpm = liveRpm,
                    rpmMax = 8000f,
                    onRetry = {}
                )
            }

            LocalAnalysisCategory.HOT_MOTION -> {
                val motionType = workflow.toMotionType() ?: return@Box
                var isWaitingConditions by remember { mutableStateOf(true) }
                var holdSecondsLeft by remember { mutableStateOf(10) }

                LaunchedEffect(status) {
                    if (status == AnalysisStatus.RUNNING) {
                        while (holdSecondsLeft > 0 && status == AnalysisStatus.RUNNING) {
                            delay(1000)
                            val currentMet = liveSpeed >= motionType.targetSpeedMin && liveThrottle >= motionType.targetThrottleMin
                            if (currentMet) {
                                isWaitingConditions = false
                                holdSecondsLeft--
                            } else {
                                isWaitingConditions = true
                            }
                        }
                    }
                }

                MotionAnalysisCard(
                    item = MotionAnalysisItem(
                        type = motionType,
                        status = status,
                        resultMessage = message.text.ifBlank { null },
                        isWaitingConditions = isWaitingConditions,
                        holdSecondsLeft = holdSecondsLeft,
                        isExpanded = status == AnalysisStatus.RUNNING
                    ),
                    liveSpeed = liveSpeed,
                    liveThrottle = liveThrottle
                )
            }

            LocalAnalysisCategory.VIN -> {
                VinAnalysisCard(message = message)
            }
        }
    }
}

@Composable
fun VinAnalysisCard(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val vinData = remember(message) { parseVinFromMessage(message) }
    val undefinedStr = stringResource(Res.string.presale_vin_undefined)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(AppCardBg)
            .border(1.dp, AppTeal, RoundedCornerShape(16.dp))
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(Res.string.presale_vin_identification_result),
                color = AppGreen,
                fontSize = 18.sp,
                fontFamily = Montserrat,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            VinResultRow(stringResource(Res.string.presale_vin_label), vinData.vin)
            VinResultRow(stringResource(Res.string.presale_vin_brand_label), vinData.brand ?: undefinedStr)
            VinResultRow(stringResource(Res.string.presale_vin_model_label), vinData.model ?: undefinedStr)
            VinResultRow(stringResource(Res.string.presale_vin_year_label), vinData.year ?: undefinedStr)

            val fuel = vinData.fuelType ?: vinData.specs["fuelType"]
            VinResultRow(stringResource(Res.string.presale_vin_fuel_label), fuel ?: undefinedStr)

            val cap = vinData.engineCapacity ?: vinData.specs["engineCapacity"]
            if (!cap.isNullOrBlank()) {
                val formattedCap = if (cap.endsWith("L", ignoreCase = true)) cap else "$cap L"
                VinResultRow(stringResource(Res.string.presale_vin_engine_cap_label), formattedCap)
            }

            val pwr = vinData.power ?: vinData.specs["power"]
            if (!pwr.isNullOrBlank()) {
                VinResultRow(stringResource(Res.string.presale_vin_power_label), pwr)
            }
        }
    }
}

@Composable
private fun VinResultRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = AppGray, fontFamily = Montserrat, fontSize = 15.sp)
        Text(
            text = value,
            color = AppWhite,
            fontFamily = Montserrat,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f).padding(start = 8.dp)
        )
    }
}

private fun parseVinFromMessage(message: ChatMessage): VinReportData {
    if (!message.fullAnalysis.isNullOrBlank()) {
        try {
            return Json.decodeFromString(VinReportData.serializer(), message.fullAnalysis)
        } catch (_: Exception) {}
    }
    var vin = ""
    var brand: String? = null
    var model: String? = null
    var year: String? = null
    var fuelType: String? = null
    var engineCapacity: String? = null
    var power: String? = null

    message.text.lines().forEach { line ->
        val trimmed = line.trim()
        when {
            trimmed.startsWith("VIN:", ignoreCase = true) -> vin = trimmed.substringAfter("VIN:").trim()
            trimmed.startsWith("Make:", ignoreCase = true) || trimmed.startsWith("Brand:", ignoreCase = true) -> brand = trimmed.substringAfter(":").trim()
            trimmed.startsWith("Model:", ignoreCase = true) -> model = trimmed.substringAfter(":").trim()
            trimmed.startsWith("Year:", ignoreCase = true) -> year = trimmed.substringAfter(":").trim()
            trimmed.startsWith("Fuel:", ignoreCase = true) -> fuelType = trimmed.substringAfter(":").trim()
            trimmed.startsWith("Engine:", ignoreCase = true) -> engineCapacity = trimmed.substringAfter(":").trim()
            trimmed.startsWith("Power:", ignoreCase = true) -> power = trimmed.substringAfter(":").trim()
        }
    }
    return VinReportData(
        vin = vin,
        brand = brand,
        model = model,
        year = year,
        fuelType = fuelType,
        engineCapacity = engineCapacity,
        power = power
    )
}

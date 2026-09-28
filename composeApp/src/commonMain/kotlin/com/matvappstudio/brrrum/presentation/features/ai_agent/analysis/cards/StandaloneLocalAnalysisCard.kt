package com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.cards

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.matvappstudio.brrrum.utils.PlatformUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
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
            val txt = message.text
            if (txt.contains("Критично", true) || txt.contains("Помилка", true) || txt.contains("Критичний", true) || txt.contains("Нестабільний", true) || txt.contains("низька", true)) {
                AnalysisStatus.COMPLETED_ERROR
            } else if (txt.contains("Помірне", true) || txt.contains("Невелике", true) || txt.contains("Завищені", true)) {
                AnalysisStatus.COMPLETED_WARNING
            } else {
                AnalysisStatus.COMPLETED_SUCCESS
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
                        resultMessage = message.text.ifBlank { null }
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
                        isExpanded = status == AnalysisStatus.RUNNING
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
                    liveThrottle = liveThrottle,
                    onSkip = {}
                )
            }

            LocalAnalysisCategory.VIN -> {
                // Standard text message for VIN
            }
        }
    }
}

package com.matvappstudio.brrrum.presentation.features.ai_agent

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_interrupted
import brrrum.composeapp.generated.resources.ai_agent_ask_add_dtc
import brrrum.composeapp.generated.resources.ai_agent_ask_add_freeze_frame
import brrrum.composeapp.generated.resources.ai_agent_select_car
import brrrum.composeapp.generated.resources.ai_agent_select_session
import brrrum.composeapp.generated.resources.ai_agent_confirm_analysis
import brrrum.composeapp.generated.resources.ai_agent_fetching_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_duration
import brrrum.composeapp.generated.resources.ai_agent_select_pids
import brrrum.composeapp.generated.resources.btn_continue_analysis
import brrrum.composeapp.generated.resources.btn_no
import brrrum.composeapp.generated.resources.btn_scan
import brrrum.composeapp.generated.resources.btn_start_over
import brrrum.composeapp.generated.resources.btn_yes
import brrrum.composeapp.generated.resources.duration_10_min
import brrrum.composeapp.generated.resources.duration_15_min
import brrrum.composeapp.generated.resources.duration_1_min
import brrrum.composeapp.generated.resources.duration_2_min
import brrrum.composeapp.generated.resources.duration_3_min
import brrrum.composeapp.generated.resources.duration_5_min
import brrrum.composeapp.generated.resources.duration_7_min
import brrrum.composeapp.generated.resources.immediately
import brrrum.composeapp.generated.resources.presale_btn_lets_go
import brrrum.composeapp.generated.resources.presale_car_passport_title
import brrrum.composeapp.generated.resources.presale_engine_warming_up_format
import brrrum.composeapp.generated.resources.presale_prepare_title
import brrrum.composeapp.generated.resources.presale_turn_on_engine
import com.matvappstudio.brrrum.domain.model.AnalysisInterval
import com.matvappstudio.brrrum.domain.model.AnalysisInterval.IMMEDIATELY
import com.matvappstudio.brrrum.domain.model.AnalysisInterval.MINUTES_1
import com.matvappstudio.brrrum.domain.model.AnalysisInterval.MINUTES_10
import com.matvappstudio.brrrum.domain.model.AnalysisInterval.MINUTES_15
import com.matvappstudio.brrrum.domain.model.AnalysisInterval.MINUTES_2
import com.matvappstudio.brrrum.domain.model.AnalysisInterval.MINUTES_3
import com.matvappstudio.brrrum.domain.model.AnalysisInterval.MINUTES_5
import com.matvappstudio.brrrum.domain.model.AnalysisInterval.MINUTES_7
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatOption
import com.matvappstudio.brrrum.domain.model.ChatOptionStyle
import com.matvappstudio.brrrum.domain.model.ChatStep
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.ChatUiType
import org.jetbrains.compose.resources.StringResource

class AiDecisionTree {

    fun getStep(
        stepId: ChatStepId, 
        intervals: List<AnalysisInterval> = emptyList(),
        supportedPids: List<String> = emptyList(),
        historyMode: Boolean = false,
        analysisFilter: ((AnalysisWorkflow) -> Boolean)? = null
    ): ChatStep {
        return when (stepId) {
            ChatStepId.LIST_ANALYSIS -> buildListAnalysisStep(supportedPids, historyMode, analysisFilter)
            ChatStepId.ANALYSIS_DURATION -> buildAnalysisDurationStep(intervals)
            ChatStepId.DTC_FETCHING -> buildDtcFetchingStep()
            ChatStepId.INPUT_DATA_SELECTION -> buildInputDataSelectionStep()
            ChatStepId.DTC_SELECTION -> buildDtcSelectionStep()
            ChatStepId.INTERRUPTED_ANALYSIS -> buildInterruptedAnalysisStep()
            ChatStepId.CONFIRM_ANALYSIS -> buildConfirmAnalysisStep()
            ChatStepId.ASK_ADD_DTC -> buildAskAddDtcStep()
            ChatStepId.CAR_SELECTION -> buildCarSelectionStep()
            ChatStepId.SESSION_SELECTION -> buildSessionSelectionStep()
            ChatStepId.ASK_ADD_FREEZE_FRAME -> buildAskAddFreezeFrameStep()
            ChatStepId.START_ENGINE -> buildStartEngineStep()
            ChatStepId.WAIT_FOR_TEMP -> buildWaitForTempStep()
            ChatStepId.PREPARE_TO_DRIVE -> buildPrepareToDriveStep()
            ChatStepId.VIN_SCAN_PROMPT -> buildVinScanPromptStep()
        }
    }

    private fun buildStartEngineStep() = ChatStep(
        id = ChatStepId.START_ENGINE,
        messageRes = Res.string.presale_turn_on_engine,
        options = emptyList()
    )

    private fun buildWaitForTempStep() = ChatStep(
        id = ChatStepId.WAIT_FOR_TEMP,
        messageRes = Res.string.presale_engine_warming_up_format,
        options = emptyList()
    )

    private fun buildPrepareToDriveStep() = ChatStep(
        id = ChatStepId.PREPARE_TO_DRIVE,
        messageRes = Res.string.presale_prepare_title,
        options = listOf(
            ChatOption("btn_lets_go", textRes = Res.string.presale_btn_lets_go)
        )
    )

    private fun buildVinScanPromptStep() = ChatStep(
        id = ChatStepId.VIN_SCAN_PROMPT,
        messageRes = Res.string.presale_car_passport_title,
        options = listOf(
            ChatOption("btn_scan_vin", textRes = Res.string.btn_scan)
        )
    )

    private fun buildAskAddFreezeFrameStep() = ChatStep(
        id = ChatStepId.ASK_ADD_FREEZE_FRAME,
        messageRes = Res.string.ai_agent_ask_add_freeze_frame,
        options = listOf(
            ChatOption("btn_yes", textRes = Res.string.btn_yes),
            ChatOption("btn_no", textRes = Res.string.btn_no, style = ChatOptionStyle.Secondary)
        )
    )

    private fun buildCarSelectionStep() = ChatStep(
        id = ChatStepId.CAR_SELECTION,
        messageRes = Res.string.ai_agent_select_car,
        uiType = ChatUiType.Buttons // We will populate options in ViewModel
    )

    private fun buildSessionSelectionStep() = ChatStep(
        id = ChatStepId.SESSION_SELECTION,
        messageRes = Res.string.ai_agent_select_session,
        uiType = ChatUiType.Buttons // We will populate options in ViewModel
    )

    private fun buildAskAddDtcStep() = ChatStep(
        id = ChatStepId.ASK_ADD_DTC,
        messageRes = Res.string.ai_agent_ask_add_dtc,
        options = listOf(
            ChatOption("btn_yes", textRes = Res.string.btn_yes),
            ChatOption("btn_no", textRes = Res.string.btn_no, style = ChatOptionStyle.Secondary)
        )
    )

    private fun buildListAnalysisStep(
        supportedPids: List<String>, 
        historyMode: Boolean,
        analysisFilter: ((AnalysisWorkflow) -> Boolean)? = null
    ) = ChatStep(
        id = ChatStepId.LIST_ANALYSIS,
        messageRes = null,
        options = AnalysisWorkflow.entries
            .filter { workflow -> workflow != AnalysisWorkflow.PRE_SALE }
            .filter { workflow -> analysisFilter?.invoke(workflow) ?: true }
            .map { workflow ->
                ChatOption(
                    id = "analysis_${workflow.name.lowercase()}",
                    textRes = workflow.titleRes,
                    isSupported = workflow.isSupportedForMode(supportedPids, historyMode)
                )
            }
    )

    private fun AnalysisWorkflow.isSupportedForMode(
        supportedPids: List<String>,
        historyMode: Boolean
    ): Boolean {
        if (!historyMode) return isSupported(supportedPids)
        if (isEmptyHistoryAnalysis(supportedPids)) return false
        if (requiresDtc && !supportedPids.contains("0101")) return false
        return isSupported(supportedPids)
    }

    private fun AnalysisWorkflow.isEmptyHistoryAnalysis(supportedPids: List<String>): Boolean {
        return requiredPids.isEmpty() && supportedPids.isEmpty()
    }

    private fun buildAnalysisDurationStep(intervals: List<AnalysisInterval>) = ChatStep(
        id = ChatStepId.ANALYSIS_DURATION,
        messageRes = Res.string.ai_agent_select_duration,
        options = if (intervals.isNotEmpty()) {
            intervals.map { interval ->
                ChatOption(
                    id = "duration_${interval.minutes}_min",
                    textRes = getDurationResId(interval)
                )
            }
        } else {
            listOf(
                ChatOption("duration_5_min", textRes = Res.string.duration_5_min),
                ChatOption("duration_10_min", textRes = Res.string.duration_10_min),
                ChatOption("duration_15_min", textRes = Res.string.duration_15_min)
            )
        }
    )

    private fun getDurationResId(interval: AnalysisInterval): StringResource {
        return when (interval) {
            MINUTES_1 -> Res.string.duration_1_min
            MINUTES_2 -> Res.string.duration_2_min
            MINUTES_3 -> Res.string.duration_3_min
            MINUTES_5 -> Res.string.duration_5_min
            MINUTES_7 -> Res.string.duration_7_min
            MINUTES_10 -> Res.string.duration_10_min
            MINUTES_15 -> Res.string.duration_15_min
            IMMEDIATELY -> Res.string.immediately
        }
    }

    private fun buildDtcFetchingStep() = ChatStep(
        id = ChatStepId.DTC_FETCHING,
        messageRes = Res.string.ai_agent_fetching_dtcs
    )

    private fun buildInputDataSelectionStep() = ChatStep(
        id = ChatStepId.INPUT_DATA_SELECTION,
        messageRes = Res.string.ai_agent_select_pids,
        uiType = ChatUiType.SearchableMultiSelect
    )

    private fun buildDtcSelectionStep() = ChatStep(
        id = ChatStepId.DTC_SELECTION,
        messageRes = Res.string.ai_agent_select_dtcs,
        uiType = ChatUiType.MultiSelect
    )

    private fun buildInterruptedAnalysisStep() = ChatStep(
        id = ChatStepId.INTERRUPTED_ANALYSIS,
        messageRes = Res.string.ai_agent_analysis_interrupted,
        options = listOf(
            ChatOption("btn_continue_analysis", textRes = Res.string.btn_continue_analysis),
            ChatOption("btn_start_over", textRes = Res.string.btn_start_over)
        )
    )

    private fun buildConfirmAnalysisStep() = ChatStep(
        id = ChatStepId.CONFIRM_ANALYSIS,
        messageRes = Res.string.ai_agent_confirm_analysis
    )
}

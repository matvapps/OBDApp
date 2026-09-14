package com.matvappstudio.brrrum.presentation.features.ai_agent

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_interrupted
import brrrum.composeapp.generated.resources.ai_agent_ask_add_dtc
import brrrum.composeapp.generated.resources.ai_agent_confirm_analysis
import brrrum.composeapp.generated.resources.ai_agent_fetching_dtcs
import brrrum.composeapp.generated.resources.ai_agent_greeting
import brrrum.composeapp.generated.resources.ai_agent_select_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_duration
import brrrum.composeapp.generated.resources.ai_agent_select_pids
import brrrum.composeapp.generated.resources.btn_continue_analysis
import brrrum.composeapp.generated.resources.btn_no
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
        historyMode: Boolean = false
    ): ChatStep {
        return when (stepId) {
            ChatStepId.LIST_ANALYSIS -> buildListAnalysisStep(supportedPids, historyMode)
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
        }
    }

    private fun buildAskAddFreezeFrameStep() = ChatStep(
        id = ChatStepId.ASK_ADD_FREEZE_FRAME,
        message = "Some selected faults have freeze frame data. Would you like to include it in the analysis?",
        options = listOf(
            ChatOption("btn_yes", textRes = Res.string.btn_yes),
            ChatOption("btn_no", textRes = Res.string.btn_no, style = ChatOptionStyle.Secondary)
        )
    )

    private fun buildCarSelectionStep() = ChatStep(
        id = ChatStepId.CAR_SELECTION,
        message = "Select car for analysis",
        uiType = ChatUiType.Buttons // We will populate options in ViewModel
    )

    private fun buildSessionSelectionStep() = ChatStep(
        id = ChatStepId.SESSION_SELECTION,
        message = "Select session to analyze",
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

    private fun buildListAnalysisStep(supportedPids: List<String>, historyMode: Boolean) = ChatStep(
        id = ChatStepId.LIST_ANALYSIS,
        messageRes = Res.string.ai_agent_greeting,
        options = AnalysisWorkflow.entries.map { workflow ->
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

package com.matvappstudio.brrrum.presentation.aiagent

import com.matvappstudio.brrrum.R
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
import com.matvappstudio.brrrum.domain.model.ChatStep
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.ChatUiType
import com.matvappstudio.brrrum.domain.util.IResourceManager

class AiDecisionTree(private val resourceManager: IResourceManager) {

    fun getStep(
        stepId: ChatStepId, 
        intervals: List<AnalysisInterval> = emptyList(),
        supportedPids: List<String> = emptyList()
    ): ChatStep {
        return when (stepId) {
            ChatStepId.LIST_ANALYSIS -> buildListAnalysisStep(supportedPids)
            ChatStepId.ANALYSIS_DURATION -> buildAnalysisDurationStep(intervals)
            ChatStepId.DTC_FETCHING -> buildDtcFetchingStep()
            ChatStepId.INPUT_DATA_SELECTION -> buildInputDataSelectionStep()
            ChatStepId.DTC_SELECTION -> buildDtcSelectionStep()
            ChatStepId.INTERRUPTED_ANALYSIS -> buildInterruptedAnalysisStep()
            ChatStepId.CONFIRM_ANALYSIS -> buildConfirmAnalysisStep()
        }
    }

    private fun buildListAnalysisStep(supportedPids: List<String>) = ChatStep(
        id = ChatStepId.LIST_ANALYSIS,
        message = resourceManager.getString(R.string.ai_agent_greeting),
        options = AnalysisWorkflow.values().map { workflow ->
            ChatOption(
                id = "analysis_${workflow.name.lowercase()}",
                text = resourceManager.getString(workflow.titleRes),
                isSupported = workflow.isSupported(supportedPids)
            )
        }
    )

    private fun buildAnalysisDurationStep(intervals: List<AnalysisInterval>) = ChatStep(
        id = ChatStepId.ANALYSIS_DURATION,
        message = resourceManager.getString(R.string.ai_agent_select_duration),
        options = if (intervals.isNotEmpty()) {
            intervals.map { interval ->
                ChatOption(
                    id = "duration_${interval.minutes}_min",
                    text = resourceManager.getString(getDurationResId(interval))
                )
            }
        } else {
            listOf(
                ChatOption("duration_5_min", resourceManager.getString(R.string.duration_5_min)),
                ChatOption("duration_10_min", resourceManager.getString(R.string.duration_10_min)),
                ChatOption("duration_15_min", resourceManager.getString(R.string.duration_15_min))
            )
        }
    )

    private fun getDurationResId(interval: AnalysisInterval): Int {
        return when (interval) {
            MINUTES_1 -> R.string.duration_1_min
            MINUTES_2 -> R.string.duration_2_min
            MINUTES_3 -> R.string.duration_3_min
            MINUTES_5 -> R.string.duration_5_min
            MINUTES_7 -> R.string.duration_7_min
            MINUTES_10 -> R.string.duration_10_min
            MINUTES_15 -> R.string.duration_15_min
            IMMEDIATELY -> R.string.immediately
        }
    }

    private fun buildDtcFetchingStep() = ChatStep(
        id = ChatStepId.DTC_FETCHING,
        message = resourceManager.getString(R.string.ai_agent_fetching_dtcs)
    )

    private fun buildInputDataSelectionStep() = ChatStep(
        id = ChatStepId.INPUT_DATA_SELECTION,
        message = resourceManager.getString(R.string.ai_agent_select_pids),
        uiType = ChatUiType.SearchableMultiSelect
    )

    private fun buildDtcSelectionStep() = ChatStep(
        id = ChatStepId.DTC_SELECTION,
        message = resourceManager.getString(R.string.ai_agent_select_dtcs),
        uiType = ChatUiType.MultiSelect
    )

    private fun buildInterruptedAnalysisStep() = ChatStep(
        id = ChatStepId.INTERRUPTED_ANALYSIS,
        message = resourceManager.getString(R.string.ai_agent_analysis_interrupted),
        options = listOf(
            ChatOption("btn_continue_analysis", resourceManager.getString(R.string.btn_continue_analysis)),
            ChatOption("btn_start_over", resourceManager.getString(R.string.btn_start_over))
        )
    )

    private fun buildConfirmAnalysisStep() = ChatStep(
        id = ChatStepId.CONFIRM_ANALYSIS,
        message = resourceManager.getString(R.string.ai_agent_confirm_analysis)
    )
}

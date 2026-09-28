package com.matvappstudio.brrrum.presentation.features.ai_agent.helpers

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_interrupted
import com.matvappstudio.brrrum.data.local.db.dao.ChatDao
import com.matvappstudio.brrrum.domain.model.AnalysisInterval
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.model.ChatMessage
import com.matvappstudio.brrrum.domain.model.ChatStep
import com.matvappstudio.brrrum.domain.model.ChatStepId
import com.matvappstudio.brrrum.domain.model.MessageSender
import com.matvappstudio.brrrum.domain.model.MessageStatus
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.ai_agent.AiDecisionTree
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.first

data class RestoredContext(
    var workflow: AnalysisWorkflow? = null,
    var interval: AnalysisInterval? = null,
    var selectedPids: List<String> = emptyList(),
    var selectedDtcs: List<String> = emptyList()
)

class AiAgentHistoryRestorer(
    private val chatDao: ChatDao,
    private val decisionTree: AiDecisionTree,
    private val obdReader: KmpObdReader
) {

    suspend fun restoreWorkflowFromMessages(
        messages: List<ChatMessage>,
        onSetStep: (ChatStep?) -> Unit,
        onResetWorkflow: () -> Unit,
        onUpdateContext: (RestoredContext) -> Unit,
        onShowDtcSelection: () -> Unit,
        onShowInputDataSelection: suspend () -> Unit,
        onInsertMessage: suspend (ChatMessage) -> Long
    ) {
        if (messages.isEmpty()) {
            onSetStep(decisionTree.getStep(ChatStepId.LIST_ANALYSIS, supportedPids = obdReader.getSupportedPidCommands()))
            return
        }

        val latestAnalysis = messages.firstOrNull {
            it.sender == MessageSender.AGENT && it.analysisType != null
        }
        if (latestAnalysis != null && (latestAnalysis.status == MessageStatus.COMPLETED || latestAnalysis.status == MessageStatus.FAILED)) {
            onResetWorkflow()
            onSetStep(decisionTree.getStep(ChatStepId.LIST_ANALYSIS, supportedPids = obdReader.getSupportedPidCommands()))
            return
        }

        val interrupted = messages.firstOrNull {
            it.sender == MessageSender.AGENT &&
                    it.status == MessageStatus.ANALYZING &&
                    it.analysisType != null
        }
        if (interrupted != null) {
            onResetWorkflow()
            onSetStep(decisionTree.getStep(ChatStepId.LIST_ANALYSIS, supportedPids = obdReader.getSupportedPidCommands()))
            return
        }

        val latestResetOrAnalysisTimestamp = messages.firstOrNull {
            (it.sender == MessageSender.USER && it.optionId == "btn_start_over") ||
                    (it.sender == MessageSender.AGENT && it.analysisType != null)
        }?.timestamp

        val restoredContext = reconstructWorkflowContext(messages)
        onUpdateContext(restoredContext)

        val latestPrompt = messages.firstOrNull {
            it.sender == MessageSender.AGENT &&
                    it.status == MessageStatus.SENT &&
                    it.stepId != null &&
                    (latestResetOrAnalysisTimestamp == null ||
                            it.timestamp > latestResetOrAnalysisTimestamp)
        }
        if (latestPrompt != null && latestPrompt.stepId != ChatStepId.LIST_ANALYSIS) {
            restoreStep(
                lastMessage = latestPrompt,
                restoredContext = restoredContext,
                onSetStep = onSetStep,
                onShowDtcSelection = onShowDtcSelection,
                onShowInputDataSelection = onShowInputDataSelection,
                onInsertMessage = onInsertMessage
            )
        } else {
            onResetWorkflow()
            onSetStep(decisionTree.getStep(ChatStepId.LIST_ANALYSIS, supportedPids = obdReader.getSupportedPidCommands()))
        }
    }

    fun reconstructWorkflowContext(
        messages: List<ChatMessage>,
        stopAtMessageId: Long? = null
    ): RestoredContext {
        val ctx = RestoredContext()
        val chronological = messages.asReversed()
        val stopIndex = chronological.indexOfLast {
            (it.sender == MessageSender.USER && (it.optionId == "btn_start_over" || it.optionId?.startsWith("analysis_") == true)) ||
                    (it.sender == MessageSender.AGENT &&
                            it.analysisType != null &&
                            it.id != stopAtMessageId)
        }
        val sessionMessages = chronological.drop(stopIndex + 1)

        Napier.d("AiAgentHistoryRestorer: Reconstructing context from ${sessionMessages.size} messages")

        sessionMessages.forEach { msg ->
            msg.analysisType?.let {
                ctx.workflow = it
                if (ctx.interval == null) ctx.interval = it.interval
            }

            if (msg.optionId?.startsWith("analysis_") == true) {
                ctx.workflow = AnalysisWorkflow.fromId(msg.optionId.removePrefix("analysis_"))
                ctx.interval = ctx.workflow?.interval
            }

            when (msg.stepId) {
                ChatStepId.DTC_SELECTION -> ctx.selectedDtcs = msg.selectedIds ?: emptyList()
                ChatStepId.INPUT_DATA_SELECTION -> ctx.selectedPids = msg.selectedIds ?: emptyList()
                ChatStepId.ANALYSIS_DURATION -> {
                    msg.optionId?.let { optId ->
                        AnalysisInterval.fromId(optId)?.let { ctx.interval = it }
                    }
                }
                ChatStepId.LIST_ANALYSIS -> {
                    if (msg.status == MessageStatus.ANALYZING && msg.analysisType != null) {
                        ctx.workflow = msg.analysisType
                        if (msg.analysisType.requiresDtc) {
                            ctx.selectedDtcs = msg.selectedIds.orEmpty()
                        } else {
                            ctx.selectedPids = msg.selectedIds.orEmpty()
                        }
                    }
                }
                else -> {}
            }
        }

        return ctx
    }

    suspend fun restoreStep(
        lastMessage: ChatMessage,
        restoredContext: RestoredContext,
        onSetStep: (ChatStep?) -> Unit,
        onShowDtcSelection: () -> Unit,
        onShowInputDataSelection: suspend () -> Unit,
        onInsertMessage: suspend (ChatMessage) -> Long
    ) {
        if (lastMessage.status == MessageStatus.ANALYZING) {
            restoreInterruptedAnalysis(lastMessage, onSetStep, onInsertMessage)
            return
        }

        val stepId = lastMessage.stepId
        if (lastMessage.sender == MessageSender.AGENT && stepId != null) {
            onSetStep(
                decisionTree.getStep(
                    stepId,
                    restoredContext.workflow?.availableIntervals ?: emptyList(),
                    obdReader.getSupportedPidCommands()
                )
            )

            when (stepId) {
                ChatStepId.DTC_SELECTION -> onShowDtcSelection()
                ChatStepId.INPUT_DATA_SELECTION -> onShowInputDataSelection()
                else -> {}
            }
            return
        }

        onSetStep(
            decisionTree.getStep(
                ChatStepId.LIST_ANALYSIS,
                supportedPids = obdReader.getSupportedPidCommands()
            )
        )
    }

    private suspend fun restoreInterruptedAnalysis(
        message: ChatMessage,
        onSetStep: (ChatStep?) -> Unit,
        onInsertMessage: suspend (ChatMessage) -> Long
    ) {
        onSetStep(decisionTree.getStep(ChatStepId.INTERRUPTED_ANALYSIS))
        val messages = chatDao.getAllMessages().first()
        val hasPrompt = messages.any {
            it.sender == MessageSender.AGENT &&
                    it.status == MessageStatus.SENT &&
                    it.stepId == ChatStepId.INTERRUPTED_ANALYSIS
        }
        if (!hasPrompt) {
            onInsertMessage(
                ChatMessage(
                    sender = MessageSender.AGENT,
                    resId = Res.string.ai_agent_analysis_interrupted,
                    stepId = ChatStepId.INTERRUPTED_ANALYSIS,
                    analysisType = message.analysisType
                )
            )
        }
    }
}

package com.matvappstudio.brrrum.presentation.features.ai_agent

import com.matvappstudio.brrrum.domain.model.ChatStepId
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AiDecisionTreeTest {

    private val decisionTree = AiDecisionTree()

    @Test
    fun historyModeOnlyEnablesAnalysesAvailableInSession() {
        val step = decisionTree.getStep(
            stepId = ChatStepId.LIST_ANALYSIS,
            supportedPids = listOf("0105", "010C", "010D"),
            historyMode = true
        )

        val options = step.options.associateBy { it.id }
        assertTrue(options.getValue("analysis_input_data").isSupported)
        assertFalse(options.getValue("analysis_cooling_system").isSupported)
        assertFalse(options.getValue("analysis_dtc").isSupported)
    }

    @Test
    fun historyModeEnablesDtcAnalysisWhenSessionContainsFaultData() {
        val step = decisionTree.getStep(
            stepId = ChatStepId.LIST_ANALYSIS,
            supportedPids = listOf("0105", "0101", "01A6"),
            historyMode = true
        )

        val options = step.options.associateBy { it.id }
        assertTrue(options.getValue("analysis_dtc").isSupported)
    }

    @Test
    fun liveModeKeepsExistingDtcAvailabilityRules() {
        val step = decisionTree.getStep(
            stepId = ChatStepId.LIST_ANALYSIS,
            supportedPids = emptyList(),
            historyMode = false
        )

        val options = step.options.associateBy { it.id }
        assertTrue(options.getValue("analysis_dtc").isSupported)
    }
}

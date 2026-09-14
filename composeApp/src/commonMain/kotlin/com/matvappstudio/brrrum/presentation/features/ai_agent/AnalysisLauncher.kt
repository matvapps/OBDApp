package com.matvappstudio.brrrum.presentation.features.ai_agent

import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow

import kotlinx.coroutines.flow.StateFlow

interface AnalysisLauncher {
    val activeAnalysisProgress: StateFlow<List<Float>>
    fun executeAnalysis(
        messageId: Long, 
        workflow: AnalysisWorkflow, 
        selectedIds: List<String>? = null, 
        duration: Long,
        sessionId: Long? = null,
        includeFreezeFrame: Boolean = false
    )
    fun stopAnalysis(messageId: Long)
}

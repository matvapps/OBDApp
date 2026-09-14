package com.matvappstudio.brrrum.presentation.features.ai_agent

import com.matvappstudio.brrrum.presentation.features.ai_agent.AnalysisProgressReporter

class IosAnalysisProgressReporter : AnalysisProgressReporter {
    override fun showProgress(messageId: Long, title: String, progress: Int, statusText: String?) {
        // iOS implementation for notifications/status bar if needed
    }

    override fun showCompleted(messageId: Long, title: String) {
    }

    override fun showFailed(messageId: Long, title: String, errorText: String) {
    }

    override fun hideProgress(messageId: Long) {
    }
}

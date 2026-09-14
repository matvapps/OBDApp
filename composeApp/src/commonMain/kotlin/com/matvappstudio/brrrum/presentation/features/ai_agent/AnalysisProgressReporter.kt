package com.matvappstudio.brrrum.presentation.features.ai_agent

interface AnalysisProgressReporter {
    fun showProgress(messageId: Long, title: String, progress: Int, statusText: String? = null)
    fun showCompleted(messageId: Long, title: String)
    fun showFailed(messageId: Long, title: String, errorText: String)
    fun hideProgress(messageId: Long)
}

object NoOpProgressReporter : AnalysisProgressReporter {
    override fun showProgress(messageId: Long, title: String, progress: Int, statusText: String?) {}
    override fun showCompleted(messageId: Long, title: String) {}
    override fun showFailed(messageId: Long, title: String, errorText: String) {}
    override fun hideProgress(messageId: Long) {}
}

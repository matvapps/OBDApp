package com.matvappstudio.brrrum.utils.analytics

import com.matvappstudio.brrrum.data.remote.api.UsageMetadata
import io.github.aakira.napier.Napier

object AnalyticsManager {
    var userId: String = "guest"
        set(value) {
            field = value
            PlatformAnalytics.setUserId(value)
        }

    private fun tag(): String = "[User: $userId]"

    private fun track(event: String, params: Map<String, Any?> = emptyMap()) {
        val fullParams = params + ("user_id" to userId)
        Napier.i("Analytics ${tag()} [Event]: $event -> $fullParams")
        PlatformAnalytics.logEvent(event.lowercase(), fullParams)
    }

    fun logAnalysisOrTestStarted(workflowName: String, isAi: Boolean) {
        track("analysis_or_test_started", mapOf("workflow" to workflowName, "is_ai" to isAi))
    }

    fun logTestCompleted(testName: String, status: String) {
        track("test_completed", mapOf("test_name" to testName, "status" to status))
    }

    fun logAnalysisCompleted(workflowName: String, resultSummary: String, usage: UsageMetadata?) {
        val promptTokens = usage?.promptTokenCount ?: 0
        val candidateTokens = usage?.candidatesTokenCount ?: 0
        val totalTokens = usage?.totalTokenCount ?: 0
        track("analysis_completed", mapOf(
            "workflow" to workflowName,
            "prompt_tokens" to promptTokens,
            "candidate_tokens" to candidateTokens,
            "total_tokens" to totalTokens,
            "summary" to resultSummary
        ))
    }

    fun logAnalysisInterrupted(workflowName: String, reason: String) {
        track("analysis_interrupted", mapOf("workflow" to workflowName, "reason" to reason))
    }

    fun logAnalysisFailed(workflowName: String, error: String) {
        track("analysis_failed", mapOf("workflow" to workflowName, "error" to error))
    }

    fun logScreenView(screenName: String) {
        track("screen_view", mapOf("screen_name" to screenName))
    }

    fun logAddChart(chartTitle: String, pids: List<String>) {
        track("add_chart", mapOf("chart_title" to chartTitle, "pids" to pids.joinToString(",")))
    }

    fun logAddDevice(deviceName: String, pids: List<String>) {
        track("add_device", mapOf("device_name" to deviceName, "pids" to pids.joinToString(",")))
    }

    fun logCarAdded(carMake: String, carModel: String) {
        track("car_added", mapOf("car_make" to carMake, "car_model" to carModel))
    }

    fun logDtcScanned(faultCount: Int, codes: List<String>) {
        track("dtc_scanned", mapOf("fault_count" to faultCount, "codes" to codes.joinToString(",")))
    }

    fun logPreSaleReportGenerated(score: Int) {
        track("presale_report_generated", mapOf("score" to score))
    }

    fun logPaywallShown(featureName: String) {
        track("paywall_shown", mapOf("feature_name" to featureName))
    }

    fun logTokenPurchased(packId: String) {
        track("token_purchased", mapOf("pack_id" to packId))
    }

    fun logSubscriptionUpgraded(tier: String) {
        track("subscription_upgraded", mapOf("tier" to tier))
    }

    fun logCarSelected(carName: String) {
        track("car_selected", mapOf("car_name" to carName))
    }

    fun logFreezeFrameLoaded(dtcCode: String) {
        track("freeze_frame_loaded", mapOf("dtc_code" to dtcCode))
    }

    fun logObdConnected(adapterName: String, carName: String, isProMode: Boolean) {
        track("obd_connected", mapOf(
            "adapter_name" to adapterName,
            "car_name" to carName,
            "is_pro_mode" to isProMode
        ))
    }
}

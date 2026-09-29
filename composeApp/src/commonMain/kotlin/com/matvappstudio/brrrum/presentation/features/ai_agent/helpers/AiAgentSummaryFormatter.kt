package com.matvappstudio.brrrum.presentation.features.ai_agent.helpers

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.analysis_summary_all_sensors
import brrrum.composeapp.generated.resources.analysis_summary_dtc_codes
import brrrum.composeapp.generated.resources.analysis_summary_pids
import brrrum.composeapp.generated.resources.analysis_summary_with_time
import brrrum.composeapp.generated.resources.duration_min_format
import brrrum.composeapp.generated.resources.duration_sec_format
import brrrum.composeapp.generated.resources.label_analysis
import brrrum.composeapp.generated.resources.label_freeze_frame_included
import brrrum.composeapp.generated.resources.label_history
import com.matvappstudio.brrrum.domain.model.AnalysisInterval
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.domain.repository.PidsRepository
import kotlinx.coroutines.flow.first
import org.jetbrains.compose.resources.getString

object AiAgentSummaryFormatter {

    suspend fun formatSummary(
        workflow: AnalysisWorkflow?,
        selectedPids: List<String>,
        selectedDtcs: List<String>,
        currentInterval: AnalysisInterval?,
        isHistoryMode: Boolean,
        addFreezeDataRequested: Boolean,
        pidsRepo: PidsRepository
    ): String {
        val wf = workflow ?: AnalysisWorkflow.DTC
        val title = (if (isHistoryMode) getString(Res.string.label_history) else "") + getString(wf.titleRes)

        val sb = StringBuilder()
        val analysisLabel = getString(Res.string.label_analysis)
        sb.append("$analysisLabel: $title\n")

        if (wf != AnalysisWorkflow.DTC) {
            val sensorLabel = getString(Res.string.analysis_summary_pids)
            val pidsToDisplay = if (selectedPids.isNotEmpty()) selectedPids else wf.requiredPids
            val params = if ((wf == AnalysisWorkflow.FULL || pidsToDisplay.isEmpty()) && selectedPids.isEmpty()) {
                getString(Res.string.analysis_summary_all_sensors)
            } else {
                formatPidNames(pidsToDisplay, pidsRepo)
            }
            sb.append("$sensorLabel: $params\n")

            val currentInt = currentInterval
            val timeStr = if (isHistoryMode) "" else if (currentInt != null && currentInt != AnalysisInterval.IMMEDIATELY) {
                getDurationText(currentInt)
            } else if (wf.interval != AnalysisInterval.IMMEDIATELY) {
                getDurationText(wf.interval)
            } else ""

            if (timeStr.isNotEmpty()) {
                sb.append(getString(Res.string.analysis_summary_with_time, timeStr) + "\n")
            }
        }

        if (wf == AnalysisWorkflow.DTC || selectedDtcs.isNotEmpty()) {
            val dtcLabel = getString(Res.string.analysis_summary_dtc_codes)
            val dtcs = if (selectedDtcs.isNotEmpty()) selectedDtcs.joinToString(", ") else getString(Res.string.analysis_summary_all_sensors)
            sb.append("$dtcLabel: $dtcs\n")
            if (addFreezeDataRequested) {
                sb.append(getString(Res.string.label_freeze_frame_included) + "\n")
            }
        }

        return sb.toString().trim()
    }

    suspend fun formatPidNames(pidIds: List<String>, pidsRepo: PidsRepository): String {
        val pidMap = pidsRepo.getPids().first().associateBy { it.pidCode }
        return pidIds.joinToString(", ") { pidId ->
            val normalizedId = if (pidId.length == 2) "01$pidId" else pidId
            val pid = pidMap[normalizedId] ?: pidMap[pidId]
            pid?.shortName?.takeIf { it.isNotBlank() }
                ?: pid?.name?.takeIf { it.isNotBlank() }
                ?: pidId
        }
    }

    suspend fun getDurationText(interval: AnalysisInterval): String {
        val seconds = interval.toMillis() / 1000
        return if (seconds >= 60) {
            getString(Res.string.duration_min_format, (seconds / 60).toInt())
        } else {
            getString(Res.string.duration_sec_format, seconds.toInt())
        }
    }
}

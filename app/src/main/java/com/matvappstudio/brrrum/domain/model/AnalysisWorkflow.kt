package com.matvappstudio.brrrum.domain.model

import com.matvappstudio.brrrum.R

enum class AnalysisWorkflow(
    val titleRes: Int,
    val interval: AnalysisInterval = AnalysisInterval.MINUTES_1,
    val availableIntervals: List<AnalysisInterval> = emptyList(),
    val requiredSteps: List<ChatStepId> = emptyList(),
    val requiredPids: List<String> = emptyList(),
    val requiresDtc: Boolean = false
) {
    DTC(
        titleRes = R.string.analysis_dtc,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.DTC_FETCHING),
        requiresDtc = true,
        requiredPids = listOf("0101", "01A6")
    ),
    INPUT_DATA(
        titleRes = R.string.analysis_input_data,
        interval = AnalysisInterval.MINUTES_2,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.INPUT_DATA_SELECTION, ChatStepId.ANALYSIS_DURATION)
    ),
    FULL(
        titleRes = R.string.analysis_full,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0101", "01A6")
    ),
    FUEL_CONSUMPTION(
        titleRes = R.string.analysis_fuel_consumption,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0110", "010C", "010D", "0111", "0106", "0107", "010F", "0105")
    ),
    COOLING_SYSTEM(
        titleRes = R.string.analysis_cooling_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0105", "010F", "010C")
    ),
    O2_SENSOR(
        titleRes = R.string.analysis_o2_sensor,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0114", "0115")
    ),
    FUEL_SYSTEM(
        titleRes = R.string.analysis_fuel_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0103", "0110", "010B")
    ),
    IGNITION_SYSTEM(
        titleRes = R.string.analysis_ignition_system,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiresDtc = true,
        requiredPids = listOf("010C", "010D", "0113")
    ),
    ENGINE_PERFORMANCE(
        titleRes = R.string.analysis_engine_performance,
        interval = AnalysisInterval.MINUTES_7,
        availableIntervals = listOf(AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_7, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("010C", "010D", "0110", "010F")
    ),
    EGR_SYSTEM(
        titleRes = R.string.analysis_egr_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("012C", "012D")
    ),
    FUEL_TRIMS(
        titleRes = R.string.analysis_fuel_trims,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0106", "0107")
    );

    companion object {
        fun fromId(id: String): AnalysisWorkflow? = values().find { it.name.lowercase() == id.lowercase() }
    }

    fun isSupported(supportedPids: List<String>): Boolean {
        if (requiredPids.isEmpty()) return true
        // Some PIDs like 0101 (Monitor Status) and 01A6 (Odometer) might not be reported 
        // in the supported bitmap but are still useful to try. We ignore them for the support check.
        val criticalPids = requiredPids.filter { it != "0101" && it != "01A6" }
        if (criticalPids.isEmpty()) return true
        
        return supportedPids.containsAll(criticalPids)
    }
}

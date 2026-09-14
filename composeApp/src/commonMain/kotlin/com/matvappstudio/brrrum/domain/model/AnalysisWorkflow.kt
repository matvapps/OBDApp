package com.matvappstudio.brrrum.domain.model

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.analysis_cooling_system
import brrrum.composeapp.generated.resources.analysis_dtc
import brrrum.composeapp.generated.resources.analysis_egr_system
import brrrum.composeapp.generated.resources.analysis_engine_performance
import brrrum.composeapp.generated.resources.analysis_fuel_consumption
import brrrum.composeapp.generated.resources.analysis_fuel_system
import brrrum.composeapp.generated.resources.analysis_fuel_trims
import brrrum.composeapp.generated.resources.analysis_full
import brrrum.composeapp.generated.resources.analysis_ignition_system
import brrrum.composeapp.generated.resources.analysis_input_data
import brrrum.composeapp.generated.resources.analysis_o2_sensor
import org.jetbrains.compose.resources.StringResource

enum class AnalysisWorkflow(
    val titleRes: StringResource,
    val interval: AnalysisInterval = AnalysisInterval.MINUTES_1,
    val availableIntervals: List<AnalysisInterval> = emptyList(),
    val requiredSteps: List<ChatStepId> = emptyList(),
    val requiredPids: List<String> = emptyList(),
    val requiresDtc: Boolean = false
) {
    DTC(
        titleRes = Res.string.analysis_dtc,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.DTC_FETCHING),
        requiresDtc = true,
        requiredPids = listOf("0101", "01A6")
    ),
    INPUT_DATA(
        titleRes = Res.string.analysis_input_data,
        interval = AnalysisInterval.MINUTES_2,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.INPUT_DATA_SELECTION, ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION)
    ),
    FULL(
        titleRes = Res.string.analysis_full,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiresDtc = true,
        requiredPids = emptyList() // Will use all supported
    ),
    FUEL_CONSUMPTION(
        titleRes = Res.string.analysis_fuel_consumption,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0110", "010C", "010D", "0111", "0106", "0107", "010F", "0105")
    ),
    COOLING_SYSTEM(
        titleRes = Res.string.analysis_cooling_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0105", "010F", "010C")
    ),
    O2_SENSOR(
        titleRes = Res.string.analysis_o2_sensor,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0114", "0115")
    ),
    FUEL_SYSTEM(
        titleRes = Res.string.analysis_fuel_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0103", "0110", "010B")
    ),
    IGNITION_SYSTEM(
        titleRes = Res.string.analysis_ignition_system,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiresDtc = true,
        requiredPids = listOf("010C", "010D", "0113")
    ),
    ENGINE_PERFORMANCE(
        titleRes = Res.string.analysis_engine_performance,
        interval = AnalysisInterval.MINUTES_7,
        availableIntervals = listOf(AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_7, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("010C", "010D", "0110", "010F")
    ),
    EGR_SYSTEM(
        titleRes = Res.string.analysis_egr_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("012C", "012D")
    ),
    FUEL_TRIMS(
        titleRes = Res.string.analysis_fuel_trims,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0106", "0107")
    );

    companion object {
        fun fromId(id: String): AnalysisWorkflow? = entries.find { it.name.lowercase() == id.lowercase() }
    }

    fun isSupported(supportedPids: List<String>): Boolean {
        if (requiredPids.isEmpty()) return true
        val criticalPids = requiredPids.filter { it != "0101" && it != "01A6" }
        if (criticalPids.isEmpty()) return true
        
        return supportedPids.containsAll(criticalPids)
    }
}

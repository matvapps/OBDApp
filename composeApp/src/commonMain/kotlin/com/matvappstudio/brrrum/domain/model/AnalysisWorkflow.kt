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
import brrrum.composeapp.generated.resources.pre_sale_analysis
import brrrum.composeapp.generated.resources.presale_car_passport_title
import brrrum.composeapp.generated.resources.presale_cold_generator_load_title
import brrrum.composeapp.generated.resources.presale_cold_secondary_air_title
import brrrum.composeapp.generated.resources.presale_cold_throttle_sync_title
import brrrum.composeapp.generated.resources.presale_hot_stat_catalyst_title
import brrrum.composeapp.generated.resources.presale_hot_stat_dpf_title
import brrrum.composeapp.generated.resources.presale_hot_stat_idle_title
import brrrum.composeapp.generated.resources.presale_hot_stat_knock_title
import brrrum.composeapp.generated.resources.presale_hot_stat_step_load_title
import brrrum.composeapp.generated.resources.presale_motion_boost_title
import brrrum.composeapp.generated.resources.presale_motion_misfire_title
import brrrum.composeapp.generated.resources.presale_motion_slip_title
import brrrum.composeapp.generated.resources.presale_motion_trims_title
import brrrum.composeapp.generated.resources.presale_multi_anti_scam_title
import brrrum.composeapp.generated.resources.presale_multi_atmospheric_title
import brrrum.composeapp.generated.resources.presale_multi_battery_title
import brrrum.composeapp.generated.resources.presale_multi_can_title
import org.jetbrains.compose.resources.StringResource

enum class AnalysisWorkflow(
    val titleRes: StringResource,
    val interval: AnalysisInterval = AnalysisInterval.MINUTES_1,
    val availableIntervals: List<AnalysisInterval> = emptyList(),
    val requiredSteps: List<ChatStepId> = emptyList(),
    val requiredPids: List<String> = emptyList(),
    val requiresDtc: Boolean = false,
    val tokenCost: Int
) {
    DTC(
        titleRes = Res.string.analysis_dtc,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.DTC_FETCHING),
        requiresDtc = true,
        requiredPids = listOf("0101", "01A6"),
        tokenCost = 10
    ),
    INPUT_DATA(
        titleRes = Res.string.analysis_input_data,
        interval = AnalysisInterval.MINUTES_2,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.INPUT_DATA_SELECTION, ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        tokenCost = 20
    ),
    FULL(
        titleRes = Res.string.analysis_full,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiresDtc = true,
        requiredPids = emptyList(), // Will use all supported
        tokenCost = 30
    ),
    FUEL_CONSUMPTION(
        titleRes = Res.string.analysis_fuel_consumption,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0110", "010C", "010D", "0111", "0106", "0107", "010F", "0105"),
        tokenCost = 30
    ),
    COOLING_SYSTEM(
        titleRes = Res.string.analysis_cooling_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0105", "010F", "010C"),
        tokenCost = 20
    ),
    O2_SENSOR(
        titleRes = Res.string.analysis_o2_sensor,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0114", "0115"),
        tokenCost = 25
    ),
    FUEL_SYSTEM(
        titleRes = Res.string.analysis_fuel_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0103", "0110", "010B"),
        tokenCost = 30
    ),
    IGNITION_SYSTEM(
        titleRes = Res.string.analysis_ignition_system,
        interval = AnalysisInterval.MINUTES_3,
        availableIntervals = listOf(AnalysisInterval.MINUTES_1, AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_5),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiresDtc = true,
        requiredPids = listOf("010C", "010D", "0113"),
        tokenCost = 25
    ),
    ENGINE_PERFORMANCE(
        titleRes = Res.string.analysis_engine_performance,
        interval = AnalysisInterval.MINUTES_7,
        availableIntervals = listOf(AnalysisInterval.MINUTES_3, AnalysisInterval.MINUTES_7, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("010C", "010D", "0110", "010F"),
        tokenCost = 30
    ),
    EGR_SYSTEM(
        titleRes = Res.string.analysis_egr_system,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_10),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("012C", "012D"),
        tokenCost = 25
    ),
    FUEL_TRIMS(
        titleRes = Res.string.analysis_fuel_trims,
        interval = AnalysisInterval.MINUTES_5,
        availableIntervals = listOf(AnalysisInterval.MINUTES_2, AnalysisInterval.MINUTES_5, AnalysisInterval.MINUTES_15),
        requiredSteps = listOf(ChatStepId.ASK_ADD_DTC, ChatStepId.ANALYSIS_DURATION),
        requiredPids = listOf("0106", "0107"),
        tokenCost = 25
    ),
    VIN(
        titleRes = Res.string.presale_car_passport_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.VIN_SCAN_PROMPT),
        tokenCost = 25
    ),
    PRE_SALE(
        titleRes = Res.string.pre_sale_analysis,
        interval = AnalysisInterval.IMMEDIATELY,
        tokenCost = 100
    ),
    // Multi-Analysis sub-tests
    MULTI_ANTI_SCAM(
        titleRes = Res.string.presale_multi_anti_scam_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE),
        requiredPids = listOf("0131", "01A6"),
        tokenCost = 10,
    ),
    MULTI_BATTERY(
        titleRes = Res.string.presale_multi_battery_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE),
        requiredPids = listOf("0142"),
        tokenCost = 10
    ),
    MULTI_ATMOSPHERIC(
        titleRes = Res.string.presale_multi_atmospheric_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE),
        requiredPids = listOf("010B", "0133"),
        tokenCost = 15,
    ),
    MULTI_CAN(
        titleRes = Res.string.presale_multi_can_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE),
        requiredPids = listOf("0100"),
        tokenCost = 10,
    ),
    // Dynamic Cold sub-tests
    COLD_SECONDARY_AIR(
        titleRes = Res.string.presale_cold_secondary_air_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE),
        requiredPids = listOf("010C", "0112"),
        tokenCost = 15,
    ),
    COLD_THROTTLE_SYNC(
        titleRes = Res.string.presale_cold_throttle_sync_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE),
        requiredPids = listOf("0111", "0145"),
        tokenCost = 20,
    ),
    COLD_GENERATOR_LOAD(
        titleRes = Res.string.presale_cold_generator_load_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE),
        requiredPids = listOf("0142", "010C"),
        tokenCost = 10
    ),
    // Stationary Hot sub-tests (requires START_ENGINE and WAIT_FOR_TEMP)
    HOT_STAT_IDLE(
        titleRes = Res.string.presale_hot_stat_idle_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP),
        requiredPids = listOf("010C", "0104", "0106"),
        tokenCost = 15
    ),
    HOT_STAT_CATALYST(
        titleRes = Res.string.presale_hot_stat_catalyst_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP),
        requiredPids = listOf("0114", "0115"),
        tokenCost = 15
    ),
    HOT_STAT_KNOCK(
        titleRes = Res.string.presale_hot_stat_knock_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP),
        requiredPids = listOf("010E", "010C"),
        tokenCost = 15
    ),
    HOT_STAT_STEP_LOAD(
        titleRes = Res.string.presale_hot_stat_step_load_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP),
        requiredPids = listOf("0106", "0107", "010C"),
        tokenCost = 15
    ),
    HOT_STAT_DPF(
        titleRes = Res.string.presale_hot_stat_dpf_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP),
        requiredPids = listOf("017C", "017A"),
        tokenCost = 10
    ),
    // Motion sub-tests (requires START_ENGINE, WAIT_FOR_TEMP and PREPARE_TO_DRIVE)
    MOTION_SLIP(
        titleRes = Res.string.presale_motion_slip_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP, ChatStepId.PREPARE_TO_DRIVE),
        requiredPids = listOf("010C", "010D", "0111", "0104"),
        tokenCost = 20
    ),
    MOTION_BOOST(
        titleRes = Res.string.presale_motion_boost_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP, ChatStepId.PREPARE_TO_DRIVE),
        requiredPids = listOf("010B", "010C", "010D", "0111"),
        tokenCost = 20
    ),
    MOTION_TRIMS(
        titleRes = Res.string.presale_motion_trims_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP, ChatStepId.PREPARE_TO_DRIVE),
        requiredPids = listOf("0106", "0107", "010D", "0110"),
        tokenCost = 20
    ),
    MOTION_MISFIRE(
        titleRes = Res.string.presale_motion_misfire_title,
        interval = AnalysisInterval.IMMEDIATELY,
        requiredSteps = listOf(ChatStepId.START_ENGINE, ChatStepId.WAIT_FOR_TEMP, ChatStepId.PREPARE_TO_DRIVE),
        requiredPids = listOf("010C", "010D", "0111", "010E"),
        tokenCost = 20
    );

    companion object {
        fun fromId(id: String): AnalysisWorkflow? = entries.find { it.name.lowercase() == id.lowercase() }
    }

    fun isSupported(supportedPids: List<String>): Boolean {
        if (supportedPids.isEmpty()) return true
        if (requiredPids.isEmpty()) return true
        val criticalPids = requiredPids.filter { it != "0101" && it != "01A6" }
        if (criticalPids.isEmpty()) return true

        val supportedSet = supportedPids.flatMap { pid ->
            val clean = pid.uppercase()
            val short = clean.removePrefix("01")
            listOf(clean, short, "01$short")
        }.toSet()

        return criticalPids.all { req ->
            val reqClean = req.uppercase()
            val reqShort = reqClean.removePrefix("01")
            supportedSet.contains(reqClean) || supportedSet.contains(reqShort)
        }
    }
}

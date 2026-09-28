package com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.model

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_car_passport_title
import brrrum.composeapp.generated.resources.presale_cold_generator_load_desc
import brrrum.composeapp.generated.resources.presale_cold_secondary_air_desc
import brrrum.composeapp.generated.resources.presale_cold_throttle_sync_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_catalyst_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_dpf_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_idle_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_knock_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_step_load_desc
import brrrum.composeapp.generated.resources.presale_motion_boost_desc
import brrrum.composeapp.generated.resources.presale_motion_misfire_desc
import brrrum.composeapp.generated.resources.presale_motion_slip_desc
import brrrum.composeapp.generated.resources.presale_motion_trims_desc
import brrrum.composeapp.generated.resources.presale_multi_anti_scam_desc
import brrrum.composeapp.generated.resources.presale_multi_atmospheric_desc
import brrrum.composeapp.generated.resources.presale_multi_battery_desc
import brrrum.composeapp.generated.resources.presale_multi_can_desc
import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisType
import org.jetbrains.compose.resources.StringResource

enum class LocalAnalysisCategory {
    VIN,
    MULTI,
    COLD,
    HOT_STATIONARY,
    HOT_MOTION
}

fun AnalysisWorkflow.toLocalCategory(): LocalAnalysisCategory? = when (this) {
    AnalysisWorkflow.VIN -> LocalAnalysisCategory.VIN
    AnalysisWorkflow.MULTI_ANTI_SCAM,
    AnalysisWorkflow.MULTI_BATTERY,
    AnalysisWorkflow.MULTI_ATMOSPHERIC,
    AnalysisWorkflow.MULTI_CAN -> LocalAnalysisCategory.MULTI

    AnalysisWorkflow.COLD_SECONDARY_AIR,
    AnalysisWorkflow.COLD_THROTTLE_SYNC,
    AnalysisWorkflow.COLD_GENERATOR_LOAD -> LocalAnalysisCategory.COLD

    AnalysisWorkflow.HOT_STAT_IDLE,
    AnalysisWorkflow.HOT_STAT_CATALYST,
    AnalysisWorkflow.HOT_STAT_KNOCK,
    AnalysisWorkflow.HOT_STAT_STEP_LOAD,
    AnalysisWorkflow.HOT_STAT_DPF -> LocalAnalysisCategory.HOT_STATIONARY

    AnalysisWorkflow.MOTION_SLIP,
    AnalysisWorkflow.MOTION_BOOST,
    AnalysisWorkflow.MOTION_TRIMS,
    AnalysisWorkflow.MOTION_MISFIRE -> LocalAnalysisCategory.HOT_MOTION

    else -> null
}

fun AnalysisWorkflow.isLocalAnalysis(): Boolean = toLocalCategory() != null

fun AnalysisWorkflow.getDescriptionRes(): StringResource? = when (this) {
    AnalysisWorkflow.VIN -> Res.string.presale_car_passport_title
    AnalysisWorkflow.MULTI_ANTI_SCAM -> Res.string.presale_multi_anti_scam_desc
    AnalysisWorkflow.MULTI_BATTERY -> Res.string.presale_multi_battery_desc
    AnalysisWorkflow.MULTI_ATMOSPHERIC -> Res.string.presale_multi_atmospheric_desc
    AnalysisWorkflow.MULTI_CAN -> Res.string.presale_multi_can_desc

    AnalysisWorkflow.COLD_SECONDARY_AIR -> Res.string.presale_cold_secondary_air_desc
    AnalysisWorkflow.COLD_THROTTLE_SYNC -> Res.string.presale_cold_throttle_sync_desc
    AnalysisWorkflow.COLD_GENERATOR_LOAD -> Res.string.presale_cold_generator_load_desc

    AnalysisWorkflow.HOT_STAT_IDLE -> Res.string.presale_hot_stat_idle_desc
    AnalysisWorkflow.HOT_STAT_CATALYST -> Res.string.presale_hot_stat_catalyst_desc
    AnalysisWorkflow.HOT_STAT_KNOCK -> Res.string.presale_hot_stat_knock_desc
    AnalysisWorkflow.HOT_STAT_STEP_LOAD -> Res.string.presale_hot_stat_step_load_desc
    AnalysisWorkflow.HOT_STAT_DPF -> Res.string.presale_hot_stat_dpf_desc

    AnalysisWorkflow.MOTION_SLIP -> Res.string.presale_motion_slip_desc
    AnalysisWorkflow.MOTION_BOOST -> Res.string.presale_motion_boost_desc
    AnalysisWorkflow.MOTION_TRIMS -> Res.string.presale_motion_trims_desc
    AnalysisWorkflow.MOTION_MISFIRE -> Res.string.presale_motion_misfire_desc

    else -> null
}

fun AnalysisWorkflow.toMultiType(): AnalysisType? = when (this) {
    AnalysisWorkflow.MULTI_ANTI_SCAM -> AnalysisType.ANTI_SCAM
    AnalysisWorkflow.MULTI_BATTERY -> AnalysisType.BATTERY_STATIC
    AnalysisWorkflow.MULTI_ATMOSPHERIC -> AnalysisType.ATMOSPHERIC_CORRELATION
    AnalysisWorkflow.MULTI_CAN -> AnalysisType.CAN_TOPOLOGY
    else -> null
}

fun AnalysisWorkflow.toColdType(): ColdAnalysisType? = when (this) {
    AnalysisWorkflow.COLD_SECONDARY_AIR -> ColdAnalysisType.SECONDARY_AIR
    AnalysisWorkflow.COLD_THROTTLE_SYNC -> ColdAnalysisType.THROTTLE_SYNC
    AnalysisWorkflow.COLD_GENERATOR_LOAD -> ColdAnalysisType.GENERATOR_LOAD
    else -> null
}

fun AnalysisWorkflow.toHotStationaryType(): StationaryHotAnalysisType? = when (this) {
    AnalysisWorkflow.HOT_STAT_IDLE -> StationaryHotAnalysisType.IDLE_STABILITY
    AnalysisWorkflow.HOT_STAT_CATALYST -> StationaryHotAnalysisType.CATALYST_EFFICIENCY
    AnalysisWorkflow.HOT_STAT_KNOCK -> StationaryHotAnalysisType.KNOCK_SENSOR
    AnalysisWorkflow.HOT_STAT_STEP_LOAD -> StationaryHotAnalysisType.STEP_LOAD
    AnalysisWorkflow.HOT_STAT_DPF -> StationaryHotAnalysisType.DPF_DIFFERENTIAL
    else -> null
}

fun AnalysisWorkflow.toMotionType(): MotionAnalysisType? = when (this) {
    AnalysisWorkflow.MOTION_SLIP -> MotionAnalysisType.TRANSMISSION_SLIP
    AnalysisWorkflow.MOTION_BOOST -> MotionAnalysisType.BOOST_UNDER_LOAD
    AnalysisWorkflow.MOTION_TRIMS -> MotionAnalysisType.FUEL_TRIMS_IN_MOTION
    AnalysisWorkflow.MOTION_MISFIRE -> MotionAnalysisType.MISFIRE_MOTION_CHECK
    else -> null
}

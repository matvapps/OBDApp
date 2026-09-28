package com.matvappstudio.brrrum.utils

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ai_agent_analysis_interrupted
import brrrum.composeapp.generated.resources.ai_agent_confirm_analysis
import brrrum.composeapp.generated.resources.ai_agent_connected_status
import brrrum.composeapp.generated.resources.ai_agent_fetching_dtcs
import brrrum.composeapp.generated.resources.ai_agent_greeting
import brrrum.composeapp.generated.resources.ai_agent_no_connection
import brrrum.composeapp.generated.resources.ai_agent_profile_changed
import brrrum.composeapp.generated.resources.ai_agent_select_dtcs
import brrrum.composeapp.generated.resources.ai_agent_select_duration
import brrrum.composeapp.generated.resources.ai_agent_select_pids
import brrrum.composeapp.generated.resources.ai_agent_whats_next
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
import brrrum.composeapp.generated.resources.analysis_summary_all_sensors
import brrrum.composeapp.generated.resources.analysis_summary_dtc_codes
import brrrum.composeapp.generated.resources.analysis_summary_pids
import brrrum.composeapp.generated.resources.analysis_systems
import brrrum.composeapp.generated.resources.btn_analyze_history_data
import brrrum.composeapp.generated.resources.btn_continue_analysis
import brrrum.composeapp.generated.resources.btn_no
import brrrum.composeapp.generated.resources.btn_scan
import brrrum.composeapp.generated.resources.btn_start_analysis
import brrrum.composeapp.generated.resources.btn_start_over
import brrrum.composeapp.generated.resources.btn_yes
import brrrum.composeapp.generated.resources.duration_10_min
import brrrum.composeapp.generated.resources.duration_15_min
import brrrum.composeapp.generated.resources.duration_1_min
import brrrum.composeapp.generated.resources.duration_2_min
import brrrum.composeapp.generated.resources.duration_3_min
import brrrum.composeapp.generated.resources.duration_5_min
import brrrum.composeapp.generated.resources.duration_7_min
import brrrum.composeapp.generated.resources.immediately
import brrrum.composeapp.generated.resources.presale_btn_lets_go
import brrrum.composeapp.generated.resources.presale_car_passport_title
import brrrum.composeapp.generated.resources.presale_engine_warmed_up
import brrrum.composeapp.generated.resources.presale_prepare_title
import brrrum.composeapp.generated.resources.presale_turn_on_engine
import org.jetbrains.compose.resources.StringResource

object ResourceMapper {
    fun fromKey(key: String?): StringResource? {
        if (key == null) return null
        return when (key) {
            "ai_agent_greeting" -> Res.string.ai_agent_greeting
            "ai_agent_whats_next" -> Res.string.ai_agent_whats_next
            "ai_agent_select_duration" -> Res.string.ai_agent_select_duration
            "ai_agent_fetching_dtcs" -> Res.string.ai_agent_fetching_dtcs
            "ai_agent_select_pids" -> Res.string.ai_agent_select_pids
            "ai_agent_select_dtcs" -> Res.string.ai_agent_select_dtcs
            "ai_agent_analysis_interrupted" -> Res.string.ai_agent_analysis_interrupted
            "ai_agent_confirm_analysis" -> Res.string.ai_agent_confirm_analysis
            "ai_agent_no_connection" -> Res.string.ai_agent_no_connection
            "ai_agent_connected_status" -> Res.string.ai_agent_connected_status
            "ai_agent_profile_changed" -> Res.string.ai_agent_profile_changed
            "analysis_dtc" -> Res.string.analysis_dtc
            "analysis_input_data" -> Res.string.analysis_input_data
            "analysis_full" -> Res.string.analysis_full
            "analysis_fuel_consumption" -> Res.string.analysis_fuel_consumption
            "analysis_cooling_system" -> Res.string.analysis_cooling_system
            "analysis_o2_sensor" -> Res.string.analysis_o2_sensor
            "analysis_fuel_system" -> Res.string.analysis_fuel_system
            "analysis_ignition_system" -> Res.string.analysis_ignition_system
            "analysis_engine_performance" -> Res.string.analysis_engine_performance
            "analysis_egr_system" -> Res.string.analysis_egr_system
            "analysis_fuel_trims" -> Res.string.analysis_fuel_trims
            "analysis_systems" -> Res.string.analysis_systems
            "btn_continue_analysis" -> Res.string.btn_continue_analysis
            "btn_analyze_history" -> Res.string.btn_analyze_history_data
            "btn_start_over" -> Res.string.btn_start_over
            "btn_yes" -> Res.string.btn_yes
            "btn_no" -> Res.string.btn_no
            "btn_start_analysis" -> Res.string.btn_start_analysis
            "analysis_summary_pids" -> Res.string.analysis_summary_pids
            "analysis_summary_dtc_codes" -> Res.string.analysis_summary_dtc_codes
            "analysis_summary_all_sensors" -> Res.string.analysis_summary_all_sensors
            "duration_1_min" -> Res.string.duration_1_min
            "duration_2_min" -> Res.string.duration_2_min
            "duration_3_min" -> Res.string.duration_3_min
            "duration_5_min" -> Res.string.duration_5_min
            "duration_7_min" -> Res.string.duration_7_min
            "duration_10_min" -> Res.string.duration_10_min
            "duration_15_min" -> Res.string.duration_15_min
            "immediately" -> Res.string.immediately
            "btn_lets_go" -> Res.string.presale_btn_lets_go
            "btn_continue_temp" -> Res.string.presale_btn_lets_go
            "btn_continue_engine" -> Res.string.presale_btn_lets_go
            "btn_scan_vin" -> Res.string.btn_scan
            "presale_prepare_title" -> Res.string.presale_prepare_title
            "presale_car_passport_title" -> Res.string.presale_car_passport_title
            "presale_turn_on_engine" -> Res.string.presale_turn_on_engine
            "presale_engine_warmed_up" -> Res.string.presale_engine_warmed_up
            else -> null
        }
    }
}

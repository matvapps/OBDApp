package com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_cold_generator_load_desc
import brrrum.composeapp.generated.resources.presale_cold_generator_load_title
import brrrum.composeapp.generated.resources.presale_cold_secondary_air_desc
import brrrum.composeapp.generated.resources.presale_cold_secondary_air_title
import brrrum.composeapp.generated.resources.presale_cold_throttle_sync_desc
import brrrum.composeapp.generated.resources.presale_cold_throttle_sync_title
import brrrum.composeapp.generated.resources.presale_gen_action_ac
import brrrum.composeapp.generated.resources.presale_gen_action_heater
import brrrum.composeapp.generated.resources.presale_gen_action_lights
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource

enum class ColdAnalysisType(
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val targetPids: List<String>
) {
    SECONDARY_AIR(Res.string.presale_cold_secondary_air_title, Res.string.presale_cold_secondary_air_desc, listOf("0112", "0114", "0105")),
    THROTTLE_SYNC(Res.string.presale_cold_throttle_sync_title, Res.string.presale_cold_throttle_sync_desc, listOf("0111", "0149", "015A", "0105")),
    GENERATOR_LOAD(Res.string.presale_cold_generator_load_title, Res.string.presale_cold_generator_load_desc, listOf("0142", "010C", "0105"))
}

data class ColdAnalysisItem(
    val type: ColdAnalysisType,
    val status: AnalysisStatus = AnalysisStatus.IDLE,
    val isExpanded: Boolean = false,
    val pedalPressesLeft: Int = 3,
    val selectedLoadActions: Set<StringResource> = emptySet(),
    val resultMessage: String? = null,
    val hideChartWhenCompleted: Boolean = false
)

data class ChartPoint(
    val timestamp: Long,
    val value: Float
)

val GENERATOR_LOAD_ACTIONS = listOf(
    Res.string.presale_gen_action_lights,
    Res.string.presale_gen_action_heater,
    Res.string.presale_gen_action_ac
)

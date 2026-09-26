package com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_hot_stat_catalyst_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_catalyst_title
import brrrum.composeapp.generated.resources.presale_hot_stat_dpf_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_dpf_title
import brrrum.composeapp.generated.resources.presale_hot_stat_idle_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_idle_title
import brrrum.composeapp.generated.resources.presale_hot_stat_knock_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_knock_title
import brrrum.composeapp.generated.resources.presale_hot_stat_step_load_desc
import brrrum.composeapp.generated.resources.presale_hot_stat_step_load_title
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import org.jetbrains.compose.resources.StringResource

enum class StationaryHotAnalysisType(
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val targetPids: List<String>,
    val requiresUserAction: Boolean
) {
    IDLE_STABILITY(
        titleRes = Res.string.presale_hot_stat_idle_title,
        descriptionRes = Res.string.presale_hot_stat_idle_desc,
        targetPids = listOf("010C", "0105", "010E", "0106", "0107"),
        requiresUserAction = false
    ),
    CATALYST_EFFICIENCY(
        titleRes = Res.string.presale_hot_stat_catalyst_title,
        descriptionRes = Res.string.presale_hot_stat_catalyst_desc,
        targetPids = listOf("0114", "0115", "013C", "013D"),
        requiresUserAction = false
    ),
    KNOCK_SENSOR(
        titleRes = Res.string.presale_hot_stat_knock_title,
        descriptionRes = Res.string.presale_hot_stat_knock_desc,
        targetPids = listOf("010C", "010E", "0104"),
        requiresUserAction = true
    ),
    STEP_LOAD(
        titleRes = Res.string.presale_hot_stat_step_load_title,
        descriptionRes = Res.string.presale_hot_stat_step_load_desc,
        targetPids = listOf("010C", "0106", "0107", "0110"),
        requiresUserAction = true
    ),
    DPF_DIFFERENTIAL(
        titleRes = Res.string.presale_hot_stat_dpf_title,
        descriptionRes = Res.string.presale_hot_stat_dpf_desc,
        targetPids = listOf("017A", "017C", "010C"),
        requiresUserAction = true
    )
}

data class StationaryHotAnalysisItem(
    val type: StationaryHotAnalysisType,
    val status: AnalysisStatus = AnalysisStatus.IDLE,
    val isExpanded: Boolean = false,
    val holdSecondsLeft: Int = 10,
    val isRpmTargetReached: Boolean = false,
    val isSupported: Boolean = true,
    val resultMessage: String? = null
)

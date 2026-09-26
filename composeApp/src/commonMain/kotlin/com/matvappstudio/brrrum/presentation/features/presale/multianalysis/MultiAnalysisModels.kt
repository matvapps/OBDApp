package com.matvappstudio.brrrum.presentation.features.presale.multianalysis

import androidx.compose.ui.graphics.Color
import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_multi_anti_scam_desc
import brrrum.composeapp.generated.resources.presale_multi_anti_scam_title
import brrrum.composeapp.generated.resources.presale_multi_atmospheric_desc
import brrrum.composeapp.generated.resources.presale_multi_atmospheric_title
import brrrum.composeapp.generated.resources.presale_multi_battery_desc
import brrrum.composeapp.generated.resources.presale_multi_battery_title
import brrrum.composeapp.generated.resources.presale_multi_can_desc
import brrrum.composeapp.generated.resources.presale_multi_can_title
import com.matvappstudio.brrrum.presentation.theme.AppGray
import com.matvappstudio.brrrum.presentation.theme.AppGreen
import com.matvappstudio.brrrum.presentation.theme.AppOrange
import com.matvappstudio.brrrum.presentation.theme.AppRed
import com.matvappstudio.brrrum.presentation.theme.AppTeal
import kotlinx.serialization.Serializable
import org.jetbrains.compose.resources.StringResource

@Serializable
enum class AnalysisStatus {
    IDLE,
    RUNNING,
    COMPLETED_SUCCESS,
    COMPLETED_WARNING,
    COMPLETED_ERROR;

    fun getProgressColor(): Color = when (this) {
        IDLE -> AppGray.copy(alpha = 0.2f)
        RUNNING -> AppTeal
        COMPLETED_SUCCESS -> AppGreen
        COMPLETED_WARNING -> AppOrange
        COMPLETED_ERROR -> AppRed
    }
}

@Serializable
enum class AnalysisType(
    val titleRes: StringResource,
    val descriptionRes: StringResource
) {
    ANTI_SCAM(Res.string.presale_multi_anti_scam_title, Res.string.presale_multi_anti_scam_desc),
    BATTERY_STATIC(Res.string.presale_multi_battery_title, Res.string.presale_multi_battery_desc),
    ATMOSPHERIC_CORRELATION(Res.string.presale_multi_atmospheric_title, Res.string.presale_multi_atmospheric_desc),
    CAN_TOPOLOGY(Res.string.presale_multi_can_title, Res.string.presale_multi_can_desc)
}

data class AnalysisItem(
    val type: AnalysisType,
    val status: AnalysisStatus = AnalysisStatus.IDLE,
    val resultMessage: String? = null
)

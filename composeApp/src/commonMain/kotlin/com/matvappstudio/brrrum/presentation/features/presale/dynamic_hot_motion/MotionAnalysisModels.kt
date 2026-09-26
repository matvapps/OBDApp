package com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.presale_motion_boost_desc
import brrrum.composeapp.generated.resources.presale_motion_boost_title
import brrrum.composeapp.generated.resources.presale_motion_misfire_desc
import brrrum.composeapp.generated.resources.presale_motion_misfire_title
import brrrum.composeapp.generated.resources.presale_motion_slip_desc
import brrrum.composeapp.generated.resources.presale_motion_slip_title
import brrrum.composeapp.generated.resources.presale_motion_trims_desc
import brrrum.composeapp.generated.resources.presale_motion_trims_title
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import org.jetbrains.compose.resources.StringResource

enum class MotionAnalysisType(
    val titleRes: StringResource,
    val descriptionRes: StringResource,
    val targetPids: List<String>,
    val targetSpeedMin: Float = 40f,
    val targetThrottleMin: Float = 40f
) {
    TRANSMISSION_SLIP(
        titleRes = Res.string.presale_motion_slip_title,
        descriptionRes = Res.string.presale_motion_slip_desc,
        targetPids = listOf("010C", "010D", "0111", "0104"),
        targetSpeedMin = 40f,
        targetThrottleMin = 40f
    ),
    BOOST_UNDER_LOAD(
        titleRes = Res.string.presale_motion_boost_title,
        descriptionRes = Res.string.presale_motion_boost_desc,
        targetPids = listOf("010B", "010C", "010D", "0111"),
        targetSpeedMin = 30f,
        targetThrottleMin = 40f
    ),
    FUEL_TRIMS_IN_MOTION(
        titleRes = Res.string.presale_motion_trims_title,
        descriptionRes = Res.string.presale_motion_trims_desc,
        targetPids = listOf("0106", "0107", "010D", "0110"),
        targetSpeedMin = 30f,
        targetThrottleMin = 15f
    ),
    MISFIRE_MOTION_CHECK(
        titleRes = Res.string.presale_motion_misfire_title,
        descriptionRes = Res.string.presale_motion_misfire_desc,
        targetPids = listOf("010C", "010D", "0111", "010E"),
        targetSpeedMin = 30f,
        targetThrottleMin = 30f
    )
}

data class MotionAnalysisItem(
    val type: MotionAnalysisType,
    val status: AnalysisStatus = AnalysisStatus.IDLE,
    val isExpanded: Boolean = false,
    val isWaitingConditions: Boolean = true,
    val holdSecondsLeft: Int = 10,
    val isSupported: Boolean = true,
    val resultMessage: String? = null
)

interface MotionAudioNotifier {
    fun speakAnalysisStart(title: String)
    fun speakActionPrompt(promptText: String)
    fun speakCountdown(secondsLeft: Int)
    fun speakAnalysisComplete(title: String, isSuccess: Boolean)
}

class DefaultMotionAudioNotifier : MotionAudioNotifier {
    override fun speakAnalysisStart(title: String) {
        println("AUDIO_PROMPT: Стартуємо аналіз $title")
    }

    override fun speakActionPrompt(promptText: String) {
        println("AUDIO_PROMPT: $promptText")
    }

    override fun speakCountdown(secondsLeft: Int) {
        println("AUDIO_PROMPT: $secondsLeft")
    }

    override fun speakAnalysisComplete(title: String, isSuccess: Boolean) {
        val statusText = if (isSuccess) "завершено успішно" else "завершено з зауваженнями"
        println("AUDIO_PROMPT: Аналіз $title $statusText")
    }
}

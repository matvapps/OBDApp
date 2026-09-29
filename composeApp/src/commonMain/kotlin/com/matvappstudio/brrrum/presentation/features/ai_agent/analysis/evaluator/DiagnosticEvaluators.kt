package com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.evaluator

import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import kotlin.math.abs

/**
 * Single Source of Truth for diagnostic evaluation logic across [com.matvappstudio.brrrum.presentation.features.ai_agent]
 * and [com.matvappstudio.brrrum.presentation.features.presale].
 */
object DiagnosticEvaluators {

    fun evaluateAntiScam(distanceKm: Float?, rawData: Map<String, String> = emptyMap()): AnalysisResultData {
        return when {
            distanceKm == null -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_anti_scam_skipped",
                rawData = rawData
            )
            distanceKm == 0f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                messageKey = "eval_anti_scam_reset_now",
                rawData = rawData
            )
            distanceKm < 100f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_anti_scam_recent_reset",
                rawData = rawData,
                formatArgs = listOf(distanceKm.toInt().toString())
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_anti_scam_no_recent_reset",
                rawData = rawData,
                formatArgs = listOf(distanceKm.toInt().toString())
            )
        }
    }

    fun evaluateBattery(voltage: Float?, rawData: Map<String, String> = if (voltage != null) mapOf("voltageV" to voltage.toString()) else emptyMap()): AnalysisResultData {
        if (voltage == null) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_battery_timeout",
                rawData = rawData
            )
        }
        return when {
            voltage > 12.45f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_battery_excellent",
                rawData = rawData,
                formatArgs = listOf(voltage.toString())
            )
            voltage > 12.0f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_battery_low",
                rawData = rawData,
                formatArgs = listOf(voltage.toString())
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                messageKey = "eval_battery_critical",
                rawData = rawData,
                formatArgs = listOf(voltage.toString())
            )
        }
    }

    fun evaluateAtmospheric(
        mapVal: Float?,
        baroVal: Float?,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (mapVal == null || baroVal == null) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_atmospheric_skipped",
                rawData = rawData
            )
        }

        val diff = abs(mapVal - baroVal)
        return when {
            diff < 5 -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_atmospheric_aligned",
                rawData = rawData,
                formatArgs = listOf(diff.toInt().toString())
            )
            diff < 10 -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_atmospheric_small_diff",
                rawData = rawData,
                formatArgs = listOf(diff.toInt().toString())
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                messageKey = "eval_atmospheric_error",
                rawData = rawData,
                formatArgs = listOf(diff.toInt().toString())
            )
        }
    }

    fun evaluateCan(supportedCount: Int): AnalysisResultData {
        return when {
            supportedCount > 15 -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_can_stable",
                formatArgs = listOf(supportedCount.toString())
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_can_limited",
                formatArgs = listOf(supportedCount.toString())
            )
        }
    }

    fun evaluateSecondaryAir(
        status: String?,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        return when {
            status == null -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_secondary_air_skipped",
                rawData = rawData
            )
            status.contains("OFF", true) -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_secondary_air_inactive",
                rawData = rawData
            )
            status.contains("ERROR", true) -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                messageKey = "eval_secondary_air_error",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_secondary_air_ok",
                rawData = rawData
            )
        }
    }

    fun evaluateThrottleSync(
        diffs: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (diffs.isEmpty()) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_throttle_ok",
                rawData = rawData
            )
        }

        val maxDiff = diffs.maxOrNull() ?: 0f
        val avgDiff = diffs.average().toFloat()

        return when {
            maxDiff > 15f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                messageKey = "eval_throttle_critical",
                rawData = rawData,
                formatArgs = listOf(maxDiff.toInt().toString())
            )
            maxDiff > 7f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_throttle_moderate",
                rawData = rawData,
                formatArgs = listOf(avgDiff.toInt().toString())
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_throttle_perfect",
                rawData = rawData,
                formatArgs = listOf(maxDiff.toInt().toString())
            )
        }
    }

    fun evaluateGeneratorLoad(
        vInitial: Float,
        vLoaded: Float,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        val drop = vInitial - vLoaded
        return when {
            vLoaded < 12.8f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                messageKey = "eval_generator_critical",
                rawData = rawData,
                formatArgs = listOf(vLoaded.toString())
            )
            drop > 0.8f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_generator_significant",
                rawData = rawData,
                formatArgs = listOf(vInitial.toString(), vLoaded.toString())
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_generator_ok",
                rawData = rawData,
                formatArgs = listOf(vLoaded.toString())
            )
        }
    }

    fun evaluateIdleStability(
        rpmSamples: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (rpmSamples.isEmpty()) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_idle_ok",
                rawData = rawData
            )
        }

        val minRpm = rpmSamples.minOrNull() ?: 0f
        val maxRpm = rpmSamples.maxOrNull() ?: 0f
        val avgRpm = rpmSamples.average().toFloat()
        val fluctuation = maxRpm - minRpm
        val halfFluc = (fluctuation / 2).toInt()

        val status: AnalysisStatus
        val key: String
        val args: List<String>

        when {
            avgRpm > 1500f -> {
                status = AnalysisStatus.COMPLETED_ERROR
                key = "eval_idle_critical_high"
                args = listOf(avgRpm.toInt().toString())
            }
            avgRpm > 1050f -> {
                status = AnalysisStatus.COMPLETED_WARNING
                key = "eval_idle_high"
                args = listOf(avgRpm.toInt().toString())
            }
            avgRpm < 550f -> {
                status = AnalysisStatus.COMPLETED_ERROR
                key = "eval_idle_low"
                args = listOf(avgRpm.toInt().toString())
            }
            fluctuation > 120f -> {
                status = AnalysisStatus.COMPLETED_ERROR
                key = "eval_idle_unstable"
                args = listOf(avgRpm.toInt().toString(), halfFluc.toString())
            }
            fluctuation > 50f -> {
                status = AnalysisStatus.COMPLETED_WARNING
                key = "eval_idle_small_fluctuation"
                args = listOf(avgRpm.toInt().toString(), halfFluc.toString())
            }
            else -> {
                status = AnalysisStatus.COMPLETED_SUCCESS
                key = "eval_idle_stable"
                args = listOf(avgRpm.toInt().toString(), halfFluc.toString())
            }
        }

        val combinedRawData = if (rawData.isEmpty()) {
            mapOf("avgRpm" to avgRpm.toString(), "fluctuationRpm" to fluctuation.toString())
        } else {
            rawData + mapOf("avgRpm" to avgRpm.toString(), "fluctuationRpm" to fluctuation.toString())
        }

        return AnalysisResultData(
            status = status,
            rawData = combinedRawData,
            messageKey = key,
            formatArgs = args
        )
    }

    fun evaluateCatalystEfficiency(
        o2Sensor2Values: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (o2Sensor2Values.size < 3) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_catalyst_skipped",
                rawData = rawData
            )
        }

        val minV = o2Sensor2Values.minOrNull() ?: 0f
        val maxV = o2Sensor2Values.maxOrNull() ?: 0f
        val variance = maxV - minV

        val status = when {
            variance <= 0.15f -> AnalysisStatus.COMPLETED_SUCCESS
            variance <= 0.25f -> AnalysisStatus.COMPLETED_WARNING
            else -> AnalysisStatus.COMPLETED_ERROR
        }
        val key = when (status) {
            AnalysisStatus.COMPLETED_SUCCESS -> "eval_catalyst_success"
            AnalysisStatus.COMPLETED_WARNING -> "eval_catalyst_warning"
            else -> "eval_catalyst_error"
        }

        return AnalysisResultData(status = status, messageKey = key, rawData = rawData)
    }

    fun evaluateKnockControl(
        revsDetected: Boolean,
        timingValues: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        return if (!revsDetected) {
            AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_knock_skipped",
                rawData = rawData
            )
        } else if (timingValues.isEmpty()) {
            AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_knock_ok",
                rawData = rawData
            )
        } else {
            val minTiming = timingValues.minOrNull() ?: 0f
            val avgTiming = timingValues.average().toFloat()

            if (minTiming < -2f) {
                AnalysisResultData(
                    status = AnalysisStatus.COMPLETED_WARNING,
                    messageKey = "eval_knock_detected",
                    rawData = rawData,
                    formatArgs = listOf(minTiming.toInt().toString())
                )
            } else {
                AnalysisResultData(
                    status = AnalysisStatus.COMPLETED_SUCCESS,
                    messageKey = "eval_knock_none",
                    rawData = rawData,
                    formatArgs = listOf(avgTiming.toInt().toString())
                )
            }
        }
    }

    fun evaluateStepLoad(
        secondsLeft: Int,
        stftSamples: List<Float>,
        ltftSamples: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (secondsLeft > 0) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_step_load_failed",
                rawData = rawData
            )
        }

        val avgStft = if (stftSamples.isNotEmpty()) stftSamples.average().toFloat() else 0f
        val avgLtft = if (ltftSamples.isNotEmpty()) ltftSamples.average().toFloat() else 0f
        val totalTrim = abs(avgStft + avgLtft)

        val status = when {
            totalTrim <= 10f -> AnalysisStatus.COMPLETED_SUCCESS
            totalTrim <= 20f -> AnalysisStatus.COMPLETED_WARNING
            else -> AnalysisStatus.COMPLETED_ERROR
        }
        val key = when (status) {
            AnalysisStatus.COMPLETED_SUCCESS -> "eval_step_load_success"
            AnalysisStatus.COMPLETED_WARNING -> "eval_step_load_warning"
            else -> "eval_step_load_error"
        }

        return AnalysisResultData(
            status = status,
            messageKey = key,
            formatArgs = listOf(totalTrim.toInt().toString()),
            rawData = rawData
        )
    }

    fun evaluateDpf(
        dpfPressures: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (dpfPressures.isEmpty()) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_dpf_skipped",
                rawData = rawData
            )
        }

        val avgDp = dpfPressures.average().toFloat()
        val status = when {
            avgDp <= 10f -> AnalysisStatus.COMPLETED_SUCCESS
            avgDp <= 25f -> AnalysisStatus.COMPLETED_WARNING
            else -> AnalysisStatus.COMPLETED_ERROR
        }
        val key = when (status) {
            AnalysisStatus.COMPLETED_SUCCESS -> "eval_dpf_success"
            AnalysisStatus.COMPLETED_WARNING -> "eval_dpf_warning"
            else -> "eval_dpf_error"
        }

        return AnalysisResultData(
            status = status,
            messageKey = key,
            formatArgs = listOf(avgDp.toInt().toString()),
            rawData = rawData
        )
    }

    fun evaluateMotion(
        isSlip: Boolean = false,
        isBoost: Boolean = false,
        isTrims: Boolean = false,
        isMisfire: Boolean = false,
        sampleValues: List<Float>,
        secondsLeft: Int,
        latestBoost: Float = 0f,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (sampleValues.isEmpty() && secondsLeft > 0) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                messageKey = "eval_motion_skipped",
                rawData = rawData
            )
        }

        return when {
            isSlip -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_motion_transmission_ok",
                rawData = rawData
            )
            isBoost -> {
                val maxBoost = if (sampleValues.isNotEmpty()) sampleValues.maxOrNull() ?: latestBoost else latestBoost
                AnalysisResultData(
                    status = AnalysisStatus.COMPLETED_SUCCESS,
                    messageKey = "eval_motion_boost_ok",
                    rawData = rawData,
                    formatArgs = listOf(maxBoost.toInt().toString())
                )
            }
            isTrims -> {
                val avgTrim = if (sampleValues.isNotEmpty()) sampleValues.average().toFloat() else 0f
                val status = if (abs(avgTrim) <= 10f) AnalysisStatus.COMPLETED_SUCCESS else AnalysisStatus.COMPLETED_WARNING
                val key = if (status == AnalysisStatus.COMPLETED_SUCCESS) {
                    "eval_motion_trims_ok"
                } else {
                    "eval_motion_trims_warning"
                }
                AnalysisResultData(
                    status = status,
                    messageKey = key,
                    rawData = rawData,
                    formatArgs = listOf(avgTrim.toInt().toString())
                )
            }
            isMisfire -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_motion_misfire_ok",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                messageKey = "eval_motion_success",
                rawData = rawData
            )
        }
    }
}

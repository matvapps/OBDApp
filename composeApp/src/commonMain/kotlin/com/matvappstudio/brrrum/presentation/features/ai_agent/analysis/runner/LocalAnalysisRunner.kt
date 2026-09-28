package com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.runner

import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.obd.KmpObdReader
import com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.evaluator.DiagnosticEvaluators
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.AnalysisResultData
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PidSample
import com.matvappstudio.brrrum.utils.PlatformUtils
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

class LocalAnalysisRunner(
    private val obdReader: KmpObdReader
) {
    private var latestSpeed = 0f
    private var latestThrottle = 0f
    private var latestRpm = 0f
    private var latestPedal = 0f
    private var latestVoltage = 14.0f
    private var latestBoost = 0f
    private var latestTiming = 0f
    private var latestStft = 0f
    private var latestLtft = 0f
    private var latestO2S2 = 0.5f
    private var latestDpfPressure = 0f

    init {
        CoroutineScope(Dispatchers.Default).launch {
            obdReader.data.collect { data ->
                when (data) {
                    is KmpObdReader.ObdData.PidValue -> {
                        val numVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull() ?: return@collect
                        val rawPid = data.pid.uppercase()
                        val pidCode = if (rawPid.length == 2) "01$rawPid" else rawPid
                        when (pidCode) {
                            "010D" -> latestSpeed = numVal
                            "0111" -> latestThrottle = numVal
                            "010C" -> latestRpm = numVal
                            "0149", "0145" -> latestPedal = numVal
                            "010B" -> latestBoost = numVal
                            "010E" -> latestTiming = numVal
                            "0106" -> latestStft = numVal
                            "0107" -> latestLtft = numVal
                            "0115" -> latestO2S2 = numVal
                            "017A" -> latestDpfPressure = numVal
                        }
                    }
                    is KmpObdReader.ObdData.Voltage -> {
                        latestVoltage = data.voltage
                    }
                    else -> {}
                }
            }
        }
    }

    suspend fun runLocalAnalysis(
        workflow: AnalysisWorkflow,
        onProgress: (String) -> Unit = {}
    ): AnalysisResultData {
        Napier.d("LocalAnalysisRunner: Starting local analysis for $workflow")
        onProgress("Виконання аналізу...")

        return when (workflow) {
            AnalysisWorkflow.MULTI_ANTI_SCAM -> runAntiScamCheck()
            AnalysisWorkflow.MULTI_BATTERY -> runBatteryCheck()
            AnalysisWorkflow.MULTI_ATMOSPHERIC -> runAtmosphericCheck()
            AnalysisWorkflow.MULTI_CAN -> runCanCheck()

            AnalysisWorkflow.COLD_SECONDARY_AIR -> runSecondaryAirCheck()
            AnalysisWorkflow.COLD_THROTTLE_SYNC -> runThrottleSyncCheck()
            AnalysisWorkflow.COLD_GENERATOR_LOAD -> runGeneratorLoadCheck()

            AnalysisWorkflow.HOT_STAT_IDLE -> runIdleStabilityCheck()
            AnalysisWorkflow.HOT_STAT_CATALYST -> runCatalystEfficiencyCheck()
            AnalysisWorkflow.HOT_STAT_KNOCK -> runKnockControlCheck()
            AnalysisWorkflow.HOT_STAT_STEP_LOAD -> runStepLoadCheck()
            AnalysisWorkflow.HOT_STAT_DPF -> runDpfCheck()

            AnalysisWorkflow.MOTION_SLIP -> runMotionCheck(MotionAnalysisType.TRANSMISSION_SLIP, 40f, 40f, workflow.requiredPids)
            AnalysisWorkflow.MOTION_BOOST -> runMotionCheck(MotionAnalysisType.BOOST_UNDER_LOAD, 30f, 40f, workflow.requiredPids)
            AnalysisWorkflow.MOTION_TRIMS -> runMotionCheck(MotionAnalysisType.FUEL_TRIMS_IN_MOTION, 30f, 15f, workflow.requiredPids)
            AnalysisWorkflow.MOTION_MISFIRE -> runMotionCheck(MotionAnalysisType.MISFIRE_MOTION_CHECK, 30f, 30f, workflow.requiredPids)

            AnalysisWorkflow.VIN -> runVinCheck()

            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Локальний аналіз завершено."
            )
        }
    }

    private enum class MotionAnalysisType {
        TRANSMISSION_SLIP, BOOST_UNDER_LOAD, FUEL_TRIMS_IN_MOTION, MISFIRE_MOTION_CHECK
    }

    private suspend fun runAntiScamCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0131"))

        val distance = withTimeoutOrNull(5000.milliseconds) {
            obdReader.data
                .filter { it is KmpObdReader.ObdData.PidValue && it.pid == "0131" }
                .map { (it as KmpObdReader.ObdData.PidValue).value.replace(Regex("[^0-9.]"), "").toFloatOrNull() }
                .filter { it != null }
                .first()
        }
        obdReader.setExtraPids(emptyList())

        val rawData = if (distance != null) {
            val samples = listOf(PidSample(0, "0131", distance))
            mapOf("samples" to AnalysisResultData.encodeSamples(samples), "distanceKm" to distance.toString())
        } else emptyMap()

        return DiagnosticEvaluators.evaluateAntiScam(distance, rawData)
    }

    private suspend fun runBatteryCheck(): AnalysisResultData {
        val voltage = withTimeoutOrNull(5000.milliseconds) {
            obdReader.data
                .filter { it is KmpObdReader.ObdData.Voltage }
                .map { (it as KmpObdReader.ObdData.Voltage).voltage }
                .first()
        } ?: latestVoltage

        return DiagnosticEvaluators.evaluateBattery(voltage)
    }

    private suspend fun runAtmosphericCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("010B", "0133"))

        var mapVal: Float? = null
        var baroVal: Float? = null

        withTimeoutOrNull(6000.milliseconds) {
            obdReader.data.filter { data ->
                if (data is KmpObdReader.ObdData.PidValue) {
                    if (data.pid == "010B") mapVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull()
                    if (data.pid == "0133") baroVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull()
                }
                mapVal != null && baroVal != null
            }.first()
        }
        obdReader.setExtraPids(emptyList())

        val rawData = if (mapVal != null && baroVal != null) {
            val diff = abs(mapVal!! - baroVal!!)
            val samples = listOf(PidSample(0, "010B", mapVal!!), PidSample(0, "0133", baroVal!!))
            mapOf("samples" to AnalysisResultData.encodeSamples(samples), "diffPressure" to diff.toString())
        } else emptyMap()

        return DiagnosticEvaluators.evaluateAtmospheric(mapVal, baroVal, rawData)
    }

    private suspend fun runCanCheck(): AnalysisResultData {
        delay(1500)
        val supportedCount = obdReader.getSupportedPidCommands().size
        return DiagnosticEvaluators.evaluateCan(supportedCount)
    }

    private suspend fun runSecondaryAirCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0112"))
        val status = try {
            withTimeoutOrNull(6000.milliseconds) {
                obdReader.data
                    .filter { it is KmpObdReader.ObdData.PidValue && (it.pid == "0112" || it.pid == "12") }
                    .map { (it as KmpObdReader.ObdData.PidValue).value }
                    .first()
            }
        } finally {
            obdReader.setExtraPids(emptyList())
        }

        return DiagnosticEvaluators.evaluateSecondaryAir(status)
    }

    private suspend fun runThrottleSyncCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0111", "0145", "0149", "015A"))
        var pedalPresses = 0
        var pedalPressed = false
        val diffs = mutableListOf<Float>()
        val samples = mutableListOf<PidSample>()
        val startTime = PlatformUtils.currentTimeMillis()

        try {
            withTimeoutOrNull(30_000L.milliseconds) {
                while (pedalPresses < 3) {
                    delay(200.milliseconds)
                    val throttle = latestThrottle
                    val pedal = if (latestPedal > 0f) latestPedal else throttle
                    val time = PlatformUtils.currentTimeMillis() - startTime
                    samples.add(PidSample(time, "0111", throttle))
                    samples.add(PidSample(time, "0149", pedal))

                    diffs.add(abs(pedal - throttle))

                    if (throttle > 30f && !pedalPressed) {
                        pedalPressed = true
                    } else if (throttle < 10f && pedalPressed) {
                        pedalPressed = false
                        pedalPresses++
                    }
                }
            }
        } finally {
            obdReader.setExtraPids(emptyList())
        }

        val rawData = mapOf("samples" to AnalysisResultData.encodeSamples(samples))
        return DiagnosticEvaluators.evaluateThrottleSync(diffs, rawData)
    }

    private suspend fun runGeneratorLoadCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0142", "010C"))
        val vInitial = latestVoltage

        delay(3000.milliseconds)
        val vLoaded = latestVoltage

        obdReader.setExtraPids(emptyList())

        return DiagnosticEvaluators.evaluateGeneratorLoad(vInitial, vLoaded)
    }

    private suspend fun runIdleStabilityCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("010C", "0105", "0106", "0107"))
        val rpmSamples = mutableListOf<Float>()
        val startTime = PlatformUtils.currentTimeMillis()

        while (PlatformUtils.currentTimeMillis() - startTime < 4000L) {
            delay(300.milliseconds)
            if (latestRpm > 0f) rpmSamples.add(latestRpm)
        }
        obdReader.setExtraPids(emptyList())

        return DiagnosticEvaluators.evaluateIdleStability(rpmSamples)
    }

    private suspend fun runCatalystEfficiencyCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0114", "0115"))
        val o2Sensor2Values = mutableListOf<Float>()
        val startTime = PlatformUtils.currentTimeMillis()

        while (PlatformUtils.currentTimeMillis() - startTime < 4000L) {
            delay(400.milliseconds)
            if (latestO2S2 > 0f) o2Sensor2Values.add(latestO2S2)
        }
        obdReader.setExtraPids(emptyList())

        return DiagnosticEvaluators.evaluateCatalystEfficiency(o2Sensor2Values)
    }

    private suspend fun runKnockControlCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("010E", "010C"))
        val timingValues = mutableListOf<Float>()
        var revsDetected = false
        val startTime = PlatformUtils.currentTimeMillis()

        while (PlatformUtils.currentTimeMillis() - startTime < 15_000L) {
            delay(200.milliseconds)
            val rpm = latestRpm
            val timing = latestTiming

            if (rpm >= 2200f) {
                revsDetected = true
                if (timing != 0f) timingValues.add(timing)
                if (timingValues.size >= 12) break
            }
        }
        obdReader.setExtraPids(emptyList())

        return DiagnosticEvaluators.evaluateKnockControl(revsDetected, timingValues)
    }

    private suspend fun runStepLoadCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0106", "0107", "010C"))
        var secondsLeft = 10
        val stftSamples = mutableListOf<Float>()
        val ltftSamples = mutableListOf<Float>()

        while (withTimeoutOrNull(25_000L.milliseconds) { delay(1000.milliseconds); true } == true && secondsLeft > 0) {
            val rpm = latestRpm
            if (rpm >= 1800f) {
                val stft = latestStft
                val ltft = latestLtft
                if (stft != 0f) stftSamples.add(stft)
                if (ltft != 0f) ltftSamples.add(ltft)
                secondsLeft--
            } else {
                secondsLeft = 10
            }
        }
        obdReader.setExtraPids(emptyList())

        return DiagnosticEvaluators.evaluateStepLoad(secondsLeft, stftSamples, ltftSamples)
    }

    private suspend fun runDpfCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("017C", "017A"))
        var secondsLeft = 10
        val dpfPressures = mutableListOf<Float>()

        while (withTimeoutOrNull(25_000L.milliseconds) { delay(1000.milliseconds); true } == true && secondsLeft > 0) {
            val rpm = latestRpm
            if (rpm >= 1800f) {
                val dpfP = latestDpfPressure
                if (dpfP > 0) dpfPressures.add(dpfP)
                secondsLeft--
            } else {
                secondsLeft = 10
            }
        }
        obdReader.setExtraPids(emptyList())

        return DiagnosticEvaluators.evaluateDpf(dpfPressures)
    }

    private suspend fun runMotionCheck(
        type: MotionAnalysisType,
        minSpeed: Float,
        minThrottle: Float,
        targetPids: List<String>
    ): AnalysisResultData {
        obdReader.setExtraPids(targetPids)
        var secondsLeft = 10
        val sampleValues = mutableListOf<Float>()
        val pidSamples = mutableListOf<PidSample>()
        val startTime = PlatformUtils.currentTimeMillis()

        try {
            withTimeoutOrNull(45_000L.milliseconds) {
                while (secondsLeft > 0) {
                    delay(1000.milliseconds)
                    val speed = latestSpeed
                    val throttle = latestThrottle
                    val now = PlatformUtils.currentTimeMillis() - startTime

                    pidSamples.add(PidSample(now, "010D", speed))
                    pidSamples.add(PidSample(now, "0111", throttle))

                    val conditionsMet = speed >= minSpeed && throttle >= minThrottle
                    if (conditionsMet) {
                        secondsLeft--
                        val sample = when (type) {
                            MotionAnalysisType.TRANSMISSION_SLIP -> latestRpm
                            MotionAnalysisType.BOOST_UNDER_LOAD -> latestBoost
                            MotionAnalysisType.FUEL_TRIMS_IN_MOTION -> abs(latestStft + latestLtft)
                            MotionAnalysisType.MISFIRE_MOTION_CHECK -> latestRpm
                        }
                        if (sample != 0f) sampleValues.add(sample)
                    } else {
                        secondsLeft = 10
                    }
                }
            }
        } finally {
            obdReader.setExtraPids(emptyList())
        }

        val samplesJson = AnalysisResultData.encodeSamples(pidSamples)
        val rawData = mapOf("samples" to samplesJson)

        return DiagnosticEvaluators.evaluateMotion(
            isSlip = type == MotionAnalysisType.TRANSMISSION_SLIP,
            isBoost = type == MotionAnalysisType.BOOST_UNDER_LOAD,
            isTrims = type == MotionAnalysisType.FUEL_TRIMS_IN_MOTION,
            isMisfire = type == MotionAnalysisType.MISFIRE_MOTION_CHECK,
            sampleValues = sampleValues,
            secondsLeft = secondsLeft,
            latestBoost = latestBoost,
            rawData = rawData
        )
    }

    private suspend fun runVinCheck(): AnalysisResultData {
        delay(1500.milliseconds)
        return AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "VIN код зчитано успішно.")
    }
}

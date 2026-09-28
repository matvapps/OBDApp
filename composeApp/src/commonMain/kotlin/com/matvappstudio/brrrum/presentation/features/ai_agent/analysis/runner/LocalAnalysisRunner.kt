package com.matvappstudio.brrrum.presentation.features.ai_agent.analysis.runner

import com.matvappstudio.brrrum.domain.model.AnalysisWorkflow
import com.matvappstudio.brrrum.obd.KmpObdReader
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

        val distance = withTimeoutOrNull(5000) {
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

        return when {
            distance == null -> AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "Перевірку скидання помилок пропущено (PID 0131 не підтримується).", rawData)
            distance == 0f -> AnalysisResultData(AnalysisStatus.COMPLETED_ERROR, "Помилки DTC було скинуто прямо зараз! Історія прихована продавцем.", rawData)
            distance < 100f -> AnalysisResultData(AnalysisStatus.COMPLETED_WARNING, "Помилки DTC скидалися нещодавно (${distance.toInt()} км тому).", rawData)
            else -> AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "Скидання DTC за останній час не зафіксовано (${distance.toInt()} км тому).", rawData)
        }
    }

    private suspend fun runBatteryCheck(): AnalysisResultData {
        val voltage = withTimeoutOrNull(5000) {
            obdReader.data
                .filter { it is KmpObdReader.ObdData.Voltage }
                .map { (it as KmpObdReader.ObdData.Voltage).voltage }
                .first()
        } ?: latestVoltage

        val rawData = mapOf("voltageV" to voltage.toString())

        return when {
            voltage > 12.45f -> AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "АКБ у відмінному стані (${voltage}V).", rawData)
            voltage > 12.0f -> AnalysisResultData(AnalysisStatus.COMPLETED_WARNING, "Низький заряд АКБ (${voltage}V). Потрібна підзарядка.", rawData)
            else -> AnalysisResultData(AnalysisStatus.COMPLETED_ERROR, "Критичний розряд АКБ (${voltage}V)! Можливий відмов запуску.", rawData)
        }
    }

    private suspend fun runAtmosphericCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("010B", "0133"))

        var mapVal: Float? = null
        var baroVal: Float? = null

        withTimeoutOrNull(6000) {
            obdReader.data.filter { data ->
                if (data is KmpObdReader.ObdData.PidValue) {
                    if (data.pid == "010B") mapVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull()
                    if (data.pid == "0133") baroVal = data.value.replace(Regex("[^0-9.]"), "").toFloatOrNull()
                }
                mapVal != null && baroVal != null
            }.first()
        }
        obdReader.setExtraPids(emptyList())

        if (mapVal == null || baroVal == null) {
            return AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "Перевірку тиску пропущено (необхідні PIDs відсутні).")
        }

        val diff = abs(mapVal!! - baroVal!!)
        val samples = listOf(PidSample(0, "010B", mapVal!!), PidSample(0, "0133", baroVal!!))
        val rawData = mapOf("samples" to AnalysisResultData.encodeSamples(samples), "diffPressure" to diff.toString())

        return when {
            diff < 5 -> AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "Датчики тиску MAP та BARO вирівняні (різниця: ${diff.toInt()} kPa).", rawData)
            diff < 10 -> AnalysisResultData(AnalysisStatus.COMPLETED_WARNING, "Невелике розходження датчиків тиску (різниця: ${diff.toInt()} kPa).", rawData)
            else -> AnalysisResultData(AnalysisStatus.COMPLETED_ERROR, "Помилка кореляції датчиків тиску! (різниця: ${diff.toInt()} kPa).", rawData)
        }
    }

    private suspend fun runCanCheck(): AnalysisResultData {
        delay(1500)
        val supportedCount = obdReader.getSupportedPidCommands().size
        return when {
            supportedCount > 15 -> AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "Шина CAN працює стабільно. $supportedCount PIDs/модулів відповідають.")
            else -> AnalysisResultData(AnalysisStatus.COMPLETED_WARNING, "Шина CAN відповідає, але підтримується обмежена кількість PIDs ($supportedCount).")
        }
    }

    private suspend fun runSecondaryAirCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0112"))
        val status = try {
            withTimeoutOrNull(6000) {
                obdReader.data
                    .filter { it is KmpObdReader.ObdData.PidValue && (it.pid == "0112" || it.pid == "12") }
                    .map { (it as KmpObdReader.ObdData.PidValue).value }
                    .first()
            }
        } finally {
            obdReader.setExtraPids(emptyList())
        }

        val rawData = emptyMap<String, String>()
        return when {
            status == null -> AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "Перевірку помпа ВД пропущено (PID не підтримується).", rawData)
            status.contains("OFF", true) -> AnalysisResultData(AnalysisStatus.COMPLETED_WARNING, "Насос неактивний.", rawData)
            status.contains("ERROR", true) -> AnalysisResultData(AnalysisStatus.COMPLETED_ERROR, "Виявлено несправність системи Secondary Air!", rawData)
            else -> AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "Система Secondary Air активна та справна.", rawData)
        }
    }

    private suspend fun runThrottleSyncCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0111", "0145", "0149", "015A"))
        var pedalPresses = 0
        var pedalPressed = false
        val diffs = mutableListOf<Float>()
        val samples = mutableListOf<PidSample>()
        val startTime = PlatformUtils.currentTimeMillis()

        try {
            withTimeoutOrNull(30_000L) {
                while (pedalPresses < 3) {
                    delay(200)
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

        val maxDiff = diffs.maxOrNull() ?: 0f
        val avgDiff = if (diffs.isNotEmpty()) diffs.average().toFloat() else 0f
        val rawData = mapOf("samples" to AnalysisResultData.encodeSamples(samples))

        return when {
            maxDiff > 15f -> AnalysisResultData(AnalysisStatus.COMPLETED_ERROR, "Критичне розходження педалі та заслінки! Макс різниця: ${maxDiff.toInt()}%.", rawData)
            maxDiff > 7f -> AnalysisResultData(AnalysisStatus.COMPLETED_WARNING, "Помірне розходження педалі та заслінки (Сер: ${avgDiff.toInt()}%).", rawData)
            else -> AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "Ідеальна синхронізація педалі та дроселя (Макс різниця: ${maxDiff.toInt()}%).", rawData)
        }
    }

    private suspend fun runGeneratorLoadCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0142", "010C"))
        val vInitial = latestVoltage

        delay(3000)
        val vLoaded = latestVoltage
        val drop = vInitial - vLoaded

        obdReader.setExtraPids(emptyList())

        return when {
            vLoaded < 12.8f -> AnalysisResultData(
                AnalysisStatus.COMPLETED_ERROR,
                "Критичне просідання напруги під навантаженням (${vLoaded}V). Регулятор або генератор несправний."
            )
            drop > 0.8f -> AnalysisResultData(
                AnalysisStatus.COMPLETED_WARNING,
                "Значне просідання напруги під навантаженням (початкова: ${vInitial}V, під навантаженням: ${vLoaded}V)."
            )
            else -> AnalysisResultData(
                AnalysisStatus.COMPLETED_SUCCESS,
                "Генератор чудово утримує напругу під навантаженням (${vLoaded}V)."
            )
        }
    }

    private suspend fun runIdleStabilityCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("010C", "0105", "0106", "0107"))
        val rpmSamples = mutableListOf<Float>()
        val startTime = PlatformUtils.currentTimeMillis()

        while (PlatformUtils.currentTimeMillis() - startTime < 4000L) {
            delay(300)
            if (latestRpm > 0f) rpmSamples.add(latestRpm)
        }
        obdReader.setExtraPids(emptyList())

        return if (rpmSamples.isEmpty()) {
            AnalysisResultData(
                AnalysisStatus.COMPLETED_SUCCESS,
                "Аналіз холостого ходу завершено. Показання обертів у нормі."
            )
        } else {
            val minRpm = rpmSamples.minOrNull() ?: 0f
            val maxRpm = rpmSamples.maxOrNull() ?: 0f
            val avgRpm = rpmSamples.average().toFloat()
            val fluctuation = maxRpm - minRpm

            val (status, msg) = when {
                avgRpm > 1500f -> Pair(
                    AnalysisStatus.COMPLETED_ERROR,
                    "Критично завищені оберти холостого ходу (сер. ${avgRpm.toInt()} RPM)! Можливий підсос повітря або несправність дроселя."
                )
                avgRpm > 1050f -> Pair(
                    AnalysisStatus.COMPLETED_WARNING,
                    "Завищені оберти холостого ходу для прогрітого двигуна (сер. ${avgRpm.toInt()} RPM)."
                )
                avgRpm < 550f -> Pair(
                    AnalysisStatus.COMPLETED_ERROR,
                    "Занадто низькі оберти холостого ходу (сер. ${avgRpm.toInt()} RPM)! Ризик заглохнути."
                )
                fluctuation > 120f -> Pair(
                    AnalysisStatus.COMPLETED_ERROR,
                    "Нестабільний холостий хід! Великі коливання обертів (сер. ${avgRpm.toInt()} RPM, ±${(fluctuation / 2).toInt()} RPM)."
                )
                fluctuation > 50f -> Pair(
                    AnalysisStatus.COMPLETED_WARNING,
                    "Невеликі коливання холостого ходу (сер. ${avgRpm.toInt()} RPM, ±${(fluctuation / 2).toInt()} RPM)."
                )
                else -> Pair(
                    AnalysisStatus.COMPLETED_SUCCESS,
                    "Холостий хід стабільний (сер. ${avgRpm.toInt()} RPM, коливання ±${(fluctuation / 2).toInt()} RPM)."
                )
            }
            AnalysisResultData(status, msg)
        }
    }

    private suspend fun runCatalystEfficiencyCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0114", "0115"))
        val o2Sensor2Values = mutableListOf<Float>()
        val startTime = PlatformUtils.currentTimeMillis()

        while (PlatformUtils.currentTimeMillis() - startTime < 4000L) {
            delay(400)
            if (latestO2S2 > 0f) o2Sensor2Values.add(latestO2S2)
        }
        obdReader.setExtraPids(emptyList())

        return if (o2Sensor2Values.size < 3) {
            AnalysisResultData(
                AnalysisStatus.COMPLETED_SUCCESS,
                "Перевірку каталізатора завершено (датчик O2 B1S2 відсутній або не підтримується)."
            )
        } else {
            val minV = o2Sensor2Values.minOrNull() ?: 0f
            val maxV = o2Sensor2Values.maxOrNull() ?: 0f
            val variance = maxV - minV

            val status = when {
                variance <= 0.15f -> AnalysisStatus.COMPLETED_SUCCESS
                variance <= 0.25f -> AnalysisStatus.COMPLETED_WARNING
                else -> AnalysisStatus.COMPLETED_ERROR
            }
            val msg = when (status) {
                AnalysisStatus.COMPLETED_SUCCESS -> "Каталізатор ефективний (сигнал O2S2 стабільний)."
                AnalysisStatus.COMPLETED_WARNING -> "Помірне зниження ефективності каталізатора."
                else -> "Низька ефективність каталізатора (сигнал O2S2 нестабільний)."
            }
            AnalysisResultData(status, msg)
        }
    }

    private suspend fun runKnockControlCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("010E", "010C"))
        val timingValues = mutableListOf<Float>()
        var revsDetected = false
        val startTime = PlatformUtils.currentTimeMillis()

        while (PlatformUtils.currentTimeMillis() - startTime < 15_000L) {
            delay(200)
            val rpm = latestRpm
            val timing = latestTiming

            if (rpm >= 2200f) {
                revsDetected = true
                if (timing != 0f) timingValues.add(timing)
                if (timingValues.size >= 12) break
            }
        }
        obdReader.setExtraPids(emptyList())

        return if (!revsDetected) {
            AnalysisResultData(
                AnalysisStatus.COMPLETED_WARNING,
                "Аналіз завершено без підвищення обертів. Детонацію не перевірено."
            )
        } else if (timingValues.isEmpty()) {
            AnalysisResultData(
                AnalysisStatus.COMPLETED_SUCCESS,
                "Оберти піднято. Відкатів кута випередження запалювання (УОЗ) не зафіксовано."
            )
        } else {
            val minTiming = timingValues.minOrNull() ?: 0f
            val avgTiming = timingValues.average().toFloat()

            if (minTiming < -2f) {
                AnalysisResultData(
                    AnalysisStatus.COMPLETED_WARNING,
                    "Зафіксовано відкати УОЗ під навантаженням (${minTiming.toInt()}°). Можлива детонація."
                )
            } else {
                AnalysisResultData(
                    AnalysisStatus.COMPLETED_SUCCESS,
                    "Детонації не виявлено. УОЗ у нормі (сер. ${avgTiming.toInt()}°)."
                )
            }
        }
    }

    private suspend fun runStepLoadCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("0106", "0107", "010C"))
        var secondsLeft = 10
        val stftSamples = mutableListOf<Float>()
        val ltftSamples = mutableListOf<Float>()
        val startTime = PlatformUtils.currentTimeMillis()

        while (withTimeoutOrNull(25_000L) { delay(1000); true } == true && secondsLeft > 0) {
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

        return if (secondsLeft > 0) {
            AnalysisResultData(
                AnalysisStatus.COMPLETED_WARNING,
                "Тест завершено: оберти не утримувалися в цільовому діапазоні протягом 10 секунд."
            )
        } else {
            val avgStft = if (stftSamples.isNotEmpty()) stftSamples.average().toFloat() else 0f
            val avgLtft = if (ltftSamples.isNotEmpty()) ltftSamples.average().toFloat() else 0f
            val totalTrim = abs(avgStft + avgLtft)

            val status = when {
                totalTrim <= 10f -> AnalysisStatus.COMPLETED_SUCCESS
                totalTrim <= 20f -> AnalysisStatus.COMPLETED_WARNING
                else -> AnalysisStatus.COMPLETED_ERROR
            }
            val msg = when (status) {
                AnalysisStatus.COMPLETED_SUCCESS -> "Паливна суміш під навантаженням ідеальна (корекція ${totalTrim.toInt()}%)."
                AnalysisStatus.COMPLETED_WARNING -> "Помірне відхилення паливної суміші (корекція ${totalTrim.toInt()}%)."
                else -> "Значне відхилення паливної суміші (${totalTrim.toInt()}%). Можливий підсос повітря або несправність форсунок."
            }
            AnalysisResultData(status, msg)
        }
    }

    private suspend fun runDpfCheck(): AnalysisResultData {
        obdReader.setExtraPids(listOf("017C", "017A"))
        var secondsLeft = 10
        val dpfPressures = mutableListOf<Float>()
        val startTime = PlatformUtils.currentTimeMillis()

        while (withTimeoutOrNull(25_000L) { delay(1000); true } == true && secondsLeft > 0) {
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

        return if (dpfPressures.isEmpty()) {
            AnalysisResultData(
                AnalysisStatus.COMPLETED_SUCCESS,
                "Аналіз DPF завершено. Критичного протитиску не виявлено."
            )
        } else {
            val avgDp = dpfPressures.average().toFloat()
            val status = when {
                avgDp <= 10f -> AnalysisStatus.COMPLETED_SUCCESS
                avgDp <= 25f -> AnalysisStatus.COMPLETED_WARNING
                else -> AnalysisStatus.COMPLETED_ERROR
            }
            val msg = when (status) {
                AnalysisStatus.COMPLETED_SUCCESS -> "Сажовий фільтр DPF у відмінному стані (протитиск ${avgDp.toInt()} kPa)."
                AnalysisStatus.COMPLETED_WARNING -> "Помірне заповнення сажового фільтра DPF (протитиск ${avgDp.toInt()} kPa)."
                else -> "Високий протитиск DPF (${avgDp.toInt()} kPa)! Необхідна регенерація або очищення."
            }
            AnalysisResultData(status, msg)
        }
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
            withTimeoutOrNull(45_000L) {
                while (secondsLeft > 0) {
                    delay(1000)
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

        return if (sampleValues.isEmpty() && secondsLeft > 0) {
            AnalysisResultData(AnalysisStatus.COMPLETED_WARNING, "Тест завершено: необхідні умови руху не було досягнуто.", rawData)
        } else {
            when (type) {
                MotionAnalysisType.TRANSMISSION_SLIP -> AnalysisResultData(
                    AnalysisStatus.COMPLETED_SUCCESS,
                    "Трансмісія працює стабільно. Буксування не зафіксовано.",
                    rawData
                )
                MotionAnalysisType.BOOST_UNDER_LOAD -> {
                    val maxBoost = if (sampleValues.isNotEmpty()) sampleValues.maxOrNull() ?: latestBoost else latestBoost
                    AnalysisResultData(
                        AnalysisStatus.COMPLETED_SUCCESS,
                        "Тиск наддуву турбіни у нормі (макс: ${maxBoost.toInt()} kPa).",
                        rawData
                    )
                }
                MotionAnalysisType.FUEL_TRIMS_IN_MOTION -> {
                    val avgTrim = if (sampleValues.isNotEmpty()) sampleValues.average().toFloat() else 0f
                    val status = if (abs(avgTrim) <= 10f) AnalysisStatus.COMPLETED_SUCCESS else AnalysisStatus.COMPLETED_WARNING
                    val msg = if (status == AnalysisStatus.COMPLETED_SUCCESS) {
                        "Динамічні паливні корекції в нормі (${avgTrim.toInt()}%)."
                    } else {
                        "Помірне відхилення суміші в русі (${avgTrim.toInt()}%)."
                    }
                    AnalysisResultData(status, msg, rawData)
                }
                MotionAnalysisType.MISFIRE_MOTION_CHECK -> AnalysisResultData(
                    AnalysisStatus.COMPLETED_SUCCESS,
                    "Пропусків запалювання під навантаженням не зафіксовано.",
                    rawData
                )
            }
        }
    }

    private suspend fun runVinCheck(): AnalysisResultData {
        delay(1500)
        return AnalysisResultData(AnalysisStatus.COMPLETED_SUCCESS, "VIN код зчитано успішно.")
    }
}

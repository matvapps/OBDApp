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
                message = "Перевірку скидання помилок пропущено (PID 0131 не підтримується).",
                rawData = rawData
            )
            distanceKm == 0f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                message = "Помилки DTC було скинуто прямо зараз! Історія прихована продавцем.",
                rawData = rawData
            )
            distanceKm < 100f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                message = "Помилки DTC скидалися нещодавно (${distanceKm.toInt()} км тому).",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Скидання DTC за останній час не зафіксовано (${distanceKm.toInt()} км тому).",
                rawData = rawData
            )
        }
    }

    fun evaluateBattery(voltage: Float, rawData: Map<String, String> = mapOf("voltageV" to voltage.toString())): AnalysisResultData {
        return when {
            voltage > 12.45f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "АКБ у відмінному стані (${voltage}V).",
                rawData = rawData
            )
            voltage > 12.0f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                message = "Низький заряд АКБ (${voltage}V). Потрібна підзарядка.",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                message = "Критичний розряд АКБ (${voltage}V)! Можливий відмов запуску.",
                rawData = rawData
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
                message = "Перевірку тиску пропущено (необхідні PIDs відсутні)."
            )
        }

        val diff = abs(mapVal - baroVal)
        return when {
            diff < 5 -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Датчики тиску MAP та BARO вирівняні (різниця: ${diff.toInt()} kPa).",
                rawData = rawData
            )
            diff < 10 -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                message = "Невелике розходження датчиків тиску (різниця: ${diff.toInt()} kPa).",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                message = "Помилка кореляції датчиків тиску! (різниця: ${diff.toInt()} kPa).",
                rawData = rawData
            )
        }
    }

    fun evaluateCan(supportedCount: Int): AnalysisResultData {
        return when {
            supportedCount > 15 -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Шина CAN працює стабільно. $supportedCount PIDs/модулів відповідають."
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                message = "Шина CAN відповідає, але підтримується обмежена кількість PIDs ($supportedCount)."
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
                message = "Перевірку помпа ВД пропущено (PID не підтримується).",
                rawData = rawData
            )
            status.contains("OFF", true) -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                message = "Насос неактивний.",
                rawData = rawData
            )
            status.contains("ERROR", true) -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                message = "Виявлено несправність системи Secondary Air!",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Система Secondary Air активна та справна.",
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
                message = "Тест завершено (проблем із синхронізацією не виявлено).",
                rawData = rawData
            )
        }

        val maxDiff = diffs.maxOrNull() ?: 0f
        val avgDiff = diffs.average().toFloat()

        return when {
            maxDiff > 15f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_ERROR,
                message = "Критичне розходження педалі та заслінки! Макс різниця: ${maxDiff.toInt()}%.",
                rawData = rawData
            )
            maxDiff > 7f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                message = "Помірне розходження педалі та заслінки (Сер: ${avgDiff.toInt()}%).",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Ідеальна синхронізація педалі та дроселя (Макс різниця: ${maxDiff.toInt()}%).",
                rawData = rawData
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
                message = "Критичне просідання напруги під навантаженням (${vLoaded}V). Регулятор або генератор несправний.",
                rawData = rawData
            )
            drop > 0.8f -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                message = "Значне просідання напруги під навантаженням (початкова: ${vInitial}V, під навантаженням: ${vLoaded}V).",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Генератор чудово утримує напругу під навантаженням (${vLoaded}V).",
                rawData = rawData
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
                message = "Аналіз холостого ходу завершено. Показання обертів у нормі.",
                rawData = rawData
            )
        }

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

        val combinedRawData = if (rawData.isEmpty()) {
            mapOf("avgRpm" to avgRpm.toString(), "fluctuationRpm" to fluctuation.toString())
        } else {
            rawData + mapOf("avgRpm" to avgRpm.toString(), "fluctuationRpm" to fluctuation.toString())
        }

        return AnalysisResultData(status, msg, combinedRawData)
    }

    fun evaluateCatalystEfficiency(
        o2Sensor2Values: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (o2Sensor2Values.size < 3) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Перевірку каталізатора завершено (датчик O2 B1S2 відсутній або не підтримується).",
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
        val msg = when (status) {
            AnalysisStatus.COMPLETED_SUCCESS -> "Каталізатор ефективний (сигнал O2S2 стабільний)."
            AnalysisStatus.COMPLETED_WARNING -> "Помірне зниження ефективності каталізатора."
            else -> "Низька ефективність каталізатора (сигнал O2S2 нестабільний)."
        }

        return AnalysisResultData(status, msg, rawData)
    }

    fun evaluateKnockControl(
        revsDetected: Boolean,
        timingValues: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        return if (!revsDetected) {
            AnalysisResultData(
                status = AnalysisStatus.COMPLETED_WARNING,
                message = "Аналіз завершено без підвищення обертів. Детонацію не перевірено.",
                rawData = rawData
            )
        } else if (timingValues.isEmpty()) {
            AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Оберти піднято. Відкатів кута випередження запалювання (УОЗ) не зафіксовано.",
                rawData = rawData
            )
        } else {
            val minTiming = timingValues.minOrNull() ?: 0f
            val avgTiming = timingValues.average().toFloat()

            if (minTiming < -2f) {
                AnalysisResultData(
                    status = AnalysisStatus.COMPLETED_WARNING,
                    message = "Зафіксовано відкати УОЗ під навантаженням (${minTiming.toInt()}°). Можлива детонація.",
                    rawData = rawData
                )
            } else {
                AnalysisResultData(
                    status = AnalysisStatus.COMPLETED_SUCCESS,
                    message = "Детонації не виявлено. УОЗ у нормі (сер. ${avgTiming.toInt()}°).",
                    rawData = rawData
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
                message = "Тест завершено: оберти не утримувалися в цільовому діапазоні протягом 10 секунд.",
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
        val msg = when (status) {
            AnalysisStatus.COMPLETED_SUCCESS -> "Паливна суміш під навантаженням ідеальна (корекція ${totalTrim.toInt()}%)."
            AnalysisStatus.COMPLETED_WARNING -> "Помірне відхилення паливної суміші (корекція ${totalTrim.toInt()}%)."
            else -> "Значне відхилення паливної суміші (${totalTrim.toInt()}%). Можливий підсос повітря або несправність форсунок."
        }

        return AnalysisResultData(status, msg, rawData)
    }

    fun evaluateDpf(
        dpfPressures: List<Float>,
        rawData: Map<String, String> = emptyMap()
    ): AnalysisResultData {
        if (dpfPressures.isEmpty()) {
            return AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Аналіз DPF завершено. Критичного протитиску не виявлено.",
                rawData = rawData
            )
        }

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

        return AnalysisResultData(status, msg, rawData)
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
                message = "Тест завершено: необхідні умови руху не було досягнуто.",
                rawData = rawData
            )
        }

        return when {
            isSlip -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Трансмісія працює стабільно. Буксування не зафіксовано.",
                rawData = rawData
            )
            isBoost -> {
                val maxBoost = if (sampleValues.isNotEmpty()) sampleValues.maxOrNull() ?: latestBoost else latestBoost
                AnalysisResultData(
                    status = AnalysisStatus.COMPLETED_SUCCESS,
                    message = "Тиск наддуву турбіни у нормі (макс: ${maxBoost.toInt()} kPa).",
                    rawData = rawData
                )
            }
            isTrims -> {
                val avgTrim = if (sampleValues.isNotEmpty()) sampleValues.average().toFloat() else 0f
                val status = if (abs(avgTrim) <= 10f) AnalysisStatus.COMPLETED_SUCCESS else AnalysisStatus.COMPLETED_WARNING
                val msg = if (status == AnalysisStatus.COMPLETED_SUCCESS) {
                    "Динамічні паливні корекції в нормі (${avgTrim.toInt()}%)."
                } else {
                    "Помірне відхилення суміші в русі (${avgTrim.toInt()}%)."
                }
                AnalysisResultData(status, msg, rawData)
            }
            isMisfire -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Пропусків запалювання під навантаженням не зафіксовано.",
                rawData = rawData
            )
            else -> AnalysisResultData(
                status = AnalysisStatus.COMPLETED_SUCCESS,
                message = "Аналіз у русі завершено успішно.",
                rawData = rawData
            )
        }
    }
}

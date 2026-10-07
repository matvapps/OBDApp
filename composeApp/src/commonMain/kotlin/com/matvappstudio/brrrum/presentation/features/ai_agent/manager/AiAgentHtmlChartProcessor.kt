package com.matvappstudio.brrrum.presentation.features.ai_agent.manager

import com.matvappstudio.brrrum.domain.model.AnalysisDataPointEntity
import com.matvappstudio.brrrum.obd.models.PidObj

object AiAgentHtmlChartProcessor {

    fun processHtmlWithCharts(
        htmlText: String,
        rawData: List<AnalysisDataPointEntity>,
        pidMap: Map<String, PidObj>
    ): String {
        if (htmlText.isBlank()) return htmlText

        val tokenRegex = Regex("\\[INLINE_CHART:([A-Za-z0-9_]+)]")
        val matches = tokenRegex.findAll(htmlText).toList()

        if (matches.isEmpty()) {
            return htmlText
        }

        var resultHtml = htmlText

        matches.forEach { match ->
            val fullToken = match.value
            val key = match.groupValues[1].uppercase()

            val pidCode = resolvePidCode(key, pidMap, rawData)
            val points = if (pidCode != null) {
                rawData.filter {
                    it.pid.equals(pidCode, ignoreCase = true) ||
                    it.pid.equals(pidCode.removePrefix("01"), ignoreCase = true) ||
                    "01${it.pid}".equals(pidCode, ignoreCase = true)
                }
            } else {
                emptyList()
            }

            val validValues = points.mapNotNull { it.value.toFloatOrNull() }

            if (pidCode != null && validValues.isNotEmpty()) {
                val pidObj = pidMap[pidCode] ?: pidMap[pidCode.removePrefix("01")]
                val pidName = pidObj?.shortName ?: pidObj?.name ?: getFallbackPidName(pidCode)
                val unit = pidObj?.units.orEmpty()

                val chartHtml = generateSvgChartHtml(
                    title = pidName,
                    unit = unit,
                    values = validValues
                )
                resultHtml = resultHtml.replace(fullToken, chartHtml)
            } else {
                // Remove token if no telemetry data available for this PID
                resultHtml = resultHtml.replace(fullToken, "")
            }
        }

        // Clean up any remaining unhandled chart tokens
        return resultHtml.replace(Regex("\\[INLINE_CHART:[A-Za-z0-9_]+]"), "")
    }

    private fun resolvePidCode(key: String, pidMap: Map<String, PidObj>, rawData: List<AnalysisDataPointEntity>): String? {
        val cleanKey = key.trim().uppercase()

        // 1. Direct PID hex code match (e.g. 0105, 05, 010C, 0C, 0106)
        val normalizedHex = if (cleanKey.length == 2) "01$cleanKey" else cleanKey
        if (normalizedHex.matches(Regex("01[0-9A-F]{2}")) || cleanKey.matches(Regex("[0-9A-F]{2}"))) {
            return normalizedHex
        }

        // 2. Common alias mapping
        val aliasMatch = when (cleanKey) {
            "RPM", "ENGINE_RPM", "TACHOMETER" -> "010C"
            "COOLANT", "TEMP", "COOLANT_TEMP", "ECT", "WATER_TEMP" -> "0105"
            "SPEED", "VEHICLE_SPEED", "VSS" -> "010D"
            "THROTTLE", "TPS", "THROTTLE_POSITION" -> "0111"
            "STFT", "SHORT_FUEL_TRIM", "SHORT_TERM_FUEL_TRIM" -> "0106"
            "LTFT", "LONG_FUEL_TRIM", "LONG_TERM_FUEL_TRIM" -> "0107"
            "MAP", "INTAKE_PRESSURE", "BOOST" -> "010B"
            "MAF", "AIR_FLOW", "MASS_AIR_FLOW" -> "0110"
            "O2", "O2_VOLTAGE", "O2_SENSOR" -> "0114"
            "BATTERY", "VOLTAGE", "CONTROL_MODULE_VOLTAGE" -> "0142"
            "TIMING", "IGNITION_TIMING", "SPARK" -> "010E"
            "IAT", "INTAKE_TEMP" -> "010F"
            "EGR" -> "012C"
            "OIL_TEMP" -> "015C"
            "FUEL_PRESSURE" -> "010A"
            "FUEL_RAIL_PRESSURE" -> "0123"
            else -> null
        }
        if (aliasMatch != null) return aliasMatch

        // 3. Search pidMap by shortName or name
        pidMap.values.find {
            it.shortName?.uppercase() == cleanKey ||
            it.name?.uppercase()?.replace(" ", "_") == cleanKey
        }?.let { return it.pid }

        // 4. Search rawData for matching PID
        rawData.find { it.pid.uppercase() == cleanKey || "01${it.pid}".uppercase() == cleanKey }?.let {
            return if (it.pid.length == 2) "01${it.pid}" else it.pid
        }

        return null
    }

    private fun generateSvgChartHtml(title: String, unit: String, values: List<Float>): String {
        val width = 320
        val height = 110
        val padLeft = 35f
        val padRight = 15f
        val padTop = 15f
        val padBottom = 20f

        val chartW = width - padLeft - padRight
        val chartH = height - padTop - padBottom

        val minVal = values.minOrNull() ?: 0f
        val maxVal = values.maxOrNull() ?: minVal
        val lastVal = values.last()

        val range = if (maxVal == minVal) 1.0f else (maxVal - minVal)
        val unitStr = if (unit.isNotBlank()) " $unit" else ""

        val points = if (values.size == 1) {
            val y = padTop + chartH / 2
            "$padLeft,$y ${padLeft + chartW},$y"
        } else {
            values.mapIndexed { index, v ->
                val x = padLeft + (index.toFloat() / (values.size - 1)) * chartW
                val y = padTop + chartH - ((v - minVal) / range) * chartH
                "$x,$y"
            }.joinToString(" ")
        }

        val minStr = roundVal(minVal)
        val maxStr = roundVal(maxVal)
        val lastStr = roundVal(lastVal)

        val strokeColor = "#00FFD1"

        return """
            <div class="test-chart-box">
                <div class="chart-title-text">$title</div>
                <div class="chart-legend-row">
                    <span style="color:$strokeColor; font-weight:bold;">■ Telemetry: $lastStr$unitStr</span>
                    <span style="color:#9EABA9; font-size:10px; margin-left:8px;">(Min: $minStr | Max: $maxStr)</span>
                </div>
                <svg viewBox="0 0 $width $height" class="inline-svg-chart">
                    <line x1="$padLeft" y1="$padTop" x2="${width - padRight}" y2="$padTop" stroke="rgba(255,255,255,0.12)" stroke-dasharray="3,3"/>
                    <text x="${padLeft - 5}" y="${padTop + 3}" font-size="8.5" text-anchor="end" fill="#9EABA9">$maxStr$unitStr</text>

                    <line x1="$padLeft" y1="${padTop + chartH / 2}" x2="${width - padRight}" y2="${padTop + chartH / 2}" stroke="rgba(255,255,255,0.12)" stroke-dasharray="3,3"/>

                    <line x1="$padLeft" y1="${padTop + chartH}" x2="${width - padRight}" y2="${padTop + chartH}" stroke="rgba(255,255,255,0.12)" stroke-dasharray="3,3"/>
                    <text x="${padLeft - 5}" y="${padTop + chartH + 3}" font-size="8.5" text-anchor="end" fill="#9EABA9">$minStr$unitStr</text>

                    <polyline fill="none" stroke="$strokeColor" stroke-width="2.2" points="$points" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
            </div>
        """.trimIndent()
    }

    private fun getFallbackPidName(pid: String): String {
        return when (pid.uppercase().removePrefix("01")) {
            "0C" -> "Engine Speed (RPM)"
            "05" -> "Coolant Temperature"
            "0D" -> "Vehicle Speed"
            "11" -> "Throttle Position"
            "06" -> "Short Term Fuel Trim"
            "07" -> "Long Term Fuel Trim"
            "0B" -> "Intake Manifold Pressure"
            "10" -> "Air Flow Rate"
            "14" -> "O2 Sensor Voltage"
            "42" -> "Control Module Voltage"
            "0E" -> "Ignition Timing Advance"
            "0F" -> "Intake Air Temperature"
            else -> "PID $pid"
        }
    }

    private fun roundVal(value: Float): String {
        val i = value.toInt()
        return if (value == i.toFloat()) i.toString() else ((value * 10).toInt() / 10f).toString()
    }
}

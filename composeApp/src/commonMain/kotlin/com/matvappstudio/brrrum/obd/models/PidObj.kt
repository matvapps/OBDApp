package com.matvappstudio.brrrum.obd.models

import com.matvappstudio.brrrum.obd.ExpressionEvaluator
import com.matvappstudio.brrrum.utils.PlatformUtils

class PidObj(
    var pid: String,
    var mode: String? = "01",
    var name: String? = null,
    var shortName: String? = null,
    var equation: String? = null,
    var units: String? = null,
    var header: String? = null,
    var minValue: Double = 0.0,
    var maxValue: Double = 0.0,
    var normalMin: Double? = null,
    var normalMax: Double? = null,
    var warning: String? = null,
    var critical: String? = null
) {
    fun getValue(A: Int, B: Int, C: Int, D: Int, isMetric: Boolean = true, raw: String = ""): String {
        val expression = equation ?: return A.toString()
        val eq = expression.uppercase()
        
        return when (eq) {
            "HEX_TO_ASCII" -> hexToAscii(raw)
            "HEX" -> if (raw.startsWith("0x")) raw else "0x$raw"
            "PAIR_HEX_TO_INT" -> "${(A shl 8) or B}, ${(C shl 8) or D}"
            "FUEL_SYS_STATUS" -> decodeFuelSysStatus(A)
            "FUEL_TYPE" -> decodeFuelType(A)
            "OBD_STD" -> decodeObdStd(A)
            "EMISSION_REQ" -> decodeEmissionReq(A)
            "MON_STATUS" -> decodeMonitorStatus(A, B, C, D)
            "SEC_AIR_STATUS" -> decodeSecAirStatus(A)
            "O2_SENSORS_PRESENT" -> decodeO2SensorsPresent(A)
            "AUX_INPUT_STATUS" -> if ((A and 1) == 1) "PTO Active" else "PTO Inactive"
            "DTC" -> decodeDtc(raw)
            else -> {
                val result = ExpressionEvaluator.evaluate(expression, A, B, C, D)
                val finalValue = if (!isMetric) convertToImperial(result) else result
                
                if (finalValue.isNaN() || finalValue.isInfinite()) "0.0" else PlatformUtils.formatDouble(finalValue, 1)
            }
        }
    }

    fun isCritical(value: Double): Boolean {
        val range = critical ?: return false
        return evaluateRange(value, range)
    }

    fun isWarning(value: Double): Boolean {
        val range = warning ?: return false
        return evaluateRange(value, range)
    }

    fun isLowOrHigh(value: Double): Int {
        val min = normalMin ?: return 0
        val max = normalMax ?: return 0
        return when {
            value < min -> -1
            value > max -> 1
            else -> 0
        }
    }

    private fun evaluateRange(value: Double, rangeStr: String): Boolean {
        if (rangeStr.isBlank()) return false
        
        // Handle "or" conditions like "<15 or >85"
        if (rangeStr.contains(" or ", ignoreCase = true)) {
            val parts = rangeStr.split(Regex(" or ", RegexOption.IGNORE_CASE))
            return parts.any { evaluateSingleRange(value, it.trim()) }
        }
        
        return evaluateSingleRange(value, rangeStr.trim())
    }

    private fun evaluateSingleRange(value: Double, part: String): Boolean {
        return when {
            part.startsWith(">=") -> {
                val threshold = part.substring(2).trim().toDoubleOrNull() ?: return false
                value >= threshold
            }
            part.startsWith("<=") -> {
                val threshold = part.substring(2).trim().toDoubleOrNull() ?: return false
                value <= threshold
            }
            part.startsWith(">") -> {
                val threshold = part.substring(1).trim().toDoubleOrNull() ?: return false
                value > threshold
            }
            part.startsWith("<") -> {
                val threshold = part.substring(1).trim().toDoubleOrNull() ?: return false
                value < threshold
            }
            else -> {
                // Assume simple numeric value means "> threshold"
                val threshold = part.toDoubleOrNull() ?: return false
                value > threshold
            }
        }
    }

    fun getMinValue(isMetric: Boolean): Double {
        if (isMetric) return minValue
        return convertToImperial(minValue)
    }

    fun getMaxValue(isMetric: Boolean): Double {
        if (isMetric) return maxValue
        return convertToImperial(maxValue)
    }

    private fun hexToAscii(hex: String): String {
        return try {
            val sb = StringBuilder()
            for (i in hex.indices step 2) {
                if (i + 2 <= hex.length) {
                    val str = hex.substring(i, i + 2)
                    val decimal = str.toInt(16)
                    if (decimal in 32..126) sb.append(decimal.toChar())
                }
            }
            sb.toString().trim()
        } catch (_: NumberFormatException) {
            hex
        }
    }

    private fun decodeFuelSysStatus(a: Int): String {
        return when (a) {
            1 -> "Open loop"
            2 -> "Closed loop"
            4 -> "OL-Drive"
            8 -> "OL-Fault"
            16 -> "CL-Fault"
            else -> "Unknown ($a)"
        }
    }

    private fun decodeFuelType(a: Int): String {
        return when (a) {
            1 -> "Gasoline"
            2 -> "Methanol"
            3 -> "Ethanol"
            4 -> "Diesel"
            5 -> "LPG"
            6 -> "CNG"
            7 -> "Propane"
            8 -> "Electric"
            9 -> "Bifuel Gasoline"
            10 -> "Bifuel Methanol"
            11 -> "Bifuel Ethanol"
            12 -> "Bifuel LPG"
            13 -> "Bifuel CNG"
            14 -> "Bifuel Propane"
            15 -> "Bifuel Electric"
            16 -> "Bifuel Hybrid"
            17 -> "Hybrid Gasoline"
            18 -> "Hybrid Ethanol"
            19 -> "Hybrid Diesel"
            20 -> "Hybrid Electric"
            21 -> "Hybrid Mixed"
            22 -> "Hybrid Regen"
            else -> "Other ($a)"
        }
    }

    private fun decodeObdStd(a: Int): String {
        return when (a) {
            1 -> "OBD-II (US)"
            2 -> "EOBD (EU)"
            3 -> "OBD and EOBD"
            4 -> "OBD-I"
            5 -> "Not OBD"
            6 -> "EOBD (Japan)"
            7 -> "EOBD (Brazil)"
            8 -> "EOBD (Korea)"
            9 -> "EOBD (India)"
            else -> "Other ($a)"
        }
    }

    private fun decodeEmissionReq(a: Int): String {
        return when (a) {
            1 -> "Euro 3"
            2 -> "Euro 4"
            3 -> "Euro 5"
            4 -> "Euro 6"
            else -> "Standard ($a)"
        }
    }

    private fun decodeMonitorStatus(a: Int, b: Int, c: Int, d: Int): String {
        val mil = if ((a and 0x80) != 0) "MIL ON" else "MIL OFF"
        val dtcCount = a and 0x7F
        return "$mil, $dtcCount DTCs"
    }

    private fun decodeSecAirStatus(a: Int): String {
        return when (a) {
            1 -> "Upstream"
            2 -> "Downstream"
            4 -> "Atmosphere/Off"
            8 -> "On for diagnostics"
            else -> "Unknown ($a)"
        }
    }

    private fun decodeO2SensorsPresent(a: Int): String {
        val b1 = a and 0x0F
        val b2 = (a and 0xF0) shr 4
        return "B1: ${b1.toString(2)}, B2: ${b2.toString(2)}"
    }

    private fun decodeDtc(raw: String): String {
        val hex = raw.trim().replace(" ", "")
        if (hex.length < 4) return ""

        val codes = mutableListOf<String>()
        hex.chunked(4).forEach { chunk ->
            if (chunk.length == 4 && chunk != "0000") {
                val firstHexDigit = chunk.substring(0, 1).toInt(16)
                val type = when (firstHexDigit shr 2) {
                    0 -> "P"
                    1 -> "C"
                    2 -> "B"
                    3 -> "U"
                    else -> "P"
                }
                val secondDigit = firstHexDigit and 0x03
                codes.add(type + secondDigit + chunk.substring(1))
            }
        }
        return codes.joinToString(", ")
    }

    private fun convertToImperial(value: Double): Double {
        return when (units?.lowercase()) {
            "km/h", "км/ч", "км/год" -> value * 0.621371
            "°c", "c", "°с" -> value * 1.8 + 32
            "kpa", "кпа" -> value * 0.145038
            "km", "км" -> value * 0.621371
            "m", "м" -> value * 3.28084
            "l/100km", "л/100км" -> if (value != 0.0) 235.215 / value else 0.0
            "g/s", "г/с" -> value * 0.132277
            "nm", "нм" -> value * 0.737562
            else -> value
        }
    }

    fun getUnitLabel(isMetric: Boolean): String {
        if (isMetric) return units ?: ""
        return when (units?.lowercase()) {
            "km/h", "км/ч", "км/год" -> "mph"
            "°c", "c", "°с" -> "°F"
            "kpa", "кпа" -> "psi"
            "km", "км" -> "mi"
            "m", "м" -> "ft"
            "l/100km", "л/100км" -> "mpg"
            "g/s", "г/с" -> "lb/min"
            "nm", "нм" -> "lb-ft"
            else -> units ?: ""
        }
    }

    val pidCode: String
        get() = if (pid == "ATRV") pid else (mode ?: "01") + pid

    val priority: Int
        get() {
            return when (pid) {
                // Дуже високий пріоритет (оновлювати максимально часто)
                "0C", // RPM
                "0D", // Speed
                "10", // MAF
                "0B", // MAP
                "11", // Throttle
                "5E", // Fuel Rate
                "04", // Engine Load
                "0E", // Timing Advance
                    -> 1

                // Середній пріоритет (1–2 рази/сек)
                "05", // Coolant Temp
                "0F", // Intake Air Temp
                "5C", // Oil Temp
                "42", // Control Module Voltage
                "14", "15", "16", "17", // Fuel Trim Bank 1
                "18", "19", "1A", "1B", // Fuel Trim Bank 2
                "46", "47", // O2 Sensor / Equivalence Ratio
                    -> 5

                // Низький пріоритет (раз на кілька секунд)
                "ATRV", // Battery Voltage
                "01",   // Monitor Status
                "2F",   // Fuel Level
                "1F",   // Run Time Since Engine Start
                "31",   // Distance since DTC cleared
                "33",   // Barometric Pressure
                "13",   // O2 Sensors Present
                    -> 10

                "09",   // VIN / Calibration ID
                    -> 20

                // За замовчуванням — середній/високий
                else -> 3
            }
        }

    val expectedDataLength: Int
        get() {
            if (pid == "ATRV") return 0
            val eq = equation?.uppercase() ?: return 1
            return when {
                pid.endsWith("00") || pid.endsWith("20") || pid.endsWith("40") || 
                pid.endsWith("60") || pid.endsWith("80") || pid.endsWith("A0") || 
                pid.endsWith("C0") -> 4
                eq == "MON_STATUS" -> 4
                eq == "PAIR_HEX_TO_INT" -> 4
                eq.contains("D") -> 4
                eq.contains("C") -> 3
                eq.contains("B") -> 2
                eq == "DTC" -> 2 // 1 DTC is 2 bytes
                else -> 1
            }
        }

    val isInternal: Boolean
        get() = pid.endsWith("00") || pid.endsWith("20") || pid.endsWith("40") || 
                pid.endsWith("60") || pid.endsWith("80") || pid.endsWith("A0") || 
                pid.endsWith("C0")

    val isNumeric: Boolean
        get() {
            val eq = equation?.uppercase() ?: return true
            return when (eq) {
                "HEX_TO_ASCII", "HEX", "PAIR_HEX_TO_INT", "FUEL_SYS_STATUS", 
                "FUEL_TYPE", "OBD_STD", "EMISSION_REQ", "MON_STATUS", 
                "SEC_AIR_STATUS", "O2_SENSORS_PRESENT", "AUX_INPUT_STATUS", "DTC" -> false
                else -> true
            }
        }

    companion object {
        fun fromCsv(line: String): PidObj? {
            val tokens = parseCsvLine(line)
            if (tokens.size < 7) return null
            return PidObj(
                name = tokens[0],
                pid = if (tokens[2].length >= 4) tokens[2].substring(2) else tokens[2],
                mode = if (tokens[2].length >= 4) tokens[2].substring(0, 2) else "01",
                equation = tokens[3],
                minValue = tokens[4].toDoubleOrNull() ?: 0.0,
                maxValue = tokens[5].toDoubleOrNull() ?: 0.0,
                units = tokens[6],
                header = tokens.getOrNull(7) ?: "7E0"
            )
        }

        private fun parseCsvLine(line: String): List<String> {
            val values = mutableListOf<String>()
            val value = StringBuilder()
            var quoted = false
            var index = 0

            while (index < line.length) {
                val character = line[index]
                when {
                    character == '"' && quoted && index + 1 < line.length && line[index + 1] == '"' -> {
                        value.append('"')
                        index++
                    }
                    character == '"' -> quoted = !quoted
                    character == ',' && !quoted -> {
                        values += value.toString().trim()
                        value.clear()
                    }
                    else -> value.append(character)
                }
                index++
            }

            values += value.toString().trim()
            return values
        }
    }
}

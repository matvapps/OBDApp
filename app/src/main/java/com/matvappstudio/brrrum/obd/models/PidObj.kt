package com.matvappstudio.brrrum.obd.models

import org.mariuszgromada.math.mxparser.Argument
import org.mariuszgromada.math.mxparser.Expression
import org.mariuszgromada.math.mxparser.Function
import java.util.Locale

class PidObj(
    var pid: String,
    var mode: String? = "01",
    var name: String? = null,
    var shortName: String? = null,
    var equation: String? = null,
    var units: String? = null,
    var header: String? = null,
    var minValue: Double = 0.0,
    var maxValue: Double = 0.0
) {
    fun getValue(A: Int, B: Int, C: Int, D: Int, isMetric: Boolean = true, raw: String = ""): String {
        if (equation.isNullOrEmpty()) return A.toString()
        
        return when (equation?.uppercase(Locale.getDefault())) {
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
            else -> try {
                val formula = equation!!.lowercase(Locale.getDefault())
                    .replace("int24(a:b:c)", "((a*65536)+(b*256)+c)")

                val func = Function("At(a,b,c,d) = $formula")
                val expression = Expression(
                    "At(a,b,c,d)",
                    func,
                    Argument("a = $A"),
                    Argument("b = $B"),
                    Argument("c = $C"),
                    Argument("d = $D")
                )
                var result = expression.calculate()

                if (!isMetric) {
                    result = convertToImperial(result)
                }

                if (result.isNaN()) "0" else String.format(Locale.US, "%.2f", result)
            } catch (e: Exception) {
                "0"
            }
        }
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
        } catch (e: Exception) {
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
        return "B1: ${Integer.toBinaryString(b1)}, B2: ${Integer.toBinaryString(b2)}"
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

    val isInternal: Boolean
        get() = pid.endsWith("00") || pid.endsWith("20") || pid.endsWith("40") || 
                pid.endsWith("60") || pid.endsWith("80") || pid.endsWith("A0") || 
                pid.endsWith("C0")

    companion object {
        fun fromCsv(line: String): PidObj? {
            val tokens = line.split(",").map { it.trim().removeSurrounding("\"") }
            if (tokens.size < 4) return null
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
    }
}

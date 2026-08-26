package com.matvappstudio.obdapp.obd.models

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
            "HEX" -> raw
            "PAIR_HEX_TO_INT" -> "${(A shl 8) or B}, ${(C shl 8) or D}"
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

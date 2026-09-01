package com.matvappstudio.brrrum.utils

import android.content.Context
import com.matvappstudio.brrrum.R
import com.matvappstudio.brrrum.obd.models.PidObj
import java.io.BufferedReader
import java.io.InputStreamReader

object PidUtility {
    private val pidsCache = mutableMapOf<String, PidObj>()

    fun getPidsFromAssets(context: Context, fileName: String): List<PidObj> {
        return try {
            context.assets.open(fileName).use { getPidsFromInputStream(it) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    fun getPidsFromFile(file: java.io.File): List<PidObj> {
        return try {
            java.io.FileInputStream(file).use { getPidsFromInputStream(it) }
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun getPidsFromInputStream(inputStream: java.io.InputStream): List<PidObj> {
        val pids = mutableListOf<PidObj>()
        val reader = BufferedReader(InputStreamReader(inputStream))
        val headerLine = reader.readLine() ?: return emptyList()
        val columns = headerLine.split(",").map { it.trim().removeSurrounding("\"").lowercase() }

        var line: String?
        while (reader.readLine().also { line = it } != null) {
            val tokens = parseCsvLine(line!!)
            if (tokens.isEmpty()) continue

            val pid = createPidFromTokens(tokens, columns)
            pid?.let {
                pids.add(it)
                pidsCache[it.pidCode] = it
            }
        }
        return pids
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        var currentToken = StringBuilder()
        var inQuotes = false

        for (char in line) {
            when {
                char == '\"' -> inQuotes = !inQuotes
                char == ',' && !inQuotes -> {
                    result.add(currentToken.toString().trim().removeSurrounding("\""))
                    currentToken = StringBuilder()
                }
                else -> currentToken.append(char)
            }
        }
        result.add(currentToken.toString().trim().removeSurrounding("\""))
        return result
    }

    private fun createPidFromTokens(tokens: List<String>, columns: List<String>): PidObj? {
        var mode = "01"
        var pid = ""
        var name = ""
        var shortName = ""
        var formula = ""
        var units = ""
        var min = 0.0
        var max = 0.0
        var header = "7E0"

        for (i in tokens.indices) {
            if (i >= columns.size) break
            val value = tokens[i]
            when (columns[i]) {
                "mode" -> mode = value.padStart(2, '0')
                "pid" -> pid = value
                "modeandpid" -> {
                    if (value.length >= 4) {
                        mode = value.substring(0, 2)
                        pid = value.substring(2)
                    } else {
                        pid = value
                    }
                }
                "name", "description" -> name = value
                "shortname" -> shortName = value
                "formula", "equation" -> formula = value
                "units" -> units = value
                "min", "min value" -> min = value.toDoubleOrNull() ?: 0.0
                "max", "max value" -> max = value.toDoubleOrNull() ?: 0.0
                "header" -> header = value
            }
        }

        if (pid.isEmpty() && name != "Module Voltage" && name != "Voltage") return null
        if (pid.isEmpty() && (name == "Module Voltage" || name == "Voltage")) pid = "ATRV"

        return PidObj(pid, mode, name, shortName, formula, units, header, min, max)
    }

    fun getPidObj(pidCode: String): PidObj? = pidsCache[pidCode]

    fun getDeviceDimenBy(context: Context, pidCode: String, isMetric: Boolean = true): String {
        return if (pidCode == "ATRV") "V"
        else pidsCache[pidCode]?.getUnitLabel(isMetric) ?: ""
    }

    fun getDeviceNameBy(context: Context, pidCode: String): String {
        return pidsCache[pidCode]?.shortName ?: context.getString(R.string.no_description_str)
    }

    fun getDeviceIconIdBy(pidCode: String): Int {
        val pid = pidsCache[pidCode]
        return when {
            pidCode == "ATRV" -> R.drawable.ac
            pidCode == "03" || pidCode == "07" || pidCode == "0A" -> R.drawable.ic_engine_errors
            pidCode.contains("0105") || pid?.name?.contains("coolant", true) == true -> R.drawable.ic_coolant_temp
            pidCode.contains("015C") || pid?.name?.contains("oil", true) == true -> R.drawable.ic_oil
            pid?.units == "°C" || pidCode.contains("temp", ignoreCase = true) -> R.drawable.ic_temp
            pid?.units == "V" -> R.drawable.ic_voltmeter
            pid?.units?.contains("kPa") == true -> R.drawable.ic_pressure
            pidCode.endsWith("0A") || pidCode.endsWith("23") -> R.drawable.ic_topl
            pidCode.endsWith("2F") -> R.drawable.ic_topl
            pidCode.endsWith("33") -> R.drawable.ic_atmos
            pidCode.endsWith("11") -> R.drawable.ic_speedometer
            else -> R.drawable.ic_zaglush
        }
    }
}

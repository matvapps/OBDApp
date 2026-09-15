package com.matvappstudio.brrrum.utils

import brrrum.composeapp.generated.resources.Res
import brrrum.composeapp.generated.resources.ac
import brrrum.composeapp.generated.resources.ic_atmos
import brrrum.composeapp.generated.resources.ic_coolant_temp
import brrrum.composeapp.generated.resources.ic_engine_errors
import brrrum.composeapp.generated.resources.ic_oil
import brrrum.composeapp.generated.resources.ic_pressure
import brrrum.composeapp.generated.resources.ic_speedometer
import brrrum.composeapp.generated.resources.ic_temp
import brrrum.composeapp.generated.resources.ic_topl
import brrrum.composeapp.generated.resources.ic_voltmeter
import brrrum.composeapp.generated.resources.ic_zaglush
import com.matvappstudio.brrrum.obd.models.PidObj
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.ExperimentalResourceApi

object PidUtility {
    private val pidsCache = mutableMapOf<String, PidObj>()
    private var rangesCache: Map<String, PidRanges>? = null

    private data class PidRanges(
        val normalMin: Double?,
        val normalMax: Double?,
        val warning: String?,
        val critical: String?
    )

    @OptIn(ExperimentalResourceApi::class)
    suspend fun getPidsFromResource(fileName: String): List<PidObj> = withContext(Dispatchers.Default) {
        try {
            if (rangesCache == null) {
                loadRanges()
            }
            val bytes = Res.readBytes("files/$fileName")
            getPidsFromBytes(bytes)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    @OptIn(ExperimentalResourceApi::class)
    private suspend fun loadRanges() {
        try {
            val bytes = Res.readBytes("files/pids_min_max_ranges.csv")
            val content = bytes.decodeToString()
            val lines = content.lines()
            if (lines.isEmpty()) return

            val headerLine = lines[0]
            val columns = headerLine.split(",").map { it.trim().removeSurrounding("\"").lowercase() }

            val ranges = mutableMapOf<String, PidRanges>()
            for (i in 1 until lines.size) {
                val line = lines[i]
                if (line.isBlank()) continue
                val tokens = parseCsvLine(line)
                if (tokens.size < 3) continue

                val modeAndPid = tokens[columns.indexOf("modeandpid")]
                val normalMin = tokens.getOrNull(columns.indexOf("normal min"))?.toDoubleOrNull()
                val normalMax = tokens.getOrNull(columns.indexOf("normal max"))?.toDoubleOrNull()
                val warning = tokens.getOrNull(columns.indexOf("warning"))
                val critical = tokens.getOrNull(columns.indexOf("critical"))

                ranges[modeAndPid] = PidRanges(normalMin, normalMax, warning, critical)
            }
            rangesCache = ranges
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getPidsFromFile(path: String): List<PidObj> = withContext(Dispatchers.Default) {
        try {
            val bytes = FileUtils.readFileBytes(path) ?: return@withContext emptyList()
            getPidsFromBytes(bytes)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    private fun getPidsFromBytes(bytes: ByteArray): List<PidObj> {
        val pids = mutableListOf<PidObj>()
        val content = bytes.decodeToString()
        val lines = content.lines()
        if (lines.isEmpty()) return emptyList()

        val headerLine = lines[0]
        val columns = headerLine.split(",").map { it.trim().removeSurrounding("\"").lowercase() }

        for (i in 1 until lines.size) {
            val line = lines[i]
            if (line.isBlank()) continue
            val tokens = parseCsvLine(line)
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

        val pidObj = PidObj(pid, mode, name, shortName, formula, units, header, min, max)
        
        // Apply ranges if available
        rangesCache?.get(pidObj.pidCode)?.let { rangeData ->
            pidObj.normalMin = rangeData.normalMin
            pidObj.normalMax = rangeData.normalMax
            pidObj.warning = rangeData.warning
            pidObj.critical = rangeData.critical
        }

        return pidObj
    }

    fun getPidObj(pidCode: String): PidObj? = pidsCache[pidCode]

    fun toFullPid(pid: String): String {
        if (pid.equals("ATRV", ignoreCase = true)) return "ATRV"
        return if (pid.length == 2) "01$pid" else pid
    }

    fun findChartPidKey(chartPids: List<String>, pointPid: String): String? {
        val fullPointPid = toFullPid(pointPid)
        return chartPids.find { toFullPid(it) == fullPointPid }
    }

    fun getDeviceDimenBy(pidCode: String, isMetric: Boolean = true): String {
        return if (pidCode == "ATRV") "V"
        else pidsCache[pidCode]?.getUnitLabel(isMetric) ?: ""
    }

    fun getDeviceNameBy(pidCode: String): String {
        return pidsCache[pidCode]?.shortName ?: "no description"
    }

    fun getDeviceIconBy(pidCode: String): DrawableResource? {
        val pid = pidsCache[pidCode]
        return when {
            pidCode == "ATRV" -> Res.drawable.ac
            pidCode == "03" || pidCode == "07" || pidCode == "0A" -> Res.drawable.ic_engine_errors
            pidCode.contains("0105") || pid?.name?.contains("coolant", true) == true -> Res.drawable.ic_coolant_temp
            pidCode.contains("015C") || pid?.name?.contains("oil", true) == true -> Res.drawable.ic_oil
            pid?.units == "°C" || pidCode.contains("temp", ignoreCase = true) -> Res.drawable.ic_temp
            pid?.units == "V" -> Res.drawable.ic_voltmeter
            pid?.units?.contains("kPa") == true -> Res.drawable.ic_pressure
            pidCode.endsWith("0A") || pidCode.endsWith("23") -> Res.drawable.ic_topl
            pidCode.endsWith("2F") -> Res.drawable.ic_topl
            pidCode.endsWith("33") -> Res.drawable.ic_atmos
            pidCode.endsWith("11") -> Res.drawable.ic_speedometer
            else -> Res.drawable.ic_zaglush
        }
    }
}


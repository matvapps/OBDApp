package com.matvappstudio.brrrum.presentation.features.ai_agent

import com.matvappstudio.brrrum.domain.model.AnalysisDataPointEntity
import com.matvappstudio.brrrum.obd.models.PidObj

internal object AnalysisDataFormatter {

    fun format(data: List<AnalysisDataPointEntity>, pidMap: Map<String, PidObj>): String {
        if (data.isEmpty()) return "No data collected"

        val grouped = data.groupBy { it.pid }
        val result = StringBuilder()
        val dtcCodes = grouped["DTC"].orEmpty().map { it.value }.distinct()
        val freezeFrames = grouped
            .filterKeys { it.startsWith("FREEZE_") }
            .mapKeys { it.key.removePrefix("FREEZE_") }

        dtcCodes.forEach { code ->
            result.append("DTC $code")
            freezeFrames[code]?.lastOrNull()?.value?.let { freezeFrame ->
                result.append(" | FreezeFrame for $code: $freezeFrame")
            }
            result.append("; ")
        }

        freezeFrames
            .filterKeys { it !in dtcCodes }
            .forEach { (code, points) ->
                result.append("FreezeFrame for $code: ${points.lastOrNull()?.value}; ")
            }

        grouped
            .filterKeys { it != "DTC" && !it.startsWith("FREEZE_") }
            .forEach { (pid, points) ->
                val pidName = pidMap[pid]?.shortName ?: pidMap[pid]?.name ?: pid
                val values = points.mapNotNull { it.value.toFloatOrNull() }
                if (values.isEmpty()) {
                    result.append("$pidName:${points.lastOrNull()?.value}; ")
                } else {
                    val min = values.minOrNull()
                    val max = values.maxOrNull()
                    if (min == max) {
                        result.append("$pidName:$min; ")
                    } else {
                        result.append("$pidName[$min..$max] ${values.first()}->${values.last()}; ")
                    }
                }
            }

        return result.toString().trim()
    }
}

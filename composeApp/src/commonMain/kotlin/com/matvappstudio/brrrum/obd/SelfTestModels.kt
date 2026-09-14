package com.matvappstudio.brrrum.obd

import kotlinx.serialization.Serializable

@Serializable
enum class SelfTestStatus {
    PASSED,
    FAILED,
    OUT_OF_RANGE,
    UNKNOWN
}

@Serializable
data class SelfTestResult(
    val testId: Int,
    val componentId: Int,
    val measuredValue: Int,
    val minimumValue: Int,
    val maximumValue: Int,
    val status: SelfTestStatus,
    val rawRecord: String
) {
    val testIdHex: String get() = "%02X".format(testId)
    val componentIdHex: String get() = "%02X".format(componentId)
}

object Mode06Decoder {
    /**
     * Decodes the common SAE Mode 06 layout:
     * 46 [test id] [component id] [value] [minimum] [maximum].
     *
     * Values are kept as raw unsigned 16-bit numbers because scaling and units
     * are ECU/test specific and cannot be inferred safely from a generic reply.
     */
    fun decode(raw: String): List<SelfTestResult> {
        val hex = raw.uppercase().replace(Regex("[^0-9A-F]"), "")
        val modeIndex = hex.indexOf("46")
        if (modeIndex < 0) return emptyList()

        val payload = hex.substring(modeIndex + 2)
        val results = mutableListOf<SelfTestResult>()
        var offset = 0
        while (offset + 16 <= payload.length) {
            val record = payload.substring(offset, offset + 16)
            val testId = record.substring(0, 2).toIntOrNull(16) ?: break
            val componentId = record.substring(2, 4).toIntOrNull(16) ?: break
            val measured = record.substring(4, 8).toIntOrNull(16) ?: break
            val minimum = record.substring(8, 12).toIntOrNull(16) ?: break
            val maximum = record.substring(12, 16).toIntOrNull(16) ?: break
            val status = when {
                minimum > maximum -> SelfTestStatus.UNKNOWN
                measured in minimum..maximum -> SelfTestStatus.PASSED
                measured < minimum || measured > maximum -> SelfTestStatus.OUT_OF_RANGE
                else -> SelfTestStatus.UNKNOWN
            }
            results += SelfTestResult(
                testId = testId,
                componentId = componentId,
                measuredValue = measured,
                minimumValue = minimum,
                maximumValue = maximum,
                status = status,
                rawRecord = record
            )
            offset += 16
        }
        return results
    }
}

object SelfTestCatalog {
    val definitions = listOf(
        "01" to "Misfire monitor",
        "02" to "Fuel system monitor",
        "03" to "Comprehensive component monitor",
        "04" to "Catalyst monitor",
        "05" to "Heated catalyst monitor",
        "06" to "Evaporative system monitor",
        "07" to "Secondary air system monitor",
        "08" to "A/C refrigerant monitor",
        "09" to "Oxygen sensor monitor",
        "0A" to "Oxygen sensor heater monitor",
        "0B" to "EGR / VVT monitor",
        "0C" to "NMHC catalyst monitor",
        "0D" to "NOx / SCR monitor",
        "0E" to "Boost pressure monitor",
        "0F" to "Exhaust gas sensor monitor",
        "10" to "Particulate matter filter monitor"
    )
}

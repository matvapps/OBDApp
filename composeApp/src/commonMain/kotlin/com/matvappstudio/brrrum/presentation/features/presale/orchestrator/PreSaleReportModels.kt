package com.matvappstudio.brrrum.presentation.features.presale.orchestrator

import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_cold.ColdAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_motion.MotionAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.dynamic_hot_stationary.StationaryHotAnalysisType
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisStatus
import com.matvappstudio.brrrum.presentation.features.presale.multianalysis.AnalysisType
import com.matvappstudio.brrrum.utils.PlatformUtils
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

@Serializable
data class PidSample(
    val t: Long,     // Milliseconds from test start
    val pid: String, // PID code e.g. "010C"
    val v: Float     // Value
)

/**
 * Global model that collects all diagnostic data from all phases of the Pre-sale check.
 * This structure will be used to generate the final AI report.
 */
@Serializable
data class PreSaleReportData(
    val sessionId: Long = PlatformUtils.currentTimeMillis(),
    // Phase 1: VIN & Visual
    val vinInfo: VinReportData? = null,
    val visualPhotos: List<PhotoReportData> = emptyList(),
    val obdVinMatchAnalysis: AnalysisResultData? = null,
    val manualVinAnalysis: AnalysisResultData? = null,

    // Phase 2: Static OBD & Multi-Analysis
    val dtcScan: DtcReportData? = null,
    val multiAnalysis: Map<AnalysisType, AnalysisResultData> = emptyMap(),
    val dynamicCold: Map<ColdAnalysisType, AnalysisResultData> = emptyMap(),

    // Phase 3 & 4: Hot OBD
    val engineWarmup: WarmupReportData? = null,
    val dynamicHotStationary: Map<StationaryHotAnalysisType, AnalysisResultData> = emptyMap(),
    val dynamicHotMotion: Map<MotionAnalysisType, AnalysisResultData> = emptyMap(),

    // Step 1 Task 3 (Future)
    val marketAnalysis: MarketReportData? = null
)

@Serializable
data class VinReportData(
    val vin: String,
    val brand: String? = null,
    val model: String? = null,
    val year: String? = null,
    val fuelType: String? = null,
    val engineCapacity: String? = null,
    val power: String? = null,
    val specs: Map<String, String> = emptyMap()
)

@Serializable
data class PhotoReportData(
    val path: String,
    val category: String, // e.g., "Exterior", "Interior", "Engine"
    val timestamp: Long
)

@Serializable
data class DtcFaultItem(
    val code: String,
    val title: String,
    val description: String? = null,
    val status: String = "CONFIRMED",
    val difficulty: String? = null,
    val diyPossible: Boolean? = null
)

@Serializable
data class DtcReportData(
    val faults: List<DtcFaultItem> = emptyList(),
    val freezeFrames: Map<String, Map<String, String>> = emptyMap()
) {
    companion object {
        fun fromFaults(faults: List<Fault>, freezeFrames: Map<String, Map<String, String>> = emptyMap()): DtcReportData {
            val items = faults.map { 
                DtcFaultItem(
                    code = it.code, 
                    title = it.title, 
                    description = it.description,
                    status = it.status.name,
                    difficulty = it.repair?.difficulty,
                    diyPossible = it.repair?.diyPossible
                ) 
            }
            return DtcReportData(items, freezeFrames)
        }
    }
}

@Serializable
data class AnalysisResultData(
    val status: AnalysisStatus,
    val message: String? = null,
    val rawData: Map<String, String> = emptyMap(),
    val messageKey: String? = null,
    val formatArgs: List<String> = emptyList()
) {
    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun encodeSamples(samples: List<PidSample>): String {
            return json.encodeToString(ListSerializer(PidSample.serializer()), samples)
        }

        fun decodeSamples(jsonString: String?): List<PidSample> {
            if (jsonString.isNullOrBlank()) return emptyList()
            return try {
                json.decodeFromString(ListSerializer(PidSample.serializer()), jsonString)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }
}

@Serializable
data class WarmupReportData(
    val startTemp: Float,
    val targetTemp: Float,
    val timeToWarmupSec: Int,
    val tempTrend: List<Pair<Long, Float>> = emptyList()
)

@Serializable
data class MarketReportData(
    val averagePrice: Double? = null,
    val demandLevel: String? = null, // e.g., "High", "Low"
    val competitionLevel: String? = null
)

@Serializable
data class PreSaleSessionData(
    val sessionId: Long,
    val reportData: PreSaleReportData,
    val stepIndex: Int,
    val maxStepIndexReached: Int,
    val updatedAt: Long
)


package com.matvappstudio.brrrum.obd.models

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CommonCause(
    val id: String,
    val likelihood: String? = null,
    val label: Map<String, String> = emptyMap()
)

@Serializable
data class Repair(
    val difficulty: String? = null,
    @SerialName("diy_possible") val diyPossible: Boolean? = null,
    @SerialName("estimated_cost_eur") val estimatedCostEur: List<Double> = emptyList(),
    @SerialName("estimated_hours") val estimatedHours: List<Double> = emptyList()
)

@Serializable
data class Flags(
    val mil: Boolean? = null,
    @SerialName("emissions_relevant") val emissionsRelevant: Boolean? = null,
    @SerialName("drive_cycle_required") val driveCycleRequired: Boolean? = null
)

@Serializable
data class FaultDto(
    val code: String,
    val category: String? = null,
    val title: Map<String, String> = emptyMap(),
    val description: Map<String, String> = emptyMap(),
    @SerialName("affected_components") val affectedComponents: List<String> = emptyList(),
    @SerialName("common_causes") val commonCauses: List<CommonCauseDto> = emptyList(),
    val symptoms: List<Map<String, String>> = emptyList(),
    val repair: RepairDto? = null,
    val flags: FlagsDto? = null,
    val references: List<String> = emptyList(),
    @SerialName("related_codes") val relatedCodes: List<String> = emptyList(),
    val sources: List<String> = emptyList()
)

@Serializable
data class CommonCauseDto(
    val id: String,
    val likelihood: String? = null,
    val label: Map<String, String> = emptyMap()
)

@Serializable
data class RepairDto(
    val difficulty: String? = null,
    @SerialName("diy_possible") val diyPossible: Boolean? = null,
    @SerialName("estimated_cost_eur") val estimatedCostEur: List<Double> = emptyList(),
    @SerialName("estimated_hours") val estimatedHours: List<Double> = emptyList()
)

@Serializable
data class FlagsDto(
    val mil: Boolean? = null,
    @SerialName("emissions_relevant") val emissionsRelevant: Boolean? = null,
    @SerialName("drive_cycle_required") val driveCycleRequired: Boolean? = null
)

fun FaultDto.toFault(): Fault {
    val englishTitle = title["en"] ?: title.values.firstOrNull() ?: code
    val russianTitle = title["ru"] ?: ""
    val englishDesc = description["en"] ?: description.values.firstOrNull()
    val russianDesc = description["ru"] ?: ""

    return Fault(
        id = 0,
        code = code,
        category = category,
        titles = title,
        descriptions = description,
        affectedComponents = affectedComponents,
        commonCauses = commonCauses.map { CommonCause(it.id, it.likelihood, it.label) },
        symptoms = symptoms,
        repair = repair?.let { Repair(it.difficulty, it.diyPossible, it.estimatedCostEur, it.estimatedHours) },
        flags = flags?.let { Flags(it.mil, it.emissionsRelevant, it.driveCycleRequired) },
        references = references,
        relatedCodes = relatedCodes,
        sources = sources,
        title = englishTitle,
        titleRu = russianTitle,
        description = englishDesc,
        descriptionRu = russianDesc
    )
}

@Entity("trouble_codes")
data class Fault(
    val id: Int = 0,
    @PrimaryKey val code: String,
    @Ignore val category: String? = null,
    @Ignore val titles: Map<String, String> = emptyMap(),
    @Ignore val descriptions: Map<String, String> = emptyMap(),
    @Ignore val affectedComponents: List<String> = emptyList(),
    @Ignore val commonCauses: List<CommonCause> = emptyList(),
    @Ignore val symptoms: List<Map<String, String>> = emptyList(),
    @Ignore val repair: Repair? = null,
    @Ignore val flags: Flags? = null,
    @Ignore val references: List<String> = emptyList(),
    @Ignore val relatedCodes: List<String> = emptyList(),
    @Ignore val sources: List<String> = emptyList(),
    val title: String,
    @ColumnInfo("title_ru") val titleRu: String,
    val description: String?,
    @ColumnInfo("description_ru") val descriptionRu: String,
    @Ignore var status: FaultStatus = FaultStatus.CONFIRMED,
    @Ignore var hasFreezeFrame: Boolean = false
) {
    constructor(id: Int, code: String, title: String, titleRu: String, description: String?, descriptionRu: String) : 
        this(
            id = id,
            code = code,
            category = null,
            titles = mapOf("en" to title, "ru" to titleRu),
            descriptions = mapOf("en" to (description ?: ""), "ru" to descriptionRu),
            title = title,
            titleRu = titleRu,
            description = description,
            descriptionRu = descriptionRu,
            status = FaultStatus.CONFIRMED,
            hasFreezeFrame = false
        )

    fun getTitle(lang: String = "en"): String {
        val l = lang.lowercase()
        return titles[l]
            ?: titles["en"]
            ?: titles.values.firstOrNull()
            ?: title.ifBlank { titleRu }
            ?: code
    }

    fun getDescription(lang: String = "en"): String {
        val l = lang.lowercase()
        return descriptions[l]
            ?: descriptions["en"]
            ?: descriptions.values.firstOrNull()
            ?: description
            ?: descriptionRu
            ?: ""
    }

    fun getSymptoms(lang: String = "en"): List<String> {
        val l = lang.lowercase()
        return symptoms.map { map ->
            map[l] ?: map["en"] ?: map.values.firstOrNull() ?: ""
        }.filter { it.isNotBlank() }
    }
}

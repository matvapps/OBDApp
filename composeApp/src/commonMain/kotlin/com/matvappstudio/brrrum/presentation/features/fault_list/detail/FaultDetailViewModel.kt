package com.matvappstudio.brrrum.presentation.features.fault_list.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.domain.repository.TranslationRepository
import com.matvappstudio.brrrum.domain.repository.TranslationResult
import com.matvappstudio.brrrum.obd.models.Fault
import com.matvappstudio.brrrum.obd.models.Flags
import com.matvappstudio.brrrum.obd.models.Repair
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CommonCauseItem(
    val id: String,
    val likelihood: String?,
    val label: String
)

data class FaultDetailUiState(
    val fault: Fault? = null,
    val title: String = "",
    val description: String = "",
    val category: String? = null,
    val affectedComponents: List<String> = emptyList(),
    val commonCauses: List<CommonCauseItem> = emptyList(),
    val symptoms: List<String> = emptyList(),
    val repair: Repair? = null,
    val flags: Flags? = null,
    val relatedCodes: List<String> = emptyList(),
    val references: List<String> = emptyList(),
    val sources: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val isTranslating: Boolean = false
)

class FaultDetailViewModel(
    private val code: String,
    private val faultsRepository: FaultsRepository,
    private val translationRepository: TranslationRepository,
    private val prefs: PrefsRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(FaultDetailUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadFault()
    }

    private fun loadFault() {
        viewModelScope.launch {
            val fault = faultsRepository.getFault(code.trim().uppercase())
            if (fault == null) {
                _uiState.value = FaultDetailUiState(isLoading = false)
                return@launch
            }

            val targetLanguage = prefs.language.lowercase()
            val englishTitle = fault.getTitle("en")
            val englishDescription = fault.getDescription("en")
            val englishSymptoms = fault.getSymptoms("en")
            val englishCauses = fault.commonCauses.map { cause ->
                cause.label["en"] ?: cause.label.values.firstOrNull() ?: cause.id
            }
            val englishComponents = fault.affectedComponents.map {
                it.replace("_", " ").replaceFirstChar { c -> c.uppercase() } 
            }

            _uiState.value = FaultDetailUiState(
                fault = fault,
                title = englishTitle.ifBlank { fault.code },
                description = englishDescription,
                category = fault.category,
                affectedComponents = englishComponents,
                commonCauses = fault.commonCauses.mapIndexed { idx, cause ->
                    CommonCauseItem(cause.id, cause.likelihood, englishCauses[idx])
                },
                symptoms = englishSymptoms,
                repair = fault.repair,
                flags = fault.flags,
                relatedCodes = fault.relatedCodes,
                references = fault.references,
                sources = fault.sources,
                isLoading = false,
                isTranslating = targetLanguage != "en"
            )

            if (targetLanguage == "en") return@launch

            val translatedTitle = translate(englishTitle, targetLanguage)
            val translatedDescription = translate(englishDescription, targetLanguage)
            val translatedSymptoms = englishSymptoms.map { translate(it, targetLanguage) }
            val translatedCauses = englishCauses.map { translate(it, targetLanguage) }
            val translatedComponents = englishComponents.map { translate(it, targetLanguage) }

            val finalCommonCauses = fault.commonCauses.mapIndexed { idx, cause ->
                CommonCauseItem(cause.id, cause.likelihood, translatedCauses.getOrNull(idx) ?: englishCauses[idx])
            }

            _uiState.update {
                it.copy(
                    title = translatedTitle.ifBlank { englishTitle }.ifBlank { fault.code },
                    description = translatedDescription.ifBlank { englishDescription },
                    affectedComponents = translatedComponents.ifEmpty { englishComponents },
                    commonCauses = finalCommonCauses,
                    symptoms = translatedSymptoms.ifEmpty { englishSymptoms },
                    isTranslating = false
                )
            }
        }
    }

    private suspend fun translate(text: String, targetLanguage: String): String {
        if (text.isBlank()) return ""
        return when (val result = translationRepository.translate(text, "en", targetLanguage)) {
            is TranslationResult.Success -> result.text
            else -> text
        }
    }
}

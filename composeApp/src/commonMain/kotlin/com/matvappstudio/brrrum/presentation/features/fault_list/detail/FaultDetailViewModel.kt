package com.matvappstudio.brrrum.presentation.features.fault_list.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.domain.repository.FaultsRepository
import com.matvappstudio.brrrum.domain.repository.TranslationRepository
import com.matvappstudio.brrrum.domain.repository.TranslationResult
import com.matvappstudio.brrrum.obd.models.Fault
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FaultDetailUiState(
    val fault: Fault? = null,
    val title: String = "",
    val description: String = "",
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
            val englishTitle = fault.title.trim()
            val russianTitle = fault.titleRu.trim()
            val englishDescription = fault.description.orEmpty().trim()
            val russianDescription = fault.descriptionRu.trim()

            val titleSourceLanguage = if (
                (targetLanguage == "en" && englishTitle.isNotEmpty()) || russianTitle.isEmpty()
            ) "en" else "ru"
            val descriptionSourceLanguage = if (
                (targetLanguage == "en" && englishDescription.isNotEmpty()) || russianDescription.isEmpty()
            ) "en" else "ru"
            val sourceTitle = if (titleSourceLanguage == "en") englishTitle else russianTitle
            val sourceDescription = if (descriptionSourceLanguage == "en") {
                englishDescription
            } else {
                russianDescription.ifBlank { englishDescription }
            }

            _uiState.value = FaultDetailUiState(
                fault = fault,
                title = sourceTitle.ifBlank { fault.code },
                description = sourceDescription,
                isLoading = false,
                isTranslating = targetLanguage != titleSourceLanguage ||
                    targetLanguage != descriptionSourceLanguage
            )

            if (
                targetLanguage == titleSourceLanguage &&
                targetLanguage == descriptionSourceLanguage
            ) return@launch

            val translatedTitle = if (targetLanguage == titleSourceLanguage) {
                sourceTitle
            } else {
                translate(sourceTitle, titleSourceLanguage, targetLanguage)
            }
            val translatedDescription = if (targetLanguage == descriptionSourceLanguage) {
                sourceDescription
            } else {
                translate(sourceDescription, descriptionSourceLanguage, targetLanguage)
            }
            _uiState.value = _uiState.value.copy(
                title = translatedTitle.ifBlank { sourceTitle.ifBlank { fault.code } },
                description = translatedDescription.ifBlank { sourceDescription },
                isTranslating = false
            )
        }
    }

    private suspend fun translate(text: String, sourceLanguage: String, targetLanguage: String): String {
        if (text.isBlank()) return ""
        return when (val result = translationRepository.translate(text, sourceLanguage, targetLanguage)) {
            is TranslationResult.Success -> result.text
            else -> ""
        }
    }
}

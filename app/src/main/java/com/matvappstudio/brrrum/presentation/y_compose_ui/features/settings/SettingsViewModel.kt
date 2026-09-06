package com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings

import android.content.Intent
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import com.matvappstudio.brrrum.BuildConfig
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.obd.ObdService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SettingsUiState(
    val languageCode: String = "en",
    val isMetric: Boolean = true,
    val isAutoRun: Boolean = false,
    val isHistoryEnabled: Boolean = false,
    val isOptimizePerformance: Boolean = true,
    val isNotificationsEnabled: Boolean = true,
    val isSoundEnabled: Boolean = true,
    val version: String = "ver ${BuildConfig.VERSION_NAME}"
)

class SettingsViewModel(
    private val prefs: PrefsRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    private fun loadSettings() {
        _uiState.update {
            it.copy(
                languageCode = prefs.language,
                isMetric = prefs.isMetric,
                isAutoRun = prefs.isAutoRun,
                isHistoryEnabled = prefs.isHistoryEnabled,
                isOptimizePerformance = prefs.isOptimizePerformance,
                isNotificationsEnabled = prefs.isNotificationsEnabled,
                isSoundEnabled = prefs.isSoundEnabled
            )
        }
    }

    fun toggleAutoRun(checked: Boolean) {
        prefs.isAutoRun = checked
        _uiState.update { it.copy(isAutoRun = checked) }
    }

    fun toggleHistory(checked: Boolean) {
        prefs.isHistoryEnabled = checked
        _uiState.update { it.copy(isHistoryEnabled = checked) }
    }

    fun toggleOptimizePerformance(checked: Boolean) {
        prefs.isOptimizePerformance = checked
        _uiState.update { it.copy(isOptimizePerformance = checked) }
    }

    fun toggleNotifications(checked: Boolean) {
        prefs.isNotificationsEnabled = checked
        _uiState.update { it.copy(isNotificationsEnabled = checked) }
    }

    fun toggleSound(checked: Boolean) {
        prefs.isSoundEnabled = checked
        _uiState.update { it.copy(isSoundEnabled = checked) }
    }

    fun setLanguage(languageCode: String) {
        prefs.language = languageCode
        _uiState.update { it.copy(languageCode = languageCode) }
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(languageCode))
    }

    fun setUnits(isMetric: Boolean) {
        prefs.isMetric = isMetric
        _uiState.update { it.copy(isMetric = isMetric) }
        
        prefs.context.startService(Intent(prefs.context, ObdService::class.java).apply {
            action = ObdService.ACTION_UPDATE_UNITS
        })
    }
}

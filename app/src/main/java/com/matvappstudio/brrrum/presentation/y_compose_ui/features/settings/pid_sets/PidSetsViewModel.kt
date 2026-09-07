package com.matvappstudio.brrrum.presentation.y_compose_ui.features.settings.pid_sets

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.data.local.prefs.PrefsRepo
import com.matvappstudio.brrrum.obd.models.PidFileInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.File
import java.io.FileOutputStream

data class PidSetsUiState(
    val files: List<PidFileInfo> = emptyList(),
    val isLoading: Boolean = false
)

class PidSetsViewModel(
    private val prefs: PrefsRepo
) : ViewModel() {

    private val _uiState = MutableStateFlow(PidSetsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadFiles()
    }

    fun loadFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }
            val allPidFiles = mutableListOf<PidFileInfo>()

            // 1. Load from assets
            try {
                prefs.context.assets.list("")?.filter { it.endsWith(".csv") && it != "obd2_std_PIDs.csv" }?.forEach { name ->
                    allPidFiles.add(PidFileInfo(name, true))
                }
            } catch (e: Exception) {
                Timber.e(e)
            }

            // 2. Load from internal storage
            val files = prefs.context.filesDir.listFiles()?.filter { it.extension == "csv" } ?: emptyList()
            files.forEach { file ->
                allPidFiles.add(PidFileInfo(file.name, false, file.lastModified(), file))
            }

            _uiState.update { it.copy(files = allPidFiles, isLoading = false) }
        }
    }

    fun importFile(uri: Uri, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val fileName = getFileName(uri) ?: "custom_pids_${System.currentTimeMillis()}.csv"
                val destinationFile = File(prefs.context.filesDir, fileName)

                prefs.context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(destinationFile).use { output ->
                        input.copyTo(output)
                    }
                }
                loadFiles()
                onResult(true)
            } catch (e: Exception) {
                Timber.e(e)
                onResult(false)
            }
        }
    }

    private fun getFileName(uri: Uri): String? {
        val path = uri.path ?: return null
        return path.substringAfterLast('/')
    }

    fun deleteFile(pidFileInfo: PidFileInfo, onResult: (Boolean) -> Unit) {
        if (pidFileInfo.isAsset) {
            onResult(false)
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            pidFileInfo.file?.let { file ->
                if (file.delete()) {
                    loadFiles()
                    onResult(true)
                } else {
                    onResult(false)
                }
            } ?: onResult(false)
        }
    }
}

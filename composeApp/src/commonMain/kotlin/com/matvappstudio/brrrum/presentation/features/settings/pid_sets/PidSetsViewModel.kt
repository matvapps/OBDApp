package com.matvappstudio.brrrum.presentation.features.settings.pid_sets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.domain.model.PidFileInfo
import com.matvappstudio.brrrum.presentation.Contract
import com.matvappstudio.brrrum.utils.FileUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PidSetsUiState(
    val files: List<PidFileInfo> = emptyList(),
    val isLoading: Boolean = false
)

class PidSetsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PidSetsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadFiles()
    }

    fun loadFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }
            
            val assets = Contract.BUILT_IN_PID_FILES.map {
                PidFileInfo(fileName = it, isAsset = true) 
            }
            
            val internal = FileUtils.getPidFilesFromInternalStorage()
            
            val allPidFiles = assets + internal

            _uiState.update { it.copy(files = allPidFiles, isLoading = false) }
        }
    }

    fun importFile(path: String, fileName: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val success = FileUtils.copyFileToInternalStorage(path, fileName)
            if (success) {
                loadFiles()
            }
            onResult(success)
        }
    }

    fun deleteFile(pidFileInfo: PidFileInfo, onResult: (Boolean) -> Unit) {
        if (pidFileInfo.isAsset || pidFileInfo.path == null) {
            onResult(false)
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            val success = FileUtils.deletePidFile(pidFileInfo.path)
            if (success) {
                loadFiles()
            }
            onResult(success)
        }
    }
}

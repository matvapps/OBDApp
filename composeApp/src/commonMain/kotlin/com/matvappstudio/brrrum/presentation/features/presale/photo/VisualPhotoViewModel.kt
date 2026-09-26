package com.matvappstudio.brrrum.presentation.features.presale.photo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matvappstudio.brrrum.presentation.features.presale.models.CapturedPhoto
import com.matvappstudio.brrrum.presentation.features.presale.models.PhotoSlot
import com.matvappstudio.brrrum.presentation.features.presale.models.VisualPhotoResult
import com.matvappstudio.brrrum.presentation.features.presale.orchestrator.PhotoReportData
import com.matvappstudio.brrrum.utils.PlatformUtils
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString

class VisualPhotoViewModel(
    private val onPhotosConfirmed: (List<PhotoReportData>) -> Unit
) : ViewModel() {

    private val slots = PhotoSlot.entries
    
    private val _uiState = MutableStateFlow(VisualPhotoResult())
    val uiState = _uiState.asStateFlow()

    private val _previewPhoto = MutableStateFlow<CapturedPhoto?>(null)
    val previewPhoto = _previewPhoto.asStateFlow()

    fun getCurrentSlot(): PhotoSlot {
        return slots[_uiState.value.currentSlotIndex.coerceIn(0, slots.size - 1)]
    }

    fun getTotalSlots(): Int {
        return slots.size
    }

    fun onPhotoCaptured(path: String) {
        val currentSlot = slots[_uiState.value.currentSlotIndex]
        Napier.i("VisualPhotoViewModel: Photo captured for ${currentSlot.id} at $path")
        
        val captured = CapturedPhoto(
            slot = currentSlot,
            localPath = path,
            isConfirmed = false
        )
        _previewPhoto.value = captured
    }

    fun confirmPhoto() {
        val captured = _previewPhoto.value ?: return
        Napier.d("VisualPhotoViewModel: Photo confirmed for ${captured.slot.id}")
        
        _uiState.update { state ->
            val updatedPhotos = state.photos.toMutableMap()
            updatedPhotos[captured.slot] = captured.copy(isConfirmed = true)
            
            val nextIndex = state.currentSlotIndex + 1
            val isFinished = nextIndex >= slots.size
            
            val newState = if (!isFinished) {
                state.copy(
                    photos = updatedPhotos,
                    currentSlotIndex = nextIndex
                )
            } else {
                state.copy(
                    photos = updatedPhotos,
                    isAnalysisComplete = true
                )
            }
            
            if (isFinished) {
                viewModelScope.launch {
                    val photoReports = updatedPhotos.values.map { photo ->
                        val title = try { getString(photo.slot.titleRes) } catch (_: Exception) { photo.slot.id }
                        PhotoReportData(photo.localPath, title, PlatformUtils.currentTimeMillis())
                    }
                    onPhotosConfirmed(photoReports)
                }
            }
            
            newState
        }
        _previewPhoto.value = null
    }

    fun retakePhoto() {
        val captured = _previewPhoto.value
        Napier.d("VisualPhotoViewModel: Retake requested for ${captured?.slot?.id}")
        _previewPhoto.value = null
    }
}

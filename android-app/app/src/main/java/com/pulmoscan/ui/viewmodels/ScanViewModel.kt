package com.pulmoscan.ui.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulmoscan.ai.AIDetectionService
import com.pulmoscan.data.FileUploadRepository
import com.pulmoscan.data.Result
import com.pulmoscan.data.ScanRepository
import com.pulmoscan.data.models.DetectionResult
import com.pulmoscan.data.models.ScanRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File

data class ScanUiState(
    val patientName: String = "",
    val patientAge: Int = 0,
    val selectedImageUri: Uri? = null,
    val selectedImagePath: String = "",
    val isProcessing: Boolean = false,
    val uploadProgress: Int = 0,
    val detectionResult: DetectionResult? = null,
    val error: String? = null,
    val successMessage: String? = null,
    val isImageSelected: Boolean = false,
    val isScanSaved: Boolean = false,
    val currentScanId: String = ""
)

class ScanViewModel(
    private val fileUploadRepository: FileUploadRepository,
    private val aiDetectionService: AIDetectionService,
    private val scanRepository: ScanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun updatePatientName(name: String) {
        _uiState.value = _uiState.value.copy(patientName = name)
    }

    fun updatePatientAge(age: String) {
        val ageInt = age.toIntOrNull() ?: 0
        if (ageInt in 0..150) {
            _uiState.value = _uiState.value.copy(patientAge = ageInt)
        }
    }

    fun selectImage(uri: Uri, imagePath: String) {
        if (uri.scheme == null) {
            setError("Invalid image URI")
            return
        }

        _uiState.value = _uiState.value.copy(
            selectedImageUri = uri,
            selectedImagePath = imagePath,
            isImageSelected = true,
            error = null
        )
    }

    fun clearSelectedImage() {
        _uiState.value = _uiState.value.copy(
            selectedImageUri = null,
            selectedImagePath = "",
            isImageSelected = false
        )
    }

    fun uploadAndAnalyze(patientId: String) {
        val currentState = _uiState.value

        if (!validateInput(currentState)) {
            return
        }

        viewModelScope.launch {
            _uiState.value = currentState.copy(
                isProcessing = true,
                error = null,
                successMessage = null
            )

            try {
                val imageFile = File(currentState.selectedImagePath)
                
                val uploadResult = fileUploadRepository.uploadXrayImage(
                    file = imageFile,
                    patientId = patientId
                )

                val imageUrl = when (uploadResult) {
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            uploadProgress = 100,
                            successMessage = "Image uploaded successfully"
                        )
                        uploadResult.data
                    }
                    is Result.Error -> {
                        setError("Upload failed: ${uploadResult.exception.message}")
                        return@launch
                    }
                    is Result.Loading -> {
                        return@launch
                    }
                }

                val detectionResult = performAIDetection(currentState.selectedImagePath)

                _uiState.value = _uiState.value.copy(
                    detectionResult = detectionResult,
                    successMessage = "Analysis complete",
                    uploadProgress = 100
                )

            } catch (e: Exception) {
                setError("Operation failed: ${e.message}")
            } finally {
                _uiState.value = _uiState.value.copy(isProcessing = false)
            }
        }
    }

    fun saveScanResults(patientId: String, doctorId: String = "") {
        val currentState = _uiState.value

        if (currentState.detectionResult == null || currentState.selectedImageUri == null) {
            setError("No scan results to save")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = currentState.copy(isProcessing = true)

                val scanRecord = ScanRecord(
                    patientId = patientId,
                    doctorId = doctorId,
                    patientName = currentState.patientName,
                    patientAge = currentState.patientAge,
                    imageUrl = currentState.selectedImageUri.toString(),
                    detectionResult = currentState.detectionResult,
                    status = if (doctorId.isBlank()) "pending" else "assigned",
                    createdAt = System.currentTimeMillis(),
                    updatedAt = System.currentTimeMillis()
                )

                val result = scanRepository.saveScan(scanRecord)

                when (result) {
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isScanSaved = true,
                            currentScanId = result.data,
                            successMessage = "Scan saved successfully with ID: ${result.data}",
                            isProcessing = false
                        )
                    }
                    is Result.Error -> {
                        setError("Failed to save scan: ${result.exception.message}")
                        _uiState.value = _uiState.value.copy(isProcessing = false)
                    }
                    is Result.Loading -> {
                        return@launch
                    }
                }

            } catch (e: Exception) {
                setError("Save failed: ${e.message}")
                _uiState.value = _uiState.value.copy(isProcessing = false)
            }
        }
    }

    fun resetForm() {
        _uiState.value = ScanUiState()
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }

    private suspend fun performAIDetection(imagePath: String): DetectionResult? {
        return when (val result = aiDetectionService.detectPneumonia(imagePath)) {
            is Result.Success -> result.data
            is Result.Error -> {
                setError("Detection failed: ${result.exception.message}")
                null
            }
            is Result.Loading -> null
        }
    }

    private fun validateInput(state: ScanUiState): Boolean {
        return when {
            state.patientName.isBlank() -> {
                setError("Patient name is required")
                false
            }
            state.patientAge <= 0 || state.patientAge > 150 -> {
                setError("Valid patient age is required (1-150)")
                false
            }
            state.selectedImagePath.isBlank() -> {
                setError("Please select an image")
                false
            }
            !File(state.selectedImagePath).exists() -> {
                setError("Selected image file not found")
                false
            }
            else -> true
        }
    }

    private fun setError(message: String) {
        _uiState.value = _uiState.value.copy(
            error = message,
            isProcessing = false
        )
    }
}

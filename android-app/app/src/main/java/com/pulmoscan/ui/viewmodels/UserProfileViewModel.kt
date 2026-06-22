package com.pulmoscan.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulmoscan.data.Result
import com.pulmoscan.data.UserProfileRepository
import com.pulmoscan.data.models.DoctorProfile
import com.pulmoscan.data.models.Gender
import com.pulmoscan.data.models.PatientProfile
import com.pulmoscan.data.models.Specialty
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

sealed class UserProfile {
    data class Doctor(val profile: DoctorProfile) : UserProfile()
    data class Patient(val profile: PatientProfile) : UserProfile()
    object Empty : UserProfile()
}

data class UserProfileUiState(
    val userProfile: UserProfile = UserProfile.Empty,
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null,
    val isDoctorProfile: Boolean = false,
    val selectedSpecialty: String = "",
    val availableDoctors: List<DoctorProfile> = emptyList()
)

class UserProfileViewModel(
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserProfileUiState())
    val uiState: StateFlow<UserProfileUiState> = _uiState.asStateFlow()

    fun loadDoctorProfile(userId: String) {
        if (userId.isBlank()) {
            setError("User ID cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = userProfileRepository.getDoctorProfile(userId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        userProfile = UserProfile.Doctor(result.data),
                        isDoctorProfile = true,
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    setError("Failed to load doctor profile: ${result.exception.message}")
                }
                is Result.Loading -> {
                    return@launch
                }
            }
        }
    }

    fun loadPatientProfile(userId: String) {
        if (userId.isBlank()) {
            setError("User ID cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = userProfileRepository.getPatientProfile(userId)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        userProfile = UserProfile.Patient(result.data),
                        isDoctorProfile = false,
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    setError("Failed to load patient profile: ${result.exception.message}")
                }
                is Result.Loading -> {
                    return@launch
                }
            }
        }
    }

    fun updateDoctorProfile(doctorId: String, profile: DoctorProfile) {
        if (doctorId.isBlank()) {
            setError("Doctor ID cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = userProfileRepository.updateDoctorProfile(doctorId, profile)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        userProfile = UserProfile.Doctor(profile),
                        successMessage = "Profile updated successfully",
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    setError("Failed to update profile: ${result.exception.message}")
                }
                is Result.Loading -> {
                    return@launch
                }
            }
        }
    }

    fun updatePatientProfile(patientId: String, profile: PatientProfile) {
        if (patientId.isBlank()) {
            setError("Patient ID cannot be empty")
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = userProfileRepository.updatePatientProfile(patientId, profile)) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        userProfile = UserProfile.Patient(profile),
                        successMessage = "Profile updated successfully",
                        isLoading = false
                    )
                }
                is Result.Error -> {
                    setError("Failed to update profile: ${result.exception.message}")
                }
                is Result.Loading -> {
                    return@launch
                }
            }
        }
    }

    fun saveDoctorSpecialty(doctorId: String, specialty: String) {
        if (doctorId.isBlank()) {
            setError("Doctor ID cannot be empty")
            return
        }

        if (specialty.isBlank()) {
            setError("Specialty cannot be empty")
            return
        }

        _uiState.value = _uiState.value.copy(selectedSpecialty = specialty)

        viewModelScope.launch {
            val currentProfile = when (val profile = _uiState.value.userProfile) {
                is UserProfile.Doctor -> profile.profile
                else -> {
                    setError("No doctor profile loaded")
                    return@launch
                }
            }

            val updatedProfile = currentProfile.copy(specialty = specialty)
            updateDoctorProfile(doctorId, updatedProfile)
        }
    }

    fun getAvailableDoctors(specialty: String): Flow<List<DoctorProfile>> {
        return if (specialty.isBlank()) {
            emptyFlow()
        } else {
            flow {
                when (val result = userProfileRepository.searchDoctors(specialty)) {
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            availableDoctors = result.data
                        )
                        emit(result.data)
                    }
                    is Result.Error -> {
                        setError("Failed to fetch doctors: ${result.exception.message}")
                        emit(emptyList())
                    }
                    is Result.Loading -> {
                        return@flow
                    }
                }
            }
        }
    }

    fun getTopRatedDoctors(): Flow<List<DoctorProfile>> {
        return flow {
            when (val result = userProfileRepository.getTopRatedDoctors()) {
                is Result.Success -> {
                    _uiState.value = _uiState.value.copy(
                        availableDoctors = result.data
                    )
                    emit(result.data)
                }
                is Result.Error -> {
                    setError("Failed to fetch doctors: ${result.exception.message}")
                    emit(emptyList())
                }
                is Result.Loading -> {
                    return@flow
                }
            }
        }
    }

    fun searchDoctorsByName(name: String): Flow<List<DoctorProfile>> {
        return if (name.isBlank()) {
            emptyFlow()
        } else {
            flow {
                when (val result = userProfileRepository.searchDoctorsByName(name)) {
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            availableDoctors = result.data
                        )
                        emit(result.data)
                    }
                    is Result.Error -> {
                        setError("Failed to search doctors: ${result.exception.message}")
                        emit(emptyList())
                    }
                    is Result.Loading -> {
                        return@flow
                    }
                }
            }
        }
    }

    fun searchDoctorsByCountry(country: String): Flow<List<DoctorProfile>> {
        return if (country.isBlank()) {
            emptyFlow()
        } else {
            flow {
                when (val result = userProfileRepository.searchDoctorsByCountry(country)) {
                    is Result.Success -> {
                        _uiState.value = _uiState.value.copy(
                            availableDoctors = result.data
                        )
                        emit(result.data)
                    }
                    is Result.Error -> {
                        setError("Failed to search doctors: ${result.exception.message}")
                        emit(emptyList())
                    }
                    is Result.Loading -> {
                        return@flow
                    }
                }
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun clearSuccessMessage() {
        _uiState.value = _uiState.value.copy(successMessage = null)
    }

    fun resetProfile() {
        _uiState.value = UserProfileUiState()
    }

    private fun setError(message: String) {
        _uiState.value = _uiState.value.copy(
            error = message,
            isLoading = false
        )
    }
}

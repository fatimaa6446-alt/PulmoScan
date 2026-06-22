package com.pulmoscan.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pulmoscan.data.AuthRepository
import com.pulmoscan.data.PreferencesManager
import com.pulmoscan.data.models.LoginResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val user: LoginResponse? = null,
    val isLoggedIn: Boolean = false,
    val isSignUpSuccessful: Boolean = false,
    val needsRoleSelection: Boolean = false
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)
    private val authRepository = AuthRepository(preferencesManager)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    /**
     * Sign up a new user
     */
    fun signup(
        email: String,
        password: String,
        name: String,
        role: String = "patient",
        specialty: String? = null,
        hospital: String? = null,
        licenseId: String? = null,
        country: String? = null
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.signup(
                email = email,
                password = password,
                name = name,
                role = role,
                specialty = specialty,
                hospital = hospital,
                licenseId = licenseId,
                country = country
            )
            result.onSuccess { loginResponse ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    user = loginResponse,
                    isSignUpSuccessful = true,
                    isLoggedIn = true,
                    needsRoleSelection = false
                )
            }
            result.onFailure { exception ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    error = exception.message ?: "Signup failed"
                )
            }
        }
    }

    /**
     * Login with email and password
     */
    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.login(email, password)
            result.onSuccess { loginResponse ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    user = loginResponse,
                    isLoggedIn = true,
                    needsRoleSelection = loginResponse.role.isEmpty()
                )
            }
            result.onFailure { exception ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    error = exception.message ?: "Login failed"
                )
            }
        }
    }

    /**
     * Set user role (for first-time login)
     */
    fun setUserRole(role: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            val result = authRepository.setUserRole(role)
            result.onSuccess {
                val currentUser = _uiState.value.user
                _uiState.value = AuthUiState(
                    isLoading = false,
                    user = currentUser?.copy(role = role),
                    isLoggedIn = true,
                    needsRoleSelection = false
                )
            }
            result.onFailure { exception ->
                _uiState.value = AuthUiState(
                    isLoading = false,
                    error = exception.message ?: "Failed to set role"
                )
            }
        }
    }

    /**
     * Logout the current user
     */
    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _uiState.value = AuthUiState()
        }
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

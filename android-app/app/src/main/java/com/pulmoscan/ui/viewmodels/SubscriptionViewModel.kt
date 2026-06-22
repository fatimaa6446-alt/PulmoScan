package com.pulmoscan.ui.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pulmoscan.data.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SubscriptionUiState(
    val planName: String = "Free",
    val isPremium: Boolean = false,
    val scansRemaining: Int = 5,
    val monthlyScansLimit: Int = 5,
    val consultationsRemaining: Int = 2,
    val monthlyConsultationsLimit: Int = 2,
    val chatUnlimited: Boolean = false,
    val videoCallSupport: Boolean = false,
    val exportReports: Boolean = false,
    val subscriptionEndDate: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class SubscriptionViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesManager = PreferencesManager(application)

    private val _uiState = MutableStateFlow(SubscriptionUiState())
    val uiState: StateFlow<SubscriptionUiState> = _uiState

    init {
        loadSubscriptionStatus()
    }

    /**
     * Load subscription status from preferences
     */
    private fun loadSubscriptionStatus() {
        viewModelScope.launch {
            // Simulate loading subscription status
            val isPremium = preferencesManager.isPremiumUser()
            
            if (isPremium) {
                _uiState.value = SubscriptionUiState(
                    planName = "Premium",
                    isPremium = true,
                    scansRemaining = 999,
                    monthlyScansLimit = 999,
                    consultationsRemaining = 999,
                    monthlyConsultationsLimit = 999,
                    chatUnlimited = true,
                    videoCallSupport = true,
                    exportReports = true,
                    subscriptionEndDate = "Dec 31, 2024"
                )
            } else {
                _uiState.value = SubscriptionUiState(
                    planName = "Free",
                    isPremium = false,
                    scansRemaining = 5,
                    monthlyScansLimit = 5,
                    consultationsRemaining = 2,
                    monthlyConsultationsLimit = 2,
                    chatUnlimited = false,
                    videoCallSupport = false,
                    exportReports = false
                )
            }
        }
    }

    /**
     * Check if user can perform a scan
     */
    fun canPerformScan(): Boolean {
        return _uiState.value.scansRemaining > 0
    }

    /**
     * Use one scan and decrease the limit
     */
    fun useScan() {
        if (canPerformScan()) {
            val scansRemaining = _uiState.value.scansRemaining - 1
            _uiState.value = _uiState.value.copy(scansRemaining = scansRemaining)
        }
    }

    /**
     * Check if user can request consultation
     */
    fun canRequestConsultation(): Boolean {
        return _uiState.value.consultationsRemaining > 0
    }

    /**
     * Use one consultation and decrease the limit
     */
    fun useConsultation() {
        if (canRequestConsultation()) {
            val consultationsRemaining = _uiState.value.consultationsRemaining - 1
            _uiState.value = _uiState.value.copy(consultationsRemaining = consultationsRemaining)
        }
    }

    /**
     * Upgrade to premium plan
     */
    fun upgradeToPremium() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                // Simulate payment processing
                preferencesManager.setPremiumUser(true)
                
                _uiState.value = SubscriptionUiState(
                    planName = "Premium",
                    isPremium = true,
                    scansRemaining = 999,
                    monthlyScansLimit = 999,
                    consultationsRemaining = 999,
                    monthlyConsultationsLimit = 999,
                    chatUnlimited = true,
                    videoCallSupport = true,
                    exportReports = true,
                    subscriptionEndDate = "Dec 31, 2025",
                    isLoading = false
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Upgrade failed"
                )
            }
        }
    }

    /**
     * Cancel premium subscription
     */
    fun cancelPremium() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            try {
                preferencesManager.setPremiumUser(false)
                loadSubscriptionStatus()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Cancellation failed"
                )
            }
        }
    }

    /**
     * Get subscription benefits description
     */
    fun getSubscriptionBenefits(): List<String> {
        return if (_uiState.value.isPremium) {
            listOf(
                "✓ Unlimited AI scans",
                "✓ Unlimited consultations",
                "✓ Video call support",
                "✓ Unlimited chat messages",
                "✓ PDF report export",
                "✓ 50% discount on premium doctors",
                "✓ Priority appointment scheduling",
                "✓ Ad-free experience"
            )
        } else {
            listOf(
                "✗ 5 scans per month",
                "✗ 2 consultations per month",
                "✗ Limited chat (50 messages/month)",
                "✗ No video call support",
                "✗ No report export",
                "✗ Standard doctor availability",
                "✗ Shows ads"
            )
        }
    }

    /**
     * Get upgrade benefits (for upgrade prompts)
     */
    fun getUpgradeBenefits(): List<String> {
        return listOf(
            "Unlimited AI Scans",
            "Unlimited Consultations",
            "Video Call Support",
            "Unlimited Chat",
            "Export Reports as PDF",
            "Priority Scheduling"
        )
    }

    /**
     * Clear error message
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}

package com.pulmoscan.ui.viewmodels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pulmoscan.repositories.SubscriptionRepository
import com.pulmoscan.repositories.UserSubscription
import com.pulmoscan.services.GooglePlayPaymentService
import com.pulmoscan.services.PaymentProduct
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class PaymentUIState(
    val products: List<PaymentProduct> = emptyList(),
    val userSubscription: UserSubscription? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val purchaseInProgress: Boolean = false,
    val purchaseSuccess: Boolean = false
)

class PaymentViewModel(
    private val paymentService: GooglePlayPaymentService,
    private val subscriptionRepository: SubscriptionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PaymentUIState())
    val uiState: StateFlow<PaymentUIState> = _uiState

    init {
        viewModelScope.launch {
            initializePaymentService()
            observeSubscription()
        }
    }

    private suspend fun initializePaymentService() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        val initialized = paymentService.initializeBilling()

        if (initialized) {
            loadProducts()
        } else {
            _uiState.value = _uiState.value.copy(
                error = "Failed to initialize payment service",
                isLoading = false
            )
        }
    }

    private suspend fun loadProducts() {
        try {
            val products = paymentService.getProducts()
            _uiState.value = _uiState.value.copy(
                products = products,
                isLoading = false,
                error = null
            )
        } catch (e: Exception) {
            _uiState.value = _uiState.value.copy(
                error = e.message ?: "Failed to load products",
                isLoading = false
            )
        }
    }

    private fun observeSubscription() {
        viewModelScope.launch {
            subscriptionRepository.userSubscription.collect { subscription ->
                _uiState.value = _uiState.value.copy(userSubscription = subscription)
            }
        }
    }

    fun purchaseProduct(context: Context, productId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(purchaseInProgress = true)

            try {
                val result = paymentService.launchPurchaseFlow(context, productId)

                if (result.success) {
                    _uiState.value = _uiState.value.copy(
                        purchaseInProgress = false,
                        purchaseSuccess = true,
                        error = null
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        purchaseInProgress = false,
                        error = result.message
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    purchaseInProgress = false,
                    error = e.message ?: "Purchase failed"
                )
            }
        }
    }

    fun upgradeToPremium(subscriptionType: String) {
        viewModelScope.launch {
            try {
                subscriptionRepository.upgradeToPremium(subscriptionType, "transaction_${System.currentTimeMillis()}")
                _uiState.value = _uiState.value.copy(
                    purchaseSuccess = true,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Upgrade failed"
                )
            }
        }
    }

    fun cancelSubscription() {
        viewModelScope.launch {
            try {
                subscriptionRepository.cancelSubscription()
                _uiState.value = _uiState.value.copy(error = null)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Cancellation failed"
                )
            }
        }
    }

    fun loadUserSubscription() {
        viewModelScope.launch {
            try {
                subscriptionRepository.getUserSubscription()
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = e.message ?: "Failed to load subscription"
                )
            }
        }
    }

    fun resetPurchaseState() {
        _uiState.value = _uiState.value.copy(
            purchaseSuccess = false,
            error = null
        )
    }
}

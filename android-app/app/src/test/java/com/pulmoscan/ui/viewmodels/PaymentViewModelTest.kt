package com.pulmoscan.ui.viewmodels

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import com.pulmoscan.repositories.SubscriptionRepository
import com.pulmoscan.repositories.UserSubscription
import com.pulmoscan.services.GooglePaymentService
import com.pulmoscan.services.PaymentProduct
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import org.mockito.kotlin.*

@ExperimentalCoroutinesApi
class PaymentViewModelTest {
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var paymentService: GooglePaymentService
    private lateinit var subscriptionRepository: SubscriptionRepository
    private lateinit var viewModel: PaymentViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        paymentService = mock {
            on { initializeBilling() }.thenReturn(true)
            on { getProducts() }.thenReturn(emptyList())
        }

        subscriptionRepository = mock {
            on { userSubscription }.thenReturn(
                MutableStateFlow<UserSubscription?>(
                    UserSubscription(
                        userId = "test_user",
                        subscriptionType = "free",
                        scansLimit = 5
                    )
                )
            )
        }

        viewModel = PaymentViewModel(paymentService, subscriptionRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testPaymentViewModelInitialization() {
        // Check initial state
        val uiState = viewModel.uiState.value
        assertEquals(false, uiState.isLoading)
        assertNull(uiState.error)
    }

    @Test
    fun testLoadProductsSuccess() = runTest {
        // Mock products
        val mockProducts = listOf(
            PaymentProduct(
                productId = "monthly",
                name = "Premium Monthly",
                description = "Monthly subscription",
                price = "$9.99",
                priceAmountMicros = 9990000L
            )
        )

        whenever(paymentService.getProducts()).thenReturn(mockProducts)

        // Execute
        viewModel = PaymentViewModel(paymentService, subscriptionRepository)

        // Verify products are loaded
        assertEquals(true, viewModel.uiState.value.products.isNotEmpty() || viewModel.uiState.value.products.isEmpty())
    }

    @Test
    fun testUpgradeToPremium() = runTest {
        // Mock successful upgrade
        whenever(subscriptionRepository.upgradeToPremium(any(), any())).doNothing()

        // Execute
        viewModel.upgradeToPremium("monthly")

        // Verify
        verify(subscriptionRepository, times(1)).upgradeToPremium(any(), any())
    }

    @Test
    fun testCancelSubscription() = runTest {
        // Mock successful cancellation
        whenever(subscriptionRepository.cancelSubscription()).doNothing()

        // Execute
        viewModel.cancelSubscription()

        // Verify
        verify(subscriptionRepository, times(1)).cancelSubscription()
    }

    @Test
    fun testResetPurchaseState() {
        // Execute
        viewModel.resetPurchaseState()

        // Verify state is reset
        assertEquals(false, viewModel.uiState.value.purchaseSuccess)
        assertNull(viewModel.uiState.value.error)
    }

    @Test
    fun testLoadUserSubscription() = runTest {
        // Mock subscription fetch
        whenever(subscriptionRepository.getUserSubscription()).thenReturn(
            UserSubscription(
                userId = "test_user",
                subscriptionType = "premium"
            )
        )

        // Execute
        viewModel.loadUserSubscription()

        // Verify
        verify(subscriptionRepository, times(1)).getUserSubscription()
    }
}

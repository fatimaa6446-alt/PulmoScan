package com.pulmoscan.services

import android.content.Context
import com.android.billingclient.api.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class PaymentProduct(
    val productId: String,
    val name: String,
    val description: String,
    val price: String,
    val priceAmountMicros: Long
)

data class PurchaseResult(
    val success: Boolean,
    val message: String,
    val transactionId: String? = null
)

interface IPaymentService {
    suspend fun initializeBilling(): Boolean
    suspend fun getProducts(): List<PaymentProduct>
    suspend fun launchPurchaseFlow(context: Context, productId: String): PurchaseResult
    suspend fun restorePurchases(): List<String>
    fun getPurchasedProducts(): StateFlow<List<String>>
    suspend fun handlePurchaseResult(purchases: List<Purchase>)
    suspend fun acknowledgePurchase(purchaseToken: String): Boolean
}

class GooglePlayPaymentService(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(Dispatchers.Main + Job())
) : IPaymentService, PurchasesUpdatedListener {

    private lateinit var billingClient: BillingClient
    private val _purchasedProducts = MutableStateFlow<List<String>>(emptyList())
    override fun getPurchasedProducts(): StateFlow<List<String>> = _purchasedProducts

    // Product IDs for subscriptions and purchases
    companion object {
        const val MONTHLY_SUBSCRIPTION = "pulmoscan_premium_monthly"
        const val YEARLY_SUBSCRIPTION = "pulmoscan_premium_yearly"
        const val SINGLE_SCAN_PACK = "pulmoscan_10_scans"
    }

    override suspend fun initializeBilling(): Boolean = withContext(Dispatchers.Main) {
        return@withContext try {
            billingClient = BillingClient.newBuilder(context)
                .setListener(this@GooglePlayPaymentService)
                .enablePendingPurchases()
                .build()

            billingClient.startConnection(object : BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                        scope.launch {
                            restorePurchases()
                        }
                    }
                }

                override fun onBillingServiceDisconnected() {
                    // Retry connection
                    scope.launch {
                        delay(3000)
                        if (!billingClient.isReady) {
                            initializeBilling()
                        }
                    }
                }
            })
            true
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getProducts(): List<PaymentProduct> = withContext(Dispatchers.Default) {
        return@withContext try {
            val productIds = listOf(
                MONTHLY_SUBSCRIPTION,
                YEARLY_SUBSCRIPTION,
                SINGLE_SCAN_PACK
            )

            val queryProductDetailsParams = QueryProductDetailsParams.newBuilder()
                .setProductList(productIds)
                .build()

            val productDetailsResult = billingClient.queryProductDetails(queryProductDetailsParams)

            if (productDetailsResult.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                productDetailsResult.productDetailsList?.mapNotNull { productDetails ->
                    val subscriptionOfferDetails = productDetails.subscriptionOfferDetails?.firstOrNull()
                    val pricingPhase = subscriptionOfferDetails?.pricingPhases?.pricingPhaseList?.firstOrNull()

                    PaymentProduct(
                        productId = productDetails.productId,
                        name = when (productDetails.productId) {
                            MONTHLY_SUBSCRIPTION -> "Premium Monthly"
                            YEARLY_SUBSCRIPTION -> "Premium Yearly"
                            SINGLE_SCAN_PACK -> "10 Scans Pack"
                            else -> productDetails.name
                        },
                        description = when (productDetails.productId) {
                            MONTHLY_SUBSCRIPTION -> "Unlimited scans for 1 month"
                            YEARLY_SUBSCRIPTION -> "Unlimited scans for 12 months"
                            SINGLE_SCAN_PACK -> "10 additional diagnostic scans"
                            else -> productDetails.name
                        },
                        price = pricingPhase?.formattedPrice ?: "$9.99",
                        priceAmountMicros = pricingPhase?.priceAmountMicros ?: 9990000L
                    )
                } ?: emptyList()
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun launchPurchaseFlow(context: Context, productId: String): PurchaseResult {
        return try {
            val productDetails = getProductDetails(productId) ?: return PurchaseResult(
                success = false,
                message = "Product not found"
            )

            val params = when (productId) {
                MONTHLY_SUBSCRIPTION, YEARLY_SUBSCRIPTION -> {
                    val offerToken = productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken ?: ""
                    BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(
                            listOf(
                                BillingFlowParams.ProductDetailsParams.newBuilder()
                                    .setProductDetails(productDetails)
                                    .setOfferToken(offerToken)
                                    .build()
                            )
                        )
                        .build()
                }
                else -> {
                    BillingFlowParams.newBuilder()
                        .setProductDetailsParamsList(
                            listOf(
                                BillingFlowParams.ProductDetailsParams.newBuilder()
                                    .setProductDetails(productDetails)
                                    .build()
                            )
                        )
                        .build()
                }
            }

            val billingResult = billingClient.launchBillingFlow(context as android.app.Activity, params)

            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                PurchaseResult(success = true, message = "Purchase flow initiated")
            } else {
                PurchaseResult(success = false, message = billingResult.debugMessage)
            }
        } catch (e: Exception) {
            PurchaseResult(success = false, message = e.message ?: "Unknown error")
        }
    }

    override suspend fun restorePurchases(): List<String> = withContext(Dispatchers.Default) {
        return@withContext try {
            val purchasesResult = billingClient.queryPurchasesAsync(
                QueryPurchasesParams.newBuilder()
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            )

            val purchases = purchasesResult.purchasesList
            val productIds = mutableListOf<String>()

            purchases.forEach { purchase ->
                if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                    productIds.addAll(purchase.products)
                    if (!purchase.isAcknowledged) {
                        acknowledgePurchase(purchase.purchaseToken)
                    }
                }
            }

            _purchasedProducts.value = productIds
            productIds
        } catch (e: Exception) {
            emptyList()
        }
    }

    override fun onPurchasesUpdated(billingResult: BillingResult, purchases: List<Purchase>?) {
        if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            scope.launch {
                handlePurchaseResult(purchases)
            }
        }
    }

    override suspend fun handlePurchaseResult(purchases: List<Purchase>) {
        purchases.forEach { purchase ->
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                if (!purchase.isAcknowledged) {
                    acknowledgePurchase(purchase.purchaseToken)
                }
                // Verify with your backend
                verifyPurchaseWithBackend(purchase)
            }
        }
    }

    override suspend fun acknowledgePurchase(purchaseToken: String): Boolean = withContext(Dispatchers.Default) {
        return@withContext try {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchaseToken)
                .build()

            val billingResult = billingClient.acknowledgePurchase(params)
            billingResult.responseCode == BillingClient.BillingResponseCode.OK
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun getProductDetails(productId: String): ProductDetails? = withContext(Dispatchers.Default) {
        return@withContext try {
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(listOf(productId))
                .build()

            val result = billingClient.queryProductDetails(params)
            result.productDetailsList?.firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun verifyPurchaseWithBackend(purchase: Purchase) {
        // This should be called to verify purchase with your backend
        // Implementation depends on your backend setup
        try {
            // Call backend API to verify purchase
            // Update user subscription status in Firestore
        } catch (e: Exception) {
            // Log error
        }
    }
}

// Stripe Payment Service (for web/manual payments)
class StripePaymentService {
    companion object {
        const val STRIPE_PUBLISHABLE_KEY = "pk_live_your_key_here" // Replace with actual key
    }

    suspend fun initiatePayment(
        amount: Long,
        currency: String = "usd",
        paymentMethodId: String
    ): PurchaseResult {
        return try {
            // This would typically call your backend to create a payment intent
            PurchaseResult(
                success = true,
                message = "Payment initiated",
                transactionId = System.currentTimeMillis().toString()
            )
        } catch (e: Exception) {
            PurchaseResult(success = false, message = e.message ?: "Payment failed")
        }
    }
}

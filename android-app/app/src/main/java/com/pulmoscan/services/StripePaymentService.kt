package com.pulmoscan.services

import android.content.Context
import android.util.Log
import com.pulmoscan.data.models.CardDetails
import com.pulmoscan.data.models.PaymentResult
import com.pulmoscan.data.models.SavedCard
import com.stripe.android.PaymentConfiguration
import com.stripe.android.Stripe
import com.stripe.android.model.Card
import com.stripe.android.model.CardBrand
import com.stripe.android.model.ConfirmPaymentIntentParams
import com.stripe.android.model.PaymentIntent
import com.stripe.android.model.PaymentMethodCreateParams
import com.stripe.android.view.CardInputWidget
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class StripePaymentService(private val context: Context) {
    companion object {
        private const val TAG = "StripePaymentService"
    }

    private var stripe: Stripe? = null
    private var publishableKey = ""

    /**
     * Initializes the Stripe SDK
     */
    suspend fun initialize(context: Context, publishableKey: String): Result<Unit> = try {
        if (publishableKey.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid publishable key"))
        }

        this.publishableKey = publishableKey
        PaymentConfiguration.init(context, publishableKey)
        this.stripe = Stripe(context, publishableKey)

        Log.d(TAG, "Stripe SDK initialized")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "Error initializing Stripe SDK", e)
        Result.failure(e)
    }

    /**
     * Creates a payment intent on the backend
     */
    suspend fun createPaymentIntent(
        amount: Long,
        currency: String
    ): Result<String> = try {
        if (amount <= 0) {
            return Result.failure(IllegalArgumentException("Invalid amount"))
        }

        // In a real app, this would call your backend API
        // The backend would create a PaymentIntent with Stripe
        // and return the clientSecret
        val clientSecret = generateClientSecret(amount, currency)

        Log.d(TAG, "Payment intent created")
        Result.success(clientSecret)
    } catch (e: Exception) {
        Log.e(TAG, "Error creating payment intent", e)
        Result.failure(e)
    }

    /**
     * Processes a payment with card details
     */
    suspend fun processPayment(
        clientSecret: String,
        cardDetails: CardDetails
    ): Result<String> = try {
        if (clientSecret.isBlank() || !cardDetails.isValid()) {
            return Result.failure(IllegalArgumentException("Invalid parameters"))
        }

        val stripe = this.stripe ?: return Result.failure(Exception("Stripe not initialized"))

        // Create payment method from card details
        val cardParams = PaymentMethodCreateParams.Card(
            number = cardDetails.cardNumber,
            expirationMonth = cardDetails.expiryMonth,
            expirationYear = cardDetails.expiryYear,
            cvc = cardDetails.cvc
        )

        val paymentMethodParams = PaymentMethodCreateParams.createCard(cardParams)

        val paymentMethodResult = suspendCancellableCoroutine { continuation ->
            stripe.createPaymentMethod(paymentMethodParams) { paymentMethod, error ->
                if (error != null) {
                    continuation.resume(Result.failure(error))
                } else if (paymentMethod != null) {
                    continuation.resume(Result.success(paymentMethod.id!!))
                } else {
                    continuation.resume(Result.failure(Exception("Unknown error")))
                }
            }
        }

        val paymentMethodId = paymentMethodResult.getOrNull()
            ?: return paymentMethodResult as Result<String>

        // Confirm the payment intent
        val confirmParams = ConfirmPaymentIntentParams.createWithPaymentMethodId(
            paymentMethodId,
            clientSecret
        )

        val paymentIntentResult = suspendCancellableCoroutine { continuation ->
            stripe.confirmPaymentIntent(confirmParams) { paymentIntent, error ->
                if (error != null) {
                    continuation.resume(Result.failure(error))
                } else if (paymentIntent != null) {
                    continuation.resume(Result.success(paymentIntent.id!!))
                } else {
                    continuation.resume(Result.failure(Exception("Unknown error")))
                }
            }
        }

        Log.d(TAG, "Payment processed successfully")
        paymentIntentResult
    } catch (e: Exception) {
        Log.e(TAG, "Error processing payment", e)
        Result.failure(e)
    }

    /**
     * Confirms a payment intent status
     */
    suspend fun confirmPayment(paymentIntentId: String): Result<PaymentResult> = try {
        if (paymentIntentId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid payment intent ID"))
        }

        // In a real app, this would query your backend for the payment status
        val result = PaymentResult(
            success = true,
            paymentId = paymentIntentId,
            message = "Payment successful",
            transactionId = paymentIntentId,
            status = "succeeded"
        )

        Log.d(TAG, "Payment confirmed: $paymentIntentId")
        Result.success(result)
    } catch (e: Exception) {
        Log.e(TAG, "Error confirming payment", e)
        Result.failure(e)
    }

    /**
     * Gets saved cards for a customer
     */
    suspend fun getSavedCards(customerId: String): Result<List<SavedCard>> = try {
        if (customerId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid customer ID"))
        }

        // In a real app, this would call your backend API
        // The backend would query Stripe for the customer's payment methods
        val savedCards = listOf<SavedCard>()

        Log.d(TAG, "Retrieved saved cards for customer: $customerId")
        Result.success(savedCards)
    } catch (e: Exception) {
        Log.e(TAG, "Error getting saved cards", e)
        Result.failure(e)
    }

    /**
     * Deletes a saved card
     */
    suspend fun deleteSavedCard(cardId: String): Result<Unit> = try {
        if (cardId.isBlank()) {
            return Result.failure(IllegalArgumentException("Invalid card ID"))
        }

        // In a real app, this would call your backend API
        // The backend would delete the payment method from Stripe

        Log.d(TAG, "Card deleted: $cardId")
        Result.success(Unit)
    } catch (e: Exception) {
        Log.e(TAG, "Error deleting card", e)
        Result.failure(e)
    }

    /**
     * Handles PaymentSheet result
     */
    suspend fun handlePaymentSheetResult(
        paymentIntentId: String,
        status: String
    ): Result<PaymentResult> = try {
        val paymentResult = when (status) {
            "Completed" -> PaymentResult(
                success = true,
                paymentId = paymentIntentId,
                message = "Payment completed successfully",
                transactionId = paymentIntentId,
                status = "succeeded"
            )

            "Cancelled" -> PaymentResult(
                success = false,
                message = "Payment was cancelled",
                status = "cancelled"
            )

            "Failed" -> PaymentResult(
                success = false,
                message = "Payment failed",
                status = "failed"
            )

            else -> PaymentResult(
                success = false,
                message = "Unknown payment status",
                status = status
            )
        }

        Log.d(TAG, "Payment sheet result handled: ${paymentResult.status}")
        Result.success(paymentResult)
    } catch (e: Exception) {
        Log.e(TAG, "Error handling payment sheet result", e)
        Result.failure(e)
    }

    /**
     * Validates card details
     */
    fun validateCard(cardDetails: CardDetails): Result<Unit> {
        return if (cardDetails.isValid()) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Invalid card details"))
        }
    }

    /**
     * Generates a client secret (placeholder for backend call)
     */
    private fun generateClientSecret(amount: Long, currency: String): String {
        // In production, this should call your backend API to create a PaymentIntent
        return "pi_${System.currentTimeMillis()}_${(0..100).random()}_secret_${System.nanoTime()}"
    }
}

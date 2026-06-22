package com.pulmoscan.repositories

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.*

data class UserSubscription(
    val userId: String = "",
    val subscriptionType: String = "free", // free, monthly, yearly
    val startDate: Long = 0,
    val endDate: Long = 0,
    val scansUsed: Int = 0,
    val scansLimit: Int = 5, // 5 for free, unlimited for paid
    val consultationsUsed: Int = 0,
    val consultationsLimit: Int = 0, // 0 for free, varies for paid
    val isActive: Boolean = false,
    val paymentMethodId: String? = null,
    val lastPaymentDate: Long? = null,
    val autoRenew: Boolean = true
)

class SubscriptionRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {
    private val _userSubscription = MutableStateFlow<UserSubscription?>(null)
    val userSubscription: StateFlow<UserSubscription?> = _userSubscription

    suspend fun getUserSubscription(): UserSubscription? {
        return try {
            val userId = auth.currentUser?.uid ?: return null
            val doc = firestore.collection("subscriptions").document(userId).get().await()
            doc.toObject(UserSubscription::class.java)?.apply {
                _userSubscription.value = this
            }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun createFreeSubscription() {
        try {
            val userId = auth.currentUser?.uid ?: return
            val subscription = UserSubscription(
                userId = userId,
                subscriptionType = "free",
                startDate = System.currentTimeMillis(),
                endDate = System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000), // 30 days
                scansUsed = 0,
                scansLimit = 5,
                isActive = true
            )
            firestore.collection("subscriptions").document(userId).set(subscription).await()
            _userSubscription.value = subscription
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun upgradeToPremium(subscriptionType: String, transactionId: String) {
        try {
            val userId = auth.currentUser?.uid ?: return
            val endDate = when (subscriptionType) {
                "monthly" -> System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
                "yearly" -> System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000)
                else -> System.currentTimeMillis() + (30L * 24 * 60 * 60 * 1000)
            }

            val updates = mapOf(
                "subscriptionType" to subscriptionType,
                "startDate" to System.currentTimeMillis(),
                "endDate" to endDate,
                "scansUsed" to 0,
                "scansLimit" to Int.MAX_VALUE,
                "consultationsLimit" to if (subscriptionType == "yearly") 12 else 4,
                "isActive" to true,
                "lastPaymentDate" to System.currentTimeMillis(),
                "autoRenew" to true
            )

            firestore.collection("subscriptions").document(userId).update(updates).await()

            // Update user subscription in memory
            val currentSub = _userSubscription.value ?: UserSubscription(userId = userId)
            _userSubscription.value = currentSub.copy(
                subscriptionType = subscriptionType,
                endDate = endDate,
                scansLimit = Int.MAX_VALUE,
                isActive = true
            )

            // Record transaction
            recordTransaction(userId, subscriptionType, transactionId)
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun incrementScanUsage(): Boolean {
        return try {
            val userId = auth.currentUser?.uid ?: return false
            val currentSub = _userSubscription.value ?: return false

            if (currentSub.scansUsed >= currentSub.scansLimit && currentSub.scansLimit != Int.MAX_VALUE) {
                return false // Limit reached
            }

            firestore.collection("subscriptions").document(userId).update(
                "scansUsed" to (currentSub.scansUsed + 1)
            ).await()

            _userSubscription.value = currentSub.copy(scansUsed = currentSub.scansUsed + 1)
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun checkSubscriptionExpiry() {
        try {
            val subscription = _userSubscription.value ?: return
            val currentTime = System.currentTimeMillis()

            if (subscription.endDate < currentTime && subscription.isActive) {
                // Subscription expired
                downgradeToFree()
            }
        } catch (e: Exception) {
            // Log error
        }
    }

    suspend fun downgradeToFree() {
        try {
            val userId = auth.currentUser?.uid ?: return
            val updates = mapOf(
                "subscriptionType" to "free",
                "scansUsed" to 0,
                "scansLimit" to 5,
                "consultationsLimit" to 0,
                "isActive" to false,
                "autoRenew" to false
            )

            firestore.collection("subscriptions").document(userId).update(updates).await()

            val currentSub = _userSubscription.value ?: UserSubscription(userId = userId)
            _userSubscription.value = currentSub.copy(
                subscriptionType = "free",
                scansLimit = 5,
                isActive = false
            )
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun cancelSubscription() {
        try {
            val userId = auth.currentUser?.uid ?: return
            val updates = mapOf(
                "autoRenew" to false,
                "isActive" to false
            )

            firestore.collection("subscriptions").document(userId).update(updates).await()

            val currentSub = _userSubscription.value ?: UserSubscription(userId = userId)
            _userSubscription.value = currentSub.copy(autoRenew = false, isActive = false)
        } catch (e: Exception) {
            throw e
        }
    }

    suspend fun canPerformAction(actionType: String): Boolean {
        return try {
            val subscription = _userSubscription.value ?: return false

            when (actionType) {
                "scan" -> subscription.scansUsed < subscription.scansLimit
                "consultation" -> subscription.consultationsUsed < subscription.consultationsLimit
                else -> true
            }
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun recordTransaction(userId: String, type: String, transactionId: String) {
        try {
            val transaction = mapOf(
                "userId" to userId,
                "type" to type,
                "transactionId" to transactionId,
                "timestamp" to System.currentTimeMillis(),
                "amount" to when (type) {
                    "monthly" -> 9.99
                    "yearly" -> 99.99
                    else -> 0.0
                },
                "currency" to "USD",
                "status" to "completed"
            )

            firestore.collection("transactions").add(transaction).await()
        } catch (e: Exception) {
            // Log error
        }
    }
}

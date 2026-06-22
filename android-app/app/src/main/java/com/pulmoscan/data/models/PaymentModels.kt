package com.pulmoscan.data.models

/**
 * Represents credit card details for payment
 */
data class CardDetails(
    val cardNumber: String = "",
    val expiryMonth: Int = 0,
    val expiryYear: Int = 0,
    val cvc: String = "",
    val cardholderName: String = ""
) {
    /**
     * Validates card details
     */
    fun isValid(): Boolean {
        return cardNumber.isNotEmpty() &&
                cardNumber.length >= 13 &&
                cardNumber.length <= 19 &&
                expiryMonth in 1..12 &&
                expiryYear >= 2024 &&
                cvc.length in 3..4 &&
                cardholderName.isNotEmpty()
    }

    /**
     * Gets masked card number (shows last 4 digits only)
     */
    fun getMaskedNumber(): String {
        return if (cardNumber.length >= 4) {
            "**** **** **** ${cardNumber.takeLast(4)}"
        } else {
            cardNumber
        }
    }
}

/**
 * Represents a subscription plan
 */
data class Subscription(
    val id: String = "",
    val userId: String = "",
    val planId: String = "",
    val status: String = "active", // active, cancelled, expired, failed
    val startDate: Long = 0L,
    val endDate: Long? = null,
    val renewalDate: Long? = null,
    val price: Double = 0.0,
    val currency: String = "USD",
    val autoRenew: Boolean = true,
    val stripeSubscriptionId: String? = null
) {
    /**
     * Checks if subscription is active
     */
    fun isActive(): Boolean {
        return status == "active" && (endDate == null || endDate > System.currentTimeMillis())
    }

    /**
     * Checks if subscription is expiring soon (within 7 days)
     */
    fun isExpiringsoon(): Boolean {
        return renewalDate?.let {
            (it - System.currentTimeMillis()) < 7 * 24 * 60 * 60 * 1000
        } ?: false
    }

    /**
     * Checks if subscription auto-renews
     */
    fun willAutoRenew(): Boolean {
        return autoRenew && status == "active"
    }
}

/**
 * Represents a payment record
 */
data class PaymentRecord(
    val id: String = "",
    val userId: String = "",
    val amount: Double = 0.0,
    val currency: String = "USD",
    val status: String = "completed", // pending, completed, failed, refunded
    val date: Long = 0L,
    val description: String = "",
    val paymentMethodId: String = "",
    val stripePaymentIntentId: String? = null,
    val invoiceUrl: String? = null,
    val receiptUrl: String? = null
) {
    /**
     * Checks if payment was successful
     */
    fun isSuccessful(): Boolean {
        return status == "completed"
    }

    /**
     * Checks if payment can be refunded
     */
    fun canBeRefunded(): Boolean {
        return status == "completed"
    }

    /**
     * Gets formatted amount with currency
     */
    fun getFormattedAmount(): String {
        return when (currency) {
            "USD" -> "$${String.format("%.2f", amount)}"
            "EUR" -> "€${String.format("%.2f", amount)}"
            "GBP" -> "£${String.format("%.2f", amount)}"
            else -> "${String.format("%.2f", amount)} $currency"
        }
    }
}

/**
 * Represents payment data for processing
 */
data class PaymentData(
    val amount: Long = 0L, // in cents/smallest currency unit
    val currency: String = "usd",
    val customerId: String = "",
    val paymentMethodId: String = "",
    val description: String = "",
    val metadata: Map<String, String> = emptyMap()
) {
    /**
     * Validates payment data
     */
    fun isValid(): Boolean {
        return amount > 0 &&
                currency.isNotEmpty() &&
                customerId.isNotEmpty() &&
                paymentMethodId.isNotEmpty()
    }
}

/**
 * Represents the result of a payment
 */
data class PaymentResult(
    val success: Boolean = false,
    val paymentId: String = "",
    val message: String = "",
    val transactionId: String = "",
    val status: String = "", // succeeded, processing, requires_action
    val requiresAction: Boolean = false,
    val clientSecret: String? = null
) {
    /**
     * Checks if payment requires 3D Secure authentication
     */
    fun requires3DSecure(): Boolean {
        return requiresAction && clientSecret != null
    }
}

/**
 * Represents a saved payment method card
 */
data class SavedCard(
    val id: String = "",
    val lastFourDigits: String = "",
    val brand: String = "", // visa, mastercard, amex
    val expiryMonth: Int = 0,
    val expiryYear: Int = 0,
    val isDefault: Boolean = false
) {
    /**
     * Checks if card is expired
     */
    fun isExpired(): Boolean {
        val now = java.util.Calendar.getInstance()
        val currentYear = now.get(java.util.Calendar.YEAR)
        val currentMonth = now.get(java.util.Calendar.MONTH) + 1

        return if (expiryYear < currentYear) {
            true
        } else if (expiryYear == currentYear) {
            expiryMonth < currentMonth
        } else {
            false
        }
    }

    /**
     * Gets display text for the card
     */
    fun getDisplayText(): String {
        return "$brand •••• $lastFourDigits (${String.format("%02d/%02d", expiryMonth, expiryYear % 100)})"
    }
}

/**
 * Represents a payment plan
 */
data class PaymentPlan(
    val id: String = "",
    val name: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val currency: String = "USD",
    val features: List<String> = emptyList(),
    val duration: String = "month", // month, year
    val stripePriceId: String = "",
    val isPopular: Boolean = false,
    val trialDays: Int = 0
) {
    /**
     * Gets formatted price
     */
    fun getFormattedPrice(): String {
        return when (currency) {
            "USD" -> "$${String.format("%.2f", price)}"
            "EUR" -> "€${String.format("%.2f", price)}"
            "GBP" -> "£${String.format("%.2f", price)}"
            else -> "${String.format("%.2f", price)} $currency"
        }
    }

    /**
     * Gets the price period text
     */
    fun getPricePeriod(): String {
        return "/$duration"
    }

    /**
     * Checks if plan has free trial
     */
    fun hasTrial(): Boolean {
        return trialDays > 0
    }
}

package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_account")
data class UserAccountEntity(
    @PrimaryKey
    val id: Int = 1,
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val password: String = "",
    val firstLoginTimestamp: Long = System.currentTimeMillis(),
    val trialDurationDays: Int = 40,
    val trialEndTimestamp: Long = System.currentTimeMillis() + (40L * 24L * 60L * 60L * 1000L),
    val isSubscriptionActive: Boolean = false,
    val subscriptionPlanName: String = "Aylık Tekstil Atölye & Fabrika Lisansı",
    val subscriptionPrice: Double = 2000.0,
    val subscriptionCurrency: String = "TL",
    val subscriptionStartTimestamp: Long? = null,
    val subscriptionEndTimestamp: Long? = null,
    val companyName: String? = null,
    val taxOffice: String? = null,
    val taxNumber: String? = null,
    val billingAddress: String? = null,
    val lastPaymentMethod: String? = null,
    val lastPaymentTransactionId: String? = null,
    val lastPaymentTimestamp: Long? = null
) {
    fun isTrialActive(now: Long = System.currentTimeMillis()): Boolean {
        return now <= trialEndTimestamp
    }

    fun getRemainingTrialDays(now: Long = System.currentTimeMillis()): Int {
        if (now > trialEndTimestamp) return 0
        val diffMs = trialEndTimestamp - now
        return ((diffMs / (1000L * 60L * 60L * 24L)) + 1).toInt()
    }

    fun getRemainingTrialHours(now: Long = System.currentTimeMillis()): Long {
        if (now > trialEndTimestamp) return 0L
        val diffMs = trialEndTimestamp - now
        return diffMs / (1000L * 60L * 60L)
    }

    fun isSubscriptionValid(now: Long = System.currentTimeMillis()): Boolean {
        return isSubscriptionActive && (subscriptionEndTimestamp == null || now <= (subscriptionEndTimestamp ?: 0L))
    }

    fun getRemainingSubscriptionDays(now: Long = System.currentTimeMillis()): Int {
        if (!isSubscriptionActive || subscriptionEndTimestamp == null || now > subscriptionEndTimestamp) return 0
        val diffMs = subscriptionEndTimestamp - now
        return ((diffMs / (1000L * 60L * 60L * 24L)) + 1).toInt()
    }

    fun hasFullAccess(now: Long = System.currentTimeMillis()): Boolean {
        return isSubscriptionValid(now) || isTrialActive(now)
    }
}

enum class PaymentMethodType {
    CREDIT_CARD,
    BANK_TRANSFER
}

@Entity(tableName = "payment_transactions")
data class PaymentTransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val transactionId: String,
    val invoiceNumber: String,
    val timestamp: Long = System.currentTimeMillis(),
    val formattedDate: String,
    val amount: Double,
    val months: Int,
    val planName: String,
    val paymentMethod: String,
    val status: String = "Başarılı / Onaylandı",
    val companyName: String,
    val taxOffice: String,
    val taxNumber: String,
    val subtotal: Double,
    val kdvAmount: Double
)

data class SubscriptionPlan(
    val id: String,
    val name: String,
    val description: String = "",
    val durationMonths: Int,
    val totalPrice: Double,
    val monthlyEquivalent: Double,
    val discountPercent: Int = 0,
    val badgeLabel: String? = null,
    val isPopular: Boolean = false,
    val features: List<String> = emptyList()
)

data class PendingGoogleUser(
    val email: String,
    val displayName: String,
    val photoUrl: String? = null,
    val uid: String? = null
)


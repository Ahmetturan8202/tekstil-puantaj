package com.example.util

import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.SubscriptionPlan
import com.example.data.model.UserAccountEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * TrialManager
 *
 * Handles 40-day trial period calculation and lifecycle tracking following
 * initial Google Sign-In, and provides comprehensive business logic for
 * monthly and annual billing integration (2.000 TL / month subscription model).
 */
class TrialManager {

    companion object {
        const val DEFAULT_TRIAL_DAYS = 40
        const val DEFAULT_SUBSCRIPTION_MONTH_DAYS = 30
        const val MONTHLY_PRICE_TL = 2000.0
        const val CURRENCY = "TL"
        const val PLAN_NAME = "Aylık Tekstil Atölye & Fabrika Lisansı"
        const val EXPIRING_SOON_THRESHOLD_DAYS = 5

        const val PAYMENT_GATEWAY = "256-Bit SSL 3D Secure Sanal POS"
        const val PAYMENT_PROVIDER = "Kurumsal Ödeme Altyapısı"

        const val ONE_HOUR_MS = 60L * 60L * 1000L
        const val ONE_DAY_MS = 24L * ONE_HOUR_MS

        private val dateFormatter = SimpleDateFormat("dd.MM.yyyy", Locale("tr", "TR"))
        private val dateTimeFormatter = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR"))

        fun formatDate(timestamp: Long): String = dateFormatter.format(Date(timestamp))
        fun formatDateTime(timestamp: Long): String = dateTimeFormatter.format(Date(timestamp))

        /**
         * Pre-configured subscription plan packages with promotional tiering.
         */
        val AVAILABLE_PLANS = listOf(
            SubscriptionPlan(
                id = "plan_1_month",
                name = "1 Aylık Standart Plan",
                description = "Küçük ve orta ölçekli atölyeler için aylık tam erişim lisansı",
                durationMonths = 1,
                totalPrice = 2000.0,
                monthlyEquivalent = 2000.0,
                discountPercent = 0,
                badgeLabel = null,
                isPopular = false,
                features = listOf(
                    "30 Günlük Tam Atölye Erişimi",
                    "Sınırsız Personel & Vardiya Takibi",
                    "Aylık Puantaj & Bordro Hesaplama",
                    "E-Arşiv Fatura & Vergi Dökümü"
                )
            ),
            SubscriptionPlan(
                id = "plan_3_months",
                name = "3 Aylık Avantaj Paketi",
                description = "90 günlük kesintisiz çalışma ve %10 indirimli avantaj paketi",
                durationMonths = 3,
                totalPrice = 5400.0,
                monthlyEquivalent = 1800.0,
                discountPercent = 10,
                badgeLabel = "%10 İNDİRİM • EN ÇOK TERCİH EDİLEN",
                isPopular = true,
                features = listOf(
                    "90 Günlük Kesintisiz Lisans",
                    "Ayda Sadece 1.800 TL (600 TL Tasarruf)",
                    "Öncelikli Müşteri Desteği",
                    "Excel / CSV Toplu Dışa Aktarma",
                    "Tüm Yeni Özellik Güncellemeleri"
                )
            ),
            SubscriptionPlan(
                id = "plan_12_months",
                name = "12 Aylık Yıllık Kurumsal",
                description = "Fabrikalar ve kurumsal tekstil işletmeleri için yıllık en avantajlı paket",
                durationMonths = 12,
                totalPrice = 18000.0,
                monthlyEquivalent = 1500.0,
                discountPercent = 25,
                badgeLabel = "%25 İNDİRİM • EN AVANTAJLI",
                isPopular = false,
                features = listOf(
                    "365 Günlük Kesintisiz Lisans",
                    "Ayda Sadece 1.500 TL (6.000 TL Tasarruf)",
                    "Kurumsal E-Fatura & Mali Mühür Onayı",
                    "Sınırsız Şube & Çoklu Cihaz Desteği",
                    "Birebir Teknik Danışmanlık"
                )
            )
        )

        /**
         * Calculates trial end timestamp for a new user given start timestamp and trial duration in days.
         */
        fun calculateTrialEndTimestamp(
            startTimestamp: Long = System.currentTimeMillis(),
            trialDays: Int = DEFAULT_TRIAL_DAYS
        ): Long {
            return startTimestamp + (trialDays.toLong() * ONE_DAY_MS)
        }

        /**
         * Formats a unix epoch timestamp to readable Turkish date string.
         */
        fun formatDate(timestamp: Long?): String {
            if (timestamp == null || timestamp <= 0) return "-"
            return dateFormatter.format(Date(timestamp))
        }

        /**
         * Formats a unix epoch timestamp with time to readable Turkish datetime string.
         */
        fun formatDateTime(timestamp: Long?): String {
            if (timestamp == null || timestamp <= 0) return "-"
            return dateTimeFormatter.format(Date(timestamp))
        }

        /**
         * Formats currency amounts with Turkish Lira symbol.
         */
        fun formatPrice(amount: Double = MONTHLY_PRICE_TL): String {
            return "%,.0f TL".format(Locale("tr", "TR"), amount)
        }

        /**
         * Detects card provider brand from card number prefix.
         */
        fun getCardBrand(cardNumber: String): CardBrand {
            val cleaned = cardNumber.replace("\\s".toRegex(), "")
            return when {
                cleaned.startsWith("4") -> CardBrand.VISA
                cleaned.startsWith("51") || cleaned.startsWith("52") || cleaned.startsWith("53") ||
                cleaned.startsWith("54") || cleaned.startsWith("55") || cleaned.startsWith("2") -> CardBrand.MASTERCARD
                cleaned.startsWith("9792") || cleaned.startsWith("65") || cleaned.startsWith("36") -> CardBrand.TROY
                else -> CardBrand.UNKNOWN
            }
        }

        fun detectCardBrand(cardNumber: String): CardBrand = getCardBrand(cardNumber)
    }

    /**
     * Creates a new [UserAccountEntity] with an initialized 40-day free trial on first Google login.
     */
    fun createInitialUserTrial(
        email: String,
        displayName: String,
        photoUrl: String? = null,
        trialDays: Int = DEFAULT_TRIAL_DAYS,
        now: Long = System.currentTimeMillis()
    ): UserAccountEntity {
        val trialEnd = calculateTrialEndTimestamp(startTimestamp = now, trialDays = trialDays)
        return UserAccountEntity(
            id = 1,
            email = email,
            displayName = displayName,
            photoUrl = photoUrl,
            firstLoginTimestamp = now,
            trialDurationDays = trialDays,
            trialEndTimestamp = trialEnd,
            isSubscriptionActive = false,
            subscriptionPlanName = PLAN_NAME,
            subscriptionPrice = MONTHLY_PRICE_TL,
            subscriptionCurrency = CURRENCY
        )
    }

    /**
     * Evaluates current user account state to determine app accessibility and billing requirements.
     */
    fun evaluateAccess(
        userAccount: UserAccountEntity?,
        now: Long = System.currentTimeMillis()
    ): AccessEvaluation {
        if (userAccount == null) {
            return AccessEvaluation(
                canAccessApp = false,
                requiresLogin = true,
                isTrialActive = false,
                isSubscriptionActive = false,
                requiresPayment = false,
                badgeTitle = "Giriş Yapılmadı",
                statusDescription = "Uygulamayı kullanmak için lütfen Google hesabınızla giriş yapınız.",
                daysRemaining = 0,
                progressPercentage = 0f
            )
        }

        val isSubValid = userAccount.isSubscriptionValid(now)
        val isTrialValid = userAccount.isTrialActive(now)
        val remainingTrialDays = userAccount.getRemainingTrialDays(now)
        val remainingSubDays = userAccount.getRemainingSubscriptionDays(now)

        return when {
            isSubValid -> {
                AccessEvaluation(
                    canAccessApp = true,
                    requiresLogin = false,
                    isTrialActive = false,
                    isSubscriptionActive = true,
                    requiresPayment = false,
                    badgeTitle = "Aylık Lisans Aktif (2.000 TL)",
                    statusDescription = "Lisansınız ${formatDate(userAccount.subscriptionEndTimestamp)} tarihine kadar geçerlidir. ($remainingSubDays gün kaldı)",
                    daysRemaining = remainingSubDays,
                    progressPercentage = calculateSubscriptionProgress(userAccount, now)
                )
            }
            isTrialValid -> {
                val isExpiringSoon = remainingTrialDays <= EXPIRING_SOON_THRESHOLD_DAYS
                val badge = if (isExpiringSoon) "Deneme Bitiyor ($remainingTrialDays Gün)" else "40 Gün Ücretsiz Deneme"
                val desc = if (isExpiringSoon) {
                    "Ücretsiz deneme süreniz ${formatDate(userAccount.trialEndTimestamp)} tarihinde dolacaktır. Kesintisiz kullanım için aboneliğinizi başlatabilirsiniz."
                } else {
                    "40 günlük ücretsiz deneme süreniz aktif. Bitiş Tarihi: ${formatDate(userAccount.trialEndTimestamp)} ($remainingTrialDays gün kaldı)."
                }

                AccessEvaluation(
                    canAccessApp = true,
                    requiresLogin = false,
                    isTrialActive = true,
                    isSubscriptionActive = false,
                    requiresPayment = false,
                    badgeTitle = badge,
                    statusDescription = desc,
                    daysRemaining = remainingTrialDays,
                    progressPercentage = calculateTrialProgress(userAccount, now)
                )
            }
            else -> {
                AccessEvaluation(
                    canAccessApp = false,
                    requiresLogin = false,
                    isTrialActive = false,
                    isSubscriptionActive = false,
                    requiresPayment = true,
                    badgeTitle = "Deneme Süresi Doldu",
                    statusDescription = "40 günlük ücretsiz deneme süreniz sona ermiştir. Kullanmaya devam etmek için aylık 2.000 TL abonelik başlatınız.",
                    daysRemaining = 0,
                    progressPercentage = 1f
                )
            }
        }
    }

    /**
     * Calculates the trial consumption progress between 0.0 (just started) and 1.0 (expired).
     */
    fun calculateTrialProgress(
        userAccount: UserAccountEntity,
        now: Long = System.currentTimeMillis()
    ): Float {
        val start = userAccount.firstLoginTimestamp
        val end = userAccount.trialEndTimestamp
        if (end <= start || now <= start) return 0f
        if (now >= end) return 1f
        val elapsed = (now - start).toFloat()
        val total = (end - start).toFloat()
        return (elapsed / total).coerceIn(0f, 1f)
    }

    /**
     * Calculates subscription consumption progress between 0.0 (just paid) and 1.0 (expired).
     */
    fun calculateSubscriptionProgress(
        userAccount: UserAccountEntity,
        now: Long = System.currentTimeMillis()
    ): Float {
        val start = userAccount.subscriptionStartTimestamp ?: return 0f
        val end = userAccount.subscriptionEndTimestamp ?: return 0f
        if (end <= start || now <= start) return 0f
        if (now >= end) return 1f
        val elapsed = (now - start).toFloat()
        val total = (end - start).toFloat()
        return (elapsed / total).coerceIn(0f, 1f)
    }

    /**
     * Applies a monthly subscription activation or extension to the given [UserAccountEntity].
     */
    fun applyMonthlySubscription(
        currentAccount: UserAccountEntity,
        months: Int = 1,
        amount: Double = MONTHLY_PRICE_TL,
        paymentMethod: String = "Kredi Kartı",
        companyName: String? = null,
        taxOffice: String? = null,
        taxNumber: String? = null,
        billingAddress: String? = null,
        now: Long = System.currentTimeMillis()
    ): UserAccountEntity {
        val currentSubEnd = currentAccount.subscriptionEndTimestamp
        val baseStart = if (currentAccount.isSubscriptionActive && currentSubEnd != null && currentSubEnd > now) {
            currentSubEnd
        } else {
            now
        }

        val addedDurationMs = months.toLong() * DEFAULT_SUBSCRIPTION_MONTH_DAYS.toLong() * ONE_DAY_MS
        val newSubEnd = baseStart + addedDurationMs
        val txnId = "TXN-" + UUID.randomUUID().toString().take(8).uppercase()

        val planTitle = AVAILABLE_PLANS.find { it.durationMonths == months }?.name ?: "$months Aylık Tekstil Atölye Lisansı"

        return currentAccount.copy(
            isSubscriptionActive = true,
            subscriptionPlanName = planTitle,
            subscriptionPrice = amount,
            subscriptionCurrency = CURRENCY,
            subscriptionStartTimestamp = if (currentAccount.subscriptionStartTimestamp != null && currentAccount.isSubscriptionActive) {
                currentAccount.subscriptionStartTimestamp
            } else {
                now
            },
            subscriptionEndTimestamp = newSubEnd,
            lastPaymentMethod = paymentMethod,
            lastPaymentTransactionId = txnId,
            lastPaymentTimestamp = now,
            companyName = companyName ?: currentAccount.companyName,
            taxOffice = taxOffice ?: currentAccount.taxOffice,
            taxNumber = taxNumber ?: currentAccount.taxNumber,
            billingAddress = billingAddress ?: currentAccount.billingAddress
        )
    }

    /**
     * Creates a new [PaymentTransactionEntity] for persistent transaction and invoice recording.
     */
    fun createPaymentTransactionRecord(
        userAccount: UserAccountEntity,
        months: Int,
        amount: Double,
        paymentMethod: String,
        now: Long = System.currentTimeMillis()
    ): PaymentTransactionEntity {
        val txnId = userAccount.lastPaymentTransactionId ?: ("TXN-" + UUID.randomUUID().toString().take(8).uppercase())
        val invoiceNo = "FAT-${now.toString().takeLast(8)}"
        val kdvRate = 0.20
        val subtotal = amount / (1.0 + kdvRate)
        val kdvAmount = amount - subtotal
        val planTitle = AVAILABLE_PLANS.find { it.durationMonths == months }?.name ?: "$months Aylık Tekstil Lisansı"

        return PaymentTransactionEntity(
            transactionId = txnId,
            invoiceNumber = invoiceNo,
            timestamp = now,
            formattedDate = formatDateTime(now),
            amount = amount,
            months = months,
            planName = planTitle,
            paymentMethod = paymentMethod,
            status = "Başarılı / Onaylandı",
            companyName = userAccount.companyName ?: userAccount.displayName,
            taxOffice = userAccount.taxOffice ?: "Merter Vergi Dairesi",
            taxNumber = userAccount.taxNumber ?: "4820193810",
            subtotal = subtotal,
            kdvAmount = kdvAmount
        )
    }

    /**
     * Resets trial period (e.g. for administrative testing or renewed promo campaigns).
     */
    fun resetTrial(
        currentAccount: UserAccountEntity,
        days: Int = DEFAULT_TRIAL_DAYS,
        now: Long = System.currentTimeMillis()
    ): UserAccountEntity {
        return currentAccount.copy(
            firstLoginTimestamp = now,
            trialDurationDays = days,
            trialEndTimestamp = calculateTrialEndTimestamp(now, days),
            isSubscriptionActive = false
        )
    }

    /**
     * Forces the trial period to expire immediately (for paywall testing).
     */
    fun expireTrial(
        currentAccount: UserAccountEntity,
        now: Long = System.currentTimeMillis()
    ): UserAccountEntity {
        return currentAccount.copy(
            trialEndTimestamp = now - 1000L,
            isSubscriptionActive = false
        )
    }

    /**
     * Generates a structured invoice / payment receipt summary for company accounting.
     */
    fun generateInvoiceSummary(
        userAccount: UserAccountEntity,
        amount: Double = MONTHLY_PRICE_TL,
        months: Int = 1,
        invoiceNoOverride: String? = null
    ): InvoiceSummary {
        val invoiceNo = invoiceNoOverride ?: "FAT-${System.currentTimeMillis().toString().takeLast(8)}"
        val kdvRate = 0.20 // %20 KDV
        val subtotal = amount / (1.0 + kdvRate)
        val kdvAmount = amount - subtotal
        val planTitle = AVAILABLE_PLANS.find { it.durationMonths == months }?.name ?: "$PLAN_NAME ($months Aylık)"

        return InvoiceSummary(
            invoiceNumber = invoiceNo,
            issueDate = formatDate(System.currentTimeMillis()),
            customerName = userAccount.companyName ?: userAccount.displayName,
            taxOffice = userAccount.taxOffice ?: "Merter Vergi Dairesi",
            taxNumber = userAccount.taxNumber ?: "4820193810",
            email = userAccount.email,
            planDescription = planTitle,
            subtotal = subtotal,
            kdvRatePercent = 20,
            kdvAmount = kdvAmount,
            totalAmount = amount,
            currency = CURRENCY,
            paymentMethod = userAccount.lastPaymentMethod ?: "Kredi Kartı",
            transactionId = userAccount.lastPaymentTransactionId ?: "TXN-INIT"
        )
    }

    /**
     * Validates payment form inputs.
     */
    fun validateCardDetails(
        cardNumber: String,
        cardHolder: String,
        expiry: String,
        cvv: String
    ): PaymentValidationResult {
        val cleanedCard = cardNumber.replace("\\s".toRegex(), "").replace("•", "4")
        if (cleanedCard.length < 15) {
            return PaymentValidationResult.Error("Lütfen geçerli 16 haneli bir kart numarası giriniz.")
        }
        if (cardHolder.trim().length < 3) {
            return PaymentValidationResult.Error("Lütfen kart üzerindeki isim ve soyismi giriniz.")
        }
        if (!expiry.contains("/") || expiry.trim().length < 4) {
            return PaymentValidationResult.Error("Lütfen son kullanma tarihini AA/YY formatında giriniz.")
        }
        if (cvv.trim().length < 3) {
            return PaymentValidationResult.Error("Lütfen 3 haneli güvenlik kodunu (CVV) giriniz.")
        }
        return PaymentValidationResult.Success
    }

    /**
     * Generates a 6-digit 3D Secure SMS Verification Code for payment security.
     */
    fun generate3DSecureCode(): String {
        return (100000..999999).random().toString()
    }
}

enum class CardBrand(val displayName: String) {
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    TROY("Troy"),
    GENERIC("Banka / Kredi Kartı"),
    UNKNOWN("Kart")
}

/**
 * Access evaluation result representing trial & billing status.
 */
data class AccessEvaluation(
    val canAccessApp: Boolean,
    val requiresLogin: Boolean,
    val isTrialActive: Boolean,
    val isSubscriptionActive: Boolean,
    val requiresPayment: Boolean,
    val badgeTitle: String,
    val statusDescription: String,
    val daysRemaining: Int,
    val progressPercentage: Float
)

/**
 * Invoice summary data class for corporate accounting and receipts.
 */
data class InvoiceSummary(
    val invoiceNumber: String,
    val issueDate: String,
    val customerName: String,
    val taxOffice: String,
    val taxNumber: String,
    val email: String,
    val planDescription: String,
    val subtotal: Double,
    val kdvRatePercent: Int,
    val kdvAmount: Double,
    val totalAmount: Double,
    val currency: String,
    val paymentMethod: String,
    val transactionId: String
)

sealed class PaymentValidationResult {
    data object Success : PaymentValidationResult()
    data class Error(val message: String) : PaymentValidationResult()
}


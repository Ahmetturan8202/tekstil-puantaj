package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DiscountType {
    PERCENTAGE,
    FIXED_TL
}

enum class PromoUsageType {
    SINGLE_USE,
    MULTI_USE
}

@Entity(tableName = "promo_codes")
data class PromoCodeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val code: String, // e.g. "YENIMUSTERI50"
    val discountType: DiscountType = DiscountType.PERCENTAGE,
    val discountValue: Double = 50.0, // 50 for 50%, or 500 for 500 TL
    val usageType: PromoUsageType = PromoUsageType.MULTI_USE,
    val expiryDate: String = "2026-12-31", // YYYY-MM-DD
    val expiryTimestamp: Long = System.currentTimeMillis() + (90L * 24 * 60 * 60 * 1000L),
    val usageCount: Int = 0,
    val maxUses: Int? = null, // null for unlimited, 1 for single-use
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val note: String? = null
) {
    fun isValid(now: Long = System.currentTimeMillis()): Boolean {
        if (!isActive) return false
        if (now > expiryTimestamp) return false
        if (usageType == PromoUsageType.SINGLE_USE && usageCount >= 1) return false
        if (maxUses != null && usageCount >= maxUses) return false
        return true
    }

    fun calculateDiscountedPrice(originalPrice: Double): Double {
        return when (discountType) {
            DiscountType.PERCENTAGE -> {
                val discountAmount = originalPrice * (discountValue.coerceIn(0.0, 100.0) / 100.0)
                (originalPrice - discountAmount).coerceAtLeast(0.0)
            }
            DiscountType.FIXED_TL -> {
                (originalPrice - discountValue).coerceAtLeast(0.0)
            }
        }
    }

    fun calculateSavedAmount(originalPrice: Double): Double {
        val discounted = calculateDiscountedPrice(originalPrice)
        return (originalPrice - discounted).coerceAtLeast(0.0)
    }

    fun getFormattedDiscountLabel(): String {
        return when (discountType) {
            DiscountType.PERCENTAGE -> "%${discountValue.toInt()} İndirim"
            DiscountType.FIXED_TL -> "${discountValue.toInt()} TL İndirim"
        }
    }
}

@Entity(tableName = "workshops")
data class WorkshopEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val workshopName: String,
    val ownerName: String,
    val ownerEmail: String,
    val ownerPhone: String,
    val registeredStaffCount: Int = 12,
    val departmentCount: Int = 4,
    val fullAddress: String,
    val cityDistrict: String,
    val licenseStatus: String = "ACTIVE_PAID", // ACTIVE_PAID, ACTIVE_TRIAL, EXPIRED
    val licensePlanName: String = "12 Aylık Yıllık Kurumsal",
    val licenseEndTimestamp: Long = System.currentTimeMillis() + (180L * 24 * 60 * 60 * 1000L),
    val lastActiveDate: String = "Bugün, 09:42",
    val monthlyProductionPieces: Int = 14500,
    val monthlyTotalRevenue: Double = 420000.0,     // Bu Ayki Toplam Gelir
    val monthlyExpenses: Double = 85000.0,          // Bu Ayki İşletme/Genel Giderler
    val monthlyStaffSalaries: Double = 165000.0,    // Bu Ayki Çalışan Maaşları Toplamı
    val monthlyFasonIncome: Double = 95000.0,       // Fason Üretim / İşleme Geliri
    val monthlyFasonExpense: Double = 45000.0,      // Dış Fason / Nakış / Baskı Gideri
    val activeFasonJobsCount: Int = 4,              // Aktif Fason Parti Sayısı
    val fasonDetailsSummary: String = "3 Parti Nakış/Baskıda, 1 Parti İlik-Düğmede",
    val latitude: Double = 41.0182,
    val longitude: Double = 28.8924,
    val createdAt: Long = System.currentTimeMillis(),
    val firstUsageTimestamp: Long = System.currentTimeMillis() - (120L * 24 * 60 * 60 * 1000L), // Ne zamandan beri kullanıyor
    val totalPlatformSpent: Double = 24000.0, // Bu platforma toplam ne kadar para harcadı
    val totalPaidTransactionsCount: Int = 4, // Kaç defa ödeme yaptı
    val foremanEmail: String = "", // Atölye yetkili ustası e-posta adresi
    val accountantEmail: String = "" // Atölye yetkili mali müşavir / muhasebeci e-posta adresi
) {
    fun calculateNetProfit(): Double {
        return (monthlyTotalRevenue + monthlyFasonIncome) - (monthlyExpenses + monthlyStaffSalaries + monthlyFasonExpense)
    }

    fun getRemainingDays(now: Long = System.currentTimeMillis()): Int {
        if (now > licenseEndTimestamp) return 0
        val diffMs = licenseEndTimestamp - now
        return ((diffMs / (1000L * 60L * 60L * 24L)) + 1).toInt()
    }

    fun getFormattedExpiryDate(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("tr", "TR"))
        return sdf.format(Date(licenseEndTimestamp))
    }

    fun getFormattedFirstUsageDate(): String {
        val sdf = SimpleDateFormat("dd MMMM yyyy", Locale("tr", "TR"))
        return sdf.format(Date(firstUsageTimestamp))
    }

    fun getUsageDaysCount(now: Long = System.currentTimeMillis()): Int {
        val diffMs = (now - firstUsageTimestamp).coerceAtLeast(0L)
        return ((diffMs / (1000L * 60L * 60L * 24L)) + 1).toInt()
    }

    fun getUsageDurationText(now: Long = System.currentTimeMillis()): String {
        val days = getUsageDaysCount(now)
        val months = days / 30
        return if (months > 0) {
            val remDays = days % 30
            if (remDays > 0) "$months Ay $remDays Gün ($days Gün)" else "$months Ay ($days Gün)"
        } else {
            "$days Gün"
        }
    }

    fun getFormattedUsageDuration(now: Long = System.currentTimeMillis()): String = getUsageDurationText(now)

    fun isLicenseActive(now: Long = System.currentTimeMillis()): Boolean {
        return now <= licenseEndTimestamp
    }
}

data class PromoValidationResult(
    val isValid: Boolean,
    val promoCode: PromoCodeEntity? = null,
    val errorMessage: String? = null,
    val discountDescription: String? = null
)

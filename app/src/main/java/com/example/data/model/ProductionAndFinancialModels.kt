package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.util.TimeUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil

@Entity(tableName = "job_batches")
data class JobBatchEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val batchCode: String,          // örn. PRT-2024-001
    val clientName: String,         // Firma / Müşteri (örn. Zara Tekstil, LCW, İhracat)
    val itemName: String,           // Ürün / Model Adı (örn. Erkek Polo Yaka Pike T-Shirt)
    val targetQuantity: Int,        // Toplam Parti Adedi (örn. 5000)
    val unitPrice: Double,          // Fason Birim Fiyatı TL (örn. 42.50)
    val startDate: String,          // YYYY-MM-DD
    val deadlineDate: String,       // YYYY-MM-DD (Teslim Tarihi)
    val status: String = "ACTIVE",  // "ACTIVE", "COMPLETED", "ON_HOLD", "CANCELLED"
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "batch_outputs",
    foreignKeys = [
        ForeignKey(
            entity = JobBatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["batchId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["batchId"]), Index(value = ["outputDate"])]
)
data class BatchOutputEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val batchId: Long,
    val outputDate: String,         // YYYY-MM-DD
    val quantity: Int,              // Günlük Çıkan Adet
    val note: String? = null,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "giderler")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,              // Gider Başlığı (örn. "Atölye Kirası", "Ağustos Elektrik Faturası", "Ahmet Yılmaz Maaş")
    val category: String,           // "Personel Maaşı", "Kira", "Elektrik & Enerji", "İplik & Malzeme", "Yemekhane", "Servis & Ulaşım", "Makine Bakım", "Muhasebe & Vergi", "Diğer"
    val amount: Double,             // Tutar (TL)
    val date: String,               // YYYY-MM-DD
    val yearMonth: String,          // YYYY-MM
    val isRecurring: Boolean = false, // Tek seferlik mi, her ay sabit tekrarlayan mı?
    val note: String? = null,
    val workshopId: String? = null,
    val createdBy: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

object ExpenseCategories {
    val ALL = listOf(
        "Personel Maaşı",
        "Kira",
        "Elektrik & Enerji",
        "İplik & Aksesuar",
        "Yemekhane",
        "Servis & Ulaşım",
        "Makine Bakım & Onarım",
        "Kırtasiye & Ambalaj",
        "Muhasebe & Vergi",
        "Diğer Genel Giderler"
    )
}

@Entity(
    tableName = "incomes",
    foreignKeys = [
        ForeignKey(
            entity = JobBatchEntity::class,
            parentColumns = ["id"],
            childColumns = ["batchId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index(value = ["batchId"]), Index(value = ["yearMonth"]), Index(value = ["date"])]
)
data class IncomeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,              // Gelir Başlığı (örn. "Parti Tahsilatı: PRT-2024-001", "Kumaş Fire/Kırpıntı Satışı")
    val category: String,           // "Fason Parti Tahsilatı", "Kumaş & Fire / Kırpıntı", "Numune Geliri", "Fason Kesim & Kalıp", "Diğer Ek Gelir"
    val amount: Double,             // Tutar (TL)
    val date: String,               // YYYY-MM-DD
    val yearMonth: String,          // YYYY-MM
    val batchId: Long? = null,      // Bağlı Parti ID (varsa)
    val clientName: String? = null, // Müşteri / Firma Adı
    val paymentMethod: String = "Banka / Havale", // "Banka / Havale", "Nakit", "Çek / Senet", "Kredi Kartı"
    val note: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

object IncomeCategories {
    val ALL = listOf(
        "Fason Parti Tahsilatı",
        "Kumaş & Fire / Kırpıntı Satışı",
        "Numune Hazırlama Geliri",
        "Fason Kesim & Kalıp Geliri",
        "Fason Ütü & Paket Geliri",
        "Aksesuar & Malzeme Satışı",
        "Diğer Ek Gelirler"
    )
}

@Entity(
    tableName = "salary_payment_records",
    indices = [Index(value = ["employeeId", "yearMonth"], unique = true)]
)
data class SalaryPaymentRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val employeeId: Long,
    val yearMonth: String,          // YYYY-MM
    val isPaid: Boolean = true,
    val paidAmount: Double,
    val paymentDate: String,        // YYYY-MM-DD
    val paymentMethod: String = "Banka / Havale", // "Banka / Havale", "Nakit", "Elden"
    val expenseId: Long? = null,    // Giderler tablosunda otomatik açılan kaydın ID'si
    val note: String? = null,
    val recordedAt: Long = System.currentTimeMillis()
)

data class JobBatchWithProgress(
    val batch: JobBatchEntity,
    val outputs: List<BatchOutputEntity> = emptyList(),
    val payments: List<IncomeEntity> = emptyList()
) {
    val totalProduced: Int = outputs.sumOf { it.quantity }
    val remainingQuantity: Int = (batch.targetQuantity - totalProduced).coerceAtLeast(0)
    val totalRevenue: Double = batch.targetQuantity * batch.unitPrice
    val earnedRevenue: Double = totalProduced * batch.unitPrice
    val remainingRevenue: Double = (totalRevenue - earnedRevenue).coerceAtLeast(0.0)
    val totalCollected: Double = payments.sumOf { it.amount }
    val remainingToCollect: Double = (totalRevenue - totalCollected).coerceAtLeast(0.0)
    val collectionPercentage: Float = if (totalRevenue > 0.0) {
        (totalCollected.toFloat() / totalRevenue.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val completionPercentage: Float = if (batch.targetQuantity > 0) {
        (totalProduced.toFloat() / batch.targetQuantity.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val isCompleted: Boolean = batch.status == "COMPLETED" || (batch.targetQuantity > 0 && totalProduced >= batch.targetQuantity)

    // Calculate days remaining until deadline
    val daysRemaining: Int by lazy {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val todayStr = TimeUtils.getTodayDateString()
            val todayDate = sdf.parse(todayStr)
            val deadline = sdf.parse(batch.deadlineDate)
            if (todayDate != null && deadline != null) {
                val diffMillis = deadline.time - todayDate.time
                (diffMillis / (1000 * 60 * 60 * 24)).toInt()
            } else 0
        } catch (e: Exception) {
            0
        }
    }

    // Required daily output to meet deadline
    val requiredDailyOutput: Int by lazy {
        if (remainingQuantity <= 0) {
            0
        } else if (daysRemaining > 0) {
            ceil(remainingQuantity.toDouble() / daysRemaining.toDouble()).toInt()
        } else {
            remainingQuantity
        }
    }

    val deadlineStatusText: String by lazy {
        when {
            isCompleted -> "Tamamlandı"
            daysRemaining < 0 -> "${-daysRemaining} Gün Gecikti"
            daysRemaining == 0 -> "Bugün Teslim Günü"
            daysRemaining == 1 -> "Yarın Teslim"
            else -> "$daysRemaining Gün Kaldı"
        }
    }
}

data class MonthlyFinancialSummary(
    val yearMonth: String,
    val totalProductionRevenue: Double,
    val totalFactoryExpenses: Double,
    val totalPayrollExpense: Double,
    val totalAllExpenses: Double,
    val netProfit: Double,
    val profitMarginPercentage: Double,
    val totalPiecesProducedThisMonth: Int,
    val activeBatchesCount: Int,
    val completedBatchesCount: Int,
    val expenseBreakdownByCategory: Map<String, Double>,
    val totalCollectedIncome: Double = 0.0,
    val totalOtherIncome: Double = 0.0,
    val totalCashIncome: Double = 0.0,
    val incomeBreakdownByCategory: Map<String, Double> = emptyMap()
) {
    val totalActualIncome: Double get() = totalCashIncome
}

data class ProfitComparisonAnalysis(
    val currentMonthProfit: Double,
    val previousMonthProfit: Double?,
    val profitChangePercentage: Double?,
    val profitChangeAmount: Double?,
    val averageHistoricalProfit: Double,
    val comparisonToAveragePercentage: Double?,
    val analysisSummaryMessage: String,
    val comparisonTrend: TrendDirection
)

enum class TrendDirection {
    SIGNIFICANT_UP,
    MODERATE_UP,
    STABLE,
    MODERATE_DOWN,
    SIGNIFICANT_DOWN
}

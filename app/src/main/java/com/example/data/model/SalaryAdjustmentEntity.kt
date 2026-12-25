package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class AdjustmentType(val title: String, val isDeduction: Boolean) {
    ADVANCE("Maaş Avansı", true),
    PENALTY("Ceza / Diğer Kesinti", true),
    BONUS("Prim / İkramiye", false),
    OVERTIME_BONUS("Özel Ek Ödeme", false)
}

@Entity(tableName = "salary_adjustments")
data class SalaryAdjustmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val employeeId: Long,
    val yearMonth: String, // Format: YYYY-MM (e.g. "2026-08")
    val type: AdjustmentType,
    val amount: Double,
    val note: String = "",
    val date: String = "" // YYYY-MM-DD
)

package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class SalaryType(val title: String) {
    MONTHLY("Aylık Sabit Maaş"),
    DAILY("Günlük Ücret"),
    HOURLY("Saatlik Ücret")
}

object TextileDepartments {
    val ALL = listOf(
        "Dikiş Hattı",
        "Kesimhane",
        "Ütü & Paket",
        "Kalite Kontrol",
        "Modelhane",
        "Depo & Sevkiyat",
        "Baskı & Nakış",
        "İlik & Düğme",
        "Yönetim & Muhasebe"
    )
    val WITH_ALL_FILTER = listOf("Tümü") + ALL
}

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fullName: String,
    val department: String,
    val roleTitle: String,
    val phone: String = "",
    val baseSalary: Double = 25000.0,
    val salaryType: SalaryType = SalaryType.MONTHLY,
    val startDate: String = "",
    val isActive: Boolean = true,
    val nationalId: String = "",       // TC Kimlik No (11 hane)
    val sgkEntryDate: String = "",     // SGK İşyeri Giriş Tarihi (YYYY-MM-DD)
    val sgkJobCode: String = "",       // SGK Meslek Kodu (örn: 7531.02)
    val iban: String = ""              // IBAN (TR...)
)


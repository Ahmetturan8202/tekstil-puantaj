package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "company_settings")
data class CompanySettingsEntity(
    @PrimaryKey
    val id: Int = 1,
    val companyName: String = "Örnek Tekstil Sanayi ve Ticaret",
    val workDaysOfWeek: String = "1,2,3,4,5,6", // 1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri, 6=Sat, 7=Sun
    val shiftStartTime: String = "08:30",
    val shiftEndTime: String = "18:30",
    val lunchBreakMinutes: Int = 60,
    val gracePeriodMinutes: Int = 5,
    val overtimeMultiplier: Double = 1.5,
    val monthlyStandardWorkDays: Int = 26,
    val deductLateArrivals: Boolean = true,
    val deductEarlyLeaves: Boolean = true,
    val salaryPaymentDay: Int = 5, // Day of month for salary payment (1..31)
    val salaryPaymentReminderEnabled: Boolean = true,
    val foremanEmail: String = "", // Atölye yetkili ustası e-posta adresi
    val foremanName: String = "", // Usta Adı / Ünvanı
    val foremanPhone: String = "", // Usta İletişim Telefonu
    val foremanAccessEnabled: Boolean = false, // Ustanın sisteme giriş yetkisi aktif mi
    val accountantEmail: String = "", // Yetkili Mali Müşavir / Muhasebeci e-posta adresi (Varsayılan boş)
    val accountantName: String = "", // Muhasebeci / Mali Müşavir Adı
    val accountantPhone: String = "", // Muhasebeci İletişim Telefonu
    val accountantAccessEnabled: Boolean = false, // Muhasebecinin sisteme erişim yetkisi aktif mi
    val payExtraForHolidayWork: Boolean = true // İş Kanunu md.47: Resmi tatil çalışmasına +1 günlük ek ücret
) {
    fun getWorkDaysList(): List<Int> {
        return workDaysOfWeek.split(",")
            .mapNotNull { it.trim().toIntOrNull() }
    }
}

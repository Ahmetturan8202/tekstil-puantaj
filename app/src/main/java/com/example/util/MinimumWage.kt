package com.example.util

import java.time.LocalDate

/**
 * Türkiye aylık asgari ücret tutarları (Çalışma ve Sosyal Güvenlik Bakanlığı).
 * 2026: net 28.075,50 TL (brüt 33.030 TL)
 * 2027: net 36.521,10 TL (brüt 42.966 TL) – 22 Aralık 2026'da açıklandı.
 */
object MinimumWage {
    data class Wage(val year: Int, val net: Double, val gross: Double)

    private val wages = listOf(
        Wage(2026, 28075.50, 33030.00),
        Wage(2027, 36521.10, 42966.00)
    )

    fun forYear(year: Int): Wage? = wages.find { it.year == year }

    /** Bugün geçerli olan asgari ücret (bilinen en son yıl). */
    fun current(today: LocalDate = LocalDate.now()): Wage? =
        wages.filter { it.year <= today.year }.maxByOrNull { it.year }

    /** Yeni yıla 15 gün kala bir sonraki yılın tutarı biliniyorsa onu döndürür. */
    fun upcoming(today: LocalDate = LocalDate.now()): Wage? {
        val next = forYear(today.year + 1) ?: return null
        val daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, LocalDate.of(today.year + 1, 1, 1))
        return if (daysLeft in 1..15) next else null
    }

    /** Asgari ücret artış oranı (yüzde), örn. 2027 için ~30,08. */
    fun raisePercent(year: Int): Double? {
        val now = forYear(year) ?: return null
        val prev = forYear(year - 1) ?: return null
        return (now.net / prev.net - 1.0) * 100.0
    }
}

package com.example.util

import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

/**
 * 4857 Sayılı İş Kanunu (ve 1475 md.14) uyarınca Kıdem ve İhbar Tazminatı hesaplama motoru.
 * Yalnızca bilgilendirme amaçlıdır.
 */
object SeveranceCalculator {

    const val DEFAULT_SEVERANCE_CEILING_TL = 46655.43
    const val STAMP_TAX_RATE = 0.00759
    const val DEFAULT_INCOME_TAX_RATE = 0.15
    const val DISCLAIMER_TEXT = "Bu hesaplama bilgilendirme amaçlıdır."

    data class SeveranceInput(
        val startDate: String,           // YYYY-MM-DD
        val exitDate: String,            // YYYY-MM-DD
        val grossMonthlySalary: Double,
        val severanceCeiling: Double = DEFAULT_SEVERANCE_CEILING_TL,
        val incomeTaxRate: Double = DEFAULT_INCOME_TAX_RATE
    )

    data class SeveranceResult(
        val startDate: String,
        val exitDate: String,
        val totalServiceDays: Long,
        val serviceYears: Int,
        val serviceMonths: Int,
        val serviceRemainingDays: Int,
        val grossMonthlySalary: Double,
        val appliedCeiling: Double,
        val effectiveSeveranceBase: Double,
        val isEligibleForSeverance: Boolean,
        val severanceGross: Double,
        val severanceStampTax: Double,
        val severanceNet: Double,
        val noticeWeeks: Int,
        val noticeDays: Int,
        val noticeGross: Double,
        val noticeIncomeTax: Double,
        val noticeStampTax: Double,
        val noticeNet: Double,
        val totalGross: Double,
        val totalNet: Double,
        val disclaimer: String = DISCLAIMER_TEXT
    )

    fun calculate(input: SeveranceInput): SeveranceResult {
        val start = parseDateSafe(input.startDate)
        val exit = parseDateSafe(input.exitDate)
        val validRange = !exit.isBefore(start)

        val totalDays = if (validRange) ChronoUnit.DAYS.between(start, exit) else 0L
        val period = if (validRange) Period.between(start, exit) else Period.ZERO

        val gross = input.grossMonthlySalary.coerceAtLeast(0.0)
        val ceiling = input.severanceCeiling.coerceAtLeast(0.0)
        val severanceBase = if (ceiling > 0.0) minOf(gross, ceiling) else gross

        // Kıdem Tazminatı: en az 365 gün (1 tam yıl) çalışma şartı
        val isEligibleForSeverance = totalDays >= 365L
        val severanceGross = if (isEligibleForSeverance) {
            val yearAnchor = start.plusYears(period.years.toLong())
            val remainingDaysAfterFullYears = ChronoUnit.DAYS.between(yearAnchor, exit).coerceAtLeast(0L)
            val effectiveYears = period.years.toDouble() + (remainingDaysAfterFullYears.toDouble() / 365.0)
            effectiveYears * severanceBase
        } else {
            0.0
        }
        val severanceStampTax = severanceGross * STAMP_TAX_RATE
        val severanceNet = (severanceGross - severanceStampTax).coerceAtLeast(0.0)

        // İhbar Süresi (4857 Sayılı İş Kanunu md.17)
        // < 6 ay: 2 hafta (14 gün)
        // 6 ay - 1.5 yıl (18 ay): 4 hafta (28 gün)
        // 1.5 yıl - 3 yıl (36 ay): 6 hafta (42 gün)
        // >= 3 yıl (36 ay): 8 hafta (56 gün)
        val totalMonths = period.years * 12 + period.months
        val (noticeWeeks, noticeDays) = when {
            !validRange || totalDays == 0L -> 0 to 0
            totalMonths < 6 -> 2 to 14
            totalMonths < 18 -> 4 to 28
            totalMonths < 36 -> 6 to 42
            else -> 8 to 56
        }

        val dailyGross = gross / 30.0
        val noticeGross = noticeDays * dailyGross
        val taxRate = input.incomeTaxRate.coerceIn(0.0, 0.45)
        val noticeIncomeTax = noticeGross * taxRate
        val noticeStampTax = noticeGross * STAMP_TAX_RATE
        val noticeNet = (noticeGross - noticeIncomeTax - noticeStampTax).coerceAtLeast(0.0)

        val totalGross = severanceGross + noticeGross
        val totalNet = severanceNet + noticeNet

        return SeveranceResult(
            startDate = start.toString(),
            exitDate = exit.toString(),
            totalServiceDays = totalDays,
            serviceYears = period.years,
            serviceMonths = period.months,
            serviceRemainingDays = period.days,
            grossMonthlySalary = gross,
            appliedCeiling = ceiling,
            effectiveSeveranceBase = severanceBase,
            isEligibleForSeverance = isEligibleForSeverance,
            severanceGross = severanceGross,
            severanceStampTax = severanceStampTax,
            severanceNet = severanceNet,
            noticeWeeks = noticeWeeks,
            noticeDays = noticeDays,
            noticeGross = noticeGross,
            noticeIncomeTax = noticeIncomeTax,
            noticeStampTax = noticeStampTax,
            noticeNet = noticeNet,
            totalGross = totalGross,
            totalNet = totalNet
        )
    }

    private fun parseDateSafe(dateStr: String): LocalDate {
        return try {
            LocalDate.parse(dateStr.trim())
        } catch (_: Exception) {
            LocalDate.now()
        }
    }
}

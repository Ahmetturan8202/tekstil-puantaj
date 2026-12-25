package com.example

import com.example.util.SeveranceCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SeveranceCalculatorTest {

    @Test
    fun lessThanOneYearService_notEligibleForSeverance_butReceivesNoticePay() {
        // 5 ay çalışma (< 6 ay -> 2 hafta / 14 gün ihbar)
        val result = SeveranceCalculator.calculate(
            SeveranceCalculator.SeveranceInput(
                startDate = "2026-01-01",
                exitDate = "2026-06-01",
                grossMonthlySalary = 30000.0
            )
        )

        assertFalse(result.isEligibleForSeverance)
        assertEquals(0.0, result.severanceGross, 0.001)
        assertEquals(0.0, result.severanceNet, 0.001)
        assertEquals(2, result.noticeWeeks)
        assertEquals(14, result.noticeDays)

        val expectedNoticeGross = 14.0 * (30000.0 / 30.0)
        val expectedNoticeIncomeTax = expectedNoticeGross * SeveranceCalculator.DEFAULT_INCOME_TAX_RATE
        val expectedNoticeStampTax = expectedNoticeGross * SeveranceCalculator.STAMP_TAX_RATE
        val expectedNoticeNet = expectedNoticeGross - expectedNoticeIncomeTax - expectedNoticeStampTax

        assertEquals(expectedNoticeGross, result.noticeGross, 0.01)
        assertEquals(expectedNoticeNet, result.noticeNet, 0.01)
        assertEquals("Bu hesaplama bilgilendirme amaçlıdır.", result.disclaimer)
    }

    @Test
    fun salaryAboveCeiling_appliesSeveranceCeiling_andCorrectStampTax() {
        // Tam 2 yıl çalışma, brüt maaş kıdem tavanının (46655.43) üzerinde
        val result = SeveranceCalculator.calculate(
            SeveranceCalculator.SeveranceInput(
                startDate = "2024-01-01",
                exitDate = "2026-01-01",
                grossMonthlySalary = 60000.0
            )
        )

        assertTrue(result.isEligibleForSeverance)
        assertEquals(2, result.serviceYears)
        assertEquals(SeveranceCalculator.DEFAULT_SEVERANCE_CEILING_TL, result.effectiveSeveranceBase, 0.001)

        val expectedSeveranceGross = 2.0 * SeveranceCalculator.DEFAULT_SEVERANCE_CEILING_TL
        val expectedStampTax = expectedSeveranceGross * SeveranceCalculator.STAMP_TAX_RATE
        val expectedSeveranceNet = expectedSeveranceGross - expectedStampTax

        assertEquals(expectedSeveranceGross, result.severanceGross, 0.01)
        assertEquals(expectedStampTax, result.severanceStampTax, 0.01)
        assertEquals(expectedSeveranceNet, result.severanceNet, 0.01)

        // 24 ay (1.5 - 3 yıl arası) -> 6 hafta / 42 gün ihbar, ihbarda tavan uygulanmaz
        assertEquals(6, result.noticeWeeks)
        assertEquals(42, result.noticeDays)
        assertEquals(42.0 * (60000.0 / 30.0), result.noticeGross, 0.01)
    }

    @Test
    fun noticePeriodBrackets_matchLaborLawArticle17() {
        val sixToEighteenMonths = SeveranceCalculator.calculate(
            SeveranceCalculator.SeveranceInput("2025-01-01", "2025-10-01", 30000.0)
        )
        assertEquals(4, sixToEighteenMonths.noticeWeeks)
        assertEquals(28, sixToEighteenMonths.noticeDays)

        val overThreeYears = SeveranceCalculator.calculate(
            SeveranceCalculator.SeveranceInput("2022-01-01", "2026-01-01", 30000.0)
        )
        assertEquals(8, overThreeYears.noticeWeeks)
        assertEquals(56, overThreeYears.noticeDays)
        assertTrue(overThreeYears.isEligibleForSeverance)
    }
}

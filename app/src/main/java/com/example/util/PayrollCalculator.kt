package com.example.util

import com.example.data.model.AdjustmentType
import com.example.data.model.EmployeeEntity
import com.example.data.model.SalaryAdjustmentEntity
import com.example.data.model.SalaryCalculationResult
import com.example.data.model.SalaryType
import java.util.Locale

/**
 * Automated Payroll Calculator Module
 * 
 * Computes granular end-of-month and periodic salaries based on:
 * - Pre-defined base salary & wage contracts (Monthly, Daily, Hourly)
 * - Tracked attendance hours (Regular shift hours, Actual hours worked, Lost late/early hours)
 * - Tracked incidents (Absences, Paid/Unpaid leaves, Sick reports)
 * - Overtime hours (with customizable company multipliers)
 * - Salary adjustments (Advances, Bonuses, Allowances, Penalties)
 * 
 * Generates transparent mathematical formulas and step-by-step verification proofs.
 */
object PayrollCalculator {

    data class PayrollInput(
        val employee: EmployeeEntity,
        val baseSalary: Double = employee.baseSalary,
        val salaryType: SalaryType = employee.salaryType,
        val standardWorkDays: Int = 26,
        val dailyStandardHours: Double = 8.0,
        val overtimeMultiplier: Double = 1.5,
        val deductLateArrivals: Boolean = true,
        val deductEarlyLeaves: Boolean = true,
        val daysPresent: Int = 0,
        val daysAbsent: Int = 0,
        val daysLeavePaid: Int = 0,
        val daysLeaveUnpaid: Int = 0,
        val daysSickReport: Int = 0,
        val totalLateMinutes: Int = 0,
        val totalEarlyMinutes: Int = 0,
        val totalOvertimeMinutes: Int = 0,
        val holidayWorkedDays: Double = 0.0,
        val payExtraForHolidayWork: Boolean = true,
        val adjustments: List<SalaryAdjustmentEntity> = emptyList()
    )

    data class PayrollFormulaItem(
        val title: String,
        val description: String,
        val formula: String,
        val resultFormatted: String,
        val isPositive: Boolean? = null // true = addition, false = deduction, null = neutral/rate
    )

    data class PayrollDetailedReport(
        val baseSalary: Double,
        val salaryType: SalaryType,
        val standardWorkDays: Int,
        val dailyStandardHours: Double,
        val dailyRate: Double,
        val hourlyRate: Double,
        val minuteRate: Double,
        val expectedMonthlyHours: Double,
        val actualWorkedHours: Double,
        val regularTrackedHours: Double,
        val lostHours: Double,
        val overtimeHours: Double,
        val workedDays: Int,
        val absentDays: Int,
        val unpaidLeaveDays: Int,
        val paidLeaveDays: Int,
        val sickReportDays: Int,
        val totalLateMinutes: Int,
        val totalEarlyMinutes: Int,
        val totalOvertimeMinutes: Int,
        val grossBasis: Double,
        val absenteeismDeduction: Double,
        val unpaidLeaveDeduction: Double,
        val lateArrivalDeduction: Double,
        val earlyLeaveDeduction: Double,
        val attendanceDeductionsTotal: Double,
        val overtimeEarnings: Double,
        val holidayWorkedDays: Double,
        val holidayExtraPay: Double,
        val bonusAdditions: Double,
        val advancesDeduction: Double,
        val penaltiesDeduction: Double,
        val totalDeductions: Double,
        val netPayableSalary: Double,
        val formulaSteps: List<PayrollFormulaItem>,
        val rawResult: SalaryCalculationResult
    )

    /**
     * Core automated calculation engine returning the standard [SalaryCalculationResult].
     */
    fun calculate(input: PayrollInput): SalaryCalculationResult {
        val detailed = calculateDetailed(input)
        return detailed.rawResult
    }

    /**
     * Extended calculation engine providing full transparent breakdown and mathematical audit trail.
     */
    fun calculateDetailed(input: PayrollInput): PayrollDetailedReport {
        val standardDays = input.standardWorkDays.coerceAtLeast(1)
        val dailyStandardHours = input.dailyStandardHours.coerceAtLeast(1.0)
        val expectedMonthlyHours = standardDays * dailyStandardHours

        val baseSalary = input.baseSalary.coerceAtLeast(0.0)

        // 1. Resolve Wage Rates
        val dailyRate: Double
        val hourlyRate: Double
        val minuteRate: Double

        when (input.salaryType) {
            SalaryType.MONTHLY -> {
                dailyRate = baseSalary / standardDays
                hourlyRate = dailyRate / dailyStandardHours
                minuteRate = hourlyRate / 60.0
            }
            SalaryType.DAILY -> {
                dailyRate = baseSalary
                hourlyRate = dailyRate / dailyStandardHours
                minuteRate = hourlyRate / 60.0
            }
            SalaryType.HOURLY -> {
                hourlyRate = baseSalary
                dailyRate = hourlyRate * dailyStandardHours
                minuteRate = hourlyRate / 60.0
            }
        }

        // 2. Compute Tracked Attendance Hours
        val lostMinutes = (if (input.deductLateArrivals) input.totalLateMinutes else 0) +
                (if (input.deductEarlyLeaves) input.totalEarlyMinutes else 0)
        val lostHours = lostMinutes / 60.0

        val regularTrackedHours = ((input.daysPresent * dailyStandardHours) - lostHours).coerceAtLeast(0.0)
        val overtimeHours = input.totalOvertimeMinutes / 60.0
        val actualWorkedHours = regularTrackedHours + overtimeHours

        // 3. Compute Attendance Deductions
        val absenteeismDeduction = input.daysAbsent * dailyRate
        val unpaidLeaveDeduction = input.daysLeaveUnpaid * dailyRate
        val lateArrivalDeduction = if (input.deductLateArrivals) input.totalLateMinutes * minuteRate else 0.0
        val earlyLeaveDeduction = if (input.deductEarlyLeaves) input.totalEarlyMinutes * minuteRate else 0.0

        val attendanceDeductionsTotal = absenteeismDeduction + unpaidLeaveDeduction + lateArrivalDeduction + earlyLeaveDeduction

        // 4. Overtime Earnings & İş Kanunu md.47 Official Holiday Work Extra Pay
        val overtimeEarnings = overtimeHours * hourlyRate * input.overtimeMultiplier
        val holidayDays = input.holidayWorkedDays.coerceAtLeast(0.0)
        val holidayExtraPay = if (input.payExtraForHolidayWork && holidayDays > 0.0) {
            holidayDays * dailyRate
        } else {
            0.0
        }

        // 5. Adjustments (Advances, Bonuses, Penalties)
        val advancesDeduction = input.adjustments
            .filter { it.type == AdjustmentType.ADVANCE }
            .sumOf { it.amount }

        val penaltiesDeduction = input.adjustments
            .filter { it.type == AdjustmentType.PENALTY }
            .sumOf { it.amount }

        val bonusAdditions = input.adjustments
            .filter { !it.type.isDeduction }
            .sumOf { it.amount }

        val totalDeductions = attendanceDeductionsTotal + advancesDeduction + penaltiesDeduction

        // 6. Gross Earnings Basis
        val grossBasis = when (input.salaryType) {
            SalaryType.MONTHLY -> baseSalary
            SalaryType.DAILY -> (input.daysPresent + input.daysLeavePaid) * dailyRate
            SalaryType.HOURLY -> (regularTrackedHours + (input.daysLeavePaid * dailyStandardHours)) * hourlyRate
        }

        // 7. Final Net Payable Wage
        val netPayable = (grossBasis - attendanceDeductionsTotal + overtimeEarnings + holidayExtraPay + bonusAdditions - advancesDeduction - penaltiesDeduction)
            .coerceAtLeast(0.0)

        // 8. Generate Human-Auditable Formula Steps
        val formulas = mutableListOf<PayrollFormulaItem>()

        // Rate Step
        formulas.add(
            PayrollFormulaItem(
                title = "Birim Saat & Gün Ücreti",
                description = "${input.salaryType.title} Sözleşme üzerinden hesaplanan saatlik ve günlük hak ediş birim fiyatları",
                formula = when (input.salaryType) {
                    SalaryType.MONTHLY -> "${TimeUtils.formatCurrency(baseSalary)} / ($standardDays gün × ${String.format(Locale.US, "%.1f", dailyStandardHours)} sa)"
                    SalaryType.DAILY -> "${TimeUtils.formatCurrency(dailyRate)} / ${String.format(Locale.US, "%.1f", dailyStandardHours)} sa"
                    SalaryType.HOURLY -> "${TimeUtils.formatCurrency(hourlyRate)}/saat taban ücret"
                },
                resultFormatted = "${TimeUtils.formatCurrency(hourlyRate)} / saat  (${TimeUtils.formatCurrency(dailyRate)} / gün)",
                isPositive = null
            )
        )

        // Tracked Hours Step
        formulas.add(
            PayrollFormulaItem(
                title = "Takip Edilen Çalışma Süresi",
                description = "Planlanan $standardDays gün (${String.format(Locale.US, "%.1f", expectedMonthlyHours)} saat) içerisindeki fiili puantaj süresi",
                formula = "${input.daysPresent} gün × ${String.format(Locale.US, "%.1f", dailyStandardHours)} sa - ${String.format(Locale.US, "%.1f", lostHours)} sa kesinti + ${String.format(Locale.US, "%.1f", overtimeHours)} sa mesai",
                resultFormatted = "${String.format(Locale.US, "%.1f", actualWorkedHours)} Saat Fiili Çalışma",
                isPositive = true
            )
        )

        // Base Gross
        formulas.add(
            PayrollFormulaItem(
                title = "Brüt Taban Hak Ediş",
                description = "Sözleşme tipi uyarınca hesaplanan aylık brüt tutar",
                formula = when (input.salaryType) {
                    SalaryType.MONTHLY -> "Sabit Aylık Taban Ücret"
                    SalaryType.DAILY -> "${input.daysPresent} gün × ${TimeUtils.formatCurrency(dailyRate)}"
                    SalaryType.HOURLY -> "${String.format(Locale.US, "%.1f", regularTrackedHours)} sa × ${TimeUtils.formatCurrency(hourlyRate)}"
                },
                resultFormatted = TimeUtils.formatCurrency(grossBasis),
                isPositive = true
            )
        )

        // Absenteeism
        if (input.daysAbsent > 0) {
            formulas.add(
                PayrollFormulaItem(
                    title = "Devamsızlık Kesintisi",
                    description = "İzinsiz işe gelinmeyen ${input.daysAbsent} günün yevmiye kesintisi",
                    formula = "${input.daysAbsent} gün × ${TimeUtils.formatCurrency(dailyRate)}",
                    resultFormatted = "-${TimeUtils.formatCurrency(absenteeismDeduction)}",
                    isPositive = false
                )
            )
        }

        // Unpaid Leave
        if (input.daysLeaveUnpaid > 0) {
            formulas.add(
                PayrollFormulaItem(
                    title = "Ücretsiz İzin Kesintisi",
                    description = "Onaylı ücretsiz izin kullanılan ${input.daysLeaveUnpaid} gün",
                    formula = "${input.daysLeaveUnpaid} gün × ${TimeUtils.formatCurrency(dailyRate)}",
                    resultFormatted = "-${TimeUtils.formatCurrency(unpaidLeaveDeduction)}",
                    isPositive = false
                )
            )
        }

        // Late Arrival
        if (input.totalLateMinutes > 0 && input.deductLateArrivals) {
            formulas.add(
                PayrollFormulaItem(
                    title = "Geç Kalma Kesintisi",
                    description = "Mesaiye geç başlanan toplam ${TimeUtils.formatMinutesToHours(input.totalLateMinutes)} süre",
                    formula = "${input.totalLateMinutes} dk × ${String.format(Locale.US, "%.2f", minuteRate)} ₺/dk",
                    resultFormatted = "-${TimeUtils.formatCurrency(lateArrivalDeduction)}",
                    isPositive = false
                )
            )
        }

        // Early Leave
        if (input.totalEarlyMinutes > 0 && input.deductEarlyLeaves) {
            formulas.add(
                PayrollFormulaItem(
                    title = "Erken Çıkış Kesintisi",
                    description = "Mesai bitiminden önce çıkılan toplam ${TimeUtils.formatMinutesToHours(input.totalEarlyMinutes)} süre",
                    formula = "${input.totalEarlyMinutes} dk × ${String.format(Locale.US, "%.2f", minuteRate)} ₺/dk",
                    resultFormatted = "-${TimeUtils.formatCurrency(earlyLeaveDeduction)}",
                    isPositive = false
                )
            )
        }

        // Overtime
        if (input.totalOvertimeMinutes > 0) {
            formulas.add(
                PayrollFormulaItem(
                    title = "Fazla Mesai Kazancı",
                    description = "Normal vardiya dışı yapılan ${TimeUtils.formatMinutesToHours(input.totalOvertimeMinutes)} çalışma (${input.overtimeMultiplier}x Çarpan)",
                    formula = "${String.format(Locale.US, "%.2f", overtimeHours)} saat × ${TimeUtils.formatCurrency(hourlyRate)} × ${input.overtimeMultiplier}",
                    resultFormatted = "+${TimeUtils.formatCurrency(overtimeEarnings)}",
                    isPositive = true
                )
            )
        }

        // Official Holiday Work Extra Pay (İş Kanunu md.47)
        if (holidayDays > 0.0) {
            val holidayDaysText = if (holidayDays % 1.0 == 0.0) "${holidayDays.toInt()}" else String.format(Locale("tr", "TR"), "%.1f", holidayDays)
            formulas.add(
                PayrollFormulaItem(
                    title = "Resmi Tatil Çalışma Ek Ücreti",
                    description = if (input.payExtraForHolidayWork) {
                        "İş Kanunu md.47 uyarınca resmi tatilde çalışılan $holidayDaysText gün için +1 günlük ek yevmiye"
                    } else {
                        "Resmi tatil çalışması ($holidayDaysText gün) — Ek ücret ayarı kapalı"
                    },
                    formula = if (input.payExtraForHolidayWork) {
                        "$holidayDaysText gün × ${TimeUtils.formatCurrency(dailyRate)}"
                    } else {
                        "Şirket ayarlarında ek ödeme kapalı"
                    },
                    resultFormatted = "+${TimeUtils.formatCurrency(holidayExtraPay)}",
                    isPositive = if (holidayExtraPay > 0) true else null
                )
            )
        }

        // Bonuses
        if (bonusAdditions > 0) {
            formulas.add(
                PayrollFormulaItem(
                    title = "Prim ve İkramiye Ekleri",
                    description = "Dönem içinde tanımlanan performans ve ek ödemeler",
                    formula = "Tanımlı Prim / İkramiye Kayıtları Toplamı",
                    resultFormatted = "+${TimeUtils.formatCurrency(bonusAdditions)}",
                    isPositive = true
                )
            )
        }

        // Advances
        if (advancesDeduction > 0) {
            formulas.add(
                PayrollFormulaItem(
                    title = "Mahsup Edilen Avans",
                    description = "Dönem içinde personele elden/bankadan ödenen avans mahsubu",
                    formula = "Kayıtlı Maaş Avansları Toplamı",
                    resultFormatted = "-${TimeUtils.formatCurrency(advancesDeduction)}",
                    isPositive = false
                )
            )
        }

        // Penalties
        if (penaltiesDeduction > 0) {
            formulas.add(
                PayrollFormulaItem(
                    title = "Diğer Kesintiler / Cezalar",
                    description = "Hasar, fire veya idari kesintiler",
                    formula = "Kayıtlı Kesinti Kalemleri Toplamı",
                    resultFormatted = "-${TimeUtils.formatCurrency(penaltiesDeduction)}",
                    isPositive = false
                )
            )
        }

        // Final Net Summary Step
        formulas.add(
            PayrollFormulaItem(
                title = "Net Ödenecek Maaş",
                description = "Brüt Hak Ediş + Mesai + Resmi Tatil Ek + Primler - Devamsızlık ve Avans Kesintileri",
                formula = "${TimeUtils.formatCurrency(grossBasis)} - ${TimeUtils.formatCurrency(attendanceDeductionsTotal)} + ${TimeUtils.formatCurrency(overtimeEarnings)} + ${TimeUtils.formatCurrency(holidayExtraPay)} + ${TimeUtils.formatCurrency(bonusAdditions)} - ${TimeUtils.formatCurrency(advancesDeduction + penaltiesDeduction)}",
                resultFormatted = TimeUtils.formatCurrency(netPayable),
                isPositive = true
            )
        )

        val rawResult = SalaryCalculationResult(
            baseSalary = baseSalary,
            dailyRate = dailyRate,
            hourlyRate = hourlyRate,
            minuteRate = minuteRate,
            standardWorkDays = standardDays,
            workedDays = input.daysPresent,
            absentDays = input.daysAbsent,
            unpaidLeaveDays = input.daysLeaveUnpaid,
            paidLeaveDays = input.daysLeavePaid,
            sickReportDays = input.daysSickReport,
            totalLateMinutes = input.totalLateMinutes,
            totalEarlyMinutes = input.totalEarlyMinutes,
            totalOvertimeMinutes = input.totalOvertimeMinutes,
            absenteeismDeduction = absenteeismDeduction,
            unpaidLeaveDeduction = unpaidLeaveDeduction,
            lateArrivalDeduction = lateArrivalDeduction,
            earlyLeaveDeduction = earlyLeaveDeduction,
            totalDeductions = totalDeductions,
            overtimeEarnings = overtimeEarnings,
            advancesDeduction = advancesDeduction,
            bonusAdditions = bonusAdditions,
            netPayableSalary = netPayable,
            expectedHours = expectedMonthlyHours,
            actualTrackedHours = actualWorkedHours,
            overtimeHours = overtimeHours,
            penaltiesDeduction = penaltiesDeduction,
            holidayWorkedDays = holidayDays,
            holidayExtraPay = holidayExtraPay,
            calculationFormulas = formulas.map { "${it.title}: ${it.formula} -> ${it.resultFormatted}" }
        )

        return PayrollDetailedReport(
            baseSalary = baseSalary,
            salaryType = input.salaryType,
            standardWorkDays = standardDays,
            dailyStandardHours = dailyStandardHours,
            dailyRate = dailyRate,
            hourlyRate = hourlyRate,
            minuteRate = minuteRate,
            expectedMonthlyHours = expectedMonthlyHours,
            actualWorkedHours = actualWorkedHours,
            regularTrackedHours = regularTrackedHours,
            lostHours = lostHours,
            overtimeHours = overtimeHours,
            workedDays = input.daysPresent,
            absentDays = input.daysAbsent,
            unpaidLeaveDays = input.daysLeaveUnpaid,
            paidLeaveDays = input.daysLeavePaid,
            sickReportDays = input.daysSickReport,
            totalLateMinutes = input.totalLateMinutes,
            totalEarlyMinutes = input.totalEarlyMinutes,
            totalOvertimeMinutes = input.totalOvertimeMinutes,
            grossBasis = grossBasis,
            absenteeismDeduction = absenteeismDeduction,
            unpaidLeaveDeduction = unpaidLeaveDeduction,
            lateArrivalDeduction = lateArrivalDeduction,
            earlyLeaveDeduction = earlyLeaveDeduction,
            attendanceDeductionsTotal = attendanceDeductionsTotal,
            overtimeEarnings = overtimeEarnings,
            holidayWorkedDays = holidayDays,
            holidayExtraPay = holidayExtraPay,
            bonusAdditions = bonusAdditions,
            advancesDeduction = advancesDeduction,
            penaltiesDeduction = penaltiesDeduction,
            totalDeductions = totalDeductions,
            netPayableSalary = netPayable,
            formulaSteps = formulas,
            rawResult = rawResult
        )
    }

    /**
     * Live simulator function for custom what-if payroll analysis.
     */
    fun simulate(
        baseSalary: Double,
        salaryType: SalaryType = SalaryType.MONTHLY,
        standardDays: Int = 26,
        dailyHours: Double = 8.0,
        workedDays: Int = 26,
        overtimeHours: Double = 0.0,
        lateMinutes: Int = 0,
        earlyMinutes: Int = 0,
        absentDays: Int = 0,
        unpaidLeaveDays: Int = 0,
        paidLeaveDays: Int = 0,
        advances: Double = 0.0,
        bonuses: Double = 0.0,
        penalties: Double = 0.0,
        deductLate: Boolean = true,
        deductEarly: Boolean = true,
        overtimeMultiplier: Double = 1.5,
        holidayWorkedDays: Double = 0.0,
        payExtraForHolidayWork: Boolean = true
    ): PayrollDetailedReport {
        val dummyEmployee = EmployeeEntity(
            id = 0,
            fullName = "Simülasyon Personeli",
            department = "Genel",
            roleTitle = "Personel",
            baseSalary = baseSalary,
            salaryType = salaryType
        )

        val adjustments = mutableListOf<SalaryAdjustmentEntity>()
        if (advances > 0) {
            adjustments.add(
                SalaryAdjustmentEntity(
                    id = 1,
                    employeeId = 0,
                    yearMonth = "2026-08",
                    type = AdjustmentType.ADVANCE,
                    amount = advances,
                    note = "Simülasyon Avansı"
                )
            )
        }
        if (bonuses > 0) {
            adjustments.add(
                SalaryAdjustmentEntity(
                    id = 2,
                    employeeId = 0,
                    yearMonth = "2026-08",
                    type = AdjustmentType.BONUS,
                    amount = bonuses,
                    note = "Simülasyon Primi"
                )
            )
        }
        if (penalties > 0) {
            adjustments.add(
                SalaryAdjustmentEntity(
                    id = 3,
                    employeeId = 0,
                    yearMonth = "2026-08",
                    type = AdjustmentType.PENALTY,
                    amount = penalties,
                    note = "Simülasyon Kesintisi"
                )
            )
        }

        val input = PayrollInput(
            employee = dummyEmployee,
            baseSalary = baseSalary,
            salaryType = salaryType,
            standardWorkDays = standardDays,
            dailyStandardHours = dailyHours,
            overtimeMultiplier = overtimeMultiplier,
            deductLateArrivals = deductLate,
            deductEarlyLeaves = deductEarly,
            daysPresent = workedDays,
            daysAbsent = absentDays,
            daysLeavePaid = paidLeaveDays,
            daysLeaveUnpaid = unpaidLeaveDays,
            daysSickReport = 0,
            totalLateMinutes = lateMinutes,
            totalEarlyMinutes = earlyMinutes,
            totalOvertimeMinutes = (overtimeHours * 60).toInt(),
            holidayWorkedDays = holidayWorkedDays,
            payExtraForHolidayWork = payExtraForHolidayWork,
            adjustments = adjustments
        )

        return calculateDetailed(input)
    }
}

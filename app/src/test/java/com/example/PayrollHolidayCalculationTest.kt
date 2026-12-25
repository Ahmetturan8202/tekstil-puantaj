package com.example

import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.EmployeeEntity
import com.example.data.model.SalaryType
import com.example.util.PayrollCalculator
import com.example.util.TurkishHolidays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PayrollHolidayCalculationTest {

    private val testEmployee = EmployeeEntity(
        id = 1L,
        fullName = "Ahmet Yılmaz",
        department = "Dikiş Hattı",
        roleTitle = "Makineci",
        baseSalary = 26000.0,
        salaryType = SalaryType.MONTHLY
    )

    @Test
    fun holidayWorkExtraPay_enabled_addsFullAndHalfDayDailyRates() {
        // 26.000 TL / 26 iş günü = 1.000 TL günlük ücret
        // 1 tam resmi tatil + 1 arife yarım gün çalışma = 1.5 gün ek ücret = +1.500 TL
        val report = PayrollCalculator.calculateDetailed(
            PayrollCalculator.PayrollInput(
                employee = testEmployee,
                standardWorkDays = 26,
                daysPresent = 26,
                daysAbsent = 0,
                holidayWorkedDays = 1.5,
                payExtraForHolidayWork = true
            )
        )

        assertEquals(1000.0, report.dailyRate, 0.001)
        assertEquals(1.5, report.holidayWorkedDays, 0.001)
        assertEquals(1500.0, report.holidayExtraPay, 0.001)
        assertEquals(27500.0, report.netPayableSalary, 0.001)
        assertTrue(report.formulaSteps.any { it.title == "Resmi Tatil Çalışma Ek Ücreti" })
    }

    @Test
    fun holidayWorkExtraPay_disabled_paysZeroExtraHolidayWage() {
        val result = PayrollCalculator.calculate(
            PayrollCalculator.PayrollInput(
                employee = testEmployee,
                standardWorkDays = 26,
                daysPresent = 26,
                holidayWorkedDays = 2.0,
                payExtraForHolidayWork = false
            )
        )

        assertEquals(0.0, result.holidayExtraPay, 0.001)
        assertEquals(26000.0, result.netPayableSalary, 0.001)
    }

    @Test
    fun unworkedOfficialHoliday_countsAsPaidLeave_notAbsenteeism() {
        // Repository puantaj aggregation kuralını yansıtan doğrulama:
        // Resmi tatilde çalışılmayan (ABSENT/LEAVE_UNPAID) gün devamsızlık yerine ücretli izin sayılır.
        val monthAttendances = listOf(
            AttendanceEntity(employeeId = 1L, date = "2026-04-22", status = AttendanceStatus.PRESENT),
            AttendanceEntity(employeeId = 1L, date = "2026-04-23", status = AttendanceStatus.ABSENT), // 23 Nisan
            AttendanceEntity(employeeId = 1L, date = "2026-04-24", status = AttendanceStatus.ABSENT)  // Normal iş günü
        )

        var daysPresent = 0
        var daysAbsent = 0
        var daysLeavePaid = 0
        var holidayWorkedDays = 0.0

        monthAttendances.forEach { att ->
            val holiday = TurkishHolidays.getHoliday(att.date)
            when (att.status) {
                AttendanceStatus.PRESENT -> {
                    daysPresent++
                    if (holiday != null) holidayWorkedDays += holiday.dayWeight
                }
                AttendanceStatus.ABSENT -> {
                    if (holiday != null) daysLeavePaid++ else daysAbsent++
                }
                else -> {}
            }
        }

        assertEquals(1, daysPresent)
        assertEquals(1, daysLeavePaid)
        assertEquals(1, daysAbsent)
        assertEquals(0.0, holidayWorkedDays, 0.001)

        val salary = PayrollCalculator.calculate(
            PayrollCalculator.PayrollInput(
                employee = testEmployee,
                standardWorkDays = 26,
                daysPresent = daysPresent,
                daysAbsent = daysAbsent,
                daysLeavePaid = daysLeavePaid,
                holidayWorkedDays = holidayWorkedDays,
                payExtraForHolidayWork = true
            )
        )

        // Yalnızca normal iş günü (24 Nisan) için 1 günlük (1.000 TL) kesinti yapılır, 23 Nisan kesilmez
        assertEquals(1000.0, salary.absenteeismDeduction, 0.001)
        assertEquals(25000.0, salary.netPayableSalary, 0.001)
    }
}

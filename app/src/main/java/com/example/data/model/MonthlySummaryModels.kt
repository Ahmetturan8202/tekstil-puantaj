package com.example.data.model

data class SalaryCalculationResult(
    val baseSalary: Double,
    val dailyRate: Double,
    val hourlyRate: Double,
    val minuteRate: Double,
    val standardWorkDays: Int,
    val workedDays: Int,
    val absentDays: Int,
    val unpaidLeaveDays: Int,
    val paidLeaveDays: Int,
    val sickReportDays: Int,
    val totalLateMinutes: Int,
    val totalEarlyMinutes: Int,
    val totalOvertimeMinutes: Int,
    val absenteeismDeduction: Double,
    val unpaidLeaveDeduction: Double,
    val lateArrivalDeduction: Double,
    val earlyLeaveDeduction: Double,
    val totalDeductions: Double,
    val overtimeEarnings: Double,
    val advancesDeduction: Double,
    val bonusAdditions: Double,
    val netPayableSalary: Double,
    val expectedHours: Double = 0.0,
    val actualTrackedHours: Double = 0.0,
    val overtimeHours: Double = 0.0,
    val penaltiesDeduction: Double = 0.0,
    val holidayWorkedDays: Double = 0.0,
    val holidayExtraPay: Double = 0.0,
    val calculationFormulas: List<String> = emptyList()
) {
    val baseSalaryEarned: Double
        get() = (baseSalary - absenteeismDeduction - unpaidLeaveDeduction - lateArrivalDeduction - earlyLeaveDeduction).coerceAtLeast(0.0)

    val penaltyDeductions: Double
        get() = penaltiesDeduction
}

data class MonthlyEmployeeSummary(
    val employee: EmployeeEntity,
    val totalExpectedWorkDays: Int,
    val daysPresent: Int,
    val daysAbsent: Int,
    val daysLate: Int,
    val totalLateMinutes: Int,
    val daysEarlyLeave: Int,
    val totalEarlyMinutes: Int,
    val daysLeavePaid: Int,
    val daysLeaveUnpaid: Int,
    val daysSickReport: Int,
    val totalOvertimeMinutes: Int,
    val attendanceMap: Map<String, AttendanceEntity>, // date -> entity
    val adjustments: List<SalaryAdjustmentEntity>,
    val salaryCalculation: SalaryCalculationResult,
    val isSalaryPaid: Boolean = false,
    val salaryPaymentRecord: SalaryPaymentRecordEntity? = null,
    val holidayWorkedDays: Double = 0.0
)

data class DailyAttendanceItem(
    val employee: EmployeeEntity,
    val attendance: AttendanceEntity?
)

data class DayOfWeekAbsenteeismStat(
    val dayOfWeek: Int, // 1=Monday ... 7=Sunday
    val dayName: String, // "Pazartesi"
    val shortName: String, // "Pzt"
    val absentCount: Int,
    val lateCount: Int,
    val earlyLeaveCount: Int,
    val percentageOfTotalAbsents: Float,
    val isPeakDay: Boolean = false
)

data class DailyAttendanceTrend(
    val date: String, // YYYY-MM-DD
    val dayOfMonth: Int,
    val dayName: String,
    val isWorkDay: Boolean,
    val totalEmployees: Int,
    val presentCount: Int,
    val absentCount: Int,
    val lateCount: Int,
    val earlyCount: Int,
    val attendanceRate: Float
)

data class MonthlySalaryOverview(
    val totalBasePayroll: Double = 0.0,
    val totalNetPayable: Double = 0.0,
    val totalAbsenteeismDeductions: Double = 0.0,
    val totalLateEarlyDeductions: Double = 0.0,
    val totalOvertimeEarnings: Double = 0.0,
    val totalHolidayExtraPay: Double = 0.0,
    val totalAdvancesPaid: Double = 0.0,
    val totalBonusAdditions: Double = 0.0,
    val departmentSalaryMap: Map<String, Double> = emptyMap()
)

data class DashboardStatistics(
    val totalEmployees: Int = 0,
    val presentCount: Int = 0,
    val absentCount: Int = 0,
    val lateCount: Int = 0,
    val earlyLeaveCount: Int = 0,
    val onLeaveCount: Int = 0,
    val attendanceRate: Float = 0f,
    val monthlyAbsenteeismRate: Float = 0f,
    val totalMonthlyLateMinutes: Int = 0,
    val totalMonthlyEarlyMinutes: Int = 0,
    val totalMonthlyOvertimeMinutes: Int = 0,
    val totalMonthlyAbsentDays: Int = 0,
    val totalMonthlyLateCount: Int = 0,
    val totalMonthlyEarlyCount: Int = 0,
    val peakAbsentDayName: String = "",
    val topAbsentEmployees: List<Pair<EmployeeEntity, Int>> = emptyList(),
    val topLateEmployees: List<Pair<EmployeeEntity, Int>> = emptyList(),
    val topEarlyEmployees: List<Pair<EmployeeEntity, Int>> = emptyList(),
    val departmentAttendanceMap: Map<String, Float> = emptyMap(),
    val dayOfWeekAbsenteeism: List<DayOfWeekAbsenteeismStat> = emptyList(),
    val dailyTrends: List<DailyAttendanceTrend> = emptyList(),
    val salaryOverview: MonthlySalaryOverview = MonthlySalaryOverview()
)

package com.example.data.repository

import androidx.room.withTransaction
import com.example.data.local.AppDatabase
import com.example.data.model.AdjustmentType
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuditLogEntity
import com.example.data.model.BatchOutputEntity
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.DailyAttendanceTrend
import com.example.data.model.DashboardStatistics
import com.example.data.model.DayOfWeekAbsenteeismStat
import com.example.data.model.EmployeeEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.IncomeEntity
import com.example.data.model.JobBatchEntity
import com.example.data.model.JobBatchWithProgress
import com.example.data.model.MonthlyEmployeeSummary
import com.example.data.model.MonthlyFinancialSummary
import com.example.data.model.MonthlySalaryOverview
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.ProfitComparisonAnalysis
import com.example.data.model.ReferralActionResult
import com.example.data.model.ReferralFriendEntity
import com.example.data.model.ReferralProfileEntity
import com.example.data.model.SalaryAdjustmentEntity
import com.example.data.model.SalaryCalculationResult
import com.example.data.model.SalaryPaymentRecordEntity
import com.example.data.model.SalaryType
import com.example.data.model.TrendDirection
import com.example.data.model.UserAccountEntity
import com.example.util.BackupPayload
import com.example.util.PayrollCalculator
import com.example.util.TimeUtils
import com.example.util.TrialManager
import com.example.util.TurkishHolidays
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

class AttendanceRepository(private val database: AppDatabase) {
    private val employeeDao = database.employeeDao()
    private val attendanceDao = database.attendanceDao()
    private val settingsDao = database.settingsDao()
    private val salaryAdjustmentDao = database.salaryAdjustmentDao()
    private val jobBatchDao = database.jobBatchDao()
    private val batchOutputDao = database.batchOutputDao()
    private val expenseDao = database.expenseDao()
    private val incomeDao = database.incomeDao()
    private val salaryPaymentRecordDao = database.salaryPaymentRecordDao()
    private val referralDao = database.referralDao()
    private val auditLogDao = database.auditLogDao()
    val trialManager = TrialManager()

    val activeEmployees: Flow<List<EmployeeEntity>> = employeeDao.getActiveEmployees()
    val allEmployees: Flow<List<EmployeeEntity>> = employeeDao.getAllEmployees()
    val companySettings: Flow<CompanySettingsEntity?> = settingsDao.getSettings()
    val userAccount: Flow<UserAccountEntity?> = database.userAccountDao().getUserAccount()
    val paymentTransactions: Flow<List<PaymentTransactionEntity>> = database.paymentTransactionDao().getAllTransactions()
    val referralProfile: Flow<ReferralProfileEntity?> = referralDao.getReferralProfile()
    val referralFriends: Flow<List<ReferralFriendEntity>> = referralDao.getAllReferralFriends()
    val allAuditLogs: Flow<List<AuditLogEntity>> = auditLogDao.getAllLogs()
    val recentAuditLogs: Flow<List<AuditLogEntity>> = auditLogDao.getRecentLogs(200)

    // --- Production Batches & Output Flows ---
    val allBatches: Flow<List<JobBatchEntity>> = jobBatchDao.getAllBatches()
    val activeBatches: Flow<List<JobBatchEntity>> = jobBatchDao.getActiveBatches()
    val allOutputs: Flow<List<BatchOutputEntity>> = batchOutputDao.getAllOutputs()
    val allExpenses: Flow<List<ExpenseEntity>> = expenseDao.getAllExpenses()
    val allIncomes: Flow<List<IncomeEntity>> = incomeDao.getAllIncomes()

    // Batches with calculated production progress and payment collection
    val batchesWithProgress: Flow<List<JobBatchWithProgress>> = combine(
        jobBatchDao.getAllBatches(),
        batchOutputDao.getAllOutputs(),
        incomeDao.getAllIncomes()
    ) { batches, outputs, incomes ->
        val outputGroupMap = outputs.groupBy { it.batchId }
        val incomeGroupMap = incomes.mapNotNull { inc -> inc.batchId?.let { it to inc } }
            .groupBy({ it.first }, { it.second })
        batches.map { batch ->
            JobBatchWithProgress(
                batch = batch,
                outputs = outputGroupMap[batch.id] ?: emptyList(),
                payments = incomeGroupMap[batch.id] ?: emptyList()
            )
        }
    }

    suspend fun insertBatch(batch: JobBatchEntity): Long = jobBatchDao.insertBatch(batch)
    suspend fun updateBatch(batch: JobBatchEntity) = jobBatchDao.updateBatch(batch)
    suspend fun deleteBatch(batch: JobBatchEntity) = jobBatchDao.deleteBatch(batch)
    suspend fun deleteBatchById(id: Long) = jobBatchDao.deleteBatchById(id)

    suspend fun insertOutput(output: BatchOutputEntity): Long = batchOutputDao.insertOutput(output)
    suspend fun updateOutput(output: BatchOutputEntity) = batchOutputDao.updateOutput(output)
    suspend fun deleteOutput(output: BatchOutputEntity) = batchOutputDao.deleteOutput(output)
    suspend fun deleteOutputById(id: Long) = batchOutputDao.deleteOutputById(id)

    fun getOutputsForBatch(batchId: Long): Flow<List<BatchOutputEntity>> = batchOutputDao.getOutputsForBatch(batchId)

    // --- Expenses Methods ---
    fun getExpensesForMonth(yearMonth: String): Flow<List<ExpenseEntity>> = expenseDao.getExpensesForMonth(yearMonth)
    suspend fun insertExpense(expense: ExpenseEntity): Long = expenseDao.insertExpense(expense)
    suspend fun updateExpense(expense: ExpenseEntity) = expenseDao.updateExpense(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.deleteExpense(expense)
    suspend fun deleteExpenseById(id: Long) = expenseDao.deleteExpenseById(id)
    suspend fun getRecurringExpenses(): List<ExpenseEntity> = expenseDao.getRecurringExpensesDirect()

    /**
     * Tekrarlayan Gider Mantığı:
     * 'Her Ay Tekrarla' seçilen giderler (Kira, Elektrik, İnternet vs.), yeni aya geçildiğinde
     * otomatik olarak o ayın gider listesine eklenir.
     */
    suspend fun processRecurringExpensesForMonth(targetYearMonth: String, triggeredBy: String = "Sistem (Otomatik)"): List<ExpenseEntity> {
        val recurring = expenseDao.getRecurringExpensesDirect()
        if (recurring.isEmpty()) return emptyList()

        val existingThisMonth = expenseDao.getExpensesForMonthDirect(targetYearMonth)
        val addedList = mutableListOf<ExpenseEntity>()

        for (rec in recurring) {
            val alreadyExists = existingThisMonth.any { 
                it.title.trim().equals(rec.title.trim(), ignoreCase = true)
            }
            if (!alreadyExists) {
                val newExpense = ExpenseEntity(
                    title = rec.title,
                    category = rec.category,
                    amount = rec.amount,
                    date = "$targetYearMonth-01",
                    yearMonth = targetYearMonth,
                    isRecurring = true,
                    note = rec.note ?: "Her ay otomatik tekrarlayan sabit gider",
                    workshopId = rec.workshopId,
                    createdBy = triggeredBy
                )
                val newId = expenseDao.insertExpense(newExpense)
                val inserted = newExpense.copy(id = newId)
                addedList.add(inserted)

                // Audit log kaydet
                insertAuditLog(
                    AuditLogEntity(
                        userName = triggeredBy,
                        userRole = "Sistem",
                        actionType = "OTOMATİK_GİDER",
                        description = "$triggeredBy - Otomatik Tekrarlayan Gider Eklendi: ${rec.title} (${String.format(Locale("tr", "TR"), "%,.0f ₺", rec.amount)})",
                        targetItem = "Gider",
                        workshopId = rec.workshopId
                    )
                )
            }
        }
        return addedList
    }

    // --- Audit Log Methods ---
    fun getLogsForWorkshop(workshopId: String): Flow<List<AuditLogEntity>> = auditLogDao.getLogsForWorkshop(workshopId)
    suspend fun insertAuditLog(log: AuditLogEntity): Long = auditLogDao.insertLog(log)
    suspend fun getAllLogsDirect(): List<AuditLogEntity> = auditLogDao.getAllLogsDirect()
    suspend fun clearAllAuditLogs() = auditLogDao.clearAllLogs()

    // --- Incomes Methods ---
    fun getIncomesForMonth(yearMonth: String): Flow<List<IncomeEntity>> = incomeDao.getIncomesForMonth(yearMonth)
    fun getIncomesForBatch(batchId: Long): Flow<List<IncomeEntity>> = incomeDao.getIncomesForBatch(batchId)
    suspend fun insertIncome(income: IncomeEntity): Long = incomeDao.insertIncome(income)
    suspend fun updateIncome(income: IncomeEntity) = incomeDao.updateIncome(income)
    suspend fun deleteIncome(income: IncomeEntity) = incomeDao.deleteIncome(income)
    suspend fun deleteIncomeById(id: Long) = incomeDao.deleteIncomeById(id)

    // --- Salary Payment Actions ---
    fun getSalaryPaymentRecordsForMonth(yearMonth: String): Flow<List<SalaryPaymentRecordEntity>> =
        salaryPaymentRecordDao.getPaymentRecordsForMonth(yearMonth)

    suspend fun markSalaryPaid(
        employee: EmployeeEntity,
        yearMonth: String,
        amount: Double,
        paymentDate: String = TimeUtils.getTodayDateString(),
        paymentMethod: String = "Banka / Havale",
        note: String? = null
    ): Long {
        // 1. Giderler tablosuna otomatik gider olarak kaydet
        val monthDisplay = TimeUtils.formatYearMonthToDisplay(yearMonth)
        val expenseId = expenseDao.insertExpense(
            ExpenseEntity(
                title = "Maaş: ${employee.fullName}",
                category = "Personel Maaşı",
                amount = amount,
                date = paymentDate,
                yearMonth = yearMonth,
                note = note ?: "$monthDisplay dönemi net maaş ödemesi ($paymentMethod)"
            )
        )

        // 2. Maaş ödeme kaydını oluştur/güncelle
        val paymentRecord = SalaryPaymentRecordEntity(
            employeeId = employee.id,
            yearMonth = yearMonth,
            isPaid = true,
            paidAmount = amount,
            paymentDate = paymentDate,
            paymentMethod = paymentMethod,
            expenseId = expenseId,
            note = note
        )
        return salaryPaymentRecordDao.insertOrUpdate(paymentRecord)
    }

    suspend fun markSalaryUnpaid(employeeId: Long, yearMonth: String) {
        val existingRecord = salaryPaymentRecordDao.getPaymentRecord(employeeId, yearMonth)
        if (existingRecord != null) {
            // İlgili gider kaydı varsa sil
            existingRecord.expenseId?.let { expId ->
                expenseDao.deleteExpenseById(expId)
            }
            salaryPaymentRecordDao.deleteByEmployeeAndMonth(employeeId, yearMonth)
        }
    }

    suspend fun markAllSalariesPaidForMonth(
        summaries: List<MonthlyEmployeeSummary>,
        yearMonth: String,
        paymentDate: String = TimeUtils.getTodayDateString(),
        paymentMethod: String = "Banka / Havale"
    ) {
        summaries.filter { !it.isSalaryPaid && it.salaryCalculation.netPayableSalary > 0 }.forEach { summary ->
            markSalaryPaid(
                employee = summary.employee,
                yearMonth = yearMonth,
                amount = summary.salaryCalculation.netPayableSalary,
                paymentDate = paymentDate,
                paymentMethod = paymentMethod,
                note = "${TimeUtils.formatYearMonthToDisplay(yearMonth)} dönemi toplu maaş ödemesi"
            )
        }
    }

    // --- Monthly Financial & Net Profit Calculations ---
    fun getMonthlyFinancialSummary(yearMonth: String): Flow<MonthlyFinancialSummary> {
        return combine(
            batchOutputDao.getOutputsForMonth(yearMonth),
            jobBatchDao.getAllBatches(),
            expenseDao.getExpensesForMonth(yearMonth),
            incomeDao.getIncomesForMonth(yearMonth),
            getMonthlySummaries(yearMonth)
        ) { outputsThisMonth, allBatchesList, expensesThisMonth, incomesThisMonth, payrollSummaries ->
            val batchMap = allBatchesList.associateBy { it.id }

            // 1. Total Fason Production Revenue for this month (accrued: quantity produced * unit price)
            var totalProductionRevenue = 0.0
            var totalPieces = 0
            outputsThisMonth.forEach { output ->
                val batch = batchMap[output.batchId]
                if (batch != null) {
                    totalProductionRevenue += output.quantity * batch.unitPrice
                    totalPieces += output.quantity
                }
            }

            // 2. Incomes Breakdown (Actual Cash / Received Income this month)
            val totalCashIncome = incomesThisMonth.sumOf { it.amount }
            val batchCollectedIncome = incomesThisMonth.filter { it.batchId != null }.sumOf { it.amount }
            val otherIncome = incomesThisMonth.filter { it.batchId == null }.sumOf { it.amount }
            val incomeCategoryMap = incomesThisMonth.groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { it.amount } }

            // 3. Factory / Workshop Operating Expenses (including direct recorded expenses)
            val totalExpenses = expensesThisMonth.sumOf { it.amount }
            val expenseMap = expensesThisMonth.groupBy { it.category }
                .mapValues { (_, list) -> list.sumOf { it.amount } }

            // 4. Employee Payroll Cost (Accrued from Puantaj)
            val totalPayroll = payrollSummaries.sumOf { it.salaryCalculation.netPayableSalary }

            // 5. Total Effective Income & Outflow & Net Profit
            // Total Effective Income: max of actual cash income or earned production revenue + other income
            val effectiveRevenue = if (totalCashIncome > 0.0) totalCashIncome else (totalProductionRevenue + otherIncome)
            // Ödenmiş maaşlar zaten gider kaydı olarak eklenir; henüz ödenmemiş (tahakkuk eden)
            // maaşlar da kârdan düşülmeli, yoksa ay ortasında "Toplam Gider 0" görünüyordu.
            val accruedUnpaidPayroll = payrollSummaries.filter { !it.isSalaryPaid }.sumOf { it.salaryCalculation.netPayableSalary }
            val totalAllExpenses = totalExpenses + accruedUnpaidPayroll
            val netProfit = effectiveRevenue - totalAllExpenses

            val margin = if (effectiveRevenue > 0.0) (netProfit / effectiveRevenue) * 100.0 else 0.0

            val activeCount = allBatchesList.count { it.status == "ACTIVE" }
            val completedCount = allBatchesList.count { it.status == "COMPLETED" }

            MonthlyFinancialSummary(
                yearMonth = yearMonth,
                totalProductionRevenue = totalProductionRevenue,
                totalFactoryExpenses = totalExpenses,
                totalPayrollExpense = totalPayroll,
                totalAllExpenses = totalAllExpenses,
                netProfit = netProfit,
                profitMarginPercentage = margin,
                totalPiecesProducedThisMonth = totalPieces,
                activeBatchesCount = activeCount,
                completedBatchesCount = completedCount,
                expenseBreakdownByCategory = expenseMap,
                totalCollectedIncome = batchCollectedIncome,
                totalOtherIncome = otherIncome,
                totalCashIncome = totalCashIncome,
                incomeBreakdownByCategory = incomeCategoryMap
            )
        }
    }

    // --- Comparative Profit Analytics (Geçen aya ve ortalamaya göre kıyaslama) ---
    fun getProfitComparisonAnalysis(yearMonth: String): Flow<ProfitComparisonAnalysis> {
        val prevYearMonth = getPreviousYearMonth(yearMonth)

        return combine(
            getMonthlyFinancialSummary(yearMonth),
            getMonthlyFinancialSummary(prevYearMonth),
            expenseDao.getAllExpenses(),
            batchOutputDao.getAllOutputs(),
            jobBatchDao.getAllBatches()
        ) { currentSummary, prevSummary, allExpensesList, allOutputsList, allBatchesList ->
            val curProfit = currentSummary.netProfit
            val prevProfit = prevSummary.netProfit

            // Calculate profit change compared to previous month
            val profitChangeAmount = curProfit - prevProfit
            val profitChangePercentage = if (abs(prevProfit) > 0.01) {
                ((curProfit - prevProfit) / abs(prevProfit)) * 100.0
            } else null

            // Calculate historical average across distinct recorded months
            val distinctExpenseMonths = allExpensesList.map { it.yearMonth }.toSet()
            val distinctOutputMonths = allOutputsList.map { it.outputDate.take(7) }.toSet()
            val allDistinctMonths = (distinctExpenseMonths + distinctOutputMonths + setOf(yearMonth, prevYearMonth)).filter { it.isNotBlank() }

            val batchMap = allBatchesList.associateBy { it.id }
            val historicalProfits = allDistinctMonths.map { m ->
                val monthOutputs = allOutputsList.filter { it.outputDate.startsWith(m) }
                val monthExpenses = allExpensesList.filter { it.yearMonth == m }
                val mRev = monthOutputs.sumOf { (batchMap[it.batchId]?.unitPrice ?: 0.0) * it.quantity }
                val mExp = monthExpenses.sumOf { it.amount }
                // Approximate payroll per month if active
                mRev - mExp - (if (m == yearMonth) currentSummary.totalPayrollExpense else prevSummary.totalPayrollExpense)
            }

            val avgProfit = if (historicalProfits.isNotEmpty()) historicalProfits.average() else curProfit
            val comparisonToAvg = if (abs(avgProfit) > 0.01) {
                ((curProfit - avgProfit) / abs(avgProfit)) * 100.0
            } else 0.0

            // Determine trend direction
            val trend = when {
                profitChangePercentage != null && profitChangePercentage >= 15.0 -> TrendDirection.SIGNIFICANT_UP
                profitChangePercentage != null && profitChangePercentage >= 2.0 -> TrendDirection.MODERATE_UP
                profitChangePercentage != null && profitChangePercentage <= -15.0 -> TrendDirection.SIGNIFICANT_DOWN
                profitChangePercentage != null && profitChangePercentage <= -2.0 -> TrendDirection.MODERATE_DOWN
                else -> TrendDirection.STABLE
            }

            // Generate detailed Turkish smart analysis summary
            val formattedCurProfit = String.format(Locale("tr", "TR"), "%,.0f ₺", curProfit)
            val formattedPrevProfit = String.format(Locale("tr", "TR"), "%,.0f ₺", prevProfit)
            val formattedAvgProfit = String.format(Locale("tr", "TR"), "%,.0f ₺", avgProfit)

            val analysisMessage = buildString {
                val trL = Locale("tr", "TR")
                val absCur = String.format(trL, "%,.0f ₺", abs(curProfit))
                if (curProfit < 0) {
                    append("Bu ay $absCur zarardasınız: giderler ve maaşlar, alınan paradan fazla. ")
                } else if (curProfit > 0) {
                    append("Bu ay $formattedCurProfit kâr ettiniz. ")
                } else {
                    append("Bu ay ne kâr ne zarar var. ")
                }
                if (profitChangePercentage != null) {
                    when {
                        curProfit > prevProfit -> append("Geçen aydan ($formattedPrevProfit) daha iyi durumdasınız. ")
                        curProfit < prevProfit -> append("Geçen aydan ($formattedPrevProfit) daha kötü durumdasınız. ")
                        else -> append("Geçen ayla ($formattedPrevProfit) aynı durumdasınız. ")
                    }
                }
                if (curProfit < 0) {
                    append("Alınacak paraları toplamak ve giderleri azaltmak zararı kapatır.")
                }
            }

            ProfitComparisonAnalysis(
                currentMonthProfit = curProfit,
                previousMonthProfit = prevProfit,
                profitChangePercentage = profitChangePercentage,
                profitChangeAmount = profitChangeAmount,
                averageHistoricalProfit = avgProfit,
                comparisonToAveragePercentage = comparisonToAvg,
                analysisSummaryMessage = analysisMessage,
                comparisonTrend = trend
            )
        }
    }

    private fun getPreviousYearMonth(yearMonth: String): String {
        return try {
            val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
            val date = sdf.parse(yearMonth) ?: return yearMonth
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.MONTH, -1)
            sdf.format(cal.time)
        } catch (e: Exception) {
            yearMonth
        }
    }


    suspend fun getUserAccountDirect(): UserAccountEntity? = database.userAccountDao().getUserAccountDirect()

    suspend fun saveUserAccount(account: UserAccountEntity) {
        database.userAccountDao().insertOrUpdateUserAccount(account)
    }

    suspend fun logoutUser() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        database.clearAllTables()
    }

    suspend fun wipeLocalDatabase() = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        database.clearAllTables()
    }

    suspend fun loginWithGoogle(email: String, displayName: String, photoUrl: String? = null, password: String = ""): UserAccountEntity {
        val existing = database.userAccountDao().getUserAccountDirect()
        val now = System.currentTimeMillis()
        val account = if (existing != null && existing.email.equals(email, ignoreCase = true)) {
            existing.copy(
                displayName = displayName.ifBlank { existing.displayName },
                photoUrl = photoUrl ?: existing.photoUrl,
                password = password.ifBlank { existing.password },
                companyName = existing.companyName ?: if (displayName.isNotBlank()) "$displayName Tekstil San. Tic." else "Hilal Tekstil Konfeksiyon Ltd.",
                taxOffice = existing.taxOffice ?: "Merter Vergi Dairesi",
                taxNumber = existing.taxNumber ?: "4820193810"
            )
        } else {
            // First time login for this Google account -> starts 40-day free trial via TrialManager
            val initial = trialManager.createInitialUserTrial(
                email = email,
                displayName = displayName,
                photoUrl = photoUrl,
                trialDays = TrialManager.DEFAULT_TRIAL_DAYS,
                now = now
            )
            initial.copy(
                password = password.trim(),
                companyName = if (displayName.isNotBlank()) "$displayName Tekstil San. Tic." else "Hilal Tekstil Konfeksiyon Ltd.",
                taxOffice = "Merter Vergi Dairesi",
                taxNumber = "4820193810"
            )
        }
        database.userAccountDao().insertOrUpdateUserAccount(account)

        // Populate company settings automatically on login without inserting sample employees
        populateInitialSettingsAndEmployees(displayName, insertSampleEmployees = false)

        return account
    }

    suspend fun registerNewWorkshop(
        companyName: String,
        ownerName: String,
        email: String,
        password: String = "",
        phone: String,
        departments: List<String>,
        workDaysOfWeek: String,
        shiftStartTime: String,
        shiftEndTime: String,
        lunchBreakMinutes: Int,
        gracePeriodMinutes: Int,
        overtimeMultiplier: Double,
        taxOffice: String,
        taxNumber: String,
        billingAddress: String,
        foremanName: String,
        foremanEmail: String,
        foremanPhone: String,
        loadSampleData: Boolean
    ): UserAccountEntity {
        val now = System.currentTimeMillis()
        val userAccount = trialManager.createInitialUserTrial(
            email = email,
            displayName = ownerName,
            photoUrl = null,
            trialDays = TrialManager.DEFAULT_TRIAL_DAYS,
            now = now
        ).copy(
            password = password.trim(),
            companyName = companyName,
            taxOffice = taxOffice.ifBlank { "Merter Vergi Dairesi" },
            taxNumber = taxNumber.ifBlank { "4820193810" },
            billingAddress = billingAddress
        )
        database.userAccountDao().insertOrUpdateUserAccount(userAccount)

        // Save detailed Company Settings
        val settings = CompanySettingsEntity(
            id = 1,
            companyName = companyName,
            workDaysOfWeek = workDaysOfWeek,
            shiftStartTime = shiftStartTime,
            shiftEndTime = shiftEndTime,
            lunchBreakMinutes = lunchBreakMinutes,
            gracePeriodMinutes = gracePeriodMinutes,
            overtimeMultiplier = overtimeMultiplier,
            monthlyStandardWorkDays = if (workDaysOfWeek.contains("6")) 26 else 22,
            deductLateArrivals = true,
            deductEarlyLeaves = true,
            salaryPaymentDay = 5,
            salaryPaymentReminderEnabled = true,
            foremanEmail = foremanEmail,
            foremanName = foremanName,
            foremanPhone = foremanPhone,
            foremanAccessEnabled = foremanEmail.isNotBlank()
        )
        settingsDao.insertSettings(settings)

        if (loadSampleData) {
            populateInitialSettingsAndEmployees(ownerName)
        }

        return userAccount
    }

    /**
     * Automatically populates and ensures company settings, employees and their salaries
     * when a manager logs in with Google.
     */
    suspend fun populateInitialSettingsAndEmployees(displayName: String = "", insertSampleEmployees: Boolean = false) {
        // 1. Ayarlar (Company Settings)
        val currentSettings = settingsDao.getSettingsDirect()
        val defaultCompanyName = if (displayName.isNotBlank()) "$displayName Tekstil Atölyesi" else "Hilal Tekstil Konfeksiyon Ltd."
        if (currentSettings == null) {
            settingsDao.insertSettings(
                CompanySettingsEntity(
                    id = 1,
                    companyName = defaultCompanyName,
                    workDaysOfWeek = "1,2,3,4,5,6", // Pazartesi - Cumartesi
                    shiftStartTime = "08:30",
                    shiftEndTime = "18:30",
                    lunchBreakMinutes = 60,
                    gracePeriodMinutes = 5,
                    overtimeMultiplier = 1.5,
                    monthlyStandardWorkDays = 26,
                    deductLateArrivals = true,
                    deductEarlyLeaves = true
                )
            )
        } else if (currentSettings.companyName.isBlank() || currentSettings.companyName == "My Company") {
            settingsDao.updateSettings(
                currentSettings.copy(companyName = defaultCompanyName)
            )
        }

        // 2. Çalışanlar ve Maaşları (Employees & Base Salaries) - Sadece açıkça istendiğinde yükle
        if (insertSampleEmployees) {
            val activeCount = employeeDao.getActiveCount()
            if (activeCount == 0) {
            val sampleEmployees = listOf(
                EmployeeEntity(
                    fullName = "Ahmet Yılmaz",
                    department = "Dikiş Hattı",
                    roleTitle = "Usta Makineci (Düz Dikiş)",
                    phone = "0532 100 2030",
                    baseSalary = 28500.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2023-03-15",
                    nationalId = "28475910248",
                    sgkEntryDate = "2023-03-15",
                    sgkJobCode = "7531.02",
                    iban = "TR33 0006 1005 1234 5678 9012 01"
                ),
                EmployeeEntity(
                    fullName = "Fatma Demir",
                    department = "Dikiş Hattı",
                    roleTitle = "Overlok Operatörü",
                    phone = "0543 210 4050",
                    baseSalary = 27000.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2023-06-01",
                    nationalId = "19384729104",
                    sgkEntryDate = "2023-06-01",
                    sgkJobCode = "7531.05",
                    iban = "TR56 0001 0023 9876 5432 1098 02"
                ),
                EmployeeEntity(
                    fullName = "Mehmet Kaya",
                    department = "Kesimhane",
                    roleTitle = "Hızar Kesim Ustası",
                    phone = "0555 333 4455",
                    baseSalary = 31000.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2022-09-10",
                    nationalId = "48291038475",
                    sgkEntryDate = "2022-09-10",
                    sgkJobCode = "7533.01",
                    iban = "TR67 0006 2001 4567 8901 2345 03"
                ),
                EmployeeEntity(
                    fullName = "Zeynep Çelik",
                    department = "Ütü & Paket",
                    roleTitle = "Paskaracı / Son Ütücü",
                    phone = "0536 444 5566",
                    baseSalary = 26000.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2024-01-15",
                    nationalId = "37192840592",
                    sgkEntryDate = "2024-01-15",
                    sgkJobCode = "7532.03",
                    iban = "TR12 0001 5001 2345 6789 0123 04"
                ),
                EmployeeEntity(
                    fullName = "Mustafa Şahin",
                    department = "Kalite Kontrol",
                    roleTitle = "Son Kontrol Sorumlusu",
                    phone = "0505 777 8899",
                    baseSalary = 29500.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2022-11-20",
                    nationalId = "59281047381",
                    sgkEntryDate = "2022-11-20",
                    sgkJobCode = "7531.09",
                    iban = "TR89 0006 4000 8765 4321 0987 05"
                ),
                EmployeeEntity(
                    fullName = "Elif Öztürk",
                    department = "Modelhane",
                    roleTitle = "Modelist / Kalıpçı",
                    phone = "0530 999 0011",
                    baseSalary = 36000.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2021-05-04",
                    nationalId = "68291047293",
                    sgkEntryDate = "2021-05-04",
                    sgkJobCode = "7532.01",
                    iban = "TR44 0006 7002 3456 7890 1234 06"
                ),
                EmployeeEntity(
                    fullName = "Hasan Koç",
                    department = "Depo & Sevkiyat",
                    roleTitle = "Kumaş & Aksesuar Depocusu",
                    phone = "0544 888 1234",
                    baseSalary = 26500.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2023-08-12",
                    nationalId = "20485917382",
                    sgkEntryDate = "2023-08-12",
                    sgkJobCode = "4321.01",
                    iban = "TR76 0001 2003 4567 8901 2345 07"
                ),
                EmployeeEntity(
                    fullName = "Ayşe Yıldız",
                    department = "Dikiş Hattı",
                    roleTitle = "Reçme & İlik Düğme",
                    phone = "0538 555 6789",
                    baseSalary = 27500.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2023-10-01",
                    nationalId = "18392048572",
                    sgkEntryDate = "2023-10-01",
                    sgkJobCode = "7531.02",
                    iban = "TR92 0006 2004 5678 9012 3456 08"
                ),
                EmployeeEntity(
                    fullName = "Emre Aydın",
                    department = "Kesimhane",
                    roleTitle = "Pastal Serme ve Çizim",
                    phone = "0535 678 9012",
                    baseSalary = 25500.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2023-12-01",
                    nationalId = "39201948571",
                    sgkEntryDate = "2023-12-01",
                    sgkJobCode = "7533.02",
                    iban = "TR15 0001 2005 6789 0123 4567 09"
                ),
                EmployeeEntity(
                    fullName = "Hatice Doğan",
                    department = "Ütü & Paket",
                    roleTitle = "Paketleme ve Etiketleme",
                    phone = "0542 345 6789",
                    baseSalary = 25000.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2024-02-01",
                    nationalId = "49201847592",
                    sgkEntryDate = "2024-02-01",
                    sgkJobCode = "9321.01",
                    iban = "TR28 0006 2006 7890 1234 5678 10"
                ),
                EmployeeEntity(
                    fullName = "Murat Tekin",
                    department = "Dikiş Hattı",
                    roleTitle = "Bant Şefi / Hat Ustası",
                    phone = "0533 890 1234",
                    baseSalary = 33500.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2022-01-10",
                    nationalId = "59201847563",
                    sgkEntryDate = "2022-01-10",
                    sgkJobCode = "3122.01",
                    iban = "TR61 0001 0007 8901 2345 6789 11"
                ),
                EmployeeEntity(
                    fullName = "Sevgi Kurt",
                    department = "Kalite Kontrol",
                    roleTitle = "Ara Kontrolör",
                    phone = "0553 456 7890",
                    baseSalary = 26500.0,
                    salaryType = SalaryType.MONTHLY,
                    startDate = "2023-07-20",
                    nationalId = "69201847584",
                    sgkEntryDate = "2023-07-20",
                    sgkJobCode = "7543.01",
                    iban = "TR74 0006 1008 9012 3456 7890 12"
                )
            )
            employeeDao.insertEmployees(sampleEmployees)
            }
        }
    }

    suspend fun activateMonthlySubscription(
        months: Int = 1,
        amount: Double = TrialManager.MONTHLY_PRICE_TL,
        paymentMethod: String = "Kredi Kartı",
        companyName: String? = null,
        taxOffice: String? = null,
        taxNumber: String? = null,
        billingAddress: String? = null
    ): UserAccountEntity {
        val current = database.userAccountDao().getUserAccountDirect() ?: trialManager.createInitialUserTrial(
            email = "demo@tekstil.com",
            displayName = "Tekstil Yöneticisi"
        )
        val now = System.currentTimeMillis()
        val updated = trialManager.applyMonthlySubscription(
            currentAccount = current,
            months = months,
            amount = amount,
            paymentMethod = paymentMethod,
            companyName = companyName,
            taxOffice = taxOffice,
            taxNumber = taxNumber,
            billingAddress = billingAddress,
            now = now
        )
        database.userAccountDao().insertOrUpdateUserAccount(updated)

        // Save transaction to database
        val transactionRecord = trialManager.createPaymentTransactionRecord(
            userAccount = updated,
            months = months,
            amount = amount,
            paymentMethod = paymentMethod,
            now = now
        )
        database.paymentTransactionDao().insertTransaction(transactionRecord)

        return updated
    }

    suspend fun cancelSubscription(): UserAccountEntity? {
        val current = database.userAccountDao().getUserAccountDirect() ?: return null
        val updated = current.copy(
            isSubscriptionActive = false
        )
        database.userAccountDao().insertOrUpdateUserAccount(updated)
        return updated
    }

    suspend fun resetTrialPeriod(days: Int = TrialManager.DEFAULT_TRIAL_DAYS): UserAccountEntity? {
        val current = database.userAccountDao().getUserAccountDirect() ?: return null
        val updated = trialManager.resetTrial(currentAccount = current, days = days)
        database.userAccountDao().insertOrUpdateUserAccount(updated)
        return updated
    }

    suspend fun expireTrialImmediately(): UserAccountEntity? {
        val current = database.userAccountDao().getUserAccountDirect() ?: return null
        val updated = trialManager.expireTrial(currentAccount = current)
        database.userAccountDao().insertOrUpdateUserAccount(updated)
        return updated
    }

    suspend fun updateUserAccount(account: UserAccountEntity) {
        database.userAccountDao().insertOrUpdateUserAccount(account)
    }

    fun getAttendanceForDate(date: String): Flow<List<AttendanceEntity>> =
        attendanceDao.getAttendanceForDate(date)

    fun getAttendanceForMonth(yearMonth: String): Flow<List<AttendanceEntity>> =
        attendanceDao.getAttendanceForMonth(yearMonth)

    fun getAdjustmentsForMonth(yearMonth: String): Flow<List<SalaryAdjustmentEntity>> =
        salaryAdjustmentDao.getAdjustmentsForMonth(yearMonth)

    suspend fun saveEmployee(employee: EmployeeEntity): Long {
        return if (employee.id == 0L) {
            employeeDao.insertEmployee(employee)
        } else {
            employeeDao.updateEmployee(employee)
            employee.id
        }
    }

    suspend fun deleteEmployee(employee: EmployeeEntity) {
        employeeDao.deleteEmployee(employee)
    }

    suspend fun markAttendance(attendance: AttendanceEntity) {
        attendanceDao.insertOrUpdateAttendance(attendance)
    }

    suspend fun getAttendanceForDateDirect(date: String): List<AttendanceEntity> =
        attendanceDao.getAttendanceForDateDirect(date)

    suspend fun getActiveEmployeesDirect(): List<EmployeeEntity> =
        employeeDao.getActiveEmployeesDirect()

    suspend fun getEmployeeAttendanceBetween(employeeId: Long, fromDate: String, toDate: String): List<AttendanceEntity> =
        attendanceDao.getEmployeeAttendanceBetween(employeeId, fromDate, toDate)

    suspend fun getAttendanceBetween(fromDate: String, toDate: String): List<AttendanceEntity> =
        attendanceDao.getAttendanceBetween(fromDate, toDate)

    suspend fun markBatchAttendance(attendances: List<AttendanceEntity>) {
        attendanceDao.insertOrUpdateAll(attendances)
    }

    suspend fun deleteAttendance(attendance: AttendanceEntity) {
        attendanceDao.deleteAttendance(attendance)
    }

    suspend fun saveSettings(settings: CompanySettingsEntity) {
        settingsDao.insertSettings(settings)
    }

    suspend fun saveAdjustment(adjustment: SalaryAdjustmentEntity): Long {
        return salaryAdjustmentDao.insertAdjustment(adjustment)
    }

    suspend fun deleteAdjustment(adjustment: SalaryAdjustmentEntity) {
        salaryAdjustmentDao.deleteAdjustment(adjustment)
    }

    /**
     * Compute full monthly summaries and salary calculations for all active employees for a given month.
     */
    fun getMonthlySummaries(yearMonth: String): Flow<List<MonthlyEmployeeSummary>> {
        val daysInMonth = TimeUtils.getDaysInMonth(yearMonth)

        return combine(
            employeeDao.getActiveEmployees(),
            attendanceDao.getAttendanceForMonth(yearMonth),
            settingsDao.getSettings(),
            salaryAdjustmentDao.getAdjustmentsForMonth(yearMonth),
            salaryPaymentRecordDao.getPaymentRecordsForMonth(yearMonth)
        ) { employees, attendances, settingsOrNull, adjustments, paymentRecords ->
            val settings = settingsOrNull ?: CompanySettingsEntity()
            val workDaysOfWeek = settings.getWorkDaysList()

            // Count expected work days in this month according to company work schedule
            val totalExpectedWorkDaysInMonth = daysInMonth.count { day ->
                val dow = TimeUtils.getDayOfWeek(day)
                workDaysOfWeek.contains(dow)
            }.coerceAtLeast(1)

            val attendanceByEmployee = attendances.groupBy { it.employeeId }
            val adjustmentsByEmployee = adjustments.groupBy { it.employeeId }
            val paymentRecordsByEmployee = paymentRecords.associateBy { it.employeeId }

            employees.map { employee ->
                val empAttendances = attendanceByEmployee[employee.id] ?: emptyList()
                val empAdjustments = adjustmentsByEmployee[employee.id] ?: emptyList()
                val paymentRecord = paymentRecordsByEmployee[employee.id]
                val attendanceMap = empAttendances.associateBy { it.date }

                var daysPresent = 0
                var daysAbsent = 0
                var daysLate = 0
                var totalLateMins = 0
                var daysEarlyLeave = 0
                var totalEarlyMins = 0
                var daysLeavePaid = 0
                var daysLeaveUnpaid = 0
                var daysSickReport = 0
                var totalOvertimeMins = 0
                var holidayWorkedDays = 0.0

                empAttendances.forEach { att ->
                    val holiday = TurkishHolidays.getHoliday(att.date)
                    when (att.status) {
                        AttendanceStatus.PRESENT -> {
                            daysPresent++
                            totalOvertimeMins += att.overtimeMinutes
                            if (holiday != null) holidayWorkedDays += holiday.dayWeight
                        }
                        AttendanceStatus.ABSENT -> {
                            if (holiday != null) {
                                // Resmi tatilde çalışılmazsa ücretli izin sayılır, devamsızlık sayılmaz
                                daysLeavePaid++
                            } else {
                                daysAbsent++
                            }
                        }
                        AttendanceStatus.LATE -> {
                            daysPresent++
                            daysLate++
                            totalLateMins += att.lateMinutes
                            totalOvertimeMins += att.overtimeMinutes
                            if (holiday != null) holidayWorkedDays += holiday.dayWeight
                        }
                        AttendanceStatus.EARLY_LEAVE -> {
                            daysPresent++
                            daysEarlyLeave++
                            totalEarlyMins += att.earlyMinutes
                            totalOvertimeMins += att.overtimeMinutes
                            if (holiday != null) holidayWorkedDays += holiday.dayWeight
                        }
                        AttendanceStatus.LATE_AND_EARLY -> {
                            daysPresent++
                            daysLate++
                            daysEarlyLeave++
                            totalLateMins += att.lateMinutes
                            totalEarlyMins += att.earlyMinutes
                            totalOvertimeMins += att.overtimeMinutes
                            if (holiday != null) holidayWorkedDays += holiday.dayWeight
                        }
                        AttendanceStatus.LEAVE_PAID -> {
                            daysLeavePaid++
                        }
                        AttendanceStatus.LEAVE_UNPAID -> {
                            if (holiday != null) {
                                daysLeavePaid++
                            } else {
                                daysLeaveUnpaid++
                            }
                        }
                        AttendanceStatus.SICK_REPORT -> {
                            daysSickReport++
                        }
                    }
                }

                val standardDays = settings.monthlyStandardWorkDays.coerceAtLeast(1)
                val dailyStandardHours = TimeUtils.calculateDailyStandardHours(
                    settings.shiftStartTime,
                    settings.shiftEndTime,
                    settings.lunchBreakMinutes
                )

                val payrollInput = PayrollCalculator.PayrollInput(
                    employee = employee,
                    baseSalary = employee.baseSalary,
                    salaryType = employee.salaryType,
                    standardWorkDays = standardDays,
                    dailyStandardHours = dailyStandardHours,
                    overtimeMultiplier = settings.overtimeMultiplier,
                    deductLateArrivals = settings.deductLateArrivals,
                    deductEarlyLeaves = settings.deductEarlyLeaves,
                    daysPresent = daysPresent,
                    daysAbsent = daysAbsent,
                    daysLeavePaid = daysLeavePaid,
                    daysLeaveUnpaid = daysLeaveUnpaid,
                    daysSickReport = daysSickReport,
                    totalLateMinutes = totalLateMins,
                    totalEarlyMinutes = totalEarlyMins,
                    totalOvertimeMinutes = totalOvertimeMins,
                    holidayWorkedDays = holidayWorkedDays,
                    payExtraForHolidayWork = settings.payExtraForHolidayWork,
                    adjustments = empAdjustments
                )

                val salaryResult = PayrollCalculator.calculate(payrollInput)

                MonthlyEmployeeSummary(
                    employee = employee,
                    totalExpectedWorkDays = totalExpectedWorkDaysInMonth,
                    daysPresent = daysPresent,
                    daysAbsent = daysAbsent,
                    daysLate = daysLate,
                    totalLateMinutes = totalLateMins,
                    daysEarlyLeave = daysEarlyLeave,
                    totalEarlyMinutes = totalEarlyMins,
                    daysLeavePaid = daysLeavePaid,
                    daysLeaveUnpaid = daysLeaveUnpaid,
                    daysSickReport = daysSickReport,
                    totalOvertimeMinutes = totalOvertimeMins,
                    attendanceMap = attendanceMap,
                    adjustments = empAdjustments,
                    salaryCalculation = salaryResult,
                    isSalaryPaid = paymentRecord?.isPaid == true,
                    salaryPaymentRecord = paymentRecord,
                    holidayWorkedDays = holidayWorkedDays
                )
            }
        }
    }

    /**
     * Compute dashboard statistics for today & month.
     */
    fun getDashboardStats(date: String, yearMonth: String): Flow<DashboardStatistics> {
        return combine(
            employeeDao.getActiveEmployees(),
            attendanceDao.getAttendanceForDate(date),
            attendanceDao.getAttendanceForMonth(yearMonth),
            settingsDao.getSettings(),
            salaryAdjustmentDao.getAdjustmentsForMonth(yearMonth)
        ) { employees, todayAttendances, monthlyAttendances, settingsOrNull, adjustments ->
            val totalEmp = employees.size
            if (totalEmp == 0) return@combine DashboardStatistics()

            val settings = settingsOrNull ?: CompanySettingsEntity()
            val workDaysOfWeek = settings.getWorkDaysList()
            val daysInMonth = TimeUtils.getDaysInMonth(yearMonth)

            val todayMap = todayAttendances.associateBy { it.employeeId }
            var presentCount = 0
            var absentCount = 0
            var lateCount = 0
            var earlyCount = 0
            var leaveCount = 0

            employees.forEach { emp ->
                val att = todayMap[emp.id]
                if (att != null) {
                    when (att.status) {
                        AttendanceStatus.PRESENT -> presentCount++
                        AttendanceStatus.ABSENT -> absentCount++
                        AttendanceStatus.LATE -> {
                            presentCount++
                            lateCount++
                        }
                        AttendanceStatus.EARLY_LEAVE -> {
                            presentCount++
                            earlyCount++
                        }
                        AttendanceStatus.LATE_AND_EARLY -> {
                            presentCount++
                            lateCount++
                            earlyCount++
                        }
                        AttendanceStatus.LEAVE_PAID,
                        AttendanceStatus.LEAVE_UNPAID,
                        AttendanceStatus.SICK_REPORT -> leaveCount++
                    }
                }
            }

            val attendanceRate = if (totalEmp > 0) (presentCount.toFloat() / totalEmp.toFloat()) * 100f else 0f

            // Monthly stats aggregation
            var totalMonthlyLateMins = 0
            var totalMonthlyEarlyMins = 0
            var totalMonthlyOvertimeMins = 0
            var totalMonthlyLateCount = 0
            var totalMonthlyEarlyCount = 0
            var totalMonthlyAbsents = 0

            val empAbsentCounts = mutableMapOf<Long, Int>()
            val empLateCounts = mutableMapOf<Long, Int>()
            val empEarlyCounts = mutableMapOf<Long, Int>()
            val dowAbsentMap = mutableMapOf<Int, Int>()
            val dowLateMap = mutableMapOf<Int, Int>()
            val dowEarlyMap = mutableMapOf<Int, Int>()

            monthlyAttendances.forEach { att ->
                totalMonthlyLateMins += att.lateMinutes
                totalMonthlyEarlyMins += att.earlyMinutes
                totalMonthlyOvertimeMins += att.overtimeMinutes

                val dow = TimeUtils.getDayOfWeek(att.date)
                val isOfficialHoliday = TurkishHolidays.isHoliday(att.date)

                when (att.status) {
                    AttendanceStatus.ABSENT -> {
                        if (!isOfficialHoliday) {
                            totalMonthlyAbsents++
                            empAbsentCounts[att.employeeId] = (empAbsentCounts[att.employeeId] ?: 0) + 1
                            dowAbsentMap[dow] = (dowAbsentMap[dow] ?: 0) + 1
                        }
                    }
                    AttendanceStatus.LATE -> {
                        totalMonthlyLateCount++
                        empLateCounts[att.employeeId] = (empLateCounts[att.employeeId] ?: 0) + 1
                        dowLateMap[dow] = (dowLateMap[dow] ?: 0) + 1
                    }
                    AttendanceStatus.EARLY_LEAVE -> {
                        totalMonthlyEarlyCount++
                        empEarlyCounts[att.employeeId] = (empEarlyCounts[att.employeeId] ?: 0) + 1
                        dowEarlyMap[dow] = (dowEarlyMap[dow] ?: 0) + 1
                    }
                    AttendanceStatus.LATE_AND_EARLY -> {
                        totalMonthlyLateCount++
                        totalMonthlyEarlyCount++
                        empLateCounts[att.employeeId] = (empLateCounts[att.employeeId] ?: 0) + 1
                        empEarlyCounts[att.employeeId] = (empEarlyCounts[att.employeeId] ?: 0) + 1
                        dowLateMap[dow] = (dowLateMap[dow] ?: 0) + 1
                        dowEarlyMap[dow] = (dowEarlyMap[dow] ?: 0) + 1
                    }
                    else -> {}
                }
            }

            val totalMonthlyRecords = monthlyAttendances.size
            val monthlyAbsenteeismRate = if (totalMonthlyRecords > 0) {
                (totalMonthlyAbsents.toFloat() / totalMonthlyRecords.toFloat()) * 100f
            } else 0f

            val empMap = employees.associateBy { it.id }

            val topAbsent = empAbsentCounts.entries
                .sortedByDescending { it.value }
                .take(5)
                .mapNotNull { entry ->
                    empMap[entry.key]?.let { it to entry.value }
                }

            val topLate = empLateCounts.entries
                .sortedByDescending { it.value }
                .take(5)
                .mapNotNull { entry ->
                    empMap[entry.key]?.let { it to entry.value }
                }

            val topEarly = empEarlyCounts.entries
                .sortedByDescending { it.value }
                .take(5)
                .mapNotNull { entry ->
                    empMap[entry.key]?.let { it to entry.value }
                }

            // Department attendance rate
            val deptEmployees = employees.groupBy { it.department }
            val deptMap = mutableMapOf<String, Float>()
            deptEmployees.forEach { (dept, emps) ->
                val deptPresent = emps.count { emp ->
                    val status = todayMap[emp.id]?.status
                    status == AttendanceStatus.PRESENT || status == AttendanceStatus.LATE || status == AttendanceStatus.EARLY_LEAVE || status == AttendanceStatus.LATE_AND_EARLY
                }
                val rate = if (emps.isNotEmpty()) (deptPresent.toFloat() / emps.size.toFloat()) * 100f else 0f
                deptMap[dept] = rate
            }

            // Day-of-Week Absenteeism Breakdown (1=Monday ... 7=Sunday)
            val maxAbsentInAnyDay = (1..7).maxOfOrNull { dowAbsentMap[it] ?: 0 } ?: 0
            val dayOfWeekStats = (1..7).map { dow ->
                val absCount = dowAbsentMap[dow] ?: 0
                val lCount = dowLateMap[dow] ?: 0
                val eCount = dowEarlyMap[dow] ?: 0
                val pct = if (totalMonthlyAbsents > 0) {
                    (absCount.toFloat() / totalMonthlyAbsents.toFloat()) * 100f
                } else 0f

                DayOfWeekAbsenteeismStat(
                    dayOfWeek = dow,
                    dayName = TimeUtils.getDayName(dow),
                    shortName = when (dow) {
                        1 -> "Pzt"
                        2 -> "Sal"
                        3 -> "Çar"
                        4 -> "Per"
                        5 -> "Cum"
                        6 -> "Cmt"
                        else -> "Paz"
                    },
                    absentCount = absCount,
                    lateCount = lCount,
                    earlyLeaveCount = eCount,
                    percentageOfTotalAbsents = pct,
                    isPeakDay = (absCount > 0 && absCount == maxAbsentInAnyDay)
                )
            }

            val peakDayName = dayOfWeekStats.firstOrNull { it.isPeakDay }?.dayName ?: ""

            // Daily attendance trends for the whole month
            val monthlyByDate = monthlyAttendances.groupBy { it.date }
            val dailyTrends = daysInMonth.map { dateStr ->
                val dayNum = dateStr.takeLast(2).toIntOrNull() ?: 1
                val dow = TimeUtils.getDayOfWeek(dateStr)
                val dayName = TimeUtils.getDayName(dow)
                val isWorkDay = workDaysOfWeek.contains(dow)
                val dayAtts = monthlyByDate[dateStr] ?: emptyList()

                var pCount = 0
                var aCount = 0
                var lCount = 0
                var eCount = 0

                dayAtts.forEach { att ->
                    when (att.status) {
                        AttendanceStatus.PRESENT -> pCount++
                        AttendanceStatus.ABSENT -> aCount++
                        AttendanceStatus.LATE -> {
                            pCount++
                            lCount++
                        }
                        AttendanceStatus.EARLY_LEAVE -> {
                            pCount++
                            eCount++
                        }
                        AttendanceStatus.LATE_AND_EARLY -> {
                            pCount++
                            lCount++
                            eCount++
                        }
                        else -> {}
                    }
                }

                val rate = if (totalEmp > 0) (pCount.toFloat() / totalEmp.toFloat()) * 100f else 0f

                DailyAttendanceTrend(
                    date = dateStr,
                    dayOfMonth = dayNum,
                    dayName = dayName,
                    isWorkDay = isWorkDay,
                    totalEmployees = totalEmp,
                    presentCount = pCount,
                    absentCount = aCount,
                    lateCount = lCount,
                    earlyCount = eCount,
                    attendanceRate = rate
                )
            }

            // Monthly Salary Overview calculation
            val standardDays = settings.monthlyStandardWorkDays.coerceAtLeast(1)
            val dailyStandardHours = TimeUtils.calculateDailyStandardHours(
                settings.shiftStartTime,
                settings.shiftEndTime,
                settings.lunchBreakMinutes
            )

            var totalBasePayroll = 0.0
            var totalNetPayable = 0.0
            var totalAbsenteeismDeductions = 0.0
            var totalLateEarlyDeductions = 0.0
            var totalOvertimeEarnings = 0.0
            var totalHolidayExtraPay = 0.0
            var totalAdvancesPaid = 0.0
            var totalBonusAdditions = 0.0
            val deptSalaryMap = mutableMapOf<String, Double>()

            val attendanceByEmployee = monthlyAttendances.groupBy { it.employeeId }
            val adjustmentsByEmployee = adjustments.groupBy { it.employeeId }

            employees.forEach { employee ->
                val empAtts = attendanceByEmployee[employee.id] ?: emptyList()
                val empAdjs = adjustmentsByEmployee[employee.id] ?: emptyList()

                var empWorkedDays = 0
                var empAbsentDays = 0
                var empLateMins = 0
                var empEarlyMins = 0
                var empOvertimeMins = 0
                var empPaidLeaveDays = 0
                var empUnpaidLeaveDays = 0
                var empSickReportDays = 0
                var empHolidayWorkedDays = 0.0

                empAtts.forEach { att ->
                    val holiday = TurkishHolidays.getHoliday(att.date)
                    when (att.status) {
                        AttendanceStatus.PRESENT -> {
                            empWorkedDays++
                            empOvertimeMins += att.overtimeMinutes
                            if (holiday != null) empHolidayWorkedDays += holiday.dayWeight
                        }
                        AttendanceStatus.ABSENT -> {
                            if (holiday != null) empPaidLeaveDays++ else empAbsentDays++
                        }
                        AttendanceStatus.LATE -> {
                            empWorkedDays++
                            empLateMins += att.lateMinutes
                            empOvertimeMins += att.overtimeMinutes
                            if (holiday != null) empHolidayWorkedDays += holiday.dayWeight
                        }
                        AttendanceStatus.EARLY_LEAVE -> {
                            empWorkedDays++
                            empEarlyMins += att.earlyMinutes
                            empOvertimeMins += att.overtimeMinutes
                            if (holiday != null) empHolidayWorkedDays += holiday.dayWeight
                        }
                        AttendanceStatus.LATE_AND_EARLY -> {
                            empWorkedDays++
                            empLateMins += att.lateMinutes
                            empEarlyMins += att.earlyMinutes
                            empOvertimeMins += att.overtimeMinutes
                            if (holiday != null) empHolidayWorkedDays += holiday.dayWeight
                        }
                        AttendanceStatus.LEAVE_PAID -> empPaidLeaveDays++
                        AttendanceStatus.LEAVE_UNPAID -> {
                            if (holiday != null) empPaidLeaveDays++ else empUnpaidLeaveDays++
                        }
                        AttendanceStatus.SICK_REPORT -> empSickReportDays++
                    }
                }

                val salaryRes = PayrollCalculator.calculate(
                    PayrollCalculator.PayrollInput(
                        employee = employee,
                        baseSalary = employee.baseSalary,
                        salaryType = employee.salaryType,
                        standardWorkDays = standardDays,
                        dailyStandardHours = dailyStandardHours,
                        overtimeMultiplier = settings.overtimeMultiplier,
                        deductLateArrivals = settings.deductLateArrivals,
                        deductEarlyLeaves = settings.deductEarlyLeaves,
                        daysPresent = empWorkedDays,
                        daysAbsent = empAbsentDays,
                        daysLeavePaid = empPaidLeaveDays,
                        daysLeaveUnpaid = empUnpaidLeaveDays,
                        daysSickReport = empSickReportDays,
                        totalLateMinutes = empLateMins,
                        totalEarlyMinutes = empEarlyMins,
                        totalOvertimeMinutes = empOvertimeMins,
                        holidayWorkedDays = empHolidayWorkedDays,
                        payExtraForHolidayWork = settings.payExtraForHolidayWork,
                        adjustments = empAdjs
                    )
                )

                totalBasePayroll += salaryRes.baseSalary
                totalNetPayable += salaryRes.netPayableSalary
                totalAbsenteeismDeductions += salaryRes.absenteeismDeduction + salaryRes.unpaidLeaveDeduction
                totalLateEarlyDeductions += salaryRes.lateArrivalDeduction + salaryRes.earlyLeaveDeduction
                totalOvertimeEarnings += salaryRes.overtimeEarnings
                totalHolidayExtraPay += salaryRes.holidayExtraPay
                totalAdvancesPaid += salaryRes.advancesDeduction + salaryRes.penaltiesDeduction
                totalBonusAdditions += salaryRes.bonusAdditions

                val currentDeptTotal = deptSalaryMap[employee.department] ?: 0.0
                deptSalaryMap[employee.department] = currentDeptTotal + salaryRes.netPayableSalary
            }

            val salaryOverview = MonthlySalaryOverview(
                totalBasePayroll = totalBasePayroll,
                totalNetPayable = totalNetPayable,
                totalAbsenteeismDeductions = totalAbsenteeismDeductions,
                totalLateEarlyDeductions = totalLateEarlyDeductions,
                totalOvertimeEarnings = totalOvertimeEarnings,
                totalHolidayExtraPay = totalHolidayExtraPay,
                totalAdvancesPaid = totalAdvancesPaid,
                totalBonusAdditions = totalBonusAdditions,
                departmentSalaryMap = deptSalaryMap
            )

            DashboardStatistics(
                totalEmployees = totalEmp,
                presentCount = presentCount,
                absentCount = absentCount,
                lateCount = lateCount,
                earlyLeaveCount = earlyCount,
                onLeaveCount = leaveCount,
                attendanceRate = attendanceRate,
                monthlyAbsenteeismRate = monthlyAbsenteeismRate,
                totalMonthlyLateMinutes = totalMonthlyLateMins,
                totalMonthlyEarlyMinutes = totalMonthlyEarlyMins,
                totalMonthlyOvertimeMinutes = totalMonthlyOvertimeMins,
                totalMonthlyAbsentDays = totalMonthlyAbsents,
                totalMonthlyLateCount = totalMonthlyLateCount,
                totalMonthlyEarlyCount = totalMonthlyEarlyCount,
                peakAbsentDayName = peakDayName,
                topAbsentEmployees = topAbsent,
                topLateEmployees = topLate,
                topEarlyEmployees = topEarly,
                departmentAttendanceMap = deptMap,
                dayOfWeekAbsenteeism = dayOfWeekStats,
                dailyTrends = dailyTrends,
                salaryOverview = salaryOverview
            )
        }
    }

    // ==========================================
    // PROMO CODES & WORKSHOPS (ADMIN MANAGEMENT)
    // ==========================================

    private val promoCodeDao = database.promoCodeDao()
    private val workshopDao = database.workshopDao()

    val allPromoCodes: Flow<List<com.example.data.model.PromoCodeEntity>> = promoCodeDao.getAllPromoCodes()
    val allWorkshops: Flow<List<com.example.data.model.WorkshopEntity>> = workshopDao.getAllWorkshops()

    suspend fun validatePromoCode(code: String): com.example.data.model.PromoValidationResult {
        val cleanCode = code.trim().uppercase()
        if (cleanCode.isEmpty()) {
            return com.example.data.model.PromoValidationResult(
                isValid = false,
                errorMessage = "Lütfen bir indirim kodu girin."
            )
        }

        val promo = promoCodeDao.getPromoCodeByCode(cleanCode)
        if (promo == null) {
            return com.example.data.model.PromoValidationResult(
                isValid = false,
                errorMessage = "'$cleanCode' geçerli bir indirim kodu bulunamadı."
            )
        }

        val now = System.currentTimeMillis()
        if (!promo.isActive) {
            return com.example.data.model.PromoValidationResult(
                isValid = false,
                errorMessage = "Bu indirim kodu şu anda pasif durumda."
            )
        }

        if (now > promo.expiryTimestamp) {
            return com.example.data.model.PromoValidationResult(
                isValid = false,
                errorMessage = "Bu indirim kodunun süresi dolmuştur."
            )
        }

        if (promo.usageType == com.example.data.model.PromoUsageType.SINGLE_USE && promo.usageCount >= 1) {
            return com.example.data.model.PromoValidationResult(
                isValid = false,
                errorMessage = "Bu tek kullanımlık indirim kodu daha önce kullanılmıştır."
            )
        }

        if (promo.maxUses != null && promo.usageCount >= promo.maxUses) {
            return com.example.data.model.PromoValidationResult(
                isValid = false,
                errorMessage = "Bu indirim kodunun maksimum kullanım limitine ulaşılmıştır."
            )
        }

        val desc = when (promo.discountType) {
            com.example.data.model.DiscountType.PERCENTAGE -> "%${promo.discountValue.toInt()} İndirim Uygulandı"
            com.example.data.model.DiscountType.FIXED_TL -> "${promo.discountValue.toInt()} TL İndirim Uygulandı"
        }

        return com.example.data.model.PromoValidationResult(
            isValid = true,
            promoCode = promo,
            discountDescription = desc
        )
    }

    suspend fun savePromoCode(promo: com.example.data.model.PromoCodeEntity): Long {
        return promoCodeDao.insertPromoCode(promo)
    }

    suspend fun updatePromoCode(promo: com.example.data.model.PromoCodeEntity) {
        promoCodeDao.updatePromoCode(promo)
    }

    suspend fun deletePromoCode(promo: com.example.data.model.PromoCodeEntity) {
        promoCodeDao.deletePromoCode(promo)
    }

    suspend fun deletePromoCodeById(id: Long) {
        promoCodeDao.deletePromoCodeById(id)
    }

    suspend fun recordPromoCodeUsage(promoId: Long) {
        promoCodeDao.incrementUsageCount(promoId)
    }

    suspend fun saveWorkshop(workshop: com.example.data.model.WorkshopEntity): Long {
        return workshopDao.insertWorkshop(workshop)
    }

    suspend fun updateWorkshop(workshop: com.example.data.model.WorkshopEntity) {
        workshopDao.updateWorkshop(workshop)
    }

    suspend fun deleteWorkshop(workshop: com.example.data.model.WorkshopEntity) {
        workshopDao.deleteWorkshop(workshop)
    }

    suspend fun extendWorkshopLicense(workshopId: Long, additionalDays: Int) {
        val workshop = workshopDao.getWorkshopById(workshopId) ?: return
        val currentEnd = if (workshop.licenseEndTimestamp > System.currentTimeMillis()) {
            workshop.licenseEndTimestamp
        } else {
            System.currentTimeMillis()
        }
        val newEnd = currentEnd + (additionalDays.toLong() * 24 * 60 * 60 * 1000L)
        workshopDao.updateWorkshopLicense(workshopId, newEnd, "ACTIVE_PAID")
    }

    suspend fun cancelWorkshopLicense(workshopId: Long) {
        val workshop = workshopDao.getWorkshopById(workshopId) ?: return
        workshopDao.updateWorkshopLicense(workshopId, System.currentTimeMillis() - 1000L, "EXPIRED")
    }

    // --- Referral / Davet Kodu System ---
    suspend fun getOrCreateReferralProfile(): ReferralProfileEntity {
        var profile = referralDao.getReferralProfileDirect()
        if (profile == null) {
            val randomNum = (1000..9999).random()
            val initialCode = "TEKSTIL-$randomNum"
            profile = ReferralProfileEntity(
                id = 1,
                referralCode = initialCode,
                invitedCount = 0,
                targetCount = 10,
                rewardEarned = false,
                rewardClaimed = false,
                rewardDurationMonths = 3
            )
            referralDao.insertOrUpdateProfile(profile)
        }
        return profile
    }

    suspend fun addReferralInvite(
        friendName: String,
        workshopName: String,
        phoneOrEmail: String
    ): ReferralActionResult {
        val currentProfile = getOrCreateReferralProfile()
        val friend = ReferralFriendEntity(
            friendName = friendName.trim(),
            workshopName = workshopName.trim(),
            phoneOrEmail = phoneOrEmail.trim(),
            inviteDate = TimeUtils.getTodayDateString(),
            inviteTimestamp = System.currentTimeMillis(),
            status = "Kayıt Oldu & Aktif",
            referralCodeUsed = currentProfile.referralCode
        )
        referralDao.insertReferralFriend(friend)

        val newCount = currentProfile.invitedCount + 1
        val targetReached = newCount >= currentProfile.targetCount
        val updatedProfile = currentProfile.copy(
            invitedCount = newCount,
            rewardEarned = targetReached,
            lastUpdated = System.currentTimeMillis()
        )
        referralDao.insertOrUpdateProfile(updatedProfile)

        return if (targetReached && !currentProfile.rewardClaimed) {
            ReferralActionResult(
                isSuccess = true,
                message = "🎉 Tebrikler! 10. daveti tamamladınız! 3 Aylık Ücretsiz Lisansınız hazır!",
                isRewardUnlocked = true
            )
        } else {
            val remaining = (currentProfile.targetCount - newCount).coerceAtLeast(0)
            ReferralActionResult(
                isSuccess = true,
                message = "$workshopName başarıyla eklendi. 3 aylık ücretsiz lisans için $remaining davet kaldı.",
                isRewardUnlocked = false
            )
        }
    }

    suspend fun claimThreeMonthsReferralReward(): ReferralActionResult {
        val profile = getOrCreateReferralProfile()
        if (profile.invitedCount < profile.targetCount) {
            val needed = profile.targetCount - profile.invitedCount
            return ReferralActionResult(
                isSuccess = false,
                message = "3 Aylık ücretsiz lisansı alabilmek için $needed kişi daha davet etmelisiniz (Şu an: ${profile.invitedCount}/10)"
            )
        }
        if (profile.rewardClaimed) {
            return ReferralActionResult(
                isSuccess = false,
                message = "3 Aylık ücretsiz lisans ödülünüzü daha önce aktif ettiniz."
            )
        }

        // Apply 3-month free subscription to UserAccountEntity
        val currentAccount = database.userAccountDao().getUserAccountDirect()
        val now = System.currentTimeMillis()
        if (currentAccount != null) {
            val subEnd = currentAccount.subscriptionEndTimestamp
            val baseStart = if (currentAccount.isSubscriptionActive && subEnd != null && subEnd > now) {
                subEnd
            } else {
                now
            }
            val addedDurationMs = 3L * 30L * 24L * 60L * 60L * 1000L // 90 days
            val newSubEnd = baseStart + addedDurationMs
            val txnId = "REWARD-" + (100000..999999).random()

            val updatedAccount = currentAccount.copy(
                isSubscriptionActive = true,
                subscriptionPlanName = "3 Aylık Ücretsiz Lisans (10 Kişi Davet Ödülü)",
                subscriptionPrice = 0.0,
                subscriptionCurrency = "TL",
                subscriptionStartTimestamp = if (currentAccount.subscriptionStartTimestamp != null && currentAccount.isSubscriptionActive) currentAccount.subscriptionStartTimestamp else now,
                subscriptionEndTimestamp = newSubEnd,
                lastPaymentMethod = "Davet Kampanyası (10 Kişi - 3 Ay Ücretsiz)",
                lastPaymentTransactionId = txnId,
                lastPaymentTimestamp = now
            )
            database.userAccountDao().insertOrUpdateUserAccount(updatedAccount)

            // Also record a 0 TL transaction invoice
            val transactionRecord = PaymentTransactionEntity(
                transactionId = txnId,
                invoiceNumber = "FAT-DAVET-${now.toString().takeLast(6)}",
                timestamp = now,
                formattedDate = TrialManager.formatDateTime(now),
                amount = 0.0,
                months = 3,
                planName = "3 Aylık Ücretsiz Lisans (10 Davet Ödülü)",
                paymentMethod = "Davet Kampanyası (10 Davet - Ücretsiz)",
                status = "Ödül Tanımlandı (Aktif)",
                companyName = currentAccount.companyName ?: currentAccount.displayName,
                taxOffice = currentAccount.taxOffice ?: "Merter Vergi Dairesi",
                taxNumber = currentAccount.taxNumber ?: "4820193810",
                subtotal = 0.0,
                kdvAmount = 0.0
            )
            database.paymentTransactionDao().insertTransaction(transactionRecord)
        }

        // Update profile
        val updatedProfile = profile.copy(
            rewardEarned = true,
            rewardClaimed = true,
            rewardClaimedTimestamp = now,
            lastUpdated = now
        )
        referralDao.insertOrUpdateProfile(updatedProfile)

        return ReferralActionResult(
            isSuccess = true,
            message = "🎉 Harika! 10 kişi davet ettiğiniz için 3 Aylık Tam Sürüm Lisansınız hesabınıza tanımlandı. Güle güle kullanın!",
            isRewardUnlocked = true
        )
    }

    suspend fun enterReferralCode(code: String): ReferralActionResult {
        val cleanCode = code.trim().uppercase()
        val currentProfile = getOrCreateReferralProfile()
        if (cleanCode.isBlank()) {
            return ReferralActionResult(false, "Lütfen geçerli bir davet kodu girin.")
        }
        if (cleanCode == currentProfile.referralCode) {
            return ReferralActionResult(false, "Kendi davet kodunuzu kullanamazsınız.")
        }
        if (currentProfile.enteredReferralCode != null) {
            return ReferralActionResult(false, "Daha önce '${currentProfile.enteredReferralCode}' davet kodunu kullandınız.")
        }

        // Bonus: Add +14 days to the entrant's trial or extend subscription
        val currentAccount = database.userAccountDao().getUserAccountDirect()
        if (currentAccount != null) {
            val bonusDays = 14
            val bonusMs = bonusDays.toLong() * 24L * 60L * 60L * 1000L
            val updatedAccount = if (currentAccount.isSubscriptionActive && currentAccount.subscriptionEndTimestamp != null) {
                currentAccount.copy(subscriptionEndTimestamp = currentAccount.subscriptionEndTimestamp + bonusMs)
            } else {
                currentAccount.copy(trialEndTimestamp = currentAccount.trialEndTimestamp + bonusMs)
            }
            database.userAccountDao().insertOrUpdateUserAccount(updatedAccount)
        }

        val updatedProfile = currentProfile.copy(
            enteredReferralCode = cleanCode,
            enteredTimestamp = System.currentTimeMillis(),
            lastUpdated = System.currentTimeMillis()
        )
        referralDao.insertOrUpdateProfile(updatedProfile)

        return ReferralActionResult(
            isSuccess = true,
            message = "Tebrikler! '$cleanCode' davet kodu başarıyla uygulandı ve hesabınıza +14 gün ekstra deneme süresi tanımlandı!"
        )
    }

    suspend fun deleteReferralFriend(id: Long) {
        referralDao.deleteReferralFriend(id)
        val profile = getOrCreateReferralProfile()
        val newCount = (profile.invitedCount - 1).coerceAtLeast(0)
        referralDao.insertOrUpdateProfile(
            profile.copy(
                invitedCount = newCount,
                rewardEarned = newCount >= profile.targetCount
            )
        )
    }

    suspend fun restoreFullDatabase(payload: BackupPayload) {
        database.withTransaction {
            database.clearAllTables()
            if (payload.employees.isNotEmpty()) {
                employeeDao.insertEmployees(payload.employees)
            }
            if (payload.attendance.isNotEmpty()) {
                attendanceDao.insertOrUpdateAll(payload.attendance)
            }
            payload.settings?.let {
                settingsDao.insertSettings(it)
            }
            if (payload.salaryAdjustments.isNotEmpty()) {
                salaryAdjustmentDao.insertAdjustments(payload.salaryAdjustments)
            }
            payload.userAccount?.let {
                database.userAccountDao().insertOrUpdateUserAccount(it)
            }
            if (payload.paymentTransactions.isNotEmpty()) {
                database.paymentTransactionDao().insertTransactions(payload.paymentTransactions)
            }
            // FK parent first: job_batches before batch_outputs & incomes
            if (payload.jobBatches.isNotEmpty()) {
                jobBatchDao.insertBatches(payload.jobBatches)
            }
            if (payload.batchOutputs.isNotEmpty()) {
                batchOutputDao.insertOutputs(payload.batchOutputs)
            }
            if (payload.expenses.isNotEmpty()) {
                expenseDao.insertExpenses(payload.expenses)
            }
            if (payload.promoCodes.isNotEmpty()) {
                database.promoCodeDao().insertPromoCodes(payload.promoCodes)
            }
            if (payload.workshops.isNotEmpty()) {
                database.workshopDao().insertWorkshops(payload.workshops)
            }
            if (payload.incomes.isNotEmpty()) {
                incomeDao.insertIncomes(payload.incomes)
            }
            if (payload.salaryPaymentRecords.isNotEmpty()) {
                salaryPaymentRecordDao.insertAll(payload.salaryPaymentRecords)
            }
            payload.referralProfile?.let {
                referralDao.insertOrUpdateProfile(it)
            }
            if (payload.referralFriends.isNotEmpty()) {
                referralDao.insertReferralFriends(payload.referralFriends)
            }
            if (payload.auditLogs.isNotEmpty()) {
                auditLogDao.insertLogs(payload.auditLogs)
            }
        }
    }
}

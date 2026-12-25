package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.local.AppDatabase
import com.example.data.model.AdjustmentType
import com.example.data.model.AttendanceEntity
import com.example.data.model.AttendanceStatus
import com.example.data.model.AuditLogEntity
import com.example.data.model.BatchOutputEntity
import com.example.data.model.CompanySettingsEntity
import com.example.data.model.DiscountType
import com.example.data.model.EmployeeEntity
import com.example.data.model.ExpenseEntity
import com.example.data.model.IncomeEntity
import com.example.data.model.JobBatchEntity
import com.example.data.model.PaymentTransactionEntity
import com.example.data.model.PromoCodeEntity
import com.example.data.model.PromoUsageType
import com.example.data.model.ReferralFriendEntity
import com.example.data.model.ReferralProfileEntity
import com.example.data.model.SalaryAdjustmentEntity
import com.example.data.model.SalaryPaymentRecordEntity
import com.example.data.model.SalaryType
import com.example.data.model.UserAccountEntity
import com.example.data.model.WorkshopEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BackupPreview(
    val createdAtIso: String,
    val appVersion: String,
    val schemaVersion: Int,
    val tableCounts: Map<String, Int>,
    val totalRecords: Int
)

data class BackupPayload(
    val preview: BackupPreview,
    val employees: List<EmployeeEntity>,
    val attendance: List<AttendanceEntity>,
    val settings: CompanySettingsEntity?,
    val salaryAdjustments: List<SalaryAdjustmentEntity>,
    val userAccount: UserAccountEntity?,
    val paymentTransactions: List<PaymentTransactionEntity>,
    val jobBatches: List<JobBatchEntity>,
    val batchOutputs: List<BatchOutputEntity>,
    val expenses: List<ExpenseEntity>,
    val promoCodes: List<PromoCodeEntity>,
    val workshops: List<WorkshopEntity>,
    val incomes: List<IncomeEntity>,
    val salaryPaymentRecords: List<SalaryPaymentRecordEntity>,
    val referralProfile: ReferralProfileEntity?,
    val referralFriends: List<ReferralFriendEntity>,
    val auditLogs: List<AuditLogEntity>
)

/**
 * Tüm 16 Room tablosunu R8-güvenli org.json biçiminde dışa ve içe aktaran yedekleme yöneticisi.
 */
object BackupManager {

    private const val SCHEMA_VERSION = 14

    suspend fun exportToJsonFile(
        context: Context,
        database: AppDatabase,
        targetFile: File? = null
    ): File = withContext(Dispatchers.IO) {
        val root = serializeDatabaseToJson(context, database)
        val outFile = targetFile ?: run {
            val reportsDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            File(reportsDir, "tekstil_yedek_${stamp}.json")
        }
        outFile.parentFile?.mkdirs()
        outFile.writeText(root.toString(2), Charsets.UTF_8)
        outFile
    }

    suspend fun saveAutoPreRestoreBackup(context: Context, database: AppDatabase): File =
        withContext(Dispatchers.IO) {
            val autoDir = File(context.filesDir, "auto_backups").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val outFile = File(autoDir, "oto_yedek_${stamp}.json")
            exportToJsonFile(context, database, outFile)
        }

    fun shareBackupFile(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Tekstil Puantaj Tam Yedek (${file.name})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Yedeği Paylaş / Kaydet").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    suspend fun parseBackupFromUri(context: Context, uri: Uri): BackupPayload =
        withContext(Dispatchers.IO) {
            val jsonText = context.contentResolver.openInputStream(uri)?.use { stream ->
                stream.bufferedReader(Charsets.UTF_8).readText()
            } ?: throw IllegalStateException("Yedek dosyası okunamadı.")

            val root = JSONObject(jsonText)
            val createdAtIso = root.optString("createdAtIso", "")
            val appVersion = root.optString("appVersion", "Bilinmiyor")
            val schemaVersion = root.optInt("schemaVersion", 0)
            if (!root.has("tables")) {
                throw IllegalArgumentException("Geçersiz yedek dosyası biçimi.")
            }
            val tables = root.getJSONObject("tables")

            val employees = parseEmployees(tables.optJSONArray("employees"))
            val attendance = parseAttendance(tables.optJSONArray("attendance"))
            val settings = parseSettings(tables.optJSONArray("company_settings"))
            val adjustments = parseAdjustments(tables.optJSONArray("salary_adjustments"))
            val userAccount = parseUserAccount(tables.optJSONArray("user_account"))
            val transactions = parseTransactions(tables.optJSONArray("payment_transactions"))
            val batches = parseBatches(tables.optJSONArray("job_batches"))
            val outputs = parseOutputs(tables.optJSONArray("batch_outputs"))
            val expenses = parseExpenses(tables.optJSONArray("giderler"))
            val promos = parsePromos(tables.optJSONArray("promo_codes"))
            val workshops = parseWorkshops(tables.optJSONArray("workshops"))
            val incomes = parseIncomes(tables.optJSONArray("incomes"))
            val paymentRecords = parsePaymentRecords(tables.optJSONArray("salary_payment_records"))
            val referralProfile = parseReferralProfile(tables.optJSONArray("referral_profile"))
            val referralFriends = parseReferralFriends(tables.optJSONArray("referral_friends"))
            val auditLogs = parseAuditLogs(tables.optJSONArray("islem_gecmisi"))

            val counts = linkedMapOf(
                "Personel" to employees.size,
                "Yoklama Kaydı" to attendance.size,
                "Şirket Ayarı" to if (settings != null) 1 else 0,
                "Avans / Prim" to adjustments.size,
                "Kullanıcı Hesabı" to if (userAccount != null) 1 else 0,
                "Ödeme İşlemi" to transactions.size,
                "Fason Parti" to batches.size,
                "Üretim Çıktısı" to outputs.size,
                "Gider" to expenses.size,
                "Promosyon Kodu" to promos.size,
                "Atölye" to workshops.size,
                "Gelir" to incomes.size,
                "Maaş Ödeme Kaydı" to paymentRecords.size,
                "Davet Profili" to if (referralProfile != null) 1 else 0,
                "Davet Edilen" to referralFriends.size,
                "İşlem Geçmişi" to auditLogs.size
            )

            BackupPayload(
                preview = BackupPreview(
                    createdAtIso = createdAtIso,
                    appVersion = appVersion,
                    schemaVersion = schemaVersion,
                    tableCounts = counts,
                    totalRecords = counts.values.sum()
                ),
                employees = employees,
                attendance = attendance,
                settings = settings,
                salaryAdjustments = adjustments,
                userAccount = userAccount,
                paymentTransactions = transactions,
                jobBatches = batches,
                batchOutputs = outputs,
                expenses = expenses,
                promoCodes = promos,
                workshops = workshops,
                incomes = incomes,
                salaryPaymentRecords = paymentRecords,
                referralProfile = referralProfile,
                referralFriends = referralFriends,
                auditLogs = auditLogs
            )
        }

    private suspend fun serializeDatabaseToJson(context: Context, db: AppDatabase): JSONObject {
        val employees = db.employeeDao().getAllEmployeesDirect()
        val attendance = db.attendanceDao().getAllAttendanceDirect()
        val settings = db.settingsDao().getSettingsDirect()
        val adjustments = db.salaryAdjustmentDao().getAllAdjustmentsDirect()
        val userAccount = db.userAccountDao().getUserAccountDirect()
        val transactions = db.paymentTransactionDao().getAllTransactionsDirect()
        val batches = db.jobBatchDao().getAllBatchesDirect()
        val outputs = db.batchOutputDao().getAllOutputsDirect()
        val expenses = db.expenseDao().getAllExpensesDirect()
        val promos = db.promoCodeDao().getAllPromoCodesDirect()
        val workshops = db.workshopDao().getAllWorkshopsDirect()
        val incomes = db.incomeDao().getAllIncomesDirect()
        val paymentRecords = db.salaryPaymentRecordDao().getAllRecordsDirect()
        val referralProfile = db.referralDao().getReferralProfileDirect()
        val referralFriends = db.referralDao().getAllReferralFriendsDirect()
        val auditLogs = db.auditLogDao().getAllLogsDirect()

        val tables = JSONObject().apply {
            put("employees", JSONArray().apply { employees.forEach { put(it.toJson()) } })
            put("attendance", JSONArray().apply { attendance.forEach { put(it.toJson()) } })
            put("company_settings", JSONArray().apply { settings?.let { put(it.toJson()) } })
            put("salary_adjustments", JSONArray().apply { adjustments.forEach { put(it.toJson()) } })
            put("user_account", JSONArray().apply { userAccount?.let { put(it.toJson()) } })
            put("payment_transactions", JSONArray().apply { transactions.forEach { put(it.toJson()) } })
            put("job_batches", JSONArray().apply { batches.forEach { put(it.toJson()) } })
            put("batch_outputs", JSONArray().apply { outputs.forEach { put(it.toJson()) } })
            put("giderler", JSONArray().apply { expenses.forEach { put(it.toJson()) } })
            put("promo_codes", JSONArray().apply { promos.forEach { put(it.toJson()) } })
            put("workshops", JSONArray().apply { workshops.forEach { put(it.toJson()) } })
            put("incomes", JSONArray().apply { incomes.forEach { put(it.toJson()) } })
            put("salary_payment_records", JSONArray().apply { paymentRecords.forEach { put(it.toJson()) } })
            put("referral_profile", JSONArray().apply { referralProfile?.let { put(it.toJson()) } })
            put("referral_friends", JSONArray().apply { referralFriends.forEach { put(it.toJson()) } })
            put("islem_gecmisi", JSONArray().apply { auditLogs.forEach { put(it.toJson()) } })
        }

        val appVersion = try {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0"
        } catch (_: Exception) {
            "1.0"
        }

        val createdAtIso = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("tr", "TR")).format(Date())
        return JSONObject().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("appVersion", appVersion)
            put("createdAtIso", createdAtIso)
            put("createdAtEpochMs", System.currentTimeMillis())
            put("tables", tables)
        }
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (has(key) && !isNull(key)) optString(key) else null

    private fun JSONObject.optLongOrNull(key: String): Long? =
        if (has(key) && !isNull(key)) optLong(key) else null

    private fun JSONObject.optIntOrNull(key: String): Int? =
        if (has(key) && !isNull(key)) optInt(key) else null

    // --- Serializers ---
    private fun EmployeeEntity.toJson() = JSONObject().apply {
        put("id", id); put("fullName", fullName); put("department", department)
        put("roleTitle", roleTitle); put("phone", phone); put("baseSalary", baseSalary)
        put("salaryType", salaryType.name); put("startDate", startDate); put("isActive", isActive)
        put("nationalId", nationalId); put("sgkEntryDate", sgkEntryDate)
        put("sgkJobCode", sgkJobCode); put("iban", iban)
    }

    private fun AttendanceEntity.toJson() = JSONObject().apply {
        put("id", id); put("employeeId", employeeId); put("date", date)
        put("status", status.name); put("arrivalTime", arrivalTime); put("departureTime", departureTime)
        put("lateMinutes", lateMinutes); put("earlyMinutes", earlyMinutes)
        put("overtimeMinutes", overtimeMinutes); put("note", note)
        put("isExplicitlyMarked", isExplicitlyMarked)
    }

    private fun CompanySettingsEntity.toJson() = JSONObject().apply {
        put("id", id); put("companyName", companyName); put("workDaysOfWeek", workDaysOfWeek)
        put("shiftStartTime", shiftStartTime); put("shiftEndTime", shiftEndTime)
        put("lunchBreakMinutes", lunchBreakMinutes); put("gracePeriodMinutes", gracePeriodMinutes)
        put("overtimeMultiplier", overtimeMultiplier); put("monthlyStandardWorkDays", monthlyStandardWorkDays)
        put("deductLateArrivals", deductLateArrivals); put("deductEarlyLeaves", deductEarlyLeaves)
        put("salaryPaymentDay", salaryPaymentDay); put("salaryPaymentReminderEnabled", salaryPaymentReminderEnabled)
        put("foremanEmail", foremanEmail); put("foremanName", foremanName); put("foremanPhone", foremanPhone)
        put("foremanAccessEnabled", foremanAccessEnabled)
        put("accountantEmail", accountantEmail); put("accountantName", accountantName)
        put("accountantPhone", accountantPhone); put("accountantAccessEnabled", accountantAccessEnabled)
        put("payExtraForHolidayWork", payExtraForHolidayWork)
    }

    private fun SalaryAdjustmentEntity.toJson() = JSONObject().apply {
        put("id", id); put("employeeId", employeeId); put("yearMonth", yearMonth)
        put("type", type.name); put("amount", amount); put("note", note); put("date", date)
    }

    private fun UserAccountEntity.toJson() = JSONObject().apply {
        put("id", id); put("email", email); put("displayName", displayName); put("photoUrl", photoUrl)
        put("password", password); put("firstLoginTimestamp", firstLoginTimestamp)
        put("trialDurationDays", trialDurationDays); put("trialEndTimestamp", trialEndTimestamp)
        put("isSubscriptionActive", isSubscriptionActive); put("subscriptionPlanName", subscriptionPlanName)
        put("subscriptionPrice", subscriptionPrice); put("subscriptionCurrency", subscriptionCurrency)
        put("subscriptionStartTimestamp", subscriptionStartTimestamp)
        put("subscriptionEndTimestamp", subscriptionEndTimestamp)
        put("companyName", companyName); put("taxOffice", taxOffice)
        put("taxNumber", taxNumber); put("billingAddress", billingAddress)
        put("lastPaymentMethod", lastPaymentMethod); put("lastPaymentTransactionId", lastPaymentTransactionId)
        put("lastPaymentTimestamp", lastPaymentTimestamp)
    }

    private fun PaymentTransactionEntity.toJson() = JSONObject().apply {
        put("id", id); put("transactionId", transactionId); put("invoiceNumber", invoiceNumber)
        put("timestamp", timestamp); put("formattedDate", formattedDate); put("amount", amount)
        put("months", months); put("planName", planName); put("paymentMethod", paymentMethod)
        put("status", status); put("companyName", companyName); put("taxOffice", taxOffice)
        put("taxNumber", taxNumber); put("subtotal", subtotal); put("kdvAmount", kdvAmount)
    }

    private fun JobBatchEntity.toJson() = JSONObject().apply {
        put("id", id); put("batchCode", batchCode); put("clientName", clientName)
        put("itemName", itemName); put("targetQuantity", targetQuantity); put("unitPrice", unitPrice)
        put("startDate", startDate); put("deadlineDate", deadlineDate); put("status", status)
        put("note", note); put("createdAt", createdAt)
    }

    private fun BatchOutputEntity.toJson() = JSONObject().apply {
        put("id", id); put("batchId", batchId); put("outputDate", outputDate)
        put("quantity", quantity); put("note", note); put("loggedAt", loggedAt)
    }

    private fun ExpenseEntity.toJson() = JSONObject().apply {
        put("id", id); put("title", title); put("category", category); put("amount", amount)
        put("date", date); put("yearMonth", yearMonth); put("isRecurring", isRecurring)
        put("note", note); put("workshopId", workshopId); put("createdBy", createdBy)
        put("createdAt", createdAt)
    }

    private fun PromoCodeEntity.toJson() = JSONObject().apply {
        put("id", id); put("code", code); put("discountType", discountType.name)
        put("discountValue", discountValue); put("usageType", usageType.name)
        put("expiryDate", expiryDate); put("expiryTimestamp", expiryTimestamp)
        put("usageCount", usageCount); put("maxUses", maxUses); put("isActive", isActive)
        put("createdAt", createdAt); put("note", note)
    }

    private fun WorkshopEntity.toJson() = JSONObject().apply {
        put("id", id); put("workshopName", workshopName); put("ownerName", ownerName)
        put("ownerEmail", ownerEmail); put("ownerPhone", ownerPhone)
        put("registeredStaffCount", registeredStaffCount); put("departmentCount", departmentCount)
        put("fullAddress", fullAddress); put("cityDistrict", cityDistrict)
        put("licenseStatus", licenseStatus); put("licensePlanName", licensePlanName)
        put("licenseEndTimestamp", licenseEndTimestamp); put("lastActiveDate", lastActiveDate)
        put("monthlyProductionPieces", monthlyProductionPieces)
        put("monthlyTotalRevenue", monthlyTotalRevenue); put("monthlyExpenses", monthlyExpenses)
        put("monthlyStaffSalaries", monthlyStaffSalaries); put("monthlyFasonIncome", monthlyFasonIncome)
        put("monthlyFasonExpense", monthlyFasonExpense); put("activeFasonJobsCount", activeFasonJobsCount)
        put("fasonDetailsSummary", fasonDetailsSummary); put("latitude", latitude); put("longitude", longitude)
        put("createdAt", createdAt); put("firstUsageTimestamp", firstUsageTimestamp)
        put("totalPlatformSpent", totalPlatformSpent)
        put("totalPaidTransactionsCount", totalPaidTransactionsCount)
        put("foremanEmail", foremanEmail); put("accountantEmail", accountantEmail)
    }

    private fun IncomeEntity.toJson() = JSONObject().apply {
        put("id", id); put("title", title); put("category", category); put("amount", amount)
        put("date", date); put("yearMonth", yearMonth); put("batchId", batchId)
        put("clientName", clientName); put("paymentMethod", paymentMethod)
        put("note", note); put("createdAt", createdAt)
    }

    private fun SalaryPaymentRecordEntity.toJson() = JSONObject().apply {
        put("id", id); put("employeeId", employeeId); put("yearMonth", yearMonth)
        put("isPaid", isPaid); put("paidAmount", paidAmount); put("paymentDate", paymentDate)
        put("paymentMethod", paymentMethod); put("expenseId", expenseId)
        put("note", note); put("recordedAt", recordedAt)
    }

    private fun ReferralProfileEntity.toJson() = JSONObject().apply {
        put("id", id); put("referralCode", referralCode); put("invitedCount", invitedCount)
        put("targetCount", targetCount); put("rewardEarned", rewardEarned)
        put("rewardClaimed", rewardClaimed); put("rewardDurationMonths", rewardDurationMonths)
        put("rewardClaimedTimestamp", rewardClaimedTimestamp)
        put("enteredReferralCode", enteredReferralCode)
        put("enteredCodeBonusDays", enteredCodeBonusDays); put("enteredTimestamp", enteredTimestamp)
        put("lastUpdated", lastUpdated)
    }

    private fun ReferralFriendEntity.toJson() = JSONObject().apply {
        put("id", id); put("friendName", friendName); put("workshopName", workshopName)
        put("phoneOrEmail", phoneOrEmail); put("inviteDate", inviteDate)
        put("inviteTimestamp", inviteTimestamp); put("status", status)
        put("referralCodeUsed", referralCodeUsed)
    }

    private fun AuditLogEntity.toJson() = JSONObject().apply {
        put("id", id); put("userName", userName); put("userRole", userRole)
        put("userEmail", userEmail); put("actionType", actionType)
        put("description", description); put("targetItem", targetItem)
        put("timestamp", timestamp); put("formattedDate", formattedDate); put("workshopId", workshopId)
    }

    // --- Deserializers ---
    private fun parseEmployees(arr: JSONArray?): List<EmployeeEntity> =
        arr.mapObjects { o ->
            EmployeeEntity(
                id = o.optLong("id", 0L),
                fullName = o.optString("fullName", ""),
                department = o.optString("department", ""),
                roleTitle = o.optString("roleTitle", ""),
                phone = o.optString("phone", ""),
                baseSalary = o.optDouble("baseSalary", 0.0),
                salaryType = runCatching { SalaryType.valueOf(o.optString("salaryType")) }.getOrDefault(SalaryType.MONTHLY),
                startDate = o.optString("startDate", ""),
                isActive = o.optBoolean("isActive", true),
                nationalId = o.optString("nationalId", ""),
                sgkEntryDate = o.optString("sgkEntryDate", ""),
                sgkJobCode = o.optString("sgkJobCode", ""),
                iban = o.optString("iban", "")
            )
        }

    private fun parseAttendance(arr: JSONArray?): List<AttendanceEntity> =
        arr.mapObjects { o ->
            AttendanceEntity(
                id = o.optLong("id", 0L),
                employeeId = o.optLong("employeeId", 0L),
                date = o.optString("date", ""),
                status = runCatching { AttendanceStatus.valueOf(o.optString("status")) }.getOrDefault(AttendanceStatus.PRESENT),
                arrivalTime = o.optStringOrNull("arrivalTime"),
                departureTime = o.optStringOrNull("departureTime"),
                lateMinutes = o.optInt("lateMinutes", 0),
                earlyMinutes = o.optInt("earlyMinutes", 0),
                overtimeMinutes = o.optInt("overtimeMinutes", 0),
                note = o.optStringOrNull("note"),
                isExplicitlyMarked = o.optBoolean("isExplicitlyMarked", true)
            )
        }

    private fun parseSettings(arr: JSONArray?): CompanySettingsEntity? =
        arr.mapObjects { o ->
            CompanySettingsEntity(
                id = o.optInt("id", 1),
                companyName = o.optString("companyName", "Örnek Tekstil Sanayi ve Ticaret"),
                workDaysOfWeek = o.optString("workDaysOfWeek", "1,2,3,4,5,6"),
                shiftStartTime = o.optString("shiftStartTime", "08:30"),
                shiftEndTime = o.optString("shiftEndTime", "18:30"),
                lunchBreakMinutes = o.optInt("lunchBreakMinutes", 60),
                gracePeriodMinutes = o.optInt("gracePeriodMinutes", 5),
                overtimeMultiplier = o.optDouble("overtimeMultiplier", 1.5),
                monthlyStandardWorkDays = o.optInt("monthlyStandardWorkDays", 26),
                deductLateArrivals = o.optBoolean("deductLateArrivals", true),
                deductEarlyLeaves = o.optBoolean("deductEarlyLeaves", true),
                salaryPaymentDay = o.optInt("salaryPaymentDay", 5),
                salaryPaymentReminderEnabled = o.optBoolean("salaryPaymentReminderEnabled", true),
                foremanEmail = o.optString("foremanEmail", ""),
                foremanName = o.optString("foremanName", ""),
                foremanPhone = o.optString("foremanPhone", ""),
                foremanAccessEnabled = o.optBoolean("foremanAccessEnabled", false),
                accountantEmail = o.optString("accountantEmail", ""),
                accountantName = o.optString("accountantName", ""),
                accountantPhone = o.optString("accountantPhone", ""),
                accountantAccessEnabled = o.optBoolean("accountantAccessEnabled", false),
                payExtraForHolidayWork = o.optBoolean("payExtraForHolidayWork", true)
            )
        }.firstOrNull()

    private fun parseAdjustments(arr: JSONArray?): List<SalaryAdjustmentEntity> =
        arr.mapObjects { o ->
            SalaryAdjustmentEntity(
                id = o.optLong("id", 0L),
                employeeId = o.optLong("employeeId", 0L),
                yearMonth = o.optString("yearMonth", ""),
                type = runCatching { AdjustmentType.valueOf(o.optString("type")) }.getOrDefault(AdjustmentType.ADVANCE),
                amount = o.optDouble("amount", 0.0),
                note = o.optString("note", ""),
                date = o.optString("date", "")
            )
        }

    private fun parseUserAccount(arr: JSONArray?): UserAccountEntity? =
        arr.mapObjects { o ->
            UserAccountEntity(
                id = o.optInt("id", 1),
                email = o.optString("email", ""),
                displayName = o.optString("displayName", ""),
                photoUrl = o.optStringOrNull("photoUrl"),
                password = o.optString("password", ""),
                firstLoginTimestamp = o.optLong("firstLoginTimestamp", System.currentTimeMillis()),
                trialDurationDays = o.optInt("trialDurationDays", 40),
                trialEndTimestamp = o.optLong("trialEndTimestamp", System.currentTimeMillis()),
                isSubscriptionActive = o.optBoolean("isSubscriptionActive", false),
                subscriptionPlanName = o.optString("subscriptionPlanName", "Aylık Tekstil Atölye & Fabrika Lisansı"),
                subscriptionPrice = o.optDouble("subscriptionPrice", 2000.0),
                subscriptionCurrency = o.optString("subscriptionCurrency", "TL"),
                subscriptionStartTimestamp = o.optLongOrNull("subscriptionStartTimestamp"),
                subscriptionEndTimestamp = o.optLongOrNull("subscriptionEndTimestamp"),
                companyName = o.optStringOrNull("companyName"),
                taxOffice = o.optStringOrNull("taxOffice"),
                taxNumber = o.optStringOrNull("taxNumber"),
                billingAddress = o.optStringOrNull("billingAddress"),
                lastPaymentMethod = o.optStringOrNull("lastPaymentMethod"),
                lastPaymentTransactionId = o.optStringOrNull("lastPaymentTransactionId"),
                lastPaymentTimestamp = o.optLongOrNull("lastPaymentTimestamp")
            )
        }.firstOrNull()

    private fun parseTransactions(arr: JSONArray?): List<PaymentTransactionEntity> =
        arr.mapObjects { o ->
            PaymentTransactionEntity(
                id = o.optLong("id", 0L),
                transactionId = o.optString("transactionId", ""),
                invoiceNumber = o.optString("invoiceNumber", ""),
                timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                formattedDate = o.optString("formattedDate", ""),
                amount = o.optDouble("amount", 0.0),
                months = o.optInt("months", 1),
                planName = o.optString("planName", ""),
                paymentMethod = o.optString("paymentMethod", ""),
                status = o.optString("status", "Başarılı / Onaylandı"),
                companyName = o.optString("companyName", ""),
                taxOffice = o.optString("taxOffice", ""),
                taxNumber = o.optString("taxNumber", ""),
                subtotal = o.optDouble("subtotal", 0.0),
                kdvAmount = o.optDouble("kdvAmount", 0.0)
            )
        }

    private fun parseBatches(arr: JSONArray?): List<JobBatchEntity> =
        arr.mapObjects { o ->
            JobBatchEntity(
                id = o.optLong("id", 0L),
                batchCode = o.optString("batchCode", ""),
                clientName = o.optString("clientName", ""),
                itemName = o.optString("itemName", ""),
                targetQuantity = o.optInt("targetQuantity", 0),
                unitPrice = o.optDouble("unitPrice", 0.0),
                startDate = o.optString("startDate", ""),
                deadlineDate = o.optString("deadlineDate", ""),
                status = o.optString("status", "ACTIVE"),
                note = o.optStringOrNull("note"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }

    private fun parseOutputs(arr: JSONArray?): List<BatchOutputEntity> =
        arr.mapObjects { o ->
            BatchOutputEntity(
                id = o.optLong("id", 0L),
                batchId = o.optLong("batchId", 0L),
                outputDate = o.optString("outputDate", ""),
                quantity = o.optInt("quantity", 0),
                note = o.optStringOrNull("note"),
                loggedAt = o.optLong("loggedAt", System.currentTimeMillis())
            )
        }

    private fun parseExpenses(arr: JSONArray?): List<ExpenseEntity> =
        arr.mapObjects { o ->
            ExpenseEntity(
                id = o.optLong("id", 0L),
                title = o.optString("title", ""),
                category = o.optString("category", ""),
                amount = o.optDouble("amount", 0.0),
                date = o.optString("date", ""),
                yearMonth = o.optString("yearMonth", ""),
                isRecurring = o.optBoolean("isRecurring", false),
                note = o.optStringOrNull("note"),
                workshopId = o.optStringOrNull("workshopId"),
                createdBy = o.optStringOrNull("createdBy"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }

    private fun parsePromos(arr: JSONArray?): List<PromoCodeEntity> =
        arr.mapObjects { o ->
            PromoCodeEntity(
                id = o.optLong("id", 0L),
                code = o.optString("code", ""),
                discountType = runCatching { DiscountType.valueOf(o.optString("discountType")) }.getOrDefault(DiscountType.PERCENTAGE),
                discountValue = o.optDouble("discountValue", 0.0),
                usageType = runCatching { PromoUsageType.valueOf(o.optString("usageType")) }.getOrDefault(PromoUsageType.MULTI_USE),
                expiryDate = o.optString("expiryDate", "2026-12-31"),
                expiryTimestamp = o.optLong("expiryTimestamp", System.currentTimeMillis()),
                usageCount = o.optInt("usageCount", 0),
                maxUses = o.optIntOrNull("maxUses"),
                isActive = o.optBoolean("isActive", true),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                note = o.optStringOrNull("note")
            )
        }

    private fun parseWorkshops(arr: JSONArray?): List<WorkshopEntity> =
        arr.mapObjects { o ->
            WorkshopEntity(
                id = o.optLong("id", 0L),
                workshopName = o.optString("workshopName", ""),
                ownerName = o.optString("ownerName", ""),
                ownerEmail = o.optString("ownerEmail", ""),
                ownerPhone = o.optString("ownerPhone", ""),
                registeredStaffCount = o.optInt("registeredStaffCount", 12),
                departmentCount = o.optInt("departmentCount", 4),
                fullAddress = o.optString("fullAddress", ""),
                cityDistrict = o.optString("cityDistrict", ""),
                licenseStatus = o.optString("licenseStatus", "ACTIVE_PAID"),
                licensePlanName = o.optString("licensePlanName", ""),
                licenseEndTimestamp = o.optLong("licenseEndTimestamp", System.currentTimeMillis()),
                lastActiveDate = o.optString("lastActiveDate", ""),
                monthlyProductionPieces = o.optInt("monthlyProductionPieces", 0),
                monthlyTotalRevenue = o.optDouble("monthlyTotalRevenue", 0.0),
                monthlyExpenses = o.optDouble("monthlyExpenses", 0.0),
                monthlyStaffSalaries = o.optDouble("monthlyStaffSalaries", 0.0),
                monthlyFasonIncome = o.optDouble("monthlyFasonIncome", 0.0),
                monthlyFasonExpense = o.optDouble("monthlyFasonExpense", 0.0),
                activeFasonJobsCount = o.optInt("activeFasonJobsCount", 0),
                fasonDetailsSummary = o.optString("fasonDetailsSummary", ""),
                latitude = o.optDouble("latitude", 41.0182),
                longitude = o.optDouble("longitude", 28.8924),
                createdAt = o.optLong("createdAt", System.currentTimeMillis()),
                firstUsageTimestamp = o.optLong("firstUsageTimestamp", System.currentTimeMillis()),
                totalPlatformSpent = o.optDouble("totalPlatformSpent", 0.0),
                totalPaidTransactionsCount = o.optInt("totalPaidTransactionsCount", 0),
                foremanEmail = o.optString("foremanEmail", ""),
                accountantEmail = o.optString("accountantEmail", "")
            )
        }

    private fun parseIncomes(arr: JSONArray?): List<IncomeEntity> =
        arr.mapObjects { o ->
            IncomeEntity(
                id = o.optLong("id", 0L),
                title = o.optString("title", ""),
                category = o.optString("category", ""),
                amount = o.optDouble("amount", 0.0),
                date = o.optString("date", ""),
                yearMonth = o.optString("yearMonth", ""),
                batchId = o.optLongOrNull("batchId"),
                clientName = o.optStringOrNull("clientName"),
                paymentMethod = o.optString("paymentMethod", "Banka / Havale"),
                note = o.optStringOrNull("note"),
                createdAt = o.optLong("createdAt", System.currentTimeMillis())
            )
        }

    private fun parsePaymentRecords(arr: JSONArray?): List<SalaryPaymentRecordEntity> =
        arr.mapObjects { o ->
            SalaryPaymentRecordEntity(
                id = o.optLong("id", 0L),
                employeeId = o.optLong("employeeId", 0L),
                yearMonth = o.optString("yearMonth", ""),
                isPaid = o.optBoolean("isPaid", true),
                paidAmount = o.optDouble("paidAmount", 0.0),
                paymentDate = o.optString("paymentDate", ""),
                paymentMethod = o.optString("paymentMethod", "Banka / Havale"),
                expenseId = o.optLongOrNull("expenseId"),
                note = o.optStringOrNull("note"),
                recordedAt = o.optLong("recordedAt", System.currentTimeMillis())
            )
        }

    private fun parseReferralProfile(arr: JSONArray?): ReferralProfileEntity? =
        arr.mapObjects { o ->
            ReferralProfileEntity(
                id = o.optLong("id", 1L),
                referralCode = o.optString("referralCode", "TEKSTIL-8492"),
                invitedCount = o.optInt("invitedCount", 0),
                targetCount = o.optInt("targetCount", 10),
                rewardEarned = o.optBoolean("rewardEarned", false),
                rewardClaimed = o.optBoolean("rewardClaimed", false),
                rewardDurationMonths = o.optInt("rewardDurationMonths", 3),
                rewardClaimedTimestamp = o.optLongOrNull("rewardClaimedTimestamp"),
                enteredReferralCode = o.optStringOrNull("enteredReferralCode"),
                enteredCodeBonusDays = o.optInt("enteredCodeBonusDays", 14),
                enteredTimestamp = o.optLongOrNull("enteredTimestamp"),
                lastUpdated = o.optLong("lastUpdated", System.currentTimeMillis())
            )
        }.firstOrNull()

    private fun parseReferralFriends(arr: JSONArray?): List<ReferralFriendEntity> =
        arr.mapObjects { o ->
            ReferralFriendEntity(
                id = o.optLong("id", 0L),
                friendName = o.optString("friendName", ""),
                workshopName = o.optString("workshopName", ""),
                phoneOrEmail = o.optString("phoneOrEmail", ""),
                inviteDate = o.optString("inviteDate", ""),
                inviteTimestamp = o.optLong("inviteTimestamp", System.currentTimeMillis()),
                status = o.optString("status", "Kayıt Oldu & Aktif"),
                referralCodeUsed = o.optString("referralCodeUsed", "")
            )
        }

    private fun parseAuditLogs(arr: JSONArray?): List<AuditLogEntity> =
        arr.mapObjects { o ->
            AuditLogEntity(
                id = o.optLong("id", 0L),
                userName = o.optString("userName", ""),
                userRole = o.optString("userRole", ""),
                userEmail = o.optStringOrNull("userEmail"),
                actionType = o.optString("actionType", ""),
                description = o.optString("description", ""),
                targetItem = o.optStringOrNull("targetItem"),
                timestamp = o.optLong("timestamp", System.currentTimeMillis()),
                formattedDate = o.optString("formattedDate", ""),
                workshopId = o.optStringOrNull("workshopId")
            )
        }

    private inline fun <T> JSONArray?.mapObjects(transform: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        val result = ArrayList<T>(length())
        for (i in 0 until length()) {
            val obj = optJSONObject(i) ?: continue
            result.add(transform(obj))
        }
        return result
    }
}

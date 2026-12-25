package com.example.worker

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.local.AppDatabase
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * SyncWorker is a Jetpack WorkManager CoroutineWorker that automatically
 * synchronizes all local Room database tables to Firebase Firestore
 * when network connectivity (Wi-Fi or cellular) is available.
 */
class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val currentUser = try {
            FirebaseAuth.getInstance().currentUser
        } catch (_: Exception) {
            null
        }
        if (currentUser == null) {
            Log.d(TAG, "SyncWorker skipped: user is not authenticated yet.")
            return@withContext Result.success()
        }

        val prefs = applicationContext.getSharedPreferences("tekstil_puantaj_prefs", Context.MODE_PRIVATE)
        val database = AppDatabase.getDatabase(applicationContext)
        val storedCompanyId = prefs.getString("active_company_id", "")?.trim()?.lowercase().orEmpty()
        val companyId = storedCompanyId.ifBlank {
            database.userAccountDao().getUserAccountDirect()?.email?.trim()?.lowercase().orEmpty()
        }
        if (companyId.isBlank()) {
            Log.d(TAG, "SyncWorker skipped: active companyId is not set yet.")
            return@withContext Result.success()
        }

        Log.d(TAG, "SyncWorker started auto-syncing local Room data to Firestore (companyId=$companyId)...")

        try {
            val firestore = FirebaseFirestore.getInstance()

            val employees = database.employeeDao().getAllEmployeesDirect()
            val attendances = database.attendanceDao().getAllAttendanceDirect()
            val adjustments = database.salaryAdjustmentDao().getAllAdjustmentsDirect()
            val salaryRecords = database.salaryPaymentRecordDao().getAllRecordsDirect()
            val batches = database.jobBatchDao().getAllBatchesDirect()
            val outputs = database.batchOutputDao().getAllOutputsDirect()
            val expenses = database.expenseDao().getAllExpensesDirect()
            val incomes = database.incomeDao().getAllIncomesDirect()
            val settings = database.settingsDao().getSettingsDirect()

            var syncedCount = 0

            // 1. Employees -> "employees"
            for (emp in employees) {
                val data = hashMapOf<String, Any>(
                    "id" to emp.id,
                    "companyId" to companyId,
                    "ownerEmail" to companyId,
                    "fullName" to emp.fullName,
                    "department" to emp.department,
                    "roleTitle" to emp.roleTitle,
                    "phone" to emp.phone,
                    "nationalId" to emp.nationalId,
                    "sgkEntryDate" to emp.sgkEntryDate,
                    "sgkJobCode" to emp.sgkJobCode,
                    "iban" to emp.iban,
                    "baseSalary" to emp.baseSalary,
                    "salaryType" to emp.salaryType.name,
                    "startDate" to emp.startDate,
                    "isActive" to emp.isActive,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("employees")
                    .document("${companyId}_${emp.id}")
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            // 2. Attendances / Yoklamalar -> "yoklamalar"
            for (att in attendances) {
                val docId = "${companyId}_${att.employeeId}_${att.date}"
                val data = hashMapOf<String, Any?>(
                    "id" to docId,
                    "companyId" to companyId,
                    "employeeId" to att.employeeId,
                    "date" to att.date,
                    "status" to att.status.name,
                    "arrivalTime" to att.arrivalTime,
                    "departureTime" to att.departureTime,
                    "lateMinutes" to att.lateMinutes,
                    "earlyMinutes" to att.earlyMinutes,
                    "overtimeMinutes" to att.overtimeMinutes,
                    "note" to att.note,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("yoklamalar")
                    .document(docId)
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            // 3. Salary Adjustments (Avans/Kesinti/Prim) -> "avans_odemeler"
            for (adj in adjustments) {
                val docId = "${companyId}_adj_${adj.id}"
                val data = hashMapOf<String, Any?>(
                    "id" to adj.id,
                    "companyId" to companyId,
                    "recordType" to "AVANS_KESINTI_PRIM",
                    "type" to adj.type.name,
                    "employeeId" to adj.employeeId,
                    "yearMonth" to adj.yearMonth,
                    "amount" to adj.amount,
                    "note" to adj.note,
                    "date" to adj.date,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("avans_odemeler")
                    .document(docId)
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            // 4. Salary Payment Records -> "avans_odemeler"
            for (rec in salaryRecords) {
                val docId = "${companyId}_pay_${rec.employeeId}_${rec.yearMonth}"
                val data = hashMapOf<String, Any?>(
                    "id" to rec.id,
                    "companyId" to companyId,
                    "recordType" to "MAAS_ODEMESI",
                    "employeeId" to rec.employeeId,
                    "yearMonth" to rec.yearMonth,
                    "isPaid" to rec.isPaid,
                    "paidAmount" to rec.paidAmount,
                    "paymentDate" to rec.paymentDate,
                    "paymentMethod" to rec.paymentMethod,
                    "expenseId" to rec.expenseId,
                    "note" to rec.note,
                    "recordedAt" to rec.recordedAt,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("avans_odemeler")
                    .document(docId)
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            // 5. Job Batches (Fason Parti İşleri) -> "fason_isler"
            for (batch in batches) {
                val docId = "${companyId}_batch_${batch.id}"
                val data = hashMapOf<String, Any?>(
                    "id" to batch.id,
                    "companyId" to companyId,
                    "recordType" to "PARTI_IS",
                    "batchCode" to batch.batchCode,
                    "clientName" to batch.clientName,
                    "itemName" to batch.itemName,
                    "targetQuantity" to batch.targetQuantity,
                    "unitPrice" to batch.unitPrice,
                    "startDate" to batch.startDate,
                    "deadlineDate" to batch.deadlineDate,
                    "status" to batch.status,
                    "note" to batch.note,
                    "createdAt" to batch.createdAt,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("fason_isler")
                    .document(docId)
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            // 6. Batch Production Outputs -> "fason_isler"
            for (out in outputs) {
                val docId = "${companyId}_output_${out.id}"
                val data = hashMapOf<String, Any?>(
                    "id" to out.id,
                    "companyId" to companyId,
                    "recordType" to "URETIM_CIKTISI",
                    "batchId" to out.batchId,
                    "outputDate" to out.outputDate,
                    "quantity" to out.quantity,
                    "note" to out.note,
                    "loggedAt" to out.loggedAt,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("fason_isler")
                    .document(docId)
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            // 7. Workshop Expenses -> "giderler"
            for (exp in expenses) {
                val docId = "${companyId}_exp_${exp.id}"
                val data = hashMapOf<String, Any?>(
                    "id" to exp.id,
                    "companyId" to companyId,
                    "title" to exp.title,
                    "category" to exp.category,
                    "amount" to exp.amount,
                    "date" to exp.date,
                    "yearMonth" to exp.yearMonth,
                    "isRecurring" to exp.isRecurring,
                    "note" to exp.note,
                    "createdAt" to exp.createdAt,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("giderler")
                    .document(docId)
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            // 8. Incomes -> "gelirler"
            for (inc in incomes) {
                val docId = "${companyId}_inc_${inc.id}"
                val data = hashMapOf<String, Any?>(
                    "id" to inc.id,
                    "companyId" to companyId,
                    "title" to inc.title,
                    "category" to inc.category,
                    "amount" to inc.amount,
                    "date" to inc.date,
                    "yearMonth" to inc.yearMonth,
                    "batchId" to inc.batchId,
                    "clientName" to inc.clientName,
                    "paymentMethod" to inc.paymentMethod,
                    "note" to inc.note,
                    "createdAt" to inc.createdAt,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("gelirler")
                    .document(docId)
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            // 9. Company Settings -> "company_settings"
            if (settings != null) {
                val data = hashMapOf<String, Any>(
                    "id" to settings.id,
                    "companyId" to companyId,
                    "companyName" to settings.companyName,
                    "workDaysOfWeek" to settings.workDaysOfWeek,
                    "shiftStartTime" to settings.shiftStartTime,
                    "shiftEndTime" to settings.shiftEndTime,
                    "lunchBreakMinutes" to settings.lunchBreakMinutes,
                    "gracePeriodMinutes" to settings.gracePeriodMinutes,
                    "overtimeMultiplier" to settings.overtimeMultiplier,
                    "monthlyStandardWorkDays" to settings.monthlyStandardWorkDays,
                    "deductLateArrivals" to settings.deductLateArrivals,
                    "deductEarlyLeaves" to settings.deductEarlyLeaves,
                    "updatedAt" to System.currentTimeMillis()
                )
                firestore.collection("company_settings")
                    .document("${companyId}_settings")
                    .set(data, SetOptions.merge())
                    .awaitTask()
                syncedCount++
            }

            Log.i(TAG, "SyncWorker successfully uploaded $syncedCount records to Firestore.")
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "SyncWorker auto-sync deferred: ${e.message}")
            Result.retry()
        }
    }

    companion object {
        private const val TAG = "AutoSyncWorker"
        const val UNIQUE_WORK_ONE_TIME = "textile_auto_sync_onetime"
        const val UNIQUE_WORK_PERIODIC = "textile_auto_sync_periodic"

        /**
         * Enqueues automatic background sync with NETWORK_TYPE CONNECTED constraint.
         * Runs immediately whenever network connects, plus periodically every 15 minutes.
         */
        fun enqueueAutoSync(context: Context) {
            try {
                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

                // 1. One-time sync with network constraint (fires as soon as connected)
                val oneTimeSync = OneTimeWorkRequestBuilder<SyncWorker>()
                    .setConstraints(constraints)
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                    .build()

                WorkManager.getInstance(context).enqueueUniqueWork(
                    UNIQUE_WORK_ONE_TIME,
                    ExistingWorkPolicy.REPLACE,
                    oneTimeSync
                )

                // 2. Periodic sync (every 15 minutes with connected constraint)
                val periodicSync = PeriodicWorkRequestBuilder<SyncWorker>(15, TimeUnit.MINUTES)
                    .setConstraints(constraints)
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 1, TimeUnit.MINUTES)
                    .build()

                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    UNIQUE_WORK_PERIODIC,
                    ExistingPeriodicWorkPolicy.KEEP,
                    periodicSync
                )

                Log.d(TAG, "Auto-Sync WorkManager successfully configured and enqueued.")
            } catch (e: Exception) {
                Log.e(TAG, "Failed to enqueue WorkManager auto-sync: ${e.message}", e)
            }
        }
    }
}

/**
 * Extension helper to safely await Google Play Tasks in Coroutines
 */
private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { cont ->
    addOnSuccessListener { result ->
        if (cont.isActive) cont.resume(result)
    }
    addOnFailureListener { exception ->
        if (cont.isActive) cont.resumeWithException(exception)
    }
    addOnCanceledListener {
        if (cont.isActive) cont.cancel()
    }
}

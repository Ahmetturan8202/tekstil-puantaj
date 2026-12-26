package com.example.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.R
import com.example.data.local.AppDatabase
import com.example.util.TimeUtils
import java.util.Calendar
import java.util.concurrent.TimeUnit

/**
 * Her gün seçilen saatte çalışır: bugünkü yoklama tamamlanmadıysa bildirim gönderir.
 * Pazar günleri bildirim gönderilmez.
 */
class AttendanceReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val ctx = applicationContext
        if (!isEnabled(ctx)) return Result.success()
        val cal = Calendar.getInstance()
        if (cal.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) return Result.success()

        return runCatching {
            val db = AppDatabase.getDatabase(ctx)
            val active = db.employeeDao().getActiveEmployeesDirect()
            if (active.isEmpty()) return Result.success()
            val activeIds = active.map { it.id }.toSet()
            val today = TimeUtils.getTodayDateString()
            val marked = db.attendanceDao().getAttendanceForDateDirect(today)
                .count { it.employeeId in activeIds && it.isExplicitlyMarked }
            val missing = active.size - marked
            if (missing > 0) {
                notify(
                    ctx,
                    title = "Bugünkü yoklama alınmadı",
                    body = if (marked == 0) "Bugün henüz kimse işaretlenmedi. Yoklamayı almak için dokunun."
                    else "$missing kişinin yoklaması eksik. Tamamlamak için dokunun."
                )
            }
            Result.success()
        }.getOrElse { Result.success() }
    }

    companion object {
        private const val WORK_NAME = "attendance_daily_reminder"
        private const val CHANNEL_ID = "yoklama_hatirlatma"
        private const val PREFS = "reminder_prefs"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_HOUR = "hour"
        private const val NOTIFICATION_ID = 4711

        fun isEnabled(context: Context): Boolean =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ENABLED, true)

        fun hour(context: Context): Int =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt(KEY_HOUR, 10)

        fun save(context: Context, enabled: Boolean, hour: Int) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putBoolean(KEY_ENABLED, enabled)
                .putInt(KEY_HOUR, hour)
                .apply()
            schedule(context, replace = true)
        }

        /** Günlük hatırlatmayı planlar. replace=false ise mevcut plan korunur. */
        fun schedule(context: Context, replace: Boolean) {
            runCatching {
                val wm = WorkManager.getInstance(context)
                if (!isEnabled(context)) {
                    wm.cancelUniqueWork(WORK_NAME)
                    return
                }
                val now = Calendar.getInstance()
                val next = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour(context))
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                    if (!after(now)) add(Calendar.DAY_OF_MONTH, 1)
                }
                val delay = next.timeInMillis - now.timeInMillis
                val request = PeriodicWorkRequestBuilder<AttendanceReminderWorker>(24, TimeUnit.HOURS)
                    .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                    .build()
                wm.enqueueUniquePeriodicWork(
                    WORK_NAME,
                    if (replace) ExistingPeriodicWorkPolicy.UPDATE else ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
            }
        }

        private fun notify(context: Context, title: String, body: String) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                if (nm.getNotificationChannel(CHANNEL_ID) == null) {
                    nm.createNotificationChannel(
                        NotificationChannel(CHANNEL_ID, "Yoklama hatırlatması", NotificationManager.IMPORTANCE_DEFAULT).apply {
                            description = "Yoklama alınmadığında günlük hatırlatma"
                        }
                    )
                }
            }
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pi = PendingIntent.getActivity(context, NOTIFICATION_ID, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setAutoCancel(true)
                .setContentIntent(pi)
                .build()
            runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
        }
    }
}

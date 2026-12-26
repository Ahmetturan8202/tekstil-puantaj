package com.example

import android.app.Application
import android.util.Log
import com.example.worker.SyncWorker

class AttendanceApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        Log.i("AttendanceApplication", "Application started. Initializing WorkManager Auto-Sync...")
        // Schedule auto-sync with NetworkType.CONNECTED constraint
        SyncWorker.enqueueAutoSync(this)
        // Gunluk yoklama hatirlatmasi (mevcut plani korur)
        com.example.worker.AttendanceReminderWorker.schedule(this, replace = false)
    }
}

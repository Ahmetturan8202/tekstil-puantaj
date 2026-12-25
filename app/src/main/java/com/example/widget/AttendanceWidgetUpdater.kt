package com.example.widget

import android.content.Context
import androidx.glance.appwidget.updateAll

object AttendanceWidgetUpdater {
    suspend fun updateAll(context: Context) {
        try {
            AttendanceGlanceWidget().updateAll(context.applicationContext)
        } catch (_: Exception) {
            // Widget pinned olmayabilir veya sistem güncellemeyi erteleyebilir
        }
    }
}

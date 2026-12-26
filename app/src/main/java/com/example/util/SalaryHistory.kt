package com.example.util

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * İşçi başına maaş değişikliği geçmişi (cihazda saklanır).
 * Her kayıt: tarih, eski ücret, yeni ücret ve kısa açıklama (ör. "Toplu zam %20").
 */
object SalaryHistory {
    private const val PREFS = "salary_history"

    data class Entry(val date: String, val oldSalary: Double, val newSalary: Double, val note: String) {
        val percent: Double get() = if (oldSalary > 0) (newSalary / oldSalary - 1.0) * 100.0 else 0.0
    }

    private fun key(employeeId: Long) = "emp_$employeeId"

    fun record(context: Context, employeeId: Long, oldSalary: Double, newSalary: Double, note: String) {
        if (employeeId <= 0L || oldSalary == newSalary) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = runCatching { JSONArray(prefs.getString(key(employeeId), "[]")) }.getOrDefault(JSONArray())
        arr.put(
            JSONObject()
                .put("date", TimeUtils.getTodayDateString())
                .put("old", oldSalary)
                .put("new", newSalary)
                .put("note", note)
        )
        // En fazla son 30 kayıt tutulur
        val trimmed = JSONArray()
        val start = (arr.length() - 30).coerceAtLeast(0)
        for (i in start until arr.length()) trimmed.put(arr.get(i))
        prefs.edit().putString(key(employeeId), trimmed.toString()).apply()
    }

    /** En yeni kayıt başta. */
    fun entries(context: Context, employeeId: Long): List<Entry> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = runCatching { JSONArray(prefs.getString(key(employeeId), "[]")) }.getOrDefault(JSONArray())
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            Entry(o.optString("date"), o.optDouble("old"), o.optDouble("new"), o.optString("note"))
        }.reversed()
    }
}

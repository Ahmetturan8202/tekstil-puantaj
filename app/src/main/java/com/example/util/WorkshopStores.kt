package com.example.util

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Makine bakım takibi (cihazda saklanır, ücretsiz, internet gerekmez).
 * Her makinenin son bakım tarihi ve bakım aralığı tutulur; bir sonraki bakım günü hesaplanır.
 */
object MachineStore {
    private const val PREFS = "workshop_machines"
    private const val KEY = "list"

    val TYPES = listOf("Düz makine", "Overlok", "Reçme", "İlik-düğme", "Ütü / pres", "Kesim", "Diğer")
    val INTERVALS = listOf(30, 60, 90, 180)

    data class Machine(
        val id: Long,
        val name: String,
        val type: String,
        val lastMaintenance: String,
        val intervalDays: Int,
        val note: String = ""
    ) {
        val nextDue: LocalDate?
            get() = runCatching { LocalDate.parse(lastMaintenance).plusDays(intervalDays.toLong()) }.getOrNull()

        /** Bugünden bir sonraki bakıma kalan gün (geçtiyse eksi). */
        fun daysLeft(today: LocalDate = LocalDate.now()): Int? =
            nextDue?.let { ChronoUnit.DAYS.between(today, it).toInt() }
    }

    fun all(context: Context): List<Machine> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = runCatching { JSONArray(prefs.getString(KEY, "[]")) }.getOrDefault(JSONArray())
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            Machine(
                id = o.optLong("id"),
                name = o.optString("name"),
                type = o.optString("type", "Diğer"),
                lastMaintenance = o.optString("last"),
                intervalDays = o.optInt("interval", 90).coerceAtLeast(1),
                note = o.optString("note")
            )
        }.sortedBy { it.daysLeft() ?: Int.MAX_VALUE }
    }

    private fun save(context: Context, list: List<Machine>) {
        val arr = JSONArray()
        list.forEach { m ->
            arr.put(
                JSONObject()
                    .put("id", m.id)
                    .put("name", m.name)
                    .put("type", m.type)
                    .put("last", m.lastMaintenance)
                    .put("interval", m.intervalDays)
                    .put("note", m.note)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }

    fun upsert(context: Context, machine: Machine) {
        val list = all(context).filterNot { it.id == machine.id } + machine
        save(context, list)
    }

    fun delete(context: Context, id: Long) = save(context, all(context).filterNot { it.id == id })

    fun markDone(context: Context, id: Long) {
        val today = LocalDate.now().toString()
        save(context, all(context).map { if (it.id == id) it.copy(lastMaintenance = today) else it })
    }

    /** Bakımı 3 gün içinde gelen ya da geçmiş makineler. */
    fun due(context: Context, withinDays: Int = 3): List<Machine> =
        all(context).filter { (it.daysLeft() ?: Int.MAX_VALUE) <= withinDays }
}

/**
 * Atölye defteri: günün önemli olayları (arıza, elektrik kesintisi, kalite sorunu, sipariş notu...).
 * Cihazda saklanır, en fazla 300 kayıt.
 */
object LogbookStore {
    private const val PREFS = "workshop_logbook"
    private const val KEY = "entries"
    private const val MAX = 300

    val CATEGORIES = listOf("Genel", "Arıza", "Elektrik / su", "Sipariş", "Kalite", "İş güvenliği")

    data class Entry(val id: Long, val date: String, val time: String, val category: String, val text: String)

    fun all(context: Context): List<Entry> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val arr = runCatching { JSONArray(prefs.getString(KEY, "[]")) }.getOrDefault(JSONArray())
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            Entry(o.optLong("id"), o.optString("date"), o.optString("time"), o.optString("cat", "Genel"), o.optString("text"))
        }.sortedWith(compareByDescending<Entry> { it.date }.thenByDescending { it.time })
    }

    private fun save(context: Context, list: List<Entry>) {
        val arr = JSONArray()
        list.sortedWith(compareByDescending<Entry> { it.date }.thenByDescending { it.time }).take(MAX).forEach { e ->
            arr.put(JSONObject().put("id", e.id).put("date", e.date).put("time", e.time).put("cat", e.category).put("text", e.text))
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, arr.toString()).apply()
    }

    fun add(context: Context, category: String, text: String) {
        val now = java.time.LocalDateTime.now()
        val entry = Entry(
            id = System.currentTimeMillis(),
            date = now.toLocalDate().toString(),
            time = String.format(java.util.Locale.US, "%02d:%02d", now.hour, now.minute),
            category = category,
            text = text.trim()
        )
        save(context, all(context) + entry)
    }

    fun delete(context: Context, id: Long) = save(context, all(context).filterNot { it.id == id })

    fun todayCount(context: Context): Int {
        val today = LocalDate.now().toString()
        return all(context).count { it.date == today }
    }
}

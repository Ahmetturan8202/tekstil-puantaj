package com.example.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object TimeUtils {
    private val turkishLocale = Locale("tr", "TR")
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDateFormat = SimpleDateFormat("d MMMM yyyy, EEEE", turkishLocale)
    private val shortDisplayDateFormat = SimpleDateFormat("d MMM, EEE", turkishLocale)
    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.US)
    private val monthDisplayFormat = SimpleDateFormat("MMMM yyyy", turkishLocale)
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.US)

    fun getTodayDateString(): String {
        return dateFormat.format(Date())
    }

    fun getNowDateTimeString(): String {
        return SimpleDateFormat("dd.MM.yyyy HH:mm:ss", turkishLocale).format(Date())
    }

    fun getCurrentYearMonth(): String {
        return monthFormat.format(Date())
    }

    fun formatDateToDisplay(dateString: String): String {
        return try {
            val date = dateFormat.parse(dateString) ?: return dateString
            displayDateFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatDateToShortDisplay(dateString: String): String {
        return try {
            val date = dateFormat.parse(dateString) ?: return dateString
            shortDisplayDateFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun formatYearMonthToDisplay(yearMonth: String): String {
        return try {
            val date = monthFormat.parse(yearMonth) ?: return yearMonth
            monthDisplayFormat.format(date).replaceFirstChar { it.uppercase(turkishLocale) }
        } catch (e: Exception) {
            yearMonth
        }
    }

    fun getDayOfWeek(dateString: String): Int {
        return try {
            val date = dateFormat.parse(dateString) ?: return 1
            val cal = Calendar.getInstance()
            cal.time = date
            var dow = cal.get(Calendar.DAY_OF_WEEK) // 1=Sun, 2=Mon ... 7=Sat
            if (dow == Calendar.SUNDAY) 7 else dow - 1 // Return 1=Mon, 2=Tue ... 7=Sun
        } catch (e: Exception) {
            1
        }
    }

    fun getDayName(dayOfWeek: Int): String {
        return when (dayOfWeek) {
            1 -> "Pazartesi"
            2 -> "Salı"
            3 -> "Çarşamba"
            4 -> "Perşembe"
            5 -> "Cuma"
            6 -> "Cumartesi"
            7 -> "Pazar"
            else -> ""
        }
    }

    fun getDaysInMonth(yearMonth: String): List<String> {
        val days = mutableListOf<String>()
        try {
            val parts = yearMonth.split("-")
            val year = parts[0].toInt()
            val month = parts[1].toInt() - 1 // 0-based
            val cal = Calendar.getInstance()
            cal.set(year, month, 1)
            val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

            for (day in 1..maxDay) {
                days.add(String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day))
            }
        } catch (e: Exception) {
            // fallback
        }
        return days
    }

    fun getPreviousMonth(yearMonth: String): String {
        return try {
            val date = monthFormat.parse(yearMonth) ?: Date()
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.MONTH, -1)
            monthFormat.format(cal.time)
        } catch (e: Exception) {
            yearMonth
        }
    }

    fun getNextMonth(yearMonth: String): String {
        return try {
            val date = monthFormat.parse(yearMonth) ?: Date()
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.MONTH, 1)
            monthFormat.format(cal.time)
        } catch (e: Exception) {
            yearMonth
        }
    }

    /**
     * Calculates late minutes between standard shift start time and actual arrival time.
     * E.g., shiftStart = "08:30", arrival = "09:15" -> 45 minutes
     */
    fun calculateLateMinutes(shiftStartTime: String, arrivalTime: String?, graceMinutes: Int = 0): Int {
        if (arrivalTime.isNullOrBlank()) return 0
        try {
            val shiftParts = shiftStartTime.split(":")
            val arrivalParts = arrivalTime.split(":")
            val shiftMins = shiftParts[0].toInt() * 60 + shiftParts[1].toInt()
            val arrivalMins = arrivalParts[0].toInt() * 60 + arrivalParts[1].toInt()

            val diff = arrivalMins - shiftMins
            return if (diff > graceMinutes) diff else 0
        } catch (e: Exception) {
            return 0
        }
    }

    /**
     * Calculates early departure minutes between actual departure time and standard shift end time.
     * E.g., shiftEnd = "18:30", departure = "16:30" -> 120 minutes early
     */
    fun calculateEarlyMinutes(shiftEndTime: String, departureTime: String?): Int {
        if (departureTime.isNullOrBlank()) return 0
        try {
            val shiftParts = shiftEndTime.split(":")
            val departureParts = departureTime.split(":")
            val shiftMins = shiftParts[0].toInt() * 60 + shiftParts[1].toInt()
            val departureMins = departureParts[0].toInt() * 60 + departureParts[1].toInt()

            val diff = shiftMins - departureMins
            return if (diff > 0) diff else 0
        } catch (e: Exception) {
            return 0
        }
    }

    /**
     * Calculate daily net working hours (Shift end - Shift start - Lunch break)
     */
    fun calculateDailyStandardHours(shiftStartTime: String, shiftEndTime: String, lunchBreakMinutes: Int): Double {
        return try {
            val startParts = shiftStartTime.split(":")
            val endParts = shiftEndTime.split(":")
            val startMins = startParts[0].toInt() * 60 + startParts[1].toInt()
            val endMins = endParts[0].toInt() * 60 + endParts[1].toInt()
            val totalWorkingMins = (endMins - startMins) - lunchBreakMinutes
            if (totalWorkingMins > 0) totalWorkingMins / 60.0 else 8.0
        } catch (e: Exception) {
            8.0
        }
    }

    fun formatCurrency(amount: Double): String {
        // Tüm uygulamada tek biçim: "36.521,10 ₺"
        return try {
            NumberFormatUtils.formatCurrency(amount)
        } catch (e: Exception) {
            String.format(Locale.US, "%.2f ₺", amount)
        }
    }

    fun formatMinutesToHours(minutes: Int): String {
        if (minutes <= 0) return "0 dk"
        val hours = minutes / 60
        val remainingMins = minutes % 60
        return when {
            hours > 0 && remainingMins > 0 -> "${hours} sa ${remainingMins} dk"
            hours > 0 -> "${hours} saat"
            else -> "${remainingMins} dk"
        }
    }
}

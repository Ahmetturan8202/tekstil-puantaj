package com.example.util

/**
 * 2026 ve 2027 Türkiye Cumhuriyeti Resmi Tatil ve Dini Bayram Takvimi (2429 sayılı Kanun).
 * Arife günleri yarım gün (dayWeight = 0.5), diğer resmi tatiller tam gün (dayWeight = 1.0) sayılır.
 */
object TurkishHolidays {

    data class HolidayInfo(
        val date: String,       // YYYY-MM-DD
        val name: String,
        val isHalfDay: Boolean = false
    ) {
        val dayWeight: Double
            get() = if (isHalfDay) 0.5 else 1.0

        val badgeLabel: String
            get() = if (isHalfDay) "Resmi Tatil (Yarım Gün)" else "Resmi Tatil"
    }

    private val holidayList: List<HolidayInfo> = listOf(
        // 2026 Sabit Resmi Tatiller
        HolidayInfo("2026-01-01", "Yılbaşı"),
        HolidayInfo("2026-04-23", "23 Nisan Ulusal Egemenlik ve Çocuk Bayramı"),
        HolidayInfo("2026-05-01", "1 Mayıs Emek ve Dayanışma Günü"),
        HolidayInfo("2026-05-19", "19 Mayıs Atatürk'ü Anma, Gençlik ve Spor Bayramı"),
        HolidayInfo("2026-07-15", "15 Temmuz Demokrasi ve Millî Birlik Günü"),
        HolidayInfo("2026-08-30", "30 Ağustos Zafer Bayramı"),
        HolidayInfo("2026-10-29", "29 Ekim Cumhuriyet Bayramı"),

        // 2026 Ramazan Bayramı
        HolidayInfo("2026-03-19", "Ramazan Bayramı Arifesi", isHalfDay = true),
        HolidayInfo("2026-03-20", "Ramazan Bayramı 1. Gün"),
        HolidayInfo("2026-03-21", "Ramazan Bayramı 2. Gün"),
        HolidayInfo("2026-03-22", "Ramazan Bayramı 3. Gün"),

        // 2026 Kurban Bayramı
        HolidayInfo("2026-05-26", "Kurban Bayramı Arifesi", isHalfDay = true),
        HolidayInfo("2026-05-27", "Kurban Bayramı 1. Gün"),
        HolidayInfo("2026-05-28", "Kurban Bayramı 2. Gün"),
        HolidayInfo("2026-05-29", "Kurban Bayramı 3. Gün"),
        HolidayInfo("2026-05-30", "Kurban Bayramı 4. Gün"),

        // 2027 Sabit Resmi Tatiller
        HolidayInfo("2027-01-01", "Yılbaşı"),
        HolidayInfo("2027-04-23", "23 Nisan Ulusal Egemenlik ve Çocuk Bayramı"),
        HolidayInfo("2027-05-01", "1 Mayıs Emek ve Dayanışma Günü"),
        // 2027-05-19 hem 19 Mayıs hem Kurban Bayramı 4. Gününe denk gelir
        HolidayInfo("2027-05-19", "19 Mayıs Gençlik ve Spor Bayramı & Kurban Bayramı 4. Gün"),
        HolidayInfo("2027-07-15", "15 Temmuz Demokrasi ve Millî Birlik Günü"),
        HolidayInfo("2027-08-30", "30 Ağustos Zafer Bayramı"),
        HolidayInfo("2027-10-29", "29 Ekim Cumhuriyet Bayramı"),

        // 2027 Ramazan Bayramı
        HolidayInfo("2027-03-08", "Ramazan Bayramı Arifesi", isHalfDay = true),
        HolidayInfo("2027-03-09", "Ramazan Bayramı 1. Gün"),
        HolidayInfo("2027-03-10", "Ramazan Bayramı 2. Gün"),
        HolidayInfo("2027-03-11", "Ramazan Bayramı 3. Gün"),

        // 2027 Kurban Bayramı (Diyanet: arife 15 Mayıs Cumartesi, bayram 16-19 Mayıs)
        HolidayInfo("2027-05-15", "Kurban Bayramı Arifesi", isHalfDay = true),
        HolidayInfo("2027-05-16", "Kurban Bayramı 1. Gün"),
        HolidayInfo("2027-05-17", "Kurban Bayramı 2. Gün"),
        HolidayInfo("2027-05-18", "Kurban Bayramı 3. Gün")
    )

    /** Bugünden itibaren [withinDays] gün içindeki tatiller (bugün dahil), tarihe göre sıralı. */
    fun upcoming(today: java.time.LocalDate, withinDays: Int): List<HolidayInfo> {
        val from = today.toString()
        val to = today.plusDays(withinDays.toLong()).toString()
        return holidayList.filter { it.date >= from && it.date <= to }.sortedBy { it.date }
    }

    private val holidaysByDate: Map<String, HolidayInfo> = holidayList.associateBy { it.date }

    fun getHoliday(date: String): HolidayInfo? = holidaysByDate[date.trim()]

    fun isHoliday(date: String): Boolean = holidaysByDate.containsKey(date.trim())

    fun isFullHoliday(date: String): Boolean {
        val h = getHoliday(date) ?: return false
        return !h.isHalfDay
    }

    fun isHalfDayHoliday(date: String): Boolean = getHoliday(date)?.isHalfDay == true

    fun getHolidayWeight(date: String): Double = getHoliday(date)?.dayWeight ?: 0.0

    fun getHolidaysForMonth(yearMonth: String): List<HolidayInfo> {
        val prefix = "${yearMonth.trim()}-"
        return holidayList.filter { it.date.startsWith(prefix) }.sortedBy { it.date }
    }

    fun getHolidaysForYear(year: Int): List<HolidayInfo> {
        val prefix = "$year-"
        return holidayList.filter { it.date.startsWith(prefix) }.sortedBy { it.date }
    }
}

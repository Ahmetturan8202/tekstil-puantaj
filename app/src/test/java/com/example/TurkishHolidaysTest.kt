package com.example

import com.example.util.TurkishHolidays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TurkishHolidaysTest {

    @Test
    fun fixedNationalHolidays_2026And2027_areFullDayHolidays() {
        val fixedDates = listOf(
            "01-01",
            "04-23",
            "05-01",
            "05-19",
            "07-15",
            "08-30",
            "10-29"
        )
        listOf(2026, 2027).forEach { year ->
            fixedDates.forEach { monthDay ->
                val date = "$year-$monthDay"
                val info = TurkishHolidays.getHoliday(date)
                assertNotNull("Expected holiday on $date", info)
                assertTrue("Expected full holiday on $date", TurkishHolidays.isFullHoliday(date))
                assertFalse("Did not expect half day on $date", TurkishHolidays.isHalfDayHoliday(date))
                assertEquals(1.0, TurkishHolidays.getHolidayWeight(date), 0.0001)
            }
        }
    }

    @Test
    fun religiousHolidaysAndArifeHalfDays_2026_haveCorrectWeights() {
        // Ramazan Bayramı 2026: 19 Mart arife (yarım), 20-22 Mart tam gün
        assertTrue(TurkishHolidays.isHalfDayHoliday("2026-03-19"))
        assertEquals(0.5, TurkishHolidays.getHolidayWeight("2026-03-19"), 0.0001)
        assertEquals("Resmi Tatil (Yarım Gün)", TurkishHolidays.getHoliday("2026-03-19")?.badgeLabel)

        listOf("2026-03-20", "2026-03-21", "2026-03-22").forEach { date ->
            assertTrue(TurkishHolidays.isFullHoliday(date))
            assertEquals(1.0, TurkishHolidays.getHolidayWeight(date), 0.0001)
        }

        // Kurban Bayramı 2026: 26 Mayıs arife (yarım), 27-30 Mayıs tam gün
        assertTrue(TurkishHolidays.isHalfDayHoliday("2026-05-26"))
        assertEquals(0.5, TurkishHolidays.getHolidayWeight("2026-05-26"), 0.0001)
        listOf("2026-05-27", "2026-05-28", "2026-05-29", "2026-05-30").forEach { date ->
            assertTrue(TurkishHolidays.isFullHoliday(date))
            assertEquals(1.0, TurkishHolidays.getHolidayWeight(date), 0.0001)
        }
    }

    @Test
    fun religiousHolidaysAndArifeHalfDays_2027_includeCombinedMay19AndKurban3() {
        // Ramazan Bayramı 2027: 8 Mart arife, 9-11 Mart tam
        assertTrue(TurkishHolidays.isHalfDayHoliday("2027-03-08"))
        assertEquals(0.5, TurkishHolidays.getHolidayWeight("2027-03-08"), 0.0001)
        listOf("2027-03-09", "2027-03-10", "2027-03-11").forEach { date ->
            assertTrue(TurkishHolidays.isFullHoliday(date))
        }

        // Kurban Bayramı 2027: 16 Mayıs arife, 17-20 Mayıs tam (19 Mayıs birleşik)
        assertTrue(TurkishHolidays.isHalfDayHoliday("2027-05-16"))
        assertEquals(0.5, TurkishHolidays.getHolidayWeight("2027-05-16"), 0.0001)
        listOf("2027-05-17", "2027-05-18", "2027-05-19", "2027-05-20").forEach { date ->
            assertTrue(TurkishHolidays.isFullHoliday(date))
            assertEquals(1.0, TurkishHolidays.getHolidayWeight(date), 0.0001)
        }
    }

    @Test
    fun regularWorkday_returnsNullAndZeroWeight() {
        assertFalse(TurkishHolidays.isHoliday("2026-02-10"))
        assertNull(TurkishHolidays.getHoliday("2026-02-10"))
        assertEquals(0.0, TurkishHolidays.getHolidayWeight("2026-02-10"), 0.0001)
    }

    @Test
    fun getHolidaysForMonth_returnsSortedEntriesForMonth() {
        val may2026 = TurkishHolidays.getHolidaysForMonth("2026-05")
        assertEquals(7, may2026.size)
        assertEquals("2026-05-01", may2026.first().date)
        assertEquals("2026-05-30", may2026.last().date)
    }
}

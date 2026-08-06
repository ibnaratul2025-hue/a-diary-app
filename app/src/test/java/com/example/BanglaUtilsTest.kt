package com.example.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

class BanglaUtilsTest {

    @Test
    fun `toBengaliDigits converts English numerals to Bengali numerals accurately`() {
        val input = "0123456789"
        val expected = "০১২৩৪৫৬৭৮৯"
        assertEquals(expected, BanglaUtils.toBengaliDigits(input))
    }

    @Test
    fun `toEnglishDigits converts Bengali numerals to English numerals accurately`() {
        val input = "০১২৩৪৫৬৭৮৯"
        val expected = "0123456789"
        assertEquals(expected, BanglaUtils.toEnglishDigits(input))
    }

    @Test
    fun `containsBanglaText detects presence of Bangla Unicode characters`() {
        assertTrue(BanglaUtils.containsBanglaText("আজকে আবহাওয়া বেশ চমৎকার।"))
        assertTrue(BanglaUtils.containsBanglaText("Today is 26 July - আজ জুলাই ২৬"))
        assertFalse(BanglaUtils.containsBanglaText("Hello World! 12345."))
    }

    @Test
    fun `getDayOfWeekBn maps English day names to Bengali day names`() {
        assertEquals("রবিবার", BanglaUtils.getDayOfWeekBn("Sunday"))
        assertEquals("শুক্রবার", BanglaUtils.getDayOfWeekBn("Friday"))
        assertEquals("সোমবার", BanglaUtils.getDayOfWeekBn("Mon"))
    }

    @Test
    fun `getGregorianMonthBn maps English month names to Bengali transliterations`() {
        assertEquals("জানুয়ারি", BanglaUtils.getGregorianMonthBn("January"))
        assertEquals("জুলাই", BanglaUtils.getGregorianMonthBn("July"))
        assertEquals("ডিসেম্বর", BanglaUtils.getGregorianMonthBn("December"))
    }

    @Test
    fun `formatDate converts English date strings to Bengali representation`() {
        val englishDate = "July 26, 2026"
        val formatted = BanglaUtils.formatDate(englishDate, DiaryLanguage.BANGLA)
        assertEquals("জুলাই ২৬, ২০২৬", formatted)
    }

    @Test
    fun `getBengaliSeasonInfo calculates correct Bengali San and Season`() {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, 2026)
            set(Calendar.MONTH, Calendar.JULY)
            set(Calendar.DAY_OF_MONTH, 26)
        }
        val seasonInfo = BanglaUtils.getBengaliSeasonInfo(cal.time)

        // July 26 is in Srabon (শ্রাবণ) month, Monsoon (বর্ষাকাল) season, Bengali San 1433 (২০২৬ - ৫৯৩ = ১৪৩৩)
        assertEquals("বর্ষাকাল", seasonInfo.seasonNameBn)
        assertEquals("Monsoon", seasonInfo.seasonNameEn)
        assertEquals("শ্রাবণ", seasonInfo.monthNameBn)
        assertEquals("১৪৩৩", seasonInfo.yearBn)
    }

    @Test
    fun `formatContinuousBookHeader formats chapter and page details in both languages`() {
        val headerEn = BanglaUtils.formatContinuousBookHeader(
            pageNumber = 184,
            totalPages = 1268,
            chapterNum = 7,
            monthYearStr = "July 2026",
            language = DiaryLanguage.ENGLISH
        )
        assertEquals("Chapter 7 • July 2026 • Page 184 of 1268", headerEn)

        val headerBn = BanglaUtils.formatContinuousBookHeader(
            pageNumber = 184,
            totalPages = 1268,
            chapterNum = 7,
            monthYearStr = "July 2026",
            language = DiaryLanguage.BANGLA
        )
        assertTrue(headerBn.contains("অধ্যায় ৭"))
        assertTrue(headerBn.contains("পৃষ্ঠা ১৮৪ / ১২৬৮"))
    }
}

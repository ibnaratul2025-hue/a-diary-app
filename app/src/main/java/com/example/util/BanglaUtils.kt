package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class DiaryLanguage {
    ENGLISH,
    BANGLA,
    AUTO
}

data class BengaliSeasonInfo(
    val seasonNameBn: String,
    val seasonNameEn: String,
    val monthNameBn: String,
    val monthNameEn: String,
    val yearBn: String,
    val formattedDisplayBn: String,
    val formattedDisplayEn: String
)

object BanglaUtils {

    /**
     * Converts English digits 0-9 to Bengali digits ০-৯.
     */
    fun toBengaliDigits(input: String): String {
        return input.replace('0', '০')
            .replace('1', '১')
            .replace('2', '২')
            .replace('3', '৩')
            .replace('4', '৪')
            .replace('5', '৫')
            .replace('6', '৬')
            .replace('7', '৭')
            .replace('8', '৮')
            .replace('9', '৯')
    }

    /**
     * Converts Bengali digits ০-৯ to English digits 0-9.
     */
    fun toEnglishDigits(input: String): String {
        return input.replace('০', '0')
            .replace('১', '1')
            .replace('২', '2')
            .replace('৩', '3')
            .replace('৪', '4')
            .replace('৫', '5')
            .replace('৬', '6')
            .replace('৭', '7')
            .replace('৮', '8')
            .replace('৯', '9')
    }

    /**
     * Checks whether the given text contains any Bengali Unicode characters (\u0980 - \u09FF).
     */
    fun containsBanglaText(text: String): Boolean {
        for (ch in text) {
            if (ch.code in 0x0980..0x09FF) {
                return true
            }
        }
        return false
    }

    /**
     * Translates English day of week name to Bengali day of week name.
     */
    fun getDayOfWeekBn(dayEn: String): String {
        return when (dayEn.lowercase(Locale.ROOT).trim()) {
            "sunday", "sun" -> "রবিবার"
            "monday", "mon" -> "সোমবার"
            "tuesday", "tue" -> "মঙ্গলবার"
            "wednesday", "wed" -> "বুধবার"
            "thursday", "thu" -> "বৃহস্পতিবার"
            "friday", "fri" -> "শুক্রবার"
            "saturday", "sat" -> "শনিবার"
            else -> dayEn
        }
    }

    /**
     * Translates Gregorian month name to Bengali transliterated month name.
     */
    fun getGregorianMonthBn(monthEn: String): String {
        return when (monthEn.lowercase(Locale.ROOT).trim()) {
            "january", "jan" -> "জানুয়ারি"
            "february", "feb" -> "ফেব্রুয়ারি"
            "march", "mar" -> "মার্চ"
            "april", "apr" -> "এপ্রিল"
            "may" -> "মে"
            "june", "jun" -> "জুন"
            "july", "jul" -> "জুলাই"
            "august", "aug" -> "আগস্ট"
            "september", "sep" -> "সেপ্টেম্বর"
            "october", "oct" -> "অক্টোবর"
            "november", "nov" -> "নভেম্বর"
            "december", "dec" -> "ডিসেম্বর"
            else -> monthEn
        }
    }

    /**
     * Format date string according to requested DiaryLanguage.
     * Example input: "July 26, 2026" or Date object
     */
    fun formatDate(dateStr: String, language: DiaryLanguage): String {
        if (language == DiaryLanguage.ENGLISH) return dateStr
        // Parse date or replace month and numbers
        val monthRegex = Regex("(?i)(January|February|March|April|May|June|July|August|September|October|November|December)")
        var result = dateStr
        val match = monthRegex.find(dateStr)
        if (match != null) {
            val engMonth = match.value
            val bnMonth = getGregorianMonthBn(engMonth)
            result = result.replace(engMonth, bnMonth)
        }
        return toBengaliDigits(result)
    }

    /**
     * Formats day of week according to DiaryLanguage.
     */
    fun formatDayOfWeek(dayEn: String, language: DiaryLanguage): String {
        return when (language) {
            DiaryLanguage.BANGLA -> getDayOfWeekBn(dayEn)
            DiaryLanguage.ENGLISH -> dayEn
            DiaryLanguage.AUTO -> if (containsBanglaText(dayEn)) dayEn else dayEn
        }
    }

    /**
     * Calculates the traditional Bengali Six Season (ছয় ঋতু) and Bengali Month (বাংলা মাস)
     * based on Gregorian date.
     */
    fun getBengaliSeasonInfo(date: Date = Date()): BengaliSeasonInfo {
        val cal = Calendar.getInstance()
        cal.time = date

        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) // 0-based
        val day = cal.get(Calendar.DAY_OF_MONTH)

        // Calculate Bengali San (বঙ্গাব্দ):
        // Before Pahela Baishakh (approx April 14), San = Gregorian Year - 594.
        // On/After April 14, San = Gregorian Year - 593.
        val banglaYearNum = if (month < 3 || (month == 3 && day < 14)) {
            year - 594
        } else {
            year - 593
        }
        val banglaYearBn = toBengaliDigits(banglaYearNum.toString())

        // Determine Bengali month and season
        var seasonBn = "গ্রীষ্মকাল"
        var seasonEn = "Summer"
        var monthBn = "বৈশাখ"
        var monthEn = "Boishakh"

        when (month) {
            Calendar.JANUARY -> { // Jan
                if (day < 15) {
                    monthBn = "পৌষ"; monthEn = "Poush"; seasonBn = "শীতকাল"; seasonEn = "Winter"
                } else {
                    monthBn = "মাঘ"; monthEn = "Magh"; seasonBn = "শীতকাল"; seasonEn = "Winter"
                }
            }
            Calendar.FEBRUARY -> { // Feb
                if (day < 14) {
                    monthBn = "মাঘ"; monthEn = "Magh"; seasonBn = "শীতকাল"; seasonEn = "Winter"
                } else {
                    monthBn = "ফাল্গুন"; monthEn = "Falgun"; seasonBn = "বসন্তকাল"; seasonEn = "Spring"
                }
            }
            Calendar.MARCH -> { // Mar
                if (day < 15) {
                    monthBn = "ফাল্গুন"; monthEn = "Falgun"; seasonBn = "বসন্তকাল"; seasonEn = "Spring"
                } else {
                    monthBn = "চৈত্র"; monthEn = "Choitra"; seasonBn = "বসন্তকাল"; seasonEn = "Spring"
                }
            }
            Calendar.APRIL -> { // Apr
                if (day < 14) {
                    monthBn = "চৈত্র"; monthEn = "Choitra"; seasonBn = "বসন্তকাল"; seasonEn = "Spring"
                } else {
                    monthBn = "বৈশাখ"; monthEn = "Boishakh"; seasonBn = "গ্রীষ্মকাল"; seasonEn = "Summer"
                }
            }
            Calendar.MAY -> { // May
                if (day < 15) {
                    monthBn = "বৈশাখ"; monthEn = "Boishakh"; seasonBn = "গ্রীষ্মকাল"; seasonEn = "Summer"
                } else {
                    monthBn = "জ্যৈষ্ঠ"; monthEn = "Joishtho"; seasonBn = "গ্রীষ্মকাল"; seasonEn = "Summer"
                }
            }
            Calendar.JUNE -> { // Jun
                if (day < 15) {
                    monthBn = "জ্যৈষ্ঠ"; monthEn = "Joishtho"; seasonBn = "গ্রীষ্মকাল"; seasonEn = "Summer"
                } else {
                    monthBn = "আষাঢ়"; monthEn = "Ashar"; seasonBn = "বর্ষাকাল"; seasonEn = "Monsoon"
                }
            }
            Calendar.JULY -> { // Jul
                if (day < 16) {
                    monthBn = "আষাঢ়"; monthEn = "Ashar"; seasonBn = "বর্ষাকাল"; seasonEn = "Monsoon"
                } else {
                    monthBn = "শ্রাবণ"; monthEn = "Srabon"; seasonBn = "বর্ষাকাল"; seasonEn = "Monsoon"
                }
            }
            Calendar.AUGUST -> { // Aug
                if (day < 16) {
                    monthBn = "শ্রাবণ"; monthEn = "Srabon"; seasonBn = "বর্ষাকাল"; seasonEn = "Monsoon"
                } else {
                    monthBn = "ভাদ্র"; monthEn = "Bhadro"; seasonBn = "শরৎকাল"; seasonEn = "Autumn"
                }
            }
            Calendar.SEPTEMBER -> { // Sep
                if (day < 16) {
                    monthBn = "ভাদ্র"; monthEn = "Bhadro"; seasonBn = "শরৎকাল"; seasonEn = "Autumn"
                } else {
                    monthBn = "আশ্বিন"; monthEn = "Ashwin"; seasonBn = "শরৎকাল"; seasonEn = "Autumn"
                }
            }
            Calendar.OCTOBER -> { // Oct
                if (day < 16) {
                    monthBn = "আশ্বিন"; monthEn = "Ashwin"; seasonBn = "শরৎকাল"; seasonEn = "Autumn"
                } else {
                    monthBn = "কার্তিক"; monthEn = "Kartik"; seasonBn = "হেমন্তকাল"; seasonEn = "Late Autumn"
                }
            }
            Calendar.NOVEMBER -> { // Nov
                if (day < 16) {
                    monthBn = "কার্তিক"; monthEn = "Kartik"; seasonBn = "হেমন্তকাল"; seasonEn = "Late Autumn"
                } else {
                    monthBn = "অগ্রহায়ণ"; monthEn = "Agrahayan"; seasonBn = "হেমন্তকাল"; seasonEn = "Late Autumn"
                }
            }
            Calendar.DECEMBER -> { // Dec
                if (day < 16) {
                    monthBn = "অগ্রহায়ণ"; monthEn = "Agrahayan"; seasonBn = "হেমন্তকাল"; seasonEn = "Late Autumn"
                } else {
                    monthBn = "পৌষ"; monthEn = "Poush"; seasonBn = "শীতকাল"; seasonEn = "Winter"
                }
            }
        }

        // Calculate exact Bengali day number (Bangla Academy calendar system):
        var banglaDayNum = 1
        when (month) {
            Calendar.JANUARY -> banglaDayNum = if (day < 15) day + 16 else day - 14
            Calendar.FEBRUARY -> banglaDayNum = if (day < 14) day + 17 else day - 13
            Calendar.MARCH -> banglaDayNum = if (day < 15) day + 16 else day - 14
            Calendar.APRIL -> banglaDayNum = if (day < 14) day + 17 else day - 13
            Calendar.MAY -> banglaDayNum = if (day < 15) day + 17 else day - 14
            Calendar.JUNE -> banglaDayNum = if (day < 15) day + 17 else day - 14
            Calendar.JULY -> banglaDayNum = if (day < 16) day + 16 else day - 15
            Calendar.AUGUST -> banglaDayNum = if (day < 16) day + 16 else day - 15
            Calendar.SEPTEMBER -> banglaDayNum = if (day < 16) day + 16 else day - 15
            Calendar.OCTOBER -> banglaDayNum = if (day < 16) day + 15 else day - 15
            Calendar.NOVEMBER -> banglaDayNum = if (day < 16) day + 15 else day - 15
            Calendar.DECEMBER -> banglaDayNum = if (day < 16) day + 15 else day - 15
        }
        val banglaDayBn = toBengaliDigits(banglaDayNum.toString())

        return BengaliSeasonInfo(
            seasonNameBn = seasonBn,
            seasonNameEn = seasonEn,
            monthNameBn = monthBn,
            monthNameEn = monthEn,
            yearBn = banglaYearBn,
            formattedDisplayBn = "$seasonBn • $banglaDayBn $monthBn $banglaYearBn",
            formattedDisplayEn = "$seasonEn • $banglaDayNum $monthEn $banglaYearNum"
        )
    }

    /**
     * Formats continuous book header (e.g., "Chapter 7 • July 2026 • Page 184 of 1268" or "অধ্যায় ৭ • জুলাই ২০২৬ • পৃষ্ঠা ১৮৪ / ১২৬৮")
     */
    fun formatContinuousBookHeader(
        pageNumber: Int,
        totalPages: Int,
        chapterNum: Int,
        monthYearStr: String,
        language: DiaryLanguage,
        dateMs: Long? = null
    ): String {
        return when (language) {
            DiaryLanguage.BANGLA -> {
                val bnChap = toBengaliDigits(chapterNum.toString())
                val bnPage = toBengaliDigits(pageNumber.toString())
                val bnTotal = toBengaliDigits(totalPages.toString())
                if (dateMs != null) {
                    val seasonInfo = getBengaliSeasonInfo(Date(dateMs))
                    "অধ্যায় $bnChap • ${seasonInfo.monthNameBn} ${seasonInfo.yearBn} • পৃষ্ঠা $bnPage / $bnTotal"
                } else {
                    val bnMonthYear = formatDate(monthYearStr, DiaryLanguage.BANGLA)
                    "অধ্যায় $bnChap • $bnMonthYear • পৃষ্ঠা $bnPage / $bnTotal"
                }
            }
            else -> {
                "Chapter $chapterNum • $monthYearStr • Page $pageNumber of $totalPages"
            }
        }
    }

    /**
     * Formats page progress indicator
     */
    fun formatPageProgress(pageNumber: Int, monthYearStr: String, language: DiaryLanguage, dateMs: Long? = null): String {
        return when (language) {
            DiaryLanguage.BANGLA -> {
                val bnPage = toBengaliDigits(pageNumber.toString())
                if (dateMs != null) {
                    val seasonInfo = getBengaliSeasonInfo(Date(dateMs))
                    "${seasonInfo.monthNameBn} ${seasonInfo.yearBn} • পৃষ্ঠা $bnPage"
                } else {
                    val bnMonthYear = formatDate(monthYearStr, DiaryLanguage.BANGLA)
                    "$bnMonthYear • পৃষ্ঠা $bnPage"
                }
            }
            else -> {
                "$monthYearStr • PAGE $pageNumber"
            }
        }
    }
}

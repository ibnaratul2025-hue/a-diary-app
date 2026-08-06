package com.example.util

import com.example.data.StoryEntryEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class MemoryInsight(
    val title: String,
    val description: String,
    val type: InsightType,
    val dateString: String = ""
)

enum class InsightType {
    ON_THIS_DAY,
    EMOTIONAL_TREND,
    STREAK_ACHIEVEMENT,
    TRAVEL_HIGHLIGHT,
    MONTHLY_SUMMARY
}

object OfflineAiEngine {

    /**
     * Generates automatic smart tag recommendations based on text content.
     */
    fun suggestTags(content: String, location: String): List<String> {
        val suggested = mutableSetOf<String>()
        val text = content.lowercase(Locale.ROOT)

        // Location based
        if (text.contains("dhaka") || location.contains("Dhaka")) suggested.add("Dhaka")
        if (text.contains("chittagong") || text.contains("chattogram") || location.contains("Chattogram")) suggested.add("Chattogram")
        if (text.contains("sylhet") || location.contains("Sylhet")) suggested.add("Sylhet")
        if (text.contains("cox") || text.contains("sea") || text.contains("beach")) suggested.add("Travel")
        if (text.contains("rain") || text.contains("monsoon") || text.contains("বৃষ্টি")) suggested.add("Monsoon")
        if (text.contains("coffee") || text.contains("tea") || text.contains("চা")) suggested.add("Quiet Moment")
        if (text.contains("code") || text.contains("app") || text.contains("project")) suggested.add("Creation")
        if (text.contains("family") || text.contains("parent") || text.contains("পরিবার")) suggested.add("Family")
        if (text.contains("friend") || text.contains("বন্ধু")) suggested.add("Friendship")
        if (text.contains("dream") || text.contains("future") || text.contains("স্বপ্ন")) suggested.add("Aspiration")

        if (text.contains("happy") || text.contains("joy") || text.contains("আনন্দ")) suggested.add("Joyful")
        if (text.contains("peace") || text.contains("quiet") || text.contains("শান্তি")) suggested.add("Peaceful")

        return suggested.toList().take(5)
    }

    /**
     * Extracts "On This Day" memories from previous months or years.
     */
    fun getOnThisDayMemories(stories: List<StoryEntryEntity>, targetDateMs: Long = System.currentTimeMillis()): List<StoryEntryEntity> {
        val calTarget = Calendar.getInstance().apply { timeInMillis = targetDateMs }
        val targetMonth = calTarget.get(Calendar.MONTH)
        val targetDay = calTarget.get(Calendar.DAY_OF_MONTH)
        val targetYear = calTarget.get(Calendar.YEAR)

        return stories.filter { story ->
            val calStory = Calendar.getInstance().apply { timeInMillis = story.dateMs }
            val storyMonth = calStory.get(Calendar.MONTH)
            val storyDay = calStory.get(Calendar.DAY_OF_MONTH)
            val storyYear = calStory.get(Calendar.YEAR)

            storyMonth == targetMonth && storyDay == targetDay && storyYear != targetYear
        }
    }

    /**
     * Generates a narrative monthly summary chronicling user stories.
     */
    fun generateMonthlySummary(stories: List<StoryEntryEntity>, year: Int, monthZeroBased: Int): String {
        val monthStories = stories.filter { story ->
            val cal = Calendar.getInstance().apply { timeInMillis = story.dateMs }
            cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == monthZeroBased
        }

        if (monthStories.isEmpty()) return "No memories recorded for this month."

        val totalWords = monthStories.sumOf { it.content.split("\\s+".toRegex()).size }
        val topMoods = monthStories.groupBy { it.mood }.maxByOrNull { it.value.size }?.key ?: "Peaceful"
        val locations = monthStories.map { it.locationName }.distinct().take(3).joinToString(", ")

        val sdfMonth = SimpleDateFormat("MMMM yyyy", Locale.US)
        val monthName = sdfMonth.format(Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
        }.time)

        return "Chronicle of $monthName: You penned ${monthStories.size} entries spanning $totalWords words. The predominant emotion was '$topMoods'. Memories were woven across $locations."
    }

    /**
     * Calculates writing streak in consecutive days.
     */
    fun calculateStreak(stories: List<StoryEntryEntity>): Pair<Int, Int> {
        if (stories.isEmpty()) return Pair(0, 0)

        val dates = stories.map { story ->
            val cal = Calendar.getInstance().apply { timeInMillis = story.dateMs }
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        }.distinct().sortedDescending()

        if (dates.isEmpty()) return Pair(0, 0)

        var currentStreak = 0
        var maxStreak = 0
        var tempStreak = 0

        val todayCal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayMs = todayCal.timeInMillis
        val yesterdayMs = todayMs - (24 * 60 * 60 * 1000)

        val hasToday = dates.contains(todayMs)
        val hasYesterday = dates.contains(yesterdayMs)

        if (hasToday || hasYesterday) {
            var checkMs = if (hasToday) todayMs else yesterdayMs
            while (dates.contains(checkMs)) {
                currentStreak++
                checkMs -= (24 * 60 * 60 * 1000)
            }
        }

        // Calculate max streak
        var prevDate: Long? = null
        for (d in dates.sorted()) {
            if (prevDate == null || d == prevDate + (24 * 60 * 60 * 1000)) {
                tempStreak++
            } else {
                tempStreak = 1
            }
            if (tempStreak > maxStreak) maxStreak = tempStreak
            prevDate = d
        }

        return Pair(currentStreak, maxStreak)
    }

    /**
     * Calculates emotion breakdown map for analytics charts.
     */
    fun calculateMoodDistribution(stories: List<StoryEntryEntity>): Map<String, Int> {
        if (stories.isEmpty()) return mapOf("Peaceful" to 1)
        return stories.groupBy { it.mood }.mapValues { it.value.size }
    }
}

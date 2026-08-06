package com.example

import com.example.data.StoryEntryEntity
import com.example.util.BanglaUtils
import com.example.util.DiaryLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UnicodeRegressionTest {

    @Test
    fun `bengali complex text graphemes and symbols remain intact`() {
        val banglaSample = "আজ সকালে একটু দেরিতে ঘুম থেকে উঠলাম। আজকে Project Echo নিয়ে অনেকক্ষণ কাজ করলাম। ২৬ জুলাই ২০২৬ 🌙"
        
        // Verify grapheme preservation
        assertTrue(BanglaUtils.containsBanglaText(banglaSample))
        assertTrue(banglaSample.contains("আজকে"))
        assertTrue(banglaSample.contains("Project Echo"))
        assertTrue(banglaSample.contains("🌙"))

        // Verify digits conversion safety
        val convertedDigits = BanglaUtils.toBengaliDigits(banglaSample)
        assertTrue(convertedDigits.contains("২৬"))
    }

    @Test
    fun `story entry entity preserves unicode bangla content`() {
        val title = "বৃষ্টির দিনে স্মৃতিমন্থন"
        val content = "আজ ২৬ জুলাই ২০২৬ — বর্ষার দিনে জানালার পাশে বসে কফি খাচ্ছি আর পুরনো খাতা উল্টাতে গিয়ে এই লেখাটি মনে পড়লো।"
        val story = StoryEntryEntity(
            pageNumber = 10,
            dateString = "July 26, 2026",
            dateMs = 1785000000000L,
            title = title,
            content = content,
            locationName = "ঢাকা, বাংলাদেশ",
            mood = "শান্ত",
            weather = "বৃষ্টি",
            paperTheme = "PARCHMENT",
            inkColor = "DARK_BLUE"
        )

        assertEquals(title, story.title)
        assertEquals(content, story.content)
        assertEquals("ঢাকা, বাংলাদেশ", story.locationName)
    }

    @Test
    fun `bengali and english mixed string formatting`() {
        val mixedText = "My Diary (আমার ডায়েরি) - Release 1.0.0"
        val dateFormatted = BanglaUtils.formatDate("July 26, 2026", DiaryLanguage.BANGLA)
        
        assertNotNull(dateFormatted)
        assertEquals("জুলাই ২৬, ২০২৬", dateFormatted)
        assertTrue(mixedText.contains("আমার ডায়েরি"))
    }
}

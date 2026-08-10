package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AppDatabase
import com.example.data.DiaryDao
import com.example.data.StoryEntryEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class RoomDatabaseTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: DiaryDao

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.diaryDao()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun `insert and retrieve story entries with bangla text`() = runBlocking {
        val story = StoryEntryEntity(
            pageNumber = 1,
            dateString = "July 26, 2026",
            dateMs = 1785000000000L,
            title = "আজকের ডায়েরি",
            content = "আজকে সুন্দর একটি দিন কাটালাম।",
            isBookmarked = true,
            bookmarkColor = "RED"
        )

        dao.insertStory(story)
        val stories = dao.getAllStories().first()

        assertEquals(1, stories.size)
        assertEquals("আজকের ডায়েরি", stories[0].title)
        assertEquals("আজকে সুন্দর একটি দিন কাটালাম।", stories[0].content)
        assertTrue(stories[0].isBookmarked)
    }

    @Test
    fun `search story entries by title and content`() = runBlocking {
        val story1 = StoryEntryEntity(
            pageNumber = 1,
            dateString = "July 25, 2026",
            title = "Project Launch",
            content = "Successfully initialized the open source project."
        )
        val story2 = StoryEntryEntity(
            pageNumber = 2,
            dateString = "July 26, 2026",
            title = "বৃষ্টির দিন",
            content = "ঝুম বৃষ্টি হচ্ছে ঢাকার রাজপথে。"
        )

        dao.insertStory(story1)
        dao.insertStory(story2)

        val searchResultEn = dao.searchStories("launch").first()
        assertEquals(1, searchResultEn.size)
        assertEquals("Project Launch", searchResultEn[0].title)

        val searchResultBn = dao.searchStories("বৃষ্টি").first()
        assertEquals(1, searchResultBn.size)
        assertEquals("বৃষ্টির দিন", searchResultBn[0].title)
    }

    @Test
    fun `delete story entry correctly`() = runBlocking {
        val story = StoryEntryEntity(pageNumber = 1, dateString = "July 25, 2026", title = "P1", content = "C1")
        val generatedId = dao.insertStory(story)

        var stories = dao.getAllStories().first()
        assertEquals(1, stories.size)

        dao.deleteStoryPermanently(generatedId)
        stories = dao.getAllStories().first()
        assertEquals(0, stories.size)
    }
}

package com.example.util

import android.content.Context
import android.net.Uri
import com.example.data.*
import kotlinx.coroutines.flow.firstOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.io.InputStreamReader
import java.io.OutputStreamWriter

object BackupRestoreUtil {

    suspend fun exportDataToJson(context: Context, dao: DiaryDao, uri: Uri): Boolean {
        return try {
            val stories = dao.getAllStories().firstOrNull() ?: emptyList()
            val deletedStories = dao.getDeletedStories().firstOrNull() ?: emptyList()
            val profile = dao.getProfile().firstOrNull()
            val cover = dao.getCover().firstOrNull()

            val rootJson = JSONObject().apply {
                put("app", "My Diary")
                put("version", 1)
                put("exportedAtMs", System.currentTimeMillis())

                val storiesArray = JSONArray()
                (stories + deletedStories).forEach { s ->
                    storiesArray.put(JSONObject().apply {
                        put("id", s.id)
                        put("pageNumber", s.pageNumber)
                        put("dateMs", s.dateMs)
                        put("createdMs", s.createdMs)
                        put("lastEditedMs", s.lastEditedMs)
                        put("dateString", s.dateString)
                        put("dayOfWeek", s.dayOfWeek)
                        put("timeString", s.timeString)
                        put("title", s.title)
                        put("content", s.content)
                        put("locationName", s.locationName)
                        put("latitude", s.latitude ?: 0.0)
                        put("longitude", s.longitude ?: 0.0)
                        put("mood", s.mood)
                        put("weather", s.weather)
                        put("signatureType", s.signatureType)
                        put("signatureText", s.signatureText)
                        put("signaturePathData", s.signaturePathData)
                        put("photoUris", s.photoUris)
                        put("tags", s.tags)
                        put("isBookmarked", s.isBookmarked)
                        put("voiceRecordingUri", s.voiceRecordingUri)
                        put("voiceDurationSec", s.voiceDurationSec)
                        put("drawingPathData", s.drawingPathData)
                        put("isDeleted", s.isDeleted)
                        put("deletedAtMs", s.deletedAtMs)
                        put("isPinned", s.isPinned)
                    })
                }
                put("stories", storiesArray)

                val moods = dao.getAllMoodEntries().firstOrNull() ?: emptyList()
                val moodsArray = JSONArray()
                moods.forEach { m ->
                    moodsArray.put(JSONObject().apply {
                        put("id", m.id)
                        put("dateMs", m.dateMs)
                        put("dateString", m.dateString)
                        put("mood", m.mood)
                        put("optionalNote", m.optionalNote)
                        put("linkedStoryId", m.linkedStoryId ?: -1)
                        put("createdAtMs", m.createdAtMs)
                        put("updatedAtMs", m.updatedAtMs)
                    })
                }
                put("moods", moodsArray)

                if (profile != null) {
                    put("profile", JSONObject().apply {
                        put("fullName", profile.fullName)
                        put("nickname", profile.nickname)
                        put("birthday", profile.birthday)
                        put("residence", profile.residence)
                        put("family", profile.family)
                        put("friends", profile.friends)
                        put("dreams", profile.dreams)
                        put("goals", profile.goals)
                        put("thingsILove", profile.thingsILove)
                        put("thingsIFear", profile.thingsIFear)
                        put("favoriteThings", profile.favoriteThings)
                        put("lifeStory", profile.lifeStory)
                        put("importantPeople", profile.importantPeople)
                        put("personalTimeline", profile.personalTimeline)
                    })
                }

                if (cover != null) {
                    put("cover", JSONObject().apply {
                        put("title", cover.title)
                        put("ownerName", cover.ownerName)
                        put("startDate", cover.startDate)
                        put("quote", cover.quote)
                        put("coverTheme", cover.coverTheme)
                    })
                }
            }

            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                OutputStreamWriter(outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(rootJson.toString(2))
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun importDataFromJson(context: Context, dao: DiaryDao, uri: Uri): Boolean {
        return try {
            val jsonString = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                InputStreamReader(inputStream, Charsets.UTF_8).use { reader ->
                    reader.readText()
                }
            } ?: return false

            val rootJson = JSONObject(jsonString)
            if (rootJson.has("stories")) {
                val storiesArray = rootJson.getJSONArray("stories")
                for (i in 0 until storiesArray.length()) {
                    val obj = storiesArray.getJSONObject(i)
                    val story = StoryEntryEntity(
                        pageNumber = obj.optInt("pageNumber", 1),
                        dateMs = obj.optLong("dateMs", System.currentTimeMillis()),
                        createdMs = obj.optLong("createdMs", System.currentTimeMillis()),
                        lastEditedMs = obj.optLong("lastEditedMs", System.currentTimeMillis()),
                        dateString = obj.optString("dateString", ""),
                        dayOfWeek = obj.optString("dayOfWeek", ""),
                        timeString = obj.optString("timeString", ""),
                        title = obj.optString("title", ""),
                        content = obj.optString("content", ""),
                        locationName = obj.optString("locationName", ""),
                        latitude = obj.optDouble("latitude", 23.8103),
                        longitude = obj.optDouble("longitude", 90.4125),
                        mood = obj.optString("mood", "Peaceful"),
                        weather = obj.optString("weather", "Sunny"),
                        signatureType = obj.optString("signatureType", "TYPED"),
                        signatureText = obj.optString("signatureText", ""),
                        signaturePathData = obj.optString("signaturePathData", ""),
                        photoUris = obj.optString("photoUris", ""),
                        tags = obj.optString("tags", ""),
                        isBookmarked = obj.optBoolean("isBookmarked", false),
                        voiceRecordingUri = obj.optString("voiceRecordingUri", ""),
                        voiceDurationSec = obj.optInt("voiceDurationSec", 0),
                        drawingPathData = obj.optString("drawingPathData", ""),
                        isDeleted = obj.optBoolean("isDeleted", false),
                        deletedAtMs = obj.optLong("deletedAtMs", 0L),
                        isPinned = obj.optBoolean("isPinned", false)
                    )
                    dao.insertStory(story)
                }
            }

            if (rootJson.has("moods")) {
                val moodsArray = rootJson.getJSONArray("moods")
                for (i in 0 until moodsArray.length()) {
                    val m = moodsArray.getJSONObject(i)
                    val linkedId = m.optLong("linkedStoryId", -1)
                    val moodEntry = MoodEntryEntity(
                        dateMs = m.optLong("dateMs", System.currentTimeMillis()),
                        dateString = m.optString("dateString", ""),
                        mood = m.optString("mood", "😊 আনন্দিত"),
                        optionalNote = m.optString("optionalNote", ""),
                        linkedStoryId = if (linkedId > 0) linkedId else null,
                        createdAtMs = m.optLong("createdAtMs", System.currentTimeMillis()),
                        updatedAtMs = m.optLong("updatedAtMs", System.currentTimeMillis())
                    )
                    dao.insertMoodEntry(moodEntry)
                }
            }

            if (rootJson.has("profile")) {
                val p = rootJson.getJSONObject("profile")
                dao.saveProfile(
                    PersonalProfileEntity(
                        fullName = p.optString("fullName", ""),
                        nickname = p.optString("nickname", ""),
                        birthday = p.optString("birthday", ""),
                        residence = p.optString("residence", ""),
                        family = p.optString("family", ""),
                        friends = p.optString("friends", ""),
                        dreams = p.optString("dreams", ""),
                        goals = p.optString("goals", ""),
                        thingsILove = p.optString("thingsILove", ""),
                        thingsIFear = p.optString("thingsIFear", ""),
                        favoriteThings = p.optString("favoriteThings", ""),
                        lifeStory = p.optString("lifeStory", ""),
                        importantPeople = p.optString("importantPeople", ""),
                        personalTimeline = p.optString("personalTimeline", "")
                    )
                )
            }

            if (rootJson.has("cover")) {
                val c = rootJson.getJSONObject("cover")
                dao.saveCover(
                    DiaryCoverEntity(
                        title = c.optString("title", ""),
                        ownerName = c.optString("ownerName", ""),
                        startDate = c.optString("startDate", ""),
                        quote = c.optString("quote", ""),
                        coverTheme = c.optString("coverTheme", "EMERALD")
                    )
                )
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

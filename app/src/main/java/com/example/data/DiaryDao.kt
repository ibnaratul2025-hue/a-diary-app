package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaryDao {

    // COVER
    @Query("SELECT * FROM diary_cover WHERE id = 1")
    fun getCover(): Flow<DiaryCoverEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCover(cover: DiaryCoverEntity)

    // PROFILE / ABOUT ME
    @Query("SELECT * FROM personal_profile WHERE id = 1")
    fun getProfile(): Flow<PersonalProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveProfile(profile: PersonalProfileEntity)

    // STORIES
    @Query("SELECT * FROM story_entries WHERE isDeleted = 0 ORDER BY dateMs DESC, id DESC")
    fun getAllStories(): Flow<List<StoryEntryEntity>>

    @Query("SELECT * FROM story_entries WHERE isDeleted = 1 ORDER BY deletedAtMs DESC")
    fun getDeletedStories(): Flow<List<StoryEntryEntity>>

    @Query("SELECT * FROM story_entries WHERE id = :id")
    suspend fun getStoryById(id: Long): StoryEntryEntity?

    @Query("SELECT * FROM story_entries WHERE dateString = :dateString AND isDeleted = 0 ORDER BY createdMs ASC")
    fun getStoriesForDate(dateString: String): Flow<List<StoryEntryEntity>>

    @Query("SELECT * FROM story_entries WHERE isDeleted = 0 AND (content LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%' OR locationName LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%') ORDER BY dateMs DESC")
    fun searchStories(query: String): Flow<List<StoryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntryEntity): Long

    @Update
    suspend fun updateStory(story: StoryEntryEntity)

    @Query("UPDATE story_entries SET isDeleted = 1, deletedAtMs = :deletedAtMs WHERE id = :id")
    suspend fun moveToTrash(id: Long, deletedAtMs: Long = System.currentTimeMillis())

    @Query("UPDATE story_entries SET isDeleted = 0 WHERE id = :id")
    suspend fun restoreFromTrash(id: Long)

    @Query("DELETE FROM story_entries WHERE id = :id")
    suspend fun deleteStoryPermanently(id: Long)

    @Query("DELETE FROM story_entries WHERE isDeleted = 1")
    suspend fun emptyTrash()

    // LOCATION MEMORIES
    @Query("SELECT * FROM location_memories ORDER BY id DESC")
    fun getAllLocationMemories(): Flow<List<LocationMemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationMemory(locationMemory: LocationMemoryEntity): Long

    @Query("DELETE FROM location_memories WHERE id = :id")
    suspend fun deleteLocationMemory(id: Long)

    // CALENDAR EVENTS
    @Query("SELECT * FROM calendar_events ORDER BY id DESC")
    fun getAllCalendarEvents(): Flow<List<CalendarEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalendarEvent(event: CalendarEventEntity): Long

    @Query("DELETE FROM calendar_events WHERE id = :id")
    suspend fun deleteCalendarEvent(id: Long)

    // SIGNATURE
    @Query("SELECT * FROM saved_signature WHERE id = 1")
    fun getSavedSignature(): Flow<SavedSignatureEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSignature(signature: SavedSignatureEntity)

    // MOOD ENTRIES
    @Query("SELECT * FROM mood_entries ORDER BY dateMs DESC, id DESC")
    fun getAllMoodEntries(): Flow<List<MoodEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMoodEntry(mood: MoodEntryEntity): Long

    @Query("DELETE FROM mood_entries WHERE id = :id")
    suspend fun deleteMoodEntry(id: Long)
}

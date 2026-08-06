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
    @Query("SELECT * FROM story_entries ORDER BY dateMs DESC, id DESC")
    fun getAllStories(): Flow<List<StoryEntryEntity>>

    @Query("SELECT * FROM story_entries WHERE id = :id")
    suspend fun getStoryById(id: Long): StoryEntryEntity?

    @Query("SELECT * FROM story_entries WHERE dateString = :dateString ORDER BY createdMs ASC")
    fun getStoriesForDate(dateString: String): Flow<List<StoryEntryEntity>>

    @Query("SELECT * FROM story_entries WHERE content LIKE '%' || :query || '%' OR title LIKE '%' || :query || '%' OR locationName LIKE '%' || :query || '%' OR tags LIKE '%' || :query || '%' ORDER BY dateMs DESC")
    fun searchStories(query: String): Flow<List<StoryEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: StoryEntryEntity): Long

    @Update
    suspend fun updateStory(story: StoryEntryEntity)

    @Query("DELETE FROM story_entries WHERE id = :id")
    suspend fun deleteStory(id: Long)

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
}

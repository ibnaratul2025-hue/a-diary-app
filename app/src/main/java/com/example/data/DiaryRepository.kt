package com.example.data

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class DiaryRepository(private val dao: DiaryDao) {

    val cover: Flow<DiaryCoverEntity?> = dao.getCover()
    val profile: Flow<PersonalProfileEntity?> = dao.getProfile()
    val allStories: Flow<List<StoryEntryEntity>> = dao.getAllStories()
    val deletedStories: Flow<List<StoryEntryEntity>> = dao.getDeletedStories()
    val locationMemories: Flow<List<LocationMemoryEntity>> = dao.getAllLocationMemories()
    val calendarEvents: Flow<List<CalendarEventEntity>> = dao.getAllCalendarEvents()
    val savedSignature: Flow<SavedSignatureEntity?> = dao.getSavedSignature()
    val allMoodEntries: Flow<List<MoodEntryEntity>> = dao.getAllMoodEntries()

    init {
        // Seed default initial database content if empty
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        val existingCover = dao.getCover().firstOrNull()
        if (existingCover == null) {
            dao.saveCover(DiaryCoverEntity())
        }

        val existingProfile = dao.getProfile().firstOrNull()
        if (existingProfile == null) {
            dao.saveProfile(PersonalProfileEntity())
        }

        val signature = dao.getSavedSignature().firstOrNull()
        if (signature == null) {
            dao.saveSignature(SavedSignatureEntity(typedName = "Owner"))
        }
    }

    suspend fun saveCover(cover: DiaryCoverEntity) = dao.saveCover(cover)
    suspend fun saveProfile(profile: PersonalProfileEntity) = dao.saveProfile(profile)
    suspend fun insertStory(story: StoryEntryEntity) = dao.insertStory(story)
    suspend fun updateStory(story: StoryEntryEntity) = dao.updateStory(story)
    suspend fun moveToTrash(id: Long) = dao.moveToTrash(id, System.currentTimeMillis())
    suspend fun restoreFromTrash(id: Long) = dao.restoreFromTrash(id)
    suspend fun deleteStoryPermanently(id: Long) = dao.deleteStoryPermanently(id)
    suspend fun emptyTrash() = dao.emptyTrash()
    suspend fun getStoryById(id: Long) = dao.getStoryById(id)
    fun getStoriesForDate(dateString: String) = dao.getStoriesForDate(dateString)
    fun searchStories(query: String) = dao.searchStories(query)

    suspend fun insertLocationMemory(memory: LocationMemoryEntity) = dao.insertLocationMemory(memory)
    suspend fun deleteLocationMemory(id: Long) = dao.deleteLocationMemory(id)

    suspend fun insertCalendarEvent(event: CalendarEventEntity) = dao.insertCalendarEvent(event)
    suspend fun deleteCalendarEvent(id: Long) = dao.deleteCalendarEvent(id)

    suspend fun saveSignature(signature: SavedSignatureEntity) = dao.saveSignature(signature)

    suspend fun insertMoodEntry(mood: MoodEntryEntity) = dao.insertMoodEntry(mood)
    suspend fun deleteMoodEntry(id: Long) = dao.deleteMoodEntry(id)
}

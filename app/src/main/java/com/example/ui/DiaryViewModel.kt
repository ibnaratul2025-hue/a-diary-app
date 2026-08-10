package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.util.DiaryLanguage
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

enum class DiarySection {
    COVER,
    INDEX,
    ABOUT_ME,
    CALENDAR,
    MAP,
    DAILY_STORIES,
    PAGE_OVERVIEW,
    NEW_ENTRY,
    EDIT_ENTRY,
    SEARCH,
    TRASH,
    FAVORITES,
    ON_THIS_DAY,
    MOOD_TRACKER,
    STORAGE
}

data class DiaryUiState(
    val currentSection: DiarySection = DiarySection.COVER,
    val selectedPageId: Long? = null,
    val currentPageIndex: Int = 0,
    val selectedDateString: String = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date()),
    val searchQuery: String = "",
    val isEditingCover: Boolean = false,
    val isEditingProfile: Boolean = false,
    val selectedMapLocation: LocationMemoryEntity? = null,
    val editingStory: StoryEntryEntity? = null,
    val selectedLanguage: DiaryLanguage = DiaryLanguage.ENGLISH
)

class DiaryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: DiaryRepository

    init {
        val dao = AppDatabase.getInstance(application).diaryDao()
        repository = DiaryRepository(dao)
    }

    val cover: StateFlow<DiaryCoverEntity?> = repository.cover
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val profile: StateFlow<PersonalProfileEntity?> = repository.profile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allStories: StateFlow<List<StoryEntryEntity>> = repository.allStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deletedStories: StateFlow<List<StoryEntryEntity>> = repository.deletedStories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteStories: StateFlow<List<StoryEntryEntity>> = allStories
        .map { stories -> stories.filter { it.isBookmarked } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val pinnedStories: StateFlow<List<StoryEntryEntity>> = allStories
        .map { stories -> stories.filter { it.isPinned } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allMoodEntries: StateFlow<List<MoodEntryEntity>> = repository.allMoodEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val onThisDayStories: StateFlow<List<StoryEntryEntity>> = allStories
        .map { stories ->
            val todayCal = Calendar.getInstance()
            val todayMonth = todayCal.get(Calendar.MONTH)
            val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
            val todayYear = todayCal.get(Calendar.YEAR)

            stories.filter { story ->
                val entryCal = Calendar.getInstance().apply { timeInMillis = story.dateMs }
                entryCal.get(Calendar.MONTH) == todayMonth &&
                entryCal.get(Calendar.DAY_OF_MONTH) == todayDay &&
                entryCal.get(Calendar.YEAR) != todayYear
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val locationMemories: StateFlow<List<LocationMemoryEntity>> = repository.locationMemories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val calendarEvents: StateFlow<List<CalendarEventEntity>> = repository.calendarEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedSignature: StateFlow<SavedSignatureEntity?> = repository.savedSignature
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _uiState = MutableStateFlow(DiaryUiState())
    val uiState: StateFlow<DiaryUiState> = _uiState.asStateFlow()

    val filteredStories: StateFlow<List<StoryEntryEntity>> = combine(
        allStories,
        _uiState.map { it.searchQuery }.distinctUntilChanged()
    ) { stories, query ->
        if (query.isBlank()) {
            stories
        } else {
            val q = query.lowercase().trim()
            stories.filter { story ->
                story.title.lowercase().contains(q) ||
                story.content.lowercase().contains(q) ||
                story.locationName.lowercase().contains(q) ||
                story.tags.lowercase().contains(q) ||
                story.dateString.lowercase().contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation
    fun setSection(section: DiarySection) {
        _uiState.update { it.copy(currentSection = section) }
    }

    fun selectPage(storyId: Long) {
        val stories = allStories.value
        val index = stories.indexOfFirst { it.id == storyId }
        _uiState.update {
            it.copy(
                selectedPageId = storyId,
                currentPageIndex = if (index >= 0) index else 0,
                currentSection = DiarySection.DAILY_STORIES
            )
        }
    }

    fun selectPageIndex(index: Int) {
        val stories = allStories.value
        if (index in stories.indices) {
            _uiState.update {
                it.copy(
                    currentPageIndex = index,
                    selectedPageId = stories[index].id,
                    currentSection = DiarySection.DAILY_STORIES
                )
            }
        }
    }

    fun selectDate(dateString: String) {
        _uiState.update { it.copy(selectedDateString = dateString) }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setLanguage(language: DiaryLanguage) {
        _uiState.update { it.copy(selectedLanguage = language) }
    }

    // Cover Actions
    fun saveCover(title: String, ownerName: String, startDate: String, quote: String, theme: String) {
        viewModelScope.launch {
            val current = cover.value ?: DiaryCoverEntity()
            repository.saveCover(
                current.copy(
                    title = title,
                    ownerName = ownerName,
                    startDate = startDate,
                    quote = quote,
                    coverTheme = theme
                )
            )
            _uiState.update { it.copy(isEditingCover = false) }
        }
    }

    fun toggleEditCover(editing: Boolean) {
        _uiState.update { it.copy(isEditingCover = editing) }
    }

    // Profile Actions
    fun saveProfile(profile: PersonalProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile)
            _uiState.update { it.copy(isEditingProfile = false) }
        }
    }

    fun toggleEditProfile(editing: Boolean) {
        _uiState.update { it.copy(isEditingProfile = editing) }
    }

    // Story Actions
    fun createNewStory(
        title: String,
        content: String,
        dateString: String,
        dayOfWeek: String,
        timeString: String,
        locationName: String,
        latitude: Double?,
        longitude: Double?,
        mood: String,
        weather: String,
        signatureType: String,
        signatureText: String,
        signaturePathData: String,
        photoUris: String,
        tags: String
    ) {
        viewModelScope.launch {
            val storiesCount = allStories.value.size
            val newPageNum = 184 + storiesCount // Continuation of infinite book page numbering
            val newStory = StoryEntryEntity(
                pageNumber = newPageNum,
                dateMs = System.currentTimeMillis(),
                createdMs = System.currentTimeMillis(),
                lastEditedMs = System.currentTimeMillis(),
                dateString = dateString,
                dayOfWeek = dayOfWeek,
                timeString = timeString,
                title = title,
                content = content,
                locationName = locationName,
                latitude = latitude,
                longitude = longitude,
                mood = mood,
                weather = weather,
                signatureType = signatureType,
                signatureText = signatureText,
                signaturePathData = signaturePathData,
                photoUris = photoUris,
                tags = tags
            )
            val newId = repository.insertStory(newStory)
            selectPage(newId)
        }
    }

    fun prepareEditStory(story: StoryEntryEntity) {
        _uiState.update {
            it.copy(
                editingStory = story,
                currentSection = DiarySection.EDIT_ENTRY
            )
        }
    }

    fun updateStory(story: StoryEntryEntity) {
        viewModelScope.launch {
            repository.updateStory(story.copy(lastEditedMs = System.currentTimeMillis()))
            _uiState.update { it.copy(editingStory = null, currentSection = DiarySection.DAILY_STORIES) }
        }
    }

    fun toggleBookmark(id: Long) {
        viewModelScope.launch {
            val story = repository.getStoryById(id)
            if (story != null) {
                repository.updateStory(story.copy(isBookmarked = !story.isBookmarked))
            }
        }
    }

    fun togglePin(id: Long) {
        viewModelScope.launch {
            val story = repository.getStoryById(id)
            if (story != null) {
                repository.updateStory(story.copy(isPinned = !story.isPinned))
            }
        }
    }

    fun saveMood(mood: String, note: String = "", dateString: String = "", dateMs: Long = System.currentTimeMillis(), linkedStoryId: Long? = null) {
        viewModelScope.launch {
            val moodEntry = MoodEntryEntity(
                dateMs = dateMs,
                dateString = dateString,
                mood = mood,
                optionalNote = note,
                linkedStoryId = linkedStoryId,
                createdAtMs = System.currentTimeMillis(),
                updatedAtMs = System.currentTimeMillis()
            )
            repository.insertMoodEntry(moodEntry)
        }
    }

    fun deleteMood(id: Long) {
        viewModelScope.launch {
            repository.deleteMoodEntry(id)
        }
    }

    fun moveToTrash(id: Long) {
        viewModelScope.launch {
            repository.moveToTrash(id)
            val updatedList = allStories.value.filterNot { it.id == id }
            if (updatedList.isNotEmpty()) {
                selectPage(updatedList.first().id)
            } else {
                setSection(DiarySection.INDEX)
            }
        }
    }

    fun restoreStory(id: Long) {
        viewModelScope.launch {
            repository.restoreFromTrash(id)
        }
    }

    fun deleteStoryPermanently(id: Long) {
        viewModelScope.launch {
            repository.deleteStoryPermanently(id)
        }
    }

    fun emptyTrash() {
        viewModelScope.launch {
            repository.emptyTrash()
        }
    }

    // Map Location Memory Actions
    fun addLocationMemory(placeName: String, division: String, district: String, lat: Double, lng: Double, date: String, notes: String) {
        viewModelScope.launch {
            repository.insertLocationMemory(
                LocationMemoryEntity(
                    placeName = placeName,
                    division = division,
                    district = district,
                    latitude = lat,
                    longitude = lng,
                    visitDate = date,
                    notes = notes
                )
            )
        }
    }

    fun selectMapLocation(location: LocationMemoryEntity?) {
        _uiState.update { it.copy(selectedMapLocation = location) }
    }

    fun deleteLocationMemory(id: Long) {
        viewModelScope.launch {
            repository.deleteLocationMemory(id)
            if (_uiState.value.selectedMapLocation?.id == id) {
                _uiState.update { it.copy(selectedMapLocation = null) }
            }
        }
    }

    // Calendar Event Actions
    fun addCalendarEvent(dateString: String, title: String, category: String, notes: String) {
        viewModelScope.launch {
            repository.insertCalendarEvent(
                CalendarEventEntity(
                    dateString = dateString,
                    title = title,
                    category = category,
                    notes = notes
                )
            )
        }
    }

    fun deleteCalendarEvent(id: Long) {
        viewModelScope.launch {
            repository.deleteCalendarEvent(id)
        }
    }

    // Signature Actions
    fun saveSignature(typedName: String, pathDataJson: String) {
        viewModelScope.launch {
            repository.saveSignature(SavedSignatureEntity(typedName = typedName, signaturePathData = pathDataJson))
        }
    }
}

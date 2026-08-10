package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.DiaryCoverEntity
import com.example.data.PersonalProfileEntity
import com.example.ui.DiarySection
import com.example.ui.DiaryViewModel
import com.example.ui.components.BookBottomNavigation
import com.example.ui.screens.*
import com.example.ui.theme.DiaryTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DiaryTheme {
                DiaryMainApp()
            }
        }
    }
}

@Composable
fun DiaryMainApp(viewModel: DiaryViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val cover by viewModel.cover.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val stories by viewModel.allStories.collectAsStateWithLifecycle()
    val filteredStories by viewModel.filteredStories.collectAsStateWithLifecycle()
    val locationMemories by viewModel.locationMemories.collectAsStateWithLifecycle()
    val calendarEvents by viewModel.calendarEvents.collectAsStateWithLifecycle()
    val savedSignature by viewModel.savedSignature.collectAsStateWithLifecycle()

    val deletedStories by viewModel.deletedStories.collectAsStateWithLifecycle()
    val favoriteStories by viewModel.favoriteStories.collectAsStateWithLifecycle()
    val onThisDayStories by viewModel.onThisDayStories.collectAsStateWithLifecycle()
    val moodEntries by viewModel.allMoodEntries.collectAsStateWithLifecycle()

    val currentCover = cover ?: DiaryCoverEntity()
    val currentProfile = profile ?: PersonalProfileEntity()

    Scaffold(
        bottomBar = {
            BookBottomNavigation(
                currentSection = uiState.currentSection,
                onSectionSelected = { section -> viewModel.setSection(section) },
                language = uiState.selectedLanguage
            )
        },
        contentWindowInsets = WindowInsets.statusBars
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.currentSection) {
                DiarySection.COVER -> {
                    CoverScreen(
                        cover = currentCover,
                        onOpenDiary = { viewModel.setSection(DiarySection.DAILY_STORIES) },
                        onSaveCover = { title, name, start, quote, theme ->
                            viewModel.saveCover(title, name, start, quote, theme)
                        },
                        language = uiState.selectedLanguage,
                        onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.ABOUT_ME -> {
                    AboutMeScreen(
                        profile = currentProfile,
                        onSaveProfile = { newProfile -> viewModel.saveProfile(newProfile) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.INDEX, DiarySection.SEARCH -> {
                    IndexScreen(
                        stories = filteredStories,
                        searchQuery = uiState.searchQuery,
                        onSearchQueryChanged = { query -> viewModel.setSearchQuery(query) },
                        onNavigateSection = { section -> viewModel.setSection(section) },
                        onSelectStory = { storyId -> viewModel.selectPage(storyId) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.CALENDAR -> {
                    CalendarScreen(
                        stories = stories,
                        events = calendarEvents,
                        selectedDateString = uiState.selectedDateString,
                        onSelectDate = { dateStr -> viewModel.selectDate(dateStr) },
                        onSelectStory = { storyId -> viewModel.selectPage(storyId) },
                        onCreateStoryForDate = { dateStr ->
                            viewModel.selectDate(dateStr)
                            viewModel.setSection(DiarySection.NEW_ENTRY)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.MAP -> {
                    BangladeshMapScreen(
                        locationMemories = locationMemories,
                        selectedLocation = uiState.selectedMapLocation,
                        onSelectLocation = { location -> viewModel.selectMapLocation(location) },
                        onAddLocationMemory = { name, div, dist, lat, lng, date, notes ->
                            viewModel.addLocationMemory(name, div, dist, lat, lng, date, notes)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.DAILY_STORIES -> {
                    DailyStoriesScreen(
                        stories = stories,
                        currentPageIndex = uiState.currentPageIndex,
                        onPageIndexSelected = { index -> viewModel.selectPageIndex(index) },
                        onEditStory = { story -> viewModel.prepareEditStory(story) },
                        onDeleteStory = { storyId -> viewModel.moveToTrash(storyId) },
                        onOpenPageOverview = { viewModel.setSection(DiarySection.PAGE_OVERVIEW) },
                        onOpenNewEntry = { viewModel.setSection(DiarySection.NEW_ENTRY) },
                        language = uiState.selectedLanguage,
                        onLanguageSelected = { lang -> viewModel.setLanguage(lang) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.NEW_ENTRY -> {
                    NewEntryScreen(
                        savedSignature = savedSignature,
                        onSaveNewEntry = { title, content, dateStr, day, time, loc, lat, lng, mood, weather, sigType, sigText, sigPath, photos, tags ->
                            viewModel.createNewStory(
                                title, content, dateStr, day, time, loc, lat, lng, mood, weather, sigType, sigText, sigPath, photos, tags
                            )
                        },
                        onBack = { viewModel.setSection(DiarySection.DAILY_STORIES) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.EDIT_ENTRY -> {
                    uiState.editingStory?.let { editingStory ->
                        EditEntryScreen(
                            story = editingStory,
                            onSaveUpdate = { updatedStory -> viewModel.updateStory(updatedStory) },
                            onBack = { viewModel.setSection(DiarySection.DAILY_STORIES) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                DiarySection.PAGE_OVERVIEW -> {
                    PageOverviewScreen(
                        stories = stories,
                        onSelectPageIndex = { index -> viewModel.selectPageIndex(index) },
                        onBack = { viewModel.setSection(DiarySection.DAILY_STORIES) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.TRASH -> {
                    TrashScreen(
                        deletedStories = deletedStories,
                        onRestore = { id -> viewModel.restoreStory(id) },
                        onDeletePermanently = { id -> viewModel.deleteStoryPermanently(id) },
                        onEmptyTrash = { viewModel.emptyTrash() },
                        onBack = { viewModel.setSection(DiarySection.INDEX) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.FAVORITES -> {
                    FavoritesAndOnThisDayScreen(
                        title = "Favorite Memories (বুকমার্ক)",
                        subtitle = "Your starred bookmarked pages",
                        stories = favoriteStories,
                        onSelectStory = { storyId -> viewModel.selectPage(storyId) },
                        onToggleFavorite = { id -> viewModel.toggleBookmark(id) },
                        onBack = { viewModel.setSection(DiarySection.INDEX) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.ON_THIS_DAY -> {
                    FavoritesAndOnThisDayScreen(
                        title = "On This Day (এই দিনে)",
                        subtitle = "Memories written on this day in past years",
                        stories = onThisDayStories,
                        onSelectStory = { storyId -> viewModel.selectPage(storyId) },
                        onToggleFavorite = { id -> viewModel.toggleBookmark(id) },
                        onBack = { viewModel.setSection(DiarySection.INDEX) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.MOOD_TRACKER -> {
                    MoodTrackerScreen(
                        moodEntries = moodEntries,
                        onSaveMood = { mood, note, dateStr, dateMs ->
                            viewModel.saveMood(mood, note, dateStr, dateMs)
                        },
                        onDeleteMood = { id -> viewModel.deleteMood(id) },
                        onBack = { viewModel.setSection(DiarySection.INDEX) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                DiarySection.STORAGE -> {
                    StorageScreen(
                        stories = stories,
                        onBack = { viewModel.setSection(DiarySection.INDEX) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

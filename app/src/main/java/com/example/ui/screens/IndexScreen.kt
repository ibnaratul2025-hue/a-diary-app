package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryEntryEntity
import com.example.ui.DiarySection
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*

@Composable
fun IndexScreen(
    stories: List<StoryEntryEntity>,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onNavigateSection: (DiarySection) -> Unit,
    onSelectStory: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredStories = remember(stories, searchQuery) {
        if (searchQuery.isBlank()) stories else {
            stories.filter { story ->
                story.content.contains(searchQuery, ignoreCase = true) ||
                        story.title.contains(searchQuery, ignoreCase = true) ||
                        story.locationName.contains(searchQuery, ignoreCase = true) ||
                        story.tags.contains(searchQuery, ignoreCase = true) ||
                        story.dateString.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    val pinnedStories = remember(stories) { stories.filter { it.isPinned } }

    PaperPageSurface(
        modifier = modifier,
        showRuledLines = false,
        showMarginLine = false
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "সূচিপত্র ও অনুসন্ধান",
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                color = InkMuted
            )
            Text(
                text = "আমার ডায়েরি সূচি",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = InkDark
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChanged,
                placeholder = { Text("কীওয়ার্ড, তারিখ বা স্থান দিয়ে খুঁজুন...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = InkMuted) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChanged("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "মুছুন", tint = InkMuted)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = InkDark,
                    unfocusedBorderColor = PaperLine,
                    focusedContainerColor = PaperAged,
                    unfocusedContainerColor = PaperAged
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (searchQuery.isBlank()) {
                // Major Book Sections Index
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Text(
                            text = "ডায়েরির বিভাগসমূহ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkMuted,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    item {
                        IndexSectionCard(
                            title = "প্রচ্ছদ পৃষ্ঠা (Cover)",
                            pageLabel = "পৃষ্ঠা ১",
                            icon = Icons.Default.Book,
                            onClick = { onNavigateSection(DiarySection.COVER) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "আমার কথা (ব্যক্তিগত পরিচয়)",
                            pageLabel = "পৃষ্ঠা ১০",
                            icon = Icons.Default.Person,
                            onClick = { onNavigateSection(DiarySection.ABOUT_ME) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "জীবনের ক্যালেন্ডার (Calendar)",
                            pageLabel = "পৃষ্ঠা ৩০",
                            icon = Icons.Default.CalendarMonth,
                            onClick = { onNavigateSection(DiarySection.CALENDAR) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "বাংলাদেশ স্মৃতি মানচিত্র (Map)",
                            pageLabel = "পৃষ্ঠা ৫০",
                            icon = Icons.Default.Map,
                            onClick = { onNavigateSection(DiarySection.MAP) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "দৈনন্দিন ডায়েরি ও স্মৃতিলেখা",
                            pageLabel = "পৃষ্ঠা ১৮৪",
                            icon = Icons.Default.AutoStories,
                            onClick = { onNavigateSection(DiarySection.DAILY_STORIES) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "অনুভূতির ট্র্যাকার (Mood Tracker)",
                            pageLabel = "অনুভূতি",
                            icon = Icons.Default.Mood,
                            onClick = { onNavigateSection(DiarySection.MOOD_TRACKER) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "প্রিয় স্মৃতিসমূহ (বুকমার্ক)",
                            pageLabel = "বুকমার্ক",
                            icon = Icons.Default.Bookmark,
                            onClick = { onNavigateSection(DiarySection.FAVORITES) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "এই দিনে (স্মৃতির ইতিহাস)",
                            pageLabel = "ইতিহাস",
                            icon = Icons.Default.History,
                            onClick = { onNavigateSection(DiarySection.ON_THIS_DAY) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "মেমোরি ও স্টোরেজ ম্যানেজমেন্ট",
                            pageLabel = "স্টোরেজ",
                            icon = Icons.Default.Storage,
                            onClick = { onNavigateSection(DiarySection.STORAGE) }
                        )
                    }
                    item {
                        IndexSectionCard(
                            title = "পুনর্ব্যবহার ট্র্যাশ (Recycle Bin)",
                            pageLabel = "ট্র্যাশ",
                            icon = Icons.Default.Delete,
                            onClick = { onNavigateSection(DiarySection.TRASH) }
                        )
                    }

                    if (pinnedStories.isNotEmpty()) {
                        item {
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "📌 পিন করা বিশেষ পৃষ্ঠা",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldFoil,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        }

                        items(pinnedStories) { story ->
                            StoryIndexCard(story = story, onClick = { onSelectStory(story.id) })
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "সাম্প্রতিক ডায়েরি পৃষ্ঠা",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = InkMuted,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    items(stories) { story ->
                        StoryIndexCard(story = story, onClick = { onSelectStory(story.id) })
                    }
                }
            } else {
                // Search Results View
                Text(
                    text = "\"$searchQuery\" এর জন্য ${filteredStories.size} টি ফলাফল পাওয়া গেছে",
                    fontSize = 12.sp,
                    color = InkMuted,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                if (filteredStories.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "আপনার অনুসন্ধানের সাথে মেলে এমন কোনো ডায়েরি পাওয়া যায়নি।",
                            color = InkMuted,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredStories) { story ->
                            StoryIndexCard(story = story, onClick = { onSelectStory(story.id) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IndexSectionCard(
    title: String,
    pageLabel: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .border(1.dp, PaperLine, RoundedCornerShape(8.dp)),
        color = PaperAged
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = InkDark, modifier = Modifier.size(20.dp))
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = FontFamily.Serif,
                    color = InkDark
                )
            }
            Text(
                text = pageLabel,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = GoldFoil
            )
        }
    }
}

@Composable
private fun StoryIndexCard(
    story: StoryEntryEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .border(1.dp, PaperLine, RoundedCornerShape(8.dp)),
        color = PaperAged
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${story.dateString} — Page ${story.pageNumber}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = GoldFoil
                )
                Text(
                    text = story.locationName,
                    fontSize = 11.sp,
                    color = InkMuted
                )
            }

            if (story.title.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = story.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Serif,
                    color = InkDark
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = story.content.take(120) + if (story.content.length > 120) "..." else "",
                fontSize = 13.sp,
                fontFamily = FontFamily.Serif,
                color = InkMuted,
                lineHeight = 18.sp
            )
        }
    }
}

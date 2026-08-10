package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryEntryEntity
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*

@Composable
fun FavoritesAndOnThisDayScreen(
    title: String,
    subtitle: String,
    stories: List<StoryEntryEntity>,
    onSelectStory: (Long) -> Unit,
    onToggleFavorite: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    PaperPageSurface(
        modifier = modifier,
        showRuledLines = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = InkDark)
                }
                Column {
                    Text(
                        text = title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (stories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No Memories Found",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = InkMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Matching entries will appear here.",
                            fontSize = 13.sp,
                            color = InkMuted.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(stories, key = { it.id }) { story ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PaperAged,
                            tonalElevation = 2.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectStory(story.id) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = story.title.ifBlank { "Untitled Entry" },
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = InkDark
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${story.dateString} • Page ${story.pageNumber}",
                                        fontSize = 12.sp,
                                        color = InkMuted
                                    )
                                    if (story.content.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = story.content.take(100) + if (story.content.length > 100) "..." else "",
                                            fontSize = 13.sp,
                                            color = InkDark.copy(alpha = 0.8f),
                                            maxLines = 2
                                        )
                                    }
                                }

                                IconButton(onClick = { onToggleFavorite(story.id) }) {
                                    Icon(
                                        imageVector = if (story.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Favorite",
                                        tint = if (story.isBookmarked) GoldFoil else InkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

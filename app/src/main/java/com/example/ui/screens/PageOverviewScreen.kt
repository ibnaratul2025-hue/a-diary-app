package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryEntryEntity
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*

@Composable
fun PageOverviewScreen(
    stories: List<StoryEntryEntity>,
    onSelectPageIndex: (Int) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    PaperPageSurface(
        modifier = modifier,
        showRuledLines = false,
        showMarginLine = false
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = InkDark)
                }
                Text(
                    text = "Page Overview Grid",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = InkDark
                )
            }

            Text(
                text = "Tap any page thumbnail to open your life book:",
                fontSize = 12.sp,
                color = InkMuted,
                modifier = Modifier.padding(start = 12.dp, bottom = 12.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                itemsIndexed(stories) { index, story ->
                    Surface(
                        modifier = Modifier
                            .aspectRatio(0.72f)
                            .clip(RoundedCornerShape(6.dp))
                            .border(1.dp, PaperLine, RoundedCornerShape(6.dp))
                            .clickable { onSelectPageIndex(index) },
                        color = PaperAged,
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = story.dateString,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldFoil
                            )

                            Text(
                                text = if (story.title.isNotBlank()) story.title else story.content.take(40) + "...",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Serif,
                                color = InkDark,
                                lineHeight = 13.sp,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = "Pg ${story.pageNumber}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = InkMuted,
                                modifier = Modifier.align(Alignment.End)
                            )
                        }
                    }
                }
            }
        }
    }
}

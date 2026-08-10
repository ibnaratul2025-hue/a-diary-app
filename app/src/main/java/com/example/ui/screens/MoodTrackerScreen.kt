package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MoodEntryEntity
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*
import com.example.util.BanglaUtils
import com.example.util.DiaryLanguage
import java.text.SimpleDateFormat
import java.util.*

data class MoodOption(val emoji: String, val label: String)

val MOOD_OPTIONS = listOf(
    MoodOption("😊", "আনন্দিত"),
    MoodOption("😌", "শান্ত"),
    MoodOption("🙂", "ভালো"),
    MoodOption("😐", "স্বাভাবিক"),
    MoodOption("😔", "মন খারাপ"),
    MoodOption("😣", "চাপগ্রস্ত"),
    MoodOption("😡", "রাগান্বিত"),
    MoodOption("❤️", "ভালোবাসায় ভরা"),
    MoodOption("🔥", "অনুপ্রাণিত"),
    MoodOption("😴", "ক্লান্ত")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodTrackerScreen(
    moodEntries: List<MoodEntryEntity>,
    onSaveMood: (mood: String, note: String, dateString: String, dateMs: Long) -> Unit,
    onDeleteMood: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedMood by remember { mutableStateOf(MOOD_OPTIONS[0]) }
    var optionalNote by remember { mutableStateOf("") }
    var showSavedMessage by remember { mutableStateOf(false) }

    val calendar = remember { Calendar.getInstance() }
    var currentYear by remember { mutableIntStateOf(calendar.get(Calendar.YEAR)) }
    var currentMonth by remember { mutableIntStateOf(calendar.get(Calendar.MONTH)) }

    val todayDateStr = remember { BanglaUtils.formatDate(SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date()), DiaryLanguage.BANGLA) }

    PaperPageSurface(
        modifier = modifier,
        showRuledLines = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            // Top Navigation Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "ফিরে যান", tint = InkDark)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "মনের অনুভূতি ট্র্যাকার (Mood Tracker)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                    Text(
                        text = todayDateStr,
                        fontSize = 12.sp,
                        color = InkMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Section 1: Quick Mood Input
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PaperAged,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "আজকে আপনার অনুভূতি কেমন?",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MOOD_OPTIONS.forEach { item ->
                            val isSelected = selectedMood == item
                            FilterChip(
                                selected = isSelected,
                                onClick = { selectedMood = item },
                                label = {
                                    Text(
                                        text = "${item.emoji} ${item.label}",
                                        fontSize = 13.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = if (isSelected) Color.White else InkDark
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ForestGreen,
                                    containerColor = PaperBackground
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = optionalNote,
                        onValueChange = { optionalNote = it },
                        placeholder = { Text("কেন এমন লাগছে? (ঐচ্ছিক)", fontSize = 13.sp, color = InkMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 2,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ForestGreen,
                            unfocusedBorderColor = InkMuted.copy(alpha = 0.4f)
                        )
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val fullMoodStr = "${selectedMood.emoji} ${selectedMood.label}"
                            onSaveMood(fullMoodStr, optionalNote, todayDateStr, System.currentTimeMillis())
                            optionalNote = ""
                            showSavedMessage = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ForestGreen),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("অনুভূতি সংরক্ষণ করুন", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    if (showSavedMessage) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✓ অনুভূতি সফলভাবে সংরক্ষিত হয়েছে",
                            color = ForestGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 2: Mood Timeline
            if (moodEntries.isNotEmpty()) {
                Text(
                    text = "সাম্প্রতিক অনুভূতির টাইমলাইন",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = InkDark
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(moodEntries.take(15)) { entry ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PaperAged,
                            modifier = Modifier.width(100.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = entry.mood.split(" ").firstOrNull() ?: "😊",
                                    fontSize = 24.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = entry.mood.split(" ").drop(1).joinToString(" "),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkDark,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = entry.dateString.take(12),
                                    fontSize = 10.sp,
                                    color = InkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

            // Section 3: Monthly Summary Counts
            val monthMoodCounts = remember(moodEntries, currentMonth, currentYear) {
                val cal = Calendar.getInstance()
                val currentMonthEntries = moodEntries.filter { entry ->
                    cal.timeInMillis = entry.dateMs
                    cal.get(Calendar.MONTH) == currentMonth && cal.get(Calendar.YEAR) == currentYear
                }
                currentMonthEntries.groupBy { it.mood }
                    .mapValues { it.value.size }
            }

            Text(
                text = "মাসিক অনুভূতির সারসংক্ষেপ",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = InkDark
            )
            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PaperAged,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (monthMoodCounts.isEmpty()) {
                        Text(
                            text = "এই মাসে কোনো অনুভূতি সংরক্ষিত নেই।",
                            fontSize = 13.sp,
                            color = InkMuted
                        )
                    } else {
                        monthMoodCounts.forEach { (moodStr, count) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = moodStr, fontSize = 14.sp, color = InkDark, fontFamily = FontFamily.Serif)
                                Text(
                                    text = "${BanglaUtils.toBengaliDigits(count.toString())} দিন",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ForestGreen
                                )
                            }
                            HorizontalDivider(color = InkMuted.copy(alpha = 0.2f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 4: History list
            Text(
                text = "অনুভূতির ইতিহাস",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = InkDark
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (moodEntries.isEmpty()) {
                Text(
                    text = "এখনো কোনো অনুভূতি যুক্ত করা হয়নি।",
                    fontSize = 13.sp,
                    color = InkMuted
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    moodEntries.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = PaperAged,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.mood,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = InkDark
                                    )
                                    if (item.optionalNote.isNotBlank()) {
                                        Text(
                                            text = item.optionalNote,
                                            fontSize = 13.sp,
                                            color = InkDark.copy(alpha = 0.8f)
                                        )
                                    }
                                    Text(
                                        text = item.dateString,
                                        fontSize = 11.sp,
                                        color = InkMuted
                                    )
                                }
                                IconButton(onClick = { onDeleteMood(item.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "মুছুন", tint = CrimsonAccent, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

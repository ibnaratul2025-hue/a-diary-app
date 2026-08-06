package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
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
import com.example.data.CalendarEventEntity
import com.example.data.StoryEntryEntity
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

import com.example.util.BanglaUtils

@Composable
fun CalendarScreen(
    stories: List<StoryEntryEntity>,
    events: List<CalendarEventEntity>,
    selectedDateString: String,
    onSelectDate: (String) -> Unit,
    onSelectStory: (Long) -> Unit,
    onCreateStoryForDate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var calendarInstance by remember { mutableStateOf(Calendar.getInstance().apply { time = Date() }) }

    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.US) }
    val dayFormat = remember { SimpleDateFormat("MMMM d, yyyy", Locale.US) }

    val seasonInfo = remember(calendarInstance) {
        BanglaUtils.getBengaliSeasonInfo(calendarInstance.time)
    }

    val monthDays = remember(calendarInstance) {
        getDaysForMonth(calendarInstance)
    }

    val selectedDateStories = remember(stories, selectedDateString) {
        stories.filter { it.dateString.equals(selectedDateString, ignoreCase = true) }
    }

    PaperPageSurface(
        modifier = modifier,
        showRuledLines = false,
        showMarginLine = false
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "বাংলা বর্ষপঞ্জি • ${seasonInfo.seasonNameBn}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = RibbonCrimson
                    )
                    Text(
                        text = seasonInfo.formattedDisplayBn,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                }

                IconButton(
                    onClick = { onCreateStoryForDate(selectedDateString) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(InkDark)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Entry",
                        tint = PaperBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Month Year Navigation Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    val newCal = calendarInstance.clone() as Calendar
                    newCal.add(Calendar.MONTH, -1)
                    calendarInstance = newCal
                }) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = InkDark)
                }

                Text(
                    text = monthYearFormat.format(calendarInstance.time),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = InkDark
                )

                IconButton(onClick = {
                    val newCal = calendarInstance.clone() as Calendar
                    newCal.add(Calendar.MONTH, 1)
                    calendarInstance = newCal
                }) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = InkDark)
                }
            }

            // Days of week header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি").forEach { day ->
                    Text(
                        text = day,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = RibbonCrimson,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(36.dp)
                    )
                }
            }

            // Month Grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(7),
                modifier = Modifier.height(240.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(monthDays) { dayInfo ->
                    if (dayInfo == null) {
                        Spacer(modifier = Modifier.size(36.dp))
                    } else {
                        val fullDateStr = dayFormat.format(dayInfo.date)
                        val isSelected = fullDateStr.equals(selectedDateString, ignoreCase = true)
                        val hasStory = stories.any { it.dateString.equals(fullDateStr, ignoreCase = true) }

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isSelected -> InkDark
                                        hasStory -> PaperAged
                                        else -> Color.Transparent
                                    }
                                )
                                .border(
                                    width = if (hasStory) 1.dp else 0.dp,
                                    color = if (hasStory) GoldFoil else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { onSelectDate(fullDateStr) },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = BanglaUtils.toBengaliDigits(dayInfo.dayOfMonth.toString()),
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected || hasStory) FontWeight.Bold else FontWeight.Normal,
                                    color = when {
                                        isSelected -> PaperBackground
                                        else -> InkDark
                                    }
                                )
                                if (hasStory && !isSelected) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(GoldFoil)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Divider(color = PaperLine, modifier = Modifier.padding(vertical = 12.dp))

            // Selected Date Entries Section
            Text(
                text = selectedDateString,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = InkDark
            )
            Text(
                text = if (selectedDateStories.isEmpty()) "No diary entries written on this date." else "You have ${selectedDateStories.size} entries for this date:",
                fontSize = 12.sp,
                color = InkMuted
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(selectedDateStories) { story ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onSelectStory(story.id) }
                            .border(1.dp, PaperLine, RoundedCornerShape(8.dp)),
                        color = PaperAged
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = story.timeString,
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
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = story.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    fontFamily = FontFamily.Serif,
                                    color = InkDark
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = story.content.take(100) + "...",
                                fontSize = 12.sp,
                                color = InkMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

data class DayInfo(val dayOfMonth: Int, val date: Date)

private fun getDaysForMonth(cal: Calendar): List<DayInfo?> {
    val result = mutableListOf<DayInfo?>()
    val workingCal = cal.clone() as Calendar
    workingCal.set(Calendar.DAY_OF_MONTH, 1)

    val firstDayOfWeek = workingCal.get(Calendar.DAY_OF_WEEK) - 1 // 0 for Sun
    val daysInMonth = workingCal.getActualMaximum(Calendar.DAY_OF_MONTH)

    for (i in 0 until firstDayOfWeek) {
        result.add(null)
    }

    for (day in 1..daysInMonth) {
        workingCal.set(Calendar.DAY_OF_MONTH, day)
        result.add(DayInfo(day, workingCal.time))
    }

    return result
}

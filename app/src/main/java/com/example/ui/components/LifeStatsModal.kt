package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.ui.theme.*
import com.example.util.BanglaUtils

@Composable
fun LifeStatsModal(
    stories: List<StoryEntryEntity>,
    isBangla: Boolean,
    onDismiss: () -> Unit
) {
    val totalPages = stories.size
    val totalWords = stories.sumOf { it.content.split("\\s+".toRegex()).size }
    val uniqueDays = stories.map { it.dateString }.distinct().size
    val totalPhotos = stories.count { it.photoUris.isNotBlank() }
    val totalVoice = stories.count { it.voiceRecordingUri.isNotBlank() }
    val totalDrawings = stories.count { it.drawingPathData.isNotBlank() }
    val totalPlaces = stories.map { it.locationName }.filter { it.isNotBlank() }.distinct().size

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = if (isBangla) "জীবন বইয়ের পরিসংখ্যান" else "Life Book Reflections",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = InkDark,
                    fontSize = 20.sp
                )
                Text(
                    text = if (isBangla) "আমার ডায়েরির সংরক্ষিত পৃষ্ঠা ও স্মৃতির সারাংশ" else "A quiet summary of your preserved diary pages",
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Serif,
                    color = InkMuted
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = if (isBangla) "লেখা পৃষ্ঠা" else "Preserved Pages",
                        value = if (isBangla) BanglaUtils.toBengaliDigits(totalPages.toString()) else totalPages.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = if (isBangla) "সংরক্ষিত দিন" else "Days Recorded",
                        value = if (isBangla) BanglaUtils.toBengaliDigits(uniqueDays.toString()) else uniqueDays.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = if (isBangla) "মোট শব্দ সংখ্যা" else "Words Written",
                        value = if (isBangla) BanglaUtils.toBengaliDigits(totalWords.toString()) else totalWords.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = if (isBangla) "বাংলাদেশের স্থান" else "Places Visited",
                        value = if (isBangla) BanglaUtils.toBengaliDigits(totalPlaces.toString()) else totalPlaces.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatCard(
                        title = if (isBangla) "ছবি স্মৃতি" else "Photos Pasted",
                        value = if (isBangla) BanglaUtils.toBengaliDigits(totalPhotos.toString()) else totalPhotos.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = if (isBangla) "ভয়েস মেমোরি" else "Voice Memories",
                        value = if (isBangla) BanglaUtils.toBengaliDigits(totalVoice.toString()) else totalVoice.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBangla) "বন্ধ করুন" else "Close", color = GoldFoil, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = PaperBackground,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(PaperAged)
            .border(1.dp, PaperLine, RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Column {
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = InkDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 11.sp,
                fontFamily = FontFamily.Serif,
                color = InkMuted
            )
        }
    }
}

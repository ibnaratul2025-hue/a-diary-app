package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryEntryEntity
import com.example.ui.theme.*
import com.example.util.BanglaUtils
import com.example.util.OfflineAiEngine
import java.util.Calendar

@Composable
fun LifeAnalyticsModal(
    stories: List<StoryEntryEntity>,
    onDismiss: () -> Unit
) {
    val (currentStreak, maxStreak) = remember(stories) { OfflineAiEngine.calculateStreak(stories) }
    val moodDistribution = remember(stories) { OfflineAiEngine.calculateMoodDistribution(stories) }
    val totalWords = remember(stories) { stories.sumOf { it.content.split("\\s+".toRegex()).size } }

    val monthlySummary = remember(stories) {
        val cal = Calendar.getInstance()
        OfflineAiEngine.generateMonthlySummary(
            stories,
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH)
        )
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .shadow(16.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp)),
        color = Color(0xFFFAF7F0)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Personal Life Analytics",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = LeatherDarkBrown
                    )
                    Text(
                        text = "আমার জীবনের পরিসংখ্যান ও টাইমলাইন",
                        fontSize = 12.sp,
                        color = Color(0xFF8B7D6B)
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = LeatherDarkBrown
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Streak Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp)),
                color = LeatherDarkBrown,
                contentColor = GoldLight
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(GoldFoil.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Streak",
                                tint = GoldLight,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "${BanglaUtils.toBengaliDigits(currentStreak.toString())} Days Writing Streak",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Personal best: ${BanglaUtils.toBengaliDigits(maxStreak.toString())} days",
                                fontSize = 12.sp,
                                color = GoldFoil
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Summary Stats Cards Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    title = "Total Pages",
                    value = BanglaUtils.toBengaliDigits(stories.size.toString()),
                    subtitle = "Life entries",
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Total Words",
                    value = BanglaUtils.toBengaliDigits(totalWords.toString()),
                    subtitle = "Penned in diary",
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 3. Emotion / Mood Distribution Donut Chart (Compose Canvas)
            Text(
                text = "Emotion Spectrum",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = LeatherDarkBrown
            )

            Spacer(modifier = Modifier.height(8.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(12.dp)),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // Donut Chart Canvas
                    val colors = listOf(
                        Color(0xFF2E7D32),
                        Color(0xFF1565C0),
                        Color(0xFFD81B60),
                        Color(0xFFF57F17),
                        Color(0xFF6A1B9A)
                    )

                    Canvas(modifier = Modifier.size(110.dp)) {
                        val total = moodDistribution.values.sum().toFloat().coerceAtLeast(1f)
                        var startAngle = 0f

                        moodDistribution.entries.forEachIndexed { index, entry ->
                            val sweepAngle = (entry.value / total) * 360f
                            val color = colors[index % colors.size]

                            drawArc(
                                color = color,
                                startAngle = startAngle,
                                sweepAngle = sweepAngle,
                                useCenter = false,
                                style = Stroke(width = 24f)
                            )
                            startAngle += sweepAngle
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        moodDistribution.entries.forEachIndexed { index, entry ->
                            val color = colors[index % colors.size]
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${entry.key}: ${BanglaUtils.toBengaliDigits(entry.value.toString())}",
                                    fontSize = 12.sp,
                                    color = LeatherDarkBrown
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Monthly Offline AI Memory Chronicle
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(12.dp))
                    .border(1.dp, GoldFoil.copy(alpha = 0.5f), RoundedCornerShape(12.dp)),
                color = Color(0xFFFFFDF8)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Chronicle",
                            tint = GoldFoil,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Offline Memory Chronicle",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = LeatherDarkBrown
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = monthlySummary,
                        fontSize = 13.sp,
                        color = Color(0xFF4A3B32),
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.shadow(2.dp, RoundedCornerShape(12.dp)),
        color = Color.White
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, fontSize = 12.sp, color = Color(0xFF8B7D6B))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = LeatherDarkBrown)
            Text(text = subtitle, fontSize = 10.sp, color = Color(0xFFA09080))
        }
    }
}

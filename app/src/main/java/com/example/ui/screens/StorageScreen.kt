package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryEntryEntity
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*
import com.example.util.BanglaUtils
import java.io.File

@Composable
fun StorageScreen(
    stories: List<StoryEntryEntity>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var photosSize by remember { mutableStateOf(0L) }
    var voiceSize by remember { mutableStateOf(0L) }
    var orphanedFiles by remember { mutableStateOf<List<File>>(emptyList()) }
    var showCleanedMessage by remember { mutableStateOf(false) }

    LaunchedEffect(stories) {
        val photosDir = File(context.filesDir, "diary_photos")
        if (photosDir.exists()) {
            photosSize = photosDir.walkTopDown().filter { it.isFile }.map { it.length() }.sum()
        }

        val voiceDir = File(context.filesDir, "diary_voice")
        if (voiceDir.exists()) {
            voiceSize = voiceDir.walkTopDown().filter { it.isFile }.map { it.length() }.sum()
        }

        // Find orphaned media
        val referencedUris = stories.flatMap { story ->
            story.photoUris.split(",").filter { it.isNotBlank() } +
            listOf(story.voiceRecordingUri).filter { it.isNotBlank() }
        }.toSet()

        val orphanList = mutableListOf<File>()
        if (photosDir.exists()) {
            photosDir.listFiles()?.forEach { file ->
                if (!referencedUris.contains(file.absolutePath)) {
                    orphanList.add(file)
                }
            }
        }
        if (voiceDir.exists()) {
            voiceDir.listFiles()?.forEach { file ->
                if (!referencedUris.contains(file.absolutePath)) {
                    orphanList.add(file)
                }
            }
        }
        orphanedFiles = orphanList
    }

    fun formatBytes(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format("%.2f MB", mb)
            kb >= 1.0 -> String.format("%.2f KB", kb)
            else -> "$bytes Bytes"
        }
    }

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "ফিরে যান", tint = InkDark)
                }
                Text(
                    text = "মেমোরি ও স্টোরেজ (Storage Management)",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = InkDark
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Storage Details Surface
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PaperAged,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Storage, contentDescription = null, tint = ForestGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ডিভাইস স্টোরেজ ব্যবহার",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = InkDark
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    StorageRow("সংযুক্ত ছবি (Photos):", formatBytes(photosSize))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = InkMuted.copy(alpha = 0.2f))
                    StorageRow("ভয়েস মেমোরি (Voice):", formatBytes(voiceSize))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = InkMuted.copy(alpha = 0.2f))
                    StorageRow("মোট ব্যবহৃত জায়গা:", formatBytes(photosSize + voiceSize))
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Unused / Orphaned Media Section
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = PaperAged,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CleaningServices, contentDescription = null, tint = CrimsonAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "অব্যবহৃত ফাইল ক্লিনার",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = InkDark
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (orphanedFiles.isEmpty()) {
                        Text(
                            text = "কোনো অব্যবহৃত অনাথ মিডিয়া ফাইল পাওয়া যায়নি। আপনার স্টোরেজ সম্পূর্ণ পরিষ্কার!",
                            fontSize = 13.sp,
                            color = InkMuted
                        )
                    } else {
                        val totalOrphanBytes = orphanedFiles.sumOf { it.length() }
                        Text(
                            text = "${BanglaUtils.toBengaliDigits(orphanedFiles.size.toString())} টি অব্যবহৃত ফাইল পাওয়া গেছে (${formatBytes(totalOrphanBytes)})।",
                            fontSize = 13.sp,
                            color = InkDark
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                orphanedFiles.forEach { file -> file.delete() }
                                orphanedFiles = emptyList()
                                photosSize = File(context.filesDir, "diary_photos").walkTopDown().filter { it.isFile }.map { it.length() }.sum()
                                voiceSize = File(context.filesDir, "diary_voice").walkTopDown().filter { it.isFile }.map { it.length() }.sum()
                                showCleanedMessage = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent)
                        ) {
                            Text("অব্যবহৃত মিডিয়া পরিষ্কার করুন", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (showCleanedMessage) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "✓ ফাইলসমূহ সফলভাবে মোছা হয়েছে।",
                            color = ForestGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StorageRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 14.sp, fontFamily = FontFamily.Serif, color = InkDark)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ForestGreen)
    }
}

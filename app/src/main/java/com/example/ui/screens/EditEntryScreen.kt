package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryEntryEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.OfflineAiEngine

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.util.BanglaUtils
import com.example.util.MediaStorageUtil

@Composable
fun EditEntryScreen(
    story: StoryEntryEntity,
    onSaveUpdate: (StoryEntryEntity) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var title by remember(story) { mutableStateOf(story.title) }
    var content by remember(story) { mutableStateOf(story.content) }
    var dateString by remember(story) { mutableStateOf(story.dateString) }
    var timeString by remember(story) { mutableStateOf(story.timeString) }
    var locationName by remember(story) { mutableStateOf(story.locationName) }
    var mood by remember(story) { mutableStateOf(story.mood) }
    var weather by remember(story) { mutableStateOf(story.weather) }
    var signatureType by remember(story) { mutableStateOf(story.signatureType) }
    var signatureText by remember(story) { mutableStateOf(story.signatureText) }
    var signaturePathData by remember(story) { mutableStateOf(story.signaturePathData) }
    var photoUris by remember(story) { mutableStateOf(story.photoUris) }
    var tags by remember(story) { mutableStateOf(story.tags) }

    val seasonInfo = remember(story.dateMs) { BanglaUtils.getBengaliSeasonInfo(java.util.Date(story.dateMs)) }

    var undoStack by remember { mutableStateOf(listOf<String>()) }
    var redoStack by remember { mutableStateOf(listOf<String>()) }
    var isFocusMode by remember { mutableStateOf(false) }

    var showMetadataDialog by remember { mutableStateOf(false) }
    var showSignatureModal by remember { mutableStateOf(false) }

    val newPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val localPath = MediaStorageUtil.savePhotoToLocalAppStorage(context, uri)
            photoUris = if (photoUris.isBlank()) localPath else "$photoUris,$localPath"
        }
    }

    val suggestedTags = remember(content, locationName) {
        OfflineAiEngine.suggestTags(content, locationName)
    }

    val wordCount = remember(content) {
        if (content.isBlank()) 0 else content.trim().split("\\s+".toRegex()).size
    }
    val charCount = remember(content) { content.length }

    PaperPageSurface(
        modifier = modifier,
        showRuledLines = true,
        showMarginLine = !isFocusMode
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = InkDark)
                    }
                    Text(
                        text = "Edit Page ${story.pageNumber}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                }

                Surface(
                    onClick = {
                        onSaveUpdate(
                            story.copy(
                                title = title,
                                content = content,
                                dateString = dateString,
                                timeString = timeString,
                                locationName = locationName,
                                mood = mood,
                                weather = weather,
                                signatureType = signatureType,
                                signatureText = signatureText,
                                signaturePathData = signaturePathData,
                                photoUris = photoUris,
                                tags = tags
                            )
                        )
                    },
                    color = InkDark,
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, tint = PaperBackground, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Update Page", color = PaperBackground, fontSize = 13.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Rich Text Bar
            RichTextFormattingBar(
                onInsertFormat = { fmt ->
                    undoStack = undoStack + content
                    content = content + fmt
                },
                onUndo = {
                    if (undoStack.isNotEmpty()) {
                        redoStack = redoStack + content
                        content = undoStack.last()
                        undoStack = undoStack.dropLast(1)
                    }
                },
                onRedo = {
                    if (redoStack.isNotEmpty()) {
                        undoStack = undoStack + content
                        content = redoStack.last()
                        redoStack = redoStack.dropLast(1)
                    }
                },
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                onToggleFocusMode = { isFocusMode = !isFocusMode },
                isFocusMode = isFocusMode,
                suggestedTags = suggestedTags,
                onSelectSuggestedTag = { tag ->
                    tags = if (tags.isBlank()) tag else "$tags, $tag"
                },
                wordCount = wordCount,
                charCount = charCount
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Printed Header Metadata
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = dateString,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = story.dayOfWeek.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldFoil,
                            letterSpacing = 1.sp
                        )
                        Text(text = timeString, fontSize = 11.sp, color = InkMuted)
                    }
                    Text(
                        text = "${seasonInfo.monthNameBn} ${seasonInfo.yearBn} • ${seasonInfo.seasonNameBn}",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif,
                        color = GoldFoil.copy(alpha = 0.9f)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.clickable { showMetadataDialog = true }
                ) {
                    Text(text = locationName, fontSize = 11.sp, fontFamily = FontFamily.Serif, color = InkMuted)
                    Text(text = "$mood • $weather", fontSize = 10.sp, fontStyle = FontStyle.Italic, color = GoldFoil)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title Field directly on paper
            BasicTextField(
                value = title,
                onValueChange = { title = it },
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif,
                    color = InkDark,
                    lineHeight = 36.sp
                ),
                decorationBox = { inner ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (title.isEmpty()) {
                            Text(
                                text = "Title...",
                                style = TextStyle(
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    color = InkMuted.copy(alpha = 0.5f),
                                    lineHeight = 36.sp
                                )
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            val photoList = MediaStorageUtil.splitPhotoUris(photoUris)
            photoList.forEachIndexed { idx, pUri ->
                PastedPhotoCard(
                    photoUri = pUri,
                    caption = title,
                    dateStr = dateString,
                    isEditing = true,
                    onRemove = {
                        val remaining = photoList.toMutableList().apply { removeAt(idx) }
                        photoUris = MediaStorageUtil.joinPhotoUris(remaining)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Main Content Field directly aligned on ruled lines
            BasicTextField(
                value = content,
                onValueChange = {
                    undoStack = undoStack + content
                    content = it
                },
                minLines = 14,
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Serif,
                    color = InkDark,
                    lineHeight = 36.sp
                ),
                decorationBox = { inner ->
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (content.isEmpty()) {
                            Text(
                                text = "Story content...",
                                style = TextStyle(
                                    fontSize = 16.sp,
                                    fontStyle = FontStyle.Italic,
                                    fontFamily = FontFamily.Serif,
                                    color = InkMuted.copy(alpha = 0.5f),
                                    lineHeight = 36.sp
                                )
                            )
                        }
                        inner()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (story.drawingPathData.isNotBlank()) {
                RenderSavedDrawing(drawingPathData = story.drawingPathData)
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (story.voiceRecordingUri.isNotBlank()) {
                VoiceMemoryCard(recordingUri = story.voiceRecordingUri, durationSec = story.voiceDurationSec)
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Signature area
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showSignatureModal = true },
                horizontalAlignment = Alignment.End
            ) {
                Text("Written by:", fontSize = 11.sp, fontFamily = FontFamily.Serif, color = InkMuted)
                Spacer(modifier = Modifier.height(4.dp))
                if (signatureType == "HANDWRITTEN" && signaturePathData.isNotBlank()) {
                    RenderSavedSignature(
                        pathJson = signaturePathData,
                        modifier = Modifier.width(150.dp).height(48.dp)
                    )
                } else {
                    Text(
                        text = signatureText,
                        fontSize = 20.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.SemiBold,
                        color = InkDark
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // Metadata Modal
    if (showMetadataDialog) {
        AlertDialog(
            onDismissRequest = { showMetadataDialog = false },
            containerColor = PaperAged,
            title = { Text("Entry Metadata", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = InkDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = dateString, onValueChange = { dateString = it }, label = { Text("Date") }, singleLine = true)
                    OutlinedTextField(value = timeString, onValueChange = { timeString = it }, label = { Text("Time") }, singleLine = true)
                    OutlinedTextField(value = locationName, onValueChange = { locationName = it }, label = { Text("Location") }, singleLine = true)
                    OutlinedTextField(value = mood, onValueChange = { mood = it }, label = { Text("Mood") }, singleLine = true)
                    OutlinedTextField(value = weather, onValueChange = { weather = it }, label = { Text("Weather") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = { showMetadataDialog = false }) {
                    Text("Done", color = InkDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Signature Modal
    if (showSignatureModal) {
        AlertDialog(
            onDismissRequest = { showSignatureModal = false },
            containerColor = PaperAged,
            title = { Text("Page Signature", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = InkDark) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = signatureType == "TYPED",
                            onClick = { signatureType = "TYPED" },
                            label = { Text("Typed Script") }
                        )
                        FilterChip(
                            selected = signatureType == "HANDWRITTEN",
                            onClick = { signatureType = "HANDWRITTEN" },
                            label = { Text("Touch Drawing") }
                        )
                    }

                    if (signatureType == "TYPED") {
                        OutlinedTextField(value = signatureText, onValueChange = { signatureText = it }, label = { Text("Name") }, singleLine = true)
                    } else {
                        HandwrittenSignaturePad(
                            initialPathJson = signaturePathData,
                            onSignatureChanged = { signaturePathData = it },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSignatureModal = false }) {
                    Text("Apply Signature", color = InkDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

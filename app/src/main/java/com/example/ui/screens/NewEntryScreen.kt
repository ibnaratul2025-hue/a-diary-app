package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.example.data.SavedSignatureEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.BanglaUtils
import com.example.util.OfflineAiEngine
import java.text.SimpleDateFormat
import java.util.*

import androidx.compose.ui.platform.LocalContext
import com.example.util.MediaStorageUtil

@Composable
fun NewEntryScreen(
    savedSignature: SavedSignatureEntity?,
    onSaveNewEntry: (
        title: String,
        content: String,
        dateString: String,
        dayOfWeek: String,
        timeString: String,
        locationName: String,
        latitude: Double?,
        longitude: Double?,
        mood: String,
        weather: String,
        signatureType: String,
        signatureText: String,
        signaturePathData: String,
        photoUris: String,
        tags: String
    ) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val now = remember { Date() }
    val defaultDate = remember { SimpleDateFormat("MMMM d, yyyy", Locale.US).format(now) }
    val defaultDay = remember { SimpleDateFormat("EEEE", Locale.US).format(now) }
    val defaultTime = remember { SimpleDateFormat("hh:mm a", Locale.US).format(now) }
    val seasonInfo = remember(now) { BanglaUtils.getBengaliSeasonInfo(now) }

    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var dateString by remember { mutableStateOf(defaultDate) }
    var dayOfWeek by remember { mutableStateOf(defaultDay) }
    var timeString by remember { mutableStateOf(defaultTime) }
    var locationName by remember { mutableStateOf("Dhaka, Bangladesh") }
    var mood by remember { mutableStateOf("Peaceful") }
    var weather by remember { mutableStateOf("Sunny") }
    var signatureType by remember { mutableStateOf(savedSignature?.let { "HANDWRITTEN" } ?: "TYPED") }
    var signatureText by remember { mutableStateOf(savedSignature?.typedName ?: "Ismail") }
    var signaturePathData by remember { mutableStateOf(savedSignature?.signaturePathData ?: "") }
    var tags by remember { mutableStateOf("") }

    var photoUri by remember { mutableStateOf("") }
    var voiceUri by remember { mutableStateOf("") }
    var drawingData by remember { mutableStateOf("") }

    var undoStack by remember { mutableStateOf(listOf<String>()) }
    var redoStack by remember { mutableStateOf(listOf<String>()) }

    var isFocusMode by remember { mutableStateOf(false) }
    var showMetadataDialog by remember { mutableStateOf(false) }
    var showSignatureModal by remember { mutableStateOf(false) }
    var showPhotoStudio by remember { mutableStateOf(false) }
    var showDrawingPad by remember { mutableStateOf(false) }
    var showAudioRecorderModal by remember { mutableStateOf(false) }

    val newPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val localPath = MediaStorageUtil.savePhotoToLocalAppStorage(context, uri)
            photoUri = if (photoUri.isBlank()) localPath else "$photoUri,$localPath"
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
            // Header Bar Directly On Paper
            AnimatedVisibility(visible = !isFocusMode) {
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
                            text = "New Page",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = InkDark
                        )
                    }

                    Surface(
                        onClick = {
                            if (content.isNotBlank() || title.isNotBlank()) {
                                onSaveNewEntry(
                                    title,
                                    content,
                                    dateString,
                                    dayOfWeek,
                                    timeString,
                                    locationName,
                                    23.8103,
                                    90.4125,
                                    mood,
                                    weather,
                                    signatureType,
                                    signatureText,
                                    signaturePathData,
                                    photoUri,
                                    if (tags.isNotBlank()) tags else suggestedTags.joinToString(", ")
                                )
                            }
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
                            Text("Save Page", color = PaperBackground, fontSize = 13.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Rich Text Formatting & Writing Tools Strip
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

            // Direct Printed Header Metadata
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
                            text = dayOfWeek.uppercase(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = GoldFoil,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = timeString,
                            fontSize = 11.sp,
                            color = InkMuted
                        )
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
                    Text(
                        text = locationName,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif,
                        color = InkMuted
                    )
                    Text(
                        text = "$mood • $weather",
                        fontSize = 10.sp,
                        fontStyle = FontStyle.Italic,
                        color = GoldFoil
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Title Field directly on ruled paper
            BasicTextField(
                value = title,
                onValueChange = {
                    undoStack = undoStack + content
                    title = it
                },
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
                                text = "Title of entry (optional)...",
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

            // Attached Photo Polaroid Cards
            val photosList = MediaStorageUtil.splitPhotoUris(photoUri)
            photosList.forEachIndexed { idx, pUri ->
                PastedPhotoCard(
                    photoUri = pUri,
                    caption = title,
                    dateStr = dateString,
                    isEditing = true,
                    onRemove = {
                        val remaining = photosList.toMutableList().apply { removeAt(idx) }
                        photoUri = MediaStorageUtil.joinPhotoUris(remaining)
                    }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Attached Voice Memory Card
            if (voiceUri.isNotBlank()) {
                VoiceMemoryCard(
                    recordingUri = voiceUri,
                    dateRecordedStr = dateString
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
                minLines = 12,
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
                                text = "Begin writing your story on the ruled paper...",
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

            Spacer(modifier = Modifier.height(16.dp))

            // Quick Attachments Bar (Photo, Voice, Sketch)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { newPhotoLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "Photo", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Paste Photo", fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = { showAudioRecorderModal = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Mic, contentDescription = "Voice", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Voice Note", fontSize = 11.sp)
                }

                OutlinedButton(
                    onClick = { showDrawingPad = true },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Gesture, contentDescription = "Sketch", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Sketch", fontSize = 11.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Signature area at bottom of page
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

    // Photo Studio Modal
    if (showPhotoStudio) {
        PhotoEditorDialog(
            photoUri = "memory_photo_1.jpg",
            onDismiss = { showPhotoStudio = false },
            onApplyPhotoChanges = { uri, filter, rotation ->
                photoUri = uri
                showPhotoStudio = false
            }
        )
    }

    // Sketch Drawing Pad Modal
    if (showDrawingPad) {
        DrawingPadDialog(
            isBangla = false,
            onDismiss = { showDrawingPad = false },
            onSaveDrawing = { summary ->
                drawingData = summary
                showDrawingPad = false
            }
        )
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

    if (showAudioRecorderModal) {
        AudioRecorderDialog(
            isBangla = true,
            onDismiss = { showAudioRecorderModal = false },
            onSaveVoiceNote = { uri, _ ->
                voiceUri = uri
                showAudioRecorderModal = false
            }
        )
    }
}

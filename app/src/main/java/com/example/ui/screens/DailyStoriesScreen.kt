package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryEntryEntity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.components.AudioRecorderDialog
import com.example.ui.components.DiaryAccessoryStrip
import com.example.ui.components.DrawingPadDialog
import com.example.ui.components.HandwrittenSignaturePad
import com.example.ui.components.LifeStatsModal
import com.example.ui.components.PaperPageSurface
import com.example.ui.components.PaperStyle
import com.example.ui.components.PaperThemeDialog
import com.example.ui.components.PastedPhotoCard
import com.example.ui.components.RenderSavedDrawing
import com.example.ui.components.RenderSavedSignature
import com.example.ui.components.RulingType
import com.example.ui.components.VoiceMemoryCard
import com.example.ui.theme.*
import com.example.util.BanglaUtils
import com.example.util.DiaryLanguage
import com.example.util.PdfExportUtil
import com.example.util.RichTextUtil
import androidx.compose.ui.platform.LocalContext
import java.util.Date

/**
 * Virtual page chunk representation for long entry continuation.
 */
private data class VirtualEntryPage(
    val story: StoryEntryEntity,
    val virtualPageIndex: Int, // 0-based virtual page index for this story
    val totalVirtualPages: Int,
    val textChunk: String,
    val isFirstVirtualPage: Boolean,
    val isLastVirtualPage: Boolean
)

@Composable
fun DailyStoriesScreen(
    stories: List<StoryEntryEntity>,
    currentPageIndex: Int,
    onPageIndexSelected: (Int) -> Unit,
    onEditStory: (StoryEntryEntity) -> Unit,
    onDeleteStory: (Long) -> Unit,
    onOpenPageOverview: () -> Unit,
    onOpenNewEntry: () -> Unit,
    language: DiaryLanguage = DiaryLanguage.ENGLISH,
    onLanguageSelected: (DiaryLanguage) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (stories.isEmpty()) {
        PaperPageSurface(
            modifier = modifier,
            showRuledLines = true,
            showMarginLine = true
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (language == DiaryLanguage.BANGLA) "আপনার জীবনের বইটি খালি" else "Your Life Book is Empty",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (language == DiaryLanguage.BANGLA) "আজই আপনার ডায়েরির পাতাগুলো ভরিয়ে তুলুন।" else "Begin filling your physical diary pages today.",
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = InkMuted
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Surface(
                        onClick = onOpenNewEntry,
                        color = InkDark,
                        shape = RoundedCornerShape(20.dp),
                        shadowElevation = 4.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = PaperBackground, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (language == DiaryLanguage.BANGLA) "প্রথম পাতা লিখুন" else "Write First Entry",
                                color = PaperBackground,
                                fontSize = 14.sp,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val context = LocalContext.current
    val safeStoryIndex = currentPageIndex.coerceIn(0, stories.size - 1)
    val currentStory = stories[safeStoryIndex]

    // Paginate current story into virtual pages (~1200 characters or ~16 lines per page)
    val virtualPages = remember(currentStory.content, currentStory.id) {
        splitStoryIntoVirtualPages(currentStory)
    }

    var currentVirtualSubIndex by remember(currentStory.id) { mutableIntStateOf(0) }
    val safeSubIndex = currentVirtualSubIndex.coerceIn(0, virtualPages.size - 1)
    val activeVirtualPage = virtualPages[safeSubIndex]

    // Editing State directly on paper
    var isDirectEditing by remember(currentStory.id) { mutableStateOf(false) }
    var editableTitle by remember(currentStory.id, currentStory.title) { mutableStateOf(currentStory.title) }
    var editableContent by remember(currentStory.id, currentStory.content) { mutableStateOf(currentStory.content) }
    var editableLocation by remember(currentStory.id, currentStory.locationName) { mutableStateOf(currentStory.locationName) }
    var editableMood by remember(currentStory.id, currentStory.mood) { mutableStateOf(currentStory.mood) }
    var editableWeather by remember(currentStory.id, currentStory.weather) { mutableStateOf(currentStory.weather) }
    var editableSigType by remember(currentStory.id, currentStory.signatureType) { mutableStateOf(currentStory.signatureType) }
    var editableSigText by remember(currentStory.id, currentStory.signatureText) { mutableStateOf(currentStory.signatureText) }
    var editableSigPath by remember(currentStory.id, currentStory.signaturePathData) { mutableStateOf(currentStory.signaturePathData) }
    var isBookmarkedState by remember(currentStory.id, currentStory.isBookmarked) { mutableStateOf(currentStory.isBookmarked) }
    var bookmarkColorState by remember(currentStory.id, currentStory.bookmarkColor) { mutableStateOf(currentStory.bookmarkColor) }
    var paperThemeState by remember(currentStory.id, currentStory.paperTheme) { mutableStateOf(currentStory.paperTheme) }
    var inkColorState by remember(currentStory.id, currentStory.inkColor) { mutableStateOf(currentStory.inkColor) }
    var photoUriState by remember(currentStory.id, currentStory.photoUris) { mutableStateOf(currentStory.photoUris) }
    var voiceUriState by remember(currentStory.id, currentStory.voiceRecordingUri) { mutableStateOf(currentStory.voiceRecordingUri) }
    var drawingState by remember(currentStory.id, currentStory.drawingPathData) { mutableStateOf(currentStory.drawingPathData) }

    // Dialog state
    var showMetadataDialog by remember { mutableStateOf(false) }
    var showSignaturePadModal by remember { mutableStateOf(false) }
    var showPaperThemeModal by remember { mutableStateOf(false) }
    var showDrawingPadModal by remember { mutableStateOf(false) }
    var showLifeStatsModal by remember { mutableStateOf(false) }
    var showAudioRecorderModal by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }
    var isControlsVisible by remember { mutableStateOf(true) }

    // Photo Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val localPath = com.example.util.MediaStorageUtil.savePhotoToLocalAppStorage(context, uri)
            photoUriState = if (photoUriState.isBlank()) localPath else "$photoUriState,$localPath"
            onEditStory(currentStory.copy(photoUris = photoUriState))
        }
    }

    // Active paper style & ink color
    val activePaperStyle = remember(paperThemeState) {
        try { PaperStyle.valueOf(paperThemeState.uppercase()) } catch (_: Exception) { PaperStyle.CLASSIC }
    }
    val activeInkColor = remember(inkColorState) {
        when (inkColorState.uppercase()) {
            "BLUE" -> Color(0xFF1B365D)
            "DARK_BLUE" -> Color(0xFF0F2042)
            "BROWN" -> Color(0xFF3E2723)
            "DARK_GREEN" -> Color(0xFF1B4332)
            "DARK_PURPLE" -> Color(0xFF2C1A4D)
            else -> InkDark
        }
    }

    // Dynamic line height and rule spacing for Bengali vs English text
    val containsBangla = remember(editableTitle, editableContent) {
        BanglaUtils.containsBanglaText(editableTitle) || BanglaUtils.containsBanglaText(editableContent)
    }
    val dynamicLineSpacing = if (containsBangla || language == DiaryLanguage.BANGLA) 38.dp else 32.dp
    val dynamicLineHeight = if (containsBangla || language == DiaryLanguage.BANGLA) 38.sp else 32.sp

    // Physical Page Flip gesture animation state
    var flipAngle by remember { mutableFloatStateOf(0f) }
    var dragAccumulator by remember { mutableFloatStateOf(0f) }

    val draggableState = rememberDraggableState { delta ->
        dragAccumulator += delta
        flipAngle = (dragAccumulator / 10f).coerceIn(-30f, 30f)
    }

    LaunchedEffect(dragAccumulator) {
        if (dragAccumulator > 160f) {
            // Swipe right -> Previous virtual page or previous story
            if (safeSubIndex > 0) {
                currentVirtualSubIndex = safeSubIndex - 1
            } else if (safeStoryIndex > 0) {
                onPageIndexSelected(safeStoryIndex - 1)
            }
            dragAccumulator = 0f
            flipAngle = 0f
        } else if (dragAccumulator < -160f) {
            // Swipe left -> Next virtual page or next story
            if (safeSubIndex < virtualPages.size - 1) {
                currentVirtualSubIndex = safeSubIndex + 1
            } else if (safeStoryIndex < stories.size - 1) {
                onPageIndexSelected(safeStoryIndex + 1)
            }
            dragAccumulator = 0f
            flipAngle = 0f
        }
    }

    val animatedFlipAngle by animateFloatAsState(
        targetValue = flipAngle,
        animationSpec = tween(durationMillis = 150),
        label = "pageFlipAnimation"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .draggable(
                state = draggableState,
                orientation = Orientation.Horizontal,
                onDragStopped = {
                    dragAccumulator = 0f
                    flipAngle = 0f
                }
            )
    ) {
        // Physical Diary Page Surface with Page Turn Rotation Effect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (isControlsVisible) 64.dp else 8.dp)
                .graphicsLayer {
                    rotationY = animatedFlipAngle
                    cameraDistance = 12f * density
                    transformOrigin = TransformOrigin(0f, 0.5f)
                }
        ) {
            PaperPageSurface(
                modifier = Modifier.fillMaxSize(),
                paperStyle = activePaperStyle,
                rulingType = RulingType.RULED,
                showMarginLine = true,
                lineSpacing = dynamicLineSpacing,
                isBookmarked = isBookmarkedState,
                bookmarkColor = bookmarkColorState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (!isDirectEditing) {
                                isControlsVisible = !isControlsVisible
                            }
                        }
                ) {
                    // TOP CONTINUOUS BOOK HEADER (e.g. Chapter 1 • July 2026 • Page 184 of 1268)
                    val continuousHeaderStr = remember(currentStory.pageNumber, stories.size, safeStoryIndex, language) {
                        val chapterNum = (safeStoryIndex / 30) + 1
                        BanglaUtils.formatContinuousBookHeader(
                            pageNumber = currentStory.pageNumber,
                            totalPages = stories.size,
                            chapterNum = chapterNum,
                            monthYearStr = currentStory.dateString,
                            language = language,
                            dateMs = currentStory.dateMs
                        )
                    }

                    Text(
                        text = continuousHeaderStr,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = GoldFoil,
                        letterSpacing = 1.1.sp,
                        modifier = Modifier
                            .padding(bottom = 6.dp)
                            .clickable { showLifeStatsModal = true }
                    )

                    // TOP DIRECT PAPER HEADER
                    val formattedDateStr = remember(currentStory.dateString, language) {
                        BanglaUtils.formatDate(currentStory.dateString, language)
                    }
                    val formattedDayStr = remember(currentStory.dayOfWeek, language) {
                        BanglaUtils.formatDayOfWeek(currentStory.dayOfWeek, language)
                    }
                    val seasonInfo = remember(currentStory.dateMs) {
                        BanglaUtils.getBengaliSeasonInfo(Date(currentStory.dateMs))
                    }
                    val seasonDisplay = if (language == DiaryLanguage.BANGLA) seasonInfo.formattedDisplayBn else seasonInfo.formattedDisplayEn

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = formattedDateStr,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = activeInkColor
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formattedDayStr.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    color = GoldFoil,
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    text = "•",
                                    fontSize = 11.sp,
                                    color = InkMuted
                                )
                                Text(
                                    text = seasonDisplay,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Serif,
                                    color = RibbonCrimson
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            val pageProgressStr = remember(currentStory.pageNumber, safeSubIndex, virtualPages.size, language) {
                                BanglaUtils.formatPageProgress(
                                    pageNumber = currentStory.pageNumber,
                                    monthYearStr = if (virtualPages.size > 1) "${safeSubIndex + 1}/${virtualPages.size}" else "PAGE ${currentStory.pageNumber}",
                                    language = language,
                                    dateMs = currentStory.dateMs
                                )
                            }
                            Text(
                                text = pageProgressStr,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = GoldFoil,
                                letterSpacing = 1.1.sp
                            )

                            if (editableLocation.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.clickable { showMetadataDialog = true }
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Place,
                                        contentDescription = null,
                                        tint = RibbonCrimson,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = editableLocation,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Serif,
                                        color = InkMuted
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Continuation indicator if not on part 1
                    if (safeSubIndex > 0) {
                        Text(
                            text = if (language == DiaryLanguage.BANGLA) "← পৃষ্ঠা ${BanglaUtils.toBengaliDigits(currentStory.pageNumber.toString())} থেকে চলমান" else "← Continued from Page ${currentStory.pageNumber}",
                            fontSize = 11.sp,
                            fontStyle = FontStyle.Italic,
                            fontFamily = FontFamily.Serif,
                            color = InkMuted,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    // Weather / Mood / Auto-save subtle printed row on paper
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (editableMood.isNotBlank() || editableWeather.isNotBlank()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .clickable { showMetadataDialog = true }
                            ) {
                                if (editableMood.isNotBlank()) {
                                    Text(
                                        text = "${if (language == DiaryLanguage.BANGLA) "অনুভূতি" else "Mood"}: $editableMood",
                                        fontSize = 11.sp,
                                        fontStyle = FontStyle.Italic,
                                        fontFamily = FontFamily.Serif,
                                        color = InkMuted
                                    )
                                }
                                if (editableWeather.isNotBlank()) {
                                    Text(
                                        text = "• ${if (language == DiaryLanguage.BANGLA) "আবহাওয়া" else "Weather"}: $editableWeather",
                                        fontSize = 11.sp,
                                        fontStyle = FontStyle.Italic,
                                        fontFamily = FontFamily.Serif,
                                        color = InkMuted
                                    )
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        if (isDirectEditing) {
                            Text(
                                text = if (language == DiaryLanguage.BANGLA) "সংরক্ষিত • ${currentStory.timeString}" else "Saved • ${currentStory.timeString}",
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Serif,
                                color = GoldFoil.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // TITLE AREA (Direct seamless text on paper)
                    if (isDirectEditing) {
                        BasicTextField(
                            value = editableTitle,
                            onValueChange = { editableTitle = it },
                            textStyle = TextStyle(
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                color = InkDark,
                                lineHeight = dynamicLineHeight
                            ),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (editableTitle.isEmpty()) {
                                        Text(
                                            text = if (language == DiaryLanguage.BANGLA) "গল্পের শিরোনাম (লিখতে স্পর্শ করুন)..." else "Title of entry (tap to write)...",
                                            style = TextStyle(
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                fontFamily = FontFamily.Serif,
                                                color = InkMuted.copy(alpha = 0.5f),
                                                lineHeight = dynamicLineHeight
                                            )
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    } else if (currentStory.title.isNotBlank()) {
                        Text(
                            text = currentStory.title,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = InkDark,
                            lineHeight = dynamicLineHeight
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // STORY CONTENT WRITING & READING SURFACE
                    if (isDirectEditing) {
                        BasicTextField(
                            value = editableContent,
                            onValueChange = {
                                editableContent = it
                            },
                            minLines = 12,
                            textStyle = TextStyle(
                                fontSize = 16.sp,
                                fontFamily = FontFamily.Serif,
                                color = InkDark,
                                lineHeight = dynamicLineHeight
                            ),
                            decorationBox = { innerTextField ->
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    if (editableContent.isEmpty()) {
                                        Text(
                                            text = if (language == DiaryLanguage.BANGLA) "হাতে টানা ডায়েরির পাতায় আপনার গল্প লেখা শুরু করুন..." else "Begin writing your daily story on the ruled paper...",
                                            style = TextStyle(
                                                fontSize = 16.sp,
                                                fontStyle = FontStyle.Italic,
                                                fontFamily = FontFamily.Serif,
                                                color = InkMuted.copy(alpha = 0.5f),
                                                lineHeight = dynamicLineHeight
                                            )
                                        )
                                    }
                                    innerTextField()
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            text = RichTextUtil.renderMarkdownToAnnotatedString(activeVirtualPage.textChunk, activeInkColor),
                            fontSize = 16.sp,
                            fontFamily = FontFamily.Serif,
                            color = activeInkColor,
                            lineHeight = dynamicLineHeight,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Virtual Page Continuation Indicator
                    if (!isDirectEditing && !activeVirtualPage.isLastVirtualPage) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .clickable { currentVirtualSubIndex = safeSubIndex + 1 },
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (language == DiaryLanguage.BANGLA) "↓ পরবর্তী পাতায় চলমান..." else "↓ Continuation on next page...",
                                fontSize = 12.sp,
                                fontStyle = FontStyle.Italic,
                                fontFamily = FontFamily.Serif,
                                color = GoldFoil
                            )
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = GoldFoil,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    // ATTACHMENTS (Sketch / Drawing, Photo, Voice Recording)
                    if (isDirectEditing || activeVirtualPage.isLastVirtualPage) {
                        if (drawingState.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            RenderSavedDrawing(
                                drawingPathData = drawingState,
                                isBangla = (language == DiaryLanguage.BANGLA)
                            )
                        }

                        val photoList = com.example.util.MediaStorageUtil.splitPhotoUris(photoUriState)
                        photoList.forEachIndexed { idx, pUri ->
                            Spacer(modifier = Modifier.height(12.dp))
                            PastedPhotoCard(
                                photoUri = pUri,
                                caption = editableTitle,
                                isEditing = isDirectEditing,
                                onRemove = {
                                    val remaining = photoList.toMutableList().apply { removeAt(idx) }
                                    photoUriState = com.example.util.MediaStorageUtil.joinPhotoUris(remaining)
                                    onEditStory(currentStory.copy(photoUris = photoUriState))
                                }
                            )
                        }

                        if (voiceUriState.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            VoiceMemoryCard(
                                recordingUri = voiceUriState,
                                durationSec = currentStory.voiceDurationSec,
                                isBangla = (language == DiaryLanguage.BANGLA)
                            )
                        }
                    }

                    // SIGNATURE AREA (Rendered at bottom of final page)
                    if (isDirectEditing || activeVirtualPage.isLastVirtualPage) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showSignaturePadModal = true },
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = if (language == DiaryLanguage.BANGLA) "লিখেছেন:" else "Written by:",
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Serif,
                                color = InkMuted
                            )
                            Spacer(modifier = Modifier.height(4.dp))

                            if (editableSigType == "HANDWRITTEN" && editableSigPath.isNotBlank()) {
                                RenderSavedSignature(
                                    pathJson = editableSigPath,
                                    modifier = Modifier
                                        .width(150.dp)
                                        .height(48.dp)
                                )
                            } else {
                                Text(
                                    text = editableSigText.ifBlank { if (language == DiaryLanguage.BANGLA) "স্বাক্ষর" else "Signed Entry" },
                                    fontSize = 20.sp,
                                    fontFamily = FontFamily.Serif,
                                    fontStyle = FontStyle.Italic,
                                    fontWeight = FontWeight.SemiBold,
                                    color = InkDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }

        // SUBTLE FLOATING LEATHER ACCESSORY TOOL STRIP
        DiaryAccessoryStrip(
            isVisible = isControlsVisible,
            isDirectEditing = isDirectEditing,
            isBookmarked = isBookmarkedState,
            hasPrevPage = safeSubIndex > 0 || safeStoryIndex > 0,
            hasNextPage = safeSubIndex < virtualPages.size - 1 || safeStoryIndex < stories.size - 1,
            onPrevPage = {
                if (safeSubIndex > 0) {
                    currentVirtualSubIndex = safeSubIndex - 1
                } else if (safeStoryIndex > 0) {
                    onPageIndexSelected(safeStoryIndex - 1)
                }
            },
            onNextPage = {
                if (safeSubIndex < virtualPages.size - 1) {
                    currentVirtualSubIndex = safeSubIndex + 1
                } else if (safeStoryIndex < stories.size - 1) {
                    onPageIndexSelected(safeStoryIndex + 1)
                }
            },
            onToggleEdit = {
                if (isDirectEditing) {
                    // Save entry
                    onEditStory(
                        currentStory.copy(
                            title = editableTitle,
                            content = editableContent,
                            locationName = editableLocation,
                            mood = editableMood,
                            weather = editableWeather,
                            signatureType = editableSigType,
                            signatureText = editableSigText,
                            signaturePathData = editableSigPath,
                            isBookmarked = isBookmarkedState,
                            bookmarkColor = bookmarkColorState,
                            paperTheme = paperThemeState,
                            inkColor = inkColorState,
                            photoUris = photoUriState,
                            voiceRecordingUri = voiceUriState,
                            drawingPathData = drawingState
                        )
                    )
                    isDirectEditing = false
                } else {
                    isDirectEditing = true
                }
            },
            onToggleBookmark = {
                val newBookmark = !isBookmarkedState
                isBookmarkedState = newBookmark
                onEditStory(currentStory.copy(isBookmarked = newBookmark, bookmarkColor = bookmarkColorState))
            },
            onOpenPaperThemePicker = { showPaperThemeModal = true },
            onOpenDrawingPad = { showDrawingPadModal = true },
            onOpenVoiceRecorder = { showAudioRecorderModal = true },
            onOpenPhotoPicker = {
                photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onOpenSignature = { showSignaturePadModal = true },
            onOpenMetadata = { showMetadataDialog = true },
            onOpenOverview = onOpenPageOverview,
            onOpenNewEntry = onOpenNewEntry,
            onExportPdf = {
                PdfExportUtil.exportDiaryToPdf(context, stories, com.example.data.DiaryCoverEntity())
            },
            onDeletePage = { showDeleteConfirmDialog = true },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }

    // MODAL: PAPER THEME & INK COLOR
    if (showPaperThemeModal) {
        PaperThemeDialog(
            currentPaperStyle = activePaperStyle,
            currentInkColor = inkColorState,
            isBangla = language == DiaryLanguage.BANGLA,
            onDismiss = { showPaperThemeModal = false },
            onSelectPaperStyle = { style ->
                paperThemeState = style.name
                onEditStory(currentStory.copy(paperTheme = style.name))
            },
            onSelectInkColor = { ink ->
                inkColorState = ink
                onEditStory(currentStory.copy(inkColor = ink))
            }
        )
    }

    // MODAL: DRAWING / SKETCH PAD
    if (showDrawingPadModal) {
        DrawingPadDialog(
            isBangla = language == DiaryLanguage.BANGLA,
            initialPathData = drawingState,
            onDismiss = { showDrawingPadModal = false },
            onSaveDrawing = { pathSummary ->
                drawingState = pathSummary
                onEditStory(currentStory.copy(drawingPathData = pathSummary))
            }
        )
    }

    // MODAL: LIFE REFLECTIONS / STATS
    if (showLifeStatsModal) {
        LifeStatsModal(
            stories = stories,
            isBangla = language == DiaryLanguage.BANGLA,
            onDismiss = { showLifeStatsModal = false }
        )
    }

    // MODAL DIALOG: METADATA EDITOR (Location, Mood, Weather)
    if (showMetadataDialog) {
        AlertDialog(
            onDismissRequest = { showMetadataDialog = false },
            containerColor = PaperAged,
            title = {
                Text(
                    text = "Page Metadata",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editableLocation,
                        onValueChange = { editableLocation = it },
                        label = { Text("Location (e.g., Savar, Dhaka)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = InkDark,
                            unfocusedBorderColor = PaperLine,
                            focusedContainerColor = PaperBackground
                        )
                    )
                    OutlinedTextField(
                        value = editableMood,
                        onValueChange = { editableMood = it },
                        label = { Text("Mood (e.g., Peaceful, Focused)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = InkDark,
                            unfocusedBorderColor = PaperLine,
                            focusedContainerColor = PaperBackground
                        )
                    )
                    OutlinedTextField(
                        value = editableWeather,
                        onValueChange = { editableWeather = it },
                        label = { Text("Weather (e.g., Rainy, Sunny)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = InkDark,
                            unfocusedBorderColor = PaperLine,
                            focusedContainerColor = PaperBackground
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditStory(
                            currentStory.copy(
                                locationName = editableLocation,
                                mood = editableMood,
                                weather = editableWeather
                            )
                        )
                        showMetadataDialog = false
                    }
                ) {
                    Text("Apply to Page", color = InkDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // MODAL DIALOG: HANDWRITTEN SIGNATURE PAD
    if (showSignaturePadModal) {
        AlertDialog(
            onDismissRequest = { showSignaturePadModal = false },
            containerColor = PaperAged,
            title = {
                Text(
                    text = "Page Signature",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = editableSigType == "TYPED",
                            onClick = { editableSigType = "TYPED" },
                            label = { Text("Typed Script") }
                        )
                        FilterChip(
                            selected = editableSigType == "HANDWRITTEN",
                            onClick = { editableSigType = "HANDWRITTEN" },
                            label = { Text("Touch Drawing") }
                        )
                    }

                    if (editableSigType == "TYPED") {
                        OutlinedTextField(
                            value = editableSigText,
                            onValueChange = { editableSigText = it },
                            label = { Text("Typed Signature Name") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = InkDark,
                                unfocusedBorderColor = PaperLine,
                                focusedContainerColor = PaperBackground
                            )
                        )
                    } else {
                        HandwrittenSignaturePad(
                            initialPathJson = editableSigPath,
                            onSignatureChanged = { pathJson ->
                                editableSigPath = pathJson
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditStory(
                            currentStory.copy(
                                signatureType = editableSigType,
                                signatureText = editableSigText,
                                signaturePathData = editableSigPath
                            )
                        )
                        showSignaturePadModal = false
                    }
                ) {
                    Text("Sign Page", color = InkDark, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // MODAL: AUDIO RECORDER
    if (showAudioRecorderModal) {
        AudioRecorderDialog(
            isBangla = language == DiaryLanguage.BANGLA,
            onDismiss = { showAudioRecorderModal = false },
            onSaveVoiceNote = { uri, durationSec ->
                voiceUriState = uri
                onEditStory(currentStory.copy(voiceRecordingUri = uri, voiceDurationSec = durationSec))
                showAudioRecorderModal = false
            }
        )
    }

    // CONFIRMATION DIALOG: DELETE PAGE
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = PaperAged,
            title = {
                Text(
                    text = if (language == DiaryLanguage.BANGLA)
                        "পৃষ্ঠা ${BanglaUtils.toBengaliDigits(currentStory.pageNumber.toString())} মুছে ফেলবেন?"
                    else
                        "Delete Page ${currentStory.pageNumber}?",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = InkDark
                )
            },
            text = {
                Text(
                    text = if (language == DiaryLanguage.BANGLA)
                        "আপনি কি নিশ্চিত যে এই ডায়েরির পাতাটি স্থায়ীভাবে মুছে ফেলতে চান? এই ক্রিয়াটি বাতিল করা যাবে না।"
                    else
                        "Are you sure you want to permanently delete this diary page? This action cannot be undone.",
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Serif,
                    color = InkDark
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteStory(currentStory.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RibbonCrimson)
                ) {
                    Text(
                        text = if (language == DiaryLanguage.BANGLA) "স্থায়ীভাবে মুছুন" else "Permanently Delete",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(
                        text = if (language == DiaryLanguage.BANGLA) "বাতিল" else "Cancel",
                        color = InkDark
                    )
                }
            }
        )
    }
}

/**
 * Splits long story content into virtual pages (~1200 characters or ~16 lines per page).
 */
private fun splitStoryIntoVirtualPages(story: StoryEntryEntity): List<VirtualEntryPage> {
    val text = story.content
    if (text.length <= 1200) {
        return listOf(
            VirtualEntryPage(
                story = story,
                virtualPageIndex = 0,
                totalVirtualPages = 1,
                textChunk = text,
                isFirstVirtualPage = true,
                isLastVirtualPage = true
            )
        )
    }

    val chunks = mutableListOf<String>()
    val lines = text.split("\n")
    var currentChunk = StringBuilder()
    var currentLineCount = 0

    for (line in lines) {
        currentChunk.append(line).append("\n")
        currentLineCount += 1 + (line.length / 45) // estimate lines based on width
        if (currentLineCount >= 14 || currentChunk.length >= 1000) {
            chunks.add(currentChunk.toString().trimEnd())
            currentChunk = StringBuilder()
            currentLineCount = 0
        }
    }

    if (currentChunk.isNotBlank()) {
        chunks.add(currentChunk.toString().trimEnd())
    }

    if (chunks.isEmpty()) {
        chunks.add("")
    }

    val total = chunks.size
    return chunks.mapIndexed { index, chunk ->
        VirtualEntryPage(
            story = story,
            virtualPageIndex = index,
            totalVirtualPages = total,
            textChunk = chunk,
            isFirstVirtualPage = index == 0,
            isLastVirtualPage = index == total - 1
        )
    }
}

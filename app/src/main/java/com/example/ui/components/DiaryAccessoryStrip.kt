package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

@Composable
fun DiaryAccessoryStrip(
    isVisible: Boolean,
    isDirectEditing: Boolean,
    isBookmarked: Boolean = false,
    hasPrevPage: Boolean,
    hasNextPage: Boolean,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onToggleEdit: () -> Unit,
    onToggleBookmark: () -> Unit = {},
    onOpenPaperThemePicker: () -> Unit = {},
    onOpenDrawingPad: () -> Unit = {},
    onOpenVoiceRecorder: () -> Unit = {},
    onOpenPhotoPicker: () -> Unit = {},
    onOpenSignature: () -> Unit,
    onOpenMetadata: () -> Unit,
    onOpenOverview: () -> Unit,
    onOpenNewEntry: () -> Unit,
    onExportPdf: () -> Unit = {},
    onDeletePage: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .height(52.dp)
                .shadow(elevation = 12.dp, shape = RoundedCornerShape(26.dp), spotColor = Color(0x66000000))
                .clip(RoundedCornerShape(26.dp))
                .border(1.dp, GoldFoil.copy(alpha = 0.5f), RoundedCornerShape(26.dp)),
            color = Color(0xF223160C), // Dark leather translucent tone
            contentColor = GoldLight
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                // Prev Page Button
                AccessoryIconButton(
                    icon = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Page",
                    enabled = hasPrevPage,
                    onClick = onPrevPage
                )

                // Edit / Save Mode Toggle
                AccessoryIconButton(
                    icon = if (isDirectEditing) Icons.Default.Check else Icons.Outlined.Edit,
                    contentDescription = if (isDirectEditing) "Save Entry" else "Write on Page",
                    tint = if (isDirectEditing) GoldLight else GoldFoil,
                    onClick = onToggleEdit
                )

                // Ribbon Bookmark Marker Toggle
                AccessoryIconButton(
                    icon = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = "Ribbon Bookmark",
                    tint = if (isBookmarked) RibbonCrimson else GoldLight,
                    onClick = onToggleBookmark
                )

                // Paper Theme & Fountain Pen Ink Picker
                AccessoryIconButton(
                    icon = Icons.Outlined.Palette,
                    contentDescription = "Paper & Ink Style",
                    onClick = onOpenPaperThemePicker
                )

                // Photo Paste Attachment
                AccessoryIconButton(
                    icon = Icons.Outlined.AddPhotoAlternate,
                    contentDescription = "Paste Photo",
                    onClick = onOpenPhotoPicker
                )

                // Voice Recording Attachment
                AccessoryIconButton(
                    icon = Icons.Outlined.Mic,
                    contentDescription = "Voice Memory",
                    onClick = onOpenVoiceRecorder
                )

                // Sketch / Drawing Canvas
                AccessoryIconButton(
                    icon = Icons.Outlined.Gesture,
                    contentDescription = "Sketch Page",
                    onClick = onOpenDrawingPad
                )

                // Signature Pad Launcher
                AccessoryIconButton(
                    icon = Icons.Outlined.Draw,
                    contentDescription = "Sign Page",
                    onClick = onOpenSignature
                )

                // Location / Weather / Mood Metadata
                AccessoryIconButton(
                    icon = Icons.Outlined.Place,
                    contentDescription = "Metadata",
                    onClick = onOpenMetadata
                )

                // Grid Page Overview
                AccessoryIconButton(
                    icon = Icons.Outlined.GridOn,
                    contentDescription = "Page Overview",
                    onClick = onOpenOverview
                )

                // PDF Export & Share
                AccessoryIconButton(
                    icon = Icons.Outlined.PictureAsPdf,
                    contentDescription = "Export PDF",
                    tint = GoldFoil,
                    onClick = onExportPdf
                )

                // New Entry Page
                AccessoryIconButton(
                    icon = Icons.Default.Add,
                    contentDescription = "New Page",
                    onClick = onOpenNewEntry
                )

                // Delete Page Button
                if (onDeletePage != null) {
                    AccessoryIconButton(
                        icon = Icons.Outlined.Delete,
                        contentDescription = "Delete Page",
                        tint = RibbonCrimson,
                        onClick = onDeletePage
                    )
                }

                // Next Page Button
                AccessoryIconButton(
                    icon = Icons.Default.ChevronRight,
                    contentDescription = "Next Page",
                    enabled = hasNextPage,
                    onClick = onNextPage
                )
            }
        }
    }
}

@Composable
private fun AccessoryIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    tint: Color = GoldLight,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(38.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else GoldFoil.copy(alpha = 0.3f),
            modifier = Modifier.size(19.dp)
        )
    }
}

package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.StoryEntryEntity
import com.example.ui.components.PaperPageSurface
import com.example.ui.theme.*

private val CrimsonAccent = Color(0xFFB71C1C)
private val EmeraldAccent = Color(0xFF2E7D32)

@Composable
fun TrashScreen(
    deletedStories: List<StoryEntryEntity>,
    onRestore: (Long) -> Unit,
    onDeletePermanently: (Long) -> Unit,
    onEmptyTrash: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEmptyTrashConfirm by remember { mutableStateOf(false) }

    PaperPageSurface(
        modifier = modifier,
        showRuledLines = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.dp)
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
                        text = "Recycle Bin (ট্র্যাশ)",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        color = InkDark
                    )
                }

                if (deletedStories.isNotEmpty()) {
                    TextButton(onClick = { showEmptyTrashConfirm = true }) {
                        Icon(Icons.Outlined.DeleteSweep, contentDescription = null, tint = CrimsonAccent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Empty Trash", color = CrimsonAccent, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (deletedStories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Trash is Empty",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = InkMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Deleted diary entries will appear here.",
                            fontSize = 13.sp,
                            color = InkMuted.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(deletedStories, key = { it.id }) { story ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PaperAged,
                            tonalElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = story.title.ifBlank { "Untitled Entry" },
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Serif,
                                        color = InkDark
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${story.dateString} • Page ${story.pageNumber}",
                                        fontSize = 12.sp,
                                        color = InkMuted
                                    )
                                    if (story.content.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = story.content.take(80) + if (story.content.length > 80) "..." else "",
                                            fontSize = 13.sp,
                                            color = InkDark.copy(alpha = 0.8f),
                                            maxLines = 2
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { onRestore(story.id) }) {
                                        Icon(Icons.Default.Restore, contentDescription = "Restore", tint = EmeraldAccent)
                                    }
                                    IconButton(onClick = { onDeletePermanently(story.id) }) {
                                        Icon(Icons.Default.DeleteForever, contentDescription = "Delete Forever", tint = CrimsonAccent)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEmptyTrashConfirm) {
        AlertDialog(
            onDismissRequest = { showEmptyTrashConfirm = false },
            containerColor = PaperAged,
            title = { Text("Empty Trash?", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold, color = InkDark) },
            text = { Text("This will permanently delete all items in the trash. This action cannot be undone.", color = InkDark) },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEmptyTrash()
                        showEmptyTrashConfirm = false
                    }
                ) {
                    Text("Empty All", color = CrimsonAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEmptyTrashConfirm = false }) {
                    Text("Cancel", color = InkMuted)
                }
            }
        )
    }
}

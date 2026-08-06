package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

enum class PhotoFilter {
    ORIGINAL, SEPIA, BLACK_WHITE, VINTAGE_WARM, MONSOON_COOL
}

@Composable
fun PhotoEditorDialog(
    photoUri: String,
    onDismiss: () -> Unit,
    onApplyPhotoChanges: (updatedUri: String, filter: PhotoFilter, rotation: Int) -> Unit
) {
    var selectedFilter by remember { mutableStateOf(PhotoFilter.ORIGINAL) }
    var rotationAngle by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Scrapbook Photo Studio",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = LeatherDarkBrown
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Photo Preview Box with Polaroid Frame styling
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .shadow(8.dp, RoundedCornerShape(4.dp))
                        .border(1.dp, Color(0xFFDDD2C0), RoundedCornerShape(4.dp)),
                    color = Color(0xFFFFFDFA)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Simulated photo with selected filter tint
                        val overlayTint = when (selectedFilter) {
                            PhotoFilter.SEPIA -> Color(0x33704214)
                            PhotoFilter.BLACK_WHITE -> Color(0x33000000)
                            PhotoFilter.VINTAGE_WARM -> Color(0x22FFB74D)
                            PhotoFilter.MONSOON_COOL -> Color(0x2229B6F6)
                            PhotoFilter.ORIGINAL -> Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(Color(0xFFE5DCC6)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Photo Preview\n($photoUri)",
                                fontSize = 11.sp,
                                color = LeatherDarkBrown.copy(alpha = 0.7f)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(overlayTint)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Memories in Polaroid • ${selectedFilter.name}",
                            fontSize = 10.sp,
                            color = Color(0xFF8B7D6B),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Controls row: Rotate, Filter Chips
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { rotationAngle = (rotationAngle + 90) % 360 },
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RotateRight,
                            contentDescription = "Rotate",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "$rotationAngle°", fontSize = 12.sp)
                    }
                }

                // Filter options
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PhotoFilter.values().forEach { filter ->
                        FilterChip(
                            selected = selectedFilter == filter,
                            onClick = { selectedFilter = filter },
                            label = { Text(filter.name.take(6), fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApplyPhotoChanges(photoUri, selectedFilter, rotationAngle)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = LeatherDarkBrown)
            ) {
                Text("Paste on Page", color = GoldLight)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = LeatherDarkBrown)
            }
        },
        containerColor = Color(0xFFFAF7F0),
        shape = RoundedCornerShape(16.dp)
    )
}

package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Photo
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.*

@Composable
fun PastedPhotoCard(
    photoUri: String,
    caption: String = "",
    location: String = "",
    dateStr: String = "",
    isEditing: Boolean = false,
    onRemove: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .rotate(-1.5f) // Subtle paper paste rotation
    ) {
        // Main Polaroid Card Container
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 6.dp, shape = RoundedCornerShape(4.dp), spotColor = Color(0x33000000))
                .border(1.dp, Color(0xFFE2D8C3), RoundedCornerShape(4.dp)),
            color = Color(0xFFFAF7F0), // Polaroid photo border paper tone
            shape = RoundedCornerShape(4.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Photo Frame displaying actual image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF2C2520)),
                    contentAlignment = Alignment.Center
                ) {
                    if (photoUri.isNotBlank()) {
                        AsyncImage(
                            model = photoUri,
                            contentDescription = "Pasted Memory Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Outlined.Photo,
                                contentDescription = "Pasted Memory",
                                tint = GoldFoil,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Memory Snapshot",
                                color = PaperBackground,
                                fontSize = 12.sp,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }

                    if (isEditing) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(6.dp)
                                .background(Color.Black.copy(alpha = 0.65f), shape = RoundedCornerShape(12.dp))
                                .size(28.dp)
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Remove Photo", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                if (caption.isNotBlank() || location.isNotBlank() || dateStr.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = caption.ifBlank { location.ifBlank { "Pasted Memory" } },
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Medium,
                            color = InkDark,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (dateStr.isNotBlank()) {
                            Text(
                                text = dateStr,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Serif,
                                color = InkMuted
                            )
                        }
                    }
                }
            }
        }

        // Top Left Adhesive Tape Corner
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-8).dp, y = (-8).dp)
                .width(44.dp)
                .height(18.dp)
                .rotate(-25f)
                .background(Color(0x80D2B48C)) // Semi-transparent paper tape tone
                .border(0.5.dp, Color(0x40000000))
        )

        // Top Right Adhesive Tape Corner
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 8.dp, y = (-8).dp)
                .width(44.dp)
                .height(18.dp)
                .rotate(25f)
                .background(Color(0x80D2B48C))
                .border(0.5.dp, Color(0x40000000))
        )
    }
}


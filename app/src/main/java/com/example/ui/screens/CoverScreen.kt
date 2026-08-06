package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DiaryCoverEntity
import com.example.ui.components.LeatherCoverSurface
import com.example.ui.components.RenderSavedSignature
import com.example.ui.theme.*
import com.example.util.BanglaUtils
import com.example.util.DiaryLanguage

@Composable
fun CoverScreen(
    cover: DiaryCoverEntity,
    onOpenDiary: () -> Unit,
    onSaveCover: (title: String, ownerName: String, startDate: String, quote: String, theme: String) -> Unit,
    language: DiaryLanguage = DiaryLanguage.ENGLISH,
    onLanguageSelected: (DiaryLanguage) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showEditDialog by remember { mutableStateOf(false) }

    val themeBgColor = when (cover.coverTheme) {
        "BURGUNDY" -> LeatherBurgundy
        "ROYAL_BLUE" -> LeatherRoyalBlue
        "FOREST_GREEN" -> LeatherForestGreen
        else -> LeatherDarkBrown
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF140D07))
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        LeatherCoverSurface(
            themeColor = themeBgColor,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Header Row: Language Toggle & Edit Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Language Switch Pill
                    Surface(
                        onClick = {
                            val nextLang = when (language) {
                                DiaryLanguage.ENGLISH -> DiaryLanguage.BANGLA
                                DiaryLanguage.BANGLA -> DiaryLanguage.AUTO
                                DiaryLanguage.AUTO -> DiaryLanguage.ENGLISH
                            }
                            onLanguageSelected(nextLang)
                        },
                        color = GoldFoil.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, GoldFoil.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Language, contentDescription = null, tint = GoldLight, modifier = Modifier.size(14.dp))
                            Text(
                                text = when (language) {
                                    DiaryLanguage.BANGLA -> "বাংলা"
                                    DiaryLanguage.ENGLISH -> "EN"
                                    DiaryLanguage.AUTO -> "Auto"
                                },
                                color = GoldLight,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(GoldFoil.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Cover",
                            tint = GoldLight
                        )
                    }
                }

                // Title and Owner
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val displayTitle = if (language == DiaryLanguage.BANGLA && cover.title == "My Diary") "আমার ডায়েরি" else cover.title.uppercase()
                    Text(
                        text = displayTitle,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.sp,
                        color = GoldLight,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = cover.ownerName,
                        fontSize = 24.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = GoldFoil,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    val displayStartDate = if (language == DiaryLanguage.BANGLA) BanglaUtils.toBengaliDigits(cover.startDate) else cover.startDate
                    Text(
                        text = displayStartDate,
                        fontSize = 14.sp,
                        color = GoldFoil.copy(alpha = 0.7f),
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Decorative Divider Line
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(1.dp)
                                .background(GoldFoil.copy(alpha = 0.5f))
                        )
                        Text(
                            text = " ❦ ",
                            color = GoldFoil,
                            fontSize = 16.sp
                        )
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .height(1.dp)
                                .background(GoldFoil.copy(alpha = 0.5f))
                        )
                    }
                }

                // Personal Quote & Open Button
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "“${cover.quote}”",
                        fontSize = 16.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = PaperAged,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = onOpenDiary,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GoldFoil,
                            contentColor = LeatherDarkBrown
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth(0.85f)
                            .height(52.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (language == DiaryLanguage.BANGLA) "ডায়েরি খুলুন" else "OPEN DIARY",
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.sp,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        CustomizeCoverDialog(
            cover = cover,
            onDismiss = { showEditDialog = false },
            onSave = { title, name, start, quote, theme ->
                onSaveCover(title, name, start, quote, theme)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun CustomizeCoverDialog(
    cover: DiaryCoverEntity,
    onDismiss: () -> Unit,
    onSave: (title: String, name: String, start: String, quote: String, theme: String) -> Unit
) {
    var title by remember { mutableStateOf(cover.title) }
    var name by remember { mutableStateOf(cover.ownerName) }
    var startDate by remember { mutableStateOf(cover.startDate) }
    var quote by remember { mutableStateOf(cover.quote) }
    var selectedTheme by remember { mutableStateOf(cover.coverTheme) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Customize Diary Cover", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Diary Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = startDate,
                    onValueChange = { startDate = it },
                    label = { Text("Start Date / Year") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = quote,
                    onValueChange = { quote = it },
                    label = { Text("Personal Quote") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Cover Leather Color", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ThemeColorOption("Dark Brown", LeatherDarkBrown, selectedTheme == "LEATHER_DARK") { selectedTheme = "LEATHER_DARK" }
                    ThemeColorOption("Burgundy", LeatherBurgundy, selectedTheme == "BURGUNDY") { selectedTheme = "BURGUNDY" }
                    ThemeColorOption("Royal Blue", LeatherRoyalBlue, selectedTheme == "ROYAL_BLUE") { selectedTheme = "ROYAL_BLUE" }
                    ThemeColorOption("Forest", LeatherForestGreen, selectedTheme == "FOREST_GREEN") { selectedTheme = "FOREST_GREEN" }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, name, startDate, quote, selectedTheme) },
                colors = ButtonDefaults.buttonColors(containerColor = GoldFoil, contentColor = LeatherDarkBrown)
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ThemeColorOption(
    label: String,
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(color)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) GoldFoil else Color.Gray,
                    shape = CircleShape
                )
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 9.sp)
    }
}

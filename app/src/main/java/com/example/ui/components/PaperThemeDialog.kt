package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class InkColorOption(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val color: Color
)

val InkColorList = listOf(
    InkColorOption("BLACK", "Fountain Black", "কালির কালো", Color(0xFF1E1E1E)),
    InkColorOption("BLUE", "Royal Blue", "রয়াল ব্লু", Color(0xFF1B365D)),
    InkColorOption("DARK_BLUE", "Midnight Navy", "গাঢ় নীল", Color(0xFF0F2042)),
    InkColorOption("BROWN", "Chestnut Brown", "বাদামী কালি", Color(0xFF3E2723)),
    InkColorOption("DARK_GREEN", "Forest Green", "গাঢ় সবুজ", Color(0xFF1B4332)),
    InkColorOption("DARK_PURPLE", "Imperial Purple", "বেগুনী কালি", Color(0xFF2C1A4D))
)

@Composable
fun PaperThemeDialog(
    currentPaperStyle: PaperStyle,
    currentInkColor: String,
    isBangla: Boolean,
    onDismiss: () -> Unit,
    onSelectPaperStyle: (PaperStyle) -> Unit,
    onSelectInkColor: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isBangla) "কাগজ ও কালির ধরণ" else "Paper Style & Ink Color",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = InkDark
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Paper Style Selector
                Text(
                    text = if (isBangla) "কাগজের স্টাইল (Paper Style):" else "Paper Texture:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkMuted
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(180.dp)
                ) {
                    items(PaperStyle.values()) { style ->
                        val isSelected = style == currentPaperStyle
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(style.bg)
                                .border(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) GoldFoil else style.line,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { onSelectPaperStyle(style) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = style.name.replace("_", " "),
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (style == PaperStyle.EXECUTIVE) Color.White else InkDark
                            )
                        }
                    }
                }

                Divider(color = PaperLine)

                // Ink Color Selector
                Text(
                    text = if (isBangla) "ঝরনা কলমের কালি (Fountain Pen Ink):" else "Fountain Pen Ink Color:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = InkMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InkColorList.forEach { ink ->
                        val isSelected = ink.id.equals(currentInkColor, ignoreCase = true)
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(ink.color)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) GoldFoil else Color.LightGray,
                                    shape = CircleShape
                                )
                                .clickable { onSelectInkColor(ink.id) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBangla) "সম্পন্ন" else "Done", color = GoldFoil, fontWeight = FontWeight.Bold)
            }
        },
        containerColor = PaperBackground,
        shape = RoundedCornerShape(16.dp)
    )
}

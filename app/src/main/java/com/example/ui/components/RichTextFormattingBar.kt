package com.example.ui.components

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.BanglaUtils

@Composable
fun RichTextFormattingBar(
    onInsertFormat: (String) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    canUndo: Boolean,
    canRedo: Boolean,
    onToggleFocusMode: () -> Unit,
    isFocusMode: Boolean,
    suggestedTags: List<String> = emptyList(),
    onSelectSuggestedTag: (String) -> Unit = {},
    wordCount: Int = 0,
    charCount: Int = 0,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF2C1B10))
            .padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        // Suggested Tags & Bangla Autosuggestions
        if (suggestedTags.isNotEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "AI Tags:",
                    fontSize = 10.sp,
                    color = GoldFoil.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(end = 4.dp)
                )
                suggestedTags.forEach { tag ->
                    SuggestionChip(
                        onClick = { onSelectSuggestedTag(tag) },
                        label = { Text("#$tag", fontSize = 10.sp, color = GoldLight) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = Color(0x33DAA520)
                        ),
                        border = SuggestionChipDefaults.suggestionChipBorder(
                            enabled = true,
                            borderColor = GoldFoil.copy(alpha = 0.5f)
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(26.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Undo / Redo
            FormatIconButton(
                icon = Icons.Default.Undo,
                contentDescription = "Undo",
                enabled = canUndo,
                onClick = onUndo
            )
            FormatIconButton(
                icon = Icons.Default.Redo,
                contentDescription = "Redo",
                enabled = canRedo,
                onClick = onRedo
            )

            VerticalDivider(modifier = Modifier.height(20.dp), color = GoldFoil.copy(alpha = 0.3f))

            // Text Styles
            FormatIconButton(
                icon = Icons.Default.FormatBold,
                contentDescription = "Bold",
                onClick = { onInsertFormat("**bold**") }
            )
            FormatIconButton(
                icon = Icons.Default.FormatItalic,
                contentDescription = "Italic",
                onClick = { onInsertFormat("*italic*") }
            )
            FormatIconButton(
                icon = Icons.Default.FormatUnderlined,
                contentDescription = "Underline",
                onClick = { onInsertFormat("<u>underline</u>") }
            )
            FormatIconButton(
                icon = Icons.Default.AutoFixHigh,
                contentDescription = "Highlight",
                onClick = { onInsertFormat("<mark>highlight</mark>") }
            )
            FormatIconButton(
                icon = Icons.Default.Title,
                contentDescription = "Header",
                onClick = { onInsertFormat("\n# Header\n") }
            )
            FormatIconButton(
                icon = Icons.Default.FormatQuote,
                contentDescription = "Quote Block",
                onClick = { onInsertFormat("\n> Quote\n") }
            )
            FormatIconButton(
                icon = Icons.Default.FormatListBulleted,
                contentDescription = "Bullet List",
                onClick = { onInsertFormat("\n- Item\n") }
            )
            FormatIconButton(
                icon = Icons.Default.CheckCircleOutline,
                contentDescription = "Checklist",
                onClick = { onInsertFormat("\n- [ ] Task\n") }
            )

            VerticalDivider(modifier = Modifier.height(20.dp), color = GoldFoil.copy(alpha = 0.3f))

            // Focus Mode Toggle
            IconButton(
                onClick = onToggleFocusMode,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (isFocusMode) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
                    contentDescription = "Focus Mode",
                    tint = if (isFocusMode) GoldLight else GoldFoil,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = false))

            // Live Writing Stats Widget
            val readTimeMinutes = (wordCount / 200).coerceAtLeast(1)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x22FFFFFF))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${BanglaUtils.toBengaliDigits(wordCount.toString())} words • ${BanglaUtils.toBengaliDigits(charCount.toString())} chars • ~$readTimeMinutes min read",
                    fontSize = 10.sp,
                    color = GoldLight,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun FormatIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(32.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) GoldLight else GoldFoil.copy(alpha = 0.3f),
            modifier = Modifier.size(18.dp)
        )
    }
}

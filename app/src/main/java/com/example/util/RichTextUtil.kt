package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.example.ui.theme.GoldFoil
import com.example.ui.theme.RibbonCrimson

object RichTextUtil {
    fun renderMarkdownToAnnotatedString(
        rawText: String,
        baseColor: Color = Color.Unspecified
    ): AnnotatedString {
        if (rawText.isEmpty()) return buildAnnotatedString { }

        return buildAnnotatedString {
            val lines = rawText.split("\n")
            lines.forEachIndexed { lineIndex, line ->
                when {
                    line.startsWith("# ") -> {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = baseColor
                            )
                        ) {
                            append(line.removePrefix("# "))
                        }
                    }
                    line.startsWith("## ") -> {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = baseColor
                            )
                        ) {
                            append(line.removePrefix("## "))
                        }
                    }
                    line.startsWith("> ") -> {
                        withStyle(
                            SpanStyle(
                                fontStyle = FontStyle.Italic,
                                color = GoldFoil,
                                fontWeight = FontWeight.Medium
                            )
                        ) {
                            append("“ ")
                            append(line.removePrefix("> "))
                            append(" ”")
                        }
                    }
                    line.startsWith("- [ ] ") -> {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = RibbonCrimson)) {
                            append("☐ ")
                        }
                        parseInlineStyles(line.removePrefix("- [ ] "))
                    }
                    line.startsWith("- [x] ") || line.startsWith("- [X] ") -> {
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = GoldFoil)) {
                            append("☑ ")
                        }
                        withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                            parseInlineStyles(line.substring(6))
                        }
                    }
                    line.startsWith("- ") -> {
                        withStyle(SpanStyle(color = GoldFoil, fontWeight = FontWeight.Bold)) {
                            append("• ")
                        }
                        parseInlineStyles(line.removePrefix("- "))
                    }
                    else -> {
                        parseInlineStyles(line)
                    }
                }
                if (lineIndex < lines.size - 1) {
                    append("\n")
                }
            }
        }
    }

    private fun AnnotatedString.Builder.parseInlineStyles(text: String) {
        var cursor = 0
        while (cursor < text.length) {
            val nextBold = text.indexOf("**", cursor)
            val nextItalic = text.indexOf("*", cursor)
            val nextMarkStart = text.indexOf("<mark>", cursor)
            val nextUnderlineStart = text.indexOf("<u>", cursor)

            // Find nearest token
            val tokens = listOfNotNull(
                if (nextBold != -1) "BOLD" to nextBold else null,
                if (nextItalic != -1 && (nextBold == -1 || nextItalic != nextBold)) "ITALIC" to nextItalic else null,
                if (nextMarkStart != -1) "MARK" to nextMarkStart else null,
                if (nextUnderlineStart != -1) "UNDERLINE" to nextUnderlineStart else null
            ).sortedBy { it.second }

            if (tokens.isEmpty()) {
                append(text.substring(cursor))
                break
            }

            val (tokenType, tokenPos) = tokens.first()

            if (tokenPos > cursor) {
                append(text.substring(cursor, tokenPos))
            }

            when (tokenType) {
                "BOLD" -> {
                    val endPos = text.indexOf("**", tokenPos + 2)
                    if (endPos != -1) {
                        val content = text.substring(tokenPos + 2, endPos)
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                            append(content)
                        }
                        cursor = endPos + 2
                    } else {
                        append("**")
                        cursor = tokenPos + 2
                    }
                }
                "ITALIC" -> {
                    val endPos = text.indexOf("*", tokenPos + 1)
                    if (endPos != -1 && !text.substring(tokenPos + 1, endPos).startsWith("*")) {
                        val content = text.substring(tokenPos + 1, endPos)
                        withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                            append(content)
                        }
                        cursor = endPos + 1
                    } else {
                        append("*")
                        cursor = tokenPos + 1
                    }
                }
                "MARK" -> {
                    val endPos = text.indexOf("</mark>", tokenPos + 6)
                    if (endPos != -1) {
                        val content = text.substring(tokenPos + 6, endPos)
                        withStyle(
                            SpanStyle(
                                background = Color(0xFFFFF176),
                                color = Color(0xFF1B1B1B),
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append(" $content ")
                        }
                        cursor = endPos + 7
                    } else {
                        append("<mark>")
                        cursor = tokenPos + 6
                    }
                }
                "UNDERLINE" -> {
                    val endPos = text.indexOf("</u>", tokenPos + 3)
                    if (endPos != -1) {
                        val content = text.substring(tokenPos + 3, endPos)
                        withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                            append(content)
                        }
                        cursor = endPos + 4
                    } else {
                        append("<u>")
                        cursor = tokenPos + 3
                    }
                }
            }
        }
    }
}

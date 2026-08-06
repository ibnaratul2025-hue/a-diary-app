package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import org.json.JSONArray
import org.json.JSONObject

data class DrawnLine(
    val path: List<Offset>,
    val color: Color,
    val strokeWidth: Float,
    val isHighlighter: Boolean = false
)

data class DrawnLineNormalized(
    val normalizedPoints: List<Offset>,
    val color: Color,
    val strokeWidth: Float,
    val isHighlighter: Boolean = false
)

object DrawingPadSerializer {
    fun serialize(lines: List<DrawnLine>, width: Float, height: Float): String {
        if (lines.isEmpty() || width <= 0f || height <= 0f) return ""
        val jsonArray = JSONArray()
        lines.forEach { line ->
            if (line.path.size > 1) {
                val lineObj = JSONObject()
                val argb = line.color.toArgb()
                lineObj.put("color", String.format("#%06X", 0xFFFFFF and argb))
                lineObj.put("alpha", line.color.alpha)
                lineObj.put("strokeWidth", line.strokeWidth)
                lineObj.put("highlighter", line.isHighlighter)
                val pointsArray = JSONArray()
                line.path.forEach { pt ->
                    val ptObj = JSONObject()
                    ptObj.put("x", (pt.x / width).coerceIn(0f, 1f))
                    ptObj.put("y", (pt.y / height).coerceIn(0f, 1f))
                    pointsArray.put(ptObj)
                }
                lineObj.put("points", pointsArray)
                jsonArray.put(lineObj)
            }
        }
        return jsonArray.toString()
    }

    fun deserialize(jsonStr: String): List<DrawnLineNormalized> {
        if (jsonStr.isBlank() || !jsonStr.startsWith("[")) return emptyList()
        val result = mutableListOf<DrawnLineNormalized>()
        try {
            val jsonArray = JSONArray(jsonStr)
            for (i in 0 until jsonArray.length()) {
                val lineObj = jsonArray.getJSONObject(i)
                val hex = lineObj.optString("color", "#000000")
                val alpha = lineObj.optDouble("alpha", 1.0).toFloat()
                val strokeWidth = lineObj.optDouble("strokeWidth", 4.0).toFloat()
                val isHighlighter = lineObj.optBoolean("highlighter", false)
                val parsedColor = try {
                    val base = android.graphics.Color.parseColor(hex)
                    Color(base).copy(alpha = alpha)
                } catch (_: Exception) {
                    InkDark
                }
                val pointsArray = lineObj.optJSONArray("points") ?: continue
                val pts = mutableListOf<Offset>()
                for (j in 0 until pointsArray.length()) {
                    val pObj = pointsArray.getJSONObject(j)
                    pts.add(Offset(pObj.getDouble("x").toFloat(), pObj.getDouble("y").toFloat()))
                }
                if (pts.size > 1) {
                    result.add(DrawnLineNormalized(pts, parsedColor, strokeWidth, isHighlighter))
                }
            }
        } catch (_: Exception) {}
        return result
    }
}

enum class DrawingTool {
    FOUNTAIN_PEN, MARKER, HIGHLIGHTER, PENCIL, ERASER
}

@Composable
fun DrawingPadDialog(
    isBangla: Boolean,
    initialPathData: String = "",
    onDismiss: () -> Unit,
    onSaveDrawing: (String) -> Unit
) {
    var lines by remember { mutableStateOf(mutableListOf<DrawnLine>()) }
    var redoStack by remember { mutableStateOf(mutableListOf<DrawnLine>()) }
    var currentPath by remember { mutableStateOf(mutableListOf<Offset>()) }

    var activeTool by remember { mutableStateOf(DrawingTool.FOUNTAIN_PEN) }
    var selectedColor by remember { mutableStateOf(InkDark) }
    var strokeWidth by remember { mutableFloatStateOf(4f) }
    var showGrid by remember { mutableStateOf(true) }

    var canvasSize by remember { mutableStateOf(androidx.compose.ui.geometry.Size.Zero) }

    val activeColor = when (activeTool) {
        DrawingTool.ERASER -> PaperBackground
        DrawingTool.HIGHLIGHTER -> selectedColor.copy(alpha = 0.35f)
        DrawingTool.PENCIL -> selectedColor.copy(alpha = 0.8f)
        else -> selectedColor
    }

    val activeStroke = when (activeTool) {
        DrawingTool.HIGHLIGHTER -> 18f
        DrawingTool.MARKER -> 10f
        DrawingTool.ERASER -> 24f
        DrawingTool.PENCIL -> strokeWidth
        DrawingTool.FOUNTAIN_PEN -> strokeWidth
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (isBangla) "প্রফেশনাল স্কেচ ও অঙ্কন পাতা" else "Professional Drawing & Sketch Canvas",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        color = InkDark,
                        fontSize = 16.sp
                    )
                    Text(
                        text = if (isBangla) "আঁকা ছবি পৃষ্ঠায় যুক্ত হবে" else "Saved sketch will embed on diary page",
                        fontSize = 10.sp,
                        color = InkMuted
                    )
                }
                Row {
                    IconButton(
                        onClick = {
                            if (lines.isNotEmpty()) {
                                val last = lines.last()
                                lines = lines.dropLast(1).toMutableList()
                                redoStack = (redoStack + last).toMutableList()
                            }
                        },
                        enabled = lines.isNotEmpty()
                    ) {
                        Icon(Icons.Default.Undo, contentDescription = "Undo", tint = if (lines.isNotEmpty()) InkDark else Color.LightGray)
                    }
                    IconButton(
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                val last = redoStack.last()
                                redoStack = redoStack.dropLast(1).toMutableList()
                                lines = (lines + last).toMutableList()
                            }
                        },
                        enabled = redoStack.isNotEmpty()
                    ) {
                        Icon(Icons.Default.Redo, contentDescription = "Redo", tint = if (redoStack.isNotEmpty()) InkDark else Color.LightGray)
                    }
                    IconButton(onClick = { showGrid = !showGrid }) {
                        Icon(Icons.Default.GridOn, contentDescription = "Toggle Grid", tint = if (showGrid) GoldFoil else InkMuted)
                    }
                    IconButton(onClick = {
                        lines = mutableListOf()
                        redoStack = mutableListOf()
                    }) {
                        Icon(Icons.Default.Clear, contentDescription = "Clear", tint = RibbonCrimson)
                    }
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Drawing Tool Palette (Pen, Marker, Highlighter, Pencil, Eraser)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DrawingToolOption("Pen", Icons.Default.Create, activeTool == DrawingTool.FOUNTAIN_PEN) { activeTool = DrawingTool.FOUNTAIN_PEN }
                    DrawingToolOption("Marker", Icons.Default.Brush, activeTool == DrawingTool.MARKER) { activeTool = DrawingTool.MARKER }
                    DrawingToolOption("Highlight", Icons.Outlined.AutoFixHigh, activeTool == DrawingTool.HIGHLIGHTER) { activeTool = DrawingTool.HIGHLIGHTER }
                    DrawingToolOption("Pencil", Icons.Default.ColorLens, activeTool == DrawingTool.PENCIL) { activeTool = DrawingTool.PENCIL }
                    DrawingToolOption("Eraser", Icons.Outlined.CleaningServices, activeTool == DrawingTool.ERASER) { activeTool = DrawingTool.ERASER }
                }

                // Drawing Canvas Surface
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(PaperBackground)
                        .border(1.dp, PaperLine, RoundedCornerShape(8.dp))
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    currentPath = mutableListOf(offset)
                                },
                                onDrag = { change, _ ->
                                    currentPath = (currentPath + change.position).toMutableList()
                                },
                                onDragEnd = {
                                    if (currentPath.isNotEmpty()) {
                                        lines = (lines + DrawnLine(
                                            path = currentPath,
                                            color = activeColor,
                                            strokeWidth = activeStroke,
                                            isHighlighter = (activeTool == DrawingTool.HIGHLIGHTER)
                                        )).toMutableList()
                                        redoStack = mutableListOf()
                                        currentPath = mutableListOf()
                                    }
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        canvasSize = size
                        val width = size.width
                        val height = size.height

                        // Optional Grid Overlay
                        if (showGrid) {
                            var gx = 0f
                            while (gx < width) {
                                drawLine(color = PaperLine.copy(alpha = 0.3f), start = Offset(gx, 0f), end = Offset(gx, height), strokeWidth = 0.5f)
                                gx += 28.dp.toPx()
                            }
                            var gy = 0f
                            while (gy < height) {
                                drawLine(color = PaperLine.copy(alpha = 0.3f), start = Offset(0f, gy), end = Offset(width, gy), strokeWidth = 0.5f)
                                gy += 28.dp.toPx()
                            }
                        }

                        // Draw completed lines
                        lines.forEach { line ->
                            if (line.path.size > 1) {
                                val p = Path().apply {
                                    moveTo(line.path.first().x, line.path.first().y)
                                    for (i in 1 until line.path.size) {
                                        lineTo(line.path[i].x, line.path[i].y)
                                    }
                                }
                                drawPath(
                                    path = p,
                                    color = line.color,
                                    style = Stroke(width = line.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }

                        // Draw current active drag line
                        if (currentPath.size > 1) {
                            val p = Path().apply {
                                moveTo(currentPath.first().x, currentPath.first().y)
                                for (i in 1 until currentPath.size) {
                                    lineTo(currentPath[i].x, currentPath[i].y)
                                }
                            }
                            drawPath(
                                path = p,
                                color = activeColor,
                                style = Stroke(width = activeStroke, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }

                // Color Swatches & Stroke Thickness Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Color swatches
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        val palette = listOf(
                            InkDark,
                            Color(0xFF1B365D),
                            Color(0xFF8B0000),
                            Color(0xFF1B4332),
                            Color(0xFF4A2E12),
                            GoldFoil,
                            Color(0xFF6A1B9A),
                            Color(0xFFFFD54F)
                        )
                        items(palette) { color ->
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(color)
                                    .border(
                                        width = if (selectedColor == color && activeTool != DrawingTool.ERASER) 2.dp else 0.dp,
                                        color = GoldFoil,
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        selectedColor = color
                                        if (activeTool == DrawingTool.ERASER) activeTool = DrawingTool.FOUNTAIN_PEN
                                    }
                            )
                        }
                    }

                    // Stroke width slider selector
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf(2f to "Thin", 5f to "Med", 10f to "Thick").forEach { (w, label) ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { strokeWidth = w },
                                color = if (strokeWidth == w) InkDark else PaperAged,
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (strokeWidth == w) GoldFoil else PaperLine)
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    color = if (strokeWidth == w) PaperBackground else InkDark,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val serializedData = DrawingPadSerializer.serialize(lines, canvasSize.width, canvasSize.height)
                    onSaveDrawing(serializedData)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = InkDark)
            ) {
                Text(if (isBangla) "ডায়েরিতে সংরক্ষণ করুন" else "Save & Embed Sketch", color = PaperBackground)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isBangla) "বাতিল" else "Cancel", color = InkMuted)
            }
        },
        containerColor = PaperBackground,
        shape = RoundedCornerShape(16.dp)
    )
}

@Composable
private fun DrawingToolOption(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = if (isSelected) InkDark else PaperAged,
        border = androidx.compose.foundation.BorderStroke(1.dp, if (isSelected) GoldFoil else PaperLine)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isSelected) PaperBackground else InkDark,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) PaperBackground else InkDark
            )
        }
    }
}

/**
 * Renders saved sketch onto diary page in an artistic polaroid frame.
 */
@Composable
fun RenderSavedDrawing(
    drawingPathData: String,
    isBangla: Boolean = false,
    modifier: Modifier = Modifier
) {
    val normalizedLines = remember(drawingPathData) {
        DrawingPadSerializer.deserialize(drawingPathData)
    }

    if (normalizedLines.isEmpty()) return

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .rotate(1f) // Vintage pasted paper angle
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(elevation = 4.dp, shape = RoundedCornerShape(6.dp))
                .border(1.dp, Color(0xFFE2D8C3), RoundedCornerShape(6.dp)),
            color = Color(0xFFFAF7F0),
            shape = RoundedCornerShape(6.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(PaperBackground)
                        .border(0.5.dp, PaperLine, RoundedCornerShape(4.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height

                        normalizedLines.forEach { line ->
                            if (line.normalizedPoints.size > 1) {
                                val p = Path().apply {
                                    val first = line.normalizedPoints.first()
                                    moveTo(first.x * width, first.y * height)
                                    for (i in 1 until line.normalizedPoints.size) {
                                        val pt = line.normalizedPoints[i]
                                        lineTo(pt.x * width, pt.y * height)
                                    }
                                }
                                drawPath(
                                    path = p,
                                    color = line.color,
                                    style = Stroke(width = line.strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isBangla) "হাতে আঁকা স্কেচ" else "Hand-drawn Page Sketch",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = InkDark
                    )
                    Text(
                        text = "❦ Sketch",
                        fontSize = 10.sp,
                        color = RibbonCrimson
                    )
                }
            }
        }

        // Top Left Adhesive Tape Corner
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = (-6).dp, y = (-6).dp)
                .width(40.dp)
                .height(16.dp)
                .rotate(-20f)
                .background(Color(0x80D2B48C))
                .border(0.5.dp, Color(0x30000000))
        )
    }
}

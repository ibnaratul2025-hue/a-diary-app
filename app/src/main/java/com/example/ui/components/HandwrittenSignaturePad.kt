package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.InkDark
import com.example.ui.theme.PaperAged
import com.example.ui.theme.PaperLine
import org.json.JSONArray
import org.json.JSONObject

data class PathPoint(val x: Float, val y: Float)
data class StrokePath(val points: List<PathPoint>)

@Composable
fun HandwrittenSignaturePad(
    modifier: Modifier = Modifier,
    initialPathJson: String = "",
    onSignatureChanged: (String) -> Unit
) {
    var currentPath by remember { mutableStateOf<List<PathPoint>>(emptyList()) }
    var paths by remember { mutableStateOf<List<StrokePath>>(parseSignatureJson(initialPathJson)) }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(PaperAged)
                .border(1.dp, PaperLine, RoundedCornerShape(8.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            currentPath = listOf(PathPoint(offset.x, offset.y))
                        },
                        onDrag = { change, _ ->
                            currentPath = currentPath + PathPoint(change.position.x, change.position.y)
                        },
                        onDragEnd = {
                            if (currentPath.isNotEmpty()) {
                                paths = paths + StrokePath(currentPath)
                                currentPath = emptyList()
                                onSignatureChanged(serializeSignatureJson(paths))
                            }
                        }
                    )
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Baseline signature guide line
                drawLine(
                    color = PaperLine,
                    start = Offset(20f, size.height * 0.75f),
                    end = Offset(size.width - 20f, size.height * 0.75f),
                    strokeWidth = 1.5f
                )

                // Render saved paths
                paths.forEach { strokePath ->
                    if (strokePath.points.size > 1) {
                        val path = Path().apply {
                            moveTo(strokePath.points.first().x, strokePath.points.first().y)
                            for (i in 1 until strokePath.points.size) {
                                lineTo(strokePath.points[i].x, strokePath.points[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = InkDark,
                            style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }

                // Render current dragging path
                if (currentPath.size > 1) {
                    val path = Path().apply {
                        moveTo(currentPath.first().x, currentPath.first().y)
                        for (i in 1 until currentPath.size) {
                            lineTo(currentPath[i].x, currentPath[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = InkDark,
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            if (paths.isEmpty() && currentPath.isEmpty()) {
                Text(
                    text = "Sign with finger here...",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.Gray, fontSize = 12.sp),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = {
                    paths = emptyList()
                    currentPath = emptyList()
                    onSignatureChanged("")
                }
            ) {
                Text("Clear Signature", fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun RenderSavedSignature(
    pathJson: String,
    modifier: Modifier = Modifier,
    inkColor: Color = InkDark
) {
    val paths = remember(pathJson) { parseSignatureJson(pathJson) }

    Canvas(modifier = modifier) {
        if (paths.isNotEmpty()) {
            paths.forEach { strokePath ->
                if (strokePath.points.size > 1) {
                    val path = Path().apply {
                        moveTo(strokePath.points.first().x, strokePath.points.first().y)
                        for (i in 1 until strokePath.points.size) {
                            lineTo(strokePath.points[i].x, strokePath.points[i].y)
                        }
                    }
                    drawPath(
                        path = path,
                        color = inkColor,
                        style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }
        }
    }
}

fun parseSignatureJson(json: String): List<StrokePath> {
    if (json.isBlank()) return emptyList()
    return try {
        val rootArray = JSONArray(json)
        val result = mutableListOf<StrokePath>()
        for (i in 0 until rootArray.length()) {
            val strokeArray = rootArray.getJSONArray(i)
            val points = mutableListOf<PathPoint>()
            for (j in 0 until strokeArray.length()) {
                val pointObj = strokeArray.getJSONObject(j)
                points.add(PathPoint(pointObj.getDouble("x").toFloat(), pointObj.getDouble("y").toFloat()))
            }
            if (points.isNotEmpty()) {
                result.add(StrokePath(points))
            }
        }
        result
    } catch (e: Exception) {
        emptyList()
    }
}

fun serializeSignatureJson(paths: List<StrokePath>): String {
    return try {
        val rootArray = JSONArray()
        paths.forEach { strokePath ->
            val strokeArray = JSONArray()
            strokePath.points.forEach { point ->
                val pointObj = JSONObject()
                pointObj.put("x", point.x)
                pointObj.put("y", point.y)
                strokeArray.put(pointObj)
            }
            rootArray.put(strokeArray)
        }
        rootArray.toString()
    } catch (e: Exception) {
        ""
    }
}

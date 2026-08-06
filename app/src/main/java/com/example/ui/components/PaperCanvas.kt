package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*

enum class PaperStyle(val bg: Color, val line: Color) {
    CLASSIC(PaperBackground, PaperLine),
    OLD_JOURNAL(Color(0xFFF0E5D0), Color(0xFFC0B090)),
    VINTAGE(Color(0xFFE9DEC9), Color(0xFFBCAE93)),
    CREAM(Color(0xFFFFFDF5), Color(0xFFE5DCC6)),
    COTTON(Color(0xFFFAF7F0), Color(0xFFDDD2C0)),
    EXECUTIVE(Color(0xFF262626), Color(0xFF4A453A)),
    MINIMAL(Color(0xFFFFFFFF), Color(0xFFE8E8E8)),
    GRAPH_NOTEBOOK(Color(0xFFF9F7F1), Color(0xFFD5E0E6)),
    HANDMADE_RECYCLED(Color(0xFFEDE3D3), Color(0xFFA89880))
}

enum class RulingType {
    RULED, DOT_GRID, BLANK, GRAPH
}

@Composable
fun PaperPageSurface(
    modifier: Modifier = Modifier,
    paperStyle: PaperStyle = PaperStyle.CLASSIC,
    rulingType: RulingType = RulingType.RULED,
    showRuledLines: Boolean = true,
    showMarginLine: Boolean = true,
    showCoffeeStain: Boolean = false,
    lineSpacing: Dp = 36.dp,
    padding: Dp = 8.dp,
    isBookmarked: Boolean = false,
    bookmarkColor: String = "RED",
    contentPaddingStart: Dp? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val activeRuling = if (!showRuledLines) RulingType.BLANK else rulingType
    val paperBg = paperStyle.bg
    val paperLineColor = paperStyle.line

    Surface(
        modifier = modifier
            .fillMaxSize()
            .padding(padding)
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp),
                spotColor = Color(0x60000000)
            )
            .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp))
            .border(1.dp, paperLineColor.copy(alpha = 0.85f), RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp, topEnd = 10.dp, bottomEnd = 10.dp)),
        color = paperBg
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Background Canvas: Stacking edges, fibers, rulings, stains, spine binding, ribbons
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height

                // 1. PHYSICAL BOOK PAGE STACKING EDGES (Right & Bottom book block layers)
                val stackLayers = 5
                for (i in 1..stackLayers) {
                    val offsetX = width - (i * 2.2f)
                    drawLine(
                        color = Color(0x18000000),
                        start = Offset(offsetX, 0f),
                        end = Offset(offsetX, height),
                        strokeWidth = 1f
                    )
                }

                // 2. ULTRA SUBTLE AGED PAPER FIBERS
                for (i in 0 until 180) {
                    val gx = (i * 41) % width.toInt()
                    val gy = (i * 79) % height.toInt()
                    drawCircle(
                        color = Color(0x0E8B7D6B),
                        radius = 1.1f,
                        center = Offset(gx.toFloat(), gy.toFloat())
                    )
                }

                // 3. COFFEE & INK STAIN DECORATIVE RING
                if (showCoffeeStain) {
                    val stainCenterX = width * 0.82f
                    val stainCenterY = height * 0.22f
                    val stainRadius = 38.dp.toPx()
                    drawCircle(
                        color = Color(0x12704214),
                        radius = stainRadius,
                        center = Offset(stainCenterX, stainCenterY),
                        style = Stroke(width = 8f)
                    )
                    drawCircle(
                        color = Color(0x0A704214),
                        radius = stainRadius * 0.9f,
                        center = Offset(stainCenterX, stainCenterY)
                    )
                }

                // 4. RULING TYPE (Ruled lines, Dot grid, Graph, or Blank)
                val lineSpacingPx = lineSpacing.toPx()
                when (activeRuling) {
                    RulingType.RULED -> {
                        var startY = 96.dp.toPx()
                        while (startY < height - 24.dp.toPx()) {
                            drawLine(
                                color = paperLineColor,
                                start = Offset(0f, startY),
                                end = Offset(width, startY),
                                strokeWidth = 1.1f
                            )
                            startY += lineSpacingPx
                        }
                    }
                    RulingType.DOT_GRID -> {
                        val gridSpacingPx = 28.dp.toPx()
                        var dotY = 80.dp.toPx()
                        while (dotY < height - 24.dp.toPx()) {
                            var dotX = 40.dp.toPx()
                            while (dotX < width - 20.dp.toPx()) {
                                drawCircle(
                                    color = paperLineColor.copy(alpha = 0.6f),
                                    radius = 1.2f,
                                    center = Offset(dotX, dotY)
                                )
                                dotX += gridSpacingPx
                            }
                            dotY += gridSpacingPx
                        }
                    }
                    RulingType.GRAPH -> {
                        val graphSpacingPx = 24.dp.toPx()
                        var gridX = 0f
                        while (gridX < width) {
                            drawLine(
                                color = paperLineColor.copy(alpha = 0.4f),
                                start = Offset(gridX, 0f),
                                end = Offset(gridX, height),
                                strokeWidth = 0.8f
                            )
                            gridX += graphSpacingPx
                        }
                        var gridY = 0f
                        while (gridY < height) {
                            drawLine(
                                color = paperLineColor.copy(alpha = 0.4f),
                                start = Offset(0f, gridY),
                                end = Offset(width, gridY),
                                strokeWidth = 0.8f
                            )
                            gridY += graphSpacingPx
                        }
                    }
                    RulingType.BLANK -> {
                        // Smooth blank canvas
                    }
                }

                // 5. LEFT MARGIN LINE
                if (showMarginLine) {
                    val marginX = 42.dp.toPx()
                    drawLine(
                        color = RibbonCrimson.copy(alpha = 0.28f),
                        start = Offset(marginX, 0f),
                        end = Offset(marginX, height),
                        strokeWidth = 1.4f
                    )
                }

                // 6. LEFT BOOK SPINE BINDING SHADOW & THREAD BINDING MARKS
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color(0x45000000),
                            Color(0x28000000),
                            Color(0x10000000),
                            Color.Transparent
                        ),
                        startX = 0f,
                        endX = 44.dp.toPx()
                    ),
                    size = Size(44.dp.toPx(), height)
                )

                // Binding Thread Stitch Marks along spine
                var stitchY = 40.dp.toPx()
                while (stitchY < height - 40.dp.toPx()) {
                    drawLine(
                        color = Color(0x60DAA520),
                        start = Offset(6.dp.toPx(), stitchY),
                        end = Offset(6.dp.toPx(), stitchY + 16.dp.toPx()),
                        strokeWidth = 2.5f
                    )
                    stitchY += 60.dp.toPx()
                }

                // 7. RIGHT PAGE EDGE SHADOW
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x0A000000),
                            Color(0x1F000000)
                        ),
                        startX = width - 14.dp.toPx(),
                        endX = width
                    ),
                    size = Size(14.dp.toPx(), height)
                )

                // 8. PAGE FOLD CORNER SHADOW AT BOTTOM RIGHT
                val cornerSize = 28.dp.toPx()
                val cornerPath = Path().apply {
                    moveTo(width, height - cornerSize)
                    lineTo(width - cornerSize, height)
                    lineTo(width, height)
                    close()
                }
                drawPath(path = cornerPath, color = Color(0x1E000000))

                // 9. SILKY BOOKMARK RIBBON HANGING MARKER
                if (isBookmarked) {
                    val ribbonColorHex = when (bookmarkColor.uppercase()) {
                        "BLUE", "SAPPHIRE" -> Color(0xFF1565C0)
                        "BLACK", "OBSIDIAN" -> Color(0xFF212121)
                        "GOLD" -> GoldFoil
                        "GREEN", "EMERALD" -> Color(0xFF2E7D32)
                        else -> RibbonCrimson
                    }
                    val ribbonWidth = 22.dp.toPx()
                    val ribbonHeight = 110.dp.toPx()
                    val ribbonX = width - 48.dp.toPx()

                    // Ribbon shadow
                    drawRect(
                        color = Color(0x40000000),
                        topLeft = Offset(ribbonX + 2f, 0f),
                        size = Size(ribbonWidth, ribbonHeight + 4f)
                    )

                    // Main ribbon strip
                    drawRect(
                        color = ribbonColorHex,
                        topLeft = Offset(ribbonX, 0f),
                        size = Size(ribbonWidth, ribbonHeight)
                    )

                    // V-notch cut
                    val notchPath = Path().apply {
                        moveTo(ribbonX, ribbonHeight)
                        lineTo(ribbonX + (ribbonWidth / 2f), ribbonHeight - 16.dp.toPx())
                        lineTo(ribbonX + ribbonWidth, ribbonHeight)
                        lineTo(ribbonX + ribbonWidth, ribbonHeight + 10.dp.toPx())
                        lineTo(ribbonX, ribbonHeight + 10.dp.toPx())
                        close()
                    }
                    drawPath(path = notchPath, color = paperBg)

                    // Gold thread accent
                    drawLine(
                        color = GoldLight.copy(alpha = 0.6f),
                        start = Offset(ribbonX + 3.dp.toPx(), 0f),
                        end = Offset(ribbonX + 3.dp.toPx(), ribbonHeight - 8.dp.toPx()),
                        strokeWidth = 1f
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        start = contentPaddingStart ?: if (showMarginLine) 48.dp else 20.dp,
                        end = 20.dp,
                        top = 16.dp,
                        bottom = 16.dp
                    )
            ) {
                content()
            }
        }
    }
}

@Composable
fun LeatherCoverSurface(
    modifier: Modifier = Modifier,
    themeColor: Color = LeatherDarkBrown,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxSize()
            .shadow(elevation = 16.dp, shape = RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .border(2.dp, GoldFoil.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
        color = themeColor
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Gold filigree corner decorations
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val cornerLength = 48.dp.toPx()
                val stroke = 3.dp.toPx()

                // Top Left Corner
                drawLine(GoldFoil, Offset(16.dp.toPx(), 16.dp.toPx()), Offset(16.dp.toPx() + cornerLength, 16.dp.toPx()), stroke)
                drawLine(GoldFoil, Offset(16.dp.toPx(), 16.dp.toPx()), Offset(16.dp.toPx(), 16.dp.toPx() + cornerLength), stroke)

                // Top Right Corner
                drawLine(GoldFoil, Offset(w - 16.dp.toPx(), 16.dp.toPx()), Offset(w - 16.dp.toPx() - cornerLength, 16.dp.toPx()), stroke)
                drawLine(GoldFoil, Offset(w - 16.dp.toPx(), 16.dp.toPx()), Offset(w - 16.dp.toPx(), 16.dp.toPx() + cornerLength), stroke)

                // Bottom Left Corner
                drawLine(GoldFoil, Offset(16.dp.toPx(), h - 16.dp.toPx()), Offset(16.dp.toPx() + cornerLength, h - 16.dp.toPx()), stroke)
                drawLine(GoldFoil, Offset(16.dp.toPx(), h - 16.dp.toPx()), Offset(16.dp.toPx(), h - 16.dp.toPx() - cornerLength), stroke)

                // Bottom Right Corner
                drawLine(GoldFoil, Offset(w - 16.dp.toPx(), h - 16.dp.toPx()), Offset(w - 16.dp.toPx() - cornerLength, h - 16.dp.toPx()), stroke)
                drawLine(GoldFoil, Offset(w - 16.dp.toPx(), h - 16.dp.toPx()), Offset(w - 16.dp.toPx(), h - 16.dp.toPx() - cornerLength), stroke)
            }

            // Hanging Crimson Bookmark Ribbon
            Box(
                modifier = Modifier
                    .padding(start = 48.dp)
                    .width(16.dp)
                    .height(90.dp)
                    .background(RibbonCrimson)
                    .shadow(4.dp)
            )

            content()
        }
    }
}

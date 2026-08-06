package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.DiaryCoverEntity
import com.example.data.StoryEntryEntity
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExportUtil {

    fun exportDiaryToPdf(
        context: Context,
        stories: List<StoryEntryEntity>,
        cover: DiaryCoverEntity,
        onComplete: (File?) -> Unit = {}
    ) {
        try {
            val pdfDocument = PdfDocument()

            // Page dimensions: A4 size at 72 DPI -> 595 x 842 points
            val pageWidth = 595
            val pageHeight = 842

            val titlePaint = Paint().apply {
                color = Color.parseColor("#1B1B1B")
                textSize = 22f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                isAntiAlias = true
            }

            val subtitlePaint = Paint().apply {
                color = Color.parseColor("#7A2631")
                textSize = 12f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                isAntiAlias = true
            }

            val bodyPaint = Paint().apply {
                color = Color.parseColor("#1B1B1B")
                textSize = 12f
                typeface = Typeface.SERIF
                isAntiAlias = true
            }

            val headerPaint = Paint().apply {
                color = Color.parseColor("#8C7040")
                textSize = 10f
                typeface = Typeface.DEFAULT_BOLD
                isAntiAlias = true
            }

            val bgPaint = Paint().apply {
                color = Color.parseColor("#FBF7EE") // Vintage paper background
            }

            val linePaint = Paint().apply {
                color = Color.parseColor("#E5DCC6")
                strokeWidth = 1f
            }

            // 1. Cover Page
            val coverPageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val coverPage = pdfDocument.startPage(coverPageInfo)
            val canvas = coverPage.canvas

            // Leather background for cover page
            canvas.drawColor(Color.parseColor("#3A2218"))

            val coverTitlePaint = Paint().apply {
                color = Color.parseColor("#DAA520") // Gold
                textSize = 28f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }

            val coverOwnerPaint = Paint().apply {
                color = Color.parseColor("#F5E6BE")
                textSize = 20f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            }

            canvas.drawText(cover.title.uppercase(Locale.US), (pageWidth / 2).toFloat(), 300f, coverTitlePaint)
            canvas.drawText("by ${cover.ownerName}", (pageWidth / 2).toFloat(), 360f, coverOwnerPaint)
            canvas.drawText("“${cover.quote}”", (pageWidth / 2).toFloat(), 480f, Paint().apply {
                color = Color.parseColor("#D4C4A8")
                textSize = 14f
                typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                textAlign = Paint.Align.CENTER
                isAntiAlias = true
            })

            pdfDocument.finishPage(coverPage)

            // 2. Story Pages
            val exportStories = if (stories.isEmpty()) {
                listOf(
                    StoryEntryEntity(
                        pageNumber = 1,
                        title = "My Life Story",
                        content = "This diary book captures personal daily entries, thoughts, memories, and Bangladesh life journeys.",
                        dateString = SimpleDateFormat("MMMM d, yyyy", Locale.US).format(Date())
                    )
                )
            } else stories

            exportStories.forEachIndexed { index, story ->
                val pageNum = index + 2
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                val page = pdfDocument.startPage(pageInfo)
                val c = page.canvas

                // Draw paper background
                c.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), bgPaint)

                // Draw ruled horizontal lines
                var lineY = 120f
                while (lineY < pageHeight - 60f) {
                    c.drawLine(40f, lineY, pageWidth - 40f, lineY, linePaint)
                    lineY += 28f
                }

                // Left red margin line
                c.drawLine(60f, 0f, 60f, pageHeight.toFloat(), Paint().apply {
                    color = Color.parseColor("#C87D7D")
                    strokeWidth = 1f
                })

                // Header info
                c.drawText("PAGE ${story.pageNumber} • ${story.dateString}", 80f, 50f, headerPaint)
                if (story.locationName.isNotBlank()) {
                    c.drawText("📍 ${story.locationName} (${story.weather})", 80f, 68f, subtitlePaint)
                }

                // Title
                c.drawText(story.title.ifBlank { "Daily Entry" }, 80f, 105f, titlePaint)

                // Body content text wrapping
                var textY = 145f
                val lines = story.content.split("\n")
                lines.forEach { rawLine ->
                    val words = rawLine.split(" ")
                    var currentLineStr = ""

                    words.forEach { word ->
                        val testStr = if (currentLineStr.isEmpty()) word else "$currentLineStr $word"
                        if (bodyPaint.measureText(testStr) < (pageWidth - 140)) {
                            currentLineStr = testStr
                        } else {
                            if (textY < pageHeight - 80f) {
                                c.drawText(currentLineStr, 80f, textY, bodyPaint)
                                textY += 28f
                            }
                            currentLineStr = word
                        }
                    }

                    if (currentLineStr.isNotEmpty() && textY < pageHeight - 80f) {
                        c.drawText(currentLineStr, 80f, textY, bodyPaint)
                        textY += 28f
                    }
                }

                // Signature at bottom right
                c.drawText("Written by: ${story.signatureText}", (pageWidth - 200).toFloat(), pageHeight - 40f, Paint().apply {
                    color = Color.parseColor("#1B1B1B")
                    textSize = 12f
                    typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
                    isAntiAlias = true
                })

                pdfDocument.finishPage(page)
            }

            // Save PDF File
            val pdfDir = File(context.cacheDir, "exported_pdfs")
            if (!pdfDir.exists()) pdfDir.mkdirs()
            val pdfFile = File(pdfDir, "My_Diary_Book_${System.currentTimeMillis()}.pdf")

            val fileOutputStream = FileOutputStream(pdfFile)
            pdfDocument.writeTo(fileOutputStream)
            pdfDocument.close()
            fileOutputStream.close()

            onComplete(pdfFile)

            // Trigger Share Intent
            sharePdfFile(context, pdfFile)

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "PDF export failed: ${e.message}", Toast.LENGTH_SHORT).show()
            onComplete(null)
        }
    }

    private fun sharePdfFile(context: Context, pdfFile: File) {
        try {
            val contentUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Share Diary PDF")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "PDF generated: ${pdfFile.absolutePath}", Toast.LENGTH_LONG).show()
        }
    }
}

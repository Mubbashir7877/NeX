package com.pck.nex.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.pck.nex.domain.model.Task
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DayPdfExporter {
    private const val PAGE_WIDTH = 612
    private const val PAGE_HEIGHT = 792
    private const val LEFT_MARGIN = 48f
    private const val TOP_MARGIN = 58f
    private const val BOTTOM_MARGIN = 48f

    fun export(context: Context, date: LocalDate, tasks: List<Task>): String {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            throw IOException("PDF export requires Android 10 or newer")
        }

        val fileName = "${date.format(DateTimeFormatter.ISO_LOCAL_DATE)}.pdf"
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
            put(
                MediaStore.MediaColumns.RELATIVE_PATH,
                "${Environment.DIRECTORY_DOCUMENTS}/Nex"
            )
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val resolver = context.contentResolver
        val collection = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val uri = resolver.insert(collection, values)
            ?: throw IOException("Could not create the PDF file")

        try {
            val document = buildPdf(date, tasks)
            try {
                resolver.openOutputStream(uri, "w")?.use(document::writeTo)
                    ?: throw IOException("Could not open the PDF file")
            } finally {
                document.close()
            }

            values.clear()
            values.put(MediaStore.MediaColumns.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            return "Documents/Nex/$fileName"
        } catch (error: Exception) {
            resolver.delete(uri, null, null)
            throw error
        }
    }

    private fun buildPdf(date: LocalDate, tasks: List<Task>): PdfDocument {
        val document = PdfDocument()
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val taskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.BLACK
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val completedPaint = Paint(taskPaint).apply {
            color = android.graphics.Color.DKGRAY
            isStrikeThruText = true
        }

        var pageNumber = 0
        var page: PdfDocument.Page? = null
        var y = TOP_MARGIN

        fun startPage() {
            page?.let(document::finishPage)
            pageNumber += 1
            page = document.startPage(
                PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            )
            y = TOP_MARGIN
            if (pageNumber == 1) {
                val heading = date.format(DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy"))
                page!!.canvas.drawText(heading, LEFT_MARGIN, y, titlePaint)
                y += 42f
            }
        }

        startPage()
        if (tasks.isEmpty()) {
            page!!.canvas.drawText("No tasks", LEFT_MARGIN, y, taskPaint)
        } else {
            tasks.forEach { task ->
                val paint = if (task.isDone) completedPaint else taskPaint
                val suffix = task.dueTime?.format(DateTimeFormatter.ofPattern("h:mm a"))
                    ?.let { "  ($it)" }
                    .orEmpty()
                val lines = wrapText("• ${task.title}$suffix", paint, PAGE_WIDTH - LEFT_MARGIN * 2)

                if (y + lines.size * 22f > PAGE_HEIGHT - BOTTOM_MARGIN) startPage()
                lines.forEach { line ->
                    page!!.canvas.drawText(line, LEFT_MARGIN, y, paint)
                    y += 22f
                }
                y += 7f
            }
        }

        page?.let(document::finishPage)
        return document
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = ""

        words.forEach { word ->
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth || current.isEmpty()) {
                current = candidate
            } else {
                lines += current
                current = "  $word"
            }
        }
        if (current.isNotEmpty()) lines += current
        return lines
    }
}

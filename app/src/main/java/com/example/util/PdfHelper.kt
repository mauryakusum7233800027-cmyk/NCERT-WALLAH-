package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.AppLanguage
import com.example.data.ChapterOverview
import com.example.data.McqEntity
import com.example.data.QuestionEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object PdfHelper {
    private const val PAGE_WIDTH = 595 // A4 at 72 dpi
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 40
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

    private fun pdfDir(context: Context): File {
        val dir = File(context.filesDir, "pdfs")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun sanitizedFileName(overview: ChapterOverview, language: AppLanguage): String {
        val base = "NCERT_Class${overview.studyClass.gradeNumber}_${overview.subject.nameEn}_Ch${overview.chapter.chapterNumber}_${language.code}"
        return base.replace(Regex("[^A-Za-z0-9_\\-]"), "_") + ".pdf"
    }

    suspend fun generateChapterPdf(
        context: Context,
        overview: ChapterOverview,
        questions: List<QuestionEntity>,
        mcqs: List<McqEntity>,
        language: AppLanguage,
    ): File = withContext(Dispatchers.IO) {
        val isHi = language == AppLanguage.HI
        val doc = PdfDocument()

        val headerBgPaint = Paint().apply { color = Color.rgb(29, 78, 216) }
        val accentLinePaint = Paint().apply { color = Color.rgb(59, 130, 246); strokeWidth = 2f }
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(100, 116, 139)
            textSize = 9f
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(219, 234, 254)
            textSize = 11f
        }
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(29, 78, 216)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(15, 23, 42)
            textSize = 10.5f
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(71, 85, 105)
            textSize = 9.5f
        }

        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = MARGIN.toFloat()

        fun drawFooter() {
            canvas.drawLine(MARGIN.toFloat(), PAGE_HEIGHT - 36f, (PAGE_WIDTH - MARGIN).toFloat(), PAGE_HEIGHT - 36f, accentLinePaint.apply { alpha = 70 })
            canvas.drawText(
                "NCERT Notes Hub • Sample Study Notes • Page $pageNum",
                MARGIN.toFloat(),
                PAGE_HEIGHT - 20f,
                footerPaint
            )
        }

        fun ensureSpace(needed: Float) {
            if (y + needed > PAGE_HEIGHT - 56f) {
                drawFooter()
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                canvas = page.canvas
                y = MARGIN.toFloat()
            }
        }

        fun drawWrapped(text: String, paint: TextPaint, spacingAfter: Float = 8f) {
            if (text.isBlank()) return
            val lines = text.split("\n")
            for (line in lines) {
                val safeLine = if (line.isBlank()) " " else line
                val layout = StaticLayout.Builder.obtain(
                    safeLine, 0, safeLine.length, paint, CONTENT_WIDTH
                )
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL)
                    .setLineSpacing(2.5f, 1.1f)
                    .build()
                ensureSpace(layout.height + 4f)
                canvas.save()
                canvas.translate(MARGIN.toFloat(), y)
                layout.draw(canvas)
                canvas.restore()
                y += layout.height + 2.5f
            }
            y += spacingAfter
        }

        fun drawSectionHeading(title: String) {
            ensureSpace(34f)
            y += 6f
            canvas.drawLine(MARGIN.toFloat(), y, (PAGE_WIDTH - MARGIN).toFloat(), y, accentLinePaint.apply { alpha = 255 })
            y += 16f
            canvas.drawText(title, MARGIN.toFloat(), y, headingPaint)
            y += 10f
        }

        // Top Banner
        canvas.drawRoundRect(
            MARGIN.toFloat(),
            y,
            (PAGE_WIDTH - MARGIN).toFloat(),
            y + 94f,
            12f,
            12f,
            headerBgPaint
        )
        val classLabel = if (isHi) overview.studyClass.nameHi else overview.studyClass.nameEn
        val subjectLabel = if (isHi) overview.subject.nameHi else overview.subject.nameEn
        val chapterTitle = if (isHi) overview.chapter.titleHi else overview.chapter.titleEn
        val textbookRef = if (isHi) overview.chapter.textbookRefHi else overview.chapter.textbookRefEn

        canvas.drawText("$classLabel  •  $subjectLabel  •  Ch ${overview.chapter.chapterNumber}", (MARGIN + 18).toFloat(), y + 26f, subtitlePaint)
        val titleLayout = StaticLayout.Builder.obtain(chapterTitle, 0, chapterTitle.length, titlePaint, CONTENT_WIDTH - 36).build()
        canvas.save()
        canvas.translate((MARGIN + 18).toFloat(), y + 36f)
        titleLayout.draw(canvas)
        canvas.restore()
        y += 108f

        val refPrefix = if (isHi) "संदर्भ: " else "Reference: "
        drawWrapped("$refPrefix$textbookRef", mutedPaint, 4f)
        if (overview.chapter.isSample) {
            drawWrapped(
                if (isHi) "नोट: ये परीक्षा की तैयारी के लिए मूल सारांशित नमूना नोट्स हैं।" else "Note: These are original summarized sample notes prepared for exam revision.",
                mutedPaint,
                10f
            )
        }

        drawSectionHeading(if (isHi) "1. संक्षिप्त नोट्स (Short Notes)" else "1. Short Notes")
        drawWrapped(if (isHi) overview.chapter.shortNotesHi else overview.chapter.shortNotesEn, bodyPaint)

        drawSectionHeading(if (isHi) "2. विस्तृत नोट्स (Detailed Notes)" else "2. Detailed Notes")
        drawWrapped(if (isHi) overview.chapter.detailedNotesHi else overview.chapter.detailedNotesEn, bodyPaint)

        drawSectionHeading(if (isHi) "3. त्वरित पुनरावृत्ति (Quick Revision)" else "3. Quick Revision")
        drawWrapped(if (isHi) overview.chapter.quickRevisionHi else overview.chapter.quickRevisionEn, bodyPaint)

        if (questions.isNotEmpty()) {
            drawSectionHeading(if (isHi) "4. महत्वपूर्ण प्रश्न और उत्तर" else "4. Important Questions & Answers")
            questions.forEachIndexed { idx, q ->
                val qText = "Q${idx + 1} (${q.marks}m): ${if (isHi) q.questionHi else q.questionEn}"
                val aText = "${if (isHi) "उत्तर" else "Ans"}: ${if (isHi) q.answerHi else q.answerEn}"
                drawWrapped(qText, bodyPaint.apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }, 2f)
                bodyPaint.typeface = Typeface.DEFAULT
                drawWrapped(aText, bodyPaint, 8f)
            }
        }

        if (mcqs.isNotEmpty()) {
            drawSectionHeading(if (isHi) "5. बहुविकल्पीय प्रश्न (MCQs)" else "5. Multiple Choice Questions (MCQs)")
            mcqs.forEachIndexed { idx, m ->
                val qText = "${idx + 1}. ${if (isHi) m.questionHi else m.questionEn}"
                drawWrapped(qText, bodyPaint.apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }, 2f)
                bodyPaint.typeface = Typeface.DEFAULT
                val opts = if (isHi) {
                    listOf("A) ${m.optionAHi}", "B) ${m.optionBHi}", "C) ${m.optionCHi}", "D) ${m.optionDHi}")
                } else {
                    listOf("A) ${m.optionAEn}", "B) ${m.optionBEn}", "C) ${m.optionCEn}", "D) ${m.optionDEn}")
                }
                drawWrapped(opts.joinToString("\n"), bodyPaint, 2f)
                val correctLetter = listOf("A", "B", "C", "D").getOrElse(m.correctIndex) { "A" }
                val exp = if (isHi) m.explanationHi else m.explanationEn
                drawWrapped("${if (isHi) "सही उत्तर" else "Correct"}: $correctLetter — $exp", mutedPaint, 8f)
            }
        }

        drawFooter()
        doc.finishPage(page)

        val outFile = File(pdfDir(context), sanitizedFileName(overview, language))
        FileOutputStream(outFile).use { stream ->
            doc.writeTo(stream)
        }
        doc.close()
        outFile
    }

    suspend fun copyPickedPdfToInternal(context: Context, sourceUri: Uri, targetName: String): String =
        withContext(Dispatchers.IO) {
            val safe = targetName.replace(Regex("[^A-Za-z0-9_\\-]"), "_") + "_" + System.currentTimeMillis() + ".pdf"
            val dest = File(pdfDir(context), safe)
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: error("Unable to read selected PDF file")
            dest.absolutePath
        }

    fun getFileUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun sharePdf(context: Context, file: File, title: String) {
        val uri = getFileUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share PDF"))
    }

    fun openPdf(context: Context, file: File): Boolean {
        return runCatching {
            val uri = getFileUri(context, file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
    }

    fun openExternalUrl(context: Context, url: String): Boolean {
        val trimmed = url.trim()
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) return false
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.isSuccess
    }

    suspend fun copyFileToUri(context: Context, source: File, destUri: Uri): Boolean =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openOutputStream(destUri)?.use { out ->
                    source.inputStream().use { input ->
                        input.copyTo(out)
                    }
                } ?: return@runCatching false
                true
            }.getOrDefault(false)
        }
}

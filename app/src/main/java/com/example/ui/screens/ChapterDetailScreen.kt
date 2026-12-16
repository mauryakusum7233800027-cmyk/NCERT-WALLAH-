package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.ChapterOverview
import com.example.data.McqEntity
import com.example.data.QuestionEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.PillTag
import com.example.ui.components.SampleBadge
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.util.PdfHelper
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun ChapterDetailScreen(
    overview: ChapterOverview,
    questions: List<QuestionEntity>,
    mcqs: List<McqEntity>,
    language: AppLanguage,
    initialTab: Int,
    onBack: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleCompleted: () -> Unit,
    onRecordView: () -> Unit,
    onSaveQuizAttempt: (Int, Int) -> Unit,
    onGeneratePdf: ((File) -> Unit) -> Unit,
    onPostMessage: (String) -> Unit,
) {
    val isHi = language == AppLanguage.HI
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 5)) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(overview.chapter.id) {
        onRecordView()
    }

    val tabTitles = if (isHi) {
        listOf("संक्षिप्त", "विस्तृत नोट्स", "प्रश्न-उत्तर", "MCQs", "रिवीजन", "PDF")
    } else {
        listOf("Short Notes", "Detailed", "Q&A", "MCQs", "Quick Rev", "PDF")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Top App Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 8.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chapter_back_btn"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isHi) {
                                "${overview.studyClass.nameHi} • ${overview.subject.nameHi} • पाठ ${overview.chapter.chapterNumber}"
                            } else {
                                "${overview.studyClass.nameEn} • ${overview.subject.nameEn} • Ch ${overview.chapter.chapterNumber}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isHi) overview.chapter.titleHi else overview.chapter.titleEn,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    LanguageTogglePill(language = language, onToggle = onToggleLanguage)
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("chapter_bookmark_btn"),
                    ) {
                        Icon(
                            imageVector = if (overview.isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = "Bookmark chapter",
                            tint = if (overview.isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Meta strip + Completed toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        if (overview.chapter.isSample) SampleBadge(isHindi = isHi)
                        Text(
                            text = if (isHi) overview.chapter.textbookRefHi else overview.chapter.textbookRefEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        color = if (overview.isCompleted) SuccessGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleCompleted)
                            .testTag("chapter_complete_btn"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (overview.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                contentDescription = "Mark completed",
                                tint = if (overview.isCompleted) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = if (overview.isCompleted) {
                                    if (isHi) "पूर्ण" else "Done"
                                } else {
                                    if (isHi) "पूर्ण करें" else "Mark Done"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (overview.isCompleted) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    tabTitles.forEachIndexed { idx, label ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = {
                                Text(
                                    text = label,
                                    fontWeight = if (selectedTab == idx) FontWeight.Bold else FontWeight.Medium,
                                )
                            },
                            modifier = Modifier.testTag("chapter_tab_$idx"),
                        )
                    }
                }
            }
        }

        // Tab Body
        when (selectedTab) {
            0 -> StructuredNotesView(
                title = if (isHi) "संक्षिप्त नोट्स (Short Notes)" else "Short Notes",
                text = if (isHi) overview.chapter.shortNotesHi else overview.chapter.shortNotesEn,
                isSample = overview.chapter.isSample,
                isHindi = isHi,
                referenceText = if (isHi) overview.chapter.textbookRefHi else overview.chapter.textbookRefEn,
            )
            1 -> StructuredNotesView(
                title = if (isHi) "विस्तृत नोट्स (Detailed Notes)" else "Detailed Notes",
                text = if (isHi) overview.chapter.detailedNotesHi else overview.chapter.detailedNotesEn,
                isSample = overview.chapter.isSample,
                isHindi = isHi,
                referenceText = if (isHi) overview.chapter.textbookRefHi else overview.chapter.textbookRefEn,
            )
            2 -> ImportantQuestionsTab(questions = questions, isHindi = isHi)
            3 -> McqQuizTab(
                mcqs = mcqs,
                isHindi = isHi,
                onSaveAttempt = onSaveQuizAttempt,
            )
            4 -> StructuredNotesView(
                title = if (isHi) "त्वरित पुनरावृत्ति (Quick Revision)" else "Quick Revision Sheet",
                text = if (isHi) overview.chapter.quickRevisionHi else overview.chapter.quickRevisionEn,
                isSample = overview.chapter.isSample,
                isHindi = isHi,
                referenceText = if (isHi) overview.chapter.textbookRefHi else overview.chapter.textbookRefEn,
                highlightBox = true,
            )
            5 -> PdfDownloadTab(
                overview = overview,
                isHindi = isHi,
                onGeneratePdf = onGeneratePdf,
                onOpenExternal = { url ->
                    if (!PdfHelper.openExternalUrl(context, url)) {
                        onPostMessage(if (isHi) "अमान्य PDF लिंक" else "Invalid or unavailable PDF link")
                    }
                },
                onOpenLocal = { file ->
                    if (!PdfHelper.openPdf(context, file)) {
                        onPostMessage(if (isHi) "PDF व्यूअर ऐप नहीं मिला — शेयर या सेव करें" else "No PDF viewer installed — try Save or Share")
                    }
                },
                onShareLocal = { file ->
                    PdfHelper.sharePdf(
                        context,
                        file,
                        if (isHi) overview.chapter.titleHi else overview.chapter.titleEn,
                    )
                },
                onSaveToUri = { file, uri ->
                    scope.launch {
                        val ok = PdfHelper.copyFileToUri(context, file, uri)
                        onPostMessage(
                            if (ok) {
                                if (isHi) "PDF डिवाइस पर सेव हो गई" else "PDF saved to your device"
                            } else {
                                if (isHi) "PDF सेव नहीं हो सकी" else "Failed to save PDF"
                            }
                        )
                    }
                },
            )
        }
    }
}

@Composable
private fun StructuredNotesView(
    title: String,
    text: String,
    isSample: Boolean,
    isHindi: Boolean,
    referenceText: String,
    highlightBox: Boolean = false,
) {
    val blocks = remember(text) {
        text.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (isSample) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = if (isHindi) {
                                "नमूना अध्ययन सामग्री: परीक्षा के लिए सरल सारांश। संदर्भ: $referenceText"
                            } else {
                                "Sample original summary written for exam prep. Ref: $referenceText"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
        item {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        itemsIndexed(blocks) { _, block ->
            val lines = block.lines().filter { it.isNotBlank() }
            val hasHeading = lines.isNotEmpty() && !lines.first().trimStart().startsWith("•") && lines.size > 1
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (highlightBox) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    1.dp,
                    if (highlightBox) MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.outlineVariant
                ),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (hasHeading) {
                        Text(
                            text = lines.first().trim(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        lines.drop(1).forEach { line ->
                            Text(
                                text = line.trim(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    } else {
                        lines.forEach { line ->
                            Text(
                                text = line.trim(),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun ImportantQuestionsTab(
    questions: List<QuestionEntity>,
    isHindi: Boolean,
) {
    if (questions.isEmpty()) {
        EmptyStateView(
            icon = Icons.Filled.HelpOutline,
            title = if (isHindi) "अभी कोई प्रश्न नहीं जोड़ा गया" else "No questions added yet",
            subtitle = if (isHindi) "एडमिन पैनल से महत्वपूर्ण प्रश्न-उत्तर जोड़ें।" else "Add exam-ready Q&As for this chapter in the Admin Panel.",
        )
        return
    }
    val expanded = remember { mutableStateMapOf<Long, Boolean>() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        itemsIndexed(questions, key = { _, q -> q.id }) { idx, q ->
            val isOpen = expanded[q.id] ?: (idx == 0)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded[q.id] = !isOpen },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PillTag(label = if (isHindi) "प्रश्न ${idx + 1}" else "Q${idx + 1}")
                        PillTag(
                            label = if (isHindi) "${q.marks} अंक" else "${q.marks} Marks",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(
                            imageVector = if (isOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Toggle answer",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (isHindi) q.questionHi else q.questionEn,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AnimatedVisibility(visible = isOpen) {
                        Column {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(
                                    text = "${if (isHindi) "उत्तर: " else "Answer: "}${if (isHindi) q.answerHi else q.answerEn}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun McqQuizTab(
    mcqs: List<McqEntity>,
    isHindi: Boolean,
    onSaveAttempt: (Int, Int) -> Unit,
) {
    if (mcqs.isEmpty()) {
        EmptyStateView(
            icon = Icons.Filled.Quiz,
            title = if (isHindi) "अभी कोई MCQ नहीं है" else "No MCQs yet",
            subtitle = if (isHindi) "एडमिन पैनल से बहुविकल्पीय प्रश्न जोड़ें।" else "Add multiple choice questions for this chapter from the Admin Panel.",
        )
        return
    }
    val selectedAnswers = remember(mcqs) { mutableStateMapOf<Long, Int>() }
    var submitted by remember(mcqs) { mutableStateOf(false) }
    val score = mcqs.count { selectedAnswers[it.id] == it.correctIndex }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (submitted) {
            item {
                val percent = if (mcqs.isNotEmpty()) (score * 100) / mcqs.size else 0
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (percent >= 60) SuccessGreenContainer else MaterialTheme.colorScheme.primaryContainer
                    ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(
                                text = if (isHindi) "आपका स्कोर: $score / ${mcqs.size}" else "Your Score: $score / ${mcqs.size}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (percent >= 60) SuccessGreen else MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = if (isHindi) "$percent% सही • इतिहास में सेव हुआ" else "$percent% accuracy • Saved to Dashboard",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                selectedAnswers.clear()
                                submitted = false
                            },
                            modifier = Modifier.testTag("mcq_retry_btn"),
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isHindi) "पुनः" else "Retry")
                        }
                    }
                }
            }
        }

        itemsIndexed(mcqs, key = { _, m -> m.id }) { idx, mcq ->
            val picked = selectedAnswers[mcq.id]
            val options = if (isHindi) {
                listOf(mcq.optionAHi, mcq.optionBHi, mcq.optionCHi, mcq.optionDHi)
            } else {
                listOf(mcq.optionAEn, mcq.optionBEn, mcq.optionCEn, mcq.optionDEn)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "${idx + 1}. ${if (isHindi) mcq.questionHi else mcq.questionEn}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    options.forEachIndexed { optIdx, text ->
                        val isChosen = picked == optIdx
                        val isCorrect = optIdx == mcq.correctIndex
                        val bgColor = when {
                            submitted && isCorrect -> SuccessGreenContainer
                            submitted && isChosen && !isCorrect -> ErrorCrimsonContainer
                            isChosen -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                        val borderColor = when {
                            submitted && isCorrect -> SuccessGreen
                            submitted && isChosen && !isCorrect -> ErrorCrimson
                            isChosen -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(enabled = !submitted) { selectedAnswers[mcq.id] = optIdx },
                            shape = RoundedCornerShape(12.dp),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "${listOf("A", "B", "C", "D")[optIdx]}.",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.width(24.dp),
                                )
                                Text(
                                    text = text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                    if (submitted) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                text = "${if (isHindi) "व्याख्या: " else "Explanation: "}${if (isHindi) mcq.explanationHi else mcq.explanationEn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }

        if (!submitted) {
            item {
                Button(
                    onClick = {
                        submitted = true
                        onSaveAttempt(score, mcqs.size)
                    },
                    enabled = selectedAnswers.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("mcq_submit_btn"),
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(
                        text = if (isHindi) "उत्तर जाँचें और स्कोर देखें (${selectedAnswers.size}/${mcqs.size})"
                        else "Submit Quiz (${selectedAnswers.size}/${mcqs.size} answered)",
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PdfDownloadTab(
    overview: ChapterOverview,
    isHindi: Boolean,
    onGeneratePdf: ((File) -> Unit) -> Unit,
    onOpenLocal: (File) -> Unit,
    onShareLocal: (File) -> Unit,
    onOpenExternal: (String) -> Unit,
    onSaveToUri: (File, android.net.Uri) -> Unit,
) {
    var generating by remember { mutableStateOf(false) }
    var readyFile by remember { mutableStateOf<File?>(null) }
    val saveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val file = readyFile
        if (uri != null && file != null) {
            onSaveToUri(file, uri)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(34.dp),
                        )
                    }
                    Text(
                        text = if (isHindi) "अध्याय PDF डाउनलोड करें" else "Download Chapter PDF",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = if (isHindi) {
                            "संक्षिप्त नोट्स, विस्तृत नोट्स, प्रश्न-उत्तर, रिवीजन और MCQs के साथ प्रिंट-रेडी PDF तुरंत बनाएँ।"
                        } else {
                            "Generate a clean, offline-ready PDF containing Short Notes, Detailed Notes, Q&As, Quick Revision, and MCQs."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = {
                            generating = true
                            onGeneratePdf { file ->
                                readyFile = file
                                generating = false
                            }
                        },
                        enabled = !generating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("generate_pdf_btn"),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        if (generating) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (isHindi) "PDF बन रही है..." else "Generating PDF...")
                        } else {
                            Icon(Icons.Filled.Download, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isHindi) "अध्ययन PDF बनाएँ (${if (isHindi) "हिंदी" else "EN"})" else "Generate Study PDF",
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }

                    readyFile?.let { file ->
                        Surface(
                            color = SuccessGreenContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Filled.Verified, contentDescription = null, tint = SuccessGreen)
                                Text(
                                    text = "${file.name} (${(file.length() / 1024).coerceAtLeast(1)} KB)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SuccessGreen,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { saveLauncher.launch(file.name) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isHindi) "सेव करें" else "Save")
                            }
                            OutlinedButton(
                                onClick = { onOpenLocal(file) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isHindi) "खोलें" else "Open")
                            }
                            OutlinedButton(
                                onClick = { onShareLocal(file) },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isHindi) "शेयर" else "Share")
                            }
                        }
                    }
                }
            }
        }

        // Attached Admin PDF (Local file or external URL)
        val attachedPath = overview.chapter.pdfLocalPath
        if (attachedPath.isNotBlank()) {
            val attachedFile = File(attachedPath)
            if (attachedFile.exists()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isHindi) "संलग्न PDF फ़ाइल" else "Attached PDF Document",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                Text(
                                    text = attachedFile.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(onClick = { onOpenLocal(attachedFile) }) {
                                Text(if (isHindi) "खोलें" else "Open")
                            }
                        }
                    }
                }
            }
        }

        if (overview.chapter.pdfExternalUrl.isNotBlank()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "बाहरी PDF लिंक" else "External PDF Link",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = overview.chapter.pdfExternalUrl,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Button(onClick = { onOpenExternal(overview.chapter.pdfExternalUrl) }) {
                            Text(if (isHindi) "खोलें" else "Open")
                        }
                    }
                }
            }
        }
    }
}

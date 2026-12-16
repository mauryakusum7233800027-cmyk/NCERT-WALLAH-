package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.ChapterEntity
import com.example.data.ChapterOverview
import com.example.data.McqEntity
import com.example.data.QuestionEntity
import com.example.data.StudyClassEntity
import com.example.data.SubjectEntity

@Composable
fun ChapterEditorDialog(
    initial: ChapterEntity?,
    subjects: List<SubjectEntity>,
    classes: List<StudyClassEntity>,
    onAttachPdf: (Uri, String, (String) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (ChapterEntity) -> Unit,
) {
    val classMap = remember(classes) { classes.associateBy { it.id } }
    var subjectId by remember { mutableLongStateOf(initial?.subjectId ?: subjects.firstOrNull()?.id ?: 0L) }
    var chNum by remember { mutableStateOf((initial?.chapterNumber ?: 1).toString()) }
    var titleEn by remember { mutableStateOf(initial?.titleEn.orEmpty()) }
    var titleHi by remember { mutableStateOf(initial?.titleHi.orEmpty()) }
    var shortEn by remember { mutableStateOf(initial?.shortNotesEn.orEmpty()) }
    var shortHi by remember { mutableStateOf(initial?.shortNotesHi.orEmpty()) }
    var detailEn by remember { mutableStateOf(initial?.detailedNotesEn.orEmpty()) }
    var detailHi by remember { mutableStateOf(initial?.detailedNotesHi.orEmpty()) }
    var revEn by remember { mutableStateOf(initial?.quickRevisionEn.orEmpty()) }
    var revHi by remember { mutableStateOf(initial?.quickRevisionHi.orEmpty()) }
    var refEn by remember { mutableStateOf(initial?.textbookRefEn.orEmpty()) }
    var refHi by remember { mutableStateOf(initial?.textbookRefHi.orEmpty()) }
    var pdfUrl by remember { mutableStateOf(initial?.pdfExternalUrl.orEmpty()) }
    var pdfLocal by remember { mutableStateOf(initial?.pdfLocalPath.orEmpty()) }
    var isPopular by remember { mutableStateOf(initial?.isPopular ?: false) }
    var isSample by remember { mutableStateOf(initial?.isSample ?: false) }

    val pdfPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            onAttachPdf(uri, titleEn.ifBlank { "chapter_pdf" }) { copiedPath ->
                pdfLocal = copiedPath
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Chapter Notes" else "Edit Chapter Notes") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Select Subject:", style = MaterialTheme.typography.labelLarge)
                subjects.take(12).chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { sub ->
                            val cls = classMap[sub.classId]?.gradeNumber ?: 0
                            FilterChip(
                                selected = subjectId == sub.id,
                                onClick = { subjectId = sub.id },
                                label = { Text("C$cls ${sub.nameEn}", maxLines = 1) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
                OutlinedTextField(chNum, { chNum = it.filter(Char::isDigit) }, label = { Text("Chapter Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleEn, { titleEn = it }, label = { Text("Title (English)*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(titleHi, { titleHi = it }, label = { Text("Title (Hindi)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(refEn, { refEn = it }, label = { Text("NCERT Reference (EN)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(refHi, { refHi = it }, label = { Text("NCERT Reference (HI)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(shortEn, { shortEn = it }, label = { Text("Short Notes (EN)") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(shortHi, { shortHi = it }, label = { Text("Short Notes (HI)") }, minLines = 2, maxLines = 4, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(detailEn, { detailEn = it }, label = { Text("Detailed Notes (EN)") }, minLines = 3, maxLines = 5, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(detailHi, { detailHi = it }, label = { Text("Detailed Notes (HI)") }, minLines = 3, maxLines = 5, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(revEn, { revEn = it }, label = { Text("Quick Revision (EN)") }, minLines = 2, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(revHi, { revHi = it }, label = { Text("Quick Revision (HI)") }, minLines = 2, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(pdfUrl, { pdfUrl = it }, label = { Text("External PDF URL (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(
                    onClick = { pdfPicker.launch(arrayOf("application/pdf")) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.AttachFile, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (pdfLocal.isBlank()) "Pick PDF File from Device" else "PDF Attached (Replace)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPopular, onCheckedChange = { isPopular = it })
                    Text("Show in Popular Notes")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isSample, onCheckedChange = { isSample = it })
                    Text("Mark as Sample Content")
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = titleEn.isNotBlank() && subjectId != 0L,
                onClick = {
                    onSave(
                        ChapterEntity(
                            id = initial?.id ?: 0L,
                            subjectId = subjectId,
                            chapterNumber = chNum.toIntOrNull() ?: 1,
                            titleEn = titleEn.trim(),
                            titleHi = titleHi.trim().ifBlank { titleEn.trim() },
                            shortNotesEn = shortEn.trim(),
                            shortNotesHi = shortHi.trim().ifBlank { shortEn.trim() },
                            detailedNotesEn = detailEn.trim().ifBlank { shortEn.trim() },
                            detailedNotesHi = detailHi.trim().ifBlank { shortHi.trim().ifBlank { shortEn.trim() } },
                            quickRevisionEn = revEn.trim().ifBlank { shortEn.trim() },
                            quickRevisionHi = revHi.trim().ifBlank { shortHi.trim().ifBlank { shortEn.trim() } },
                            textbookRefEn = refEn.trim().ifBlank { "NCERT Reference Pending" },
                            textbookRefHi = refHi.trim().ifBlank { refEn.trim().ifBlank { "एनसीईआरटी संदर्भ" } },
                            isSample = isSample,
                            isPopular = isPopular,
                            addedAt = initial?.addedAt ?: System.currentTimeMillis(),
                            pdfLocalPath = pdfLocal,
                            pdfExternalUrl = pdfUrl.trim(),
                        )
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun QuestionEditorDialog(
    initial: QuestionEntity?,
    chapters: List<ChapterOverview>,
    onDismiss: () -> Unit,
    onSave: (QuestionEntity) -> Unit,
) {
    var chapterId by remember { mutableLongStateOf(initial?.chapterId ?: chapters.firstOrNull()?.chapter?.id ?: 0L) }
    var qEn by remember { mutableStateOf(initial?.questionEn.orEmpty()) }
    var qHi by remember { mutableStateOf(initial?.questionHi.orEmpty()) }
    var aEn by remember { mutableStateOf(initial?.answerEn.orEmpty()) }
    var aHi by remember { mutableStateOf(initial?.answerHi.orEmpty()) }
    var marks by remember { mutableStateOf((initial?.marks ?: 2).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Important Q&A" else "Edit Q&A") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Chapter:", style = MaterialTheme.typography.labelLarge)
                chapters.take(8).forEach { ov ->
                    FilterChip(
                        selected = chapterId == ov.chapter.id,
                        onClick = { chapterId = ov.chapter.id },
                        label = { Text("C${ov.studyClass.gradeNumber} • ${ov.chapter.titleEn}", maxLines = 1) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OutlinedTextField(qEn, { qEn = it }, label = { Text("Question (EN)*") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(qHi, { qHi = it }, label = { Text("Question (HI)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(aEn, { aEn = it }, label = { Text("Answer (EN)*") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(aHi, { aHi = it }, label = { Text("Answer (HI)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(marks, { marks = it.filter(Char::isDigit) }, label = { Text("Marks") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                enabled = chapterId != 0L && qEn.isNotBlank() && aEn.isNotBlank(),
                onClick = {
                    onSave(
                        QuestionEntity(
                            id = initial?.id ?: 0L,
                            chapterId = chapterId,
                            questionEn = qEn.trim(),
                            questionHi = qHi.trim().ifBlank { qEn.trim() },
                            answerEn = aEn.trim(),
                            answerHi = aHi.trim().ifBlank { aEn.trim() },
                            marks = marks.toIntOrNull()?.coerceIn(1, 10) ?: 2,
                        )
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun McqEditorDialog(
    initial: McqEntity?,
    chapters: List<ChapterOverview>,
    onDismiss: () -> Unit,
    onSave: (McqEntity) -> Unit,
) {
    var chapterId by remember { mutableLongStateOf(initial?.chapterId ?: chapters.firstOrNull()?.chapter?.id ?: 0L) }
    var qEn by remember { mutableStateOf(initial?.questionEn.orEmpty()) }
    var qHi by remember { mutableStateOf(initial?.questionHi.orEmpty()) }
    var a by remember { mutableStateOf(initial?.optionAEn.orEmpty()) }
    var b by remember { mutableStateOf(initial?.optionBEn.orEmpty()) }
    var c by remember { mutableStateOf(initial?.optionCEn.orEmpty()) }
    var d by remember { mutableStateOf(initial?.optionDEn.orEmpty()) }
    var correctIdx by remember { mutableIntStateOf(initial?.correctIndex ?: 0) }
    var expEn by remember { mutableStateOf(initial?.explanationEn.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add MCQ" else "Edit MCQ") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Chapter:", style = MaterialTheme.typography.labelLarge)
                chapters.take(6).forEach { ov ->
                    FilterChip(
                        selected = chapterId == ov.chapter.id,
                        onClick = { chapterId = ov.chapter.id },
                        label = { Text("C${ov.studyClass.gradeNumber} • ${ov.chapter.titleEn}", maxLines = 1) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                OutlinedTextField(qEn, { qEn = it }, label = { Text("Question (EN)*") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(qHi, { qHi = it }, label = { Text("Question (HI)") }, minLines = 1, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(a, { a = it }, label = { Text("Option A*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(b, { b = it }, label = { Text("Option B*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(c, { c = it }, label = { Text("Option C*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(d, { d = it }, label = { Text("Option D*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("Correct Option:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                        FilterChip(
                            selected = correctIdx == idx,
                            onClick = { correctIdx = idx },
                            label = { Text(lbl) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                OutlinedTextField(expEn, { expEn = it }, label = { Text("Explanation") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                enabled = chapterId != 0L && qEn.isNotBlank() && a.isNotBlank() && b.isNotBlank(),
                onClick = {
                    onSave(
                        McqEntity(
                            id = initial?.id ?: 0L,
                            chapterId = chapterId,
                            questionEn = qEn.trim(),
                            questionHi = qHi.trim().ifBlank { qEn.trim() },
                            optionAEn = a.trim(), optionAHi = a.trim(),
                            optionBEn = b.trim(), optionBHi = b.trim(),
                            optionCEn = c.trim().ifBlank { "N/A" }, optionCHi = c.trim().ifBlank { "N/A" },
                            optionDEn = d.trim().ifBlank { "N/A" }, optionDHi = d.trim().ifBlank { "N/A" },
                            correctIndex = correctIdx,
                            explanationEn = expEn.trim(),
                            explanationHi = expEn.trim(),
                        )
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun SubjectEditorDialog(
    classes: List<StudyClassEntity>,
    onDismiss: () -> Unit,
    onSave: (SubjectEntity) -> Unit,
) {
    var classId by remember { mutableLongStateOf(classes.firstOrNull()?.id ?: 0L) }
    var nameEn by remember { mutableStateOf("") }
    var nameHi by remember { mutableStateOf("") }
    var groupEn by remember { mutableStateOf("") }
    var refEn by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Subject") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Select Class:", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    classes.take(4).forEach { cls ->
                        FilterChip(selected = classId == cls.id, onClick = { classId = cls.id }, label = { Text("${cls.gradeNumber}") })
                    }
                }
                if (classes.size > 4) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        classes.drop(4).forEach { cls ->
                            FilterChip(selected = classId == cls.id, onClick = { classId = cls.id }, label = { Text("${cls.gradeNumber}") })
                        }
                    }
                }
                OutlinedTextField(nameEn, { nameEn = it }, label = { Text("Subject Name (EN)*") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(nameHi, { nameHi = it }, label = { Text("Subject Name (HI)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(groupEn, { groupEn = it }, label = { Text("Group / Stream (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(refEn, { refEn = it }, label = { Text("NCERT Textbook Ref") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            TextButton(
                enabled = classId != 0L && nameEn.isNotBlank(),
                onClick = {
                    onSave(
                        SubjectEntity(
                            classId = classId,
                            nameEn = nameEn.trim(),
                            nameHi = nameHi.trim().ifBlank { nameEn.trim() },
                            groupEn = groupEn.trim(),
                            groupHi = groupEn.trim(),
                            iconKey = nameEn.lowercase(),
                            textbookRefEn = refEn.trim().ifBlank { "NCERT $nameEn" },
                            textbookRefHi = refEn.trim().ifBlank { "एनसीईआरटी $nameEn" },
                        )
                    )
                },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

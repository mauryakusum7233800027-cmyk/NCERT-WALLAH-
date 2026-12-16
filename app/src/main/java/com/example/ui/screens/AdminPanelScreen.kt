package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ChapterEntity
import com.example.data.McqEntity
import com.example.data.QuestionEntity
import com.example.data.StudyClassEntity
import com.example.data.SubjectEntity
import com.example.ui.HubUiState
import com.example.ui.components.PillTag
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer

@Composable
fun AdminPanelScreen(
    state: HubUiState,
    onBack: () -> Unit,
    onUnlock: (String) -> Boolean,
    onLock: () -> Unit,
    onUpdatePin: (String) -> Unit,
    onSaveChapter: (ChapterEntity) -> Unit,
    onDeleteChapter: (ChapterEntity) -> Unit,
    onSaveQuestion: (QuestionEntity) -> Unit,
    onDeleteQuestion: (QuestionEntity) -> Unit,
    onSaveMcq: (McqEntity) -> Unit,
    onDeleteMcq: (McqEntity) -> Unit,
    onSaveSubject: (SubjectEntity) -> Unit,
    onDeleteSubject: (SubjectEntity) -> Unit,
    onAttachPdf: (Uri, String, (String) -> Unit) -> Unit,
) {
    if (!state.isAdminUnlocked) {
        AdminPinGate(
            onBack = onBack,
            onUnlock = onUnlock,
        )
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var showChapterDialog by remember { mutableStateOf(false) }
    var editingQuestion by remember { mutableStateOf<QuestionEntity?>(null) }
    var showQuestionDialog by remember { mutableStateOf(false) }
    var editingMcq by remember { mutableStateOf<McqEntity?>(null) }
    var showMcqDialog by remember { mutableStateOf(false) }
    var showSubjectDialog by remember { mutableStateOf(false) }
    var newPinInput by remember { mutableStateOf("") }

    Scaffold(
        floatingActionButton = {
            if (selectedTab in 0..3) {
                FloatingActionButton(
                    onClick = {
                        when (selectedTab) {
                            0 -> { editingChapter = null; showChapterDialog = true }
                            1 -> { editingQuestion = null; showQuestionDialog = true }
                            2 -> { editingMcq = null; showMcqDialog = true }
                            3 -> showSubjectDialog = true
                        }
                    },
                    modifier = Modifier.testTag("admin_fab_add"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add new item")
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
        ) {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Admin Panel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                "Local Room DB • Changes persist on device",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = onLock, modifier = Modifier.size(48.dp)) {
                            Icon(Icons.Filled.LockOpen, contentDescription = "Lock admin panel")
                        }
                    }

                    Surface(
                        color = WarningAmberContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Local demo admin mode (Firebase setup declined). Configure Firebase Auth + Firestore + Storage later for cloud multi-user admin access.",
                                style = MaterialTheme.typography.labelSmall,
                                color = WarningAmber,
                            )
                        }
                    }

                    TabRow(selectedTabIndex = selectedTab) {
                        listOf("Notes", "Q&A", "MCQs", "Subjects").forEachIndexed { idx, lbl ->
                            Tab(
                                selected = selectedTab == idx,
                                onClick = { selectedTab = idx },
                                text = { Text(lbl, style = MaterialTheme.typography.labelMedium) },
                                modifier = Modifier.testTag("admin_tab_$idx"),
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.snapshot.chapters, key = { it.chapter.id }) { ov ->
                            AdminRowCard(
                                badge = "${ov.studyClass.nameEn} • ${ov.subject.nameEn} • Ch ${ov.chapter.chapterNumber}",
                                title = ov.chapter.titleEn,
                                subtitle = if (ov.chapter.pdfLocalPath.isNotBlank() || ov.chapter.pdfExternalUrl.isNotBlank()) "Has attached PDF" else ov.chapter.textbookRefEn,
                                onEdit = { editingChapter = ov.chapter; showChapterDialog = true },
                                onDelete = { onDeleteChapter(ov.chapter) },
                            )
                        }
                    }
                }
                1 -> {
                    val chMap = remember(state.snapshot.chapters) { state.snapshot.chapters.associateBy { it.chapter.id } }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.snapshot.questions, key = { it.id }) { q ->
                            val ov = chMap[q.chapterId]
                            AdminRowCard(
                                badge = ov?.let { "C${it.studyClass.gradeNumber} • ${it.chapter.titleEn} • ${q.marks}m" } ?: "${q.marks}m",
                                title = q.questionEn,
                                subtitle = q.answerEn,
                                onEdit = { editingQuestion = q; showQuestionDialog = true },
                                onDelete = { onDeleteQuestion(q) },
                            )
                        }
                    }
                }
                2 -> {
                    val chMap = remember(state.snapshot.chapters) { state.snapshot.chapters.associateBy { it.chapter.id } }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(state.snapshot.mcqs, key = { it.id }) { m ->
                            val ov = chMap[m.chapterId]
                            AdminRowCard(
                                badge = ov?.let { "C${it.studyClass.gradeNumber} • ${it.chapter.titleEn}" } ?: "MCQ",
                                title = m.questionEn,
                                subtitle = "Answer: ${listOf("A", "B", "C", "D").getOrElse(m.correctIndex) { "A" }}",
                                onEdit = { editingMcq = m; showMcqDialog = true },
                                onDelete = { onDeleteMcq(m) },
                            )
                        }
                    }
                }
                3 -> {
                    val clsMap = remember(state.snapshot.classes) { state.snapshot.classes.associateBy { it.id } }
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Change Local Admin PIN", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(
                                            value = newPinInput,
                                            onValueChange = { newPinInput = it.filter(Char::isDigit).take(6) },
                                            label = { Text("New 4–6 digit PIN") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Button(
                                            enabled = newPinInput.length >= 4,
                                            onClick = { onUpdatePin(newPinInput); newPinInput = "" },
                                        ) { Text("Update") }
                                    }
                                }
                            }
                        }
                        items(state.snapshot.subjects, key = { it.id }) { sub ->
                            val cls = clsMap[sub.classId]
                            AdminRowCard(
                                badge = "${cls?.nameEn ?: "Class"} ${if (sub.groupEn.isNotBlank()) "• ${sub.groupEn}" else ""}",
                                title = sub.nameEn,
                                subtitle = sub.textbookRefEn,
                                onEdit = null,
                                onDelete = { onDeleteSubject(sub) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showChapterDialog) {
        ChapterEditorDialog(
            initial = editingChapter,
            subjects = state.snapshot.subjects,
            classes = state.snapshot.classes,
            onAttachPdf = onAttachPdf,
            onDismiss = { showChapterDialog = false },
            onSave = { onSaveChapter(it); showChapterDialog = false },
        )
    }
    if (showQuestionDialog) {
        QuestionEditorDialog(
            initial = editingQuestion,
            chapters = state.snapshot.chapters,
            onDismiss = { showQuestionDialog = false },
            onSave = { onSaveQuestion(it); showQuestionDialog = false },
        )
    }
    if (showMcqDialog) {
        McqEditorDialog(
            initial = editingMcq,
            chapters = state.snapshot.chapters,
            onDismiss = { showMcqDialog = false },
            onSave = { onSaveMcq(it); showMcqDialog = false },
        )
    }
    if (showSubjectDialog) {
        SubjectEditorDialog(
            classes = state.snapshot.classes,
            onDismiss = { showSubjectDialog = false },
            onSave = { onSaveSubject(it); showSubjectDialog = false },
        )
    }
}

@Composable
private fun AdminPinGate(
    onBack: () -> Unit,
    onUnlock: (String) -> Boolean,
) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Lock,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(56.dp),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text("Admin Access", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Local demo PIN gate (default PIN: 1234). Firebase Auth was declined so authorization is currently stored locally.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(18.dp))
        OutlinedTextField(
            value = pin,
            onValueChange = { pin = it.filter(Char::isDigit).take(6); error = false },
            label = { Text("Enter Admin PIN") },
            singleLine = true,
            isError = error,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            supportingText = if (error) { { Text("Incorrect PIN") } } else null,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_pin_input"),
        )
        Spacer(modifier = Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f)) {
                Text("Back")
            }
            Button(
                onClick = { if (!onUnlock(pin)) error = true },
                modifier = Modifier
                    .weight(1f)
                    .testTag("admin_unlock_btn"),
            ) {
                Text("Unlock")
            }
        }
    }
}

@Composable
private fun AdminRowCard(
    badge: String,
    title: String,
    subtitle: String,
    onEdit: (() -> Unit)?,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                PillTag(label = badge)
                Spacer(modifier = Modifier.height(6.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit, modifier = Modifier.size(48.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                }
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = ErrorCrimson)
            }
        }
    }
}

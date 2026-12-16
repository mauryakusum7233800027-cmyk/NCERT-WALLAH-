package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.ChapterOverview
import com.example.data.SubjectEntity
import com.example.ui.HubUiState
import com.example.ui.components.ChapterListCard
import com.example.ui.components.EmptyStateView
import com.example.ui.components.subjectIcon

@Composable
fun ExploreScreen(
    state: HubUiState,
    initialGrade: Int,
    onOpenChapter: (Long, Int) -> Unit,
    onToggleBookmark: (ChapterOverview) -> Unit,
) {
    val isHi = state.prefs.language == AppLanguage.HI
    val classes = state.snapshot.classes
    var selectedGrade by remember { mutableIntStateOf(initialGrade) }
    var selectedSubjectId by remember { mutableStateOf<Long?>(null) }

    LaunchedEffect(initialGrade) {
        if (initialGrade in 6..12) {
            selectedGrade = initialGrade
            selectedSubjectId = null
        }
    }

    BackHandler(enabled = selectedSubjectId != null) {
        selectedSubjectId = null
    }

    val currentClass = classes.firstOrNull { it.gradeNumber == selectedGrade } ?: classes.firstOrNull()
    val classSubjects = remember(currentClass, state.snapshot.subjects) {
        currentClass?.let { cls -> state.snapshot.subjects.filter { it.classId == cls.id } }.orEmpty()
    }
    val selectedSubject = classSubjects.firstOrNull { it.id == selectedSubjectId }
    val chaptersForSubject = remember(selectedSubject, state.snapshot.chapters) {
        selectedSubject?.let { sub ->
            state.snapshot.chapters
                .filter { it.subject.id == sub.id }
                .sortedBy { it.chapter.chapterNumber }
        }.orEmpty()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (selectedSubject != null) 4.dp else 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (selectedSubject != null) {
                IconButton(
                    onClick = { selectedSubjectId = null },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to subjects",
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (selectedSubject != null) {
                        if (isHi) selectedSubject.nameHi else selectedSubject.nameEn
                    } else {
                        if (isHi) "कक्षा और विषय" else "Classes & Subjects"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (selectedSubject != null) {
                        if (isHi) selectedSubject.textbookRefHi else selectedSubject.textbookRefEn
                    } else {
                        if (isHi) {
                            currentClass?.subtitleHi ?: "एनसीईआरटी पाठ्यक्रम"
                        } else {
                            currentClass?.subtitleEn ?: "NCERT Syllabus Organization"
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // Class Selector Chips (6–12)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(classes, key = { it.id }) { cls ->
                val isSelected = cls.gradeNumber == selectedGrade
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        selectedGrade = cls.gradeNumber
                        selectedSubjectId = null
                    },
                    label = {
                        Text(
                            text = if (isHi) cls.nameHi else cls.nameEn,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("explore_class_chip_${cls.gradeNumber}"),
                )
            }
        }

        if (selectedSubject == null) {
            // Group subjects cleanly (Social Science sub-group for 6–10; Streams for 11–12)
            val grouped = remember(classSubjects) {
                classSubjects.groupBy { it.groupEn }
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                grouped.forEach { (groupEn, subjects) ->
                    if (groupEn.isNotBlank()) {
                        item(key = "grp_$groupEn") {
                            val groupLabel = if (isHi) subjects.first().groupHi else groupEn
                            Text(
                                text = groupLabel,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp, bottom = 2.dp),
                            )
                        }
                    }
                    items(subjects, key = { it.id }) { sub ->
                        val count = state.snapshot.chapters.count { it.subject.id == sub.id }
                        SubjectCard(
                            subject = sub,
                            chapterCount = count,
                            isHindi = isHi,
                            onClick = { selectedSubjectId = sub.id },
                        )
                    }
                }
            }
        } else {
            if (chaptersForSubject.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Filled.MenuBook,
                    title = if (isHi) "अभी कोई अध्याय उपलब्ध नहीं" else "No chapters added yet",
                    subtitle = if (isHi) {
                        "एडमिन पैनल से इस विषय में नए अध्याय और नोट्स जोड़ें।"
                    } else {
                        "You can add NCERT chapters and study notes for this subject from the Admin Panel."
                    },
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            text = if (isHi) "${chaptersForSubject.size} अध्याय (सही क्रम में)" else "${chaptersForSubject.size} Chapter(s) in NCERT Order",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(chaptersForSubject, key = { it.chapter.id }) { ov ->
                        ChapterListCard(
                            overview = ov,
                            language = state.prefs.language,
                            onClick = { onOpenChapter(ov.chapter.id, 0) },
                            onToggleBookmark = { onToggleBookmark(ov) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SubjectCard(
    subject: SubjectEntity,
    chapterCount: Int,
    isHindi: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("subject_card_${subject.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = subjectIcon(subject.iconKey),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isHindi) subject.nameHi else subject.nameEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (isHindi) subject.textbookRefHi else subject.textbookRefEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (isHindi) "$chapterCount पाठ" else "$chapterCount ch",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Open subject",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

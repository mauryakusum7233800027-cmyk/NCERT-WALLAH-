package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.ChapterOverview
import com.example.data.StudyClassEntity
import com.example.data.ThemeMode
import com.example.ui.HubUiState
import com.example.ui.components.ChapterListCard
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.PillTag
import com.example.ui.components.SampleBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.WarningAmber

@Composable
fun HomeScreen(
    state: HubUiState,
    onToggleLanguage: () -> Unit,
    onCycleTheme: () -> Unit,
    onOpenSearch: () -> Unit,
    onSelectClass: (Int) -> Unit,
    onOpenChapter: (Long, Int) -> Unit,
    onToggleBookmark: (ChapterOverview) -> Unit,
    onOpenMcqPractice: () -> Unit,
    onOpenQuestionsBank: () -> Unit,
    onOpenExplore: () -> Unit,
) {
    val isHi = state.prefs.language == AppLanguage.HI
    val snap = state.snapshot
    val popular = snap.chapters.filter { it.chapter.isPopular }.ifEmpty { snap.chapters.take(4) }
    val recent = snap.chapters.sortedByDescending { it.chapter.addedAt }.take(5)
    val completedCount = snap.completedIds.size
    val goal = state.prefs.dailyGoalChapters.coerceAtLeast(1)
    val progress = (completedCount.toFloat() / goal.toFloat()).coerceIn(0f, 1f)
    val featuredChapter = recent.firstOrNull() ?: snap.chapters.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // Brand Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 12.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_ncert_hub_foreground),
                    contentDescription = "NCERT Notes Hub logo",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop,
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isHi) "एनसीईआरटी नोट्स हब" else "NCERT Notes Hub",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = if (isHi) "कक्षा 6 से 12 तक सरल अध्ययन नोट्स" else "Classes 6–12 Smart Study Companion",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LanguageTogglePill(language = state.prefs.language, onToggle = onToggleLanguage)
                IconButton(
                    onClick = onCycleTheme,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("theme_toggle_button"),
                ) {
                    Icon(
                        imageVector = if (state.prefs.themeMode == ThemeMode.DARK) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Toggle light or dark mode",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        // Search Bar
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onOpenSearch)
                    .testTag("home_search_bar"),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 1.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search notes",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (isHi) "कक्षा, विषय, पाठ, प्रश्न या नोट्स खोजें..." else "Search class, subject, chapter, Q&A...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Daily Study Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(178.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .clickable {
                        featuredChapter?.let { onOpenChapter(it.chapter.id, 4) } ?: onOpenExplore()
                    }
                    .testTag("daily_study_card"),
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_study_hero),
                    contentDescription = "Daily study banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xEE102A6B),
                                    Color(0xCC1E3A8A),
                                    Color(0x331D4ED8),
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = null,
                                    tint = WarningAmber,
                                    modifier = Modifier.size(15.dp),
                                )
                                Text(
                                    text = if (isHi) "${state.prefs.streakDays} दिन की निरंतरता" else "${state.prefs.streakDays} day streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth(0.76f)) {
                        Text(
                            text = if (isHi) "दैनिक अध्ययन लक्ष्य" else "Daily Study Section",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isHi) {
                                "$completedCount / $goal अध्याय पूरे हुए • त्वरित रिवीजन शुरू करें"
                            } else {
                                "$completedCount of $goal chapters completed • Keep going!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.9f),
                            maxLines = 2,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth(0.9f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = Color(0xFF38BDF8),
                            trackColor = Color.White.copy(alpha = 0.28f),
                        )
                    }

                    Button(
                        onClick = {
                            featuredChapter?.let { onOpenChapter(it.chapter.id, 4) } ?: onOpenExplore()
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF1D4ED8),
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Text(
                            text = if (isHi) "रिवीजन करें" else "Quick Revision",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                    }
                }
            }
        }

        // Class Selection Cards (6–12)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = if (isHi) "अपनी कक्षा चुनें" else "Select Your Class",
                    actionText = if (isHi) "सभी देखें" else "Browse All",
                    onActionClick = onOpenExplore,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(snap.classes, key = { it.id }) { cls ->
                        val subCount = snap.subjects.count { it.classId == cls.id }
                        val chCount = snap.chapters.count { it.studyClass.id == cls.id }
                        ClassSelectionCard(
                            studyClass = cls,
                            subjectCount = subCount,
                            chapterCount = chCount,
                            isHindi = isHi,
                            onClick = { onSelectClass(cls.gradeNumber) },
                        )
                    }
                }
            }
        }

        // Quick Practice Actions: Important Questions & MCQ Practice
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                QuickActionCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_important_questions_card"),
                    title = if (isHi) "महत्वपूर्ण प्रश्न" else "Important Q&A",
                    subtitle = if (isHi) "${snap.questions.size} प्रश्न-उत्तर" else "${snap.questions.size} exam Q&As",
                    icon = Icons.Filled.HelpOutline,
                    accent = MaterialTheme.colorScheme.primary,
                    container = MaterialTheme.colorScheme.primaryContainer,
                    onClick = onOpenQuestionsBank,
                )
                QuickActionCard(
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_mcq_practice_card"),
                    title = if (isHi) "MCQ अभ्यास" else "MCQ Practice",
                    subtitle = if (isHi) "${snap.mcqs.size} प्रश्न तैयार" else "${snap.mcqs.size} quiz items",
                    icon = Icons.Filled.Quiz,
                    accent = MaterialTheme.colorScheme.secondary,
                    container = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = onOpenMcqPractice,
                )
            }
        }

        // Popular Notes Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionHeader(
                    title = if (isHi) "लोकप्रिय नोट्स" else "Popular Notes",
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(popular, key = { "pop_${it.chapter.id}" }) { ov ->
                        PopularNoteCard(
                            overview = ov,
                            language = state.prefs.language,
                            onClick = { onOpenChapter(ov.chapter.id, 0) },
                        )
                    }
                }
            }
        }

        // Recently Added Notes
        item {
            SectionHeader(
                title = if (isHi) "हाल ही में जोड़े गए नोट्स" else "Recently Added Notes",
                actionText = if (isHi) "सभी अध्याय" else "Explore",
                onActionClick = onOpenExplore,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        items(recent, key = { "rec_${it.chapter.id}" }) { ov ->
            ChapterListCard(
                overview = ov,
                language = state.prefs.language,
                onClick = { onOpenChapter(ov.chapter.id, 0) },
                onToggleBookmark = { onToggleBookmark(ov) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }
}

@Composable
private fun ClassSelectionCard(
    studyClass: StudyClassEntity,
    subjectCount: Int,
    chapterCount: Int,
    isHindi: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .width(126.dp)
            .clickable(onClick = onClick)
            .testTag("class_card_${studyClass.gradeNumber}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.primary,
                                MaterialTheme.colorScheme.secondary,
                            )
                        )
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = studyClass.gradeNumber.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Text(
                text = if (isHindi) studyClass.nameHi else studyClass.nameEn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = if (isHindi) "$subjectCount विषय • $chapterCount पाठ" else "$subjectCount subjects • $chapterCount notes",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(container),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = accent)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PopularNoteCard(
    overview: ChapterOverview,
    language: AppLanguage,
    onClick: () -> Unit,
) {
    val isHi = language == AppLanguage.HI
    Card(
        modifier = Modifier
            .width(232.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillTag(label = if (isHi) overview.studyClass.nameHi else overview.studyClass.nameEn)
                if (overview.chapter.isSample) SampleBadge(isHindi = isHi)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isHi) overview.chapter.titleHi else overview.chapter.titleEn,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isHi) overview.subject.nameHi else overview.subject.nameEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = (if (isHi) overview.chapter.shortNotesHi else overview.chapter.shortNotesEn)
                    .lineSequence().firstOrNull().orEmpty(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

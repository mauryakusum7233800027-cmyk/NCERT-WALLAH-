package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.SettingsBrightness
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.ChapterOverview
import com.example.data.ThemeMode
import com.example.ui.HubUiState
import com.example.ui.components.ChapterListCard
import com.example.ui.components.EmptyStateView
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    state: HubUiState,
    onOpenChapter: (Long, Int) -> Unit,
    onToggleBookmark: (ChapterOverview) -> Unit,
    onClearRecentViews: () -> Unit,
    onSetLanguage: (AppLanguage) -> Unit,
    onSetThemeMode: (ThemeMode) -> Unit,
    onSetDailyGoal: (Int) -> Unit,
    onOpenAdminPanel: () -> Unit,
) {
    val isHi = state.prefs.language == AppLanguage.HI
    val snap = state.snapshot
    val bookmarked = remember(snap.chapters) { snap.chapters.filter { it.isBookmarked } }
    val recentlyViewed = remember(snap.chapters, snap.recentViewOrder) {
        val map = snap.chapters.associateBy { it.chapter.id }
        snap.recentViewOrder.mapNotNull { map[it] }
    }
    val avgPercent = remember(snap.quizAttempts) {
        val totalPossible = snap.quizAttempts.sumOf { it.total }
        if (totalPossible == 0) 0 else (snap.quizAttempts.sumOf { it.score } * 100) / totalPossible
    }

    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = if (isHi) {
        listOf("बुकमार्क", "हाल में देखे", "क्विज़ स्कोर", "सेटिंग्स")
    } else {
        listOf("Bookmarks", "Recent", "Scores", "Settings")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Header + Admin shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = if (isHi) "छात्र डैशबोर्ड" else "Student Dashboard",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = if (isHi) "स्थानीय प्रगति और सहेजे गए नोट्स" else "On-device progress & saved study hub",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenAdminPanel)
                    .testTag("open_admin_btn"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = "Open Admin Panel",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (isHi) "एडमिन" else "Admin",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Stats Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.CheckCircle,
                value = "${snap.completedIds.size}",
                label = if (isHi) "पूर्ण" else "Done",
                tint = SuccessGreen,
            )
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Bookmark,
                value = "${bookmarked.size}",
                label = if (isHi) "सहेजे" else "Saved",
                tint = MaterialTheme.colorScheme.primary,
            )
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.Quiz,
                value = "$avgPercent%",
                label = if (isHi) "औसत" else "Score",
                tint = MaterialTheme.colorScheme.secondary,
            )
            StatTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Filled.LocalFireDepartment,
                value = "${state.prefs.streakDays}d",
                label = if (isHi) "लगातार" else "Streak",
                tint = WarningAmber,
            )
        }

        TabRow(selectedTabIndex = activeTab) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = activeTab == idx,
                    onClick = { activeTab = idx },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (activeTab == idx) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    },
                    modifier = Modifier.testTag("dashboard_tab_$idx"),
                )
            }
        }

        when (activeTab) {
            0 -> {
                if (bookmarked.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Filled.Bookmark,
                        title = if (isHi) "कोई बुकमार्क नहीं है" else "No bookmarked notes yet",
                        subtitle = if (isHi) "किसी भी अध्याय पर बुकमार्क आइकन दबाकर यहाँ सहेजें।" else "Tap the bookmark icon on any chapter to save it for quick revision.",
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(bookmarked, key = { it.chapter.id }) { ov ->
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
            1 -> {
                if (recentlyViewed.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Filled.History,
                        title = if (isHi) "अभी कोई हाल में देखा अध्याय नहीं" else "No recently viewed chapters",
                        subtitle = if (isHi) "पढ़े गए अध्याय यहाँ अपने आप दिखाई देंगे।" else "Chapters you open will automatically appear here.",
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End,
                            ) {
                                TextButton(onClick = onClearRecentViews) {
                                    Text(if (isHi) "इतिहास साफ़ करें" else "Clear History")
                                }
                            }
                        }
                        items(recentlyViewed, key = { "rv_${it.chapter.id}" }) { ov ->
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
            2 -> {
                if (snap.quizAttempts.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Filled.Quiz,
                        title = if (isHi) "अभी कोई क्विज़ प्रयास नहीं" else "No MCQ test scores yet",
                        subtitle = if (isHi) "किसी भी अध्याय के MCQ टैब में टेस्ट देकर स्कोर देखें।" else "Complete a chapter MCQ quiz to track your accuracy and progress.",
                    )
                } else {
                    val fmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(snap.quizAttempts, key = { it.id }) { attempt ->
                            val pct = if (attempt.total > 0) (attempt.score * 100) / attempt.total else 0
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = attempt.chapterId != null) {
                                        attempt.chapterId?.let { onOpenChapter(it, 3) }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isHi) attempt.titleHi else attempt.titleEn,
                                            style = MaterialTheme.typography.titleMedium,
                                        )
                                        Text(
                                            text = fmt.format(Date(attempt.attemptedAt)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${attempt.score} / ${attempt.total}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (pct >= 60) SuccessGreen else MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "$pct%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    item {
                        SettingsCard(title = if (isHi) "भाषा (Language)" else "Language") {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilterChip(
                                    selected = state.prefs.language == AppLanguage.EN,
                                    onClick = { onSetLanguage(AppLanguage.EN) },
                                    label = { Text("English") },
                                    leadingIcon = { Icon(Icons.Filled.Translate, null, modifier = Modifier.size(16.dp)) },
                                )
                                FilterChip(
                                    selected = state.prefs.language == AppLanguage.HI,
                                    onClick = { onSetLanguage(AppLanguage.HI) },
                                    label = { Text("हिंदी (Hindi)") },
                                    leadingIcon = { Icon(Icons.Filled.Translate, null, modifier = Modifier.size(16.dp)) },
                                )
                            }
                        }
                    }
                    item {
                        SettingsCard(title = if (isHi) "थीम (Appearance)" else "Appearance") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = state.prefs.themeMode == ThemeMode.LIGHT,
                                    onClick = { onSetThemeMode(ThemeMode.LIGHT) },
                                    label = { Text(if (isHi) "लाइट" else "Light") },
                                    leadingIcon = { Icon(Icons.Filled.LightMode, null, modifier = Modifier.size(16.dp)) },
                                )
                                FilterChip(
                                    selected = state.prefs.themeMode == ThemeMode.DARK,
                                    onClick = { onSetThemeMode(ThemeMode.DARK) },
                                    label = { Text(if (isHi) "डार्क" else "Dark") },
                                    leadingIcon = { Icon(Icons.Filled.DarkMode, null, modifier = Modifier.size(16.dp)) },
                                )
                                FilterChip(
                                    selected = state.prefs.themeMode == ThemeMode.SYSTEM,
                                    onClick = { onSetThemeMode(ThemeMode.SYSTEM) },
                                    label = { Text(if (isHi) "सिस्टम" else "System") },
                                    leadingIcon = { Icon(Icons.Filled.SettingsBrightness, null, modifier = Modifier.size(16.dp)) },
                                )
                            }
                        }
                    }
                    item {
                        SettingsCard(
                            title = if (isHi) "दैनिक अध्ययन लक्ष्य: ${state.prefs.dailyGoalChapters} अध्याय"
                            else "Daily Study Goal: ${state.prefs.dailyGoalChapters} chapter(s)"
                        ) {
                            Slider(
                                value = state.prefs.dailyGoalChapters.toFloat(),
                                onValueChange = { onSetDailyGoal(it.toInt()) },
                                valueRange = 1f..10f,
                                steps = 8,
                            )
                        }
                    }
                    item {
                        SettingsCard(title = if (isHi) "एडमिन एवं डेटा स्टोरेज" else "Admin & Data Storage") {
                            Text(
                                text = if (isHi) {
                                    "डेटा वर्तमान में आपके डिवाइस पर (Room Database) सुरक्षित है। क्लाउड सिंक के लिए Firebase सेटअप सक्षम करें।"
                                } else {
                                    "Data is currently persisted locally on this device (Room Database) because Firebase setup was declined. Enable Firebase later if you want multi-device cloud sync, Google Sign-In, and cloud PDF hosting."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(onClick = onOpenAdminPanel, shape = RoundedCornerShape(12.dp)) {
                                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isHi) "एडमिन पैनल खोलें" else "Open Admin Panel")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            }
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

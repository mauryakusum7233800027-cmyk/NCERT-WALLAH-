package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.SearchMatch
import com.example.ui.HubUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PillTag

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SearchScreen(
    state: HubUiState,
    query: String,
    filter: String,
    results: List<SearchMatch>,
    onQueryChange: (String) -> Unit,
    onFilterChange: (String) -> Unit,
    onCommitQuery: (String) -> Unit,
    onClearRecentSearches: () -> Unit,
    onOpenResult: (Long, Int) -> Unit,
) {
    val isHi = state.prefs.language == AppLanguage.HI
    val filters = listOf(
        "all" to if (isHi) "सभी" else "All",
        "chapter" to if (isHi) "अध्याय/विषय" else "Chapters",
        "notes" to if (isHi) "नोट्स" else "Notes",
        "question" to if (isHi) "प्रश्न-उत्तर" else "Q&A",
        "mcq" to "MCQs",
    )
    val suggestions = if (isHi) {
        listOf("कक्षा 10", "विज्ञान", "रासायनिक", "प्रकाश संश्लेषण", "फ्रांसीसी", "GDP")
    } else {
        listOf("Class 10", "Science", "Photosynthesis", "French Revolution", "Ohm", "GDP")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Text(
            text = if (isHi) "स्मार्ट खोज" else "Search Notes Hub",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 10.dp),
        )

        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("search_input"),
            placeholder = {
                Text(
                    if (isHi) "कक्षा, विषय, पाठ, प्रश्न या नोट्स लिखें..."
                    else "Type class, subject, chapter, question, or notes..."
                )
            },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onCommitQuery(query) }),
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(filters, key = { it.first }) { (key, label) ->
                FilterChip(
                    selected = filter == key,
                    onClick = { onFilterChange(key) },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier.testTag("search_filter_$key"),
                )
            }
        }

        if (query.isBlank()) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (state.snapshot.recentSearches.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (isHi) "हाल की खोजें" else "Recent Searches",
                                    style = MaterialTheme.typography.titleMedium,
                                )
                                TextButton(onClick = onClearRecentSearches) {
                                    Text(if (isHi) "साफ़ करें" else "Clear")
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                state.snapshot.recentSearches.forEach { rec ->
                                    AssistChip(
                                        onClick = { onQueryChange(rec.query) },
                                        label = { Text(rec.query) },
                                        leadingIcon = {
                                            Icon(Icons.Filled.History, contentDescription = null)
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (isHi) "लोकप्रिय विषय खोजें" else "Try Searching",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            suggestions.forEach { chip ->
                                AssistChip(
                                    onClick = {
                                        onQueryChange(chip)
                                        onCommitQuery(chip)
                                    },
                                    label = { Text(chip) },
                                )
                            }
                        }
                    }
                }
            }
        } else if (results.isEmpty()) {
            EmptyStateView(
                icon = Icons.Filled.Search,
                title = if (isHi) "कोई परिणाम नहीं मिला" else "No matching notes found",
                subtitle = if (isHi) {
                    "दूसरा शब्द, कक्षा या विषय खोजकर देखें।"
                } else {
                    "Try a different chapter name, topic keyword, or switch the filter above."
                },
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    Text(
                        text = if (isHi) "${results.size} परिणाम मिले" else "${results.size} match(es) found",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                items(results) { match ->
                    SearchResultCard(
                        match = match,
                        isHindi = isHi,
                        onClick = {
                            onCommitQuery(query)
                            onOpenResult(match.chapter.chapter.id, match.targetTab)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultCard(
    match: SearchMatch,
    isHindi: Boolean,
    onClick: () -> Unit,
) {
    val ov = match.chapter
    val kindLabel = when (match.matchKind) {
        "chapter" -> if (isHindi) "अध्याय" else "Chapter"
        "subject" -> if (isHindi) "विषय" else "Subject"
        "class" -> if (isHindi) "कक्षा" else "Class"
        "notes" -> if (isHindi) "नोट्स" else "Notes"
        "question" -> if (isHindi) "प्रश्न-उत्तर" else "Q&A"
        else -> "MCQ"
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PillTag(label = kindLabel)
                Text(
                    text = if (isHindi) "${ov.studyClass.nameHi} • ${ov.subject.nameHi}" else "${ov.studyClass.nameEn} • ${ov.subject.nameEn}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isHindi) ov.chapter.titleHi else ov.chapter.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isHindi) match.snippetHi else match.snippetEn,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

package com.example.ruhzena.education.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.data.local.EducationSearchHistoryEntity
import com.example.ruhzena.education.engine.EducationSearchEngine
import com.example.ruhzena.education.model.ArabicDictionaryEntry
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.GlossaryTerm
import com.example.ruhzena.education.model.LibraryCategory
import com.example.ruhzena.education.model.ProphetBiography
import com.example.ruhzena.education.model.SourcedQaItem
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalRuhZenaPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EducationUnifiedSearchOverlay(
    lessonProgressMap: Map<String, EducationLessonProgressEntity>,
    searchHistory: List<EducationSearchHistoryEntity>,
    onSaveSearchQuery: (String) -> Unit,
    onDeleteSearchQuery: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onOpenLesson: (EduLesson) -> Unit,
    onOpenCategory: (LibraryCategory) -> Unit,
    onOpenDictionaryEntry: (ArabicDictionaryEntry) -> Unit,
    onOpenProphet: (ProphetBiography) -> Unit,
    onOpenGlossary: (GlossaryTerm) -> Unit,
    onOpenQa: (SourcedQaItem) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)
    val palette = LocalRuhZenaPalette.current
    var query by remember { mutableStateOf("") }

    val results = remember(query, lessonProgressMap) {
        EducationSearchEngine.unifiedSearch(query, lessonProgressMap)
    }

    val suggestedChips = remember {
        listOf("Wudu", "Salah", "Tawhid", "Zakat", "Prophet Musa", "Sabr", "سَلَام", "Tajweed")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.voidBg)
            .testTag("edu_unified_search_overlay")
    ) {
        // Search Input Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("edu_search_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Close Search",
                    tint = palette.textPrimary
                )
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = "Search lessons, Arabic words, 25 prophets, Q&A…",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = palette.emerald)
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear", tint = palette.textSecondary)
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = {
                    if (query.trim().length >= 2) onSaveSearchQuery(query.trim())
                }),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.emerald,
                    unfocusedBorderColor = palette.glassBorder,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("edu_unified_search_input")
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (query.trim().isEmpty()) {
                // Recent Searches
                if (searchHistory.isNotEmpty()) {
                    item(key = "recent_header") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Searches",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onClearSearchHistory() },
                                color = palette.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.DeleteSweep,
                                        contentDescription = "Clear History",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Clear",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }
                    }
                    item(key = "recent_chips") {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            searchHistory.take(10).forEach { item ->
                                Surface(
                                    color = palette.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .clickable { query = item.query }
                                            .padding(start = 10.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.History,
                                            contentDescription = null,
                                            tint = palette.textSecondary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = item.query,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textPrimary
                                        )
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Remove ${item.query}",
                                            tint = palette.textMuted,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { onDeleteSearchQuery(item.query) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Suggested Topics
                item(key = "suggested_topics") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Explore Across 7 Knowledge Domains",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.gold
                            )
                            Text(
                                text = "Search lessons, all 18 Islamic library categories, 65 Arabic dictionary entries (with or without vowel marks), Islamic glossary terms, all 25 Quranic Prophets, and sourced Q&As.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                suggestedChips.forEach { chip ->
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                query = chip
                                                onSaveSearchQuery(chip)
                                            },
                                        color = palette.emerald.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = chip,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.emerald,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (results.totalCount == 0) {
                item(key = "no_results") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = palette.textMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "No matches for \"$query\"",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Try a shorter keyword like \"Wudu\", \"Salah\", \"Tawhid\", \"Ibrahim\", or an Arabic word without vowel marks.",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            } else {
                item(key = "results_count") {
                    Text(
                        text = "${results.totalCount} results across Education",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.emerald
                    )
                }

                // Saved Lessons
                if (results.savedLessons.isNotEmpty()) {
                    item(key = "sec_saved") {
                        SearchDomainHeader("Saved & Bookmarked (${results.savedLessons.size})")
                    }
                    items(results.savedLessons.take(5), key = { "saved_${it.id}" }) { lesson ->
                        SearchResultRow(
                            title = lesson.title,
                            subtitle = "${lesson.subject} • ${lesson.estimatedMinutes} min",
                            badge = "Saved",
                            onClick = {
                                onSaveSearchQuery(query)
                                onOpenLesson(lesson)
                            }
                        )
                    }
                }

                // Lessons
                if (results.lessons.isNotEmpty()) {
                    item(key = "sec_lessons") {
                        SearchDomainHeader("Lessons (${results.lessons.size})")
                    }
                    items(results.lessons.take(8), key = { "lesson_${it.id}" }) { lesson ->
                        SearchResultRow(
                            title = lesson.title,
                            subtitle = lesson.subtitle,
                            badge = lesson.difficulty.label,
                            onClick = {
                                onSaveSearchQuery(query)
                                onOpenLesson(lesson)
                            }
                        )
                    }
                }

                // Arabic Dictionary
                if (results.dictionaryWords.isNotEmpty()) {
                    item(key = "sec_dict") {
                        SearchDomainHeader("Arabic Dictionary (${results.dictionaryWords.size})")
                    }
                    items(results.dictionaryWords.take(8), key = { "dict_${it.id}" }) { entry ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSaveSearchQuery(query)
                                    onOpenDictionaryEntry(entry)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.english,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = "${entry.transliteration} • ${entry.category}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.gold
                                    )
                                }
                                Text(
                                    text = entry.arabic,
                                    fontFamily = ArabicFontFamily,
                                    fontSize = 22.sp,
                                    color = palette.emerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 25 Prophets
                if (results.prophets.isNotEmpty()) {
                    item(key = "sec_prophets") {
                        SearchDomainHeader("25 Prophets Named in the Quran (${results.prophets.size})")
                    }
                    items(results.prophets.take(6), key = { "prophet_${it.id}" }) { prophet ->
                        SearchResultRow(
                            title = "${prophet.orderNumber}. Prophet ${prophet.nameEn} (${prophet.nameArabic})",
                            subtitle = "${prophet.titleOrRole} • ${prophet.peopleOrRegion}",
                            badge = "Prophet",
                            onClick = {
                                onSaveSearchQuery(query)
                                onOpenProphet(prophet)
                            }
                        )
                    }
                }

                // 18 Categories
                if (results.categories.isNotEmpty()) {
                    item(key = "sec_cats") {
                        SearchDomainHeader("Library Subjects (${results.categories.size})")
                    }
                    items(results.categories.take(6), key = { "cat_${it.id}" }) { cat ->
                        SearchResultRow(
                            title = cat.title,
                            subtitle = cat.subtitle,
                            badge = "Library",
                            onClick = {
                                onSaveSearchQuery(query)
                                onOpenCategory(cat)
                            }
                        )
                    }
                }

                // Glossary
                if (results.glossaryTerms.isNotEmpty()) {
                    item(key = "sec_glossary") {
                        SearchDomainHeader("Islamic Glossary (${results.glossaryTerms.size})")
                    }
                    items(results.glossaryTerms.take(6), key = { "gloss_${it.id}" }) { term ->
                        SearchResultRow(
                            title = "${term.term} (${term.arabic})",
                            subtitle = term.definition,
                            badge = term.category,
                            onClick = {
                                onSaveSearchQuery(query)
                                onOpenGlossary(term)
                            }
                        )
                    }
                }

                // Sourced Q&A
                if (results.qaItems.isNotEmpty()) {
                    item(key = "sec_qa") {
                        SearchDomainHeader("Sourced Islamic Q&A (${results.qaItems.size})")
                    }
                    items(results.qaItems.take(6), key = { "qa_${it.id}" }) { qa ->
                        SearchResultRow(
                            title = qa.question,
                            subtitle = qa.conciseAnswer,
                            badge = qa.category,
                            onClick = {
                                onSaveSearchQuery(query)
                                onOpenQa(qa)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchDomainHeader(title: String) {
    val palette = LocalRuhZenaPalette.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = palette.gold,
        modifier = Modifier.padding(top = 4.dp)
    )
}

@Composable
private fun SearchResultRow(
    title: String,
    subtitle: String,
    badge: String,
    onClick: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Surface(
                color = palette.emerald.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.emerald,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

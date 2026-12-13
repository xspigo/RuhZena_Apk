package com.example.ruhzena.education.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.data.local.EducationSearchHistoryEntity
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.engine.EducationSearchEngine
import com.example.ruhzena.education.engine.LibraryFilterState
import com.example.ruhzena.education.model.ArabicDictionaryEntry
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.LessonDifficulty
import com.example.ruhzena.education.model.LibraryCategory
import com.example.ruhzena.education.model.LibrarySpecialTarget
import com.example.ruhzena.education.model.ProphetBiography
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalRuhZenaPalette

enum class LibrarySubView(val label: String) {
    CATEGORIES_18("18 Categories"),
    PROPHETS_25("25 Prophets"),
    GLOSSARY("Glossary"),
    SOURCED_QA("Islamic Q&A"),
    FLASHCARDS("Flashcards")
}

@Composable
fun EducationLibraryTab(
    initialSubView: LibrarySubView = LibrarySubView.CATEGORIES_18,
    initialCategoryId: String? = null,
    lessonProgressMap: Map<String, EducationLessonProgressEntity>,
    speakingItemId: String?,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    onOpenLesson: (EduLesson) -> Unit,
    onOpenArabicAcademy: (ArabicSubSection) -> Unit,
    onOpenQuranReference: (surah: Int, ayah: Int?) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenPrayerCoach: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    var subView by rememberSaveable(initialSubView) { mutableStateOf(initialSubView) }
    var selectedCategoryId by rememberSaveable(initialCategoryId) { mutableStateOf(initialCategoryId) }
    var selectedProphetId by rememberSaveable { mutableStateOf<String?>(null) }

    // If inspecting a specific Prophet Biography
    val activeProphet = selectedProphetId?.let { EducationCatalog.findProphetById(it) }
    if (activeProphet != null) {
        ProphetBiographyReaderScreen(
            prophet = activeProphet,
            speakingItemId = speakingItemId,
            onSpeakLocalized = onSpeakLocalized,
            onOpenQuranReference = onOpenQuranReference,
            onOpenUrl = onOpenUrl,
            onBack = { selectedProphetId = null }
        )
        return
    }

    // If drilling into a specific Category's lessons
    val activeCategory = selectedCategoryId?.let { id -> EducationCatalog.all18LibraryCategories.firstOrNull { it.id == id } }
    if (activeCategory != null) {
        CategoryLessonsDrilldownScreen(
            category = activeCategory,
            lessonProgressMap = lessonProgressMap,
            onOpenLesson = onOpenLesson,
            onOpenPrayerCoach = onOpenPrayerCoach,
            onBack = { selectedCategoryId = null }
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_library_tab")
    ) {
        // Horizontal Sub-view Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LibrarySubView.entries.forEach { tab ->
                val active = subView == tab
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { subView = tab }
                        .testTag("edu_lib_sub_${tab.name.lowercase()}"),
                    color = if (active) palette.emerald else palette.glassBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        when (subView) {
            LibrarySubView.CATEGORIES_18 -> Library18CategoriesContent(
                lessonProgressMap = lessonProgressMap,
                onSelectCategory = { cat ->
                    when (cat.specialTarget) {
                        LibrarySpecialTarget.ARABIC_ACADEMY -> onOpenArabicAcademy(ArabicSubSection.ACADEMY_8_STAGES)
                        LibrarySpecialTarget.ARABIC_DICTIONARY -> onOpenArabicAcademy(ArabicSubSection.DICTIONARY)
                        LibrarySpecialTarget.PROPHET_STORIES -> subView = LibrarySubView.PROPHETS_25
                        LibrarySpecialTarget.SOURCED_QA -> subView = LibrarySubView.SOURCED_QA
                        LibrarySpecialTarget.PRAYER_COACH -> onOpenPrayerCoach()
                        LibrarySpecialTarget.LESSONS -> selectedCategoryId = cat.id
                    }
                },
                onOpenLesson = onOpenLesson
            )

            LibrarySubView.PROPHETS_25 -> Prophets25LibraryContent(
                onSelectProphet = { selectedProphetId = it.id }
            )

            LibrarySubView.GLOSSARY -> IslamicGlossaryContent(
                speakingItemId = speakingItemId,
                onSpeakArabic = onSpeakArabic,
                onSpeakLocalized = onSpeakLocalized
            )

            LibrarySubView.SOURCED_QA -> SourcedQaLibraryContent(
                speakingItemId = speakingItemId,
                onSpeakLocalized = onSpeakLocalized,
                onOpenUrl = onOpenUrl,
                onOpenQuranReference = onOpenQuranReference
            )

            LibrarySubView.FLASHCARDS -> FlashcardsStudioContent(
                speakingItemId = speakingItemId,
                onSpeakArabic = onSpeakArabic,
                onSpeakLocalized = onSpeakLocalized
            )
        }
    }
}

@Composable
private fun Library18CategoriesContent(
    lessonProgressMap: Map<String, EducationLessonProgressEntity>,
    onSelectCategory: (LibraryCategory) -> Unit,
    onOpenLesson: (EduLesson) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    var filterDifficulty by remember { mutableStateOf<LessonDifficulty?>(null) }
    var bookmarkedOnly by remember { mutableStateOf(false) }
    var offlineOnly by remember { mutableStateOf(false) }

    val hasActiveLessonFilter = filterDifficulty != null || bookmarkedOnly || offlineOnly
    val filteredLessons = remember(filterDifficulty, bookmarkedOnly, offlineOnly, lessonProgressMap) {
        if (!hasActiveLessonFilter) emptyList()
        else EducationSearchEngine.filterLessons(
            query = "",
            filter = LibraryFilterState(
                difficulty = filterDifficulty,
                bookmarkedOnly = bookmarkedOnly,
                offlineOnly = offlineOnly
            ),
            progressMap = lessonProgressMap
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable { bookmarkedOnly = !bookmarkedOnly },
                    color = if (bookmarkedOnly) palette.gold.copy(alpha = 0.22f) else palette.glassBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text("★ Bookmarked", style = MaterialTheme.typography.labelSmall, color = if (bookmarkedOnly) palette.gold else palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
                Surface(
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable { offlineOnly = !offlineOnly },
                    color = if (offlineOnly) palette.emerald.copy(alpha = 0.22f) else palette.glassBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Offline Saved", style = MaterialTheme.typography.labelSmall, color = if (offlineOnly) palette.emerald else palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                }
                LessonDifficulty.entries.forEach { diff ->
                    val active = filterDifficulty == diff
                    Surface(
                        modifier = Modifier.clip(RoundedCornerShape(50)).clickable { filterDifficulty = if (active) null else diff },
                        color = if (active) palette.teal.copy(alpha = 0.25f) else palette.glassBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(diff.label, style = MaterialTheme.typography.labelSmall, color = if (active) palette.teal else palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
            }
        }

        if (hasActiveLessonFilter) {
            item {
                Text("Filtered Lessons (${filteredLessons.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.gold)
            }
            items(filteredLessons, key = { it.id }) { lesson ->
                LibraryLessonCard(lesson = lesson, progress = lessonProgressMap[lesson.id], onClick = { onOpenLesson(lesson) })
            }
        } else {
            item {
                Text(
                    text = "Open Islamic Knowledge Library (18 Subjects)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            }
            items(EducationCatalog.all18LibraryCategories.chunked(2)) { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    pair.forEach { cat ->
                        val countLabel = when (cat.specialTarget) {
                            LibrarySpecialTarget.ARABIC_ACADEMY -> "8 Stages"
                            LibrarySpecialTarget.ARABIC_DICTIONARY -> "${EducationCatalog.arabicDictionary.size} Words"
                            LibrarySpecialTarget.PROPHET_STORIES -> "25 Prophets"
                            LibrarySpecialTarget.SOURCED_QA -> "${EducationCatalog.sourcedQaList.size} Q&As"
                            else -> "${EducationCatalog.lessonsForCategory(cat.id).size} Lessons"
                        }
                        GlassCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectCategory(cat) }
                                .testTag("edu_lib_cat_${cat.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("#${cat.order}", style = MaterialTheme.typography.labelSmall, color = palette.gold, fontWeight = FontWeight.Bold)
                                    Text(countLabel, style = MaterialTheme.typography.labelSmall, color = palette.emerald, fontWeight = FontWeight.SemiBold)
                                }
                                Text(
                                    text = cat.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = cat.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryLessonsDrilldownScreen(
    category: LibraryCategory,
    lessonProgressMap: Map<String, EducationLessonProgressEntity>,
    onOpenLesson: (EduLesson) -> Unit,
    onOpenPrayerCoach: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalRuhZenaPalette.current
    val lessons = remember(category.id) { EducationCatalog.lessonsForCategory(category.id) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(category.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Text(category.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (category.id == "cat_purification") {
                item {
                    EmeraldActionButton(
                        text = "Open Interactive Visual Wudu & Salah Coach",
                        onClick = onOpenPrayerCoach,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            items(lessons, key = { it.id }) { lesson ->
                LibraryLessonCard(lesson = lesson, progress = lessonProgressMap[lesson.id], onClick = { onOpenLesson(lesson) })
            }
        }
    }
}

@Composable
private fun LibraryLessonCard(
    lesson: EduLesson,
    progress: EducationLessonProgressEntity?,
    onClick: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    GlassCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${lesson.difficulty.label} • ${lesson.estimatedMinutes} min • ${lesson.contentType.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.gold,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (progress?.bookmarked == true) Icon(Icons.Filled.Bookmark, contentDescription = "Bookmarked", tint = palette.gold, modifier = Modifier.size(16.dp))
                    if (progress?.completed == true) Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = palette.emerald, modifier = Modifier.size(16.dp))
                }
            }
            Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Text(lesson.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
    }
}

@Composable
private fun Prophets25LibraryContent(onSelectProphet: (ProphetBiography) -> Unit) {
    val palette = LocalRuhZenaPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("All 25 Prophets Named in the Noble Quran", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.gold)
                    Text("Each biography cites exact verified Quranic Surah:Ayah references without fabricated dialogue or unverified legends.", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
        }
        items(EducationCatalog.all25Prophets, key = { it.id }) { prophet ->
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectProphet(prophet) }
                    .testTag("prophet_card_${prophet.orderNumber}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = palette.emerald.copy(alpha = 0.18f), shape = RoundedCornerShape(10.dp)) {
                        Text(
                            text = "#${prophet.orderNumber}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.emerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(prophet.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(prophet.titleOrRole, style = MaterialTheme.typography.bodySmall, color = palette.gold)
                        Text(prophet.peopleOrRegion, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                    Text(prophet.nameArabic, fontFamily = ArabicFontFamily, fontSize = 22.sp, color = palette.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun ProphetBiographyReaderScreen(
    prophet: ProphetBiography,
    speakingItemId: String?,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    onOpenQuranReference: (surah: Int, ayah: Int?) -> Unit,
    onOpenUrl: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalRuhZenaPalette.current
    val fullStorySpeech = remember(prophet.id) {
        buildString {
            append("${prophet.nameEn}, ${prophet.titleOrRole}. ")
            append(prophet.background).append(" ")
            append("Mission: ").append(prophet.mission).append(" ")
            prophet.chapters.forEach { ch ->
                append(ch.title).append(". ").append(ch.content).append(" ")
            }
            if (prophet.practicalLessons.isNotEmpty()) {
                append("Timeless lessons. ")
                prophet.practicalLessons.forEach { append(it).append(". ") }
            }
        }
    }
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("${prophet.orderNumber}. ${prophet.nameEn}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Text(prophet.titleOrRole, style = MaterialTheme.typography.labelSmall, color = palette.gold)
            }
            Text(prophet.nameArabic, fontFamily = ArabicFontFamily, fontSize = 24.sp, color = palette.gold, modifier = Modifier.padding(end = 12.dp))
        }
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Context & Mission", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.emerald)
                            EducationTtsListenChip(
                                itemId = "edu_prophet_full_${prophet.id}",
                                textToRead = fullStorySpeech,
                                speakingItemId = speakingItemId,
                                onSpeakLocalized = onSpeakLocalized,
                                label = "Listen Story"
                            )
                        }
                        Text("People / Region: ${prophet.peopleOrRegion}", style = MaterialTheme.typography.labelMedium, color = palette.gold)
                        Text(prophet.quranMentionsNote, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        Text(prophet.background, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                        Text("Mission: ${prophet.mission}", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary, fontWeight = FontWeight.Medium)
                    }
                }
            }
            items(prophet.chapters) { chapter ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(chapter.content, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary.copy(alpha = 0.92f))
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onOpenQuranReference(chapter.surahNumber, chapter.ayahNumber) },
                            color = palette.emerald.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = palette.emerald, modifier = Modifier.size(14.dp))
                                Text("Read ${chapter.quranRef} in Quran", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.emerald)
                            }
                        }
                    }
                }
            }
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (prophet.keyChallenges.isNotEmpty()) {
                            Text("Key Trials & Challenges", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.emerald)
                            prophet.keyChallenges.forEach { c ->
                                Text("•  $c", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text("Timeless Practical Lessons", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.gold)
                        prophet.practicalLessons.forEach { l ->
                            Text("✓  $l", style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                        }
                    }
                }
            }
            item {
                VerifiedSourcesCard(sources = prophet.sources, onOpenUrl = onOpenUrl, onOpenQuranReference = onOpenQuranReference)
            }
        }
    }
}

@Composable
private fun IslamicGlossaryContent(
    speakingItemId: String?,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onSpeakLocalized: (itemId: String, text: String) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query) {
        if (query.isBlank()) EducationCatalog.glossaryTerms
        else EducationCatalog.glossaryTerms.filter {
            it.term.contains(query, ignoreCase = true) ||
                it.definition.contains(query, ignoreCase = true) ||
                it.category.contains(query, ignoreCase = true)
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Islamic terminology (e.g., Tawheed, Qasr, Isnad)...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )
        }
        items(filtered, key = { it.id }) { g ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${g.term} (${g.transliteration})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text("${g.category} • ${g.sourceRef}", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                        }
                        Text(g.arabic, fontFamily = ArabicFontFamily, fontSize = 22.sp, color = palette.emerald)
                    }
                    Text(g.definition, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                    Text("Example: ${g.usageExample}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArabicAudioControlRow(
                            itemId = "gloss_${g.id}",
                            arabicText = g.arabic,
                            fallbackPronunciation = g.transliteration,
                            speakingItemId = speakingItemId,
                            onSpeakArabic = onSpeakArabic
                        )
                        EducationTtsListenChip(
                            itemId = "gloss_def_${g.id}",
                            textToRead = "${g.term}. ${g.definition}. Example: ${g.usageExample}",
                            speakingItemId = speakingItemId,
                            onSpeakLocalized = onSpeakLocalized,
                            label = "Explain"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SourcedQaLibraryContent(
    speakingItemId: String?,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenQuranReference: (surah: Int, ayah: Int?) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(EducationCatalog.sourcedQaList, key = { it.id }) { qa ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(qa.category.uppercase(), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.gold)
                        EducationTtsListenChip(
                            itemId = "edu_qa_${qa.id}",
                            textToRead = "${qa.question}. ${qa.conciseAnswer}. ${qa.detailedExplanation}" +
                                (qa.madhabNote?.let { ". Scholarly note: $it" } ?: ""),
                            speakingItemId = speakingItemId,
                            onSpeakLocalized = onSpeakLocalized,
                            label = "Listen"
                        )
                    }
                    Text(qa.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text(
                        text = qa.conciseAnswer,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.emerald
                    )
                    Text(qa.detailedExplanation, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                    qa.madhabNote?.let { note ->
                        Text("Scholarly Note: $note", style = MaterialTheme.typography.bodySmall, color = palette.teal)
                    }
                    VerifiedSourcesCard(sources = qa.sources, onOpenUrl = onOpenUrl, onOpenQuranReference = onOpenQuranReference)
                }
            }
        }
    }
}

@Composable
private fun FlashcardsStudioContent(
    speakingItemId: String?,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onSpeakLocalized: (itemId: String, text: String) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val deckIds = remember { EducationCatalog.flashcardDecks.map { it.deckId to it.deckTitle }.distinct() }
    var activeDeckId by rememberSaveable { mutableStateOf(deckIds.first().first) }
    val cards = remember(activeDeckId) { EducationCatalog.flashcardDecks.filter { it.deckId == activeDeckId } }
    var cardIdx by rememberSaveable(activeDeckId) { mutableIntStateOf(0) }
    var flipped by remember(activeDeckId, cardIdx) { mutableStateOf(false) }

    val card = cards[cardIdx.coerceIn(cards.indices)]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            deckIds.forEach { (id, title) ->
                val sel = id == activeDeckId
                Surface(
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable { activeDeckId = id },
                    color = if (sel) palette.gold.copy(alpha = 0.22f) else palette.glassBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (sel) palette.gold else palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                }
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clickable { flipped = !flipped }
                .testTag("edu_flashcard_surface")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (flipped) "ANSWER • ${cardIdx + 1}/${cards.size}" else "TAP TO FLIP • ${cardIdx + 1}/${cards.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.gold,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(14.dp))
                if (!flipped) {
                    card.frontArabic?.let { ar ->
                        Text(ar, fontFamily = ArabicFontFamily, fontSize = 36.sp, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                    }
                    Text(card.frontTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = palette.emerald, textAlign = TextAlign.Center)
                } else {
                    Text(card.backAnswer, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(10.dp))
                    Text(card.note, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!card.frontArabic.isNullOrBlank()) {
                        ArabicAudioControlRow(
                            itemId = "fc_${card.id}",
                            arabicText = card.frontArabic,
                            fallbackPronunciation = card.transliteration ?: card.frontTitle,
                            speakingItemId = speakingItemId,
                            onSpeakArabic = onSpeakArabic
                        )
                    }
                    EducationTtsListenChip(
                        itemId = "fc_en_${card.id}_${if (flipped) "back" else "front"}",
                        textToRead = if (flipped) "${card.backAnswer}. ${card.note}" else card.frontTitle,
                        speakingItemId = speakingItemId,
                        onSpeakLocalized = onSpeakLocalized,
                        label = if (flipped) "Listen Answer" else "Listen"
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { cardIdx = if (cardIdx > 0) cardIdx - 1 else cards.lastIndex },
                color = palette.surfaceVariant.copy(alpha = 0.55f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Box(modifier = Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    Text("Previous", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                }
            }
            EmeraldActionButton(
                text = "Next Card",
                onClick = { cardIdx = (cardIdx + 1) % cards.size },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Full-Screen Unified Education Search Overlay covering all 7 domains + persisted recent search history.
 */
@Composable
fun EducationUnifiedSearchOverlay(
    lessonProgressMap: Map<String, EducationLessonProgressEntity>,
    searchHistory: List<EducationSearchHistoryEntity>,
    speakingItemId: String?,
    onSaveSearchQuery: (String) -> Unit,
    onDeleteSearchHistory: (String) -> Unit,
    onClearSearchHistory: () -> Unit,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onOpenLesson: (EduLesson) -> Unit,
    onOpenCategory: (LibraryCategory) -> Unit,
    onOpenDictionaryWord: (ArabicDictionaryEntry) -> Unit,
    onOpenProphet: (ProphetBiography) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalRuhZenaPalette.current
    var query by rememberSaveable { mutableStateOf("") }
    val results = remember(query, lessonProgressMap) {
        EducationSearchEngine.unifiedSearch(query, lessonProgressMap)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_unified_search_overlay")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Search", tint = palette.textPrimary)
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search lessons, prophets, Arabic words, glossary, Q&A...") },
                singleLine = true,
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("edu_unified_search_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (query.isBlank()) {
                if (searchHistory.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Recent Searches", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text("Clear", style = MaterialTheme.typography.labelMedium, color = palette.gold, modifier = Modifier.clickable { onClearSearchHistory() })
                        }
                    }
                    items(searchHistory, key = { it.query }) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.glassBg)
                                .clickable { query = item.query }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.History, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                                Text(item.query, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            }
                            IconButton(onClick = { onDeleteSearchHistory(item.query) }, modifier = Modifier.size(28.dp)) {
                                Icon(Icons.Filled.Close, contentDescription = "Remove", tint = palette.textSecondary, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "Try searching: Wudu, Salah, Yusuf, Tawheed, Zakat, Sabr, Fiqh, or an Arabic word like صبر",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary,
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }
            } else if (results.totalCount == 0) {
                item {
                    Text(
                        text = "No matching educational items found for \"$query\".",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            } else {
                if (results.lessons.isNotEmpty()) {
                    item { Text("Lessons (${results.lessons.size})", style = MaterialTheme.typography.labelLarge, color = palette.emerald, fontWeight = FontWeight.Bold) }
                    items(results.lessons.take(8), key = { "sl_${it.id}" }) { lesson ->
                        LibraryLessonCard(lesson = lesson, progress = lessonProgressMap[lesson.id]) {
                            onSaveSearchQuery(query)
                            onOpenLesson(lesson)
                        }
                    }
                }
                if (results.prophets.isNotEmpty()) {
                    item { Text("Prophets (${results.prophets.size})", style = MaterialTheme.typography.labelLarge, color = palette.gold, fontWeight = FontWeight.Bold) }
                    items(results.prophets.take(6), key = { "sp_${it.id}" }) { p ->
                        GlassCard(modifier = Modifier.fillMaxWidth().clickable { onSaveSearchQuery(query); onOpenProphet(p) }) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(p.nameEn, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                    Text(p.titleOrRole, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                }
                                Text(p.nameArabic, fontFamily = ArabicFontFamily, fontSize = 22.sp, color = palette.gold)
                            }
                        }
                    }
                }
                if (results.dictionaryWords.isNotEmpty()) {
                    item { Text("Arabic Dictionary (${results.dictionaryWords.size})", style = MaterialTheme.typography.labelLarge, color = palette.teal, fontWeight = FontWeight.Bold) }
                    items(results.dictionaryWords.take(6), key = { "sd_${it.id}" }) { w ->
                        GlassCard(modifier = Modifier.fillMaxWidth().clickable { onSaveSearchQuery(query); onOpenDictionaryWord(w) }) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${w.transliteration} — ${w.english}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                    Text("${w.category} • ${w.wordType}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                }
                                Text(w.arabic, fontFamily = ArabicFontFamily, fontSize = 24.sp, color = palette.gold)
                            }
                        }
                    }
                }
                if (results.glossaryTerms.isNotEmpty()) {
                    item { Text("Islamic Glossary (${results.glossaryTerms.size})", style = MaterialTheme.typography.labelLarge, color = palette.emerald, fontWeight = FontWeight.Bold) }
                    items(results.glossaryTerms.take(5), key = { "sg_${it.id}" }) { g ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("${g.term} (${g.arabic})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text(g.definition, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                    }
                }
                if (results.categories.isNotEmpty()) {
                    item { Text("Library Categories (${results.categories.size})", style = MaterialTheme.typography.labelLarge, color = palette.gold, fontWeight = FontWeight.Bold) }
                    items(results.categories.take(5), key = { "sc_${it.id}" }) { c ->
                        GlassCard(modifier = Modifier.fillMaxWidth().clickable { onSaveSearchQuery(query); onOpenCategory(c) }) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(c.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text(c.subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }
    }
}

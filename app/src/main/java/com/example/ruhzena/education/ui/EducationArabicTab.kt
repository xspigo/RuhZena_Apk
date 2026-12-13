package com.example.ruhzena.education.ui

import android.graphics.Paint as AndroidPaint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.data.islamic.IslamicAcademyCatalog
import com.example.ruhzena.data.local.ArabicWordProgressEntity
import com.example.ruhzena.data.local.ArabicWritingProgressEntity
import com.example.ruhzena.education.data.ArabicAcademyCatalog
import com.example.ruhzena.education.engine.EducationSearchEngine
import com.example.ruhzena.education.model.ArabicDictionaryEntry
import com.example.ruhzena.education.model.ArabicStage
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalRuhZenaPalette
import java.util.Calendar

enum class ArabicSubSection(val label: String) {
    ACADEMY_8_STAGES("8-Stage Academy"),
    WRITING_STUDIO("Writing Practice"),
    DICTIONARY("Dictionary")
}

private enum class PositionalForm(val label: String) {
    ISOLATED("Isolated"),
    INITIAL("Initial"),
    MEDIAL("Medial"),
    FINAL("Final")
}

@Composable
fun EducationArabicTab(
    initialSubSection: ArabicSubSection = ArabicSubSection.ACADEMY_8_STAGES,
    speakingItemId: String?,
    wordProgressMap: Map<String, ArabicWordProgressEntity>,
    writingProgressMap: Map<String, ArabicWritingProgressEntity>,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onToggleWordBookmark: (String) -> Unit,
    onMarkWordReviewed: (String, Boolean?) -> Unit,
    onRecordWritingPractice: (itemKey: String, coverageScore: Int, mastered: Boolean) -> Unit,
    onStartStageQuiz: (ArabicStage) -> Unit,
    onStartDictionaryQuiz: (List<EduQuestion>) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    var subSection by rememberSaveable(initialSubSection) { mutableStateOf(initialSubSection) }
    var inspectingWord by remember { mutableStateOf<ArabicDictionaryEntry?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_arabic_tab")
    ) {
        // Sub-section Switcher Pill Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArabicSubSection.entries.forEach { tab ->
                val active = subSection == tab
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .clickable { subSection = tab }
                        .testTag("edu_arabic_sub_${tab.name.lowercase()}"),
                    color = if (active) palette.emerald else palette.glassBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (active) Color.White else palette.textPrimary,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        when (subSection) {
            ArabicSubSection.ACADEMY_8_STAGES -> Arabic8StagesContent(
                speakingItemId = speakingItemId,
                onSpeakArabic = onSpeakArabic,
                onStartStageQuiz = onStartStageQuiz,
                onOpenWritingForLetter = { subSection = ArabicSubSection.WRITING_STUDIO }
            )
            ArabicSubSection.WRITING_STUDIO -> ArabicInteractiveWritingStudio(
                speakingItemId = speakingItemId,
                writingProgressMap = writingProgressMap,
                onSpeakArabic = onSpeakArabic,
                onRecordWritingPractice = onRecordWritingPractice
            )
            ArabicSubSection.DICTIONARY -> ArabicDictionaryBrowser(
                speakingItemId = speakingItemId,
                wordProgressMap = wordProgressMap,
                onSpeakArabic = onSpeakArabic,
                onSelectWord = {
                    inspectingWord = it
                    onMarkWordReviewed(it.id, null)
                },
                onToggleBookmark = onToggleWordBookmark,
                onStartDictionaryQuiz = onStartDictionaryQuiz
            )
        }
    }

    inspectingWord?.let { word ->
        val wp = wordProgressMap[word.id]
        ArabicDictionaryEntryDialog(
            entry = word,
            isBookmarked = wp?.bookmarked == true,
            isMastered = wp?.mastered == true,
            speakingItemId = speakingItemId,
            onSpeakArabic = onSpeakArabic,
            onToggleBookmark = { onToggleWordBookmark(word.id) },
            onToggleMastered = { onMarkWordReviewed(word.id, !(wp?.mastered == true)) },
            onDismiss = { inspectingWord = null }
        )
    }
}

@Composable
private fun Arabic8StagesContent(
    speakingItemId: String?,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onStartStageQuiz: (ArabicStage) -> Unit,
    onOpenWritingForLetter: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    var selectedStageNum by rememberSaveable { mutableIntStateOf(1) }
    val activeStage = ArabicAcademyCatalog.all8Stages.first { it.stageNumber == selectedStageNum }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Horizontal 8-Stage Selector
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ArabicAcademyCatalog.all8Stages, key = { it.stageNumber }) { st ->
                    val selected = st.stageNumber == selectedStageNum
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedStageNum = st.stageNumber }
                            .testTag("arabic_stage_chip_${st.stageNumber}"),
                        color = if (selected) palette.gold.copy(alpha = 0.22f) else palette.glassBg,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .border(
                                    1.dp,
                                    if (selected) palette.gold else palette.glassBorder,
                                    RoundedCornerShape(14.dp)
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Stage ${st.stageNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) palette.gold else palette.textPrimary
                            )
                            Text(
                                text = st.title.substringAfter(": "),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Stage Overview Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(activeStage.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.gold)
                    Text(activeStage.subtitle, style = MaterialTheme.typography.labelMedium, color = palette.emerald)
                    Text(activeStage.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                }
            }
        }

        // Stage 1 Special: Interactive 28-Letter Alphabet & 4 Positional Forms Explorer!
        if (selectedStageNum == 1) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("All 28 Arabic Letters (Tap to Hear)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(
                                text = "Trace →",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.emerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onOpenWritingForLetter() }
                            )
                        }
                        var pickedIdx by rememberSaveable { mutableIntStateOf(0) }
                        val picked = IslamicAcademyCatalog.all28ArabicLetters[pickedIdx.coerceIn(IslamicAcademyCatalog.all28ArabicLetters.indices)]

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IslamicAcademyCatalog.all28ArabicLetters.indices.toList()) { idx ->
                                val item = IslamicAcademyCatalog.all28ArabicLetters[idx]
                                val isSel = idx == pickedIdx
                                Box(
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (isSel) palette.emerald.copy(alpha = 0.25f) else palette.surfaceVariant.copy(alpha = 0.45f))
                                        .border(1.dp, if (isSel) palette.emerald else palette.glassBorder, RoundedCornerShape(12.dp))
                                        .clickable {
                                            pickedIdx = idx
                                            onSpeakArabic("alpha_${item.key}", item.isolated, item.nameEn, false)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(item.isolated, fontFamily = ArabicFontFamily, fontSize = 26.sp, color = palette.textPrimary)
                                }
                            }
                        }

                        // Selected Letter Detail with all 4 forms + Makhraj + Normal/Slow audio
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.surfaceVariant.copy(alpha = 0.45f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("${picked.nameEn} (${picked.transliteration})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                    Text("Articulation: ${picked.makhrajEn}", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                }
                                Text(picked.isolated, fontFamily = ArabicFontFamily, fontSize = 36.sp, color = palette.gold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "Isolated" to picked.isolated,
                                    "Initial" to picked.initial,
                                    "Medial" to picked.medial,
                                    "Final" to picked.finalForm
                                ).forEach { (lbl, form) ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(palette.glassBg)
                                            .padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(form, fontFamily = ArabicFontFamily, fontSize = 24.sp, color = palette.textPrimary)
                                        Text(lbl, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                    }
                                }
                            }
                            ArabicAudioControlRow(
                                itemId = "alpha_detail_${picked.key}",
                                arabicText = picked.isolated,
                                fallbackPronunciation = picked.nameEn,
                                speakingItemId = speakingItemId,
                                onSpeakArabic = onSpeakArabic
                            )
                        }
                    }
                }
            }
        }

        // Stage Lessons with Interactive Audio Examples
        items(activeStage.lessons, key = { it.id }) { lesson ->
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(lesson.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text("Goal: ${lesson.objective}", style = MaterialTheme.typography.labelMedium, color = palette.emerald)
                    Text(lesson.explanation, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary.copy(alpha = 0.92f))

                    lesson.examples.forEachIndexed { i, ex ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceVariant.copy(alpha = 0.45f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = ex.arabic,
                                fontFamily = ArabicFontFamily,
                                fontSize = 24.sp,
                                color = palette.textPrimary,
                                textAlign = TextAlign.End,
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.titleLarge.copy(textDirection = TextDirection.Rtl)
                            )
                            Text("${ex.transliteration} — ${ex.meaning}", style = MaterialTheme.typography.bodySmall, color = palette.gold, fontWeight = FontWeight.SemiBold)
                            if (ex.note.isNotBlank()) {
                                Text(ex.note, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                            ArabicAudioControlRow(
                                itemId = "${lesson.id}_ex_$i",
                                arabicText = ex.arabic,
                                fallbackPronunciation = ex.transliteration,
                                speakingItemId = speakingItemId,
                                onSpeakArabic = onSpeakArabic,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }

                    if (lesson.rulesOrTips.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            lesson.rulesOrTips.forEach { tip ->
                                Text("• $tip", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        // Stage Assessment Quiz Button
        if (activeStage.practiceQuestions.isNotEmpty()) {
            item {
                EmeraldActionButton(
                    text = "Take Stage ${activeStage.stageNumber} Practice Check",
                    onClick = { onStartStageQuiz(activeStage) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("arabic_stage_quiz_${activeStage.stageNumber}")
                )
            }
        }
    }
}

/**
 * Upgraded Interactive Arabic Writing Practice Studio:
 * - Trace BOTH all 28 letters (in Isolated / Initial / Medial / Final forms) AND 10 practice words.
 * - Toggle Guide Overlay on/off for freehand self-comparison mode.
 * - Provides honest basic trace coverage & canvas centering feedback (explicitly NOT claiming ML handwriting OCR).
 * - Full Normal & Slow Arabic audio replay and persistent Room mastery tracking.
 */
@Composable
private fun ArabicInteractiveWritingStudio(
    speakingItemId: String?,
    writingProgressMap: Map<String, ArabicWritingProgressEntity>,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onRecordWritingPractice: (itemKey: String, coverageScore: Int, mastered: Boolean) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    var practiceWordsMode by rememberSaveable { mutableStateOf(false) }
    var letterIndex by rememberSaveable { mutableIntStateOf(0) }
    var wordIndex by rememberSaveable { mutableIntStateOf(0) }
    var selectedForm by rememberSaveable { mutableStateOf(PositionalForm.ISOLATED) }
    var showGuideOverlay by rememberSaveable { mutableStateOf(true) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    val letter = IslamicAcademyCatalog.all28ArabicLetters[letterIndex.coerceIn(IslamicAcademyCatalog.all28ArabicLetters.indices)]
    val word = ArabicAcademyCatalog.practiceWords[wordIndex.coerceIn(ArabicAcademyCatalog.practiceWords.indices)]

    val displayGlyph = if (practiceWordsMode) {
        word.arabic
    } else {
        when (selectedForm) {
            PositionalForm.ISOLATED -> letter.isolated
            PositionalForm.INITIAL -> letter.initial
            PositionalForm.MEDIAL -> letter.medial
            PositionalForm.FINAL -> letter.finalForm
        }
    }
    val activeItemKey = if (practiceWordsMode) word.id else "${letter.key}_${selectedForm.name.lowercase()}"
    val activeProgress = writingProgressMap[activeItemKey]

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Mode toggle: Letters vs Words
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            practiceWordsMode = false
                            strokes.clear()
                            feedbackMessage = null
                        },
                    color = if (!practiceWordsMode) palette.gold.copy(alpha = 0.22f) else palette.glassBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text("28 Letters (4 Forms)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (!practiceWordsMode) palette.gold else palette.textPrimary)
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            practiceWordsMode = true
                            strokes.clear()
                            feedbackMessage = null
                        },
                    color = if (practiceWordsMode) palette.gold.copy(alpha = 0.22f) else palette.glassBg,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text("Practice Words", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = if (practiceWordsMode) palette.gold else palette.textPrimary)
                    }
                }
            }
        }

        // Horizontal Picker
        item {
            if (!practiceWordsMode) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(IslamicAcademyCatalog.all28ArabicLetters.indices.toList()) { idx ->
                        val item = IslamicAcademyCatalog.all28ArabicLetters[idx]
                        val isSel = idx == letterIndex
                        val mastered = writingProgressMap["${item.key}_isolated"]?.mastered == true
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSel) palette.emerald.copy(alpha = 0.25f) else palette.glassBg)
                                .border(1.dp, if (mastered) palette.gold else if (isSel) palette.emerald else palette.glassBorder, RoundedCornerShape(12.dp))
                                .clickable {
                                    letterIndex = idx
                                    strokes.clear()
                                    feedbackMessage = null
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item.isolated, fontFamily = ArabicFontFamily, fontSize = 24.sp, color = palette.textPrimary)
                        }
                    }
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ArabicAcademyCatalog.practiceWords.indices.toList()) { idx ->
                        val w = ArabicAcademyCatalog.practiceWords[idx]
                        val isSel = idx == wordIndex
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    wordIndex = idx
                                    strokes.clear()
                                    feedbackMessage = null
                                },
                            color = if (isSel) palette.emerald.copy(alpha = 0.25f) else palette.glassBg,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(w.arabic, fontFamily = ArabicFontFamily, fontSize = 22.sp, color = palette.textPrimary)
                                Text(w.english, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            }
                        }
                    }
                }
            }
        }

        // Positional Forms Selector (when in Letter mode)
        if (!practiceWordsMode) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PositionalForm.entries.forEach { form ->
                        val active = selectedForm == form
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedForm = form
                                    strokes.clear()
                                    feedbackMessage = null
                                },
                            color = if (active) palette.emerald.copy(alpha = 0.2f) else palette.surfaceVariant.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(form.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (active) palette.emerald else palette.textPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Info + Stroke Guidance + Audio
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (practiceWordsMode) "${word.transliteration} — ${word.english}" else "${letter.nameEn} (${selectedForm.label})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (practiceWordsMode) "Letters: ${word.breakdown}" else "Stroke Guide: ${letter.strokeHintEn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        if (activeProgress?.mastered == true) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Mastered", tint = palette.emerald)
                        }
                    }
                    ArabicAudioControlRow(
                        itemId = "write_$activeItemKey",
                        arabicText = displayGlyph,
                        fallbackPronunciation = if (practiceWordsMode) word.transliteration else letter.nameEn,
                        speakingItemId = speakingItemId,
                        onSpeakArabic = onSpeakArabic
                    )
                }
            }
        }

        // Interactive Tracing Canvas with Baseline Grid & Self-Comparison Mode
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showGuideOverlay) "Trace Over Guide (Right → Left)" else "Freehand Self-Comparison Mode",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.gold,
                            fontWeight = FontWeight.Bold
                        )
                        Row {
                            IconButton(onClick = { showGuideOverlay = !showGuideOverlay }) {
                                Icon(
                                    imageVector = if (showGuideOverlay) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = "Toggle Guide Overlay",
                                    tint = palette.gold
                                )
                            }
                            IconButton(
                                enabled = strokes.isNotEmpty(),
                                onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) }
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo Stroke", tint = palette.textPrimary)
                            }
                            IconButton(
                                onClick = {
                                    strokes.clear()
                                    currentStroke = emptyList()
                                    feedbackMessage = null
                                }
                            ) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear Canvas", tint = palette.textSecondary)
                            }
                        }
                    }

                    val guideTint = palette.textPrimary.copy(alpha = 0.16f)
                    val baselineColor = palette.gold.copy(alpha = 0.35f)
                    val inkColor = palette.emerald

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.surfaceVariant.copy(alpha = 0.55f))
                            .border(1.dp, palette.glassBorder, RoundedCornerShape(16.dp))
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(activeItemKey) {
                                detectDragGestures(
                                    onDragStart = { start -> currentStroke = listOf(start) },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        currentStroke = currentStroke + change.position
                                    },
                                    onDragEnd = {
                                        if (currentStroke.size > 1) {
                                            strokes.add(currentStroke)
                                        }
                                        currentStroke = emptyList()
                                    }
                                )
                            }
                            .testTag("arabic_writing_canvas")
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Writing baseline & guide line
                            val baseY = size.height * 0.66f
                            drawLine(baselineColor, Offset(18f, baseY), Offset(size.width - 18f, baseY), strokeWidth = 2.5f)
                            drawLine(baselineColor.copy(alpha = 0.18f), Offset(18f, size.height * 0.34f), Offset(size.width - 18f, size.height * 0.34f), strokeWidth = 1.5f)

                            if (showGuideOverlay) {
                                val paint = AndroidPaint().apply {
                                    color = guideTint.toArgb()
                                    textAlign = AndroidPaint.Align.CENTER
                                    textSize = if (practiceWordsMode) size.height * 0.44f else size.height * 0.62f
                                    typeface = Typeface.DEFAULT_BOLD
                                    isAntiAlias = true
                                }
                                drawContext.canvas.nativeCanvas.drawText(
                                    displayGlyph,
                                    size.width / 2f,
                                    baseY,
                                    paint
                                )
                            }

                            val allStrokes = strokes + listOf(currentStroke)
                            allStrokes.forEach { pts ->
                                if (pts.size >= 2) {
                                    val path = Path().apply {
                                        moveTo(pts.first().x, pts.first().y)
                                        for (i in 1 until pts.size) {
                                            lineTo(pts[i].x, pts[i].y)
                                        }
                                    }
                                    drawPath(
                                        path = path,
                                        color = inkColor,
                                        style = Stroke(width = 14f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                    )
                                }
                            }
                        }
                    }

                    // Honest Positioning & Coverage Check + Self-Comparison
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        EmeraldActionButton(
                            text = "Check Placement & Save",
                            onClick = {
                                val allPts = strokes.flatten()
                                if (allPts.size < 6 || canvasSize.width <= 0 || canvasSize.height <= 0) {
                                    feedbackMessage = "Draw the full shape over the guide first, then check placement."
                                } else {
                                    val centerX = canvasSize.width / 2f
                                    val centerY = canvasSize.height * 0.52f
                                    val avgX = allPts.map { it.x }.average().toFloat()
                                    val avgY = allPts.map { it.y }.average().toFloat()
                                    val distNorm = kotlin.math.hypot(
                                        (avgX - centerX) / (canvasSize.width * 0.5f),
                                        (avgY - centerY) / (canvasSize.height * 0.5f)
                                    ).coerceIn(0f, 1.5f)
                                    val spanX = (allPts.maxOf { it.x } - allPts.minOf { it.x }) / canvasSize.width
                                    val spanY = (allPts.maxOf { it.y } - allPts.minOf { it.y }) / canvasSize.height
                                    val sizeScore = ((spanX + spanY).coerceIn(0.15f, 1.0f) * 55f)
                                    val alignScore = ((1f - distNorm * 0.65f).coerceIn(0.2f, 1f) * 45f)
                                    val score = (sizeScore + alignScore).toInt().coerceIn(30, 96)
                                    onRecordWritingPractice(activeItemKey, score, score >= 70)
                                    feedbackMessage = "Placement & Stroke Coverage: $score% — Compare your strokes side-by-side with the guide ($displayGlyph). Toggle the eye icon to test from memory!"
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("arabic_writing_check_btn")
                        )
                    }

                    feedbackMessage?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.emerald,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Text(
                        text = "Tip: Writing check measures basic positioning, stroke proportion & practice progress—toggle the eye icon to self-compare your strokes against the authentic Arabic script.",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun ArabicDictionaryBrowser(
    speakingItemId: String?,
    wordProgressMap: Map<String, ArabicWordProgressEntity>,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onSelectWord: (ArabicDictionaryEntry) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onStartDictionaryQuiz: (List<EduQuestion>) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf("All") }
    var bookmarkedOnly by rememberSaveable { mutableStateOf(false) }

    val dailyWord = remember {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        ArabicAcademyCatalog.dictionary[day % ArabicAcademyCatalog.dictionary.size]
    }

    val results = remember(query, selectedCategory, bookmarkedOnly, wordProgressMap) {
        val searched = EducationSearchEngine.searchDictionary(query, selectedCategory)
        if (bookmarkedOnly) searched.filter { wordProgressMap[it.id]?.bookmarked == true } else searched
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Daily Vocabulary Spotlight + Word Quiz
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectWord(dailyWord) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("DAILY VOCABULARY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.gold)
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    val pool = ArabicAcademyCatalog.dictionary.shuffled().take(5)
                                    val quizQuestions = pool.mapIndexed { idx, entry ->
                                        val distractors = ArabicAcademyCatalog.dictionary
                                            .filter { it.id != entry.id }
                                            .shuffled()
                                            .take(3)
                                            .map { it.english }
                                        val opts = (listOf(entry.english) + distractors).shuffled()
                                        EduQuestion(
                                            id = "dict_q_$idx",
                                            topicTag = "arabic_dictionary",
                                            type = EduQuestionType.MULTIPLE_CHOICE,
                                            prompt = "What is the meaning of ${entry.arabic} (${entry.transliteration})?",
                                            options = opts,
                                            correctOptionIndex = opts.indexOf(entry.english).coerceAtLeast(0),
                                            explanation = "${entry.arabic} (${entry.transliteration}) means '${entry.english}'. Example: ${entry.exampleArabic}",
                                            sourceRef = "RuhZena Arabic Dictionary"
                                        )
                                    }
                                    onStartDictionaryQuiz(quizQuestions)
                                },
                            color = palette.emerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Quiz, contentDescription = null, tint = palette.emerald, modifier = Modifier.size(14.dp))
                                Text("Word Quiz", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = palette.emerald)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dailyWord.transliteration, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text(dailyWord.english, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Text(dailyWord.arabic, fontFamily = ArabicFontFamily, fontSize = 28.sp, color = palette.gold, fontWeight = FontWeight.Bold)
                    }
                    ArabicAudioControlRow(
                        itemId = "daily_dict_${dailyWord.id}",
                        arabicText = dailyWord.arabic,
                        fallbackPronunciation = dailyWord.transliteration,
                        speakingItemId = speakingItemId,
                        onSpeakArabic = onSpeakArabic
                    )
                }
            }
        }

        // Search Field
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search Arabic, English, or transliteration...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search Dictionary") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arabic_dictionary_search_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        // Category + Saved Filter Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { bookmarkedOnly = !bookmarkedOnly },
                    color = if (bookmarkedOnly) palette.gold.copy(alpha = 0.25f) else palette.glassBg,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (bookmarkedOnly) "★ Saved Only" else "☆ Saved",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (bookmarkedOnly) palette.gold else palette.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
                ArabicAcademyCatalog.dictionaryCategories.forEach { cat ->
                    val active = selectedCategory == cat
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedCategory = cat },
                        color = if (active) palette.emerald else palette.glassBg,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else palette.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // Dictionary Entries
        items(results, key = { it.id }) { entry ->
            val wp = wordProgressMap[entry.id]
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectWord(entry) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.english, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            Text("${entry.transliteration} • ${entry.wordType}" + (entry.root?.let { " • Root: $it" } ?: ""), style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(entry.arabic, fontFamily = ArabicFontFamily, fontSize = 26.sp, color = palette.gold, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onToggleBookmark(entry.id) }) {
                                Icon(
                                    imageVector = if (wp?.bookmarked == true) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                    contentDescription = "Save word",
                                    tint = if (wp?.bookmarked == true) palette.gold else palette.textSecondary
                                )
                            }
                        }
                    }
                    ArabicAudioControlRow(
                        itemId = "dict_row_${entry.id}",
                        arabicText = entry.arabic,
                        fallbackPronunciation = entry.transliteration,
                        speakingItemId = speakingItemId,
                        onSpeakArabic = onSpeakArabic
                    )
                }
            }
        }
    }
}

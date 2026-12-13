package com.example.ruhzena.education.ui

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.data.local.ArabicWordProgressEntity
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.education.data.ArabicAcademyCatalog
import com.example.ruhzena.education.model.ArabicDictionaryEntry
import com.example.ruhzena.education.model.EduLesson
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalRuhZenaPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EducationLessonReaderScreen(
    lesson: EduLesson,
    progress: EducationLessonProgressEntity?,
    textScale: Float,
    speakingItemId: String?,
    arabicWordProgressMap: Map<String, ArabicWordProgressEntity>,
    onChangeTextScale: (Float) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleOfflineSaved: () -> Unit,
    onMarkComplete: (Boolean) -> Unit,
    onSaveNote: (String) -> Unit,
    onStartQuiz: () -> Unit,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenQuranReference: (surah: Int, ayah: Int?) -> Unit,
    onOpenPrayerCoach: () -> Unit,
    onToggleArabicWordBookmark: (String) -> Unit,
    onToggleArabicWordMastered: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalRuhZenaPalette.current
    val context = LocalContext.current

    var noteText by remember(lesson.id, progress?.personalNote) {
        mutableStateOf(progress?.personalNote.orEmpty())
    }
    var showNotesEditor by remember(lesson.id) { mutableStateOf(false) }
    var inspectingWord by remember { mutableStateOf<ArabicDictionaryEntry?>(null) }

    val bodyFontSize = (15f * textScale.coerceIn(0.85f, 1.4f)).sp
    val bodyLineHeight = (23f * textScale.coerceIn(0.85f, 1.4f)).sp
    val lessonAudioId = "edu_lesson_${lesson.id}"
    val isReadingAloud = speakingItemId == lessonAudioId

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_lesson_reader_${lesson.id}")
    ) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("edu_lesson_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = palette.textPrimary)
                }
                Text(
                    text = if (lesson.levelNumber > 0) "Level ${lesson.levelNumber} Lesson" else lesson.subject,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val next = if (textScale >= 1.25f) 0.95f else (textScale + 0.12f).coerceAtMost(1.30f)
                    onChangeTextScale(next)
                }) {
                    Icon(Icons.Filled.FormatSize, contentDescription = "Adjust Reading Text Size", tint = palette.textSecondary)
                }
                IconButton(onClick = onToggleOfflineSaved) {
                    Icon(
                        imageVector = Icons.Filled.CloudDone,
                        contentDescription = if (progress?.offlineSaved == true) "Pinned to Offline Study List" else "Available Offline (Tap to Pin)",
                        tint = if (progress?.offlineSaved == true) palette.emerald else palette.emerald.copy(alpha = 0.65f)
                    )
                }
                IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("edu_lesson_bookmark")) {
                    Icon(
                        imageVector = if (progress?.bookmarked == true) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = "Bookmark Lesson",
                        tint = if (progress?.bookmarked == true) palette.gold else palette.textSecondary
                    )
                }
                IconButton(onClick = {
                    val shareBody = buildString {
                        appendLine(lesson.title)
                        appendLine(lesson.subtitle)
                        appendLine()
                        appendLine("Key Summary:")
                        lesson.summaryPoints.forEach { appendLine("• $it") }
                        if (lesson.sources.isNotEmpty()) {
                            appendLine()
                            appendLine("Verified Sources:")
                            lesson.sources.forEach { appendLine("- ${it.title} (${it.collectionOrAuthor}, ${it.reference})") }
                        }
                        appendLine("\nShared from RuhZena Education")
                    }
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, lesson.title)
                        putExtra(Intent.EXTRA_TEXT, shareBody)
                    }
                    runCatching { context.startActivity(Intent.createChooser(intent, "Share Islamic Reference")) }
                }) {
                    Icon(Icons.Filled.Share, contentDescription = "Share Lesson Reference", tint = palette.textSecondary)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Header + Audio Narration + Quick Links
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = palette.emerald.copy(alpha = 0.16f), shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "${lesson.difficulty.label} • ${lesson.estimatedMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.emerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            if (progress?.completed == true) {
                                Surface(color = palette.gold.copy(alpha = 0.2f), shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = "Completed",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.gold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = lesson.title,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = lesson.introduction,
                            fontSize = bodyFontSize,
                            lineHeight = bodyLineHeight,
                            color = palette.textSecondary
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        val fullSpeech = buildString {
                                            append(lesson.title).append(". ")
                                            append(lesson.introduction).append(" ")
                                            lesson.sections.forEach {
                                                append(it.heading).append(". ").append(it.body).append(" ")
                                                if (!it.arabicSnippet.isNullOrBlank()) {
                                                    append(it.arabicSnippet).append(" ")
                                                }
                                            }
                                            if (lesson.stepByStep.isNotEmpty()) {
                                                append("Step by step guide. ")
                                                lesson.stepByStep.forEachIndexed { idx, st ->
                                                    append("Step ${idx + 1}: ").append(st).append(". ")
                                                }
                                            }
                                            if (lesson.summaryPoints.isNotEmpty()) {
                                                append("Summary. ")
                                                lesson.summaryPoints.forEach { append(it).append(". ") }
                                            }
                                        }
                                        onSpeakLocalized(lessonAudioId, fullSpeech)
                                    },
                                color = if (isReadingAloud) palette.emerald else palette.emerald.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isReadingAloud) Icons.Filled.StopCircle else Icons.Filled.RecordVoiceOver,
                                        contentDescription = "Listen to lesson",
                                        tint = if (isReadingAloud) Color.White else palette.emerald,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isReadingAloud) "Stop Audio" else "Listen to Lesson",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isReadingAloud) Color.White else palette.emerald
                                    )
                                }
                            }

                            lesson.primaryQuranRef?.let { (surah, ayah) ->
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onOpenQuranReference(surah, ayah) },
                                    color = palette.gold.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = palette.gold, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Open Quran $surah:${ayah ?: 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.gold
                                        )
                                    }
                                }
                            }

                            if (lesson.linksToPrayerCoach) {
                                Surface(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onOpenPrayerCoach() },
                                    color = palette.teal.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = palette.teal, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Visual Wudu & Salah Coach",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = palette.teal
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Learning Objectives
            if (lesson.learningObjectives.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Learning Objectives", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.emerald)
                            lesson.learningObjectives.forEach { obj ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("•", color = palette.emerald, fontWeight = FontWeight.Bold)
                                    Text(obj, fontSize = bodyFontSize, lineHeight = bodyLineHeight, color = palette.textPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // 3. Visual Diagram (if applicable)
            if (lesson.diagramType != com.example.ruhzena.education.model.LessonDiagramType.NONE) {
                item { LessonVisualDiagramCard(diagramType = lesson.diagramType) }
            }

            // 4. Detailed Explanation Sections with Arabic Snippets & Audio
            lesson.sections.forEachIndexed { idx, section ->
                item(key = "sec_${lesson.id}_$idx") {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = section.heading,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = section.body,
                                fontSize = bodyFontSize,
                                lineHeight = bodyLineHeight,
                                color = palette.textPrimary.copy(alpha = 0.92f)
                            )
                            if (!section.arabicSnippet.isNullOrBlank()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(palette.emerald.copy(alpha = 0.10f))
                                        .border(1.dp, palette.emerald.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = section.arabicSnippet,
                                        fontFamily = ArabicFontFamily,
                                        fontSize = (22f * textScale).sp,
                                        lineHeight = (36f * textScale).sp,
                                        color = palette.textPrimary,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth(),
                                        style = MaterialTheme.typography.bodyLarge.copy(textDirection = TextDirection.Rtl)
                                    )
                                    if (!section.transliteration.isNullOrBlank()) {
                                        Text(section.transliteration, style = MaterialTheme.typography.bodySmall, color = palette.gold, fontWeight = FontWeight.Medium)
                                    }
                                    if (!section.translation.isNullOrBlank()) {
                                        Text(section.translation, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                    }
                                    ArabicAudioControlRow(
                                        itemId = "sec_ar_${lesson.id}_$idx",
                                        arabicText = section.arabicSnippet,
                                        fallbackPronunciation = section.transliteration ?: lesson.title,
                                        speakingItemId = speakingItemId,
                                        onSpeakArabic = onSpeakArabic
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Step-by-Step Practical Guide
            if (lesson.stepByStep.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Step-by-Step Practical Guide", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.gold)
                            lesson.stepByStep.forEachIndexed { i, step ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
                                    Surface(color = palette.gold.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = "${i + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = palette.gold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(step, fontSize = bodyFontSize, lineHeight = bodyLineHeight, color = palette.textPrimary, modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 6. Comparison Table
            lesson.comparisonTable?.let { table ->
                item { LessonComparisonTableCard(table = table) }
            }

            // 7. Real-Life Examples & Scenarios
            if (lesson.examplesAndScenarios.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Practical Examples & Scenarios", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.teal)
                            lesson.examplesAndScenarios.forEach { ex ->
                                Text(
                                    text = ex,
                                    fontSize = bodyFontSize,
                                    lineHeight = bodyLineHeight,
                                    color = palette.textPrimary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.surfaceVariant.copy(alpha = 0.4f))
                                        .padding(10.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 8. Important Points & Common Mistakes
            if (lesson.importantPoints.isNotEmpty() || lesson.commonMistakes.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (lesson.importantPoints.isNotEmpty()) {
                                Text("Important Points to Remember", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.emerald)
                                lesson.importantPoints.forEach { pt ->
                                    Text("✓  $pt", fontSize = bodyFontSize, lineHeight = bodyLineHeight, color = palette.textPrimary)
                                }
                            }
                            if (lesson.commonMistakes.isNotEmpty()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp))
                                    Text("Common Mistakes to Avoid", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color(0xFFF59E0B))
                                }
                                lesson.commonMistakes.forEach { m ->
                                    Text("•  $m", fontSize = bodyFontSize, lineHeight = bodyLineHeight, color = palette.textSecondary)
                                }
                            }
                        }
                    }
                }
            }

            // 9. Tappable Arabic Key Terms -> Live Dictionary Lookup!
            val linkedWords = lesson.linkedArabicWordIds.mapNotNull { ArabicAcademyCatalog.findWordById(it) }
            if (linkedWords.isNotEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Tap Any Arabic Key Term for Dictionary & Audio", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.gold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                linkedWords.forEach { word ->
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { inspectingWord = word }
                                            .testTag("lesson_dict_chip_${word.id}"),
                                        color = palette.emerald.copy(alpha = 0.14f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(word.arabic, fontFamily = ArabicFontFamily, fontSize = 18.sp, color = palette.textPrimary, fontWeight = FontWeight.Bold)
                                            Text(word.transliteration, style = MaterialTheme.typography.labelSmall, color = palette.emerald, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 10. Quran, Hadith Evidence & Scholarly / Madhab Nuances
            if (lesson.evidenceNotes.isNotEmpty() || !lesson.scholarlyDifferences.isNullOrBlank()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Quran, Hadith & Scholarly Context", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                            lesson.evidenceNotes.forEach { ev ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.surfaceVariant.copy(alpha = 0.45f))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text("${ev.label} • ${ev.reference}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.gold)
                                    Text(ev.text, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                                }
                            }
                            if (!lesson.scholarlyDifferences.isNullOrBlank()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(palette.teal.copy(alpha = 0.12f))
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text("Scholarly & Madhab Differences (Ikhtilaf)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.teal)
                                    Text(lesson.scholarlyDifferences, style = MaterialTheme.typography.bodySmall, color = palette.textPrimary)
                                }
                            }
                        }
                    }
                }
            }

            // 11. Summary & Personal Notes
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Lesson Summary", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.emerald)
                        lesson.summaryPoints.forEach { s ->
                            Text("•  $s", fontSize = bodyFontSize, lineHeight = bodyLineHeight, color = palette.textPrimary)
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showNotesEditor = !showNotesEditor }
                                .background(palette.surfaceVariant.copy(alpha = 0.45f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.EditNote, contentDescription = "Personal Notes", tint = palette.gold, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (noteText.isBlank()) "Add Personal Study Note" else "Personal Note Saved (Tap to Edit)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textPrimary
                                )
                            }
                        }
                        if (showNotesEditor) {
                            OutlinedTextField(
                                value = noteText,
                                onValueChange = { noteText = it },
                                label = { Text("Your personal takeaway or reflection") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )
                            EmeraldActionButton(
                                text = "Save Note",
                                onClick = {
                                    onSaveNote(noteText)
                                    showNotesEditor = false
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            // 12. Verified Sources & References
            item {
                VerifiedSourcesCard(
                    sources = lesson.sources,
                    onOpenUrl = onOpenUrl,
                    onOpenQuranReference = onOpenQuranReference
                )
            }

            // 13. Knowledge Check Quiz + Mark Complete Action
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, tint = palette.gold, modifier = Modifier.size(22.dp))
                            Column {
                                Text("Knowledge Check Quiz", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text(
                                    text = "${lesson.quizQuestions.size} questions • Best Score: ${progress?.quizBestScore ?: 0}%",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        if (lesson.quizQuestions.isNotEmpty()) {
                            EmeraldActionButton(
                                text = "Start Knowledge Check Quiz",
                                onClick = onStartQuiz,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("edu_start_lesson_quiz_btn")
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onMarkComplete(!(progress?.completed == true)) }
                                .testTag("edu_mark_lesson_complete_btn"),
                            color = if (progress?.completed == true) palette.emerald.copy(alpha = 0.2f) else palette.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = if (progress?.completed == true) palette.emerald else palette.textSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (progress?.completed == true) "Lesson Completed (Tap to Unmark)" else "Mark Lesson Completed",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (progress?.completed == true) palette.emerald else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    inspectingWord?.let { word ->
        val wp = arabicWordProgressMap[word.id]
        ArabicDictionaryEntryDialog(
            entry = word,
            isBookmarked = wp?.bookmarked == true,
            isMastered = wp?.mastered == true,
            speakingItemId = speakingItemId,
            onSpeakArabic = onSpeakArabic,
            onToggleBookmark = { onToggleArabicWordBookmark(word.id) },
            onToggleMastered = { onToggleArabicWordMastered(word.id, !(wp?.mastered == true)) },
            onDismiss = { inspectingWord = null }
        )
    }
}

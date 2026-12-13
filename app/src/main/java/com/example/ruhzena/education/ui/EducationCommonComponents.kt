package com.example.ruhzena.education.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.SlowMotionVideo
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.education.model.ArabicDictionaryEntry
import com.example.ruhzena.education.model.LessonDiagramType
import com.example.ruhzena.education.model.LessonTable
import com.example.ruhzena.education.model.SourceType
import com.example.ruhzena.education.model.VerifiedSource
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.LocalRuhZenaPalette
import com.example.ui.theme.RuhZenaGlassPalette

internal val RuhZenaGlassPalette.emerald: Color get() = accentPrimary
internal val RuhZenaGlassPalette.teal: Color get() = sky
internal val RuhZenaGlassPalette.glassBg: Color get() = cardBg
internal val RuhZenaGlassPalette.glassBorder: Color get() = borderNeutral
internal val RuhZenaGlassPalette.surfaceVariant: Color get() = elevatedSurfaceBg

/**
 * Reusable Normal + Slow Arabic Audio Pill Bar used across lessons, Arabic stages, writing, and dictionary.
 */
@Composable
fun ArabicAudioControlRow(
    itemId: String,
    arabicText: String,
    fallbackPronunciation: String,
    speakingItemId: String?,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    showSlowButton: Boolean = false
) {
    val palette = LocalRuhZenaPalette.current
    val normalId = "${itemId}_norm"
    val slowId = "${itemId}_slow"
    val isNormalPlaying = speakingItemId == normalId
    val isSlowPlaying = speakingItemId == slowId

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable { onSpeakArabic(normalId, arabicText, fallbackPronunciation, false) }
                .testTag("audio_normal_$itemId"),
            color = if (isNormalPlaying) palette.emerald else palette.emerald.copy(alpha = 0.16f),
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isNormalPlaying) Icons.Filled.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "Listen Arabic",
                    tint = if (isNormalPlaying) Color.White else palette.emerald,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = if (isNormalPlaying) "Stop" else "Listen",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isNormalPlaying) Color.White else palette.emerald
                )
            }
        }

        if (showSlowButton) {
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onSpeakArabic(slowId, arabicText, fallbackPronunciation, true) }
                    .testTag("audio_slow_$itemId"),
                color = if (isSlowPlaying) palette.gold else palette.gold.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isSlowPlaying) Icons.Filled.StopCircle else Icons.Filled.SlowMotionVideo,
                        contentDescription = "Listen slowly",
                        tint = if (isSlowPlaying) Color(0xFF1A1404) else palette.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isSlowPlaying) "Stop" else "Slow",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isSlowPlaying) Color(0xFF1A1404) else palette.gold
                    )
                }
            }
        }
    }
}

/**
 * Reusable localized TTS Listen / Stop pill used across Education Home, Learn, Lessons, Quizzes,
 * Prophet Biographies, Sourced Q&A, Glossary, and Flashcards.
 */
@Composable
fun EducationTtsListenChip(
    itemId: String,
    textToRead: String,
    speakingItemId: String?,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    label: String = "Listen",
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val isPlaying = speakingItemId == itemId
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .clickable { onSpeakLocalized(itemId, textToRead) }
            .testTag("edu_tts_$itemId"),
        color = if (isPlaying) palette.emerald else palette.emerald.copy(alpha = 0.16f),
        shape = RoundedCornerShape(50)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Filled.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                contentDescription = if (isPlaying) "Stop listening" else label,
                tint = if (isPlaying) Color.White else palette.emerald,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = if (isPlaying) "Stop" else label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (isPlaying) Color.White else palette.emerald
            )
        }
    }
}

/**
 * Renders structured educational visual diagrams inside lessons (Five Pillars, Six Articles, Wudu flow,
 * Salah cycle, Zakat flow, Seerah timeline, Fiqh Usul hierarchy).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonVisualDiagramCard(
    diagramType: LessonDiagramType,
    modifier: Modifier = Modifier
) {
    if (diagramType == LessonDiagramType.NONE) return
    val palette = LocalRuhZenaPalette.current

    val (title, steps) = when (diagramType) {
        LessonDiagramType.FIVE_PILLARS -> "Visual Map: The Five Pillars of Islam" to listOf(
            "1. Shahadah" to "Testimony of Faith",
            "2. Salah" to "5 Daily Prayers",
            "3. Zakat" to "2.5% Obligatory Alms",
            "4. Sawm" to "Fasting Ramadan",
            "5. Hajj" to "Pilgrimage if Able"
        )
        LessonDiagramType.SIX_ARTICLES -> "Visual Map: Six Articles of Iman" to listOf(
            "1. Allah" to "One Creator",
            "2. Angels" to "Created of Light",
            "3. Books" to "Divine Scriptures",
            "4. Messengers" to "Adam to Muhammad ﷺ",
            "5. Last Day" to "Resurrection & Justice",
            "6. Al-Qadar" to "Divine Decree"
        )
        LessonDiagramType.WUDU_STEPS -> "Visual Flow: Prophetic Wudu Sequence" to listOf(
            "Niyyah & Bismillah" to "Heart intention",
            "Hands & Mouth/Nose" to "3x Sunnah",
            "Full Face" to "Fard (3x)",
            "Arms to Elbows" to "Fard (3x)",
            "Wipe Head & Ears" to "Fard (1x)",
            "Feet to Ankles" to "Fard incl. heels"
        )
        LessonDiagramType.SALAH_CYCLE -> "Visual Cycle: One Complete Rak'ah" to listOf(
            "Qiyam" to "Stand + Al-Fatihah",
            "Ruku'" to "Bow calmly",
            "I'tidal" to "Stand upright",
            "Sujud #1" to "7 bones on floor",
            "Jalsah" to "Calm sitting",
            "Sujud #2" to "Second prostration"
        )
        LessonDiagramType.ZAKAT_FLOW -> "Visual Check: Zakat Eligibility Flow" to listOf(
            "Step 1: Net Assets" to "Cash, gold, silver, trade",
            "Step 2: Nisab" to "Above 85g gold / 595g silver",
            "Step 3: Hawl" to "Held 1 lunar year",
            "Step 4: Rate" to "Give 2.5%",
            "Step 5: Recipients" to "8 categories (9:60)"
        )
        LessonDiagramType.SEERAH_TIMELINE -> "Chronological Seerah Milestones" to listOf(
            "~570 CE" to "Birth in Makkah",
            "610 CE" to "Cave Hira (Iqra)",
            "622 CE / 1 AH" to "Hijrah to Madinah",
            "6 AH" to "Hudaybiyyah Peace",
            "8 AH" to "Conquest of Makkah",
            "10 AH" to "Farewell Sermon"
        )
        LessonDiagramType.FIQH_USUL_TREE -> "Hierarchy of Primary Usul al-Fiqh Sources" to listOf(
            "1. Al-Quran" to "Primary Revelation",
            "2. As-Sunnah" to "Authentic Prophetic Guidance",
            "3. Al-Ijma'" to "Scholarly Consensus",
            "4. Al-Qiyas" to "Sound Legal Analogy"
        )
        LessonDiagramType.ARABIC_SENTENCE_STRUCTURE -> "Arabic Sentence Structures" to listOf(
            "Nominal (Ismiyyah)" to "Mubtada + Khabar",
            "Verbal (Fi'liyyah)" to "Verb + Doer + Object"
        )
        LessonDiagramType.NONE -> "" to emptyList()
    }

    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.gold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                steps.forEachIndexed { idx, (head, sub) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        palette.emerald.copy(alpha = 0.18f),
                                        palette.teal.copy(alpha = 0.12f)
                                    )
                                )
                            )
                            .border(1.dp, palette.emerald.copy(alpha = 0.32f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 11.dp, vertical = 8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = head,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = sub,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    if (idx < steps.lastIndex && (diagramType == LessonDiagramType.WUDU_STEPS ||
                            diagramType == LessonDiagramType.SALAH_CYCLE ||
                            diagramType == LessonDiagramType.ZAKAT_FLOW ||
                            diagramType == LessonDiagramType.SEERAH_TIMELINE)
                    ) {
                        Text(
                            text = "→",
                            color = palette.gold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.align(Alignment.CenterVertically)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LessonComparisonTableCard(
    table: LessonTable,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = table.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = palette.gold
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, palette.glassBorder, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.emerald.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    table.headers.forEach { header ->
                        Text(
                            text = header,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                table.rows.forEachIndexed { idx, row ->
                    if (idx > 0) {
                        HorizontalDivider(color = palette.glassBorder.copy(alpha = 0.5f))
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEachIndexed { colIdx, cell ->
                            Text(
                                text = cell,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = if (colIdx == 0) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (colIdx == 0) palette.textPrimary else palette.textSecondary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VerifiedSourcesCard(
    sources: List<VerifiedSource>,
    onOpenUrl: (String) -> Unit,
    onOpenQuranReference: (surah: Int, ayah: Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    if (sources.isEmpty()) return
    val palette = LocalRuhZenaPalette.current
    GlassCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = "Verified Sources",
                    tint = palette.emerald,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Verified Sources & References",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
            }
            sources.forEach { src ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceVariant.copy(alpha = 0.45f))
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = src.title,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = when (src.type) {
                                SourceType.QURAN -> palette.emerald.copy(alpha = 0.2f)
                                SourceType.HADITH -> palette.gold.copy(alpha = 0.2f)
                                else -> palette.teal.copy(alpha = 0.2f)
                            },
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = src.hadithGrade?.let { "${src.type.badgeLabel} • $it" } ?: src.type.badgeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = "${src.collectionOrAuthor} — ${src.reference}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        if (src.quranSurah != null) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onOpenQuranReference(src.quranSurah, src.quranAyah) },
                                color = palette.emerald.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = "Open in RuhZena Quran",
                                        tint = palette.emerald,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Open in Quran Reader",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.emerald
                                    )
                                }
                            }
                        }
                        if (src.url.isNotBlank()) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onOpenUrl(src.url) },
                                color = palette.gold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = "Verify reference online",
                                        tint = palette.gold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Verify Reference",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.gold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Interactive Arabic Dictionary Entry Detail Dialog — opened whenever a user taps
 * a linked Arabic word inside any lesson OR taps a dictionary card.
 */
@Composable
fun ArabicDictionaryEntryDialog(
    entry: ArabicDictionaryEntry,
    isBookmarked: Boolean,
    isMastered: Boolean,
    speakingItemId: String?,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackPronunciation: String, slow: Boolean) -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleMastered: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    Dialog(onDismissRequest = onDismiss) {
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = palette.emerald.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${entry.category} • ${entry.wordType}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.emerald,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Row {
                        IconButton(onClick = onToggleBookmark) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = "Bookmark word",
                                tint = if (isBookmarked) palette.gold else palette.textSecondary
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = palette.textSecondary)
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = entry.arabic,
                        fontFamily = ArabicFontFamily,
                        fontSize = 36.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        style = MaterialTheme.typography.headlineLarge.copy(textDirection = TextDirection.Rtl)
                    )
                    Text(
                        text = entry.transliteration,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.gold,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = entry.english,
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    ArabicAudioControlRow(
                        itemId = "dict_${entry.id}",
                        arabicText = entry.arabic,
                        fallbackPronunciation = entry.transliteration,
                        speakingItemId = speakingItemId,
                        onSpeakArabic = onSpeakArabic
                    )
                }

                HorizontalDivider(color = palette.glassBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (entry.root != null) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("3-Letter Root", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            Text(entry.root, fontFamily = ArabicFontFamily, fontSize = 18.sp, color = palette.emerald, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (entry.plural != null) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Plural Form", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                            Text(entry.plural, fontFamily = ArabicFontFamily, fontSize = 18.sp, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (entry.relatedWords.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Related Words", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        Text(
                            text = entry.relatedWords.joinToString("  •  "),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceVariant.copy(alpha = 0.45f))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Example Sentence", style = MaterialTheme.typography.labelSmall, color = palette.gold, fontWeight = FontWeight.Bold)
                    Text(
                        text = entry.exampleArabic,
                        fontFamily = ArabicFontFamily,
                        fontSize = 20.sp,
                        color = palette.textPrimary,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    Text(entry.exampleTransliteration, style = MaterialTheme.typography.bodySmall, color = palette.gold)
                    Text(entry.exampleEnglish, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    ArabicAudioControlRow(
                        itemId = "dict_ex_${entry.id}",
                        arabicText = entry.exampleArabic,
                        fallbackPronunciation = entry.exampleTransliteration,
                        speakingItemId = speakingItemId,
                        onSpeakArabic = onSpeakArabic
                    )
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onToggleMastered() },
                    color = if (isMastered) palette.emerald.copy(alpha = 0.2f) else palette.surfaceVariant.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Mark mastered",
                            tint = if (isMastered) palette.emerald else palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isMastered) "Word Mastered (Tap to Unmark)" else "Mark Word as Mastered",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isMastered) palette.emerald else palette.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MiniProgressRing(
    progress: Float,
    centerLabel: String,
    modifier: Modifier = Modifier.size(62.dp)
) {
    val palette = LocalRuhZenaPalette.current
    val clamped = progress.coerceIn(0f, 1f)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = 6.dp.toPx()
            drawArc(
                color = palette.glassBorder,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = StrokeCap.Round)
            )
            drawArc(
                brush = Brush.sweepGradient(listOf(palette.emerald, palette.gold, palette.emerald)),
                startAngle = -90f,
                sweepAngle = 360f * clamped,
                useCenter = false,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }
        Text(
            text = centerLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Clip
        )
    }
}

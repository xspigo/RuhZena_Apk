package com.example.ruhzena.education.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.engine.EducationDashboardSummary
import com.example.ruhzena.education.engine.EducationProgressionEngine
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.EducationMode
import com.example.ruhzena.education.model.EducationTab
import com.example.ruhzena.education.model.LibraryCategory
import com.example.ui.theme.LocalRuhZenaPalette

@Composable
fun EducationHomeTab(
    userName: String,
    activeMode: EducationMode,
    summary: EducationDashboardSummary,
    speakingItemId: String?,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    onSelectMode: (EducationMode) -> Unit,
    onOpenLesson: (EduLesson) -> Unit,
    onNavigateTab: (EducationTab) -> Unit,
    onOpenCategory: (LibraryCategory) -> Unit,
    onOpenPrayerCoach: () -> Unit,
    onRecordDailyChallengeAnswer: (correct: Boolean, topicTag: String) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val dailyChallenge = remember { EducationProgressionEngine.dailyChallengeForToday() }
    var selectedChallengeOption by remember(dailyChallenge.id) { mutableIntStateOf(-1) }
    var challengeSubmitted by remember(dailyChallenge.id) { mutableStateOf(false) }

    val greetingName = userName.trim().ifBlank { "Seeker of Knowledge" }
    val goalProgress = (summary.minutesStudiedToday.toFloat() / summary.dailyGoalMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_home_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Welcome Banner + Daily Goal Progress
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(
                                palette.emerald.copy(alpha = 0.24f),
                                palette.teal.copy(alpha = 0.16f),
                                palette.gold.copy(alpha = 0.12f)
                            )
                        )
                    )
                    .border(1.dp, palette.emerald.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "As-Salamu Alaykum, $greetingName",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Level ${summary.currentLevelNumber}: ${summary.currentLevelTitle}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.gold,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Surface(
                                color = palette.emerald.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("edu_offline_ready_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.OfflinePin,
                                        contentDescription = "Available offline",
                                        tint = palette.emerald,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Offline Ready",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.emerald
                                    )
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Surface(
                                color = palette.emerald.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = palette.gold, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = "${summary.currentStreakDays}d streak",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Text(
                                text = "Today: ${summary.minutesStudiedToday}/${summary.dailyGoalMinutes} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    MiniProgressRing(
                        progress = goalProgress,
                        centerLabel = "${(goalProgress * 100).toInt()}%"
                    )
                }
            }
        }

        // 2. Continue Learning Hero Card
        summary.continueLesson?.let { continueLesson ->
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "CONTINUE LEARNING",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.emerald
                                )
                                Text(
                                    text = "${summary.continueLessonPercent}% done • ${continueLesson.estimatedMinutes} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                            EducationTtsListenChip(
                                itemId = "edu_home_continue_${continueLesson.id}",
                                textToRead = "${continueLesson.title}. ${continueLesson.subtitle}. ${continueLesson.introduction}",
                                speakingItemId = speakingItemId,
                                onSpeakLocalized = onSpeakLocalized
                            )
                        }
                        Text(
                            text = continueLesson.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = continueLesson.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        LinearProgressIndicator(
                            progress = { (summary.continueLessonPercent / 100f).coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
                            color = palette.emerald,
                            trackColor = palette.glassBorder
                        )
                        EmeraldActionButton(
                            text = "Continue Lesson",
                            onClick = { onOpenLesson(continueLesson) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("edu_continue_lesson_btn")
                        )
                    }
                }
            }
        }

        // 3. Learning Mode Selection Cards (Beginner vs Experienced)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Learning Path",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ModeSelectionTile(
                        title = "Beginner Mode",
                        subtitle = "Guided 9-level curriculum with quizzes & exams (80% pass)",
                        icon = Icons.Filled.School,
                        isSelected = activeMode == EducationMode.BEGINNER,
                        accent = palette.emerald,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edu_home_mode_beginner"),
                        onClick = {
                            onSelectMode(EducationMode.BEGINNER)
                            onNavigateTab(EducationTab.LEARN)
                        }
                    )
                    ModeSelectionTile(
                        title = "Experienced Mode",
                        subtitle = "Open 18-category knowledge library & free reference study",
                        icon = Icons.AutoMirrored.Filled.LibraryBooks,
                        isSelected = activeMode == EducationMode.EXPERIENCED,
                        accent = palette.gold,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("edu_home_mode_experienced"),
                        onClick = {
                            onSelectMode(EducationMode.EXPERIENCED)
                            onNavigateTab(EducationTab.LIBRARY)
                        }
                    )
                }
            }
        }

        // 4. Learning Progress Overview Card
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateTab(EducationTab.PROGRESS) }
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Learning Progress Overview",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Details →",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.emerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ProgressStatBox("Overall", "${summary.overallCompletionPercent}%", Modifier.weight(1f))
                        ProgressStatBox("Lessons", "${summary.completedLessonsCount}/${summary.totalBeginnerLessonsCount}", Modifier.weight(1f))
                        ProgressStatBox("Exams", "${summary.examsPassedCount} passed", Modifier.weight(1f))
                        ProgressStatBox("Streak", "${summary.currentStreakDays}d", Modifier.weight(1f))
                    }
                }
            }
        }

        // 5. Daily Learning Card + Interactive Daily Knowledge Challenge
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Daily Knowledge Challenge",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.gold
                            )
                        }
                        val challengeSpeech = remember(dailyChallenge.id, challengeSubmitted) {
                            buildString {
                                append(dailyChallenge.prompt).append(". ")
                                dailyChallenge.options.forEachIndexed { i, opt ->
                                    append("Option ").append(('A' + i)).append(": ").append(opt).append(". ")
                                }
                                if (challengeSubmitted) {
                                    append("Explanation: ").append(dailyChallenge.explanation)
                                }
                            }
                        }
                        EducationTtsListenChip(
                            itemId = "edu_daily_challenge_${dailyChallenge.id}",
                            textToRead = challengeSpeech,
                            speakingItemId = speakingItemId,
                            onSpeakLocalized = onSpeakLocalized
                        )
                    }
                    Text(
                        text = dailyChallenge.prompt,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary
                    )
                    dailyChallenge.options.forEachIndexed { idx, opt ->
                        val isChosen = selectedChallengeOption == idx
                        val isRight = idx == dailyChallenge.correctOptionIndex
                        val bg = when {
                            !challengeSubmitted && isChosen -> palette.emerald.copy(alpha = 0.22f)
                            challengeSubmitted && isRight -> palette.emerald.copy(alpha = 0.25f)
                            challengeSubmitted && isChosen && !isRight -> Color(0xFFDC2626).copy(alpha = 0.22f)
                            else -> palette.surfaceVariant.copy(alpha = 0.45f)
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(bg)
                                .border(
                                    1.dp,
                                    if (isChosen) palette.emerald else palette.glassBorder,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable(enabled = !challengeSubmitted) {
                                    selectedChallengeOption = idx
                                    challengeSubmitted = true
                                    onRecordDailyChallengeAnswer(idx == dailyChallenge.correctOptionIndex, dailyChallenge.topicTag)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = opt,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            if (challengeSubmitted && isRight) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = "Correct", tint = palette.emerald, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                    if (challengeSubmitted) {
                        Text(
                            text = "${dailyChallenge.explanation} (${dailyChallenge.sourceRef})",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.emerald,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 6. Explore Subjects Quick Grid (including Visual Prayer Coach & Arabic Academy)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Explore Subjects",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "All 18 Categories →",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.emerald,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onNavigateTab(EducationTab.LIBRARY) }
                    )
                }

                val featured = remember {
                    listOf(
                        EducationCatalog.all18LibraryCategories[0], // Foundations
                        EducationCatalog.all18LibraryCategories[2], // Purification & Salah
                        EducationCatalog.all18LibraryCategories[6], // Arabic Academy
                        EducationCatalog.all18LibraryCategories[8], // 25 Prophets
                        EducationCatalog.all18LibraryCategories[9], // Seerah
                        EducationCatalog.all18LibraryCategories[13] // Fiqh
                    )
                }
                featured.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEach { cat ->
                            GlassCard(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenCategory(cat) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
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
                    }
                }

                // Quick Visual Prayer & Wudu Coach Shortcut
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onOpenPrayerCoach() }
                        .testTag("edu_home_prayer_coach_btn"),
                    color = palette.teal.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Interactive Visual Wudu & Salah Coach",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Step-by-step posture illustrations & Arabic audio",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open Coach", tint = palette.teal)
                    }
                }
            }
        }

        // 7. Recommended & Recently Studied Lessons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (summary.recentlyStudiedLessons.isNotEmpty()) "Recently Studied" else "Recommended to Start",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary
                )
                val list = summary.recentlyStudiedLessons.ifEmpty { EducationCatalog.beginnerCurriculumLessons.take(4) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(list, key = { it.id }) { lesson ->
                        GlassCard(
                            modifier = Modifier
                                .width(230.dp)
                                .clickable { onOpenLesson(lesson) }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (lesson.levelNumber > 0) "Level ${lesson.levelNumber} • ${lesson.estimatedMinutes}m" else "${lesson.subject} • ${lesson.estimatedMinutes}m",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.gold,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = lesson.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSelectionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) accent.copy(alpha = 0.18f) else palette.glassBg)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) accent else palette.glassBorder,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
            }
            if (isSelected) {
                Text("ACTIVE", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            }
        }
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary, maxLines = 3, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ProgressStatBox(label: String, value: String, modifier: Modifier = Modifier) {
    val palette = LocalRuhZenaPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceVariant.copy(alpha = 0.45f))
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary, maxLines = 1)
    }
}

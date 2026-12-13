package com.example.ruhzena.education.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.engine.EducationDashboardSummary
import com.example.ruhzena.education.engine.EducationProgressionEngine
import com.example.ruhzena.education.engine.LevelProgressSnapshot
import com.example.ruhzena.education.model.EarnedCertificate
import com.example.ruhzena.education.model.EduLevel
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.EducationMode
import com.example.ruhzena.education.model.EducationTab
import com.example.ruhzena.education.model.UnlockState
import com.example.ui.theme.LocalRuhZenaPalette

@Composable
fun EducationLearnTab(
    activeMode: EducationMode,
    passingThreshold: Int,
    levelSnapshots: List<LevelProgressSnapshot>,
    lessonProgressMap: Map<String, EducationLessonProgressEntity>,
    summary: EducationDashboardSummary,
    speakingItemId: String?,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    onOpenLesson: (EduLesson) -> Unit,
    onStartLevelExam: (EduLevel) -> Unit,
    onNavigateTab: (EducationTab) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val expandedLevels = remember {
        mutableStateMapOf<Int, Boolean>().apply {
            val activeLevel = levelSnapshots.firstOrNull { it.unlockState == UnlockState.CURRENT }?.level?.levelNumber ?: 1
            put(activeLevel, true)
        }
    }
    var inspectingCert by remember { mutableStateOf<EarnedCertificate?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_learn_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header & Mode Notice
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "9-Level Structured Curriculum",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Surface(
                            color = if (activeMode == EducationMode.BEGINNER) palette.emerald.copy(alpha = 0.2f) else palette.gold.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (activeMode == EducationMode.BEGINNER) "Beginner Path" else "Open Access",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (activeMode == EducationMode.BEGINNER) palette.emerald else palette.gold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(
                        text = if (activeMode == EducationMode.BEGINNER) {
                            "Complete each level's lessons and pass the Level Exam ($passingThreshold%+ required, unlimited retries) to unlock the next level."
                        } else {
                            "Experienced Mode active: all 9 levels and exams are freely open while tracking your completion & certificates."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                }
            }
        }

        // Weak-Topic Revision Banner (if any missed exam topics exist)
        if (summary.weakTopics.isNotEmpty()) {
            item {
                val topWeak = summary.weakTopics.first()
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            topWeak.recommendedLessonId?.let { EducationCatalog.findLessonById(it) }?.let(onOpenLesson)
                        },
                    color = palette.gold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .border(1.dp, palette.gold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = palette.gold, modifier = Modifier.size(22.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Recommended Revision: ${topWeak.displayLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = topWeak.recommendedLessonTitle?.let { "Tap to review: $it" } ?: "Review this topic before retaking your exam",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Adaptive Personal Study Plan Card
        if (summary.adaptiveDailyPlan.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Filled.Schedule, contentDescription = null, tint = palette.emerald, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Today's ${summary.dailyGoalMinutes}-Minute Study Plan",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.emerald
                            )
                        }
                        summary.adaptiveDailyPlan.forEach { step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable {
                                        val lesson = step.targetLessonId?.let { EducationCatalog.findLessonById(it) }
                                        if (lesson != null) onOpenLesson(lesson) else onNavigateTab(step.targetTab)
                                    }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                    Text(step.subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                }
                                Text("${step.estimatedMinutes}m", style = MaterialTheme.typography.labelSmall, color = palette.gold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Visual 9-Level Curriculum Map
        items(levelSnapshots, key = { it.level.levelNumber }) { snap ->
            val level = snap.level
            val isExpanded = expandedLevels[level.levelNumber] == true
            val isLocked = activeMode == EducationMode.BEGINNER && (snap.unlockState == UnlockState.LOCKED || snap.unlockState == UnlockState.UPCOMING)
            val stateColor = when (snap.unlockState) {
                UnlockState.COMPLETED -> palette.emerald
                UnlockState.CURRENT -> palette.gold
                UnlockState.UPCOMING -> palette.teal
                UnlockState.LOCKED -> palette.textSecondary
            }
            val stateLabel = when (snap.unlockState) {
                UnlockState.COMPLETED -> "Completed"
                UnlockState.CURRENT -> "Current"
                UnlockState.UPCOMING -> "Upcoming"
                UnlockState.LOCKED -> "Locked"
            }

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edu_level_card_${level.levelNumber}")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedLevels[level.levelNumber] = !isExpanded },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Level Number Node
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(stateColor.copy(alpha = 0.18f))
                                .border(1.5.dp, stateColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                snap.unlockState == UnlockState.COMPLETED ->
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = palette.emerald, modifier = Modifier.size(22.dp))
                                isLocked ->
                                    Icon(Icons.Filled.Lock, contentDescription = "Locked", tint = palette.textSecondary, modifier = Modifier.size(18.dp))
                                else ->
                                    Text("${level.levelNumber}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = stateColor)
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Level ${level.levelNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = stateColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "• $stateLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                            Text(
                                text = level.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "${snap.completedLessons}/${snap.totalLessons} lessons" +
                                    (snap.bestLevelExamScore?.let { " • Best Exam: $it%" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }

                        Icon(
                            imageVector = if (isExpanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                            contentDescription = "Expand Level",
                            tint = palette.textSecondary
                        )
                    }

                    LinearProgressIndicator(
                        progress = { (snap.completedLessons.toFloat() / snap.totalLessons.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = stateColor,
                        trackColor = palette.glassBorder
                    )

                    AnimatedVisibility(visible = isExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = level.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                                )
                                EducationTtsListenChip(
                                    itemId = "edu_level_overview_${level.levelNumber}",
                                    textToRead = "Level ${level.levelNumber}: ${level.title}. ${level.summary}",
                                    speakingItemId = speakingItemId,
                                    onSpeakLocalized = onSpeakLocalized
                                )
                            }

                            level.modules.forEach { module ->
                                val lessons = module.lessonIds.mapNotNull { EducationCatalog.findLessonById(it) }
                                lessons.forEachIndexed { idx, lesson ->
                                    val prog = lessonProgressMap[lesson.id]
                                    val unlocked = EducationProgressionEngine.isLessonUnlocked(
                                        lessonId = lesson.id,
                                        mode = activeMode,
                                        levelSnapshots = levelSnapshots,
                                        lessonProgress = lessonProgressMap
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (prog?.completed == true) palette.emerald.copy(alpha = 0.12f)
                                                else palette.surfaceVariant.copy(alpha = 0.45f)
                                            )
                                            .clickable(enabled = unlocked) { onOpenLesson(lesson) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                            .testTag("edu_lesson_row_${lesson.id}"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                prog?.completed == true -> Icons.Filled.CheckCircle
                                                !unlocked -> Icons.Filled.Lock
                                                else -> Icons.Filled.PlayCircle
                                            },
                                            contentDescription = null,
                                            tint = when {
                                                prog?.completed == true -> palette.emerald
                                                !unlocked -> palette.textSecondary
                                                else -> palette.gold
                                            },
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${idx + 1}. ${lesson.title}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (unlocked) palette.textPrimary else palette.textSecondary
                                            )
                                            Text(
                                                text = "${lesson.estimatedMinutes} min • ${lesson.difficulty.label}" +
                                                    if ((prog?.quizBestScore ?: 0) > 0) " • Quiz: ${prog?.quizBestScore}%" else "",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                        if (prog?.bookmarked == true) {
                                            Icon(Icons.Filled.Bookmark, contentDescription = "Saved", tint = palette.gold, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = palette.glassBorder.copy(alpha = 0.6f))

                            // Level Exam Card
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.gold.copy(alpha = 0.12f))
                                    .border(1.dp, palette.gold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isLocked && snap.levelExamReady) { onStartLevelExam(level) }
                                    .padding(12.dp)
                                    .testTag("edu_level_exam_btn_${level.levelNumber}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = if (snap.levelExamPassed) Icons.Filled.EmojiEvents else Icons.AutoMirrored.Filled.Assignment,
                                    contentDescription = "Level Exam",
                                    tint = if (snap.levelExamPassed) palette.emerald else palette.gold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Level ${level.levelNumber} Examination",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = palette.textPrimary
                                    )
                                    Text(
                                        text = when {
                                            snap.levelExamPassed -> "Passed (${snap.bestLevelExamScore}%) • Tap to retake anytime"
                                            isLocked -> "Pass Level ${level.levelNumber - 1} Exam ($passingThreshold%+) to unlock"
                                            !snap.levelExamReady -> "Complete all ${snap.totalLessons} lessons above to unlock exam"
                                            else -> "Ready! Score $passingThreshold%+ to unlock Level ${level.levelNumber + 1}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                                if (snap.levelExamPassed) {
                                    val cert = summary.certificates.firstOrNull { it.levelNumber == level.levelNumber }
                                    if (cert != null) {
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .clickable { inspectingCert = cert },
                                            color = palette.emerald.copy(alpha = 0.2f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = "Certificate",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.emerald,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
    }

    inspectingCert?.let { cert ->
        Dialog(onDismissRequest = { inspectingCert = null }) {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.gold, modifier = Modifier.size(44.dp))
                    Text("Completion Achievement", style = MaterialTheme.typography.labelMedium, color = palette.gold, fontWeight = FontWeight.Bold)
                    Text(cert.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    Text("Best Examination Score: ${cert.scorePercent}%", style = MaterialTheme.typography.bodyMedium, color = palette.emerald, fontWeight = FontWeight.SemiBold)
                    HorizontalDivider(color = palette.glassBorder)
                    Text(
                        text = cert.disclaimer,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    EmeraldActionButton(
                        text = "Close",
                        onClick = { inspectingCert = null },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

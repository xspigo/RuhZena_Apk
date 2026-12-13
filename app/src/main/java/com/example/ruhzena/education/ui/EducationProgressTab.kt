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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.data.local.EducationExamAttemptEntity
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.data.local.EducationStudyActivityEntity
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.engine.EducationDashboardSummary
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.EducationMode
import com.example.ui.theme.LocalRuhZenaPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun EducationProgressTab(
    prefs: UserPreferences,
    activeMode: EducationMode,
    summary: EducationDashboardSummary,
    lessonProgressList: List<EducationLessonProgressEntity>,
    examAttempts: List<EducationExamAttemptEntity>,
    studyActivities: List<EducationStudyActivityEntity>,
    onSwitchMode: (EducationMode) -> Unit,
    onUpdateDailyGoal: (Int) -> Unit,
    onUpdatePassingThreshold: (Int) -> Unit,
    onUpdateTextScale: (Float) -> Unit,
    onToggleLessonReminders: (Boolean) -> Unit,
    onUpdateReminderSchedule: (hour: Int, minute: Int) -> Unit,
    onOpenLesson: (EduLesson) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val activityByDate = remember(studyActivities) { studyActivities.associateBy { it.dateKey } }
    val last28Days = remember {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        (27 downTo 0).map { ago ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -ago)
            sdf.format(cal.time)
        }
    }
    val savedLessons = remember(lessonProgressList) {
        lessonProgressList.filter { it.bookmarked || it.offlineSaved || it.personalNote.isNotBlank() }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_progress_tab"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Personal Dashboard Ring & KPI Summary
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MiniProgressRing(
                        progress = summary.overallCompletionPercent / 100f,
                        centerLabel = "${summary.overallCompletionPercent}%",
                        modifier = Modifier.size(76.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Level ${summary.currentLevelNumber}: ${summary.currentLevelTitle}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "${summary.completedLessonsCount}/${summary.totalBeginnerLessonsCount} curriculum lessons • ${summary.examsPassedCount} exams passed",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = palette.gold, modifier = Modifier.size(16.dp))
                            Text(
                                text = "${summary.currentStreakDays}-day streak • Avg exam score: ${summary.averageExamScore}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.emerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // 2. 28-Day Study Activity Calendar
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("28-Day Study Activity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text("Today: ${summary.minutesStudiedToday} min", style = MaterialTheme.typography.labelSmall, color = palette.emerald, fontWeight = FontWeight.Bold)
                    }
                    last28Days.chunked(7).forEach { week ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            week.forEach { dateKey ->
                                val mins = activityByDate[dateKey]?.minutesStudied ?: 0
                                val cellColor = when {
                                    mins >= prefs.educationDailyGoalMinutes -> palette.emerald
                                    mins >= 5 -> palette.emerald.copy(alpha = 0.55f)
                                    mins > 0 -> palette.emerald.copy(alpha = 0.28f)
                                    else -> palette.surfaceVariant.copy(alpha = 0.45f)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(22.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(cellColor)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Earned Completion Certificates (with honest non-authority note)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                        Text("Completion Achievements (${summary.certificates.size}/9)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }
                    if (summary.certificates.isEmpty()) {
                        Text(
                            text = "Pass any Level Exam (${prefs.educationPassingThreshold}%+) to earn its completion achievement badge.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    } else {
                        summary.certificates.forEach { cert ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.gold.copy(alpha = 0.14f))
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(cert.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.weight(1f))
                                Text("${cert.scorePercent}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = palette.emerald)
                            }
                        }
                        Text(
                            text = "Note: Achievements recognize personal study completion within RuhZena and do not confer religious authority or scholarly certification.",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        // 4. Weak Topics & Targeted Revision
        if (summary.weakTopics.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                            Text("Topics to Review", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.gold)
                        }
                        summary.weakTopics.forEach { w ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceVariant.copy(alpha = 0.45f))
                                    .clickable {
                                        w.recommendedLessonId?.let { EducationCatalog.findLessonById(it) }?.let(onOpenLesson)
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.displayLabel, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                    w.recommendedLessonTitle?.let { Text("Review: $it", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary) }
                                }
                                Text("Revise →", style = MaterialTheme.typography.labelSmall, color = palette.emerald, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // 5. Bookmarks, Offline Saved & Personal Notes
        if (savedLessons.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.Bookmark, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                            Text("Saved Lessons & Personal Notes (${savedLessons.size})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        }
                        savedLessons.take(8).forEach { prog ->
                            val lesson = EducationCatalog.findLessonById(prog.lessonId) ?: return@forEach
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surfaceVariant.copy(alpha = 0.45f))
                                    .clickable { onOpenLesson(lesson) }
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(lesson.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                if (prog.personalNote.isNotBlank()) {
                                    Text("Note: ${prog.personalNote}", style = MaterialTheme.typography.labelSmall, color = palette.gold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Recent Exam Results History
        if (examAttempts.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Recent Quiz & Exam History", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        examAttempts.take(6).forEach { att ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(att.examId.replace('_', ' ').replaceFirstChar { it.uppercaseChar() }, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                    Text("${att.correctCount}/${att.totalQuestions} correct • ${att.examType}", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                                }
                                Text(
                                    text = "${att.scorePercent}% ${if (att.passed) "✓" else "Retry"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (att.passed) palette.emerald else Color(0xFFF59E0B)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 7. Education Settings (Lossless Mode Switch, Daily Goal, Pass Threshold, Reading Scale, Reminders)
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edu_settings_card")
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = palette.emerald, modifier = Modifier.size(18.dp))
                        Text("Education Settings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                    }

                    // Lossless Mode Switcher
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Learning Mode (Switching Preserves All Progress)", style = MaterialTheme.typography.labelMedium, color = palette.textSecondary)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(EducationMode.BEGINNER to "Beginner Mode", EducationMode.EXPERIENCED to "Experienced Mode").forEach { (m, label) ->
                                val sel = activeMode == m
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSwitchMode(m) }
                                        .testTag("edu_settings_mode_${m.name.lowercase()}"),
                                    color = if (sel) palette.emerald else palette.surfaceVariant.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (sel) Color.White else palette.textPrimary)
                                    }
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = palette.glassBorder)

                    // Daily Study Goal Duration (drives Adaptive Study Plan!)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Daily Learning Goal: ${prefs.educationDailyGoalMinutes} minutes/day", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(10, 15, 30, 45).forEach { min ->
                                val sel = prefs.educationDailyGoalMinutes == min
                                Surface(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { onUpdateDailyGoal(min) },
                                    color = if (sel) palette.gold.copy(alpha = 0.25f) else palette.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("${min}m", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (sel) palette.gold else palette.textPrimary)
                                    }
                                }
                            }
                        }
                    }

                    // Configurable Exam Pass Threshold
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Exam Passing Score Threshold: ${prefs.educationPassingThreshold}%", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(70, 80, 85, 90).forEach { pct ->
                                val sel = prefs.educationPassingThreshold == pct
                                Surface(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { onUpdatePassingThreshold(pct) },
                                    color = if (sel) palette.emerald.copy(alpha = 0.25f) else palette.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text("$pct%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = if (sel) palette.emerald else palette.textPrimary)
                                    }
                                }
                            }
                        }
                    }

                    // Reading Text Size Scale
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Lesson Reading Text Scale: ${(prefs.educationTextScale * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
                        Slider(
                            value = prefs.educationTextScale,
                            onValueChange = onUpdateTextScale,
                            valueRange = 0.85f..1.35f
                        )
                    }

                    HorizontalDivider(color = palette.glassBorder)

                    // Customizable Daily Study Reminder Schedule
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Daily Study Reminder", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                                Text(
                                    text = String.format(Locale.US, "Scheduled at %02d:%02d", prefs.educationReminderHour, prefs.educationReminderMinute),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                        com.example.ruhzena.core.ui.RuhZenaSwitch(
                            checked = prefs.lessonRemindersEnabled,
                            onCheckedChange = onToggleLessonReminders
                        )
                    }
                    if (prefs.lessonRemindersEnabled) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(7 to "07:00", 13 to "13:00", 18 to "18:00", 20 to "20:00").forEach { (hr, lbl) ->
                                val sel = prefs.educationReminderHour == hr
                                Surface(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable { onUpdateReminderSchedule(hr, 0) },
                                    color = if (sel) palette.gold.copy(alpha = 0.25f) else palette.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                        Text(lbl, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = if (sel) palette.gold else palette.textPrimary)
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

package com.example.ruhzena.education.ui

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.data.local.ArabicWordProgressEntity
import com.example.ruhzena.data.local.ArabicWritingProgressEntity
import com.example.ruhzena.data.local.EducationExamAttemptEntity
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.data.local.EducationSearchHistoryEntity
import com.example.ruhzena.data.local.EducationStudyActivityEntity
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.education.data.ArabicAcademyCatalog
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.engine.EducationProgressionEngine
import com.example.ruhzena.education.model.ArabicDictionaryEntry
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.EducationMode
import com.example.ruhzena.education.model.EducationTab
import com.example.ruhzena.education.model.ExamSubmissionResult
import com.example.ruhzena.education.model.LibraryCategory
import com.example.ruhzena.education.model.LibrarySpecialTarget
import com.example.ruhzena.ui.screens.LearningHubTab
import com.example.ruhzena.ui.screens.PhotorealisticPrayerCoachTab
import com.example.ui.theme.LocalRuhZenaPalette

data class EducationPlatformDataState(
    val lessonProgress: List<EducationLessonProgressEntity> = emptyList(),
    val examAttempts: List<EducationExamAttemptEntity> = emptyList(),
    val studyActivities: List<EducationStudyActivityEntity> = emptyList(),
    val arabicWordProgress: List<ArabicWordProgressEntity> = emptyList(),
    val arabicWritingProgress: List<ArabicWritingProgressEntity> = emptyList(),
    val searchHistory: List<EducationSearchHistoryEntity> = emptyList()
)

data class EducationPlatformActions(
    val onSelectMode: (EducationMode) -> Unit = {},
    val onOpenLessonRecord: (lessonId: String) -> Unit = {},
    val onMarkLessonComplete: (lessonId: String, completed: Boolean, estimatedMinutes: Int) -> Unit = { _, _, _ -> },
    val onToggleLessonBookmark: (lessonId: String) -> Unit = {},
    val onToggleLessonOfflineSaved: (lessonId: String) -> Unit = {},
    val onSaveLessonNote: (lessonId: String, note: String) -> Unit = { _, _ -> },
    val onRecordExamResult: (ActiveExamRequest, ExamSubmissionResult) -> Unit = { _, _ -> },
    val onRecordDailyChallenge: (correct: Boolean, topicTag: String) -> Unit = { _, _ -> },
    val onToggleArabicWordBookmark: (wordId: String) -> Unit = {},
    val onMarkArabicWordReviewed: (wordId: String, mastered: Boolean?) -> Unit = { _, _ -> },
    val onRecordArabicWritingPractice: (itemKey: String, coverageScore: Int, mastered: Boolean) -> Unit = { _, _, _ -> },
    val onSaveSearchQuery: (String) -> Unit = {},
    val onDeleteSearchQuery: (String) -> Unit = {},
    val onClearSearchHistory: () -> Unit = {},
    val onUpdateDailyGoal: (Int) -> Unit = {},
    val onUpdatePassingThreshold: (Int) -> Unit = {},
    val onUpdateTextScale: (Float) -> Unit = {},
    val onToggleLessonReminders: (Boolean) -> Unit = {},
    val onUpdateReminderSchedule: (hour: Int, minute: Int) -> Unit = { _, _ -> }
)

@Composable
fun EducationPlatformScreen(
    prefs: UserPreferences,
    dataState: EducationPlatformDataState,
    actions: EducationPlatformActions,
    initialTab: LearningHubTab? = null,
    speakingItemId: String? = null,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackSpeech: String, slow: Boolean) -> Unit,
    onSpeakLocalized: (itemId: String, text: String) -> Unit,
    onStopSpeech: () -> Unit,
    onActiveTabChanged: (LearningHubTab) -> Unit,
    onOpenQuranReference: (surah: Int, ayah: Int?) -> Unit,
    onAskRuhZenaAi: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val context = LocalContext.current

    val openUrl: (String) -> Unit = remember(context) {
        { url ->
            runCatching {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { onStopSpeech() }
    }

    val activeMode = remember(prefs.learningMode, prefs.learningAllAccess) {
        if (prefs.learningMode.equals("EXPERIENCED", ignoreCase = true) || prefs.learningAllAccess) {
            EducationMode.EXPERIENCED
        } else {
            EducationMode.BEGINNER
        }
    }

    // Internal Education navigation states
    var selectedTab by rememberSaveable { mutableStateOf(EducationTab.HOME) }
    var arabicSubSection by rememberSaveable { mutableStateOf(ArabicSubSection.ACADEMY_8_STAGES) }
    var librarySubView by rememberSaveable { mutableStateOf(LibrarySubView.CATEGORIES_18) }
    var libraryCategoryId by rememberSaveable { mutableStateOf<String?>(null) }

    // Modal overlay states
    var activeLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeExam by remember { mutableStateOf<ActiveExamRequest?>(null) }
    var showUnifiedSearch by rememberSaveable { mutableStateOf(false) }
    var showPrayerCoach by rememberSaveable { mutableStateOf(false) }
    var inspectingDictWord by remember { mutableStateOf<ArabicDictionaryEntry?>(null) }

    // Handle external deep-link tabs cleanly (Home shortcuts, Quick Menu, AI action tags)
    LaunchedEffect(initialTab) {
        when (initialTab) {
            LearningHubTab.GUIDED_PATH -> {
                selectedTab = EducationTab.LEARN
                showPrayerCoach = false
            }
            LearningHubTab.HOW_TO_PRAY -> {
                showPrayerCoach = true
            }
            LearningHubTab.ARABIC_STUDIO -> {
                selectedTab = EducationTab.ARABIC
                arabicSubSection = ArabicSubSection.WRITING_STUDIO
                showPrayerCoach = false
            }
            LearningHubTab.STORIES -> {
                selectedTab = EducationTab.LIBRARY
                librarySubView = LibrarySubView.PROPHETS_25
                libraryCategoryId = null
                showPrayerCoach = false
            }
            LearningHubTab.ENCYCLOPEDIA -> {
                selectedTab = EducationTab.LIBRARY
                librarySubView = LibrarySubView.CATEGORIES_18
                libraryCategoryId = null
                showPrayerCoach = false
            }
            LearningHubTab.HAJJ_UMRAH -> {
                selectedTab = EducationTab.LEARN
                showPrayerCoach = false
                EducationCatalog.findLessonById("l5_m3_hajj_umrah")?.let { lesson ->
                    activeLessonId = lesson.id
                    actions.onOpenLessonRecord(lesson.id)
                }
            }
            null -> Unit
        }
    }

    // Notify parent tutorial spotlight about the active hub section
    LaunchedEffect(selectedTab, showPrayerCoach, prefs.learningTrackChosen) {
        if (prefs.learningTrackChosen || initialTab != null) {
            val mapped = when {
                showPrayerCoach -> LearningHubTab.HOW_TO_PRAY
                selectedTab == EducationTab.ARABIC -> LearningHubTab.ARABIC_STUDIO
                selectedTab == EducationTab.LIBRARY -> LearningHubTab.ENCYCLOPEDIA
                else -> LearningHubTab.GUIDED_PATH
            }
            onActiveTabChanged(mapped)
        }
    }

    // Back handling respects modal stack first, then navigates back to Home
    BackHandler {
        when {
            inspectingDictWord != null -> inspectingDictWord = null
            activeExam != null -> activeExam = null
            activeLessonId != null -> activeLessonId = null
            showUnifiedSearch -> showUnifiedSearch = false
            showPrayerCoach -> showPrayerCoach = false
            selectedTab != EducationTab.HOME -> selectedTab = EducationTab.HOME
            else -> {
                onStopSpeech()
                onBack()
            }
        }
    }

    // First-time Mode Selection Chooser (when user has not chosen a learning mode yet and no deep-link bypassed it)
    if (!prefs.learningTrackChosen && initialTab == null) {
        EducationModeChooserScreen(
            onSelectMode = { mode ->
                actions.onSelectMode(mode)
                selectedTab = EducationTab.HOME
            },
            onBack = {
                onStopSpeech()
                onBack()
            }
        )
        return
    }

    // Build derived progression snapshots & dashboard summary
    val lessonProgressMap = remember(dataState.lessonProgress) {
        dataState.lessonProgress.associateBy { it.lessonId }
    }
    val wordProgressMap = remember(dataState.arabicWordProgress) {
        dataState.arabicWordProgress.associateBy { it.wordId }
    }
    val writingProgressMap = remember(dataState.arabicWritingProgress) {
        dataState.arabicWritingProgress.associateBy { it.itemKey }
    }
    val levelSnapshots = remember(activeMode, lessonProgressMap, dataState.examAttempts, prefs.educationPassingThreshold) {
        EducationProgressionEngine.computeLevelSnapshots(
            mode = activeMode,
            lessonProgress = lessonProgressMap,
            examAttempts = dataState.examAttempts,
            passingThreshold = prefs.educationPassingThreshold
        )
    }
    val dashboardSummary = remember(
        activeMode,
        dataState.lessonProgress,
        dataState.examAttempts,
        dataState.studyActivities,
        prefs.educationDailyGoalMinutes,
        prefs.educationPassingThreshold,
        prefs.educationLastLessonId
    ) {
        EducationProgressionEngine.buildDashboardSummary(
            mode = activeMode,
            lessonProgressList = dataState.lessonProgress,
            examAttempts = dataState.examAttempts,
            studyActivities = dataState.studyActivities,
            dailyGoalMinutes = prefs.educationDailyGoalMinutes,
            passingThreshold = prefs.educationPassingThreshold,
            lastLessonIdPref = prefs.educationLastLessonId
        )
    }

    fun openLesson(lesson: EduLesson) {
        actions.onOpenLessonRecord(lesson.id)
        activeLessonId = lesson.id
    }

    fun openCategory(cat: LibraryCategory) {
        when (cat.specialTarget) {
            LibrarySpecialTarget.ARABIC_ACADEMY -> {
                selectedTab = EducationTab.ARABIC
                arabicSubSection = ArabicSubSection.ACADEMY_8_STAGES
            }
            LibrarySpecialTarget.ARABIC_DICTIONARY -> {
                selectedTab = EducationTab.ARABIC
                arabicSubSection = ArabicSubSection.DICTIONARY
            }
            LibrarySpecialTarget.PROPHET_STORIES -> {
                selectedTab = EducationTab.LIBRARY
                librarySubView = LibrarySubView.PROPHETS_25
                libraryCategoryId = null
            }
            LibrarySpecialTarget.SOURCED_QA -> {
                selectedTab = EducationTab.LIBRARY
                librarySubView = LibrarySubView.SOURCED_QA
                libraryCategoryId = null
            }
            LibrarySpecialTarget.PRAYER_COACH -> {
                showPrayerCoach = true
            }
            LibrarySpecialTarget.LESSONS -> {
                selectedTab = EducationTab.LIBRARY
                librarySubView = LibrarySubView.CATEGORIES_18
                libraryCategoryId = cat.id
            }
        }
    }

    // Active Full-Screen Modals
    val examReq = activeExam
    if (examReq != null) {
        EducationQuizExamScreen(
            request = examReq,
            passingThreshold = prefs.educationPassingThreshold,
            speakingItemId = speakingItemId,
            onSpeakLocalized = onSpeakLocalized,
            onExamCompleted = { result ->
                actions.onRecordExamResult(examReq, result)
            },
            onBack = { activeExam = null }
        )
        return
    }

    val openLessonObj = activeLessonId?.let { EducationCatalog.findLessonById(it) }
    if (openLessonObj != null) {
        EducationLessonReaderScreen(
            lesson = openLessonObj,
            progress = lessonProgressMap[openLessonObj.id],
            textScale = prefs.educationTextScale,
            speakingItemId = speakingItemId,
            arabicWordProgressMap = wordProgressMap,
            onChangeTextScale = actions.onUpdateTextScale,
            onToggleBookmark = { actions.onToggleLessonBookmark(openLessonObj.id) },
            onToggleOfflineSaved = { actions.onToggleLessonOfflineSaved(openLessonObj.id) },
            onMarkComplete = { completed ->
                actions.onMarkLessonComplete(openLessonObj.id, completed, openLessonObj.estimatedMinutes)
            },
            onSaveNote = { note -> actions.onSaveLessonNote(openLessonObj.id, note) },
            onStartQuiz = {
                if (openLessonObj.quizQuestions.isNotEmpty()) {
                    activeExam = ActiveExamRequest(
                        examId = EducationProgressionEngine.lessonQuizId(openLessonObj.id),
                        examTitle = "${openLessonObj.title} — Quiz",
                        examType = "LESSON_QUIZ",
                        levelNumber = openLessonObj.levelNumber ?: 0,
                        moduleId = openLessonObj.moduleId.orEmpty(),
                        linkedLessonId = openLessonObj.id,
                        questions = openLessonObj.quizQuestions
                    )
                }
            },
            onSpeakArabic = onSpeakArabic,
            onSpeakLocalized = onSpeakLocalized,
            onOpenUrl = openUrl,
            onOpenQuranReference = onOpenQuranReference,
            onOpenPrayerCoach = {
                activeLessonId = null
                showPrayerCoach = true
            },
            onToggleArabicWordBookmark = actions.onToggleArabicWordBookmark,
            onToggleArabicWordMastered = { wordId, mastered ->
                actions.onMarkArabicWordReviewed(wordId, mastered)
            },
            onBack = { activeLessonId = null }
        )
        return
    }

    if (showUnifiedSearch) {
        EducationUnifiedSearchOverlay(
            lessonProgressMap = lessonProgressMap,
            searchHistory = dataState.searchHistory,
            onSaveSearchQuery = actions.onSaveSearchQuery,
            onDeleteSearchQuery = actions.onDeleteSearchQuery,
            onClearSearchHistory = actions.onClearSearchHistory,
            onOpenLesson = { lesson ->
                showUnifiedSearch = false
                openLesson(lesson)
            },
            onOpenCategory = { cat ->
                showUnifiedSearch = false
                openCategory(cat)
            },
            onOpenDictionaryEntry = { entry ->
                inspectingDictWord = entry
            },
            onOpenProphet = {
                showUnifiedSearch = false
                selectedTab = EducationTab.LIBRARY
                librarySubView = LibrarySubView.PROPHETS_25
            },
            onOpenGlossary = {
                showUnifiedSearch = false
                selectedTab = EducationTab.LIBRARY
                librarySubView = LibrarySubView.GLOSSARY
            },
            onOpenQa = {
                showUnifiedSearch = false
                selectedTab = EducationTab.LIBRARY
                librarySubView = LibrarySubView.SOURCED_QA
            },
            onDismiss = { showUnifiedSearch = false }
        )
        inspectingDictWord?.let { entry ->
            val wp = wordProgressMap[entry.id]
            ArabicDictionaryEntryDialog(
                entry = entry,
                isBookmarked = wp?.bookmarked == true,
                isMastered = wp?.mastered == true,
                speakingItemId = speakingItemId,
                onSpeakArabic = onSpeakArabic,
                onToggleBookmark = { actions.onToggleArabicWordBookmark(entry.id) },
                onToggleMastered = { actions.onMarkArabicWordReviewed(entry.id, !(wp?.mastered ?: false)) },
                onDismiss = { inspectingDictWord = null }
            )
        }
        return
    }

    if (showPrayerCoach) {
        Column(modifier = Modifier.fillMaxSize().testTag("edu_prayer_coach_overlay")) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { showPrayerCoach = false },
                    modifier = Modifier.testTag("edu_prayer_coach_back")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Education",
                        tint = palette.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Visual Wudu & Salah Coach",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Step-by-step posture, recitation & audio guidance",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                PhotorealisticPrayerCoachTab(
                    isBn = isBn,
                    defaultGender = prefs.characterGender,
                    speakingItemId = speakingItemId,
                    onSpeakArabic = { id, ar, fb -> onSpeakArabic(id, ar, fb, false) },
                    onSpeakLocalized = onSpeakLocalized,
                    onOpenUrl = openUrl,
                    onAskRuhZenaAi = { prompt -> onAskRuhZenaAi("EXPERT", prompt) }
                )
            }
        }
        return
    }

    // Main 5-Tab Education Platform Layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_platform_root")
    ) {
        // Dedicated Education Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = {
                    onStopSpeech()
                    onBack()
                },
                modifier = Modifier.testTag("edu_top_back_btn")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Home",
                    tint = palette.textPrimary
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Education",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (activeMode == EducationMode.BEGINNER) {
                        "Beginner Mode • Level ${dashboardSummary.currentLevelNumber}/9"
                    } else {
                        "Experienced Mode • Open Library"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.emerald,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = { showUnifiedSearch = true },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("edu_top_search_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search Education",
                    tint = palette.textPrimary
                )
            }

            IconButton(
                onClick = { selectedTab = EducationTab.PROGRESS },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("edu_top_reminders_btn")
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = "Study Reminders & Settings",
                    tint = if (prefs.lessonRemindersEnabled) palette.gold else palette.textSecondary
                )
            }

            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable { selectedTab = EducationTab.PROGRESS }
                    .minimumInteractiveComponentSize()
                    .testTag("edu_top_profile_btn"),
                color = palette.emerald.copy(alpha = 0.2f),
                shape = CircleShape
            ) {
                Box(
                    modifier = Modifier.size(38.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${dashboardSummary.overallCompletionPercent}%",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.emerald
                    )
                }
            }
        }

        // 5-Tab Education Navigation Bar (compact pill bar directly beneath top bar so it never collides with RuhZena's bottom dock)
        EducationFiveTabBar(
            selectedTab = selectedTab,
            onSelectTab = { tab ->
                selectedTab = tab
            }
        )

        // Active Tab Content
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                EducationTab.HOME -> {
                    EducationHomeTab(
                        userName = prefs.userName,
                        activeMode = activeMode,
                        summary = dashboardSummary,
                        speakingItemId = speakingItemId,
                        onSpeakLocalized = onSpeakLocalized,
                        onSelectMode = actions.onSelectMode,
                        onOpenLesson = ::openLesson,
                        onNavigateTab = { selectedTab = it },
                        onOpenCategory = ::openCategory,
                        onOpenPrayerCoach = { showPrayerCoach = true },
                        onRecordDailyChallengeAnswer = actions.onRecordDailyChallenge
                    )
                }

                EducationTab.LEARN -> {
                    EducationLearnTab(
                        activeMode = activeMode,
                        passingThreshold = prefs.educationPassingThreshold,
                        levelSnapshots = levelSnapshots,
                        lessonProgressMap = lessonProgressMap,
                        summary = dashboardSummary,
                        speakingItemId = speakingItemId,
                        onSpeakLocalized = onSpeakLocalized,
                        onOpenLesson = ::openLesson,
                        onStartLevelExam = { level ->
                            val questions = (level.levelExamQuestions +
                                level.modules.flatMap { it.moduleExamQuestions } +
                                EducationCatalog.lessonsForLevel(level.levelNumber).flatMap { it.quizQuestions }
                            ).distinctBy { it.id }.take(12)
                            if (questions.isNotEmpty()) {
                                activeExam = ActiveExamRequest(
                                    examId = EducationProgressionEngine.levelExamId(level.levelNumber),
                                    examTitle = "Level ${level.levelNumber} Exam — ${level.title}",
                                    examType = "LEVEL_EXAM",
                                    levelNumber = level.levelNumber,
                                    questions = questions
                                )
                            }
                        },
                        onNavigateTab = { selectedTab = it }
                    )
                }

                EducationTab.ARABIC -> {
                    EducationArabicTab(
                        initialSubSection = arabicSubSection,
                        speakingItemId = speakingItemId,
                        wordProgressMap = wordProgressMap,
                        writingProgressMap = writingProgressMap,
                        onSpeakArabic = onSpeakArabic,
                        onToggleWordBookmark = actions.onToggleArabicWordBookmark,
                        onMarkWordReviewed = actions.onMarkArabicWordReviewed,
                        onRecordWritingPractice = actions.onRecordArabicWritingPractice,
                        onStartStageQuiz = { stage ->
                            if (stage.practiceQuestions.isNotEmpty()) {
                                activeExam = ActiveExamRequest(
                                    examId = "arabic_stage_${stage.stageNumber}",
                                    examTitle = "Arabic Stage ${stage.stageNumber} — ${stage.title}",
                                    examType = "ARABIC_STAGE_QUIZ",
                                    questions = stage.practiceQuestions
                                )
                            }
                        },
                        onStartDictionaryQuiz = { questions ->
                            if (questions.isNotEmpty()) {
                                activeExam = ActiveExamRequest(
                                    examId = "arabic_dict_quiz_${System.currentTimeMillis() / 60000}",
                                    examTitle = "Arabic Vocabulary Quiz",
                                    examType = "ARABIC_STAGE_QUIZ",
                                    questions = questions
                                )
                            }
                        }
                    )
                }

                EducationTab.LIBRARY -> {
                    EducationLibraryTab(
                        initialSubView = librarySubView,
                        initialCategoryId = libraryCategoryId,
                        lessonProgressMap = lessonProgressMap,
                        speakingItemId = speakingItemId,
                        onSpeakArabic = onSpeakArabic,
                        onSpeakLocalized = onSpeakLocalized,
                        onOpenLesson = ::openLesson,
                        onOpenArabicAcademy = { sub ->
                            arabicSubSection = sub
                            selectedTab = EducationTab.ARABIC
                        },
                        onOpenQuranReference = onOpenQuranReference,
                        onOpenUrl = openUrl,
                        onOpenPrayerCoach = { showPrayerCoach = true }
                    )
                }

                EducationTab.PROGRESS -> {
                    EducationProgressTab(
                        prefs = prefs,
                        activeMode = activeMode,
                        summary = dashboardSummary,
                        lessonProgressList = dataState.lessonProgress,
                        examAttempts = dataState.examAttempts,
                        studyActivities = dataState.studyActivities,
                        onSwitchMode = actions.onSelectMode,
                        onUpdateDailyGoal = actions.onUpdateDailyGoal,
                        onUpdatePassingThreshold = actions.onUpdatePassingThreshold,
                        onUpdateTextScale = actions.onUpdateTextScale,
                        onToggleLessonReminders = actions.onToggleLessonReminders,
                        onUpdateReminderSchedule = actions.onUpdateReminderSchedule,
                        onOpenLesson = ::openLesson
                    )
                }
            }
        }
    }
}

@Composable
private fun EducationFiveTabBar(
    selectedTab: EducationTab,
    onSelectTab: (EducationTab) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val items: List<Triple<EducationTab, String, ImageVector>> = listOf(
        Triple(EducationTab.HOME, "Home", Icons.Filled.Home),
        Triple(EducationTab.LEARN, "Learn", Icons.Filled.School),
        Triple(EducationTab.ARABIC, "Arabic", Icons.Filled.Translate),
        Triple(EducationTab.LIBRARY, "Library", Icons.AutoMirrored.Filled.MenuBook),
        Triple(EducationTab.PROGRESS, "Progress", Icons.Filled.BarChart)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surfaceVariant.copy(alpha = 0.55f))
            .border(1.dp, palette.glassBorder, RoundedCornerShape(18.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        items.forEach { (tab, label, icon) ->
            val selected = selectedTab == tab
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (selected) palette.emerald.copy(alpha = 0.22f) else Color.Transparent)
                    .clickable { onSelectTab(tab) }
                    .padding(vertical = 8.dp, horizontal = 2.dp)
                    .testTag("edu_nav_${tab.name.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) palette.emerald else palette.textSecondary,
                    modifier = Modifier.size(19.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) palette.emerald else palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun EducationModeChooserScreen(
    onSelectMode: (EducationMode) -> Unit,
    onBack: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("edu_mode_chooser_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "chooser_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("edu_chooser_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = palette.textPrimary
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "RuhZena Islamic Education",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Choose how you would like to begin",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.gold
                    )
                }
            }
        }

        item(key = "chooser_intro") {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(palette.emerald.copy(alpha = 0.22f), palette.gold.copy(alpha = 0.12f))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Authentic Knowledge, Structured for Clarity",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "Every lesson cites verified Quranic verses and graded Hadith sources. You can switch between Beginner Mode and Experienced Mode anytime in Education Settings without losing your progress.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        }

        // Beginner Mode Card
        item(key = "chooser_beginner") {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, palette.emerald.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.emerald.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.School, contentDescription = null, tint = palette.emerald)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Beginner Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Guided 9-Level Islamic Curriculum",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.emerald,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = "Ideal for new Muslims and anyone building strong Islamic foundations step by step.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    ModeFeatureBullet("9 progressive levels from Foundations, Wudu & Salah to all 25 Prophets & Islamic Sciences")
                    ModeFeatureBullet("Lesson quizzes & level exams (80% pass mark, unlimited retries) unlock the next stage")
                    ModeFeatureBullet("Weak-topic detection, daily study plans, and completion certificates")
                    ModeFeatureBullet("Includes full 8-Stage Arabic Academy, Writing Practice Studio & Arabic Dictionary")
                    Spacer(Modifier.height(2.dp))
                    EmeraldActionButton(
                        text = "Start Beginner Mode",
                        onClick = { onSelectMode(EducationMode.BEGINNER) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edu_choose_beginner_btn")
                    )
                }
            }
        }

        // Experienced Mode Card
        item(key = "chooser_experienced") {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, palette.gold.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(palette.gold.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Explore, contentDescription = null, tint = palette.gold)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Experienced Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary
                            )
                            Text(
                                text = "Open Islamic Knowledge Library",
                                style = MaterialTheme.typography.labelMedium,
                                color = palette.gold,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = "Ideal for learners who already know the basics and want unrestricted access to explore any subject at their own pace.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary
                    )
                    ModeFeatureBullet("All 18 Islamic Knowledge Library categories & all 9 curriculum levels unlocked immediately")
                    ModeFeatureBullet("Multi-filter search across lessons, 25 Prophets, Glossary, Sourced Q&As & Flashcards")
                    ModeFeatureBullet("Bookmark lessons, save for offline reading, write personal study notes & verify sources")
                    ModeFeatureBullet("Full Arabic Academy, Writing Studio & 65-entry searchable Arabic Dictionary included")
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectMode(EducationMode.EXPERIENCED) }
                            .testTag("edu_choose_experienced_btn"),
                        color = palette.gold.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Start Experienced Mode",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = palette.gold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeFeatureBullet(text: String) {
    val palette = LocalRuhZenaPalette.current
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = palette.emerald,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textPrimary
        )
    }
}

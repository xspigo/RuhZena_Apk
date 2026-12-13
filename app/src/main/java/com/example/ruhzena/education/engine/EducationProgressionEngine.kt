package com.example.ruhzena.education.engine

import com.example.ruhzena.data.local.EducationExamAttemptEntity
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.data.local.EducationStudyActivityEntity
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.model.DailyStudyPlanItem
import com.example.ruhzena.education.model.EarnedCertificate
import com.example.ruhzena.education.model.EduLevel
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.model.EducationMode
import com.example.ruhzena.education.model.EducationTab
import com.example.ruhzena.education.model.ExamSubmissionResult
import com.example.ruhzena.education.model.QuestionReviewItem
import com.example.ruhzena.education.model.UnlockState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class LevelProgressSnapshot(
    val level: EduLevel,
    val unlockState: UnlockState,
    val completedLessons: Int,
    val totalLessons: Int,
    val bestLevelExamScore: Int?,
    val levelExamPassed: Boolean,
    val levelExamReady: Boolean
)

data class WeakTopicRecommendation(
    val topicTag: String,
    val displayLabel: String,
    val missedCount: Int,
    val recommendedLessonId: String?,
    val recommendedLessonTitle: String?
)

data class EducationDashboardSummary(
    val currentLevelNumber: Int,
    val currentLevelTitle: String,
    val overallCompletionPercent: Int,
    val completedLessonsCount: Int,
    val totalBeginnerLessonsCount: Int,
    val examsPassedCount: Int,
    val totalExamAttempts: Int,
    val averageExamScore: Int,
    val currentStreakDays: Int,
    val minutesStudiedToday: Int,
    val dailyGoalMinutes: Int,
    val continueLesson: EduLesson?,
    val continueLessonPercent: Int,
    val dailyRecommendedLesson: EduLesson,
    val recentlyStudiedLessons: List<EduLesson>,
    val weakTopics: List<WeakTopicRecommendation>,
    val certificates: List<EarnedCertificate>,
    val adaptiveDailyPlan: List<DailyStudyPlanItem>
)

/**
 * Captures user responses for every supported question type:
 * - MULTIPLE_CHOICE / TRUE_FALSE / PRACTICAL_SCENARIO -> selectedOptionIndex
 * - MATCHING -> selectedMatches (leftLabel -> chosenRightLabel)
 * - ORDERING -> orderedItems (user's top-to-bottom sequence)
 */
data class QuestionUserResponse(
    val selectedOptionIndex: Int? = null,
    val selectedMatches: Map<String, String> = emptyMap(),
    val orderedItems: List<String> = emptyList()
)

object EducationProgressionEngine {

    const val DEFAULT_PASSING_THRESHOLD = 80

    fun levelExamId(levelNumber: Int): String = "level_exam_$levelNumber"
    fun moduleExamId(moduleId: String): String = "module_exam_$moduleId"
    fun lessonQuizId(lessonId: String): String = "lesson_quiz_$lessonId"

    /**
     * Evaluates all 9 Beginner Levels' unlock states cleanly:
     * - Experienced Mode unlocks all levels immediately for open study while still tracking completion & exam results.
     * - Beginner Mode unlocks Level 1 immediately; Level N+1 unlocks once Level N's Level Exam is passed
     *   (at or above passingThreshold, default 80%).
     */
    fun computeLevelSnapshots(
        mode: EducationMode,
        lessonProgress: Map<String, EducationLessonProgressEntity>,
        examAttempts: List<EducationExamAttemptEntity>,
        passingThreshold: Int = DEFAULT_PASSING_THRESHOLD
    ): List<LevelProgressSnapshot> {
        val levels = EducationCatalog.all9Levels
        val snapshots = mutableListOf<LevelProgressSnapshot>()
        var previousLevelPassed = true

        for (level in levels) {
            val lessonIds = level.modules.flatMap { it.lessonIds }
            val completedCount = lessonIds.count { id -> lessonProgress[id]?.completed == true }
            val totalCount = lessonIds.size.coerceAtLeast(1)

            val examId = levelExamId(level.levelNumber)
            val levelAttempts = examAttempts.filter {
                it.examId == examId || (it.examType == "LEVEL_EXAM" && it.levelNumber == level.levelNumber)
            }
            val bestScore = levelAttempts.maxOfOrNull { it.scorePercent }
            val examPassed = levelAttempts.any { it.passed || it.scorePercent >= passingThreshold }
            val allLessonsDone = completedCount >= lessonIds.size && lessonIds.isNotEmpty()

            val unlockState = when {
                examPassed && allLessonsDone -> UnlockState.COMPLETED
                examPassed -> UnlockState.COMPLETED
                mode == EducationMode.EXPERIENCED -> if (completedCount > 0) UnlockState.CURRENT else UnlockState.UPCOMING
                previousLevelPassed -> UnlockState.CURRENT
                snapshots.lastOrNull()?.unlockState == UnlockState.CURRENT -> UnlockState.UPCOMING
                else -> UnlockState.LOCKED
            }

            snapshots.add(
                LevelProgressSnapshot(
                    level = level,
                    unlockState = unlockState,
                    completedLessons = completedCount,
                    totalLessons = totalCount,
                    bestLevelExamScore = bestScore,
                    levelExamPassed = examPassed,
                    levelExamReady = mode == EducationMode.EXPERIENCED || allLessonsDone
                )
            )
            previousLevelPassed = examPassed
        }
        return snapshots
    }

    /**
     * Checks whether a specific lesson is unlocked in the active mode.
     * Within an unlocked level in Beginner Mode, Lesson 1 is unlocked, and each subsequent lesson
     * unlocks once the previous lesson is completed (while Experienced Mode unlocks every lesson openly).
     */
    fun isLessonUnlocked(
        lessonId: String,
        mode: EducationMode,
        levelSnapshots: List<LevelProgressSnapshot>,
        lessonProgress: Map<String, EducationLessonProgressEntity>
    ): Boolean {
        if (mode == EducationMode.EXPERIENCED) return true
        val lesson = EducationCatalog.findLessonById(lessonId) ?: return true
        if (lesson.levelNumber !in 1..9) return true

        val levelSnap = levelSnapshots.firstOrNull { it.level.levelNumber == lesson.levelNumber } ?: return true
        if (levelSnap.unlockState == UnlockState.LOCKED || levelSnap.unlockState == UnlockState.UPCOMING) {
            return false
        }
        val orderedIds = levelSnap.level.modules.flatMap { it.lessonIds }
        val idx = orderedIds.indexOf(lessonId)
        if (idx <= 0) return true
        val prevId = orderedIds[idx - 1]
        return lessonProgress[prevId]?.completed == true || lessonProgress[lessonId]?.completed == true
    }

    /**
     * Grades an entire quiz/exam across all 5 question types, checks the configurable pass threshold,
     * produces per-question review feedback, and extracts weak topics for targeted revision.
     */
    fun evaluateExam(
        examId: String,
        examTitle: String,
        questions: List<EduQuestion>,
        responses: Map<String, QuestionUserResponse>,
        passingThreshold: Int = DEFAULT_PASSING_THRESHOLD
    ): ExamSubmissionResult {
        if (questions.isEmpty()) {
            return ExamSubmissionResult(
                examId = examId,
                examTitle = examTitle,
                scorePercent = 100,
                passingThreshold = passingThreshold,
                passed = true,
                correctCount = 0,
                totalQuestions = 0,
                weakTopicTags = emptyList(),
                questionResults = emptyList()
            )
        }

        val reviews = mutableListOf<QuestionReviewItem>()
        val weakTags = mutableListOf<String>()
        var correctCount = 0

        for (q in questions) {
            val resp = responses[q.id] ?: QuestionUserResponse()
            val (isCorrect, userSummary, correctSummary) = evaluateSingleQuestion(q, resp)
            if (isCorrect) {
                correctCount++
            } else {
                weakTags.add(q.topicTag)
            }
            reviews.add(
                QuestionReviewItem(
                    question = q,
                    isCorrect = isCorrect,
                    userSummary = userSummary,
                    correctSummary = correctSummary
                )
            )
        }

        val scorePercent = ((correctCount * 100.0) / questions.size).toInt().coerceIn(0, 100)
        val passed = scorePercent >= passingThreshold

        return ExamSubmissionResult(
            examId = examId,
            examTitle = examTitle,
            scorePercent = scorePercent,
            passingThreshold = passingThreshold,
            passed = passed,
            correctCount = correctCount,
            totalQuestions = questions.size,
            weakTopicTags = weakTags.distinct(),
            questionResults = reviews
        )
    }

    fun evaluateSingleQuestion(
        question: EduQuestion,
        response: QuestionUserResponse
    ): Triple<Boolean, String, String> {
        return when (question.type) {
            EduQuestionType.MULTIPLE_CHOICE,
            EduQuestionType.TRUE_FALSE,
            EduQuestionType.PRACTICAL_SCENARIO -> {
                val chosenIdx = response.selectedOptionIndex
                val userText = chosenIdx?.let { question.options.getOrNull(it) } ?: "No answer selected"
                val correctText = question.options.getOrNull(question.correctOptionIndex) ?: ""
                Triple(chosenIdx == question.correctOptionIndex, userText, correctText)
            }
            EduQuestionType.MATCHING -> {
                val allCorrect = question.matchingPairs.isNotEmpty() && question.matchingPairs.all { (left, right) ->
                    response.selectedMatches[left] == right
                }
                val matchedCount = question.matchingPairs.count { (left, right) ->
                    response.selectedMatches[left] == right
                }
                val userText = "$matchedCount / ${question.matchingPairs.size} pairs matched"
                val correctText = question.matchingPairs.joinToString(" • ") { "${it.first} → ${it.second}" }
                Triple(allCorrect, userText, correctText)
            }
            EduQuestionType.ORDERING -> {
                val isExact = response.orderedItems == question.correctOrderItems
                val userText = if (response.orderedItems.isEmpty()) "Not ordered" else response.orderedItems.joinToString(" → ")
                val correctText = question.correctOrderItems.joinToString(" → ")
                Triple(isExact, userText, correctText)
            }
        }
    }

    /**
     * Computes consecutive daily study streak ending today (or yesterday if user hasn't studied yet today).
     */
    fun computeStudyStreakDays(
        activities: List<EducationStudyActivityEntity>,
        todayDateKey: String = formatDateKey(System.currentTimeMillis())
    ): Int {
        val activeDates = activities
            .filter { it.minutesStudied > 0 || it.lessonsCompletedCount > 0 || it.quizzesTakenCount > 0 }
            .map { it.dateKey }
            .toSet()
        if (activeDates.isEmpty()) return 0

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val parsedToday = runCatching { sdf.parse(todayDateKey) }.getOrNull() ?: Date()
        cal.time = parsedToday

        val todayKey = sdf.format(cal.time)
        if (todayKey !in activeDates) {
            // Allow streak to continue if yesterday was active
            cal.add(Calendar.DAY_OF_YEAR, -1)
            if (sdf.format(cal.time) !in activeDates) return 0
        }

        var streak = 0
        while (sdf.format(cal.time) in activeDates) {
            streak++
            cal.add(Calendar.DAY_OF_YEAR, -1)
            if (streak > 3650) break
        }
        return streak
    }

    /**
     * Detects weak topics from past exam attempts where topics were missed and maps each
     * back to the best lesson for targeted revision.
     */
    fun computeWeakTopics(
        examAttempts: List<EducationExamAttemptEntity>,
        lessonProgress: Map<String, EducationLessonProgressEntity>
    ): List<WeakTopicRecommendation> {
        val counts = mutableMapOf<String, Int>()
        examAttempts.forEach { attempt ->
            attempt.weakTopicIdsCsv
                .split(',')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { tag ->
                    counts[tag] = (counts[tag] ?: 0) + 1
                }
        }
        if (counts.isEmpty()) return emptyList()

        return counts.entries
            .sortedByDescending { it.value }
            .take(5)
            .map { (tag, count) ->
                val matchedLesson = EducationCatalog.allLessons.firstOrNull { lesson ->
                    lesson.quizQuestions.any { it.topicTag.equals(tag, ignoreCase = true) }
                } ?: EducationCatalog.allLessons.firstOrNull { lesson ->
                    val token = tag.substringBefore('_')
                    lesson.title.contains(token, ignoreCase = true) || lesson.subject.contains(token, ignoreCase = true)
                }
                val readable = tag.replace('_', ' ').split(' ')
                    .joinToString(" ") { w -> w.replaceFirstChar { it.uppercaseChar() } }
                WeakTopicRecommendation(
                    topicTag = tag,
                    displayLabel = readable,
                    missedCount = count,
                    recommendedLessonId = matchedLesson?.id,
                    recommendedLessonTitle = matchedLesson?.title
                )
            }
            .filter { rec ->
                // Hide if user subsequently scored 100% on the linked lesson quiz
                val lid = rec.recommendedLessonId ?: return@filter true
                (lessonProgress[lid]?.quizBestScore ?: 0) < 100
            }
    }

    /**
     * Builds earned educational completion certificates for passed Level Exams
     * (explicitly disclaiming religious authority or scholarly certification).
     */
    fun computeEarnedCertificates(
        examAttempts: List<EducationExamAttemptEntity>,
        passingThreshold: Int = DEFAULT_PASSING_THRESHOLD
    ): List<EarnedCertificate> {
        return EducationCatalog.all9Levels.mapNotNull { level ->
            val passedAttempts = examAttempts.filter {
                (it.examId == levelExamId(level.levelNumber) ||
                    (it.examType == "LEVEL_EXAM" && it.levelNumber == level.levelNumber)) &&
                    (it.passed || it.scorePercent >= passingThreshold)
            }
            val best = passedAttempts.maxByOrNull { it.scorePercent } ?: return@mapNotNull null
            EarnedCertificate(
                id = "cert_level_${level.levelNumber}",
                levelNumber = level.levelNumber,
                title = "Level ${level.levelNumber} Completion: ${level.title}",
                earnedAtMillis = best.timestamp,
                scorePercent = best.scorePercent
            )
        }
    }

    /**
     * Builds a complete adaptive dashboard summary for Education Home & Progress tabs.
     */
    fun buildDashboardSummary(
        mode: EducationMode,
        lessonProgressList: List<EducationLessonProgressEntity>,
        examAttempts: List<EducationExamAttemptEntity>,
        studyActivities: List<EducationStudyActivityEntity>,
        dailyGoalMinutes: Int,
        passingThreshold: Int,
        lastLessonIdPref: String,
        todayDateKey: String = formatDateKey(System.currentTimeMillis())
    ): EducationDashboardSummary {
        val progressMap = lessonProgressList.associateBy { it.lessonId }
        val levelSnapshots = computeLevelSnapshots(mode, progressMap, examAttempts, passingThreshold)

        val currentLevelSnap = levelSnapshots.firstOrNull { it.unlockState == UnlockState.CURRENT }
            ?: levelSnapshots.lastOrNull { it.unlockState == UnlockState.COMPLETED }
            ?: levelSnapshots.first()

        val beginnerIds = EducationCatalog.beginnerCurriculumLessons.map { it.id }.toSet()
        val completedBeginner = beginnerIds.count { progressMap[it]?.completed == true }
        val totalBeginner = beginnerIds.size.coerceAtLeast(1)
        val overallPercent = ((completedBeginner * 100.0) / totalBeginner).toInt().coerceIn(0, 100)

        val examsPassed = examAttempts.count { it.passed || it.scorePercent >= passingThreshold }
        val avgScore = if (examAttempts.isEmpty()) 0 else examAttempts.map { it.scorePercent }.average().toInt()
        val streak = computeStudyStreakDays(studyActivities, todayDateKey)
        val minutesToday = studyActivities.firstOrNull { it.dateKey == todayDateKey }?.minutesStudied ?: 0

        // Continue learning exact lesson
        val lastOpened = lessonProgressList
            .sortedByDescending { it.lastOpenedAt }
            .firstOrNull { !it.completed }
            ?: lessonProgressList.maxByOrNull { it.lastOpenedAt }
        val continueLesson = EducationCatalog.findLessonById(lastLessonIdPref)
            ?: lastOpened?.let { EducationCatalog.findLessonById(it.lessonId) }
            ?: EducationCatalog.lessonsForLevel(currentLevelSnap.level.levelNumber).firstOrNull()
            ?: EducationCatalog.allLessons.first()
        val continuePercent = progressMap[continueLesson.id]?.progressPercent ?: 0

        // Daily Recommended Lesson (deterministic daily rotation among next unfinished lessons)
        val unfinished = EducationCatalog.beginnerCurriculumLessons.filter { progressMap[it.id]?.completed != true }
        val daySeed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val dailyRecommended = if (unfinished.isNotEmpty()) {
            unfinished.first()
        } else {
            EducationCatalog.allLessons[daySeed % EducationCatalog.allLessons.size]
        }

        val recentlyStudied = lessonProgressList
            .sortedByDescending { it.lastOpenedAt }
            .mapNotNull { EducationCatalog.findLessonById(it.lessonId) }
            .take(5)

        val weakTopics = computeWeakTopics(examAttempts, progressMap)
        val certificates = computeEarnedCertificates(examAttempts, passingThreshold)

        // Adaptive daily study plan tailored to user's chosen daily goal duration
        val adaptivePlan = buildAdaptiveDailyPlan(
            dailyGoalMinutes = dailyGoalMinutes,
            continueLesson = continueLesson,
            weakTopic = weakTopics.firstOrNull()
        )

        return EducationDashboardSummary(
            currentLevelNumber = currentLevelSnap.level.levelNumber,
            currentLevelTitle = currentLevelSnap.level.title,
            overallCompletionPercent = overallPercent,
            completedLessonsCount = completedBeginner,
            totalBeginnerLessonsCount = totalBeginner,
            examsPassedCount = examsPassed,
            totalExamAttempts = examAttempts.size,
            averageExamScore = avgScore,
            currentStreakDays = streak,
            minutesStudiedToday = minutesToday,
            dailyGoalMinutes = dailyGoalMinutes.coerceAtLeast(5),
            continueLesson = continueLesson,
            continueLessonPercent = continuePercent,
            dailyRecommendedLesson = dailyRecommended,
            recentlyStudiedLessons = recentlyStudied,
            weakTopics = weakTopics,
            certificates = certificates,
            adaptiveDailyPlan = adaptivePlan
        )
    }

    fun buildAdaptiveDailyPlan(
        dailyGoalMinutes: Int,
        continueLesson: EduLesson,
        weakTopic: WeakTopicRecommendation?
    ): List<DailyStudyPlanItem> {
        val goal = dailyGoalMinutes.coerceIn(5, 120)
        val items = mutableListOf<DailyStudyPlanItem>()
        items.add(
            DailyStudyPlanItem(
                title = "Core Lesson: ${continueLesson.title}",
                subtitle = "Level ${continueLesson.levelNumber.coerceAtLeast(1)} • Read & take quiz",
                estimatedMinutes = minOf(continueLesson.estimatedMinutes, goal),
                targetLessonId = continueLesson.id,
                targetTab = EducationTab.LEARN
            )
        )
        if (goal >= 15) {
            items.add(
                DailyStudyPlanItem(
                    title = "Arabic Listening & Writing Drill",
                    subtitle = "3 letters/words + slow audio pronunciation",
                    estimatedMinutes = 5,
                    targetTab = EducationTab.ARABIC
                )
            )
        }
        if (goal >= 25 && weakTopic?.recommendedLessonId != null) {
            items.add(
                DailyStudyPlanItem(
                    title = "Revision: ${weakTopic.displayLabel}",
                    subtitle = "Strengthen your weak topic for mastery",
                    estimatedMinutes = 8,
                    targetLessonId = weakTopic.recommendedLessonId,
                    targetTab = EducationTab.LEARN
                )
            )
        } else if (goal >= 25) {
            items.add(
                DailyStudyPlanItem(
                    title = "Flashcards & Daily Knowledge Challenge",
                    subtitle = "Quick memory review of Islamic terms & Arabic",
                    estimatedMinutes = 6,
                    targetTab = EducationTab.LIBRARY
                )
            )
        }
        return items
    }

    fun formatDateKey(epochMillis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(epochMillis))

    fun dailyChallengeForToday(dayOfYear: Int = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)): EduQuestion {
        val list = EducationCatalog.dailyChallenges
        return list[dayOfYear % list.size]
    }
}

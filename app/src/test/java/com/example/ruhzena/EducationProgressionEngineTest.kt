package com.example.ruhzena

import com.example.ruhzena.data.local.EducationExamAttemptEntity
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.data.local.EducationStudyActivityEntity
import com.example.ruhzena.education.data.ArabicAcademyCatalog
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.engine.EducationProgressionEngine
import com.example.ruhzena.education.engine.EducationSearchEngine
import com.example.ruhzena.education.engine.QuestionUserResponse
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.model.EducationMode
import com.example.ruhzena.education.model.UnlockState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EducationProgressionEngineTest {

    @Test
    fun catalogIntegrity_hasAll9Levels_25Prophets_18LibraryCategories_8ArabicStages_andVerifiedSources() {
        assertEquals(9, EducationCatalog.all9Levels.size)
        assertEquals((1..9).toList(), EducationCatalog.all9Levels.map { it.levelNumber })

        assertEquals(25, EducationCatalog.all25Prophets.size)
        assertEquals((1..25).toList(), EducationCatalog.all25Prophets.map { it.orderNumber })
        EducationCatalog.all25Prophets.forEach { prophet ->
            assertTrue("Prophet ${prophet.nameEn} must cite verified sources", prophet.sources.isNotEmpty())
            assertTrue("Prophet ${prophet.nameEn} must have Quran-grounded chapters", prophet.chapters.isNotEmpty())
        }

        assertEquals(18, EducationCatalog.all18LibraryCategories.size)
        assertEquals(8, ArabicAcademyCatalog.all8Stages.size)
        assertTrue("Dictionary should have at least 60 verified entries", ArabicAcademyCatalog.dictionary.size >= 60)

        // Every lesson in the catalog must have verified sources and non-empty structured content
        assertTrue(EducationCatalog.allLessons.size >= 25)
        EducationCatalog.allLessons.forEach { lesson ->
            assertTrue("Lesson ${lesson.id} must have verified sources", lesson.sources.isNotEmpty())
            assertTrue("Lesson ${lesson.id} must have learning objectives", lesson.learningObjectives.isNotEmpty())
            assertTrue("Lesson ${lesson.id} must have structured sections", lesson.sections.isNotEmpty())
            assertTrue("Lesson ${lesson.id} must have summary points", lesson.summaryPoints.isNotEmpty())
        }
    }

    @Test
    fun beginnerModeProgression_locksSubsequentLevelsUntilPreviousLevelExamPassesAt80Percent() {
        val initial = EducationProgressionEngine.computeLevelSnapshots(
            mode = EducationMode.BEGINNER,
            lessonProgress = emptyMap(),
            examAttempts = emptyList(),
            passingThreshold = 80
        )

        assertEquals(UnlockState.CURRENT, initial[0].unlockState)
        assertEquals(UnlockState.UPCOMING, initial[1].unlockState)
        assertEquals(UnlockState.LOCKED, initial[2].unlockState)

        // Failing Level 1 exam with 70% keeps Level 2 upcoming (not unlocked)
        val failedAttempt = EducationExamAttemptEntity(
            examId = EducationProgressionEngine.levelExamId(1),
            examType = "LEVEL_EXAM",
            levelNumber = 1,
            moduleId = "",
            scorePercent = 70,
            passed = false,
            totalQuestions = 10,
            correctCount = 7,
            weakTopicIdsCsv = "tawhid,pillars_of_iman",
            timestamp = 1_000L
        )
        val afterFail = EducationProgressionEngine.computeLevelSnapshots(
            mode = EducationMode.BEGINNER,
            lessonProgress = emptyMap(),
            examAttempts = listOf(failedAttempt),
            passingThreshold = 80
        )
        assertFalse(afterFail[0].levelExamPassed)
        assertEquals(UnlockState.UPCOMING, afterFail[1].unlockState)

        // Retrying and passing Level 1 exam with 85% unlocks Level 2
        val passedAttempt = failedAttempt.copy(scorePercent = 85, passed = true, correctCount = 9, timestamp = 2_000L)
        val afterPass = EducationProgressionEngine.computeLevelSnapshots(
            mode = EducationMode.BEGINNER,
            lessonProgress = emptyMap(),
            examAttempts = listOf(failedAttempt, passedAttempt),
            passingThreshold = 80
        )
        assertTrue(afterPass[0].levelExamPassed)
        assertEquals(UnlockState.COMPLETED, afterPass[0].unlockState)
        assertEquals(UnlockState.CURRENT, afterPass[1].unlockState)
        assertEquals(85, afterPass[0].bestLevelExamScore)
    }

    @Test
    fun experiencedMode_unlocksAllLevelsAndLessonsWithoutLosingBeginnerProgress() {
        val l1Id = EducationCatalog.all9Levels.first().modules.first().lessonIds.first()
        val l9Id = EducationCatalog.all9Levels.last().modules.first().lessonIds.first()
        val progress = mapOf(
            l1Id to EducationLessonProgressEntity(lessonId = l1Id, completed = true, progressPercent = 100)
        )

        val snapshots = EducationProgressionEngine.computeLevelSnapshots(
            mode = EducationMode.EXPERIENCED,
            lessonProgress = progress,
            examAttempts = emptyList()
        )
        assertTrue(snapshots.none { it.unlockState == UnlockState.LOCKED })
        assertTrue(EducationProgressionEngine.isLessonUnlocked(l9Id, EducationMode.EXPERIENCED, snapshots, progress))
        assertEquals(1, snapshots.first().completedLessons)
    }

    @Test
    fun evaluateExam_gradesAllFiveQuestionTypesAndDetectsWeakTopics() {
        val questions = listOf(
            EduQuestion(
                id = "q_mcq",
                type = EduQuestionType.MULTIPLE_CHOICE,
                prompt = "How many daily obligatory prayers are prescribed in Islam?",
                options = listOf("Three", "Five", "Seven"),
                correctOptionIndex = 1,
                explanation = "Five daily obligatory prayers were prescribed.",
                topicTag = "salah_obligations"
            ),
            EduQuestion(
                id = "q_tf",
                type = EduQuestionType.TRUE_FALSE,
                prompt = "Wudu is required before offering Salah.",
                options = listOf("True", "False"),
                correctOptionIndex = 0,
                explanation = "Allah says in Surah Al-Ma'idah 5:6 to perform Wudu before Salah.",
                topicTag = "wudu_rules"
            ),
            EduQuestion(
                id = "q_match",
                type = EduQuestionType.MATCHING,
                prompt = "Match each Arabic term to its meaning.",
                matchingPairs = listOf("Tawhid" to "Oneness of Allah", "Sabr" to "Patience"),
                explanation = "Tawhid means Oneness of Allah; Sabr means patient perseverance.",
                topicTag = "aqeedah_terms"
            ),
            EduQuestion(
                id = "q_order",
                type = EduQuestionType.ORDERING,
                prompt = "Order these core Fard acts of Wudu.",
                correctOrderItems = listOf("Wash face", "Wash arms to elbows", "Wipe head", "Wash feet to ankles"),
                explanation = "Surah Al-Ma'idah 5:6 mentions them in this sequence.",
                topicTag = "wudu_sequence"
            ),
            EduQuestion(
                id = "q_scenario",
                type = EduQuestionType.PRACTICAL_SCENARIO,
                prompt = "You realize after finishing Dhuhr that you had no Wudu. What should you do?",
                options = listOf("Perform Wudu and repeat Dhuhr", "Do nothing", "Perform Sujud Sahw only"),
                correctOptionIndex = 0,
                explanation = "Prayer without Wudu is not accepted (Sahih al-Bukhari 135), so repeat it with Wudu.",
                topicTag = "salah_validity"
            )
        )

        // 4 out of 5 correct = 80% -> PASS with 1 weak topic
        val responsesPass = mapOf(
            "q_mcq" to QuestionUserResponse(selectedOptionIndex = 1),
            "q_tf" to QuestionUserResponse(selectedOptionIndex = 0),
            "q_match" to QuestionUserResponse(selectedMatches = mapOf("Tawhid" to "Oneness of Allah", "Sabr" to "Patience")),
            "q_order" to QuestionUserResponse(orderedItems = listOf("Wash face", "Wash arms to elbows", "Wipe head", "Wash feet to ankles")),
            "q_scenario" to QuestionUserResponse(selectedOptionIndex = 2) // wrong
        )
        val resultPass = EducationProgressionEngine.evaluateExam(
            examId = "test_exam",
            examTitle = "Mixed 5-Type Test",
            questions = questions,
            responses = responsesPass,
            passingThreshold = 80
        )
        assertEquals(80, resultPass.scorePercent)
        assertTrue(resultPass.passed)
        assertEquals(4, resultPass.correctCount)
        assertEquals(listOf("salah_validity"), resultPass.weakTopicTags)

        // 3 out of 5 correct = 60% -> FAIL with 2 weak topics
        val responsesFail = responsesPass + ("q_order" to QuestionUserResponse(orderedItems = listOf("Wash feet to ankles")))
        val resultFail = EducationProgressionEngine.evaluateExam(
            examId = "test_exam",
            examTitle = "Mixed 5-Type Test",
            questions = questions,
            responses = responsesFail,
            passingThreshold = 80
        )
        assertEquals(60, resultFail.scorePercent)
        assertFalse(resultFail.passed)
        assertTrue("wudu_sequence" in resultFail.weakTopicTags)
        assertTrue("salah_validity" in resultFail.weakTopicTags)
    }

    @Test
    fun searchEngine_supportsDiacriticInsensitiveArabicAndUnifiedSevenDomains() {
        // Searching plain Arabic without vowel marks matches vocalized dictionary entry
        val arabicHits = EducationSearchEngine.searchDictionary("سلام")
        assertTrue("Should find Salam without diacritics", arabicHits.any { it.id == "w_salam" })

        val unified = EducationSearchEngine.unifiedSearch("Musa", emptyMap())
        assertTrue("Should find Prophet Musa in 25 Prophets", unified.prophets.any { it.nameEn.contains("Musa", ignoreCase = true) })

        val wuduSearch = EducationSearchEngine.unifiedSearch("Wudu", emptyMap())
        assertTrue("Should find Wudu lessons", wuduSearch.lessons.isNotEmpty())
        assertTrue("Total search results should be positive", wuduSearch.totalCount > 0)
    }

    @Test
    fun studyStreak_countsConsecutiveDaysEndingTodayOrYesterday() {
        val activities = listOf(
            EducationStudyActivityEntity(dateKey = "2026-11-23", minutesStudied = 15, lessonsCompletedCount = 1),
            EducationStudyActivityEntity(dateKey = "2026-11-24", minutesStudied = 10, lessonsCompletedCount = 1),
            EducationStudyActivityEntity(dateKey = "2026-11-25", minutesStudied = 20, quizzesTakenCount = 1)
        )
        assertEquals(3, EducationProgressionEngine.computeStudyStreakDays(activities, todayDateKey = "2026-11-25"))
        // Still 3 if checked the morning of 2026-11-26 before studying today
        assertEquals(3, EducationProgressionEngine.computeStudyStreakDays(activities, todayDateKey = "2026-11-26"))
        // Broken if skipped two full days
        assertEquals(0, EducationProgressionEngine.computeStudyStreakDays(activities, todayDateKey = "2026-11-27"))
    }
}

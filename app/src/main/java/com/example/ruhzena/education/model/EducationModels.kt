package com.example.ruhzena.education.model

enum class EducationMode {
    BEGINNER,
    EXPERIENCED
}

enum class EducationTab(val label: String) {
    HOME("Home"),
    LEARN("Learn"),
    ARABIC("Arabic"),
    LIBRARY("Library"),
    PROGRESS("Progress")
}

enum class SourceType(val badgeLabel: String) {
    QURAN("Quran"),
    HADITH("Hadith"),
    TAFSIR("Tafsir"),
    FIQH("Fiqh"),
    SEERAH("Seerah"),
    HISTORY("History"),
    SCHOLARLY("Scholarly Reference")
}

enum class LessonDifficulty(val label: String) {
    FOUNDATION("Foundation"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class LessonContentType(val label: String) {
    CONCEPT("Core Lesson"),
    PRACTICAL_GUIDE("Step-by-Step Guide"),
    HISTORY_BIOGRAPHY("History & Biography"),
    LANGUAGE("Arabic Language"),
    QA_STUDY("Q&A Study")
}

enum class LessonDiagramType {
    NONE,
    FIVE_PILLARS,
    SIX_ARTICLES,
    WUDU_STEPS,
    SALAH_CYCLE,
    ZAKAT_FLOW,
    SEERAH_TIMELINE,
    FIQH_USUL_TREE,
    ARABIC_SENTENCE_STRUCTURE
}

data class VerifiedSource(
    val title: String,
    val collectionOrAuthor: String,
    val reference: String,
    val hadithGrade: String? = null,
    val type: SourceType,
    val url: String = "",
    val quranSurah: Int? = null,
    val quranAyah: Int? = null
)

data class LessonSection(
    val heading: String,
    val body: String,
    val arabicSnippet: String? = null,
    val transliteration: String? = null,
    val translation: String? = null
)

data class LessonTable(
    val title: String,
    val headers: List<String>,
    val rows: List<List<String>>
)

data class EvidenceNote(
    val label: String, // e.g., "Quranic Evidence", "Hadith Evidence", "Scholarly Note"
    val reference: String,
    val text: String,
    val arabicText: String? = null,
    val quranSurah: Int? = null,
    val quranAyah: Int? = null
)

enum class EduQuestionType {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    MATCHING,
    ORDERING,
    PRACTICAL_SCENARIO
}

data class EduQuestion(
    val id: String,
    val topicTag: String,
    val type: EduQuestionType,
    val prompt: String,
    val options: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val matchingPairs: List<Pair<String, String>> = emptyList(), // Left -> Right correct pairings
    val correctOrderItems: List<String> = emptyList(), // Correct top-to-bottom sequence
    val explanation: String,
    val sourceRef: String = ""
) {
    constructor(
        id: String,
        topicTag: String,
        type: EduQuestionType,
        prompt: String,
        options: List<String>,
        correctOptionIndex: Int,
        explanation: String,
        sourceRef: String
    ) : this(
        id = id,
        topicTag = topicTag,
        type = type,
        prompt = prompt,
        options = options,
        correctOptionIndex = correctOptionIndex,
        matchingPairs = emptyList(),
        correctOrderItems = emptyList(),
        explanation = explanation,
        sourceRef = sourceRef
    )

    constructor(
        id: String,
        topicTag: String,
        type: EduQuestionType,
        prompt: String,
        matchingPairs: List<Pair<String, String>>,
        explanation: String,
        sourceRef: String
    ) : this(
        id = id,
        topicTag = topicTag,
        type = type,
        prompt = prompt,
        options = emptyList(),
        correctOptionIndex = 0,
        matchingPairs = matchingPairs,
        correctOrderItems = emptyList(),
        explanation = explanation,
        sourceRef = sourceRef
    )
}

data class EduLesson(
    val id: String,
    val levelNumber: Int, // 1..9 for Beginner curriculum, 0 for Library-only / specialized lessons
    val moduleId: String,
    val libraryCategoryIds: List<String>,
    val title: String,
    val subtitle: String,
    val subject: String,
    val difficulty: LessonDifficulty,
    val estimatedMinutes: Int,
    val contentType: LessonContentType,
    val introduction: String,
    val learningObjectives: List<String>,
    val sections: List<LessonSection>,
    val stepByStep: List<String> = emptyList(),
    val examplesAndScenarios: List<String> = emptyList(),
    val diagramType: LessonDiagramType = LessonDiagramType.NONE,
    val comparisonTable: LessonTable? = null,
    val importantPoints: List<String> = emptyList(),
    val commonMistakes: List<String> = emptyList(),
    val evidenceNotes: List<EvidenceNote> = emptyList(),
    val scholarlyDifferences: String? = null,
    val summaryPoints: List<String>,
    val linkedArabicWordIds: List<String> = emptyList(),
    val quizQuestions: List<EduQuestion>,
    val sources: List<VerifiedSource>,
    val linksToPrayerCoach: Boolean = false,
    val primaryQuranRef: Pair<Int, Int?>? = null
)

data class EduModule(
    val id: String,
    val levelNumber: Int,
    val orderInLevel: Int,
    val title: String,
    val subtitle: String,
    val lessonIds: List<String>,
    val moduleExamQuestions: List<EduQuestion> = emptyList()
)

data class EduLevel(
    val levelNumber: Int,
    val title: String,
    val subtitle: String,
    val summary: String,
    val iconKey: String,
    val modules: List<EduModule>,
    val levelExamQuestions: List<EduQuestion>
)

data class LibraryCategory(
    val id: String,
    val order: Int,
    val title: String,
    val subtitle: String,
    val iconKey: String,
    val specialTarget: LibrarySpecialTarget = LibrarySpecialTarget.LESSONS
)

enum class LibrarySpecialTarget {
    LESSONS,
    ARABIC_ACADEMY,
    ARABIC_DICTIONARY,
    PROPHET_STORIES,
    SOURCED_QA,
    PRAYER_COACH
}

data class ProphetChapter(
    val title: String,
    val content: String,
    val quranRef: String,
    val surahNumber: Int,
    val ayahNumber: Int? = null
)

data class ProphetBiography(
    val id: String,
    val orderNumber: Int,
    val nameEn: String,
    val nameArabic: String,
    val titleOrRole: String,
    val peopleOrRegion: String,
    val quranMentionsNote: String,
    val background: String,
    val mission: String,
    val chapters: List<ProphetChapter>,
    val keyChallenges: List<String>,
    val practicalLessons: List<String>,
    val sources: List<VerifiedSource>,
    val quizQuestions: List<EduQuestion>
)

data class GlossaryTerm(
    val id: String,
    val term: String,
    val arabic: String,
    val transliteration: String,
    val category: String,
    val definition: String,
    val usageExample: String,
    val sourceRef: String
)

data class SourcedQaItem(
    val id: String,
    val category: String,
    val question: String,
    val conciseAnswer: String,
    val detailedExplanation: String,
    val madhabNote: String? = null,
    val sources: List<VerifiedSource>
)

data class FlashcardItem(
    val id: String,
    val deckId: String,
    val deckTitle: String,
    val frontTitle: String,
    val frontArabic: String? = null,
    val transliteration: String? = null,
    val backAnswer: String,
    val note: String
)

data class ArabicStage(
    val stageNumber: Int,
    val title: String,
    val subtitle: String,
    val description: String,
    val lessons: List<ArabicStageLesson>,
    val practiceQuestions: List<EduQuestion>
)

data class ArabicStageLesson(
    val id: String,
    val stageNumber: Int,
    val title: String,
    val objective: String,
    val explanation: String,
    val examples: List<ArabicExampleItem>,
    val rulesOrTips: List<String>
)

data class ArabicExampleItem(
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val note: String = ""
)

data class ArabicDictionaryEntry(
    val id: String,
    val arabic: String,
    val arabicPlain: String,
    val transliteration: String,
    val english: String,
    val wordType: String, // Noun, Verb, Particle, Phrase, Adjective
    val singular: String? = null,
    val plural: String? = null,
    val root: String? = null,
    val relatedWords: List<String> = emptyList(),
    val exampleArabic: String,
    val exampleTransliteration: String,
    val exampleEnglish: String,
    val category: String, // Everyday, Islamic, Family, Food & Objects, Places, Numbers & Time, Verbs, Adjectives
    val stageNumber: Int = 4
)

enum class UnlockState {
    COMPLETED,
    CURRENT,
    UPCOMING,
    LOCKED
}

data class ExamSubmissionResult(
    val examId: String,
    val examTitle: String,
    val scorePercent: Int,
    val passingThreshold: Int,
    val passed: Boolean,
    val correctCount: Int,
    val totalQuestions: Int,
    val weakTopicTags: List<String>,
    val questionResults: List<QuestionReviewItem>
)

data class QuestionReviewItem(
    val question: EduQuestion,
    val isCorrect: Boolean,
    val userSummary: String,
    val correctSummary: String
)

data class EarnedCertificate(
    val id: String,
    val levelNumber: Int,
    val title: String,
    val earnedAtMillis: Long,
    val scorePercent: Int,
    val disclaimer: String = "This certificate acknowledges completion of structured educational lessons and review assessments within RuhZena. It does not confer religious authority, scholarly certification, or authorization to issue legal verdicts (fatwa)."
)

data class DailyStudyPlanItem(
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val targetLessonId: String? = null,
    val targetTab: EducationTab = EducationTab.LEARN
)

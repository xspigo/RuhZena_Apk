package com.example.ruhzena.education.data

import com.example.ruhzena.education.model.EduLevel
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.EduModule
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.model.EvidenceNote
import com.example.ruhzena.education.model.LessonContentType
import com.example.ruhzena.education.model.LessonDifficulty
import com.example.ruhzena.education.model.LessonSection
import com.example.ruhzena.education.model.ProphetBiography

/**
 * Complete catalog of all 25 Prophets explicitly named in the Noble Quran.
 * Combines full multi-chapter biographies from [ProphetsPart1Catalog] (#1–#13)
 * and [ProphetsPart2Catalog] (#14–#25), strictly grounded in verified Quranic
 * Surah:Ayah references and authentic Hadith/Tafsir without fabricated legends.
 */
object ProphetsCurriculumCatalog {

    val all25Prophets: List<ProphetBiography> =
        ProphetsPart1Catalog.prophets + ProphetsPart2Catalog.prophets

    /**
     * Converts the 25 Prophets into 5 structured Level 8 lessons (5 Prophets per module lesson)
     * PLUS the full interactive 25-Prophet library browser!
     */
    val level8Lessons: List<EduLesson> = listOf(
        buildProphetGroupLesson(
            id = "l8_prophets_1_to_5",
            moduleId = "m8_prophets",
            title = "Early Prophets: Adam, Idris, Nuh, Hud & Salih (AS)",
            subtitle = "Creation, Tawbah, 950 years of patience, and the warnings to 'Ad and Thamud",
            prophets = all25Prophets.subList(0, 5),
            primaryRef = 7 to 23
        ),
        buildProphetGroupLesson(
            id = "l8_prophets_6_to_10",
            moduleId = "m8_prophets",
            title = "Abrahamic Lineage: Ibrahim, Lut, Isma'il, Ishaq & Ya'qub (AS)",
            subtitle = "Pure Tawheed, raising the Ka'bah, keeping promises, and Sabr Jamil",
            prophets = all25Prophets.subList(5, 10),
            primaryRef = 2 to 127
        ),
        buildProphetGroupLesson(
            id = "l8_prophets_11_to_15",
            moduleId = "m8_prophets",
            title = "Trials & Liberation: Yusuf, Ayyub, Shu'ayb, Musa & Harun (AS)",
            subtitle = "Chastity, forgiveness, healing, fair commerce, and parting of the sea",
            prophets = all25Prophets.subList(10, 15),
            primaryRef = 12 to 92
        ),
        buildProphetGroupLesson(
            id = "l8_prophets_16_to_20",
            moduleId = "m8_prophets",
            title = "Wisdom & Steadfastness: Dhul-Kifl, Dawud, Sulayman, Ilyas & Al-Yasa' (AS)",
            subtitle = "Just leadership, gratitude, honest work, and unwavering Tawheed",
            prophets = all25Prophets.subList(15, 20),
            primaryRef = 27 to 19
        ),
        buildProphetGroupLesson(
            id = "l8_prophets_21_to_25",
            moduleId = "m8_prophets",
            title = "Mercy & Finality: Yunus, Zakariyya, Yahya, Isa & Muhammad ﷺ",
            subtitle = "Repentance, answered secret dua, miraculous birth, and the Seal of the Prophets",
            prophets = all25Prophets.subList(20, 25),
            primaryRef = 33 to 21
        )
    )

    private fun buildProphetGroupLesson(
        id: String,
        moduleId: String,
        title: String,
        subtitle: String,
        prophets: List<ProphetBiography>,
        primaryRef: Pair<Int, Int?>
    ): EduLesson {
        return EduLesson(
            id = id,
            levelNumber = 8,
            moduleId = moduleId,
            libraryCategoryIds = listOf("cat_prophet_stories"),
            title = title,
            subtitle = subtitle,
            subject = "Stories of the Prophets",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 18,
            contentType = LessonContentType.HISTORY_BIOGRAPHY,
            introduction = "This complete study unit explores five of the 25 Prophets named in the Noble Quran in chronological, multi-chapter depth—grounded strictly in verified Surah:Ayah citations, Sahih Hadith, and established classical Tafsir.",
            learningObjectives = prophets.map { "Trace the complete journey, verified Quranic chapters, challenges, and enduring lessons of ${it.nameEn}." },
            sections = prophets.map { p ->
                LessonSection(
                    heading = "${p.orderNumber}. ${p.nameEn} (${p.nameArabic}) — ${p.titleOrRole}",
                    body = buildString {
                        append("Region & People: ${p.peopleOrRegion}\n")
                        append("Background: ${p.background}\n\n")
                        append("Mission: ${p.mission}\n\n")
                        p.chapters.forEach { ch ->
                            append("${ch.title} (${ch.quranRef})\n")
                            append("${ch.content}\n\n")
                        }
                        if (p.keyChallenges.isNotEmpty()) {
                            append("Key Challenges:\n")
                            p.keyChallenges.forEach { c -> append("• $c\n") }
                            append("\n")
                        }
                        if (p.practicalLessons.isNotEmpty()) {
                            append("Timeless Lessons:\n")
                            p.practicalLessons.forEach { l -> append("✓ $l\n") }
                        }
                    }.trim()
                )
            },
            importantPoints = prophets.flatMap { it.practicalLessons }.take(6),
            commonMistakes = listOf(
                "Adding unverified folk tales or invented dialogues to Quranic Prophet narratives.",
                "Making disrespectful distinctions between Allah's Prophets—Muslims honor all 25 named Prophets and every messenger sent by Allah (Surah Al-Baqarah 2:285)."
            ),
            evidenceNotes = prophets.mapNotNull { p ->
                val ch = p.chapters.firstOrNull() ?: return@mapNotNull null
                EvidenceNote(
                    label = p.nameEn,
                    reference = ch.quranRef,
                    text = p.quranMentionsNote,
                    quranSurah = ch.surahNumber,
                    quranAyah = ch.ayahNumber
                )
            },
            summaryPoints = prophets.map { "${it.nameEn}: ${it.practicalLessons.first()}" },
            linkedArabicWordIds = listOf("w_rasul", "w_sabr", "w_tawbah", "w_tawheed"),
            quizQuestions = prophets.flatMap { it.quizQuestions }.take(4),
            sources = prophets.flatMap { it.sources }.distinctBy { it.reference }.take(8),
            primaryQuranRef = primaryRef
        )
    }

    val level8: EduLevel = EduLevel(
        levelNumber = 8,
        title = "Stories of the Prophets (All 25)",
        subtitle = "Complete, detailed Quran-verified biographies of all 25 Prophets named in the Noble Quran",
        summary = "Study every single one of the 25 Quranic Prophets in complete multi-chapter depth—from Adam (AS) to Muhammad ﷺ—with authentic Surah:Ayah citations, Sahih Hadith, and timeless moral lessons.",
        iconKey = "PROPHETS",
        modules = listOf(
            EduModule(
                id = "m8_prophets",
                levelNumber = 8,
                orderInLevel = 1,
                title = "All 25 Prophets Named in the Quran",
                subtitle = "5 comprehensive chapters covering Prophets #1–#25",
                lessonIds = level8Lessons.map { it.id }
            )
        ),
        levelExamQuestions = listOf(
            EduQuestion(
                id = "ex_l8_1",
                topicTag = "ulul_azm",
                type = EduQuestionType.MULTIPLE_CHOICE,
                prompt = "Who are the five Great Messengers of Resolve (Ulul-'Azm) highlighted in Surah Al-Ahzab 33:7 and Surah Ash-Shura 42:13?",
                options = listOf(
                    "Nuh, Ibrahim, Musa, Isa, and Muhammad (peace be upon them all)",
                    "Hud, Salih, Lut, Shu'ayb, and Yunus",
                    "Idris, Dhul-Kifl, Al-Yasa', Yahya, and Zakariyya",
                    "Adam, Ishaq, Ya'qub, Dawud, and Sulayman"
                ),
                correctOptionIndex = 0,
                explanation = "The five Ulul-'Azm are Nuh, Ibrahim, Musa, Isa, and Muhammad (peace be upon them all).",
                sourceRef = "Surah Al-Ahzab 33:7; Surah Ash-Shura 42:13"
            ),
            EduQuestion(
                id = "ex_l8_2",
                topicTag = "prophets_matching",
                type = EduQuestionType.MATCHING,
                prompt = "Match each Prophet with the community or signature Quranic theme connected to him:",
                matchingPairs = listOf(
                    "Prophet Hud (AS)" to "Sent to the arrogant people of 'Ad",
                    "Prophet Salih (AS)" to "Sent to Thamud with the miraculous She-Camel",
                    "Prophet Shu'ayb (AS)" to "Called Madyan to honest weights & measures",
                    "Prophet Yunus (AS)" to "Sent to Nineveh; called Allah from the whale"
                ),
                explanation = "Each Prophet addressed his people's specific moral tests while calling to pure Tawheed.",
                sourceRef = "Surah Hud 11; Surah Al-Anbiya 21:87"
            ),
            EduQuestion(
                id = "ex_l8_3",
                topicTag = "prophets_count",
                type = EduQuestionType.MULTIPLE_CHOICE,
                prompt = "How many Prophets are explicitly mentioned by name in the Noble Quran?",
                options = listOf("25 Prophets", "12 Prophets", "10 Prophets", "40 Prophets"),
                correctOptionIndex = 0,
                explanation = "Allah explicitly names 25 Prophets in the Quran (while confirming many others were sent across history — Surah Ghafir 40:78).",
                sourceRef = "Surah Al-An'am 6:83–86; Surah Ghafir 40:78"
            ),
            EduQuestion(
                id = "ex_l8_4",
                topicTag = "prophet_yusuf",
                type = EduQuestionType.TRUE_FALSE,
                prompt = "True or False: Surah Yusuf (12) teaches chastity in hidden temptation, stewardship in leadership, and complete forgiveness when in power.",
                options = listOf("True", "False"),
                correctOptionIndex = 0,
                explanation = "True. Allah calls Surah Yusuf 'the best of stories' (12:3), rich in personal and leadership ethics.",
                sourceRef = "Surah Yusuf 12:3, 23, 92"
            )
        )
    )
}

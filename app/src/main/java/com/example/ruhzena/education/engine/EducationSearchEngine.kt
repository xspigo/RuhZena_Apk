package com.example.ruhzena.education.engine

import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.education.data.ArabicAcademyCatalog
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.model.ArabicDictionaryEntry
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.GlossaryTerm
import com.example.ruhzena.education.model.LessonContentType
import com.example.ruhzena.education.model.LessonDifficulty
import com.example.ruhzena.education.model.LibraryCategory
import com.example.ruhzena.education.model.ProphetBiography
import com.example.ruhzena.education.model.SourcedQaItem

data class UnifiedSearchResults(
    val lessons: List<EduLesson> = emptyList(),
    val categories: List<LibraryCategory> = emptyList(),
    val dictionaryWords: List<ArabicDictionaryEntry> = emptyList(),
    val glossaryTerms: List<GlossaryTerm> = emptyList(),
    val prophets: List<ProphetBiography> = emptyList(),
    val qaItems: List<SourcedQaItem> = emptyList(),
    val savedLessons: List<EduLesson> = emptyList()
) {
    val totalCount: Int
        get() = lessons.size + categories.size + dictionaryWords.size +
            glossaryTerms.size + prophets.size + qaItems.size
}

data class LibraryFilterState(
    val categoryId: String? = null,
    val difficulty: LessonDifficulty? = null,
    val maxMinutes: Int? = null,
    val contentType: LessonContentType? = null,
    val bookmarkedOnly: Boolean = false,
    val offlineOnly: Boolean = false
)

object EducationSearchEngine {

    /**
     * Strips Arabic Harakat (tashkeel) and normalizes Alif/Ta Marbutah variants so users can search
     * Arabic words effortlessly with or without vowel marks.
     */
    fun normalizeArabic(input: String): String {
        val tashkeelRegex = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED]")
        return input
            .replace(tashkeelRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ى', 'ي')
            .replace('ة', 'ه')
            .trim()
    }

    /**
     * Searches the Arabic Dictionary by Arabic (vocalized or plain), English meaning,
     * transliteration, root, or category.
     */
    fun searchDictionary(
        query: String,
        category: String = "All"
    ): List<ArabicDictionaryEntry> {
        val base = if (category == "All" || category.isBlank()) {
            ArabicAcademyCatalog.dictionary
        } else {
            ArabicAcademyCatalog.dictionary.filter { it.category.equals(category, ignoreCase = true) }
        }
        val q = query.trim()
        if (q.isEmpty()) return base
        val qNormAr = normalizeArabic(q)
        return base.filter { entry ->
            entry.english.contains(q, ignoreCase = true) ||
                entry.transliteration.contains(q, ignoreCase = true) ||
                entry.arabic.contains(q) ||
                entry.arabicPlain.contains(qNormAr) ||
                normalizeArabic(entry.arabic).contains(qNormAr) ||
                (entry.root?.contains(qNormAr) == true) ||
                entry.category.contains(q, ignoreCase = true)
        }
    }

    /**
     * Multi-facet filtering for Experienced Mode Knowledge Library lessons.
     */
    fun filterLessons(
        query: String,
        filter: LibraryFilterState,
        progressMap: Map<String, EducationLessonProgressEntity>
    ): List<EduLesson> {
        val q = query.trim()
        return EducationCatalog.allLessons.filter { lesson ->
            val catOk = filter.categoryId == null || filter.categoryId in lesson.libraryCategoryIds
            val diffOk = filter.difficulty == null || lesson.difficulty == filter.difficulty
            val durOk = filter.maxMinutes == null || lesson.estimatedMinutes <= filter.maxMinutes
            val typeOk = filter.contentType == null || lesson.contentType == filter.contentType
            val prog = progressMap[lesson.id]
            val bookmarkedOk = !filter.bookmarkedOnly || prog?.bookmarked == true
            val offlineOk = !filter.offlineOnly || prog?.offlineSaved == true
            val queryOk = q.isEmpty() ||
                lesson.title.contains(q, ignoreCase = true) ||
                lesson.subtitle.contains(q, ignoreCase = true) ||
                lesson.subject.contains(q, ignoreCase = true) ||
                lesson.introduction.contains(q, ignoreCase = true) ||
                lesson.sections.any { it.heading.contains(q, ignoreCase = true) || it.body.contains(q, ignoreCase = true) }

            catOk && diffOk && durOk && typeOk && bookmarkedOk && offlineOk && queryOk
        }
    }

    /**
     * Unified instant search across all 7 Education domains:
     * Lessons, Subjects/Categories, Arabic Dictionary, Islamic Glossary, 25 Prophets, Sourced Q&A, and Saved Lessons.
     */
    fun unifiedSearch(
        query: String,
        progressMap: Map<String, EducationLessonProgressEntity>
    ): UnifiedSearchResults {
        val q = query.trim()
        if (q.isEmpty()) return UnifiedSearchResults()
        val qNormAr = normalizeArabic(q)

        val lessons = EducationCatalog.allLessons.filter { l ->
            l.title.contains(q, ignoreCase = true) ||
                l.subtitle.contains(q, ignoreCase = true) ||
                l.subject.contains(q, ignoreCase = true) ||
                l.introduction.contains(q, ignoreCase = true) ||
                l.sections.any { it.heading.contains(q, ignoreCase = true) || it.body.contains(q, ignoreCase = true) }
        }

        val categories = EducationCatalog.all18LibraryCategories.filter { c ->
            c.title.contains(q, ignoreCase = true) || c.subtitle.contains(q, ignoreCase = true)
        }

        val words = searchDictionary(q)

        val glossary = EducationCatalog.glossaryTerms.filter { g ->
            g.term.contains(q, ignoreCase = true) ||
                g.transliteration.contains(q, ignoreCase = true) ||
                g.definition.contains(q, ignoreCase = true) ||
                normalizeArabic(g.arabic).contains(qNormAr)
        }

        val prophets = EducationCatalog.all25Prophets.filter { p ->
            p.nameEn.contains(q, ignoreCase = true) ||
                normalizeArabic(p.nameArabic).contains(qNormAr) ||
                p.titleOrRole.contains(q, ignoreCase = true) ||
                p.peopleOrRegion.contains(q, ignoreCase = true) ||
                p.mission.contains(q, ignoreCase = true)
        }

        val qaItems = EducationCatalog.sourcedQaList.filter { qa ->
            qa.question.contains(q, ignoreCase = true) ||
                qa.conciseAnswer.contains(q, ignoreCase = true) ||
                qa.category.contains(q, ignoreCase = true)
        }

        val saved = lessons.filter { progressMap[it.id]?.bookmarked == true || progressMap[it.id]?.offlineSaved == true }

        return UnifiedSearchResults(
            lessons = lessons,
            categories = categories,
            dictionaryWords = words,
            glossaryTerms = glossary,
            prophets = prophets,
            qaItems = qaItems,
            savedLessons = saved
        )
    }
}

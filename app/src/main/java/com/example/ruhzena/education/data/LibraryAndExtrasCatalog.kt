package com.example.ruhzena.education.data

import com.example.ruhzena.education.model.EduLevel
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.model.EvidenceNote
import com.example.ruhzena.education.model.FlashcardItem
import com.example.ruhzena.education.model.GlossaryTerm
import com.example.ruhzena.education.model.LessonContentType
import com.example.ruhzena.education.model.LessonDifficulty
import com.example.ruhzena.education.model.LessonSection
import com.example.ruhzena.education.model.LibraryCategory
import com.example.ruhzena.education.model.LibrarySpecialTarget
import com.example.ruhzena.education.model.SourceType
import com.example.ruhzena.education.model.SourcedQaItem
import com.example.ruhzena.education.model.VerifiedSource

/**
 * Experienced Mode 18-Category Open Knowledge Library, Specialized Library Lessons
 * (Companions, Scholars, Quran Studies & Tafsir, Hadith Studies), Islamic Glossary,
 * Sourced Q&A Library, Flashcard Decks, Daily Challenges, and Master EducationCatalog.
 */
object LibraryAndExtrasCatalog {

    val all18LibraryCategories: List<LibraryCategory> = listOf(
        LibraryCategory("cat_foundations", 1, "Islamic Foundations & Aqeedah", "Tawheed, Pillars, Iman, Names of Allah, Qadar & Akhirah", "FOUNDATIONS"),
        LibraryCategory("cat_ibadah", 2, "Ibadah & Worship", "Purpose of worship, daily devotion, Khushu & voluntary acts", "IBADAH"),
        LibraryCategory("cat_purification", 3, "Purification & Salah", "Taharah, Wudu, Ghusl, Tayammum, Salah postures & Visual Coach", "SALAH", LibrarySpecialTarget.LESSONS),
        LibraryCategory("cat_fasting_zakat_hajj", 4, "Fasting, Zakat & Hajj", "Ramadan rules, Nisab & 2.5% Zakat, Umrah & Hajj pillars", "OBLIGATIONS"),
        LibraryCategory("cat_everyday_akhlaq", 5, "Everyday Islamic Life & Akhlaq", "Family, neighbors, speech, anger control, digital & business ethics", "CHARACTER"),
        LibraryCategory("cat_halal_haram", 6, "Halal & Haram", "Principles of permissibility, ethics, contracts & Tawbah", "HALAL"),
        LibraryCategory("cat_arabic_learning", 7, "Arabic Language Learning", "Full 8-Stage Arabic Academy & Interactive Writing Practice", "ARABIC", LibrarySpecialTarget.ARABIC_ACADEMY),
        LibraryCategory("cat_arabic_dictionary", 8, "Arabic Dictionary", "Searchable Arabic-English dictionary with normal & slow audio", "DICTIONARY", LibrarySpecialTarget.ARABIC_DICTIONARY),
        LibraryCategory("cat_prophet_stories", 9, "Prophet Stories (All 25)", "Quran-verified chaptered biographies of all 25 named Prophets", "PROPHETS", LibrarySpecialTarget.PROPHET_STORIES),
        LibraryCategory("cat_seerah", 10, "Seerah of Prophet Muhammad ﷺ", "Makkan era, Hijrah, Madinah, Hudaybiyyah & Farewell Sermon", "SEERAH"),
        LibraryCategory("cat_history", 11, "Islamic History & Civilization", "Rightly Guided Caliphs, scholarship, medicine & science", "HISTORY"),
        LibraryCategory("cat_companions", 12, "Companions of the Prophet (Sahabah)", "Lives & virtues of Abu Bakr, Umar, Khadijah, Aisha, Bilal & more", "COMPANIONS"),
        LibraryCategory("cat_scholars", 13, "Islamic Scholars & Contributions", "Imams of Fiqh, Hadith compilers & pioneers of science", "SCHOLARS"),
        LibraryCategory("cat_fiqh", 14, "Fiqh & Islamic Jurisprudence", "Usul al-Fiqh, 5 rulings, 4 Sunni Madhabs & Adab al-Ikhtilaf", "FIQH"),
        LibraryCategory("cat_hadith", 15, "Hadith Studies", "Isnad & Matn authentication, Sahih/Hasan/Da'if & major collections", "HADITH"),
        LibraryCategory("cat_quran_tafsir", 16, "Quran Studies & Tafsir", "Revelation history, compilation, Tafsir principles & Quran links", "QURAN"),
        LibraryCategory("cat_qa", 17, "Islamic Questions & Answers", "Clear, source-backed answers to everyday faith & worship questions", "QA", LibrarySpecialTarget.SOURCED_QA),
        LibraryCategory("cat_advanced", 18, "Advanced Islamic Studies", "Verification methodology, classical sciences & scholarly ethics", "ADVANCED")
    )

    val extraLibraryLessons: List<EduLesson> = listOf(
        EduLesson(
            id = "lib_companions_sahabah",
            levelNumber = 0,
            moduleId = "m_library",
            libraryCategoryIds = listOf("cat_companions", "cat_seerah", "cat_history"),
            title = "Companions of the Prophet ﷺ (The Noble Sahabah)",
            subtitle = "Exemplars of loyalty, scholarship, courage, and compassion—men and women alike",
            subject = "Companions of the Prophet",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 9,
            contentType = LessonContentType.HISTORY_BIOGRAPHY,
            introduction = "The Companions (Sahabah) witnessed revelation firsthand and carried Islam with extraordinary sacrifice, generosity, and fidelity. Studying both male and female Companions inspires balanced character today.",
            learningObjectives = listOf(
                "Identify key virtues of Khadijah, Abu Bakr, Umar, Aisha, Fatimah, Bilal, and Salman al-Farisi (may Allah be pleased with them).",
                "Understand why Allah praised the Muhajirun and Ansar in Surah At-Tawbah 9:100."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Khadijah bint Khuwaylid & Aisha bint Abi Bakr (RA)",
                    body = "Khadijah (RA) was the very first person to embrace Islam, comforting the Prophet ﷺ after Cave Hira and supporting the early mission with unwavering devotion and wealth (Sahih al-Bukhari 3821). Aisha (RA) became one of Islam's foremost jurists and scholars—narrating over 2,200 Hadiths and teaching senior Companions after the Prophet's passing."
                ),
                LessonSection(
                    heading = "2. Abu Bakr, Umar, Uthman & Ali (RA)",
                    body = "Abu Bakr as-Siddiq (RA) stood beside the Prophet ﷺ in the cave during Hijrah (Surah At-Tawbah 9:40). Umar ibn al-Khattab (RA) exemplified fearless justice and humility. Uthman ibn Affan (RA) was celebrated for modesty and financing the well of Rumah for Madinah's public water. Ali ibn Abi Talib (RA) combined youthful courage, profound eloquence, and deep knowledge of the Quran."
                ),
                LessonSection(
                    heading = "3. Bilal ibn Rabah & Salman al-Farisi (RA)",
                    body = "Bilal (RA), once enslaved in Makkah, endured scorching heat repeating 'Ahad, Ahad' (One, One) and became Islam's very first Muezzin (caller to prayer) in Madinah. Salman al-Farisi (RA) journeyed across lands searching for truth and introduced the protective trench strategy at the Battle of Khandaq—demonstrating the universal, multi-ethnic brotherhood of Islam."
                )
            ),
            importantPoints = listOf("Both women and men among the Companions led in scholarship, charity, courage, and preservation of the Sunnah."),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah At-Tawbah 9:100", "Allah declares His pleasure with the foremost Muhajirun, Ansar, and those who follow them in excellence.", quranSurah = 9, quranAyah = 100),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 3651", "Prophet Muhammad ﷺ said: 'The best of people are my generation, then those who follow them, then those who follow them.'")
            ),
            summaryPoints = listOf(
                "The Sahabah modeled diversity, scholarship, charity, and steadfast loyalty.",
                "Honoring the Companions means emulating their sincerity and love for Allah and His Messenger."
            ),
            linkedArabicWordIds = listOf("w_ummah", "w_sabr", "w_amanah"),
            quizQuestions = listOf(
                EduQuestion("q_lib_comp1", "companions", EduQuestionType.MATCHING, "Match each Companion with their celebrated legacy:", listOf("Khadijah (RA)" to "First believer & steadfast supporter in Makkah", "Aisha (RA)" to "Foremost female scholar & narrator of 2,200+ Hadiths", "Bilal ibn Rabah (RA)" to "First Muezzin of Islam"), "The Sahabah included extraordinary men and women from diverse backgrounds.", "Sahih al-Bukhari 3821")
            ),
            sources = listOf(
                VerifiedSource("Surah At-Tawbah 9:100", "The Noble Quran", "9:100", null, SourceType.QURAN, "https://quran.com/9/100", 9, 100),
                VerifiedSource("Virtues of the Companions", "Sahih al-Bukhari", "Hadith 3651 & 3821", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3651")
            ),
            primaryQuranRef = 9 to 100
        ),

        EduLesson(
            id = "lib_scholars_contributions",
            levelNumber = 0,
            moduleId = "m_library",
            libraryCategoryIds = listOf("cat_scholars", "cat_history"),
            title = "Great Islamic Scholars & Contributions to Human Knowledge",
            subtitle = "Hadith masters, jurists, and Muslim pioneers in mathematics, optics, medicine & education",
            subject = "Islamic Scholars",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 9,
            contentType = LessonContentType.HISTORY_BIOGRAPHY,
            introduction = "Inspired by the Quran's opening command 'Iqra' (Read!), Islamic civilization produced legendary scholars who safeguarded religious sciences while pioneering fields that shaped modern global science and education.",
            learningObjectives = listOf(
                "Recognize the major Hadith compilers (Imam al-Bukhari, Imam Muslim, etc.) and classical scholars.",
                "Appreciate documented Muslim contributions to algebra, optics, medicine, and higher education."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Preservers of Hadith & Islamic Sciences",
                    body = "• Imam Muhammad ibn Isma'il al-Bukhari (194–256 AH): Traveled thousands of miles across Bukhara, Makkah, Madinah, Syria, Iraq, and Egypt for 16 years to compile Sahih al-Bukhari—widely regarded as the most authentic book after the Quran.\n• Imam Muslim ibn al-Hajjaj (204–261 AH): Compiled Sahih Muslim with extraordinary structural organization.\n• Imam an-Nawawi (631–676 AH): Authored Riyad as-Salihin and Forty Hadith, illuminating Prophetic ethics worldwide.\n• Imam al-Ghazali (450–505 AH): Bridged jurisprudence, ethics, and inner spiritual purification."
                ),
                LessonSection(
                    heading = "2. Pioneers of Science, Medicine & Universities",
                    body = "• Fatima al-Fihri (9th century, Fez, Morocco): Founded Al-Qarawiyyin (859 CE), recognized by UNESCO as the oldest continually operating degree-granting institution of higher learning.\n• Muhammad ibn Musa al-Khwarizmi (c. 780–850 CE): Authored foundational treatises on Algebra ('Al-Jabr') and algorithms.\n• Ibn al-Haytham (Alhazen, 965–1040 CE): Pioneered experimental scientific method and modern optics (Kitab al-Manazir).\n• Ibn Sina (Avicenna) & Al-Razi (Rhazes): Authored landmark medical encyclopedias used across Asia and Europe for centuries."
                )
            ),
            importantPoints = listOf("In Islam, sincere pursuit of beneficial worldly science and deep study of revelation complement rather than contradict each other."),
            evidenceNotes = listOf(
                EvidenceNote("Hadith Evidence", "Sahih Muslim 2699", "Prophet Muhammad ﷺ said: 'Whoever travels a path in search of knowledge, Allah will make easy for him a path to Paradise.'")
            ),
            summaryPoints = listOf(
                "Classical Islamic scholars maintained unmatched rigor in both religious and empirical sciences.",
                "Seeking beneficial knowledge is a lifelong act of worship."
            ),
            linkedArabicWordIds = listOf("w_ilm", "w_hadith", "w_fiqh"),
            quizQuestions = listOf(
                EduQuestion("q_lib_sch1", "scholars", EduQuestionType.MATCHING, "Match each historic figure with their verified contribution:", listOf("Imam al-Bukhari" to "Compiled Sahih al-Bukhari over 16 years", "Fatima al-Fihri" to "Founded Al-Qarawiyyin (859 CE)", "Al-Khwarizmi" to "Pioneered Algebra (Al-Jabr) & algorithms", "Ibn al-Haytham" to "Experimental method & Kitab al-Manazir (Optics)"), "Muslim men and women shaped both sacred sciences and global knowledge.", "Historical Record")
            ),
            sources = listOf(
                VerifiedSource("Virtue of Seeking Knowledge", "Sahih Muslim", "Hadith 2699", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:2699"),
                VerifiedSource("Siyar A'lam an-Nubala", "Imam adh-Dhahabi", "Biographies of Classical Scholars", null, SourceType.HISTORY)
            ),
            primaryQuranRef = 96 to 1
        ),

        EduLesson(
            id = "lib_quran_sciences_tafsir",
            levelNumber = 0,
            moduleId = "m_library",
            libraryCategoryIds = listOf("cat_quran_tafsir", "cat_advanced"),
            title = "Quran Studies: Revelation, Preservation & Tafsir Basics",
            subtitle = "How the Quran was revealed over 23 years, preserved word-for-word, and studied responsibly",
            subject = "Quran Studies & Tafsir",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 9,
            contentType = LessonContentType.CONCEPT,
            introduction = "While RuhZena's dedicated Deen → Quran section lets you read, listen to, and bookmark all 114 Surahs, this educational guide teaches the sciences of the Quran ('Ulum al-Quran): how it was revealed, preserved, and interpreted accurately.",
            learningObjectives = listOf(
                "Distinguish Makkan vs. Madinan Surahs and their primary themes.",
                "Trace the three stages of Quranic preservation (Prophetic era, Abu Bakr, Uthman).",
                "Apply responsible reading habits when studying translations and Tafsir."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Gradual Revelation Over 23 Years",
                    body = "Revealed gradually from Allah through Angel Jibril to Prophet Muhammad ﷺ over 23 years (Surah Al-Isra 17:106), the Quran consists of 114 Surahs:\n• Makkan Surahs (revealed before Hijrah): Typically concise, poetic, and focused on Tawheed, the Hereafter, stories of earlier Prophets, and steadfast faith.\n• Madinan Surahs (revealed after Hijrah): Often longer, addressing family law, charity, social justice, worship regulations, and community life."
                ),
                LessonSection(
                    heading = "2. Miraculous Dual Preservation (Memory & Writing)",
                    body = "Allah promised: 'Indeed, it is We who sent down the Reminder, and indeed, We will be its guardian' (Surah Al-Hijr 15:9). The Quran was preserved simultaneously through mass memorization (Huffaz) AND written dictation supervised by the Prophet ﷺ (such as Zayd ibn Thabit), compiled into a single bound volume under Abu Bakr (RA), and standardized for global distribution under Uthman (RA) (Sahih al-Bukhari 4986–4987)."
                )
            ),
            importantPoints = listOf("Tap the Quran Reference link below anytime to jump directly to RuhZena's built-in Quran Reader without duplicating Surahs here."),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Al-Hijr 15:9", "Allah's explicit promise to guard and preserve the Quran.", quranSurah = 15, quranAyah = 9),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 4986–4987", "Authentic historical narration of the compilation under Abu Bakr and standardization under Uthman.")
            ),
            summaryPoints = listOf(
                "The Quran was preserved through both mass memorization and carefully verified manuscripts.",
                "Understanding Makkan vs. Madinan context deepens comprehension of Surah themes."
            ),
            linkedArabicWordIds = listOf("w_quran", "w_tafsir", "w_ilm"),
            quizQuestions = listOf(
                EduQuestion("q_lib_qur1", "quran_sciences", EduQuestionType.MULTIPLE_CHOICE, "What is the primary thematic focus of most Makkan Surahs?", listOf("Tawheed, the Hereafter, moral integrity, and perseverance", "Detailed military treaties only", "Commercial banking statutes", "Grammar rules"), 0, "Makkan Surahs built unshakeable Aqeedah and character over 13 years before Madinan legal detail.", "Ulum al-Quran")
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Hijr 15:9", "The Noble Quran", "15:9", null, SourceType.QURAN, "https://quran.com/15/9", 15, 9),
                VerifiedSource("Compilation of the Quran", "Sahih al-Bukhari", "Hadith 4986–4987", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:4986")
            ),
            primaryQuranRef = 15 to 9
        )
    )

    val glossaryTerms: List<GlossaryTerm> = listOf(
        GlossaryTerm("g_tawheed", "Tawheed", "التَّوْحِيد", "Tawḥīd", "Aqeedah", "The absolute Oneness of Allah in Lordship, Worship, and Names & Attributes.", "Every Prophet began by calling to Tawheed.", "Surah Al-Ikhlas 112"),
        GlossaryTerm("g_taqwa", "Taqwa", "التَّقْوَى", "Taqwā", "Spirituality", "Mindful consciousness of Allah that inspires obedience and shields from wrongdoing.", "Fasting Ramadan is prescribed to cultivate Taqwa.", "Surah Al-Baqarah 2:183"),
        GlossaryTerm("g_ihsan", "Ihsan", "الإِحْسَان", "Iḥsān", "Spirituality", "Worshipping Allah as though you see Him, knowing He always sees you; moral excellence.", "Speaking gently to parents is a form of Ihsan.", "Sahih Muslim 8"),
        GlossaryTerm("g_niyyah", "Niyyah", "النِّيَّة", "Niyyah", "Worship", "Sincere heartfelt intention before performing an act of worship or righteous deed.", "Niyyah distinguishes habitual washing from Wudu.", "Sahih al-Bukhari 1"),
        GlossaryTerm("g_taharah", "Taharah", "الطَّهَارَة", "Ṭahārah", "Purification", "Physical and ritual cleanliness required before Salah.", "Purity (Taharah) is half of faith.", "Sahih Muslim 223"),
        GlossaryTerm("g_wudu", "Wudu", "الْوُضُوء", "Wuḍū'", "Purification", "Ritual ablution washing face, arms to elbows, wiping head, and washing feet to ankles.", "Perform Wudu calmly without wasting water.", "Surah Al-Ma'idah 5:6"),
        GlossaryTerm("g_ghusl", "Ghusl", "الْغُسْل", "Ghusl", "Purification", "Full-body ritual washing required after major ritual impurity (Janabah, menstruation, etc.).", "Ghusl is also Sunnah before Jumu'ah prayer.", "Surah Al-Ma'idah 5:6"),
        GlossaryTerm("g_tayammum", "Tayammum", "التَّيَمُّم", "Tayammum", "Purification", "Dry ritual purification with clean earth when water is unavailable or medically harmful.", "Tayammum demonstrates Islamic ease in hardship.", "Surah Al-Ma'idah 5:6"),
        GlossaryTerm("g_tumaninah", "Tuma'ninah", "الطُّمَأْنِينَة", "Ṭuma'nīnah", "Salah", "Calm physical and mental stillness in each posture of Salah until joints settle.", "Never rush Ruku' or Sujud without Tuma'ninah.", "Sahih al-Bukhari 757"),
        GlossaryTerm("g_khushu", "Khushu'", "الْخُشُوع", "Khushū'", "Salah", "Humble presence of heart and serenity during prayer.", "Successful are the believers who have Khushu' in their Salah.", "Surah Al-Mu'minun 23:1–2"),
        GlossaryTerm("g_qasr", "Qasr", "الْقَصْر", "Qaṣr", "Salah", "Shortening 4-rak'ah obligatory prayers (Dhuhr, Asr, Isha) to 2 rak'ahs while traveling.", "Qasr is a charitable gift from Allah to travelers.", "Surah An-Nisa 4:101"),
        GlossaryTerm("g_qada", "Qada", "الْقَضَاء", "Qaḍā'", "Worship", "Making up a missed obligatory prayer or missed Ramadan fast day.", "Pray a forgotten Salah immediately upon remembering (Qada).", "Sahih al-Bukhari 597"),
        GlossaryTerm("g_nisab", "Nisab", "النِّصَاب", "Niṣāb", "Zakat", "Minimum threshold of eligible wealth (85g gold or 595g silver equivalent) above which Zakat becomes due.", "Zakat applies once net wealth stays above Nisab for a lunar year.", "Classical Fiqh"),
        GlossaryTerm("g_hawl", "Hawl", "الْحَوْل", "Ḥawl", "Zakat", "One complete Islamic lunar year of owning Zakatable wealth at or above Nisab.", "Calculate your Zakat annually on your Hawl date.", "Sunan Abi Dawud 1573"),
        GlossaryTerm("g_sabr", "Sabr", "الصَّبْر", "Ṣabr", "Character", "Steadfastness in obedience, restraint from sin, and dignified endurance during trials.", "Prophet Ya'qub modeled Sabr Jamil (beautiful patience).", "Surah Yusuf 12:83"),
        GlossaryTerm("g_shukr", "Shukr", "الشُّكْر", "Shukr", "Character", "Gratitude expressed by heart, tongue, and using blessings responsibly.", "If you are grateful, I will surely increase you.", "Surah Ibrahim 14:7"),
        GlossaryTerm("g_tawbah", "Tawbah", "التَّوْبَة", "Tawbah", "Spirituality", "Returning sincerely to Allah: stopping sin, feeling remorse, resolving not to repeat, and restoring human rights.", "Allah loves those who constantly turn in Tawbah.", "Surah Al-Baqarah 2:222"),
        GlossaryTerm("g_ghibah", "Ghibah", "الْغِيبَة", "Ghībah", "Character", "Backbiting—mentioning a true flaw about someone in their absence that they would dislike.", "Avoid Ghibah even in group chats.", "Sahih Muslim 2589"),
        GlossaryTerm("g_amanah", "Amanah", "الأَمَانَة", "Amānah", "Character", "Trustworthiness, keeping secrets, honoring promises, and caring for responsibilities.", "Prophet Muhammad ﷺ was known as Al-Amin.", "Surah An-Nisa 4:58"),
        GlossaryTerm("g_fiqh", "Fiqh", "الْفِقْه", "Fiqh", "Islamic Sciences", "Deep practical understanding of Islamic legal rulings derived from verified evidences.", "Fiqh organizes worship and daily ethics clearly.", "Sahih al-Bukhari 71"),
        GlossaryTerm("g_usul", "Usul al-Fiqh", "أُصُول الْفِقْه", "Uṣūl al-Fiqh", "Islamic Sciences", "The disciplined methodology governing how scholars derive rulings from Quran, Sunnah, Ijma', and Qiyas.", "Imam ash-Shafi'i codified Usul al-Fiqh in Ar-Risalah.", "Ar-Risalah"),
        GlossaryTerm("g_isnad", "Isnad", "الإِسْنَاد", "Isnād", "Hadith Sciences", "The verified chain of narrators transmitting a Hadith back to Prophet Muhammad ﷺ.", "Hadith scholars inspected every narrator in the Isnad.", "Ibn al-Salah"),
        GlossaryTerm("g_matn", "Matn", "الْمَتْن", "Matn", "Hadith Sciences", "The actual spoken or reported text content of a Hadith.", "Authenticity evaluates both Isnad and Matn.", "Ibn al-Salah"),
        GlossaryTerm("g_ikhtilaf", "Ikhtilaf", "الِاخْتِلَاف", "Ikhtilāf", "Islamic Sciences", "Legitimate scholarly difference of opinion on secondary legal matters within recognized methodology.", "Adab al-Ikhtilaf preserves Muslim unity and respect.", "Classical Fiqh"),
        GlossaryTerm("g_qadar", "Al-Qadar", "الْقَدَر", "Al-Qadar", "Aqeedah", "Divine Decree—Allah's Knowledge, Writing, Will, and Creation of all things with wisdom.", "We take wise means while trusting Allah's Qadar.", "Sahih Muslim 8 & 2664"),
        GlossaryTerm("g_sarf", "Sarf", "الصَّرْف", "Ṣarf", "Arabic Language", "Arabic morphology—how words and verbs are derived systematically from 3-letter roots.", "Learning Sarf unlocks word families from one root.", "Arabic Academy Stage 8"),
        GlossaryTerm("g_nahw", "Nahw", "النَّحْو", "Naḥw", "Arabic Language", "Arabic syntax—sentence structure and grammatical case endings (I'rab).", "Nahw helps distinguish subject and object accurately.", "Arabic Academy Stage 5")
    )

    val sourcedQaList: List<SourcedQaItem> = listOf(
        SourcedQaItem(
            id = "qa_1",
            category = "Salah & Worship",
            question = "I am a beginner and haven't memorized Surah Al-Fatihah in Arabic yet—can I still start praying?",
            conciseAnswer = "Yes! Never delay starting Salah while you learn. Begin praying immediately while learning Surah Al-Fatihah step-by-step.",
            detailedExplanation = "Prophet Muhammad ﷺ taught a companion who could not yet memorize the Quran to recite simple phrases of remembrance (SubhanAllah, Alhamdulillah, La ilaha illallah, Allahu Akbar) until he learned Al-Fatihah (Sunan Abi Dawud 832, Hasan). In the meantime, practice Surah Al-Fatihah daily using RuhZena's Quran audio reciter until you recite it comfortably.",
            madhabNote = "All four schools agree that a new learner must never abandon Salah during the learning phase and should diligently learn Al-Fatihah as soon as able.",
            sources = listOf(
                VerifiedSource("Concession While Learning Quran for Salah", "Sunan Abi Dawud", "Hadith 832", "Hasan", SourceType.HADITH, "https://sunnah.com/abudawud:832")
            )
        ),
        SourcedQaItem(
            id = "qa_2",
            category = "Purification",
            question = "Does wearing regular socks allow wiping over them (Mash) during Wudu?",
            conciseAnswer = "Wiping over leather socks (Khuffayn) is universally agreed upon; wiping over thick, sturdy non-transparent socks (Jawrabayn) is permitted by many scholars with specific conditions.",
            detailedExplanation = "To wipe over socks (Mash 'alal-Khuffayn/Jawrabayn), you must have put them on while already in complete Wudu (having washed the feet). Residents may wipe for 24 hours from the first wipe after breaking Wudu, and travelers for 72 hours (Sahih Muslim 276). Wiping applies only to minor Wudu—never Ghusl.",
            madhabNote = "Hanbali and many contemporary scholars allow wiping over thick, durable cotton/wool socks that cover the ankles and stay up on their own; Shafi'i, Maliki, and classical Hanafi schools require waterproof/leather-like thickness (Khuff/thick durable Jawrab).",
            sources = listOf(
                VerifiedSource("Duration of Wiping Over Socks", "Sahih Muslim", "Hadith 276", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:276")
            )
        ),
        SourcedQaItem(
            id = "qa_3",
            category = "Everyday Life & Character",
            question = "How do I handle repeated intrusive doubts (Waswasah) about whether my Wudu or prayer broke?",
            conciseAnswer = "Ignore baseless doubts completely and act strictly on certainty.",
            detailedExplanation = "When a man complained to Prophet Muhammad ﷺ about imagining he broke Wudu during Salah, the Prophet ﷺ said: 'He should not leave his prayer unless he hears a sound or notices an odor' (Sahih al-Bukhari 137; Sahih Muslim 361). From this Hadith, jurists established the great principle: 'Certainty is not removed by doubt.' Ignoring waswasah weakens and cures it over time.",
            sources = listOf(
                VerifiedSource("Certainty Overrules Doubt in Wudu", "Sahih al-Bukhari", "Hadith 137", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:137")
            )
        ),
        SourcedQaItem(
            id = "qa_4",
            category = "Fasting & Ramadan",
            question = "Does using a toothbrush or Miswak during Ramadan break my fast?",
            conciseAnswer = "No—brushing gently or using a Miswak does not break the fast as long as you do not swallow toothpaste or water.",
            detailedExplanation = "Prophet Muhammad ﷺ used the Miswak frequently while fasting (reported in Sahih al-Bukhari, Book of Fasting). If using toothpaste during fasting hours, use only a tiny amount, be very careful not to swallow any foam, and rinse thoroughly—or brush right after Suhoor and after Iftar to be extra cautious.",
            sources = listOf(
                VerifiedSource("Miswak While Fasting", "Sahih al-Bukhari", "Book of Fasting (Chapter 27)", "Sahih", SourceType.HADITH)
            )
        ),
        SourcedQaItem(
            id = "qa_5",
            category = "Halal & Haram",
            question = "Why do Muslims follow different Madhabs (Hanafi, Maliki, Shafi'i, Hanbali)—does that mean Islam is divided?",
            conciseAnswer = "No! The four Sunni Madhabs are unified on the Quran, Creed, and Five Pillars, differing only on valid secondary juristic details.",
            detailedExplanation = "Just as skilled doctors or legal jurists may apply sound methodology slightly differently to nuanced cases, the four founding Imams applied rigorous Quranic and Sunnah principles to everyday life. All four respected each other deeply and form one united scholarly heritage.",
            sources = listOf(
                VerifiedSource("Reward of Scholarly Ijtihad", "Sahih al-Bukhari", "Hadith 7352", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:7352")
            )
        ),
        SourcedQaItem(
            id = "qa_6",
            category = "Aqeedah & Beliefs",
            question = "If someone made serious mistakes in the past, will Allah truly forgive them if they turn back now?",
            conciseAnswer = "Yes—Allah's mercy is infinitely greater than any past sin when one turns to Him in sincere Tawbah.",
            detailedExplanation = "Allah speaks directly to every repentant heart in Surah Az-Zumar (39:53): 'Say: O My servants who have transgressed against themselves, do not despair of the mercy of Allah. Indeed, Allah forgives all sins. Indeed, it is He who is the Forgiving, the Merciful.' Stop the sin, regret it sincerely, resolve to move forward cleanly, and restore any person's right if owed.",
            sources = listOf(
                VerifiedSource("Surah Az-Zumar 39:53", "The Noble Quran", "39:53", null, SourceType.QURAN, "https://quran.com/39/53", 39, 53)
            )
        )
    )

    val flashcardDecks: List<FlashcardItem> = buildList {
        // Deck 1: Essential Arabic Vocabulary (from dictionary)
        ArabicAcademyCatalog.dictionary.take(24).forEach { w ->
            add(
                FlashcardItem(
                    id = "fc_${w.id}",
                    deckId = "deck_arabic_vocab",
                    deckTitle = "Essential Arabic Vocabulary",
                    frontTitle = w.transliteration,
                    frontArabic = w.arabic,
                    transliteration = w.transliteration,
                    backAnswer = w.english,
                    note = "Root: ${w.root ?: "—"} • Example: ${w.exampleArabic} (${w.exampleEnglish})"
                )
            )
        }
        // Deck 2: Islamic Terminology (from glossary)
        glossaryTerms.forEach { g ->
            add(
                FlashcardItem(
                    id = "fc_${g.id}",
                    deckId = "deck_islamic_terms",
                    deckTitle = "Islamic Terminology & Fiqh",
                    frontTitle = g.term,
                    frontArabic = g.arabic,
                    transliteration = g.transliteration,
                    backAnswer = g.definition,
                    note = "${g.usageExample} (${g.sourceRef})"
                )
            )
        }
        // Deck 3: 25 Quranic Prophets Quick Review
        ProphetsCurriculumCatalog.all25Prophets.forEach { p ->
            add(
                FlashcardItem(
                    id = "fc_${p.id}",
                    deckId = "deck_prophets",
                    deckTitle = "All 25 Quranic Prophets",
                    frontTitle = p.nameEn,
                    frontArabic = p.nameArabic,
                    transliteration = p.titleOrRole,
                    backAnswer = "${p.peopleOrRegion} — ${p.mission}",
                    note = p.practicalLessons.firstOrNull().orEmpty()
                )
            )
        }
    }

    val dailyKnowledgeChallenges: List<EduQuestion> = listOf(
        EduQuestion("dc_1", "five_pillars", EduQuestionType.MULTIPLE_CHOICE, "How many total obligatory (Fard) rak'ahs are performed daily across the five prayers?", listOf("17 rak'ahs", "12 rak'ahs", "20 rak'ahs", "15 rak'ahs"), 0, "Fajr (2) + Dhuhr (4) + Asr (4) + Maghrib (3) + Isha (4) = 17 Fard rak'ahs.", "Sahih al-Bukhari 350"),
        EduQuestion("dc_2", "hadith_jibril", EduQuestionType.MULTIPLE_CHOICE, "In the Hadith of Jibril (Sahih Muslim 8), worshipping Allah as though you see Him is called:", listOf("Ihsan", "Qiyas", "Ijma'", "Qasr"), 0, "Ihsan is spiritual excellence and constant awareness of Allah.", "Sahih Muslim 8"),
        EduQuestion("dc_3", "prophet_yunus", EduQuestionType.MULTIPLE_CHOICE, "Which Prophet called upon Allah inside the belly of a whale with 'La ilaha illa Anta Subhanaka inni kuntu minaz-zalimin'?", listOf("Prophet Yunus (AS)", "Prophet Hud (AS)", "Prophet Salih (AS)", "Prophet Idris (AS)"), 0, "Surah Al-Anbiya 21:87 preserves Prophet Yunus's timeless supplication.", "Surah Al-Anbiya 21:87"),
        EduQuestion("dc_4", "wudu_basics", EduQuestionType.TRUE_FALSE, "True or False: Leaving the back of the heels dry during Wudu is acceptable as long as the toes get wet.", listOf("True", "False"), 1, "False. Prophet Muhammad ﷺ warned strictly against leaving heels dry (Sahih al-Bukhari 60).", "Sahih al-Bukhari 60"),
        EduQuestion("dc_5", "arabic_sarf", EduQuestionType.MULTIPLE_CHOICE, "What is the 3-letter Arabic root behind إِسْلَام (Islam), سَلَام (Peace), and مُسْلِم (Muslim)?", listOf("س - ل - م (s-l-m)", "ع - ل - م ('-l-m)", "ك - ت - ب (k-t-b)", "ق - ر - أ (q-r-')"), 0, "All three share the root s-l-m carrying meanings of peace, wholeness, and submission.", "Arabic Morphology"),
        EduQuestion("dc_6", "backbiting", EduQuestionType.TRUE_FALSE, "True or False: Saying something TRUE about a person behind their back that they would dislike is still backbiting (Ghibah).", listOf("True", "False"), 0, "True. Clarified directly in Sahih Muslim 2589.", "Sahih Muslim 2589"),
        EduQuestion("dc_7", "zakat_basics", EduQuestionType.MULTIPLE_CHOICE, "Which Quranic verse specifies the eight categories of eligible Zakat recipients?", listOf("Surah At-Tawbah 9:60", "Surah Al-Fil 105:1", "Surah Al-Ikhlas 112:1", "Surah An-Nas 114:1"), 0, "Surah At-Tawbah 9:60 enumerates all eight categories clearly.", "Surah At-Tawbah 9:60")
    )
}

/**
 * Single authoritative registry aggregating all 9 Beginner Levels, all lessons,
 * all 18 Experienced Mode Library Categories, all 25 Prophets, all 8 Arabic Stages,
 * Arabic Dictionary, Glossary, Sourced Q&A, and Flashcards.
 */
object EducationCatalog {

    val all9Levels: List<EduLevel> = listOf(
        BeginnerCurriculumFoundations.levels[0], // Level 1
        BeginnerCurriculumFoundations.levels[1], // Level 2
        BeginnerCurriculumFoundations.levels[2], // Level 3
        BeginnerCurriculumLifeAndBeliefs.levels[0], // Level 4
        BeginnerCurriculumLifeAndBeliefs.levels[1], // Level 5
        BeginnerCurriculumLifeAndBeliefs.levels[2], // Level 6
        BeginnerCurriculumHistoryAndAdvanced.level7, // Level 7
        ProphetsCurriculumCatalog.level8, // Level 8 (All 25 Prophets)
        BeginnerCurriculumHistoryAndAdvanced.level9 // Level 9
    )

    val allLessons: List<EduLesson> =
        BeginnerCurriculumFoundations.lessons +
            BeginnerCurriculumLifeAndBeliefs.lessons +
            BeginnerCurriculumHistoryAndAdvanced.lessons +
            ProphetsCurriculumCatalog.level8Lessons +
            LibraryAndExtrasCatalog.extraLibraryLessons

    val beginnerCurriculumLessons: List<EduLesson> =
        allLessons.filter { it.levelNumber in 1..9 }

    val all18LibraryCategories: List<LibraryCategory> = LibraryAndExtrasCatalog.all18LibraryCategories
    val all25Prophets = ProphetsCurriculumCatalog.all25Prophets
    val all8ArabicStages = ArabicAcademyCatalog.all8Stages
    val arabicDictionary = ArabicAcademyCatalog.dictionary
    val glossaryTerms = LibraryAndExtrasCatalog.glossaryTerms
    val sourcedQaList = LibraryAndExtrasCatalog.sourcedQaList
    val flashcardDecks = LibraryAndExtrasCatalog.flashcardDecks
    val dailyChallenges = LibraryAndExtrasCatalog.dailyKnowledgeChallenges

    fun findLessonById(lessonId: String): EduLesson? = allLessons.firstOrNull { it.id == lessonId }

    fun findLevel(levelNumber: Int): EduLevel? = all9Levels.firstOrNull { it.levelNumber == levelNumber }

    fun lessonsForLevel(levelNumber: Int): List<EduLesson> {
        val level = findLevel(levelNumber) ?: return emptyList()
        val ids = level.modules.flatMap { it.lessonIds }
        return ids.mapNotNull { findLessonById(it) }
    }

    fun lessonsForCategory(categoryId: String): List<EduLesson> =
        allLessons.filter { categoryId in it.libraryCategoryIds }

    fun findProphetById(prophetId: String) = all25Prophets.firstOrNull { it.id == prophetId }
}

package com.example.ruhzena.education.data

import com.example.ruhzena.education.model.EduLevel
import com.example.ruhzena.education.model.EduLesson
import com.example.ruhzena.education.model.EduModule
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.education.model.EvidenceNote
import com.example.ruhzena.education.model.LessonContentType
import com.example.ruhzena.education.model.LessonDiagramType
import com.example.ruhzena.education.model.LessonDifficulty
import com.example.ruhzena.education.model.LessonSection
import com.example.ruhzena.education.model.LessonTable
import com.example.ruhzena.education.model.SourceType
import com.example.ruhzena.education.model.VerifiedSource

object BeginnerCurriculumFoundations {

    val lessons: List<EduLesson> = listOf(
        // ==================== LEVEL 1: ISLAMIC FOUNDATIONS ====================
        EduLesson(
            id = "l1_intro_islam",
            levelNumber = 1,
            moduleId = "m1_core_message",
            libraryCategoryIds = listOf("cat_foundations"),
            title = "Introduction to Islam & Meaning of Submission",
            subtitle = "What Islam means, its linguistic roots, and the purpose of worship",
            subject = "Islamic Foundations",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 7,
            contentType = LessonContentType.CONCEPT,
            introduction = "Islam is a complete way of life centered on recognizing and worshipping the One Creator, Allah, with sincerity, peace, and moral responsibility. Understanding the linguistic and spiritual meaning of 'Islam' lays the foundation for every act of faith and worship.",
            learningObjectives = listOf(
                "Understand the Arabic linguistic root (s-l-m) of Islam and its meaning of willing submission and peace.",
                "Explain the relationship between Islam (outward submission), Iman (inner faith), and Ihsan (spiritual excellence).",
                "Identify the purpose of creation and worship as stated in the Quran."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. The Meaning of Islam",
                    body = "The word Islam (الإسلام) comes from the Arabic root s-l-m (س ل م), which carries meanings of wholeness, safety, peace, and submission. In Islamic usage, Islam means consciously and peacefully submitting one's will to Allah alone, obeying His guidance, and abandoning the worship of anything alongside Him.",
                    arabicSnippet = "إِنَّ الدِّينَ عِندَ اللَّهِ الْإِسْلَامُ",
                    transliteration = "Innad-deena 'indallahi al-Islam",
                    translation = "Indeed, the religion in the sight of Allah is Islam. (Surah Ali 'Imran 3:19)"
                ),
                LessonSection(
                    heading = "2. The Three Dimensions: Islam, Iman, and Ihsan",
                    body = "In the famous Hadith of Jibril (Sahih Muslim 8), the Angel Jibril appeared to Prophet Muhammad ﷺ in the presence of the Companions to teach the religion in three harmonious levels: Islam (the five outward pillars of worship), Iman (the six articles of faith in the heart), and Ihsan (worshipping Allah as though you see Him, knowing that even if you do not see Him, He surely sees you)."
                ),
                LessonSection(
                    heading = "3. The Purpose of Worship (Ibadah)",
                    body = "Worship in Islam is not limited to rituals inside a mosque. Scholars define ibadah as a comprehensive term encompassing every inward and outward word or action that Allah loves and is pleased with—from daily prayers and charity to honest work, kindness to parents, and truthfulness when done with sincere intention (niyyah).",
                    arabicSnippet = "وَمَا خَلَقْتُ الْجِنَّ وَالْإِنسَ إِلَّا لِيَعْبُدُونِ",
                    transliteration = "Wa ma khalaqtul-jinna wal-insa illa liya'budun",
                    translation = "And I did not create the jinn and mankind except to worship Me. (Surah Adh-Dhariyat 51:56)"
                )
            ),
            examplesAndScenarios = listOf(
                "Daily Life Example: Earning lawful income to support your family becomes an act of worship when done honestly for Allah's pleasure.",
                "Inner Intention Check: Helping a neighbor quietly without seeking praise embodies both Islam (action) and Ihsan (awareness of Allah)."
            ),
            comparisonTable = LessonTable(
                title = "Three Levels of the Religion (Hadith of Jibril)",
                headers = listOf("Dimension", "Core Focus", "Key Anchor"),
                rows = listOf(
                    listOf("Islam", "Outward acts of devotion", "Five Pillars of Islam"),
                    listOf("Iman", "Firm belief in the heart", "Six Articles of Faith"),
                    listOf("Ihsan", "Mindfulness & excellence", "Consciousness that Allah sees you")
                )
            ),
            importantPoints = listOf(
                "Entering Islam begins with sincere belief and declaring the Shahadah with understanding.",
                "Allah does not benefit from our worship; worship purifies and elevates the human soul.",
                "Every lawful daily habit can earn reward when paired with sincere intention (niyyah)."
            ),
            commonMistakes = listOf(
                "Thinking worship only means prayer and fasting while neglecting character, honesty, and family duties.",
                "Confusing cultural customs with core Islamic obligations."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Quranic Evidence",
                    reference = "Surah Adh-Dhariyat 51:56",
                    text = "Allah states clearly that jinn and humanity were created to know and worship Him alone.",
                    quranSurah = 51,
                    quranAyah = 56
                ),
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih Muslim 8 (Hadith of Jibril)",
                    text = "Narrated by Umar ibn al-Khattab (may Allah be pleased with him), detailing Islam, Iman, and Ihsan."
                )
            ),
            summaryPoints = listOf(
                "Islam means peaceful, willing submission to the One Creator, Allah.",
                "The religion integrates outward worship (Islam), heartfelt conviction (Iman), and spiritual excellence (Ihsan).",
                "Worship encompasses both prescribed rituals and everyday righteous deeds done sincerely."
            ),
            linkedArabicWordIds = listOf("w_islam", "w_iman", "w_ihsan", "w_ibadah", "w_niyyah"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l1_1",
                    topicTag = "meaning_of_islam",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "What is the core meaning of the word 'Islam' in Islamic teaching?",
                    options = listOf(
                        "Willing and peaceful submission to Allah alone",
                        "A geographic culture from the Arabian Peninsula",
                        "Performing rituals only on Fridays",
                        "Memorizing poetry and history"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Islam derives from the root s-l-m (peace, wholeness, submission) and means submitting willingly to Allah alone.",
                    sourceRef = "Surah Ali 'Imran 3:19"
                ),
                EduQuestion(
                    id = "q_l1_2",
                    topicTag = "hadith_jibril",
                    type = EduQuestionType.MATCHING,
                    prompt = "Match each dimension from the Hadith of Jibril to its primary focus:",
                    matchingPairs = listOf(
                        "Islam" to "Five outward pillars of worship",
                        "Iman" to "Six articles of faith in the heart",
                        "Ihsan" to "Worshipping Allah with full awareness He sees you"
                    ),
                    explanation = "In Sahih Muslim 8, the Prophet ﷺ defined Islam, Iman, and Ihsan in these three clear dimensions.",
                    sourceRef = "Sahih Muslim 8"
                ),
                EduQuestion(
                    id = "q_l1_3",
                    topicTag = "purpose_of_worship",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Everyday lawful actions like working honestly for your family can be rewarded as worship when done with sincere intention.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 0,
                    explanation = "True. The Prophet ﷺ taught that actions are judged by intentions (Sahih al-Bukhari 1) and lawful provision for family is charity.",
                    sourceRef = "Sahih al-Bukhari 1 & 55"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Ali 'Imran 3:19", "The Noble Quran", "3:19", null, SourceType.QURAN, "https://quran.com/3/19", 3, 19),
                VerifiedSource("Surah Adh-Dhariyat 51:56", "The Noble Quran", "51:56", null, SourceType.QURAN, "https://quran.com/51/56", 51, 56),
                VerifiedSource("Hadith of Jibril", "Sahih Muslim", "Book 1, Hadith 1 (8)", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:8")
            ),
            primaryQuranRef = 51 to 56
        ),

        EduLesson(
            id = "l1_five_pillars",
            levelNumber = 1,
            moduleId = "m1_core_message",
            libraryCategoryIds = listOf("cat_foundations", "cat_ibadah"),
            title = "The Five Pillars of Islam",
            subtitle = "The structural foundations of a Muslim's worship and community life",
            subject = "Islamic Foundations",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 8,
            contentType = LessonContentType.CONCEPT,
            introduction = "Prophet Muhammad ﷺ compared Islam to a strong structure built upon five essential pillars. Each pillar nurtures a distinct dimension of faith: conviction, daily connection with Allah, financial compassion, self-discipline, and global unity.",
            learningObjectives = listOf(
                "Name and explain all five pillars of Islam in order.",
                "Understand the meaning of the two testimonies of the Shahadah.",
                "Recognize which pillars are daily obligations and which depend on financial or physical ability."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Shahadah — Testimony of Faith",
                    body = "Bearing witness with certainty that none has the right to be worshipped except Allah, and that Muhammad ﷺ is His servant and Messenger. The first half affirms pure monotheism; the second confirms that we worship Allah according to the authentic guidance revealed to Prophet Muhammad ﷺ.",
                    arabicSnippet = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ",
                    transliteration = "Ash-hadu an la ilaha illallah, wa ash-hadu anna Muhammadan Rasul Allah",
                    translation = "I bear witness that there is no deity worthy of worship except Allah, and I bear witness that Muhammad is the Messenger of Allah."
                ),
                LessonSection(
                    heading = "2. Salah — The Five Daily Prayers",
                    body = "Establishing the five obligatory daily prayers (Fajr, Dhuhr, Asr, Maghrib, Isha) at their prescribed times. Salah is the direct daily anchor between a believer and Allah, keeping the heart humble and disciplined."
                ),
                LessonSection(
                    heading = "3. Zakat — Obligatory Almsgiving",
                    body = "For Muslims whose eligible wealth exceeds the minimum threshold (Nisab) for a full lunar year (Hawl), giving an annual portion (commonly 2.5% on cash, gold, silver, and trade goods) to the eight Quranic categories of recipients (Surah At-Tawbah 9:60). Zakat purifies wealth and protects vulnerable members of society."
                ),
                LessonSection(
                    heading = "4. Sawm — Fasting the Month of Ramadan",
                    body = "Abstaining from food, drink, and marital relations from true dawn (Fajr) until sunset (Maghrib) during the lunar month of Ramadan, while guarding one's speech and character to cultivate God-consciousness (Taqwa)."
                ),
                LessonSection(
                    heading = "5. Hajj — Pilgrimage to Makkah",
                    body = "Undertaking the sacred pilgrimage to the Ka'bah in Makkah at least once in a lifetime for those who are physically and financially able (Surah Ali 'Imran 3:97)."
                )
            ),
            diagramType = LessonDiagramType.FIVE_PILLARS,
            importantPoints = listOf(
                "Shahadah and Salah apply to every accountable Muslim regardless of wealth.",
                "Zakat and Hajj are conditional upon meeting specific financial/physical ability criteria.",
                "Fasting Ramadan includes clear Quranic concessions for travelers, the sick, and those unable to fast."
            ),
            commonMistakes = listOf(
                "Assuming Zakat is required from people who do not own Nisab above their basic needs.",
                "Thinking Hajj is obligatory even if it requires taking interest-bearing debt or harming one's dependents."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih al-Bukhari 8; Sahih Muslim 16",
                    text = "Narrated by Ibn Umar (may Allah be pleased with them): 'Islam is built upon five: testifying that none has the right to be worshipped except Allah and that Muhammad is the Messenger of Allah, establishing prayer, paying Zakat, making Hajj, and fasting Ramadan.'"
                )
            ),
            summaryPoints = listOf(
                "The Five Pillars are Shahadah, Salah, Zakat, Sawm (Ramadan), and Hajj.",
                "They balance spiritual devotion, personal discipline, and social care.",
                "Islamic obligations always honor justice and human capacity."
            ),
            linkedArabicWordIds = listOf("w_shahadah", "w_salah", "w_zakat", "w_sawm", "w_hajj"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l1_p1",
                    topicTag = "five_pillars",
                    type = EduQuestionType.ORDERING,
                    prompt = "Arrange the Five Pillars of Islam in the standard sequence taught from the Hadith of Ibn Umar:",
                    correctOrderItems = listOf(
                        "Shahadah (Testimony of Faith)",
                        "Salah (Five Daily Prayers)",
                        "Zakat (Obligatory Charity)",
                        "Sawm (Fasting Ramadan)",
                        "Hajj (Pilgrimage to Makkah)"
                    ),
                    explanation = "All five pillars form the core practical foundation of Islam (Sahih al-Bukhari 8, Sahih Muslim 16).",
                    sourceRef = "Sahih al-Bukhari 8"
                ),
                EduQuestion(
                    id = "q_l1_p2",
                    topicTag = "five_pillars_conditions",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "A student has very little savings (below the Nisab threshold) and cannot afford travel to Makkah. Which pillars remain obligatory upon them right now?",
                    options = listOf(
                        "Shahadah, Salah, and Sawm (if healthy and able)",
                        "All five including Zakat and Hajj immediately",
                        "Only Shahadah",
                        "Only Hajj after borrowing with interest"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Zakat requires owning Nisab for a lunar year, and Hajj requires physical and financial ability (Surah Ali 'Imran 3:97).",
                    sourceRef = "Surah Ali 'Imran 3:97"
                )
            ),
            sources = listOf(
                VerifiedSource("Pillars of Islam Hadith", "Sahih al-Bukhari", "Hadith 8", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:8"),
                VerifiedSource("Surah Ali 'Imran 3:97", "The Noble Quran", "3:97", null, SourceType.QURAN, "https://quran.com/3/97", 3, 97)
            ),
            primaryQuranRef = 3 to 97
        ),

        EduLesson(
            id = "l1_six_articles_tawheed",
            levelNumber = 1,
            moduleId = "m1_core_message",
            libraryCategoryIds = listOf("cat_foundations"),
            title = "Six Articles of Faith & Tawheed",
            subtitle = "Core Islamic belief in Allah's Oneness, Angels, Books, Messengers, Hereafter, and Qadar",
            subject = "Islamic Foundations",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 9,
            contentType = LessonContentType.CONCEPT,
            introduction = "While the Five Pillars shape outward worship, the Six Articles of Faith (Arkan al-Iman) anchor the believer's heart and worldview. At the very center of all six articles stands Tawheed — the absolute Oneness of Allah.",
            learningObjectives = listOf(
                "List all six articles of Iman from the Hadith of Jibril.",
                "Explain the three classical aspects of Tawheed clearly.",
                "Understand why Surah Al-Ikhlas (112) summarizes pure monotheism."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. The Six Articles of Faith (Arkan al-Iman)",
                    body = "1) Belief in Allah — the One eternal Creator, Sustainer, and only One worthy of worship.\n2) Belief in His Angels — noble creatures of light who obey Allah completely (such as Jibril and Mika'il).\n3) Belief in His Revealed Books — the original scriptures revealed by Allah, culminating in the preserved Quran.\n4) Belief in His Messengers — all Prophets sent by Allah from Adam to Muhammad ﷺ.\n5) Belief in the Last Day — resurrection, accountability, Paradise, and Hellfire.\n6) Belief in Al-Qadar (Divine Decree) — that Allah knows, recorded, wills, and creates all things with wisdom, while humans remain responsible for their choices."
                ),
                LessonSection(
                    heading = "2. Tawheed — The Oneness of Allah",
                    body = "Islamic scholars categorize Tawheed into three complementary dimensions for clarity:\n• Tawheed ar-Rububiyyah (Oneness of Lordship): Allah alone creates, sustains, gives life, and governs the universe.\n• Tawheed al-Uluhiyyah (Oneness of Worship): Directing all worship—prayer, supplication (dua), hope, reliance, and sacrifice—exclusively to Allah.\n• Tawheed al-Asma was-Sifat (Oneness of Names & Attributes): Affirming the beautiful Names and Attributes Allah revealed for Himself without distorting, denying, or comparing Him to creation.",
                    arabicSnippet = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ",
                    transliteration = "Qul Huwallahu Ahad. Allahus-Samad.",
                    translation = "Say: He is Allah, the One. Allah, the Eternal Refuge. (Surah Al-Ikhlas 112:1–2)"
                ),
                LessonSection(
                    heading = "3. Introduction to Prophet Muhammad ﷺ & Key Terminology",
                    body = "Prophet Muhammad ﷺ (born in Makkah around 570 CE) is the final Messenger of Allah, sent as a mercy to all worlds (Surah Al-Anbiya 21:107). Key foundational terms every learner encounters include: Quran (Allah's final revealed speech), Sunnah (the authentic teachings, actions, and approvals of the Prophet ﷺ), Hadith (verified reports of the Sunnah), Halal (permissible), Haram (prohibited), and Taqwa (mindful awareness of Allah)."
                )
            ),
            diagramType = LessonDiagramType.SIX_ARTICLES,
            importantPoints = listOf(
                "Tawheed is the central message of every Prophet sent by Allah (Surah An-Nahl 16:36).",
                "Believing in Qadar never removes human effort or accountability; we take wise means and rely on Allah.",
                "To read Surah Al-Ikhlas with full recitation, open RuhZena's Quran section directly."
            ),
            commonMistakes = listOf(
                "Thinking belief in Qadar means fatalism or abandoning effort.",
                "Comparing Allah's attributes to human or created qualities (Surah Ash-Shura 42:11: 'There is nothing like unto Him')."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Quranic Evidence",
                    reference = "Surah Al-Baqarah 2:285 & Surah Al-Ikhlas 112:1–4",
                    text = "Affirms faith in Allah, His angels, His books, and His messengers without making distinction between any of His messengers.",
                    quranSurah = 2,
                    quranAyah = 285
                ),
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih Muslim 8",
                    text = "The Prophet ﷺ defined Iman as believing in Allah, His angels, His books, His messengers, the Last Day, and Divine Decree—its good and its bitter."
                )
            ),
            summaryPoints = listOf(
                "Iman consists of six interconnected beliefs anchored in the heart.",
                "Tawheed affirms Allah's unique Lordship, exclusive right to worship, and unmatched Names & Attributes.",
                "Prophet Muhammad ﷺ is the final Messenger whose Sunnah explains how to live the Quran."
            ),
            linkedArabicWordIds = listOf("w_tawheed", "w_taqwa", "w_sunnah", "w_halal", "w_haram"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l1_t1",
                    topicTag = "tawheed",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "Directing prayer, supplication (dua), and complete devotion exclusively to Allah is known as:",
                    options = listOf(
                        "Tawheed al-Uluhiyyah (Oneness of Worship)",
                        "Tawheed al-Adab",
                        "Qiyas",
                        "Ijma"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Tawheed al-Uluhiyyah means dedicating all acts of worship exclusively to Allah alone.",
                    sourceRef = "Surah Al-Fatihah 1:5; Surah An-Nahl 16:36"
                ),
                EduQuestion(
                    id = "q_l1_t2",
                    topicTag = "six_articles",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Believing in Divine Decree (Al-Qadar) means a Muslim should stop working hard and leave everything to chance.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 1,
                    explanation = "False. Islam teaches taking lawful, diligent means while placing trust (tawakkul) in Allah, as in the narration 'Tie your camel first, then trust in Allah' (Jami' at-Tirmidhi 2517).",
                    sourceRef = "Jami' at-Tirmidhi 2517"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Ikhlas 112:1–4", "The Noble Quran", "112:1–4", null, SourceType.QURAN, "https://quran.com/112", 112, 1),
                VerifiedSource("Surah Al-Baqarah 2:285", "The Noble Quran", "2:285", null, SourceType.QURAN, "https://quran.com/2/285", 2, 285),
                VerifiedSource("Hadith of Jibril", "Sahih Muslim", "Hadith 8", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:8")
            ),
            primaryQuranRef = 112 to 1
        ),

        // ==================== LEVEL 2: PURIFICATION & CLEANLINESS ====================
        EduLesson(
            id = "l2_taharah_najasa",
            levelNumber = 2,
            moduleId = "m2_purification",
            libraryCategoryIds = listOf("cat_purification", "cat_ibadah"),
            title = "Purification (Taharah), Najasa & Personal Hygiene",
            subtitle = "Spiritual and physical cleanliness, types of impurities, and Istinja",
            subject = "Purification",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 7,
            contentType = LessonContentType.PRACTICAL_GUIDE,
            introduction = "Cleanliness in Islam is both physical hygiene and spiritual readiness to stand before Allah. Prophet Muhammad ﷺ described purification (Taharah) as half of faith (Sahih Muslim 223).",
            learningObjectives = listOf(
                "Distinguish between physical impurity (Najasa) and ritual impurity (Hadath).",
                "Identify common impurities and how they are properly cleaned.",
                "Practice proper restroom etiquette and Istinja (cleansing with water)."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Two Categories of Purification",
                    body = "Islamic jurisprudence distinguishes two forms of purity required for prayer:\n• Taharah from Najasa (physical impurity): Ensuring your body, clothing, and prayer place are free from tangible impurities such as urine, stool, flowing blood, or animal waste of non-edible animals.\n• Taharah from Hadath (ritual state): Performing Wudu for minor ritual impurity, or Ghusl for major ritual impurity."
                ),
                LessonSection(
                    heading = "2. Istinja & Istijmar (Restroom Hygiene)",
                    body = "After using the restroom, a Muslim cleanses thoroughly with clean water using the left hand (Istinja). If water is unavailable, clean absorbent tissue/dry material (Istijmar) may be used—at least three wipes until clean—though combining water is best. Always wash hands thoroughly with soap and water afterward and avoid facing or turning the back toward the Qiblah in open spaces (Sahih al-Bukhari 144)."
                ),
                LessonSection(
                    heading = "3. Cleaning Impurities from Clothes & Surfaces",
                    body = "Visible impurity on clothing or skin is removed by washing with pure water until its trace (color, odor, taste) is gone. If a faint stain remains after thorough washing despite effort, it is excused. Clean water (Tahur)—such as tap water, rain, or spring water whose natural color, taste, and smell have not been altered by impurity—is used for purification."
                )
            ),
            stepByStep = listOf(
                "Enter the restroom with the left foot and maintain privacy and cleanliness.",
                "Avoid splash-back of urine onto skin or clothing (strongly warned against in Sahih al-Bukhari 216).",
                "Cleanse thoroughly with pure water using the left hand (Istinja).",
                "Wash both hands well and exit with the right foot."
            ),
            importantPoints = listOf(
                "Cleanliness of body, clothes, and prayer mat is a prerequisite (Shart) before starting Salah.",
                "Normal sweat, saliva, tears, and pure mud are NOT impure (Tahir).",
                "Over-obsessive washing (waswasah / intrusive doubts) is discouraged; certainty is not overturned by mere doubt."
            ),
            commonMistakes = listOf(
                "Being careless about urine droplets on clothes or bathroom surfaces.",
                "Giving in to baseless doubts (waswasah) and repeating cleansing unnecessarily."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Quranic Evidence",
                    reference = "Surah Al-Baqarah 2:222",
                    text = "'Indeed, Allah loves those who are constantly repentant and loves those who purify themselves.'",
                    quranSurah = 2,
                    quranAyah = 222
                ),
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih Muslim 223",
                    text = "Prophet Muhammad ﷺ said: 'Purity (At-Tuhur) is half of faith (Iman).'"
                )
            ),
            summaryPoints = listOf(
                "Taharah includes both removing physical impurities (Najasa) and lifting ritual impurity (Wudu/Ghusl).",
                "Pure water is the primary means of purification.",
                "Islam balances thorough hygiene with ease, rejecting obsessive doubt."
            ),
            linkedArabicWordIds = listOf("w_taharah", "w_wudu", "w_ghusl"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l2_n1",
                    topicTag = "taharah_basics",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "Which of the following is NOT considered physically impure (Najis) in Islam?",
                    options = listOf(
                        "Clean sweat after exercise",
                        "Urine on clothing",
                        "Stool",
                        "Flowing blood on a garment"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Human sweat, tears, and saliva are pure (Tahir). Prayer is valid in clothes damp with normal sweat.",
                    sourceRef = "Sahih al-Bukhari 283"
                ),
                EduQuestion(
                    id = "q_l2_n2",
                    topicTag = "taharah_hadath",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Mere unproven doubts (waswasah) about impurity invalidate certainty of cleanliness.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 1,
                    explanation = "False. A core principle of Fiqh derived from Sahih al-Bukhari 137 is that certainty is not overturned by mere doubt.",
                    sourceRef = "Sahih al-Bukhari 137"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Baqarah 2:222", "The Noble Quran", "2:222", null, SourceType.QURAN, "https://quran.com/2/222", 2, 222),
                VerifiedSource("Purity is Half of Faith", "Sahih Muslim", "Hadith 223", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:223")
            ),
            linksToPrayerCoach = true,
            primaryQuranRef = 2 to 222
        ),

        EduLesson(
            id = "l2_wudu_guide",
            levelNumber = 2,
            moduleId = "m2_purification",
            libraryCategoryIds = listOf("cat_purification", "cat_ibadah"),
            title = "Step-by-Step Wudu, Obligations & Invalidators",
            subtitle = "Complete prophetic Wudu, Fard vs. Sunnah acts, what breaks Wudu, and common mistakes",
            subject = "Purification",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 9,
            contentType = LessonContentType.PRACTICAL_GUIDE,
            introduction = "Wudu (ablution) is the washing of specific limbs with pure water before Salah. Allah commanded Wudu directly in Surah Al-Ma'idah (5:6), and Prophet Muhammad ﷺ demonstrated it with clarity and moderation in water.",
            learningObjectives = listOf(
                "Perform Wudu accurately from start to finish following the Prophetic method.",
                "Distinguish the four Quranic obligatory (Fard) acts of Wudu from its Sunnah enhancements.",
                "Recognize what invalidates Wudu and avoid common errors such as dry heels or wasting water."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. The Obligatory (Fard) Core from Surah Al-Ma'idah 5:6",
                    body = "The Quran establishes four indispensable pillars of Wudu:\n1. Washing the entire face (from hairline to chin, ear to ear).\n2. Washing both arms including the elbows.\n3. Wiping the head with wet hands.\n4. Washing both feet including the ankles.\n(Scholars also discuss intention, proper order, and continuity—see the Madhab note below.)",
                    arabicSnippet = "يَا أَيُّهَا الَّذِينَ آمَنُوا إِذَا قُمْتُمْ إِلَى الصَّلَاةِ فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ",
                    transliteration = "Ya ayyuhalladhina amanu idha qumtum ilas-salati faghsilu wujuhakum wa aydiyakum ilal-marafiqi wamsahu bi-ru'usikum wa arjulakum ilal-ka'bayn",
                    translation = "O you who have believed, when you rise to prayer, wash your faces and your forearms to the elbows and wipe over your heads and wash your feet to the ankles. (Surah Al-Ma'idah 5:6)"
                ),
                LessonSection(
                    heading = "2. What Invalidates Wudu (Nawaqid al-Wudu)",
                    body = "Wudu is broken by:\n• Anything exiting the front or back private passages (urine, stool, passing wind/gas).\n• Deep sleep where awareness is lost (light dozing while seated firmly is excused by the majority).\n• Loss of consciousness, fainting, or intoxication.\n• Other points with recognized scholarly differences are explained respectfully below."
                )
            ),
            stepByStep = listOf(
                "Make a silent intention (Niyyah) in the heart to purify yourself for Allah, and say Bismillah.",
                "Wash both hands up to the wrists three times, rubbing between the fingers.",
                "Rinse the mouth (Madmadah) and sniff water gently into the nose and blow it out (Istinshaq/Istinthar) three times.",
                "Wash the entire face three times, from hairline to beneath the chin and from ear to ear.",
                "Wash the right arm from fingertips including the elbow three times, then the left arm three times.",
                "Wipe the head with wet hands once (front to back and back to front) and wipe the inside and behind both ears.",
                "Wash the right foot including the ankle and heel three times (passing fingers between toes), then the left foot three times."
            ),
            diagramType = LessonDiagramType.WUDU_STEPS,
            comparisonTable = LessonTable(
                title = "Fard (Obligatory) vs. Sunnah Acts in Wudu",
                headers = listOf("Category", "Acts Included", "If Omitted"),
                rows = listOf(
                    listOf("Fard (Obligatory)", "Face, arms to elbows, wiping head, feet to ankles (once thoroughly)", "Wudu is invalid; must be corrected"),
                    listOf("Sunnah (Recommended)", "Bismillah, washing hands 3x, mouth & nose, wiping ears, doing washes 3x, starting right", "Wudu remains valid, though repeating Sunnah brings greater reward")
                )
            ),
            importantPoints = listOf(
                "Never waste water—the Prophet ﷺ performed complete Wudu with roughly one mudd (~600–750 ml) of water (Sahih al-Bukhari 201).",
                "Water must physically reach skin; remove waterproof barriers like thick paint or non-permeable nail polish before Wudu.",
                "Tap 'Open Interactive Wudu & Salah Coach' below for visual posture-by-posture guidance."
            ),
            commonMistakes = listOf(
                "Leaving the back of the heels or elbows dry (explicitly warned against in Sahih al-Bukhari 60).",
                "Running the faucet at full blast and wasting water.",
                "Stopping after washing only the wrist instead of including the full elbow."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Quranic Evidence",
                    reference = "Surah Al-Ma'idah 5:6",
                    text = "Establishes the four obligatory washed/wiped limbs of Wudu.",
                    quranSurah = 5,
                    quranAyah = 6
                ),
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih al-Bukhari 159 (Description of Wudu by Uthman ibn Affan)",
                    text = "Detailed step-by-step prophetic demonstration of washing each limb three times and wiping the head once."
                )
            ),
            scholarlyDifferences = "Recognized Madhab Nuances: (1) Intention & Sequence (Tartib): Obligatory in Shafi'i and Hanbali schools, Sunnah Mu'akkadah in Hanafi; Maliki requires intention and continuity. (2) Flowing blood from a wound: Breaks Wudu in Hanafi (and Hanbali if heavy), does not break Wudu in Shafi'i and Maliki. (3) Touching the opposite gender with skin: Shafi'i holds non-mahram skin contact breaks Wudu; Maliki/Hanbali require desire; Hanafi holds normal touch does not break Wudu. Follow a reliable scholar or school consistently.",
            summaryPoints = listOf(
                "Wudu prepares both body and heart for Salah.",
                "Ensure every obligatory area—face, arms with elbows, head wipe, feet with ankles & heels—is reached by water.",
                "Use water moderately following the Sunnah."
            ),
            linkedArabicWordIds = listOf("w_wudu", "w_niyyah", "w_taharah"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l2_w1",
                    topicTag = "wudu_order",
                    type = EduQuestionType.ORDERING,
                    prompt = "Order the four Quranic obligatory limbs of Wudu from Surah Al-Ma'idah 5:6:",
                    correctOrderItems = listOf(
                        "Wash the entire face",
                        "Wash both arms including the elbows",
                        "Wipe over the head with wet hands",
                        "Wash both feet including the ankles"
                    ),
                    explanation = "Surah Al-Ma'idah 5:6 lists these four limbs in this exact sequence.",
                    sourceRef = "Surah Al-Ma'idah 5:6"
                ),
                EduQuestion(
                    id = "q_l2_w2",
                    topicTag = "wudu_mistakes",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "After finishing Wudu, you notice a dry patch on the back of your right heel. What should you do?",
                    options = listOf(
                        "Wash that foot completely including the heel and ankle before praying",
                        "Ignore it because it is a small spot",
                        "Only wipe over your sock instead",
                        "Skip the prayer entirely"
                    ),
                    correctOptionIndex = 0,
                    explanation = "The Prophet ﷺ warned: 'Woe to the heels from the Fire!' (Sahih al-Bukhari 60), emphasizing complete washing of the feet and heels.",
                    sourceRef = "Sahih al-Bukhari 60"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Ma'idah 5:6", "The Noble Quran", "5:6", null, SourceType.QURAN, "https://quran.com/5/6", 5, 6),
                VerifiedSource("Wudu of Uthman ibn Affan", "Sahih al-Bukhari", "Hadith 159", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:159"),
                VerifiedSource("Warning on Dry Heels", "Sahih al-Bukhari", "Hadith 60", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:60")
            ),
            linksToPrayerCoach = true,
            primaryQuranRef = 5 to 6
        ),

        EduLesson(
            id = "l2_ghusl_tayammum",
            levelNumber = 2,
            moduleId = "m2_purification",
            libraryCategoryIds = listOf("cat_purification", "cat_ibadah"),
            title = "Ghusl (Full Ritual Bath) & Tayammum (Dry Ablution)",
            subtitle = "When Ghusl is required, how to perform it, and how Tayammum provides divine ease",
            subject = "Purification",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 8,
            contentType = LessonContentType.PRACTICAL_GUIDE,
            introduction = "Islam makes ritual purification clear and adaptable. When major ritual impurity occurs, Ghusl restores full purity; when water is unavailable or medically harmful, Allah granted the mercy of Tayammum.",
            learningObjectives = listOf(
                "Identify the situations in which Ghusl becomes obligatory.",
                "Perform the complete prophetic Ghusl as well as the minimum valid Ghusl.",
                "Explain when Tayammum is permitted and how to perform it correctly."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. When Ghusl Is Obligatory",
                    body = "Ghusl (full-body ritual washing) is required after:\n• Marital intimacy or sexual discharge (Janabah).\n• The conclusion of menstruation (Hayd) or postnatal bleeding (Nifas).\n• Entering Islam (recommended by the majority and obligatory in Hanbali/Maliki view; always strongly encouraged).\n• Additionally, Ghusl is a strongly recommended Sunnah before Friday (Jumu'ah) prayer and the two Eids."
                ),
                LessonSection(
                    heading = "2. How to Perform Ghusl",
                    body = "Minimum Valid Ghusl: Make intention in the heart and ensure pure water reaches every external part of the body, including the roots of the hair (and rinsing the mouth and nose, which are obligatory in Hanafi/Hanbali schools and strongly Sunnah in Shafi'i/Maliki—so always include them!).\nComplete Prophetic Ghusl (Sahih al-Bukhari 248): Wash hands, wash private parts, perform a full Wudu, pour water over the head three times reaching the scalp, then wash the right side of the body and then the left side."
                ),
                LessonSection(
                    heading = "3. Tayammum (Dry Purification) & Its Conditions",
                    body = "Allah legislated Tayammum in Surah Al-Ma'idah (5:6) as a mercy whenever: (a) pure water is genuinely unavailable after reasonable search, or (b) using water would cause real medical harm, worsen an illness, or endanger health due to severe cold without heating.\nHow to perform Tayammum (Sahih al-Bukhari 338): Make intention, strike both open palms lightly on clean natural earth/dust/stone surface, blow off excess dust if needed, wipe the face once, and wipe the back of both hands up to the wrists."
                )
            ),
            stepByStep = listOf(
                "Ghusl Step 1: Intend purification in the heart and wash both hands.",
                "Ghusl Step 2: Cleanse any impurity from the body and perform a complete Wudu (including mouth & nose).",
                "Ghusl Step 3: Pour water thoroughly over the head 3 times so it reaches the scalp.",
                "Ghusl Step 4: Wash the entire right side of the body, then the entire left side, leaving no dry spot."
            ),
            importantPoints = listOf(
                "Tayammum is nullified by everything that breaks Wudu, plus the moment safe water becomes available.",
                "Always include rinsing the mouth and nose in Ghusl so your Ghusl is universally valid across all four Sunni schools."
            ),
            commonMistakes = listOf(
                "Performing Tayammum merely out of laziness when warm water is readily available.",
                "Forgetting to wet the roots of thick hair or skipping rinsing the mouth/nose during Ghusl."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Quranic Evidence",
                    reference = "Surah Al-Ma'idah 5:6",
                    text = "'And if you are in a state of Janabah, then purify yourselves (with Ghusl). And if you are ill or on a journey... and find no water, then seek clean earth and wipe over your faces and hands with it.'",
                    quranSurah = 5,
                    quranAyah = 6
                ),
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih al-Bukhari 248 & 338",
                    text = "Hadith 248 narrates the Prophet's complete Ghusl via Aisha (may Allah be pleased with her); Hadith 338 narrates the concise single-strike Tayammum taught to Ammar ibn Yasir."
                )
            ),
            scholarlyDifferences = "In Tayammum, the Hanbali and many Hadith scholars follow the single strike wiping face and hands to wrists (Sahih al-Bukhari 338), while Hanafi and Shafi'i schools recommend two strikes wiping up to the elbows. Both are recognized scholarly interpretations.",
            summaryPoints = listOf(
                "Ghusl ensures pure water reaches the entire body including mouth, nose, and hair roots.",
                "Tayammum uses clean earth when water is absent or medically harmful.",
                "Islam never imposes hardship beyond safe human capacity."
            ),
            linkedArabicWordIds = listOf("w_ghusl", "w_tayammum", "w_taharah"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l2_g1",
                    topicTag = "tayammum_conditions",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "A patient has a severe medical wound on their limbs and their doctor warns that water will cause dangerous infection. How should they purify for Salah?",
                    options = listOf(
                        "Perform Tayammum (or wash healthy areas and perform Tayammum/wipe as advised by Fiqh & doctor)",
                        "Skip Salah for the entire month",
                        "Pour boiling water on the wound anyway",
                        "Pray without any intention of purification"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Surah Al-Ma'idah 5:6 explicitly allows Tayammum during illness when water would cause harm.",
                    sourceRef = "Surah Al-Ma'idah 5:6"
                ),
                EduQuestion(
                    id = "q_l2_g2",
                    topicTag = "ghusl_steps",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Including rinsing the mouth and nose inside Ghusl ensures your Ghusl is valid across all four major Sunni schools of Fiqh.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 0,
                    explanation = "True. Rinsing mouth and nose are obligatory in Hanafi and Hanbali schools and recommended Sunnah in Shafi'i and Maliki schools.",
                    sourceRef = "Sahih al-Bukhari 248"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Ma'idah 5:6", "The Noble Quran", "5:6", null, SourceType.QURAN, "https://quran.com/5/6", 5, 6),
                VerifiedSource("Ghusl of the Prophet ﷺ", "Sahih al-Bukhari", "Hadith 248", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:248"),
                VerifiedSource("Tayammum Hadith of Ammar", "Sahih al-Bukhari", "Hadith 338", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:338")
            ),
            primaryQuranRef = 5 to 6
        ),

        // ==================== LEVEL 3: SALAH & WORSHIP ====================
        EduLesson(
            id = "l3_salah_foundations",
            levelNumber = 3,
            moduleId = "m3_salah_core",
            libraryCategoryIds = listOf("cat_purification", "cat_ibadah"),
            title = "Importance, Conditions & Times of Salah",
            subtitle = "The five daily prayers, prerequisites before praying, and preparing heart and space",
            subject = "Salah & Worship",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 8,
            contentType = LessonContentType.CONCEPT,
            introduction = "Salah is the second pillar of Islam and the first act of worship a believer is asked about on the Day of Judgment. Established five times daily, it punctuates the day with stillness, gratitude, and remembrance of Allah.",
            learningObjectives = listOf(
                "Identify all five daily prayers, their obligatory (Fard) rak'ah counts, and their time windows.",
                "List the prerequisites (Shurut) required before starting Salah.",
                "Prepare cleanly with Wudu, modest attire (Awrah), Qiblah direction, and sincere Niyyah."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. The Five Obligatory Prayers & Their Times",
                    body = "Allah decreed five daily prayers during the Night Journey (Al-Isra wal-Mi'raj). Each prayer has a defined solar window that RuhZena's Prayer tab calculates automatically for your location:\n• Fajr (2 Fard rak'ahs): True dawn until sunrise.\n• Dhuhr (4 Fard rak'ahs): Just after solar noon until Asr.\n• Asr (4 Fard rak'ahs): Mid-afternoon until sunset.\n• Maghrib (3 Fard rak'ahs): Immediately after sunset until twilight disappears.\n• Isha (4 Fard rak'ahs): Nightfall until midnight (preferred) / before Fajr."
                ),
                LessonSection(
                    heading = "2. Prerequisites (Shurut) Before Saying Allahu Akbar",
                    body = "Before starting prayer, verify these conditions:\n1. Entry of the prayer's valid time.\n2. Ritual purity (Wudu, or Ghusl if needed) and physical purity of body, clothes, and prayer spot.\n3. Covering the Awrah properly (for men: at least navel to knees, plus covering shoulders cleanly as Sunnah; for women: the entire body except face and hands in Salah).\n4. Facing the Qiblah (direction of the Ka'bah in Makkah).\n5. Sincere intention (Niyyah) in the heart for the specific prayer."
                )
            ),
            comparisonTable = LessonTable(
                title = "The Five Daily Obligatory Prayers (Fard)",
                headers = listOf("Prayer", "Fard Rak'ahs", "Time Window"),
                rows = listOf(
                    listOf("Fajr", "2", "True dawn to sunrise"),
                    listOf("Dhuhr", "4", "After zenith to Asr"),
                    listOf("Asr", "4", "Mid-afternoon to sunset"),
                    listOf("Maghrib", "3", "Sunset to end of red twilight"),
                    listOf("Isha", "4", "End of twilight to Fajr (best before Islamic midnight)")
                )
            ),
            importantPoints = listOf(
                "Note: RuhZena's existing Deen tab provides your live Prayer Times, Qiblah Compass, Quran Surahs, and Duas—so Education focuses on teaching you how and why to pray without duplicating those sections.",
                "Never delay a prayer past its time without a valid excuse (Surah An-Nisa 4:103)."
            ),
            commonMistakes = listOf(
                "Praying before the prayer's time has actually entered.",
                "Wearing overly sheer clothing or neglecting to face the Qiblah when compass/direction is easily available."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Quranic Evidence",
                    reference = "Surah An-Nisa 4:103",
                    text = "'Indeed, prayer has been decreed upon the believers a decree of specified times.'",
                    quranSurah = 4,
                    quranAyah = 103
                ),
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih al-Bukhari 528; Sahih Muslim 667",
                    text = "Prophet Muhammad ﷺ compared the five daily prayers to bathing five times a day in a pure river flowing beside one's door—washing away minor sins."
                )
            ),
            summaryPoints = listOf(
                "Five daily prayers total 17 obligatory (Fard) rak'ahs.",
                "Verify time, purity, Awrah, Qiblah, and intention before beginning.",
                "Salah protects character and keeps the heart anchored to Allah."
            ),
            linkedArabicWordIds = listOf("w_salah", "w_qiblah", "w_niyyah", "w_khushu"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l3_f1",
                    topicTag = "salah_rakahs",
                    type = EduQuestionType.MATCHING,
                    prompt = "Match each obligatory daily prayer with its Fard rak'ah count:",
                    matchingPairs = listOf(
                        "Fajr" to "2 Fard rak'ahs",
                        "Maghrib" to "3 Fard rak'ahs",
                        "Dhuhr, Asr, and Isha" to "4 Fard rak'ahs each"
                    ),
                    explanation = "Fajr is 2, Maghrib is 3, and Dhuhr, Asr, and Isha are 4 obligatory rak'ahs each (17 total).",
                    sourceRef = "Sahih al-Bukhari 350; Sahih Muslim 685"
                ),
                EduQuestion(
                    id = "q_l3_f2",
                    topicTag = "salah_conditions",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "Which of the following is a required prerequisite (Shart) before starting Salah?",
                    options = listOf(
                        "Entry of the prayer's valid time and facing the Qiblah",
                        "Praying only inside a large mosque",
                        "Speaking the intention out loud in English",
                        "Reciting a long Surah after Al-Fatihah"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Valid time, purity, covering Awrah, facing Qiblah, and heartfelt intention are prerequisites of Salah.",
                    sourceRef = "Surah An-Nisa 4:103; Surah Al-Baqarah 2:144"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah An-Nisa 4:103", "The Noble Quran", "4:103", null, SourceType.QURAN, "https://quran.com/4/103", 4, 103),
                VerifiedSource("Parable of Five Daily Prayers", "Sahih al-Bukhari", "Hadith 528", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:528")
            ),
            linksToPrayerCoach = true,
            primaryQuranRef = 4 to 103
        ),

        EduLesson(
            id = "l3_salah_postures",
            levelNumber = 3,
            moduleId = "m3_salah_core",
            libraryCategoryIds = listOf("cat_purification", "cat_ibadah"),
            title = "Step-by-Step Salah Postures, Pillars & Invalidators",
            subtitle = "Complete physical sequence, calmness (Tuma'ninah), Fard vs. Sunnah acts, and what breaks Salah",
            subject = "Salah & Worship",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 10,
            contentType = LessonContentType.PRACTICAL_GUIDE,
            introduction = "Prophet Muhammad ﷺ instructed: 'Pray as you have seen me praying' (Sahih al-Bukhari 631). Every movement in Salah—standing, bowing, prostrating, and sitting—embodies humility, calm stillness (Tuma'ninah), and focus.",
            learningObjectives = listOf(
                "Perform one full cycle (Rak'ah) of Salah with accurate body positioning and stillness.",
                "Distinguish obligatory pillars (Arkan) of Salah from Sunnah enhancements.",
                "Identify what invalidates Salah and common posture mistakes to correct."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. The Core Sequence of Every Rak'ah",
                    body = "1. Qiyam & Takbirat al-Ihram: Stand upright facing Qiblah, raise hands, and say 'Allahu Akbar' to enter prayer.\n2. Recitation: Place right hand over left on chest/torso and recite Surah Al-Fatihah (open RuhZena's Quran section to practice Surah Al-Fatihah and short Surahs with reciter audio), followed by a short Quran passage in the first two rak'ahs.\n3. Ruku' (Bowing): Say 'Allahu Akbar', bow with a straight, level back and hands firmly gripping the knees, pausing calmly while glorifying Allah.\n4. I'tidal (Rising from Ruku'): Rise upright completely until every bone settles.\n5. Sujud (Prostration): Descend into prostration upon seven bones—forehead with nose, both palms, both knees, and the undersides of the toes of both feet—pausing calmly.\n6. Jalsah (Sitting between two prostrations): Sit upright calmly, then perform the second Sujud.\n7. Tashahhud & Taslim: Sit in the final rak'ah for Tashahhud and Salawat, then conclude by turning the head right and left saying 'Assalamu alaykum wa rahmatullah.'"
                ),
                LessonSection(
                    heading = "2. Calm Stillness (Tuma'ninah) & Common Mistakes",
                    body = "In the famous Hadith of the man who prayed poorly (Sahih al-Bukhari 757), the Prophet ﷺ told him three times to repeat his prayer until he paused calmly in standing, bowing, rising, prostrating, and sitting. Rushing like a pecking bird invalidates the serenity and, according to the majority of scholars, the validity of Salah."
                ),
                LessonSection(
                    heading = "3. What Invalidates Salah",
                    body = "Salah is invalidated by:\n• Breaking Wudu during prayer.\n• Deliberate worldly speech unrelated to prayer.\n• Eating or drinking.\n• Deliberately turning away from the Qiblah or exposing the Awrah.\n• Excessive continuous unrelated movement or laughing audibly.\n• Deliberately omitting an obligatory pillar (Rukn)."
                )
            ),
            stepByStep = listOf(
                "Stand upright facing Qiblah, raise hands, say 'Allahu Akbar'.",
                "Recite Surah Al-Fatihah (plus a short passage in rak'ahs 1–2).",
                "Bow (Ruku') with flat back and hands on knees; pause calmly.",
                "Stand fully upright (I'tidal); pause calmly.",
                "Prostrate (Sujud) on 7 bones (forehead+nose, 2 palms, 2 knees, 2 feet toes); pause calmly.",
                "Sit calmly between the two prostrations, then perform the second Sujud.",
                "Complete Tashahhud in the final sitting and exit with Taslim right and left."
            ),
            diagramType = LessonDiagramType.SALAH_CYCLE,
            importantPoints = listOf(
                "Use the 'Open Visual Salah & Wudu Coach' button below to inspect every posture visually.",
                "Need Surah Al-Fatihah or short Surahs? Tap the Quran link to jump straight to RuhZena's Quran Reader."
            ),
            commonMistakes = listOf(
                "Rushing through Ruku' or Sujud without pausing calmly (lack of Tuma'ninah).",
                "Lifting the nose or toes off the floor during Sujud, or resting forearms flat on the ground in Sujud (Sahih al-Bukhari 822).",
                "Moving ahead of the Imam when praying in congregation."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih al-Bukhari 631 & 757",
                    text = "'Pray as you have seen me praying' (631) and the instruction to maintain calm stillness in every posture (757)."
                ),
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih al-Bukhari 812",
                    text = "Prophet Muhammad ﷺ said: 'I was commanded to prostrate on seven bones: the forehead—pointing to his nose—the two hands, the two knees, and the edges of the two feet.'"
                )
            ),
            scholarlyDifferences = "Minor posture variations—such as where hands rest while standing (chest, above navel, below navel, or at the sides in Maliki school) and raising hands before/after Ruku' (Raf' al-Yadayn)—are all valid Sunnah variations across the four recognized Sunni Madhabs and should never cause dispute.",
            summaryPoints = listOf(
                "Calm stillness (Tuma'ninah) in every posture is essential to valid, heartfelt prayer.",
                "Prostration rests upon seven bones with elbows lifted off the floor.",
                "Recognized Madhab variations in hand placement are all valid and respected."
            ),
            linkedArabicWordIds = listOf("w_salah", "w_ruku", "w_sujud", "w_khushu"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l3_p1",
                    topicTag = "salah_sequence",
                    type = EduQuestionType.ORDERING,
                    prompt = "Put the postures of a single Rak'ah in the correct order:",
                    correctOrderItems = listOf(
                        "Standing (Qiyam) & Recitation",
                        "Bowing (Ruku')",
                        "Rising Upright (I'tidal)",
                        "First Prostration (Sujud)",
                        "Sitting Calmly (Jalsah) & Second Prostration"
                    ),
                    explanation = "This exact cycle forms each rak'ah of Salah (Sahih al-Bukhari 757).",
                    sourceRef = "Sahih al-Bukhari 757"
                ),
                EduQuestion(
                    id = "q_l3_p2",
                    topicTag = "sujud_bones",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "According to Sahih al-Bukhari 812, upon how many bones does a Muslim prostrate in Sujud?",
                    options = listOf(
                        "Seven bones (forehead with nose, two palms, two knees, and toes of both feet)",
                        "Three bones (forehead and two elbows)",
                        "Five bones (forehead, knees, and forearms)",
                        "Only the forehead"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ specified prostrating on seven bones while keeping the forearms lifted off the ground.",
                    sourceRef = "Sahih al-Bukhari 812 & 822"
                )
            ),
            sources = listOf(
                VerifiedSource("Pray As You Have Seen Me Praying", "Sahih al-Bukhari", "Hadith 631", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:631"),
                VerifiedSource("Calmness (Tuma'ninah) in Salah", "Sahih al-Bukhari", "Hadith 757", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:757"),
                VerifiedSource("Seven Bones of Sujud", "Sahih al-Bukhari", "Hadith 812", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:812")
            ),
            linksToPrayerCoach = true,
            primaryQuranRef = 1 to 1
        ),

        EduLesson(
            id = "l3_special_prayers",
            levelNumber = 3,
            moduleId = "m3_salah_core",
            libraryCategoryIds = listOf("cat_purification", "cat_ibadah"),
            title = "Congregational, Jumu'ah, Travel (Qasr), Missed (Qada) & Voluntary Prayers",
            subtitle = "Praying in Jama'ah, Friday prayer, traveler concessions, making up prayers, and Sunnah/Nafl worship",
            subject = "Salah & Worship",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 9,
            contentType = LessonContentType.PRACTICAL_GUIDE,
            introduction = "Salah adapts seamlessly to community gatherings, travel, human forgetfulness, and voluntary spiritual growth. Learning these practical rulings ensures you never feel lost when circumstances change.",
            learningObjectives = listOf(
                "Understand the etiquette and immense reward of congregational (Jama'ah) and Friday (Jumu'ah) prayer.",
                "Apply the traveler's shortening concession (Qasr) accurately.",
                "Handle missed prayers (Qada) promptly and practice key voluntary prayers (Sunnah Rawatib, Witr, Duha, Tahajjud)."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Congregational Prayer (Jama'ah) & Friday (Jumu'ah)",
                    body = "Prophet Muhammad ﷺ taught that congregational prayer surpasses praying alone by twenty-seven degrees (Sahih al-Bukhari 645). Followers align straight shoulder-to-shoulder and follow the Imam's movements immediately after him—never preceding him.\nJumu'ah (Friday) Prayer replaces Dhuhr for accountable resident men: it consists of two concise sermons (Khutbahs) listened to in attentive silence followed by 2 Fard rak'ahs led aloud (Surah Al-Jumu'ah 62:9)."
                ),
                LessonSection(
                    heading = "2. Prayer While Traveling (Qasr & Jam')",
                    body = "When traveling a valid journey distance (commonly ~80–89 km / ~50 miles in classical Fiqh), Allah grants the concession of Qasr: shortening 4-rak'ah obligatory prayers (Dhuhr, Asr, Isha) to 2 rak'ahs (Surah An-Nisa 4:101). Fajr (2) and Maghrib (3) are never shortened. The majority of schools also allow combining (Jam') Dhuhr+Asr and Maghrib+Isha during active travel when needed."
                ),
                LessonSection(
                    heading = "3. Making Up Missed Prayers (Qada)",
                    body = "Prophet Muhammad ﷺ said: 'Whoever forgets a prayer or sleeps through it, its expiation is to pray it as soon as he remembers it' (Sahih al-Bukhari 597). Never despair—sincerely repent for any deliberate neglect and make up missed obligatory prayers calmly and consistently."
                ),
                LessonSection(
                    heading = "4. Voluntary Prayers (Sunnah & Nafl)",
                    body = "Beyond the 17 Fard rak'ahs, voluntary prayers draw a believer closer to Allah:\n• Sunnah Rawatib (12 daily rak'ahs linked to the 5 prayers: 2 before Fajr, 4 before & 2 after Dhuhr, 2 after Maghrib, 2 after Isha — Sahih Muslim 728).\n• Witr: Odd-numbered night prayer concluding the day's prayers.\n• Duha (Forenoon) and Tahajjud (Late Night) prayers for deep peace and answered dua."
                )
            ),
            examplesAndScenarios = listOf(
                "Travel Scenario: You drive 150 km to another city. At Dhuhr and Asr, you shorten each 4-rak'ah prayer to 2 rak'ahs (Qasr).",
                "Oversleeping Scenario: You accidentally sleep past Fajr sunrise. Immediately upon waking, perform Wudu and pray Fajr (Qada) without delay."
            ),
            importantPoints = listOf(
                "Never talk or scroll on your phone while the Imam delivers the Friday Khutbah (Sahih al-Bukhari 934).",
                "Fajr and Maghrib are never shortened during travel."
            ),
            commonMistakes = listOf(
                "Shortening Maghrib from 3 rak'ahs to 2 during travel (incorrect—only 4-rak'ah prayers are shortened).",
                "Skipping prayer completely while traveling instead of using the easy Qasr concession."
            ),
            evidenceNotes = listOf(
                EvidenceNote(
                    label = "Quranic Evidence",
                    reference = "Surah Al-Jumu'ah 62:9 & Surah An-Nisa 4:101",
                    text = "Commands hastening to Friday remembrance and permits shortening Salah while traveling.",
                    quranSurah = 62,
                    quranAyah = 9
                ),
                EvidenceNote(
                    label = "Hadith Evidence",
                    reference = "Sahih al-Bukhari 597 & 645; Sahih Muslim 728",
                    text = "Establishes immediate Qada upon remembering, 27-fold reward of Jama'ah, and the 12 daily Sunnah Rawatib."
                )
            ),
            scholarlyDifferences = "In Hanafi Fiqh, combining prayers (Jam') while traveling is generally limited to apparent combining (praying the first at the very end of its time and the second at the start of its time), except at Arafah and Muzdalifah during Hajj; Maliki, Shafi'i, and Hanbali schools allow true combining (Jam' Taqdim / Ta'khir) during travel.",
            summaryPoints = listOf(
                "Jama'ah builds unity and carries 27-fold reward.",
                "Travelers shorten 4-rak'ah Fard prayers to 2 (Qasr); Fajr and Maghrib remain unchanged.",
                "Voluntary Sunnah, Witr, Duha, and Tahajjud nurture spiritual closeness to Allah."
            ),
            linkedArabicWordIds = listOf("w_salah", "w_sunnah", "w_masjid"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l3_s1",
                    topicTag = "qasr_travel",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "During travel (Qasr), which obligatory prayers are shortened to 2 rak'ahs?",
                    options = listOf(
                        "Dhuhr, Asr, and Isha (the 4-rak'ah prayers)",
                        "All five daily prayers including Maghrib",
                        "Only Fajr and Maghrib",
                        "None of them"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Only the 4-rak'ah obligatory prayers (Dhuhr, Asr, Isha) are shortened to 2 during Qasr; Fajr remains 2 and Maghrib remains 3.",
                    sourceRef = "Surah An-Nisa 4:101; Sahih Muslim 685"
                ),
                EduQuestion(
                    id = "q_l3_s2",
                    topicTag = "qada_prayer",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "You set an alarm for Fajr but slept deeply through it and woke up after sunrise. What is the Prophetic instruction?",
                    options = listOf(
                        "Perform Wudu and pray Fajr immediately upon waking (Qada)",
                        "Wait until tomorrow's Fajr and pray double",
                        "Do not pray it at all since sunrise passed",
                        "Give charity instead of praying"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ taught that whoever oversleeps or forgets a prayer must pray it immediately upon remembering (Sahih al-Bukhari 597).",
                    sourceRef = "Sahih al-Bukhari 597"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Jumu'ah 62:9", "The Noble Quran", "62:9", null, SourceType.QURAN, "https://quran.com/62/9", 62, 9),
                VerifiedSource("Congregational Prayer Reward", "Sahih al-Bukhari", "Hadith 645", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:645"),
                VerifiedSource("Making Up Forgotten Prayer", "Sahih al-Bukhari", "Hadith 597", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:597")
            ),
            primaryQuranRef = 62 to 9
        )
    )

    val levels: List<EduLevel> = listOf(
        EduLevel(
            levelNumber = 1,
            title = "Islamic Foundations",
            subtitle = "Meaning of Islam, Five Pillars, Six Articles & Tawheed",
            summary = "Build an unshakeable understanding of what Islam means, the Five Pillars, the Six Articles of Faith, Tawheed, and the mission of Prophet Muhammad ﷺ.",
            iconKey = "FOUNDATIONS",
            modules = listOf(
                EduModule(
                    id = "m1_core_message",
                    levelNumber = 1,
                    orderInLevel = 1,
                    title = "Core Foundations of Faith",
                    subtitle = "3 guided lessons on Islam, Pillars, Iman & Tawheed",
                    lessonIds = listOf("l1_intro_islam", "l1_five_pillars", "l1_six_articles_tawheed"),
                    moduleExamQuestions = listOf(
                        EduQuestion(
                            id = "ex_m1_1",
                            topicTag = "meaning_of_islam",
                            type = EduQuestionType.MULTIPLE_CHOICE,
                            prompt = "Which Quranic verse states that jinn and humanity were created to worship Allah?",
                            options = listOf("Surah Adh-Dhariyat 51:56", "Surah Al-Kawthar 108:1", "Surah Al-Fil 105:1", "Surah Al-Masad 111:1"),
                            correctOptionIndex = 0,
                            explanation = "Surah Adh-Dhariyat 51:56 states: 'And I did not create the jinn and mankind except to worship Me.'",
                            sourceRef = "Surah Adh-Dhariyat 51:56"
                        ),
                        EduQuestion(
                            id = "ex_m1_2",
                            topicTag = "five_pillars",
                            type = EduQuestionType.TRUE_FALSE,
                            prompt = "True or False: Hajj is obligatory once in a lifetime only for Muslims who are physically and financially able.",
                            options = listOf("True", "False"),
                            correctOptionIndex = 0,
                            explanation = "True. Surah Ali 'Imran 3:97 specifies 'for whoever is able to find thereto a way.'",
                            sourceRef = "Surah Ali 'Imran 3:97"
                        ),
                        EduQuestion(
                            id = "ex_m1_3",
                            topicTag = "tawheed",
                            type = EduQuestionType.MATCHING,
                            prompt = "Match each aspect of Tawheed to its clear meaning:",
                            matchingPairs = listOf(
                                "Rububiyyah" to "Allah alone creates and governs the universe",
                                "Uluhiyyah" to "All worship belongs exclusively to Allah",
                                "Asma was-Sifat" to "Allah's unmatched Beautiful Names & Attributes"
                            ),
                            explanation = "These three dimensions describe Allah's unique Lordship, right to worship, and perfection.",
                            sourceRef = "Surah Al-Ikhlas 112; Surah Ash-Shura 42:11"
                        )
                    )
                )
            ),
            levelExamQuestions = listOf(
                EduQuestion(
                    id = "ex_l1_1",
                    topicTag = "hadith_jibril",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "In the Hadith of Jibril (Sahih Muslim 8), how did Prophet Muhammad ﷺ define Ihsan?",
                    options = listOf(
                        "To worship Allah as though you see Him, and knowing that He sees you",
                        "To memorize all Arabic grammar rules",
                        "To fast every single day of the year",
                        "To give away all of your possessions"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Ihsan is spiritual excellence and constant awareness of Allah's presence.",
                    sourceRef = "Sahih Muslim 8"
                ),
                EduQuestion(
                    id = "ex_l1_2",
                    topicTag = "five_pillars",
                    type = EduQuestionType.ORDERING,
                    prompt = "Order the Five Pillars of Islam cleanly:",
                    correctOrderItems = listOf("Shahadah", "Salah", "Zakat", "Sawm (Ramadan)", "Hajj"),
                    explanation = "The Five Pillars structure outward Islamic devotion (Sahih al-Bukhari 8).",
                    sourceRef = "Sahih al-Bukhari 8"
                ),
                EduQuestion(
                    id = "ex_l1_3",
                    topicTag = "six_articles",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "How many Articles of Faith (Arkan al-Iman) are established in the Hadith of Jibril?",
                    options = listOf("Six", "Three", "Five", "Eight"),
                    correctOptionIndex = 0,
                    explanation = "Belief in Allah, His Angels, His Books, His Messengers, the Last Day, and Al-Qadar (6 articles).",
                    sourceRef = "Sahih Muslim 8"
                ),
                EduQuestion(
                    id = "ex_l1_4",
                    topicTag = "purpose_of_worship",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "A new Muslim asks if working a lawful job honestly to feed their family counts as good in Islam. What is the accurate answer?",
                    options = listOf(
                        "Yes, with sincere intention, lawful provision is rewarded as charity and worship",
                        "No, only mosque rituals are rewarded",
                        "Only if they work on Fridays",
                        "Work is unrelated to Islamic ethics"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ taught that spending on one's family seeking Allah's reward is counted as charity (Sahih al-Bukhari 55).",
                    sourceRef = "Sahih al-Bukhari 55"
                ),
                EduQuestion(
                    id = "ex_l1_5",
                    topicTag = "tawheed",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Prophet Muhammad ﷺ is described in Surah Al-Anbiya (21:107) as a mercy to all worlds.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 0,
                    explanation = "True. 'And We have not sent you, [O Muhammad], except as a mercy to the worlds.' (21:107).",
                    sourceRef = "Surah Al-Anbiya 21:107"
                )
            )
        ),

        EduLevel(
            levelNumber = 2,
            title = "Purification & Cleanliness",
            subtitle = "Taharah, Najasa, Istinja, Wudu, Ghusl & Tayammum",
            summary = "Master physical hygiene, removing impurities, step-by-step Wudu, Ghusl, Tayammum, and avoiding common purification mistakes.",
            iconKey = "PURIFICATION",
            modules = listOf(
                EduModule(
                    id = "m2_purification",
                    levelNumber = 2,
                    orderInLevel = 1,
                    title = "Complete Ritual Purity (Taharah)",
                    subtitle = "3 practical lessons on hygiene, Wudu, Ghusl & Tayammum",
                    lessonIds = listOf("l2_taharah_najasa", "l2_wudu_guide", "l2_ghusl_tayammum")
                )
            ),
            levelExamQuestions = listOf(
                EduQuestion(
                    id = "ex_l2_1",
                    topicTag = "wudu_order",
                    type = EduQuestionType.ORDERING,
                    prompt = "Order the 4 obligatory (Fard) limbs of Wudu from Surah Al-Ma'idah 5:6:",
                    correctOrderItems = listOf("Face", "Arms including elbows", "Wiping the head", "Feet including ankles"),
                    explanation = "These four are mandated directly in Surah Al-Ma'idah 5:6.",
                    sourceRef = "Surah Al-Ma'idah 5:6"
                ),
                EduQuestion(
                    id = "ex_l2_2",
                    topicTag = "wudu_invalidators",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "Which of the following definitely invalidates Wudu across all schools of Fiqh?",
                    options = listOf(
                        "Passing wind (gas) or using the restroom",
                        "Drinking water",
                        "Walking barefoot on a clean carpet",
                        "Sweating on a warm day"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Anything exiting the front or back passages invalidates Wudu by scholarly consensus.",
                    sourceRef = "Sahih al-Bukhari 135"
                ),
                EduQuestion(
                    id = "ex_l2_3",
                    topicTag = "tayammum_conditions",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Tayammum uses clean natural earth or dust when water is unavailable or medically harmful.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 0,
                    explanation = "True. Legislated directly in Surah Al-Ma'idah 5:6 as a divine ease.",
                    sourceRef = "Surah Al-Ma'idah 5:6"
                ),
                EduQuestion(
                    id = "ex_l2_4",
                    topicTag = "ghusl_steps",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "Before Friday prayer, a Muslim is in a state of major ritual impurity (Janabah). Is Wudu alone sufficient to pray?",
                    options = listOf(
                        "No, Ghusl (full ritual bath) is required to lift Janabah",
                        "Yes, Wudu alone is enough",
                        "Only washing hands and face is enough",
                        "Tayammum is better even with warm water available"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Surah Al-Ma'idah 5:6 mandates Ghusl to lift the state of Janabah before Salah.",
                    sourceRef = "Surah Al-Ma'idah 5:6"
                )
            )
        ),

        EduLevel(
            levelNumber = 3,
            title = "Salah & Worship",
            subtitle = "Prayer times, postures, Fard/Sunnah acts, Jama'ah, Jumu'ah, Qasr & Qada",
            summary = "Learn to establish confident, calm, accurate daily Salah—including congregational, Friday, travel, missed, and voluntary prayers.",
            iconKey = "SALAH",
            modules = listOf(
                EduModule(
                    id = "m3_salah_core",
                    levelNumber = 3,
                    orderInLevel = 1,
                    title = "Establishing Daily & Special Prayers",
                    subtitle = "3 practical lessons linked with RuhZena's Visual Prayer Coach",
                    lessonIds = listOf("l3_salah_foundations", "l3_salah_postures", "l3_special_prayers")
                )
            ),
            levelExamQuestions = listOf(
                EduQuestion(
                    id = "ex_l3_1",
                    topicTag = "salah_rakahs",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "How many total obligatory (Fard) rak'ahs are prayed across the five daily prayers?",
                    options = listOf("17 rak'ahs (2+4+4+3+4)", "12 rak'ahs", "20 rak'ahs", "10 rak'ahs"),
                    correctOptionIndex = 0,
                    explanation = "Fajr (2) + Dhuhr (4) + Asr (4) + Maghrib (3) + Isha (4) = 17 Fard rak'ahs.",
                    sourceRef = "Sahih al-Bukhari 350"
                ),
                EduQuestion(
                    id = "ex_l3_2",
                    topicTag = "salah_sequence",
                    type = EduQuestionType.ORDERING,
                    prompt = "Order the core postures of one Rak'ah:",
                    correctOrderItems = listOf("Qiyam (Standing)", "Ruku' (Bowing)", "I'tidal (Standing upright)", "Sujud (Prostration)"),
                    explanation = "Each rak'ah moves from standing to bowing, rising upright, and two prostrations with stillness.",
                    sourceRef = "Sahih al-Bukhari 757"
                ),
                EduQuestion(
                    id = "ex_l3_3",
                    topicTag = "qasr_travel",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Maghrib prayer is shortened from 3 rak'ahs to 2 rak'ahs while traveling.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 1,
                    explanation = "False. Maghrib always remains 3 rak'ahs and Fajr remains 2; only 4-rak'ah prayers are shortened to 2.",
                    sourceRef = "Sahih Muslim 685"
                ),
                EduQuestion(
                    id = "ex_l3_4",
                    topicTag = "tumaninah",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "Someone finishes bowing and immediately drops into prostration without pausing upright. What key component is missing?",
                    options = listOf(
                        "Tuma'ninah (calm stillness in each posture)",
                        "Raising the voice loudly",
                        "Praying faster",
                        "Changing direction"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ taught pausing calmly until every joint settles in every posture (Sahih al-Bukhari 757).",
                    sourceRef = "Sahih al-Bukhari 757"
                )
            )
        )
    )
}

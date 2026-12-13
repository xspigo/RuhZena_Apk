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

object BeginnerCurriculumHistoryAndAdvanced {

    val lessons: List<EduLesson> = listOf(
        // ==================== LEVEL 7: SEERAH & ISLAMIC HISTORY ====================
        EduLesson(
            id = "l7_seerah_makkan_period",
            levelNumber = 7,
            moduleId = "m7_seerah",
            libraryCategoryIds = listOf("cat_seerah", "cat_history"),
            title = "Pre-Islamic Arabia, Birth of the Prophet ﷺ & The Makkan Era",
            subtitle = "From 570 CE to the First Revelation, early persecution, and migration to Abyssinia",
            subject = "Seerah & History",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 10,
            contentType = LessonContentType.HISTORY_BIOGRAPHY,
            introduction = "Studying the Seerah (biography of Prophet Muhammad ﷺ) illuminates how revelation entered human history, transforming a fractured society through mercy, integrity, and unshakeable perseverance.",
            learningObjectives = listOf(
                "Describe the social and religious landscape of pre-Islamic Arabia (Jahiliyyah).",
                "Trace the birth, upbringing, and reputation of Muhammad ﷺ as As-Sadiq al-Amin.",
                "Summarize the First Revelation in Cave Hira, early dawah, persecution, and migration to Abyssinia."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Pre-Islamic Arabia & Birth of Muhammad ﷺ",
                    body = "Before Islam, Arabia was marked by tribal feuds, idol worship around the Ka'bah, economic exploitation, and disregard for orphans and daughters—yet also retained virtues like hospitality, courage, and poetry. Around 570 CE (the Year of the Elephant), Muhammad ibn Abdullah ﷺ was born in Makkah as an orphan—his father Abdullah passed away before his birth, and his mother Aminah passed away when he was six. Raised by his grandfather Abdul-Muttalib and uncle Abu Talib, he became universally known across Makkah as As-Sadiq al-Amin (the Truthful, the Trustworthy), marrying the noble Khadijah bint Khuwaylid (may Allah be pleased with her) at age twenty-five."
                ),
                LessonSection(
                    heading = "2. The First Revelation in Cave Hira (610 CE)",
                    body = "At age forty, while reflecting quietly in Cave Hira during Ramadan, Angel Jibril appeared with the opening verses of Surah Al-'Alaq (96:1–5): 'Read in the name of your Lord who created...' Returning home trembling, Khadijah (RA) comforted him with timeless words: 'By Allah, Allah will never disgrace you—you uphold family ties, assist the needy, honor guests, and support truth' (Sahih al-Bukhari 3)."
                ),
                LessonSection(
                    heading = "3. Early Message, Persecution & Migration to Abyssinia",
                    body = "For three years the call to Tawheed was shared privately, then openly. Early believers—including Bilal ibn Rabah, Sumayyah, Yasir, and Ammar—endured severe torture and a three-year economic boycott in Shi'b Abi Talib. To protect vulnerable believers, the Prophet ﷺ sent groups to Abyssinia (modern Ethiopia/Eritrea), ruled by the just Christian king Al-Najashi (Negus), where Ja'far ibn Abi Talib articulated Islam's beauty and the Muslims lived safely."
                )
            ),
            diagramType = LessonDiagramType.SEERAH_TIMELINE,
            importantPoints = listOf(
                "Thirteen years of Makkan revelation focused primarily on Tawheed, character, patience, and faith in the Hereafter.",
                "The Night Journey (Al-Isra wal-Mi'raj) came after the Year of Sorrow (passing of Khadijah and Abu Talib), gifting the five daily prayers."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Al-'Alaq 96:1–5", "The very first verses revealed to Prophet Muhammad ﷺ in Cave Hira.", quranSurah = 96, quranAyah = 1),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 3", "Authentic narration of the beginning of revelation and Khadijah's reassurance.")
            ),
            summaryPoints = listOf(
                "Long before prophethood, Muhammad ﷺ earned universal trust as As-Sadiq al-Amin.",
                "Revelation began with 'Iqra' (Read) in Cave Hira at age 40.",
                "Early believers met Makkan persecution with dignity, patience, and refuge in Abyssinia."
            ),
            linkedArabicWordIds = listOf("w_rasul", "w_hijrah", "w_sabr"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l7_m1",
                    topicTag = "first_revelation",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "Which Surah's opening five verses were the very first revelation in Cave Hira?",
                    options = listOf("Surah Al-'Alaq (96:1–5)", "Surah Al-Baqarah (2:1–5)", "Surah Yasin (36:1–5)", "Surah An-Nas (114:1–5)"),
                    correctOptionIndex = 0,
                    explanation = "Angel Jibril delivered Surah Al-'Alaq 96:1–5 ('Iqra bismi Rabbikalladhi khalaq...') in Cave Hira (Sahih al-Bukhari 3).",
                    sourceRef = "Sahih al-Bukhari 3; Surah Al-'Alaq 96:1–5"
                ),
                EduQuestion(
                    id = "q_l7_m2",
                    topicTag = "abyssinia",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Prophet Muhammad ﷺ advised persecuted early Muslims to migrate to Abyssinia because its Christian king Al-Najashi was known for justice.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 0,
                    explanation = "True. The Prophet ﷺ described him as a king under whom no one is wronged (Ibn Hisham, As-Sirah an-Nabawiyyah).",
                    sourceRef = "Ibn Hisham, As-Sirah an-Nabawiyyah"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-'Alaq 96:1–5", "The Noble Quran", "96:1–5", null, SourceType.QURAN, "https://quran.com/96/1", 96, 1),
                VerifiedSource("Beginning of Revelation", "Sahih al-Bukhari", "Hadith 3", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3"),
                VerifiedSource("As-Sirah an-Nabawiyyah", "Ibn Hisham", "Makkan Period & Abyssinia", null, SourceType.SEERAH)
            ),
            primaryQuranRef = 96 to 1
        ),

        EduLesson(
            id = "l7_seerah_madinah_caliphs",
            levelNumber = 7,
            moduleId = "m7_seerah",
            libraryCategoryIds = listOf("cat_seerah", "cat_history"),
            title = "Hijrah, Madinah Community, Conquest of Makkah & The Rightly Guided Caliphs",
            subtitle = "Building the Madinan society, Treaty of Hudaybiyyah, Final Sermon, Khulafa ar-Rashidun & Islamic civilization",
            subject = "Seerah & History",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 11,
            contentType = LessonContentType.HISTORY_BIOGRAPHY,
            introduction = "The Hijrah (622 CE) marks the start of the Islamic lunar calendar and the birth of a pluralistic, principled community in Madinah—leading eventually to the peaceful Conquest of Makkah and a global civilization of scholarship and justice.",
            learningObjectives = listOf(
                "Trace the Hijrah, brotherhood of Muhajirun and Ansar, and the Constitution of Madinah.",
                "Explain the significance of Badr, Uhud, Khandaq, Treaty of Hudaybiyyah, Conquest of Makkah, and the Farewell Sermon.",
                "Summarize the leadership of the Four Rightly Guided Caliphs and contributions of Islamic civilization."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Hijrah & Building the Community of Madinah (622 CE)",
                    body = "Accompanied by Abu Bakr as-Siddiq (RA), the Prophet ﷺ migrated to Yathrib (Al-Madinah al-Munawwarah). His first foundational steps were: building Masjid an-Nabawi, establishing deep brotherhood (Mu'akhat) between the Muhajirun (migrants) and Ansar (helpers), and drafting the Charter of Madinah outlining mutual security, justice, and religious coexistence."
                ),
                LessonSection(
                    heading = "2. Major Events, Treaty of Hudaybiyyah & Conquest of Makkah",
                    body = "Defensive milestones tested and strengthened the young community: the Battle of Badr (2 AH), Battle of Uhud (3 AH, teaching the vital lesson of discipline and obedience), and Battle of the Trench / Khandaq (5 AH). In 6 AH, the Prophet ﷺ signed the strategic peace Treaty of Hudaybiyyah, which the Quran called a 'clear victory' (Surah Al-Fath 48:1) because peace allowed Islam's message to spread rapidly across Arabia. When Quraysh later violated the treaty, the Prophet ﷺ entered Makkah peacefully in 8 AH (630 CE) and granted general amnesty to former persecutors: 'Go, for you are free.'"
                ),
                LessonSection(
                    heading = "3. The Farewell Sermon (10 AH) & Passing of the Prophet ﷺ",
                    body = "During the Farewell Pilgrimage (10 AH / 632 CE), Prophet Muhammad ﷺ addressed over 100,000 believers, declaring the sanctity of life, property, and honor, abolishing interest (Riba) and blood feuds, affirming the rights of women, and proclaiming human equality: 'An Arab has no superiority over a non-Arab... except by piety (Taqwa) and good action' (Musnad Ahmad 23489; Sahih Muslim 1218). He passed away peacefully in Madinah in Rabi' al-Awwal 11 AH."
                ),
                LessonSection(
                    heading = "4. The Four Rightly Guided Caliphs & Islamic Civilization",
                    body = "• Abu Bakr as-Siddiq (11–13 AH): Unified Arabia after the Prophet's passing and commissioned the first compiled manuscript of the Quran.\n• Umar ibn al-Khattab (13–23 AH): Established public administration, the Hijri calendar, judicial equity, and welfare support for the needy.\n• Uthman ibn Affan (23–35 AH): Standardized and distributed official copies of the Quran across major regions.\n• Ali ibn Abi Talib (35–40 AH): Celebrated for profound scholarship, eloquence, justice, and steadfast devotion.\nSubsequent centuries saw Islamic civilization flourish across Baghdad, Cordoba, Cairo, Damascus, and Samarkand—pioneering algebra (Al-Khwarizmi), optics (Ibn al-Haytham), medicine (Ibn Sina, Al-Razi), public hospitals, libraries, and universities such as Al-Qarawiyyin (founded by Fatima al-Fihri)."
                )
            ),
            comparisonTable = LessonTable(
                title = "The Four Rightly Guided Caliphs (Al-Khulafa ar-Rashidun)",
                headers = listOf("Caliph", "Era (AH)", "Enduring Legacy"),
                rows = listOf(
                    listOf("Abu Bakr as-Siddiq (RA)", "11–13 AH", "Preserved unity & first Quran compilation"),
                    listOf("Umar ibn al-Khattab (RA)", "13–23 AH", "Institutional justice, Hijri calendar, public welfare"),
                    listOf("Uthman ibn Affan (RA)", "23–35 AH", "Standardized Quranic Mushaf distribution"),
                    listOf("Ali ibn Abi Talib (RA)", "35–40 AH", "Deep jurisprudence, courage & scholarly wisdom")
                )
            ),
            importantPoints = listOf(
                "The Conquest of Makkah stands out in world history for mercy and forgiveness rather than vengeance.",
                "Islamic civilization saw science, medicine, and literacy as harmonious with faith."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Al-Fath 48:1 & Surah Al-Hujurat 49:13", "Affirms Hudaybiyyah as a manifest victory and establishes human equality based on Taqwa.", quranSurah = 49, quranAyah = 13),
                EvidenceNote("Hadith Evidence", "Sahih Muslim 1218 & Sahih al-Bukhari 4986", "Farewell Pilgrimage sermon (Muslim 1218) and compilation of the Quran under Abu Bakr and Uthman (Bukhari 4986–4987).")
            ),
            summaryPoints = listOf(
                "Hijrah established a compassionate, principled community in Madinah.",
                "Peaceful diplomacy (Hudaybiyyah) and mercy (Conquest of Makkah) defined Prophetic leadership.",
                "The Four Rightly Guided Caliphs preserved the Quran and built institutions of justice."
            ),
            linkedArabicWordIds = listOf("w_hijrah", "w_ummah", "w_masjid", "w_ilm"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l7_c1",
                    topicTag = "caliphs_order",
                    type = EduQuestionType.ORDERING,
                    prompt = "Arrange the Four Rightly Guided Caliphs in chronological order:",
                    correctOrderItems = listOf(
                        "Abu Bakr as-Siddiq (RA)",
                        "Umar ibn al-Khattab (RA)",
                        "Uthman ibn Affan (RA)",
                        "Ali ibn Abi Talib (RA)"
                    ),
                    explanation = "These four Companions led the Muslim community sequentially from 11 AH to 40 AH.",
                    sourceRef = "Ibn Kathir, Al-Bidayah wan-Nihayah"
                ),
                EduQuestion(
                    id = "q_l7_c2",
                    topicTag = "farewell_sermon",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "In the Farewell Sermon, what is the sole criterion of superiority among human beings before Allah?",
                    options = listOf("Piety (Taqwa) and righteous conduct", "Tribal ancestry", "Wealth and status", "Language spoken"),
                    correctOptionIndex = 0,
                    explanation = "Echoing Surah Al-Hujurat 49:13, the Prophet ﷺ abolished racial and tribal superiority.",
                    sourceRef = "Surah Al-Hujurat 49:13; Musnad Ahmad 23489"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Hujurat 49:13", "The Noble Quran", "49:13", null, SourceType.QURAN, "https://quran.com/49/13", 49, 13),
                VerifiedSource("Farewell Pilgrimage Narration", "Sahih Muslim", "Hadith 1218", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:1218"),
                VerifiedSource("Compilation of the Quran", "Sahih al-Bukhari", "Hadith 4986–4987", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:4986")
            ),
            primaryQuranRef = 49 to 13
        ),

        // ==================== LEVEL 9: ADVANCED ISLAMIC KNOWLEDGE ====================
        EduLesson(
            id = "l9_fiqh_hadith_tafsir",
            levelNumber = 9,
            moduleId = "m9_advanced_sciences",
            libraryCategoryIds = listOf("cat_fiqh", "cat_hadith", "cat_quran_tafsir", "cat_advanced"),
            title = "Introduction to Fiqh, Hadith Sciences, Tafsir & Usul al-Fiqh",
            subtitle = "How Islamic scholars preserve revelation, authenticate Hadith, and derive legal rulings",
            subject = "Advanced Islamic Studies",
            difficulty = LessonDifficulty.ADVANCED,
            estimatedMinutes = 11,
            contentType = LessonContentType.CONCEPT,
            introduction = "Islamic scholarship developed some of the world's most rigorous methodologies for preserving texts, authenticating historical chains of narration, interpreting scripture, and deriving ethical rulings.",
            learningObjectives = listOf(
                "Define Fiqh, Usul al-Fiqh, Ulum al-Hadith, and Tafsir accurately.",
                "Explain the five criteria of a Sahih (authentic) Hadith (Isnad & Matn).",
                "Identify the primary sources of Islamic jurisprudence and classical methods of Tafsir."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Fiqh & Usul al-Fiqh (Principles of Jurisprudence)",
                    body = "Fiqh literally means 'deep understanding'—specifically understanding practical Islamic rulings from their detailed evidences. Usul al-Fiqh is the disciplined methodology governing how rulings are derived from four primary sources agreed upon by the majority of Sunni jurists:\n1. Al-Quran (primary divine revelation).\n2. As-Sunnah (authentic Prophetic teachings).\n3. Al-Ijma' (consensus of qualified scholars in a given era).\n4. Al-Qiyas (sound analogical reasoning based on a shared effective cause, 'illah).\nFiqh classifies human actions into five ethical categories: Fard/Wajib (obligatory), Mustahabb/Sunnah (recommended), Mubah (permissible), Makruh (disliked), and Haram (prohibited)."
                ),
                LessonSection(
                    heading = "2. Hadith Sciences (Mustalah al-Hadith)",
                    body = "To protect the Prophet's words from error or fabrication, Hadith scholars examined both the Isnad (chain of narrators) and Matn (text content). A Hadith is graded Sahih (authentic) only when FIVE strict criteria are met simultaneously:\n1. Unbroken chain of narrators (Ittisal as-Sanad).\n2. Integrity & moral uprightness of every narrator ('Adalah).\n3. Proven precision & memory of every narrator (Dabt).\n4. Freedom from anomalous contradiction with stronger reports (no Shudhudh).\n5. Freedom from subtle hidden defects (no 'Illah).\nGrades include Sahih (authentic), Hasan (sound/good), Da'if (weak—missing one or more conditions), and Mawdu' (fabricated—strictly rejected)."
                ),
                LessonSection(
                    heading = "3. Science of Tafsir (Quranic Exegesis)",
                    body = "Authentic Tafsir interprets the Quran carefully rather than by personal whim, prioritizing: (1) Quran explaining Quran, (2) authentic Sunnah explanations, (3) understandings of the Companions who witnessed revelation, (4) classical Arabic linguistics and context of revelation (Asbab an-Nuzul). Renowned classical works include Tafsir at-Tabari, Tafsir Ibn Kathir, Tafsir al-Qurtubi, and Tafsir as-Sa'di."
                )
            ),
            diagramType = LessonDiagramType.FIQH_USUL_TREE,
            comparisonTable = LessonTable(
                title = "Five Legal Rulings (Al-Ahkam al-Khamsah)",
                headers = listOf("Ruling", "Meaning", "Example"),
                rows = listOf(
                    listOf("Fard / Wajib", "Obligatory", "Five daily prayers, honesty"),
                    listOf("Mustahabb / Sunnah", "Recommended", "Voluntary charity, smiling"),
                    listOf("Mubah", "Permissible / Neutral", "Choosing lawful foods or hobbies"),
                    listOf("Makruh", "Disliked (better avoided)", "Wasting water during Wudu"),
                    listOf("Haram", "Prohibited", "Theft, backbiting, intoxicants")
                )
            ),
            importantPoints = listOf(
                "Never quote a 'Hadith' without checking its source and grading.",
                "Tafsir requires deep Arabic grammar, Hadith knowledge, and context—not guessing from a translated sentence alone."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah An-Nahl 16:44 & Surah An-Nisa 4:59", "Establishes the Prophet's role in clarifying the Quran and returning matters to Allah and His Messenger.", quranSurah = 16, quranAyah = 44),
                EvidenceNote("Scholarly Reference", "Ibn al-Salah, Muqaddimah; Imam ash-Shafi'i, Ar-Risalah", "Foundational classical manuals of Hadith authentication and Usul al-Fiqh.")
            ),
            summaryPoints = listOf(
                "Usul al-Fiqh grounds legal rulings in Quran, Sunnah, Ijma', and Qiyas.",
                "Sahih Hadith authentication verifies five rigorous criteria across narrator chains and text.",
                "Sound Tafsir explains the Quran via Quran, Sunnah, Companions, and classical Arabic."
            ),
            linkedArabicWordIds = listOf("w_fiqh", "w_hadith", "w_tafsir", "w_ilm"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l9_f1",
                    topicTag = "usul_fiqh",
                    type = EduQuestionType.ORDERING,
                    prompt = "Order the four primary agreed sources of Sunni Usul al-Fiqh from highest priority downward:",
                    correctOrderItems = listOf("Al-Quran", "As-Sunnah", "Al-Ijma' (Scholarly Consensus)", "Al-Qiyas (Analogical Reasoning)"),
                    explanation = "Jurisprudence always begins with Quran, then authentic Sunnah, then Ijma', then Qiyas.",
                    sourceRef = "Imam ash-Shafi'i, Ar-Risalah"
                ),
                EduQuestion(
                    id = "q_l9_f2",
                    topicTag = "hadith_sciences",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "In Hadith sciences, what does the term 'Isnad' refer to?",
                    options = listOf(
                        "The chain of narrators transmitting the report back to its source",
                        "The English translation of the report",
                        "The alphabetical index of chapters",
                        "A personal opinion of a reader"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Isnad is the chain of transmission; Matn is the wording/text of the narration.",
                    sourceRef = "Ibn al-Salah, Ulum al-Hadith"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah An-Nahl 16:44", "The Noble Quran", "16:44", null, SourceType.QURAN, "https://quran.com/16/44", 16, 44),
                VerifiedSource("Ar-Risalah (Foundations of Usul al-Fiqh)", "Imam Muhammad ibn Idris ash-Shafi'i", "Classical Manual", null, SourceType.FIQH),
                VerifiedSource("Muqaddimah fi Ulum al-Hadith", "Imam Ibn al-Salah", "Definition of Sahih Hadith", null, SourceType.SCHOLARLY)
            ),
            primaryQuranRef = 16 to 44
        ),

        EduLesson(
            id = "l9_madhabs_ikhtilaf_verification",
            levelNumber = 9,
            moduleId = "m9_advanced_sciences",
            libraryCategoryIds = listOf("cat_fiqh", "cat_scholars", "cat_advanced"),
            title = "Schools of Jurisprudence (Madhabs), Ikhtilaf & Verifying Islamic Information",
            subtitle = "The four Sunni Madhabs, etiquette of scholarly differences, and critical media verification",
            subject = "Advanced Islamic Studies",
            difficulty = LessonDifficulty.ADVANCED,
            estimatedMinutes = 10,
            contentType = LessonContentType.CONCEPT,
            introduction = "Encountering different rulings among Muslims can confuse beginners unless they understand the four classical schools of jurisprudence (Madhabs) and the noble etiquette of scholarly disagreement (Adab al-Ikhtilaf).",
            learningObjectives = listOf(
                "Identify the four major Sunni Madhabs and their founding Imams.",
                "Understand why legitimate scholarly differences (Ikhtilaf) exist in secondary Fiqh matters while unity remains in core creed and pillars.",
                "Apply a practical checklist to verify Islamic quotes, videos, and online claims."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. The Four Major Sunni Schools (Madhabs)",
                    body = "All four schools share the exact same Quran, Creed (Aqeedah), and Five Pillars, differing only in structured interpretive methodologies on secondary legal details:\n• Hanafi School — Imam Abu Hanifah (80–150 AH, Kufa): Renowned for systematic legal reasoning, Qiyas, and Juristic Preference (Istihsan).\n• Maliki School — Imam Malik ibn Anas (93–179 AH, Madinah): Emphasized the living practice of the people of Madinah ('Amal Ahl al-Madinah) and public welfare (Maslahah Mursalah).\n• Shafi'i School — Imam Muhammad ibn Idris ash-Shafi'i (150–204 AH): Codified Usul al-Fiqh systematically, harmonizing Hadith and reasoning.\n• Hanbali School — Imam Ahmad ibn Hanbal (164–241 AH, Baghdad): Anchored deeply in textual Hadith reports and sayings of the Companions."
                ),
                LessonSection(
                    heading = "2. Understanding Scholarly Differences (Ikhtilaf)",
                    body = "Valid differences arise naturally from subtle Arabic phrasing, multiple authentic Sunnah practices (like varied hand positions in Salah), or how scholars weigh complementary evidences. Classic golden maxim of Adab al-Ikhtilaf: 'We cooperate on what we agree upon, and show grace and respect in valid matters of juristic difference.' None of the four Imams ever declared each other outside Islam—they studied under and praised one another."
                ),
                LessonSection(
                    heading = "3. Verifying Islamic Information Responsibly",
                    body = "In the digital age, viral graphics frequently attach fabricated quotes to the Prophet ﷺ or misquote verses out of context. Always verify using five steps:\n1. Check primary sources directly (Quran Surah:Ayah; recognized Hadith books with authenticity grade).\n2. Confirm the speaker's credentials and whether they cite recognized scholarship.\n3. Beware sensationalist posts claiming 'Share with 10 people or bad luck will strike' (baseless superstition).\n4. Distinguish consensus rulings (Ijma') from valid Madhab opinions.\n5. Remember the Prophetic warning: 'Whoever intentionally attributes a lie to me, let him take his seat in the Fire' (Sahih al-Bukhari 107)."
                )
            ),
            comparisonTable = LessonTable(
                title = "The Four Sunni Schools of Jurisprudence",
                headers = listOf("School", "Imam", "Distinctive Methodological Strength"),
                rows = listOf(
                    listOf("Hanafi", "Abu Hanifah (80–150 AH)", "Systematic Qiyas & juristic equity (Istihsan)"),
                    listOf("Maliki", "Malik ibn Anas (93–179 AH)", "Madinan tradition & public interest (Maslahah)"),
                    listOf("Shafi'i", "Ash-Shafi'i (150–204 AH)", "Codified Usul al-Fiqh balancing texts & principles"),
                    listOf("Hanbali", "Ahmad ibn Hanbal (164–241 AH)", "Extensive Hadith compilation & textual fidelity")
                )
            ),
            importantPoints = listOf(
                "Never mock or attack a fellow Muslim for following a different recognized Madhab.",
                "Always verify viral Islamic quotes before forwarding them."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 107", "Strict warning against attributing unverified or fabricated statements to Prophet Muhammad ﷺ."),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 7352", "Affirms that a qualified scholar who exerts sincere scholarly effort (Ijtihad) receives two rewards if correct and one reward if mistaken.")
            ),
            summaryPoints = listOf(
                "The Hanafi, Maliki, Shafi'i, and Hanbali schools are four authentic scholarly paths within one united Ummah.",
                "Adab al-Ikhtilaf teaches humility, respect, and avoidance of sectarianism.",
                "Verify every Islamic quote against primary Quran, authentic Hadith, and qualified scholarship."
            ),
            linkedArabicWordIds = listOf("w_fiqh", "w_ilm", "w_sunnah", "w_ummah"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l9_m1",
                    topicTag = "madhabs",
                    type = EduQuestionType.MATCHING,
                    prompt = "Match each Sunni school of Fiqh with its founding Imam:",
                    matchingPairs = listOf(
                        "Hanafi" to "Imam Abu Hanifah",
                        "Maliki" to "Imam Malik ibn Anas",
                        "Shafi'i" to "Imam Muhammad ibn Idris ash-Shafi'i",
                        "Hanbali" to "Imam Ahmad ibn Hanbal"
                    ),
                    explanation = "All four Imams were great Sunni jurists who respected one another and served the Quran and Sunnah.",
                    sourceRef = "Classical Biographical Dictionaries (Siyar A'lam an-Nubala)"
                ),
                EduQuestion(
                    id = "q_l9_m2",
                    topicTag = "verifying_info",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "You receive a forwarded message quoting a 'Hadith' with no book name, no narrator, and a threat: 'Forward to 15 people tonight or face tragedy.' What should you do?",
                    options = listOf(
                        "Do not forward it—authentic Hadiths never carry chain-message threats; verify via reliable Hadith sources first",
                        "Forward it quickly just in case",
                        "Post it publicly to be safe",
                        "Edit the wording and resend it"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Chain-message threats are fabricated superstition, and Sahih al-Bukhari 107 strictly warns against attributing unverified statements to the Prophet ﷺ.",
                    sourceRef = "Sahih al-Bukhari 107"
                )
            ),
            sources = listOf(
                VerifiedSource("Warning Against Attributing Lies to the Prophet ﷺ", "Sahih al-Bukhari", "Hadith 107", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:107"),
                VerifiedSource("Reward of Qualified Ijtihad", "Sahih al-Bukhari", "Hadith 7352", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:7352")
            ),
            primaryQuranRef = 49 to 6
        )
    )

    val level7: EduLevel = EduLevel(
        levelNumber = 7,
        title = "Seerah & Islamic History",
        subtitle = "Makkan & Madinan Seerah, Final Sermon, Rightly Guided Caliphs & Civilization",
        summary = "Walk chronologically through the life of Prophet Muhammad ﷺ, the Four Rightly Guided Caliphs, and the golden contributions of Islamic civilization.",
        iconKey = "SEERAH",
        modules = listOf(
            EduModule(
                id = "m7_seerah",
                levelNumber = 7,
                orderInLevel = 1,
                title = "Prophetic Biography & Early History",
                subtitle = "2 rich chronological lessons covering the complete Seerah & Caliphs",
                lessonIds = listOf("l7_seerah_makkan_period", "l7_seerah_madinah_caliphs")
            )
        ),
        levelExamQuestions = listOf(
            EduQuestion(
                id = "ex_l7_1",
                topicTag = "seerah_timeline",
                type = EduQuestionType.ORDERING,
                prompt = "Order these milestones of the Seerah chronologically:",
                correctOrderItems = listOf(
                    "First Revelation in Cave Hira (610 CE)",
                    "Hijrah to Madinah (622 CE / 1 AH)",
                    "Treaty of Hudaybiyyah (6 AH)",
                    "Peaceful Conquest of Makkah (8 AH)",
                    "Farewell Pilgrimage & Sermon (10 AH)"
                ),
                explanation = "This authentic chronological sequence spans the 23 years of prophethood.",
                sourceRef = "Ibn Hisham, As-Sirah an-Nabawiyyah"
            ),
            EduQuestion(
                id = "ex_l7_2",
                topicTag = "caliphs_order",
                type = EduQuestionType.MULTIPLE_CHOICE,
                prompt = "Which Rightly Guided Caliph commissioned the standardized distribution of Quranic manuscripts (Mus-haf) across major Muslim regions?",
                options = listOf("Uthman ibn Affan (RA)", "Abu Bakr (RA) only", "Mu'awiyah", "Harun ar-Rashid"),
                correctOptionIndex = 0,
                explanation = "Abu Bakr (RA) oversaw the first unified compilation; Uthman (RA) standardized and distributed official copies (Sahih al-Bukhari 4987).",
                sourceRef = "Sahih al-Bukhari 4987"
            ),
            EduQuestion(
                id = "ex_l7_3",
                topicTag = "conquest_makkah",
                type = EduQuestionType.TRUE_FALSE,
                prompt = "True or False: Upon entering Makkah in 8 AH, Prophet Muhammad ﷺ declared general amnesty to the Makkans who had persecuted the early Muslims.",
                options = listOf("True", "False"),
                correctOptionIndex = 0,
                explanation = "True. Echoing Prophet Yusuf's forgiveness, he announced: 'Go, for you are free.'",
                sourceRef = "Ibn Hisham, As-Sirah an-Nabawiyyah"
            ),
            EduQuestion(
                id = "ex_l7_4",
                topicTag = "first_revelation",
                type = EduQuestionType.MULTIPLE_CHOICE,
                prompt = "What title had the people of Makkah given Muhammad ﷺ long before he received prophethood?",
                options = listOf("As-Sadiq al-Amin (The Truthful, The Trustworthy)", "Al-Malik", "Al-Qadi", "Al-Mansur"),
                correctOptionIndex = 0,
                explanation = "His unmatched honesty earned him the title As-Sadiq al-Amin throughout Makkah.",
                sourceRef = "Ibn Hisham, As-Sirah an-Nabawiyyah"
            )
        )
    )

    val level9: EduLevel = EduLevel(
        levelNumber = 9,
        title = "Advanced Islamic Knowledge",
        subtitle = "Fiqh, Usul al-Fiqh, Hadith Sciences, Tafsir, 4 Madhabs, Ikhtilaf & Verification",
        summary = "Understand how classical Islamic disciplines preserve revelation, evaluate authenticity, navigate scholarly differences, and verify information.",
        iconKey = "ADVANCED",
        modules = listOf(
            EduModule(
                id = "m9_advanced_sciences",
                levelNumber = 9,
                orderInLevel = 1,
                title = "Islamic Sciences & Verification Methodology",
                subtitle = "2 advanced lessons on Fiqh, Hadith, Tafsir, Madhabs & Source Verification",
                lessonIds = listOf("l9_fiqh_hadith_tafsir", "l9_madhabs_ikhtilaf_verification")
            )
        ),
        levelExamQuestions = listOf(
            EduQuestion(
                id = "ex_l9_1",
                topicTag = "hadith_sciences",
                type = EduQuestionType.MULTIPLE_CHOICE,
                prompt = "How many simultaneous criteria must a narration satisfy to be graded Sahih (authentic) in Hadith science?",
                options = listOf(
                    "Five (unbroken chain, narrator integrity, precision, no anomaly, no hidden defect)",
                    "Only one (being popular online)",
                    "Two (rhyming Arabic and short length)",
                    "Three (written in a book after 1900)"
                ),
                correctOptionIndex = 0,
                explanation = "Imam Ibn al-Salah codified these five strict criteria for Sahih narrations.",
                sourceRef = "Ibn al-Salah, Muqaddimah"
            ),
            EduQuestion(
                id = "ex_l9_2",
                topicTag = "usul_fiqh",
                type = EduQuestionType.ORDERING,
                prompt = "Order the four primary sources of Sunni Usul al-Fiqh:",
                correctOrderItems = listOf("Al-Quran", "As-Sunnah", "Al-Ijma'", "Al-Qiyas"),
                explanation = "Every legal methodology builds upon Quran, Sunnah, scholarly consensus, and sound analogy.",
                sourceRef = "Imam ash-Shafi'i, Ar-Risalah"
            ),
            EduQuestion(
                id = "ex_l9_3",
                topicTag = "madhabs",
                type = EduQuestionType.TRUE_FALSE,
                prompt = "True or False: The four major Sunni Madhabs differ over the core Articles of Faith and Five Pillars.",
                options = listOf("True", "False"),
                correctOptionIndex = 1,
                explanation = "False. All four schools are 100% united on core Aqeedah and the Five Pillars, differing only on valid secondary juristic interpretations.",
                sourceRef = "Classical Fiqh Consensus"
            ),
            EduQuestion(
                id = "ex_l9_4",
                topicTag = "verifying_info",
                type = EduQuestionType.PRACTICAL_SCENARIO,
                prompt = "Before sharing an Islamic ruling you saw in a short video clip, what is the wisest step?",
                options = listOf(
                    "Verify the exact Quran/Hadith source, authenticity grade, and recognized scholarly context",
                    "Share it immediately if it has many likes",
                    "Assume every video with Arabic text is verified",
                    "Add your own stronger wording"
                ),
                correctOptionIndex = 0,
                explanation = "Verification safeguards the Ummah from misinformation and fulfills Surah Al-Hujurat 49:6.",
                sourceRef = "Surah Al-Hujurat 49:6; Sahih al-Bukhari 107"
            )
        )
    )
}

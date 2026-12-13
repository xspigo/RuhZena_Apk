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

object BeginnerCurriculumLifeAndBeliefs {

    val lessons: List<EduLesson> = listOf(
        // ==================== LEVEL 4: EVERYDAY ISLAMIC LIFE & CHARACTER ====================
        EduLesson(
            id = "l4_family_community_adab",
            levelNumber = 4,
            moduleId = "m4_akhlaq",
            libraryCategoryIds = listOf("cat_everyday_akhlaq"),
            title = "Islamic Manners (Adab): Parents, Family, Neighbours & Elders",
            subtitle = "Building warm, dignified relationships anchored in Prophetic character",
            subject = "Everyday Life & Akhlaq",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 9,
            contentType = LessonContentType.CONCEPT,
            introduction = "Prophet Muhammad ﷺ summarized the moral aim of his mission: 'I was only sent to perfect noble character' (Al-Adab al-Mufrad 273; Musnad Ahmad). Character begins right inside our homes and neighborhoods.",
            learningObjectives = listOf(
                "Practice Birr al-Walidayn (devoted kindness to parents) and family mercy.",
                "Fulfill the Islamic rights of neighbors regardless of background.",
                "Show genuine respect to teachers, elders, and mercy to the young."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Honoring Parents & Nurturing Family Ties",
                    body = "Immediately after commanding the worship of Allah alone, the Quran commands excellence toward parents (Surah Al-Isra 17:23–24)—forbidding even a word of irritation ('uff') and teaching humility and prayer for them. Maintaining family ties (Silat ar-Rahim) brings blessing in sustenance and lifespan (Sahih al-Bukhari 5985).",
                    arabicSnippet = "وَقَضَىٰ رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا",
                    transliteration = "Wa qada Rabbuka alla ta'budu illa iyyahu wa bil-walidayni ihsana",
                    translation = "And your Lord has decreed that you worship none but Him, and to parents, good treatment. (Surah Al-Isra 17:23)"
                ),
                LessonSection(
                    heading = "2. Rights of Neighbors",
                    body = "Prophet Muhammad ﷺ declared: 'Jibril kept advising me regarding the neighbor until I thought he would make him an heir' (Sahih al-Bukhari 6014). Good neighborliness means protecting them from harm (noise, litter, intrusion), sharing food, checking on them when ill, and treating all neighbors—Muslim and non-Muslim alike—with warmth and fairness."
                ),
                LessonSection(
                    heading = "3. Respecting Teachers, Elders & Visiting the Sick",
                    body = "The Prophet ﷺ taught: 'He is not of us who does not have mercy on our young and respect our elders' (Jami' at-Tirmidhi 1919). Visiting the sick (Iyadat al-Marid) is a communal right that brings comfort and angels' prayers, keeping visits brief, gentle, and uplifting."
                )
            ),
            examplesAndScenarios = listOf(
                "Family Scenario: When tired and a parent calls repeatedly, pause, breathe, and answer gently—remembering Surah Al-Isra 17:23.",
                "Neighbor Scenario: Share a warm dish with an elderly neighbor and keep hallway or late-night noise respectful."
            ),
            importantPoints = listOf(
                "Obedience to parents is vast, except if asked to disobey Allah—even then, accompany them with kindness (Surah Luqman 31:15).",
                "True piety shows most clearly in how a person treats their family at home."
            ),
            commonMistakes = listOf(
                "Being polite to strangers in public while speaking harshly to parents or spouses at home.",
                "Ignoring neighbors' comfort with parking, loud music, or gossip."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Al-Isra 17:23–24", "Mandates excellence, gentle speech, and prayer for parents.", quranSurah = 17, quranAyah = 23),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 6014 & 6018", "'Whoever believes in Allah and the Last Day, let him honor his neighbor.'")
            ),
            summaryPoints = listOf(
                "Noble character is at the very heart of Islam.",
                "Kindness to parents, family, neighbors, teachers, and elders is a sacred duty.",
                "Visiting the sick and caring for the vulnerable embody Prophetic mercy."
            ),
            linkedArabicWordIds = listOf("w_akhlaq", "w_adab", "w_rahmah", "w_ihsan"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l4_f1",
                    topicTag = "parents_rights",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "In Surah Al-Isra (17:23), which duty is paired directly after worshipping Allah alone?",
                    options = listOf(
                        "Excellence and kindness toward parents",
                        "Building tall houses",
                        "Traveling abroad for trade",
                        "Debating rivals"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Surah Al-Isra 17:23 directly links worshipping Allah alone with treating parents with ihsan (excellence).",
                    sourceRef = "Surah Al-Isra 17:23"
                ),
                EduQuestion(
                    id = "q_l4_f2",
                    topicTag = "neighbor_rights",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Islamic neighborly kindness applies only to Muslim neighbors.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 1,
                    explanation = "False. The Quran (Surah An-Nisa 4:36) and Sunnah teach kindness, safety, and generosity to all neighbors.",
                    sourceRef = "Surah An-Nisa 4:36; Sahih al-Bukhari 6014"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Isra 17:23–24", "The Noble Quran", "17:23–24", null, SourceType.QURAN, "https://quran.com/17/23", 17, 23),
                VerifiedSource("Rights of the Neighbor", "Sahih al-Bukhari", "Hadith 6014", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:6014")
            ),
            primaryQuranRef = 17 to 23
        ),

        EduLesson(
            id = "l4_heart_speech_discipline",
            levelNumber = 4,
            moduleId = "m4_akhlaq",
            libraryCategoryIds = listOf("cat_everyday_akhlaq"),
            title = "Honesty, Anger Control, Patience, Gratitude & Guarding the Tongue",
            subtitle = "Truthfulness, forgiving others, avoiding backbiting/gossip/slander, and calm speech",
            subject = "Everyday Life & Akhlaq",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 9,
            contentType = LessonContentType.CONCEPT,
            introduction = "A believer's inner strength is measured not by shouting or winning arguments, but by truthfulness, emotional self-mastery, gratitude, and protecting others' honor with disciplined speech.",
            learningObjectives = listOf(
                "Practice honesty, keeping promises, and trustworthiness (Amanah).",
                "Apply Prophetic steps to manage anger and choose patience (Sabr), gratitude (Shukr), and forgiveness.",
                "Distinguish and avoid backbiting (Ghibah), gossip/tale-bearing (Namimah), and slander (Buhtan)."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Truthfulness (Sidq) & Keeping Promises",
                    body = "Prophet Muhammad ﷺ taught: 'Truthfulness leads to righteousness, and righteousness leads to Paradise' (Sahih al-Bukhari 6094). Breaking promises, lying, and betraying trusts are explicit warning signs of hypocrisy (Sahih al-Bukhari 33) that a believer actively guards against."
                ),
                LessonSection(
                    heading = "2. Mastering Anger, Patience, Gratitude & Forgiveness",
                    body = "The Prophet ﷺ defined true strength: 'The strong person is not the one who overcomes others in wrestling, rather the strong person is the one who controls himself when angry' (Sahih al-Bukhari 6114). Practical Sunnah remedies for anger: seek refuge in Allah from Shaytan, stay silent, change posture (sit if standing), and perform Wudu. Alongside Sabr (steadfastness during hardship) and Shukr (gratitude in blessings), forgiving others invites Allah's own forgiveness (Surah An-Nur 24:22)."
                ),
                LessonSection(
                    heading = "3. Guarding the Tongue: Avoiding Ghibah, Namimah & Slander",
                    body = "Surah Al-Hujurat (49:12) forbids spying, suspicion, and backbiting—likening backbiting to eating the flesh of one's dead brother. In Sahih Muslim 2589, the Prophet ﷺ clarified:\n• Backbiting (Ghibah): Mentioning something true about someone in their absence that they would dislike.\n• Slander (Buhtan): Saying something false about them—an even graver sin.\n• Tale-bearing (Namimah): Carrying words between people to spark conflict.\nGuiding rule (Sahih al-Bukhari 6018): 'Let whoever believes in Allah and the Last Day speak good or remain silent.'"
                )
            ),
            examplesAndScenarios = listOf(
                "Workplace Scenario: Colleagues start mocking an absent coworker. Gently steer the conversation away or say something fair about them rather than joining in Ghibah.",
                "Anger Scenario: Receiving an unfair text message—pause for 5 minutes, take a breath, and reply with dignity instead of reactive insults."
            ),
            importantPoints = listOf(
                "Saying 'it's true!' does not excuse Ghibah; speaking true faults behind someone's back without valid legal/protective need IS backbiting.",
                "Gratitude multiplies blessings (Surah Ibrahim 14:7)."
            ),
            commonMistakes = listOf(
                "Disguising gossip as 'concern' or 'just venting'.",
                "Making casual promises ('I'll call you right back') with no intention of honoring them."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Al-Hujurat 49:11–12", "Prohibits mockery, name-calling, suspicion, spying, and backbiting.", quranSurah = 49, quranAyah = 12),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 6114 & Sahih Muslim 2589", "Defines true strength as self-restraint during anger, and clearly defines Ghibah vs. Buhtan.")
            ),
            summaryPoints = listOf(
                "Truthfulness and keeping promises are foundational marks of faith.",
                "Real strength is restraining anger and choosing patience, gratitude, and mercy.",
                "Speak what is beneficial, fair, and kind—or choose dignified silence."
            ),
            linkedArabicWordIds = listOf("w_sabr", "w_shukr", "w_amanah", "w_akhlaq"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l4_s1",
                    topicTag = "backbiting",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "Someone says, 'It's not backbiting because what I said about him behind his back is 100% true!' How does Sahih Muslim 2589 respond?",
                    options = listOf(
                        "Mentioning true faults someone dislikes in their absence IS backbiting (Ghibah); if untrue, it is slander (Buhtan)",
                        "It is fine as long as it is true",
                        "It only counts as backbiting inside a mosque",
                        "Only spoken rumors count, not text messages"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ explicitly explained that if what you say is true, you have backbitten them; if false, you have slandered them (Sahih Muslim 2589).",
                    sourceRef = "Sahih Muslim 2589"
                ),
                EduQuestion(
                    id = "q_l4_s2",
                    topicTag = "anger_control",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "According to Sahih al-Bukhari 6114, who is the truly strong person?",
                    options = listOf(
                        "The one who controls himself when angry",
                        "The one who wins every argument loudly",
                        "The one who never feels tired",
                        "The one with the largest following"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Emotional restraint during anger is true Prophetic strength.",
                    sourceRef = "Sahih al-Bukhari 6114"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Hujurat 49:12", "The Noble Quran", "49:12", null, SourceType.QURAN, "https://quran.com/49/12", 49, 12),
                VerifiedSource("Definition of Backbiting", "Sahih Muslim", "Hadith 2589", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:2589"),
                VerifiedSource("True Strength in Anger", "Sahih al-Bukhari", "Hadith 6114", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:6114")
            ),
            primaryQuranRef = 49 to 12
        ),

        EduLesson(
            id = "l4_daily_digital_business_ethics",
            levelNumber = 4,
            moduleId = "m4_akhlaq",
            libraryCategoryIds = listOf("cat_everyday_akhlaq", "cat_halal_haram"),
            title = "Daily Sunnah Habits, Social Responsibility, Digital & Business Ethics",
            subtitle = "Eating, sleeping, hygiene, charity, ethical social media, and honest commerce",
            subject = "Everyday Life & Akhlaq",
            difficulty = LessonDifficulty.FOUNDATION,
            estimatedMinutes = 9,
            contentType = LessonContentType.PRACTICAL_GUIDE,
            introduction = "Islam brings mindfulness and ethical beauty into every hour—from how we eat and rest, to how we post online, serve society, and conduct business fairly.",
            learningObjectives = listOf(
                "Apply daily Prophetic etiquette in eating, drinking, sleeping, waking, and personal cleanliness.",
                "Practice responsible digital and social media ethics grounded in Quranic verification and dignity.",
                "Follow foundational Islamic business ethics: transparency, fair weights, and honoring contracts."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Eating, Drinking, Sleeping & Hygiene Etiquette",
                    body = "• Eating & Drinking: Begin with Bismillah, eat with the right hand from what is nearest to you (Sahih al-Bukhari 5376), avoid waste (Surah Al-A'raf 7:31), eat in moderation, and conclude with Alhamdulillah.\n• Sleeping & Waking: Rest early after Isha when possible, perform Wudu, dust the bed, sleep on the right side remembering Allah, and wake with gratitude.\n• Personal Hygiene: Maintain clean teeth (Siwak/toothbrush), trimmed nails, clean garments, and pleasant grooming."
                ),
                LessonSection(
                    heading = "2. Charity, Helping Others & Civic Responsibility",
                    body = "Even a warm smile, removing a hazard from the road, or helping someone carry a load is recorded as charity (Sadaqah) in Islam (Sahih Muslim 1009; Jami' at-Tirmidhi 1956). Protecting public spaces, caring for animals and the environment, and uplifting the poor are expressions of faith."
                ),
                LessonSection(
                    heading = "3. Digital & Social Media Etiquette",
                    body = "Online speech is recorded just like spoken words (Surah Qaf 50:18). Apply three Quranic filters before posting or forwarding:\n1. Verify before sharing (Surah Al-Hujurat 49:6 — never spread unverified rumors or fake news).\n2. Guard modesty, privacy, and others' dignity (no cyberbullying, public shaming, or private screenshots).\n3. Guard your time and heart from envy, rage-bait, and harmful content."
                ),
                LessonSection(
                    heading = "4. Islamic Business & Work Ethics",
                    body = "Prophet Muhammad ﷺ said: 'The truthful, trustworthy merchant is with the prophets, the truthful, and the martyrs' (Jami' at-Tirmidhi 1209). Disclose any product defects honestly (Sahih Muslim 102: 'Whoever deceives us is not of us'), honor agreed wages promptly, give full measure (Surah Al-Mutaffifin 83:1–3), and avoid interest (Riba), fraud, and exploitation."
                )
            ),
            importantPoints = listOf(
                "Sharing unverified rumors online violates Surah Al-Hujurat 49:6 and harms real people.",
                "Honesty in small transactions builds barakah (blessing) in livelihood."
            ),
            commonMistakes = listOf(
                "Forwarding dramatic posts or religious quotes without verifying authenticity.",
                "Hiding defects when selling used items or underpaying workers."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Al-Hujurat 49:6 & Surah Al-A'raf 7:31", "Commands verifying news before acting and eating/drinking without waste.", quranSurah = 49, quranAyah = 6),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 5376 & Sahih Muslim 102", "Teaches Bismillah and right-hand eating etiquette; strictly forbids deception in trade.")
            ),
            summaryPoints = listOf(
                "Mindful eating, rest, and hygiene turn daily routines into Sunnah worship.",
                "Digital life demands verification, privacy respect, and dignified speech.",
                "Honest, transparent commerce earns blessing and high spiritual rank."
            ),
            linkedArabicWordIds = listOf("w_sadaqah", "w_amanah", "w_barakah", "w_adab"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l4_d1",
                    topicTag = "digital_ethics",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "You see a viral social media post accusing a community member of wrongdoing, with no verified proof. What does Surah Al-Hujurat 49:6 guide you to do?",
                    options = listOf(
                        "Verify the claim carefully and refuse to spread unverified accusations",
                        "Repost immediately so people stay alerted",
                        "Add an angry comment first and check later",
                        "Forward it privately to group chats only"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Surah Al-Hujurat 49:6 commands believers to verify news before acting lest they harm innocent people in ignorance.",
                    sourceRef = "Surah Al-Hujurat 49:6"
                ),
                EduQuestion(
                    id = "q_l4_d2",
                    topicTag = "business_ethics",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: In Islamic trade ethics, hiding a known defect in an item you are selling is prohibited.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 0,
                    explanation = "True. Prophet Muhammad ﷺ said: 'Whoever deceives us is not of us' (Sahih Muslim 102) and taught that buyer and seller should be transparent (Sahih al-Bukhari 2079).",
                    sourceRef = "Sahih Muslim 102; Sahih al-Bukhari 2079"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Hujurat 49:6", "The Noble Quran", "49:6", null, SourceType.QURAN, "https://quran.com/49/6", 49, 6),
                VerifiedSource("Eating Etiquette", "Sahih al-Bukhari", "Hadith 5376", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:5376"),
                VerifiedSource("Prohibition of Deception in Trade", "Sahih Muslim", "Hadith 102", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:102")
            ),
            primaryQuranRef = 49 to 6
        ),

        // ==================== LEVEL 5: ISLAMIC OBLIGATIONS & RESPONSIBILITIES ====================
        EduLesson(
            id = "l5_zakat_fasting_hajj",
            levelNumber = 5,
            moduleId = "m5_obligations",
            libraryCategoryIds = listOf("cat_fasting_zakat_hajj", "cat_ibadah"),
            title = "Zakat, Fasting (Ramadan) & Hajj/Umrah Fundamentals",
            subtitle = "Core rulings, conditions, spiritual wisdom, and common mistakes of the major pillars",
            subject = "Islamic Obligations",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 10,
            contentType = LessonContentType.CONCEPT,
            introduction = "Beyond daily Salah, Islam establishes three transformative pillars that purify wealth, master human appetite, and unite the global Ummah in devotion: Zakat, Sawm (Fasting), and Hajj.",
            learningObjectives = listOf(
                "Explain Zakat Nisab, Hawl (lunar year), 2.5% calculation on eligible savings, and the 8 Quranic recipients.",
                "Identify fasting conditions, what breaks a fast vs. what does not, and valid exemptions.",
                "Summarize the essential rites of Umrah and Hajj and the requirement of ability (Istita'ah)."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Zakat Principles",
                    body = "Zakat is an obligatory annual due—not optional charity—on eligible wealth exceeding the Nisab (equivalent to 85 grams of gold or 595 grams of silver; scholars discuss which standard is more precautionary for the poor) held for one full lunar year (Hawl). The standard rate on cash, savings, gold, silver, and trade inventory is 2.5%. Personal essentials (primary home, everyday clothing, personal car/tools of trade) are exempt. Surah At-Tawbah (9:60) specifies the eight eligible categories of recipients, starting with the poor (Fuqara) and needy (Masakin)."
                ),
                LessonSection(
                    heading = "2. Fasting & Ramadan",
                    body = "Fasting Ramadan is obligatory upon every sane, adult, resident, healthy Muslim (Surah Al-Baqarah 2:183–185). It begins with sincere intention before Fajr and abstaining from eating, drinking, and marital intimacy until Maghrib sunset.\n• Valid Exemptions: Travelers, the ill, pregnant/nursing mothers fearing harm (make up missed days later), and the permanently frail elderly or chronically ill (pay Fidyah—feeding a needy person per missed day).\n• Eating or drinking purely by forgetfulness does NOT break the fast (Sahih al-Bukhari 1933)."
                ),
                LessonSection(
                    heading = "3. Hajj & Umrah Fundamentals",
                    body = "Umrah (the lesser pilgrimage, performed any time of year) consists of: entering Ihram from the Miqat, Tawaf (7 circuits around the Ka'bah), Sa'i (7 laps between Safa and Marwah), and shaving/trimming the hair.\nHajj (performed in Dhul-Hijjah, 8th–13th) adds staying at Mina, the supreme pillar of Standing at Arafah (9th Dhul-Hijjah), Muzdalifah, stoning the Jamarat, sacrifice (for Tamattu'/Qiran pilgrims), and Tawaf al-Ifadah. Hajj is obligatory once in a lifetime only for those with physical and financial ability (Istita'ah)."
                )
            ),
            diagramType = LessonDiagramType.ZAKAT_FLOW,
            importantPoints = listOf(
                "Fasting is also a fast of the tongue and eyes—avoiding lies, anger, and idle speech (Sahih al-Bukhari 1903).",
                "Zakat cannot be given to one's own parents, grandparents, children, or spouse whom one is already obligated to support."
            ),
            commonMistakes = listOf(
                "Breaking a fast intentionally after accidentally taking one sip of water out of forgetfulness—keep fasting; Allah fed you (Sahih al-Bukhari 1933).",
                "Paying Zakat on gross salary before calculating net Zakatable savings held for a lunar year, or giving Zakat toward general mosque construction rather than the 8 categories."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah At-Tawbah 9:60 & Surah Al-Baqarah 2:183–185", "Defines the 8 Zakat recipients and the obligation and exemptions of Ramadan fasting.", quranSurah = 2, quranAyah = 183),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 1933 & Jami' at-Tirmidhi 889", "Forgetful eating does not break a fast (Bukhari 1933); 'Hajj is Arafah' (Tirmidhi 889, Sahih).")
            ),
            scholarlyDifferences = "Gold vs. Silver Nisab for cash: Hanafi scholars generally use the silver Nisab (595g) as more cautious for the poor, while many contemporary jurists and Shafi'i/Maliki/Hanbali councils use gold (85g) as more reflective of modern basic living thresholds. Consult a trusted local scholar for complex assets like stocks or retirement accounts.",
            summaryPoints = listOf(
                "Zakat is 2.5% annually on net eligible wealth above Nisab held for a lunar year.",
                "Ramadan fasting cultivates Taqwa, with merciful exemptions for illness and travel.",
                "Hajj unites Muslims globally and centers on Ihram, Arafah, Tawaf, and Sa'i."
            ),
            linkedArabicWordIds = listOf("w_zakat", "w_sawm", "w_hajj", "w_taqwa"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l5_z1",
                    topicTag = "fasting_rules",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "During Ramadan, you genuinely forget you are fasting and take two sips of water before suddenly remembering. What should you do?",
                    options = listOf(
                        "Stop drinking immediately and continue your fast—it remains completely valid",
                        "Break the fast and eat lunch since it is ruined",
                        "Fast 60 consecutive days in expiation",
                        "Perform Ghusl right away"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ taught: 'Whoever forgets while fasting and eats or drinks, let him complete his fast, for it was Allah who fed him and gave him drink' (Sahih al-Bukhari 1933).",
                    sourceRef = "Sahih al-Bukhari 1933"
                ),
                EduQuestion(
                    id = "q_l5_z2",
                    topicTag = "zakat_basics",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "What is the standard annual Zakat rate on eligible cash, gold, silver, and trade savings held above Nisab for one lunar year?",
                    options = listOf("2.5%", "10%", "20%", "1%"),
                    correctOptionIndex = 0,
                    explanation = "One-fortieth (2.5%) is the established Prophetic rate on currency, precious metals, and commercial inventory.",
                    sourceRef = "Sahih al-Bukhari 1454"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-Baqarah 2:183–185", "The Noble Quran", "2:183–185", null, SourceType.QURAN, "https://quran.com/2/183", 2, 183),
                VerifiedSource("Surah At-Tawbah 9:60", "The Noble Quran", "9:60", null, SourceType.QURAN, "https://quran.com/9/60", 9, 60),
                VerifiedSource("Eating Forgetfully While Fasting", "Sahih al-Bukhari", "Hadith 1933", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:1933")
            ),
            primaryQuranRef = 2 to 183
        ),

        EduLesson(
            id = "l5_halal_haram_tawbah",
            levelNumber = 5,
            moduleId = "m5_obligations",
            libraryCategoryIds = listOf("cat_halal_haram", "cat_foundations"),
            title = "Halal & Haram, Rights, Repentance (Tawbah) & Accountability",
            subtitle = "Principles of lawful living, returning to Allah in Tawbah, and preparing for the Hereafter",
            subject = "Islamic Obligations",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 9,
            contentType = LessonContentType.CONCEPT,
            introduction = "Islamic guidance is built on mercy, clarity, and accountability. Understanding what Allah made lawful (Halal), what He prohibited (Haram) to protect humanity, and how to turn back in sincere Tawbah empowers confident daily living.",
            learningObjectives = listOf(
                "Understand the foundational Fiqh principle that worldly things are permissible by default unless clearly prohibited.",
                "Apply the three (or four) conditions of sincere repentance (Tawbah).",
                "Recognize personal rights, responsibilities, and accountability before Allah."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Principles of Halal & Haram",
                    body = "In everyday worldly matters (food, clothing, contracts, technology), the default Islamic rule is permissibility (Halal) unless explicit Quranic or Sunnah evidence prohibits something to prevent harm (such as pork, alcohol/intoxicants, gambling, interest/Riba, theft, and oppression). By contrast, acts of ritual worship (Ibadah) require authentic revelation as their basis. Prophet Muhammad ﷺ taught: 'The Halal is clear and the Haram is clear, and between them are doubtful matters—whoever avoids the doubtful protects his religion and honor' (Sahih al-Bukhari 52)."
                ),
                LessonSection(
                    heading = "2. Rights & Responsibilities",
                    body = "Islamic ethics balances two sets of rights: Huquq Allah (rights of Allah: pure worship, obedience, gratitude) and Huquq al-Ibad (rights of creation: justice, honesty, family care, honoring contracts, and protecting others' life, wealth, and dignity). Allah forgives shortcomings in His rights through sincere Tawbah, while violations of human rights also require restitution or seeking their pardon."
                ),
                LessonSection(
                    heading = "3. Sincere Repentance (Tawbah) & Accountability",
                    body = "No believer is free of mistakes; the best of those who err are those who sincerely repent (Jami' at-Tirmidhi 2499). Classical scholars (such as Imam an-Nawawi in Riyad as-Salihin) summarize three conditions for Tawbah between you and Allah: (1) stopping the sin immediately, (2) feeling genuine remorse, and (3) firmly resolving not to return to it—plus a fourth condition if another person's right was violated: restoring their right or asking their forgiveness. Never despair of Allah's mercy (Surah Az-Zumar 39:53).",
                    arabicSnippet = "قُلْ يَا عِبَادِيَ الَّذِينَ أَسْرَفُوا عَلَىٰ أَنفُسِهِمْ لَا تَقْنَطُوا مِن رَّحْمَةِ اللَّهِ",
                    transliteration = "Qul ya 'ibadiyalladhina asrafu 'ala anfusihim la taqnatu min rahmatillah",
                    translation = "Say: O My servants who have transgressed against themselves, do not despair of the mercy of Allah. (Surah Az-Zumar 39:53)"
                )
            ),
            importantPoints = listOf(
                "Only Allah and His Messenger declare things Halal or Haram—never fabricate prohibitions without knowledge (Surah An-Nahl 16:116).",
                "Sincere Tawbah wipes away past sins completely, no matter how heavy they felt."
            ),
            commonMistakes = listOf(
                "Despairing of Allah's mercy after making a mistake—despair is a trap of Shaytan.",
                "Forgetting to return stolen/owed wealth or apologize when someone's personal right was harmed."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Az-Zumar 39:53", "Reassures every repentant soul that Allah forgives all sins when one turns back sincerely.", quranSurah = 39, quranAyah = 53),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 52; Sahih Muslim 1599", "The Halal is clear, the Haram is clear, and avoiding doubtful matters safeguards faith.")
            ),
            summaryPoints = listOf(
                "Worldly matters are Halal by default unless clearly prohibited to protect wellbeing.",
                "Tawbah requires stopping the sin, sincere remorse, firm resolve, and restoring any violated human rights.",
                "Accountability in the Hereafter motivates ethical action alongside deep hope in Allah's mercy."
            ),
            linkedArabicWordIds = listOf("w_halal", "w_haram", "w_tawbah", "w_rahmah"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l5_h1",
                    topicTag = "tawbah_conditions",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "If someone wronged another person financially and wishes to make sincere Tawbah, what fourth condition is required in addition to stopping, remorse, and resolve?",
                    options = listOf(
                        "Restoring the person's right (or seeking their forgiveness)",
                        "Hiding the matter permanently",
                        "Only praying two extra rak'ahs without repaying",
                        "Moving to another city"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Violated human rights (Huquq al-Ibad) require returning what is owed or obtaining the wronged person's pardon alongside repenting to Allah.",
                    sourceRef = "Imam an-Nawawi, Riyad as-Salihin (Chapter on Tawbah); Sahih al-Bukhari 2449"
                ),
                EduQuestion(
                    id = "q_l5_h2",
                    topicTag = "halal_default",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: In everyday worldly matters like foods and benign tools, the default Islamic ruling is permissibility (Halal) unless authentic evidence prohibits it.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 0,
                    explanation = "True. This established Fiqh maxim ('Al-aslu fil-ashya al-ibahah') reflects the ease and breadth of Allah's lawful provisions.",
                    sourceRef = "Surah Al-Baqarah 2:29; Surah Al-A'raf 7:32"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Az-Zumar 39:53", "The Noble Quran", "39:53", null, SourceType.QURAN, "https://quran.com/39/53", 39, 53),
                VerifiedSource("The Halal Is Clear and the Haram Is Clear", "Sahih al-Bukhari", "Hadith 52", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:52")
            ),
            primaryQuranRef = 39 to 53
        ),

        // ==================== LEVEL 6: AQEEDAH & ISLAMIC BELIEFS ====================
        EduLesson(
            id = "l6_allah_names_angels_books",
            levelNumber = 6,
            moduleId = "m6_aqeedah",
            libraryCategoryIds = listOf("cat_foundations"),
            title = "Deeper Tawheed, Names of Allah, Angels, Books & Prophets",
            subtitle = "Knowing Allah through His Beautiful Names and understanding revelation & the unseen",
            subject = "Aqeedah & Beliefs",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 10,
            contentType = LessonContentType.CONCEPT,
            introduction = "Deepening Aqeedah transforms belief from abstract concepts into a living relationship with Allah. Knowing who Allah is through His Names, how His revelation reached humanity, and how the unseen realm operates brings clarity and peace.",
            learningObjectives = listOf(
                "Understand how Allah's Beautiful Names (Al-Asma al-Husna) shape worship and trust.",
                "Describe the nature and roles of Angels from authentic Quran and Hadith.",
                "Explain Islamic belief in previous revealed scriptures and the preservation of the Quran."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. Names & Attributes of Allah (Al-Asma al-Husna)",
                    body = "Allah says: 'And to Allah belong the best names, so invoke Him by them' (Surah Al-A'raf 7:180). Each Name invites a lived response: Ar-Rahman & Ar-Rahim (Most Merciful) inspire hope; Al-Hakim (All-Wise) brings peace in trials; Al-Ghafoor (All-Forgiving) opens the door to Tawbah; Al-Basir (All-Seeing) nurtures integrity in private. Above all: 'There is nothing like unto Him, and He is the Hearing, the Seeing' (Surah Ash-Shura 42:11)."
                ),
                LessonSection(
                    heading = "2. Angels & The Unseen World (Al-Ghayb)",
                    body = "Angels are honored servants created from light (Sahih Muslim 2996) who never disobey Allah (Surah At-Tahrim 66:6). Named angels in revelation include Jibril (conveying revelation), Mika'il (rain and sustenance), Israfil (blowing the Trumpet), the Angel of Death, Malik (keeper of Hellfire), and the noble recording angels (Kiraman Katibin). Belief in Al-Ghayb also includes recognizing the jinn—beings created from smokeless fire (Surah Ar-Rahman 55:15) who, like humans, have free will and accountability—while strictly rejecting superstition, fortune-telling, and magic."
                ),
                LessonSection(
                    heading = "3. Revealed Books & All Prophets and Messengers",
                    body = "Muslims believe in the original divine scriptures revealed by Allah: the Suhuf (Scrolls) of Ibrahim, the Tawrah (Torah) revealed to Musa, the Zabur (Psalms) revealed to Dawud, the Injil (Gospel) revealed to Isa, and the final, miraculously preserved Quran revealed to Muhammad ﷺ (Surah Al-Hijr 15:9). We love and respect all Prophets as truthful, sinless in conveying revelation, and united in calling humanity to Tawheed."
                )
            ),
            importantPoints = listOf(
                "Call upon Allah in dua using the Names that fit your need (e.g., Ya Shafi for healing, Ya Razzaq for provision).",
                "Superstition, horoscopes, and claiming knowledge of the unseen contradict pure Aqeedah (Surah An-Naml 27:65)."
            ),
            commonMistakes = listOf(
                "Treating horoscopes or lucky charms as harmless entertainment despite their contradiction with Tawheed.",
                "Disrespecting earlier Prophets—denying even one Prophet contradicts Iman (Surah Al-Baqarah 2:285)."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Al-A'raf 7:180 & Surah Ash-Shura 42:11", "Commands invoking Allah by His Beautiful Names and affirms His absolute uniqueness.", quranSurah = 7, quranAyah = 180),
                EvidenceNote("Hadith Evidence", "Sahih Muslim 2996", "Clarifies the creation of angels from light, jinn from smokeless fire, and Adam from clay.")
            ),
            summaryPoints = listOf(
                "Knowing Allah's Names deepens love, hope, reverence, and reliance.",
                "Angels obey Allah completely; jinn have free will; superstition and fortune-telling are rejected.",
                "All Prophets conveyed the same core message of worshipping Allah alone."
            ),
            linkedArabicWordIds = listOf("w_tawheed", "w_iman", "w_rahmah", "w_quran"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l6_a1",
                    topicTag = "angels_books",
                    type = EduQuestionType.MATCHING,
                    prompt = "Match each revealed scripture with the Prophet to whom it was revealed:",
                    matchingPairs = listOf(
                        "Tawrah (Torah)" to "Prophet Musa (AS)",
                        "Zabur (Psalms)" to "Prophet Dawud (AS)",
                        "Injil (Gospel)" to "Prophet Isa (AS)",
                        "Al-Quran" to "Prophet Muhammad ﷺ"
                    ),
                    explanation = "All of these original revelations came from the One God, culminating in the preserved Quran.",
                    sourceRef = "Surah Al-Ma'idah 5:44–48; Surah An-Nisa 4:163"
                ),
                EduQuestion(
                    id = "q_l6_a2",
                    topicTag = "unseen_world",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Consulting horoscopes or believing in lucky charms aligns with Islamic Aqeedah.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 1,
                    explanation = "False. Only Allah knows the unseen (Surah An-Naml 27:65), and reliance belongs solely to Him.",
                    sourceRef = "Surah An-Naml 27:65"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Al-A'raf 7:180", "The Noble Quran", "7:180", null, SourceType.QURAN, "https://quran.com/7/180", 7, 180),
                VerifiedSource("Surah Ash-Shura 42:11", "The Noble Quran", "42:11", null, SourceType.QURAN, "https://quran.com/42/11", 42, 11),
                VerifiedSource("Creation of Angels, Jinn & Adam", "Sahih Muslim", "Hadith 2996", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:2996")
            ),
            primaryQuranRef = 7 to 180
        ),

        EduLesson(
            id = "l6_qadar_akhirah",
            levelNumber = 6,
            moduleId = "m6_aqeedah",
            libraryCategoryIds = listOf("cat_foundations"),
            title = "Divine Decree (Qadar), Day of Judgment, Paradise & Hellfire",
            subtitle = "Understanding the 4 pillars of Qadar, Akhirah accountability, and clearing misconceptions",
            subject = "Aqeedah & Beliefs",
            difficulty = LessonDifficulty.INTERMEDIATE,
            estimatedMinutes = 10,
            contentType = LessonContentType.CONCEPT,
            introduction = "Faith in Al-Qadar (Divine Decree) and Al-Akhirah (the Hereafter) brings extraordinary emotional stability: it heals anxiety over the past, inspires courage in the present, and gives ultimate meaning to justice.",
            learningObjectives = listOf(
                "Explain the four levels of belief in Al-Qadar clearly.",
                "Describe the major stages of the Day of Judgment, Paradise (Jannah), and Hellfire (Jahannam).",
                "Refute common misconceptions about destiny, free will, and Allah's justice."
            ),
            sections = listOf(
                LessonSection(
                    heading = "1. The Four Levels of Belief in Al-Qadar",
                    body = "Classical scholars summarize Al-Qadar in four harmonious pillars:\n1. Al-'Ilm (Knowledge): Allah's eternal knowledge encompasses everything past, present, and future.\n2. Al-Kitabah (Writing): Allah recorded all decrees in the Preserved Tablet (Al-Lawh al-Mahfuz — Surah Al-Hajj 22:70).\n3. Al-Mashiyyah (Will): Nothing occurs in creation except by Allah's permission and wisdom.\n4. Al-Khalq (Creation): Allah is the Creator of all things and capacities.\nAt the same time, Allah granted human beings real choice and moral responsibility (Surah Al-Insan 76:3). We never use Qadar as an excuse for sin, yet we find deep comfort in Qadar when facing unchosen hardship."
                ),
                LessonSection(
                    heading = "2. The Day of Judgment (Yawm al-Qiyamah)",
                    body = "After earthly life ends, every soul enters the Barzakh (intermediate state) until the Trumpet is blown for Resurrection (Ba'th). Humanity is gathered for perfect, transparent justice—no soul bears another's burden (Surah Fatir 35:18), every atom's weight of good or evil is weighed on the Mizan (Scale — Surah Az-Zalzalah 99:7–8), and the Sirat spans across to eternal abodes."
                ),
                LessonSection(
                    heading = "3. Paradise (Jannah) & Hellfire (Jahannam)",
                    body = "Jannah is the eternal home of peace, joy, reunion with loved ones, and the supreme bliss of beholding Allah's countenance—'what no eye has seen, no ear has heard, and no human heart has imagined' (Sahih al-Bukhari 3244). Jahannam is the abode of justice for persistent rejection and unrepented oppression, reminding believers to take moral choices seriously while always hoping in Allah's immense mercy."
                )
            ),
            importantPoints = listOf(
                "Divine foreknowledge does not force human choices—just as a wise teacher knowing a student's habits does not force their exam answers, and Allah's knowledge is infinitely higher.",
                "Belief in the Hereafter guarantees that ultimate justice will prevail even when earthly courts fail."
            ),
            commonMistakes = listOf(
                "Blaming Qadar for sinful choices instead of repenting and changing behavior.",
                "Focusing exclusively on fear without balancing hope in Allah's mercy, or vice versa."
            ),
            evidenceNotes = listOf(
                EvidenceNote("Quranic Evidence", "Surah Az-Zalzalah 99:7–8 & Surah Al-Qamar 54:49", "'Indeed, all things We created with precise decree (Qadar).' And every atom of good or evil will be seen.", quranSurah = 99, quranAyah = 7),
                EvidenceNote("Hadith Evidence", "Sahih al-Bukhari 3244 & Sahih Muslim 2664", "Describes Paradise beyond imagination (Bukhari 3244) and instructs striving for what benefits you while relying on Allah rather than saying 'if only' after hardship (Muslim 2664).")
            ),
            summaryPoints = listOf(
                "Al-Qadar includes Allah's Knowledge, Writing, Will, and Creation alongside real human responsibility.",
                "The Day of Judgment delivers flawless justice where every deed matters.",
                "Believers walk to Allah with balanced love, hope in Jannah, and mindful awe."
            ),
            linkedArabicWordIds = listOf("w_qadar", "w_akhirah", "w_jannah", "w_sabr"),
            quizQuestions = listOf(
                EduQuestion(
                    id = "q_l6_q1",
                    topicTag = "qadar_pillars",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "According to Sahih Muslim 2664, how should a believer respond when an unchosen setback happens despite taking good means?",
                    options = listOf(
                        "Say 'Qaddarallahu wa ma sha'a fa'al' (Allah decreed and did as He willed) and move forward constructively",
                        "Sink into endless 'if only I had...' regret",
                        "Give up all future effort",
                        "Blame others angrily"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ taught striving for what benefits you, seeking Allah's help, and accepting unchosen outcomes with 'Allah decreed and did as He willed' (Sahih Muslim 2664).",
                    sourceRef = "Sahih Muslim 2664"
                ),
                EduQuestion(
                    id = "q_l6_q2",
                    topicTag = "akhirah_justice",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: On the Day of Judgment, one person will be forced to carry the sins of another person.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 1,
                    explanation = "False. Surah Fatir 35:18 affirms: 'And no bearer of burdens will bear the burden of another.'",
                    sourceRef = "Surah Fatir 35:18"
                )
            ),
            sources = listOf(
                VerifiedSource("Surah Az-Zalzalah 99:7–8", "The Noble Quran", "99:7–8", null, SourceType.QURAN, "https://quran.com/99/7", 99, 7),
                VerifiedSource("Strive & Trust in Qadar", "Sahih Muslim", "Hadith 2664", "Sahih", SourceType.HADITH, "https://sunnah.com/muslim:2664"),
                VerifiedSource("Description of Paradise", "Sahih al-Bukhari", "Hadith 3244", "Sahih", SourceType.HADITH, "https://sunnah.com/bukhari:3244")
            ),
            primaryQuranRef = 99 to 7
        )
    )

    val levels: List<EduLevel> = listOf(
        EduLevel(
            levelNumber = 4,
            title = "Everyday Islamic Life & Character",
            subtitle = "Adab, family, honesty, anger control, speech, daily habits, digital & business ethics",
            summary = "Translate faith into radiant everyday character—at home, with neighbors, online, and in business.",
            iconKey = "CHARACTER",
            modules = listOf(
                EduModule(
                    id = "m4_akhlaq",
                    levelNumber = 4,
                    orderInLevel = 1,
                    title = "Prophetic Character & Ethical Living",
                    subtitle = "3 comprehensive lessons covering all 18 everyday life & ethics topics",
                    lessonIds = listOf("l4_family_community_adab", "l4_heart_speech_discipline", "l4_daily_digital_business_ethics")
                )
            ),
            levelExamQuestions = listOf(
                EduQuestion(
                    id = "ex_l4_1",
                    topicTag = "parents_rights",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "Which Quranic Surah forbids saying even a small word of irritation ('uff') to parents?",
                    options = listOf("Surah Al-Isra (17:23)", "Surah Al-Fil (105)", "Surah Al-Falaq (113)", "Surah Al-Kafirun (109)"),
                    correctOptionIndex = 0,
                    explanation = "Surah Al-Isra 17:23 commands kindness and forbids even 'uff' or harshness to parents.",
                    sourceRef = "Surah Al-Isra 17:23"
                ),
                EduQuestion(
                    id = "ex_l4_2",
                    topicTag = "backbiting",
                    type = EduQuestionType.MATCHING,
                    prompt = "Match each forbidden speech harm with its exact definition:",
                    matchingPairs = listOf(
                        "Ghibah (Backbiting)" to "Mentioning a true flaw someone dislikes in their absence",
                        "Buhtan (Slander)" to "Spreading a false accusation about someone",
                        "Namimah (Gossip)" to "Carrying words between people to cause conflict"
                    ),
                    explanation = "Guarding the tongue protects brotherhood, trust, and community peace.",
                    sourceRef = "Sahih Muslim 2589; Sahih al-Bukhari 6056"
                ),
                EduQuestion(
                    id = "ex_l4_3",
                    topicTag = "digital_ethics",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Sharing unverified news on social media conflicts with Surah Al-Hujurat 49:6.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 0,
                    explanation = "True. Believers must verify reports before acting on or spreading them.",
                    sourceRef = "Surah Al-Hujurat 49:6"
                ),
                EduQuestion(
                    id = "ex_l4_4",
                    topicTag = "business_ethics",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "You are selling a used laptop whose battery drains quickly. What does Islamic business ethics require?",
                    options = listOf(
                        "Clearly disclose the battery issue to the buyer before finalizing the sale",
                        "Say nothing unless the buyer specifically asks",
                        "Claim the battery works like brand new",
                        "Raise the price to make it look newer"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Full transparency brings blessing (barakah) to trade; concealing defects removes blessing and violates Sahih al-Bukhari 2079.",
                    sourceRef = "Sahih al-Bukhari 2079; Sahih Muslim 102"
                )
            )
        ),

        EduLevel(
            levelNumber = 5,
            title = "Islamic Obligations & Responsibilities",
            subtitle = "Zakat, Ramadan fasting, Hajj & Umrah, Halal/Haram, Tawbah & Accountability",
            summary = "Understand the major financial, seasonal, and moral responsibilities of a mature Muslim.",
            iconKey = "OBLIGATIONS",
            modules = listOf(
                EduModule(
                    id = "m5_obligations",
                    levelNumber = 5,
                    orderInLevel = 1,
                    title = "Pillars of Responsibility & Lawful Living",
                    subtitle = "2 detailed lessons covering Zakat, Fasting, Hajj, Halal/Haram & Tawbah",
                    lessonIds = listOf("l5_zakat_fasting_hajj", "l5_halal_haram_tawbah")
                )
            ),
            levelExamQuestions = listOf(
                EduQuestion(
                    id = "ex_l5_1",
                    topicTag = "zakat_basics",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "How many categories of Zakat recipients are named in Surah At-Tawbah 9:60?",
                    options = listOf("Eight categories", "Two categories", "Four categories", "Twelve categories"),
                    correctOptionIndex = 0,
                    explanation = "Surah At-Tawbah 9:60 enumerates eight specific eligible categories of Zakat recipients.",
                    sourceRef = "Surah At-Tawbah 9:60"
                ),
                EduQuestion(
                    id = "ex_l5_2",
                    topicTag = "fasting_rules",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Accidentally eating or drinking out of genuine forgetfulness breaks a Ramadan fast.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 1,
                    explanation = "False. Continue fasting once you remember (Sahih al-Bukhari 1933).",
                    sourceRef = "Sahih al-Bukhari 1933"
                ),
                EduQuestion(
                    id = "ex_l5_3",
                    topicTag = "tawbah_conditions",
                    type = EduQuestionType.ORDERING,
                    prompt = "Order the natural steps of sincere Tawbah when a person realizes they made a mistake:",
                    correctOrderItems = listOf(
                        "Stop the sin immediately",
                        "Feel sincere remorse before Allah",
                        "Firmly resolve not to return to it",
                        "Restore any wronged person's right if applicable"
                    ),
                    explanation = "These conditions reflect genuine repentance accepted by the Most Merciful.",
                    sourceRef = "Surah Az-Zumar 39:53; Riyad as-Salihin"
                ),
                EduQuestion(
                    id = "ex_l5_4",
                    topicTag = "hajj_pillars",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "Which gathering on the 9th of Dhul-Hijjah did Prophet Muhammad ﷺ call the essence of Hajj?",
                    options = listOf("Standing at Arafah", "Shopping in Mina", "Visiting Jeddah", "Climbing Mount Uhud"),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ said: 'Hajj is Arafah' (Jami' at-Tirmidhi 889, Sahih).",
                    sourceRef = "Jami' at-Tirmidhi 889"
                )
            )
        ),

        EduLevel(
            levelNumber = 6,
            title = "Aqeedah & Islamic Beliefs",
            subtitle = "Names of Allah, Angels, Scriptures, Prophets, Qadar, Akhirah & Unseen",
            summary = "Deepen theological clarity and certainty in Allah's Names, revelation, Qadar, and the Hereafter.",
            iconKey = "AQEEDAH",
            modules = listOf(
                EduModule(
                    id = "m6_aqeedah",
                    levelNumber = 6,
                    orderInLevel = 1,
                    title = "Sound Islamic Creed (Aqeedah)",
                    subtitle = "2 deep lessons on Allah's Names, the Unseen, Qadar & Akhirah",
                    lessonIds = listOf("l6_allah_names_angels_books", "l6_qadar_akhirah")
                )
            ),
            levelExamQuestions = listOf(
                EduQuestion(
                    id = "ex_l6_1",
                    topicTag = "names_of_allah",
                    type = EduQuestionType.MULTIPLE_CHOICE,
                    prompt = "Which verse establishes the principle that nothing in creation resembles Allah?",
                    options = listOf("Surah Ash-Shura 42:11", "Surah Al-Qadr 97:1", "Surah Al-Asr 103:1", "Surah Al-Ma'un 107:1"),
                    correctOptionIndex = 0,
                    explanation = "'There is nothing like unto Him, and He is the Hearing, the Seeing.' (Surah Ash-Shura 42:11).",
                    sourceRef = "Surah Ash-Shura 42:11"
                ),
                EduQuestion(
                    id = "ex_l6_2",
                    topicTag = "qadar_pillars",
                    type = EduQuestionType.MATCHING,
                    prompt = "Match the four pillars of Al-Qadar with their meanings:",
                    matchingPairs = listOf(
                        "Al-'Ilm" to "Allah's complete eternal knowledge",
                        "Al-Kitabah" to "Recorded in the Preserved Tablet",
                        "Al-Mashiyyah" to "Nothing occurs except by Allah's will",
                        "Al-Khalq" to "Allah is the Creator of all things"
                    ),
                    explanation = "All four pillars harmonize divine sovereignty with human responsibility.",
                    sourceRef = "Surah Al-Hajj 22:70; Surah Al-Qamar 54:49"
                ),
                EduQuestion(
                    id = "ex_l6_3",
                    topicTag = "unseen_world",
                    type = EduQuestionType.TRUE_FALSE,
                    prompt = "True or False: Angels have free will to disobey Allah just like humans.",
                    options = listOf("True", "False"),
                    correctOptionIndex = 1,
                    explanation = "False. Surah At-Tahrim 66:6 states that angels never disobey Allah in what He commands them.",
                    sourceRef = "Surah At-Tahrim 66:6"
                ),
                EduQuestion(
                    id = "ex_l6_4",
                    topicTag = "akhirah_justice",
                    type = EduQuestionType.PRACTICAL_SCENARIO,
                    prompt = "A friend feels anxious that because Allah already knows the future, making dua or working hard is pointless. How do you explain calmly?",
                    options = listOf(
                        "Allah decreed outcomes together with their means—dua and sincere effort are among the very means He loves and rewards",
                        "Tell them they should stop trying",
                        "Say Allah does not know the future",
                        "Say dua has no effect"
                    ),
                    correctOptionIndex = 0,
                    explanation = "Prophet Muhammad ﷺ affirmed striving for what is beneficial and making dua while trusting Allah (Sahih Muslim 2664; Jami' at-Tirmidhi 2139).",
                    sourceRef = "Sahih Muslim 2664"
                )
            )
        )
    )
}

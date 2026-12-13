package com.example.ruhzena.education.data

import com.example.ruhzena.education.model.ArabicDictionaryEntry
import com.example.ruhzena.education.model.ArabicExampleItem
import com.example.ruhzena.education.model.ArabicStage
import com.example.ruhzena.education.model.ArabicStageLesson
import com.example.ruhzena.education.model.EduQuestion
import com.example.ruhzena.education.model.EduQuestionType

/**
 * Complete 8-Stage Arabic Language Academy + Comprehensive Verified Arabic Dictionary
 * with normal & slow pronunciation support, word roots, singular/plural forms, examples, and quizzes.
 */
object ArabicAcademyCatalog {

    val all8Stages: List<ArabicStage> = listOf(
        // STAGE 1: ALPHABET
        ArabicStage(
            stageNumber = 1,
            title = "Stage 1: Arabic Alphabet",
            subtitle = "All 28 letters, names, Makharij pronunciation & 4 positional forms",
            description = "Master all 28 Arabic letters from right to left, recognize how each letter connects in isolated, initial, medial, and final positions, and practice tracing each shape.",
            lessons = listOf(
                ArabicStageLesson(
                    id = "ar_s1_l1",
                    stageNumber = 1,
                    title = "Right-to-Left Script & Non-Connecting Letters",
                    objective = "Understand Arabic script direction and identify the 6 letters that never connect to the following letter.",
                    explanation = "Arabic is written and read from right to left. Most of the 28 letters connect on both sides (producing Isolated, Initial, Medial, and Final shapes), while 6 'one-way' letters—ا د ذ ر ز و—connect only to the letter before them, never to the letter after them.",
                    examples = listOf(
                        ArabicExampleItem("بَاب", "bāb", "Door", "Alif connects to the first Ba, not the second"),
                        ArabicExampleItem("نُور", "nūr", "Light", "Waw connects to Nun, leaving Ra separate"),
                        ArabicExampleItem("دَار", "dār", "Home / House", "All three letters (د ا ر) are non-connectors")
                    ),
                    rulesOrTips = listOf(
                        "Memorize the 6 non-connecting letters: ا (Alif), د (Dal), ذ (Dhal), ر (Ra), ز (Zay), و (Waw).",
                        "Always tap both Normal and Slow audio to hear throat letters (ح ع غ ق خ) clearly."
                    )
                ),
                ArabicStageLesson(
                    id = "ar_s1_l2",
                    stageNumber = 1,
                    title = "Heavy (Tafkheem) vs. Light (Tarqeeq) Letters",
                    objective = "Distinguish the 7 permanently heavy Arabic consonants from light letters.",
                    explanation = "Seven Arabic letters are always pronounced with a full, deep, elevated tongue-back resonance (Tafkheem): خ ص ض غ ط ق ظ (remembered by the classical phrase 'Khussa Daghtin Qiz'). Mastering them prevents confusing words like كَلْب (kalb — dog) with قَلْب (qalb — heart)!",
                    examples = listOf(
                        ArabicExampleItem("قَلْب", "qalb", "Heart", "Deep throat Qaf (ق) — heavy"),
                        ArabicExampleItem("صَبْر", "ṣabr", "Patience", "Heavy Saad (ص) vs. light Seen (س)"),
                        ArabicExampleItem("طَيِّب", "ṭayyib", "Good / Pure", "Heavy Taa (ط) vs. light Ta (ت)")
                    ),
                    rulesOrTips = listOf(
                        "Compare س (Seen) vs ص (Saad) and ت (Ta) vs ط (Taa) using slow audio playback.",
                        "Use the Interactive Writing Studio below to trace all 4 positional forms."
                    )
                )
            ),
            practiceQuestions = listOf(
                EduQuestion("ar_q1_1", "arabic_alphabet", EduQuestionType.MULTIPLE_CHOICE, "Which group lists the 6 Arabic letters that NEVER connect to the letter following them?", listOf("ا د ذ ر ز و", "ب ت ث ج ح خ", "س ش ص ض ط ظ", "ك ل م ن ه ي"), 0, "Alif, Dal, Dhal, Ra, Zay, and Waw connect only to the right, never to the left.", "Arabic Orthography Rule"),
                EduQuestion("ar_q1_2", "arabic_alphabet", EduQuestionType.MATCHING, "Match each Arabic letter to its distinctive sound:", listOf("ق (Qaf)" to "Deep back-of-tongue 'q'", "ح (Haa)" to "Clear breathy mid-throat 'ḥ'", "ش (Sheen)" to "'sh' sound"), "Recognizing Makharij (articulation points) ensures accurate reading.", "Stage 1 Makharij")
            )
        ),

        // STAGE 2: VOWELS & PRONUNCIATION
        ArabicStage(
            stageNumber = 2,
            title = "Stage 2: Vowels & Pronunciation",
            subtitle = "Fatha, Kasra, Damma, Sukoon, Shaddah, Tanween & Madd",
            description = "Learn how short vowel marks (Harakat), consonant stops (Sukoon), doubling (Shaddah), nunation (Tanween), and long vowels (Madd) bring Arabic words to life.",
            lessons = listOf(
                ArabicStageLesson(
                    id = "ar_s2_l1",
                    stageNumber = 2,
                    title = "The Three Short Vowels: Fatha, Kasra & Damma",
                    objective = "Read any letter accurately with Fatha (a), Kasra (i), and Damma (u).",
                    explanation = "Arabic short vowels are marks placed above or below consonants:\n• Fatha (ـَ): Short 'a' sound above the letter (بَ = ba).\n• Kasra (ـِ): Short 'i' sound below the letter (بِ = bi).\n• Damma (ـُ): Short 'u' sound above the letter (بُ = bu).",
                    examples = listOf(
                        ArabicExampleItem("كَتَبَ", "kataba", "He wrote", "Three Fatha vowels in a row"),
                        ArabicExampleItem("عَلِمَ", "'alima", "He knew", "Fatha + Kasra + Fatha"),
                        ArabicExampleItem("كُتِبَ", "kutiba", "It was written", "Damma + Kasra + Fatha")
                    ),
                    rulesOrTips = listOf("Keep short vowels crisp (1 count)—never stretch a short Fatha into a long 'aa'.")
                ),
                ArabicStageLesson(
                    id = "ar_s2_l2",
                    stageNumber = 2,
                    title = "Sukoon, Shaddah, Tanween & Madd (Long Vowels)",
                    objective = "Read stopped consonants, doubled letters, indefinite endings, and 2-count long vowels.",
                    explanation = "• Sukoon (ـْ): No vowel—stops cleanly on the consonant (مِنْ = min).\n• Shaddah (ـّ): Doubles the consonant cleanly—hold briefly then release (رَبّ = Rabb).\n• Tanween (ـً ـٍ ـٌ): Adds an '-n' sound at the end of indefinite nouns (كِتَابٌ = kitābun).\n• Madd (ا و ي): Lengthens Fatha with Alif (بَا = bā), Kasra with Ya (بِي = bī), and Damma with Waw (بُو = bū) for 2 full counts.",
                    examples = listOf(
                        ArabicExampleItem("مِنْ", "min", "From", "Sukoon stops cleanly on Nun"),
                        ArabicExampleItem("إِنَّ", "inna", "Indeed", "Shaddah doubles the Nun with gentle nasal sound"),
                        ArabicExampleItem("كِتَابٌ", "kitābun", "A book", "Alif Madd (ā) + Tanween Damma (-un)"),
                        ArabicExampleItem("سَلَامٌ", "salāmun", "Peace", "Long Alif Madd + Tanween")
                    ),
                    rulesOrTips = listOf("Tap Slow Audio on words with Shaddah to hear the doubled consonant clearly.")
                )
            ),
            practiceQuestions = listOf(
                EduQuestion("ar_q2_1", "arabic_vowels", EduQuestionType.MATCHING, "Match each Arabic mark with its exact function:", listOf("Fatha (ـَ)" to "Short 'a' above letter", "Kasra (ـِ)" to "Short 'i' below letter", "Sukoon (ـْ)" to "Consonant with no vowel", "Shaddah (ـّ)" to "Doubled consonant"), "Mastering Harakat unlocks accurate vocalized Arabic reading.", "Stage 2 Harakat"),
                EduQuestion("ar_q2_2", "arabic_vowels", EduQuestionType.MULTIPLE_CHOICE, "How is Tanween (ـٌ) pronounced at the end of كِتَابٌ?", listOf("kitābun (adds '-un' sound)", "kitāba", "kitābi", "kitāb without ending"), 0, "Tanween Damma (ـٌ) produces an indefinite '-un' ending.", "Stage 2 Tanween")
            )
        ),

        // STAGE 3: READING ARABIC
        ArabicStage(
            stageNumber = 3,
            title = "Stage 3: Reading Arabic",
            subtitle = "Joining letters, syllable patterns, Sun & Moon letters & short words",
            description = "Transition smoothly from isolated letters to reading joined Arabic words, Al- (the) assimilation, and common reading patterns with audio.",
            lessons = listOf(
                ArabicStageLesson(
                    id = "ar_s3_l1",
                    stageNumber = 3,
                    title = "Joining Letters Into Complete Words",
                    objective = "Decode joined 3- and 4-letter Arabic words fluently by recognizing letter skeletons and dot positions.",
                    explanation = "When letters join, focus on the number and position of dots (above vs. below) rather than memorizing whole words blindly. Break every word into syllables: Consonant+Vowel (CV) or Consonant+Vowel+Consonant (CVC).",
                    examples = listOf(
                        ArabicExampleItem("مَسْجِد", "mas-jid", "Mosque", "Two clean CVC syllables: مَسْ + جِد"),
                        ArabicExampleItem("قَلَم", "qa-lam", "Pen", "قَ + لَم"),
                        ArabicExampleItem("مَدْرَسَة", "mad-ra-sah", "School", "Final Ta Marbutah (ة) sounds soft 'h' when pausing")
                    ),
                    rulesOrTips = listOf("When pausing at the end of a word ending in ة (Ta Marbutah), pronounce it as a soft 'h' (e.g., رَحْمَة = Rahmah).")
                ),
                ArabicStageLesson(
                    id = "ar_s3_l2",
                    stageNumber = 3,
                    title = "Sun Letters (Shamsiyyah) & Moon Letters (Qamariyyah)",
                    objective = "Pronounce 'Al-' (ال — 'the') naturally before all 28 letters.",
                    explanation = "When adding 'ال' (the) to a noun:\n• Moon Letters (14 letters, e.g., ق م ب ك ح): Pronounce the 'L' clearly -> الْقَمَر (al-qamar, the moon).\n• Sun Letters (14 letters, e.g., ش س ص ر ن ت د): The 'L' assimilates silently into the next letter with a Shaddah -> الشَّمْس (ash-shams, the sun).",
                    examples = listOf(
                        ArabicExampleItem("الْقَمَر", "al-qamar", "The moon", "Moon letter: Lam is pronounced clearly"),
                        ArabicExampleItem("الشَّمْس", "ash-shams", "The sun", "Sun letter: Lam merges into Sheen"),
                        ArabicExampleItem("السَّلَام", "as-salām", "The peace", "Sun letter: Lam merges into Seen"),
                        ArabicExampleItem("الْكِتَاب", "al-kitāb", "The book", "Moon letter: Lam pronounced clearly")
                    ),
                    rulesOrTips = listOf("Look for a Shaddah on the letter after ال—that instantly signals a Sun letter!")
                )
            ),
            practiceQuestions = listOf(
                EduQuestion("ar_q3_1", "arabic_reading", EduQuestionType.MULTIPLE_CHOICE, "How is الشَّمْس ('the sun') pronounced accurately?", listOf("ash-shams (Lam assimilates into Sheen)", "al-shams", "as-shams", "a-shams"), 0, "Sheen is a Sun letter (Harf Shamsi), so the Lam merges into Sheen.", "Stage 3 Sun & Moon Letters"),
                EduQuestion("ar_q3_2", "arabic_reading", EduQuestionType.TRUE_FALSE, "True or False: In الْقَمَر ('the moon'), the Lam of 'Al-' is pronounced clearly because Qaf is a Moon letter.", listOf("True", "False"), 0, "True. Qaf is a Moon letter (Harf Qamari), so 'al-qamar' pronounces the L clearly.", "Stage 3 Sun & Moon Letters")
            )
        ),

        // STAGE 4: VOCABULARY
        ArabicStage(
            stageNumber = 4,
            title = "Stage 4: Core Vocabulary",
            subtitle = "Everyday, Islamic, family, food, places, numbers, time, verbs & adjectives",
            description = "Build high-frequency practical Arabic vocabulary across 7 essential daily and Islamic themes, linked directly to the searchable Arabic Dictionary and Flashcards.",
            lessons = listOf(
                ArabicStageLesson(
                    id = "ar_s4_l1",
                    stageNumber = 4,
                    title = "Everyday Greetings, Family & Islamic Core Words",
                    objective = "Use essential daily greetings, family terms, and core Islamic vocabulary with clear pronunciation.",
                    explanation = "Learning vocabulary in thematic clusters helps retention. Practice each word with Normal and Slow audio, then review inside the Dictionary and Flashcard studio.",
                    examples = listOf(
                        ArabicExampleItem("السَّلَامُ عَلَيْكُمْ", "As-salāmu 'alaykum", "Peace be upon you"),
                        ArabicExampleItem("شُكْرًا جَزِيلًا", "Shukran jazīlan", "Thank you very much"),
                        ArabicExampleItem("أَب / أُمّ / أَخ / أُخْت", "Ab / Umm / Akh / Ukht", "Father / Mother / Brother / Sister"),
                        ArabicExampleItem("مَاء / خُبْز / بَيْت", "Mā' / Khubz / Bayt", "Water / Bread / House")
                    ),
                    rulesOrTips = listOf("Browse the Arabic Dictionary tab right beside Stages to bookmark words and hear slow pronunciation.")
                ),
                ArabicStageLesson(
                    id = "ar_s4_l2",
                    stageNumber = 4,
                    title = "Numbers 1–10, Time & High-Frequency Verbs",
                    objective = "Count from 1 to 10 in Arabic and recognize daily time words and action verbs.",
                    explanation = "Numbers 1–10: وَاحِد (1), اِثْنَان (2), ثَلَاثَة (3), أَرْبَعَة (4), خَمْسَة (5), سِتَّة (6), سَبْعَة (7), ثَمَانِيَة (8), تِسْعَة (9), عَشَرَة (10). Daily time anchors: الْيَوْم (today), غَدًا (tomorrow), أَمْسِ (yesterday), الصَّبَاح (morning), الْمَسَاء (evening).",
                    examples = listOf(
                        ArabicExampleItem("قَرَأَ / يَقْرَأُ", "qara'a / yaqra'u", "He read / He reads"),
                        ArabicExampleItem("ذَهَبَ / يَذْهَبُ", "dhahaba / yadh-habu", "He went / He goes"),
                        ArabicExampleItem("جَمِيل / كَبِير / صَغِير", "jamīl / kabīr / ṣaghīr", "Beautiful / Big / Small")
                    ),
                    rulesOrTips = listOf("Arabic verbs are listed in dictionaries by their 3-letter past root (e.g., ك-ت-ب for writing).")
                )
            ),
            practiceQuestions = listOf(
                EduQuestion("ar_q4_1", "arabic_vocab", EduQuestionType.MATCHING, "Match each Arabic word to its English meaning:", listOf("بَيْت (Bayt)" to "House", "مَاء (Mā')" to "Water", "عِلْم ('Ilm)" to "Knowledge", "صَبْر (Ṣabr)" to "Patience"), "High-frequency everyday and Islamic nouns build reading fluency quickly.", "Stage 4 Vocabulary")
            )
        ),

        // STAGE 5: GRAMMAR (NAHW)
        ArabicStage(
            stageNumber = 5,
            title = "Stage 5: Arabic Grammar (Nahw)",
            subtitle = "Nouns, verbs, particles, gender, dual/plural, pronouns & sentence types",
            description = "Understand the elegant logical architecture of Arabic grammar: the 3 parts of speech, gender, singular/dual/plural, pronouns, and nominal vs. verbal sentences.",
            lessons = listOf(
                ArabicStageLesson(
                    id = "ar_s5_l1",
                    stageNumber = 5,
                    title = "Three Parts of Speech, Gender & Number (Singular / Dual / Plural)",
                    objective = "Classify Arabic words into Ism, Fi'l, or Harf, and distinguish masculine/feminine and singular/dual/plural.",
                    explanation = "Every Arabic word belongs to one of three categories:\n1. Ism (اِسْم — Noun/Adjective/Pronoun): e.g., كِتَاب (book).\n2. Fi'l (فِعْل — Verb with tense): e.g., كَتَبَ (wrote), يَكْتُبُ (writes).\n3. Harf (حَرْف — Particle/Preposition): e.g., فِي (in), عَلَى (on), مِنْ (from).\nGender: Feminine nouns often end in Ta Marbutah (ة), e.g., مُعَلِّم (male teacher) -> مُعَلِّمَة (female teacher).\nNumber: Arabic uniquely has THREE numbers—Singular (مُفْرَد: كِتَاب), Dual (مُثَنَّى: كِتَابَانِ — two books), and Plural (جَمْع: كُتُب — 3+ books).",
                    examples = listOf(
                        ArabicExampleItem("طَالِب / طَالِبَانِ / طُلَّاب", "ṭālib / ṭālibāni / ṭullāb", "1 student / 2 students / 3+ students"),
                        ArabicExampleItem("مُسْلِم / مُسْلِمَة", "muslim / muslimah", "Male Muslim / Female Muslim")
                    ),
                    rulesOrTips = listOf("Dual nouns always end in ـَانِ (-āni) or ـَيْنِ (-ayni)—easy to spot in the Quran!")
                ),
                ArabicStageLesson(
                    id = "ar_s5_l2",
                    stageNumber = 5,
                    title = "Nominal Sentences (Jumlah Ismiyyah) vs. Verbal Sentences (Jumlah Fi'liyyah)",
                    objective = "Build and analyze both fundamental Arabic sentence structures and subject pronouns.",
                    explanation = "Pronouns: أَنَا (I), أَنْتَ (you m.), أَنْتِ (you f.), هُوَ (he), هِيَ (she), نَحْنُ (we), هُمْ (they).\n• Nominal Sentence (جُمْلَة اسْمِيَّة): Begins with a Noun—consists of Mubtada (Subject) + Khabar (Predicate). Notice Arabic needs NO word for 'is/am/are' in the present tense! Example: الْعِلْمُ نُورٌ = Knowledge [is] light.\n• Verbal Sentence (جُمْلَة فِعْلِيَّة): Begins with a Verb—Verb + Subject (Fa'il) + Object (Maf'ul). Example: قَرَأَ الطَّالِبُ الْكِتَابَ = The student read the book.",
                    examples = listOf(
                        ArabicExampleItem("الْعِلْمُ نُورٌ", "Al-'ilmu nūrun", "Knowledge is light", "Nominal sentence: Mubtada + Khabar"),
                        ArabicExampleItem("قَرَأَ الطَّالِبُ الْكِتَابَ", "Qara'a aṭ-ṭālibu al-kitāba", "The student read the book", "Verbal sentence: Verb + Doer + Object"),
                        ArabicExampleItem("أَنَا طَالِبٌ", "Anā ṭālibun", "I am a student", "Pronoun Mubtada + Khabar")
                    ),
                    rulesOrTips = listOf("In present-tense nominal sentences, place the definite subject first (الـ) followed by an indefinite predicate: الْبَيْتُ كَبِيرٌ ('The house is big').")
                )
            ),
            practiceQuestions = listOf(
                EduQuestion("ar_q5_1", "arabic_grammar", EduQuestionType.MULTIPLE_CHOICE, "In the nominal sentence الْعِلْمُ نُورٌ ('Knowledge is light'), what is the grammatical role of الْعِلْمُ?", listOf("Mubtada (Subject of a nominal sentence)", "Fi'l (Verb)", "Harf (Preposition)", "Dual plural"), 0, "A nominal sentence starts with a Mubtada (subject) followed by a Khabar (predicate).", "Stage 5 Nahw")
            )
        ),

        // STAGE 6: SENTENCE BUILDING
        ArabicStage(
            stageNumber = 6,
            title = "Stage 6: Sentence Building & Conversations",
            subtitle = "Questions, negation, descriptions, daily dialogues & listening comprehension",
            description = "Combine vocabulary and grammar into natural Arabic sentences, everyday polite questions, negation, and real conversational exchanges.",
            lessons = listOf(
                ArabicStageLesson(
                    id = "ar_s6_l1",
                    stageNumber = 6,
                    title = "Asking Questions & Negation in Daily Arabic",
                    objective = "Form clear questions with أَيْنَ / مَا / مَتَى / كَيْفَ / هَلْ and negate sentences accurately.",
                    explanation = "Question Words: هَلْ (Is/Do — yes/no), مَا / مَاذَا (What), مَنْ (Who), أَيْنَ (Where), مَتَى (When), كَيْفَ (How), لِمَاذَا (Why).\nNegation Basics: لَا (No / present negation: لَا أَعْرِفُ — I don't know), لَيْسَ (is not, for nominal sentences), مَا (past negation: مَا ذَهَبَ — he did not go).",
                    examples = listOf(
                        ArabicExampleItem("كَيْفَ حَالُكَ؟ — بِخَيْرٍ وَالْحَمْدُ لِلَّهِ", "Kayfa ḥāluka? — Bi-khayrin wal-ḥamdu lillāh", "How are you? — Well, praise be to Allah"),
                        ArabicExampleItem("أَيْنَ الْمَسْجِدُ؟", "Ayna al-masjidu?", "Where is the mosque?"),
                        ArabicExampleItem("لَا أَفْهَمُ هَذِهِ الْكَلِمَةَ", "Lā afhamu hādhihil-kalimah", "I do not understand this word")
                    ),
                    rulesOrTips = listOf("Use هَلْ at the start of any statement to turn it into a polite yes/no question!")
                ),
                ArabicStageLesson(
                    id = "ar_s6_l2",
                    stageNumber = 6,
                    title = "Short Everyday Conversation & Reading Passage",
                    objective = "Follow and speak a natural daily greeting and study dialogue.",
                    explanation = "Read and listen to this complete dialogue slowly, then at normal speed:\n• السَّلَامُ عَلَيْكُمْ، مَا اسْمُكَ؟ (Peace be upon you, what is your name?)\n• وَعَلَيْكُمُ السَّلَامُ، اِسْمِي يُوسُفُ، وَأَنَا أَتَعَلَّمُ اللُّغَةَ الْعَرَبِيَّةَ. (And peace upon you, my name is Yusuf, and I am learning the Arabic language.)\n• مَا شَاءَ اللَّهُ، هَلْ تَقْرَأُ كُلَّ يَوْمٍ؟ (MashaAllah, do you read every day?)\n• نَعَمْ، أَقْرَأُ خَمْسَ عَشْرَةَ دَقِيقَةً كُلَّ صَبَاحٍ. (Yes, I read fifteen minutes every morning.)",
                    examples = listOf(
                        ArabicExampleItem("أَنَا أَتَعَلَّمُ اللُّغَةَ الْعَرَبِيَّةَ", "Anā ata'allamu al-lughata al-'arabiyyah", "I am learning the Arabic language"),
                        ArabicExampleItem("أَقْرَأُ كُلَّ صَبَاحٍ", "Aqra'u kulla ṣabāḥin", "I read every morning")
                    ),
                    rulesOrTips = listOf("Repeat each phrase aloud right after the Slow Audio playback to train tongue muscle memory.")
                )
            ),
            practiceQuestions = listOf(
                EduQuestion("ar_q6_1", "arabic_sentences", EduQuestionType.MATCHING, "Match each Arabic question word with its meaning:", listOf("أَيْنَ (Ayna)" to "Where?", "مَتَى (Matā)" to "When?", "كَيْفَ (Kayfa)" to "How?", "مَنْ (Man)" to "Who?"), "Question particles open practical Arabic conversation immediately.", "Stage 6 Conversation")
            )
        ),

        // STAGE 7: INTERMEDIATE ARABIC
        ArabicStage(
            stageNumber = 7,
            title = "Stage 7: Intermediate Arabic",
            subtitle = "Verb conjugation, Idafah (possessive construct), case endings & reading comprehension",
            description = "Advance into multi-person verb conjugation (Past, Present, Command), Idafah possessive phrases, adjective agreement, and reading connected paragraphs.",
            lessons = listOf(
                ArabicStageLesson(
                    id = "ar_s7_l1",
                    stageNumber = 7,
                    title = "Present & Past Verb Conjugation + Command Form (Amr)",
                    objective = "Conjugate regular trilateral verbs across key pronouns and recognize present tense prefixes (أ ن ي ت).",
                    explanation = "Present tense prefixes are remembered by the word أَنَيْتُ (A-N-Y-T):\n• أَ (I): أَكْتُبُ (I write)\n• نَ (We): نَكْتُبُ (We write)\n• يَ (He): يَكْتُبُ (He writes)\n• تَ (You m. / She): تَكْتُبُ (You write / She writes).\nPast tense uses suffixes: كَتَبْتُ (I wrote), كَتَبْنَا (We wrote), كَتَبَ (He wrote), كَتَبَتْ (She wrote).\nCommand (Amr): اُكْتُبْ (Write!), اِقْرَأْ (Read!).",
                    examples = listOf(
                        ArabicExampleItem("أَقْرَأُ / نَقْرَأُ / يَقْرَأُ / تَقْرَأُ", "Aqra'u / Naqra'u / Yaqra'u / Taqra'u", "I / We / He / You(or She) read"),
                        ArabicExampleItem("اِقْرَأْ بِاسْمِ رَبِّكَ", "Iqra' bismi Rabbika", "Read in the name of your Lord", "Command form (Fi'l Amr)")
                    ),
                    rulesOrTips = listOf("Memorizing the 4 prefixes أ ن ي ت unlocks 80% of present-tense recognition in Arabic texts.")
                ),
                ArabicStageLesson(
                    id = "ar_s7_l2",
                    stageNumber = 7,
                    title = "Idafah (Possessive Construct) & Case Endings (I'rab)",
                    objective = "Read possessive chains (e.g., كِتَابُ اللَّهِ) and recognize basic Nominative (-u), Accusative (-a), and Genitive (-i) endings.",
                    explanation = "Idafah connects two nouns ('X of Y'): the first noun drops 'Al-' and Tanween, and the second noun takes Kasra (-i) (Majrur). Example: رَسُولُ اللَّهِ (Messenger of Allah), بَيْتُ الطَّالِبِ (house of the student).\nBasic I'rab Case Markers:\n• Raf' (Damma ـُ): Subject / doer of verb.\n• Nasb (Fatha ـَ): Direct object of verb.\n• Jarr (Kasra ـِ): Noun after a preposition (فِي الْمَسْجِدِ) or second noun of Idafah.",
                    examples = listOf(
                        ArabicExampleItem("كِتَابُ اللَّهِ", "Kitābu-llāhi", "The Book of Allah", "Classic Idafah construct"),
                        ArabicExampleItem("فِي الْمَسْجِدِ", "Fil-masjidi", "In the mosque", "Preposition فِي triggers Kasra (Jarr)")
                    ),
                    rulesOrTips = listOf("Whenever you see فِي, مِنْ, إِلَى, or عَلَى, expect a Kasra (-i) on the noun right after it.")
                )
            ),
            practiceQuestions = listOf(
                EduQuestion("ar_q7_1", "arabic_intermediate", EduQuestionType.MULTIPLE_CHOICE, "In the present-tense verb نَقْرَأُ ('We read'), what does the prefix نَـ indicate?", listOf("First-person plural ('We')", "He", "She", "Past tense"), 0, "The prefix Nun (نَـ) indicates 'we' in present tense (أ ن ي ت).", "Stage 7 Conjugation")
            )
        ),

        // STAGE 8: ADVANCED & CLASSICAL ISLAMIC ARABIC
        ArabicStage(
            stageNumber = 8,
            title = "Stage 8: Advanced & Classical Arabic",
            subtitle = "Arabic Morphology (Sarf), 3-letter root system, Verb Forms I–X & Classical Islamic texts",
            description = "Unlock the extraordinary beauty of Arabic Morphology (Sarf): derive families of words from 3-letter roots and read authentic classical Islamic expressions with deep comprehension.",
            lessons = listOf(
                ArabicStageLesson(
                    id = "ar_s8_l1",
                    stageNumber = 8,
                    title = "The 3-Letter Root System (Jidh' / Sarf) & Derived Patterns",
                    objective = "Extract 3-letter roots to unlock dozens of related Quranic and classical words instantly.",
                    explanation = "Arabic builds rich families of meaning from 3-consonant roots plugged into predictable patterns (Awzan). Look at the single root ع - ل - م ('-l-m: knowing):\n• عَلِمَ ('alima — he knew)\n• عِلْم ('ilm — knowledge)\n• عَالِم ('ālim — scholar, Pattern Fā'il = doer)\n• مَعْلُوم (ma'lūm — known, Pattern Maf'ūl = object)\n• عَلَّمَ ('allama — he taught, Form II = causative)\n• تَعَلَّمَ (ta'allama — he learned, Form V = reflexive)\n• مُعَلِّم (mu'allim — teacher).",
                    examples = listOf(
                        ArabicExampleItem("عِلْم ← عَالِم ← مُعَلِّم ← تَعَلَّمَ", "'Ilm → 'Ālim → Mu'allim → Ta'allama", "Knowledge → Scholar → Teacher → Learned", "Root: ع ل م"),
                        ArabicExampleItem("سَلَام ← إِسْلَام ← مُسْلِم ← تَسْلِيم", "Salām → Islām → Muslim → Taslīm", "Peace → Submission → One who submits → Greeting", "Root: س ل م"),
                        ArabicExampleItem("كَتَبَ ← كِتَاب ← كَاتِب ← مَكْتَبَة", "Kataba → Kitāb → Kātib → Maktabah", "Wrote → Book → Writer → Library", "Root: ك ت ب")
                    ),
                    rulesOrTips = listOf("When studying any Quranic or Hadith term in the Dictionary, check its 3-letter root to memorize 5 words for the effort of 1.")
                ),
                ArabicStageLesson(
                    id = "ar_s8_l2",
                    stageNumber = 8,
                    title = "Reading Classical Islamic Texts & Eloquence (Balaghah Intro)",
                    objective = "Analyze authentic Quranic and Hadith phrasing structurally and appreciate emphasis tools like إِنَّ and لَقَدْ.",
                    explanation = "Classical Islamic Arabic uses compact, deeply expressive particles:\n• إِنَّ (Indeed / Verily): Emphasizes a nominal sentence and gives the subject Fatha (إِنَّ اللَّهَ غَفُورٌ رَحِيمٌ — Indeed, Allah is Forgiving, Merciful).\n• قَدْ / لَقَدْ before past tense: Certifies certainty ('Surely / Certainly').\n• Active Participle (Ism Fa'il) expresses enduring character—e.g., صَابِر (one steadfastly patient), شَاكِر (one deeply grateful).",
                    examples = listOf(
                        ArabicExampleItem("إِنَّ اللَّهَ مَعَ الصَّابِرِينَ", "Innallāha ma'aṣ-ṣābirīn", "Indeed, Allah is with the patient (Surah 2:153)"),
                        ArabicExampleItem("طَلَبُ الْعِلْمِ فَرِيضَةٌ", "Ṭalabul-'ilmi farīḍatun", "Seeking knowledge is an obligation (Sunan Ibn Majah 224)")
                    ),
                    rulesOrTips = listOf("Open RuhZena's Quran section to spot إِنَّ, roots, and nominal sentences live in your daily recitation!")
                )
            ),
            practiceQuestions = listOf(
                EduQuestion("ar_q8_1", "arabic_advanced", EduQuestionType.MULTIPLE_CHOICE, "Which 3-letter Arabic root generates the family عِلْم (knowledge), عَالِم (scholar), مُعَلِّم (teacher), and تَعَلَّمَ (learned)?", listOf("ع - ل - م ('-l-m)", "ك - ت - ب (k-t-b)", "س - ل - م (s-l-m)", "ر - ح - م (r-h-m)"), 0, "All four words derive systematically from the root ع-ل-م via Arabic morphology (Sarf).", "Stage 8 Sarf")
            )
        )
    )

    /**
     * Practice words for the Upgraded Interactive Arabic Writing Studio (letter tracing + word tracing!).
     */
    data class WritingWordPractice(
        val id: String,
        val arabic: String,
        val transliteration: String,
        val english: String,
        val breakdown: String
    )

    val practiceWords: List<WritingWordPractice> = listOf(
        WritingWordPractice("word_salam", "سَلَام", "Salām", "Peace", "سـ + ـلـ + ـا + م"),
        WritingWordPractice("word_ilm", "عِلْم", "'Ilm", "Knowledge", "عـ + ـلـ + ـم"),
        WritingWordPractice("word_kitab", "كِتَاب", "Kitāb", "Book", "كـ + ـتـ + ـا + ب"),
        WritingWordPractice("word_qalb", "قَلْب", "Qalb", "Heart", "قـ + ـلـ + ـب"),
        WritingWordPractice("word_nur", "نُور", "Nūr", "Light", "نـ + ـو + ر"),
        WritingWordPractice("word_masjid", "مَسْجِد", "Masjid", "Mosque", "مـ + ـسـ + ـجـ + ـد"),
        WritingWordPractice("word_sabr", "صَبْر", "Ṣabr", "Patience", "صـ + ـبـ + ـر"),
        WritingWordPractice("word_shukr", "شُكْر", "Shukr", "Gratitude", "شـ + ـكـ + ـر"),
        WritingWordPractice("word_bayt", "بَيْت", "Bayt", "House", "بـ + ـيـ + ـت"),
        WritingWordPractice("word_qalam", "قَلَم", "Qalam", "Pen", "قـ + ـلـ + ـم")
    )

    /**
     * Comprehensive Verified Arabic Dictionary (64 core Islamic & Everyday entries)
     * Searchable by Arabic (vocalized or plain), English, or transliteration.
     * Supports normal & slow pronunciation, roots, singular/plural, examples, and tap-from-lesson lookup!
     */
    val dictionary: List<ArabicDictionaryEntry> = listOf(
        // Islamic Core Terms (linked directly from lessons!)
        ArabicDictionaryEntry("w_islam", "إِسْلَام", "اسلام", "Islām", "Peaceful submission to Allah; Islam", "Noun", "إِسْلَام", null, "س ل م", listOf("سَلَام (peace)", "مُسْلِم (Muslim)"), "الإِسْلَامُ دِينُ السَّلَامِ وَالرَّحْمَةِ", "Al-Islāmu dīnus-salāmi war-raḥmah", "Islam is the religion of peace and mercy.", "Islamic", 4),
        ArabicDictionaryEntry("w_iman", "إِيمَان", "ايمان", "Īmān", "Faith; heartfelt conviction & trust", "Noun", "إِيمَان", null, "أ م ن", listOf("مُؤْمِن (believer)", "أَمَانَة (trust)"), "الإِيمَانُ فِي الْقَلْبِ وَيَظْهَرُ فِي الْعَمَلِ", "Al-īmānu fil-qalbi wa yaẓharu fil-'amal", "Faith resides in the heart and appears in action.", "Islamic", 4),
        ArabicDictionaryEntry("w_ihsan", "إِحْسَان", "احسان", "Iḥsān", "Spiritual excellence; doing good with beauty", "Noun", "إِحْسَان", null, "ح س ن", listOf("حَسَن (good)", "مُحْسِن (doer of excellence)"), "الإِحْسَانُ أَنْ تَعْبُدَ اللَّهَ كَأَنَّكَ تَرَاهُ", "Al-iḥsānu an ta'budallāha ka'annaka tarāh", "Ihsan is to worship Allah as though you see Him.", "Islamic", 4),
        ArabicDictionaryEntry("w_ibadah", "عِبَادَة", "عبادة", "'Ibādah", "Worship; devotion to Allah", "Noun", "عِبَادَة", "عِبَادَات", "ع ب د", listOf("عَبْد (servant)", "مَعْبُود (worshipped)"), "الصَّلَاةُ مِنْ أَعْظَمِ الْعِبَادَاتِ", "Aṣ-ṣalātu min a'ẓamil-'ibādāt", "Prayer is among the greatest acts of worship.", "Islamic", 4),
        ArabicDictionaryEntry("w_niyyah", "نِيَّة", "نية", "Niyyah", "Intention in the heart", "Noun", "نِيَّة", "نِيَّات", "ن و ي", listOf("نَوَى (he intended)"), "إِنَّمَا الأَعْمَالُ بِالنِّيَّاتِ", "Innamal-a'mālu bin-niyyāt", "Actions are judged only by intentions.", "Islamic", 4),
        ArabicDictionaryEntry("w_shahadah", "شَهَادَة", "شهادة", "Shahādah", "Testimony of faith; witnessing", "Noun", "شَهَادَة", "شَهَادَات", "ش ه د", listOf("شَاهِد (witness)", "شَهِيد (martyr)"), "الشَّهَادَةُ أَوَّلُ أَرْكَانِ الإِسْلَامِ", "Ash-shahādatu awwalu arkānil-Islām", "The testimony of faith is the first pillar of Islam.", "Islamic", 4),
        ArabicDictionaryEntry("w_salah", "صَلَاة", "صلاة", "Ṣalāh", "Ritual prayer; connection with Allah", "Noun", "صَلَاة", "صَلَوَات", "ص ل و", listOf("مُصَلِّي (one praying)", "صَلَّى (he prayed)"), "أُقِيمُ الصَّلَاةَ فِي وَقْتِهَا", "Uqīmuṣ-ṣalāta fī waqtihā", "I establish the prayer at its proper time.", "Islamic", 4),
        ArabicDictionaryEntry("w_zakat", "زَكَاة", "زكاة", "Zakāh", "Obligatory purifying almsgiving", "Noun", "زَكَاة", "زَكَوَات", "ز ك و", listOf("تَزْكِيَة (purification)", "زَكِيّ (pure)"), "الزَّكَاةُ تُطَهِّرُ الْمَالَ وَالنَّفْسَ", "Az-zakātu tuṭahhirul-māla wan-nafs", "Zakat purifies both wealth and the soul.", "Islamic", 4),
        ArabicDictionaryEntry("w_sawm", "صَوْم", "صوم", "Ṣawm", "Fasting; abstaining for Allah", "Noun", "صَوْم", null, "ص و م", listOf("صِيَام (fasting)", "صَائِم (fasting person)"), "صَوْمُ رَمَضَانَ يُعَلِّمُ الصَّبْرَ", "Ṣawmu Ramaḍāna yu'allimuṣ-ṣabr", "Fasting Ramadan teaches patience.", "Islamic", 4),
        ArabicDictionaryEntry("w_hajj", "حَجّ", "حج", "Ḥajj", "Sacred pilgrimage to Makkah", "Noun", "حَجّ", null, "ح ج ج", listOf("حَاجّ (pilgrim)", "حُجَّة (proof)"), "الْحَجُّ رُكْنٌ لِمَنِ اسْتَطَاعَ إِلَيْهِ سَبِيلًا", "Al-ḥajju ruknun limanistaṭā'a ilayhi sabīlā", "Hajj is a pillar for whoever is able to make the journey.", "Islamic", 4),
        ArabicDictionaryEntry("w_tawheed", "تَوْحِيد", "توحيد", "Tawḥīd", "Absolute Oneness of Allah", "Noun", "تَوْحِيد", null, "و ح د", listOf("وَاحِد (one)", "أَحَد (the Unique One)"), "التَّوْحِيدُ أَسَاسُ دَعْوَةِ كُلِّ الأَنْبِيَاءِ", "At-tawḥīdu asāsu da'wati kullil-anbiyā'", "Tawheed is the foundation of every Prophet's message.", "Islamic", 4),
        ArabicDictionaryEntry("w_taqwa", "تَقْوَى", "تقوى", "Taqwā", "Mindful consciousness & reverence of Allah", "Noun", "تَقْوَى", null, "و ق ي", listOf("مُتَّقِي (God-conscious)", "وِقَايَة (protection)"), "التَّقْوَى تَحْفَظُ الْقَلْبَ مِنَ الْمَعَاصِي", "At-taqwā taḥfaẓul-qalba minal-ma'āṣī", "Taqwa guards the heart from wrongdoing.", "Islamic", 4),
        ArabicDictionaryEntry("w_sunnah", "سُنَّة", "سنة", "Sunnah", "Authentic Prophetic way & guidance", "Noun", "سُنَّة", "سُنَن", "س ن ن", listOf("سُنَن (traditions/practices)"), "أَتَّبِعُ سُنَّةَ النَّبِيِّ ﷺ فِي حَيَاتِي", "Attabi'u sunnatan-nabiyyi fī ḥayātī", "I follow the Sunnah of the Prophet ﷺ in my life.", "Islamic", 4),
        ArabicDictionaryEntry("w_halal", "حَلَال", "حلال", "Ḥalāl", "Lawful; permissible under Islamic law", "Adjective / Noun", "حَلَال", null, "ح ل ل", listOf("حِلّ (permissibility)"), "طَلَبُ الرِّزْقِ الْحَلَالِ عِبَادَةٌ", "Ṭalabur-rizqil-ḥalāli 'ibādah", "Seeking lawful provision is worship.", "Islamic", 4),
        ArabicDictionaryEntry("w_haram", "حَرَام", "حرام", "Ḥarām", "Prohibited; or sacred/inviolable (as in Masjid al-Haram)", "Adjective / Noun", "حَرَام", null, "ح ر م", listOf("حُرْمَة (sanctity)", "إِحْرَام (Ihram)"), "الْحَلَالُ بَيِّنٌ وَالْحَرَامُ بَيِّنٌ", "Al-ḥalālu bayyinun wal-ḥarāmu bayyin", "The lawful is clear and the prohibited is clear.", "Islamic", 4),
        ArabicDictionaryEntry("w_taharah", "طَهَارَة", "طهارة", "Ṭahārah", "Ritual & physical purity", "Noun", "طَهَارَة", null, "ط ه ر", listOf("طَاهِر (pure)", "طَهُور (purifying)"), "الطَّهَارَةُ شَطْرُ الإِيمَانِ", "Aṭ-ṭahāratu shaṭrul-īmān", "Purity is half of faith.", "Islamic", 4),
        ArabicDictionaryEntry("w_wudu", "وُضُوء", "وضوء", "Wuḍū'", "Ritual ablution before Salah", "Noun", "وُضُوء", null, "و ض أ", listOf("تَوَضَّأَ (he performed Wudu)"), "أَتَوَضَّأُ بِمَاءٍ طَاهِرٍ قَبْلَ الصَّلَاةِ", "Atawaḍḍa'u bi-mā'in ṭāhirin qablaṣ-ṣalāh", "I perform Wudu with pure water before prayer.", "Islamic", 4),
        ArabicDictionaryEntry("w_ghusl", "غُسْل", "غسل", "Ghusl", "Full-body ritual bath", "Noun", "غُسْل", null, "غ س ل", listOf("اغْتَسَلَ (he bathed)"), "الْغُسْلُ سُنَّةٌ يَوْمَ الْجُمُعَةِ", "Al-ghuslu sunnatun yawmal-jumu'ah", "Ghusl is a Sunnah on Friday.", "Islamic", 4),
        ArabicDictionaryEntry("w_tayammum", "تَيَمُّم", "تيمم", "Tayammum", "Dry purification using clean earth when water is unavailable", "Noun", "تَيَمُّم", null, "ي م م", listOf("تَيَمَّمَ (he performed Tayammum)"), "التَّيَمُّمُ رَحْمَةٌ وَيُسْرٌ عِنْدَ فَقْدِ الْمَاءِ", "At-tayammumu raḥmatun wa yusrun 'inda faqdil-mā'", "Tayammum is mercy and ease when water is absent.", "Islamic", 4),
        ArabicDictionaryEntry("w_qiblah", "قِبْلَة", "قبلة", "Qiblah", "Direction of the Ka'bah in Makkah", "Noun", "قِبْلَة", null, "ق ب ل", listOf("اسْتِقْبَال (facing)"), "نَسْتَقْبِلُ الْقِبْلَةَ فِي الصَّلَاةِ", "Nastaqbilul-qiblata fiṣ-ṣalāh", "We face the Qiblah during prayer.", "Islamic", 4),
        ArabicDictionaryEntry("w_ruku", "رُكُوع", "ركوع", "Rukū'", "Bowing posture in Salah", "Noun", "رُكُوع", null, "ر ك ع", listOf("رَكْعَة (Rak'ah)", "رَكَعَ (he bowed)"), "الطُّمَأْنِينَةُ فِي الرُّكُوعِ وَاجِبَةٌ", "Aṭ-ṭuma'nīnatu fir-rukū'i wājibah", "Calm stillness in bowing is required.", "Islamic", 4),
        ArabicDictionaryEntry("w_sujud", "سُجُود", "سجود", "Sujūd", "Prostration before Allah", "Noun", "سُجُود", null, "س ج د", listOf("مَسْجِد (mosque)", "سَجَدَ (he prostrated)"), "أَقْرَبُ مَا يَكُونُ الْعَبْدُ مِنْ رَبِّهِ وَهُوَ سَاجِدٌ", "Aqrabu mā yakūnul-'abdu min Rabbihi wa huwa sājid", "Closest a servant is to his Lord is while prostrating.", "Islamic", 4),
        ArabicDictionaryEntry("w_khushu", "خُشُوع", "خشوع", "Khushū'", "Humility & tranquil focus in prayer", "Noun", "خُشُوع", null, "خ ش ع", listOf("خَاشِع (humble, focused)"), "الْخُشُوعُ رُوحُ الصَّلَاةِ", "Al-khushū'u rūḥuṣ-ṣalāh", "Humility and presence are the soul of prayer.", "Islamic", 4),
        ArabicDictionaryEntry("w_akhlaq", "أَخْلَاق", "اخلاق", "Akhlāq", "Moral character & noble ethics", "Noun (Plural)", "خُلُق", "أَخْلَاق", "خ ل ق", listOf("خُلُق (character trait)"), "حُسْنُ الْخُلُقِ أَثْقَلُ شَيْءٍ فِي الْمِيزَانِ", "Ḥusnul-khuluqi athqalu shay'in fil-mīzān", "Good character is the heaviest thing on the Scale.", "Islamic", 4),
        ArabicDictionaryEntry("w_adab", "أَدَب", "ادب", "Adab", "Refined manners, courtesy & etiquette", "Noun", "أَدَب", "آدَاب", "أ د ب", listOf("مُؤَدَّب (well-mannered)"), "الأَدَبُ مَعَ الْوَالِدَيْنِ مِنْ أَعْظَمِ الْبِرِّ", "Al-adabu ma'al-wālidayni min a'ẓamil-birr", "Courtesy toward parents is among the greatest righteousness.", "Islamic", 4),
        ArabicDictionaryEntry("w_sabr", "صَبْر", "صبر", "Ṣabr", "Patience, steadfastness & perseverance", "Noun", "صَبْر", null, "ص ب ر", listOf("صَابِر (patient)", "صَبَرَ (he endured)"), "إِنَّ اللَّهَ مَعَ الصَّابِرِينَ", "Innallāha ma'aṣ-ṣābirīn", "Indeed, Allah is with the patient.", "Islamic", 4),
        ArabicDictionaryEntry("w_shukr", "شُكْر", "شكر", "Shukr", "Gratitude & thankfulness to Allah", "Noun", "شُكْر", null, "ش ك ر", listOf("شَاكِر (grateful)", "شُكْرًا (thank you)"), "الشُّكْرُ يَزِيدُ النِّعَمَ", "Ash-shukru yazīdun-ni'am", "Gratitude increases blessings.", "Islamic", 4),
        ArabicDictionaryEntry("w_rahmah", "رَحْمَة", "رحمة", "Raḥmah", "Mercy & tender compassion", "Noun", "رَحْمَة", "رَحَمَات", "ر ح م", listOf("الرَّحْمَن (Most Merciful)", "رَحِيم (Compassionate)"), "الرَّاحِمُونَ يَرْحَمُهُمُ الرَّحْمَنُ", "Ar-rāḥimūna yarḥamuhumur-Raḥmān", "The merciful are shown mercy by the Most Merciful.", "Islamic", 4),
        ArabicDictionaryEntry("w_amanah", "أَمَانَة", "امانة", "Amānah", "Trustworthiness & fulfilling responsibility", "Noun", "أَمَانَة", "أَمَانَات", "أ م ن", listOf("أَمِين (trustworthy)", "أَمْن (safety)"), "الأَمَانَةُ صِفَةُ الأَنْبِيَاءِ", "Al-amānatu ṣifatul-anbiyā'", "Trustworthiness is a trait of the Prophets.", "Islamic", 4),
        ArabicDictionaryEntry("w_sadaqah", "صَدَقَة", "صدقة", "Ṣadaqah", "Voluntary charity & kindness", "Noun", "صَدَقَة", "صَدَقَات", "ص د ق", listOf("صِدْق (truthfulness)", "تَصَدَّقَ (he gave charity)"), "الِابْتِسَامَةُ فِي وَجْهِ أَخِيكَ صَدَقَةٌ", "Al-ibtisāmatu fī wajhi akhīka ṣadaqah", "Smiling in the face of your brother is charity.", "Islamic", 4),
        ArabicDictionaryEntry("w_barakah", "بَرَكَة", "بركة", "Barakah", "Divine blessing & lasting growth", "Noun", "بَرَكَة", "بَرَكَات", "ب ر ك", listOf("مُبَارَك (blessed)"), "الصِّدْقُ فِي التِّجَارَةِ يَجْلِبُ الْبَرَكَةَ", "Aṣ-ṣidqu fit-tijārati yajlibul-barakah", "Honesty in trade brings blessing.", "Islamic", 4),
        ArabicDictionaryEntry("w_tawbah", "تَوْبَة", "توبة", "Tawbah", "Sincere repentance & returning to Allah", "Noun", "تَوْبَة", null, "ت و ب", listOf("تَائِب (repentant)", "التَّوَّاب (Accepter of Repentance)"), "بَابُ التَّوْبَةِ مَفْتُوحٌ دَائِمًا", "Bābut-tawbati maftūḥun dā'iman", "The door of repentance is always open.", "Islamic", 4),
        ArabicDictionaryEntry("w_qadar", "قَدَر", "قدر", "Qadar", "Divine decree & measure", "Noun", "قَدَر", "أَقْدَار", "ق د ر", listOf("قُدْرَة (power)", "قَدِير (All-Capable)"), "الإِيمَانُ بِالْقَدَرِ يَمْنَحُ السَّكِينَةَ", "Al-īmānu bil-qadari yamnaḥus-sakīnah", "Belief in Divine Decree grants tranquility.", "Islamic", 4),
        ArabicDictionaryEntry("w_akhirah", "آخِرَة", "اخرة", "Ākhirah", "The Hereafter; eternal life to come", "Noun", "آخِرَة", null, "أ خ ر", listOf("آخِر (last)"), "الآخِرَةُ خَيْرٌ وَأَبْقَى", "Al-ākhiratu khayrun wa abqā", "The Hereafter is better and more enduring.", "Islamic", 4),
        ArabicDictionaryEntry("w_jannah", "جَنَّة", "جنة", "Jannah", "Paradise; eternal garden of peace", "Noun", "جَنَّة", "جَنَّات", "ج ن ن", listOf("جَنَّات عَدْن (Gardens of Eternity)"), "نَسْأَلُ اللَّهَ الْجَنَّةَ بِرَحْمَتِهِ", "Nas'alullāhal-jannata bi-raḥmatih", "We ask Allah for Paradise through His mercy.", "Islamic", 4),
        ArabicDictionaryEntry("w_quran", "قُرْآن", "قران", "Qur'ān", "The Noble Quran (that which is recited)", "Noun", "قُرْآن", null, "ق ر أ", listOf("قِرَاءَة (reading/recitation)", "قَرَأَ (he read)"), "الْقُرْآنُ هُدًى وَرَحْمَةٌ لِلْمُؤْمِنِينَ", "Al-Qur'ānu hudan wa raḥmatun lil-mu'minīn", "The Quran is guidance and mercy for the believers.", "Islamic", 4),
        ArabicDictionaryEntry("w_rasul", "رَسُول", "رسول", "Rasūl", "Messenger of Allah", "Noun", "رَسُول", "رُسُل", "ر س ل", listOf("رِسَالَة (message)", "مُرْسَل (sent)"), "مُحَمَّدٌ ﷺ خَاتَمُ الأَنْبِيَاءِ وَالرُّسُلِ", "Muḥammadun khātamul-anbiyā'i war-rusul", "Muhammad ﷺ is the Seal of the Prophets and Messengers.", "Islamic", 4),
        ArabicDictionaryEntry("w_hijrah", "هِجْرَة", "هجرة", "Hijrah", "Migration for the sake of Allah", "Noun", "هِجْرَة", null, "ه ج ر", listOf("مُهَاجِر (migrant)", "هَاجَرَ (he migrated)"), "الْهِجْرَةُ بَدَأَتْ التَّقْوِيمَ الإِسْلَامِيَّ", "Al-hijratu bada'atit-taqwīmal-Islāmī", "The Hijrah began the Islamic calendar.", "Islamic", 4),
        ArabicDictionaryEntry("w_ummah", "أُمَّة", "امة", "Ummah", "Global Muslim community / nation", "Noun", "أُمَّة", "أُمَم", "أ م م", listOf("إِمَام (leader)"), "الْمُسْلِمُونَ أُمَّةٌ وَاحِدَةٌ", "Al-muslimūna ummatun wāḥidah", "Muslims are one united community.", "Islamic", 4),
        ArabicDictionaryEntry("w_ilm", "عِلْم", "علم", "'Ilm", "Knowledge & verified understanding", "Noun", "عِلْم", "عُلُوم", "ع ل م", listOf("عَالِم (scholar)", "مُعَلِّم (teacher)", "تَعَلَّمَ (learned)"), "رَبِّ زِدْنِي عِلْمًا", "Rabbi zidnī 'ilmā", "My Lord, increase me in knowledge.", "Islamic", 4),
        ArabicDictionaryEntry("w_fiqh", "فِقْه", "فقه", "Fiqh", "Deep understanding; Islamic jurisprudence", "Noun", "فِقْه", null, "ف ق ه", listOf("فَقِيه (jurist)"), "مَنْ يُرِدِ اللَّهُ بِهِ خَيْرًا يُفَقِّهْهُ فِي الدِّينِ", "Man yuridillāhu bihi khayran yufaqqih-hu fid-dīn", "Whomever Allah wills good for, He grants deep understanding of the religion.", "Islamic", 4),
        ArabicDictionaryEntry("w_hadith", "حَدِيث", "حديث", "Ḥadīth", "Narrated report of Prophetic speech, action, or approval", "Noun", "حَدِيث", "أَحَادِيث", "ح د ث", listOf("مُحَدِّث (Hadith scholar)"), "نَتَحَقَّقُ مِنْ صِحَّةِ الْحَدِيثِ قَبْلَ نَشْرِهِ", "Nataḥaqqaqu min ṣiḥḥatil-ḥadīthi qabla nashrih", "We verify the authenticity of a Hadith before sharing it.", "Islamic", 4),
        ArabicDictionaryEntry("w_tafsir", "تَفْسِير", "تفسير", "Tafsīr", "Scholarly explanation & commentary of the Quran", "Noun", "تَفْسِير", "تَفَاسِير", "ف س ر", listOf("مُفَسِّر (Quranic exegete)"), "تَفْسِيرُ الْقُرْآنِ يُوَضِّحُ الْمَعَانِيَ وَالأَحْكَامَ", "Tafsīrul-Qur'āni yuwaḍḍiḥul-ma'āniya wal-aḥkām", "Tafsir of the Quran clarifies meanings and rulings.", "Islamic", 4),

        // Everyday, Family, Food, Places, Numbers, Verbs & Adjectives
        ArabicDictionaryEntry("w_salam", "سَلَام", "سلام", "Salām", "Peace, safety & well-being", "Noun", "سَلَام", null, "س ل م", listOf("سَالِم (safe)", "إِسْلَام (Islam)"), "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ", "As-salāmu 'alaykum wa raḥmatullāh", "Peace and the mercy of Allah be upon you.", "Everyday", 4),
        ArabicDictionaryEntry("w_masjid", "مَسْجِد", "مسجد", "Masjid", "Mosque; place of prostration", "Noun", "مَسْجِد", "مَسَاجِد", "س ج د", listOf("سُجُود (prostration)"), "أَذْهَبُ إِلَى الْمَسْجِدِ لِصَلَاةِ الْجُمُعَةِ", "Adh-habu ilal-masjidi li-ṣalātil-jumu'ah", "I go to the mosque for Friday prayer.", "Places", 4),
        ArabicDictionaryEntry("w_bayt", "بَيْت", "بيت", "Bayt", "House; home", "Noun", "بَيْت", "بُيُوت", "ب ي ت", listOf("الْبَيْتُ الْحَرَامُ (Sacred House)"), "بَيْتِي هَادِئٌ وَنَظِيفٌ", "Baytī hādi'un wa naẓīf", "My house is peaceful and clean.", "Places", 4),
        ArabicDictionaryEntry("w_madrasah", "مَدْرَسَة", "مدرسة", "Madrasah", "School; place of study", "Noun", "مَدْرَسَة", "مَدَارِس", "د ر س", listOf("دَرْس (lesson)", "مُدَرِّس (teacher)"), "الْمَدْرَسَةُ قَرِيبَةٌ مِنَ الْبَيْتِ", "Al-madrasatu qarībatun minal-bayt", "The school is close to the house.", "Places", 4),
        ArabicDictionaryEntry("w_kitab", "كِتَاب", "كتاب", "Kitāb", "Book", "Noun", "كِتَاب", "كُتُب", "ك ت ب", listOf("كَاتِب (writer)", "مَكْتَبَة (library)"), "هَذَا كِتَابٌ نَافِعٌ جِدًّا", "Hādhā kitābun nāfi'un jiddan", "This is a very beneficial book.", "Food & Objects", 4),
        ArabicDictionaryEntry("w_qalam", "قَلَم", "قلم", "Qalam", "Pen", "Noun", "قَلَم", "أَقْلَام", "ق ل م", listOf("مَقْلَمَة (pencil case)"), "أَكْتُبُ الدَّرْسَ بِالْقَلَمِ", "Aktubud-darsa bil-qalam", "I write the lesson with a pen.", "Food & Objects", 4),
        ArabicDictionaryEntry("w_maa", "مَاء", "ماء", "Mā'", "Water", "Noun", "مَاء", "مِيَاه", "م و ه", listOf("مَائِيّ (aquatic)"), "الْمَاءُ نِعْمَةٌ عَظِيمَةٌ مِنَ اللَّهِ", "Al-mā'u ni'matun 'aẓīmatun minallāh", "Water is a great blessing from Allah.", "Food & Objects", 4),
        ArabicDictionaryEntry("w_khubz", "خُبْز", "خبز", "Khubz", "Bread", "Noun", "خُبْز", null, "خ ب ز", listOf("خَبَّاز (baker)"), "أَشْكُرُ اللَّهَ عَلَى الْخُبْزِ وَالطَّعَامِ", "Ashkurullāha 'alal-khubzi waṭ-ṭa'ām", "I thank Allah for bread and food.", "Food & Objects", 4),
        ArabicDictionaryEntry("w_ab", "أَب", "اب", "Ab", "Father", "Noun", "أَب", "آبَاء", "أ ب و", listOf("وَالِد (father)"), "أَحْتَرِمُ أَبِي وَأَدْعُو لَهُ", "Aḥtarimu abī wa ad'ū lah", "I respect my father and pray for him.", "Family", 4),
        ArabicDictionaryEntry("w_umm", "أُمّ", "ام", "Umm", "Mother", "Noun", "أُمّ", "أُمَّهَات", "أ م م", listOf("وَالِدَة (mother)"), "أُمِّي أَحَقُّ النَّاسِ بِحُسْنِ صُحْبَتِي", "Ummī aḥaqqun-nāsi bi-ḥusni ṣuḥbatī", "My mother is most deserving of my kind companionship.", "Family", 4),
        ArabicDictionaryEntry("w_akh", "أَخ", "اخ", "Akh", "Brother", "Noun", "أَخ", "إِخْوَة", "أ خ و", listOf("أُخُوَّة (brotherhood)"), "الْمُؤْمِنُ أَخُو الْمُؤْمِنِ", "Al-mu'minu akhul-mu'min", "A believer is the brother of a believer.", "Family", 4),
        ArabicDictionaryEntry("w_ukht", "أُخْت", "اخت", "Ukht", "Sister", "Noun", "أُخْت", "أَخَوَات", "أ خ و", listOf("أُخْتِي (my sister)"), "أُخْتِي تَقْرَأُ الْقُرْآنَ كُلَّ يَوْمٍ", "Ukhtī taqra'ul-Qur'āna kulla yawm", "My sister reads the Quran every day.", "Family", 4),
        ArabicDictionaryEntry("w_yawm", "يَوْم", "يوم", "Yawm", "Day", "Noun", "يَوْم", "أَيَّام", "ي و م", listOf("الْيَوْم (today)", "يَوْمِيًّا (daily)"), "الْيَوْمُ جَمِيلٌ وَمُبَارَكٌ", "Al-yawmu jamīlun wa mubārak", "Today is beautiful and blessed.", "Numbers & Time", 4),
        ArabicDictionaryEntry("w_sabah", "صَبَاح", "صباح", "Ṣabāḥ", "Morning", "Noun", "صَبَاح", null, "ص ب ح", listOf("صُبْح (dawn)"), "أَبْدَأُ الصَّبَاحَ بِذِكْرِ اللَّهِ", "Abda'uṣ-ṣabāḥa bi-dhikrillāh", "I begin the morning with remembrance of Allah.", "Numbers & Time", 4),
        ArabicDictionaryEntry("w_layl", "لَيْل", "ليل", "Layl", "Night", "Noun", "لَيْل", "لَيَالٍ", "ل ي ل", listOf("لَيْلَة (one night)"), "قِيَامُ اللَّيْلِ نُورٌ لِلْقَلْبِ", "Qiyāmul-layli nūrun lil-qalb", "Standing in night prayer is light for the heart.", "Numbers & Time", 4),
        ArabicDictionaryEntry("w_qaraa", "قَرَأَ", "قرا", "Qara'a", "To read / recite (past); يَقْرَأُ (present)", "Verb", null, null, "ق ر أ", listOf("قُرْآن (Quran)", "قَارِئ (reader)"), "قَرَأَ الطَّالِبُ الدَّرْسَ بِفَهْمٍ", "Qara'aṭ-ṭālibud-darsa bi-fahm", "The student read the lesson with understanding.", "Verbs", 4),
        ArabicDictionaryEntry("w_kataba", "كَتَبَ", "كتب", "Kataba", "To write (past); يَكْتُبُ (present)", "Verb", null, null, "ك ت ب", listOf("كِتَاب (book)", "مَكْتُوب (written)"), "كَتَبْتُ مُلَاحَظَاتٍ مُفِيدَةً", "Katabtu mulāḥaẓātin mufīdah", "I wrote helpful notes.", "Verbs", 4),
        ArabicDictionaryEntry("w_dhahaba", "ذَهَبَ", "ذهب", "Dhahaba", "To go (past); يَذْهَبُ (present)", "Verb", null, null, "ذ ه ب", listOf("ذَهَاب (going)"), "ذَهَبْنَا إِلَى الْمَسْجِدِ مَعًا", "Dhahabnā ilal-masjidi ma'an", "We went to the mosque together.", "Verbs", 4),
        ArabicDictionaryEntry("w_fahima", "فَهِمَ", "فهم", "Fahima", "To understand (past); يَفْهَمُ (present)", "Verb", null, null, "ف ه م", listOf("فَهْم (understanding)"), "فَهِمْتُ الدَّرْسَ جَيِّدًا", "Fahimtud-darsa jayyidan", "I understood the lesson well.", "Verbs", 4),
        ArabicDictionaryEntry("w_jamil", "جَمِيل", "جميل", "Jamīl", "Beautiful; graceful", "Adjective", "جَمِيل", "جَمِيلُون", "ج م ل", listOf("جَمَال (beauty)"), "إِنَّ اللَّهَ جَمِيلٌ يُحِبُّ الْجَمَالَ", "Innallāha jamīlun yuḥibbul-jamāl", "Indeed, Allah is Beautiful and loves beauty.", "Adjectives", 4),
        ArabicDictionaryEntry("w_kabir", "كَبِير", "كبير", "Kabīr", "Great; big; elder", "Adjective", "كَبِير", "كِبَار", "ك ب ر", listOf("أَكْبَر (greater)", "كَبَّرَ (magnified)"), "اللَّهُ أَكْبَرُ مِنْ كُلِّ شَيْءٍ", "Allāhu akbaru min kulli shay'", "Allah is greater than everything.", "Adjectives", 4),
        ArabicDictionaryEntry("w_qalb", "قَلْب", "قلب", "Qalb", "Heart", "Noun", "قَلْب", "قُلُوب", "ق ل ب", listOf("قَلْبٌ سَلِيمٌ (sound heart)"), "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ", "Alā bi-dhikrillāhi taṭma'innul-qulūb", "Unquestionably, by the remembrance of Allah hearts find peace.", "Everyday", 4)
    )

    val dictionaryCategories: List<String> = listOf(
        "All", "Islamic", "Everyday", "Family", "Food & Objects", "Places", "Numbers & Time", "Verbs", "Adjectives"
    )

    fun findWordById(id: String): ArabicDictionaryEntry? = dictionary.firstOrNull { it.id == id }
}

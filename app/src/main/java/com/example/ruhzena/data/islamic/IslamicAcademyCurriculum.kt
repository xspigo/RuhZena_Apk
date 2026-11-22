package com.example.ruhzena.data.islamic

data class ModuleLessonPoint(
    val headingEn: String,
    val headingBn: String,
    val bodyEn: String,
    val bodyBn: String,
    val arabicSnippet: String = "",
    val arabicTransliteration: String = "",
    val sourceRef: String,
    val sourceUrl: String
)

data class ModuleQuizQuestion(
    val questionEn: String,
    val questionBn: String,
    val optionsEn: List<String>,
    val optionsBn: List<String>,
    val correctIndex: Int,
    val explanationEn: String,
    val explanationBn: String
)

data class GuidedLearningModule(
    val stepNumber: Int,
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val arabicTitle: String,
    val arabicTitleTransliteration: String = "",
    val durationMinutes: Int,
    val points: List<ModuleLessonPoint>,
    val quiz: List<ModuleQuizQuestion>,
    val relatedActionTag: String? = null // "PRAYER_GUIDE" or "ARABIC_STUDIO"
)

data class DetailedPrayerGuideStep(
    val id: String,
    val isWudu: Boolean,
    val stepNumber: Int,
    /** 0 = Qiyam (Standing), 1 = Ruku (Bowing), 2 = Sujud (Prostrating), 3 = Tashahhud/Sitting */
    val posturePanelIndex: Int,
    val titleEn: String,
    val titleBn: String,
    val whenToSayEn: String,
    val whenToSayBn: String,
    val arabicPhrase: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningBn: String,
    val postureCueEn: String,
    val postureCueBn: String,
    val rulingBadge: String,
    val sourceRef: String,
    val sourceUrl: String
)

data class NarratedIslamicStory(
    val id: String,
    val categoryEn: String,
    val categoryBn: String,
    val titleEn: String,
    val titleBn: String,
    val arabicName: String,
    val arabicNameTransliteration: String = "",
    val eraOrder: Int = 1,
    val eraLabelEn: String = "",
    val eraLabelBn: String = "",
    val storyEn: String,
    val storyBn: String,
    val lessonEn: String,
    val lessonBn: String,
    val sourceRef: String,
    val sourceUrl: String
)

object IslamicAcademyCurriculum {

    val guidedModules: List<GuidedLearningModule> = listOf(
        GuidedLearningModule(
            stepNumber = 1,
            id = "mod_1_tawhid",
            titleEn = "Knowing Allah & The Six Articles of Faith",
            titleBn = "আল্লাহর পরিচয় ও ঈমানের ৬টি ভিত্তি",
            subtitleEn = "Start here: Tawhid, Allah's mercy, and the core beliefs of a believer.",
            subtitleBn = "এখান থেকে শুরু: তাওহীদ, আল্লাহর দয়া ও ঈমানের মূল বিশ্বাস।",
            arabicTitle = "التوحيد والإيمان",
            durationMinutes = 5,
            points = listOf(
                ModuleLessonPoint(
                    headingEn = "1. Absolute Oneness of Allah (Tawhid)",
                    headingBn = "১. আল্লাহর একত্ববাদ (তাওহীদ)",
                    bodyEn = "Islam begins with knowing that Allah is One—without partner, rival, or equal. He alone creates, sustains, hears every whisper of your heart, and deserves all worship.",
                    bodyBn = "ইসলামের সূচনা হলো এই বিশ্বাসে যে আল্লাহ এক ও অদ্বিতীয়। তাঁর কোনো শরিক নেই। তিনিই একমাত্র সৃষ্টিকর্তা, রিজিকদাতা এবং কেবল তিনিই ইবাদতের যোগ্য।",
                    arabicSnippet = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ",
                    sourceRef = "Quran 112:1–4",
                    sourceUrl = "https://quran.com/112"
                ),
                ModuleLessonPoint(
                    headingEn = "2. The Six Articles of Faith (Arkan al-Iman)",
                    headingBn = "২. ঈমানের ৬টি রুকন",
                    bodyEn = "True faith rests on six pillars: believing in Allah, His Angels, His Revealed Books (culminating in the preserved Quran), His Messengers (from Adam to Muhammad ﷺ), the Last Day, and Divine Decree (Al-Qadr) with both effort and trust.",
                    bodyBn = "ঈমানের ছয়টি স্তম্ভ হলো: আল্লাহ, ফেরেশতাগণ, আসমানী কিতাবসমূহ, নবী-রাসূলগণ, আখিরাত এবং তাকদীরের ভালো-মন্দের প্রতি দৃঢ় বিশ্বাস।",
                    sourceRef = "Sahih Muslim 8a",
                    sourceUrl = "https://sunnah.com/muslim:8a"
                ),
                ModuleLessonPoint(
                    headingEn = "3. Direct Relationship Without Middlemen",
                    headingBn = "৩. আল্লাহর সাথে সরাসরি সম্পর্ক",
                    bodyEn = "You never need an intermediary to speak to Allah. Whenever you turn to Him sincerely—in any language, day or night—He is nearer than your jugular vein and answers.",
                    bodyBn = "আল্লাহকে ডাকার জন্য কোনো মাধ্যমের প্রয়োজন নেই। দিন বা রাতের যেকোনো মুহূর্তে আন্তরিকভাবে ডাকলে তিনি সরাসরি শোনেন ও সাড়া দেন।",
                    arabicSnippet = "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ",
                    sourceRef = "Quran 2:186",
                    sourceUrl = "https://quran.com/2/186"
                )
            ),
            quiz = listOf(
                ModuleQuizQuestion(
                    questionEn = "What does Tawhid mean in Islam?",
                    questionBn = "ইসলামে তাওহীদ অর্থ কী?",
                    optionsEn = listOf(
                        "Affirming the absolute Oneness of Allah in Lordship and Worship",
                        "Praying only on Fridays",
                        "Memorizing the entire Arabic dictionary"
                    ),
                    optionsBn = listOf(
                        "সৃষ্টি ও ইবাদতে আল্লাহর একত্ববাদ স্বীকার করা",
                        "শুধুমাত্র শুক্রবারে নামাজ পড়া",
                        "সম্পূর্ণ আরবি অভিধান মুখস্থ করা"
                    ),
                    correctIndex = 0,
                    explanationEn = "Tawhid is the foundation of Islam: Allah alone is Creator and worthy of worship (Quran 112:1–4).",
                    explanationBn = "তাওহীদ ইসলামের মূল ভিত্তি—আল্লাহ এক ও একমাত্র ইবাদতের যোগ্য।"
                ),
                ModuleQuizQuestion(
                    questionEn = "How many Articles of Faith (Iman) did the Prophet ﷺ teach in Hadith Jibril?",
                    questionBn = "হাদিসে জিবরীলে ঈমানের কয়টি রুকনের কথা বলা হয়েছে?",
                    optionsEn = listOf("Four", "Six", "Ten"),
                    optionsBn = listOf("৪টি", "৬টি", "১০টি"),
                    correctIndex = 1,
                    explanationEn = "There are six articles: Allah, Angels, Books, Messengers, the Last Day, and Al-Qadr (Sahih Muslim 8a).",
                    explanationBn = "ঈমানের রুকন ৬টি (সহীহ মুসলিম ৮a)।"
                ),
                ModuleQuizQuestion(
                    questionEn = "According to Quran 2:186, what do you need in order to call upon Allah?",
                    questionBn = "কুরআন ২:১৮৬ অনুযায়ী আল্লাহকে ডাকার জন্য কী প্রয়োজন?",
                    optionsEn = listOf(
                        "A human intermediary to pass your message",
                        "Sincere direct Dua — Allah is near and responds directly",
                        "Waiting until a specific month of the year"
                    ),
                    optionsBn = listOf(
                        "অন্য কোনো মানুষের মাধ্যম",
                        "আন্তরিকভাবে সরাসরি দুআ করা — আল্লাহ অত্যন্ত নিকটবর্তী",
                        "বছরের নির্দিষ্ট মাসের অপেক্ষা করা"
                    ),
                    correctIndex = 1,
                    explanationEn = "Allah states 'Indeed I am near; I respond to the call of the supplicant when they call upon Me.'",
                    explanationBn = "আল্লাহ বলেছেন: 'নিশ্চয়ই আমি নিকটবর্তী; আহ্বানকারী যখন আমাকে ডাকে, আমি তার ডাকে সাড়া দিই।'"
                )
            )
        ),

        GuidedLearningModule(
            stepNumber = 2,
            id = "mod_2_pillars",
            titleEn = "The Five Pillars & Daily Muslim Rhythm",
            titleBn = "ইসলামের ৫টি স্তম্ভ ও দৈনন্দিন জীবনধারা",
            subtitleEn = "How belief becomes calm daily action: Shahadah, Salah, Zakah, Sawm & Hajj.",
            subtitleBn = "বিশ্বাস কীভাবে দৈনন্দিন আমলে রূপ নেয়: শাহাদাহ, সালাত, যাকাত, সিয়াম ও হজ।",
            arabicTitle = "أركان الإسلام الخمسة",
            durationMinutes = 5,
            points = listOf(
                ModuleLessonPoint(
                    headingEn = "1. Shahadah & The Five Daily Prayers",
                    headingBn = "১. শাহাদাহ ও পাঁচ ওয়াক্ত সালাত",
                    bodyEn = "Shahadah testifies that none deserves worship except Allah and Muhammad ﷺ is His Messenger. Salah anchors the day five times—Fajr, Dhuhr, Asr, Maghrib, and Isha—bringing peace to the heart.",
                    bodyBn = "শাহাদাহ ঈমানের ঘোষণা, আর ফজর, যোহর, আসর, মাগরিব ও এশা—এই পাঁচ ওয়াক্ত সালাত প্রতিদিন হৃদয়কে আল্লাহর সাথে যুক্ত রাখে।",
                    arabicSnippet = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا رَسُولُ اللَّهِ",
                    sourceRef = "Sahih al-Bukhari 8",
                    sourceUrl = "https://sunnah.com/bukhari:8"
                ),
                ModuleLessonPoint(
                    headingEn = "2. Zakah (Purifying Wealth) & Sawm (Fasting)",
                    headingBn = "২. যাকাত ও রমজানের সিয়াম",
                    bodyEn = "Zakah gives 2.5% of qualifying annual savings above Nisab to lift the poor and purify wealth. Sawm in Ramadan trains self-control, gratitude, and empathy from dawn to sunset.",
                    bodyBn = "নিসাব পরিমাণ সঞ্চিত সম্পদের ২.৫% যাকাত আদায় সম্পদকে পবিত্র করে। আর রমজানের রোজা তাকওয়া, আত্মনিয়ন্ত্রণ ও সহমর্মিতা শেখায়।",
                    sourceRef = "Quran 2:183 • 9:103",
                    sourceUrl = "https://quran.com/2/183"
                ),
                ModuleLessonPoint(
                    headingEn = "3. Hajj (Pilgrimage Once in a Lifetime)",
                    headingBn = "৩. সামর্থ্যবানদের জন্য জীবনে একবার হজ",
                    bodyEn = "Required only once in a lifetime for those who are physically and financially able, uniting believers of every race in humility before Allah in Makkah.",
                    bodyBn = "শারীরিক ও আর্থিকভাবে সামর্থ্যবানদের জন্য জীবনে একবার মক্কায় হজ আদায় ফরজ—যা বিশ্ব মুসলিমের সাম্য ও বিনয়ের প্রতীক।",
                    sourceRef = "Quran 3:97",
                    sourceUrl = "https://quran.com/3/97"
                )
            ),
            quiz = listOf(
                ModuleQuizQuestion(
                    questionEn = "Which pillar anchors a Muslim's connection with Allah five times every day?",
                    questionBn = "কোন স্তম্ভটি প্রতিদিন পাঁচবার মুসলিমকে আল্লাহর সাথে যুক্ত রাখে?",
                    optionsEn = listOf("Salah (Five Daily Prayers)", "Hajj", "Zakah"),
                    optionsBn = listOf("সালাত (পাঁচ ওয়াক্ত নামাজ)", "হজ", "যাকাত"),
                    correctIndex = 0,
                    explanationEn = "Salah (Fajr, Dhuhr, Asr, Maghrib, Isha) is the daily pillar of worship.",
                    explanationBn = "পাঁচ ওয়াক্ত সালাত প্রতিদিনের ফরজ ইবাদত।"
                ),
                ModuleQuizQuestion(
                    questionEn = "What is the standard annual Zakah rate on qualifying savings above Nisab?",
                    questionBn = "নিসাব পরিমাণ বার্ষিক সঞ্চয়ের ওপর যাকাতের হার কত?",
                    optionsEn = listOf("10%", "2.5%", "25%"),
                    optionsBn = listOf("১০%", "২.৫%", "২৫%"),
                    correctIndex = 1,
                    explanationEn = "Zakah on qualifying cash/gold/savings held for one lunar year is 2.5%.",
                    explanationBn = "সঞ্চিত নিসাব সম্পদের ওপর বার্ষিক ২.৫% যাকাত ফরজ।"
                ),
                ModuleQuizQuestion(
                    questionEn = "Who is required to perform Hajj?",
                    questionBn = "হজ কার ওপর ফরজ?",
                    optionsEn = listOf(
                        "Everyone every year regardless of health or money",
                        "Once in a lifetime for those physically and financially able",
                        "Only scholars"
                    ),
                    optionsBn = listOf(
                        "সামর্থ্য থাকুক বা না থাকুক প্রতি বছর সবার ওপর",
                        "শারীরিক ও আর্থিকভাবে সামর্থ্যবানদের ওপর জীবনে একবার",
                        "শুধুমাত্র আলেমদের ওপর"
                    ),
                    correctIndex = 1,
                    explanationEn = "Quran 3:97 specifies Hajj is upon whoever is able to find a way.",
                    explanationBn = "কুরআন ৩:৯৭ অনুযায়ী সামর্থ্যবানদের জন্য জীবনে একবার হজ ফরজ।"
                )
            )
        ),

        GuidedLearningModule(
            stepNumber = 3,
            id = "mod_3_wudu",
            titleEn = "Purification: Step-by-Step Wudu & Ghusl",
            titleBn = "পবিত্রতা: ধাপে ধাপে অজু ও ফরজ গোসল",
            subtitleEn = "How to purify cleanly before prayer, what breaks Wudu, and exact Duas.",
            subtitleBn = "নামাজের আগে সঠিকভাবে অজু করার নিয়ম, অজু ভঙ্গের কারণ ও দুআ।",
            arabicTitle = "الطهارة والوضوء",
            durationMinutes = 6,
            relatedActionTag = "PRAYER_GUIDE",
            points = listOf(
                ModuleLessonPoint(
                    headingEn = "1. The 4 Obligatory (Fard) Parts of Wudu",
                    headingBn = "১. অজুর ৪টি ফরজ কাজ",
                    bodyEn = "Quran 5:6 defines the four obligatory parts: (1) washing the entire face, (2) washing both arms including the elbows, (3) wiping the head with wet hands, and (4) washing both feet including the ankles.",
                    bodyBn = "কুরআন ৫:৬ অনুযায়ী অজুর ৪টি ফরজ: ১) সম্পূর্ণ মুখ ধোয়া, ২) কনুইসহ দুই হাত ধোয়া, ৩) ভেজা হাতে মাথা মাসাহ করা, ৪) টাখনুসহ দুই পা ধোয়া।",
                    arabicSnippet = "فَاغْسِلُوا وُجُوهَكُمْ وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ",
                    sourceRef = "Quran 5:6",
                    sourceUrl = "https://quran.com/5/6"
                ),
                ModuleLessonPoint(
                    headingEn = "2. Complete Prophetic Sequence & Conservation of Water",
                    headingBn = "২. সুন্নাহ পদ্ধতি ও পানির অপচয় রোধ",
                    bodyEn = "Intention in the heart → Say Bismillah → Wash hands 3× → Rinse mouth 3× & nose 3× → Wash face 3× → Wash right then left forearm to elbow 3× → Wipe head & ears once → Wash right then left foot to ankle 3× → Recite the Shahadah Dua. Never waste water.",
                    bodyBn = "নিয়ত → বিসমিল্লাহ → হাত ধোয়া ৩× → কুলি ও নাক ৩× → মুখ ৩× → কনুইসহ হাত ৩× → মাথা ও কান মাসাহ ১× → টাখনুসহ পা ৩× → শাহাদাত দুআ। পানি অপচয় করবেন না।",
                    sourceRef = "Sahih al-Bukhari 159 • Muslim 234",
                    sourceUrl = "https://sunnah.com/muslim:234"
                ),
                ModuleLessonPoint(
                    headingEn = "3. What Breaks Wudu & When Ghusl Is Needed",
                    headingBn = "৩. অজু ভঙ্গের কারণ ও ফরজ গোসল",
                    bodyEn = "Wudu is broken by using the restroom, passing gas, or deep sleep. Ghusl (full body wash reaching hair roots and all skin) is required after major ritual impurity or end of menstruation.",
                    bodyBn = "পায়খানা-প্রস্রাব, বায়ু নির্গত হওয়া বা গভীর ঘুমে অজু ভেঙে যায়। আর জানাবাত বা হায়েয শেষে পুরো শরীর ধুয়ে ফরজ গোসল করতে হয়।",
                    sourceRef = "Sahih al-Bukhari 248",
                    sourceUrl = "https://sunnah.com/bukhari:248"
                )
            ),
            quiz = listOf(
                ModuleQuizQuestion(
                    questionEn = "Which of these is one of the 4 Fard (obligatory) parts of Wudu in Quran 5:6?",
                    questionBn = "কুরআন ৫:৬ অনুযায়ী নিচের কোনটি অজুর ফরজ অংশ?",
                    optionsEn = listOf(
                        "Washing both arms up to and including the elbows",
                        "Using warm scented soap",
                        "Washing the back of the neck three times"
                    ),
                    optionsBn = listOf(
                        "কনুইসহ উভয় হাত ধোয়া",
                        "সুগন্ধি সাবান ব্যবহার করা",
                        "ঘাড় তিনবার ধোয়া"
                    ),
                    correctIndex = 0,
                    explanationEn = "Washing the face, arms including elbows, wiping the head, and washing feet including ankles are the 4 Fard acts.",
                    explanationBn = "মুখ, কনুইসহ হাত, মাথা মাসাহ ও টাখনুসহ পা ধোয়া অজুর ৪টি ফরজ।"
                ),
                ModuleQuizQuestion(
                    questionEn = "How many times do you wipe the head during Wudu?",
                    questionBn = "অজুতে মাথা কয়বার মাসাহ করতে হয়?",
                    optionsEn = listOf("Once", "Five times", "Seven times"),
                    optionsBn = listOf("১ বার", "৫ বার", "৭ বার"),
                    correctIndex = 0,
                    explanationEn = "The Prophet ﷺ wiped his head once from front to back and back to front (Bukhari 185).",
                    explanationBn = "নবীজি ﷺ মাথা একবার মাসাহ করেছেন।"
                ),
                ModuleQuizQuestion(
                    questionEn = "What should you say right after completing Wudu?",
                    questionBn = "অজু শেষ করে কোন দুআ পাঠ করা সুন্নাহ?",
                    optionsEn = listOf(
                        "Ashhadu an la ilaha illallah... (Shahadah Dua)",
                        "Nothing at all",
                        "Surah Al-Baqarah in full"
                    ),
                    optionsBn = listOf(
                        "আশহাদু আল্লা ইলাহা ইল্লাল্লাহ... (কালিমা শাহাদাত দুআ)",
                        "কিছুই না",
                        "সম্পূর্ণ সূরা বাকারা"
                    ),
                    correctIndex = 0,
                    explanationEn = "Sahih Muslim 234 narrates that reciting the Shahadah after Wudu opens all eight gates of Paradise.",
                    explanationBn = "সহীহ মুসলিম ২৩৪ অনুযায়ী অজুর পর শাহাদাত পাঠের অসাধারণ ফজিলত রয়েছে।"
                )
            )
        ),

        GuidedLearningModule(
            stepNumber = 4,
            id = "mod_4_salah",
            titleEn = "How to Pray Salah & When to Say What",
            titleBn = "সালাত আদায়ের নিয়ম ও কখন কী বলবেন",
            subtitleEn = "Master every posture (Qiyam, Ruku, Sujud, Tashahhud) with exact timing cues.",
            subtitleBn = "কিয়াম, রুকু, সিজদা ও বৈঠকের প্রতিটি ধাপে কখন কী পড়বেন তা শিখুন।",
            arabicTitle = "صفة الصلاة",
            durationMinutes = 7,
            relatedActionTag = "PRAYER_GUIDE",
            points = listOf(
                ModuleLessonPoint(
                    headingEn = "1. Entering Salah & Standing (Qiyam)",
                    headingBn = "১. তাকবীরে তাহরীমা ও কিয়াম (দাঁড়ানো)",
                    bodyEn = "Face Qibla, intend the prayer in your heart, raise hands saying 'Allahu Akbar', fold hands calmly, recite opening Dua (Sana), Surah Al-Fatihah, and a short Surah.",
                    bodyBn = "কিবলামুখী হয়ে নিয়ত করুন, 'আল্লাহু আকবার' বলে হাত বেঁধে ছানা, সূরা ফাতিহা এবং অন্য একটি সূরা পাঠ করুন।",
                    arabicSnippet = "اللَّهُ أَكْبَرُ • الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                    sourceRef = "Sahih al-Bukhari 757",
                    sourceUrl = "https://sunnah.com/bukhari:757"
                ),
                ModuleLessonPoint(
                    headingEn = "2. Bowing (Ruku) → Standing → Two Prostrations (Sujud)",
                    headingBn = "২. রুকু, কাওমা এবং দুই সিজদা",
                    bodyEn = "Say 'Allahu Akbar' into Ruku (flat back, hands on knees) and say 'Subhana Rabbiyal-Azim' 3×. Rise saying 'Sami'Allahu liman hamidah, Rabbana wa lakal-hamd'. Prostrate on 7 points saying 'Subhana Rabbiyal-A'la' 3×, sit briefly saying 'Rabbighfir li', then do the second Sujud.",
                    bodyBn = "রুকুতে ৩ বার 'সুবহানা রাব্বিয়াল আযীম', উঠে 'সামিআল্লাহু লিমান হামিদাহ—রাব্বানা ওয়া লাকাল হামদ', সিজদায় ৩ বার 'সুবহানা রাব্বিয়াল আ'লা' এবং দুই সিজদার মাঝে 'রাব্বিগফির লী' বলুন।",
                    arabicSnippet = "سُبْحَانَ رَبِّيَ الْعَظِيمِ • سُبْحَانَ رَبِّيَ الْأَعْلَى",
                    sourceRef = "Sahih Muslim 772 • Bukhari 812",
                    sourceUrl = "https://sunnah.com/bukhari:812"
                ),
                ModuleLessonPoint(
                    headingEn = "3. Sitting (Tashahhud), Durood & Closing Salam (Taslim)",
                    headingBn = "৩. বৈঠক (তাশাহহুদ), দরুদ ও সালাম",
                    bodyEn = "In the final sitting, recite At-Tahiyyat, Durood Ibrahim, and a personal Dua, then conclude by turning right and left saying 'Assalamu Alaikum wa Rahmatullah'. Tip: Open the 'Pray' tab for full photorealistic posture portraits & audio!",
                    bodyBn = "শেষ বৈঠকে তাশাহহুদ, দরুদে ইব্রাহিম ও দুআ পড়ে ডান ও বাম কাঁধে 'আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ' বলে সালাত শেষ করুন।",
                    arabicSnippet = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
                    sourceRef = "Sahih al-Bukhari 831",
                    sourceUrl = "https://sunnah.com/bukhari:831"
                )
            ),
            quiz = listOf(
                ModuleQuizQuestion(
                    questionEn = "What do you say while bowing in Ruku?",
                    questionBn = "রুকু অবস্থায় কী বলতে হয়?",
                    optionsEn = listOf(
                        "Subhana Rabbiyal-Azim (Glory be to my Lord, the Most Great)",
                        "Subhana Rabbiyal-A'la",
                        "Assalamu Alaikum wa Rahmatullah"
                    ),
                    optionsBn = listOf(
                        "সুবহানা রাব্বিয়াল আযীম",
                        "সুবহানা রাব্বিয়াল আ'লা",
                        "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ"
                    ),
                    correctIndex = 0,
                    explanationEn = "In Ruku we say 'Subhana Rabbiyal-Azim' (3×); 'Subhana Rabbiyal-A'la' is said in Sujud.",
                    explanationBn = "রুকুতে 'সুবহানা রাব্বিয়াল আযীম' এবং সিজদায় 'সুবহানা রাব্বিয়াল আ'লা' পড়তে হয়।"
                ),
                ModuleQuizQuestion(
                    questionEn = "When do you say 'Sami'Allahu liman hamidah'?",
                    questionBn = "'সামিআল্লাহু লিমান হামিদাহ' কখন বলতে হয়?",
                    optionsEn = listOf(
                        "When entering the first Sujud",
                        "When rising upright from Ruku (bowing)",
                        "When ending the prayer"
                    ),
                    optionsBn = listOf(
                        "প্রথম সিজদায় যাওয়ার সময়",
                        "রুকু থেকে সোজা হয়ে দাঁড়ানোর সময়",
                        "নামাজ শেষ করার সময়"
                    ),
                    correctIndex = 1,
                    explanationEn = "As you rise from Ruku you say 'Sami'Allahu liman hamidah', and once upright say 'Rabbana wa lakal-hamd'.",
                    explanationBn = "রুকু থেকে উঠতে উঠতে 'সামিআল্লাহু লিমান হামিদাহ' এবং সোজা হয়ে 'রাব্বানা ওয়া লাকাল হামদ' বলতে হয়।"
                ),
                ModuleQuizQuestion(
                    questionEn = "How many body parts touch the ground during Sujud (prostration)?",
                    questionBn = "সিজদায় শরীরের কয়টি অঙ্গ জমিনে স্পর্শ করে?",
                    optionsEn = listOf("3 parts", "7 parts (forehead+nose, 2 palms, 2 knees, toes of 2 feet)", "Only the forehead"),
                    optionsBn = listOf("৩টি অঙ্গ", "৭টি অঙ্গ (কপাল-নাক, ২ হাত, ২ হাঁটু ও ২ পায়ের আঙুল)", "শুধু কপাল"),
                    correctIndex = 1,
                    explanationEn = "Sahih al-Bukhari 812 teaches prostrating on seven bones: forehead/nose, both hands, both knees, and the toes of both feet.",
                    explanationBn = "সহীহ বুখারী ৮১২ অনুযায়ী ৭টি অঙ্গের ওপর সিজদা করা সুন্নাহ।"
                )
            )
        ),

        GuidedLearningModule(
            stepNumber = 5,
            id = "mod_5_quran",
            titleEn = "Surah Al-Fatihah & Reading the Noble Quran",
            titleBn = "সূরা ফাতিহা ও পবিত্র কুরআন তিলাওয়াতের ভিত্তি",
            subtitleEn = "Understand the Opening Chapter recited in every rak'ah and start Arabic letters.",
            subtitleBn = "প্রতি রাকাতে পঠিত সূরা ফাতিহার অর্থ এবং আরবি হরফ শেখার সূচনা।",
            arabicTitle = "سورة الفاتحة والقرآن",
            durationMinutes = 5,
            relatedActionTag = "ARABIC_STUDIO",
            points = listOf(
                ModuleLessonPoint(
                    headingEn = "1. Surah Al-Fatihah — A Conversation With Allah",
                    headingBn = "১. সূরা ফাতিহা — আল্লাহর সাথে সরাসরি কথোপকথন",
                    bodyEn = "In Hadith Qudsi (Sahih Muslim 395), Allah responds to every verse as you recite Al-Fatihah calmly—praising Him, acknowledging His mercy, asking solely for His help, and begging for the Straight Path.",
                    bodyBn = "হাদিসে কুদসী (মুসলিম ৩৯৫) অনুযায়ী বান্দা যখন শান্তভাবে সূরা ফাতিহার প্রতিটি আয়াত পড়ে, আল্লাহ প্রতিটি আয়াতের জবাব দেন।",
                    arabicSnippet = "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                    sourceRef = "Quran 1:1–7 • Sahih Muslim 395",
                    sourceUrl = "https://quran.com/1"
                ),
                ModuleLessonPoint(
                    headingEn = "2. Double Reward for Struggling Learners",
                    headingBn = "২. নতুন শিক্ষার্থী ও কষ্ট করে পড়ার দ্বিগুণ সওয়াব",
                    bodyEn = "Never feel embarrassed if your Arabic reading is slow. The Prophet ﷺ promised that the one who recites the Quran with difficulty and stumbles receives a DOUBLE reward.",
                    bodyBn = "আরবি পড়তে কষ্ট হলে হতাশ হবেন না। নবীজি ﷺ সুসংবাদ দিয়েছেন—যিনি কষ্ট করে থেমে থেমে কুরআন পড়েন, তাঁর জন্য দ্বিগুণ সওয়াব রয়েছে।",
                    sourceRef = "Sahih al-Bukhari 4937 • Muslim 798",
                    sourceUrl = "https://sunnah.com/muslim:798"
                )
            ),
            quiz = listOf(
                ModuleQuizQuestion(
                    questionEn = "Which Surah is recited in every single rak'ah of Salah?",
                    questionBn = "নামাজের প্রতিটি রাকাতে কোন সূরা পাঠ করতে হয়?",
                    optionsEn = listOf("Surah Al-Fatihah", "Surah Yasin", "Surah Al-Kahf"),
                    optionsBn = listOf("সূরা আল-ফাতিহা", "সূরা ইয়াসীন", "সূরা আল-কাহফ"),
                    correctIndex = 0,
                    explanationEn = "Surah Al-Fatihah is essential in every unit (rak'ah) of prayer.",
                    explanationBn = "প্রতি রাকাতে সূরা আল-ফাতিহা পাঠ করা আবশ্যক।"
                ),
                ModuleQuizQuestion(
                    questionEn = "What did the Prophet ﷺ promise to someone who struggles while learning to read the Quran?",
                    questionBn = "যিনি কষ্ট করে কুরআন পড়া শেখেন, তাঁর জন্য নবীজি ﷺ কী পুরস্কারের কথা বলেছেন?",
                    optionsEn = listOf("They must stop until fluent", "They receive a double reward", "No reward until memorized"),
                    optionsBn = listOf("সাবলীল না হওয়া পর্যন্ত পড়া বন্ধ রাখা", "তাঁর জন্য দ্বিগুণ সওয়াব রয়েছে", "মুখস্থ না হওয়া পর্যন্ত সওয়াব নেই"),
                    correctIndex = 1,
                    explanationEn = "Sahih Muslim 798 confirms a double reward—one for recitation and one for the sincere effort.",
                    explanationBn = "তিলাওয়াত এবং আন্তরিক চেষ্টার জন্য দ্বিগুণ সওয়াব (সহীহ মুসলিম ৭৯৮)।"
                ),
                ModuleQuizQuestion(
                    questionEn = "What is the central plea at the heart of Surah Al-Fatihah?",
                    questionBn = "সূরা ফাতিহার মূল প্রার্থনা কী?",
                    optionsEn = listOf("Guide us to the Straight Path", "Grant us worldly fame", "Give us endless wealth"),
                    optionsBn = listOf("আমাদের সরল সঠিক পথ দেখান", "দুনিয়ার খ্যাতি দিন", "অসীম সম্পদ দিন"),
                    correctIndex = 0,
                    explanationEn = "'Ihdinas-Siratal-Mustaqim' — Guide us to the Straight Path (Quran 1:6).",
                    explanationBn = "'ইহদিনাস সিরাতাল মুস্তাকীম' — আমাদের সরল পথ প্রদর্শন করুন।"
                )
            )
        ),

        GuidedLearningModule(
            stepNumber = 6,
            id = "mod_6_character",
            titleEn = "Daily Sunnah, Character & Adab",
            titleBn = "দৈনন্দিন সুন্নাহ, উত্তম চরিত্র ও আদব",
            subtitleEn = "Honoring parents, guarding speech, gratitude, and Prophetic mercy.",
            subtitleBn = "পিতা-মাতার সম্মান, জবানের সংযম, কৃতজ্ঞতা ও নববী আখলাক।",
            arabicTitle = "الأخلاق والآداب",
            durationMinutes = 5,
            points = listOf(
                ModuleLessonPoint(
                    headingEn = "1. Excellence of Character (Husn al-Khuluq)",
                    headingBn = "১. উত্তম চরিত্রের মর্যাদা",
                    bodyEn = "The Prophet ﷺ said: 'The heaviest thing placed on the believer's scale on the Day of Resurrection is good character.' Kindness, honesty, patience, and smiling are acts of worship.",
                    bodyBn = "নবীজি ﷺ বলেছেন: 'কিয়ামতের দিন মুমিনের পাল্লায় সবচেয়ে ভারী আমল হবে উত্তম চরিত্র।' সত্যবাদিতা, ধৈর্য, হাসিমুখে কথা বলা ও বিনয় ইবাদতের অংশ।",
                    sourceRef = "Jami' at-Tirmidhi 2002",
                    sourceUrl = "https://sunnah.com/tirmidhi:2002"
                ),
                ModuleLessonPoint(
                    headingEn = "2. Honoring Parents & Guarding the Tongue",
                    headingBn = "২. পিতা-মাতার প্রতি সদাচরণ ও জবানের হেফাজত",
                    bodyEn = "Speak to parents with gentleness and never utter even 'Uff' in frustration (Quran 17:23). Guard your tongue from backbiting, sarcasm, and spreading unverified rumors (Quran 49:12).",
                    bodyBn = "পিতা-মাতার সাথে নম্র আচরণ করুন এবং বিরক্ত হয়ে 'উফ' শব্দটিও বলবেন না। গীবত, বিদ্রূপ ও যাচাইহীন কথা বলা থেকে বিরত থাকুন।",
                    sourceRef = "Quran 17:23 • 49:12",
                    sourceUrl = "https://quran.com/17/23"
                )
            ),
            quiz = listOf(
                ModuleQuizQuestion(
                    questionEn = "What will be the heaviest deed on the believer's scale on the Day of Judgment?",
                    questionBn = "কিয়ামতের দিন মুমিনের আমলনামার পাল্লায় সবচেয়ে ভারী কোনটি হবে?",
                    optionsEn = listOf("Good character (Husn al-Khuluq)", "Expensive clothes", "Winning debates online"),
                    optionsBn = listOf("উত্তম চরিত্র (হুসনুল খুলুক)", "দামি পোশাক", "অনলাইনে তর্কে জেতা"),
                    correctIndex = 0,
                    explanationEn = "At-Tirmidhi 2002: Nothing is heavier on the scale than good character.",
                    explanationBn = "তিরমিযী ২০০২ অনুযায়ী উত্তম চরিত্র সবচেয়ে ভারী আমল।"
                ),
                ModuleQuizQuestion(
                    questionEn = "What does the Prophet ﷺ advise regarding speech (Bukhari 6018)?",
                    questionBn = "কথা বলার বিষয়ে নবীজি ﷺ কী উপদেশ দিয়েছেন (বুখারী ৬০১৮)?",
                    optionsEn = listOf("Speak good or remain silent", "Share every rumor quickly", "Mock others for laughs"),
                    optionsBn = listOf("ভালো কথা বলো অথবা নীরব থাকো", "সব গুজব দ্রুত ছড়িয়ে দাও", "হাসির জন্য অন্যকে উপহাস করো"),
                    correctIndex = 0,
                    explanationEn = "Whoever believes in Allah and the Last Day should speak good or remain silent.",
                    explanationBn = "যে আল্লাহ ও আখিরাতে ঈমান রাখে সে যেন ভালো কথা বলে অথবা চুপ থাকে।"
                ),
                ModuleQuizQuestion(
                    questionEn = "How does Quran 17:23 instruct believers to treat parents?",
                    questionBn = "কুরআন ১৭:২৩-এ পিতা-মাতার সাথে কেমন আচরণের নির্দেশ দেওয়া হয়েছে?",
                    optionsEn = listOf("Speak gently and never even say 'Uff'", "Only talk on holidays", "Ignore them when busy"),
                    optionsBn = listOf("নম্র ও সম্মানজনক কথা বলা এবং 'উফ' পর্যন্ত না বলা", "শুধু ছুটির দিনে কথা বলা", "ব্যস্ত থাকলে এড়িয়ে চলা"),
                    correctIndex = 0,
                    explanationEn = "Respecting parents is placed directly after worshipping Allah alone.",
                    explanationBn = "আল্লাহর ইবাদতের পরপরই পিতা-মাতার প্রতি সদাচরণের নির্দেশ এসেছে।"
                )
            )
        ),

        GuidedLearningModule(
            stepNumber = 7,
            id = "mod_7_halal",
            titleEn = "Halal, Haram & Sunnah vs. Bid'ah",
            titleBn = "হালাল-হারাম এবং সুন্নাহ বনাম বিদ'আত",
            subtitleEn = "Practical ethics for food, earnings, contracts, and authentic worship.",
            subtitleBn = "খাদ্য, হালাল উপার্জন, লেনদেন এবং সহীহ ইবাদতের মানদণ্ড।",
            arabicTitle = "الحلال والحرام والسنة",
            durationMinutes = 5,
            points = listOf(
                ModuleLessonPoint(
                    headingEn = "1. Halal & Tayyib Sustenance",
                    headingBn = "১. হালাল ও পবিত্র (তাইয়্যিব) রিজিক",
                    bodyEn = "Eat what is lawful and wholesome, avoiding pork, alcohol, and intoxicants. Earn honestly without interest (Riba), fraud, or cheating—pure income brings barakah and answered Dua.",
                    bodyBn = "হালাল ও স্বাস্থ্যকর খাদ্য গ্রহণ করুন এবং মদ, মাদক ও হারাম মাংস বর্জন করুন। সুদ ও প্রতারণামুক্ত হালাল উপার্জন দুআ কবুলের শর্ত।",
                    sourceRef = "Quran 2:168 • 2:275 • Muslim 1015",
                    sourceUrl = "https://quran.com/2/168"
                ),
                ModuleLessonPoint(
                    headingEn = "2. Sunnah vs. Bid'ah & Respecting Valid Ikhtilaf",
                    headingBn = "২. সুন্নাহ বনাম বিদ'আত ও স্বীকৃত ফিকহী মতভেদ",
                    bodyEn = "Worldly tools (phones, cars, apps) are permissible unless harmful. Religious rituals require Quran & Sunnah proof. At the same time, recognized juristic differences among classical schools deserve respect, not division.",
                    bodyBn = "দুনিয়াবি প্রযুক্তি বিদ'আত নয়; বরং দলিলবিহীন নতুন ধর্মীয় ইবাদত উদ্ভাবন বিদ'আত। আর ফিকহী মাযহাবগুলোর স্বীকৃত মতভেদকে শ্রদ্ধার সাথে দেখতে হয়।",
                    sourceRef = "Sahih al-Bukhari 2697 • Quran 16:125",
                    sourceUrl = "https://sunnah.com/bukhari:2697"
                )
            ),
            quiz = listOf(
                ModuleQuizQuestion(
                    questionEn = "Are modern worldly tools like smartphones and educational apps considered Bid'ah?",
                    questionBn = "স্মার্টফোন বা শিক্ষামূলক অ্যাপের মতো দুনিয়াবি প্রযুক্তি কি বিদ'আত?",
                    optionsEn = listOf("Yes, all technology is forbidden", "No — Bid'ah applies to inventing ungrounded religious rituals", "Only on Mondays"),
                    optionsBn = listOf("হ্যাঁ, সব প্রযুক্তি নিষিদ্ধ", "না — দলিলবিহীন নতুন ধর্মীয় ইবাদত উদ্ভাবনই বিদ'আত", "শুধু সোমবারে"),
                    correctIndex = 1,
                    explanationEn = "Worldly innovations are permissible by default unless they cause harm or violate Islamic ethics.",
                    explanationBn = "উপকারী দুনিয়াবি প্রযুক্তি বৈধ; বিদ'আত হলো দ্বীনের মধ্যে দলিলবিহীন নতুন ইবাদত সংযোজন।"
                ),
                ModuleQuizQuestion(
                    questionEn = "What does 'Halalan Tayyiban' (Quran 2:168) encourage?",
                    questionBn = "কুরআন ২:১৬৮-এর 'হালালান তাইয়্যিবান' কী নির্দেশ করে?",
                    optionsEn = listOf("Lawful AND wholesome/clean nourishment", "Eating as much as possible", "Avoiding all fruit"),
                    optionsBn = listOf("বৈধ এবং স্বাস্থ্যকর ও পবিত্র খাদ্য গ্রহণ", "অতিরিক্ত ভোজন করা", "ফলমূল বর্জন করা"),
                    correctIndex = 0,
                    explanationEn = "Islam combines legality (Halal) with wholesomeness and moderation (Tayyib).",
                    explanationBn = "হালাল ও স্বাস্থ্যকর পরিমিত খাবার গ্রহণই ইসলামের নির্দেশনা।"
                ),
                ModuleQuizQuestion(
                    questionEn = "How should Muslims handle recognized scholarly differences (Ikhtilaf) among the four Sunni schools?",
                    questionBn = "স্বীকৃত ফিকহী মাযহাবগুলোর মতভেদের ক্ষেত্রে মুসলিমদের মনোভাব কেমন হওয়া উচিত?",
                    optionsEn = listOf("Hostility and insulting others", "Mutual respect and wisdom (Adab al-Khilaf)", "Ignoring prayer altogether"),
                    optionsBn = listOf("ঝগড়া ও অন্যকে অপমান করা", "পারস্পরিক শ্রদ্ধা ও প্রজ্ঞা (আদাবুল খিলাফ)", "নামাজ ছেড়ে দেওয়া"),
                    correctIndex = 1,
                    explanationEn = "Classical jurists differed on secondary details with deep evidence and remained united in brotherhood.",
                    explanationBn = "ইমামগণ দলিলের ভিত্তিতে মতভেদ করেছেন কিন্তু ভ্রাতৃত্ব ও শ্রদ্ধা অটুট রেখেছেন।"
                )
            )
        ),

        GuidedLearningModule(
            stepNumber = 8,
            id = "mod_8_history",
            titleEn = "Prophets, Companions & Living Heritage",
            titleBn = "নবী-রাসূল, সাহাবা ও ইসলামের ইতিহাস",
            subtitleEn = "Timeless courage from Seerah, Companions, and the Golden Age of knowledge.",
            subtitleBn = "সীরাত, সাহাবায়ে কেরাম এবং জ্ঞান-বিজ্ঞানের সোনালি অধ্যায়।",
            arabicTitle = "السيرة والتاريخ الإسلامي",
            durationMinutes = 6,
            points = listOf(
                ModuleLessonPoint(
                    headingEn = "1. Makkah to Madinah — Patience & Brotherhood",
                    headingBn = "১. মক্কা থেকে মদিনা — ধৈর্য ও ভ্রাতৃত্ব",
                    bodyEn = "From the first revelation 'Iqra' (Read!) in Cave Hira through 13 years of resilience in Makkah to the Charter of Madinah, the Prophet ﷺ transformed society with mercy, justice, and literacy.",
                    bodyBn = "হেরা গুহায় 'ইকরা' (পড়ো) ওহী থেকে শুরু করে মক্কায় ধৈর্য এবং মদিনায় ন্যায়বিচার ও আনসার-মুহাজির ভ্রাতৃত্বের মাধ্যমে নবীজি ﷺ আদর্শ সমাজ গড়ে তোলেন।",
                    sourceRef = "Quran 96:1–5 • Seerah",
                    sourceUrl = "https://quran.com/96"
                ),
                ModuleLessonPoint(
                    headingEn = "2. Seeking Beneficial Knowledge (Spiritual & Scientific)",
                    headingBn = "২. উপকারী জ্ঞান অন্বেষণের ঐতিহ্য",
                    bodyEn = "Inspired by the Quran, pioneers like Fatima al-Fihri (Al-Qarawiyyin University), Al-Khwarizmi (Algebra), Ibn al-Haytham (Scientific Method), and Ibn Sina (Medicine) showed that faith and reason flourish together.",
                    bodyBn = "ফাতিমা আল-ফিহরি, আল-খাওয়ারিজমি, ইবনুল হাইসাম ও ইবনে সিনার মতো মনীষীরা প্রমাণ করেছেন যে ঈমান ও বিজ্ঞান পরস্পরের পরিপূরক।",
                    sourceRef = "Quran 20:114",
                    sourceUrl = "https://quran.com/20/114"
                )
            ),
            quiz = listOf(
                ModuleQuizQuestion(
                    questionEn = "What was the very first word revealed to Prophet Muhammad ﷺ in Cave Hira?",
                    questionBn = "হেরা গুহায় নবী মুহাম্মদ ﷺ-এর ওপর অবতীর্ণ প্রথম শব্দ কোনটি?",
                    optionsEn = listOf("Iqra (Read!)", "Safar (Travel)", "Mal (Wealth)"),
                    optionsBn = listOf("ইকরা (পড়ো!)", "সফর (ভ্রমণ)", "মাল (সম্পদ)"),
                    correctIndex = 0,
                    explanationEn = "Surah Al-Alaq 96:1 begins with 'Iqra bismi Rabbika' — Read in the name of your Lord.",
                    explanationBn = "সূরা আলাকের প্রথম বাণী ছিল 'ইকরা' (পড়ো)।"
                ),
                ModuleQuizQuestion(
                    questionEn = "Who founded Al-Qarawiyyin, widely recognized as the world's oldest continually operating university?",
                    questionBn = "বিশ্বের প্রাচীনতম চলমান বিশ্ববিদ্যালয় আল-কারাউইয়্যিন কে প্রতিষ্ঠা করেন?",
                    optionsEn = listOf("Fatima al-Fihri", "Pharaoh", "Julius Caesar"),
                    optionsBn = listOf("ফাতিমা আল-ফিহরি", "ফেরাউন", "জুলিয়াস সিজার"),
                    correctIndex = 0,
                    explanationEn = "Fatima al-Fihri established Al-Qarawiyyin in Fez in 859 CE as a mosque and center of scholarship.",
                    explanationBn = "৮৫৯ খ্রিস্টাব্দে ফাতিমা আল-ফিহরি মরক্কোর ফেজে এটি প্রতিষ্ঠা করেন।"
                ),
                ModuleQuizQuestion(
                    questionEn = "What Quranic Dua asks Allah for beneficial knowledge (Quran 20:114)?",
                    questionBn = "কুরআন ২০:১১৪-এ জ্ঞান বৃদ্ধির কোন দুআ শেখানো হয়েছে?",
                    optionsEn = listOf("Rabbi zidni 'ilma (My Lord, increase me in knowledge)", "No Dua exists for knowledge", "Only asking for sleep"),
                    optionsBn = listOf("রাব্বি যিদনী ইলমা (হে আমার রব, আমার জ্ঞান বৃদ্ধি করুন)", "জ্ঞানের কোনো দুআ নেই", "শুধু ঘুমের দুআ"),
                    correctIndex = 0,
                    explanationEn = "'Rabbi zidni 'ilma' — My Lord, increase me in knowledge (Quran 20:114).",
                    explanationBn = "'রাব্বি যিদনী ইলমা' — হে আমার রব, আমার জ্ঞান বাড়িয়ে দিন।"
                )
            )
        )
    )

    val detailedSalahSteps: List<DetailedPrayerGuideStep> = listOf(
        DetailedPrayerGuideStep(
            id = "salah_step_1",
            isWudu = false,
            stepNumber = 1,
            posturePanelIndex = 0,
            titleEn = "1. Intention & Opening Takbir (Takbiratul Ihram)",
            titleBn = "১. নিয়ত ও তাকবীরে তাহরীমা",
            whenToSayEn = "WHEN TO SAY: Stand facing Qibla, make intention in your heart, raise both hands to ear/shoulder level and say this to begin Salah.",
            whenToSayBn = "কখন বলবেন: কিবলামুখী হয়ে দাঁড়িয়ে মনে মনে নিয়ত করে দুই হাত কান/কাঁধ বরাবর তুলে নামাজ শুরুর মুহূর্তে বলুন।",
            arabicPhrase = "اللَّهُ أَكْبَرُ",
            transliteration = "Allahu Akbar",
            meaningEn = "Allah is the Greatest.",
            meaningBn = "আল্লাহ সর্বশ্রেষ্ঠ।",
            postureCueEn = "Stand upright facing Qibla, eyes toward the place of Sujud. Raise open palms facing Qibla (Men: up to earlobes; Women: up to shoulder height).",
            postureCueBn = "কিবলামুখী হয়ে সোজা দাঁড়ান, দৃষ্টি সিজদার স্থানে। খোলা হাত কিবলামুখী করে তুলুন (পুরুষ: কানের লতি পর্যন্ত; নারী: কাঁধ বরাবর)।",
            rulingBadge = "Fard Pillar",
            sourceRef = "Sahih al-Bukhari 757",
            sourceUrl = "https://sunnah.com/bukhari:757"
        ),
        DetailedPrayerGuideStep(
            id = "salah_step_2",
            isWudu = false,
            stepNumber = 2,
            posturePanelIndex = 0,
            titleEn = "2. Standing (Qiyam) — Opening Dua, Al-Fatihah & Short Surah",
            titleBn = "২. কিয়াম (দাঁড়ানো) — ছানা, সূরা ফাতিহা ও অন্য সূরা",
            whenToSayEn = "WHEN TO SAY: Immediately after folding your right hand over your left hand while standing in Qiyam.",
            whenToSayBn = "কখন বলবেন: ডান হাত বাম হাতের ওপর বাঁধার পর পরই দাঁড়ানো অবস্থায় প্রথমে ছানা, তারপর সূরা ফাতিহা ও একটি ছোট সূরা পড়ুন।",
            arabicPhrase = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَىٰ جَدُّكَ وَلَا إِلَٰهَ غَيْرُكَ ۝ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            transliteration = "Subhanaka Allahumma wa bihamdika... then A'udhu billah, Bismillah, Surah Al-Fatihah, Amin, and a short Surah (e.g. Al-Ikhlas).",
            meaningEn = "Glory be to You, O Allah, and praise be to You... All praise belongs to Allah, Lord of all worlds.",
            meaningBn = "হে আল্লাহ! আপনি পবিত্র ও প্রশংসিত... সমস্ত প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য।",
            postureCueEn = "Keep shoulders relaxed, back upright, right hand over left, and recite unhurriedly with presence of heart.",
            postureCueBn = "কাঁধ শিথিল, পিঠ সোজা ও ডান হাত বাম হাতের ওপর রেখে ধীরস্থিরভাবে মনোযোগসহ তিলাওয়াত করুন।",
            rulingBadge = "Fard Pillar",
            sourceRef = "Sahih al-Bukhari 756 • Abu Dawud 775",
            sourceUrl = "https://sunnah.com/bukhari:756"
        ),
        DetailedPrayerGuideStep(
            id = "salah_step_3",
            isWudu = false,
            stepNumber = 3,
            posturePanelIndex = 1,
            titleEn = "3. Bowing (Ruku)",
            titleBn = "৩. রুকু (মাথা ও পিঠ সমান্তরাল করে ঝুঁকে পড়া)",
            whenToSayEn = "WHEN TO SAY: Say 'Allahu Akbar' as you bend into bowing. Once your back is flat and hands grip your knees, recite this 3 times calmly.",
            whenToSayBn = "কখন বলবেন: 'আল্লাহু আকবার' বলে রুকুতে যান। পিঠ সোজা ও হাত হাঁটুর ওপর স্থির হলে শান্তভাবে ৩ বার পড়ুন।",
            arabicPhrase = "سُبْحَانَ رَبِّيَ الْعَظِيمِ",
            transliteration = "Subhana Rabbiyal-Azim (3×)",
            meaningEn = "Glory be to my Lord, the Most Great.",
            meaningBn = "আমার মহান প্রতিপালক পবিত্র ও মহিমাময়।",
            postureCueEn = "Keep back flat at 90° like a tabletop, head aligned with spine, hands gripping knees (Men: elbows bowed gently out; Women: arms kept closer and compact).",
            postureCueBn = "পিঠ ও মাথা সমান্তরাল রেখে দুই হাতে হাঁটু ধরুন (পুরুষ: কনুই কিছুটা ফাঁকা; নারী: বাহু শরীরের কাছাকাছি সংযত রাখবেন)।",
            rulingBadge = "Fard Pillar",
            sourceRef = "Sahih Muslim 772",
            sourceUrl = "https://sunnah.com/muslim:772"
        ),
        DetailedPrayerGuideStep(
            id = "salah_step_4",
            isWudu = false,
            stepNumber = 4,
            posturePanelIndex = 0,
            titleEn = "4. Rising Upright From Ruku (Qawmah)",
            titleBn = "৪. রুকু থেকে সোজা হয়ে দাঁড়ানো (কাওমা)",
            whenToSayEn = "WHEN TO SAY: Say the first phrase WHILE rising up from Ruku. Once completely upright and still, say the second phrase.",
            whenToSayBn = "কখন বলবেন: রুকু থেকে উঠতে উঠতে প্রথম বাক্য বলুন। সম্পূর্ণ সোজা হয়ে দাঁড়ানোর পর দ্বিতীয় বাক্য বলুন।",
            arabicPhrase = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ ۝ رَبَّنَا وَلَكَ الْحَمْدُ",
            transliteration = "Sami'Allahu liman hamidah  →  Rabbana wa lakal-hamd",
            meaningEn = "Allah hears whoever praises Him. Our Lord, to You belongs all praise.",
            meaningBn = "যে আল্লাহর প্রশংসা করে আল্লাহ তার কথা শোনেন। হে আমাদের রব, সমস্ত প্রশংসা কেবল আপনারই।",
            postureCueEn = "Rise fully upright and release BOTH arms calmly straight down at your sides — do NOT fold hands back onto the chest (for both Men and Women). Pause calmly before descending to Sujud.",
            postureCueBn = "সম্পূর্ণ সোজা হয়ে দাঁড়িয়ে দুই হাত স্বাভাবিকভাবে দুই পাশে ছেড়ে দিন — পুনরায় বুকে বা নাভিতে বাঁধবেন না (পুরুষ ও নারী উভয়ের জন্য)। এক মুহূর্ত স্থির হয়ে তারপর সিজদায় যান।",
            rulingBadge = "Fard Pillar",
            sourceRef = "Sahih al-Bukhari 789",
            sourceUrl = "https://sunnah.com/bukhari:789"
        ),
        DetailedPrayerGuideStep(
            id = "salah_step_5",
            isWudu = false,
            stepNumber = 5,
            posturePanelIndex = 2,
            titleEn = "5. First Prostration (Sujud)",
            titleBn = "৫. প্রথম সিজদা",
            whenToSayEn = "WHEN TO SAY: Say 'Allahu Akbar' while going down to the floor. Once forehead, nose, palms, knees, and toes rest on the mat, say this 3 times (and make personal Dua!).",
            whenToSayBn = "কখন বলবেন: 'আল্লাহু আকবার' বলে সিজদায় যান। কপাল-নাক, দুই হাত, দুই হাঁটু ও পায়ের আঙুল জমিনে স্থির হলে ৩ বার পড়ুন।",
            arabicPhrase = "سُبْحَانَ رَبِّيَ الْأَعْلَى",
            transliteration = "Subhana Rabbiyal-A'la (3×)",
            meaningEn = "Glory be to my Lord, the Most High.",
            meaningBn = "আমার সর্বোচ্চ প্রতিপালক পবিত্র ও মহিমাময়।",
            postureCueEn = "7 body points touch the mat (forehead+nose, 2 palms, 2 knees, toes of 2 feet). Men lift elbows off the mat away from ribs; Women maintain a compact modest posture.",
            postureCueBn = "৭টি অঙ্গ জমিনে থাকবে (কপাল-নাক, দুই হাত, দুই হাঁটু ও পায়ের আঙুল)। পুরুষ কনুই জমিন থেকে উঁচু রাখবেন; নারী সংযত ও সংকুচিত ভঙ্গিতে সিজদা করবেন।",
            rulingBadge = "Fard Pillar",
            sourceRef = "Sahih al-Bukhari 812 • Muslim 482",
            sourceUrl = "https://sunnah.com/muslim:482"
        ),
        DetailedPrayerGuideStep(
            id = "salah_step_6",
            isWudu = false,
            stepNumber = 6,
            posturePanelIndex = 3,
            titleEn = "6. Brief Sitting Between Two Sujud (Jalsa) & Second Sujud",
            titleBn = "৬. দুই সিজদার মাঝের বৈঠক (জালসা) ও দ্বিতীয় সিজদা",
            whenToSayEn = "WHEN TO SAY: Say 'Allahu Akbar' rising into a brief calm seated posture, say this Dua twice, then say 'Allahu Akbar' for your second Sujud.",
            whenToSayBn = "কখন বলবেন: 'আল্লাহু আকবার' বলে সোজা বসে শান্তভাবে এই দুআটি ২ বার বলুন, তারপর 'আল্লাহু আকবার' বলে দ্বিতীয় সিজদা করুন।",
            arabicPhrase = "رَبِّ اغْفِرْ لِي، رَبِّ اغْفِرْ لِي",
            transliteration = "Rabbighfir li, Rabbighfir li",
            meaningEn = "My Lord, forgive me; my Lord, forgive me.",
            meaningBn = "হে আমার রব, আমাকে ক্ষমা করুন; হে আমার রব, আমাকে ক্ষমা করুন।",
            postureCueEn = "Sit upright calmly with both palms resting flat on your thighs before entering the second Sujud.",
            postureCueBn = "দুই হাত উরুর ওপর স্বাভাবিকভাবে রেখে শান্তভাবে সোজা বসে তারপর দ্বিতীয় সিজদায় যান।",
            rulingBadge = "Fard Pillar",
            sourceRef = "Sunan Abi Dawud 874",
            sourceUrl = "https://sunnah.com/abudawud:874"
        ),
        DetailedPrayerGuideStep(
            id = "salah_step_7",
            isWudu = false,
            stepNumber = 7,
            posturePanelIndex = 3,
            titleEn = "7. Final Sitting — Tashahhud & Durood Ibrahim",
            titleBn = "৭. শেষ বৈঠক — তাশাহহুদ ও দরুদে ইব্রাহিম",
            whenToSayEn = "WHEN TO SAY: After the 2nd rak'ah (recite At-Tahiyyat) and in the final sitting of prayer (recite At-Tahiyyat + Durood Ibrahim + personal Dua).",
            whenToSayBn = "কখন বলবেন: দ্বিতীয় রাকাতের পর তাশাহহুদ এবং শেষ বৈঠকে তাশাহহুদ, দরুদে ইব্রাহিম ও দুআ মাসূরা পাঠ করুন।",
            arabicPhrase = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَىٰ عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            transliteration = "At-Tahiyyatu lillahi was-salawatu wat-tayyibat... Ashhadu an la ilaha illallah wa ashhadu anna Muhammadan 'abduhu wa rasuluh. (Then Durood Ibrahim in final sitting.)",
            meaningEn = "All compliments, prayers, and pure words are due to Allah. Peace be upon you, O Prophet, and the mercy and blessings of Allah. Peace be upon us and upon the righteous servants of Allah. I testify none deserves worship except Allah, and Muhammad is His servant and Messenger.",
            meaningBn = "সকল মৌখিক, শারীরিক ও আর্থিক ইবাদত আল্লাহর জন্য। হে নবী, আপনার ওপর শান্তি ও আল্লাহর রহমত-বরকত বর্ষিত হোক। আমাদের ও নেক বান্দাদের ওপর শান্তি বর্ষিত হোক। আমি সাক্ষ্য দিচ্ছি আল্লাহ ছাড়া কোনো ইলাহ নেই এবং মুহাম্মদ (সা.) তাঁর বান্দা ও রাসূল।",
            postureCueEn = "Sit calmly with hands on thighs, clearly raising the right index finger during the Shahadah ('Ashhadu an la ilaha illallah') with eyes resting on it.",
            postureCueBn = "স্থির হয়ে বসে থাকুন এবং শাহাদাতের ('আশহাদু আল্লা ইলাহা ইল্লাল্লাহ') সময় ডান হাতের শাহাদাত আঙুল তুলে ইশারা করুন।",
            rulingBadge = "Fard Sitting",
            sourceRef = "Sahih al-Bukhari 831 • 3370",
            sourceUrl = "https://sunnah.com/bukhari:831"
        ),
        DetailedPrayerGuideStep(
            id = "salah_step_8",
            isWudu = false,
            stepNumber = 8,
            posturePanelIndex = 3,
            titleEn = "8. Concluding Salam (Taslim)",
            titleBn = "৮. সালাম ফিরিয়ে সালাত সম্পন্ন করা",
            whenToSayEn = "WHEN TO SAY: After finishing Tashahhud, Durood, and final Dua, turn your head gently to the RIGHT saying Salam, then to the LEFT saying Salam.",
            whenToSayBn = "কখন বলবেন: তাশাহহুদ, দরুদ ও দুআ শেষে প্রথমে ডান কাঁধের দিকে মুখ ঘুরিয়ে এবং পরে বাম কাঁধের দিকে মুখ ঘুরিয়ে বলুন।",
            arabicPhrase = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
            transliteration = "Assalamu Alaikum wa Rahmatullah (Right, then Left)",
            meaningEn = "May the peace and mercy of Allah be upon you.",
            meaningBn = "আপনাদের ওপর শান্তি ও আল্লাহর রহমত বর্ষিত হোক।",
            postureCueEn = "Keep shoulders steady while turning your head smoothly to the RIGHT, then smoothly to the LEFT, concluding prayer with serenity and post-prayer Adhkar.",
            postureCueBn = "কাঁধ স্থির রেখে প্রথমে ডানে ও পরে বামে মাথা ঘুরিয়ে প্রশান্তির সাথে নামাজ শেষ করুন।",
            rulingBadge = "Fard Closing",
            sourceRef = "Sahih Muslim 582",
            sourceUrl = "https://sunnah.com/muslim:582"
        )
    )

    val detailedWuduSteps: List<DetailedPrayerGuideStep> = listOf(
        DetailedPrayerGuideStep(
            id = "wudu_step_1",
            isWudu = true,
            stepNumber = 1,
            posturePanelIndex = 0,
            titleEn = "1. Intention (Niyyah), Bismillah & Wash Hands (3×)",
            titleBn = "১. নিয়ত, বিসমিল্লাহ ও কবজি পর্যন্ত হাত ধোয়া (৩×)",
            whenToSayEn = "WHEN TO SAY: Before turning on the water or right as you begin washing both hands to the wrists.",
            whenToSayBn = "কখন বলবেন: অজু শুরু করার মুহূর্তে মনে মনে নিয়ত করে মুখে বলুন।",
            arabicPhrase = "بِسْمِ اللَّهِ",
            transliteration = "Bismillah",
            meaningEn = "In the name of Allah.",
            meaningBn = "আল্লাহর নামে শুরু করছি।",
            postureCueEn = "Wash right hand then left hand up to the wrists 3 times, interlacing fingers cleanly.",
            postureCueBn = "ডান হাত ও বাম হাত কবজি পর্যন্ত আঙুলের ফাঁকসহ ৩ বার ধৌত করুন।",
            rulingBadge = "Sunnah Start",
            sourceRef = "Sunan Abi Dawud 101 • Bukhari 159",
            sourceUrl = "https://sunnah.com/bukhari:159"
        ),
        DetailedPrayerGuideStep(
            id = "wudu_step_2",
            isWudu = true,
            stepNumber = 2,
            posturePanelIndex = 0,
            titleEn = "2. Rinse Mouth (3×), Clean Nose (3×) & Wash Face (3×)",
            titleBn = "২. কুলি (৩×), নাক পরিষ্কার (৩×) ও মুখমণ্ডল ধোয়া (৩×)",
            whenToSayEn = "WHEN TO SAY: Performed silently with calm focus while washing mouth, nostrils, and entire face.",
            whenToSayBn = "কখন বলবেন: নীরবে ও মনোযোগের সাথে কুলি, নাক পরিষ্কার ও সম্পূর্ণ মুখ ধৌত করুন।",
            arabicPhrase = "فَاغْسِلُوا وُجُوهَكُمْ",
            transliteration = "Wash face completely from hairline to chin, ear to ear (Fard)",
            meaningEn = "Wash your faces thoroughly (Quran 5:6).",
            meaningBn = "তোমাদের মুখমণ্ডল সম্পূর্ণভাবে ধৌত করো (কুরআন ৫:৬)।",
            postureCueEn = "Swish water gently in mouth (3×), sniff softly into nostrils and blow out with left hand (3×), then wash the entire face (3×).",
            postureCueBn = "৩ বার কুলি, ৩ বার নাকে পানি দিয়ে বাম হাতে পরিষ্কার এবং কপালের গোড়া থেকে থুতনি ও কান থেকে কান পর্যন্ত মুখ ৩ বার ধুয়ে নিন।",
            rulingBadge = "Fard (Face)",
            sourceRef = "Quran 5:6 • Bukhari 159",
            sourceUrl = "https://quran.com/5/6"
        ),
        DetailedPrayerGuideStep(
            id = "wudu_step_3",
            isWudu = true,
            stepNumber = 3,
            posturePanelIndex = 0,
            titleEn = "3. Forearms to Elbows (3×), Head & Ears Wipe (1×), Feet (3×)",
            titleBn = "৩. কনুইসহ হাত (৩×), মাথা-কান মাসাহ (১×) ও টাখনুসহ পা (৩×)",
            whenToSayEn = "WHEN TO SAY: Perform silently in order without leaving dry spots on elbows or heels.",
            whenToSayBn = "কখন বলবেন: ধারাবাহিকভাবে কনুই ও গোড়ালিতে যেন শুকনো অংশ না থাকে সেদিকে খেয়াল রেখে ধৌত করুন।",
            arabicPhrase = "وَأَيْدِيَكُمْ إِلَى الْمَرَافِقِ وَامْسَحُوا بِرُءُوسِكُمْ وَأَرْجُلَكُمْ إِلَى الْكَعْبَيْنِ",
            transliteration = "Arms past elbows (3×) • Wipe head & ears (1×) • Feet past ankles (3×)",
            meaningEn = "Wash arms to elbows, wipe your heads, and wash feet to ankles (Quran 5:6).",
            meaningBn = "কনুইসহ হাত ধোয়া, মাথা মাসাহ করা এবং টাখনুসহ পা ধোয়া (কুরআন ৫:৬)।",
            postureCueEn = "Wash right arm then left arm past elbows (3×). Wipe wet palms from front hairline to nape and back once, plus inside/behind ears. Wash right foot then left foot past ankles including between toes (3×).",
            postureCueBn = "ডান ও বাম হাত কনুইসহ ৩ বার, ভেজা হাতে মাথা ও কান ১ বার মাসাহ এবং ডান ও বাম পা টাখনুসহ আঙুলের ফাঁকসহ ৩ বার ধুয়ে নিন।",
            rulingBadge = "Fard Pillars",
            sourceRef = "Quran 5:6 • Bukhari 185",
            sourceUrl = "https://sunnah.com/bukhari:185"
        ),
        DetailedPrayerGuideStep(
            id = "wudu_step_4",
            isWudu = true,
            stepNumber = 4,
            posturePanelIndex = 0,
            titleEn = "4. Dua Immediately After Completing Wudu",
            titleBn = "৪. অজু শেষ করার পরের দুআ",
            whenToSayEn = "WHEN TO SAY: Right after finishing your left foot and stepping away from the sink.",
            whenToSayBn = "কখন বলবেন: বাম পা ধোয়া শেষ করে অজু সম্পন্ন করার সাথে সাথে পড়ুন।",
            arabicPhrase = "أَشْهَدُ أَنْ لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ، اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
            transliteration = "Ashhadu an la ilaha illallahu wahdahu la sharika lah, wa ashhadu anna Muhammadan 'abduhu wa rasuluh. Allahummaj'alni minat-tawwabina waj'alni minal-mutatahhirin.",
            meaningEn = "I testify that none deserves worship except Allah alone without partner, and Muhammad is His servant and Messenger. O Allah, make me among those who repent and those who purify themselves.",
            meaningBn = "আমি সাক্ষ্য দিচ্ছি এক আল্লাহ ছাড়া কোনো ইলাহ নেই, তাঁর কোনো শরিক নেই, এবং মুহাম্মদ (সা.) তাঁর বান্দা ও রাসূল। হে আল্লাহ, আমাকে তাওবাকারী ও পবিত্রতা অর্জনকারীদের অন্তর্ভুক্ত করুন।",
            postureCueEn = "Whoever recites this with sincerity after perfecting Wudu has all eight gates of Paradise opened for them.",
            postureCueBn = "উত্তমরূপে অজু করে এই দুআ পাঠ করলে জান্নাতের আটটি দরজা খুলে দেওয়া হয়।",
            rulingBadge = "Authentic Sunnah",
            sourceRef = "Sahih Muslim 234 • Tirmidhi 55",
            sourceUrl = "https://sunnah.com/muslim:234"
        )
    )

    /**
     * Strictly chronological & contextual 15-chapter authentic Islamic timeline:
     * Creation -> Adam (AS) -> Nuh (AS) -> Ibrahim (AS) -> Ismail (AS) -> Yusuf (AS) -> Ayyub (AS) ->
     * Musa (AS) -> Dawud & Sulayman (AS) -> Yunus (AS) -> Isa (AS) -> Muhammad (ﷺ) -> Noble Companions (RA).
     */
    val narratedStories: List<NarratedIslamicStory> = listOf(
        NarratedIslamicStory(
            id = "story_01_creation",
            categoryEn = "Beginning of Creation",
            categoryBn = "সৃষ্টির সূচনা",
            titleEn = "The Creation of the Heavens, Earth & Angels",
            titleBn = "আসমান, জমিন ও ফেরেশতাদের সৃষ্টির সূচনা",
            arabicName = "بداية الخلق",
            arabicNameTransliteration = "Bidayat al-Khalq",
            eraOrder = 1,
            eraLabelEn = "Era 1 • Dawn of Creation",
            eraLabelBn = "অধ্যায় ১ • সৃষ্টির সূচনা",
            storyEn = "Before time, stars, or earth existed, Allah alone was eternal in majesty. By His command 'Kun fa-yakun' (Be, and it is), He created the Pen to record destiny, raised the seven heavens without pillars, spread out the earth with rivers and mountains, and created noble angels of pure light who never disobey Him and glorify Him day and night.",
            storyBn = "সময়, নক্ষত্র বা পৃথিবীর অস্তিত্বের আগেও একমাত্র আল্লাহ মহিমাময় ছিলেন। তাঁর 'কুন ফায়াকুন' (হও, আর তা হয়ে যায়) আদেশে তিনি কলম সৃষ্টি করলেন, স্তম্ভ ছাড়াই সপ্ত আকাশ উত্তোলন করলেন, পৃথিবীকে নদী-পাহাড়ে সাজালেন এবং নূরের তৈরি সম্মানিত ফেরেশতাদের সৃষ্টি করলেন যাঁরা দিবারাত্রি তাঁর তাসবিহ পাঠ করেন।",
            lessonEn = "Reflecting on the vastness of creation humbles the heart and awakens deep awe and gratitude toward the Creator.",
            lessonBn = "সৃষ্টির বিশালতা নিয়ে চিন্তা করলে অন্তরে বিনয় এবং সৃষ্টিকর্তার প্রতি গভীর কৃতজ্ঞতা জাগ্রত হয়।",
            sourceRef = "Quran 2:117 • 21:30 • Sahih al-Bukhari 3191",
            sourceUrl = "https://quran.com/21/30"
        ),
        NarratedIslamicStory(
            id = "story_02_adam_tawbah",
            categoryEn = "First Prophet",
            categoryBn = "প্রথম নবী (আ.)",
            titleEn = "Prophet Adam (AS) & Hawwa — Humanity's First Tawbah",
            titleBn = "নবী আদম (আ.) ও হাওয়া — মানবজাতির প্রথম তাওবা",
            arabicName = "آدم عليه السلام",
            arabicNameTransliteration = "Adam Alayhis Salam",
            eraOrder = 2,
            eraLabelEn = "Era 2 • First Humans",
            eraLabelBn = "অধ্যায় ২ • প্রথম মানব",
            storyEn = "Allah fashioned Adam (AS) from clay with His own honor, breathed soul into him, and taught him the names of all things. When Iblis whispered to Adam and Hawwa to approach the forbidden tree and they slipped, they did not make excuses or grow arrogant like Iblis. Instead, Allah taught them words of sincere repentance: 'Rabbana zalamna anfusana — Our Lord, we have wronged ourselves, and if You do not forgive us and have mercy on us, we will surely be among the losers.' Allah forgave them and appointed humanity as stewards upon the earth.",
            storyBn = "আল্লাহ মাটি থেকে আদম (আ.)-কে সম্মান দিয়ে সৃষ্টি করলেন, রূহ ফুঁকে দিলেন এবং সমস্ত বস্তুর নাম শেখালেন। ইবলিসের প্ররোচনায় আদম (আ.) ও হাওয়া নিষিদ্ধ গাছের কাছে গিয়ে ভুল করলে তাঁরা অহংকার বা অজুহাত দেখাননি। বরং আল্লাহর শেখানো ভাষায় বিনীত তাওবা করলেন: 'রাব্বানা যালামনা আনফুসানা—হে আমাদের রব, আমরা নিজেদের ওপর জুলুম করেছি; আপনি ক্ষমা ও দয়া না করলে আমরা ক্ষতিগ্রস্ত হব।' আল্লাহ তাঁদের ক্ষমা করলেন।",
            lessonEn = "Falling into a mistake does not ruin you; refusing to repent does. Sincere Tawbah always restores your closeness to Allah.",
            lessonBn = "ভুল হয়ে যাওয়া মানুষকে ধ্বংস করে না, বরং অহংকার করে তাওবা না করাই ধ্বংস করে। খাঁটি তাওবা সবসময় আল্লাহর নৈকট্য ফিরিয়ে আনে।",
            sourceRef = "Quran 2:30–37 • 7:23",
            sourceUrl = "https://quran.com/7/23"
        ),
        NarratedIslamicStory(
            id = "story_03_nuh_ark",
            categoryEn = "Prophets Before Ibrahim",
            categoryBn = "প্রাচীন নবীগণ",
            titleEn = "Prophet Nuh (AS) — 950 Years of Patience & The Ark",
            titleBn = "নবী নূহ (আ.) — ৯৫০ বছরের ধৈর্য ও মহাপ্লাবনের নৌকা",
            arabicName = "نوح عليه السلام",
            arabicNameTransliteration = "Nuh Alayhis Salam",
            eraOrder = 3,
            eraLabelEn = "Era 3 • Age of Nuh (AS)",
            eraLabelBn = "অধ্যায় ৩ • নূহ (আ.)-এর যুগ",
            storyEn = "When idolatry first entered human history, Allah sent Prophet Nuh (AS). For 950 years he called his people day and night, privately and publicly, with tireless compassion. Most mocked him—especially when Allah commanded him to build a colossal wooden ark far from any sea. When the skies poured and springs gushed from the earth, the believers boarded in safety saying 'Bismillahi majreha wa mursaha', and Allah carried them safely over mountain-like waves to Mount Judi.",
            storyBn = "মানব ইতিহাসে প্রথম মূর্তিপূজা শুরু হলে আল্লাহ নূহ (আ.)-কে পাঠান। তিনি ৯৫০ বছর দিন-রাত গোপনে ও প্রকাশ্যে মানুষকে এক আল্লাহর দিকে ডাকলেন। সমুদ্র থেকে দূরে বিশাল নৌকা বানানোর সময় মানুষ তাঁকে উপহাস করত। অবশেষে মহাপ্লাবন এলে মুমিনরা বিসমিল্লাহ বলে নৌকায় আরোহণ করলেন এবং পাহাড়সম ঢেউ পেরিয়ে জুদী পর্বতে নিরাপদে অবতরণ করলেন।",
            lessonEn = "Your duty is faithful, patient effort—even when results look slow or people mock your obedience to Allah.",
            lessonBn = "আপনার দায়িত্ব হলো ধৈর্যের সাথে সঠিক পথে চেষ্টা চালিয়ে যাওয়া—মানুষ উপহাস করলেও ফলাফল আল্লাহর হাতেই।",
            sourceRef = "Quran 11:36–48 • 29:14",
            sourceUrl = "https://quran.com/11/41"
        ),
        NarratedIslamicStory(
            id = "story_04_ibrahim_fire",
            categoryEn = "Era of Ibrahim (AS)",
            categoryBn = "ইবরাহীম (আ.)-এর যুগ",
            titleEn = "Prophet Ibrahim (AS) — Calm Trust Inside the Fire",
            titleBn = "নবী ইবরাহীম (আ.) — আগুনের মাঝে অটল তাওয়াক্কুল",
            arabicName = "إبراهيم عليه السلام",
            arabicNameTransliteration = "Ibrahim Alayhis Salam",
            eraOrder = 4,
            eraLabelEn = "Era 4 • Trial of Ibrahim (AS)",
            eraLabelBn = "অধ্যায় ৪ • ইবরাহীম (আ.)-এর পরীক্ষা",
            storyEn = "When tyrant king Namrud built a colossal bonfire to silence Prophet Ibrahim (AS) for calling people to One God, Ibrahim did not panic or beg creation. In the very instant he was catapulted into the flames, he uttered words of complete peace: 'Hasbunallahu wa ni'mal Wakil — Allah is sufficient for us, and He is the Best Disposer of affairs.' Immediately, Allah commanded the physical laws of nature: 'O fire, be coolness and safety upon Ibrahim!' The blaze burned only his ropes, leaving him completely unharmed.",
            storyBn = "তাওহীদের দাওয়াত বন্ধ করতে নমরুদ বিশাল অগ্নিকুণ্ড তৈরি করে নবী ইবরাহীম (আ.)-কে তাতে নিক্ষেপ করে। কিন্তু তিনি বিন্দুমাত্র বিচলিত না হয়ে সম্পূর্ণ ভরসা নিয়ে বললেন: 'হাসবুনাল্লাহু ওয়া নি'মাল ওয়াকীল — আল্লাহই আমাদের জন্য যথেষ্ট এবং তিনিই সর্বোত্তম কর্মবিধায়ক।' সাথে সাথেই আল্লাহ আগুনকে নির্দেশ দিলেন: 'হে আগুন, তুমি ইবরাহীমের জন্য শীতল ও নিরাপদ হয়ে যাও!' আগুনে কেবল তাঁর বাঁধন পুড়ে গেল, তাঁর কোনো ক্ষতি হলো না।",
            lessonEn = "When the world feels impossible, uttering 'Hasbunallahu wa ni'mal Wakil' anchors your heart in the One who controls every outcome.",
            lessonBn = "সকল দুয়ার বন্ধ মনে হলে 'হাসবুনাল্লাহু ওয়া নি'মাল ওয়াকীল' হৃদয়ে অটল প্রশান্তি এনে দেয়।",
            sourceRef = "Quran 21:69 • Sahih al-Bukhari 4563",
            sourceUrl = "https://quran.com/21/69"
        ),
        NarratedIslamicStory(
            id = "story_05_ibrahim_kabah",
            categoryEn = "Era of Ibrahim (AS)",
            categoryBn = "ইবরাহীম (আ.)-এর যুগ",
            titleEn = "Prophet Ibrahim & Ismail (AS) — Zamzam & Raising the Ka'bah",
            titleBn = "নবী ইবরাহীম ও ইসমাঈল (আ.) — যমযম ও কাবা নির্মাণ",
            arabicName = "بناء الكعبة المشرفة",
            arabicNameTransliteration = "Bina' al-Ka'bah al-Musharrafah",
            eraOrder = 5,
            eraLabelEn = "Era 5 • Foundation of Makkah",
            eraLabelBn = "অধ্যায় ৫ • মক্কা ও কাবার ভিত্তি",
            storyEn = "Following Allah's command, Ibrahim (AS) settled Hajar and infant Ismail (AS) in the barren valley of Makkah. Asking only 'Did Allah command you this?', Hajar replied with radiant faith: 'Then He will never abandon us.' Her desperate runs between Safa and Marwah brought forth the blessed spring of Zamzam. Years later, father and son raised the sacred foundations of the Ka'bah stone by stone while praying humbly: 'Rabbana taqabbal minna — Our Lord, accept this from us.'",
            storyBn = "আল্লাহর নির্দেশে ইবরাহীম (আ.) হাজেরা ও শিশু ইসমাঈল (আ.)-কে মরুভূমি মক্কায় রেখে আসেন। 'আল্লাহ কি এ নির্দেশ দিয়েছেন?' শুনে হাজেরা দৃঢ় ঈমানে বললেন: 'তাহলে তিনি আমাদের ধ্বংস করবেন না।' সাফা-মারওয়ায় তাঁর ছোটাছুটির ফলশ্রুতিতে প্রবাহিত হলো বরকতময় যমযম। বছর পর পিতা-পুত্র মিলে কাবার ভিত্তি নির্মাণ করে দুআ করলেন: 'রাব্বানা তাকাব্বাল মিন্না—হে আমাদের রব, আমাদের থেকে কবুল করুন।'",
            lessonEn = "Every enduring legacy begins with trusting Allah in a barren valley and asking Him humbly to accept your work.",
            lessonBn = "প্রতিটি স্থায়ী কল্যাণের সূচনা হয় কঠিন অবস্থায় আল্লাহর ওপর ভরসা এবং বিনীতভাবে আমল কবুলের দুআ করার মাধ্যমে।",
            sourceRef = "Quran 2:127 • Sahih al-Bukhari 3364",
            sourceUrl = "https://quran.com/2/127"
        ),
        NarratedIslamicStory(
            id = "story_06_yusuf_forgiveness",
            categoryEn = "Lineage of Ya'qub (AS)",
            categoryBn = "ইয়াকুব (আ.)-এর বংশ",
            titleEn = "Prophet Yusuf (AS) — Patience Through Betrayal & Prison",
            titleBn = "নবী ইউসুফ (আ.) — ষড়যন্ত্র, কারাবাস ও মহৎ ক্ষমা",
            arabicName = "يوسف عليه السلام",
            arabicNameTransliteration = "Yusuf Alayhis Salam",
            eraOrder = 6,
            eraLabelEn = "Era 6 • Egypt & Sabr Jamil",
            eraLabelBn = "অধ্যায় ৬ • সবরে জামীল",
            storyEn = "Thrown into a dark well by his own jealous brothers, sold into slavery, and falsely imprisoned for years despite choosing purity over temptation, Prophet Yusuf (AS) never lost his character or compassion. Years later, Allah elevated him to minister over Egypt's treasury during a severe famine. When his own brothers stood hungry and helpless before him, Yusuf did not retaliate—he said: 'No blame will there be upon you today. May Allah forgive you; and He is the Most Merciful of the merciful.'",
            storyBn = "নিজ ভাইদের হিংসায় কূপে নিক্ষিপ্ত, দাস হিসেবে বিক্রিত এবং অন্যায়ভাবে বছরের পর বছর কারাবন্দী থেকেও নবী ইউসুফ (আ.) কখনো চরিত্র ও ধৈর্য হারাননি। পরবর্তীতে আল্লাহ তাঁকে মিশরের অর্থভাণ্ডারের দায়িত্ব দিলেন। দুর্ভিক্ষের সময় তাঁর সেই ভাইয়েরা অসহায় হয়ে সামনে এলে তিনি প্রতিশোধ না নিয়ে বললেন: 'আজ তোমাদের বিরুদ্ধে কোনো অভিযোগ নেই; আল্লাহ তোমাদের ক্ষমা করুন, তিনি সর্বশ্রেষ্ঠ দয়ালু।'",
            lessonEn = "Protecting your integrity in private and holding onto beautiful patience turns every hidden trial into elevation.",
            lessonBn = "গোপনে চরিত্র রক্ষা এবং সুন্দর ধৈর্য (সবরে জামীল) প্রতিটি পরীক্ষাকে উচ্চ মর্যাদায় রূপান্তর করে।",
            sourceRef = "Quran 12:90–92",
            sourceUrl = "https://quran.com/12/92"
        ),
        NarratedIslamicStory(
            id = "story_07_ayyub_patience",
            categoryEn = "Steadfast Prophets",
            categoryBn = "ধৈর্যশীল নবীগণ",
            titleEn = "Prophet Ayyub (AS) — Unbroken Gratitude in Long Trial",
            titleBn = "নবী আইয়ুব (আ.) — দীর্ঘ পরীক্ষায় অটল শুকরিয়া",
            arabicName = "أيوب عليه السلام",
            arabicNameTransliteration = "Ayyub Alayhis Salam",
            eraOrder = 7,
            eraLabelEn = "Era 7 • Model of Endurance",
            eraLabelBn = "অধ্যায় ৭ • ধৈর্যের আদর্শ",
            storyEn = "Once blessed with abundant wealth, family, and health, Prophet Ayyub (AS) was tested for years with severe illness and loss until almost everyone left except his loyal wife. Yet his tongue never complained against Allah. With exquisite etiquette he whispered: 'Anni massaniyad-durru wa Anta Arhamur-Rahimin — Adversity has touched me, and You are the Most Merciful of the merciful.' Allah commanded him to strike the earth—a cool healing spring gushed forth, restoring his health, family, and blessings twofold.",
            storyBn = "একসময় প্রচুর সম্পদ, পরিবার ও সুস্থতার অধিকারী নবী আইয়ুব (আ.) দীর্ঘ বছর কঠিন অসুস্থতা ও ক্ষতির পরীক্ষায় পড়লেন। তবুও তিনি আল্লাহর বিরুদ্ধে কোনো অভিযোগ করেননি। চরম বিনয়ে তিনি শুধু বললেন: 'আন্নী মাসসানিআদ-দুররু ওয়া আনতা আরহামুর রাহিমীন—আমাকে কষ্ট স্পর্শ করেছে, আর আপনি তো সর্বশ্রেষ্ঠ দয়ালু।' আল্লাহ তাঁর সুস্থতা, পরিবার ও নিয়ামত দ্বিগুণ করে ফিরিয়ে দিলেন।",
            lessonEn = "Speak to Allah about your pain with hope and reverence—never doubt His mercy during long seasons of healing.",
            lessonBn = "কষ্টের কথা আল্লাহর কাছেই বিনয় ও আশার সাথে বলুন—দীর্ঘ পরীক্ষাতেও তাঁর দয়ার প্রতি আস্থা হারাবেন না।",
            sourceRef = "Quran 21:83–84 • 38:41–44",
            sourceUrl = "https://quran.com/21/83"
        ),
        NarratedIslamicStory(
            id = "story_08_musa_sea",
            categoryEn = "Age of Bani Isra'il",
            categoryBn = "বনি ইসরাইলের যুগ",
            titleEn = "Prophet Musa (AS) — When the Red Sea Lay Ahead",
            titleBn = "নবী মূসা (আ.) — সামনে সাগর, পেছনে ফেরাউন",
            arabicName = "موسى عليه السلام",
            arabicNameTransliteration = "Musa Alayhis Salam",
            eraOrder = 8,
            eraLabelEn = "Era 8 • Deliverance From Pharaoh",
            eraLabelBn = "অধ্যায় ৮ • ফেরাউন থেকে মুক্তি",
            storyEn = "Trapped at dawn with the roaring Red Sea in front and Pharaoh's heavily armed chariots charging from behind, the companions of Musa (AS) cried out in despair: 'Indeed, we are surely overtaken!' Standing firm with unshakable certainty, Musa answered: 'Never! Indeed, with me is my Lord; He will guide me.' Then Allah inspired him to strike the sea with his staff—and the waters parted into towering walls, opening a dry path to freedom.",
            storyBn = "ভোরবেলা সামনে উত্তাল লোহিত সাগর আর পেছনে ফেরাউনের বিশাল বাহিনী দেখে বনি ইসরাইল হতাশ হয়ে বলে উঠল—'আমরা তো ধরা পড়ে গেলাম!' কিন্তু নবী মূসা (আ.) অটল ঈমান নিয়ে বললেন: 'কখনোই নয়! নিশ্চয়ই আমার রব আমার সাথে আছেন, তিনিই আমাকে পথ দেখাবেন।' অতঃপর আল্লাহর আদেশে লাঠির আঘাতে সাগর দ্বিখণ্ডিত হয়ে শুকনো পথ তৈরি হলো।",
            lessonEn = "Certainty in Allah does not mean seeing the exit first—it means trusting He can open a path where none existed.",
            lessonBn = "আল্লাহর ওপর ভরসার অর্থ হলো—কোনো পথ দেখা না গেলেও বিশ্বাস রাখা যে তিনি অসম্ভব থেকেও পথ বের করে দিতে পারেন।",
            sourceRef = "Quran 26:61–63",
            sourceUrl = "https://quran.com/26/62"
        ),
        NarratedIslamicStory(
            id = "story_09_dawud_sulayman",
            categoryEn = "Prophet-Kings",
            categoryBn = "নবী-বাদশাহদের যুগ",
            titleEn = "Prophets Dawud & Sulayman (AS) — Gratitude Amid Great Power",
            titleBn = "নবী দাউদ ও সুলাইমান (আ.) — ক্ষমতার মাঝে বিনয় ও শুকরিয়া",
            arabicName = "داود وسليمان عليهما السلام",
            arabicNameTransliteration = "Dawud wa Sulayman Alayhimas Salam",
            eraOrder = 9,
            eraLabelEn = "Era 9 • Kingdom of Gratitude",
            eraLabelBn = "অধ্যায় ৯ • কৃতজ্ঞ নেতৃত্ব",
            storyEn = "Allah granted Prophet Dawud (AS) a voice so resonant that mountains and birds echoed his praise, and gave his son Prophet Sulayman (AS) command over wind, jinn, and the language of birds and ants. Yet when Sulayman heard a tiny ant warn its colony to step aside lest his vast army unknowingly crush them, he smiled gently and immediately turned to Allah in humility: 'My Lord, enable me to be grateful for Your favor and to do righteous deeds that please You.'",
            storyBn = "আল্লাহ দাউদ (আ.)-কে এমন মধুর কণ্ঠ দিলেন যে পাহাড় ও পাখিরা তাঁর সাথে তাসবিহ পাঠ করত, আর পুত্র সুলাইমান (আ.)-কে বাতাস, জিন ও পশুপাখির ভাষা বোঝার ক্ষমতা দিলেন। তবুও একটি ক্ষুদ্র পিঁপড়ার সতর্কবার্তা শুনে তিনি মুচকি হেসে বিনীত দুআ করলেন: 'হে আমার রব, আমাকে আপনার নিয়ামতের শুকরিয়া আদায় করার ও আপনার সন্তুষ্টিমূলক সৎকর্ম করার তাওফিক দিন।'",
            lessonEn = "True greatness never forgets the smallest creature—every success should deepen your humility and gratitude.",
            lessonBn = "প্রকৃত মহত্ত্ব কখনো ক্ষুদ্রতম প্রাণীকেও অবহেলা করে না—প্রতিটি সাফল্য বিনয় ও কৃতজ্ঞতা বাড়ানো উচিত।",
            sourceRef = "Quran 27:18–19 • 34:10–13",
            sourceUrl = "https://quran.com/27/19"
        ),
        NarratedIslamicStory(
            id = "story_10_yunus_whale",
            categoryEn = "Stories of Prophets",
            categoryBn = "নবীদের কাহিনী",
            titleEn = "Prophet Yunus (AS) — The Dua From Three Layers of Darkness",
            titleBn = "নবী ইউনুস (আ.) — তিন স্তরের অন্ধকার থেকে মুক্তির দুআ",
            arabicName = "يونس عليه السلام",
            arabicNameTransliteration = "Yunus Alayhis Salam",
            eraOrder = 10,
            eraLabelEn = "Era 10 • Call of Nineveh",
            eraLabelBn = "অধ্যায় ১০ • নিনাওয়ার দাওয়াত",
            storyEn = "Swallowed by a massive whale deep beneath the stormy night sea, Prophet Yunus (AS) found himself inside three layers of pitch darkness—night, ocean depths, and the belly of the whale. Instead of blaming others, he turned inward in pure humility and called out: 'La ilaha illa Anta, Subhanaka inni kuntu minaz-zalimin.' Allah heard his voice from the abyss, rescued him safely to shore, and promised: 'And thus do We save the believers.'",
            storyBn = "রাতের অন্ধকার, গভীর সমুদ্র এবং বিশাল মাছের পেট—এই তিন স্তরের অন্ধকারে আটকে পড়ে নবী ইউনুস (আ.) কারও দোষ না দিয়ে সম্পূর্ণ বিনয়ে ডাকলেন: 'লা ইলাহা ইল্লা আনতা সুবহানাকা ইন্নী কুনতু মিনায-যালিমীন।' আল্লাহ সেই গভীর অন্ধকার থেকেও তাঁর ডাক শুনলেন এবং তাঁকে নিরাপদে উদ্ধার করলেন—আর ঘোষণা দিলেন: 'এভাবেই আমি মুমিনদের উদ্ধার করি।'",
            lessonEn = "Honest self-reflection and glorifying Allah in moments of grief unlocks relief from the deepest anxiety.",
            lessonBn = "বিপদ ও হতাশায় আন্তরিক আত্মসমালোচনা ও আল্লাহর পবিত্রতা ঘোষণা সবচেয়ে গভীর সংকট থেকেও মুক্তি এনে দেয়।",
            sourceRef = "Quran 21:87–88 • Tirmidhi 3505",
            sourceUrl = "https://quran.com/21/87"
        ),
        NarratedIslamicStory(
            id = "story_11_isa_mercy",
            categoryEn = "Prophet Before Final Seal",
            categoryBn = "শেষ নবীর পূর্ববর্তী নবী",
            titleEn = "Prophet Isa (AS) & Maryam — Miraculous Birth & Gentle Mercy",
            titleBn = "নবী ঈসা (আ.) ও মারইয়াম — অলৌকিক জন্ম ও কোমল রহমত",
            arabicName = "عيسى ابن مريم عليه السلام",
            arabicNameTransliteration = "Isa ibn Maryam Alayhis Salam",
            eraOrder = 11,
            eraLabelEn = "Era 11 • Message of Injil",
            eraLabelBn = "অধ্যায় ১১ • ইনজিলের যুগ",
            storyEn = "When the righteous Maryam (AS) faced unbearable grief and accusation after the miraculous virgin birth of Isa (AS), Allah comforted her beside a palm tree with fresh dates and flowing water. When her people questioned her, she pointed peacefully to the cradle—and infant Isa spoke by Allah's miracle: 'Indeed, I am the servant of Allah. He has given me the Scripture, made me a prophet, and made me dutiful to my mother.' Throughout his mission he healed the blind and sick by Allah's permission and foretold the coming of the final Messenger, Ahmad (ﷺ).",
            storyBn = "পুণ্যবতী মারইয়াম (আ.) যখন নবী ঈসা (আ.)-এর অলৌকিক জন্মের পর মানুষের অপবাদে ব্যথিত হলেন, আল্লাহ খেজুর গাছ ও ঝরনার পানিতে তাঁকে সান্ত্বনা দিলেন। মানুষ প্রশ্ন করলে তিনি দোলনার দিকে ইশারা করলেন, আর শিশু ঈসা (আ.) আল্লাহর মুজিযায় বলে উঠলেন: 'নিশ্চয়ই আমি আল্লাহর বান্দা; তিনি আমাকে কিতাব দিয়েছেন, নবী করেছেন এবং মায়ের প্রতি অনুগত করেছেন।' তিনি শেষ নবী আহমদ (ﷺ)-এর সুসংবাদও দিয়েছিলেন।",
            lessonEn = "Allah defends the honor of the sincere in ways human minds cannot imagine—walk in mercy and truthfulness.",
            lessonBn = "আল্লাহ সত্যনিষ্ঠ বান্দাদের সম্মান এমনভাবে রক্ষা করেন যা মানুষের কল্পনার অতীত—দয়া ও সত্যের পথে অটল থাকুন।",
            sourceRef = "Quran 19:22–34 • 61:6",
            sourceUrl = "https://quran.com/19/30"
        ),
        NarratedIslamicStory(
            id = "story_12_hira_khadijah",
            categoryEn = "Prophetic Seerah",
            categoryBn = "সীরাতুন নবী ﷺ",
            titleEn = "Cave Hira & Khadijah (RA) — The First Revelation ('Iqra')",
            titleBn = "হেরা গুহা ও খাদীজা (রা.) — প্রথম ওহী ও সাহসের আশ্রয়",
            arabicName = "اقرأ باسم ربك • خديجة رضي الله عنها",
            arabicNameTransliteration = "Iqra bismi Rabbik • Khadijah Radiyallahu Anha",
            eraOrder = 12,
            eraLabelEn = "Era 12 • 610 CE • Dawn of Quran",
            eraLabelBn = "অধ্যায় ১২ • প্রথম ওহীর সূচনা",
            storyEn = "In Ramadan inside Cave Hira above Makkah, Angel Jibril (AS) embraced Prophet Muhammad ﷺ and revealed the opening words of the Quran: 'Iqra bismi Rabbikallazi khalaq — Read in the name of your Lord who created.' Trembling with awe, the Prophet ﷺ hurried home where his beloved wife Khadijah (RA) wrapped him warmly and spoke timeless words of support: 'Never! By Allah, He will never disgrace you. You keep ties of kinship, carry the burdens of the weak, honor guests, and assist those facing hardship.'",
            storyBn = "রমজান মাসে মক্কার হেরা গুহায় জিবরীল (আ.) নবী মুহাম্মদ ﷺ-কে আলিঙ্গন করে প্রথম ওহী নাযিল করলেন: 'ইকরা বিসমি রাব্বিকাল্লাযী খালাক—পড়ো তোমার রবের নামে যিনি সৃষ্টি করেছেন।' কাঁপতে কাঁপতে ঘরে ফিরলে খাদীজা (রা.) তাঁকে কম্বল জড়িয়ে অসাধারণ প্রজ্ঞায় সাহস দিলেন: 'আল্লাহর শপথ, তিনি আপনাকে কখনো অপমানিত করবেন না। আপনি আত্মীয়তা রক্ষা করেন, অসহায়ের বোঝা বহন করেন এবং সত্যের পক্ষে দাঁড়ান।'",
            lessonEn = "Islam began with 'Read' (knowledge) and was anchored by loyalty, character, and uplifting family support.",
            lessonBn = "ইসলামের প্রথম বাণী হলো 'পড়ো' (জ্ঞান অর্জন), আর এর শক্তি হলো উত্তম চরিত্র ও পরিবারের ভালোবাসাময় সমর্থন।",
            sourceRef = "Quran 96:1–5 • Sahih al-Bukhari 3",
            sourceUrl = "https://sunnah.com/bukhari:3"
        ),
        NarratedIslamicStory(
            id = "story_13_muhammad_taif",
            categoryEn = "Prophetic Seerah",
            categoryBn = "সীরাতুন নবী ﷺ",
            titleEn = "Mercy at Ta'if — Choosing Prayer Over Revenge",
            titleBn = "তায়েফের ময়দানে ক্ষমা ও দয়ার অনন্য দৃষ্টান্ত",
            arabicName = "النبي محمد ﷺ • رحمة للعالمين",
            arabicNameTransliteration = "An-Nabiyy Muhammad ﷺ • Rahmatan lil-Alamin",
            eraOrder = 13,
            eraLabelEn = "Era 13 • 619 CE • Year of Sorrow",
            eraLabelBn = "অধ্যায় ১৩ • তায়েফের সফর",
            storyEn = "After losing Khadijah (RA) and uncle Abu Talib in the Year of Sorrow, Prophet Muhammad ﷺ walked to Ta'if hoping its leaders would welcome the message of Allah. Instead, they mocked him and sent crowds to pelt him with stones until his sandals filled with blood. Exhausted in a quiet orchard, he raised his hands not in anger against them, but in humble reliance on Allah. When the Angel of the Mountains offered to crush the city between two mountains, the Prophet ﷺ refused and said: 'Rather, I hope that Allah will bring forth from their descendants people who will worship Allah alone.'",
            storyBn = "দুঃখের বছরে খাদীজা (রা.) ও চাচা আবু তালিবকে হারানোর পর নবী মুহাম্মদ ﷺ দাওয়াতের আশায় তায়েফে যান। কিন্তু সেখানকার নেতারা উপহাস করে তাঁর দিকে পাথর নিক্ষেপ করায়, ফলে তাঁর জুতা রক্তে ভিজে যায়। এক বাগানে আশ্রয় নিয়ে তিনি মানুষের বিরুদ্ধে বদদুআ না করে আল্লাহর কাছে বিনয়ের সাথে ফরিয়াদ করলেন। পাহাড়ের ফেরেশতা শহরটি ধ্বংস করার অনুমতি চাইলে নবীজি ﷺ বললেন: 'না! বরং আমি আশা করি আল্লাহ তাদের বংশধরদের মধ্য থেকে এমন মানুষ সৃষ্টি করবেন যারা এক আল্লাহর ইবাদত করবে।'",
            lessonEn = "Real strength is controlling anger at your lowest moment and answering cruelty with hope and mercy.",
            lessonBn = "সবচেয়ে কঠিন সময়ে রাগ সংবরণ করে ক্ষমা ও আশার পথ বেছে নেওয়াই প্রকৃত শক্তি।",
            sourceRef = "Sahih al-Bukhari 3231",
            sourceUrl = "https://sunnah.com/bukhari:3231"
        ),
        NarratedIslamicStory(
            id = "story_14_hijrah_cave",
            categoryEn = "Prophetic Seerah & Companions",
            categoryBn = "হিজরত ও সাহাবায়ে কেরাম",
            titleEn = "The Hijrah & Cave Thawr — 'Do Not Grieve, Allah Is With Us'",
            titleBn = "হিজরত ও সাওর গুহা — 'দুঃখ করো না, আল্লাহ আমাদের সাথে আছেন'",
            arabicName = "الهجرة • أبو بكر الصديق رضي الله عنه",
            arabicNameTransliteration = "Al-Hijrah • Abu Bakr As-Siddiq Radiyallahu Anhu",
            eraOrder = 14,
            eraLabelEn = "Era 14 • 622 CE • 1 AH Hijrah",
            eraLabelBn = "অধ্যায় ১৪ • হিজরত ও মদিনা",
            storyEn = "During the perilous migration (Hijrah) to Madinah—marking the start of the Islamic Hijri calendar—Prophet Muhammad ﷺ and Abu Bakr (RA) sheltered inside Cave Thawr while armed pursuers stood right outside the cave mouth. Abu Bakr whispered in fear for the Prophet's safety: 'If one of them merely looks down at his feet, he will see us!' The Prophet ﷺ calmly replied: 'O Abu Bakr, what do you think of two when Allah is their third? Do not grieve; indeed Allah is with us.'",
            storyBn = "মদিনায় হিজরতের সময়—যা থেকে হিজরি বর্ষের সূচনা—নবীজি ﷺ ও আবু বকর (রা.) সাওর গুহায় আশ্রয় নেন। শত্রুরা গুহার মুখে এসে দাঁড়ালে আবু বকর (রা.) নবীজির নিরাপত্তার চিন্তায় ফিসফিস করে বললেন: 'তাদের কেউ পায়ের দিকে তাকালেই আমাদের দেখে ফেলবে!' নবীজি ﷺ প্রশান্ত কণ্ঠে বললেন: 'হে আবু বকর! সেই দুজনের ব্যাপারে তোমার কী ধারণা যাদের তৃতীয়জন স্বয়ং আল্লাহ? দুঃখ করো না, নিশ্চয়ই আল্লাহ আমাদের সাথে আছেন।'",
            lessonEn = "True companionship stands loyal in danger, and remembering Allah's presence dissolves panic.",
            lessonBn = "কঠিন সময়ে পাশে থাকাই প্রকৃত বন্ধুত্ব, আর আল্লাহর সঙ্গের অনুভূতি সব ভয় দূর করে দেয়।",
            sourceRef = "Quran 9:40 • Sahih al-Bukhari 3653",
            sourceUrl = "https://quran.com/9/40"
        ),
        NarratedIslamicStory(
            id = "story_15_makkah_umar",
            categoryEn = "Legacy of Mercy & Companions",
            categoryBn = "মক্কা বিজয় ও খিলাফত",
            titleEn = "Conquest of Makkah & Caliph Umar (RA) — Mercy & Servant Leadership",
            titleBn = "মক্কা বিজয়ের ক্ষমা ও উমর (রা.)-এর রাতের সেবা",
            arabicName = "فتح مكة • عمر بن الخطاب رضي الله عنه",
            arabicNameTransliteration = "Fath Makkah • Umar ibn al-Khattab Radiyallahu Anhu",
            eraOrder = 15,
            eraLabelEn = "Era 15 • 8 AH & Rightly-Guided Era",
            eraLabelBn = "অধ্যায় ১৫ • মক্কা বিজয় ও খিলাফত",
            storyEn = "When Prophet Muhammad ﷺ peacefully entered Makkah after years of persecution, he bowed his head in humility on his mount and declared general amnesty to his former enemies: 'Go, for you are free.' That Prophetic ethos shaped the Rightly-Guided Caliphs. Years later, Caliph Umar (RA) walked Madinah at midnight, discovered a mother boiling stones to soothe her hungry children, carried a heavy sack of flour on his own shoulders from the treasury, cooked their meal himself, and stayed until the children laughed and ate.",
            storyBn = "দীর্ঘ নির্যাতনের পর নবী মুহাম্মদ ﷺ যখন বিনা রক্তপাতে মক্কা বিজয় করলেন, তিনি বিনয়ে মাথা নত করে পূর্বের শত্রুদের সাধারণ ক্ষমা ঘোষণা করলেন: 'যাও, তোমরা মুক্ত।' সেই নববী শিক্ষাই খুলাফায়ে রাশেদীনকে গড়ে তুলেছিল—যেমন খলিফা উমর (রা.) গভীর রাতে মদিনায় ঘুরে ক্ষুধার্ত শিশুদের দেখে নিজ কাঁধে আটার বস্তা বয়ে এনে রান্না করে তাঁদের মুখে হাসি ফুটিয়েছিলেন।",
            lessonEn = "Victory is measured by humility and forgiveness, and true leadership is quiet service to those nobody else notices.",
            lessonBn = "বিজয়ের প্রকৃত সৌন্দর্য হলো বিনয় ও ক্ষমা, আর প্রকৃত নেতৃত্ব হলো অসহায় মানুষের নীরব সেবা।",
            sourceRef = "Sahih Muslim 1780 • 1829a",
            sourceUrl = "https://sunnah.com/muslim:1829a"
        )
    )
}

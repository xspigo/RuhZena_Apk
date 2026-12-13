package com.example.ruhzena.data.islamic

data class SurahAuthenticContext(
    val surahNumber: Int,
    val periodDetailEn: String,
    val periodDetailBn: String,
    val revelationBackgroundEn: String,
    val revelationBackgroundBn: String,
    val coreThemesEn: String,
    val coreThemesBn: String,
    val propheticVirtueEn: String = "",
    val propheticVirtueBn: String = "",
    val classicalSourceRef: String
) {
    val historicalBackgroundEn: String get() = revelationBackgroundEn
    val historicalBackgroundBn: String get() = revelationBackgroundBn
    val centralThemeEn: String get() = coreThemesEn
    val centralThemeBn: String get() = coreThemesBn
}

/**
 * 100% Built-In Offline Authentic Surah Context, Asbab al-Nuzul & Thematic Catalog for ALL 114 Surahs.
 * Rooted in classical Tafsir Ibn Kathir, Tafsir al-Jalalayn, Ma'arif al-Quran, and Sahih Hadith.
 * Zero internet connection required for any Surah from 1 (Al-Fatihah) to 114 (An-Nas).
 */
object SurahAuthenticContextCatalog {

    private data class CompactSurahInfo(
        val bgEn: String,
        val bgBn: String,
        val themeEn: String,
        val themeBn: String,
        val ref: String = "Tafsir Ibn Kathir • Ma'arif al-Quran"
    )

    private val full114Catalog: Map<Int, CompactSurahInfo> = mapOf(
        1 to CompactSurahInfo(
            bgEn = "Revealed in early Makkah as the first complete Surah. The Prophet ﷺ called it Umm al-Quran (Mother of the Book) and As-Sab' al-Mathani (The Seven Oft-Repeated Verses), recited in every Rak'ah of Salah.",
            bgBn = "মক্কী যুগের সূচনায় অবতীর্ণ প্রথম পূর্ণাঙ্গ সূরা। রাসূল ﷺ একে উম্মুল কুরআন ও আস-সাব'উল মাসানি বলেছেন; প্রতিটি নামাজের রাকাতে এটি পাঠ করা ফরজ।",
            themeEn = "Praise of Allah's mercy, Tawhid in worship, seeking sole help from Him, and praying for steadfastness upon the Straight Path.",
            themeBn = "আল্লাহর প্রশংসা, একমাত্র তাঁরই ইবাদত ও সাহায্য প্রার্থনা এবং সিরাতে মুস্তাকিমের উপর অবিচল থাকার দোয়া।",
            ref = "Sahih al-Bukhari 4474 • Tafsir Ibn Kathir"
        ),
        2 to CompactSurahInfo(
            bgEn = "The longest Surah of the Quran, revealed over the Madinan period after Hijrah. It lays the legal, moral, and spiritual foundations of the Muslim Ummah and contains Ayat al-Kursi (2:255) and the closing verses (2:285-286).",
            bgBn = "কুরআনের দীর্ঘতম সূরা, হিজরতের পর মদীনায় অবতীর্ণ। এতে মুসলিম উম্মাহর আইন, আখলাক ও আধ্যাত্মিক ভিত্তি, আয়াতুল কুরসি (২:২৫৫) ও শেষ দুই আয়াত (২:২৮৫-২৮৬) রয়েছে।",
            themeEn = "Guidance for the God-conscious (Muttaqun), lessons from Bani Isra'il, fasting, charity, family ethics, prohibition of Riba, and complete trust in Allah.",
            themeBn = "মুত্তাকিদের জন্য হিদায়াত, বনী ইসরাইলের ইতিহাস, রোজা, যাকাত, পারিবারিক ন্যায়বিচার, সুদ নিষিদ্ধকরণ এবং আল্লাহর ওপর পূর্ণ তাওয়াক্কুল।",
            ref = "Sahih Muslim 780 • Tafsir Ibn Kathir"
        ),
        3 to CompactSurahInfo(
            bgEn = "Revealed in Madinah around the Battle of Uhud and the arrival of the Najran delegation. Along with Al-Baqarah, the Prophet ﷺ named it one of the Az-Zahrawan (Two Radiant Ones) that intercede on Judgment Day.",
            bgBn = "মদীনায় উহুদ যুদ্ধ এবং নাজরান প্রতিনিধিদলের আগমনের প্রেক্ষাপটে অবতীর্ণ। রাসূল ﷺ সূরা বাকারা ও আলে ইমরানকে 'আয-যাহরাওয়ান' (দুটি উজ্জ্বল সূরা) বলেছেন।",
            themeEn = "Firmness in Tawhid, sincere dialogue with the People of the Book, unity upon Allah's rope, and resilience after trials such as Uhud.",
            themeBn = "তাওহিদে অবিচলতা, আহলে কিতাবের প্রতি সত্যের দাওয়াত, উম্মাহর ঐক্য এবং উহুদের মতো পরীক্ষার পর ধৈর্য ও দৃঢ়তা।",
            ref = "Sahih Muslim 804 • Tafsir Ibn Kathir"
        ),
        4 to CompactSurahInfo(
            bgEn = "Revealed in Madinah after the Battle of Uhud when many companions were martyred leaving widows and orphans. It established sweeping protections for women, orphans, and just inheritance.",
            bgBn = "উহুদ যুদ্ধের পর অনেক সাহাবি শহীদ হলে বিধবা ও এতিমদের অধিকার রক্ষায় মদীনায় অবতীর্ণ হয়। এতে নারী, এতিম ও ন্যায়সঙ্গত উত্তরাধিকার আইন নির্ধারিত হয়েছে।",
            themeEn = "Justice for orphans and women, family harmony, inheritance shares, fairness in testimony, and loyalty to the Messenger ﷺ.",
            themeBn = "এতিম ও নারীর অধিকার রক্ষা, পারিবারিক ন্যায়বিচার, মীরাস বণ্টন, সত্য সাক্ষ্য এবং রাসূল ﷺ-এর আনুগত্য।",
            ref = "Sahih al-Bukhari 4574 • Tafsir Ibn Kathir"
        ),
        5 to CompactSurahInfo(
            bgEn = "Among the very last Madinan Surahs revealed near the Farewell Pilgrimage. It contains verse 5:3 announcing the perfection of the religion of Islam and fulfillment of Allah's favor.",
            bgBn = "বিদায় হজের নিকটবর্তী সময়ে অবতীর্ণ শেষ দিকের মাদানী সূরা। এর ৩নং আয়াতে দ্বীন ইসলামের পরিপূর্ণতা ও আল্লাহর নেয়ামত সম্পূর্ণ হওয়ার ঘোষণা এসেছে।",
            themeEn = "Fulfilling covenants, Halal and Haram dietary laws, purity for Salah, impartial justice even toward adversaries, and truthfulness of previous scriptures.",
            themeBn = "অঙ্গীকার পূরণ, হালাল-হারামের বিধান, পবিত্রতা, শত্রুর প্রতিও ন্যায়বিচার এবং পূর্ববর্তী কিতাবসমূহের সত্যতা।",
            ref = "Sahih al-Bukhari 45 • Tafsir Ibn Kathir"
        ),
        6 to CompactSurahInfo(
            bgEn = "Revealed in Makkah nearly all at once in a single night escorted by seventy thousand angels, according to classical reports, answering pagan superstitions with clear rational proofs.",
            bgBn = "তাফসিরের বর্ণনা অনুযায়ী মক্কায় এক রাতেই প্রায় সম্পূর্ণ অবতীর্ণ হয় এবং সত্তর হাজার ফেরেশতা এর সাথে অবতরণ করেন। এটি মুশরিকদের কুসংস্কার খণ্ডন করে।",
            themeEn = "Absolute Oneness of Allah in creation and worship, Prophet Ibrahim's (AS) quest for truth, rejection of idolatry, and the ten universal moral commandments (6:151-153).",
            themeBn = "সৃষ্টি ও ইবাদতে আল্লাহর একত্ববাদ, হযরত ইবরাহীম (আ.)-এর সত্য অন্বেষণ, শিরক বর্জন এবং দশটি চিরন্তন নৈতিক নির্দেশনা।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        7 to CompactSurahInfo(
            bgEn = "A major late Makkan Surah recounting the spiritual struggle between truth and arrogance from Adam (AS) through Nuh, Hud, Salih, Lut, Shu'ayb, and Musa (AS).",
            bgBn = "মক্কী যুগের শেষ ভাগে অবতীর্ণ বিশাল সূরা, যেখানে হযরত আদম (আ.) থেকে নূহ, হূদ, সালিহ, লূত, শুয়াইব ও মূসা (আ.)-এর মাধ্যমে সত্য ও অহংকারের দ্বন্দ্ব তুলে ধরা হয়েছে।",
            themeEn = "Humility versus Satan's arrogance, the covenant of Alast (7:172), Allah's Beautiful Names (Al-Asma al-Husna), and the people of Al-A'raf.",
            themeBn = "শয়তানের অহংকার বনাম বিনয়, আলাস্তু বিরাব্বিকুম-এর অঙ্গীকার, আল্লাহর সুন্দর নামসমূহ এবং আরাফবাসীদের অবস্থা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        8 to CompactSurahInfo(
            bgEn = "Revealed in Madinah immediately following the decisive victory at the Battle of Badr (2 AH), explaining that true victory belongs solely to Allah and organizing ethical rules of warfare.",
            bgBn = "২য় হিজরিতে বদরের ঐতিহাসিক বিজয়ের পরপরই মদীনায় অবতীর্ণ হয়। এতে বিজয়ের কৃতিত্ব একমাত্র আল্লাহর এবং যুদ্ধের নৈতিক নীতিমালা বর্ণিত হয়েছে।",
            themeEn = "Spiritual preparation, reliance on Allah, unity of hearts, fair distribution of spoils, and honoring treaties and peace.",
            themeBn = "আধ্যাত্মিক প্রস্তুতি, আল্লাহর ওপর ভরসা, মুমিনদের হৃদয়ের ঐক্য, গনিমতের ন্যায়সঙ্গত বণ্টন এবং শান্তি ও চুক্তি রক্ষা।",
            ref = "Sahih al-Bukhari 4645 • Tafsir Ibn Kathir"
        ),
        9 to CompactSurahInfo(
            bgEn = "Revealed in 9 AH around the Expedition of Tabuk. Uniquely among all 114 Surahs, it begins without Bismillah because it opens with a formal disavowal of violated treaties while calling to sincere repentance.",
            bgBn = "৯ম হিজরিতে তাবুক অভিযানের প্রেক্ষাপটে অবতীর্ণ। কুরআনের একমাত্র সূরা যা বিসমিল্লাহ ছাড়া শুরু হয়েছে, কারণ এতে চুক্তি ভঙ্গকারীদের সাথে সম্পর্কচ্ছেদের ঘোষণা ও তাওবার আহ্বান রয়েছে।",
            themeEn = "Sincere repentance (At-Tawbah), exposing hypocrisy, honoring faithful covenants, the eight categories of Zakah (9:60), and sacrificing in Allah's cause.",
            themeBn = "খাঁটি তাওবা, মুনাফিকি উন্মোচন, অঙ্গীকার রক্ষা, যাকাতের আটটি খাত (৯:৬০) এবং আল্লাহর পথে ত্যাগ স্বীকার।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Qurtubi"
        ),
        10 to CompactSurahInfo(
            bgEn = "Revealed in late Makkah when opposition intensified. Named after Prophet Yunus (AS) whose entire nation repented in time and was spared punishment through Allah's vast mercy.",
            bgBn = "মক্কী যুগের শেষদিকে বিরোধিতা তীব্র হলে অবতীর্ণ হয়। হযরত ইউনুস (আ.)-এর নামে নামকরণ করা হয়েছে, যাঁর সমগ্র জাতি তাওবা করে আল্লাহর রহমতে শাস্তি থেকে রক্ষা পেয়েছিল।",
            themeEn = "The Quran as healing for hearts (10:57), cosmic signs of Allah's sovereignty, lessons from Nuh, Musa, and Yunus (AS), and never despairing of repentance.",
            themeBn = "অন্তরের আরোগ্য হিসেবে কুরআন (১০:৫৭), সৃষ্টিজগতে আল্লাহর নিদর্শন এবং তাওবার মাধ্যমে রহমত লাভের আশা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        11 to CompactSurahInfo(
            bgEn = "Revealed in Makkah during the Year of Sorrow to console the Prophet ﷺ. He famously said, 'Hud and its sister Surahs have turned my hair gray,' due to its profound command to remain upright (11:112).",
            bgBn = "মক্কায় শোকের বছরে রাসূল ﷺ-কে সান্ত্বনা দিতে অবতীর্ণ। এতে সরল পথে অবিচল থাকার কঠোর নির্দেশের (১১:১১২) কারণে রাসূল ﷺ বলেছিলেন, 'সূরা হূদ ও এর সমতুল্য সূরাগুলো আমাকে বৃদ্ধ করে দিয়েছে।'",
            themeEn = "Steadfastness (Istiqamah), stories of seven messengers confronting corrupt societies, justice in trade, and Allah's promise that good deeds erase bad deeds (11:114).",
            themeBn = "দ্বীনের ওপর অবিচলতা (ইস্তিকামাত), সাতজন নবীর দাওয়াত, ব্যবসায় সততা এবং নেক আমল দ্বারা গুনাহ মোচন (১১:১১৪)।",
            ref = "Jami at-Tirmidhi 3297 • Tafsir Ibn Kathir"
        ),
        12 to CompactSurahInfo(
            bgEn = "Revealed in Makkah during the Year of Sorrow after the passing of Khadijah (RA) and Abu Talib. Allah calls it Ahsan al-Qasas (the Best of Stories) to comfort the Prophet ﷺ with the triumph of patience.",
            bgBn = "হযরত খাদিজা (রা.) ও আবু তালিবের ইন্তেকালের পর শোকের বছরে মক্কায় অবতীর্ণ। আল্লাহ একে 'আহসানুল কাসাস' (সর্বোত্তম কাহিনী) বলেছেন ধৈর্যের বিজয়ের দৃষ্টান্ত হিসেবে।",
            themeEn = "Beautiful patience (Sabrun Jamil), chastity under temptation, forgiving those who wronged you, and trusting Allah's hidden wisdom in every trial.",
            themeBn = "সুন্দর ধৈর্য (সবরে জামীল), প্রলোভনের বিপরীতে পবিত্রতা, অন্যায়কারীদের ক্ষমা করা এবং প্রতিটি পরীক্ষায় আল্লাহর গোপন হিকমতের ওপর ভরসা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        13 to CompactSurahInfo(
            bgEn = "A deeply contemplative Surah connecting the majesty of thunder, rain, and mountains with the tranquility of the human heart. Contains the beloved verse 13:28 on Dhikr bringing peace to hearts.",
            bgBn = "বজ্র, বৃষ্টি ও পর্বতমালার মহিমার সাথে মানব হৃদয়ের প্রশান্তিকে যুক্তকারী গভীর ভাবগম্ভীর সূরা। এতে আল্লাহর স্মরণে অন্তর প্রশান্ত হওয়ার বিখ্যাত আয়াত (১৩:২৮) রয়েছে।",
            themeEn = "Certainty through Allah's signs in nature, inner peace through remembrance of Allah (Dhikr), personal responsibility for change (13:11), and repelling evil with good.",
            themeBn = "প্রকৃতিতে আল্লাহর নিদর্শন, আল্লাহর যিকিরে হৃদয়ের প্রশান্তি (১৩:২৮), আত্মপরিবর্তনের দায়িত্ব এবং ভালো কাজ দিয়ে মন্দ প্রতিহত করা।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        14 to CompactSurahInfo(
            bgEn = "Revealed in Makkah to bring humanity from darkness into light. Culminates in the moving supplications of Prophet Ibrahim (AS) for Makkah, gratitude, steadfast Salah, and forgiveness for parents and believers.",
            bgBn = "মানবজাতিকে অন্ধকার থেকে আলোয় আনার বার্তা নিয়ে মক্কায় অবতীর্ণ। এতে হযরত ইবরাহীম (আ.)-এর মক্কা, কৃতজ্ঞতা, নামাজ ও পিতা-মাতার ক্ষমার হৃদয়স্পর্শী দোয়াগুলো রয়েছে।",
            themeEn = "Gratitude increases blessings (14:7), the parable of a good word like a deeply rooted tree (14:24), warning against ingratitude, and heartfelt Dua.",
            themeBn = "কৃতজ্ঞতায় নেয়ামত বৃদ্ধি (১৪:৭), উত্তম কথার উপমা, অকৃতজ্ঞতার পরিণাম এবং হযরত ইবরাহীম (আ.)-এর দোয়া।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        15 to CompactSurahInfo(
            bgEn = "Revealed in Makkah during intense mockery against the Prophet ﷺ. Contains Allah's eternal guarantee to protect the Quran from any alteration (15:9).",
            bgBn = "মক্কায় রাসূল ﷺ-এর প্রতি তীব্র বিদ্রূপের সময়ে অবতীর্ণ। এর ৯নং আয়াতে আল্লাহ নিজেই কুরআনকে চিরকাল সংরক্ষণের প্রতিশ্রুতি দিয়েছেন।",
            themeEn = "Divine preservation of the Quran, lessons from ancient civilizations of Al-Hijr, mercy as Allah's defining attribute, and worshiping Allah until certainty (death) arrives (15:99).",
            themeBn = "কুরআনের চিরন্তন সংরক্ষণ, হিজরবাসীর পরিণতি, আল্লাহর ক্ষমাশীলতা এবং মৃত্যু পর্যন্ত তাঁর ইবাদতে অবিচল থাকা (১৫:৯৯)।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        16 to CompactSurahInfo(
            bgEn = "Known as 'Surah an-Ni'am' (Surah of Blessings), revealed in late Makkah. Highlights countless everyday gifts from Allah—including the honeybee's divine inspiration—to awaken gratitude and reflection.",
            bgBn = "মক্কী যুগের শেষ ভাগে অবতীর্ণ এই সূরাকে 'সূরাতুন নি'আম' (নেয়ামতের সূরা) বলা হয়। এতে মৌমাছিসহ অসংখ্য নেয়ামতের বিবরণ দিয়ে কৃতজ্ঞতা ও চিন্তার আহ্বান জানানো হয়েছে।",
            themeEn = "Counting Allah's innumerable blessings, inviting to Islam with wisdom and gentle speech (16:125), justice and excellence (Ihsan, 16:90), and patience.",
            themeBn = "আল্লাহর অগণিত নেয়ামত, প্রজ্ঞা ও সুন্দর উপদেশের মাধ্যমে দাওয়াত (১৬:১২৫), ন্যায় ও ইহসান (১৬:৯০) এবং ধৈর্য।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        17 to CompactSurahInfo(
            bgEn = "Revealed in Makkah shortly after the miraculous Night Journey (Al-Isra) from Masjid al-Haram to Masjid al-Aqsa and the Ascension (Al-Mi'raj) where the five daily prayers were gifted.",
            bgBn = "মসজিদুল হারাম থেকে মসজিদুল আকসায় অলৌকিক নৈশভ্রমণ (ইসরা) এবং মেরাজের পরপরই মক্কায় অবতীর্ণ হয়, যেখানে পাঁচ ওয়াক্ত নামাজ ফরজ করা হয়েছিল।",
            themeEn = "Honor of Masjid al-Aqsa, kindness and humility toward parents (17:23-24), moral code of society, Tahajjud prayer, and the Quran as mercy and healing (17:82).",
            themeBn = "মসজিদুল আকসার মর্যাদা, পিতা-মাতার প্রতি সদ্ব্যবহার (১৭:২৩-২৪), সমাজের নৈতিক নীতিমালা, তাহাজ্জুদ ও আরোগ্য হিসেবে কুরআন।",
            ref = "Sahih al-Bukhari 3887 • Tafsir Ibn Kathir"
        ),
        18 to CompactSurahInfo(
            bgEn = "Revealed in Makkah when Quraysh sought three test questions from scholars in Madinah (Youths of the Cave, Dhul-Qarnayn, and the Spirit). The Prophet ﷺ recommended reciting it every Friday as a spiritual light.",
            bgBn = "মক্কায় কুরাইশরা আসহাবে কাহফ ও যুলকারনাইন সম্পর্কে প্রশ্ন করলে তার উত্তরে অবতীর্ণ হয়। রাসূল ﷺ প্রতি জুমআয় এটি পাঠ করার নির্দেশ দিয়েছেন।",
            themeEn = "Protection against the four major trials: faith (People of the Cave), wealth (Two Gardens), knowledge (Musa & Khidr), and power (Dhul-Qarnayn).",
            themeBn = "চারটি বড় ফিতনা থেকে সুরক্ষা: ঈমান (আসহাবে কাহফ), সম্পদ (দুই বাগান), জ্ঞান (মূসা ও খিজির) এবং ক্ষমতা (যুলকারনাইন)।",
            ref = "Sahih Muslim 809 • Tafsir Ibn Kathir"
        ),
        19 to CompactSurahInfo(
            bgEn = "Revealed in Makkah before the First Migration to Abyssinia. Ja'far ibn Abi Talib (RA) recited its opening verses before King Negus, moving the Christian king to tears and securing refuge for the Muslims.",
            bgBn = "হাবশায় প্রথম হিজরতের আগে মক্কায় অবতীর্ণ। হযরত জাফর ইবনে আবি তালিব (রা.) বাদশাহ নাজাশির দরবারে এর আয়াতগুলো পাঠ করলে তিনি অশ্রুসিক্ত হন এবং মুসলিমদের আশ্রয় দেন।",
            themeEn = "Allah's boundless mercy (Ar-Rahman), miracles of Zakariyya, Yahya, Maryam, and Isa (AS), tender call of Ibrahim (AS) to his father, and eternal love for the righteous.",
            themeBn = "আল্লাহর অসীম রহমত, যাকারিয়া, ইয়াহইয়া, মারিয়াম ও ঈসা (আ.)-এর মুজিযা এবং সৎকর্মশীলদের প্রতি আল্লাহর ভালোবাসা।",
            ref = "Musnad Ahmad • Tafsir Ibn Kathir"
        ),
        20 to CompactSurahInfo(
            bgEn = "Revealed in early Makkah. Hearing its opening verses in his sister Fatimah's house famously softened the heart of Umar ibn al-Khattab (RA), leading directly to his acceptance of Islam.",
            bgBn = "মক্কী যুগের শুরুতে অবতীর্ণ। বোন ফাতিমা (রা.)-এর গৃহে এর সূচনা আয়াতগুলো শুনে হযরত উমর ইবনুল খাত্তাব (রা.)-এর হৃদয় বিগলিত হয় এবং তিনি ইসলাম গ্রহণ করেন।",
            themeEn = "The Quran revealed for ease not distress, detailed mission of Musa (AS) before Pharaoh, prayer for beneficial knowledge (20:114), and guarding Salah within the family.",
            themeBn = "কুরআন কষ্টের জন্য নয় বরং রহমত, মূসা (আ.)-এর দাওয়াত, জ্ঞান বৃদ্ধির দোয়া (২০:১১৪) এবং পরিবারকে নামাজের আদেশ।",
            ref = "Sirat Ibn Hisham • Tafsir Ibn Kathir"
        ),
        21 to CompactSurahInfo(
            bgEn = "Revealed in Makkah reminding heedless humanity that the Hour of Reckoning draws near, while uniting the stories of sixteen Prophets in one continuous brotherhood of Tawhid.",
            bgBn = "গাফেল মানবজাতিকে হিসাবের দিন নিকটবর্তী হওয়ার স্মরণ করিয়ে মক্কায় অবতীর্ণ হয় এবং ষোলজন নবীর একত্ববাদের অভিন্ন বার্তা তুলে ধরে।",
            themeEn = "Brotherhood of all Prophets, Prophet Yunus's (AS) rescue Dua (21:87), Prophet Ayyub's (AS) patience, and Muhammad ﷺ sent as Mercy to all the worlds (21:107).",
            themeBn = "সকল নবীর অভিন্ন দাওয়াত, ইউনুস (আ.)-এর দোয়া (২১:৮৭), আইয়ূব (আ.)-এর ধৈর্য এবং বিশ্ববাসীর রহমত হিসেবে রাসূল ﷺ (২১:১০৭)।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        22 to CompactSurahInfo(
            bgEn = "Revealed across the transition from Makkah to Madinah. It contains the first permission for oppressed believers to defend themselves and honors the sacred rites of Hajj proclaimed by Ibrahim (AS).",
            bgBn = "মক্কা ও মদীনার সন্ধিক্ষণে অবতীর্ণ। এতে নিপীড়িত মুমিনদের আত্মরক্ষার প্রথম অনুমতি এবং হযরত ইবরাহীম (আ.) কর্তৃক ঘোষিত হজের পবিত্র বিধান বর্ণিত হয়েছে।",
            themeEn = "Awe of the Day of Resurrection, spiritual devotion behind Hajj and Qurbani (22:37 — piety reaches Allah, not meat or blood), and humility before the Creator.",
            themeBn = "কিয়ামতের ভয়াবহতা, হজ ও কুরবানির আধ্যাত্মিক তাৎপর্য (আল্লাহর কাছে তাকওয়াই পৌঁছায়, ২২:৩৭) এবং বিনয়।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Qurtubi"
        ),
        23 to CompactSurahInfo(
            bgEn = "Revealed in Makkah opening with a breathtaking portrait of successful believers (Al-Mu'minun). When asked about the character of the Prophet ﷺ, scholars pointed to its opening ten verses.",
            bgBn = "মক্কায় অবতীর্ণ এই সূরার শুরুতেই সফল মুমিনদের সাতটি গুণাবলি বর্ণিত হয়েছে। রাসূল ﷺ-এর চরিত্র সম্পর্কে জানতে চাইলে আলেমরা এর প্রথম দশ আয়াতের কথা উল্লেখ করেন।",
            themeEn = "Traits of successful believers (Khushu in Salah, avoiding idle talk, Zakah, modesty, keeping trusts), stages of human creation, and accountability.",
            themeBn = "সফল মুমিনদের গুণাবলি (নামাজে একাগ্রতা, অনর্থক কথা বর্জন, যাকাত, লজ্জাশীলতা, আমানত রক্ষা) ও মানবসৃষ্টির স্তরসমূহ।",
            ref = "Jami at-Tirmidhi 3173 • Tafsir Ibn Kathir"
        ),
        24 to CompactSurahInfo(
            bgEn = "Revealed in Madinah following the slander incident (Al-Ifk), completely vindicating Mother of the Believers Aishah (RA) and establishing crystal-clear laws of social dignity, privacy, and purity.",
            bgBn = "মদীনায় ইফকের ঘটনার পর উম্মুল মুমিনীন আয়েশা (রা.)-এর পবিত্রতা ঘোষণা এবং সামাজিক শালীনতা, গোপনীয়তা ও পবিত্রতার বিধান নিয়ে অবতীর্ণ হয়।",
            themeEn = "Protecting honor against slander, etiquette of entering homes, lowering the gaze and modesty, and the sublime Parable of Allah's Light (Ayat an-Nur, 24:35).",
            themeBn = "অপবাদ থেকে সম্মান রক্ষা, ঘরে প্রবেশের আদব, দৃষ্টি সংযত ও শালীনতা এবং আল্লাহর নূরের অনন্য উপমা (আয়াতুন নূর, ২৪:৩৫)।",
            ref = "Sahih al-Bukhari 4750 • Tafsir Ibn Kathir"
        ),
        25 to CompactSurahInfo(
            bgEn = "Revealed in Makkah answering doubts about why the Quran was revealed gradually and why the Messenger ﷺ walked in markets like any human. Closes with the glowing portrait of Ibad ar-Rahman (Servants of the Most Merciful).",
            bgBn = "কুরআন কেন ধাপে ধাপে অবতীর্ণ হলো এবং রাসূল ﷺ কেন সাধারণ মানুষের মতো চলেন—এসব প্রশ্নের জবাবে মক্কায় অবতীর্ণ। শেষে ইবাদুর রহমান-এর গুণাবলি বর্ণিত হয়েছে।",
            themeEn = "The Quran as Al-Furqan (Criterion between truth and falsehood), humility and peace of Ibad ar-Rahman (25:63-77), sincere repentance transforming bad deeds into good.",
            themeBn = "সত্য-মিথ্যার পার্থক্যকারী ফুরকান, ইবাদুর রহমান-এর বিনয় ও চরিত্র (২৫:৬৩-৭৭) এবং খাঁটি তাওবার সুফল।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        26 to CompactSurahInfo(
            bgEn = "Revealed in mid-Makkah to console the Prophet ﷺ who nearly grieved himself over his people's refusal to believe, narrating seven prophetic missions ending with the refrain of Allah's Might and Mercy.",
            bgBn = "মক্কী যুগের মধ্যভাগে জাতির অবিশ্বাসে ব্যথিত রাসূল ﷺ-কে সান্ত্বনা দিতে অবতীর্ণ হয়, যেখানে সাতজন নবীর দাওয়াত ও আল্লাহর মহিমা ও রহমতের বিবরণ রয়েছে।",
            themeEn = "Bringing a sound heart (Qalbun Salim, 26:89) to Allah, distinguishing divine revelation from poetry, and steadfastly conveying truth without seeking worldly reward.",
            themeBn = "আল্লাহর কাছে কলবে সালীম (বিশুদ্ধ অন্তর, ২৬:৮৯) নিয়ে উপস্থিত হওয়া এবং কুরআন ও কবিতার মৌলিক পার্থক্য।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        27 to CompactSurahInfo(
            bgEn = "Revealed in Makkah highlighting how even the humblest creature—an ant warning its colony—recognizes virtue and gratitude, alongside the wisdom of Dawud and Sulayman (AS) and the Queen of Sheba.",
            bgBn = "মক্কায় অবতীর্ণ এই সূরায় একটি ক্ষুদ্র পিঁপড়ার প্রজ্ঞা, হযরত দাউদ ও সুলাইমান (আ.)-এর কৃতজ্ঞতা এবং সাবার রানী বিলকিসের ঈমান আনার কাহিনী বর্ণিত হয়েছে।",
            themeEn = "Gratitude for knowledge and authority (27:19, 27:40), answering the distressed caller (27:62), and recognizing Allah's perfection across creation.",
            themeBn = "জ্ঞান ও ক্ষমতার জন্য কৃতজ্ঞতা (২৭:১৯, ৪০), আর্তের ডাকে আল্লাহর সাড়া (২৭:৬২) এবং সৃষ্টির নিখুঁত শৃঙ্খলা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        28 to CompactSurahInfo(
            bgEn = "Revealed shortly before Hijrah to reassure the persecuted believers in Makkah through the detailed journey of Musa (AS)—from a fragile basket on the Nile to liberation—and the downfall of arrogant Qarun.",
            bgBn = "হিজরতের ঠিক আগে মক্কার নিপীড়িত মুমিনদের আশ্বস্ত করতে অবতীর্ণ। এতে নীল নদে ভাসমান শিশু মূসা (আ.)-এর মুক্তি এবং অহংকারী কারূনের পতনের বিবরণ রয়েছে।",
            themeEn = "Allah's protection over the vulnerable, humble Dua in hardship (28:24), balance between worldly work and the Hereafter (28:77), and shunning arrogance of wealth.",
            themeBn = "অসহায়দের প্রতি আল্লাহর সাহায্য, বিপদে বিনীত দোয়া (২৮:২৪), দুনিয়া ও আখিরাতের ভারসাম্য (২৮:৭৭) এবং সম্পদের অহংকার বর্জন।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        29 to CompactSurahInfo(
            bgEn = "Revealed in late Makkah when believers faced harsh persecution and social pressure. Opens by reminding them that true faith is proven through trials just as earlier communities were tested.",
            bgBn = "মক্কী যুগের শেষ ভাগে মুমিনদের ওপর তীব্র নির্যাতনের সময়ে অবতীর্ণ। শুরুতেই স্মরণ করিয়ে দেওয়া হয়েছে যে পূর্ববর্তী উম্মতদের মতো ঈমানদারদেরও পরীক্ষার মাধ্যমে যাচাই করা হয়।",
            themeEn = "Steadfastness under test, fragility of relying on anything besides Allah (like a spider's web, 29:41), Salah preventing immorality (29:45), and Allah guiding those who strive for Him (29:69).",
            themeBn = "পরীক্ষায় অবিচলতা, আল্লাহ ছাড়া অন্য ভরসার দুর্বলতা (মাকড়সার জাল, ২৯:৪১), নামাজের শোধনী শক্তি (২৯:৪৫) এবং আল্লাহর পথে প্রচেষ্টায় হিদায়াত (২৯:৬৯)।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        30 to CompactSurahInfo(
            bgEn = "Revealed in Makkah after the Persian defeat of the Byzantines (c. 615 CE), miraculously prophesying that the Byzantines would triumph again within 3–9 years—fulfilled precisely at the time of Badr.",
            bgBn = "মক্কায় পারস্যের হাতে রোমানদের পরাজয়ের পর (প্রায় ৬১৫ খ্রি.) অবতীর্ণ হয় এবং বিস্ময়করভাবে ৩ থেকে ৯ বছরের মধ্যে রোমানদের বিজয়ের ভবিষ্যদ্বাণী করে, যা অক্ষরে অক্ষরে সত্য হয়।",
            themeEn = "Accuracy of Quranic prophecy, signs of Allah in spouses, love, mercy, and diversity of languages (30:21-22), preserving human Fitrah (30:30), and charity over usury.",
            themeBn = "কুরআনের সত্য ভবিষ্যদ্বাণী, দাম্পত্য ভালোবাসা ও ভাষার বৈচিত্র্যে আল্লাহর নিদর্শন (৩০:২১-২২), ফিতরাত রক্ষা এবং সুদের পরিবর্তে সদকা।",
            ref = "Jami at-Tirmidhi 3193 • Tafsir Ibn Kathir"
        ),
        31 to CompactSurahInfo(
            bgEn = "Revealed in Makkah featuring the timeless counsel of the wise righteous sage Luqman to his son—covering creed, gratitude to parents, Salah, humility, and gentle speech.",
            bgBn = "মক্কায় অবতীর্ণ এই সূরায় প্রজ্ঞাবান লুকমান (আ.)-এর তাঁর পুত্রের প্রতি চিরন্তন উপদেশ—তাওহিদ, পিতা-মাতার প্রতি কৃতজ্ঞতা, নামাজ, বিনয় ও কোমল আচরণ—বর্ণিত হয়েছে।",
            themeEn = "Parenting with wisdom, honoring parents while staying true to Tawhid (31:14-15), walking humbly without arrogance (31:18-19), and the five unseen realities known only to Allah (31:34).",
            themeBn = "প্রজ্ঞাপূর্ণ সন্তান প্রতিপালন, পিতা-মাতার সম্মান, অহংকারমুক্ত বিনয়ী চলাফেরা (৩১:১৮-১৯) এবং গায়েবের পাঁচটি চাবিকাঠি।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        32 to CompactSurahInfo(
            bgEn = "Revealed in Makkah; the Prophet ﷺ regularly recited As-Sajdah together with Al-Mulk before sleeping and in Fajr on Fridays because of its stirring reminder of creation and night devotion.",
            bgBn = "মক্কায় অবতীর্ণ; রাসূল ﷺ ঘুমানোর আগে সূরা মুলকের সাথে এবং জুমআর ফজরে নিয়মিত এটি তিলাওয়াত করতেন সৃষ্টিতত্ত্ব ও রাতের ইবাদতের স্মরণ হিসেবে।",
            themeEn = "Truth of revelation without doubt, believers rising from their beds for night prayer and charity (32:16-17), and the hidden joy prepared in Paradise.",
            themeBn = "কুরআনের নিঃসন্দেহ সত্যতা, রাতের তাহাজ্জুদ ও দানশীল মুমিনদের মর্যাদা (৩২:১৬-১৭) এবং জান্নাতের গোপন নেয়ামত।",
            ref = "Sahih al-Bukhari 891 • Jami at-Tirmidhi 2892"
        ),
        33 to CompactSurahInfo(
            bgEn = "Revealed in Madinah around the Battle of the Trench (Al-Ahzab, 5 AH), when allied tribes besieged the city. It honors the resilience of the believers, the noble status of the Prophet ﷺ, and family ethics.",
            bgBn = "৫ম হিজরিতে খন্দক (আহযাব) যুদ্ধের প্রেক্ষাপটে মদীনায় অবতীর্ণ, যখন সম্মিলিত বাহিনী মদীনা অবরোধ করেছিল। এতে মুমিনদের দৃঢ়তা ও রাসূল ﷺ-এর মর্যাদা বর্ণিত হয়েছে।",
            themeEn = "The Prophet ﷺ as the finest role model (Uswatun Hasanah, 33:21), sending Salawat upon him (33:56), equality of believing men and women in reward (33:35), and guarding speech.",
            themeBn = "উত্তম আদর্শ হিসেবে রাসূল ﷺ (৩৩:২১), তাঁর ওপর দরূদ পাঠ (৩৩:৫৬), মুমিন নারী-পুরুষের সমান পুরস্কার (৩৩:৩৫) এবং সত্য কথা বলা।",
            ref = "Tafsir Ibn Kathir • Sahih al-Bukhari"
        ),
        34 to CompactSurahInfo(
            bgEn = "Revealed in Makkah contrasting the gratitude of Prophets Dawud and Sulayman (AS) with the ingratitude of the prosperous kingdom of Saba (Sheba) whose dam collapsed when they turned away from Allah.",
            bgBn = "মক্কায় অবতীর্ণ এই সূরায় হযরত দাউদ ও সুলাইমান (আ.)-এর কৃতজ্ঞতার বিপরীতে সাবার সমৃদ্ধ রাজ্যের অকৃতজ্ঞতা ও ধ্বংসের শিক্ষা তুলে ধরা হয়েছে।",
            themeEn = "True gratitude shown through action ('Work, O family of Dawud, in gratitude', 34:13), charity replenished by Allah (34:39), and pausing to reflect sincerely for Allah (34:46).",
            themeBn = "কাজের মাধ্যমে কৃতজ্ঞতা প্রকাশ (৩৪:১৩), আল্লাহর পথে দানের প্রতিদান (৩৪:৩৯) এবং আল্লাহর সন্তুষ্টির জন্য গভীর চিন্তা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        35 to CompactSurahInfo(
            bgEn = "Revealed in Makkah opening with praise of Allah as Fatir (Originator of the heavens and earth). Reassures believers that whatever mercy Allah opens for a person, none can withhold (35:2).",
            bgBn = "আসমান ও জমিনের স্রষ্টা (ফাতির) আল্লাহর প্রশংসা দিয়ে মক্কায় অবতীর্ণ। এটি মুমিনদের আশ্বস্ত করে যে আল্লাহ যে রহমত উন্মুক্ত করেন তা কেউ আটকে রাখতে পারে না (৩৫:২)।",
            themeEn = "Unstoppable mercy of Allah, recognizing Satan as an open enemy, scholars who truly revere Allah (35:28), and the enduring commerce of reciting Quran, Salah, and charity (35:29).",
            themeBn = "আল্লাহর অপ্রতিরোধ্য রহমত, শয়তানের শত্রুতা, জ্ঞানীদের আল্লাহভীতি (৩৫:২৮) এবং কুরআন, নামাজ ও দানের লাভজনক ব্যবসা (৩৫:২৯)।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        36 to CompactSurahInfo(
            bgEn = "Revealed in Makkah during intense rejection of the Prophet's ﷺ message. Known throughout Islamic scholarship as the Heart of the Quran for crystallizing Tawhid, Prophethood, and Resurrection with unforgettable clarity.",
            bgBn = "মক্কায় দাওয়াতের প্রতি তীব্র বিরোধিতার সময়ে অবতীর্ণ। তাওহিদ, রিসালাত ও পুনরুত্থানের অনন্য উপস্থাপনার কারণে আলেমরা একে কুরআনের হৃদয় বলে অভিহিত করেন।",
            themeEn = "Confirmation of Muhammad's ﷺ messengership, the courageous believer of Antioch, cosmic precision of sun and moon, Paradise greeting 'Salam', and Allah's command 'Kun fa-yakun' (Be, and it is).",
            themeBn = "নবুওয়াতের সত্যতা, আন্তাকিয়ার মুমিন ব্যক্তির ত্যাগ, সূর্য-চন্দ্রের শৃঙ্খলা, জান্নাতের সালাম এবং 'কুন ফায়াকুন'-এর মহিমা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        37 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by the angels lined in ranks of pure worship. Recounts the profound devotion of Nuh, Ibrahim (and the great sacrifice of Ismail), Musa, Harun, Ilyas, Lut, and Yunus (AS).",
            bgBn = "সারিবদ্ধ ইবাদতরত ফেরেশতাদের শপথ দিয়ে মক্কায় অবতীর্ণ। এতে নূহ, ইবরাহীম ও ইসমাইল (আ.)-এর কুরবানি এবং অন্যান্য নবীদের নিষ্ঠা বর্ণিত হয়েছে।",
            themeEn = "Purity of angelic worship, Prophet Ibrahim's (AS) ultimate submission and the origins of Eid al-Adha sacrifice, and eternal peace upon the Messengers.",
            themeBn = "ফেরেশতাদের নিষ্ঠাপূর্ণ ইবাদত, হযরত ইবরাহীম ও ইসমাইল (আ.)-এর আত্মসমর্পণ ও কুরবানির ইতিহাস এবং নবীদের ওপর শান্তি।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        38 to CompactSurahInfo(
            bgEn = "Revealed in Makkah when Quraysh leaders marveled at the call to worship One God alone. Teaches humility and repentance through the lives of Prophets Dawud, Sulayman, and Ayyub (AS) contrasted with Iblis.",
            bgBn = "মক্কায় কুরাইশ নেতারা এক আল্লাহর ইবাদতের দাওয়াতে বিস্ময় প্রকাশ করলে অবতীর্ণ হয়। দাউদ, সুলাইমান ও আইয়ূব (আ.)-এর তাওবা ও ধৈর্যের শিক্ষা তুলে ধরে।",
            themeEn = "Reflecting deeply on the blessed Quran (38:29), swift repentance of Dawud (AS), gratitude of Sulayman (AS), perseverance of Ayyub (AS), and warning against pride.",
            themeBn = "বরকতময় কুরআন নিয়ে তাদাব্বুর বা গভীর চিন্তা (৩৮:২৯), দ্রুত তাওবা, ধৈর্য এবং অহংকার থেকে সতর্কতা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        39 to CompactSurahInfo(
            bgEn = "Revealed in Makkah emphasizing pure sincerity (Ikhlas) in religion. Contains verse 39:53—widely described by scholars as the most hopeful verse in the entire Quran—promising forgiveness for all sins upon repentance.",
            bgBn = "দ্বীনের প্রতি খাঁটি নিষ্ঠা (ইখলাস) শেখাতে মক্কায় অবতীর্ণ। এর ৫৩নং আয়াতকে কুরআনের সর্বাধিক আশাজাগানিয়া আয়াত বলা হয়, যেখানে তাওবাকারীর সকল গুনাহ ক্ষমার প্রতিশ্রুতি রয়েছে।",
            themeEn = "Sincere devotion solely to Allah, never despairing of Allah's mercy (39:53), contrast between the knowledgeable and the ignorant (39:9), and the groups (Az-Zumar) entering Paradise.",
            themeBn = "একমাত্র আল্লাহর জন্য খাঁটি ইবাদত, আল্লাহর রহমত থেকে নিরাশ না হওয়া (৩৯:৫৩), জ্ঞানের মর্যাদা এবং জান্নাতবাসীদের দলসমূহ।",
            ref = "Sahih al-Bukhari 4810 • Tafsir Ibn Kathir"
        ),
        40 to CompactSurahInfo(
            bgEn = "The first of the seven Ha-Mim Surahs revealed in Makkah. Celebrates Allah as Ghafir (Forgiver of Sin) and recounts the courageous hidden believer in Pharaoh's court who defended Prophet Musa (AS) with wisdom.",
            bgBn = "মক্কায় অবতীর্ণ সাতটি 'হা-মীম' সূরার প্রথমটি। এতে ক্ষমাশীল (গাফির) আল্লাহর গুণাবলি এবং ফিরাউনের দরবারে গোপন মুমিন ব্যক্তির সাহসী সত্য ভাষণ বর্ণিত হয়েছে।",
            themeEn = "Angels praying for believers' forgiveness (40:7-9), entrusting one's affairs completely to Allah (40:44), and Allah's direct promise to answer Dua ('Call upon Me; I will respond to you', 40:60).",
            themeBn = "মুমিনদের জন্য ফেরেশতাদের ক্ষমা প্রার্থনা (৪০:৭-৯), আল্লাহর ওপর সব বিষয় সোপর্দ করা এবং দোয়া কবুলের প্রত্যক্ষ প্রতিশ্রুতি (৪০:৬০)।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        41 to CompactSurahInfo(
            bgEn = "Revealed in Makkah when Utbah ibn Rabi'ah tried to negotiate with the Prophet ﷺ; hearing its opening verses stunned him into silence. Teaches the beauty of steadfast faith and answering hostility with excellence.",
            bgBn = "মক্কায় উতবা ইবনে রাবিয়া রাসূল ﷺ-এর সাথে আপস করতে এলে এর আয়াতগুলো শুনে সে স্তব্ধ হয়ে যায়। এতে দৃঢ় ঈমান ও উত্তম আচরণের শিক্ষা রয়েছে।",
            themeEn = "Angels descending with calm upon the steadfast (41:30), best speech being inviting to Allah and doing good (41:33), and repelling evil with what is better (41:34).",
            themeBn = "অবিচল মুমিনদের প্রতি ফেরেশতাদের সুসংবাদ (৪১:৩০), আল্লাহর দিকে আহ্বানের শ্রেষ্ঠত্ব (৪১:৩৩) এবং উত্তম আচরণে মন্দ প্রতিহত করা (৪১:৩৪)।",
            ref = "Tafsir Ibn Kathir • Sirat Ibn Hisham"
        ),
        42 to CompactSurahInfo(
            bgEn = "Revealed in Makkah uniting the message of all Prophets and naming the Islamic principle of mutual consultation (Shura, 42:38) as a hallmark of the believing community alongside Salah and charity.",
            bgBn = "সকল নবীর অভিন্ন দ্বীন তুলে ধরে মক্কায় অবতীর্ণ। এতে নামাজ ও দানের পাশাপাশি পারস্পরিক পরামর্শকে (শূরা, ৪২:৩৮) মুমিন সমাজের অন্যতম বৈশিষ্ট্য বলা হয়েছে।",
            themeEn = "Absolute transcendence of Allah ('Nothing is like unto Him', 42:11), mutual consultation (Shura), forgiveness and reconciliation (42:40), and Allah's gentle care for His servants.",
            themeBn = "আল্লাহর অতুলনীয় মহিমা (৪২:১১), পারস্পরিক পরামর্শ (শূরা), ক্ষমা ও মীমাংসা (৪২:৪০) এবং বান্দার প্রতি আল্লাহর দয়া।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        43 to CompactSurahInfo(
            bgEn = "Revealed in Makkah exposing the illusion of gilded luxury (Zukhruf) and status that blinded arrogant elites from recognizing truth, affirming that true honor lies only in piety and guidance.",
            bgBn = "মক্কায় বিত্তবৈভব ও চাকচিক্যের (যুখরুফ) মোহে অন্ধ অহংকারীদের সতর্ক করে অবতীর্ণ হয় এবং জানিয়ে দেয় যে প্রকৃত মর্যাদা কেবল তাকওয়া ও হিদায়াতেই।",
            themeEn = "Transience of gold and worldly glamour compared to the Hereafter, travel Dua (43:13-14), and how only righteous friendships endure on Judgment Day (43:67).",
            themeBn = "আখিরাতের তুলনায় দুনিয়ার চাকচিক্যের তুচ্ছতা, সফরের দোয়া (৪৩:১৩-১৪) এবং কিয়ামতে কেবল মুত্তাকিদের বন্ধুত্ব টিকে থাকা (৪৩:৬৭)।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        44 to CompactSurahInfo(
            bgEn = "Revealed in Makkah during a severe drought that struck Quraysh, reminding them of the Blessed Night (Laylat al-Qadr) when the Quran began its descent and warning against heedlessness like Pharaoh's people.",
            bgBn = "মক্কায় দুর্ভিক্ষের সময়ে অবতীর্ণ। এতে বরকতময় রজনীতে (লাইলাতুল কদর) কুরআন অবতরণের কথা স্মরণ করানো হয়েছে এবং ফিরাউন-বাহিনীর পরিণতি থেকে সতর্ক করা হয়েছে।",
            themeEn = "Blessing of Laylat al-Qadr (44:3), accountability of empires that abandon truth, and eternal tranquility of the God-conscious in gardens and springs.",
            themeBn = "বরকতময় রজনী লাইলাতুল কদরের মর্যাদা (৪৪:৩), অহংকারী শক্তির পতন এবং মুত্তাকিদের জান্নাতের চিরন্তন শান্তি।",
            ref = "Sahih al-Bukhari 4820 • Tafsir Ibn Kathir"
        ),
        45 to CompactSurahInfo(
            bgEn = "Revealed in Makkah warning against making one's own ego and desires a deity (45:23), and portraying the solemn Day when every nation will kneel (Al-Jathiyah) before its record of deeds.",
            bgBn = "মক্কায় নিজ প্রবৃত্তিকে উপাস্য বানানো (৪৫:২৩) থেকে সতর্ক করে অবতীর্ণ হয় এবং কিয়ামতের দিন প্রত্যেক উম্মতের নতজানু (জাসিয়াহ) হওয়ার ভয়াবহ দৃশ্য বর্ণনা করে।",
            themeEn = "Signs of Allah in skies, seas, and alternation of night and day, guarding against following blind desires, forgiving the heedless, and certainty of the Final Record.",
            themeBn = "আকাশ, সাগর ও দিন-রাতের আবর্তনে নিদর্শন, প্রবৃত্তির অনুসরণ বর্জন এবং আমলনামার অকাট্য সত্যতা।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        46 to CompactSurahInfo(
            bgEn = "The final Ha-Mim Surah, revealed in late Makkah near the return from Ta'if when a group of Jinn listened intently to the Prophet's ﷺ recitation and returned to their people as callers to Islam.",
            bgBn = "সাতটি 'হা-মীম' সূরার শেষটি, তায়েফ সফর থেকে ফেরার সময় জিন্নদের কুরআন শ্রবণ ও ঈমান আনার প্রেক্ষাপটে মক্কায় অবতীর্ণ হয়।",
            themeEn = "Gratitude and care for parents especially one's mother (46:15), reaching spiritual maturity at age forty, patience of the steadfast Messengers (Ulul-Azm, 46:35), and universal appeal of the Quran.",
            themeBn = "পিতা-মাতা বিশেষ করে মায়ের প্রতি সদ্ব্যবহার ও ৪০ বছর বয়সের দোয়া (৪৬:১৫), উলুল আযম রাসূলদের ধৈর্য এবং জিন্নদের ঈমান।",
            ref = "Sahih al-Bukhari 4827 • Tafsir Ibn Kathir"
        ),
        47 to CompactSurahInfo(
            bgEn = "Revealed in Madinah shortly before the Battle of Badr, honoring Prophet Muhammad ﷺ by name and distinguishing sincere sacrifice from half-heartedness while urging deep reflection on the Quran.",
            bgBn = "বদর যুদ্ধের পূর্বে মদীনায় অবতীর্ণ। রাসূল মুহাম্মদ ﷺ-এর নামে নামকৃত এই সূরায় খাঁটি ত্যাগ, কুরআন নিয়ে গভীর চিন্তা এবং দ্বীনের সাহায্যের আহ্বান রয়েছে।",
            themeEn = "Helping Allah's cause brings steadfast victory (47:7), reflecting on the Quran with unlocked hearts (47:24), generosity in charity, and sincerity in trials.",
            themeBn = "আল্লাহর দ্বীনকে সাহায্য করলে বিজয় (৪৭:৭), মুক্ত হৃদয়ে কুরআন নিয়ে তাদাব্বুর (৪৭:২৪) এবং দানশীলতা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        48 to CompactSurahInfo(
            bgEn = "Revealed on the return journey from the Treaty of Hudaybiyyah (6 AH). Though initially seeming restrictive, Allah declared it Fathan Mubina (A Clear Victory), which swiftly opened Arabia to Islam. The Prophet ﷺ loved it above all worldly treasures.",
            bgBn = "৬ষ্ঠ হিজরিতে হুদায়বিয়ার সন্ধি থেকে ফেরার পথে অবতীর্ণ। বাহ্যিকভাবে কঠিন মনে হলেও আল্লাহ একে 'সুস্পষ্ট বিজয়' (ফাতহুম মুবীন) ঘোষণা করেন। রাসূল ﷺ এই সূরাটিকে সমগ্র দুনিয়ার চেয়েও বেশি ভালোবাসতেন।",
            themeEn = "Tranquility (Sakinah) sent into believers' hearts, the Pledge of Ridwan under the tree, strategic wisdom of peace, and the noble portrait of the Companions (48:29).",
            themeBn = "মুমিনদের হৃদয়ে প্রশান্তি (সাকীনা), বায়াতে রিদওয়ান, শান্তির কৌশলগত বিজয় এবং সাহাবায়ে কেরামের মহৎ গুণাবলি (৪৮:২৯)।",
            ref = "Sahih al-Bukhari 4177 • Tafsir Ibn Kathir"
        ),
        49 to CompactSurahInfo(
            bgEn = "Revealed in 9 AH (Year of Delegations) in Madinah as the ultimate charter of Islamic manners, social brotherhood, and anti-racism—forbidding verification-free rumors, mockery, spying, and backbiting.",
            bgBn = "৯ম হিজরিতে (প্রতিনিধিদলের বছর) মদীনায় অবতীর্ণ ইসলামী শিষ্টাচার, সামাজিক ভ্রাতৃত্ব ও বর্ণবাদবিরোধী চূড়ান্ত সনদ। এতে গুজব, ঠাট্টা, গোয়েন্দাগিরি ও গীবত নিষিদ্ধ করা হয়েছে।",
            themeEn = "Reverence for the Prophet ﷺ, verifying news before sharing (49:6), brotherhood and reconciliation (49:10), prohibiting mockery and backbiting (49:11-12), and human equality measured solely by Taqwa (49:13).",
            themeBn = "সংবাদ যাচাই করা (৪৯:৬), মুমিনদের ভ্রাতৃত্ব (৪৯:১০), ঠাট্টা-গীবত বর্জন (৪৯:১১-১২) এবং তাকওয়াই মানুষের একমাত্র মর্যাদার মাপকাঠি (৪৯:১৩)।",
            ref = "Sahih al-Bukhari 4845 • Tafsir Ibn Kathir"
        ),
        50 to CompactSurahInfo(
            bgEn = "Revealed in Makkah. The Prophet ﷺ frequently recited Surah Qaf during Friday Khutbahs and Eid prayers so the community would keep Allah's nearness, the recording angels, and Resurrection vivid in mind.",
            bgBn = "মক্কায় অবতীর্ণ। রাসূল ﷺ জুমআর খুতবা ও ঈদের নামাজে প্রায়ই সূরা ক্বাফ তিলাওয়াত করতেন যেন আল্লাহর নৈকট্য, আমল লেখক ফেরেশতা ও পুনরুত্থান সর্বদা স্মরণ থাকে।",
            themeEn = "Allah closer to us than our jugular vein (50:16), every word recorded by Raqib and Atid (50:18), beauty of the sky and gardens, and praising Allah before sunrise and sunset (50:39).",
            themeBn = "শাহরগের চেয়েও নিকটবর্তী আল্লাহ (৫০:১৬), প্রতিটি কথার হিসাব সংরক্ষণ (৫০:১৮) এবং সকাল-সন্ধ্যায় আল্লাহর তাসবিহ।",
            ref = "Sahih Muslim 872 • Tafsir Ibn Kathir"
        ),
        51 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by the scattering winds and rain-bearing clouds, declaring clearly the ultimate purpose of human and jinn existence (51:56) and reassuring believers that sustenance (Rizq) is guaranteed by Ar-Razzaq.",
            bgBn = "ধূলিঝড় ও বৃষ্টিবাহী মেঘমালার শপথ দিয়ে মক্কায় অবতীর্ণ। এতে মানব ও জিন সৃষ্টির মূল উদ্দেশ্য (৫১:৫৬) এবং রিযিকের একমাত্র মালিক আল্লাহ (আর-রায্যাক) হওয়ার ঘোষণা এসেছে।",
            themeEn = "Hospitality of Ibrahim (AS), purpose of creation being worship of Allah (51:56), fleeing to Allah (51:50), and continual reminders benefiting believers (51:55).",
            themeBn = "ইবরাহীম (আ.)-এর মেহমানদারি, সৃষ্টির উদ্দেশ্য আল্লাহর ইবাদত (৫১:৫৬), আল্লাহর দিকে ধাবিত হওয়া এবং উপদেশের উপকারিতা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        52 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by Mount Sinai and the Frequented House (Al-Bayt al-Ma'mur). Hearing Jubayr ibn Mut'im recite verses 52:35-37 ('Were they created by nothing?') famously shook his heart into embracing Islam.",
            bgBn = "তূর পর্বত ও বায়তুল মামুরের শপথ দিয়ে মক্কায় অবতীর্ণ। এর ৩৫-৩৭ আয়াত শুনে সাহাবি জুবাইর ইবনে মুতইম (রা.)-এর হৃদয় কেঁপে ওঠে এবং তিনি ইসলাম গ্রহণ করেন।",
            themeEn = "Unanswerable logical proof of the Creator (52:35-36), reunion of believing families in Paradise (52:21), and patient perseverance under Allah's watchful care (52:48).",
            themeBn = "স্রষ্টার অকাট্য যৌক্তিক প্রমাণ (৫২:৩৫-৩৬), জান্নাতে মুমিন পরিবারের পুনর্মিলন (৫২:২১) এবং আল্লাহর তত্ত্বাবধানে ধৈর্যধারণ (৫২:৪৮)।",
            ref = "Sahih al-Bukhari 4854 • Tafsir Ibn Kathir"
        ),
        53 to CompactSurahInfo(
            bgEn = "Revealed in Makkah confirming the Prophet's ﷺ direct heavenly visions during Al-Mi'raj at Sidrat al-Muntaha. It was the first Surah with a verse of prostration (Sajdah) recited publicly by the Kaaba.",
            bgBn = "মেরাজে সিদরাতুল মুনতাহায় রাসূল ﷺ-এর মহাজাগতিক দর্শনের সত্যতা ঘোষণা করে মক্কায় অবতীর্ণ। কাবা প্রাঙ্গণে প্রকাশ্যে সিজদার আয়াতসহ তিলাওয়াতকৃত প্রথম সূরা।",
            themeEn = "Revelation free of whim (53:3-4), individual accountability ('Man gets only what he strives for', 53:39), Allah as the sole source of laughter, tears, life, and provision.",
            themeBn = "ওহীর পবিত্রতা (৫৩:৩-৪), ব্যক্তিগত দায়িত্ব ও চেষ্টার ফল (৫৩:৩৯) এবং হাসি-কান্না ও জীবনের একচ্ছত্র মালিক আল্লাহ।",
            ref = "Sahih al-Bukhari 4862 • Tafsir Ibn Kathir"
        ),
        54 to CompactSurahInfo(
            bgEn = "Revealed in Makkah immediately after the miracle of the Splitting of the Moon witnessed by Quraysh. Repeats four times the comforting assurance that Allah has made the Quran easy to understand and remember (54:17).",
            bgBn = "কুরাইশদের সামনে চন্দ্র দ্বিখণ্ডিত হওয়ার মুজিযার পরপরই মক্কায় অবতীর্ণ। এতে চারবার স্মরণ করিয়ে দেওয়া হয়েছে যে আল্লাহ কুরআনকে উপদেশ গ্রহণের জন্য সহজ করে দিয়েছেন (৫৪:১৭)।",
            themeEn = "Miracle of the split moon, ease of learning and memorizing the Quran, concise lessons from Nuh, Ad, Thamud, Lut, and Pharaoh, and everything created in exact measure (54:49).",
            themeBn = "চন্দ্র দ্বিখণ্ডিত হওয়ার নিদর্শন, কুরআন শেখার সহজতা, পূর্ববর্তী জাতির শিক্ষা এবং সবকিছুর সুনির্দিষ্ট পরিমাপ (৫৪:৪৯)।",
            ref = "Sahih al-Bukhari 4864 • Tafsir Ibn Kathir"
        ),
        55 to CompactSurahInfo(
            bgEn = "Named after Allah's attribute of all-encompassing Mercy (Ar-Rahman). Its rhythmic refrain 'Which of the favors of your Lord will you deny?' repeats 31 times, inviting both humans and jinn to deep gratitude.",
            bgBn = "আল্লাহর অসীম করুণা 'আর-রহমান' নামে নামকৃত সূরা। 'অতএব তোমরা তোমাদের রবের কোন কোন নেয়ামত অস্বীকার করবে?' এই আয়াতটি ৩১ বার আবৃত্তি হয়ে মানুষ ও জিনকে কৃতজ্ঞতার আহ্বান জানায়।",
            themeEn = "Teaching of the Quran as the greatest gift, balance in the cosmos and justice in scales (55:7-9), fleeting nature of earth vs. eternity of Allah, and the two gardens of Paradise.",
            themeBn = "শ্রেষ্ঠ নেয়ামত হিসেবে কুরআন শিক্ষা, মহাবিশ্বের ভারসাম্য ও ন্যায়বিচার, দুনিয়ার ক্ষণস্থায়িত্ব এবং জান্নাতের দুই বাগান।",
            ref = "Jami at-Tirmidhi 3291 • Tafsir Ibn Kathir"
        ),
        56 to CompactSurahInfo(
            bgEn = "Revealed in Makkah vividly depicting the Inevitable Hour (Al-Waqi'ah) and dividing all humanity into three groups: the Foremost (As-Sabiqun), Companions of the Right, and Companions of the Left.",
            bgBn = "মক্কায় অবতীর্ণ এই সূরায় অবশ্যম্ভাবী কিয়ামতের দৃশ্য এবং মানুষকে অগ্রগামী (সাবিকূন), ডানপন্থী ও বামপন্থী—এই তিন শ্রেণিতে বিভক্ত করার বিবরণ রয়েছে।",
            themeEn = "Certainty of the Hereafter, reflection on life, farming, water, and fire as gifts of Allah, honor of the Noble Quran, and striving to be among the Foremost in goodness.",
            themeBn = "আখিরাতের নিশ্চিত বাস্তবতা, ফসল, পানি ও আগুনে আল্লাহর নেয়ামত, কুরআনের মর্যাদা এবং সৎকাজে অগ্রগামী হওয়ার প্রেরণা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        57 to CompactSurahInfo(
            bgEn = "Revealed in Madinah blending majestic Tawhid—that Allah is the First, the Last, the Manifest, and the Hidden, and is with believers wherever they are (57:4)—with generous spending and humility of heart.",
            bgBn = "মদীনায় অবতীর্ণ এই সূরায় আল্লাহর মহিমাময় পরিচয়—তিনিই প্রথম, শেষ, প্রকাশ্য ও গোপন এবং তিনি সর্বত্র আমাদের সাথে আছেন (৫৭:৪)—এবং হৃদয়ের বিনয় ও দানশীলতার আহ্বান রয়েছে।",
            themeEn = "Allah's constant nearness, giving generously in Allah's path, softening hearts to Allah's remembrance (57:16), and inner peace over loss and gain (57:23).",
            themeBn = "আল্লাহর সার্বক্ষণিক সান্নিধ্য, আল্লাহর পথে ব্যয়, যিকিরে অন্তর বিগলিত হওয়া (৫৭:১৬) এবং লাভ-ক্ষতিতে মানসিক ভারসাম্য (৫৭:২৩)।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        58 to CompactSurahInfo(
            bgEn = "Revealed in Madinah when Khawlah bint Tha'labah (RA) pleaded her distress to the Prophet ﷺ over an unjust pre-Islamic divorce custom (Zihar). Allah heard her complaint from above the seven heavens and abolished the injustice.",
            bgBn = "মদীনায় সাহাবিয়া খাওলা বিনতে সালাবা (রা.) জাহেলী যুগের অন্যায় জিহার প্রথার বিরুদ্ধে অভিযোগ জানালে আল্লাহ সাত আসমানের ওপর থেকে তাঁর ফরিয়াদ শুনেন এবং এ সূরা অবতীর্ণ করেন।",
            themeEn = "Allah hears every whispered plea of the oppressed, abolition of Zihar, manners of gatherings (making room for others, 58:11), and elevating those with faith and knowledge.",
            themeBn = "নিপীড়িতের প্রতিটি ফরিয়াদ আল্লাহ শুনেন, জিহার প্রথার বিলোপ, মজলিসের আদব (৫৮:১১) এবং ঈমান ও জ্ঞানের মর্যাদা।",
            ref = "Sahih al-Bukhari • Sunan Abi Dawud 2214"
        ),
        59 to CompactSurahInfo(
            bgEn = "Revealed in Madinah after the evacuation of Banu Nadir (4 AH). Praises the extraordinary selflessness (Ithar) of the Ansar toward the Muhajirun and concludes with the awe-inspiring verses of Allah's Beautiful Names (59:22-24).",
            bgBn = "৪র্থ হিজরিতে বনু নাযীর অভিযানের পর মদীনায় অবতীর্ণ। এতে মুহাজিরদের প্রতি আনসারদের অতুলনীয় ত্যাগ (ঈসার) প্রশংসিত হয়েছে এবং শেষে আল্লাহর সুন্দর নামসমূহ (৫৯:২২-২৪) বর্ণিত হয়েছে।",
            themeEn = "Selfless brotherhood (Ithar, 59:9), preparing deeds for tomorrow (59:18), the weight of the Quran upon a mountain (59:21), and glorifying Allah's Beautiful Names.",
            themeBn = "নিঃস্বার্থ ভ্রাতৃত্ব (৫৯:৯), আগামীকালের (আখিরাতের) জন্য আমল প্রস্তুতি (৫৯:১৮), কুরআনের মহিমা ও আল্লাহর আসমাউল হুসনা।",
            ref = "Sahih al-Bukhari 4889 • Tafsir Ibn Kathir"
        ),
        60 to CompactSurahInfo(
            bgEn = "Revealed in Madinah before the Conquest of Makkah, balancing steadfast loyalty to faith with clear commands for kindness and fairness toward peaceful non-Muslims (60:8).",
            bgBn = "মক্কা বিজয়ের পূর্বে মদীনায় অবতীর্ণ। এতে ঈমানী দৃঢ়তার পাশাপাশি শান্তিকামী অমুসলিমদের প্রতি সদাচরণ ও ন্যায়বিচারের স্পষ্ট নির্দেশনা (৬০:৮) রয়েছে।",
            themeEn = "Example of Ibrahim (AS) in reliance on Allah, justice and kindness to peaceful neighbors of other faiths (60:8), and honoring believing women's pledge of allegiance.",
            themeBn = "ইবরাহীম (আ.)-এর তাওয়াক্কুল, শান্তিকামী ভিন্নধর্মীদের প্রতি ন্যায় ও সদ্ব্যবহার (৬০:৮) এবং মুমিন নারীদের বায়াত।",
            ref = "Sahih al-Bukhari 2620 • Tafsir Ibn Kathir"
        ),
        61 to CompactSurahInfo(
            bgEn = "Revealed in Madinah calling believers to align their words with their deeds and stand united like a solid, well-joined structure in serving truth.",
            bgBn = "মদীনায় অবতীর্ণ এই সূরায় মুমিনদের কথা ও কাজের মিল রাখার এবং সত্যের সেবায় সীসাঢালা প্রাচীরের মতো ঐক্যবদ্ধ হওয়ার আহ্বান জানানো হয়েছে।",
            themeEn = "Integrity between speech and action (61:2-3), Prophet Isa's (AS) glad tidings of Ahmad ﷺ (61:6), and the truly profitable bargain of faith and service (61:10-11).",
            themeBn = "কথা ও কাজের সামঞ্জস্য (৬১:২-৩), হযরত ঈসা (আ.) কর্তৃক আহমদ ﷺ-এর সুসংবাদ (৬১:৬) এবং ঈমান ও খেদমতের লাভজনক ব্যবসা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        62 to CompactSurahInfo(
            bgEn = "Revealed in Madinah establishing the sanctity of Friday Congregational Prayer (Salat al-Jumu'ah), commanding believers to pause trade at the call to prayer and seek Allah's bounty afterward.",
            bgBn = "মদীনায় অবতীর্ণ এই সূরায় জুমআর নামাজের বিধান নির্ধারণ করে আযান হলেই বেচাকেনা ছেড়ে আল্লাহর স্মরণে ধাবিত হওয়ার এবং নামাজ শেষে জীবিকা অন্বেষণের নির্দেশ দেওয়া হয়েছে।",
            themeEn = "Mission of the Prophet ﷺ in reciting, purifying, and teaching wisdom (62:2), acting upon knowledge, and honoring Jumu'ah prayer above commerce (62:9-11).",
            themeBn = "রাসূল ﷺ-এর তিলাওয়াত, আত্মশুদ্ধি ও প্রজ্ঞা শিক্ষার মিশন (৬২:২) এবং জুমআর নামাজের মর্যাদা (৬২:৯-১১)।",
            ref = "Sahih al-Bukhari 4899 • Tafsir Ibn Kathir"
        ),
        63 to CompactSurahInfo(
            bgEn = "Revealed in Madinah during the return from Banu al-Mustaliq to warn the community against smooth-tongued hypocrisy while urging sincere charity before death arrives.",
            bgBn = "বনু মুস্তালিক অভিযান থেকে ফেরার পথে মদীনায় অবতীর্ণ। এতে মুনাফিকদের মিষ্টি কথার প্রতারণা থেকে সতর্ক করে এবং মৃত্যু আসার আগেই দান করার তাগিদ দেয়।",
            themeEn = "Signs of hypocrisy vs. authentic sincerity, remembering Allah amidst wealth and family (63:9), and giving charity before wishing for a moment's delay (63:10).",
            themeBn = "মুনাফিকির লক্ষণ বনাম খাঁটি ঈমান, সম্পদ ও সন্তানের মোহে আল্লাহকে না ভোলা (৬৩:৯) এবং মৃত্যুর আগেই সদকা করা (৬৩:১০)।",
            ref = "Sahih al-Bukhari 4900 • Tafsir Ibn Kathir"
        ),
        64 to CompactSurahInfo(
            bgEn = "Revealed in Madinah naming the Day of Judgment Yawm at-Taghabun (Day of Mutual Loss and Gain), when true winners are revealed as those who trusted Allah, forgave their families, and gave generously.",
            bgBn = "মদীনায় অবতীর্ণ এই সূরায় কিয়ামতকে 'ইয়ামুত তাগাবুন' (লাভ-ক্ষতির প্রকাশ দিবস) বলা হয়েছে এবং তাকওয়া, পারিবারিক ক্ষমা ও দানের শিক্ষা দেওয়া হয়েছে।",
            themeEn = "Heart guidance during calamity through faith in Allah's decree (64:11), pardoning and overlooking faults within family (64:14), and fearing Allah to the best of one's ability (64:16).",
            themeBn = "বিপদে আল্লাহর ফয়সালায় ঈমান আনলে অন্তরের হিদায়াত (৬৪:১১), পরিবারে ক্ষমাশীলতা (৬৪:১৪) এবং সাধ্যমতো তাকওয়া (৬৪:১৬)।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        65 to CompactSurahInfo(
            bgEn = "Revealed in Madinah setting compassionate, dignified rules for marital separation and Iddah so women are never harmed or expelled. Contains the treasured promise of relief and unexpected provision for those with Taqwa (65:2-3).",
            bgBn = "মদীনায় অবতীর্ণ এই সূরায় তালাক ও ইদ্দতের মানবিক ও মর্যাদাপূর্ণ বিধান দেওয়া হয়েছে। এর ২-৩ আয়াতে মুত্তাকিদের জন্য বিপদ থেকে উত্তরণের পথ ও অকল্পনীয় রিযিকের প্রতিশ্রুতি রয়েছে।",
            themeEn = "Dignity and fairness in marital transitions, Allah creating a way out and providing from unseen sources for the God-conscious (65:2-3), and Allah sufficing whoever relies on Him.",
            themeBn = "তালাকে মানবিকতা ও ন্যায়বিচার, মুত্তাকির জন্য উত্তরণের পথ ও অকল্পনীয় রিযিক (৬৫:২-৩) এবং আল্লাহর ওপর তাওয়াক্কুলের পর্যাপ্ততা।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Qurtubi"
        ),
        66 to CompactSurahInfo(
            bgEn = "Revealed in Madinah addressing gentle domestic guidance in the Prophet's ﷺ household, urging sincere repentance (Tawbatan Nasuha), protecting one's family, and honoring Maryam and Asiyah (RA) as timeless models of faith.",
            bgBn = "মদীনায় রাসূল ﷺ-এর পারিবারিক প্রেক্ষাপটে অবতীর্ণ। এতে খাঁটি তাওবা (তাওবাতান নাসূহা), পরিবারকে জাহান্নাম থেকে রক্ষা করা এবং হযরত আসিয়া ও মারিয়াম (আ.)-এর আদর্শ তুলে ধরা হয়েছে।",
            themeEn = "Never forbidding what Allah made lawful, protecting oneself and family (66:6), sincere repentance (66:8), and the towering spiritual courage of Asiyah and Maryam (AS).",
            themeBn = "হালালকে হারাম না করা, নিজেকে ও পরিবারকে রক্ষা করা (৬৬:৬), খাঁটি তাওবা (৬৬:৮) এবং আসিয়া ও মারিয়াম (আ.)-এর ঈমানী দৃঢ়তা।",
            ref = "Sahih al-Bukhari 4913 • Tafsir Ibn Kathir"
        ),
        67 to CompactSurahInfo(
            bgEn = "A Makkan Surah of 30 verses that the Prophet ﷺ never went to sleep without reciting. Authentic Hadith states it intercedes for its regular reciter until they are forgiven and protects from the trial of the grave.",
            bgBn = "৩০ আয়াতবিশিষ্ট মক্কী সূরা, যা তিলাওয়াত না করে রাসূল ﷺ কখনো ঘুমাতেন না। সহীহ হাদীসে এসেছে, এটি নিয়মিত পাঠকারীর জন্য সুপারিশ করে এবং কবরের আজাব থেকে রক্ষা করে।",
            themeEn = "Allah's absolute dominion, life and death as a test of excellence in deeds (67:2), flawless design of the seven heavens, and gratitude for hearing, sight, and flowing water.",
            themeBn = "আল্লাহর নিরঙ্কুশ সার্বভৌমত্ব, উত্তম আমলের পরীক্ষা হিসেবে জীবন ও মৃত্যু (৬৭:২), সপ্তাকাশের নিখুঁত সৃষ্টি এবং শ্রবণ-দৃষ্টির কৃতজ্ঞতা।",
            ref = "Sunan Abi Dawud 1400 • Jami at-Tirmidhi 2891"
        ),
        68 to CompactSurahInfo(
            bgEn = "One of the earliest Makkan Surahs revealed right after Al-'Alaq to defend the Prophet ﷺ against false insults, testifying directly to his sublime moral character (Khuluqin 'Azim, 68:4).",
            bgBn = "সূরা আলাকের পরপরই অবতীর্ণ শুরুর দিকের মক্কী সূরা। মিথ্যা অপবাদের জবাবে আল্লাহ এতে রাসূল ﷺ-এর 'মহান চরিত্র' (খুলুকিন আযীম, ৬৮:৪)-এর সাক্ষ্য দিয়েছেন।",
            themeEn = "Honor of the Pen and knowledge, the Prophet's ﷺ unmatched character, parable of the stingy garden owners who denied the poor, and patience like Prophet Yunus (AS).",
            themeBn = "কলম ও জ্ঞানের মর্যাদা, রাসূল ﷺ-এর অনুপম চরিত্র, গরিবদের বঞ্চিতকারী বাগান-মালিকদের শিক্ষা এবং ধৈর্য।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        69 to CompactSurahInfo(
            bgEn = "Revealed in Makkah vividly portraying the Inevitable Reality (Al-Haqqah) when deeds are handed in the right or left hand, affirming that the Quran is the noble word of Allah, never poetry or soothsaying.",
            bgBn = "মক্কায় অবতীর্ণ এই সূরায় অবশ্যম্ভাবী বাস্তবতা (আল-হাক্কাহ), ডান ও বাম হাতে আমলনামা গ্রহণ এবং কুরআনের ঐশী পবিত্রতার অকাট্য ঘোষণা এসেছে।",
            themeEn = "Joy of receiving one's record in the right hand, caring for the needy as a measure of faith (69:34), and absolute divine authenticity of the Quran.",
            themeBn = "ডান হাতে আমলনামা পাওয়ার আনন্দ, দরিদ্রকে খাদ্যদানের গুরুত্ব (৬৯:৩৪) এবং কুরআনের ঐশী সত্যতা।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        70 to CompactSurahInfo(
            bgEn = "Revealed in Makkah answering a mocker who sarcastically demanded swift punishment. Teaches 'beautiful patience' (Sabran Jamilan) and contrasts restless human anxiety with the calm steadiness of those devoted to Salah.",
            bgBn = "মক্কায় এক বিদ্রূপকারী তাচ্ছিল্য করে শাস্তি চাইলে তার উত্তরে অবতীর্ণ। এতে 'সুন্দর ধৈর্য' এবং মানুষের অস্থিরতার বিপরীতে নামাজিদের প্রশান্ত চরিত্র বর্ণিত হয়েছে।",
            themeEn = "Beautiful patience (70:5), curing human impatience through constant Salah, sharing wealth with the needy, modesty, keeping trusts, and upright testimony (70:22-35).",
            themeBn = "সুন্দর ধৈর্য (৭০:৫), নিয়মিত নামাজ, দান, আমানতদারিতা ও সত্য সাক্ষ্যের মাধ্যমে মানুষের অস্থিরতা জয় করা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        71 to CompactSurahInfo(
            bgEn = "Revealed in Makkah dedicated entirely to the 950-year compassionate mission of Prophet Nuh (AS), comforting the Prophet ﷺ and teaching the tremendous worldly and spiritual fruits of seeking forgiveness (Istighfar).",
            bgBn = "হযরত নূহ (আ.)-এর ৯৫০ বছরের ধৈর্যশীল দাওয়াত নিয়ে মক্কায় অবতীর্ণ। এতে রাসূল ﷺ-কে সান্ত্বনা এবং ইস্তিগফারের (ক্ষমা প্রার্থনা) অশেষ বরকত বর্ণিত হয়েছে।",
            themeEn = "Creative perseverance in Da'wah (day and night, privately and publicly), blessings of Istighfar bringing rain, sustenance, and children (71:10-12), and praying for parents and all believers (71:28).",
            themeBn = "দাওয়াতে অক্লান্ত ধৈর্য, ইস্তিগফারের ফলে বৃষ্টি, রিযিক ও বরকত লাভ (৭১:১০-১২) এবং পিতা-মাতা ও মুমিনদের জন্য ক্ষমা প্রার্থনা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        72 to CompactSurahInfo(
            bgEn = "Revealed in Makkah when Allah informed the Prophet ﷺ that a group of Jinn had paused to listen to his Fajr recitation at Nakhlah, marveled at its guidance, and immediately believed.",
            bgBn = "নাখলা নামক স্থানে ফজরের তিলাওয়াত শুনে একদল জিন মুগ্ধ হয়ে ঈমান আনলে আল্লাহ ওহীর মাধ্যমে রাসূল ﷺ-কে তা জানিয়ে মক্কায় এই সূরা অবতীর্ণ করেন।",
            themeEn = "Universal message of the Quran to both humans and jinn, calling solely upon Allah in mosques (72:18), and relying purely on Allah's protection.",
            themeBn = "মানুষ ও জিন উভয়ের জন্য কুরআনের সার্বজনীন হিদায়াত, মসজিদে একমাত্র আল্লাহকে ডাকা (৭২:১৮) এবং তাঁর ওপর ভরসা।",
            ref = "Sahih al-Bukhari 4921 • Tafsir Ibn Kathir"
        ),
        73 to CompactSurahInfo(
            bgEn = "Among the very earliest Makkan revelations addressing the Prophet ﷺ wrapped in his cloak after receiving revelation, preparing his heart for a 'weighty Word' through serene night prayer (Tahajjud) and measured Quran recitation (Tartil).",
            bgBn = "ওহী লাভের শুরুর দিকে চাদরে আবৃত রাসূল ﷺ-কে সম্বোধন করে মক্কায় অবতীর্ণ। এতে ভারী দায়িত্বের প্রস্তুতি হিসেবে তাহাজ্জুদ ও ধীরস্থির তিলাওয়াতের (তারতীল) নির্দেশ দেওয়া হয়েছে।",
            themeEn = "Night prayer (Qiyam al-Layl), reciting the Quran slowly with Tartil (73:4), taking Allah as Trustee (Wakil, 73:9), patience with critics, and compassionate ease in worship (73:20).",
            themeBn = "তাহাজ্জুদ নামাজ, তারতীলের সাথে ধীরে কুরআন তিলাওয়াত (৭৩:৪), আল্লাহকে কর্মবিধায়ক মানা এবং ইবাদতে সহজতা (৭৩:২০)।",
            ref = "Sahih Muslim 746 • Tafsir Ibn Kathir"
        ),
        74 to CompactSurahInfo(
            bgEn = "Revealed immediately after the pause in revelation (Fatrat al-Wahy), commanding the Prophet ﷺ 'Arise and warn!' — inaugurating his public prophetic mission with purity, patience, and selflessness.",
            bgBn = "ওহী সাময়িক বিরতির পর পরপরই অবতীর্ণ হয়ে রাসূল ﷺ-কে 'ওঠো, সতর্ক করো!' বলে প্রকাশ্য দাওয়াতের সূচনা করে এবং পবিত্রতা ও ধৈর্যের নির্দেশ দেয়।",
            themeEn = "Magnifying the Lord, outer and inner purity, giving without expecting favors back (74:6), patience for Allah's sake, and warning against neglecting Salah and the poor.",
            themeBn = "রবের শ্রেষ্ঠত্ব ঘোষণা, বাহ্যিক ও অভ্যন্তরীণ পবিত্রতা, নিঃস্বার্থ দান (৭৪:৬) এবং নামাজ ও গরিবদের হক রক্ষার গুরুত্ব।",
            ref = "Sahih al-Bukhari 4922 • Tafsir Ibn Kathir"
        ),
        75 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by the Day of Resurrection and the self-reproaching conscience (An-Nafs al-Lawwamah), marveling that Allah can reconstruct even the unique tips of every human's fingers (75:4).",
            bgBn = "কিয়ামত দিবস ও তিরস্কারকারী বিবেকের (নাফসে লাওয়ামা) শপথ দিয়ে মক্কায় অবতীর্ণ। এতে মানুষের প্রতিটি আঙুলের ছাপ পর্যন্ত নিখুঁতভাবে পুনর্গঠনের ক্ষমতার কথা বর্ণিত হয়েছে (৭৫:৪)।",
            themeEn = "Power of Resurrection down to fingerprints, awakening moral conscience, Allah's promise to gather and preserve the Quran in the Prophet's ﷺ heart (75:17), and the joy of beholding Allah in Paradise.",
            themeBn = "আঙুলের ছাপসহ পুনরুত্থানের ক্ষমতা, বিবেকের জাগরণ, কুরআন সংরক্ষণের প্রতিশ্রুতি এবং জান্নাতে আল্লাহর দীদার।",
            ref = "Sahih al-Bukhari 4928 • Tafsir Ibn Kathir"
        ),
        76 to CompactSurahInfo(
            bgEn = "Also known as Ad-Dahr; the Prophet ﷺ regularly recited it in the second Rak'ah of Friday Fajr. Celebrates humble believers who feed the poor, the orphan, and the captive purely for Allah's countenance without seeking thanks.",
            bgBn = "সূরা দাহর নামেও পরিচিত; রাসূল ﷺ জুমআর ফজরের দ্বিতীয় রাকাতে এটি তিলাওয়াত করতেন। এতে কেবল আল্লাহর সন্তুষ্টির জন্য দরিদ্র, এতিম ও বন্দিকে খাদ্যদানকারী মুমিনদের প্রশংসা রয়েছে।",
            themeEn = "Free will between gratitude and ingratitude (76:3), selfless charity ('We feed you only for the face of Allah', 76:9), patience, and vivid serenity of Paradise.",
            themeBn = "কৃতজ্ঞতা ও অকৃতজ্ঞতার স্বাধীনতা (৭৬:৩), নিঃস্বার্থ দান (৭৬:৯), ধৈর্য এবং জান্নাতের প্রশান্ত বর্ণনা।",
            ref = "Sahih Muslim 880 • Tafsir Ibn Kathir"
        ),
        77 to CompactSurahInfo(
            bgEn = "Revealed in Makkah—Ibn Mas'ud (RA) recounted receiving it directly from the Prophet ﷺ in a cave in Mina. Uses a powerful ten-fold refrain warning those who deny truth despite overwhelming signs of creation.",
            bgBn = "মক্কায় অবতীর্ণ—ইবনে মাসউদ (রা.) মিনার একটি গুহায় রাসূল ﷺ-এর মুখে এটি সরাসরি শুনেছিলেন। সৃষ্টির নিদর্শন সত্ত্বেও সত্য অস্বীকারকারীদের সতর্ক করা হয়েছে।",
            themeEn = "Certainty of the Day of Decision (Yawm al-Fasl), reflection on human origins and earth's mountains and sweet water, and reward of the sincere God-conscious.",
            themeBn = "ফয়সালার দিনের (ইয়ামুল ফাসল) নিশ্চয়তা, মানবসৃষ্টি, পর্বত ও সুপেয় পানির নিদর্শন এবং মুত্তাকিদের পুরস্কার।",
            ref = "Sahih al-Bukhari 4930 • Tafsir Ibn Kathir"
        ),
        78 to CompactSurahInfo(
            bgEn = "The opening Surah of Juz 'Amma (Juz 30), revealed in early Makkah answering Quraysh's heated disputes over the 'Great News' (An-Naba) of the Resurrection with nine unmistakable signs across creation.",
            bgBn = "৩০তম পারা (আম্মা পারা)-এর প্রথম সূরা, মক্কায় পুনরুত্থানের 'মহাসংবাদ' (আন-নাবা) নিয়ে কুরাইশদের তর্কের জবাবে সৃষ্টির নয়টি নিদর্শন তুলে ধরে অবতীর্ণ হয়।",
            themeEn = "Earth as a cradle, mountains as pegs, sleep as rest, night as a garment, rain reviving gardens, and the triumph of the righteous on the True Day.",
            themeBn = "পৃথিবীর বিছানা, পেরেকরূপী পর্বত, প্রশান্তির ঘুম, বৃষ্টির নেয়ামত এবং সত্য দিনে মুত্তাকিদের সাফল্য।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        79 to CompactSurahInfo(
            bgEn = "Revealed in early Makkah swearing by the angels who gently draw out believers' souls and briskly execute Allah's decrees, contrasting Pharaoh's arrogance with the peaceful reward of restraining the ego.",
            bgBn = "মক্কী যুগের শুরুতে আল্লাহর নির্দেশ পালনকারী ফেরেশতাদের শপথ দিয়ে অবতীর্ণ। এতে ফিরাউনের অহংকারের বিপরীতে নফসকে সংযত রাখার শান্তিময় পুরস্কার বর্ণিত হয়েছে।",
            themeEn = "Resurrection happening in a single call, Musa's (AS) gentle approach to Pharaoh ('Speak with purity'), and Paradise guaranteed for whoever fears Allah and restrains base desires (79:40-41).",
            themeBn = "এক ডাকেই পুনরুত্থান, মূসা (আ.)-এর কোমল দাওয়াত এবং রবের ভয়ে প্রবৃত্তি সংযতকারীর জন্য জান্নাত (৭৯:৪০-৪১)।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        80 to CompactSurahInfo(
            bgEn = "Revealed in Makkah when the blind Companion Abdullah ibn Umm Maktum (RA) arrived earnestly seeking guidance while the Prophet ﷺ was speaking with Quraysh chiefs. Allah gently taught that one sincere seeker outweighs arrogant nobles; afterward the Prophet ﷺ always greeted him warmly.",
            bgBn = "মক্কায় রাসূল ﷺ কুরাইশ নেতাদের সাথে কথা বলার সময় দৃষ্টিহীন সাহাবি আব্দুল্লাহ ইবনে উম্মে মাকতুম (রা.) দ্বীন শিখতে এলে এ সূরা অবতীর্ণ হয়। আল্লাহ জানিয়ে দেন, একজন নিষ্ঠাবান সত্যসন্ধানী অহংকারী নেতাদের চেয়ে অনেক বেশি মর্যাদাবান।",
            themeEn = "Equal dignity of every sincere learner regardless of status or disability, reflecting on the miracle of our daily food (80:24-32), and radiant joyful faces on the Day of Judgment.",
            themeBn = "ধনী-দরিদ্র বা প্রতিবন্ধিতা নির্বিশেষে প্রতিটি নিষ্ঠাবান শিক্ষার্থীর মর্যাদা, দৈনিক খাদ্যের নেয়ামত এবং কিয়ামতে উজ্জ্বল মুখমণ্ডল।",
            ref = "Jami at-Tirmidhi 3331 • Tafsir Ibn Kathir"
        ),
        81 to CompactSurahInfo(
            bgEn = "Revealed in Makkah describing twelve cosmic transformations of the Final Hour, condemning the pre-Islamic crime of burying infant girls alive, and vindicating the Prophet ﷺ and Angel Jibril (AS).",
            bgBn = "কিয়ামতের বারোটি মহাজাগতিক পরিবর্তনের চিত্র তুলে ধরে মক্কায় অবতীর্ণ। এতে জাহেলী যুগের কন্যাসন্তান জীবন্ত কবর দেওয়ার ঘৃণ্য প্রথার বিচার এবং জিবরীল (আ.) ও কুরআনের মর্যাদা বর্ণিত হয়েছে।",
            themeEn = "Cosmic awe of Judgment Day, sacred value of girls' lives (81:8-9), trustworthiness of Jibril (AS), and the Quran as a reminder to all worlds for whoever wills to walk straight.",
            themeBn = "কিয়ামতের ভয়াবহতা, কন্যাসন্তানের জীবনের পবিত্রতা (৮১:৮-৯), জিবরীল (আ.)-এর বিশ্বস্ততা এবং বিশ্ববাসীর জন্য উপদেশ।",
            ref = "Jami at-Tirmidhi 3333 • Tafsir Ibn Kathir"
        ),
        82 to CompactSurahInfo(
            bgEn = "Revealed in Makkah posing one of the most soul-stirring questions in the Quran: 'O humanity! What has deceived you concerning your Most Generous Lord?' (82:6), reminding us of our noble recording angels (Kiraman Katibin).",
            bgBn = "মক্কায় অবতীর্ণ এই সূরায় হৃদয়বিদারক প্রশ্ন করা হয়েছে: 'হে মানুষ! কিসে তোমাকে তোমার মহান দয়ালু রব সম্পর্কে ধোঁকায় ফেলেছে?' (৮২:৬) এবং সম্মানিত লেখক ফেরেশতাদের স্মরণ করানো হয়েছে।",
            themeEn = "Gratitude to the Generous Lord who shaped us in harmony, honoring Kiraman Katibin (82:11), and ultimate triumph of the righteous (Al-Abrar).",
            themeBn = "দয়ালু স্রষ্টার প্রতি কৃতজ্ঞতা, আমল লেখক ফেরেশতা (কিরামান কাতিবীন)-এর সচেতনতা এবং নেককারদের সাফল্য।",
            ref = "Jami at-Tirmidhi 3333 • Tafsir Ibn Kathir"
        ),
        83 to CompactSurahInfo(
            bgEn = "Revealed around the Hijrah to Madinah where cheating in weights and measures was widespread in markets. Opens with a stern warning against fraud and contrasts the sealed dark record (Sijjin) with the elevated record of the righteous (Illiyyun).",
            bgBn = "হিজরতের প্রাক্কালে বাজারে ওজন ও মাপে কম দেওয়ার প্রবণতা বন্ধ করতে অবতীর্ণ হয়। এতে ব্যবসায় সততা এবং সিজ্জীন বনাম নেককারদের আমলনামা ইল্লিয়্যীনের বিবরণ রয়েছে।",
            themeEn = "Zero tolerance for cheating in weights, measures, or ethics (83:1-6), polishing rusted hearts through repentance (83:14), and competing eagerly in noble deeds (83:26).",
            themeBn = "ওজন ও লেনদেনে শতভাগ সততা (৮৩:১-৬), গুনাহের মরিচা থেকে অন্তর পরিষ্কার করা এবং সৎকাজে প্রতিযোগিতা (৮৩:২৬)।",
            ref = "Sunan Ibn Majah 2223 • Tafsir Ibn Kathir"
        ),
        84 to CompactSurahInfo(
            bgEn = "Revealed in Makkah portraying the sky splitting open in obedience to its Lord and reminding every human that we are steadily laboring onward toward our meeting with Allah (84:6).",
            bgBn = "আকাশের আল্লাহর আনুগত্যে বিদীর্ণ হওয়ার দৃশ্য তুলে ধরে মক্কায় অবতীর্ণ। এটি স্মরণ করিয়ে দেয় যে প্রতিটি মানুষ নিরন্তর পরিশ্রম করে তার রবের সাক্ষাতের দিকে এগিয়ে চলছে (৮৪:৬)।",
            themeEn = "Life as a journey to meet Allah, ease of reckoning for the righteous, passing through stage after stage of life (84:19), and unending reward for faith and good deeds.",
            themeBn = "আল্লাহর সাক্ষাতের পথে জীবনযাত্রা, সহজ হিসাব, জীবনের স্তর অতিক্রম এবং ঈমান ও সৎকর্মের অফুরন্ত পুরস্কার।",
            ref = "Sahih al-Bukhari 4939 • Tafsir Ibn Kathir"
        ),
        85 to CompactSurahInfo(
            bgEn = "Revealed in Makkah during intense persecution of early Muslims, recounting the historic People of the Trench (Ashab al-Ukhdud) who stayed faithful under fire, reassuring believers of Allah's watchful justice and Al-Wadud (Most Loving) care.",
            bgBn = "মক্কায় প্রাথমিক মুসলিমদের ওপর তীব্র নির্যাতনের সময়ে অবতীর্ণ। এতে অগ্নিকুণ্ডের অধিবাসী (আসহাবুল উখদূদ)-এর অবিচল ঈমানের কাহিনী শুনিয়ে মুমিনদের সাহস জোগানো হয়েছে।",
            themeEn = "Unshakeable courage under persecution, Allah as Witness over all things, His Forgiving and Loving attributes (Al-Ghafur Al-Wadud, 85:14), and preservation of the Quran in Al-Lawh al-Mahfuz.",
            themeBn = "নির্যাতনের মুখে অটল ঈমান, আল্লাহ সর্বদ্রষ্টা, ক্ষমাশীল ও প্রেমময় (আল-ওয়াদূদ) এবং লাওহে মাহফুজে কুরআনের সংরক্ষণ।",
            ref = "Sahih Muslim 3005 • Tafsir Ibn Kathir"
        ),
        86 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by the night sky and the piercing bright star (At-Tariq), affirming that every single soul has a guardian angel watching over it and that the Quran is a decisive word, never jest.",
            bgBn = "রাতের আকাশ ও উজ্জ্বল নক্ষত্র (আত-তারিক)-এর শপথ দিয়ে মক্কায় অবতীর্ণ। এতে প্রতিটি মানুষের ওপর তত্ত্বাবধায়ক ফেরেশতা এবং কুরআনের অকাট্য গুরুত্ব ঘোষণা করা হয়েছে।",
            themeEn = "Every soul watched over by guardian angels (86:4), reflection on human creation, the Day secrets are tested (86:9), and Allah's plan always prevailing over plots.",
            themeBn = "প্রতিটি প্রাণের ওপর সংরক্ষক ফেরেশতা (৮৬:৪), মানবসৃষ্টি নিয়ে চিন্তা, গোপন রহস্য প্রকাশের দিন এবং আল্লাহর পরিকল্পনার বিজয়।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        87 to CompactSurahInfo(
            bgEn = "A beloved Makkan Surah that the Prophet ﷺ recited in Witr, Friday Jumu'ah, and both Eid prayers. Opens by glorifying Allah the Most High (Al-A'la), which inspired the Sunnah Tasbih 'Subhana Rabbiyal-A'la' in Sujud.",
            bgBn = "অত্যন্ত প্রিয় মক্কী সূরা, যা রাসূল ﷺ বিতর, জুমআ এবং দুই ঈদের নামাজে নিয়মিত তিলাওয়াত করতেন। এর প্রথম আয়াত থেকেই সিজদায় 'সুবহানা রাব্বিয়াল আ'লা' পাঠের সুন্নাহ এসেছে।",
            themeEn = "Glorifying Allah who creates, proportions, and guides, ease granted in the Quran, true success through inner purification, Dhikr, and Salah (87:14-15), and preferring the lasting Hereafter.",
            themeBn = "আল্লাহর পবিত্রতা ঘোষণা, আত্মশুদ্ধি, যিকির ও নামাজের মাধ্যমে সফলতা (৮৭:১৪-১৫) এবং চিরস্থায়ী আখিরাতকে অগ্রাধিকার দেওয়া।",
            ref = "Sahih Muslim 878 • Sunan Abi Dawud 883"
        ),
        88 to CompactSurahInfo(
            bgEn = "Revealed in Makkah and regularly paired by the Prophet ﷺ with Surah Al-A'la in Friday and Eid prayers. Contrasts exhausted faces with radiant, well-pleased faces in lofty gardens, then invites contemplation of camels, skies, mountains, and earth.",
            bgBn = "মক্কায় অবতীর্ণ; রাসূল ﷺ জুমআ ও ঈদের নামাজে সূরা আ'লার সাথে এটি পাঠ করতেন। এতে ক্লান্ত বনাম সন্তুষ্ট মুখমণ্ডলের পার্থক্য এবং উট, আকাশ, পাহাড় ও পৃথিবী নিয়ে চিন্তার আহ্বান রয়েছে।",
            themeEn = "Reward of joyful effort in Paradise, observing Allah's design in nature (88:17-20), and the gentle prophetic role of reminding without coercion (88:21-22).",
            themeBn = "জান্নাতে সন্তুষ্ট মুমিনদের মর্যাদা, প্রকৃতির নিদর্শনে চিন্তা (৮৮:১৭-২০) এবং জবরদস্তি ছাড়া কোমল উপদেশ।",
            ref = "Sahih Muslim 878 • Tafsir Ibn Kathir"
        ),
        89 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by the Dawn (Al-Fajr) and the Ten Sacred Nights of Dhul-Hijjah. Teaches that wealth and hardship are both tests, condemns neglecting orphans and the poor, and closes with Allah's loving welcome to the tranquil soul (An-Nafs al-Mutma'innah).",
            bgBn = "ফজর ও জিলহজের দশ পবিত্র রজনীর শপথ দিয়ে মক্কায় অবতীর্ণ। সচ্ছলতা ও অভাব উভয়ই পরীক্ষা জানিয়ে এতিম-দরিদ্রের সম্মান রক্ষার নির্দেশ দেয় এবং প্রশান্ত আত্মাকে (নাফসে মুতমাইন্নাহ) জান্নাতের আহ্বান জানায়।",
            themeEn = "Honor of the first ten days of Dhul-Hijjah, tests of abundance and scarcity (89:15-16), honoring orphans and feeding the poor, and the serene return of An-Nafs al-Mutma'innah (89:27-30).",
            themeBn = "জিলহজের প্রথম দশ দিনের মর্যাদা, সচ্ছলতা ও অভাবের পরীক্ষা, এতিম-মিসকীনের হক এবং প্রশান্ত আত্মার প্রতি আল্লাহর আহ্বান (৮৯:২৭-৩০)।",
            ref = "Sahih al-Bukhari 969 • Tafsir Ibn Kathir"
        ),
        90 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by the sacred city of Makkah where the Prophet ﷺ dwelt, affirming that human life naturally involves effort and struggle, and showing the steep noble path (Al-'Aqabah) of freeing captives, feeding orphans, and advising patience and mercy.",
            bgBn = "পবিত্র মক্কা নগরীর শপথ দিয়ে অবতীর্ণ। মানবজীবন যে পরিশ্রম ও সংগ্রামের তা জানিয়ে বন্দিমুক্তি, এতিম-দরিদ্রকে খাদ্যদান এবং ধৈর্য ও দয়ার উপদেশের মহৎ পথ (আকাবাহ) দেখিয়েছে।",
            themeEn = "Gratitude for eyes, tongue, and two paths, climbing the steep path of social mercy (90:11-17), and being among the Companions of the Right who counsel patience and compassion.",
            themeBn = "চোখ ও জিহ্বার নেয়ামত, সামাজিক কল্যাণের দুর্গম গিরিপথ অতিক্রম (৯০:১১-১৭) এবং ধৈর্য ও দয়ার উপদেশ দেওয়া।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        91 to CompactSurahInfo(
            bgEn = "Revealed in Makkah opening with the longest series of cosmic oaths in the Quran—sun, moon, day, night, sky, earth, and the human soul—culminating in the golden law of spiritual growth: 'Truly successful is the one who purifies the soul' (91:9).",
            bgBn = "সূর্য, চন্দ্র, দিন, রাত, আকাশ, পৃথিবী ও মানবাত্মার দীর্ঘতম শপথমালা দিয়ে মক্কায় অবতীর্ণ। এর মূল কথা: 'সফল সেই ব্যক্তি যে নিজ আত্মাকে পরিশুদ্ধ করেছে' (৯১:৯)।",
            themeEn = "Tazkiyah (purification of the soul) as the key to true success (91:9-10), Allah inspiring the soul to recognize piety and immorality, and the warning of Thamud's arrogance.",
            themeBn = "আত্মশুদ্ধিই (তাযকিয়া) প্রকৃত সাফল্যের চাবিকাঠি (৯১:৯-১০), ন্যায়-অন্যায় বোধ এবং সামূদ জাতির সতর্কবাণী।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        92 to CompactSurahInfo(
            bgEn = "Revealed in Makkah praising Abu Bakr as-Siddiq (RA) for freeing enslaved Muslims like Bilal (RA) purely for the countenance of Allah Most High without expecting any worldly favor in return (92:17-21).",
            bgBn = "হযরত বিলাল (রা.)-সহ নির্যাতিত দাসদের কেবল আল্লাহর সন্তুষ্টির জন্য মুক্ত করার প্রেক্ষাপটে হযরত আবু বকর (রা.)-এর প্রশংসায় মক্কায় অবতীর্ণ হয় (৯২:১৭-২১)।",
            themeEn = "Generosity, Taqwa, and believing in goodness make the path to ease effortless (92:5-7), whereas stinginess leads to hardship; pure charity brings complete divine satisfaction.",
            themeBn = "দানশীলতা, তাকওয়া ও সত্যায়নে সহজ পথ উন্মুক্ত হওয়া (৯২:৫-৭) এবং নিঃস্বার্থ দানে আল্লাহর পূর্ণ সন্তুষ্টি লাভ।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Qurtubi"
        ),
        93 to CompactSurahInfo(
            bgEn = "Revealed in Makkah after a brief pause in revelation when critics mocked that Allah had forsaken the Prophet ﷺ. Allah swore by the bright morning light and peaceful night that He has neither abandoned nor is displeased with him.",
            bgBn = "ওহী সাময়িক বিরত থাকায় কাফেররা বিদ্রূপ করলে রাসূল ﷺ-কে গভীর ভালোবাসা ও সান্ত্বনা দিতে মক্কায় অবতীর্ণ। আল্লাহ প্রভাতের আলোর শপথ করে বলেন, তিনি তাঁকে ত্যাগ করেননি।",
            themeEn = "Divine reassurance during dark seasons, the future being better than the past, honoring orphans, speaking gently to those in need, and gratefully sharing Allah's blessings.",
            themeBn = "কঠিন সময়ে আল্লাহর আশ্বাস, এতিম ও সাহায্যপ্রার্থীর প্রতি কোমলতা এবং আল্লাহর নেয়ামতের কৃতজ্ঞ আলোচনা।",
            ref = "Sahih al-Bukhari 4950 • Tafsir Ibn Kathir"
        ),
        94 to CompactSurahInfo(
            bgEn = "Revealed right alongside Surah Ad-Duha to expand the Prophet's ﷺ chest with courage, lift his heavy burdens, elevate his name globally in every Adhan and Salah, and deliver the double promise that with every hardship comes ease.",
            bgBn = "সূরা দুহার পরপরই রাসূল ﷺ-এর হৃদয় প্রশস্ত করতে, বোঝা হালকা করতে এবং প্রতিটি কষ্টের সাথে স্বস্তির দ্বৈত প্রতিশ্রুতি নিয়ে মক্কায় অবতীর্ণ হয়।",
            themeEn = "One hardship can never overpower two eases (94:5-6), elevation of the Prophet's ﷺ remembrance, purposeful transition from one good deed to the next, and turning earnestly to Allah.",
            themeBn = "একটি কষ্টের সাথে দুটি স্বস্তি (৯৪:৫-৬), রাসূল ﷺ-এর সুউচ্চ স্মরণ, এক নেক কাজের পর অন্য কাজে মনোনিবেশ এবং আল্লাহর প্রতি একাগ্রতা।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Qurtubi"
        ),
        95 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by the fig, the olive, Mount Sinai, and the secure city of Makkah—honoring the sacred lands of revelation—and declaring that Allah created humanity in the finest stature (Ahsani Taqwim).",
            bgBn = "তীন, যায়তূন, সিনাই পর্বত ও নিরাপদ মক্কা নগরীর শপথ দিয়ে মক্কায় অবতীর্ণ। এতে ঘোষণা করা হয়েছে যে আল্লাহ মানুষকে সর্বোত্তম অবয়বে (আহসানি তাকউঈম) সৃষ্টি করেছেন।",
            themeEn = "Inherent dignity of human creation, preserving our noble stature through faith and righteous deeds (95:6), and Allah as the Most Just of all judges (95:8).",
            themeBn = "মানবসৃষ্টির শ্রেষ্ঠ মর্যাদা, ঈমান ও সৎকর্মের মাধ্যমে শ্রেষ্ঠত্ব রক্ষা (৯৫:৬) এবং শ্রেষ্ঠ বিচারক হিসেবে আল্লাহ।",
            ref = "Sahih al-Bukhari 4952 • Tafsir Ibn Kathir"
        ),
        96 to CompactSurahInfo(
            bgEn = "Its first five verses ('Iqra — Read in the Name of your Lord!') were the very first words of the Quran ever revealed to Prophet Muhammad ﷺ through Angel Jibril (AS) in the Cave of Hira.",
            bgBn = "এর প্রথম পাঁচ আয়াত ('ইকরা—পড়ো তোমার রবের নামে!') ছিল হেরা গুহায় হযরত জিবরীল (আ.)-এর মাধ্যমে রাসূল ﷺ-এর ওপর অবতীর্ণ কুরআনের সর্বপ্রথম ওহী।",
            themeEn = "Sacred call to reading, learning, and writing with the Pen, humility despite wealth, standing firm against hostility to prayer, and drawing closest to Allah in Sujud (96:19).",
            themeBn = "পড়া, জ্ঞানার্জন ও কলমের মর্যাদা, সম্পদের অহংকার বর্জন এবং সিজদার মাধ্যমে আল্লাহর সবচেয়ে নিকটবর্তী হওয়া (৯৬:১৯)।",
            ref = "Sahih al-Bukhari 3 • Sahih Muslim 160"
        ),
        97 to CompactSurahInfo(
            bgEn = "Revealed to honor Laylat al-Qadr (the Night of Decree) in the last ten nights of Ramadan when the Quran began its descent—a single night of worship better than a thousand months (over 83 years).",
            bgBn = "রমজানের শেষ দশকের মহিমান্বিত লাইলাতুল কদরের মর্যাদা ঘোষণায় অবতীর্ণ, যে এক রাতের ইবাদত হাজার মাসের (৮৩ বছরের বেশি) চেয়েও উত্তম।",
            themeEn = "Unmatched honor of the Quran's revelation, angels and Jibril (AS) descending with every peaceful decree, and serenity lasting from dusk until the break of Fajr.",
            themeBn = "কুরআন অবতরণের মহিমা, জিবরীল (আ.) ও ফেরেশতাদের অবতরণ এবং ফজর উদয় পর্যন্ত গভীর শান্তি।",
            ref = "Sahih al-Bukhari 2014 • Tafsir Ibn Kathir"
        ),
        98 to CompactSurahInfo(
            bgEn = "Revealed in Madinah clarifying that all divine scriptures shared the exact same simple core: worship Allah sincerely, establish Salah, and pay Zakah. The Prophet ﷺ specifically recited it to Ubayy ibn Ka'b (RA) by Allah's command.",
            bgBn = "মদীনায় অবতীর্ণ এই সূরায় স্পষ্ট করা হয়েছে যে সকল আসমানী কিতাবের মূল নির্দেশ ছিল একনিষ্ঠ ইবাদত, নামাজ ও যাকাত। আল্লাহর নির্দেশে রাসূল ﷺ বিশেষভাবে উবাই ইবনে কাব (রা.)-কে এটি শুনিয়েছিলেন।",
            themeEn = "Clear proof (Al-Bayyinah) brought by the Messenger ﷺ, purity of worship (Ikhlas, Salah, Zakah, 98:5), and believers who do good honored as the 'Best of Creation' (Khayr al-Bariyyah, 98:7).",
            themeBn = "সুস্পষ্ট প্রমাণ হিসেবে রাসূল ﷺ, খাঁটি ইবাদত, নামাজ ও যাকাত (৯৮:৫) এবং সৎকর্মশীল মুমিনদের 'সৃষ্টির সেরা' (৯৮:৭) উপাধি।",
            ref = "Sahih al-Bukhari 4959 • Tafsir Ibn Kathir"
        ),
        99 to CompactSurahInfo(
            bgEn = "Revealed around the transition to Madinah vividly describing the great earthquake of the Final Day when the earth testifies to every deed done upon it. Its closing two verses were called 'the comprehensive verses' (Al-Jami'ah).",
            bgBn = "কিয়ামতের মহাকম্পন এবং পৃথিবীর প্রতিটি কাজের সাক্ষ্য দেওয়ার বর্ণনা নিয়ে অবতীর্ণ। এর শেষ দুটি আয়াতকে 'জামিআহ' বা সর্বব্যাপী উপদেশ বলা হয়।",
            themeEn = "Nothing is too small to matter: an atom's weight of good will be seen and rewarded, and an atom's weight of evil will be seen (99:7-8).",
            themeBn = "কোনো আমলই তুচ্ছ নয়: অণু পরিমাণ ভালো বা মন্দ কাজও কিয়ামতের দিন সামনে উপস্থিত হবে (৯৯:৭-৮)।",
            ref = "Sahih al-Bukhari 4962 • Tafsir Ibn Kathir"
        ),
        100 to CompactSurahInfo(
            bgEn = "Revealed in Makkah swearing by the panting charging steeds whose loyalty to their riders stands in stark contrast to human ingratitude (Kanud) toward the Lord who provides every breath.",
            bgBn = "শ্বাসরুদ্ধকর গতিতে ছুটে চলা অশ্বের শপথ দিয়ে মক্কায় অবতীর্ণ—যাদের প্রভুভক্তির বিপরীতে মানুষ অনেক সময় তার রবের প্রতি অকৃতজ্ঞ (কানূদ) হয়ে পড়ে।",
            themeEn = "Overcoming ingratitude and excessive love of wealth, preparing for the Day when graves are emptied and secrets of every chest are brought to light (100:9-10).",
            themeBn = "অকৃতজ্ঞতা ও অতিরিক্ত সম্পদপ্রীতি বর্জন এবং অন্তরের গোপন বিষয় প্রকাশের দিনের প্রস্তুতি।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        101 to CompactSurahInfo(
            bgEn = "Revealed in Makkah opening with the striking sound of Al-Qari'ah (The Striking Calamity) when humans scatter like moths and mountains turn to carded wool, emphasizing the eternal Scale of Deeds (Al-Mizan).",
            bgBn = "হৃদয় কাঁপানো 'আল-কারিআহ' (মহাআঘাত)-এর বর্ণনা দিয়ে মক্কায় অবতীর্ণ, যখন মানুষ বিক্ষিপ্ত পতঙ্গের মতো ও পাহাড় ধুনিত পশমের মতো হয়ে যাবে।",
            themeEn = "Weight of sincere deeds on the Scale (Mizan): whoever's good deeds weigh heavy enjoys a life of pure pleasure (101:6-7).",
            themeBn = "মিযানে (পাল্লায়) নেক আমলের ওজন: যার নেক আমলের পাল্লা ভারী হবে, সে সন্তোষজনক জীবন লাভ করবে (১০১:৬-৭)।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        102 to CompactSurahInfo(
            bgEn = "Revealed in Makkah diagnosing humanity's distraction with mutual rivalry in wealth, status, and numbers (At-Takathur) until the grave arrives, reminding us we will gently be asked about every blessing we enjoyed.",
            bgBn = "সম্পদ, মর্যাদা ও প্রাচুর্যের প্রতিযোগিতায় (তাকাসুর) মগ্ন মানবজাতিকে কবর পর্যন্ত গাফেল থাকা থেকে জাগিয়ে তুলতে মক্কায় অবতীর্ণ।",
            themeEn = "Breaking free from materialism and social comparison, cultivating certainty (Ilm al-Yaqin & Ayn al-Yaqin), and being grateful stewards of Allah's blessings (102:8).",
            themeBn = "ভৌত প্রাচুর্যের প্রতিযোগিতা ত্যাগ, দৃঢ় বিশ্বাস অর্জন এবং আল্লাহর প্রতিটি নেয়ামতের হিসাবের সচেতনতা (১০২:৮)।",
            ref = "Sahih Muslim 2958 • Tafsir Ibn Kathir"
        ),
        103 to CompactSurahInfo(
            bgEn = "A remarkably concise Makkan Surah of three verses. Imam ash-Shafi'i famously remarked that if Allah had revealed no other proof to humanity besides Surah Al-'Asr, it would have sufficed for their guidance. Companions recited it to one another before parting.",
            bgBn = "মাত্র তিন আয়াতের অনন্য মক্কী সূরা। ইমাম শাফিঈ (রহ.) বলেছিলেন, মানুষ যদি কেবল সূরা আসর নিয়ে গভীর চিন্তা করে তবে তা তাদের হিদায়াতের জন্য যথেষ্ট। সাহাবিরা বিদায় নেওয়ার আগে এটি পাঠ করতেন।",
            themeEn = "Time is humanity's most precious asset; escaping loss requires four pillars: true Iman, righteous deeds, counseling truth, and counseling steadfast patience.",
            themeBn = "সময়ের মূল্য ও ক্ষতি থেকে বাঁচার চারটি স্তম্ভ: খাঁটি ঈমান, সৎকর্ম, সত্যের উপদেশ এবং ধৈর্যের উপদেশ।",
            ref = "Tafsir Ibn Kathir • Al-Mu'jam al-Awsat"
        ),
        104 to CompactSurahInfo(
            bgEn = "Revealed in Makkah condemning slanderers, mockers, and backbiters (Al-Humazah) who hurt others with words or gestures while obsessively hoarding wealth as though money could grant immortality.",
            bgBn = "মুখের কথায় ও ইশারায় অন্যের নিন্দা-ঠাট্টাকারী (হুমাযাহ) এবং সম্পদ গুনে গুনে অমর হওয়ার বিভ্রমে থাকা ব্যক্তিদের সতর্ক করতে মক্কায় অবতীর্ণ।",
            themeEn = "Protecting people's dignity from gossip, sarcasm, and mockery; recognizing that hoarded wealth cannot save anyone from Allah's justice.",
            themeBn = "গীবত, উপহাস ও কটাক্ষ থেকে মানুষের সম্মান রক্ষা এবং সঞ্চিত সম্পদ যে কাউকে অমর করতে পারে না তা উপলব্ধি করা।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        105 to CompactSurahInfo(
            bgEn = "Revealed in Makkah recalling the Year of the Elephant (570 CE—the very year Prophet Muhammad ﷺ was born), when Allah protected the Kaaba from Abrahah's massive elephant army with tiny birds carrying baked clay stones.",
            bgBn = "হস্তিবর্ষের (৫৭০ খ্রি.—রাসূল ﷺ-এর জন্মবছর) অলৌকিক ঘটনা স্মরণ করিয়ে মক্কায় অবতীর্ণ, যখন আল্লাহ আবাবিল পাখির মাধ্যমে আবরাহার বিশাল হাতি-বাহিনী থেকে পবিত্র কাবাকে রক্ষা করেছিলেন।",
            themeEn = "Allah defends His Sacred House and upright truth against seemingly invincible armies; arrogance before Allah is always defeated.",
            themeBn = "পরাক্রমশালী বাহিনীর বিরুদ্ধেও আল্লাহ তাঁর পবিত্র ঘর ও সত্যকে রক্ষা করেন; আল্লাহর সামনে অহংকার চিরপরাজিত।",
            ref = "Tafsir Ibn Kathir • Sirat Ibn Hisham"
        ),
        106 to CompactSurahInfo(
            bgEn = "Directly linked to Surah Al-Fil in Makkah: after Allah safeguarded the Kaaba and blessed Quraysh with safe winter and summer trade caravans, He invites them to gratefully worship the Lord of this House.",
            bgBn = "সূরা ফীলের ধারাবাহিকতায় মক্কায় অবতীর্ণ: কাবাকে রক্ষা ও শীত-গ্রীষ্মের নিরাপদ বাণিজ্য সফরের নেয়ামতের কৃতজ্ঞতা হিসেবে কুরাইশদের এই ঘরের রবের ইবাদতের আহ্বান জানানো হয়েছে।",
            themeEn = "Two foundational gifts—sustenance against hunger and security against fear (106:4)—call directly for pure worship and gratitude to Allah.",
            themeBn = "ক্ষুধায় অন্নদান ও ভয় থেকে নিরাপত্তা (১০৬:৪)—এই দুই মহানেয়ামতের কৃতজ্ঞতায় একমাত্র আল্লাহর ইবাদত।",
            ref = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        ),
        107 to CompactSurahInfo(
            bgEn = "Revealed in Makkah uniting worship with social compassion: true faith cannot coexist with mistreating orphans, ignoring the hungry, praying merely to be seen (Riya), or withholding simple neighborly kindness (Al-Ma'un).",
            bgBn = "ইবাদত ও মানবিক সহানুভূতির গভীর সম্পর্ক তুলে ধরে মক্কায় অবতীর্ণ: এতিমকে ধাক্কা দেওয়া, মিসকীনকে খাদ্যদানে অনীহা, লোকদেখানো নামাজ ও প্রতিবেশীকে সাধারণ সাহায্য না করা প্রকৃত দ্বীনের পরিপন্থী।",
            themeEn = "Sincere prayer must produce compassion for orphans, generosity toward the poor, humility free of showing off, and everyday neighborly helpfulness.",
            themeBn = "খাঁটি নামাজের ফল হবে এতিম-দরিদ্রের প্রতি মমতা, রিয়া বর্জন এবং প্রতিবেশীর প্রতি সাধারণ সহানুভূতি।",
            ref = "Tafsir Ibn Kathir • Tafsir al-Jalalayn"
        ),
        108 to CompactSurahInfo(
            bgEn = "The shortest Surah of the Quran, revealed in Makkah to comfort Prophet Muhammad ﷺ when adversaries taunted him after the loss of his young sons. Allah gifted him Al-Kawthar—abundant good and a sacred river in Paradise.",
            bgBn = "কুরআনের ক্ষুদ্রতম সূরা; পুত্রসন্তানদের ইন্তেকালের পর শত্রুরা কটূক্তি করলে রাসূল ﷺ-কে সান্ত্বনা ও জান্নাতের হাউজে কাওসারের সুসংবাদ দিয়ে মক্কায় অবতীর্ণ হয়।",
            themeEn = "Gratitude for Allah's overflowing abundance expressed through sincere Salah and sacrifice (Qurbani), and the eternal legacy of the Prophet ﷺ.",
            themeBn = "আল্লাহর অসীম কল্যাণের কৃতজ্ঞতা হিসেবে একনিষ্ঠ নামাজ ও কুরবানি এবং রাসূল ﷺ-এর চিরন্তন স্মরণ।",
            ref = "Sahih Muslim 400 • Tafsir Ibn Kathir"
        ),
        109 to CompactSurahInfo(
            bgEn = "Revealed in Makkah when Quraysh leaders proposed a compromise of alternating worship between Allah and idols. Establishes unwavering clarity in Tawhid alongside peaceful non-compulsion. The Prophet ﷺ recited it in Sunnah of Fajr, Maghrib, and before sleep as freedom from Shirk.",
            bgBn = "কুরাইশ নেতারা এক বছর আল্লাহ ও এক বছর মূর্তিপূজার আপস প্রস্তাব দিলে মক্কায় অবতীর্ণ হয়। এটি তাওহিদে আপসহীন দৃঢ়তা ও ধর্মীয় জবরদস্তিহীনতা ঘোষণা করে।",
            themeEn = "Zero compromise on pure monotheism (Tawhid), mutual clarity ('To you your religion, and to me mine'), and daily renewal of freedom from Shirk.",
            themeBn = "তাওহিদে কোনো আপস নয়, ধর্মীয় স্পষ্টতা এবং প্রতিদিন শিরক থেকে মুক্ত থাকার অঙ্গীকার।",
            ref = "Sunan Abi Dawud 5055 • Tafsir Ibn Kathir"
        ),
        110 to CompactSurahInfo(
            bgEn = "The last complete Surah revealed in Madinah after the peaceful Conquest of Makkah, as tribes entered Islam in crowds. Ibn Abbas (RA) recognized it as a tender sign that the Prophet's ﷺ mission was complete and his meeting with Allah was near.",
            bgBn = "মক্কা বিজয়ের পর দলে দলে মানুষ ইসলাম গ্রহণ করতে থাকলে মদীনায় অবতীর্ণ সর্বশেষ পূর্ণাঙ্গ সূরা। হযরত ইবনে আব্বাস (রা.) বুঝেছিলেন এটি রাসূল ﷺ-এর মিশন পূর্ণ হওয়ার ইঙ্গিত।",
            themeEn = "Responding to great victory not with pride, but with humble praise (Tasbih), gratitude (Hamd), and seeking forgiveness (Istighfar) from Allah, the Ever-Accepting of Repentance.",
            themeBn = "বিজয়ের পর অহংকার নয়, বরং বিনম্র তাসবিহ, প্রশংসা ও ক্ষমা প্রার্থনার (ইস্তিগফার) মাধ্যমে আল্লাহর শোকর আদায়।",
            ref = "Sahih al-Bukhari 4970 • Tafsir Ibn Kathir"
        ),
        111 to CompactSurahInfo(
            bgEn = "Revealed in early Makkah when the Prophet ﷺ gathered his clan on Mount Safa to invite them gently to Islam and his own uncle Abu Lahab publicly cursed him. Demonstrates that bloodline and wealth never replace faith and character.",
            bgBn = "মক্কায় সাফা পাহাড়ে নিজ গোত্রকে ইসলামের দাওয়াত দিলে চাচা আবু লাহাব প্রকাশ্যে অভিশাপ দেওয়ায় অবতীর্ণ হয়। বংশমর্যাদা ও সম্পদ কখনো ঈমানের বিকল্প নয়।",
            themeEn = "Neither lineage nor riches protect against arrogant hostility to truth; every person is judged solely by faith and deeds.",
            themeBn = "বংশগৌরব বা সম্পদ সত্যের বিরোধিতাকারীকে রক্ষা করতে পারে না; বিচার হয় কেবল ঈমান ও আমলের ভিত্তিতে।",
            ref = "Sahih al-Bukhari 4971 • Tafsir Ibn Kathir"
        ),
        112 to CompactSurahInfo(
            bgEn = "Revealed in Makkah when polytheists asked the Prophet ﷺ, 'Describe the lineage of your Lord to us.' In four crystalline verses it defines pure Tawhid; the Prophet ﷺ taught that it equals one-third of the Quran in core meaning.",
            bgBn = "মক্কায় মুশরিকরা আল্লাহর পরিচয় জানতে চাইলে চারটি অনন্য আয়াতে খাঁটি তাওহিদের ঘোষণা হিসেবে অবতীর্ণ হয়। রাসূল ﷺ একে অর্থের দিক থেকে কুরআনের এক-তৃতীয়াংশের সমতুল্য বলেছেন।",
            themeEn = "Allah is uniquely One (Ahad), the Eternal Refuge upon whom all depend (As-Samad), neither begetting nor begotten, and wholly incomparable.",
            themeBn = "আল্লাহ এক ও অদ্বিতীয় (আহাদ), অমুখাপেক্ষী আশ্রয়স্থল (সামাদ), কারো জন্মদাতা বা জাত নন এবং তাঁর সমকক্ষ কেউ নেই।",
            ref = "Sahih al-Bukhari 5013 • Tafsir Ibn Kathir"
        ),
        113 to CompactSurahInfo(
            bgEn = "The first of the Mu'awwidhatayn (Two Surahs of Seeking Refuge), recited daily by the Prophet ﷺ in the morning, evening, after every Fard Salah, and before sleep for divine protection.",
            bgBn = "মুআব্বিযাতাইনের (সুরক্ষার দুই সূরা) প্রথমটি; রাসূল ﷺ প্রতিদিন সকাল-সন্ধ্যা, প্রতি ফরজ নামাজের পর এবং ঘুমানোর আগে আল্লাহর আশ্রয় প্রার্থনায় এটি পাঠ করতেন।",
            themeEn = "Seeking shelter in the Lord of Daybreak (Rabb al-Falaq) from external harms, darkness, malice, sorcery, and destructive envy.",
            themeBn = "ভোরের রবের (রাব্বুল ফালাক) কাছে সৃষ্টির অনিষ্ট, অন্ধকার, জাদু ও হিংসুকের হিংসা থেকে আশ্রয় প্রার্থনা।",
            ref = "Sahih al-Bukhari 5017 • Sunan Abi Dawud 1523"
        ),
        114 to CompactSurahInfo(
            bgEn = "The closing Surah of the Holy Quran and the second of the Mu'awwidhatayn. While Al-Falaq guards from outer harms, An-Nas seeks refuge in Allah's Lordship, Sovereignty, and Divinity against inner whispers (Waswasah).",
            bgBn = "পবিত্র কুরআনের সমাপনী সূরা এবং মুআব্বিযাতাইনের দ্বিতীয়টি। সূরা ফালাক বাহ্যিক ক্ষতি থেকে আর সূরা নাস অন্তরের গোপন কুমন্ত্রণা (ওয়াসওয়াসা) থেকে আল্লাহর আশ্রয় প্রার্থনা শেখায়।",
            themeEn = "Seeking sanctuary in the Lord, King, and God of all humanity from sneaking whispers that enter the heart from both jinn and humans.",
            themeBn = "মানবজাতির রব, অধিপতি ও উপাস্য আল্লাহর কাছে জিন ও মানুষের কুমন্ত্রণা থেকে অন্তরের সুরক্ষা প্রার্থনা।",
            ref = "Sahih al-Bukhari 5017 • Tafsir Ibn Kathir"
        )
    )

    fun hasCustomContextFor(surahNumber: Int): Boolean = full114Catalog.containsKey(surahNumber)

    fun contextCount(): Int = full114Catalog.size

    fun forSurah(surahNumber: Int): SurahAuthenticContext {
        val meta = SurahCatalog.getMeta(surahNumber)
        val isMadinan = meta.revelationPlace.equals("Medinan", ignoreCase = true) ||
            meta.revelationPlace.equals("Madinan", ignoreCase = true)
        val periodEn = if (isMadinan) "Madinan Period (Post-Hijrah)" else "Makkan Period (Pre-Hijrah)"
        val periodBn = if (isMadinan) "মাদানী যুগ (হিজরত-পরবর্তী)" else "মক্কী যুগ (হিজরত-পূর্ববর্তী)"

        val info = full114Catalog[surahNumber]
        if (info != null) {
            val virtueEn = when (surahNumber) {
                1 -> "Recited in every Rak'ah of Salah; the Prophet ﷺ called it the greatest Surah in the Quran (Sahih al-Bukhari 4474)."
                2 -> "Shaytan flees from a home where Surah Al-Baqarah is recited; its last two verses suffice one through the night (Sahih Muslim 780, Bukhari 5009)."
                3 -> "Alongside Al-Baqarah, it arrives as two radiant clouds interceding for its companions on Judgment Day (Sahih Muslim 804)."
                18 -> "Reciting Surah Al-Kahf on Friday illuminates the believer with light between the two Fridays and guards against Dajjal (Sahih Muslim 809)."
                36 -> "Classical scholars highlight its crystal-clear summary of Tawhid, Prophethood, and Resurrection for spiritual reflection."
                67 -> "The Prophet ﷺ recited Surah Al-Mulk every night before sleeping; it intercedes for its reciter until forgiven (Jami at-Tirmidhi 2891)."
                97 -> "Honors Laylat al-Qadr, a single night of worship better than a thousand months (Sahih al-Bukhari 2014)."
                103 -> "Imam ash-Shafi'i noted that deeply reflecting upon Surah Al-'Asr alone suffices as clear guidance for humanity."
                112 -> "Equals one-third of the Quran in core meaning of pure Tawhid (Sahih al-Bukhari 5013)."
                113, 114 -> "The Mu'awwidhatayn recited morning, evening, after every Fard prayer, and before sleep for Allah's shelter (Sahih al-Bukhari 5017)."
                else -> "Reciting with reflection (Tadabbur) earns ten rewards for every Arabic letter recited (Jami at-Tirmidhi 2910)."
            }
            val virtueBn = when (surahNumber) {
                1 -> "প্রতিটি নামাজের রাকাতে পাঠ করা হয়; রাসূল ﷺ একে কুরআনের সর্বশ্রেষ্ঠ সূরা বলেছেন (সহীহ বুখারী ৪৪৭৪)।"
                2 -> "যে ঘরে সূরা বাকারা পাঠ করা হয় সেখান থেকে শয়তান পালিয়ে যায়; এর শেষ দুই আয়াত রাতের সুরক্ষার জন্য যথেষ্ট (সহীহ মুসলিম ৭৮০)।"
                3 -> "সূরা বাকারার সাথে এটি কিয়ামতের দিন পাঠকারীর জন্য সুপারিশ করবে (সহীহ মুসলিম ৮০৪)।"
                18 -> "জুমআর দিন সূরা কাহফ তিলাওয়াত করলে দুই জুমআর মধ্যবর্তী সময় নূরে আলোকিত থাকে (সহীহ মুসলিম ৮০৯)।"
                36 -> "তাওহিদ, রিসালাত ও আখিরাতের অনন্য সারসংক্ষেপের জন্য এই সূরা হৃদয়ে গভীর প্রশান্তি আনে।"
                67 -> "রাসূল ﷺ প্রতি রাতে ঘুমানোর আগে সূরা মুলক তিলাওয়াত করতেন; এটি ক্ষমা না হওয়া পর্যন্ত সুপারিশ করে (তিরমিযী ২৮৯১)।"
                97 -> "হাজার মাসের চেয়েও উত্তম মহিমান্বিত রজনী লাইলাতুল কদরের মর্যাদা বর্ণনা করে (সহীহ বুখারী ২০১৪)।"
                103 -> "ইমাম শাফিঈ (রহ.) বলেন, কেবল সূরা আসর নিয়ে গভীর চিন্তা করাই মানুষের হিদায়াতের জন্য যথেষ্ট।"
                112 -> "খাঁটি তাওহিদের অর্থের দিক থেকে এটি কুরআনের এক-তৃতীয়াংশের সমতুল্য (সহীহ বুখারী ৫০১৩)।"
                113, 114 -> "সকাল-সন্ধ্যা, ফরজ নামাজের পর ও ঘুমানোর আগে সুরক্ষার জন্য রাসূল ﷺ নিয়মিত পাঠ করতেন (সহীহ বুখারী ৫০১৭)।"
                else -> "তাদাব্বুরসহ প্রতিটি আরবি অক্ষর তিলাওয়াতে দশটি করে নেকি লেখা হয় (তিরমিযী ২৯১০)।"
            }
            return SurahAuthenticContext(
                surahNumber = surahNumber,
                periodDetailEn = periodEn,
                periodDetailBn = periodBn,
                revelationBackgroundEn = info.bgEn,
                revelationBackgroundBn = info.bgBn,
                coreThemesEn = info.themeEn,
                coreThemesBn = info.themeBn,
                propheticVirtueEn = virtueEn,
                propheticVirtueBn = virtueBn,
                classicalSourceRef = info.ref
            )
        }

        // Safe defensive fallback (unreachable for 1..114 since all 114 Surahs are populated above)
        return SurahAuthenticContext(
            surahNumber = surahNumber,
            periodDetailEn = periodEn,
            periodDetailBn = periodBn,
            revelationBackgroundEn = "Surah ${meta.englishName} (${meta.arabicName}, ${meta.ayahCount} verses) was revealed in the $periodEn.",
            revelationBackgroundBn = "সূরা ${meta.banglaName} (${meta.arabicName}, ${meta.ayahCount} আয়াত) $periodBn-এ অবতীর্ণ।",
            coreThemesEn = "Guidance in Tawhid, worship, and moral character.",
            coreThemesBn = "তাওহিদ, ইবাদত এবং উত্তম চরিত্রের হিদায়াত।",
            propheticVirtueEn = "Every letter recited brings ten rewards (Jami at-Tirmidhi 2910).",
            propheticVirtueBn = "প্রতিটি অক্ষর তিলাওয়াতে দশটি নেকি (তিরমিযী ২৯১০)।",
            classicalSourceRef = "Tafsir Ibn Kathir • Ma'arif al-Quran"
        )
    }
}

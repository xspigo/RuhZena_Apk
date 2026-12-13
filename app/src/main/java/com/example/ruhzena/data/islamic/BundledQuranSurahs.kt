package com.example.ruhzena.data.islamic

import com.example.ruhzena.core.i18n.AppLanguage

object BanglaPhoneticConverter {

    private val exactSacredWords = mapOf(
        "allaah" to "আল্লাহ", "allah" to "আল্লাহ",
        "allaahu" to "আল্লাহু", "allahu" to "আল্লাহু",
        "allaaha" to "আল্লাহা", "allaha" to "আল্লাহা",
        "allaahi" to "আল্লাহি", "allahi" to "আল্লাহি",
        "allaahumma" to "আল্লাহুম্মা", "allahumma" to "আল্লাহুম্মা",
        "lillaahi" to "লিল্লাহি", "lillahi" to "লিল্লাহি",
        "lillaah" to "লিল্লাহ", "lillah" to "লিল্লাহ",
        "bismillaahir" to "বিসমিল্লাহির", "bismillaahi" to "বিসমিল্লাহি",
        "bismillaah" to "বিসমিল্লাহ",
        "rahmaanir" to "রাহমানির", "rahmaani" to "রাহমানি", "rahmaan" to "রাহমান",
        "raheem" to "রাহীম", "raheemi" to "রাহীমি", "raheemun" to "রাহীমুন",
        "alhamdu" to "আলহামদু", "rabbil" to "রাব্বিল",
        "wa" to "ওয়া", "fee" to "ফী", "fi" to "ফী", "laa" to "লা", "maa" to "মা",
        "min" to "মিন", "hum" to "হুম", "kum" to "কুম", "huwa" to "হুওয়া",
        "hiya" to "হিয়া", "inna" to "ইন্না", "innaa" to "ইন্না", "illaa" to "ইল্লা",
        "qul" to "কুল", "yawmi" to "ইয়াওমি", "yawma" to "ইয়াওমা", "yawmid" to "ইয়াওমিদ",
        "rabbi" to "রাব্বি", "rabbu" to "রাব্বু", "rabbuka" to "রাব্বুকা",
        "rabbika" to "রাব্বিকা", "rabbukum" to "রাব্বুকুম",
        "subhaana" to "সুবহানা", "subhaanallaahi" to "সুবহানাল্লাহি",
        "subhaanallaah" to "সুবহানাল্লাহ",
        "akbar" to "আকবার", "akbaru" to "আকবার"
    )

    private val doubledConjuncts = mapOf(
        'l' to "ল্ল",
        'b' to "ব্ব",
        'm' to "ম্ম",
        'n' to "ন্ন",
        't' to "ত্ত",
        'd' to "দ্দ",
        's' to "স্স",
        'k' to "ক্ক",
        'j' to "জ্জ",
        'q' to "ক্বক্ব"
    )

    private val singleConsonants = mapOf(
        'b' to "ব", 'c' to "স", 'd' to "দ", 'f' to "ফ", 'g' to "গ", 'h' to "হ",
        'j' to "জ", 'k' to "ক", 'l' to "ল", 'm' to "ম", 'n' to "ন", 'p' to "প",
        'q' to "ক্ব", 'r' to "র", 's' to "স", 't' to "ত", 'v' to "ভ", 'z' to "য"
    )

    private val digraphConsonants = mapOf(
        "sh" to "শ",
        "kh" to "খ",
        "gh" to "গ",
        "th" to "ছ",
        "dh" to "য",
        "zh" to "য",
        "ph" to "ফ",
        "ch" to "চ"
    )

    private val tokenSplitRegex = Regex("(\\s+|[.,;:!?()—–-]+)")
    private val delimiterOnlyRegex = Regex("^(\\s+|[.,;:!?()—–-]+)$")

    /**
     * Converts standard Quranic Latin transliteration into accurate, native-grade Bangla phonetic
     * reading aid using proper Bengali dependent vowel signs (কার: া, ি, ী, ু, ূ, ে, ো),
     * authentic geminate conjuncts (ল্ল, ব্ব, ম্ম, ন্ন, ত্ত, দ্দ), and Arabic phonology.
     */
    fun toBanglaPhonetic(latin: String, arabicHint: String = ""): String {
        if (latin.isBlank()) return ""
        var s = latin.trim()
            .replace("ā", "aa").replace("Ā", "Aa")
            .replace("ī", "ee").replace("Ī", "Ee")
            .replace("ū", "oo").replace("Ū", "Oo")
            .replace("ḥ", "h").replace("Ḥ", "H")
            .replace("ṣ", "s").replace("Ṣ", "S")
            .replace("ḍ", "d").replace("Ḍ", "D")
            .replace("ṭ", "t").replace("Ṭ", "T")
            .replace("ẓ", "z").replace("Ẓ", "Z")
            .replace("ḏ", "dh").replace("Ḏ", "Dh")
            .replace("ġ", "gh").replace("Ġ", "Gh")
            .replace("’", "'").replace("‘", "'").replace("`", "'")

        // Fix known upstream corpus omission where "hudal lilmuttaqeen" lost its initial 'h'
        if (s.contains("udal lilmuttaqeen", ignoreCase = true) && arabicHint.contains("هُد")) {
            s = s.replace("udal lilmuttaqeen", "hudal lilmuttaqeen", ignoreCase = true)
        }

        val out = StringBuilder(s.length * 2)
        var lastEnd = 0
        for (match in tokenSplitRegex.findAll(s)) {
            if (match.range.first > lastEnd) {
                out.append(convertWord(s.substring(lastEnd, match.range.first)))
            }
            out.append(match.value)
            lastEnd = match.range.last + 1
        }
        if (lastEnd < s.length) {
            out.append(convertWord(s.substring(lastEnd)))
        }
        return out.toString()
    }

    private fun convertWord(word: String): String {
        if (word.isEmpty() || delimiterOnlyRegex.matches(word)) return word
        val low = word.lowercase()
        exactSacredWords[low]?.let { return it }

        val sb = StringBuilder(word.length * 2)
        var i = 0
        val n = low.length
        var afterConsonant = false

        while (i < n) {
            val ch = low[i]

            // Apostrophe (Arabic Ayn ع or Hamza ء)
            if (ch == '\'') {
                if (i == 0) {
                    afterConsonant = false
                } else if (i + 1 < n && low[i + 1] in "aeiou") {
                    if (afterConsonant) sb.append('\'')
                    afterConsonant = false
                } else {
                    sb.append('\'')
                    afterConsonant = false
                }
                i++
                continue
            }

            // Special Arabic geminated "iyyaa" / "iyya" (e.g. Iyyaaka -> ইয়্যাকা)
            if (low.startsWith("iyyaa", i) || low.startsWith("iyya", i)) {
                val len = if (low.startsWith("iyyaa", i)) 5 else 4
                sb.append(if (afterConsonant) "িয়্যা" else "ইয়্যা")
                afterConsonant = false
                i += len
                continue
            }

            // Vowel combinations -> dependent vowel sign (kar) after consonant, independent vowel otherwise
            var vStep = 0
            var indep = ""
            var kar = ""
            when {
                low.startsWith("aaa", i) -> { vStep = 3; indep = "আ"; kar = "া" }
                low.startsWith("eee", i) -> { vStep = 3; indep = "ঈ"; kar = "ী" }
                low.startsWith("ooo", i) -> { vStep = 3; indep = "ঊ"; kar = "ূ" }
                low.startsWith("aa", i) -> { vStep = 2; indep = "আ"; kar = "া" }
                low.startsWith("ee", i) -> { vStep = 2; indep = "ঈ"; kar = "ী" }
                low.startsWith("oo", i) -> { vStep = 2; indep = "ঊ"; kar = "ূ" }
                low.startsWith("ai", i) -> { vStep = 2; indep = "আই"; kar = "াই" }
                low.startsWith("ay", i) -> {
                    if (i + 2 < n && low[i + 2] in "aeiouy") {
                        vStep = 1; indep = "আ"; kar = "া"
                    } else {
                        vStep = 2; indep = "আই"; kar = "াই"
                    }
                }
                low.startsWith("au", i) -> { vStep = 2; indep = "আও"; kar = "াও" }
                low.startsWith("aw", i) -> {
                    if (i + 2 < n && low[i + 2] in "aeiouw") {
                        vStep = 1; indep = "আ"; kar = "া"
                    } else {
                        vStep = 2; indep = "আও"; kar = "াও"
                    }
                }
                ch == 'a' -> { vStep = 1; indep = "আ"; kar = "া" }
                ch == 'i' -> { vStep = 1; indep = "ই"; kar = "ি" }
                ch == 'u' -> { vStep = 1; indep = "উ"; kar = "ু" }
                ch == 'e' -> { vStep = 1; indep = "এ"; kar = "ে" }
                ch == 'o' -> { vStep = 1; indep = "ও"; kar = "ো" }
            }

            if (vStep > 0) {
                sb.append(if (afterConsonant) kar else indep)
                afterConsonant = false
                i += vStep
                continue
            }

            // 'w' glide (wa -> ওয়া, ww -> উওয়)
            if (ch == 'w') {
                if (i + 1 < n && low[i + 1] == 'w') {
                    sb.append("উওয়")
                    afterConsonant = true
                    i += 2
                } else {
                    sb.append("ওয়")
                    afterConsonant = true
                    i += 1
                }
                continue
            }

            // 'y' glide (ya -> ইয়া, yu/yoo -> ইউ, yy -> ইয়্য)
            if (ch == 'y') {
                if (i + 1 < n && low[i + 1] == 'y') {
                    sb.append(if (afterConsonant) "্য" else "ইয়্য")
                    afterConsonant = true
                    i += 2
                } else if (!afterConsonant && i + 1 < n && (low[i + 1] == 'u' || low[i + 1] == 'o')) {
                    sb.append("ইউ")
                    afterConsonant = false
                    i += if (low.startsWith("yoo", i)) 3 else 2
                } else {
                    sb.append("ইয়")
                    afterConsonant = true
                    i += 1
                }
                continue
            }

            // Digraph consonants (sh, kh, gh, th, dh, zh, ph, ch)
            if (i + 1 < n) {
                val pair = low.substring(i, i + 2)
                val dg = digraphConsonants[pair]
                if (dg != null) {
                    sb.append(dg)
                    afterConsonant = true
                    i += 2
                    continue
                }
            }

            // Geminate (doubled) consonants using native Bengali conjuncts
            if (i + 1 < n && low[i + 1] == ch && singleConsonants.containsKey(ch)) {
                sb.append(doubledConjuncts[ch] ?: (singleConsonants[ch] + singleConsonants[ch]))
                afterConsonant = true
                i += 2
                continue
            }

            // Single consonant
            val single = singleConsonants[ch]
            if (single != null) {
                sb.append(single)
                afterConsonant = true
                i += 1
                continue
            }

            sb.append(word[i])
            afterConsonant = false
            i += 1
        }
        return sb.toString()
    }
}

/**
 * Formats Quranic & Dua phonetic transliteration cleanly according to the user's selected AppLanguage
 * so Bangla, Turkish, Indonesian, Malay, French, Urdu, Arabic, and English speakers all receive
 * accurate, natural reading guides rather than raw English or broken character substitutions.
 */
object QuranTransliterationFormatter {

    fun forAyah(ayah: QuranAyah, language: AppLanguage): String = when (language) {
        AppLanguage.BANGLA -> ayah.banglaTransliteration.ifBlank {
            BanglaPhoneticConverter.toBanglaPhonetic(ayah.englishTransliteration, ayah.arabicText)
        }
        AppLanguage.ENGLISH -> cleanLatin(ayah.englishTransliteration)
        AppLanguage.TURKISH -> toTurkishPhonetic(ayah.englishTransliteration)
        AppLanguage.INDONESIAN, AppLanguage.MALAY -> toIndonesianMalayPhonetic(ayah.englishTransliteration)
        AppLanguage.FRENCH -> toFrenchPhonetic(ayah.englishTransliteration)
        AppLanguage.URDU -> cleanLatin(ayah.englishTransliteration)
        AppLanguage.ARABIC -> ayah.arabicText
    }

    private fun cleanLatin(latin: String): String =
        latin.trim().replace("udal lilmuttaqeen", "hudal lilmuttaqeen", ignoreCase = true)

    private fun toTurkishPhonetic(latin: String): String {
        val s = cleanLatin(latin)
        if (s.isBlank()) return ""
        return s
            .replace("Sh", "Ş").replace("sh", "ş")
            .replace("Ch", "Ç").replace("ch", "ç")
            .replace("Gh", "Ğ").replace("gh", "ğ")
            .replace("Kh", "H").replace("kh", "h")
            .replace("Dh", "Z").replace("dh", "z")
            .replace("Th", "S").replace("th", "s")
            .replace("J", "C").replace("j", "c")
            .replace("W", "V").replace("w", "v")
            .replace("aa", "â").replace("ee", "î").replace("oo", "û")
            .replace("ā", "â").replace("ī", "î").replace("ū", "û")
            .replace("Q", "K").replace("q", "k")
    }

    private fun toIndonesianMalayPhonetic(latin: String): String {
        val s = cleanLatin(latin)
        if (s.isBlank()) return ""
        return s
            .replace("Sh", "Sy").replace("sh", "sy")
            .replace("Dh", "Dz").replace("dh", "dz")
            .replace("Th", "Ts").replace("th", "ts")
            .replace("ee", "ī").replace("oo", "ū").replace("aa", "ā")
    }

    private fun toFrenchPhonetic(latin: String): String {
        val s = cleanLatin(latin)
        if (s.isBlank()) return ""
        return s
            .replace("Sh", "Ch").replace("sh", "ch")
            .replace("oo", "ou").replace("ū", "ou")
            .replace("ee", "î").replace("ī", "î")
            .replace("aa", "â").replace("ā", "â")
            .replace("J", "Dj").replace("j", "dj")
    }
}


object BundledQuranSurahs {
    private val map: Map<Int, List<QuranAyah>> = mapOf(
        1 to listOf(
            QuranAyah(1, 1, 1, "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", "পরম করুণাময় অসীম দয়ালু আল্লাহর নামে শুরু করছি।", "Bismillāhir-Raḥmānir-Raḥīm", "বিসমিল্লাহির রাহমানির রাহীম"),
            QuranAyah(1, 2, 2, "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَـٰلَمِينَ", "All praise is due to Allah, Lord of the worlds.", "সমস্ত প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য।", "Al-ḥamdu lillāhi Rabbil-'ālamīn", "আলহামদু লিল্লাহি রাব্বিল আলামীন"),
            QuranAyah(1, 3, 3, "ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ", "The Entirely Merciful, the Especially Merciful.", "পরম করুণাময়, অসীম দয়ালু।", "Ar-Raḥmānir-Raḥīm", "আর-রাহমানির রাহীম"),
            QuranAyah(1, 4, 4, "مَـٰلِكِ يَوْمِ ٱلدِّينِ", "Sovereign of the Day of Recompense.", "প্রতিদান দিবসের মালিক।", "Māliki yawmid-dīn", "মালিকি ইয়াওমিদ্দীন"),
            QuranAyah(1, 5, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "It is You we worship and You we ask for help.", "আমরা কেবল আপনারই ইবাদত করি এবং আপনারই সাহায্য চাই।", "Iyyāka na'budu wa iyyāka nasta'īn", "ইয়্যাকা না'বুদু ওয়া ইয়্যাকা নাস্তাঈন"),
            QuranAyah(1, 6, 6, "ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ", "Guide us to the straight path.", "আমাদেরকে সরল পথ প্রদর্শন করুন।", "Ihdinaṣ-ṣirāṭal-mustaqīm", "ইহদিনাস সিরাতাল মুস্তাক্বীম"),
            QuranAyah(1, 7, 7, "صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ", "The path of those upon whom You have bestowed favor, not of those who have evoked anger or of those who are astray.", "তাদের পথ, যাদের আপনি অনুগ্রহ করেছেন; তাদের নয় যারা ক্রোধের শিকার ও পথভ্রষ্ট হয়েছে।", "Ṣirāṭallaḏīna an'amta 'alayhim ġayril-maġḍūbi 'alayhim wa laḍ-ḍāllīn", "সিরাতাল্লাযীনা আনআমতা আলাইহিম গাইরিল মাগদূবি আলাইহিম ওয়ালাদ দ্বাল্লীন")
        ),
        97 to listOf(
            QuranAyah(97, 1, 6126, "إِنَّآ أَنزَلْنَـٰهُ فِى لَيْلَةِ ٱلْقَدْرِ", "Indeed, We sent the Qur'an down during the Night of Decree.", "নিশ্চয়ই আমি এটি নাযিল করেছি কদরের রজনীতে।", "Innā anzalnāhu fī laylatil-qadr", "ইন্না আনযালনাহু ফী লাইলাতিল ক্বাদর"),
            QuranAyah(97, 2, 6127, "وَمَآ أَدْرَىٰكَ مَا لَيْلَةُ ٱلْقَدْرِ", "And what can make you know what is the Night of Decree?", "আর আপনি কি জানেন কদরের রজনী কী?", "Wa mā adrāka mā laylatul-qadr", "ওয়ামা আদরাকা মা লাইলাতুল ক্বাদর"),
            QuranAyah(97, 3, 6128, "لَيْلَةُ ٱلْقَدْرِ خَيْرٌ مِّنْ أَلْفِ شَهْرٍ", "The Night of Decree is better than a thousand months.", "কদরের রজনী হাজার মাসের চেয়েও উত্তম।", "Laylatul-qadri khayrum min alfi shahr", "লাইলাতুল ক্বাদরি খাইরুম মিন আলফি শাহর"),
            QuranAyah(97, 4, 6129, "تَنَزَّلُ ٱلْمَلَـٰٓئِكَةُ وَٱلرُّوحُ فِيهَا بِإِذْنِ رَبِّهِم مِّن كُلِّ أَمْرٍ", "The angels and the Spirit descend therein by permission of their Lord for every matter.", "সে রাতে ফেরেশতারা ও রূহ তাদের প্রতিপালকের অনুমতিক্রমে প্রতিটি সিদ্ধান্ত নিয়ে অবতরণ করেন।", "Tanazzalul-malā'ikatu war-rūḥu fīhā bi-idhni rabbihim min kulli amr", "তানাযযালুল মালাইকাতু ওয়ার-রূহু ফীহা বিইযনি রাব্বিহিম মিন কুল্লি আমর"),
            QuranAyah(97, 5, 6130, "سَلَـٰمٌ هِىَ حَتَّىٰ مَطْلَعِ ٱلْفَجْرِ", "Peace it is until the emergence of dawn.", "ফজরের উদয় পর্যন্ত তা শান্তিময়।", "Salāmun hiya ḥattā maṭla'il-fajr", "সালামুন হিয়া হাত্তা মাতলা'ইল ফাজর")
        ),
        103 to listOf(
            QuranAyah(103, 1, 6177, "وَٱلْعَصْرِ", "By time,", "মহাকালের শপথ,", "Wal-'aṣr", "ওয়াল আসর"),
            QuranAyah(103, 2, 6178, "إِنَّ ٱلْإِنسَـٰنَ لَفِى خُسْرٍ", "Indeed, mankind is in loss,", "নিশ্চয় মানুষ ক্ষতির মধ্যে রয়েছে,", "Innal-insāna lafī khusr", "ইন্নাল ইনসানা লাফী খুসর"),
            QuranAyah(103, 3, 6179, "إِلَّا ٱلَّذِينَ ءَامَنُوا۟ وَعَمِلُوا۟ ٱلصَّـٰلِحَـٰتِ وَتَوَاصَوْا۟ بِٱلْحَقِّ وَتَوَاصَوْا۟ بِٱلصَّبْرِ", "Except for those who have believed and done righteous deeds and advised each other to truth and advised each other to patience.", "তবে তারা ব্যতীত যারা ঈমান এনেছে, সৎকর্ম করেছে এবং পরস্পরকে সত্য ও ধৈর্যের উপদেশ দিয়েছে।", "Illallaḏīna āmanū wa 'amiluṣ-ṣāliḥāti wa tawāṣaw bil-ḥaqqi wa tawāṣaw biṣ-ṣabr", "ইল্লাল্লাযীনা আমানূ ওয়া আমিলুস সালিহাতি ওয়া তাওয়াসাও বিল-হাক্কি ওয়া তাওয়াসাও বিস-সাবর")
        ),
        108 to listOf(
            QuranAyah(108, 1, 6205, "إِنَّآ أَعْطَيْنَـٰكَ ٱلْكَوْثَرَ", "Indeed, We have granted you Al-Kawthar.", "নিশ্চয়ই আমি আপনাকে কাউসার দান করেছি।", "Innā a'ṭaynākal-kawthar", "ইন্না আ'তাইনাকাল কাউসার"),
            QuranAyah(108, 2, 6206, "فَصَلِّ لِرَبِّكَ وَٱنْحَرْ", "So pray to your Lord and sacrifice.", "অতএব আপনার প্রতিপালকের উদ্দেশ্যে নামাজ আদায় করুন এবং কুরবানি করুন।", "Faṣalli lirabbika wanḥar", "ফাসাল্লি লিরাব্বিকা ওয়ানহার"),
            QuranAyah(108, 3, 6207, "إِنَّ شَانِئَكَ هُوَ ٱلْأَبْتَرُ", "Indeed, your enemy is the one cut off.", "নিশ্চয়ই আপনার বিদ্বেষীই নির্বংশ।", "Inna shāni'aka huwal-abtar", "ইন্না শানি'আকা হুওয়াল আবতার")
        ),
        109 to listOf(
            QuranAyah(109, 1, 6208, "قُلْ يَـٰٓأَيُّهَا ٱلْكَـٰفِرُونَ", "Say, 'O disbelievers,'", "বলুন, হে কাফিরগণ,", "Qul yā ayyuhal-kāfirūn", "কুল ইয়া আইয়্যুহাল কাফিরূন"),
            QuranAyah(109, 2, 6209, "لَآ أَعْبُدُ مَا تَعْبُدُونَ", "I do not worship what you worship.", "আমি তার ইবাদত করি না, যার ইবাদত তোমরা কর।", "Lā a'budu mā ta'budūn", "লা আ'বুদু মা তা'বুদূন"),
            QuranAyah(109, 3, 6210, "وَلَآ أَنتُمْ عَـٰبِدُونَ مَآ أَعْبُدُ", "Nor are you worshippers of what I worship.", "এবং তোমরাও তাঁর ইবাদতকারী নও, যাঁর ইবাদত আমি করি।", "Wa lā antum 'ābidūna mā a'bud", "ওয়া লা আনতুম আবিদুনা মা আ'বুদ"),
            QuranAyah(109, 4, 6211, "وَلَآ أَنَا۠ عَابِدٌ مَّا عَبَدتُّمْ", "Nor will I be a worshipper of what you worship.", "এবং আমি কখনো তার ইবাদতকারী হবো না যার ইবাদত তোমরা করেছ।", "Wa lā ana 'ābidum mā 'abattum", "ওয়া লা আনা আবিদুম মা আবাত্তুম"),
            QuranAyah(109, 5, 6212, "وَلَآ أَنتُمْ عَـٰبِدُونَ مَآ أَعْبُدُ", "Nor will you be worshippers of what I worship.", "এবং তোমরাও তাঁর ইবাদতকারী নও যাঁর ইবাদত আমি করি।", "Wa lā antum 'ābidūna mā a'bud", "ওয়া লা আনতুম আবিদুনা মা আ'বুদ"),
            QuranAyah(109, 6, 6213, "لَكُمْ دِينُكُمْ وَلِىَ دِينِ", "For you is your religion, and for me is my religion.", "তোমাদের জন্য তোমাদের দ্বীন, আর আমার জন্য আমার দ্বীন।", "Lakum dīnukum wa liya dīn", "লাকুম দীনুকুম ওয়ালিয়া দীন")
        ),
        110 to listOf(
            QuranAyah(110, 1, 6214, "إِذَا جَآءَ نَصْرُ ٱللَّهِ وَٱلْفَتْحُ", "When the victory of Allah has come and the conquest,", "যখন আল্লাহর সাহায্য ও বিজয় আসবে,", "Idhā jā'a naṣrullāhi wal-fatḥ", "ইযা জা'আ নাসরুল্লাহি ওয়াল ফাতহ"),
            QuranAyah(110, 2, 6215, "وَرَأَيْتَ ٱلنَّاسَ يَدْخُلُونَ فِى دِينِ ٱللَّهِ أَفْوَاجًا", "And you see the people entering into the religion of Allah in multitudes,", "এবং আপনি মানুষকে দলে দলে আল্লাহর দ্বীনে প্রবেশ করতে দেখবেন,", "Wa ra'aytan-nāsa yadkhulūna fī dīnillāhi afwājā", "ওয়া রাআইতান নাসা ইয়াদখুলূনা ফী দীনিল্লাহি আফওয়াজা"),
            QuranAyah(110, 3, 6216, "فَسَبِّحْ بِحَمْدِ رَبِّكَ وَٱسْتَغْفِرْهُ ۚ إِنَّهُۥ كَانَ تَوَّابًۢا", "Then exalt Him with praise of your Lord and ask forgiveness of Him. Indeed, He is ever Accepting of repentance.", "তখন আপনার প্রতিপালকের প্রশংসাসহ পবিত্রতা ঘোষণা করুন এবং তাঁর কাছে ক্ষমা প্রার্থনা করুন। নিশ্চয় তিনি তওবা কবুলকারী।", "Fasabbiḥ biḥamdi rabbika wastaghfirh, innahu kāna tawwābā", "ফাসাব্বিহ বিহামদি রাব্বিকা ওয়াস্তাগফিরহু, ইন্নাহু কানা তাউওয়াবা")
        ),
        112 to listOf(
            QuranAyah(112, 1, 6222, "قُلْ هُوَ ٱللَّهُ أَحَدٌ", "Say, 'He is Allah, [who is] One,'", "বলুন, তিনি আল্লাহ, এক ও অদ্বিতীয়।", "Qul huwallāhu aḥad", "কুল হুওয়াল্লাহু আহাদ"),
            QuranAyah(112, 2, 6223, "ٱللَّهُ ٱلصَّمَدُ", "Allah, the Eternal Refuge.", "আল্লাহ অমুখাপেক্ষী।", "Allāhuṣ-ṣamad", "আল্লাহুস সামাদ"),
            QuranAyah(112, 3, 6224, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "He neither begets nor is born,", "তিনি কাউকে জন্ম দেননি এবং তাঁকেও জন্ম দেওয়া হয়নি।", "Lam yalid wa lam yūlad", "লাম ইয়ালিদ ওয়া লাম ইউলাদ"),
            QuranAyah(112, 4, 6225, "وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ", "Nor is there to Him any equivalent.", "এবং তাঁর সমতুল্য কেউ নেই।", "Wa lam yakul lahu kufuwan aḥad", "ওয়া লাম ইয়াকুল লাহু কুফুওয়ান আহাদ")
        ),
        113 to listOf(
            QuranAyah(113, 1, 6226, "قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ", "Say, 'I seek refuge in the Lord of daybreak'", "বলুন, আমি আশ্রয় প্রার্থনা করছি ভোরের প্রতিপালকের,", "Qul a'ūdhu birabbil-falaq", "কুল আউযু বিরাব্বিল ফালাক"),
            QuranAyah(113, 2, 6227, "مِن شَرِّ مَا خَلَقَ", "From the evil of that which He created", "তিনি যা সৃষ্টি করেছেন তার অনিষ্ট থেকে,", "Min sharri mā khalaq", "মিন শাররি মা খালাক"),
            QuranAyah(113, 3, 6228, "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "And from the evil of darkness when it settles", "অন্ধকার রাতের অনিষ্ট থেকে যখন তা গভীর হয়,", "Wa min sharri ghāsiqin idhā waqab", "ওয়া মিন শাররি গাসিক্বিন ইযা ওয়াকাব"),
            QuranAyah(113, 4, 6229, "وَمِن شَرِّ ٱلنَّفَّـٰثَـٰتِ فِى ٱلْعُقَدِ", "And from the evil of the blowers in knots", "এবং গিঁটে ফুঁ দানকারিণীদের অনিষ্ট থেকে,", "Wa min sharrin-naffāthāti fil-'uqad", "ওয়া মিন শাররিন নাফফাসাতি ফিল উক্বাদ"),
            QuranAyah(113, 5, 6230, "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "And from the evil of an envier when he envies.", "এবং হিংসুকের অনিষ্ট থেকে যখন সে হিংসা করে।", "Wa min sharri ḥāsidin idhā ḥasad", "ওয়া মিন শাররি হাসিদিন ইযা হাসাদ")
        ),
        114 to listOf(
            QuranAyah(114, 1, 6231, "قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "Say, 'I seek refuge in the Lord of mankind,'", "বলুন, আমি আশ্রয় প্রার্থনা করছি মানুষের প্রতিপালকের,", "Qul a'ūdhu birabbin-nās", "কুল আউযু বিরাব্বিন নাস"),
            QuranAyah(114, 2, 6232, "مَلِكِ ٱلنَّاسِ", "The Sovereign of mankind,", "মানুষের অধিপতির,", "Malikin-nās", "মালিকিন নাস"),
            QuranAyah(114, 3, 6233, "إِلَـٰهِ ٱلنَّاسِ", "The God of mankind,", "মানুষের উপাস্যের,", "Ilāhin-nās", "ইলাহিন নাস"),
            QuranAyah(114, 4, 6234, "مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ", "From the evil of the retreating whisperer", "আত্মগোপনকারী কুমন্ত্রণাদাতার অনিষ্ট থেকে,", "Min sharril-waswāsil-khannās", "মিন শাররিল ওয়াসওয়াসিল খান্নাস"),
            QuranAyah(114, 5, 6235, "ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ", "Who whispers [evil] into the breasts of mankind", "যে মানুষের অন্তরে কুমন্ত্রণা দেয়,", "Alladhī yuwaswisu fī ṣudūrin-nās", "আল্লাযী ইউওয়াসউইসু ফী সুদূরিন নাস"),
            QuranAyah(114, 6, 6236, "مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", "From among the jinn and mankind.", "জিন এবং মানুষের মধ্য থেকে।", "Minal-jinnati wan-nās", "মিনাল জিন্নাতি ওয়ান নাস")
        )
    )

    fun getBundledSurah(surahNumber: Int): List<QuranAyah>? = map[surahNumber]
    fun bundledSurahNumbers(): Set<Int> = map.keys
}

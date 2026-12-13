package com.example.ruhzena.ai.agent

import com.example.ruhzena.core.i18n.AppLanguage

data class AiLanguageOption(
    val code: String,
    val nameEn: String,
    val nativeName: String,
    val region: String
) {
    val isAuto: Boolean get() = code.equals("AUTO", ignoreCase = true)
    val displayLabel: String
        get() = if (isAuto || nativeName.equals(nameEn, ignoreCase = true)) {
            nameEn
        } else {
            "$nameEn ($nativeName)"
        }
}

/**
 * Vast global language catalog for RuhZena AI responses (100+ world languages + Auto-Match).
 * Ensures the AI speaks strictly and naturally in the user's chosen language without leaking
 * words or scripts from unrelated languages.
 */
object AiWorldLanguages {
    const val AUTO_CODE = "AUTO"

    val autoOption = AiLanguageOption(
        code = AUTO_CODE,
        nameEn = "Auto-Match (Your Message Language)",
        nativeName = "Auto",
        region = "Smart"
    )

    val popularCodes: List<String> = listOf(
        AUTO_CODE, "en", "ar", "bn", "ur", "hi", "id", "ms", "tr", "fr", "es", "de"
    )

    val all: List<AiLanguageOption> = listOf(
        autoOption,
        // Global & Major Islamic World Languages
        AiLanguageOption("en", "English", "English", "Global"),
        AiLanguageOption("ar", "Arabic", "العربية", "Middle East & North Africa"),
        AiLanguageOption("bn", "Bangla (Bengali)", "বাংলা", "South Asia"),
        AiLanguageOption("ur", "Urdu", "اردو", "South Asia"),
        AiLanguageOption("hi", "Hindi", "हिन्दी", "South Asia"),
        AiLanguageOption("id", "Indonesian", "Bahasa Indonesia", "Southeast Asia"),
        AiLanguageOption("ms", "Malay", "Bahasa Melayu", "Southeast Asia"),
        AiLanguageOption("tr", "Turkish", "Türkçe", "Middle East & Europe"),
        AiLanguageOption("fa", "Persian (Farsi)", "فارسی", "Middle East & Central Asia"),
        AiLanguageOption("ps", "Pashto", "پښتو", "South & Central Asia"),
        AiLanguageOption("ku", "Kurdish", "کوردی / Kurdî", "Middle East"),
        AiLanguageOption("uz", "Uzbek", "Oʻzbekcha", "Central Asia"),
        AiLanguageOption("kk", "Kazakh", "Қазақша", "Central Asia"),
        AiLanguageOption("ky", "Kyrgyz", "Кыргызча", "Central Asia"),
        AiLanguageOption("tg", "Tajik", "Тоҷикӣ", "Central Asia"),
        AiLanguageOption("tk", "Turkmen", "Türkmençe", "Central Asia"),
        AiLanguageOption("az", "Azerbaijani", "Azərbaycan dili", "Caucasus & Middle East"),
        AiLanguageOption("ug", "Uyghur", "ئۇيغۇرچە", "Central Asia"),
        AiLanguageOption("tt", "Tatar", "Татарча", "Eurasia"),
        AiLanguageOption("dv", "Dhivehi (Maldivian)", "ދިވެހި", "South Asia"),
        AiLanguageOption("bs", "Bosnian", "Bosanski", "Europe"),
        AiLanguageOption("sq", "Albanian", "Shqip", "Europe"),
        AiLanguageOption("so", "Somali", "Soomaali", "Africa"),
        AiLanguageOption("sw", "Swahili", "Kiswahili", "Africa"),
        AiLanguageOption("ha", "Hausa", "Hausa", "Africa"),

        // European Languages
        AiLanguageOption("es", "Spanish", "Español", "Europe & Americas"),
        AiLanguageOption("fr", "French", "Français", "Europe & Africa"),
        AiLanguageOption("de", "German", "Deutsch", "Europe"),
        AiLanguageOption("pt", "Portuguese", "Português", "Europe & Americas"),
        AiLanguageOption("it", "Italian", "Italiano", "Europe"),
        AiLanguageOption("ru", "Russian", "Русский", "Europe & Asia"),
        AiLanguageOption("nl", "Dutch", "Nederlands", "Europe"),
        AiLanguageOption("pl", "Polish", "Polski", "Europe"),
        AiLanguageOption("uk", "Ukrainian", "Українська", "Europe"),
        AiLanguageOption("ro", "Romanian", "Română", "Europe"),
        AiLanguageOption("el", "Greek", "Ελληνικά", "Europe"),
        AiLanguageOption("cs", "Czech", "Čeština", "Europe"),
        AiLanguageOption("sk", "Slovak", "Slovenčina", "Europe"),
        AiLanguageOption("hu", "Hungarian", "Magyar", "Europe"),
        AiLanguageOption("sv", "Swedish", "Svenska", "Europe"),
        AiLanguageOption("no", "Norwegian", "Norsk", "Europe"),
        AiLanguageOption("da", "Danish", "Dansk", "Europe"),
        AiLanguageOption("fi", "Finnish", "Suomi", "Europe"),
        AiLanguageOption("is", "Icelandic", "Íslenska", "Europe"),
        AiLanguageOption("bg", "Bulgarian", "Български", "Europe"),
        AiLanguageOption("hr", "Croatian", "Hrvatski", "Europe"),
        AiLanguageOption("sr", "Serbian", "Српски", "Europe"),
        AiLanguageOption("sl", "Slovenian", "Slovenščina", "Europe"),
        AiLanguageOption("mk", "Macedonian", "Македонски", "Europe"),
        AiLanguageOption("lt", "Lithuanian", "Lietuvių", "Europe"),
        AiLanguageOption("lv", "Latvian", "Latviešu", "Europe"),
        AiLanguageOption("et", "Estonian", "Eesti", "Europe"),
        AiLanguageOption("be", "Belarusian", "Беларуская", "Europe"),
        AiLanguageOption("ca", "Catalan", "Català", "Europe"),
        AiLanguageOption("gl", "Galician", "Galego", "Europe"),
        AiLanguageOption("eu", "Basque", "Euskara", "Europe"),
        AiLanguageOption("cy", "Welsh", "Cymraeg", "Europe"),
        AiLanguageOption("ga", "Irish", "Gaeilge", "Europe"),
        AiLanguageOption("gd", "Scottish Gaelic", "Gàidhlig", "Europe"),
        AiLanguageOption("mt", "Maltese", "Malti", "Europe"),
        AiLanguageOption("lb", "Luxembourgish", "Lëtzebuergesch", "Europe"),

        // South Asian Languages
        AiLanguageOption("pa", "Punjabi", "ਪੰਜਾਬੀ / پنجابی", "South Asia"),
        AiLanguageOption("ta", "Tamil", "தமிழ்", "South Asia"),
        AiLanguageOption("te", "Telugu", "తెలుగు", "South Asia"),
        AiLanguageOption("ml", "Malayalam", "മലയാളം", "South Asia"),
        AiLanguageOption("kn", "Kannada", "ಕನ್ನಡ", "South Asia"),
        AiLanguageOption("mr", "Marathi", "मराठी", "South Asia"),
        AiLanguageOption("gu", "Gujarati", "ગુજરાતી", "South Asia"),
        AiLanguageOption("sd", "Sindhi", "سنڌي", "South Asia"),
        AiLanguageOption("as", "Assamese", "অসমীয়া", "South Asia"),
        AiLanguageOption("or", "Odia", "ଓଡ଼ିଆ", "South Asia"),
        AiLanguageOption("ne", "Nepali", "नेपाली", "South Asia"),
        AiLanguageOption("si", "Sinhala", "සිංහල", "South Asia"),
        AiLanguageOption("ks", "Kashmiri", "کٲشُر", "South Asia"),
        AiLanguageOption("sa", "Sanskrit", "संस्कृतम्", "South Asia"),

        // East & Southeast Asian Languages
        AiLanguageOption("zh-CN", "Chinese (Simplified)", "简体中文", "East Asia"),
        AiLanguageOption("zh-TW", "Chinese (Traditional)", "繁體中文", "East Asia"),
        AiLanguageOption("ja", "Japanese", "日本語", "East Asia"),
        AiLanguageOption("ko", "Korean", "한국어", "East Asia"),
        AiLanguageOption("vi", "Vietnamese", "Tiếng Việt", "Southeast Asia"),
        AiLanguageOption("th", "Thai", "ไทย", "Southeast Asia"),
        AiLanguageOption("tl", "Filipino (Tagalog)", "Tagalog", "Southeast Asia"),
        AiLanguageOption("my", "Burmese", "မြန်မာဘာသာ", "Southeast Asia"),
        AiLanguageOption("km", "Khmer", "ខ្មែរ", "Southeast Asia"),
        AiLanguageOption("lo", "Lao", "ລາວ", "Southeast Asia"),
        AiLanguageOption("jv", "Javanese", "Basa Jawa", "Southeast Asia"),
        AiLanguageOption("su", "Sundanese", "Basa Sunda", "Southeast Asia"),
        AiLanguageOption("ceb", "Cebuano", "Cebuano", "Southeast Asia"),
        AiLanguageOption("mn", "Mongolian", "Монгол", "East Asia"),

        // Middle East, Caucasus & Africa
        AiLanguageOption("he", "Hebrew", "עברית", "Middle East"),
        AiLanguageOption("ka", "Georgian", "ქართული", "Caucasus"),
        AiLanguageOption("hy", "Armenian", "Հայերեն", "Caucasus"),
        AiLanguageOption("am", "Amharic", "አማርኛ", "Africa"),
        AiLanguageOption("om", "Oromo", "Afaan Oromoo", "Africa"),
        AiLanguageOption("ti", "Tigrinya", "ትግርኛ", "Africa"),
        AiLanguageOption("yo", "Yoruba", "Yorùbá", "Africa"),
        AiLanguageOption("ig", "Igbo", "Igbo", "Africa"),
        AiLanguageOption("zu", "Zulu", "isiZulu", "Africa"),
        AiLanguageOption("xh", "Xhosa", "isiXhosa", "Africa"),
        AiLanguageOption("af", "Afrikaans", "Afrikaans", "Africa"),
        AiLanguageOption("mg", "Malagasy", "Malagasy", "Africa"),
        AiLanguageOption("rw", "Kinyarwanda", "Ikinyarwanda", "Africa"),
        AiLanguageOption("sn", "Shona", "chiShona", "Africa"),
        AiLanguageOption("ny", "Chichewa", "Chichewa", "Africa"),
        AiLanguageOption("wo", "Wolof", "Wolof", "Africa"),

        // Americas, Oceania & Classical
        AiLanguageOption("ht", "Haitian Creole", "Kreyòl Ayisyen", "Americas"),
        AiLanguageOption("qu", "Quechua", "Runasimi", "Americas"),
        AiLanguageOption("gn", "Guarani", "Avañe'ẽ", "Americas"),
        AiLanguageOption("mi", "Maori", "Te Reo Māori", "Oceania"),
        AiLanguageOption("sm", "Samoan", "Gagana Sāmoa", "Oceania"),
        AiLanguageOption("haw", "Hawaiian", "ʻŌlelo Hawaiʻi", "Oceania"),
        AiLanguageOption("eo", "Esperanto", "Esperanto", "Global"),
        AiLanguageOption("la", "Latin", "Latina", "Classical")
    )

    private val byCodeMap: Map<String, AiLanguageOption> = all.associateBy { it.code.lowercase() }

    fun findByCode(code: String?): AiLanguageOption {
        val clean = code?.trim().orEmpty()
        if (clean.isBlank() || clean.equals(AUTO_CODE, ignoreCase = true)) return autoOption
        return byCodeMap[clean.lowercase()] ?: autoOption
    }

    fun search(query: String): List<AiLanguageOption> {
        val q = query.trim().lowercase()
        if (q.isBlank()) return all
        return all.filter { opt ->
            opt.nameEn.lowercase().contains(q) ||
                opt.nativeName.lowercase().contains(q) ||
                opt.code.lowercase().contains(q) ||
                opt.region.lowercase().contains(q)
        }
    }

    /**
     * Resolves the exact language RuhZena AI MUST write its reply in.
     * - If the user explicitly picked a language in AI Settings (e.g., English, Arabic, Spanish, Urdu, Bangla),
     *   that language is ALWAYS strictly honored.
     * - If set to AUTO, automatically matches the script/language of the user's message (so typing in English
     *   ALWAYS produces pure English with ZERO Bangla leakage, typing in Bangla produces Bangla, typing in
     *   Arabic produces Arabic, etc.), falling back to the app UI language only when ambiguous.
     */
    fun resolveEffectiveLanguage(
        aiResponseLanguageCode: String?,
        appLanguage: AppLanguage,
        userPrompt: String
    ): AiLanguageOption {
        val selected = findByCode(aiResponseLanguageCode)
        if (!selected.isAuto) return selected

        // Auto-Match: detect clear script from user's prompt first
        val prompt = userPrompt.trim()
        val banglaChars = prompt.count { it in '\u0980'..'\u09FF' }
        val arabicChars = prompt.count { it in '\u0600'..'\u06FF' }
        val devanagariChars = prompt.count { it in '\u0900'..'\u097F' }
        val cyrillicChars = prompt.count { it in '\u0400'..'\u04FF' }
        val cjkChars = prompt.count { it in '\u4E00'..'\u9FFF' }
        val hangulChars = prompt.count { it in '\uAC00'..'\uD7AF' }
        val jpKanaChars = prompt.count { it in '\u3040'..'\u30FF' }
        val latinLetters = prompt.count { it in 'a'..'z' || it in 'A'..'Z' }

        return when {
            banglaChars >= 2 -> findByCode("bn")
            jpKanaChars >= 2 -> findByCode("ja")
            hangulChars >= 2 -> findByCode("ko")
            cjkChars >= 2 -> findByCode("zh-CN")
            devanagariChars >= 2 -> findByCode("hi")
            cyrillicChars >= 3 -> findByCode("ru")
            arabicChars >= 4 -> {
                // Distinguish Urdu/Persian unique letters from Arabic
                val hasUrduSpecific = prompt.any { it in setOf('ٹ', 'ڈ', 'ڑ', 'ے', 'ں', 'ہ', 'ھ') }
                val hasPersianSpecific = prompt.any { it in setOf('پ', 'چ', 'ژ', 'گ') }
                when {
                    hasUrduSpecific -> findByCode("ur")
                    hasPersianSpecific -> findByCode("fa")
                    else -> findByCode("ar")
                }
            }
            latinLetters >= 3 -> {
                // If the user wrote in Latin letters while the app UI is Bangla, still reply in English
                // unless they clearly wrote Banglish/Bangla UI with no English words — preventing accidental Bangla leakage!
                val lower = prompt.lowercase()
                val looksBanglish = listOf("kemon", "korbo", "korte", "kivabe", "ki vabe", "namaj", "tumi", "amar", "apni", "bangla te", "banglay")
                    .any { lower.contains(it) }
                if (looksBanglish) findByCode("bn") else findByCode("en")
            }
            appLanguage == AppLanguage.BANGLA -> findByCode("bn")
            else -> findByCode("en")
        }
    }
}

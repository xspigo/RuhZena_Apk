package com.example.ruhzena.media.kokoro

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.util.Locale

/**
 * Text normalization, sentence chunking, English + Islamic IPA G2P phonemizer,
 * and Kokoro-82M `tokenizer.json` encoder.
 *
 * Produces padded int64 token sequences `[0, *phonemeIds, 0]` (max 512 tokens)
 * matching `onnx-community/Kokoro-82M-v1.0-ONNX`.
 */
object KokoroTextPreprocessor {
    private val markdownHeadingRegex = Regex("""(?m)^\s{0,3}#{1,6}\s+""")
    private val markdownLinkRegex = Regex("""\[([^\]]+)]\(([^)]+)\)""")
    private val rawUrlRegex = Regex("""https?://\S+""")
    private val markdownCodeBlockRegex = Regex("""```[\s\S]*?```""")
    private val markdownEmphasisRegex = Regex("""[*_`~|]+""")
    private val bulletPrefixRegex = Regex("""(?m)^\s*[-•▪◦*]\s+""")
    private val whitespaceRegex = Regex("""\s+""")
    private val timeRegex = Regex("""\b(\d{1,2}):(\d{2})\b""")
    private val percentRegex = Regex("""\b(\d+)%""")
    private val ordinalRegex = Regex("""\b(\d+)(st|nd|rd|th)\b""", RegexOption.IGNORE_CASE)
    private val integerRegex = Regex("""\b\d{1,6}\b""")

    private val smallNumbers = arrayOf(
        "zero", "one", "two", "three", "four", "five", "six", "seven", "eight", "nine",
        "ten", "eleven", "twelve", "thirteen", "fourteen", "fifteen", "sixteen",
        "seventeen", "eighteen", "nineteen"
    )
    private val tensWords = arrayOf(
        "", "", "twenty", "thirty", "forty", "fifty", "sixty", "seventy", "eighty", "ninety"
    )

    fun normalizeForSpeech(rawText: String): String {
        if (rawText.isBlank()) return ""
        var text = rawText
            .replace(markdownCodeBlockRegex, " ")
            .replace(markdownLinkRegex, "$1")
            .replace(rawUrlRegex, " ")
            .replace(markdownHeadingRegex, "")
            .replace(bulletPrefixRegex, "")
            .replace(markdownEmphasisRegex, " ")
            .replace("ﷺ", " peace be upon him ")
            .replace("(SAW)", " peace be upon him ")
            .replace("(PBUH)", " peace be upon him ")
            .replace("(AS)", " peace be upon him ")
            .replace("(RA)", " may Allah be pleased with him ")
            .replace("(SWT)", " glorified and exalted ")
            .replace("’", "'")
            .replace("‘", "'")
            .replace("“", "\"")
            .replace("”", "\"")
            .replace("–", ", ")
            .replace("—", ", ")
            .replace("&", " and ")
            .replace("+", " plus ")

        // Common abbreviations
        val abbrevs = listOf(
            Regex("""\bDr\.""") to "Doctor",
            Regex("""\bMr\.""") to "Mister",
            Regex("""\bMrs\.""") to "Missus",
            Regex("""\bMs\.""") to "Miz",
            Regex("""\bSt\.""") to "Saint",
            Regex("""\bvs\.""", RegexOption.IGNORE_CASE) to "versus",
            Regex("""\be\.g\.""", RegexOption.IGNORE_CASE) to "for example",
            Regex("""\bi\.e\.""", RegexOption.IGNORE_CASE) to "that is",
            Regex("""\betc\.""", RegexOption.IGNORE_CASE) to "and so on",
            Regex("""\bmin\b""", RegexOption.IGNORE_CASE) to "minutes",
            Regex("""\bmins\b""", RegexOption.IGNORE_CASE) to "minutes",
            Regex("""\bml\b""", RegexOption.IGNORE_CASE) to "milliliters",
            Regex("""\bkg\b""", RegexOption.IGNORE_CASE) to "kilograms",
            Regex("""\bkm\b""", RegexOption.IGNORE_CASE) to "kilometers",
            Regex("""\bAI\b""") to "A I",
            Regex("""\bTTS\b""") to "T T S",
            Regex("""\bCE\b""") to "C E",
            Regex("""\bAH\b""") to "A H"
        )
        for ((pattern, replacement) in abbrevs) {
            text = text.replace(pattern, replacement)
        }

        // Times (e.g. 5:30 -> five thirty)
        text = timeRegex.replace(text) { m ->
            val h = m.groupValues[1].toIntOrNull() ?: return@replace m.value
            val min = m.groupValues[2].toIntOrNull() ?: return@replace m.value
            val hWord = numberToWords(h)
            when {
                min == 0 -> "$hWord o'clock"
                min < 10 -> "$hWord oh ${numberToWords(min)}"
                else -> "$hWord ${numberToWords(min)}"
            }
        }

        // Percentages (e.g. 80% -> eighty percent)
        text = percentRegex.replace(text) { m ->
            val n = m.groupValues[1].toIntOrNull() ?: return@replace m.value
            "${numberToWords(n)} percent"
        }

        // Ordinals (e.g. 1st -> first)
        text = ordinalRegex.replace(text) { m ->
            val n = m.groupValues[1].toIntOrNull() ?: return@replace m.value
            ordinalToWords(n)
        }

        // Plain integers & years
        text = integerRegex.replace(text) { m ->
            val n = m.value.toIntOrNull() ?: return@replace m.value
            if (n in 1100..2099 && n % 100 != 0) {
                val hi = n / 100
                val lo = n % 100
                if (lo < 10) "${numberToWords(hi)} oh ${numberToWords(lo)}"
                else "${numberToWords(hi)} ${numberToWords(lo)}"
            } else {
                numberToWords(n)
            }
        }

        return text.replace(whitespaceRegex, " ").trim()
    }

    /**
     * Splits text into short natural chunks for low-latency streaming playback.
     * The first chunk is kept compact (~110 chars) so Kokoro starts speaking almost immediately.
     */
    fun splitIntoFastChunks(rawText: String, firstChunkMaxChars: Int = 120, maxChunkChars: Int = 200): List<String> {
        val clean = normalizeForSpeech(rawText)
        if (clean.isBlank()) return emptyList()

        val sentences = clean.split(Regex("""(?<=[.!?])\s+"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val result = mutableListOf<String>()
        var buffer = StringBuilder()

        fun flushBuffer() {
            val s = buffer.toString().trim()
            if (s.isNotEmpty()) result.add(s)
            buffer = StringBuilder()
        }

        for (sentence in sentences) {
            val limit = if (result.isEmpty()) firstChunkMaxChars else maxChunkChars
            if (sentence.length > limit) {
                flushBuffer()
                val clauses = sentence.split(Regex("""(?<=[,;:])\s+"""))
                for (clause in clauses) {
                    val cLimit = if (result.isEmpty()) firstChunkMaxChars else maxChunkChars
                    if (clause.length <= cLimit) {
                        if (buffer.isNotEmpty() && buffer.length + clause.length + 1 > cLimit) {
                            flushBuffer()
                        }
                        if (buffer.isNotEmpty()) buffer.append(' ')
                        buffer.append(clause)
                    } else {
                        flushBuffer()
                        val words = clause.split(' ')
                        for (w in words) {
                            val wLimit = if (result.isEmpty()) firstChunkMaxChars else maxChunkChars
                            if (buffer.isNotEmpty() && buffer.length + w.length + 1 > wLimit) {
                                flushBuffer()
                            }
                            if (buffer.isNotEmpty()) buffer.append(' ')
                            buffer.append(w)
                        }
                        flushBuffer()
                    }
                }
                flushBuffer()
            } else {
                if (buffer.isNotEmpty() && buffer.length + sentence.length + 1 > limit) {
                    flushBuffer()
                }
                if (buffer.isNotEmpty()) buffer.append(' ')
                buffer.append(sentence)
                if (result.isEmpty() && buffer.length >= 45) {
                    flushBuffer()
                }
            }
        }
        flushBuffer()
        return result
    }

    fun numberToWords(n: Int): String {
        if (n < 0) return "minus ${numberToWords(-n)}"
        if (n < 20) return smallNumbers[n]
        if (n < 100) {
            val t = tensWords[n / 10]
            val r = n % 10
            return if (r == 0) t else "$t ${smallNumbers[r]}"
        }
        if (n < 1000) {
            val h = "${smallNumbers[n / 100]} hundred"
            val r = n % 100
            return if (r == 0) h else "$h ${numberToWords(r)}"
        }
        if (n < 1_000_000) {
            val th = "${numberToWords(n / 1000)} thousand"
            val r = n % 1000
            return if (r == 0) th else "$th ${numberToWords(r)}"
        }
        return n.toString()
    }

    private fun ordinalToWords(n: Int): String = when (n) {
        1 -> "first"
        2 -> "second"
        3 -> "third"
        4 -> "fourth"
        5 -> "fifth"
        6 -> "sixth"
        7 -> "seventh"
        8 -> "eighth"
        9 -> "ninth"
        10 -> "tenth"
        11 -> "eleventh"
        12 -> "twelfth"
        20 -> "twentieth"
        30 -> "thirtieth"
        else -> {
            val base = numberToWords(n)
            when {
                base.endsWith("one") -> base.removeSuffix("one") + "first"
                base.endsWith("two") -> base.removeSuffix("two") + "second"
                base.endsWith("three") -> base.removeSuffix("three") + "third"
                base.endsWith("five") -> base.removeSuffix("five") + "fifth"
                base.endsWith("eight") -> base + "h"
                base.endsWith("nine") -> base.removeSuffix("e") + "th"
                base.endsWith("y") -> base.removeSuffix("y") + "ieth"
                else -> base + "th"
            }
        }
    }
}

/**
 * Pure-Kotlin on-device English + Islamic IPA Grapheme-to-Phoneme (G2P) converter
 * tailored to Kokoro-82M's IPA phoneme inventory.
 */
object KokoroPhonemizer {
    private val tokenSplitRegex = Regex("""[A-Za-z']+|[.,!?;:—…-]+""")

    /**
     * Curated high-frequency English & Islamic IPA lexicon matching Kokoro's IPA symbols.
     */
    private val ipaLexicon: Map<String, String> = mapOf(
        // Core English function & high-frequency words
        "a" to "ə", "an" to "æn", "the" to "ðə", "and" to "ænd", "or" to "ɔɹ",
        "but" to "bʌt", "if" to "ɪf", "in" to "ɪn", "on" to "ɑn", "at" to "æt",
        "to" to "tu", "of" to "ʌv", "for" to "fɔɹ", "from" to "fɹʌm", "with" to "wɪð",
        "without" to "wɪðˈaʊt", "by" to "baɪ", "as" to "æz", "is" to "ɪz", "am" to "æm",
        "are" to "ɑɹ", "was" to "wʌz", "were" to "wɜɹ", "be" to "bi", "been" to "bɪn",
        "being" to "ˈbiɪŋ", "have" to "hæv", "has" to "hæz", "had" to "hæd", "do" to "du",
        "does" to "dʌz", "did" to "dɪd", "done" to "dʌn", "will" to "wɪl", "would" to "wʊd",
        "shall" to "ʃæl", "should" to "ʃʊd", "can" to "kæn", "could" to "kʊd", "may" to "meɪ",
        "might" to "maɪt", "must" to "mʌst", "not" to "nɑt", "no" to "noʊ", "yes" to "jɛs",
        "i" to "aɪ", "you" to "ju", "he" to "hi", "she" to "ʃi", "it" to "ɪt",
        "we" to "wi", "they" to "ðeɪ", "me" to "mi", "him" to "hɪm", "her" to "hɜɹ",
        "us" to "ʌs", "them" to "ðɛm", "my" to "maɪ", "your" to "jɔɹ", "his" to "hɪz",
        "its" to "ɪts", "our" to "ˈaʊəɹ", "their" to "ðɛɹ", "this" to "ðɪs", "that" to "ðæt",
        "these" to "ðiz", "those" to "ðoʊz", "who" to "hu", "whom" to "hum", "whose" to "huz",
        "what" to "wʌt", "which" to "wɪʧ", "where" to "wɛɹ", "when" to "wɛn", "why" to "waɪ",
        "how" to "haʊ", "all" to "ɔl", "any" to "ˈɛni", "both" to "boʊθ", "each" to "iʧ",
        "every" to "ˈɛvɹi", "few" to "fju", "many" to "ˈmɛni", "more" to "mɔɹ", "most" to "moʊst",
        "much" to "mʌʧ", "some" to "sʌm", "such" to "sʌʧ", "only" to "ˈoʊnli", "own" to "oʊn",
        "same" to "seɪm", "so" to "soʊ", "than" to "ðæn", "then" to "ðɛn", "too" to "tu",
        "very" to "ˈvɛɹi", "just" to "ʤʌst", "now" to "naʊ", "here" to "hɪɹ", "there" to "ðɛɹ",
        "up" to "ʌp", "down" to "daʊn", "out" to "aʊt", "into" to "ˈɪntu", "over" to "ˈoʊvəɹ",
        "under" to "ˈʌndəɹ", "again" to "əˈɡɛn", "about" to "əˈbaʊt", "after" to "ˈæftəɹ",
        "before" to "bɪˈfɔɹ", "between" to "bɪˈtwin", "through" to "θɹu", "during" to "ˈdʊɹɪŋ",
        "above" to "əˈbʌv", "below" to "bɪˈloʊ", "because" to "bɪˈkɔz", "while" to "waɪl",
        "until" to "ənˈtɪl", "also" to "ˈɔlsoʊ", "always" to "ˈɔlweɪz", "never" to "ˈnɛvəɹ",
        "often" to "ˈɔfən", "sometimes" to "ˈsʌmtaɪmz", "well" to "wɛl", "good" to "ɡʊd",
        "great" to "ɡɹeɪt", "best" to "bɛst", "better" to "ˈbɛtəɹ", "new" to "nu", "old" to "oʊld",
        "first" to "fɜɹst", "second" to "ˈsɛkənd", "third" to "θɜɹd", "fourth" to "fɔɹθ",
        "fifth" to "fɪfθ", "last" to "læst", "next" to "nɛkst", "one" to "wʌn", "two" to "tu",
        "three" to "θɹi", "four" to "fɔɹ", "five" to "faɪv", "six" to "sɪks", "seven" to "ˈsɛvən",
        "eight" to "eɪt", "nine" to "naɪn", "ten" to "tɛn", "eleven" to "ɪˈlɛvən",
        "twelve" to "twɛlv", "twenty" to "ˈtwɛnti", "thirty" to "ˈθɜɹti", "forty" to "ˈfɔɹti",
        "fifty" to "ˈfɪfti", "hundred" to "ˈhʌndɹəd", "thousand" to "ˈθaʊzənd", "zero" to "ˈzɪɹoʊ",
        // Contractions
        "don't" to "doʊnt", "doesn't" to "ˈdʌzənt", "didn't" to "ˈdɪdənt", "can't" to "kænt",
        "won't" to "woʊnt", "wouldn't" to "ˈwʊdənt", "shouldn't" to "ˈʃʊdənt", "couldn't" to "ˈkʊdənt",
        "isn't" to "ˈɪzənt", "aren't" to "ɑɹnt", "wasn't" to "ˈwʌzənt", "weren't" to "wɜɹnt",
        "haven't" to "ˈhævənt", "hasn't" to "ˈhæzənt", "i'm" to "aɪm", "i've" to "aɪv",
        "i'll" to "aɪl", "i'd" to "aɪd", "you're" to "jʊɹ", "you've" to "juv", "you'll" to "jul",
        "we're" to "wɪɹ", "we've" to "wiv", "they're" to "ðɛɹ", "it's" to "ɪts", "that's" to "ðæts",
        "there's" to "ðɛɹz", "let's" to "lɛts", "he's" to "hiz", "she's" to "ʃiz",
        // Common verbs, nouns & adjectives with irregular spelling
        "know" to "noʊ", "known" to "noʊn", "knowledge" to "ˈnɑlɪʤ", "think" to "θɪŋk",
        "thought" to "θɔt", "through" to "θɹu", "though" to "ðoʊ", "although" to "ɔlˈðoʊ",
        "enough" to "ɪˈnʌf", "tough" to "tʌf", "rough" to "ɹʌf", "laugh" to "læf",
        "people" to "ˈpipəl", "person" to "ˈpɜɹsən", "world" to "wɜɹld", "word" to "wɜɹd",
        "work" to "wɜɹk", "worship" to "ˈwɜɹʃɪp", "worthy" to "ˈwɜɹði", "water" to "ˈwɔtəɹ",
        "heart" to "hɑɹt", "earth" to "ɜɹθ", "peace" to "pis", "please" to "pliz",
        "pleased" to "plizd", "guide" to "ɡaɪd", "guidance" to "ˈɡaɪdəns", "prayer" to "pɹɛɹ",
        "pray" to "pɹeɪ", "prayers" to "pɹɛɹz", "faith" to "feɪθ", "believe" to "bɪˈliv",
        "believer" to "bɪˈlivəɹ", "mercy" to "ˈmɜɹsi", "merciful" to "ˈmɜɹsɪfəl",
        "compassion" to "kəmˈpæʃən", "forgive" to "fɔɹˈɡɪv", "forgiveness" to "fɔɹˈɡɪvnəs",
        "blessing" to "ˈblɛsɪŋ", "blessings" to "ˈblɛsɪŋz", "gratitude" to "ˈɡɹætɪtud",
        "patience" to "ˈpeɪʃəns", "patient" to "ˈpeɪʃənt", "truth" to "tɹuθ", "true" to "tɹu",
        "light" to "laɪt", "night" to "naɪt", "right" to "ɹaɪt", "might" to "maɪt",
        "sight" to "saɪt", "high" to "haɪ", "sign" to "saɪn", "time" to "taɪm",
        "life" to "laɪf", "love" to "lʌv", "live" to "lɪv", "give" to "ɡɪv",
        "come" to "kʌm", "become" to "bɪˈkʌm", "move" to "muv", "prove" to "pɹuv",
        "said" to "sɛd", "says" to "sɛz", "say" to "seɪ", "make" to "meɪk",
        "take" to "teɪk", "see" to "si", "read" to "ɹid", "learn" to "lɜɹn",
        "learning" to "ˈlɜɹnɪŋ", "lesson" to "ˈlɛsən", "lessons" to "ˈlɛsənz",
        "quiz" to "kwɪz", "question" to "ˈkwɛsʧən", "answer" to "ˈænsəɹ",
        "answers" to "ˈænsəɹz", "listen" to "ˈlɪsən", "voice" to "vɔɪs", "voices" to "ˈvɔɪsɪz",
        "audio" to "ˈɔdioʊ", "offline" to "ˈɔflaɪn", "online" to "ˈɔnlaɪn",
        "ready" to "ˈɹɛdi", "steady" to "ˈstɛdi", "heavy" to "ˈhɛvi", "head" to "hɛd",
        "breath" to "bɹɛθ", "breathe" to "bɹið", "health" to "hɛlθ", "wealth" to "wɛlθ",
        "morning" to "ˈmɔɹnɪŋ", "evening" to "ˈivnɪŋ", "today" to "təˈdeɪ",
        "tomorrow" to "təˈmɑɹoʊ", "yesterday" to "ˈjɛstəɹdeɪ", "daily" to "ˈdeɪli",
        "hour" to "ˈaʊəɹ", "hours" to "ˈaʊəɹz", "minute" to "ˈmɪnɪt", "minutes" to "ˈmɪnɪts",
        "month" to "mʌnθ", "year" to "jɪɹ", "years" to "jɪɹz", "day" to "deɪ", "days" to "deɪz",
        "eye" to "aɪ", "eyes" to "aɪz", "body" to "ˈbɑdi", "soul" to "soʊl",
        "mind" to "maɪnd", "find" to "faɪnd", "kind" to "kaɪnd", "child" to "ʧaɪld",
        "children" to "ˈʧɪldɹən", "family" to "ˈfæməli", "friend" to "fɹɛnd",
        "friends" to "fɹɛndz", "woman" to "ˈwʊmən", "women" to "ˈwɪmɪn", "man" to "mæn",
        "men" to "mɛn", "human" to "ˈhjumən", "nature" to "ˈneɪʧəɹ", "future" to "ˈfjuʧəɹ",
        "picture" to "ˈpɪkʧəɹ", "beautiful" to "ˈbjutɪfəl", "wonderful" to "ˈwʌndəɹfəl",
        "important" to "ɪmˈpɔɹtənt", "remember" to "ɹɪˈmɛmbəɹ", "remembrance" to "ɹɪˈmɛmbɹəns",
        "begin" to "bɪˈɡɪn", "beginning" to "bɪˈɡɪnɪŋ", "continue" to "kənˈtɪnju",
        "complete" to "kəmˈplit", "practice" to "ˈpɹæktɪs", "authentic" to "ɔˈθɛntɪk",
        "source" to "sɔɹs", "sources" to "ˈsɔɹsɪz", "example" to "ɪɡˈzæmpəl",
        "meaning" to "ˈminɪŋ", "chapter" to "ˈʧæptəɹ", "verse" to "vɜɹs", "verses" to "ˈvɜɹsɪz",
        "scholar" to "ˈskɑləɹ", "scholars" to "ˈskɑləɹz", "school" to "skul",
        "history" to "ˈhɪstəɹi", "story" to "ˈstɔɹi", "stories" to "ˈstɔɹiz",
        "companion" to "kəmˈpænjən", "companions" to "kəmˈpænjənz",
        "messenger" to "ˈmɛsənʤəɹ", "prophet" to "ˈpɹɑfɪt", "prophets" to "ˈpɹɑfɪts",
        "angel" to "ˈeɪnʤəl", "angels" to "ˈeɪnʤəlz", "paradise" to "ˈpæɹədaɪs",
        "creation" to "kɹiˈeɪʃən", "creator" to "kɹiˈeɪtəɹ", "charity" to "ˈʧæɹɪti",
        "fasting" to "ˈfæstɪŋ", "pilgrimage" to "ˈpɪlɡɹɪmɪʤ", "purity" to "ˈpjʊɹɪti",
        "intention" to "ɪnˈtɛnʃən", "obligation" to "ˌɑblɪˈɡeɪʃən", "obligatory" to "əˈblɪɡətɔɹi",
        "recommended" to "ˌɹɛkəˈmɛndɪd", "permissible" to "pəɹˈmɪsəbəl",
        "prohibited" to "pɹoʊˈhɪbɪtɪd", "recite" to "ɹɪˈsaɪt", "recitation" to "ˌɹɛsɪˈteɪʃən",
        "supplication" to "ˌsʌplɪˈkeɪʃən", "prostration" to "pɹɑˈstɹeɪʃən",
        "bowing" to "ˈbaʊɪŋ", "standing" to "ˈstændɪŋ", "sitting" to "ˈsɪtɪŋ",
        "hello" to "həˈloʊ", "welcome" to "ˈwɛlkəm", "thank" to "θæŋk", "thanks" to "θæŋks",
        // Islamic & RuhZena terminology (accurate, natural pronunciation!)
        "ruhzena" to "ɹuˈzeɪnə", "allah" to "ɑlˈlɑ", "allah's" to "ɑlˈlɑz",
        "islam" to "ɪsˈlɑm", "islamic" to "ɪsˈlɑmɪk", "muslim" to "ˈmʊslɪm",
        "muslims" to "ˈmʊslɪmz", "quran" to "kʊɹˈɑn", "qur'an" to "kʊɹˈɑn",
        "quranic" to "kʊɹˈɑnɪk", "surah" to "ˈsuɹə", "surahs" to "ˈsuɹəz",
        "ayah" to "ˈɑjə", "ayahs" to "ˈɑjəz", "ayat" to "ɑˈjɑt",
        "hadith" to "həˈdiθ", "ahadith" to "ɑhəˈdiθ", "sunnah" to "ˈsʊnə",
        "salah" to "sɑˈlɑ", "salat" to "sɑˈlɑt", "namaz" to "nəˈmɑz",
        "wudu" to "wʊˈdu", "ghusl" to "ˈɡʊsəl", "tayammum" to "təˈjæməm",
        "fajr" to "ˈfæʤəɹ", "dhuhr" to "ˈðʊhəɹ", "zuhr" to "ˈzʊhəɹ",
        "asr" to "ˈɑsəɹ", "maghrib" to "ˈmæɡɹɪb", "isha" to "ˈɪʃɑ",
        "witr" to "ˈwɪtəɹ", "tahajjud" to "təˈhæʤʊd", "tarawih" to "təɹɑˈwi",
        "jumuah" to "ˈʤʊmuə", "jummah" to "ˈʤʊmə", "rakat" to "ɹəˈkɑt",
        "rakah" to "ˈɹækə", "rakaat" to "ɹəˈkɑt", "fard" to "fɑɹd",
        "wajib" to "ˈwɑʤɪb", "nafl" to "ˈnæfəl", "muakkadah" to "muˈækədə",
        "ramadan" to "ˌɹæməˈdɑn", "shawwal" to "ʃɑˈwɑl", "muharram" to "mʊˈhæɹəm",
        "zakat" to "zəˈkɑt", "zakah" to "zəˈkɑ", "sadaqah" to "ˈsædəkə",
        "sawm" to "saʊm", "hajj" to "hæʤ", "umrah" to "ˈʊmɹə",
        "kaaba" to "ˈkɑbə", "ka'bah" to "ˈkɑbə", "makkah" to "ˈmækə",
        "mecca" to "ˈmɛkə", "madinah" to "məˈdinə", "medina" to "məˈdinə",
        "shahadah" to "ʃəˈhɑdə", "tawhid" to "taʊˈhid", "aqidah" to "əˈkidə",
        "iman" to "iˈmɑn", "ihsan" to "ɪhˈsɑn", "taqwa" to "ˈtækwə",
        "sabr" to "ˈsɑbəɹ", "shukr" to "ˈʃʊkəɹ", "tawakkul" to "təˈwækʊl",
        "dhikr" to "ˈðɪkəɹ", "zikr" to "ˈzɪkəɹ", "adhkar" to "æðˈkɑɹ",
        "dua" to "duˈɑ", "duas" to "duˈɑz", "tasbih" to "tæsˈbi",
        "istighfar" to "ɪstɪɡˈfɑɹ", "tawbah" to "ˈtaʊbə", "barakah" to "ˈbæɹəkə",
        "subhanallah" to "sʊbˈhɑnɑlˈlɑ", "alhamdulillah" to "ælˈhæmdʊlɪlˈlɑ",
        "allahu" to "ɑlˈlɑhu", "akbar" to "ˈækbɑɹ", "bismillah" to "bɪsmɪlˈlɑ",
        "inshaallah" to "ɪnˈʃɑɑlˈlɑ", "mashaallah" to "mɑˈʃɑɑlˈlɑ",
        "jazakallah" to "ʤəˈzækɑlˈlɑ", "assalamu" to "æsˈsɑlɑmu",
        "alaikum" to "əˈleɪkʊm", "salam" to "səˈlɑm", "amin" to "ɑˈmin",
        "ameen" to "ɑˈmin", "muhammad" to "mʊˈhæməd", "ibrahim" to "ɪbɹɑˈhim",
        "musa" to "ˈmusə", "isa" to "ˈisə", "yusuf" to "ˈjusʊf", "nuh" to "nu",
        "adam" to "ˈædəm", "jibril" to "ʤɪbˈɹil", "sahabah" to "səˈhɑbə",
        "fiqh" to "fɪk", "shariah" to "ʃəˈɹiə", "halal" to "həˈlɑl",
        "haram" to "həˈɹɑm", "makruh" to "mækˈɹu", "mustahabb" to "mʊstəˈhæb",
        "qiblah" to "ˈkɪblə", "qibla" to "ˈkɪblə", "ruku" to "ɹʊˈku",
        "sujud" to "sʊˈʤud", "qiyam" to "kɪˈjɑm", "tashahhud" to "təˈʃæhʊd",
        "takbir" to "tækˈbiɹ", "adhan" to "əˈðɑn", "iqamah" to "ɪˈkɑmə",
        "imam" to "ɪˈmɑm", "masjid" to "ˈmæsʤɪd", "mosque" to "mɑsk",
        "ummah" to "ˈʊmə", "hijrah" to "ˈhɪʤɹə", "hijri" to "ˈhɪʤɹi",
        "fatiha" to "ˈfɑtɪhə", "ikhlas" to "ɪkˈlɑs", "baqarah" to "ˈbækəɹə",
        "yasin" to "jɑˈsin", "mulk" to "mʊlk", "kahf" to "kæf",
        "bukhari" to "bʊˈkɑɹi", "tirmidhi" to "tɪɹˈmɪði", "hanafi" to "ˈhænəfi",
        "shafi" to "ˈʃɑfi", "maliki" to "ˈmɑlɪki", "hanbali" to "ˈhænbəli",
        "sahih" to "səˈhi", "hasan" to "ˈhæsən", "madhab" to "ˈmæðhæb",
        "tajwid" to "tæʤˈwid", "hifz" to "hɪfz", "juz" to "ʤʊz",
        "arabic" to "ˈæɹəbɪk", "english" to "ˈɪŋɡlɪʃ", "kokoro" to "koʊˈkɔɹoʊ"
    )

    /**
     * Converts normalized or raw English/Islamic text into a Kokoro-compatible IPA phoneme string.
     */
    fun phonemize(text: String): String {
        val normalized = KokoroTextPreprocessor.normalizeForSpeech(text)
        if (normalized.isBlank()) return ""

        val matches = tokenSplitRegex.findAll(normalized)
        val out = StringBuilder(normalized.length * 2)
        for (match in matches) {
            val token = match.value
            val isPunct = !token[0].isLetter()
            if (isPunct) {
                val mappedPunct = when {
                    token.contains("...") -> "…"
                    token.startsWith("—") || token.startsWith("-") -> "—"
                    else -> token[0].toString()
                }
                out.append(mappedPunct)
            } else {
                if (out.isNotEmpty() && out.last() != ' ') {
                    out.append(' ')
                }
                out.append(wordToIpa(token))
            }
        }
        return out.toString().trim()
    }

    fun wordToIpa(rawWord: String): String {
        val lower = rawWord.lowercase(Locale.US)
        ipaLexicon[lower]?.let { return it }

        // Handle possessive 's
        if (lower.endsWith("'s") && lower.length > 2) {
            val base = lower.removeSuffix("'s")
            val baseIpa = ipaLexicon[base] ?: ruleBasedEnglishToIpa(base)
            return appendPluralSuffix(baseIpa)
        }

        val clean = lower.replace("'", "")
        ipaLexicon[clean]?.let { return it }

        // Morphological decomposition against lexicon for common inflections
        if (clean.length > 4) {
            if (clean.endsWith("ing")) {
                val stem = clean.removeSuffix("ing")
                val hit = ipaLexicon[stem] ?: ipaLexicon[stem + "e"]
                    ?: if (stem.length >= 2 && stem.last() == stem[stem.length - 2]) ipaLexicon[stem.dropLast(1)] else null
                if (hit != null) return hit + "ɪŋ"
            }
            if (clean.endsWith("ed")) {
                val stem = clean.removeSuffix("ed")
                val hit = ipaLexicon[stem] ?: ipaLexicon[stem + "e"]
                    ?: if (stem.length >= 2 && stem.last() == stem[stem.length - 2]) ipaLexicon[stem.dropLast(1)] else null
                if (hit != null) return appendPastSuffix(hit)
            }
            if (clean.endsWith("ies") && clean.length > 4) {
                ipaLexicon[clean.dropLast(3) + "y"]?.let { return it + "z" }
            }
            if (clean.endsWith("es") && clean.length > 3) {
                ipaLexicon[clean.dropLast(2)]?.let { return appendPluralSuffix(it) }
            }
            if (clean.endsWith("s") && !clean.endsWith("ss") && clean.length > 3) {
                ipaLexicon[clean.dropLast(1)]?.let { return appendPluralSuffix(it) }
            }
            if (clean.endsWith("ly") && clean.length > 4) {
                ipaLexicon[clean.dropLast(2)]?.let { return it + "li" }
            }
            if (clean.endsWith("ness") && clean.length > 5) {
                ipaLexicon[clean.dropLast(4)]?.let { return it + "nəs" }
            }
            if (clean.endsWith("ment") && clean.length > 5) {
                ipaLexicon[clean.dropLast(4)]?.let { return it + "mənt" }
            }
        }

        return ruleBasedEnglishToIpa(clean)
    }

    private fun appendPluralSuffix(baseIpa: String): String {
        val last = baseIpa.lastOrNull() ?: return baseIpa + "s"
        return when (last) {
            's', 'z', 'ʃ', 'ʒ', 'ʧ', 'ʤ' -> baseIpa + "ɪz"
            'p', 't', 'k', 'f', 'θ' -> baseIpa + "s"
            else -> baseIpa + "z"
        }
    }

    private fun appendPastSuffix(baseIpa: String): String {
        val last = baseIpa.lastOrNull() ?: return baseIpa + "d"
        return when (last) {
            't', 'd' -> baseIpa + "ɪd"
            'p', 'k', 'f', 's', 'ʃ', 'ʧ', 'θ' -> baseIpa + "t"
            else -> baseIpa + "d"
        }
    }

    /**
     * Full rule-based English grapheme-to-IPA converter for arbitrary out-of-vocabulary words.
     */
    private fun ruleBasedEnglishToIpa(word: String): String {
        if (word.isEmpty()) return ""
        val sb = StringBuilder(word.length * 2)
        val n = word.length
        var i = 0

        fun isVowel(c: Char): Boolean = c in "aeiouy"

        val hasSilentFinalE = n >= 3 && word.endsWith("e") && !word.endsWith("ee") &&
            !word.endsWith("le") && !isVowel(word[n - 2])

        while (i < n) {
            val rem = word.substring(i)

            // Suffix patterns
            when {
                rem == "tion" || rem == "sion" -> {
                    sb.append(if (i > 0 && isVowel(word[i - 1]) && rem == "sion") "ʒən" else "ʃən")
                    break
                }
                rem == "cious" || rem == "tious" -> {
                    sb.append("ʃəs")
                    break
                }
                rem == "ous" -> {
                    sb.append("əs")
                    break
                }
                rem == "ment" && i > 1 -> {
                    sb.append("mənt")
                    break
                }
                rem == "ness" && i > 1 -> {
                    sb.append("nəs")
                    break
                }
                rem == "able" && i > 1 -> {
                    sb.append("əbəl")
                    break
                }
                rem == "ible" && i > 1 -> {
                    sb.append("ɪbəl")
                    break
                }
                rem == "ful" && i > 1 -> {
                    sb.append("fʊl")
                    break
                }
                rem == "less" && i > 1 -> {
                    sb.append("ləs")
                    break
                }
                rem == "ing" && i > 1 -> {
                    sb.append("ɪŋ")
                    break
                }
                rem == "le" && i > 1 && !isVowel(word[i - 1]) -> {
                    sb.append("əl")
                    break
                }
            }

            // Trigraphs
            when {
                rem.startsWith("tch") -> { sb.append("ʧ"); i += 3; continue }
                rem.startsWith("dge") -> { sb.append("ʤ"); i += 3; continue }
                rem.startsWith("igh") -> { sb.append("aɪ"); i += 3; continue }
                rem.startsWith("eigh") -> { sb.append("eɪ"); i += 4; continue }
                rem.startsWith("ough") -> { sb.append("oʊ"); i += 4; continue }
                rem.startsWith("sch") -> { sb.append("sk"); i += 3; continue }
                rem.startsWith("air") -> { sb.append("ɛɹ"); i += 3; continue }
                rem.startsWith("ear") -> { sb.append("ɪɹ"); i += 3; continue }
                rem.startsWith("our") -> { sb.append("aʊəɹ"); i += 3; continue }
            }

            // Digraphs
            if (i + 1 < n) {
                val two = word.substring(i, i + 2)
                val consumed = when (two) {
                    "ch" -> { sb.append("ʧ"); true }
                    "sh" -> { sb.append("ʃ"); true }
                    "th" -> {
                        val voiced = i == 0 && (word.startsWith("th") && word.length <= 5 && word in setOf("the", "this", "that", "them", "they", "then", "than", "thus"))
                        sb.append(if (voiced) "ð" else "θ")
                        true
                    }
                    "ph" -> { sb.append("f"); true }
                    "wh" -> { sb.append("w"); true }
                    "ng" -> { sb.append("ŋ"); true }
                    "nk" -> { sb.append("ŋk"); true }
                    "ck" -> { sb.append("k"); true }
                    "qu" -> { sb.append("kw"); true }
                    "kn" -> { sb.append(if (i == 0) "n" else "kn"); true }
                    "wr" -> { sb.append(if (i == 0) "ɹ" else "wɹ"); true }
                    "gh" -> { if (i == 0) sb.append("ɡ"); true }
                    "ee" -> { sb.append("i"); true }
                    "ea" -> { sb.append("i"); true }
                    "oo" -> { sb.append("u"); true }
                    "ou" -> { sb.append("aʊ"); true }
                    "ow" -> { sb.append(if (i + 2 == n) "oʊ" else "aʊ"); true }
                    "ai", "ay" -> { sb.append("eɪ"); true }
                    "oi", "oy" -> { sb.append("ɔɪ"); true }
                    "au", "aw" -> { sb.append("ɔ"); true }
                    "ie" -> { sb.append(if (i + 2 == n) "aɪ" else "i"); true }
                    "ei", "ey" -> { sb.append("eɪ"); true }
                    "eu", "ew" -> { sb.append("ju"); true }
                    "ar" -> { sb.append("ɑɹ"); true }
                    "er", "ir", "ur" -> { sb.append(if (i + 2 == n) "əɹ" else "ɜɹ"); true }
                    "or" -> { sb.append("ɔɹ"); true }
                    "al" -> {
                        if (i + 2 < n && word[i + 2] in "lkdt") { sb.append("ɔl"); true } else false
                    }
                    else -> false
                }
                if (consumed) {
                    i += 2
                    continue
                }
            }

            // Skip doubled consonant
            if (i + 1 < n && word[i] == word[i + 1] && !isVowel(word[i])) {
                i += 1
                continue
            }

            // Silent final e
            if (hasSilentFinalE && i == n - 1) {
                i += 1
                continue
            }

            val ch = word[i]
            val next = word.getOrNull(i + 1)
            val isLongBySilentE = hasSilentFinalE && i == n - 3 && !isVowel(word[n - 2])

            when (ch) {
                'a' -> sb.append(if (isLongBySilentE) "eɪ" else "æ")
                'e' -> sb.append(if (isLongBySilentE) "i" else "ɛ")
                'i' -> sb.append(if (isLongBySilentE) "aɪ" else "ɪ")
                'o' -> sb.append(if (isLongBySilentE || i == n - 1) "oʊ" else "ɑ")
                'u' -> sb.append(if (isLongBySilentE) "ju" else "ʌ")
                'y' -> sb.append(
                    when {
                        i == 0 -> "j"
                        i == n - 1 && n >= 4 -> "i"
                        i == n - 1 -> "aɪ"
                        else -> "ɪ"
                    }
                )
                'b' -> sb.append("b")
                'c' -> sb.append(if (next in listOf('e', 'i', 'y')) "s" else "k")
                'd' -> sb.append("d")
                'f' -> sb.append("f")
                'g' -> sb.append(if (next in listOf('e', 'i', 'y') && i > 0) "ʤ" else "ɡ")
                'h' -> if (i == 0 || isVowel(next ?: ' ')) sb.append("h")
                'j' -> sb.append("ʤ")
                'k' -> sb.append("k")
                'l' -> sb.append("l")
                'm' -> sb.append("m")
                'n' -> sb.append("n")
                'p' -> sb.append("p")
                'q' -> sb.append("k")
                'r' -> sb.append("ɹ")
                's' -> sb.append(if (i == n - 1 && i > 0 && word[i - 1] !in "ptkfθs") "z" else "s")
                't' -> sb.append("t")
                'v' -> sb.append("v")
                'w' -> sb.append("w")
                'x' -> sb.append(if (i == 0) "z" else "ks")
                'z' -> sb.append("z")
            }
            i += 1
        }

        val raw = sb.toString()
        // Add primary stress mark on multi-syllable words for more natural Kokoro prosody
        return if (raw.length >= 4 && !raw.contains('ˈ')) "ˈ$raw" else raw
    }
}

/**
 * Loads official `tokenizer.json` from `onnx-community/Kokoro-82M-v1.0-ONNX`
 * and encodes IPA phoneme strings to `[0L, ...ids, 0L]` int64 arrays (max 512 tokens).
 */
class KokoroTokenizer(private val vocab: Map<String, Long>) {
    val vocabSize: Int get() = vocab.size

    fun encodePhonemes(phonemes: String): LongArray {
        if (phonemes.isBlank()) return longArrayOf(0L, 0L)
        val ids = ArrayList<Long>(phonemes.length.coerceAtMost(MAX_PHONEME_TOKENS) + 2)
        ids.add(0L) // BOS pad token
        for (ch in phonemes) {
            if (ids.size >= MAX_PHONEME_TOKENS + 1) break
            val tokenId = vocab[ch.toString()]
            if (tokenId != null) {
                ids.add(tokenId)
            }
        }
        ids.add(0L) // EOS pad token
        return ids.toLongArray()
    }

    companion object {
        const val MAX_PHONEME_TOKENS = 510
        const val MAX_TOTAL_TOKENS = 512

        private val jsonParser = Json { ignoreUnknownKeys = true }

        /**
         * Parses `tokenizer.json` from disk (HuggingFace tokenizers format: `{"model": {"vocab": {...}}}`).
         */
        fun fromTokenizerJsonFile(file: File): KokoroTokenizer? {
            if (!file.exists() || !file.isFile || file.length() < 128L) return null
            return runCatching {
                fromTokenizerJsonString(file.readText())
            }.getOrNull()
        }

        fun fromTokenizerJsonString(rawJson: String): KokoroTokenizer? {
            return runCatching {
                val root = jsonParser.parseToJsonElement(rawJson).jsonObject
                val modelObj = root["model"]?.jsonObject ?: root
                val vocabObj: JsonObject = modelObj["vocab"]?.jsonObject ?: return null
                val map = LinkedHashMap<String, Long>(vocabObj.size)
                for ((symbol, valueEl) in vocabObj) {
                    val id = valueEl.jsonPrimitive.intOrNull?.toLong() ?: continue
                    map[symbol] = id
                }
                if (map.size < 20) null else KokoroTokenizer(map)
            }.getOrNull()
        }
    }
}

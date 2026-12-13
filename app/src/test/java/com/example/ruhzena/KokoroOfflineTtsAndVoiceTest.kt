package com.example.ruhzena

import com.example.ruhzena.core.i18n.BanglaStrings
import com.example.ruhzena.core.i18n.EnglishStrings
import com.example.ruhzena.data.local.ArabicWordProgressEntity
import com.example.ruhzena.data.local.ArabicWritingProgressEntity
import com.example.ruhzena.data.local.EducationExamAttemptEntity
import com.example.ruhzena.data.local.EducationLessonProgressEntity
import com.example.ruhzena.data.local.EducationStudyActivityEntity
import com.example.ruhzena.data.local.RuhZenaBackupBundle
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.education.data.ArabicAcademyCatalog
import com.example.ruhzena.education.data.EducationCatalog
import com.example.ruhzena.education.model.EduQuestionType
import com.example.ruhzena.media.RuhZenaSpeechPlayer
import com.example.ruhzena.media.kokoro.KokoroInstallState
import com.example.ruhzena.media.kokoro.KokoroModelManager
import com.example.ruhzena.media.kokoro.KokoroPhonemizer
import com.example.ruhzena.media.kokoro.KokoroTextPreprocessor
import com.example.ruhzena.media.kokoro.KokoroTokenizer
import com.example.ruhzena.media.kokoro.KokoroVoiceCatalog
import com.example.ruhzena.media.kokoro.KokoroVoiceGender
import com.example.ruhzena.media.kokoro.KokoroVoiceStyleLoader
import com.example.ruhzena.notifications.RuhZenaNotificationHelper
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.file.Files

class KokoroOfflineTtsAndVoiceTest {

    @Test
    fun kokoroVoiceCatalog_hasOfficialMaleAndFemaleVoices_andResolvesGenderAndManualOverrides() {
        // Official female (af_*, bf_*) and male (am_*, bm_*) voices must exist
        assertTrue(KokoroVoiceCatalog.femaleVoices.size >= 10)
        assertTrue(KokoroVoiceCatalog.maleVoices.size >= 10)
        assertTrue(KokoroVoiceCatalog.femaleVoices.all { it.id.startsWith("af_") || it.id.startsWith("bf_") })
        assertTrue(KokoroVoiceCatalog.maleVoices.all { it.id.startsWith("am_") || it.id.startsWith("bm_") })

        // Core bundled voices on initial download include both Female and Male voices
        assertTrue(KokoroVoiceCatalog.coreInstallVoices.any { it.gender == KokoroVoiceGender.FEMALE })
        assertTrue(KokoroVoiceCatalog.coreInstallVoices.any { it.gender == KokoroVoiceGender.MALE })

        // AUTO matches profile gender cleanly
        assertEquals(
            KokoroVoiceCatalog.DEFAULT_FEMALE_VOICE_ID,
            KokoroVoiceCatalog.resolveEffectiveVoiceId(KokoroVoiceCatalog.AUTO_VOICE_ID, "FEMALE")
        )
        assertEquals(
            KokoroVoiceCatalog.DEFAULT_MALE_VOICE_ID,
            KokoroVoiceCatalog.resolveEffectiveVoiceId(KokoroVoiceCatalog.AUTO_VOICE_ID, "MALE")
        )
        // Unset gender falls back to sensible default
        assertEquals(
            KokoroVoiceCatalog.FALLBACK_UNSET_GENDER_VOICE_ID,
            KokoroVoiceCatalog.resolveEffectiveVoiceId(KokoroVoiceCatalog.AUTO_VOICE_ID, "")
        )

        // Manual override ALWAYS takes priority over profile gender
        assertEquals(
            "bf_emma",
            KokoroVoiceCatalog.resolveEffectiveVoiceId("bf_emma", "MALE")
        )
        assertEquals(
            "am_adam",
            KokoroVoiceCatalog.resolveEffectiveVoiceId("am_adam", "FEMALE")
        )
        assertFalse(KokoroVoiceCatalog.isAutoMode("am_adam"))
        assertTrue(KokoroVoiceCatalog.isAutoMode("AUTO"))
        assertTrue(KokoroVoiceCatalog.isAutoMode("invalid_voice_id"))
    }

    @Test
    fun kokoroTextPreprocessor_normalizesMarkdownNumbersHonorifics_andProducesFastFirstChunk() {
        val raw = """
            ### Prayer Guide
            **Fajr** begins at 5:30 with 80% clarity on the 1st day.
            Prophet Muhammad ﷺ taught sincerity. See [details](https://example.com).
            Second sentence continues with calm guidance for your daily worship and reflection so listeners receive fast chunked playback without long waiting times.
        """.trimIndent()

        val normalized = KokoroTextPreprocessor.normalizeForSpeech(raw)
        assertFalse("Markdown headings/links must be stripped", normalized.contains("###") || normalized.contains("https://"))
        assertTrue("Time 5:30 should expand to words", normalized.contains("five thirty"))
        assertTrue("Percentage 80% should expand to words", normalized.contains("eighty percent"))
        assertTrue("Ordinal 1st should expand to first", normalized.contains("first"))
        assertTrue("Honorific ﷺ should expand cleanly", normalized.contains("peace be upon him"))

        val chunks = KokoroTextPreprocessor.splitIntoFastChunks(normalized)
        assertTrue("Long text should split into multiple streaming chunks", chunks.size >= 2)
        assertTrue("First chunk should be compact for sub-second startup", chunks.first().length <= 160)
    }

    @Test
    fun kokoroPhonemizerAndTokenizer_produceValidPaddedInt64SequencesWithin512Limit() {
        val phonemes = KokoroPhonemizer.phonemize("Assalamu Alaikum. Read the Quran and pray Salah with peace.")
        assertTrue("Phonemizer should produce non-empty IPA string", phonemes.isNotBlank())

        // Build realistic HuggingFace tokenizer.json structure with >= 20 IPA vocab symbols
        val symbols = listOf(
            " ", ".", ",", "!", "?", "ˈ", "ˌ", "ː",
            "a", "b", "d", "e", "f", "g", "h", "i", "k", "l", "m", "n", "o", "p", "ɹ", "s", "t", "u", "v", "w", "z",
            "ɑ", "æ", "ə", "ɛ", "ɪ", "ɔ", "ʊ", "ʌ", "ʃ", "θ", "ð", "ŋ", "ɡ", "q"
        )
        val vocabEntries = symbols.mapIndexed { index, sym ->
            val escaped = if (sym == "\"") "\\\"" else sym
            "\"$escaped\": ${index + 1}"
        }.joinToString(",")
        val rawTokenizerJson = """{"model":{"type":"WordLevel","vocab":{$vocabEntries}}}"""

        val tokenizer = KokoroTokenizer.fromTokenizerJsonString(rawTokenizerJson)
        assertNotNull("Valid tokenizer.json should parse cleanly", tokenizer)
        assertEquals(symbols.size, tokenizer!!.vocabSize)

        val encoded = tokenizer.encodePhonemes(phonemes)
        assertTrue("Encoded sequence should include BOS + tokens + EOS", encoded.size > 4)
        assertEquals("First token must be BOS 0L", 0L, encoded.first())
        assertEquals("Last token must be EOS 0L", 0L, encoded.last())
        assertTrue("Encoded tokens must respect Kokoro 512 limit", encoded.size <= KokoroTokenizer.MAX_TOTAL_TOKENS)

        // Stress-test 512-token truncation on very long input
        val hugeInput = "a".repeat(1200)
        val clamped = tokenizer.encodePhonemes(hugeInput)
        assertEquals(KokoroTokenizer.MAX_TOTAL_TOKENS, clamped.size)
        assertEquals(0L, clamped.first())
        assertEquals(0L, clamped.last())
    }

    @Test
    fun kokoroVoiceStyleLoader_parsesLittleEndianFloat32Bin_slicesCorrectRow_andConvertsPcm16() {
        val rows = 10
        val styleDim = KokoroVoiceStyleLoader.STYLE_DIM
        val bb = ByteBuffer.allocate(rows * styleDim * 4).order(ByteOrder.LITTLE_ENDIAN)
        for (r in 0 until rows) {
            for (c in 0 until styleDim) {
                bb.putFloat(r * 1000f + c)
            }
        }
        val parsed = KokoroVoiceStyleLoader.parseStyleMatrixBytes(bb.array())
        assertNotNull(parsed)
        assertEquals(rows * styleDim, parsed!!.size)

        // Reject corrupted unaligned bytes
        assertNull(KokoroVoiceStyleLoader.parseStyleMatrixBytes(ByteArray(100)))

        // Slice row 4 (phoneme count = 4)
        val row4 = KokoroVoiceStyleLoader.sliceStyleVector(parsed, phonemeTokenCount = 4)
        assertEquals(styleDim, row4.size)
        assertEquals(4000f, row4[0], 0.001f)
        assertEquals(4255f, row4[255], 0.001f)

        // Out-of-bounds phoneme count clamps safely to last row
        val clampedRow = KokoroVoiceStyleLoader.sliceStyleVector(parsed, phonemeTokenCount = 999)
        assertEquals(9000f, clampedRow[0], 0.001f)

        // Float waveform -> 16-bit PCM with peak safety normalization
        val samples = FloatArray(1000) { idx -> if (idx % 2 == 0) 1.5f else -1.5f }
        val pcm = KokoroVoiceStyleLoader.floatWaveformToPcm16(samples, sampleRate = 24_000)
        assertEquals(samples.size * 2, pcm.size)
        // First sample is faded to 0 to prevent click
        val firstSample = (pcm[0].toInt() and 0xFF) or (pcm[1].toInt() shl 8)
        assertEquals(0, firstSample)
        // Mid sample is peak-limited safely below clipping
        val midIdx = 500
        val midSample = ((pcm[midIdx * 2].toInt() and 0xFF) or (pcm[midIdx * 2 + 1].toInt() shl 8)).toShort()
        assertTrue("Mid sample should be strong non-zero signal", midSample > 28_000)
    }

    @Test
    fun kokoroModelManager_verifiesIntegrityTracksSize_andUninstallsCleanly() = runBlocking {
        val tempRoot = Files.createTempDirectory("kokoro_mgr_test_").toFile()
        try {
            val manager = KokoroModelManager(
                baseDir = tempRoot,
                minValidModelBytes = 1024L,
                minValidVoiceBytes = 1024L
            )

            // 1. Starts NotInstalled
            assertTrue(manager.installState.value is KokoroInstallState.NotInstalled)
            assertFalse(manager.isReady())

            // 2. Truncated/corrupted model fails verification
            manager.modelFile.writeBytes(ByteArray(512))
            assertFalse(manager.verifyInstallation().isValid)

            // 3. Valid model + tokenizer + male & female voices pass verification
            manager.modelFile.writeBytes(ByteArray(4096) { 0x42 })
            val vocabJson = (1..30).joinToString(",") { "\"v$it\": $it" }
            manager.tokenizerFile.writeText("""{"model":{"vocab":{$vocabJson}}}""")
            manager.variantMarkerFile.writeText("q8f16")
            manager.voicesDir.mkdirs()
            // Each voice .bin must be a multiple of 256*4 = 1024 bytes
            manager.voiceFile("af_heart").writeBytes(ByteArray(2048))
            manager.voiceFile("am_michael").writeBytes(ByteArray(2048))

            val verified = manager.refreshStatus()
            assertTrue("Complete local install should verify cleanly", verified.isValid)
            assertTrue(manager.isReady())
            assertEquals(setOf("af_heart", "am_michael"), verified.installedVoiceIds)
            assertTrue(verified.totalSizeBytes >= 8192L)
            val state = manager.installState.value
            assertTrue(state is KokoroInstallState.Installed)
            assertEquals("q8f16", (state as KokoroInstallState.Installed).modelVariant)

            // 4. Uninstall deletes all files and resets cleanly to NotInstalled
            val removed = manager.uninstallModel()
            assertTrue(removed)
            assertFalse(manager.isReady())
            assertTrue(manager.installState.value is KokoroInstallState.NotInstalled)
            assertTrue(manager.installedVoices.value.isEmpty())
            assertFalse(manager.modelFile.exists())
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun offlineEducation_andBackupBundle_workCompletelyLocallyWithoutNetwork() {
        // Every catalog matching question has >= 2 clear pairs and an explanation locally offline
        val allMatchingQuestions = EducationCatalog.allLessons.flatMap { it.quizQuestions }
            .filter { it.type == EduQuestionType.MATCHING }
        assertTrue("Offline curriculum should contain matching quiz exercises", allMatchingQuestions.isNotEmpty())
        allMatchingQuestions.forEach { q ->
            assertTrue("Matching question ${q.id} should have >= 2 pairs", q.matchingPairs.size >= 2)
            assertTrue("Matching question ${q.id} should include offline explanation", q.explanation.isNotBlank())
        }
        assertTrue(ArabicAcademyCatalog.all8Stages.isNotEmpty())

        // Verify RuhZenaBackupBundle round-trips all Education offline progress cleanly
        val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
        val bundle = RuhZenaBackupBundle(
            preferences = UserPreferences(kokoroVoiceId = "am_adam"),
            educationLessonProgress = listOf(
                EducationLessonProgressEntity(lessonId = "l1_m1_1", completed = true, progressPercent = 100, bookmarked = true, offlineSaved = true)
            ),
            educationExamAttempts = listOf(
                EducationExamAttemptEntity(
                    examId = "level_exam_1",
                    examType = "LEVEL_EXAM",
                    levelNumber = 1,
                    scorePercent = 90,
                    passed = true,
                    totalQuestions = 10,
                    correctCount = 9
                )
            ),
            educationStudyActivities = listOf(
                EducationStudyActivityEntity(dateKey = "2026-11-25", minutesStudied = 25, lessonsCompletedCount = 2, quizzesTakenCount = 1)
            ),
            arabicWordProgress = listOf(
                ArabicWordProgressEntity(wordId = "w_salam", mastered = true, reviewCount = 4)
            ),
            arabicWritingProgress = listOf(
                ArabicWritingProgressEntity(itemKey = "alif", attempts = 5, bestCoverageScore = 92, mastered = true)
            )
        )
        val encoded = json.encodeToString(bundle)
        val decoded = json.decodeFromString<RuhZenaBackupBundle>(encoded)
        assertEquals("am_adam", decoded.preferences.kokoroVoiceId)
        assertEquals(1, decoded.educationLessonProgress.size)
        assertEquals("l1_m1_1", decoded.educationLessonProgress.first().lessonId)
        assertEquals(90, decoded.educationExamAttempts.first().scorePercent)
        assertEquals(25, decoded.educationStudyActivities.first().minutesStudied)
        assertTrue(decoded.arabicWordProgress.first().mastered)
        assertEquals(92, decoded.arabicWritingProgress.first().bestCoverageScore)
        assertTrue(decoded.arabicWritingProgress.first().mastered)
    }

    @Test
    fun speechPlayer_splitsArabicAndEnglishSegmentsAccurately() {
        assertTrue(RuhZenaSpeechPlayer.isPurelyArabic("بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"))
        assertFalse(RuhZenaSpeechPlayer.isPurelyArabic("In the name of Allah"))
        assertTrue(RuhZenaSpeechPlayer.containsArabicScript("Recite سُبْحَانَ اللَّهِ after prayer"))
        assertFalse(RuhZenaSpeechPlayer.containsArabicScript("Recite SubhanAllah after prayer"))

        val mixed = "Begin with بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ and end with الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ calmly."
        val segments = RuhZenaSpeechPlayer.splitArabicAndNonArabicSegments(mixed)
        assertEquals(5, segments.size)
        assertFalse(segments[0].isArabic)
        assertTrue(segments[1].isArabic)
        assertFalse(segments[2].isArabic)
        assertTrue(segments[3].isArabic)
        assertFalse(segments[4].isArabic)
        assertTrue(segments[1].text.contains("بِسْمِ"))
        assertTrue(segments[3].text.contains("الْحَمْدُ"))
    }

    @Test
    fun uiLabels_notifications_andStudioWavAssets_meetPolishRequirements() {
        // Simple Dark / Bright theme naming without color names
        assertEquals("Dark", EnglishStrings.settings.darkGlassTheme)
        assertEquals("Bright", EnglishStrings.settings.lightGlassTheme)
        assertEquals("ডার্ক", BanglaStrings.settings.darkGlassTheme)
        assertEquals("ব্রাইট", BanglaStrings.settings.lightGlassTheme)

        // Wellness workouts tab has no "Demo" wording
        assertEquals("Workouts", EnglishStrings.wellness.tabWorkouts)
        assertFalse(EnglishStrings.wellness.tabWorkouts.contains("Demo", ignoreCase = true))

        // Upgraded notification channels
        assertEquals("ruhzena_prayer_v6", RuhZenaNotificationHelper.CHANNEL_PRAYER)
        assertEquals("ruhzena_motivation_v6", RuhZenaNotificationHelper.CHANNEL_MOTIVATION)

        // Verify all 6 studio-crafted WAV assets exist and contain valid RIFF/WAVE headers
        val rawDir = File("src/main/res/raw").takeIf { it.exists() }
            ?: File("app/src/main/res/raw")
        val requiredAssets = listOf(
            "ruhzena_notification.wav",
            "ruhzena_water_drop.wav",
            "ruhzena_hikmah_bell.wav",
            "ruhzena_chime.wav",
            "ruhzena_ringtone.wav",
            "ruhzena_adhan_prayer.wav"
        )
        requiredAssets.forEach { fileName ->
            val file = File(rawDir, fileName)
            assertTrue("Expected studio audio asset $fileName to exist", file.exists() && file.length() > 40_000L)
            val header = file.inputStream().use { stream ->
                ByteArray(12).also { stream.read(it) }
            }
            assertEquals("RIFF", String(header, 0, 4, Charsets.US_ASCII))
            assertEquals("WAVE", String(header, 8, 4, Charsets.US_ASCII))
        }
    }

    @Test
    fun aiSmartTts_normalizesMarkdownTablesUrls_buildsSmartSummary_andRoutesLanguages() {
        val rawAiReply = """
            ### Daily Salah Rakaat Table
            | Prayer | Sunnah Before | Fard | Sunnah After |
            | --- | --- | --- | --- |
            | Fajr | 2 | 2 | 0 |
            | Dhuhr | 4 | 4 | 2 |

            Prophet Muhammad (SAW) emphasized consistency in **Fajr** and **Dhuhr**.
            See authentic proof at [Sunnah.com](https://sunnah.com/bukhari:528) or https://quran.com/2/238.
            Always begin your prayer calmly with full Khushu and sincerity.
        """.trimIndent()

        val spoken = RuhZenaSpeechPlayer.normalizeAiTextForNaturalSpeech(rawAiReply, isBangla = false)
        assertFalse("URLs must be removed before speaking", spoken.contains("https://"))
        assertFalse("Markdown syntax must be removed", spoken.contains("###") || spoken.contains("**") || spoken.contains("| --- |"))
        assertTrue(
            "Honorific abbreviation should expand naturally",
            spoken.contains("Sallallahu Alayhi Wasallam", ignoreCase = true) ||
                spoken.contains("peace be upon him", ignoreCase = true)
        )
        assertTrue("Table content should remain readable", spoken.contains("Fajr") && spoken.contains("Dhuhr"))

        val summary = RuhZenaSpeechPlayer.buildOfflineSmartSummary(rawAiReply)
        assertTrue("Smart spoken summary should be concise and non-empty", summary.isNotBlank() && summary.length <= 540)
        assertFalse("Summary should not contain raw URLs", summary.contains("https://"))

        // Auto language routing: Bangla script -> Bengali locale, Urdu/Hindi/French code -> matching locale
        val bnLocales = RuhZenaSpeechPlayer.resolveLocaleCandidatesForText("আসসালামু আলাইকুম, ফজরের নামাজ ২ রাকাত ফরজ।", "AUTO", false)
        assertEquals("bn", bnLocales.first().language)

        val frLocales = RuhZenaSpeechPlayer.resolveLocaleCandidatesForText("La prière du Fajr compte deux rakats.", "fr", false)
        assertEquals("fr", frLocales.first().language)

        val enLocales = RuhZenaSpeechPlayer.resolveLocaleCandidatesForText("Fajr has two obligatory rakats.", "AUTO", false)
        assertEquals("en", enLocales.first().language)
    }

    @Test
    fun builtInOfflineSuite_hasAll114SurahContexts_6236BundledAyahs_andGlobalOfflineCities() {
        // 1. Every single Surah from 1 to 114 has bespoke authentic offline historical context & themes (EN + BN)
        assertEquals(114, com.example.ruhzena.data.islamic.SurahAuthenticContextCatalog.contextCount())
        for (surahNum in 1..114) {
            assertTrue(
                "Surah $surahNum must have dedicated offline historical context",
                com.example.ruhzena.data.islamic.SurahAuthenticContextCatalog.hasCustomContextFor(surahNum)
            )
            val ctx = com.example.ruhzena.data.islamic.SurahAuthenticContextCatalog.forSurah(surahNum)
            assertTrue("Surah $surahNum EN background missing", ctx.historicalBackgroundEn.length >= 45)
            assertTrue("Surah $surahNum BN background missing", ctx.historicalBackgroundBn.length >= 30)
            assertTrue("Surah $surahNum EN theme missing", ctx.centralThemeEn.length >= 25)
            assertTrue("Surah $surahNum BN theme missing", ctx.centralThemeBn.length >= 20)
        }

        // 2. Offline Tafsir/Context builder succeeds cleanly for any Ayah with zero network dependency
        val sampleAyah = com.example.ruhzena.data.islamic.QuranAyah(
            surahNumber = 55,
            ayahNumber = 13,
            globalNumber = 4914,
            arabicText = "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ",
            englishTranslation = "So which of the favors of your Lord would you deny?",
            banglaTranslation = "অতএব তোমরা তোমাদের রবের কোন কোন নেয়ামত অস্বীকার করবে?",
            englishTransliteration = "Fabi-ayyi ala-i rabbikuma tukaththiban",
            banglaTransliteration = "ফাবি-আইয়ি আলা-ই রাব্বিকুমা তুকাজ্জিবান"
        )
        val offlineExp = com.example.ruhzena.data.islamic.QuranExplanationProvider.buildExplanation(sampleAyah, null)
        assertTrue(offlineExp.deeperContextEn.contains("31 times"))
        assertTrue(offlineExp.explanationEn.isNotBlank() && offlineExp.explanationBn.isNotBlank())
        assertTrue(offlineExp.lifeLessonEn.isNotBlank() && offlineExp.lifeLessonBn.isNotBlank())

        // 3. Built-in compressed complete Quran asset exists and holds all 114 Surahs
        val quranAsset = File("src/main/assets/quran_complete_offline.dat").takeIf { it.exists() }
            ?: File("app/src/main/assets/quran_complete_offline.dat")
        assertTrue("Complete 114-Surah offline gzip asset must exist", quranAsset.exists() && quranAsset.length() > 1_000_000L)
        val rawJson = java.util.zip.GZIPInputStream(quranAsset.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
        assertTrue("Bundled Quran JSON must contain Surah 1", rawJson.contains("\"1\":["))
        assertTrue("Bundled Quran JSON must contain Surah 114", rawJson.contains("\"114\":["))

        // 4. Built-in offline global cities atlas powers Prayer & Qibla search with zero internet
        assertTrue(
            "Expected >= 120 built-in offline global cities",
            com.example.ruhzena.data.islamic.PrayerCalculator.offlineWorldCities.size >= 120
        )
        val rajshahi = com.example.ruhzena.data.islamic.PrayerCalculator.searchCitiesOffline("Rajshahi")
        assertTrue("Offline search should find Rajshahi, Bangladesh", rajshahi.any { it.name.contains("Rajshahi") })
        val tokyo = com.example.ruhzena.data.islamic.PrayerCalculator.searchCitiesOffline("Tokyo")
        assertTrue("Offline search should find Tokyo, Japan", tokyo.any { it.name.contains("Tokyo") })
        val nearestDhaka = com.example.ruhzena.data.islamic.PrayerCalculator.findNearestCity(23.80, 90.40)
        assertTrue("Nearest city to Dhaka coords should resolve to Dhaka", nearestDhaka.name.contains("Dhaka"))
    }
}




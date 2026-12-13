package com.example.ruhzena

import com.example.ruhzena.media.WorkoutVideoOfflineManager
import com.example.ruhzena.ui.exercises.ExerciseLibrary
import com.example.ruhzena.ui.exercises.WorkoutVideoCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.zip.GZIPInputStream

class WorkoutVideoAndAssetTest {

    @Test
    fun quranOfflineAsset_usesDatExtensionSoAapt2PackagesAll114Surahs() {
        val datFile = File("src/main/assets/quran_complete_offline.dat").takeIf { it.exists() }
            ?: File("app/src/main/assets/quran_complete_offline.dat")
        assertTrue("Bundled quran_complete_offline.dat must exist", datFile.exists() && datFile.length() > 1_000_000L)

        val oldGzFile = File("src/main/assets/quran_complete_offline.json.gz").takeIf { it.exists() }
            ?: File("app/src/main/assets/quran_complete_offline.json.gz")
        assertFalse("Deprecated .json.gz asset must not remain on disk", oldGzFile.exists())

        val json = GZIPInputStream(datFile.inputStream()).bufferedReader(Charsets.UTF_8).use { it.readText() }
        for (surah in 1..114) {
            assertTrue("Missing Surah $surah in bundled offline Quran asset", json.contains("\"$surah\":["))
        }
    }

    @Test
    fun allExercises_haveDistinctGenderSpecificYoutubeAndOfflineVideoSpecs() {
        val ytIdRegex = Regex("""^[A-Za-z0-9_-]{11}$""")
        val allExercises = ExerciseLibrary.exercises
        assertTrue("Expected at least 50 exercises in ExerciseLibrary", allExercises.size >= 50)

        val specIds = WorkoutVideoCatalog.allSpecs().map { it.exerciseId }.toSet()
        val seenMaleIds = mutableSetOf<String>()
        val seenFemaleIds = mutableSetOf<String>()
        for (ex in allExercises) {
            assertTrue("Exercise ${ex.id} is missing an explicit WorkoutVideoCatalog entry", ex.id in specIds)
            val spec = WorkoutVideoCatalog.specFor(ex)
            assertTrue("Invalid maleYoutubeId for ${ex.id}: ${spec.maleYoutubeId}", ytIdRegex.matches(spec.maleYoutubeId))
            assertTrue("Invalid femaleYoutubeId for ${ex.id}: ${spec.femaleYoutubeId}", ytIdRegex.matches(spec.femaleYoutubeId))
            assertTrue("maleCuratedVerified must be true for ${ex.id}", spec.maleCuratedVerified)
            assertTrue("femaleCuratedVerified must be true for ${ex.id}", spec.femaleCuratedVerified)
            assertTrue("Duplicate maleYoutubeId ${spec.maleYoutubeId} for ${ex.id}", seenMaleIds.add(spec.maleYoutubeId))
            assertTrue("Duplicate femaleYoutubeId ${spec.femaleYoutubeId} for ${ex.id}", seenFemaleIds.add(spec.femaleYoutubeId))
            assertNotEquals(
                "Male and Female YouTube demos must be distinct for ${ex.id}",
                spec.maleYoutubeId,
                spec.femaleYoutubeId
            )
            assertNotEquals(
                "Male and Female search queries must differ for ${ex.id}",
                spec.maleSearchQuery,
                spec.femaleSearchQuery
            )
            assertTrue("Missing MuscleWiki slugs for ${ex.id}", spec.muscleWikiSlugs.isNotEmpty())

            val maleUrls = WorkoutVideoCatalog.muscleWikiVideoUrls(ex, "MALE")
            val femaleUrls = WorkoutVideoCatalog.muscleWikiVideoUrls(ex, "FEMALE")
            assertTrue(maleUrls.all { it.contains("/male-") })
            assertTrue(femaleUrls.all { it.contains("/female-") })
        }

        // Cross-gender uniqueness: no Male ID may appear in Female IDs
        assertTrue("Male and Female video pools must never overlap", seenMaleIds.intersect(seenFemaleIds).isEmpty())

        // Gender normalization checks
        assertFalse(WorkoutVideoCatalog.isFemaleGender("MALE"))
        assertFalse(WorkoutVideoCatalog.isFemaleGender("male"))
        assertFalse(WorkoutVideoCatalog.isFemaleGender(""))
        assertTrue(WorkoutVideoCatalog.isFemaleGender("FEMALE"))
        assertTrue(WorkoutVideoCatalog.isFemaleGender("Female"))
        assertTrue(WorkoutVideoCatalog.isFemaleGender("woman"))
    }

    @Test
    fun offlineVideoManager_separatesGenderKeysAndValidatesMp4Headers() {
        assertEquals("push_up_male", WorkoutVideoOfflineManager.cacheKey("push_up", "MALE"))
        assertEquals("push_up_female", WorkoutVideoOfflineManager.cacheKey("push_up", "FEMALE"))

        val validMp4Header = byteArrayOf(
            0x00, 0x00, 0x00, 0x18,
            'f'.code.toByte(), 't'.code.toByte(), 'y'.code.toByte(), 'p'.code.toByte(),
            'm'.code.toByte(), 'p'.code.toByte(), '4'.code.toByte(), '2'.code.toByte()
        )
        assertTrue(WorkoutVideoOfflineManager.looksLikeVideoHeader(validMp4Header, validMp4Header.size))

        val htmlErrorPage = "<!DOCTYPE html><html><body>404</body></html>".toByteArray()
        assertFalse(WorkoutVideoOfflineManager.looksLikeVideoHeader(htmlErrorPage, htmlErrorPage.size))
    }

    @Test
    fun bundledOfflineHumanAudio_existsForCoreQuranSurahsAndAllHisnChapters() {
        val quranDir = File("src/main/assets/offline_audio/quran").takeIf { it.exists() }
            ?: File("app/src/main/assets/offline_audio/quran")
        val hisnDir = File("src/main/assets/offline_audio/hisn").takeIf { it.exists() }
            ?: File("app/src/main/assets/offline_audio/hisn")

        assertTrue("Bundled offline Quran human audio dir must exist", quranDir.exists() && quranDir.isDirectory)
        assertTrue("Bundled offline Hisn human audio dir must exist", hisnDir.exists() && hisnDir.isDirectory)

        // Al-Fatihah (1..7), Ayat al-Kursi (262), Al-Ikhlas..An-Nas (6222..6236)
        for (g in listOf(1, 2, 7, 262, 292, 293, 6222, 6226, 6231, 6236)) {
            val mp3 = File(quranDir, "$g.mp3")
            assertTrue("Missing bundled human Qari MP3 for global ayah $g", mp3.exists() && mp3.length() > 1_000L)
        }

        val manifest = File(hisnDir, "manifest.json")
        assertTrue("Missing bundled Hisn human audio manifest.json", manifest.exists() && manifest.length() > 500L)
        val manifestText = manifest.readText(Charsets.UTF_8)
        for (cid in listOf("25", "27", "28", "34", "35", "129", "130", "131")) {
            assertTrue("Missing Hisn chapter $cid in offline manifest", manifestText.contains("\"$cid\":["))
        }

        val hisnMp3s = hisnDir.listFiles { f -> f.isFile && f.name.endsWith(".mp3") }.orEmpty()
        assertTrue("Expected at least 60 bundled Hisn al-Muslim human MP3s", hisnMp3s.size >= 60)
        assertTrue("All bundled Hisn MP3s must be non-empty", hisnMp3s.all { it.length() > 1_000L })
    }

    @Test
    fun arabicNormalization_isFastAndEliminatesLearnSectionFreeze() {
        val sample = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
        val normRepo = com.example.ruhzena.data.islamic.QuranRepository.normalizeArabicText(sample)
        val normAudio = com.example.ruhzena.media.QuranAudioController.normalizeArabicForMatch(sample)
        assertEquals("بسماللهالرحمنالرحيم", normRepo)
        assertEquals("بسماللهالرحمنالرحيم", normAudio)

        val startMs = System.currentTimeMillis()
        repeat(10_000) {
            com.example.ruhzena.data.islamic.QuranRepository.normalizeArabicText(sample)
        }
        val elapsedMs = System.currentTimeMillis() - startMs
        assertTrue("10,000 Arabic normalizations should take <350ms, took ${elapsedMs}ms", elapsedMs < 350L)
    }
}

package com.example.ruhzena

import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.stringsFor
import com.example.ruhzena.data.islamic.CountryCatalog
import com.example.ruhzena.data.islamic.PrayerCalcMethod
import com.example.ruhzena.data.islamic.PrayerCalculator
import com.example.ruhzena.data.islamic.SurahCatalog
import com.example.ruhzena.media.RuhZenaSpeechPlayer
import com.example.ruhzena.ui.screens.computeHydrationDailySafeLimitMl
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class RuhZenaCoreUpgradesTest {

    @Test
    fun hydrationDailySafeLimitEnforcesMedicalBounds() {
        assertEquals(4000, computeHydrationDailySafeLimitMl(2500))
        assertEquals(4200, computeHydrationDailySafeLimitMl(3200))
        assertEquals(4500, computeHydrationDailySafeLimitMl(4000))
        assertEquals(4500, computeHydrationDailySafeLimitMl(6000))
    }

    @Test
    fun yasserAlDosariReciterIsIncludedWithVerifiedEveryAyahUrl() {
        val yasser = SurahCatalog.reciters.firstOrNull { it.id == "ar.yasseraldosari" }
        assertNotNull("Yasser Al-Dosari must be present in SurahCatalog.reciters", yasser)
        val url = yasser!!.audioUrlForAyah(surahNumber = 1, ayahNumber = 1, globalAyahNumber = 1)
        assertEquals("https://everyayah.com/data/Yasser_Ad-Dussary_128kbps/001001.mp3", url)
        val baqarahUrl = yasser.audioUrlForAyah(surahNumber = 2, ayahNumber = 255, globalAyahNumber = 262)
        assertEquals("https://everyayah.com/data/Yasser_Ad-Dussary_128kbps/002255.mp3", baqarahUrl)
    }

    @Test
    fun offlineTtsVoiceScorerStrictlyRejectsNetworkVoicesInFavorOfLocalVoices() {
        val localVoiceScore = RuhZenaSpeechPlayer.scoreOfflineVoiceCandidate(
            voiceName = "en-us-x-iol-local",
            featuresText = "embeddedTts",
            voiceCountry = "US",
            targetCountry = "US",
            quality = 400,
            isNetworkRequired = false,
            wantFemale = false
        )
        val networkVoiceScore = RuhZenaSpeechPlayer.scoreOfflineVoiceCandidate(
            voiceName = "en-us-x-iol-network",
            featuresText = "networkTts",
            voiceCountry = "US",
            targetCountry = "US",
            quality = 500,
            isNetworkRequired = true,
            wantFemale = false
        )
        assertTrue(
            "Local offline voice ($localVoiceScore) must always beat network voice ($networkVoiceScore)",
            localVoiceScore > networkVoiceScore
        )
    }

    @Test
    fun prayerCalculatorProducesAccurateMonotonicSchedulesWorldwideIncludingHighLatitudesAndVillages() {
        // 1. Method alias compatibility
        assertEquals(PrayerCalcMethod.MAKKAH, PrayerCalcMethod.fromId("UMM_AL_QURA"))
        assertEquals(PrayerCalcMethod.SINGAPORE, PrayerCalcMethod.fromId("JAKIM"))
        assertEquals(PrayerCalcMethod.TURKEY, PrayerCalcMethod.fromId("DIYANET"))

        // 2. Dhaka, Bangladesh (Equinox March 21, Karachi Hanafi)
        val dhakaTz = TimeZone.getTimeZone("Asia/Dhaka")
        val march21 = Calendar.getInstance(dhakaTz).apply { set(2026, Calendar.MARCH, 21, 12, 0, 0) }
        val dhaka = PrayerCalculator.calculateForDate(23.8103, 90.4125, PrayerCalcMethod.KARACHI, march21, dhakaTz, 2.0)
        assertTrue("Dhaka Fajr should be around 4:40-5:05 AM (got ${dhaka.fajrMinutes})", dhaka.fajrMinutes in 275..305)
        assertTrue("Dhaka Sunrise should be around 5:55-6:15 AM (got ${dhaka.sunriseMinutes})", dhaka.sunriseMinutes in 350..375)
        assertTrue("Dhaka Dhuhr should be around 12:00-12:15 PM (got ${dhaka.dhuhrMinutes})", dhaka.dhuhrMinutes in 718..735)
        assertTrue("Dhaka Maghrib should be around 6:05-6:20 PM (got ${dhaka.maghribMinutes})", dhaka.maghribMinutes in 1080..1105)
        assertTrue(dhaka.fajrMinutes < dhaka.sunriseMinutes && dhaka.sunriseMinutes < dhaka.dhuhrMinutes &&
            dhaka.dhuhrMinutes < dhaka.asrMinutes && dhaka.asrMinutes < dhaka.maghribMinutes && dhaka.maghribMinutes < dhaka.ishaMinutes)

        // 3. London summer solstice (high latitude 51.5N June 21 — must use angle-based fallback cleanly!)
        val londonTz = TimeZone.getTimeZone("Europe/London")
        val june21 = Calendar.getInstance(londonTz).apply { set(2026, Calendar.JUNE, 21, 12, 0, 0) }
        val london = PrayerCalculator.calculateForDate(51.5072, -0.1276, PrayerCalcMethod.MWL, june21, londonTz, 1.0)
        assertTrue("London summer Fajr should be valid early morning (got ${london.fajrMinutes})", london.fajrMinutes in 90..260)
        assertTrue("London summer Sunrise < Dhuhr < Asr < Maghrib", london.sunriseMinutes < london.dhuhrMinutes && london.dhuhrMinutes < london.asrMinutes && london.asrMinutes < london.maghribMinutes)

        // 4. Mountain village elevation correction (2000m sunrise is earlier & sunset later than sea level)
        val seaLevel = PrayerCalculator.calculateForDate(34.0837, 74.7973, PrayerCalcMethod.KARACHI, march21, TimeZone.getTimeZone("Asia/Kolkata"), 2.0, 0.0)
        val mountain = PrayerCalculator.calculateForDate(34.0837, 74.7973, PrayerCalcMethod.KARACHI, march21, TimeZone.getTimeZone("Asia/Kolkata"), 2.0, 2000.0)
        assertTrue("Higher elevation village sunrise should be earlier", mountain.sunriseMinutes <= seaLevel.sunriseMinutes)
        assertTrue("Higher elevation village sunset/maghrib should be later", mountain.maghribMinutes >= seaLevel.maghribMinutes)
    }

    @Test
    fun countryCatalogOfflineCoordinatesMatchOfficialAuthorities() {
        assertEquals("KARACHI", CountryCatalog.findByCoordinates(24.15, 90.95).defaultMethodId) // Rural Bangladesh village
        assertEquals("MAKKAH", CountryCatalog.findByCoordinates(21.42, 39.82).defaultMethodId) // Makkah
        assertEquals("TURKEY", CountryCatalog.findByCoordinates(39.93, 32.86).defaultMethodId) // Ankara
        assertEquals("SINGAPORE", CountryCatalog.findByCoordinates(-6.91, 107.61).defaultMethodId) // Bandung, Indonesia
    }

    @Test
    fun allLanguagesHaveZeroMisspelledBrandTypos() {
        val forbidden = listOf("RuhZeba", "রূহযেবা", "روح زيبا", "روح زیبا")
        AppLanguage.entries.forEach { lang ->
            val s = stringsFor(lang)
            val fields = listOf(
                s.core.appName,
                s.core.tagline,
                s.core.navAi,
                s.onboarding.welcomeTitle,
                s.ai.aiTitle,
                s.ai.aiModelManager,
                s.ai.aiResearchOnlineDesc,
                s.ai.aiStatusReadyOnDevice,
                s.ai.aiStatusGroundedLocal,
                s.settings.safetyPrivacySummary
            )
            fields.forEach { text ->
                assertTrue("Text must not be blank for $lang", text.isNotBlank())
                forbidden.forEach { typo ->
                    assertFalse(
                        "Found forbidden typo '$typo' in $lang string: $text",
                        text.contains(typo, ignoreCase = true)
                    )
                }
            }
        }
    }
}

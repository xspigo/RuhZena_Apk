package com.example.ruhzena.media

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.ruhzena.media.neural.EdgeNeuralTtsClient
import com.example.ruhzena.media.neural.OnlineNeuralVoiceCatalog
import com.example.ruhzena.media.neural.OnlineTtsFailureReason
import com.example.ruhzena.media.neural.OnlineTtsResult
import com.example.ruhzena.media.neural.SpeechContentCategory
import com.example.ruhzena.notifications.NotificationActionReceiver
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.ByteArrayOutputStream
import java.util.concurrent.atomic.AtomicInteger

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = Application::class)
class OnlineNeuralTtsAndAudioTest {

    @Test
    fun `voice catalog routes pure Arabic, mixed AR-EN, English, Bangla, and other languages accurately`() {
        // Pure Arabic -> native Saudi Fusha Neural by default (matching gender)
        assertEquals(
            "ar-SA-HamedNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText(
                text = "السلام عليكم ورحمة الله وبركاته",
                preferredVoiceId = OnlineNeuralVoiceCatalog.AUTO_VOICE_ID,
                preferFemale = false
            )
        )
        assertEquals(
            "ar-SA-ZariyahNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText(
                text = "السلام عليكم ورحمة الله وبركاته",
                preferredVoiceId = OnlineNeuralVoiceCatalog.AUTO_VOICE_ID,
                preferFemale = true
            )
        )
        // Explicit Egyptian Arabic voice respected for pure Arabic
        assertEquals(
            "ar-EG-ShakirNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText(
                text = "أهلاً بك في تطبيق روح زينا",
                preferredVoiceId = "ar-EG-ShakirNeural",
                preferFemale = false
            )
        )

        // Mixed Arabic + English -> Multilingual Neural voice
        assertEquals(
            "en-US-AndrewMultilingualNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText(
                text = "السلام عليكم Welcome to RuhZena daily guidance.",
                preferredVoiceId = OnlineNeuralVoiceCatalog.AUTO_VOICE_ID,
                preferFemale = false
            )
        )
        assertEquals(
            "en-US-AvaMultilingualNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText(
                text = "السلام عليكم Welcome to RuhZena daily guidance.",
                preferredVoiceId = OnlineNeuralVoiceCatalog.AUTO_VOICE_ID,
                preferFemale = true
            )
        )

        // Explicit Multilingual voice respected for English / mixed text
        assertEquals(
            "en-US-EmmaMultilingualNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText(
                text = "Patience and gratitude bring peace.",
                preferredVoiceId = "en-US-EmmaMultilingualNeural",
                preferFemale = false
            )
        )

        // Native Bangla script -> Bangla Neural voices
        assertEquals(
            "bn-BD-PradeepNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText(
                text = "আসসালামু আলাইকুম, রূহযেনা অ্যাপে স্বাগতম।",
                preferredVoiceId = OnlineNeuralVoiceCatalog.AUTO_VOICE_ID,
                preferFemale = false
            )
        )
        assertEquals(
            "bn-BD-NabanitaNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText(
                text = "আসসালামু আলাইকুম, রূহযেনা অ্যাপে স্বাগতম।",
                preferredVoiceId = OnlineNeuralVoiceCatalog.AUTO_VOICE_ID,
                preferFemale = true
            )
        )

        // Urdu, Turkish, Indonesian, Malay, French via languageHint
        assertEquals(
            "ur-PK-AsadNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText("Assalamu Alaikum", "AUTO", false, "ur")
        )
        assertEquals(
            "tr-TR-EmelNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText("Merhaba", "AUTO", true, "tr")
        )
        assertEquals(
            "id-ID-ArdiNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText("Selamat pagi", "AUTO", false, "id")
        )
        assertEquals(
            "ms-MY-YasminNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText("Selamat pagi", "AUTO", true, "ms")
        )
        assertEquals(
            "fr-FR-HenriNeural",
            OnlineNeuralVoiceCatalog.resolveVoiceForText("Bonjour", "AUTO", false, "fr")
        )
    }

    @Test
    fun `EdgeNeuralTtsClient Sec-MS-GEC, SSML escaping, rate formatting, binary extraction, and chunking`() {
        // Sec-MS-GEC deterministic 64-char uppercase SHA-256 hex
        val gec1 = EdgeNeuralTtsClient.generateSecMsGec(1735689600.0)
        val gec2 = EdgeNeuralTtsClient.generateSecMsGec(1735689650.0) // Same 5-min window
        val gec3 = EdgeNeuralTtsClient.generateSecMsGec(1735690000.0) // Next 5-min window
        assertEquals(64, gec1.length)
        assertTrue(gec1.all { it in '0'..'9' || it in 'A'..'F' })
        assertEquals(gec1, gec2)
        assertFalse(gec1 == gec3)

        // Rate formatting
        assertEquals("-15%", EdgeNeuralTtsClient.formatRatePercent(0.85f))
        assertEquals("+0%", EdgeNeuralTtsClient.formatRatePercent(1.0f))
        assertEquals("+15%", EdgeNeuralTtsClient.formatRatePercent(1.15f))

        // SSML XML escaping
        val ssml = EdgeNeuralTtsClient.buildSsmlMessage(
            requestId = "req123",
            voiceName = "en-US-AndrewMultilingualNeural",
            text = "Peace & Mercy <100%> \"RuhZena\" 'Guide'",
            ratePercent = "+0%"
        )
        assertTrue(ssml.contains("Peace &amp; Mercy &lt;100%&gt; &quot;RuhZena&quot; &apos;Guide&apos;"))
        assertTrue(ssml.contains("xml:lang='en-US'"))
        assertTrue(ssml.contains("voice name='en-US-AndrewMultilingualNeural'"))

        // Binary audio frame extraction
        val audioHeader = "X-RequestId:abc\r\nContent-Type:audio/mpeg\r\nPath:audio\r\n".toByteArray(Charsets.UTF_8)
        val fakeMp3 = byteArrayOf(0xFF.toByte(), 0xF3.toByte(), 0x44, 0x00, 0x11, 0x22)
        val validFrame = ByteArrayOutputStream().apply {
            write((audioHeader.size shr 8) and 0xFF)
            write(audioHeader.size and 0xFF)
            write(audioHeader)
            write(fakeMp3)
        }.toByteArray()
        val extracted = EdgeNeuralTtsClient.extractBinaryAudioPayload(validFrame)
        assertNotNull(extracted)
        assertEquals(fakeMp3.toList(), extracted!!.toList())

        // Non-audio binary frame returns null
        val nonAudioHeader = "Path:audio.metadata\r\n".toByteArray(Charsets.UTF_8)
        val nonAudioFrame = ByteArrayOutputStream().apply {
            write((nonAudioHeader.size shr 8) and 0xFF)
            write(nonAudioHeader.size and 0xFF)
            write(nonAudioHeader)
            write(byteArrayOf(1, 2, 3))
        }.toByteArray()
        assertNull(EdgeNeuralTtsClient.extractBinaryAudioPayload(nonAudioFrame))

        // Long multilingual text splits cleanly under MAX_CHUNK_CHARS
        val longText = buildString {
            repeat(12) { idx ->
                append("Sentence $idx: السلام عليكم ورحمة الله وبركاته. ")
                append("Patience brings lasting clarity and inner peace! ")
            }
        }
        val chunks = EdgeNeuralTtsClient.splitIntoNeuralChunks(longText)
        assertTrue(chunks.size >= 2)
        assertTrue(chunks.all { it.isNotBlank() && it.length <= EdgeNeuralTtsClient.MAX_CHUNK_CHARS })
    }

    @Test
    fun `EdgeNeuralTtsClient enforces input validation, offline check, and strict Quran Qari guard`() = runBlocking {
        val onlineClient = EdgeNeuralTtsClient(isOnlineProvider = { true })

        // Quran recitation MUST be prohibited
        val quranResult = onlineClient.synthesize(
            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
            voiceName = "ar-SA-HamedNeural",
            category = SpeechContentCategory.QURAN_RECITATION
        )
        assertTrue(quranResult is OnlineTtsResult.Failure)
        assertEquals(
            OnlineTtsFailureReason.QURAN_RECITATION_PROHIBITED,
            (quranResult as OnlineTtsResult.Failure).reason
        )

        // Empty input rejected
        val emptyResult = onlineClient.synthesize(
            text = "   ",
            voiceName = "en-US-AndrewMultilingualNeural"
        )
        assertTrue(emptyResult is OnlineTtsResult.Failure)
        assertEquals(OnlineTtsFailureReason.EMPTY_INPUT, (emptyResult as OnlineTtsResult.Failure).reason)

        // Overly long direct input rejected
        val tooLongResult = onlineClient.synthesize(
            text = "a".repeat(EdgeNeuralTtsClient.MAX_CHUNK_CHARS + 20),
            voiceName = "en-US-AndrewMultilingualNeural"
        )
        assertTrue(tooLongResult is OnlineTtsResult.Failure)
        assertEquals(OnlineTtsFailureReason.INPUT_TOO_LONG, (tooLongResult as OnlineTtsResult.Failure).reason)

        // Offline device fails fast without network attempt
        val offlineClient = EdgeNeuralTtsClient(isOnlineProvider = { false })
        val offlineResult = offlineClient.synthesize(
            text = "Assalamu Alaikum",
            voiceName = "en-US-AndrewMultilingualNeural"
        )
        assertTrue(offlineResult is OnlineTtsResult.Failure)
        assertEquals(OnlineTtsFailureReason.OFFLINE, (offlineResult as OnlineTtsResult.Failure).reason)
    }

    @Test
    fun `RuhZenaSpeechPlayer separates Online Neural and Offline Built-in TTS and falls back cleanly when offline`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val offlineNeuralClient = EdgeNeuralTtsClient(isOnlineProvider = { false })
        val player = RuhZenaSpeechPlayer(context, onlineNeuralClient = offlineNeuralClient)

        try {
            // 1. Online voice ID and Offline voice ID remain completely independent
            player.selectedOnlineVoiceId = "ar-SA-ZariyahNeural"
            player.selectedKokoroVoiceId = "am_michael"
            assertEquals("ar-SA-ZariyahNeural", player.selectedOnlineVoiceId)
            assertEquals("am_michael", player.selectedKokoroVoiceId)

            // 2. Switching to Offline mode keeps engine strictly OFFLINE_NATIVE (normalizing legacy strings too)
            player.ttsEngineMode = "NATIVE_OFFLINE"
            assertEquals(RuhZenaSpeechPlayer.TTS_ENGINE_OFFLINE_NATIVE, player.ttsEngineMode)
            assertFalse(player.isOnlineNeuralModeEnabled())
            assertEquals(ActiveTtsEngine.OFFLINE_NATIVE, player.activeTtsEngine.value)

            // 3. Switching to Online mode (including legacy SILMA_ONLINE) normalizes to ONLINE_NEURAL
            player.ttsEngineMode = "SILMA_ONLINE"
            assertEquals(RuhZenaSpeechPlayer.TTS_ENGINE_ONLINE_NEURAL, player.ttsEngineMode)
            assertTrue(player.isOnlineNeuralModeEnabled())
            assertEquals(ActiveTtsEngine.ONLINE_NEURAL, player.activeTtsEngine.value)

            // 4. Attempting Online Neural speech while offline automatically falls back to Offline Built-in TTS
            player.toggleSpeakLocalized(
                itemId = "lesson_offline_fallback",
                text = "Seeking beneficial knowledge is an act of worship.",
                isBangla = false
            )
            var waited = 0
            while (player.activeTtsEngine.value != ActiveTtsEngine.ONLINE_FALLBACK_OFFLINE && waited < 40) {
                delay(50L)
                waited++
            }
            assertEquals(ActiveTtsEngine.ONLINE_FALLBACK_OFFLINE, player.activeTtsEngine.value)
            assertNotNull(player.ttsEngineNotice.value)
            assertTrue(player.ttsEngineNotice.value!!.contains("Offline", ignoreCase = true))
        } finally {
            player.release()
        }
    }

    @Test
    fun `QuranAudioController preserves authentic Qari audio and notification bar builds all 4 media controls`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Verify QuranAudioController never toggles offline TTS for Quran playback by default
        val quranController = QuranAudioController(context = context, isOnlineProvider = { false })
        assertFalse(quranController.state.value.isOfflineBuiltInVoice)
        quranController.release()

        // Verify notification bar builds Previous, Pause, Next, Stop and dispatches every action
        val prevCount = AtomicInteger(0)
        val playPauseCount = AtomicInteger(0)
        val nextCount = AtomicInteger(0)
        val stopCount = AtomicInteger(0)

        val control = RuhZenaMediaNotificationManager.ActiveMediaControl(
            source = RuhZenaMediaNotificationManager.AudioSource.QURAN,
            title = "Surah Al-Fatihah • Ayah 1",
            subtitle = "Mishary Rashid Alafasy",
            badge = "Quran",
            isPlaying = true,
            canSkip = true,
            onPlayPause = { playPauseCount.incrementAndGet() },
            onPrev = { prevCount.incrementAndGet() },
            onNext = { nextCount.incrementAndGet() },
            onStop = { stopCount.incrementAndGet() }
        )

        RuhZenaMediaNotificationManager.showOrUpdate(context, control)
        val notification = RuhZenaMediaNotificationManager.buildNotification(context, control)
        val titles = notification.actions?.map { it.title.toString() }.orEmpty()
        assertEquals(listOf("Previous", "Pause", "Next", "Stop"), titles)

        RuhZenaMediaNotificationManager.handleAction(context, NotificationActionReceiver.ACTION_MEDIA_PREV)
        RuhZenaMediaNotificationManager.handleAction(context, NotificationActionReceiver.ACTION_MEDIA_PLAY_PAUSE)
        RuhZenaMediaNotificationManager.handleAction(context, NotificationActionReceiver.ACTION_MEDIA_NEXT)
        RuhZenaMediaNotificationManager.handleAction(context, NotificationActionReceiver.ACTION_MEDIA_STOP)

        assertEquals(1, prevCount.get())
        assertEquals(1, playPauseCount.get())
        assertEquals(1, nextCount.get())
        assertEquals(1, stopCount.get())
    }
}

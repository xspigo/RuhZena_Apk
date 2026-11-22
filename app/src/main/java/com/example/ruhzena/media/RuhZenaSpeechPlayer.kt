package com.example.ruhzena.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.ruhzena.core.ui.stripMarkdownForSpeech
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.InlineDataPart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.security.MessageDigest
import java.util.Locale

private const val SPEECH_TAG = "RuhZenaSpeechPlayer"
private const val NEURAL_TTS_MODEL = "gemini-3.1-flash-tts-preview"
private const val PCM_SAMPLE_RATE = 24_000

/**
 * Natural human-like voice playback engine for RuhZena:
 * 1. Primary: Gemini Expressive Neural TTS (`gemini-3.1-flash-tts-preview` via Firebase AI Logic)
 *    with authentic Arabic Waqf pronunciation (fixes "Allahu Akbaru" -> "Allahu Akbar") and
 *    warm emotional human tone for AI responses, Duas, Tasbih, Stories, and Arabic Learning.
 * 2. Disk Cache: Caches synthesized audio locally so repeat listens are instant & offline-ready.
 * 3. Seamless Offline Fallback: Selects the highest-quality installed Android TTS voice
 *    (`Voice.QUALITY_VERY_HIGH` / `QUALITY_HIGH`) with Waqf-normalized Arabic text.
 */
class RuhZenaSpeechPlayer(context: Context) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cacheDir = File(appContext.cacheDir, "ruhzena_voice_cache").apply { mkdirs() }

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingFallbackSpeak: (() -> Unit)? = null

    private var activePlaybackJob: Job? = null
    private var activeAudioTrack: AudioTrack? = null
    private var activeMediaPlayer: MediaPlayer? = null

    private val _speakingItemId = MutableStateFlow<String?>(null)
    val speakingItemId: StateFlow<String?> = _speakingItemId.asStateFlow()

    private val _loadingItemId = MutableStateFlow<String?>(null)
    val loadingItemId: StateFlow<String?> = _loadingItemId.asStateFlow()

    private fun ensureFallbackTts() {
        if (tts != null) return
        tts = TextToSpeech(appContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {}
                    override fun onDone(utteranceId: String?) {
                        if (_speakingItemId.value == utteranceId) {
                            _speakingItemId.value = null
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (_speakingItemId.value == utteranceId) {
                            _speakingItemId.value = null
                        }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (_speakingItemId.value == utteranceId) {
                            _speakingItemId.value = null
                        }
                    }
                })
                pendingFallbackSpeak?.invoke()
                pendingFallbackSpeak = null
            }
        }
    }

    /**
     * Speaks Arabic text (Alphabet, Duas, Adhkar, Tasbih) using authentic Waqf pausal endings
     * so words like اللهُ أَكْبَرُ are pronounced "Allāhu Akbar" (never "Allahu Akbaru").
     */
    fun toggleSpeakArabic(itemId: String, arabicText: String, fallbackPronunciation: String = "") {
        if (_speakingItemId.value == itemId || _loadingItemId.value == itemId) {
            stop()
            return
        }
        stop()

        val waqfArabic = normalizeArabicWaqfForSpeech(arabicText)
        val prompt = buildString {
            append("Recite the following Arabic clearly, calmly, and reverently like an authentic native Arabic Qari/teacher. ")
            append("Strictly observe Arabic Waqf (pausal) pronunciation: drop final short case vowels at phrase endings ")
            append("(for example pronounce اللهُ أَكْبَرْ as 'Allahu Akbar', NEVER 'Allahu Akbaru'; سُبْحَانَ اللهْ as 'SubhanAllah'). ")
            append("Speak ONLY the Arabic text below with no extra commentary:\n")
            append(waqfArabic)
        }

        startNeuralOrFallback(
            itemId = itemId,
            cacheKey = "ar_$waqfArabic",
            neuralPrompt = prompt,
            fallbackAction = {
                speakWithDeviceTts(
                    itemId = itemId,
                    text = waqfArabic,
                    localeCandidates = listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar")),
                    fallbackEnglish = fallbackPronunciation.ifBlank { waqfArabic },
                    speechRate = 0.84f
                )
            }
        )
    }

    /**
     * Speaks localized Lessons, Stories, Encyclopedia, or Hourly Wisdom with natural expressive cadence.
     * Automatically detects story items (`story_*`) for vivid emotional storytelling delivery and
     * expands Islamic honorifics like (AS), (RA), (SAW), sm., ﷺ cleanly.
     */
    fun toggleSpeakLocalized(itemId: String, text: String, isBangla: Boolean) {
        if (_speakingItemId.value == itemId || _loadingItemId.value == itemId) {
            stop()
            return
        }
        stop()

        val expanded = expandIslamicHonorificsForSpeech(stripMarkdownForSpeech(text), isBangla)
        val cleanText = normalizeArabicWaqfForSpeech(expanded).take(1600)
        if (cleanText.isBlank()) return

        val isStory = itemId.startsWith("story_", ignoreCase = true)
        val langName = if (isBangla) "Bengali (Bangla)" else "English"
        val prompt = if (isStory) {
            buildString {
                append("Narrate this Islamic story aloud in $langName like a deeply warm, expressive, captivating human storyteller. ")
                append("Use genuine emotion, natural breathing pauses, gentle awe at miracles, warmth in dialogue, and calm reverence when saying peace and blessings upon prophets and companions. ")
                append("Never sound robotic or rushed. Read ONLY the story below:\n")
                append(cleanText)
            }
        } else {
            buildString {
                append("Read the following passage aloud in a warm, natural, emotionally expressive human voice in $langName, ")
                append("with natural conversational rhythm, soft emphasis on key lessons, and authentic pronunciation of Arabic phrases. ")
                append("Read ONLY the passage below:\n")
                append(cleanText)
            }
        }

        startNeuralOrFallback(
            itemId = itemId,
            cacheKey = "loc_v2_${if (isStory) "st_" else ""}${if (isBangla) "bn" else "en"}_$cleanText",
            neuralPrompt = prompt,
            fallbackAction = {
                val locales = if (isBangla) {
                    listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("bn"))
                } else {
                    listOf(Locale.US, Locale.UK, Locale.ENGLISH)
                }
                speakWithDeviceTts(
                    itemId = itemId,
                    text = cleanText,
                    localeCandidates = locales,
                    fallbackEnglish = cleanText,
                    speechRate = if (isStory) 0.92f else 0.96f
                )
            }
        )
    }

    /**
     * Speaks a RuhZena AI companion response with warm, expressive, emotionally responsive human delivery.
     */
    fun toggleSpeakAiReply(itemId: String, markdownText: String, isBangla: Boolean) {
        if (_speakingItemId.value == itemId || _loadingItemId.value == itemId) {
            stop()
            return
        }
        stop()

        val expanded = expandIslamicHonorificsForSpeech(stripMarkdownForSpeech(markdownText), isBangla)
        val cleanText = normalizeArabicWaqfForSpeech(expanded).take(1500)
        if (cleanText.isBlank()) return

        val langHint = if (isBangla) "Bengali (Bangla)" else "English"
        val prompt = buildString {
            append("Speak the following reply as a warm, compassionate, genuinely human Islamic companion in $langHint. ")
            append("Use natural emotion, gentle emphasis, conversational pauses, and authentic Waqf pronunciation for any Arabic phrases (e.g., Allahu Akbar, Assalamu Alaikum, Alhamdulillah). ")
            append("Speak ONLY the text below:\n")
            append(cleanText)
        }

        startNeuralOrFallback(
            itemId = itemId,
            cacheKey = "ai_v2_${if (isBangla) "bn" else "en"}_$cleanText",
            neuralPrompt = prompt,
            fallbackAction = {
                val locales = if (isBangla) {
                    listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("bn"))
                } else {
                    listOf(Locale.US, Locale.UK, Locale.ENGLISH)
                }
                speakWithDeviceTts(
                    itemId = itemId,
                    text = cleanText,
                    localeCandidates = locales,
                    fallbackEnglish = cleanText,
                    speechRate = 0.96f
                )
            }
        )
    }

    private fun startNeuralOrFallback(
        itemId: String,
        cacheKey: String,
        neuralPrompt: String,
        fallbackAction: () -> Unit
    ) {
        _loadingItemId.value = itemId
        _speakingItemId.value = itemId
        activePlaybackJob = scope.launch {
            try {
                val cached = readCachedAudio(cacheKey)
                val audioPayload = cached ?: synthesizeGeminiNeuralVoice(neuralPrompt)?.also { payload ->
                    writeCachedAudio(cacheKey, payload)
                }

                if (!isActive) return@launch
                _loadingItemId.value = null

                if (audioPayload != null && audioPayload.bytes.isNotEmpty()) {
                    playAudioBytes(itemId, audioPayload)
                } else {
                    withContext(Dispatchers.Main) {
                        if (_speakingItemId.value == itemId) {
                            fallbackAction()
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.w(SPEECH_TAG, "Neural voice unavailable, switching to high-quality device voice", e)
                _loadingItemId.value = null
                withContext(Dispatchers.Main) {
                    if (_speakingItemId.value == itemId) {
                        fallbackAction()
                    }
                }
            }
        }
    }

    private data class SynthesizedAudio(val bytes: ByteArray, val mimeType: String)

    private suspend fun synthesizeGeminiNeuralVoice(prompt: String): SynthesizedAudio? =
        withTimeoutOrNull(22_000L) {
            val backends = listOf(
                { Firebase.ai.generativeModel(
                    modelName = NEURAL_TTS_MODEL,
                    generationConfig = generationConfig {
                        responseModalities = listOf(ResponseModality.AUDIO)
                    }
                ) },
                { Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
                    modelName = NEURAL_TTS_MODEL,
                    generationConfig = generationConfig {
                        responseModalities = listOf(ResponseModality.AUDIO)
                    }
                ) }
            )
            for (provider in backends) {
                try {
                    val model = provider()
                    val response = model.generateContent(prompt)
                    val parts = response.candidates.firstOrNull()?.content?.parts.orEmpty()
                    val audioPart = parts.filterIsInstance<InlineDataPart>().firstOrNull {
                        it.mimeType.startsWith("audio/", ignoreCase = true) || it.inlineData.isNotEmpty()
                    }
                    if (audioPart != null && audioPart.inlineData.isNotEmpty()) {
                        return@withTimeoutOrNull SynthesizedAudio(audioPart.inlineData, audioPart.mimeType)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.d(SPEECH_TAG, "Gemini TTS attempt skipped: ${e.message}")
                }
            }
            null
        }

    private suspend fun playAudioBytes(itemId: String, payload: SynthesizedAudio) {
        val mime = payload.mimeType.lowercase(Locale.US)
        val isRawPcm = mime.contains("pcm") || mime.contains("l16") ||
            (!mime.contains("wav") && !mime.contains("mp3") && !mime.contains("mpeg") && !mime.contains("ogg"))

        if (isRawPcm) {
            val sampleRate = Regex("rate=(\\d+)").find(mime)?.groupValues?.getOrNull(1)?.toIntOrNull()
                ?: PCM_SAMPLE_RATE
            playPcm16(itemId, payload.bytes, sampleRate)
        } else {
            val ext = when {
                mime.contains("mp3") || mime.contains("mpeg") -> "mp3"
                mime.contains("ogg") -> "ogg"
                else -> "wav"
            }
            val tempFile = File(cacheDir, "play_tmp.$ext")
            tempFile.writeBytes(payload.bytes)
            playEncodedFile(itemId, tempFile)
        }
    }

    private suspend fun playPcm16(itemId: String, pcmBytes: ByteArray, sampleRate: Int) =
        withContext(Dispatchers.IO) {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)

            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            activeAudioTrack = track
            try {
                track.play()
                var offset = 0
                val chunk = 4096
                while (offset < pcmBytes.size && isActive && _speakingItemId.value == itemId) {
                    val toWrite = minOf(chunk, pcmBytes.size - offset)
                    val written = track.write(pcmBytes, offset, toWrite)
                    if (written <= 0) break
                    offset += written
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
                if (activeAudioTrack === track) activeAudioTrack = null
                if (_speakingItemId.value == itemId) _speakingItemId.value = null
            }
        }

    private suspend fun playEncodedFile(itemId: String, file: File) = withContext(Dispatchers.Main) {
        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    runCatching { it.release() }
                    if (activeMediaPlayer === it) activeMediaPlayer = null
                    if (_speakingItemId.value == itemId) _speakingItemId.value = null
                }
                setOnErrorListener { player, _, _ ->
                    runCatching { player.release() }
                    if (activeMediaPlayer === player) activeMediaPlayer = null
                    if (_speakingItemId.value == itemId) _speakingItemId.value = null
                    true
                }
                prepare()
                start()
            }
            activeMediaPlayer = mp
        }.onFailure {
            if (_speakingItemId.value == itemId) _speakingItemId.value = null
        }
    }

    private fun speakWithDeviceTts(
        itemId: String,
        text: String,
        localeCandidates: List<Locale>,
        fallbackEnglish: String,
        speechRate: Float
    ) {
        ensureFallbackTts()
        val action = {
            val engine = tts
            if (engine != null) {
                var selectedLocale: Locale? = null
                for (loc in localeCandidates) {
                    val avail = engine.isLanguageAvailable(loc)
                    if (avail >= TextToSpeech.LANG_AVAILABLE) {
                        selectedLocale = loc
                        engine.language = loc
                        break
                    }
                }
                // Upgrade to highest-quality installed neural/natural voice for that language
                if (selectedLocale != null) {
                    selectBestVoiceForLocale(engine, selectedLocale)
                }
                val finalSpoken = if (selectedLocale != null) text else {
                    engine.language = Locale.US
                    selectBestVoiceForLocale(engine, Locale.US)
                    fallbackEnglish
                }
                engine.setSpeechRate(speechRate)
                engine.setPitch(0.98f)
                val params = Bundle().apply {
                    putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, itemId)
                }
                _speakingItemId.value = itemId
                engine.speak(finalSpoken, TextToSpeech.QUEUE_FLUSH, params, itemId)
            }
        }
        if (ttsReady) {
            action()
        } else {
            pendingFallbackSpeak = action
        }
    }

    private fun selectBestVoiceForLocale(engine: TextToSpeech, locale: Locale) {
        runCatching {
            val matchingVoices = engine.voices
                ?.filter { it.locale.language.equals(locale.language, ignoreCase = true) }
                .orEmpty()
            val best = matchingVoices.maxByOrNull { voice ->
                var score = voice.quality
                val n = voice.name.lowercase(Locale.US)
                if (voice.locale.country.equals(locale.country, ignoreCase = true)) score += 60
                if (voice.quality >= Voice.QUALITY_VERY_HIGH) score += 160
                else if (voice.quality >= Voice.QUALITY_HIGH) score += 100
                if (n.contains("neural") || n.contains("wavenet") || n.contains("studio") || n.contains("journey")) {
                    score += 180
                }
                if (n.contains("network") || n.contains("sfg") || n.contains("tpd") || n.contains("iob")) {
                    score += 45
                }
                if (!voice.isNetworkConnectionRequired) score += 15
                score
            }
            if (best != null) {
                engine.voice = best
            }
        }
    }

    private fun cacheFileFor(key: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(key.toByteArray())
            .take(16)
            .joinToString("") { "%02x".format(it) }
        return File(cacheDir, "v1_$digest.bin")
    }

    private fun readCachedAudio(key: String): SynthesizedAudio? = runCatching {
        val meta = File(cacheDir, "${cacheFileFor(key).name}.mime")
        val data = cacheFileFor(key)
        if (data.exists() && data.length() > 256 && meta.exists()) {
            SynthesizedAudio(data.readBytes(), meta.readText().trim())
        } else null
    }.getOrNull()

    private fun writeCachedAudio(key: String, payload: SynthesizedAudio) {
        runCatching {
            val data = cacheFileFor(key)
            val meta = File(cacheDir, "${data.name}.mime")
            data.writeBytes(payload.bytes)
            meta.writeText(payload.mimeType)
        }
    }

    fun stop() {
        activePlaybackJob?.cancel()
        activePlaybackJob = null
        _loadingItemId.value = null
        runCatching {
            activeAudioTrack?.pause()
            activeAudioTrack?.flush()
            activeAudioTrack?.stop()
            activeAudioTrack?.release()
        }
        activeAudioTrack = null
        runCatching {
            activeMediaPlayer?.stop()
            activeMediaPlayer?.release()
        }
        activeMediaPlayer = null
        runCatching { tts?.stop() }
        _speakingItemId.value = null
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        tts = null
        ttsReady = false
    }

    companion object {
        /**
         * Expands abbreviated Islamic honorifics so both neural and device voices pronounce them
         * reverently and naturally instead of spelling out letters ("A S", "R A", "s m").
         */
        fun expandIslamicHonorificsForSpeech(input: String, isBangla: Boolean): String {
            if (input.isBlank()) return input
            val saw = if (isBangla) "সাল্লাল্লাহু আলাইহি ওয়া সাল্লাম" else "Sallallahu Alayhi Wasallam"
            val aS = if (isBangla) "আলাইহিস সালাম" else "Alayhis Salam"
            val rA = if (isBangla) "রাদিয়াল্লাহু আনহু" else "Radiyallahu Anhu"
            val swt = if (isBangla) "সুবহানাহু ওয়া তাআলা" else "Subhanahu wa Ta'ala"
            val rh = if (isBangla) "রাহিমাহুল্লাহ" else "Rahimahullah"

            return input
                .replace("(ﷺ)", " $saw ")
                .replace("ﷺ", " $saw ")
                .replace(Regex("\\(\\s*(?:SAW|S\\.A\\.W\\.?|PBUH|P\\.B\\.U\\.H\\.?|sm\\.?|সা\\.?|সাল্লাল্লাহু)\\s*\\)", RegexOption.IGNORE_CASE), " $saw ")
                .replace(Regex("\\b(?:S\\.A\\.W\\.|P\\.B\\.U\\.H\\.|sm\\.)(?=\\s|[.,;:!?]|$)", RegexOption.IGNORE_CASE), " $saw ")
                .replace(Regex("\\(\\s*(?:AS|A\\.S\\.?|আ\\.?|আলাইহিস সালাম)\\s*\\)", RegexOption.IGNORE_CASE), " $aS ")
                .replace(Regex("\\bA\\.S\\.(?=\\s|[.,;:!?]|$)", RegexOption.IGNORE_CASE), " $aS ")
                .replace(Regex("\\(\\s*(?:RA|R\\.A\\.?|রা\\.?|রাদিয়াল্লাহু)\\s*\\)", RegexOption.IGNORE_CASE), " $rA ")
                .replace(Regex("\\bR\\.A\\.(?=\\s|[.,;:!?]|$)", RegexOption.IGNORE_CASE), " $rA ")
                .replace(Regex("\\(\\s*(?:SWT|S\\.W\\.T\\.?)\\s*\\)", RegexOption.IGNORE_CASE), " $swt ")
                .replace(Regex("\\(\\s*(?:RH|R\\.H\\.?|রহ\\.?)\\s*\\)", RegexOption.IGNORE_CASE), " $rh ")
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        /**
         * Normalizes Arabic text for authentic Waqf (pausal) pronunciation in speech synthesis:
         *  - Converts phrase-final short case vowels (damma ُ, kasra ِ, fatha َ, tanwin ً ٍ ٌ)
         *    into sukun (ْ) so TTS says "Allāhu Akbar" instead of "Allāhu Akbaru",
         *    "Subḥānallāh" instead of "Subḥānallāhi", and "Alḥamdulillāh" instead of "Alḥamdulillāhi".
         */
        fun normalizeArabicWaqfForSpeech(input: String): String {
            if (input.isBlank()) return input
            // 1. Handle iconic standalone dhikr endings explicitly for crystal-clear Waqf
            var s = input
                .replace("اللَّهُ أَكْبَرُ", "اللَّهُ أَكْبَرْ")
                .replace("اللهُ أَكْبَرُ", "اللهُ أَكْبَرْ")
                .replace("أَكْبَرُ", "أَكْبَرْ")
                .replace("سُبْحَانَ اللَّهِ", "سُبْحَانَ اللَّهْ")
                .replace("سُبْحَانَ اللهِ", "سُبْحَانَ اللهْ")
                .replace("الْحَمْدُ لِلَّهِ", "الْحَمْدُ لِلَّهْ")
                .replace("الْحَمْدُ للهِ", "الْحَمْدُ للهْ")
                .replace("أَسْتَغْفِرُ اللَّهَ", "أَسْتَغْفِرُ اللَّهْ")
                .replace("أَسْتَغْفِرُ اللهَ", "أَسْتَغْفِرُ اللهْ")
                .replace("لَا إِلَهَ إِلَّا اللَّهُ", "لَا إِلَهَ إِلَّا اللَّهْ")
                .replace("لَا إِلٰهَ إِلَّا اللهُ", "لَا إِلٰهَ إِلَّا اللهْ")
                .replace("وَبِحَمْدِهِ", "وَبِحَمْدِهْ")
                .replace("الْعَظِيمِ", "الْعَظِيمْ")
                .replace("الْعَظِيمَ", "الْعَظِيمْ")

            // 2. General Arabic Waqf rule: strip trailing short case harakat at clause/sentence ends
            // Arabic vowels: Fathatan \u064B, Dammatan \u064C, Kasratan \u064D, Fatha \u064E, Damma \u064F, Kasra \u0650
            s = s.replace(Regex("([\u0621-\u064A\u0671])[\u064B-\u0650]+(?=\\s*([.,،؛:!؟\\n]|$))"), "$1\u0652")
            return s
        }
    }
}

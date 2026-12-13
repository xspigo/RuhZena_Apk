package com.example.ruhzena.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log
import com.example.ruhzena.core.ui.stripMarkdownForSpeech
import com.example.ruhzena.media.kokoro.KokoroModelManager
import com.example.ruhzena.media.kokoro.KokoroTextPreprocessor
import com.example.ruhzena.media.kokoro.KokoroTtsEngine
import com.example.ruhzena.media.kokoro.KokoroVoiceCatalog
import com.example.ruhzena.media.kokoro.KokoroVoiceGender
import com.example.ruhzena.media.kokoro.KokoroVoiceOption
import com.example.ruhzena.media.neural.EdgeNeuralTtsClient
import com.example.ruhzena.media.neural.OnlineNeuralVoiceCatalog
import com.example.ruhzena.media.neural.OnlineTtsResult
import com.example.ruhzena.media.neural.SpeechContentCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.security.MessageDigest
import java.util.Locale
import java.util.concurrent.TimeUnit

private const val SPEECH_TAG = "RuhZenaSpeechPlayer"
private const val PCM_SAMPLE_RATE = 24_000

/**
 * Mandatory Instant Inbuilt Offline TTS Engine for RuhZena (Non-Arabic Speech, Explanations, AI Replies & Lessons):
 * 1. Zero-Delay Instant Start (<100ms): Pre-warms Android's local offline TTS engine on app start,
 *    strictly selects offline local voices (never cloud network voices that cause 4-5s latency),
 *    and caches applied locale/voice so consecutive chunks never reload the synthesizer.
 * 2. 100% Offline & Mandatory: Zero Gemini AI cloud voice calls, zero downloads required.
 * 3. Automatic Background Notification Bar Controls: Publishes live Pause / Resume / Stop controls.
 */
enum class ActiveTtsEngine {
    ONLINE_NEURAL,
    OFFLINE_NATIVE,
    ONLINE_FALLBACK_OFFLINE
}

class RuhZenaSpeechPlayer(
    context: Context,
    private val onlineNeuralClient: EdgeNeuralTtsClient = EdgeNeuralTtsClient(
        isOnlineProvider = { WorkoutVideoOfflineManager.isDeviceOnline(context.applicationContext) }
    )
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val cacheDir = File(appContext.cacheDir, "ruhzena_voice_cache").apply { mkdirs() }
    private val studioArabicClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(1500, TimeUnit.MILLISECONDS)
            .readTimeout(2000, TimeUnit.MILLISECONDS)
            .followRedirects(true)
            .build()
    }

    private val audioManager: AudioManager? by lazy {
        appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }
    private var audioFocusRequest: AudioFocusRequest? = null

    private var tts: TextToSpeech? = null
    @Volatile
    private var ttsReady = false
    private var pendingFallbackSpeak: (() -> Unit)? = null
    @Volatile
    private var lastAppliedLocaleTag: String? = null
    @Volatile
    private var lastAppliedVoiceName: String? = null

    // Dedicated Arabic pedagogical TTS engine so switching between English explanations
    // and Arabic vocabulary/letters in Learn Studio NEVER unloads/reloads language packs (0ms delay)
    private var arabicTts: TextToSpeech? = null
    @Volatile
    private var arabicTtsReady = false
    @Volatile
    private var lastAppliedArabicLocaleTag: String? = null
    @Volatile
    private var lastAppliedArabicVoiceName: String? = null

    private var activePlaybackJob: Job? = null
    @Volatile
    private var activeAudioTrack: AudioTrack? = null
    @Volatile
    private var activeMediaPlayer: MediaPlayer? = null

    @Volatile
    private var currentTitle: String = "RuhZena Voice"
    @Volatile
    private var currentSubtitle: String = "Voice Reader"
    @Volatile
    private var currentBadge: String = "Voice Reader"

    private val _speakingItemId = MutableStateFlow<String?>(null)
    val speakingItemId: StateFlow<String?> = _speakingItemId.asStateFlow()

    private val _loadingItemId = MutableStateFlow<String?>(null)
    val loadingItemId: StateFlow<String?> = _loadingItemId.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _activeTtsEngine = MutableStateFlow(ActiveTtsEngine.ONLINE_NEURAL)
    val activeTtsEngine: StateFlow<ActiveTtsEngine> = _activeTtsEngine.asStateFlow()

    private val _ttsEngineNotice = MutableStateFlow<String?>(null)
    val ttsEngineNotice: StateFlow<String?> = _ttsEngineNotice.asStateFlow()

    val kokoroModelManager: KokoroModelManager = KokoroModelManager(appContext) {
        kokoroEngine.release()
    }
    private val kokoroEngine: KokoroTtsEngine = KokoroTtsEngine(kokoroModelManager)

    @Volatile
    var preferredVoiceStyle: String = "WARM_HUMAN"

    @Volatile
    var selectedKokoroVoiceId: String = KokoroVoiceCatalog.AUTO_VOICE_ID

    @Volatile
    var selectedOnlineVoiceId: String = OnlineNeuralVoiceCatalog.AUTO_VOICE_ID

    @Volatile
    var userProfileGender: String = ""

    @Volatile
    var speechSpeedMultiplier: Float = 1.0f

    @Volatile
    var ttsEngineMode: String = TTS_ENGINE_ONLINE_NEURAL
        set(value) {
            val normalized = if (
                value.equals(TTS_ENGINE_OFFLINE_NATIVE, ignoreCase = true) ||
                value.equals("NATIVE_OFFLINE", ignoreCase = true)
            ) {
                TTS_ENGINE_OFFLINE_NATIVE
            } else {
                TTS_ENGINE_ONLINE_NEURAL
            }
            field = normalized
            if (normalized == TTS_ENGINE_OFFLINE_NATIVE) {
                _activeTtsEngine.value = ActiveTtsEngine.OFFLINE_NATIVE
                _ttsEngineNotice.value = null
            } else if (_speakingItemId.value == null) {
                _activeTtsEngine.value = ActiveTtsEngine.ONLINE_NEURAL
                _ttsEngineNotice.value = null
            }
        }

    fun isOnlineNeuralModeEnabled(): Boolean =
        ttsEngineMode.equals(TTS_ENGINE_ONLINE_NEURAL, ignoreCase = true)

    fun effectiveKokoroVoice(): KokoroVoiceOption =
        KokoroVoiceCatalog.resolveEffectiveVoice(
            selectedVoiceId = selectedKokoroVoiceId,
            characterGender = userProfileGender,
            legacySpeechVoiceStyle = preferredVoiceStyle
        )

    private data class VoiceAcousticProfile(
        val pitch: Float,
        val rateFactor: Float,
        val preferredCountry: String
    )

    val kokoroEngineError: StateFlow<String?> get() = kokoroEngine.lastEngineError

    private fun acousticProfileFor(voice: KokoroVoiceOption): VoiceAcousticProfile {
        val country = if (voice.accent.equals("UK", ignoreCase = true)) "GB" else "US"
        // Keep Android TTS fallback pitch tightly inside the natural human range (0.97f..1.03f)
        // so fallback speech NEVER sounds robotic or chipmunk/metallic while Kokoro-82M installs!
        return when (voice.id.lowercase(Locale.US)) {
            "af_heart" -> VoiceAcousticProfile(1.01f, 0.98f, country)
            "af_bella" -> VoiceAcousticProfile(1.02f, 0.96f, country)
            "af_sarah" -> VoiceAcousticProfile(1.00f, 0.96f, country)
            "af_nicole" -> VoiceAcousticProfile(1.02f, 0.95f, country)
            "af_nova" -> VoiceAcousticProfile(1.03f, 1.01f, country)
            "af_sky" -> VoiceAcousticProfile(1.03f, 0.99f, country)
            "af_alloy" -> VoiceAcousticProfile(1.00f, 1.01f, country)
            "af_aoede" -> VoiceAcousticProfile(1.01f, 0.96f, country)
            "af_jessica" -> VoiceAcousticProfile(1.01f, 1.00f, country)
            "af_kore" -> VoiceAcousticProfile(0.99f, 0.97f, country)
            "af_river" -> VoiceAcousticProfile(0.98f, 0.96f, country)
            "bf_emma" -> VoiceAcousticProfile(1.00f, 0.97f, country)
            "bf_isabella" -> VoiceAcousticProfile(1.01f, 0.97f, country)
            "bf_alice" -> VoiceAcousticProfile(1.02f, 0.99f, country)
            "bf_lily" -> VoiceAcousticProfile(1.02f, 0.96f, country)
            "am_michael" -> VoiceAcousticProfile(0.98f, 0.98f, country)
            "am_adam" -> VoiceAcousticProfile(0.97f, 0.95f, country)
            "am_echo" -> VoiceAcousticProfile(0.98f, 0.98f, country)
            "am_eric" -> VoiceAcousticProfile(0.99f, 0.99f, country)
            "am_fenrir" -> VoiceAcousticProfile(0.97f, 0.96f, country)
            "am_liam" -> VoiceAcousticProfile(1.00f, 1.01f, country)
            "am_onyx" -> VoiceAcousticProfile(0.97f, 0.95f, country)
            "am_puck" -> VoiceAcousticProfile(1.00f, 1.02f, country)
            "bm_george" -> VoiceAcousticProfile(0.97f, 0.96f, country)
            "bm_lewis" -> VoiceAcousticProfile(0.98f, 0.96f, country)
            "bm_daniel" -> VoiceAcousticProfile(0.99f, 0.98f, country)
            "bm_fable" -> VoiceAcousticProfile(0.98f, 0.97f, country)
            else -> VoiceAcousticProfile(
                pitch = if (voice.gender == KokoroVoiceGender.FEMALE) 1.01f else 0.98f,
                rateFactor = 0.98f,
                preferredCountry = country
            )
        }
    }

    private fun mediaSpeechAudioAttributes(): AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private fun requestPlaybackAudioFocus() {
        runCatching {
            val am = audioManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val attrs = mediaSpeechAudioAttributes()
                val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                    .setAudioAttributes(attrs)
                    .setAcceptsDelayedFocusGain(false)
                    .build()
                audioFocusRequest = req
                am.requestAudioFocus(req)
            } else {
                @Suppress("DEPRECATION")
                am.requestAudioFocus(null, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            }
        }
    }

    private fun abandonPlaybackAudioFocus() {
        runCatching {
            val am = audioManager ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                audioFocusRequest?.let { am.abandonAudioFocusRequest(it) }
                audioFocusRequest = null
            } else {
                @Suppress("DEPRECATION")
                am.abandonAudioFocus(null)
            }
        }
    }

    // Locked voice cache keyed by "${lang}_${country}_${voiceId}" so switching voices changes timbre cleanly
    private val lockedLocalVoices = java.util.concurrent.ConcurrentHashMap<String, Voice>()
    // Session blacklist for any device TTS voice that stalls (>1.8s without onStart)
    private val stalledVoiceNames = java.util.Collections.synchronizedSet(HashSet<String>())
    // Cached snapshot of engine.voices loaded ONCE off the Main thread (eliminates slow Binder IPC)
    @Volatile
    private var cachedMainVoices: List<Voice>? = null
    @Volatile
    private var cachedArabicVoices: List<Voice>? = null

    init {
        // Silently pre-warm primary TTS engine off the UI thread so the VERY FIRST tap starts in <120ms!
        scope.launch(Dispatchers.IO) {
            runCatching { ensureFallbackTts() }
        }
    }

    /**
     * One-time cleanup of any legacy slow Kokoro-82M ONNX files and cached audio from older versions
     * so storage is freed and the freshly rebuilt instant TTS engine starts clean.
     */
    fun purgeStaleKokoroCacheOnce() {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val prefs = appContext.getSharedPreferences("ruhzena_voice_engine_prefs", Context.MODE_PRIVATE)
                if (prefs.getBoolean("kokoro_purged_v2", false)) return@launch
                kokoroEngine.release()
                kokoroModelManager.uninstallModel()
                cacheDir.listFiles()?.forEach { file ->
                    if (file.name.startsWith("v3_") || file.name.startsWith("kokoro_")) {
                        runCatching { file.delete() }
                    }
                }
                prefs.edit().putBoolean("kokoro_purged_v2", true).apply()
            }
        }
    }

    /**
     * Triggers a silent 1-character offline `synthesizeToFile` right after TTS initialization.
     * Android/Google TTS lazily loads its neural voice model (~30MB) on the FIRST synthesis call;
     * warming it silently into a scratch file at app startup eliminates the 5-6s first-tap stall!
     */
    private fun warmUpTtsEngineSilently(engine: TextToSpeech, tag: String, sample: String) {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val warmupFile = File(cacheDir, "tts_warmup_$tag.wav")
                val params = Bundle().apply {
                    putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "warmup_$tag")
                }
                engine.synthesizeToFile(sample, params, warmupFile, "warmup_$tag")
            }
        }
    }

    private fun ensureFallbackTts() {
        if (tts != null) return
        tts = TextToSpeech(appContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
            if (ttsReady) {
                scope.launch(Dispatchers.IO) {
                    runCatching {
                        val engine = tts ?: return@runCatching
                        engine.setAudioAttributes(mediaSpeechAudioAttributes())
                        // Snapshot installed voices once on background thread (never on UI thread)
                        cachedMainVoices = runCatching { engine.voices?.toList() }.getOrNull()
                        val defaultVoice = effectiveKokoroVoice()
                        val defaultLocale = if (defaultVoice.accent.equals("UK", ignoreCase = true)) Locale.UK else Locale.US
                        applyVoiceAndLocaleIfNeeded(engine, listOf(defaultLocale, Locale.ENGLISH), defaultVoice, isArabicEngine = false)
                        warmUpTtsEngineSilently(engine, "main", "a")
                    }
                    pendingFallbackSpeak?.invoke()
                    pendingFallbackSpeak = null
                }
            } else {
                Log.w(SPEECH_TAG, "Primary Android TTS init failed with status=$status")
                tts = null
            }
        }
    }

    private fun ensureArabicTts() {
        if (arabicTts != null) return
        arabicTts = TextToSpeech(appContext) { status ->
            arabicTtsReady = (status == TextToSpeech.SUCCESS)
            if (arabicTtsReady) {
                scope.launch(Dispatchers.IO) {
                    runCatching {
                        val engine = arabicTts ?: return@runCatching
                        engine.setAudioAttributes(mediaSpeechAudioAttributes())
                        cachedArabicVoices = runCatching { engine.voices?.toList() }.getOrNull()
                        val defaultVoice = effectiveKokoroVoice()
                        applyVoiceAndLocaleIfNeeded(
                            engine,
                            listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar")),
                            defaultVoice,
                            isArabicEngine = true
                        )
                        warmUpTtsEngineSilently(engine, "ar", "ب")
                    }
                }
            } else {
                arabicTts = null
            }
        }
    }

    private fun isFemaleVoiceLocked(): Boolean =
        effectiveKokoroVoice().gender == KokoroVoiceGender.FEMALE

    private fun voicePersonaDescriptor(): String = when (preferredVoiceStyle.uppercase(Locale.US)) {
        "GENTLE_FEMALE" ->
            "STRICT FIXED SPEAKER IDENTITY: Always use the EXACT SAME single adult human FEMALE voice (warm gentle alto narrator, studio-close microphone, natural soft breathing, authentic human phrasing, zero robotic sound). NEVER switch to a male voice under any circumstance"
        "CALM_SCHOLAR" ->
            "STRICT FIXED SPEAKER IDENTITY: Always use the EXACT SAME single mature adult human MALE voice (deep calm resonant baritone scholar, quiet studio microphone, natural human breath cadence, unhurried clarity, zero robotic sound). NEVER switch to a female voice under any circumstance"
        else ->
            "STRICT FIXED SPEAKER IDENTITY: Always use the EXACT SAME single adult human MALE voice (warm friendly resonant baritone, intimate studio microphone, authentic human breathing and melody, zero synthetic or robotic tone). NEVER switch to a female voice under any circumstance"
    }

    /**
     * Speaks Arabic text (custom Tasbih, Alphabet, Dictionary, Sentences, Duas, Lessons).
     * For normal-speed phrases (<=240 chars), uses cached studio-clear Arabic MP3 (fetched once
     * while online & kept offline permanently) with instant clean offline Arabic TTS fallback (pitch = 1.0f).
     */
    fun toggleSpeakArabic(
        itemId: String,
        arabicText: String,
        fallbackPronunciation: String = "",
        slow: Boolean = false
    ) {
        if (_speakingItemId.value == itemId || _loadingItemId.value == itemId) {
            stop()
            return
        }
        stop()

        val waqfArabic = normalizeArabicWaqfForSpeech(arabicText)
        if (waqfArabic.isBlank()) return

        currentTitle = fallbackPronunciation.take(44).ifBlank { "Arabic Recitation" }
        currentSubtitle = if (slow) "Slow Arabic • Offline" else "Clear Arabic Pronunciation"
        currentBadge = "Arabic Audio"

        val baseRate = if (slow) 0.58f else 0.88f
        if (!slow && isOnlineNeuralModeEnabled()) {
            speakWithOnlineNeuralOrOfflineFallback(
                itemId = itemId,
                text = waqfArabic,
                languageHint = "ar",
                category = SpeechContentCategory.GENERAL,
                fallbackLocales = listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar")),
                fallbackEnglish = fallbackPronunciation.ifBlank { waqfArabic },
                baseSpeechRate = baseRate,
                isBanglaFallback = false,
                voiceOverride = effectiveKokoroVoice()
            )
            return
        }
        if (!slow && waqfArabic.length <= 240) {
            _loadingItemId.value = itemId
            _speakingItemId.value = itemId
            _isPaused.value = false
            publishSpeechNotification(isPlaying = true)
            activePlaybackJob = scope.launch {
                try {
                    requestPlaybackAudioFocus()
                    // Fast path: check disk cache immediately (0ms), or allow max 900ms network lookup
                    // so Arabic playback NEVER stalls waiting on translate_tts timeouts!
                    val studioMp3 = peekCachedStudioArabicMp3(waqfArabic)
                        ?: withTimeoutOrNull(900L) { resolveOrCacheStudioArabicMp3(waqfArabic) }
                    if (studioMp3 != null && _speakingItemId.value == itemId) {
                        _loadingItemId.value = null
                        val played = playEncodedFileSuspending(itemId, studioMp3)
                        if (played || _speakingItemId.value != itemId) return@launch
                    } else {
                        // Prefetch studio MP3 silently in background for instant playback next time
                        scope.launch(Dispatchers.IO) { runCatching { resolveOrCacheStudioArabicMp3(waqfArabic) } }
                    }
                    if (_speakingItemId.value == itemId) {
                        runChunkedDeviceTtsLoop(
                            itemId = itemId,
                            text = waqfArabic,
                            localeCandidates = listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar")),
                            fallbackEnglish = fallbackPronunciation.ifBlank { waqfArabic },
                            baseSpeechRate = baseRate
                        )
                    }
                } catch (ce: CancellationException) {
                    throw ce
                } catch (e: Throwable) {
                    Log.w(SPEECH_TAG, "Arabic speech ended early", e)
                } finally {
                    _loadingItemId.value = null
                    abandonPlaybackAudioFocus()
                    if (_speakingItemId.value == itemId) {
                        _speakingItemId.value = null
                        _isPaused.value = false
                        RuhZenaMediaNotificationManager.dismiss(
                            appContext,
                            RuhZenaMediaNotificationManager.AudioSource.SPEECH
                        )
                    }
                }
            }
            return
        }

        speakChunkedDeviceTts(
            itemId = itemId,
            text = waqfArabic,
            localeCandidates = listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar")),
            fallbackEnglish = fallbackPronunciation.ifBlank { waqfArabic },
            baseSpeechRate = baseRate
        )
    }

    /**
     * Public 100% offline suspending Arabic Ayah/Dua recitation helper driven by QuranAudioController.
     * Supports pause polling, live speed multiplier, authentic Waqf pausal endings, and instant cancellation.
     */
    suspend fun speakArabicAyahSuspending(
        arabicText: String,
        fallbackPronunciation: String = "",
        speechRate: Float = 0.86f,
        isPausedProvider: () -> Boolean,
        isActiveSessionProvider: () -> Boolean
    ): Boolean {
        val waqfArabic = normalizeArabicWaqfForSpeech(arabicText).trim()
        if (waqfArabic.isBlank() || !isActiveSessionProvider()) return false

        val chunks = splitIntoLowLatencyChunks(waqfArabic, firstChunkMax = 140, nextChunkMax = 240)
        val arabicLocales = listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar"))
        var spokeAny = false

        requestPlaybackAudioFocus()
        try {
            var idx = 0
            while (idx < chunks.size && isActiveSessionProvider()) {
                while (isPausedProvider() && isActiveSessionProvider()) {
                    delay(70L)
                }
                if (!isActiveSessionProvider()) break

                val chunk = chunks[idx]
                val ok = speakExternallyManagedTtsSuspending(
                    text = chunk,
                    localeCandidates = arabicLocales,
                    speechRate = speechRate,
                    isActiveSessionProvider = isActiveSessionProvider
                )
                if (isPausedProvider() && isActiveSessionProvider()) {
                    // Paused mid-chunk — retry this chunk on resume
                    continue
                }
                if (ok) {
                    spokeAny = true
                } else if (idx == 0 && fallbackPronunciation.isNotBlank()) {
                    // Fallback to transliteration if device has no Arabic TTS language pack installed
                    val trOk = speakExternallyManagedTtsSuspending(
                        text = fallbackPronunciation.take(300),
                        localeCandidates = listOf(Locale.US, Locale.UK, Locale.ENGLISH),
                        speechRate = speechRate.coerceAtLeast(0.85f),
                        isActiveSessionProvider = isActiveSessionProvider
                    )
                    if (trOk) spokeAny = true
                    break
                }
                idx++
            }
        } finally {
            if (!isActiveSessionProvider()) {
                runCatching { tts?.stop() }
                abandonPlaybackAudioFocus()
            }
        }
        return spokeAny
    }

    /**
     * Interrupts any active local TTS utterance immediately.
     */
    fun interruptLocalTtsEngine() {
        runCatching { tts?.stop() }
        runCatching { arabicTts?.stop() }
    }

    private suspend fun speakExternallyManagedTtsSuspending(
        text: String,
        localeCandidates: List<Locale>,
        speechRate: Float,
        isActiveSessionProvider: () -> Boolean
    ): Boolean {
        if (text.isBlank() || !isActiveSessionProvider()) return false
        val doneSignal = kotlinx.coroutines.CompletableDeferred<Boolean>()
        val uttId = "quran_offline_${System.nanoTime()}"
        val activeVoice = effectiveKokoroVoice()
        val profile = acousticProfileFor(activeVoice)

        val wantArabicEngine = localeCandidates.firstOrNull()?.language.equals("ar", ignoreCase = true)
        withContext(Dispatchers.Main) {
            if (wantArabicEngine) ensureArabicTts() else ensureFallbackTts()
            var waitAttempts = 0
            while (!(if (wantArabicEngine) arabicTtsReady else ttsReady) && waitAttempts < 40 && isActiveSessionProvider()) {
                delay(50L)
                waitAttempts++
            }
            val engine = if (wantArabicEngine) arabicTts else tts
            val ready = if (wantArabicEngine) arabicTtsReady else ttsReady
            if (!ready || engine == null || !isActiveSessionProvider()) {
                doneSignal.complete(false)
                return@withContext
            }

            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {}
                override fun onDone(utteranceId: String?) {
                    if (utteranceId == uttId) doneSignal.complete(true)
                }
                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId == uttId) doneSignal.complete(false)
                }
                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (utteranceId == uttId) doneSignal.complete(false)
                }
                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    if (utteranceId == uttId) doneSignal.complete(false)
                }
            })

            val applied = applyVoiceAndLocaleIfNeeded(engine, localeCandidates, activeVoice, isArabicEngine = wantArabicEngine)
            if (!applied) {
                doneSignal.complete(false)
                return@withContext
            }
            val effectivePitch = if (wantArabicEngine) 1.0f else profile.pitch.coerceIn(0.96f, 1.04f)
            engine.setSpeechRate((speechRate * if (wantArabicEngine) 1.0f else profile.rateFactor).coerceIn(0.55f, 1.65f))
            engine.setPitch(effectivePitch)

            val params = Bundle().apply {
                putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, uttId)
                putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
            }
            val res = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, uttId)
            if (res != TextToSpeech.SUCCESS) {
                doneSignal.complete(false)
            }
        }
        return withTimeoutOrNull(45_000L) { doneSignal.await() } ?: false
    }

    /**
     * Speaks localized Lessons, Detailed Prophet Stories, Encyclopedia, or Hourly Wisdom.
     * Uses fast 100% offline Kokoro-82M ONNX neural TTS for English (with sentence prefetch & local PCM cache),
     * and falls back cleanly to local device TTS when Kokoro is not yet installed or for Bangla script.
     */
    fun toggleSpeakLocalized(
        itemId: String,
        text: String,
        isBangla: Boolean,
        titleOverride: String? = null,
        languageCode: String? = null
    ) {
        if (_speakingItemId.value == itemId || _loadingItemId.value == itemId) {
            stop()
            return
        }
        stop()

        val normLang = languageCode?.trim()?.lowercase(Locale.US).orEmpty()
        val effectiveBangla = isBangla || normLang == "bn" || text.any { it in '\u0980'..'\u09FF' }
        val expanded = expandIslamicHonorificsForSpeech(stripMarkdownForSpeech(text), effectiveBangla)
        val cleanText = normalizeArabicWaqfForSpeech(expanded).take(5500)
        if (cleanText.isBlank()) return

        val isStory = itemId.startsWith("story_", ignoreCase = true)
        val activeVoice = effectiveKokoroVoice()
        val autoTitle = titleOverride?.take(48)
            ?: cleanText.substringBefore('.').substringBefore('।').take(46).ifBlank {
                if (isStory) "Islamic Story" else "RuhZena Audio"
            }

        if (isPurelyArabic(cleanText) || normLang == "ar") {
            toggleSpeakArabic(itemId = itemId, arabicText = cleanText, fallbackPronunciation = autoTitle)
            return
        }

        currentTitle = autoTitle
        currentSubtitle = if (isStory) {
            if (effectiveBangla) "ইসলামী গল্প • অডিও" else activeVoice.displayName
        } else {
            if (effectiveBangla) "রূহযেনা অডিও পাঠ" else activeVoice.displayName
        }
        currentBadge = if (isStory) "Story Audio" else "Voice Reader"

        val locales = localesForLanguageCode(normLang, effectiveBangla, activeVoice)
        val contentCategory = if (isStory) SpeechContentCategory.STORY else SpeechContentCategory.LESSON
        if (isOnlineNeuralModeEnabled()) {
            val langHint = normLang.ifBlank { if (effectiveBangla) "bn" else "AUTO" }
            speakWithOnlineNeuralOrOfflineFallback(
                itemId = itemId,
                text = cleanText,
                languageHint = langHint,
                category = contentCategory,
                fallbackLocales = locales,
                fallbackEnglish = cleanText,
                baseSpeechRate = if (isStory) 0.95f else 0.98f,
                isBanglaFallback = effectiveBangla,
                voiceOverride = activeVoice
            )
            return
        }

        _activeTtsEngine.value = ActiveTtsEngine.OFFLINE_NATIVE
        _ttsEngineNotice.value = null

        if (containsArabicScript(cleanText)) {
            startMixedScriptPlayback(
                itemId = itemId,
                cleanText = cleanText,
                isBangla = effectiveBangla,
                voice = activeVoice,
                speed = if (isStory) 0.96f else 1.0f,
                preferredLocales = locales
            )
            return
        }

        speakChunkedDeviceTts(
            itemId = itemId,
            text = cleanText,
            localeCandidates = locales,
            fallbackEnglish = cleanText,
            baseSpeechRate = if (isStory) 0.95f else 0.98f,
            voiceOverride = activeVoice
        )
    }

    private fun localesForLanguageCode(
        langCode: String,
        isBangla: Boolean,
        activeVoice: KokoroVoiceOption
    ): List<Locale> = when {
        isBangla || langCode == "bn" -> listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("bn"))
        langCode == "ur" -> listOf(Locale("ur", "PK"), Locale("ur", "IN"), Locale("ur"))
        langCode == "tr" -> listOf(Locale("tr", "TR"), Locale("tr"))
        langCode == "id" -> listOf(Locale("id", "ID"), Locale("id"))
        langCode == "ms" -> listOf(Locale("ms", "MY"), Locale("id", "ID"), Locale("ms"))
        langCode == "fr" -> listOf(Locale.FRANCE, Locale.FRENCH)
        langCode == "ar" -> listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar"))
        else -> listOf(
            if (activeVoice.accent.equals("UK", ignoreCase = true)) Locale.UK else Locale.US,
            Locale.ENGLISH
        )
    }

    /**
     * Speaks a RuhZena AI response using AI-aware speech normalization, automatic language detection,
     * Arabic Waqf script routing, and the mandatory instant inbuilt offline TTS engine (zero delay, zero downloads).
     */
    fun toggleSpeakAiReply(
        itemId: String,
        markdownText: String,
        isBangla: Boolean,
        preferredLanguageCode: String = "AUTO"
    ) {
        if (_speakingItemId.value == itemId || _loadingItemId.value == itemId) {
            stop()
            return
        }
        stop()

        val cleanText = normalizeAiTextForNaturalSpeech(markdownText, isBangla).take(4000)
        if (cleanText.isBlank()) return

        if (isPurelyArabic(cleanText)) {
            toggleSpeakArabic(itemId = itemId, arabicText = cleanText, fallbackPronunciation = "RuhZena AI")
            return
        }

        val activeVoice = effectiveKokoroVoice()
        currentTitle = if (isBangla) "রূহযেনা এআই ভয়েস" else "RuhZena AI Voice"
        currentSubtitle = activeVoice.displayName
        currentBadge = "AI Voice"

        val locales = resolveLocaleCandidatesForText(
            text = cleanText,
            preferredLanguageCode = preferredLanguageCode,
            isBanglaDefault = isBangla,
            preferredAccent = activeVoice.accent
        )

        if (isOnlineNeuralModeEnabled()) {
            speakWithOnlineNeuralOrOfflineFallback(
                itemId = itemId,
                text = cleanText,
                languageHint = preferredLanguageCode,
                category = SpeechContentCategory.AI_REPLY,
                fallbackLocales = locales,
                fallbackEnglish = cleanText,
                baseSpeechRate = 0.99f,
                isBanglaFallback = locales.firstOrNull()?.language.equals("bn", ignoreCase = true),
                voiceOverride = activeVoice
            )
            return
        }

        _activeTtsEngine.value = ActiveTtsEngine.OFFLINE_NATIVE
        _ttsEngineNotice.value = null

        if (containsArabicScript(cleanText)) {
            startMixedScriptPlayback(
                itemId = itemId,
                cleanText = cleanText,
                isBangla = locales.firstOrNull()?.language.equals("bn", ignoreCase = true),
                voice = activeVoice,
                speed = speechSpeedMultiplier.coerceIn(0.75f, 1.35f),
                preferredLocales = locales
            )
            return
        }

        speakChunkedDeviceTts(
            itemId = itemId,
            text = cleanText,
            localeCandidates = locales,
            fallbackEnglish = cleanText,
            baseSpeechRate = 0.99f,
            voiceOverride = activeVoice
        )
    }

    /**
     * Instant Local Smart Spoken Briefing:
     * Extracts the crisp core 3-4 sentence summary locally in <5ms
     * and narrates it via the selected TTS system (Online Multilingual Neural or Offline Built-in).
     */
    fun toggleSpeakAiSmartSummary(
        itemId: String,
        markdownText: String,
        isBangla: Boolean,
        preferredLanguageCode: String = "AUTO"
    ) {
        if (_speakingItemId.value == itemId || _loadingItemId.value == itemId) {
            stop()
            return
        }
        stop()

        val normalizedFull = normalizeAiTextForNaturalSpeech(markdownText, isBangla)
        if (normalizedFull.isBlank()) return

        val activeVoice = effectiveKokoroVoice()
        currentTitle = if (isBangla) "এআই স্মার্ট সারাংশ" else "Smart Spoken Briefing"
        currentSubtitle = activeVoice.displayName
        currentBadge = "Smart Briefing"

        val finalSpoken = normalizeAiTextForNaturalSpeech(
            buildOfflineSmartSummary(normalizedFull),
            isBangla
        )
        val locales = resolveLocaleCandidatesForText(
            text = finalSpoken,
            preferredLanguageCode = preferredLanguageCode,
            isBanglaDefault = isBangla,
            preferredAccent = activeVoice.accent
        )
        if (isOnlineNeuralModeEnabled()) {
            speakWithOnlineNeuralOrOfflineFallback(
                itemId = itemId,
                text = finalSpoken,
                languageHint = preferredLanguageCode,
                category = SpeechContentCategory.AI_REPLY,
                fallbackLocales = locales,
                fallbackEnglish = finalSpoken,
                baseSpeechRate = 0.99f,
                isBanglaFallback = locales.firstOrNull()?.language.equals("bn", ignoreCase = true),
                voiceOverride = activeVoice
            )
            return
        }
        _activeTtsEngine.value = ActiveTtsEngine.OFFLINE_NATIVE
        _ttsEngineNotice.value = null
        speakChunkedDeviceTts(
            itemId = itemId,
            text = finalSpoken,
            localeCandidates = locales,
            fallbackEnglish = finalSpoken,
            baseSpeechRate = 0.99f,
            voiceOverride = activeVoice
        )
    }

    /**
     * Dedicated Online Multilingual Neural Voice Preview (separate from Offline Built-in TTS preview).
     * Previews authentic Arabic + English neural pronunciation with zero API key or quota limits.
     */
    fun previewOnlineNeuralVoice(voiceId: String) {
        val cleanId = voiceId.trim().ifBlank { OnlineNeuralVoiceCatalog.AUTO_VOICE_ID }
        val previewItemId = "online_neural_preview_$cleanId"
        if (_speakingItemId.value == previewItemId || _loadingItemId.value == previewItemId) {
            stop()
            return
        }
        stop()

        val selectedOption = OnlineNeuralVoiceCatalog.findById(cleanId)
        val isPureArabicVoice = selectedOption?.primaryLocale?.startsWith("ar-") == true
        val sampleText = if (isPureArabicVoice) {
            "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، أهلاً بك في تطبيق روح زينا. صوت عربي واضح وطبيعي."
        } else {
            "السلام عليكم، Welcome to RuhZena! Your free multilingual Arabic and English neural voice is ready."
        }
        val option = effectiveKokoroVoice()
        val englishLocales = listOf(
            if (option.accent.equals("UK", ignoreCase = true)) Locale.UK else Locale.US,
            Locale.ENGLISH
        )

        currentTitle = "Online Voice Preview • ${selectedOption?.displayName ?: "Auto Multilingual"}"
        currentSubtitle = "Free Multilingual Neural TTS"
        currentBadge = "Online Preview"

        speakWithOnlineNeuralOrOfflineFallback(
            itemId = previewItemId,
            text = sampleText,
            languageHint = if (isPureArabicVoice) "ar" else "AUTO",
            category = SpeechContentCategory.GENERAL,
            fallbackLocales = if (isPureArabicVoice) listOf(Locale("ar", "SA"), Locale("ar")) else englishLocales,
            fallbackEnglish = "Assalamu Alaikum! Welcome to RuhZena. Your voice is ready.",
            baseSpeechRate = 0.98f,
            isBanglaFallback = false,
            voiceOverride = option,
            onlineVoiceOverrideId = cleanId
        )
    }

    /**
     * Dedicated Offline Built-in Android TTS Voice Preview (100% offline, zero network calls).
     */
    fun previewKokoroVoice(voiceId: String) {
        val option = KokoroVoiceCatalog.resolveEffectiveVoice(
            selectedVoiceId = voiceId,
            characterGender = userProfileGender,
            legacySpeechVoiceStyle = preferredVoiceStyle
        )
        val previewItemId = "kokoro_preview_${option.id}"
        if (_speakingItemId.value == previewItemId || _loadingItemId.value == previewItemId) {
            stop()
            return
        }
        stop()

        val englishLocales = listOf(
            if (option.accent.equals("UK", ignoreCase = true)) Locale.UK else Locale.US,
            Locale.ENGLISH
        )

        val sampleText = "Assalamu Alaikum! This is ${option.displayName}, your offline built-in voice in RuhZena."
        currentTitle = "Offline Voice Preview • ${option.displayName}"
        currentSubtitle = "${option.accent} ${option.gender.label}"
        currentBadge = "Offline Preview"
        _activeTtsEngine.value = ActiveTtsEngine.OFFLINE_NATIVE
        _ttsEngineNotice.value = null

        speakChunkedDeviceTts(
            itemId = previewItemId,
            text = sampleText,
            localeCandidates = englishLocales,
            fallbackEnglish = sampleText,
            baseSpeechRate = 0.98f,
            voiceOverride = option
        )
    }

    /**
     * Free Unlimited Multilingual Online Neural TTS pipeline (Arabic, English, Mixed AR/EN, Bangla,
     * Urdu, Turkish, Indonesian, Malay, French) — NEVER used for Quran recitation.
     *
     * - Streams chunk-by-chunk with next-chunk prefetch (~450–650ms per chunk) and deletes transient
     *   temp MP3 files immediately after playback.
     * - Automatically falls back to Offline Built-in Android TTS if the device is offline or the online
     *   neural endpoint is unreachable, clearly updating [activeTtsEngine] & [ttsEngineNotice].
     */
    private fun speakWithOnlineNeuralOrOfflineFallback(
        itemId: String,
        text: String,
        languageHint: String,
        category: SpeechContentCategory,
        fallbackLocales: List<Locale>,
        fallbackEnglish: String,
        baseSpeechRate: Float,
        isBanglaFallback: Boolean,
        voiceOverride: KokoroVoiceOption,
        onlineVoiceOverrideId: String? = null
    ) {
        if (category == SpeechContentCategory.QURAN_RECITATION) {
            return
        }

        val chunks = EdgeNeuralTtsClient.splitIntoNeuralChunks(text)
        if (chunks.isEmpty()) return

        val resolvedOnlineVoice = OnlineNeuralVoiceCatalog.resolveVoiceForText(
            text = text,
            preferredVoiceId = onlineVoiceOverrideId ?: selectedOnlineVoiceId,
            preferFemale = isFemaleVoiceLocked(),
            languageHint = languageHint
        )
        val effectiveRate = (baseSpeechRate * speechSpeedMultiplier).coerceIn(0.65f, 1.45f)

        _loadingItemId.value = itemId
        _speakingItemId.value = itemId
        _isPaused.value = false
        _activeTtsEngine.value = ActiveTtsEngine.ONLINE_NEURAL
        _ttsEngineNotice.value = null
        publishSpeechNotification(isPlaying = true)

        activePlaybackJob = scope.launch {
            try {
                requestPlaybackAudioFocus()
                var nextDeferred: Deferred<OnlineTtsResult>? = async(Dispatchers.IO) {
                    onlineNeuralClient.synthesize(chunks[0], resolvedOnlineVoice, effectiveRate, category)
                }

                for (i in chunks.indices) {
                    if (!isActive || _speakingItemId.value != itemId) break
                    while (_isPaused.value && _speakingItemId.value == itemId) {
                        delay(70L)
                    }
                    if (!isActive || _speakingItemId.value != itemId) break

                    val result = nextDeferred?.await()
                        ?: onlineNeuralClient.synthesize(chunks[i], resolvedOnlineVoice, effectiveRate, category)

                    nextDeferred = if (i + 1 < chunks.size && _speakingItemId.value == itemId && result is OnlineTtsResult.Success) {
                        val nextChunk = chunks[i + 1]
                        async(Dispatchers.IO) {
                            onlineNeuralClient.synthesize(nextChunk, resolvedOnlineVoice, effectiveRate, category)
                        }
                    } else null

                    if (_speakingItemId.value != itemId) {
                        nextDeferred?.cancel()
                        break
                    }

                    when (result) {
                        is OnlineTtsResult.Success -> {
                            _loadingItemId.value = null
                            _activeTtsEngine.value = ActiveTtsEngine.ONLINE_NEURAL
                            val played = playTransientAudioBytesSuspending(itemId, result.audioBytes, ext = "mp3")
                            if (!played && _speakingItemId.value == itemId) {
                                nextDeferred?.cancel()
                                _activeTtsEngine.value = ActiveTtsEngine.ONLINE_FALLBACK_OFFLINE
                                _ttsEngineNotice.value = "Audio playback error — switched to Offline Built-in TTS."
                                fallbackToNativeForRemainingChunks(
                                    itemId = itemId,
                                    remainingText = chunks.subList(i, chunks.size).joinToString(" "),
                                    fallbackLocales = fallbackLocales,
                                    fallbackEnglish = fallbackEnglish,
                                    baseSpeechRate = baseSpeechRate,
                                    voiceOverride = voiceOverride
                                )
                                break
                            }
                        }
                        is OnlineTtsResult.Failure -> {
                            nextDeferred?.cancel()
                            _loadingItemId.value = null
                            _activeTtsEngine.value = ActiveTtsEngine.ONLINE_FALLBACK_OFFLINE
                            _ttsEngineNotice.value = result.userMessage
                            fallbackToNativeForRemainingChunks(
                                itemId = itemId,
                                remainingText = chunks.subList(i, chunks.size).joinToString(" "),
                                fallbackLocales = fallbackLocales,
                                fallbackEnglish = fallbackEnglish,
                                baseSpeechRate = baseSpeechRate,
                                voiceOverride = voiceOverride
                            )
                            break
                        }
                    }
                }
                nextDeferred?.cancel()
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Throwable) {
                Log.w(SPEECH_TAG, "Online neural speech pipeline ended early: ${e.javaClass.simpleName}")
            } finally {
                _loadingItemId.value = null
                abandonPlaybackAudioFocus()
                if (_speakingItemId.value == itemId) {
                    _speakingItemId.value = null
                    _isPaused.value = false
                    RuhZenaMediaNotificationManager.dismiss(
                        appContext,
                        RuhZenaMediaNotificationManager.AudioSource.SPEECH
                    )
                }
            }
        }
    }

    private suspend fun fallbackToNativeForRemainingChunks(
        itemId: String,
        remainingText: String,
        fallbackLocales: List<Locale>,
        fallbackEnglish: String,
        baseSpeechRate: Float,
        voiceOverride: KokoroVoiceOption
    ) {
        if (remainingText.isBlank() || _speakingItemId.value != itemId) return
        if (containsArabicScript(remainingText) && !isPurelyArabic(remainingText)) {
            val segments = splitArabicAndNonArabicSegments(remainingText)
            for (seg in segments) {
                if (_speakingItemId.value != itemId) break
                while (_isPaused.value && _speakingItemId.value == itemId) delay(70L)
                if (_speakingItemId.value != itemId) break
                if (seg.isArabic) {
                    runChunkedDeviceTtsLoop(
                        itemId = itemId,
                        text = normalizeArabicWaqfForSpeech(seg.text),
                        localeCandidates = listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar")),
                        fallbackEnglish = seg.text,
                        baseSpeechRate = 0.90f,
                        voiceOverride = voiceOverride
                    )
                } else {
                    runChunkedDeviceTtsLoop(
                        itemId = itemId,
                        text = seg.text,
                        localeCandidates = fallbackLocales,
                        fallbackEnglish = seg.text,
                        baseSpeechRate = baseSpeechRate,
                        voiceOverride = voiceOverride
                    )
                }
            }
        } else {
            runChunkedDeviceTtsLoop(
                itemId = itemId,
                text = remainingText,
                localeCandidates = fallbackLocales,
                fallbackEnglish = fallbackEnglish,
                baseSpeechRate = baseSpeechRate,
                voiceOverride = voiceOverride
            )
        }
    }

    /**
     * Plays transient Online Neural MP3 bytes using MediaPlayer with pause/resume/stop support and
     * deletes the temporary scratch file immediately in `finally` (zero persistent storage bloat).
     */
    private suspend fun playTransientAudioBytesSuspending(
        itemId: String,
        audioBytes: ByteArray,
        ext: String = "mp3"
    ): Boolean {
        val tempFile = withContext(Dispatchers.IO) {
            File(cacheDir, "neural_tmp_${System.nanoTime()}.$ext").apply {
                writeBytes(audioBytes)
            }
        }
        return try {
            val doneSignal = kotlinx.coroutines.CompletableDeferred<Boolean>()
            withContext(Dispatchers.Main) {
                if (_speakingItemId.value != itemId) {
                    doneSignal.complete(false)
                    return@withContext
                }
                runCatching {
                    val mp = MediaPlayer().apply {
                        setAudioAttributes(mediaSpeechAudioAttributes())
                        setDataSource(tempFile.absolutePath)
                        setOnCompletionListener { player ->
                            runCatching { player.release() }
                            if (activeMediaPlayer === player) activeMediaPlayer = null
                            doneSignal.complete(true)
                        }
                        setOnErrorListener { player, _, _ ->
                            runCatching { player.release() }
                            if (activeMediaPlayer === player) activeMediaPlayer = null
                            doneSignal.complete(false)
                            true
                        }
                        prepare()
                        if (!_isPaused.value) start()
                    }
                    activeMediaPlayer = mp
                }.onFailure {
                    doneSignal.complete(false)
                }
            }
            var activeElapsedMs = 0L
            while (!doneSignal.isCompleted && _speakingItemId.value == itemId) {
                delay(60L)
                if (!_isPaused.value) {
                    activeElapsedMs += 60L
                    if (activeElapsedMs >= 90_000L) {
                        doneSignal.complete(false)
                        break
                    }
                }
            }
            if (doneSignal.isCompleted) doneSignal.getCompleted() else false
        } finally {
            runCatching { tempFile.delete() }
        }
    }

    /**
     * Sequentially speaks mixed English/Bangla + Arabic passages so Arabic script segments
     * always use authentic Arabic Waqf pronunciation instead of English-only phonemizers.
     */
    private fun startMixedScriptPlayback(
        itemId: String,
        cleanText: String,
        isBangla: Boolean,
        voice: KokoroVoiceOption,
        speed: Float,
        preferredLocales: List<Locale>? = null
    ) {
        val segments = splitArabicAndNonArabicSegments(cleanText)
        if (segments.isEmpty()) return

        _loadingItemId.value = itemId
        _speakingItemId.value = itemId
        _isPaused.value = false
        publishSpeechNotification(isPlaying = true)

        activePlaybackJob = scope.launch {
            try {
                requestPlaybackAudioFocus()
                // Purely local offline voice check — never attempt background network downloads during speech

                for (seg in segments) {
                    if (!isActive || _speakingItemId.value != itemId) break
                    while (_isPaused.value && _speakingItemId.value == itemId) {
                        delay(70L)
                    }
                    if (!isActive || _speakingItemId.value != itemId) break

                    if (seg.isArabic) {
                        speakArabicSegmentSuspending(itemId, seg.text)
                    } else {
                        val locales = preferredLocales ?: if (isBangla || seg.text.any { it in '\u0980'..'\u09FF' }) {
                            listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("bn"))
                        } else {
                            listOf(
                                if (voice.accent.equals("UK", ignoreCase = true)) Locale.UK else Locale.US,
                                Locale.ENGLISH
                            )
                        }
                        runChunkedDeviceTtsLoop(
                            itemId = itemId,
                            text = seg.text,
                            localeCandidates = locales,
                            fallbackEnglish = seg.text,
                            baseSpeechRate = 0.97f,
                            voiceOverride = voice
                        )
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Throwable) {
                Log.w(SPEECH_TAG, "Mixed-script playback ended early", e)
            } finally {
                _loadingItemId.value = null
                abandonPlaybackAudioFocus()
                if (_speakingItemId.value == itemId) {
                    _speakingItemId.value = null
                    _isPaused.value = false
                    RuhZenaMediaNotificationManager.dismiss(
                        appContext,
                        RuhZenaMediaNotificationManager.AudioSource.SPEECH
                    )
                }
            }
        }
    }


    private suspend fun speakArabicSegmentSuspending(itemId: String, arabicText: String) {
        val waqf = normalizeArabicWaqfForSpeech(arabicText)
        if (waqf.isBlank()) return
        val cacheKey = "ar_seg_v1_${preferredVoiceStyle}_$waqf"
        val cached = readCachedAudio(cacheKey)
        if (cached != null && cached.bytes.isNotEmpty()) {
            _loadingItemId.value = null
            val rate = parseSampleRate(cached.mimeType)
            val track = createPcmAudioTrack(rate)
            activeAudioTrack = track
            try {
                if (!_isPaused.value) track.play()
                writePcmWithPauseSupport(itemId, track, stripWavHeaderIfPresent(cached.bytes))
            } finally {
                runCatching { track.stop(); track.release() }
                if (activeAudioTrack === track) activeAudioTrack = null
            }
            return
        }
        // Try local Arabic TTS directly (fast, zero cloud lag, 100% offline capable!)
        _loadingItemId.value = null
        speakDeviceTtsSuspending(
            itemId = itemId,
            text = waqf,
            localeCandidates = listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar")),
            speechRate = 0.86f
        )
    }

    private suspend fun speakDeviceTtsSuspending(
        itemId: String,
        text: String,
        localeCandidates: List<Locale>,
        speechRate: Float,
        voiceOverride: KokoroVoiceOption? = null
    ): Boolean {
        if (text.isBlank() || _speakingItemId.value != itemId) return false
        val activeVoice = voiceOverride ?: effectiveKokoroVoice()
        val profile = acousticProfileFor(activeVoice)
        val wantArabicEngine = localeCandidates.firstOrNull()?.language.equals("ar", ignoreCase = true)

        // Wait briefly off Main thread for TTS binding if still booting (typically already ready = 0ms)
        withContext(Dispatchers.IO) {
            if (wantArabicEngine) ensureArabicTts() else ensureFallbackTts()
            var waitAttempts = 0
            while (!(if (wantArabicEngine) arabicTtsReady else ttsReady) && waitAttempts < 35) {
                delay(40L)
                waitAttempts++
            }
        }
        val engine = if (wantArabicEngine) arabicTts else tts
        val ready = if (wantArabicEngine) arabicTtsReady else ttsReady
        if (!ready || engine == null || _speakingItemId.value != itemId) return false

        suspend fun attemptSpeak(useDefaultLocaleOnly: Boolean): Pair<Boolean, Boolean> {
            val startedSignal = kotlinx.coroutines.CompletableDeferred<Boolean>()
            val doneSignal = kotlinx.coroutines.CompletableDeferred<Boolean>()
            val segUtteranceId = "${itemId}_seg_${System.nanoTime()}"

            val queuedOk = withContext(Dispatchers.IO) {
                if (_speakingItemId.value != itemId) return@withContext false
                runCatching { engine.setAudioAttributes(mediaSpeechAudioAttributes()) }
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        if (utteranceId == segUtteranceId) {
                            _loadingItemId.value = null
                            startedSignal.complete(true)
                        }
                    }
                    override fun onDone(utteranceId: String?) {
                        if (utteranceId == segUtteranceId) {
                            startedSignal.complete(true)
                            doneSignal.complete(true)
                        }
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        if (utteranceId == segUtteranceId) {
                            startedSignal.complete(false)
                            doneSignal.complete(false)
                        }
                    }
                    override fun onError(utteranceId: String?, errorCode: Int) {
                        if (utteranceId == segUtteranceId) {
                            startedSignal.complete(false)
                            doneSignal.complete(false)
                        }
                    }
                    override fun onStop(utteranceId: String?, interrupted: Boolean) {
                        if (utteranceId == segUtteranceId) {
                            startedSignal.complete(false)
                            doneSignal.complete(false)
                        }
                    }
                })

                if (useDefaultLocaleOnly) {
                    val targetLoc = localeCandidates.firstOrNull { loc ->
                        runCatching { engine.isLanguageAvailable(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED) >= TextToSpeech.LANG_AVAILABLE
                    } ?: Locale.getDefault()
                    runCatching { engine.language = targetLoc }
                    if (wantArabicEngine) {
                        lastAppliedArabicVoiceName = null
                        lastAppliedArabicLocaleTag = null
                    } else {
                        lastAppliedVoiceName = null
                        lastAppliedLocaleTag = null
                    }
                } else {
                    val applied = applyVoiceAndLocaleIfNeeded(engine, localeCandidates, activeVoice, isArabicEngine = wantArabicEngine)
                    if (!applied) {
                        if (wantArabicEngine) return@withContext false
                        val fallbackLocale = if (profile.preferredCountry == "GB") Locale.UK else Locale.US
                        val fallbackOk = applyVoiceAndLocaleIfNeeded(
                            engine,
                            listOf(fallbackLocale, Locale.US, Locale.ENGLISH, Locale.getDefault()),
                            activeVoice,
                            isArabicEngine = false
                        )
                        if (!fallbackOk) {
                            runCatching { engine.language = Locale.getDefault() }
                        }
                    }
                }

                val primaryLang = localeCandidates.firstOrNull()?.language?.lowercase(Locale.US) ?: "en"
                val isNeutralPitchLang = wantArabicEngine || primaryLang == "bn"
                val finalRate = (speechRate * (if (isNeutralPitchLang) 1.0f else profile.rateFactor) * speechSpeedMultiplier)
                    .coerceIn(0.65f, 1.45f)
                // Keep subtle, crisp pitch variation when using system default voice so male/female presets still sound distinct
                val finalPitch = when {
                    isNeutralPitchLang -> 1.0f
                    useDefaultLocaleOnly -> if (activeVoice.gender == KokoroVoiceGender.FEMALE) 1.06f else 0.93f
                    else -> profile.pitch.coerceIn(0.95f, 1.05f)
                }
                engine.setSpeechRate(finalRate)
                engine.setPitch(finalPitch)
                val params = Bundle().apply {
                    putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, segUtteranceId)
                    putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f)
                    putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC)
                }
                engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, segUtteranceId) == TextToSpeech.SUCCESS
            }

            if (!queuedOk) return false to false

            // CRITICAL ANTI-STALL WATCHDOG:
            // If Google TTS stalls >1.8s without calling onStart (e.g. silently downloading an uncached voice pack),
            // immediately abort that voice, blacklist it for the session, and fall back to instant system default voice!
            val didStart = withTimeoutOrNull(1_800L) { startedSignal.await() }
            if (didStart != true) {
                val stalledName = if (wantArabicEngine) lastAppliedArabicVoiceName else lastAppliedVoiceName
                if (!stalledName.isNullOrBlank()) {
                    stalledVoiceNames.add(stalledName)
                    lockedLocalVoices.entries.removeAll { it.value.name == stalledName }
                    Log.w(SPEECH_TAG, "TTS voice '$stalledName' stalled >1.8s; blacklisting & switching to instant default voice")
                }
                runCatching { engine.stop() }
                return false to true // stalled -> trigger immediate fallback retry
            }

            val completed = withTimeoutOrNull(25_000L) { doneSignal.await() } ?: false
            return completed to false
        }

        val (firstOk, firstStalled) = attemptSpeak(useDefaultLocaleOnly = false)
        if (firstOk || _speakingItemId.value != itemId) return firstOk
        if (firstStalled || !firstOk) {
            val (retryOk, _) = attemptSpeak(useDefaultLocaleOnly = true)
            return retryOk
        }
        return false
    }

    /**
     * Plays long or short normal text (explanations, meanings, AI replies, stories, lessons)
     * sentence-by-sentence via Kokoro-82M Neural ONNX (when installed for English, with next-chunk
     * prefetch & local PCM cache) or the pre-warmed zero-delay offline Android TTS engine.
     */
    private fun speakChunkedDeviceTts(
        itemId: String,
        text: String,
        localeCandidates: List<Locale>,
        fallbackEnglish: String,
        baseSpeechRate: Float,
        voiceOverride: KokoroVoiceOption? = null
    ) {
        _loadingItemId.value = itemId
        _speakingItemId.value = itemId
        _isPaused.value = false
        publishSpeechNotification(isPlaying = true)

        activePlaybackJob = scope.launch {
            try {
                requestPlaybackAudioFocus()
                runChunkedDeviceTtsLoop(
                    itemId = itemId,
                    text = text,
                    localeCandidates = localeCandidates,
                    fallbackEnglish = fallbackEnglish,
                    baseSpeechRate = baseSpeechRate,
                    voiceOverride = voiceOverride
                )
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Throwable) {
                Log.w(SPEECH_TAG, "Chunked built-in TTS ended early", e)
            } finally {
                _loadingItemId.value = null
                abandonPlaybackAudioFocus()
                if (_speakingItemId.value == itemId) {
                    _speakingItemId.value = null
                    _isPaused.value = false
                    RuhZenaMediaNotificationManager.dismiss(
                        appContext,
                        RuhZenaMediaNotificationManager.AudioSource.SPEECH
                    )
                }
            }
        }
    }

    private fun canUseKokoroFor(text: String, localeCandidates: List<Locale>): Boolean {
        // Legacy CPU ONNX inference caused multi-minute hangs and inaccurate G2P pronunciation;
        // always route through the freshly rebuilt instant native neural/local TTS engine.
        return false
    }

    private suspend fun synthesizeKokoroChunkWithCache(
        chunk: String,
        voiceId: String,
        speed: Float
    ): ByteArray? {
        val speedKey = ((speed * 20).toInt())
        val requestedCacheKey = "kokoro_v2_${voiceId}_${speedKey}_$chunk"
        if (kokoroModelManager.isVoiceInstalled(voiceId)) {
            readCachedAudio(requestedCacheKey)?.let { cached ->
                if (cached.bytes.isNotEmpty()) return stripWavHeaderIfPresent(cached.bytes)
            }
        }
        val cleaned = KokoroTextPreprocessor.normalizeForSpeech(chunk)
        if (cleaned.isBlank()) return null
        val result = kokoroEngine.synthesizeChunkPcm16WithMeta(cleaned, voiceId, speed) ?: return null
        if (result.pcm16.isNotEmpty()) {
            // CRITICAL: Always cache under `result.actualVoiceId` — NEVER poison `voiceId`'s cache
            // if a fallback voice had to be used while offline.
            val actualCacheKey = "kokoro_v2_${result.actualVoiceId}_${speedKey}_$chunk"
            writeCachedAudio(actualCacheKey, SynthesizedAudio(result.pcm16, "audio/pcm;rate=$PCM_SAMPLE_RATE"))
        }
        return result.pcm16
    }

    private suspend fun runKokoroChunkLoop(
        itemId: String,
        chunks: List<String>,
        voice: KokoroVoiceOption,
        speed: Float
    ): Boolean = coroutineScope {
        if (chunks.isEmpty()) return@coroutineScope true
        // Fetch the 510 KB voice `.bin` on demand if online (bounded timeout so playback never hangs)
        if (!kokoroModelManager.isVoiceInstalled(voice.id)) {
            withTimeoutOrNull(6_000L) {
                runCatching { kokoroModelManager.ensureVoiceInstalled(voice.id) }
            }
        }

        val track = runCatching { createPcmAudioTrack(PCM_SAMPLE_RATE) }.getOrNull()
        if (track == null || track.state != AudioTrack.STATE_INITIALIZED) {
            runCatching { track?.release() }
            return@coroutineScope false
        }
        activeAudioTrack = track
        var playedAny = false
        var totalFramesWritten = 0L
        try {
            var nextDeferred: Deferred<ByteArray?>? = async(Dispatchers.Default) {
                synthesizeKokoroChunkWithCache(chunks[0], voice.id, speed)
            }
            for (i in chunks.indices) {
                if (_speakingItemId.value != itemId) break
                while (_isPaused.value && _speakingItemId.value == itemId) {
                    delay(70L)
                }
                if (_speakingItemId.value != itemId) break

                val pcm = nextDeferred?.await()
                nextDeferred = if (i + 1 < chunks.size && _speakingItemId.value == itemId) {
                    val nextChunk = chunks[i + 1]
                    async(Dispatchers.Default) {
                        synthesizeKokoroChunkWithCache(nextChunk, voice.id, speed)
                    }
                } else null

                if (pcm == null || pcm.isEmpty()) {
                    nextDeferred?.cancel()
                    return@coroutineScope false
                }
                _loadingItemId.value = null
                if (!playedAny) {
                    if (!_isPaused.value) track.play()
                    playedAny = true
                }
                val bytesWritten = writePcmWithPauseSupport(itemId, track, pcm)
                totalFramesWritten += (bytesWritten / 2L)
            }
            nextDeferred?.cancel()
            // CRITICAL: Wait for the AudioTrack hardware buffer to finish playing before stopping!
            // Without draining, short clips & voice previews get cut off or silenced immediately.
            if (playedAny && totalFramesWritten > 0L && _speakingItemId.value == itemId) {
                waitForAudioTrackDrain(itemId, track, totalFramesWritten, PCM_SAMPLE_RATE)
            }
            playedAny
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
            if (activeAudioTrack === track) activeAudioTrack = null
        }
    }

    private suspend fun runChunkedDeviceTtsLoop(
        itemId: String,
        text: String,
        localeCandidates: List<Locale>,
        fallbackEnglish: String,
        baseSpeechRate: Float,
        voiceOverride: KokoroVoiceOption? = null
    ) {
        val chunks = splitIntoLowLatencyChunks(text, firstChunkMax = 130, nextChunkMax = 220)
        if (chunks.isEmpty()) return

        // Use Kokoro-82M Neural ONNX Engine when installed and speaking English text!
        val activeVoice = voiceOverride ?: effectiveKokoroVoice()
        if (canUseKokoroFor(text, localeCandidates)) {
            val kokoroSpeed = (baseSpeechRate * speechSpeedMultiplier).coerceIn(0.65f, 1.5f)
            val kokoroOk = runCatching {
                runKokoroChunkLoop(itemId, chunks, activeVoice, kokoroSpeed)
            }.getOrDefault(false)
            if (kokoroOk || _speakingItemId.value != itemId) return
        }

        var idx = 0
        while (idx < chunks.size) {
            if (_speakingItemId.value != itemId) break
            while (_isPaused.value && _speakingItemId.value == itemId) {
                delay(80L)
            }
            if (_speakingItemId.value != itemId) break

            val chunk = chunks[idx]
            val ok = speakDeviceTtsSuspending(
                itemId = itemId,
                text = chunk,
                localeCandidates = localeCandidates,
                speechRate = baseSpeechRate,
                voiceOverride = voiceOverride
            )
            // If user paused mid-chunk, keep same index so Resume continues from this sentence
            if (_isPaused.value && _speakingItemId.value == itemId) {
                continue
            }
            if (!ok && idx == 0 && fallbackEnglish.isNotBlank() && fallbackEnglish != text) {
                speakDeviceTtsSuspending(
                    itemId = itemId,
                    text = fallbackEnglish.take(240),
                    localeCandidates = listOf(Locale.US, Locale.ENGLISH),
                    speechRate = baseSpeechRate,
                    voiceOverride = voiceOverride
                )
                break
            }
            idx++
        }
    }


    fun pause() {
        val currentId = _speakingItemId.value ?: return
        if (_isPaused.value) return
        _isPaused.value = true
        runCatching {
            activeAudioTrack?.pause()
            activeMediaPlayer?.let { mp -> if (mp.isPlaying) mp.pause() }
            tts?.stop()
            arabicTts?.stop()
        }
        if (_speakingItemId.value == currentId) {
            publishSpeechNotification(isPlaying = false)
        }
    }

    fun resume() {
        val currentId = _speakingItemId.value ?: return
        if (!_isPaused.value) return
        _isPaused.value = false
        runCatching {
            activeAudioTrack?.play()
            activeMediaPlayer?.let { mp -> if (!mp.isPlaying) mp.start() }
        }
        if (_speakingItemId.value == currentId) {
            publishSpeechNotification(isPlaying = true)
        }
    }

    fun togglePauseResume() {
        if (_isPaused.value) resume() else pause()
    }

    private fun publishSpeechNotification(isPlaying: Boolean) {
        // Strictly foreground-only for non-Quran speech: ONLY Quran recitation stays in background notifications.
        RuhZenaMediaNotificationManager.dismiss(
            appContext,
            RuhZenaMediaNotificationManager.AudioSource.SPEECH
        )
    }

    private data class SynthesizedAudio(val bytes: ByteArray, val mimeType: String)

    private fun createPcmAudioTrack(sampleRate: Int): AudioTrack {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        return AudioTrack.Builder()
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
    }

    private suspend fun writePcmWithPauseSupport(
        itemId: String,
        track: AudioTrack,
        pcmBytes: ByteArray
    ): Int {
        var offset = 0
        val chunkSize = 4096
        while (offset < pcmBytes.size && _speakingItemId.value == itemId) {
            while (_isPaused.value && _speakingItemId.value == itemId) {
                delay(70L)
            }
            if (_speakingItemId.value != itemId) break
            val toWrite = minOf(chunkSize, pcmBytes.size - offset)
            val written = track.write(pcmBytes, offset, toWrite, AudioTrack.WRITE_BLOCKING)
            if (written <= 0) break
            offset += written
        }
        return offset
    }

    /**
     * Waits until the hardware AudioTrack playback head reaches [totalFramesWritten] (or user pauses/stops)
     * so MODE_STREAM audio never gets truncated or silenced by an immediate `stop()` + `release()`.
     */
    private suspend fun waitForAudioTrackDrain(
        itemId: String,
        track: AudioTrack,
        totalFramesWritten: Long,
        sampleRate: Int
    ) {
        if (totalFramesWritten <= 0L || sampleRate <= 0) return
        val maxWaitMs = ((totalFramesWritten * 1000L) / sampleRate + 600L).coerceIn(300L, 60_000L)
        val deadline = System.currentTimeMillis() + maxWaitMs
        var stagnantTicks = 0
        var lastHead = -1L
        while (_speakingItemId.value == itemId && System.currentTimeMillis() < deadline) {
            if (_isPaused.value) {
                delay(70L)
                continue
            }
            val head = runCatching { track.playbackHeadPosition.toLong() and 0xFFFFFFFFL }.getOrDefault(totalFramesWritten)
            if (head >= totalFramesWritten - (sampleRate / 25L)) {
                delay(120L)
                break
            }
            if (head == lastHead) {
                stagnantTicks++
                if (stagnantTicks >= 12) break
            } else {
                stagnantTicks = 0
                lastHead = head
            }
            delay(45L)
        }
    }

    private suspend fun playAudioBytes(itemId: String, payload: SynthesizedAudio) {
        val mime = payload.mimeType.lowercase(Locale.US)
        val isRawPcm = mime.contains("pcm") || mime.contains("l16") ||
            (!mime.contains("wav") && !mime.contains("mp3") && !mime.contains("mpeg") && !mime.contains("ogg"))

        if (isRawPcm) {
            val sampleRate = parseSampleRate(mime)
            playPcm16(itemId, stripWavHeaderIfPresent(payload.bytes), sampleRate)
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
            val track = createPcmAudioTrack(sampleRate)
            activeAudioTrack = track
            try {
                track.play()
                val written = writePcmWithPauseSupport(itemId, track, pcmBytes)
                if (written > 0 && _speakingItemId.value == itemId) {
                    waitForAudioTrackDrain(itemId, track, written / 2L, sampleRate)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
                if (activeAudioTrack === track) activeAudioTrack = null
                if (_speakingItemId.value == itemId) {
                    _speakingItemId.value = null
                    _isPaused.value = false
                    RuhZenaMediaNotificationManager.dismiss(
                        appContext,
                        RuhZenaMediaNotificationManager.AudioSource.SPEECH
                    )
                }
            }
        }

    private fun studioArabicCacheFile(arabicText: String): File? {
        val clean = arabicText.trim()
        if (clean.isBlank() || clean.length > 240) return null
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("ar_studio_v2_$clean".toByteArray(Charsets.UTF_8))
            .take(16)
            .joinToString("") { "%02x".format(it) }
        return File(cacheDir, "ar_studio_$digest.mp3")
    }

    private fun peekCachedStudioArabicMp3(arabicText: String): File? {
        val target = studioArabicCacheFile(arabicText) ?: return null
        return if (target.exists() && target.length() > 1_200L) target else null
    }

    private suspend fun resolveOrCacheStudioArabicMp3(arabicText: String): File? = withContext(Dispatchers.IO) {
        val clean = arabicText.trim()
        val target = studioArabicCacheFile(clean) ?: return@withContext null
        if (target.exists() && target.length() > 1_200L) {
            return@withContext target
        }
        if (!WorkoutVideoOfflineManager.isDeviceOnline(appContext)) return@withContext null
        runCatching {
            val encoded = URLEncoder.encode(clean, "UTF-8")
            val url = "https://translate.google.com/translate_tts?ie=UTF-8&tl=ar&client=tw-ob&q=$encoded"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/128.0.0.0 Mobile Safari/537.36")
                .header("Referer", "https://translate.google.com/")
                .build()
            studioArabicClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val bytes = resp.body?.bytes() ?: return@use null
                if (bytes.size > 1_200) {
                    val tmp = File(cacheDir, "${target.name}.tmp")
                    tmp.writeBytes(bytes)
                    if (target.exists()) target.delete()
                    tmp.renameTo(target)
                    target
                } else null
            }
        }.getOrNull()
    }

    private suspend fun playEncodedFileSuspending(itemId: String, file: File): Boolean {
        val doneSignal = kotlinx.coroutines.CompletableDeferred<Boolean>()
        withContext(Dispatchers.Main) {
            if (_speakingItemId.value != itemId) {
                doneSignal.complete(false)
                return@withContext
            }
            runCatching {
                val mp = MediaPlayer().apply {
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                            .build()
                    )
                    setDataSource(file.absolutePath)
                    setOnCompletionListener { player ->
                        runCatching { player.release() }
                        if (activeMediaPlayer === player) activeMediaPlayer = null
                        doneSignal.complete(true)
                    }
                    setOnErrorListener { player, _, _ ->
                        runCatching { player.release() }
                        if (activeMediaPlayer === player) activeMediaPlayer = null
                        doneSignal.complete(false)
                        true
                    }
                    prepare()
                    if (!_isPaused.value) start()
                }
                activeMediaPlayer = mp
            }.onFailure {
                doneSignal.complete(false)
            }
        }
        return withTimeoutOrNull(30_000L) { doneSignal.await() } ?: false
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
                    if (_speakingItemId.value == itemId) {
                        _speakingItemId.value = null
                        _isPaused.value = false
                        RuhZenaMediaNotificationManager.dismiss(
                            appContext,
                            RuhZenaMediaNotificationManager.AudioSource.SPEECH
                        )
                    }
                }
                setOnErrorListener { player, _, _ ->
                    runCatching { player.release() }
                    if (activeMediaPlayer === player) activeMediaPlayer = null
                    if (_speakingItemId.value == itemId) {
                        _speakingItemId.value = null
                        _isPaused.value = false
                        RuhZenaMediaNotificationManager.dismiss(
                            appContext,
                            RuhZenaMediaNotificationManager.AudioSource.SPEECH
                        )
                    }
                    true
                }
                prepare()
                start()
            }
            activeMediaPlayer = mp
        }.onFailure {
            if (_speakingItemId.value == itemId) {
                _speakingItemId.value = null
                _isPaused.value = false
            }
        }
    }

    private fun speakWithDeviceTts(
        itemId: String,
        text: String,
        localeCandidates: List<Locale>,
        fallbackEnglish: String,
        speechRate: Float
    ) {
        speakChunkedDeviceTts(
            itemId = itemId,
            text = text,
            localeCandidates = localeCandidates,
            fallbackEnglish = fallbackEnglish,
            baseSpeechRate = speechRate
        )
    }

    /**
     * Applies locale & strictly offline local voice ONLY when they differ from the already-loaded
     * synthesizer state, preventing Android TTS from reloading its voice pack on every chunk
     * (the primary cause of multi-second speech delays).
     */
    private fun applyVoiceAndLocaleIfNeeded(
        engine: TextToSpeech,
        localeCandidates: List<Locale>,
        voiceOption: KokoroVoiceOption,
        isArabicEngine: Boolean = false
    ): Boolean {
        var selectedLocale: Locale? = null
        for (loc in localeCandidates) {
            val avail = runCatching { engine.isLanguageAvailable(loc) }.getOrDefault(TextToSpeech.LANG_NOT_SUPPORTED)
            if (avail >= TextToSpeech.LANG_AVAILABLE) {
                selectedLocale = loc
                break
            }
        }
        val targetLocale = selectedLocale ?: return false
        val desiredTag = "${targetLocale.language.lowercase(Locale.US)}_${targetLocale.country.lowercase(Locale.US)}_${voiceOption.id}"

        val currentTag = if (isArabicEngine) lastAppliedArabicLocaleTag else lastAppliedLocaleTag
        val currentVoiceName = if (isArabicEngine) lastAppliedArabicVoiceName else lastAppliedVoiceName

        // Fast path: voice & locale are already active on this dedicated engine -> 0ms overhead!
        val cachedVoice = lockedLocalVoices[desiredTag]
        if (currentTag == desiredTag &&
            (cachedVoice == null || currentVoiceName == cachedVoice.name)
        ) {
            return true
        }

        val chosenVoice = cachedVoice ?: resolveBestOfflineVoice(
            engine = engine,
            locale = targetLocale,
            voiceOption = voiceOption,
            isArabicEngine = isArabicEngine
        )?.also {
            lockedLocalVoices[desiredTag] = it
        }

        if (chosenVoice != null) {
            if (currentVoiceName != chosenVoice.name) {
                val voiceRes = runCatching { engine.setVoice(chosenVoice) }.getOrDefault(TextToSpeech.ERROR)
                if (voiceRes == TextToSpeech.SUCCESS) {
                    if (isArabicEngine) lastAppliedArabicVoiceName = chosenVoice.name
                    else lastAppliedVoiceName = chosenVoice.name
                } else {
                    lockedLocalVoices.remove(desiredTag)
                    runCatching { engine.language = targetLocale }
                    if (isArabicEngine) lastAppliedArabicVoiceName = null
                    else lastAppliedVoiceName = null
                }
            }
        } else {
            val locKey = "${targetLocale.language}_${targetLocale.country}"
            if (currentTag?.startsWith(locKey) != true) {
                runCatching { engine.language = targetLocale }
                if (isArabicEngine) lastAppliedArabicVoiceName = null
                else lastAppliedVoiceName = null
            }
        }
        if (isArabicEngine) lastAppliedArabicLocaleTag = desiredTag
        else lastAppliedLocaleTag = desiredTag
        return true
    }

    private fun resolveBestOfflineVoice(
        engine: TextToSpeech,
        locale: Locale,
        voiceOption: KokoroVoiceOption,
        isArabicEngine: Boolean = false
    ): Voice? = runCatching {
        val wantFemale = voiceOption.gender == KokoroVoiceGender.FEMALE
        // Use cached snapshot of voices (never trigger slow repeated IPC on Main thread)
        val cachedPool = if (isArabicEngine) cachedArabicVoices else cachedMainVoices
        val rawVoices = cachedPool ?: engine.voices?.toList()?.also { list ->
            if (isArabicEngine) cachedArabicVoices = list else cachedMainVoices = list
        }.orEmpty()

        // Prefer the device's already-active defaultVoice if it matches the language & is local & not stalled!
        // This guarantees 0ms voice-pack load latency and zero Google TTS background download hangs.
        val sysDefault = runCatching { engine.defaultVoice }.getOrNull()
        val allMatching = rawVoices.filter { voice ->
            if (voice.name in stalledVoiceNames) return@filter false
            val features = voice.features.orEmpty()
            val notInstalled = features.any {
                it.equals(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED, ignoreCase = true) ||
                    it.contains("notInstalled", ignoreCase = true) ||
                    it.contains("not_installed", ignoreCase = true) ||
                    it.contains("network", ignoreCase = true)
            }
            // Strictly exclude network voices AND high-latency/unpacked voices that trigger 3-5 min downloads!
            val isOfflineFast = !voice.isNetworkConnectionRequired &&
                !voice.name.contains("network", ignoreCase = true) &&
                voice.latency <= Voice.LATENCY_NORMAL
            !notInstalled && isOfflineFast && voice.locale.language.equals(locale.language, ignoreCase = true)
        }
        if (allMatching.isEmpty()) {
            return@runCatching if (sysDefault != null &&
                sysDefault.name !in stalledVoiceNames &&
                !sysDefault.isNetworkConnectionRequired &&
                sysDefault.locale.language.equals(locale.language, ignoreCase = true)
            ) sysDefault else null
        }

        val scored = allMatching.map { voice ->
            var s = scoreOfflineVoiceCandidate(
                voiceName = voice.name,
                featuresText = voice.features?.joinToString(" ").orEmpty(),
                voiceCountry = voice.locale.country,
                targetCountry = locale.country,
                quality = voice.quality,
                isNetworkRequired = voice.isNetworkConnectionRequired,
                wantFemale = wantFemale
            )
            // Strong bonus for the system's pre-warmed defaultVoice when gender/locale fit, avoiding cold voice loads
            if (sysDefault != null && voice.name == sysDefault.name) s += 260
            voice to s
        }.sortedByDescending { it.second }

        val bestScore = scored.first().second
        val topTier = scored.filter { it.second >= bestScore - 160 }.take(3).map { it.first }
        val pickIdx = (voiceOption.id.hashCode() and 0x7FFFFFFF) % topTier.size
        topTier[pickIdx]
    }.getOrNull()

    private fun parseSampleRate(mime: String): Int =
        Regex("rate=(\\d+)").find(mime)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: PCM_SAMPLE_RATE

    private fun stripWavHeaderIfPresent(data: ByteArray): ByteArray {
        return if (data.size > 44 &&
            data[0] == 'R'.code.toByte() &&
            data[1] == 'I'.code.toByte() &&
            data[2] == 'F'.code.toByte() &&
            data[3] == 'F'.code.toByte()
        ) {
            data.copyOfRange(44, data.size)
        } else {
            data
        }
    }

    private fun cacheFileFor(key: String): File {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(key.toByteArray())
            .take(16)
            .joinToString("") { "%02x".format(it) }
        return File(cacheDir, "v3_$digest.bin")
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
        _isPaused.value = false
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
        runCatching { arabicTts?.stop() }
        abandonPlaybackAudioFocus()
        _speakingItemId.value = null
        RuhZenaMediaNotificationManager.dismiss(
            appContext,
            RuhZenaMediaNotificationManager.AudioSource.SPEECH
        )
    }

    fun release() {
        stop()
        runCatching { tts?.shutdown() }
        runCatching { arabicTts?.shutdown() }
        runCatching { kokoroEngine.release() }
        tts = null
        ttsReady = false
        arabicTts = null
        arabicTtsReady = false
    }

    companion object {
        const val TTS_ENGINE_ONLINE_NEURAL = "ONLINE_NEURAL"
        const val TTS_ENGINE_OFFLINE_NATIVE = "OFFLINE_NATIVE"

        /**
         * Splits text into a very fast leading phrase (~80–100 chars) so the very first spoken
         * sentence begins within ~1 second, followed by clean natural sentences (~260–320 chars)
         * prefetched in parallel for uninterrupted human narration.
         */
        fun splitIntoLowLatencyChunks(
            text: String,
            firstChunkMax: Int = 95,
            nextChunkMax: Int = 290
        ): List<String> {
            val clean = text.trim()
            if (clean.length <= firstChunkMax) return listOf(clean)

            val rawSentences = clean
                .split(Regex("(?<=[.!?।؟\\n])\\s+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            val result = mutableListOf<String>()
            val current = StringBuilder()

            fun currentLimit() = if (result.isEmpty()) firstChunkMax else nextChunkMax

            for (sentence in rawSentences) {
                if (sentence.length > currentLimit()) {
                    if (current.isNotEmpty()) {
                        result.add(current.toString().trim())
                        current.clear()
                    }
                    // Break long clause on comma/semicolon/space
                    val words = sentence.split(Regex("\\s+"))
                    val buf = StringBuilder()
                    for (w in words) {
                        val lim = currentLimit()
                        if (buf.length + w.length + 1 > lim && buf.isNotEmpty()) {
                            result.add(buf.toString().trim())
                            buf.clear()
                        }
                        if (buf.isNotEmpty()) buf.append(' ')
                        buf.append(w)
                    }
                    if (buf.isNotEmpty()) {
                        result.add(buf.toString().trim())
                    }
                } else if (current.length + sentence.length + 1 > currentLimit() && current.isNotEmpty()) {
                    result.add(current.toString().trim())
                    current.clear()
                    current.append(sentence)
                } else {
                    if (current.isNotEmpty()) current.append(' ')
                    current.append(sentence)
                }
            }
            if (current.isNotEmpty()) {
                result.add(current.toString().trim())
            }
            return result.ifEmpty { listOf(clean) }
        }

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

        fun normalizeArabicWaqfForSpeech(input: String): String {
            if (input.isBlank()) return input
            var s = input
                // Strip Quranic stop/verse ornaments & parenthetical repetition counters
                .replace(Regex("[۝۞ۖۗۘۙۚۛۜ•]"), " ")
                .replace(Regex("\\(\\s*[٠-٩0-9]+\\s*\\)"), " ")
                // Normalize Quranic Dagger Alif (U+0670) so Android Arabic TTS reads natural long 'aa'
                .replace("إِلَٰهَ", "إِلَاهَ")
                .replace("إِلٰهَ", "إِلَاهَ")
                .replace("الرَّحْمَٰنِ", "الرَّحْمَانِ")
                .replace("الرَّحْمَٰنُ", "الرَّحْمَانُ")
                .replace("سُبْحَٰنَ", "سُبْحَانَ")
                .replace("هَٰذَا", "هَاذَا")
                .replace("هَٰذِهِ", "هَاذِهِ")
                .replace("ذَٰلِكَ", "ذَالِكَ")
                .replace("عَلَىٰ", "عَلَى")
                .replace("إِلَىٰ", "إِلَى")
                .replace("لَٰكِنْ", "لَاكِنْ")
                .replace("\u0670", "\u0627")
                .replace("\u0671", "\u0627")
                .replace(Regex("\\s+"), " ")
                .trim()

            // Apply clean Waqf (pausal sukun) at phrase/clause endings — including after shaddah (ّ)
            // so "اللَّهُ أَكْبَرُ" -> "اللَّهُ أَكْبَرْ" (Allahu Akbar, never Akbaru) and "سُبْحَانَ اللَّهِ" -> "سُبْحَانَ اللَّهْ"
            s = s.replace(Regex("([\u0621-\u064A]\u0651?)[\u064B-\u0650]+(?=\\s*([.,،؛:!؟\\n]|$))"), "$1\u0652")
            return s
        }

        data class SpeechScriptSegment(val text: String, val isArabic: Boolean)

        fun isArabicChar(ch: Char): Boolean =
            ch in '\u0600'..'\u06FF' ||
                ch in '\u0750'..'\u077F' ||
                ch in '\u08A0'..'\u08FF' ||
                ch in '\uFB50'..'\uFDFF' ||
                ch in '\uFE70'..'\uFEFF'

        fun containsArabicScript(text: String): Boolean = text.any { isArabicChar(it) }

        fun isPurelyArabic(text: String): Boolean {
            var hasArabic = false
            for (ch in text) {
                if (isArabicChar(ch)) {
                    hasArabic = true
                } else if (ch.isLetter()) {
                    return false
                }
            }
            return hasArabic
        }

        /**
         * Splits mixed English/Bangla + Arabic text into ordered runs so Arabic segments are
         * pronounced using authentic Arabic TTS instead of being passed to English-only voices.
         */
        fun splitArabicAndNonArabicSegments(text: String): List<SpeechScriptSegment> {
            val trimmed = text.trim()
            if (trimmed.isEmpty()) return emptyList()
            val segments = mutableListOf<SpeechScriptSegment>()
            val current = StringBuilder()
            var currentIsArabic: Boolean? = null

            fun flush() {
                val piece = current.toString().trim()
                if (piece.isNotEmpty() && piece.any { it.isLetterOrDigit() || isArabicChar(it) }) {
                    segments.add(SpeechScriptSegment(piece, currentIsArabic == true))
                }
                current.clear()
            }

            for (ch in trimmed) {
                val charIsArabic = isArabicChar(ch)
                val charIsNonArabicLetter = ch.isLetter() && !charIsArabic
                if (currentIsArabic == null) {
                    if (charIsArabic) currentIsArabic = true
                    else if (charIsNonArabicLetter) currentIsArabic = false
                    current.append(ch)
                } else if (charIsArabic && currentIsArabic == false) {
                    flush()
                    currentIsArabic = true
                    current.append(ch)
                } else if (charIsNonArabicLetter && currentIsArabic == true) {
                    flush()
                    currentIsArabic = false
                    current.append(ch)
                } else {
                    current.append(ch)
                }
            }
            flush()
            return segments
        }

        /**
         * Smart AI-to-Speech normalizer:
         * - Removes raw URLs, markdown table borders, fenced code blocks, and citation brackets
         * - Expands Quranic references like `2:255` -> `Surah 2, Ayah 255`
         * - Expands repetition counts like `33x` -> `33 times`
         * - Expands Islamic honorifics and applies Arabic Waqf pausal endings
         */
        fun normalizeAiTextForNaturalSpeech(rawMarkdown: String, isBangla: Boolean): String {
            if (rawMarkdown.isBlank()) return ""
            var s = rawMarkdown
                .replace(Regex("```[\\s\\S]*?```"), " ")
                .replace(Regex("https?://\\S+"), " ")
                .replace(Regex("^\\s*\\|?\\s*:?-{2,}:?(\\s*\\|\\s*:?-{2,}:?)*\\s*\\|?\\s*$", RegexOption.MULTILINE), " ")
                .replace("|", ", ")
                .replace(Regex("\\[\\d{1,2}]"), "")
                .replace(Regex("\\[ACTION:[^\\]]+]", RegexOption.IGNORE_CASE), "")

            s = stripMarkdownForSpeech(s)
            s = s.replace(Regex("\\b(1[01][0-4]|[1-9][0-9]?):([1-9][0-9]{0,2})\\b")) { m ->
                val surah = m.groupValues[1]
                val ayah = m.groupValues[2]
                if (isBangla) "সূরা $surah, আয়াত $ayah" else "Surah $surah, Ayah $ayah"
            }
            s = s.replace(Regex("\\b(\\d{1,3})x\\b", RegexOption.IGNORE_CASE)) { m ->
                val count = m.groupValues[1]
                if (isBangla) "$count বার" else "$count times"
            }
            s = expandIslamicHonorificsForSpeech(s, isBangla)
            s = normalizeArabicWaqfForSpeech(s)
            return s.replace(Regex("\\s+"), " ").trim()
        }

        fun buildOfflineSmartSummary(cleanText: String): String {
            val sanitized = normalizeAiTextForNaturalSpeech(cleanText, isBangla = cleanText.any { it in '\u0980'..'\u09FF' })
            val sentences = sanitized
                .split(Regex("(?<=[.!?।؟])\\s+"))
                .map { it.trim() }
                .filter { it.length >= 16 }
            if (sentences.isEmpty()) return sanitized.take(360)
            return sentences.take(3).joinToString(" ").take(480)
        }

        fun resolveLocaleCandidatesForText(
            text: String,
            preferredLanguageCode: String = "AUTO",
            isBanglaDefault: Boolean = false,
            preferredAccent: String = "US"
        ): List<Locale> {
            val englishPrimary = if (preferredAccent.equals("UK", ignoreCase = true)) Locale.UK else Locale.US
            val englishSecondary = if (preferredAccent.equals("UK", ignoreCase = true)) Locale.US else Locale.UK

            val banglaCount = text.count { it in '\u0980'..'\u09FF' }
            val devanagariCount = text.count { it in '\u0900'..'\u097F' }
            val cyrillicCount = text.count { it in '\u0400'..'\u04FF' }
            if (banglaCount >= 6) {
                return listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("bn"), englishPrimary)
            }
            if (devanagariCount >= 6) {
                return listOf(Locale("hi", "IN"), Locale("hi"), englishPrimary)
            }
            if (cyrillicCount >= 6) {
                return listOf(Locale("ru", "RU"), Locale("ru"), englishPrimary)
            }

            val code = preferredLanguageCode.trim().lowercase(Locale.US)
            if (code.isNotBlank() && code != "auto") {
                val base = code.substringBefore("-").substringBefore("_")
                return when (base) {
                    "en" -> listOf(englishPrimary, englishSecondary, Locale.ENGLISH)
                    "bn" -> listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("bn"), englishPrimary)
                    "ar" -> listOf(Locale("ar", "SA"), Locale("ar", "EG"), Locale("ar"), englishPrimary)
                    "ur" -> listOf(Locale("ur", "PK"), Locale("ur", "IN"), Locale("ur"), englishPrimary)
                    "hi" -> listOf(Locale("hi", "IN"), Locale("hi"), englishPrimary)
                    "tr" -> listOf(Locale("tr", "TR"), Locale("tr"), englishPrimary)
                    "id" -> listOf(Locale("id", "ID"), Locale("id"), englishPrimary)
                    "ms" -> listOf(Locale("ms", "MY"), Locale("ms"), englishPrimary)
                    "fr" -> listOf(Locale.FRANCE, Locale.FRENCH, englishPrimary)
                    "es" -> listOf(Locale("es", "ES"), Locale("es", "MX"), Locale("es"), englishPrimary)
                    "de" -> listOf(Locale.GERMANY, Locale.GERMAN, englishPrimary)
                    else -> listOf(Locale(base), englishPrimary, Locale.ENGLISH)
                }
            }

            return if (isBanglaDefault && banglaCount > 0) {
                listOf(Locale("bn", "BD"), Locale("bn", "IN"), Locale("bn"), englishPrimary)
            } else {
                listOf(englishPrimary, englishSecondary, Locale.ENGLISH)
            }
        }

        /**
         * Scores Android TTS voice candidates so zero-latency offline local voices ALWAYS beat
         * cloud network voices (which cause 4–5 second stalls and fail offline).
         */
        fun scoreOfflineVoiceCandidate(
            voiceName: String,
            featuresText: String,
            voiceCountry: String,
            targetCountry: String,
            quality: Int,
            isNetworkRequired: Boolean,
            wantFemale: Boolean
        ): Int {
            val maleTokens = listOf(
                "male", "-m-", "_m_", "x-tpd", "x-iom", "x-iol", "x-gbb", "x-gbd",
                "x-bnd", "x-bnm", "x-ard", "x-arm", "x-sfb", "x-sfm", "x-aud", "x-inm"
            )
            val femaleTokens = listOf(
                "female", "-f-", "_f_", "x-sfg", "x-tpf", "x-iob", "x-iog", "x-gba", "x-gbc",
                "x-bnf", "x-bna", "x-arf", "x-ara", "x-inf", "x-auf", "x-tpc"
            )
            var score = quality
            val n = voiceName.lowercase(Locale.US)
            val combined = "$n ${featuresText.lowercase(Locale.US)}"

            // Mandatory offline preference: local voices always outrank network voices
            val isNetworkVoice = isNetworkRequired || combined.contains("network")
            if (isNetworkVoice) score -= 2500 else score += 1200
            if (combined.contains("local")) score += 180

            val looksMale = maleTokens.any { combined.contains(it) } && !combined.contains("female")
            val looksFemale = femaleTokens.any { combined.contains(it) }
            if (wantFemale) {
                if (looksFemale) score += 450
                if (looksMale) score -= 450
            } else {
                if (looksMale) score += 450
                if (looksFemale) score -= 450
            }

            if (voiceCountry.equals(targetCountry, ignoreCase = true)) score += 90
            if (quality >= Voice.QUALITY_VERY_HIGH) score += 140
            else if (quality >= Voice.QUALITY_HIGH) score += 90
            return score
        }
    }
}

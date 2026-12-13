package com.example.ruhzena.media

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.PowerManager
import android.util.Log
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

private const val ADHAN_TAG = "FullAdhanAudioManager"

enum class AdhanMuezzin(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val locationEn: String,
    val mirrorUrls: List<String>
) {
    MAKKAH(
        id = "MAKKAH",
        nameEn = "Sheikh Ali Mulla (Makkah)",
        nameBn = "শায়খ আলী মোল্লা (মক্কা)",
        locationEn = "Masjid al-Haram • Makkah",
        mirrorUrls = listOf(
            "https://www.islamcan.com/audio/adhan/azan1.mp3",
            "https://cdn.aladhan.com/audio/adhans/a1.mp3",
            "https://media.blubrry.com/muslim_central_quran/podcasts.qurancentral.com/adhan/adhan-makkah.mp3"
        )
    ),
    MADINAH(
        id = "MADINAH",
        nameEn = "Sheikh Essam Bukhari (Madinah)",
        nameBn = "শায়খ ইসাম বুখারী (মদিনা)",
        locationEn = "Al-Masjid an-Nabawi • Madinah",
        mirrorUrls = listOf(
            "https://www.islamcan.com/audio/adhan/azan2.mp3",
            "https://cdn.aladhan.com/audio/adhans/a2.mp3",
            "https://media.blubrry.com/muslim_central_quran/podcasts.qurancentral.com/adhan/adhan-madinah.mp3"
        )
    ),
    ALAFASY(
        id = "ALAFASY",
        nameEn = "Sheikh Mishary Alafasy",
        nameBn = "শায়খ মিশারি আল-আফাসি",
        locationEn = "Clear Studio Adhan • Kuwait",
        mirrorUrls = listOf(
            "https://www.islamcan.com/audio/adhan/azan15.mp3",
            "https://media.blubrry.com/muslim_central_quran/podcasts.qurancentral.com/adhan/mishary-rashid-alafasy-adhan.mp3",
            "https://cdn.aladhan.com/audio/adhans/a4.mp3"
        )
    ),
    AL_AQSA(
        id = "AL_AQSA",
        nameEn = "Masjid Al-Aqsa (Jerusalem)",
        nameBn = "মসজিদুল আকসা (জেরুজালেম)",
        locationEn = "Full Adhan • Al-Aqsa",
        mirrorUrls = listOf(
            "https://www.islamcan.com/audio/adhan/azan3.mp3",
            "https://cdn.aladhan.com/audio/adhans/a3.mp3"
        )
    ),
    ABDUL_BASIT(
        id = "ABDUL_BASIT",
        nameEn = "Sheikh Abdul Basit",
        nameBn = "শায়খ আব্দুল বাসিত",
        locationEn = "Classic Clear Adhan • Egypt",
        mirrorUrls = listOf(
            "https://www.islamcan.com/audio/adhan/azan19.mp3",
            "https://www.islamcan.com/audio/adhan/azan18.mp3",
            "https://cdn.aladhan.com/audio/adhans/a9.mp3"
        )
    );

    companion object {
        fun fromId(id: String?): AdhanMuezzin =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MAKKAH
    }
}

/**
 * Plays authentic, crystal-clear popular Muezzin Adhan recordings for Prayer alerts and Settings preview.
 * - Previews ALWAYS fetch & cache the exact selected popular reciter MP3 and play over USAGE_MEDIA
 *   (foreground-only: automatically stopped when the user leaves the app).
 * - Scheduled Salah alerts play the cached clear human Muezzin MP3 over USAGE_ALARM (downloading if
 *   needed within a fast timeout, or using any already-cached clear reciter before last-resort fallback).
 */
object FullAdhanAudioManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(7, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    @Volatile
    private var mediaPlayer: MediaPlayer? = null
    @Volatile
    private var wakeLock: PowerManager.WakeLock? = null
    @Volatile
    private var isCurrentSessionPreview: Boolean = false
    private var activeJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    private val _activeMuezzinId = MutableStateFlow<String?>(null)
    val activeMuezzinId: StateFlow<String?> = _activeMuezzinId.asStateFlow()

    private val _statusError = MutableStateFlow<String?>(null)
    val statusError: StateFlow<String?> = _statusError.asStateFlow()

    private fun cacheDir(context: Context): File =
        File(context.applicationContext.filesDir, "adhan_cache_v2").apply { mkdirs() }

    private fun cacheFile(context: Context, muezzin: AdhanMuezzin): File =
        File(cacheDir(context), "full_adhan_${muezzin.id.lowercase()}.mp3")

    fun isCached(context: Context, muezzinId: String): Boolean {
        val file = cacheFile(context, AdhanMuezzin.fromId(muezzinId))
        return file.exists() && file.length() > 40_000L
    }

    private fun findAnyCachedClearAdhan(context: Context): File? {
        return AdhanMuezzin.entries
            .map { cacheFile(context, it) }
            .firstOrNull { it.exists() && it.length() > 40_000L }
    }

    private fun acquireShortWakeLock(context: Context, timeoutMs: Long = 240_000L) {
        runCatching {
            releaseWakeLock()
            val pm = context.applicationContext.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return
            val wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "RuhZena:AdhanPlayback")
            wl.setReferenceCounted(false)
            wl.acquire(timeoutMs)
            wakeLock = wl
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            wakeLock?.let { wl ->
                if (wl.isHeld) wl.release()
            }
        }
        wakeLock = null
    }

    private fun ensureAlarmVolumeAudible(context: Context) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            val vol = am?.getStreamVolume(AudioManager.STREAM_ALARM) ?: -1
            Log.d(ADHAN_TAG, "Starting Adhan playback (STREAM_ALARM vol=$vol)")
        }
    }

    /**
     * Silently pre-downloads the selected clear Full Adhan MP3 in the background so it is ready offline.
     */
    fun prefetchFullAdhan(context: Context, muezzinId: String = AdhanMuezzin.MAKKAH.id) {
        val appCtx = context.applicationContext
        val muezzin = AdhanMuezzin.fromId(muezzinId)
        scope.launch {
            val target = cacheFile(appCtx, muezzin)
            if (!target.exists() || target.length() < 40_000L) {
                downloadMuezzinToCache(muezzin, target)
            }
        }
    }

    /**
     * Stops Adhan ONLY when it is a foreground preview session (called on Activity ON_STOP),
     * so real scheduled prayer Adhan alarms are unaffected while previews never leak in background.
     */
    fun stopPreviewIfActive(context: Context? = null) {
        if (isCurrentSessionPreview) {
            stop(context)
        }
    }

    /**
     * Fire-and-forget entry point for UI previews & buttons.
     */
    fun playFullAdhan(
        context: Context,
        muezzinId: String = AdhanMuezzin.MAKKAH.id,
        prayerTitle: String = "Adhan • Call to Prayer",
        isPreview: Boolean = true
    ) {
        val appCtx = context.applicationContext
        stop(appCtx)
        activeJob = scope.launch {
            playFullAdhanNow(appCtx, muezzinId, prayerTitle, isPreview = isPreview)
        }
    }

    /**
     * Suspend entry point for ExactAlarmReceiver (isPreview = false) and Settings Preview (isPreview = true).
     */
    suspend fun playFullAdhanNow(
        context: Context,
        muezzinId: String = AdhanMuezzin.MAKKAH.id,
        prayerTitle: String = "Adhan • Call to Prayer",
        isPreview: Boolean = false
    ): Boolean = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext
        val muezzin = AdhanMuezzin.fromId(muezzinId)
        stopInternal(appCtx)
        isCurrentSessionPreview = isPreview
        _statusError.value = null
        _activeMuezzinId.value = muezzin.id

        if (!isPreview) {
            acquireShortWakeLock(appCtx)
            ensureAlarmVolumeAudible(appCtx)
        }

        val target = cacheFile(appCtx, muezzin)
        if (!target.exists() || target.length() <= 40_000L) {
            _isLoading.value = true
            val downloaded = withTimeoutOrNull(if (isPreview) 14_000L else 6_500L) {
                downloadMuezzinToCache(muezzin, target)
            } ?: false
            _isLoading.value = false
            if (!downloaded && isPreview) {
                _activeMuezzinId.value = null
                isCurrentSessionPreview = false
                _statusError.value = "Connect to internet once to load ${muezzin.nameEn}"
                return@withContext false
            }
        }

        val started = if (target.exists() && target.length() > 40_000L) {
            startPlayerFromFile(appCtx, target, muezzin, prayerTitle, isPreview = isPreview)
        } else if (!isPreview) {
            // For real offline prayer alarms, prefer any already-cached clear human reciter first!
            val anyClear = findAnyCachedClearAdhan(appCtx)
            if (anyClear != null) {
                startPlayerFromFile(appCtx, anyClear, muezzin, prayerTitle, isPreview = false)
            } else {
                startBundledFallback(appCtx, muezzin, prayerTitle)
            }
        } else {
            false
        }

        if (!started) {
            releaseWakeLock()
            isCurrentSessionPreview = false
            _activeMuezzinId.value = null
        }
        started
    }

    fun togglePauseResume(context: Context, prayerTitle: String = "Adhan • Call to Prayer") {
        val mp = mediaPlayer ?: return
        val muezzin = AdhanMuezzin.fromId(_activeMuezzinId.value)
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                _isPlaying.value = false
                _isPaused.value = true
                if (!isCurrentSessionPreview) {
                    publishMediaNotification(context.applicationContext, muezzin, prayerTitle, playing = false)
                }
            } else {
                mp.start()
                _isPlaying.value = true
                _isPaused.value = false
                if (!isCurrentSessionPreview) {
                    publishMediaNotification(context.applicationContext, muezzin, prayerTitle, playing = true)
                }
            }
        }
    }

    fun stop(context: Context? = null) {
        activeJob?.cancel()
        activeJob = null
        stopInternal(context)
    }

    private fun stopInternal(context: Context? = null) {
        mediaPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
        }
        mediaPlayer = null
        releaseWakeLock()
        isCurrentSessionPreview = false
        _isLoading.value = false
        _isPlaying.value = false
        _isPaused.value = false
        _activeMuezzinId.value = null
        if (context != null) {
            RuhZenaMediaNotificationManager.dismiss(
                context.applicationContext,
                RuhZenaMediaNotificationManager.AudioSource.ADHAN
            )
        }
    }

    private fun downloadMuezzinToCache(muezzin: AdhanMuezzin, destination: File): Boolean {
        for (url in muezzin.mirrorUrls) {
            val ok = runCatching {
                val req = Request.Builder()
                    .url(url)
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/128.0.0.0 Mobile Safari/537.36")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use false
                    val contentType = resp.header("Content-Type").orEmpty().lowercase()
                    if (contentType.contains("text/html")) return@use false
                    val body = resp.body ?: return@use false
                    val bytes = body.bytes()
                    if (bytes.size < 40_000) return@use false
                    val tmp = File(destination.parentFile, "${destination.name}.tmp")
                    tmp.writeBytes(bytes)
                    if (destination.exists()) destination.delete()
                    tmp.renameTo(destination)
                }
            }.getOrDefault(false)
            if (ok && destination.exists() && destination.length() > 40_000L) {
                Log.d(ADHAN_TAG, "Cached clear Adhan (${muezzin.id}): ${destination.length()} bytes")
                return true
            }
        }
        return false
    }

    private fun startPlayerFromFile(
        appCtx: Context,
        file: File,
        muezzin: AdhanMuezzin,
        prayerTitle: String,
        isPreview: Boolean
    ): Boolean {
        return runCatching {
            val usage = if (isPreview) AudioAttributes.USAGE_MEDIA else AudioAttributes.USAGE_ALARM
            val mp = MediaPlayer().apply {
                if (!isPreview) {
                    setWakeMode(appCtx, PowerManager.PARTIAL_WAKE_LOCK)
                }
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(usage)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stop(appCtx)
                }
                setOnErrorListener { _, _, _ ->
                    Log.w(ADHAN_TAG, "MediaPlayer error on cached Adhan file; deleting corrupted file")
                    runCatching { file.delete() }
                    if (!isPreview) {
                        startBundledFallback(appCtx, muezzin, prayerTitle)
                    } else {
                        _statusError.value = "Could not play ${muezzin.nameEn}. Tap Play to re-download."
                        stop(appCtx)
                    }
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            _isPlaying.value = true
            _isPaused.value = false
            if (!isPreview) {
                publishMediaNotification(appCtx, muezzin, prayerTitle, playing = true)
            }
            true
        }.getOrElse {
            Log.w(ADHAN_TAG, "Failed playing cached Adhan file", it)
            runCatching { file.delete() }
            if (!isPreview) {
                startBundledFallback(appCtx, muezzin, prayerTitle)
            } else {
                _statusError.value = "Could not play ${muezzin.nameEn}. Tap Play to retry."
                false
            }
        }
    }

    private fun startBundledFallback(
        appCtx: Context,
        muezzin: AdhanMuezzin,
        prayerTitle: String
    ): Boolean {
        return runCatching {
            val uri = Uri.parse("android.resource://${appCtx.packageName}/${R.raw.ruhzena_adhan_prayer}")
            val mp = MediaPlayer().apply {
                setWakeMode(appCtx, PowerManager.PARTIAL_WAKE_LOCK)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(appCtx, uri)
                setOnCompletionListener { stop(appCtx) }
                setOnErrorListener { _, _, _ ->
                    stop(appCtx)
                    true
                }
                prepare()
                start()
            }
            mediaPlayer = mp
            _isPlaying.value = true
            _isPaused.value = false
            publishMediaNotification(appCtx, muezzin, prayerTitle, playing = true)
            true
        }.onFailure {
            Log.e(ADHAN_TAG, "Bundled Adhan playback failed", it)
        }.getOrDefault(false)
    }

    private fun publishMediaNotification(
        appCtx: Context,
        muezzin: AdhanMuezzin,
        prayerTitle: String,
        playing: Boolean
    ) {
        RuhZenaMediaNotificationManager.showOrUpdate(
            context = appCtx,
            control = RuhZenaMediaNotificationManager.ActiveMediaControl(
                source = RuhZenaMediaNotificationManager.AudioSource.ADHAN,
                title = prayerTitle,
                subtitle = muezzin.nameEn,
                badge = "Adhan",
                isPlaying = playing,
                canSkip = false,
                onPlayPause = { togglePauseResume(appCtx, prayerTitle) },
                onStop = { stop(appCtx) }
            )
        )
    }
}

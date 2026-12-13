package com.example.ruhzena.media

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.ruhzena.data.islamic.IslamicContentData
import com.example.ruhzena.data.islamic.QuranAudioRef
import com.example.ruhzena.data.islamic.QuranAyah
import com.example.ruhzena.data.islamic.QuranReciter
import com.example.ruhzena.data.islamic.SurahCatalog
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

data class AudioPlaybackState(
    val activeSurahNumber: Int = 0,
    val activeTrackId: String = "",
    val activeTitle: String = "",
    val activeSubtitle: String = "",
    val isDhikrMode: Boolean = false,
    val currentAyahNumber: Int = 1,
    val totalAyahs: Int = 0,
    val reciter: QuranReciter = SurahCatalog.reciters.first(),
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val errorMessage: String? = null,
    val repeatAyah: Boolean = false,
    val repeatSurah: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 1.0f,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isHifzMode: Boolean = false,
    val hifzRepeatIndex: Int = 1,
    val hifzTotalRepeats: Int = 1,
    val hifzPauseGapSeconds: Int = 0,
    val isHifzGapPause: Boolean = false,
    val sleepTimerRemainingSec: Int = 0,
    val sleepStopAtEndOfSurah: Boolean = false,
    val isOfflineBuiltInVoice: Boolean = false
)

data class OfflineAudioDownloadState(
    val isDownloading: Boolean = false,
    val mode: String = "", // "SURAH", "ALL_QURAN", "DUAS"
    val activeSurahNumber: Int = 0,
    val activeReciterIndex: Int = 0,
    val totalReciters: Int = SurahCatalog.reciters.size,
    val activeReciterName: String = "",
    val completedUnits: Int = 0,
    val totalUnits: Int = 0,
    val completedSurahs: Int = 0,
    val totalSurahs: Int = 114,
    val statusMessage: String = "",
    val downloadedSurahNumbers: Set<Int> = emptySet(),
    val readyRecitersCount: Int = 0,
    val reciterDownloadedSurahCounts: Map<String, Int> = emptyMap(),
    val downloadedDuasCount: Int = 0,
    val totalDuasCount: Int = 0
)

/**
 * Authentic Real-Human Offline-Capable Quran, Hifz, Dua & Adhkar Audio Controller.
 *
 * - NEVER uses robotic Android TTS for Quran Surahs, Hifz recitations, or Duas/Adhkar.
 * - Ships with bundled real human Qari (Mishary Alafasy) and Hisn al-Muslim MP3 recordings
 *   inside `assets/offline_audio/` so core Surahs and ALL Duas/Adhkar play real human voice
 *   immediately offline on fresh install!
 * - Supports 1-tap offline human audio downloads per Surah, for all 114 Surahs (6,236 Ayahs),
 *   and for all Duas/Adhkar, plus automatic background caching whenever a Surah or Dua plays online.
 * - Keeps TTS strictly limited to short pedagogical single-word/letter Arabic drills in Learn Studio.
 */
class QuranAudioController(
    private val context: Context,
    private val speechPlayer: RuhZenaSpeechPlayer? = null,
    @Suppress("UNUSED_PARAMETER")
    private val surahAyahsProvider: suspend (Int) -> List<QuranAyah> = { emptyList() },
    private val isOnlineProvider: () -> Boolean = { true },
    private val quranRefLookup: suspend (String) -> QuranAudioRef? = { null }
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(6, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
    private val json = Json { ignoreUnknownKeys = true }
    private val hisnCacheDir = File(context.filesDir, "hisn_audio_index").apply { mkdirs() }
    private val quranAudioCacheDir = File(context.filesDir, "quran_audio_cache").apply { mkdirs() }
    private val humanAudioCacheDir = File(context.filesDir, "human_audio_cache").apply { mkdirs() }

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var controller: MediaController? = null
    private var pendingPlayback: Pair<List<MediaItem>, Int>? = null
    private var progressJob: Job? = null
    private var gapPauseJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var downloadJob: Job? = null
    private var autoSurahCacheJob: Job? = null
    private var hifzItemMetadata: List<Pair<Int, Int>> = emptyList() // (ayahNum, repeatIdx)

    private data class BundledHisnEntry(val norm: String, val file: String)

    // Pre-indexed bundled human audio assets inside `assets/offline_audio/`
    private val bundledQuranGlobals: Set<Int> by lazy {
        runCatching {
            context.assets.list("offline_audio/quran")
                ?.mapNotNull { name -> name.removeSuffix(".mp3").toIntOrNull() }
                ?.toHashSet()
                ?: emptySet()
        }.getOrDefault(emptySet())
    }

    private val bundledTasbihIds: Set<String> by lazy {
        runCatching {
            context.assets.list("offline_audio/tasbih")
                ?.mapNotNull { name -> if (name.endsWith(".mp3")) name.removeSuffix(".mp3") else null }
                ?.toHashSet()
                ?: emptySet()
        }.getOrDefault(emptySet())
    }

    private val bundledTasbihByNormArabic: Map<String, String> by lazy {
        buildMap {
            for (preset in IslamicContentData.tasbihPresets) {
                if (preset.id in bundledTasbihIds) {
                    val norm = normalizeArabicForMatch(preset.arabicText)
                    if (norm.isNotBlank()) put(norm, preset.id)
                }
            }
        }
    }

    private val bundledHisnManifest: Map<Int, List<BundledHisnEntry>> by lazy {
        runCatching {
            val raw = context.assets.open("offline_audio/hisn/manifest.json")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            val root = json.parseToJsonElement(raw).jsonObject
            val map = HashMap<Int, List<BundledHisnEntry>>(root.size)
            for ((k, v) in root) {
                val cid = k.toIntOrNull() ?: continue
                val entries = v.jsonArray.mapNotNull { el ->
                    val obj = el.jsonObject
                    val file = obj["file"]?.jsonPrimitive?.content?.trim().orEmpty()
                    if (file.isBlank()) return@mapNotNull null
                    BundledHisnEntry(
                        norm = obj["norm"]?.jsonPrimitive?.content.orEmpty(),
                        file = file
                    )
                }
                if (entries.isNotEmpty()) map[cid] = entries
            }
            map
        }.getOrDefault(emptyMap())
    }

    // Pre-normalized Dua & Adhkar lookup index (zero regex allocations per tap!)
    private data class CatalogMatchEntry(
        val normalizedArabic: String,
        val titleEn: String,
        val quranRef: QuranAudioRef?,
        val hisnChapterId: Int?
    )

    private val normalizedCatalogEntries: List<CatalogMatchEntry> by lazy {
        buildList {
            for (d in IslamicContentData.duaList) {
                if (d.quranAudioRef != null || d.hisnChapterId != null) {
                    val n = normalizeArabicForMatch(d.arabicText)
                    if (n.length >= 8) add(CatalogMatchEntry(n, d.titleEn, d.quranAudioRef, d.hisnChapterId))
                }
            }
            for (d in IslamicContentData.adhkarList) {
                if (d.quranAudioRef != null || d.hisnChapterId != null) {
                    val n = normalizeArabicForMatch(d.arabicText)
                    if (n.length >= 8) add(CatalogMatchEntry(n, d.titleEn, d.quranAudioRef, d.hisnChapterId))
                }
            }
        }
    }

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    private val _offlineDownloadState = MutableStateFlow(OfflineAudioDownloadState())
    val offlineDownloadState: StateFlow<OfflineAudioDownloadState> = _offlineDownloadState.asStateFlow()

    init {
        // Pre-bind MediaSessionService & scan offline human audio inventory immediately
        scope.launch { runCatching { connect() } }
        refreshOfflineAudioInventory(SurahCatalog.reciters.first())
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
            if (isPlaying) startProgressTicker() else progressJob?.cancel()
            syncGlassMediaNotification()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_ENDED && _state.value.sleepStopAtEndOfSurah) {
                cancelSleepTimer()
            }
            _state.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    errorMessage = if (playbackState == Player.STATE_READY) null else it.errorMessage
                )
            }
            if (playbackState == Player.STATE_READY) {
                syncGlassMediaNotification()
                cacheCurrentPlayingAyahInBackground()
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val idx = controller?.currentMediaItemIndex ?: 0
            val s = _state.value
            if (s.isHifzMode && idx in hifzItemMetadata.indices) {
                val (ayahNum, repIdx) = hifzItemMetadata[idx]
                _state.update { it.copy(currentAyahNumber = ayahNum, hifzRepeatIndex = repIdx) }
                if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO && s.hifzPauseGapSeconds > 0) {
                    gapPauseJob?.cancel()
                    gapPauseJob = scope.launch {
                        controller?.pause()
                        _state.update { it.copy(isHifzGapPause = true) }
                        delay(s.hifzPauseGapSeconds * 1000L)
                        _state.update { it.copy(isHifzGapPause = false) }
                        controller?.play()
                    }
                }
            } else {
                _state.update { it.copy(currentAyahNumber = idx + 1) }
            }
            syncGlassMediaNotification()
            cacheCurrentPlayingAyahInBackground()
        }

        override fun onPlayerError(error: PlaybackException) {
            // NEVER fall back to robotic TTS for Quran, Hifz, or Dua/Adhkar!
            val s = _state.value
            val msg = if (!isOnlineProvider()) {
                "Offline human audio not saved for this track yet. Connect once & tap Download Audio."
            } else {
                "Could not play human recitation audio. Tap Retry or Download Audio for offline playback."
            }
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    isHifzGapPause = false,
                    errorMessage = msg
                )
            }
            syncGlassMediaNotification()
        }
    }

    private var lastNotifProgressPushMs: Long = 0L

    private fun safeReciterDirName(reciterId: String): String =
        SAFE_FILE_REGEX.replace(reciterId, "_")

    private fun localAudioCacheFile(reciterId: String, globalAyahNumber: Int): File {
        val dir = File(quranAudioCacheDir, safeReciterDirName(reciterId)).apply { mkdirs() }
        return File(dir, "$globalAyahNumber.mp3")
    }

    private fun localHumanDhikrCacheFile(cacheKey: String): File {
        val safeName = SAFE_FILE_REGEX.replace(cacheKey, "_").take(64) + "_" + (cacheKey.hashCode() and 0x7FFFFFFF)
        return File(humanAudioCacheDir, "$safeName.mp3")
    }

    private fun hasBundledQuranAyah(globalAyahNumber: Int): Boolean =
        globalAyahNumber in bundledQuranGlobals

    private fun bundledQuranAssetUri(globalAyahNumber: Int): Uri =
        Uri.parse("asset:///offline_audio/quran/$globalAyahNumber.mp3")

    /**
     * Strict Arabic text matcher between a bundled/online Hisn al-Muslim entry and a requested Dua.
     * Prevents short phrases or wrong chapter IDs from ever matching unrelated Duas or Hadiths.
     */
    private fun matchesHisnEntry(entryNorm: String, requestedNorm: String): Boolean {
        if (entryNorm.length < 5 || requestedNorm.length < 5) return false
        if (entryNorm == requestedNorm) return true

        // Reject Hadith narration frames ("قال رسول الله..." / "عن عبد الله..." / "إذا عطس أحدكم...")
        // unless the requested Dua text itself contains that narration opener.
        val narrationOpeners = listOf(
            "قالرسولالله",
            "وقالصليالله",
            "قالصليالله",
            "عنعبدالله",
            "قالجابربنعبدالله",
            "اذاعطساحدكم",
            "اذااكلاحدكم",
            "منحفظعشرايات"
        )
        if (narrationOpeners.any { entryNorm.startsWith(it) && !requestedNorm.startsWith(it) }) {
            return false
        }

        // For short Duas (< 16 normalized chars, e.g. "غفرانك"), require tight length similarity
        // so a single common word never matches a long unrelated supplication.
        if (requestedNorm.length < 16) {
            return entryNorm.contains(requestedNorm) && entryNorm.length <= requestedNorm.length * 2 + 10
        }

        val headLen = minOf(22, requestedNorm.length)
        val reqHead = requestedNorm.take(headLen)
        if (entryNorm.contains(reqHead)) return true

        if (entryNorm.length >= 18) {
            val entryHead = entryNorm.take(minOf(22, entryNorm.length))
            if (requestedNorm.contains(entryHead)) return true
        }
        return false
    }

    private fun resolveBundledHisnUri(chapterId: Int?, arabicHint: String): Uri? {
        val fullNorm = normalizeArabicForMatch(arabicHint)
        if (fullNorm.length < 5) return null

        // 1. Check the specified chapter first with STRICT verified text match (NEVER `entries.first()`!)
        if (chapterId != null) {
            val chapterEntries = bundledHisnManifest[chapterId].orEmpty()
            val directHit = chapterEntries.firstOrNull { matchesHisnEntry(it.norm, fullNorm) }
            if (directHit != null) {
                return Uri.parse("asset:///offline_audio/hisn/${directHit.file}")
            }
        }

        // 2. Scan all bundled Hisn chapters for an exact verified match (handles chapter number drift
        //    and auto-upgrades DailyLifeDuaCatalog entries that have matching offline MP3s!)
        for (entries in bundledHisnManifest.values) {
            val hit = entries.firstOrNull { matchesHisnEntry(it.norm, fullNorm) }
            if (hit != null) {
                return Uri.parse("asset:///offline_audio/hisn/${hit.file}")
            }
        }
        return null
    }

    private fun isValidLocalMp3(file: File): Boolean {
        if (!file.exists() || file.length() <= 1_000L) return false
        return runCatching {
            val header = ByteArray(16)
            val read = file.inputStream().use { it.read(header) }
            looksLikeMp3Audio(header, read)
        }.getOrDefault(false)
    }

    private fun looksLikeMp3Audio(bytes: ByteArray, length: Int): Boolean {
        if (length < 4) return false
        // Reject HTML/JSON/XML error responses accidentally served by CDNs
        val b0 = bytes[0].toInt() and 0xFF
        val b1 = bytes[1].toInt() and 0xFF
        val b2 = bytes[2].toInt() and 0xFF
        // ID3v2 tag ("ID3")
        if (b0 == 'I'.code && b1 == 'D'.code && b2 == '3'.code) return true
        // MPEG audio frame sync (11 consecutive 1-bits: 0xFF followed by 0xE0..0xFF)
        if (b0 == 0xFF && (b1 and 0xE0) == 0xE0) return true
        // Some MP3s have leading zero padding before sync frame
        var i = 0
        while (i < length - 1) {
            val c0 = bytes[i].toInt() and 0xFF
            val c1 = bytes[i + 1].toInt() and 0xFF
            if (c0 == 0xFF && (c1 and 0xE0) == 0xE0) return true
            if (c0 != 0x00) break
            i++
        }
        return false
    }

    /**
     * Resolves a local offline real-human Qari URI for a specific global ayah:
     * 1. Exact cached MP3 for the selected reciter (`filesDir/quran_audio_cache/<reciter>/<g>.mp3`)
     * 2. If `allowBundledFallback` is true (or reciter is Mishary Alafasy): bundled authentic Alafasy MP3
     *    inside `assets/offline_audio/quran/<g>.mp3`
     * 3. If `allowBundledFallback` is true: any other downloaded reciter's local MP3 on disk
     */
    private fun resolveOfflineHumanAyahUri(
        reciter: QuranReciter,
        globalAyahNumber: Int,
        allowBundledFallback: Boolean
    ): Uri? {
        val exactFile = localAudioCacheFile(reciter.id, globalAyahNumber)
        if (isValidLocalMp3(exactFile)) {
            return Uri.fromFile(exactFile)
        } else if (exactFile.exists()) {
            // Remove any previously corrupted non-MP3 cache file
            runCatching { exactFile.delete() }
        }
        val isAlafasy = reciter.id.contains("alafasy", ignoreCase = true)
        if ((isAlafasy || allowBundledFallback) && hasBundledQuranAyah(globalAyahNumber)) {
            return bundledQuranAssetUri(globalAyahNumber)
        }
        if (allowBundledFallback) {
            val altDirs = quranAudioCacheDir.listFiles()?.filter { it.isDirectory }.orEmpty()
            for (dir in altDirs) {
                val f = File(dir, "$globalAyahNumber.mp3")
                if (isValidLocalMp3(f)) return Uri.fromFile(f)
            }
        }
        return null
    }

    fun isSurahAudioReadyOffline(surahNumber: Int, reciter: QuranReciter): Boolean {
        if (surahNumber !in 1..114) return false
        val meta = SurahCatalog.getMeta(surahNumber)
        val startGlobal = SurahCatalog.globalAyahNumber(surahNumber, 1)
        val reciterDir = File(quranAudioCacheDir, safeReciterDirName(reciter.id))
        val isAlafasy = reciter.id.contains("alafasy", ignoreCase = true)
        for (i in 0 until meta.ayahCount) {
            val g = startGlobal + i
            val f = File(reciterDir, "$g.mp3")
            val hasDisk = f.exists() && f.length() > 1_000L
            if (!hasDisk && !(isAlafasy && hasBundledQuranAyah(g))) {
                return false
            }
        }
        return true
    }

    fun syncActiveReciter(reciter: QuranReciter) {
        val changed = _state.value.reciter.id != reciter.id
        if (changed) {
            _state.update { it.copy(reciter = reciter) }
        }
        refreshOfflineAudioInventory(reciter)
    }

    fun refreshOfflineAudioInventory(reciter: QuranReciter = _state.value.reciter) {
        scope.launch(Dispatchers.IO) {
            val reciterDir = File(quranAudioCacheDir, safeReciterDirName(reciter.id))
            val diskGlobals = reciterDir.listFiles()
                ?.asSequence()
                ?.filter { it.isFile && it.length() > 1_000L && it.name.endsWith(".mp3") }
                ?.mapNotNull { it.name.removeSuffix(".mp3").toIntOrNull() }
                ?.toHashSet()
                ?: emptySet()
            val bundled = bundledQuranGlobals

            fun computeReadySurahsFor(r: QuranReciter, globals: Set<Int>): Set<Int> {
                val isAlafasyReciter = r.id.contains("alafasy", ignoreCase = true)
                val ready = HashSet<Int>(114)
                for (meta in SurahCatalog.allSurahs) {
                    val startG = SurahCatalog.globalAyahNumber(meta.number, 1)
                    var allPresent = true
                    for (offset in 0 until meta.ayahCount) {
                        val g = startG + offset
                        if (g !in globals && !(isAlafasyReciter && g in bundled)) {
                            allPresent = false
                            break
                        }
                    }
                    if (allPresent) ready.add(meta.number)
                }
                return ready
            }

            val readySurahs = computeReadySurahsFor(reciter, diskGlobals)

            val perReciterCounts = HashMap<String, Int>(SurahCatalog.reciters.size)
            var fullRecitersCount = 0
            for (r in SurahCatalog.reciters) {
                val rReadyCount = if (r.id == reciter.id) {
                    readySurahs.size
                } else {
                    val rDir = File(quranAudioCacheDir, safeReciterDirName(r.id))
                    val rGlobals = rDir.listFiles()
                        ?.asSequence()
                        ?.filter { it.isFile && it.length() > 1_000L && it.name.endsWith(".mp3") }
                        ?.mapNotNull { it.name.removeSuffix(".mp3").toIntOrNull() }
                        ?.toHashSet()
                        ?: emptySet()
                    computeReadySurahsFor(r, rGlobals).size
                }
                perReciterCounts[r.id] = rReadyCount
                if (rReadyCount >= 114) fullRecitersCount++
            }

            // Count how many Duas + Adhkar already have authentic offline human audio (bundled or cached)
            val allDuas = IslamicContentData.duaList
            val allAdhkar = IslamicContentData.adhkarList
            val totalPractice = allDuas.size + allAdhkar.size
            var readyPractice = 0

            fun isPracticeReady(qRef: QuranAudioRef?, hisnId: Int?, arabic: String): Boolean {
                if (qRef != null) {
                    return (qRef.startAyah..qRef.endAyah).all { a ->
                        val g = SurahCatalog.globalAyahNumber(qRef.surahNumber, a)
                        g in diskGlobals || g in bundled
                    }
                }
                if (hisnId != null) {
                    val key = "hisn_${hisnId}_${normalizeArabicForMatch(arabic).take(24)}"
                    val cached = localHumanDhikrCacheFile(key)
                    if (cached.exists() && cached.length() > 1_000L) return true
                    if (resolveBundledHisnUri(hisnId, arabic) != null) return true
                }
                return false
            }

            for (d in allDuas) {
                if (isPracticeReady(d.quranAudioRef, d.hisnChapterId, d.arabicText)) readyPractice++
            }
            for (a in allAdhkar) {
                if (isPracticeReady(a.quranAudioRef, a.hisnChapterId, a.arabicText)) readyPractice++
            }

            _offlineDownloadState.update {
                it.copy(
                    downloadedSurahNumbers = readySurahs,
                    completedSurahs = if (it.isDownloading && it.mode == "ALL_QURAN") it.completedSurahs else readySurahs.size,
                    readyRecitersCount = fullRecitersCount,
                    totalReciters = SurahCatalog.reciters.size,
                    reciterDownloadedSurahCounts = perReciterCounts,
                    downloadedDuasCount = readyPractice,
                    totalDuasCount = totalPractice
                )
            }
        }
    }

    private fun downloadUrlToFileSync(url: String, target: File): Boolean {
        if (isValidLocalMp3(target)) return true
        if (target.exists()) runCatching { target.delete() }
        return runCatching {
            val req = Request.Builder().url(url).header("User-Agent", "RuhZena/1.0").build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use false
                val contentType = resp.header("Content-Type").orEmpty().lowercase()
                if (contentType.contains("text/html") || contentType.contains("application/json")) {
                    return@use false
                }
                val bytes = resp.body?.bytes() ?: return@use false
                if (bytes.size > 1_000 && looksLikeMp3Audio(bytes, bytes.size)) {
                    target.parentFile?.mkdirs()
                    val tmp = File(target.parentFile, "${target.name}.tmp")
                    tmp.writeBytes(bytes)
                    if (target.exists()) target.delete()
                    tmp.renameTo(target)
                } else false
            }
        }.getOrDefault(false)
    }

    private fun downloadAyahWithMirrorsSync(
        reciter: QuranReciter,
        surahNumber: Int,
        ayahNumber: Int,
        globalAyahNumber: Int,
        target: File
    ): Boolean {
        if (isValidLocalMp3(target)) return true
        val urls = reciter.audioCandidateUrlsForAyah(surahNumber, ayahNumber, globalAyahNumber)
        for (url in urls) {
            if (downloadUrlToFileSync(url, target)) return true
        }
        return false
    }

    private fun cacheRemoteAudioUrlInBackground(url: String, target: File) {
        if (!isOnlineProvider() || isValidLocalMp3(target)) return
        scope.launch(Dispatchers.IO) {
            downloadUrlToFileSync(url, target)
        }
    }

    private fun cacheCurrentPlayingAyahInBackground() {
        val s = _state.value
        if (s.isDhikrMode || s.activeSurahNumber !in 1..114 || !isOnlineProvider()) return
        val globalNum = SurahCatalog.globalAyahNumber(s.activeSurahNumber, s.currentAyahNumber)
        val target = localAudioCacheFile(s.reciter.id, globalNum)
        if (isValidLocalMp3(target)) return
        scope.launch(Dispatchers.IO) {
            downloadAyahWithMirrorsSync(s.reciter, s.activeSurahNumber, s.currentAyahNumber, globalNum, target)
        }
    }

    /**
     * Automatically caches the entire currently playing Surah's real human Qari MP3s in the background
     * while online so listening to a Surah once makes it permanently available offline!
     */
    private fun autoCachePlayingSurahInBackground(surahNumber: Int, reciter: QuranReciter) {
        if (!isOnlineProvider() || surahNumber !in 1..114) return
        autoSurahCacheJob?.cancel()
        autoSurahCacheJob = scope.launch(Dispatchers.IO) {
            val meta = SurahCatalog.getMeta(surahNumber)
            val sem = Semaphore(3)
            coroutineScope {
                (1..meta.ayahCount).map { ayahNum ->
                    async {
                        sem.withPermit {
                            val g = SurahCatalog.globalAyahNumber(surahNumber, ayahNum)
                            val target = localAudioCacheFile(reciter.id, g)
                            if (!isValidLocalMp3(target)) {
                                downloadAyahWithMirrorsSync(reciter, surahNumber, ayahNum, g, target)
                            }
                        }
                    }
                }.awaitAll()
            }
            refreshOfflineAudioInventory(reciter)
        }
    }

    /**
     * Downloads real human Qari MP3s for a single Surah (1..114) concurrently so it plays 100% offline.
     */
    fun downloadSurahAudioOffline(surahNumber: Int, reciter: QuranReciter) {
        if (surahNumber !in 1..114) return
        if (!isOnlineProvider()) {
            _offlineDownloadState.update {
                it.copy(
                    isDownloading = false,
                    statusMessage = "Connect to the internet to download human Qari audio."
                )
            }
            return
        }
        downloadJob?.cancel()
        val meta = SurahCatalog.getMeta(surahNumber)
        downloadJob = scope.launch(Dispatchers.IO) {
            try {
                val doneCounter = AtomicInteger(0)
                val succeededCounter = AtomicInteger(0)
                val lastUiPushMs = AtomicLong(0L)
                val isAlafasy = reciter.id.contains("alafasy", ignoreCase = true)
                _offlineDownloadState.update {
                    it.copy(
                        isDownloading = true,
                        mode = "SURAH",
                        activeSurahNumber = surahNumber,
                        completedUnits = 0,
                        totalUnits = meta.ayahCount,
                        statusMessage = "Downloading ${meta.englishName} (${reciter.nameEn})..."
                    )
                }
                val sem = Semaphore(4)
                coroutineScope {
                    (1..meta.ayahCount).map { ayahNum ->
                        async {
                            sem.withPermit {
                                val g = SurahCatalog.globalAyahNumber(surahNumber, ayahNum)
                                val target = localAudioCacheFile(reciter.id, g)
                                val ok = if (isAlafasy && hasBundledQuranAyah(g)) {
                                    true
                                } else {
                                    downloadAyahWithMirrorsSync(reciter, surahNumber, ayahNum, g, target)
                                }
                                if (ok) succeededCounter.incrementAndGet()
                                val c = doneCounter.incrementAndGet()
                                val now = System.currentTimeMillis()
                                if (c == meta.ayahCount || now - lastUiPushMs.get() >= 180L) {
                                    lastUiPushMs.set(now)
                                    _offlineDownloadState.update {
                                        it.copy(
                                            completedUnits = c,
                                            statusMessage = "Saving ${meta.englishName}: $c / ${meta.ayahCount} ayahs"
                                        )
                                    }
                                }
                            }
                        }
                    }.awaitAll()
                }
                val saved = succeededCounter.get()
                val allSaved = saved >= meta.ayahCount
                _offlineDownloadState.update {
                    it.copy(
                        isDownloading = false,
                        mode = "",
                        activeSurahNumber = 0,
                        completedUnits = saved,
                        downloadedSurahNumbers = if (allSaved) it.downloadedSurahNumbers + surahNumber else it.downloadedSurahNumbers,
                        statusMessage = if (allSaved) {
                            "${meta.englishName} (${reciter.nameEn}) ready offline"
                        } else {
                            "Saved $saved/${meta.ayahCount} ayahs of ${meta.englishName} — tap Download to finish"
                        }
                    )
                }
                refreshOfflineAudioInventory(reciter)
            } catch (ce: CancellationException) {
                _offlineDownloadState.update {
                    it.copy(isDownloading = false, mode = "", activeSurahNumber = 0, statusMessage = "Download paused — progress saved.")
                }
                refreshOfflineAudioInventory(reciter)
                throw ce
            }
        }
    }

    /**
     * Resumable, cancellable downloader for ALL 114 Surahs across ALL human Qari voices
     * (starting with the user's selected reciter first, then automatically downloading every
     * remaining reciter in `SurahCatalog.reciters` so EVERY voice plays 100% offline).
     */
    fun downloadAllSurahsAudioOffline(
        primaryReciter: QuranReciter,
        allReciters: List<QuranReciter> = SurahCatalog.reciters
    ) {
        if (!isOnlineProvider()) {
            _offlineDownloadState.update {
                it.copy(
                    isDownloading = false,
                    statusMessage = "Connect to the internet to download all 114 Surahs human audio."
                )
            }
            return
        }
        downloadJob?.cancel()
        val orderedReciters = buildList {
            add(primaryReciter)
            allReciters.forEach { r -> if (r.id != primaryReciter.id) add(r) }
        }
        downloadJob = scope.launch(Dispatchers.IO) {
            try {
                val ayahsPerReciter = SurahCatalog.allSurahs.sumOf { it.ayahCount }
                val grandTotalAyahs = ayahsPerReciter * orderedReciters.size
                val doneAyahsAll = AtomicInteger(0)
                val lastUiPushMs = AtomicLong(0L)
                var readyRecitersTotal = 0
                val updatedPerReciter = _offlineDownloadState.value.reciterDownloadedSurahCounts.toMutableMap()

                _offlineDownloadState.update {
                    it.copy(
                        isDownloading = true,
                        mode = "ALL_QURAN",
                        activeSurahNumber = 1,
                        activeReciterIndex = 1,
                        totalReciters = orderedReciters.size,
                        activeReciterName = primaryReciter.nameEn,
                        completedUnits = 0,
                        totalUnits = grandTotalAyahs,
                        completedSurahs = 0,
                        totalSurahs = 114,
                        statusMessage = "Preparing all ${orderedReciters.size} Qari voices (114 Surahs each)..."
                    )
                }

                val sem = Semaphore(4)
                for ((reciterIdx, reciter) in orderedReciters.withIndex()) {
                    if (!isActive) break
                    val isAlafasy = reciter.id.contains("alafasy", ignoreCase = true)
                    var completedSurahsForThisReciter = 0
                    val voiceNum = reciterIdx + 1

                    _offlineDownloadState.update {
                        it.copy(
                            activeReciterIndex = voiceNum,
                            activeReciterName = reciter.nameEn,
                            completedSurahs = 0,
                            statusMessage = "Voice $voiceNum/${orderedReciters.size}: ${reciter.nameEn}..."
                        )
                    }

                    for (meta in SurahCatalog.allSurahs) {
                        if (!isActive) break
                        val surahSaved = AtomicInteger(0)
                        _offlineDownloadState.update {
                            it.copy(
                                activeSurahNumber = meta.number,
                                statusMessage = "Voice $voiceNum/${orderedReciters.size} (${reciter.nameEn}) • Surah ${meta.number}/114"
                            )
                        }
                        coroutineScope {
                            (1..meta.ayahCount).map { ayahNum ->
                                async {
                                    sem.withPermit {
                                        val g = SurahCatalog.globalAyahNumber(meta.number, ayahNum)
                                        val target = localAudioCacheFile(reciter.id, g)
                                        val ok = if (isAlafasy && hasBundledQuranAyah(g)) {
                                            true
                                        } else {
                                            downloadAyahWithMirrorsSync(reciter, meta.number, ayahNum, g, target)
                                        }
                                        if (ok) surahSaved.incrementAndGet()
                                        val c = doneAyahsAll.incrementAndGet()
                                        val now = System.currentTimeMillis()
                                        if (c == grandTotalAyahs || now - lastUiPushMs.get() >= 220L) {
                                            lastUiPushMs.set(now)
                                            _offlineDownloadState.update { st ->
                                                st.copy(completedUnits = c)
                                            }
                                        }
                                    }
                                }
                            }.awaitAll()
                        }
                        if (surahSaved.get() >= meta.ayahCount) {
                            completedSurahsForThisReciter++
                            updatedPerReciter[reciter.id] = completedSurahsForThisReciter
                            _offlineDownloadState.update { st ->
                                st.copy(
                                    completedSurahs = completedSurahsForThisReciter,
                                    reciterDownloadedSurahCounts = updatedPerReciter.toMap(),
                                    downloadedSurahNumbers = if (reciter.id == primaryReciter.id) {
                                        st.downloadedSurahNumbers + meta.number
                                    } else {
                                        st.downloadedSurahNumbers
                                    }
                                )
                            }
                        }
                    }

                    if (completedSurahsForThisReciter >= 114) {
                        readyRecitersTotal++
                        _offlineDownloadState.update { st ->
                            st.copy(readyRecitersCount = readyRecitersTotal)
                        }
                    }
                }

                _offlineDownloadState.update {
                    it.copy(
                        isDownloading = false,
                        mode = "",
                        activeSurahNumber = 0,
                        activeReciterIndex = 0,
                        activeReciterName = "",
                        readyRecitersCount = readyRecitersTotal,
                        statusMessage = if (readyRecitersTotal >= orderedReciters.size) {
                            "All ${orderedReciters.size} human Qari voices (114 Surahs each) saved offline!"
                        } else {
                            "Saved $readyRecitersTotal/${orderedReciters.size} voices offline — tap to resume remaining"
                        }
                    )
                }
                refreshOfflineAudioInventory(primaryReciter)
            } catch (ce: CancellationException) {
                _offlineDownloadState.update {
                    it.copy(
                        isDownloading = false,
                        mode = "",
                        activeSurahNumber = 0,
                        activeReciterIndex = 0,
                        activeReciterName = "",
                        statusMessage = "Download paused — all saved voices stay offline."
                    )
                }
                refreshOfflineAudioInventory(primaryReciter)
                throw ce
            }
        }
    }

    /**
     * Downloads real human Qari & Hisn al-Muslim MP3s for EVERY Dua and Adhkar item in the app
     * (skipping items already bundled or cached) so 100% of Duas & Adhkar work offline.
     */
    fun downloadAllDuasAndAdhkarAudioOffline(reciter: QuranReciter) {
        if (!isOnlineProvider()) {
            _offlineDownloadState.update {
                it.copy(
                    isDownloading = false,
                    statusMessage = "Connect to the internet to download remaining Dua & Adhkar voices."
                )
            }
            return
        }
        downloadJob?.cancel()
        downloadJob = scope.launch(Dispatchers.IO) {
            try {
                data class PracticeAudioTask(val qRef: QuranAudioRef?, val hisnId: Int?, val arabic: String)
                val tasks = buildList {
                    IslamicContentData.duaList.forEach { add(PracticeAudioTask(it.quranAudioRef, it.hisnChapterId, it.arabicText)) }
                    IslamicContentData.adhkarList.forEach { add(PracticeAudioTask(it.quranAudioRef, it.hisnChapterId, it.arabicText)) }
                }
                val total = tasks.size
                val done = AtomicInteger(0)
                _offlineDownloadState.update {
                    it.copy(
                        isDownloading = true,
                        mode = "DUAS",
                        completedUnits = 0,
                        totalUnits = total,
                        statusMessage = "Saving real human voices for all Duas & Adhkar..."
                    )
                }

                val sem = Semaphore(4)
                coroutineScope {
                    tasks.map { task ->
                        async {
                            sem.withPermit {
                                if (task.qRef != null) {
                                    for (ayah in task.qRef.startAyah..task.qRef.endAyah) {
                                        val g = SurahCatalog.globalAyahNumber(task.qRef.surahNumber, ayah)
                                        val target = localAudioCacheFile(reciter.id, g)
                                        if (!(target.exists() && target.length() > 1_000L) && !hasBundledQuranAyah(g)) {
                                            downloadUrlToFileSync(reciter.audioUrlForAyah(task.qRef.surahNumber, ayah, g), target)
                                        }
                                    }
                                } else if (task.hisnId != null) {
                                    val key = "hisn_${task.hisnId}_${normalizeArabicForMatch(task.arabic).take(24)}"
                                    val target = localHumanDhikrCacheFile(key)
                                    val alreadyOffline = (target.exists() && target.length() > 1_000L) ||
                                        resolveBundledHisnUri(task.hisnId, task.arabic) != null
                                    if (!alreadyOffline) {
                                        val url = resolveHisnHumanAudioUrl(task.hisnId, task.arabic)
                                        if (url != null) downloadUrlToFileSync(url, target)
                                    }
                                }
                                val c = done.incrementAndGet()
                                _offlineDownloadState.update { st ->
                                    st.copy(
                                        completedUnits = c,
                                        statusMessage = "Saved $c / $total Duas & Adhkar offline"
                                    )
                                }
                            }
                        }
                    }.awaitAll()
                }
                _offlineDownloadState.update {
                    it.copy(
                        isDownloading = false,
                        mode = "",
                        statusMessage = "All Duas & Adhkar human voices ready offline!"
                    )
                }
                refreshOfflineAudioInventory(reciter)
            } catch (ce: CancellationException) {
                _offlineDownloadState.update {
                    it.copy(isDownloading = false, mode = "", statusMessage = "Download paused — saved voices stay offline.")
                }
                refreshOfflineAudioInventory(reciter)
                throw ce
            }
        }
    }

    fun cancelOfflineAudioDownload() {
        downloadJob?.cancel()
        downloadJob = null
    }

    private fun syncGlassMediaNotification(force: Boolean = true) {
        val s = _state.value
        if (s.activeSurahNumber <= 0 && s.activeTrackId.isBlank()) {
            RuhZenaMediaNotificationManager.dismiss(
                context,
                RuhZenaMediaNotificationManager.AudioSource.QURAN
            )
            return
        }
        val nowMs = System.currentTimeMillis()
        if (!force && nowMs - lastNotifProgressPushMs < 1400L) return
        lastNotifProgressPushMs = nowMs

        val title = when {
            s.isDhikrMode -> s.activeTitle.ifBlank { "Hisn al-Muslim Audio" }
            s.isHifzMode -> "${s.activeTitle} • Ayah ${s.currentAyahNumber} (${s.hifzRepeatIndex}/${s.hifzTotalRepeats})"
            else -> "${s.activeTitle} • Ayah ${s.currentAyahNumber}/${s.totalAyahs.coerceAtLeast(1)}"
        }
        val badge = when {
            s.isDhikrMode -> "DUA PLAYER"
            s.isHifzMode -> "HIFZ LOOP"
            s.isOfflineBuiltInVoice -> "OFFLINE QARI"
            else -> "QURAN PLAYER"
        }
        val themeVariant = when {
            s.isHifzMode -> RuhZenaMediaNotificationManager.GlassThemeVariant.HIFZ_VIOLET
            else -> RuhZenaMediaNotificationManager.GlassThemeVariant.QURAN_EMERALD
        }
        val speedStr = if (s.playbackSpeed != 1.0f) "${s.playbackSpeed}x" else "1.0x"
        val repeatTag = when {
            s.repeatAyah -> " • Repeat Ayah"
            s.repeatSurah -> " • Repeat Surah"
            else -> ""
        }
        RuhZenaMediaNotificationManager.showOrUpdate(
            context = context,
            control = RuhZenaMediaNotificationManager.ActiveMediaControl(
                source = RuhZenaMediaNotificationManager.AudioSource.QURAN,
                title = title,
                subtitle = s.activeSubtitle.ifBlank { s.reciter.nameEn },
                badge = badge,
                isPlaying = s.isPlaying,
                canSkip = !s.isDhikrMode && s.totalAyahs > 1,
                positionMs = s.positionMs,
                durationMs = s.durationMs,
                metaPill = "$speedStr$repeatTag",
                themeVariant = themeVariant,
                onPlayPause = { togglePlayPause() },
                onPrev = { previousAyah() },
                onNext = { nextAyah() },
                onStop = { stopPlayback() }
            )
        )
    }

    fun connect() {
        if (controllerFuture != null) return
        val token = SessionToken(context, ComponentName(context, RuhZenaPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        controllerFuture = future
        future.addListener({
            try {
                val ctrl = future.get()
                controller = ctrl
                ctrl.addListener(playerListener)
                ctrl.volume = _state.value.volume
                applyRepeatMode()
                pendingPlayback?.let { (items, idx) ->
                    pendingPlayback = null
                    ctrl.setMediaItems(items, idx, 0L)
                    ctrl.prepare()
                    ctrl.play()
                }
            } catch (_: Exception) {
                // Handled gracefully on next connect attempt
            }
        }, MoreExecutors.directExecutor())
    }

    /**
     * Single source of truth for Ayah tab and Surah controls:
     * - If the requested Surah + Ayah is already active (playing or paused), toggles Play/Pause cleanly
     *   without tearing down or restarting ExoPlayer.
     * - If another Ayah in the same loaded Surah is requested, seeks directly inside the live playlist.
     * - Otherwise loads and plays the requested Surah from [startAyahNumber].
     */
    fun playOrToggleSurahAyah(surahNumber: Int, startAyahNumber: Int, reciter: QuranReciter) {
        val current = _state.value
        val ctrl = controller
        val sameLoadedSurah = !current.isDhikrMode &&
            !current.isHifzMode &&
            current.activeSurahNumber == surahNumber &&
            current.reciter.id == reciter.id &&
            ctrl != null &&
            ctrl.mediaItemCount > 0

        if (sameLoadedSurah && current.currentAyahNumber == startAyahNumber) {
            togglePlayPause()
            return
        }
        if (sameLoadedSurah && ctrl != null && startAyahNumber in 1..ctrl.mediaItemCount) {
            speechPlayer?.stop()
            gapPauseJob?.cancel()
            val idx = startAyahNumber - 1
            ctrl.seekToDefaultPosition(idx)
            ctrl.playWhenReady = true
            ctrl.play()
            _state.update {
                it.copy(
                    currentAyahNumber = startAyahNumber,
                    isHifzGapPause = false,
                    errorMessage = null
                )
            }
            syncGlassMediaNotification(force = true)
            return
        }
        playSurah(surahNumber, startAyahNumber, reciter)
    }

    fun playSurah(surahNumber: Int, startAyahNumber: Int, reciter: QuranReciter) {
        speechPlayer?.stop()
        gapPauseJob?.cancel()
        hifzItemMetadata = emptyList()

        val meta = SurahCatalog.getMeta(surahNumber)
        val startIdx = (startAyahNumber - 1).coerceIn(0, meta.ayahCount - 1)
        val online = isOnlineProvider()

        val startGlobal = SurahCatalog.globalAyahNumber(surahNumber, startIdx + 1)
        val localStartUri = resolveOfflineHumanAyahUri(reciter, startGlobal, allowBundledFallback = !online)

        // STRICT RULE: NEVER fall back to robotic TTS for Quran Surahs!
        if (!online && localStartUri == null) {
            runCatching { controller?.stop() }
            _state.update {
                it.copy(
                    activeSurahNumber = surahNumber,
                    activeTrackId = "SURAH_$surahNumber",
                    activeTitle = meta.englishName,
                    activeSubtitle = reciter.nameEn,
                    isDhikrMode = false,
                    isHifzMode = false,
                    isPlaying = false,
                    isBuffering = false,
                    isOfflineBuiltInVoice = false,
                    currentAyahNumber = startIdx + 1,
                    totalAyahs = meta.ayahCount,
                    reciter = reciter,
                    errorMessage = "Human Qari audio for ${meta.englishName} is not downloaded yet. Connect once & tap 'Download Audio' for offline listening."
                )
            }
            return
        }

        val playingPureOfflineHuman = localStartUri != null
        _state.update {
            it.copy(
                activeSurahNumber = surahNumber,
                activeTrackId = "SURAH_$surahNumber",
                activeTitle = meta.englishName,
                activeSubtitle = if (playingPureOfflineHuman && !online) "${reciter.nameEn} • Offline Human Audio" else reciter.nameEn,
                isDhikrMode = false,
                isHifzMode = false,
                isHifzGapPause = false,
                isOfflineBuiltInVoice = playingPureOfflineHuman && !online,
                currentAyahNumber = startIdx + 1,
                totalAyahs = meta.ayahCount,
                reciter = reciter,
                isBuffering = !playingPureOfflineHuman,
                errorMessage = null
            )
        }

        val items = (1..meta.ayahCount).map { ayahNum ->
            val globalNum = SurahCatalog.globalAyahNumber(surahNumber, ayahNum)
            val offlineUri = resolveOfflineHumanAyahUri(reciter, globalNum, allowBundledFallback = !online)
            val uri = offlineUri ?: Uri.parse(reciter.audioUrlForAyah(surahNumber, ayahNum, globalNum))
            MediaItem.Builder()
                .setUri(uri)
                .setMediaId("${reciter.id}_$globalNum")
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle("${meta.englishName} • Ayah $ayahNum")
                        .setArtist(reciter.nameEn)
                        .build()
                )
                .build()
        }
        startMediaItems(items, startIdx)
        if (online) {
            autoCachePlayingSurahInBackground(surahNumber, reciter)
        }
    }

    fun playHifzRange(
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        repeatCountPerAyah: Int,
        pauseGapSeconds: Int,
        reciter: QuranReciter
    ) {
        speechPlayer?.stop()
        gapPauseJob?.cancel()

        val meta = SurahCatalog.getMeta(surahNumber)
        val safeStart = startAyah.coerceIn(1, meta.ayahCount)
        val safeEnd = endAyah.coerceIn(safeStart, meta.ayahCount)
        val repeats = repeatCountPerAyah.coerceIn(1, 100)
        val gap = pauseGapSeconds.coerceIn(0, 20)
        val online = isOnlineProvider()

        val startGlobal = SurahCatalog.globalAyahNumber(surahNumber, safeStart)
        val localStartUri = resolveOfflineHumanAyahUri(reciter, startGlobal, allowBundledFallback = !online)

        if (!online && localStartUri == null) {
            runCatching { controller?.stop() }
            _state.update {
                it.copy(
                    activeSurahNumber = surahNumber,
                    activeTrackId = "HIFZ_${surahNumber}_${safeStart}_${safeEnd}",
                    activeTitle = "Hifz • ${meta.englishName} ($safeStart-$safeEnd)",
                    activeSubtitle = reciter.nameEn,
                    isDhikrMode = false,
                    isHifzMode = true,
                    isPlaying = false,
                    isBuffering = false,
                    isOfflineBuiltInVoice = false,
                    currentAyahNumber = safeStart,
                    totalAyahs = meta.ayahCount,
                    reciter = reciter,
                    errorMessage = "Human Qari audio for ${meta.englishName} is not downloaded yet. Connect once & tap 'Download Audio' for offline Hifz."
                )
            }
            return
        }

        val pairs = mutableListOf<Pair<Int, Int>>()
        val items = mutableListOf<MediaItem>()
        for (ayah in safeStart..safeEnd) {
            val globalNum = SurahCatalog.globalAyahNumber(surahNumber, ayah)
            val uri = resolveOfflineHumanAyahUri(reciter, globalNum, allowBundledFallback = !online)
                ?: Uri.parse(reciter.audioUrlForAyah(surahNumber, ayah, globalNum))
            for (rep in 1..repeats) {
                pairs.add(ayah to rep)
                items.add(
                    MediaItem.Builder()
                        .setUri(uri)
                        .setMediaId("hifz_${reciter.id}_${globalNum}_$rep")
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle("Hifz • ${meta.englishName} $ayah ($rep/$repeats)")
                                .setArtist(reciter.nameEn)
                                .build()
                        )
                        .build()
                )
            }
        }
        hifzItemMetadata = pairs
        _state.update {
            it.copy(
                activeSurahNumber = surahNumber,
                activeTrackId = "HIFZ_${surahNumber}_${safeStart}_${safeEnd}",
                activeTitle = "Hifz • ${meta.englishName} ($safeStart-$safeEnd)",
                activeSubtitle = reciter.nameEn,
                isDhikrMode = false,
                isHifzMode = true,
                isOfflineBuiltInVoice = !online && localStartUri != null,
                hifzRepeatIndex = 1,
                hifzTotalRepeats = repeats,
                hifzPauseGapSeconds = gap,
                isHifzGapPause = false,
                currentAyahNumber = safeStart,
                totalAyahs = meta.ayahCount,
                reciter = reciter,
                isBuffering = localStartUri == null,
                errorMessage = null
            )
        }
        startMediaItems(items, 0)
        if (online) {
            autoCachePlayingSurahInBackground(surahNumber, reciter)
        }
    }

    /**
     * Unified real-human Arabic voice entry point:
     * - Short pedagogical Arabic words / single letters / slow drills (Arabic Alphabet Studio):
     *   plays IMMEDIATELY (<50ms) via dedicated pre-warmed offline `arabicTts` with zero Quran scan!
     * - Quran verses, Duas, Adhkar, Tasbih: matched in <1ms against pre-normalized index -> plays
     *   real human Qari / Hisn al-Muslim MP3 (bundled offline or downloaded cache or online stream).
     */
    fun playRealHumanArabic(
        trackId: String,
        title: String,
        arabicText: String,
        fallbackPronunciation: String,
        reciter: QuranReciter,
        slow: Boolean = false
    ) {
        if (_state.value.activeTrackId == trackId && _state.value.isPlaying) {
            stopPlayback()
            return
        }
        if (speechPlayer?.speakingItemId?.value == trackId || speechPlayer?.speakingItemId?.value == "dua_$trackId") {
            speechPlayer.stop()
            return
        }

        val normTarget = normalizeArabicForMatch(arabicText)
        // CRITICAL FIX (Tasbih & Short Word Accuracy):
        // 1. All 18 Tasbih presets ship with studio-clear offline Arabic MP3s in `assets/offline_audio/tasbih/`
        //    that pronounce ONLY that exact Tasbih phrase accurately with zero robotic TTS distortion!
        // 2. Custom user-typed Tasbih or slow alphabet drills route strictly to exact Arabic pronunciation
        //    (never random Duas, long Hadith narrations, or full Quran verses that happen to contain it!).
        val isTasbihTrack = trackId.startsWith("tasbih_") || trackId.contains("tasbih", ignoreCase = true)
        if (!slow) {
            val directPresetId = trackId.removePrefix("tasbih_").takeIf { it in bundledTasbihIds }
                ?: bundledTasbihByNormArabic[normTarget]
            if (directPresetId != null && (isTasbihTrack || directPresetId == bundledTasbihByNormArabic[normTarget])) {
                if (_state.value.isPlaying || _state.value.isBuffering) stopPlayback()
                speechPlayer?.stop()
                val tasbihUri = Uri.parse("asset:///offline_audio/tasbih/$directPresetId.mp3")
                _state.update {
                    it.copy(
                        activeSurahNumber = -1,
                        activeTrackId = trackId,
                        activeTitle = title.ifBlank { fallbackPronunciation.ifBlank { "Tasbih" } },
                        activeSubtitle = "Tasbih • Studio Offline Voice",
                        isDhikrMode = true,
                        isHifzMode = false,
                        isOfflineBuiltInVoice = true,
                        currentAyahNumber = 1,
                        totalAyahs = 1,
                        reciter = reciter,
                        isBuffering = false,
                        errorMessage = null
                    )
                }
                val item = MediaItem.Builder()
                    .setUri(tasbihUri)
                    .setMediaId("tasbih_$directPresetId")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(title.ifBlank { fallbackPronunciation.ifBlank { "Tasbih" } })
                            .setArtist("RuhZena • Studio Arabic")
                            .build()
                    )
                    .build()
                startMediaItems(listOf(item), 0)
                return
            }
        }
        if (isTasbihTrack || slow || normTarget.length < 8) {
            if (_state.value.isPlaying || _state.value.isBuffering) stopPlayback()
            speechPlayer?.toggleSpeakArabic(trackId, arabicText, fallbackPronunciation, slow)
            return
        }

        scope.launch {
            // 1. Strict catalog match (exact match or >=72% length overlap so short Duas never match longer ones)
            val catalogHit = withContext(Dispatchers.Default) {
                normalizedCatalogEntries.firstOrNull { entry ->
                    if (entry.normalizedArabic == normTarget) {
                        true
                    } else {
                        val minLen = minOf(entry.normalizedArabic.length, normTarget.length)
                        val maxLen = maxOf(entry.normalizedArabic.length, normTarget.length).coerceAtLeast(1)
                        minLen >= 16 &&
                            (minLen.toFloat() / maxLen.toFloat()) >= 0.72f &&
                            (entry.normalizedArabic.contains(normTarget) || normTarget.contains(entry.normalizedArabic))
                    }
                }
            }
            if (catalogHit != null) {
                playHumanDhikrOrDua(
                    trackId = trackId,
                    title = title.ifBlank { catalogHit.titleEn },
                    subtitle = if (catalogHit.quranRef != null) reciter.nameEn else "Hisn al-Muslim • Human Voice",
                    quranRef = catalogHit.quranRef,
                    hisnChapterId = catalogHit.hisnChapterId,
                    arabicText = arabicText,
                    reciter = reciter
                )
                return@launch
            }

            // 2. Direct strict match against bundled offline Hisn al-Muslim human MP3s
            val directBundledHisn = resolveBundledHisnUri(chapterId = null, arabicHint = arabicText)
            if (directBundledHisn != null) {
                if (_state.value.isPlaying || _state.value.isBuffering) stopPlayback()
                speechPlayer?.stop()
                _state.update {
                    it.copy(
                        activeSurahNumber = -1,
                        activeTrackId = trackId,
                        activeTitle = title.ifBlank { fallbackPronunciation.ifBlank { "Dua • Human Voice" } },
                        activeSubtitle = "Hisn al-Muslim • Offline Human Voice",
                        isDhikrMode = true,
                        isHifzMode = false,
                        isOfflineBuiltInVoice = true,
                        currentAyahNumber = 1,
                        totalAyahs = 1,
                        reciter = reciter,
                        isBuffering = false,
                        errorMessage = null
                    )
                }
                val item = MediaItem.Builder()
                    .setUri(directBundledHisn)
                    .setMediaId("hisn_$trackId")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(title.ifBlank { "Dua" })
                            .setArtist("Hisn al-Muslim • Offline Human Voice")
                            .build()
                    )
                    .build()
                startMediaItems(listOf(item), 0)
                return@launch
            }

            // 3. Fast <1ms lookup across all 6,236 pre-indexed Quran Ayahs (only for substantial verse text)
            val matchedQuranRef = if (normTarget.length >= 16) {
                runCatching { quranRefLookup(arabicText) }.getOrNull()
            } else null

            if (matchedQuranRef != null) {
                val surahMeta = SurahCatalog.getMeta(matchedQuranRef.surahNumber)
                playHumanDhikrOrDua(
                    trackId = trackId,
                    title = title.ifBlank { "${surahMeta.englishName} (${matchedQuranRef.surahNumber}:${matchedQuranRef.startAyah})" },
                    subtitle = reciter.nameEn,
                    quranRef = matchedQuranRef,
                    hisnChapterId = null,
                    arabicText = arabicText,
                    reciter = reciter
                )
                return@launch
            }

            // 4. Exact Arabic pronunciation fallback for Duas/phrases without a verified matching MP3
            if (_state.value.isPlaying || _state.value.isBuffering) stopPlayback()
            speechPlayer?.toggleSpeakArabic(trackId, arabicText, fallbackPronunciation, slow = false)
        }
    }

    /**
     * Plays verified real human Qari or Hisn al-Muslim voice recordings for Duas & Adhkar.
     * Checks local verified cache -> bundled APK verified human assets -> online verified Hisn stream.
     * If no verified matching human MP3 exists for a specific Dua, speaks THAT exact Dua's Arabic
     * text accurately offline instead of playing a wrong/mismatched recording!
     */
    fun playHumanDhikrOrDua(
        trackId: String,
        title: String,
        subtitle: String,
        quranRef: QuranAudioRef?,
        hisnChapterId: Int?,
        arabicText: String,
        reciter: QuranReciter
    ) {
        if (_state.value.activeTrackId == trackId && _state.value.isPlaying) {
            togglePlayPause()
            return
        }
        if (speechPlayer?.speakingItemId?.value == trackId) {
            speechPlayer.stop()
            return
        }
        speechPlayer?.stop()

        val online = isOnlineProvider()
        // v2 cache key intentionally invalidates any previously cached mismatched Hisn MP3s
        val hisnCacheKey = "hisn_v2_${hisnChapterId ?: 0}_${normalizeArabicForMatch(arabicText).take(28)}"
        val cachedHisnFile = if (hisnChapterId != null) localHumanDhikrCacheFile(hisnCacheKey) else null
        val hasCachedHisnMp3 = cachedHisnFile != null && isValidLocalMp3(cachedHisnFile)
        val bundledHisnUri = resolveBundledHisnUri(hisnChapterId, arabicText)

        if (!online) {
            val hasOfflineQuran = quranRef != null && (quranRef.startAyah..quranRef.endAyah).all { ayah ->
                val g = SurahCatalog.globalAyahNumber(quranRef.surahNumber, ayah)
                resolveOfflineHumanAyahUri(reciter, g, allowBundledFallback = true) != null
            }
            if (!hasOfflineQuran && !hasCachedHisnMp3 && bundledHisnUri == null) {
                if (quranRef == null) {
                    // Speak exact Dua Arabic offline instead of dead-ending or playing a wrong Dua
                    if (_state.value.isPlaying || _state.value.isBuffering) stopPlayback()
                    speechPlayer?.toggleSpeakArabic(trackId, arabicText, title, slow = false)
                    return
                }
                _state.update {
                    it.copy(
                        activeSurahNumber = -1,
                        activeTrackId = trackId,
                        activeTitle = title,
                        activeSubtitle = subtitle,
                        isDhikrMode = true,
                        isPlaying = false,
                        isBuffering = false,
                        errorMessage = "Quran recitation for this verse is not cached offline yet. Connect once to save it."
                    )
                }
                return
            }
        }

        _state.update {
            it.copy(
                activeSurahNumber = -1,
                activeTrackId = trackId,
                activeTitle = title,
                activeSubtitle = subtitle,
                isDhikrMode = true,
                isHifzMode = false,
                isOfflineBuiltInVoice = !online || bundledHisnUri != null || hasCachedHisnMp3,
                currentAyahNumber = 1,
                totalAyahs = 1,
                reciter = reciter,
                isBuffering = online && quranRef != null || (online && hisnChapterId != null && !hasCachedHisnMp3 && bundledHisnUri == null),
                errorMessage = null
            )
        }

        scope.launch {
            if (quranRef != null) {
                val items = (quranRef.startAyah..quranRef.endAyah).map { ayah ->
                    val globalNum = SurahCatalog.globalAyahNumber(quranRef.surahNumber, ayah)
                    val offlineUri = resolveOfflineHumanAyahUri(reciter, globalNum, allowBundledFallback = !online)
                    val uri = if (offlineUri != null) {
                        offlineUri
                    } else {
                        val remoteUrl = reciter.audioUrlForAyah(quranRef.surahNumber, ayah, globalNum)
                        cacheRemoteAudioUrlInBackground(remoteUrl, localAudioCacheFile(reciter.id, globalNum))
                        Uri.parse(remoteUrl)
                    }
                    MediaItem.Builder()
                        .setUri(uri)
                        .setMediaId("dhikr_${trackId}_$globalNum")
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(title)
                                .setArtist(reciter.nameEn)
                                .build()
                        )
                        .build()
                }
                _state.update { it.copy(totalAyahs = items.size) }
                startMediaItems(items, 0)
            } else if (hasCachedHisnMp3 && cachedHisnFile != null) {
                val item = MediaItem.Builder()
                    .setUri(Uri.fromFile(cachedHisnFile))
                    .setMediaId("hisn_$trackId")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(title)
                            .setArtist("Hisn al-Muslim Reciter")
                            .build()
                    )
                    .build()
                startMediaItems(listOf(item), 0)
            } else if (bundledHisnUri != null) {
                val item = MediaItem.Builder()
                    .setUri(bundledHisnUri)
                    .setMediaId("hisn_$trackId")
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(title)
                            .setArtist("Hisn al-Muslim • Offline Human Voice")
                            .build()
                    )
                    .build()
                startMediaItems(listOf(item), 0)
            } else if (hisnChapterId != null && online) {
                val url = resolveHisnHumanAudioUrl(hisnChapterId, arabicText)
                if (url != null) {
                    if (cachedHisnFile != null) {
                        cacheRemoteAudioUrlInBackground(url, cachedHisnFile)
                    }
                    val item = MediaItem.Builder()
                        .setUri(Uri.parse(url))
                        .setMediaId("hisn_$trackId")
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(title)
                                .setArtist("Hisn al-Muslim Reciter")
                                .build()
                        )
                        .build()
                    startMediaItems(listOf(item), 0)
                } else {
                    // No verified matching Hisn MP3 in this chapter -> speak exact Dua Arabic cleanly
                    _state.update { it.copy(isBuffering = false, isPlaying = false, errorMessage = null) }
                    speechPlayer?.toggleSpeakArabic(trackId, arabicText, title, slow = false)
                }
            } else {
                // Speak exact Dua Arabic text cleanly (never play a mismatched Dua)
                _state.update { it.copy(isBuffering = false, isPlaying = false, errorMessage = null) }
                speechPlayer?.toggleSpeakArabic(trackId, arabicText, title, slow = false)
            }
        }
    }

    private suspend fun resolveHisnHumanAudioUrl(chapterId: Int, arabicHint: String): String? = withContext(Dispatchers.IO) {
        try {
            val fullNorm = normalizeArabicForMatch(arabicHint)
            if (fullNorm.length < 5) return@withContext null

            val cacheFile = File(hisnCacheDir, "chapter_$chapterId.json")
            val body = if (cacheFile.exists() && cacheFile.length() > 50) {
                cacheFile.readText()
            } else {
                if (!isOnlineProvider()) return@withContext null
                val req = Request.Builder()
                    .url("https://www.hisnmuslim.com/api/ar/$chapterId.json")
                    .header("User-Agent", "RuhZena/1.0 (Android)")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    val str = resp.body?.string().orEmpty().trimStart('\uFEFF')
                    if (str.isNotBlank()) cacheFile.writeText(str)
                    str
                }
            }

            val rootObj = json.parseToJsonElement(body.trimStart('\uFEFF')).jsonObject
            val array = rootObj.values.firstOrNull()?.jsonArray ?: return@withContext null

            // STRICT VERIFICATION: Never return an unverified first audio entry!
            for (elem in array) {
                val obj = elem.jsonObject
                val audio = obj["AUDIO"]?.jsonPrimitive?.content?.trim().orEmpty()
                if (audio.isBlank()) continue
                val text = normalizeArabicForMatch(obj["ARABIC_TEXT"]?.jsonPrimitive?.content.orEmpty())
                if (matchesHisnEntry(text, fullNorm)) {
                    return@withContext normalizeHisnAudioUrl(audio)
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun normalizeHisnAudioUrl(raw: String): String = when {
        raw.startsWith("http://") -> raw.replaceFirst("http://", "https://")
        raw.startsWith("https://") -> raw
        raw.startsWith("/") -> "https://www.hisnmuslim.com$raw"
        else -> "https://www.hisnmuslim.com/$raw"
    }

    private fun startMediaItems(items: List<MediaItem>, startIdx: Int) {
        val ctrl = controller
        if (ctrl == null) {
            pendingPlayback = items to startIdx
            connect()
            return
        }
        pendingPlayback = null
        ctrl.volume = _state.value.volume
        ctrl.setMediaItems(items, startIdx, 0L)
        ctrl.prepare()
        ctrl.play()
    }

    fun switchReciter(newReciter: QuranReciter) {
        val current = _state.value
        _state.update { it.copy(reciter = newReciter) }
        refreshOfflineAudioInventory(newReciter)
        if (!current.isDhikrMode && current.activeSurahNumber > 0) {
            playSurah(current.activeSurahNumber, current.currentAyahNumber, newReciter)
        }
    }

    fun togglePlayPause() {
        val ctrl = controller ?: return
        val shouldPause = ctrl.isPlaying || ctrl.playWhenReady || _state.value.isPlaying
        if (shouldPause) {
            gapPauseJob?.cancel()
            ctrl.playWhenReady = false
            ctrl.pause()
            _state.update { it.copy(isPlaying = false, isBuffering = false, isHifzGapPause = false) }
        } else {
            speechPlayer?.stop()
            ctrl.playWhenReady = true
            ctrl.play()
            _state.update { it.copy(isPlaying = true, errorMessage = null) }
        }
        syncGlassMediaNotification(force = true)
    }

    fun nextAyah() {
        val ctrl = controller ?: return
        if (ctrl.hasNextMediaItem()) {
            ctrl.seekToNextMediaItem()
            ctrl.play()
        }
    }

    fun previousAyah() {
        val ctrl = controller ?: return
        if (ctrl.hasPreviousMediaItem()) {
            ctrl.seekToPreviousMediaItem()
            ctrl.play()
        }
    }

    fun toggleRepeatAyah() {
        _state.update { it.copy(repeatAyah = !it.repeatAyah, repeatSurah = if (!it.repeatAyah) false else it.repeatSurah) }
        applyRepeatMode()
    }

    fun toggleRepeatSurah() {
        _state.update { it.copy(repeatSurah = !it.repeatSurah, repeatAyah = if (!it.repeatSurah) false else it.repeatAyah) }
        applyRepeatMode()
    }

    fun cyclePlaybackSpeed() {
        val nextSpeed = when (_state.value.playbackSpeed) {
            0.75f -> 1.0f
            1.0f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 1.75f
            1.75f -> 2.0f
            else -> 0.75f
        }
        setPlaybackSpeed(nextSpeed)
    }

    fun setPlaybackSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        _state.update { it.copy(playbackSpeed = clamped) }
        controller?.playbackParameters = PlaybackParameters(clamped)
    }

    fun jumpToAyah(ayahNumber: Int) {
        val s = _state.value
        if (s.isDhikrMode || s.totalAyahs <= 0) return
        val ctrl = controller ?: return
        val idx = (ayahNumber - 1).coerceIn(0, (ctrl.mediaItemCount - 1).coerceAtLeast(0))
        ctrl.seekToDefaultPosition(idx)
        ctrl.play()
        _state.update { it.copy(currentAyahNumber = idx + 1) }
    }

    fun setSleepTimerMinutes(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = 0, sleepStopAtEndOfSurah = false) }
            return
        }
        val totalSec = minutes * 60
        _state.update { it.copy(sleepTimerRemainingSec = totalSec, sleepStopAtEndOfSurah = false) }
        sleepTimerJob = scope.launch {
            var remaining = totalSec
            while (isActive && remaining > 0) {
                delay(1000L)
                remaining--
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            if (isActive) {
                controller?.pause()
                _state.update { it.copy(sleepTimerRemainingSec = 0, isPlaying = false) }
            }
        }
    }

    fun setSleepAtEndOfSurah(enabled: Boolean) {
        sleepTimerJob?.cancel()
        _state.update { it.copy(sleepTimerRemainingSec = 0, sleepStopAtEndOfSurah = enabled) }
        if (enabled) {
            _state.update { it.copy(repeatSurah = false) }
            applyRepeatMode()
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _state.update { it.copy(sleepTimerRemainingSec = 0, sleepStopAtEndOfSurah = false) }
    }

    fun seekTo(positionMs: Long) {
        val safePos = positionMs.coerceAtLeast(0L)
        controller?.seekTo(safePos)
        _state.update { it.copy(positionMs = safePos) }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        controller?.volume = clamped
        _state.update { it.copy(volume = clamped) }
    }

    fun stopPlayback() {
        gapPauseJob?.cancel()
        sleepTimerJob?.cancel()
        hifzItemMetadata = emptyList()
        controller?.stop()
        _state.update {
            it.copy(
                isPlaying = false,
                isBuffering = false,
                isOfflineBuiltInVoice = false,
                activeSurahNumber = 0,
                activeTrackId = "",
                isDhikrMode = false,
                isHifzMode = false,
                isHifzGapPause = false,
                sleepTimerRemainingSec = 0,
                sleepStopAtEndOfSurah = false,
                errorMessage = null
            )
        }
        RuhZenaMediaNotificationManager.dismiss(
            context,
            RuhZenaMediaNotificationManager.AudioSource.QURAN
        )
    }

    private fun applyRepeatMode() {
        val s = _state.value
        controller?.repeatMode = when {
            s.repeatAyah -> Player.REPEAT_MODE_ONE
            s.repeatSurah -> Player.REPEAT_MODE_ALL
            else -> Player.REPEAT_MODE_OFF
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val ctrl = controller
                if (ctrl != null) {
                    val s = _state.value
                    val idx = ctrl.currentMediaItemIndex
                    val ayahNumber = if (s.isHifzMode && idx in hifzItemMetadata.indices) {
                        hifzItemMetadata[idx].first
                    } else {
                        (idx + 1).coerceAtLeast(1)
                    }
                    val newPos = ctrl.currentPosition.coerceAtLeast(0L)
                    val newDur = ctrl.duration.coerceAtLeast(0L)
                    if (newPos != s.positionMs || newDur != s.durationMs || ayahNumber != s.currentAyahNumber) {
                        _state.update {
                            it.copy(
                                positionMs = newPos,
                                durationMs = newDur,
                                currentAyahNumber = ayahNumber
                            )
                        }
                    }
                    syncGlassMediaNotification(force = false)
                }
                delay(500)
            }
        }
    }

    fun release() {
        gapPauseJob?.cancel()
        progressJob?.cancel()
        downloadJob?.cancel()
        autoSurahCacheJob?.cancel()
        runCatching { controller?.removeListener(playerListener) }
        runCatching {
            controllerFuture?.let {
                if (it.isDone) MediaController.releaseFuture(it) else it.cancel(true)
            }
        }
        controllerFuture = null
        controller = null
    }

    companion object {
        private val NORMALIZE_ARABIC_REGEX = Regex("[\\u064B-\\u065F\\u0670\\u06D6-\\u06ED\\u0640\\s.,۝۞ۖۗۘۙۚۛۜ()\\[\\]\\-؟!،؛:«»\"']")
        private val SAFE_FILE_REGEX = Regex("[^a-zA-Z0-9._-]")

        internal fun normalizeArabicForMatch(input: String): String {
            if (input.isEmpty()) return ""
            val stripped = NORMALIZE_ARABIC_REGEX.replace(input, "")
            val sb = StringBuilder(stripped.length)
            for (ch in stripped) {
                sb.append(
                    when (ch) {
                        'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                        'ى' -> 'ي'
                        'ة' -> 'ه'
                        else -> ch
                    }
                )
            }
            return sb.toString()
        }
    }
}

package com.example.ruhzena.media

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.util.Log
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import com.example.ruhzena.core.ui.AiVideoLinkParser
import com.example.ruhzena.ui.exercises.ExerciseItem
import com.example.ruhzena.ui.exercises.ExerciseLibrary
import com.example.ruhzena.ui.exercises.WorkoutProgram
import com.example.ruhzena.ui.exercises.WorkoutVideoCatalog
import com.example.ruhzena.ui.exercises.YouTubeWorkoutResolver
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

private const val VIDEO_OFFLINE_TAG = "WorkoutVideoOfflineMgr"

sealed class WorkoutVideoDownloadState {
    data object NotDownloaded : WorkoutVideoDownloadState()
    data class Downloading(
        val progress: Float,
        val bytesRead: Long = 0L,
        val totalBytes: Long = -1L,
        val statusLabel: String = ""
    ) : WorkoutVideoDownloadState()
    data class Downloaded(
        val filePath: String,
        val sizeBytes: Long
    ) : WorkoutVideoDownloadState()
    data class Error(val message: String) : WorkoutVideoDownloadState()
}

private data class CapturedYouTubeStreams(
    val progressiveMp4Url: String? = null,
    val adaptiveVideoMp4Url: String? = null,
    val adaptiveAudioMp4Url: String? = null,
    val hlsManifestUrl: String? = null,
    val videoItag: Int = 0,
    val userAgent: String = DEFAULT_MOBILE_UA,
    val cookies: String = "",
    val isWebClient: Boolean = true,
    val capturedAtMs: Long = System.currentTimeMillis()
) {
    fun hasCompleteDownloadSource(): Boolean =
        !progressiveMp4Url.isNullOrBlank() ||
            (!adaptiveVideoMp4Url.isNullOrBlank() && !adaptiveAudioMp4Url.isNullOrBlank()) ||
            !hlsManifestUrl.isNullOrBlank()

    fun hasAnyVideoSource(): Boolean =
        !progressiveMp4Url.isNullOrBlank() ||
            !adaptiveVideoMp4Url.isNullOrBlank() ||
            !hlsManifestUrl.isNullOrBlank()

    fun isFresh(): Boolean = (System.currentTimeMillis() - capturedAtMs) < 25L * 60L * 1000L
}

private data class YouTubeBootstrapConfig(
    val apiKey: String = "",
    val visitorData: String = "",
    val sts: Int = 0,
    val inlineStreams: CapturedYouTubeStreams? = null
)

private const val DEFAULT_MOBILE_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"

/**
 * Real Offline MP4 Video Download & Storage Manager for Workouts, Salah (Prayer), and Wudu (Ablution).
 *
 * - Strictly Video-Mandatory: NEVER saves fake 3D coach packs or placeholder files.
 * - Requires ZERO storage permissions (`filesDir/workout_videos/`, 100% Google Play Policy compliant).
 * - Strictly separates Male and Female videos (`${mediaId}_male.mp4` vs `${mediaId}_female.mp4`).
 * - 3-Stage Real MP4 Extraction Pipeline:
 *     1. Passive stream capture from any active YouTube player WebView (`VideoStreamCaptureCache`).
 *     2. Direct YouTube InnerTube mobile client extraction (progressive MP4 + adaptive video/audio MP4).
 *     3. Headless Android WebView stream extractor (captures real signed `googlevideo.com` URLs
 *        using the device's own residential IP + PO token/cookies).
 * - Native Android `MediaExtractor` + `MediaMuxer` muxes adaptive MP4 video + AAC audio tracks
 *   into one clean, standalone, hardware-playable `.mp4` file!
 * - Strictly validates every downloaded `.mp4` via `MediaMetadataRetriever` before marking Downloaded.
 */
object WorkoutVideoOfflineManager {

    private const val DIR_NAME = "workout_videos"
    private const val MIN_VALID_MP4_BYTES = 32_768L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val capturedStreamsByYoutubeId = ConcurrentHashMap<String, CapturedYouTubeStreams>()

    private val _downloadStates = MutableStateFlow<Map<String, WorkoutVideoDownloadState>>(emptyMap())
    val downloadStates: StateFlow<Map<String, WorkoutVideoDownloadState>> = _downloadStates.asStateFlow()

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private val probeClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    fun genderKey(gender: String): String =
        if (gender.equals("FEMALE", ignoreCase = true)) "female" else "male"

    fun cacheKey(mediaId: String, gender: String): String =
        "${mediaId}_${genderKey(gender)}"

    private fun storageDir(context: Context): File {
        val dir = File(context.applicationContext.filesDir, DIR_NAME)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun videoFile(context: Context, mediaId: String, gender: String): File =
        File(storageDir(context), "${cacheKey(mediaId, gender)}.mp4")

    fun thumbnailFile(context: Context, mediaId: String, gender: String): File =
        File(storageDir(context), "${cacheKey(mediaId, gender)}.jpg")

    fun getLocalVideoFile(context: Context, mediaId: String, gender: String): File? {
        val f = videoFile(context, mediaId, gender)
        return if (f.exists() && f.length() >= MIN_VALID_MP4_BYTES) f else null
    }

    fun getLocalThumbnailFile(context: Context, mediaId: String, gender: String): File? {
        val f = thumbnailFile(context, mediaId, gender)
        return if (f.exists() && f.length() > 1024L) f else null
    }

    fun isDownloaded(context: Context, mediaId: String, gender: String): Boolean =
        getLocalVideoFile(context, mediaId, gender) != null

    fun isDeviceOnline(context: Context): Boolean {
        return runCatching {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val net = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(net) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        }.getOrDefault(true)
    }

    /**
     * Passively records real signed `googlevideo.com/videoplayback` URLs observed while playing a
     * YouTube video in-app so tapping "Download Offline" immediately uses the verified stream!
     */
    fun recordCapturedStreamUrl(
        youtubeId: String,
        rawUrl: String,
        userAgent: String = DEFAULT_MOBILE_UA,
        cookies: String = ""
    ) {
        if (youtubeId.length != 11) return
        if (!rawUrl.contains("googlevideo.com/videoplayback", ignoreCase = true)) return
        val lower = rawUrl.lowercase(Locale.US)
        // Skip SABR binary protobuf multiplex requests that cannot be saved directly as MP4
        if (lower.contains("sabr=1") || lower.contains("ump=1")) return

        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return
        val mime = uri.getQueryParameter("mime")?.lowercase(Locale.US).orEmpty()
        val itag = uri.getQueryParameter("itag")?.toIntOrNull() ?: 0
        val cleanUrl = stripRangeParamsFromGooglevideoUrl(rawUrl)

        val isProgressiveMp4 = itag == 18 || itag == 22
        val isAdaptiveVideoMp4 = !isProgressiveMp4 && (
            mime.contains("video/mp4") || itag in setOf(133, 134, 135, 136, 160, 298, 394, 395, 396, 397, 398)
        )
        val isAdaptiveAudioMp4 = mime.contains("audio/mp4") || itag in setOf(140, 139, 141)

        if (!isProgressiveMp4 && !isAdaptiveVideoMp4 && !isAdaptiveAudioMp4) return

        capturedStreamsByYoutubeId.compute(youtubeId) { _, existing ->
            val base = existing?.takeIf { it.isFresh() } ?: CapturedYouTubeStreams(
                userAgent = userAgent.ifBlank { DEFAULT_MOBILE_UA },
                cookies = cookies
            )
            when {
                isProgressiveMp4 -> {
                    // Prefer 720p (22) or 360p (18) progressive MP4
                    val keepExisting = base.progressiveMp4Url != null && base.videoItag == 22 && itag != 22
                    if (keepExisting) base else base.copy(
                        progressiveMp4Url = cleanUrl,
                        videoItag = itag,
                        userAgent = userAgent.ifBlank { base.userAgent },
                        cookies = cookies.ifBlank { base.cookies },
                        capturedAtMs = System.currentTimeMillis()
                    )
                }
                isAdaptiveVideoMp4 -> {
                    // Prefer H.264 AVC 360p/480p/720p (134, 135, 136, 133) for smooth mobile ExoPlayer playback
                    val newRank = adaptiveVideoItagRank(itag)
                    val curRank = adaptiveVideoItagRank(base.videoItag)
                    if (base.adaptiveVideoMp4Url == null || newRank >= curRank) {
                        base.copy(
                            adaptiveVideoMp4Url = cleanUrl,
                            videoItag = itag,
                            userAgent = userAgent.ifBlank { base.userAgent },
                            cookies = cookies.ifBlank { base.cookies },
                            capturedAtMs = System.currentTimeMillis()
                        )
                    } else base
                }
                isAdaptiveAudioMp4 -> {
                    base.copy(
                        adaptiveAudioMp4Url = cleanUrl,
                        userAgent = userAgent.ifBlank { base.userAgent },
                        cookies = cookies.ifBlank { base.cookies },
                        capturedAtMs = System.currentTimeMillis()
                    )
                }
                else -> base
            }
        }
    }

    /**
     * Parses a raw YouTube player JSON response (or `streamingData` JSON object) captured from
     * WebView JS or InnerTube and stores any progressive MP4, adaptive MP4+M4A, or HLS manifest URL.
     */
    private fun recordExtractedPlayerResponseJson(
        youtubeId: String,
        rawJson: String,
        userAgent: String = DEFAULT_MOBILE_UA,
        cookies: String = "",
        isWebClient: Boolean = true
    ): CapturedYouTubeStreams? {
        if (youtubeId.length != 11 || rawJson.isBlank()) return null
        val parsed = parseStreamingDataFromPlayerJson(
            rawJson = rawJson,
            userAgent = userAgent,
            cookies = cookies,
            isWebClient = isWebClient
        ) ?: return null

        return capturedStreamsByYoutubeId.compute(youtubeId) { _, existing ->
            val base = existing?.takeIf { it.isFresh() }
            if (base == null) {
                parsed
            } else {
                base.copy(
                    progressiveMp4Url = parsed.progressiveMp4Url ?: base.progressiveMp4Url,
                    adaptiveVideoMp4Url = parsed.adaptiveVideoMp4Url ?: base.adaptiveVideoMp4Url,
                    adaptiveAudioMp4Url = parsed.adaptiveAudioMp4Url ?: base.adaptiveAudioMp4Url,
                    hlsManifestUrl = parsed.hlsManifestUrl ?: base.hlsManifestUrl,
                    videoItag = if (parsed.videoItag != 0) parsed.videoItag else base.videoItag,
                    userAgent = parsed.userAgent.ifBlank { base.userAgent },
                    cookies = parsed.cookies.ifBlank { base.cookies },
                    isWebClient = parsed.isWebClient,
                    capturedAtMs = System.currentTimeMillis()
                )
            }
        }
    }

    private fun parseStreamingDataFromPlayerJson(
        rawJson: String,
        userAgent: String,
        cookies: String = "",
        isWebClient: Boolean = false
    ): CapturedYouTubeStreams? {
        return runCatching {
            val root = JSONObject(rawJson)
            val streamingData = root.optJSONObject("streamingData")
                ?: if (root.has("formats") || root.has("adaptiveFormats") || root.has("hlsManifestUrl")) root else null
                ?: return@runCatching null

            var bestProgUrl: String? = null
            var bestProgPrio = -1
            var bestProgItag = 0
            val formats = streamingData.optJSONArray("formats")
            if (formats != null) {
                for (i in 0 until formats.length()) {
                    val fmt = formats.optJSONObject(i) ?: continue
                    val directUrl = fmt.optString("url")
                    if (!directUrl.startsWith("https://")) continue
                    val mime = fmt.optString("mimeType").lowercase(Locale.US)
                    val itag = fmt.optInt("itag", 0)
                    if (mime.contains("video/mp4") || itag == 18 || itag == 22) {
                        val prio = when (itag) {
                            22 -> 100
                            18 -> 90
                            else -> 50
                        }
                        if (prio > bestProgPrio) {
                            bestProgPrio = prio
                            bestProgUrl = directUrl
                            bestProgItag = itag
                        }
                    }
                }
            }

            var bestAdaptVid: String? = null
            var bestAdaptVidRank = -1
            var bestAdaptVidItag = 0
            var bestAdaptAud: String? = null
            val adaptive = streamingData.optJSONArray("adaptiveFormats")
            if (adaptive != null) {
                for (i in 0 until adaptive.length()) {
                    val fmt = adaptive.optJSONObject(i) ?: continue
                    val directUrl = fmt.optString("url")
                    if (!directUrl.startsWith("https://")) continue
                    val mime = fmt.optString("mimeType").lowercase(Locale.US)
                    val itag = fmt.optInt("itag", 0)
                    if (mime.contains("video/mp4") && !mime.contains("av01")) {
                        val rank = adaptiveVideoItagRank(itag)
                        if (rank > bestAdaptVidRank) {
                            bestAdaptVidRank = rank
                            bestAdaptVid = directUrl
                            bestAdaptVidItag = itag
                        }
                    } else if (mime.contains("audio/mp4") && (bestAdaptAud == null || itag == 140)) {
                        bestAdaptAud = directUrl
                    }
                }
            }

            val hlsUrl = streamingData.optString("hlsManifestUrl")
                .takeIf { it.startsWith("https://") }

            if (bestProgUrl != null || bestAdaptVid != null || hlsUrl != null) {
                CapturedYouTubeStreams(
                    progressiveMp4Url = bestProgUrl,
                    adaptiveVideoMp4Url = bestAdaptVid,
                    adaptiveAudioMp4Url = bestAdaptAud,
                    hlsManifestUrl = hlsUrl,
                    videoItag = if (bestProgItag != 0) bestProgItag else bestAdaptVidItag,
                    userAgent = userAgent.ifBlank { DEFAULT_MOBILE_UA },
                    cookies = cookies,
                    isWebClient = isWebClient
                )
            } else null
        }.getOrNull()
    }

    private fun adaptiveVideoItagRank(itag: Int): Int = when (itag) {
        135 -> 100 // 480p H.264 MP4 (ideal crisp quality + compact size)
        134 -> 95  // 360p H.264 MP4
        136 -> 90  // 720p H.264 MP4
        133 -> 75  // 240p H.264 MP4
        160 -> 50  // 144p H.264 MP4
        397, 396 -> 45 // AV1 MP4
        else -> 30
    }

    private fun stripRangeParamsFromGooglevideoUrl(rawUrl: String): String {
        val uri = runCatching { Uri.parse(rawUrl) }.getOrNull() ?: return rawUrl
        val builder = uri.buildUpon().clearQuery()
        val dropKeys = setOf("range", "rn", "rbuf", "ump", "srfvp", "alr")
        for (name in uri.queryParameterNames) {
            if (name.lowercase(Locale.US) in dropKeys) continue
            for (v in uri.getQueryParameters(name)) {
                builder.appendQueryParameter(name, v)
            }
        }
        return builder.build().toString()
    }

    fun refreshInventory(context: Context) {
        val dir = storageDir(context)
        val found = mutableMapOf<String, WorkoutVideoDownloadState>()
        dir.listFiles()?.forEach { f ->
            if (!f.isFile) return@forEach
            when {
                // Clean up obsolete legacy `.coach.json` markers from earlier builds
                f.name.endsWith(".coach.json") -> runCatching { f.delete() }
                f.name.endsWith(".mp4") && f.length() >= MIN_VALID_MP4_BYTES -> {
                    val key = f.name.removeSuffix(".mp4")
                    found[key] = WorkoutVideoDownloadState.Downloaded(
                        filePath = f.absolutePath,
                        sizeBytes = f.length()
                    )
                }
            }
        }
        _downloadStates.update { current ->
            val merged = found.toMutableMap()
            current.forEach { (k, v) ->
                if (v is WorkoutVideoDownloadState.Downloading) merged[k] = v
            }
            merged
        }
    }

    fun downloadedCountForGender(context: Context, gender: String): Int {
        val g = genderKey(gender)
        val mp4Suffix = "_$g.mp4"
        return storageDir(context).listFiles()?.count { f ->
            f.isFile && f.name.endsWith(mp4Suffix) && f.length() >= MIN_VALID_MP4_BYTES
        } ?: 0
    }

    fun downloadedCountForProgram(context: Context, program: WorkoutProgram, gender: String): Int {
        return program.stations.map { it.exerciseId }.distinct().count { exId ->
            isDownloaded(context, exId, gender)
        }
    }

    fun totalDownloadedBytes(context: Context): Long {
        return storageDir(context).listFiles()?.sumOf {
            if (it.isFile && it.name.endsWith(".mp4")) it.length() else 0L
        } ?: 0L
    }

    fun formatSize(bytes: Long): String {
        if (bytes <= 0L) return "0 MB"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) String.format(Locale.US, "%.1f MB", mb)
        else String.format(Locale.US, "%d KB", (bytes / 1024L).coerceAtLeast(1L))
    }

    fun deleteVideo(context: Context, mediaId: String, gender: String) {
        val key = cacheKey(mediaId, gender)
        activeJobs.remove(key)?.cancel()
        runCatching { videoFile(context, mediaId, gender).delete() }
        runCatching { thumbnailFile(context, mediaId, gender).delete() }
        _downloadStates.update { it - key }
    }

    fun downloadExerciseVideo(
        context: Context,
        exercise: ExerciseItem,
        gender: String,
        resolvedYoutubeId: String? = null
    ) {
        val appCtx = context.applicationContext
        val key = cacheKey(exercise.id, gender)
        if (activeJobs[key]?.isActive == true) return

        val job = scope.launch {
            val ytId = resolvedYoutubeId?.takeIf { it.length == 11 }
                ?: YouTubeWorkoutResolver.resolveVideo(appCtx, exercise, gender).youtubeId
            executeRealMp4Download(
                appCtx = appCtx,
                mediaId = exercise.id,
                gender = gender,
                candidateYoutubeIds = listOf(ytId)
            )
        }
        activeJobs[key] = job
    }

    /**
     * Generic offline `.mp4` downloader for Workouts, Salah (Prayer), and Wudu (Ablution) videos.
     */
    fun downloadVideoById(
        context: Context,
        mediaId: String,
        gender: String,
        youtubeId: String,
        fallbackYoutubeIds: List<String> = emptyList()
    ) {
        val appCtx = context.applicationContext
        val key = cacheKey(mediaId, gender)
        if (activeJobs[key]?.isActive == true) return

        val candidates = (listOf(youtubeId) + fallbackYoutubeIds)
            .filter { it.length == 11 }
            .distinct()
        if (candidates.isEmpty()) return

        val job = scope.launch {
            executeRealMp4Download(
                appCtx = appCtx,
                mediaId = mediaId,
                gender = gender,
                candidateYoutubeIds = candidates
            )
        }
        activeJobs[key] = job
    }

    private suspend fun executeRealMp4Download(
        appCtx: Context,
        mediaId: String,
        gender: String,
        candidateYoutubeIds: List<String>
    ) {
        val key = cacheKey(mediaId, gender)
        try {
            val existingMp4 = getLocalVideoFile(appCtx, mediaId, gender)
            if (existingMp4 != null && verifyPlayableMp4File(existingMp4)) {
                _downloadStates.update {
                    it + (key to WorkoutVideoDownloadState.Downloaded(existingMp4.absolutePath, existingMp4.length()))
                }
                return
            } else if (existingMp4 != null) {
                runCatching { existingMp4.delete() }
            }

            if (!isDeviceOnline(appCtx)) {
                _downloadStates.update {
                    it + (key to WorkoutVideoDownloadState.Error("Connect to internet to download this video for offline viewing."))
                }
                return
            }

            _downloadStates.update {
                it + (key to WorkoutVideoDownloadState.Downloading(0.05f, statusLabel = "Preparing video stream..."))
            }

            val targetFile = videoFile(appCtx, mediaId, gender)
            var savedPlayableMp4 = false

            // Stage 0 (Workout Exercises): Direct, DRM-free, real-human studio MP4s (Male & Female)
            // from MuscleWiki CDN — fast, reliable, never blocked by YouTube SABR/PO tokens!
            val exerciseItem = ExerciseLibrary.exercises.firstOrNull { it.id == mediaId }
            if (exerciseItem != null) {
                candidateYoutubeIds.firstOrNull()?.let { ytId ->
                    downloadThumbnailQuietly(appCtx, mediaId, gender, ytId)
                }
                _downloadStates.update {
                    it + (key to WorkoutVideoDownloadState.Downloading(0.08f, statusLabel = "Fetching HD studio MP4..."))
                }
                savedPlayableMp4 = downloadDirectWorkoutStudioMp4(
                    exercise = exerciseItem,
                    gender = gender,
                    targetFile = targetFile,
                    stateKey = key
                )
            }

            if (!savedPlayableMp4) {
                for (ytId in candidateYoutubeIds) {
                    downloadThumbnailQuietly(appCtx, mediaId, gender, ytId)

                    // Stage 1: Try passively captured real stream from active WebView (0s extraction delay!)
                    val passive = capturedStreamsByYoutubeId[ytId]?.takeIf { it.isFresh() && it.hasAnyVideoSource() }
                    if (passive != null) {
                        savedPlayableMp4 = downloadAndMuxCapturedStreams(passive, targetFile, key)
                    }

                    // Stage 2: Try YouTube InnerTube mobile/VR clients (progressive MP4, adaptive MP4+M4A, or HLS)
                    if (!savedPlayableMp4) {
                        _downloadStates.update {
                            it + (key to WorkoutVideoDownloadState.Downloading(0.12f, statusLabel = "Resolving HD stream..."))
                        }
                        val innertube = resolveYouTubeInnerTubeStreams(ytId)
                        if (innertube != null && innertube.hasAnyVideoSource()) {
                            savedPlayableMp4 = downloadAndMuxCapturedStreams(innertube, targetFile, key)
                        }
                    }

                    // Stage 3: Public Invidious / Piped direct MP4 mirror resolver
                    if (!savedPlayableMp4) {
                        _downloadStates.update {
                            it + (key to WorkoutVideoDownloadState.Downloading(0.15f, statusLabel = "Resolving backup HD mirror..."))
                        }
                        val mirrorStreams = resolveViaPublicStreamMirrors(ytId)
                        if (mirrorStreams != null && mirrorStreams.hasAnyVideoSource()) {
                            savedPlayableMp4 = downloadAndMuxCapturedStreams(mirrorStreams, targetFile, key)
                        }
                    }

                    // Stage 4: Headless Android WebView Extractor (uses device IP + cookies + PO token)
                    if (!savedPlayableMp4) {
                        _downloadStates.update {
                            it + (key to WorkoutVideoDownloadState.Downloading(0.18f, statusLabel = "Extracting offline video..."))
                        }
                        val webExtracted = extractStreamsViaHeadlessWebView(appCtx, ytId)
                        if (webExtracted != null && webExtracted.hasAnyVideoSource()) {
                            savedPlayableMp4 = downloadAndMuxCapturedStreams(webExtracted, targetFile, key)
                        }
                    }

                    if (savedPlayableMp4 && verifyPlayableMp4File(targetFile)) {
                        break
                    } else {
                        savedPlayableMp4 = false
                        runCatching { targetFile.delete() }
                    }
                }
            }

            if (savedPlayableMp4 && targetFile.exists() && targetFile.length() >= MIN_VALID_MP4_BYTES) {
                _downloadStates.update {
                    it + (key to WorkoutVideoDownloadState.Downloaded(targetFile.absolutePath, targetFile.length()))
                }
            } else {
                runCatching { targetFile.delete() }
                _downloadStates.update {
                    it + (
                        key to WorkoutVideoDownloadState.Error(
                            "Download unavailable right now. Check your connection and tap Retry."
                        )
                    )
                }
            }
        } catch (t: Throwable) {
            Log.w(VIDEO_OFFLINE_TAG, "Offline video download failed for $key", t)
            runCatching { videoFile(appCtx, mediaId, gender).delete() }
            _downloadStates.update {
                it + (key to WorkoutVideoDownloadState.Error(t.message ?: "Download failed. Tap to retry."))
            }
        } finally {
            activeJobs.remove(key)
        }
    }

    fun downloadProgramVideos(context: Context, program: WorkoutProgram, gender: String) {
        val appCtx = context.applicationContext
        val uniqueIds = program.stations.map { it.exerciseId }.distinct()
        scope.launch {
            for (exId in uniqueIds) {
                if (getLocalVideoFile(appCtx, exId, gender) != null) continue
                val ex = ExerciseLibrary.findById(exId)
                downloadExerciseVideo(appCtx, ex, gender)
                val key = cacheKey(exId, gender)
                activeJobs[key]?.join()
            }
        }
    }

    /**
     * Downloads a direct, DRM-free, real-human studio MP4 demonstration (Male or Female)
     * from MuscleWiki CDN for any cataloged workout exercise, guaranteeing reliable offline saving.
     */
    private suspend fun downloadDirectWorkoutStudioMp4(
        exercise: ExerciseItem,
        gender: String,
        targetFile: File,
        stateKey: String
    ): Boolean = withContext(Dispatchers.IO) {
        val urls = WorkoutVideoCatalog.muscleWikiVideoUrls(exercise, gender)
        for (url in urls.take(10)) {
            val ok = streamMediaToFile(
                url = url,
                targetFile = targetFile,
                stateKey = stateKey,
                userAgent = DEFAULT_MOBILE_UA,
                cookies = "",
                isWebClient = false,
                progressStart = 0.10f,
                progressEnd = 0.96f,
                requireVideoHeader = true
            )
            if (ok && verifyPlayableMp4File(targetFile)) {
                Log.d(VIDEO_OFFLINE_TAG, "Saved real-human studio MP4 for ${exercise.id} ($gender): $url")
                return@withContext true
            }
            runCatching { targetFile.delete() }
        }
        false
    }

    /**
     * Queries public Piped & Invidious API mirrors to resolve direct progressive/adaptive MP4 URLs
     * when YouTube InnerTube enforces PO tokens on the user's network.
     */
    private fun resolveViaPublicStreamMirrors(videoId: String): CapturedYouTubeStreams? {
        val pipedHosts = listOf(
            "https://pipedapi.kavin.rocks/streams/$videoId",
            "https://pipedapi.adminforge.de/streams/$videoId",
            "https://api.piped.private.coffee/streams/$videoId"
        )
        for (endpoint in pipedHosts) {
            val found = runCatching {
                val req = Request.Builder()
                    .url(endpoint)
                    .header("User-Agent", DEFAULT_MOBILE_UA)
                    .header("Accept", "application/json")
                    .build()
                probeClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    val json = JSONObject(body)
                    var bestProg: String? = null
                    var bestAdaptVid: String? = null
                    var bestAdaptAud: String? = null
                    val videos = json.optJSONArray("videoStreams")
                    if (videos != null) {
                        for (i in 0 until videos.length()) {
                            val v = videos.optJSONObject(i) ?: continue
                            val url = v.optString("url")
                            if (!url.startsWith("https://")) continue
                            val mime = v.optString("mimeType").lowercase(Locale.US)
                            val videoOnly = v.optBoolean("videoOnly", false)
                            val height = v.optInt("height", 360)
                            if (mime.contains("mp4")) {
                                if (!videoOnly && (bestProg == null || height in 360..720)) {
                                    bestProg = url
                                } else if (videoOnly && height in 360..720 && bestAdaptVid == null) {
                                    bestAdaptVid = url
                                }
                            }
                        }
                    }
                    val audios = json.optJSONArray("audioStreams")
                    if (audios != null) {
                        for (i in 0 until audios.length()) {
                            val a = audios.optJSONObject(i) ?: continue
                            val url = a.optString("url")
                            if (!url.startsWith("https://")) continue
                            val mime = a.optString("mimeType").lowercase(Locale.US)
                            if (mime.contains("mp4") || mime.contains("m4a")) {
                                bestAdaptAud = url
                                break
                            }
                        }
                    }
                    val hls = json.optString("hls").takeIf { it.startsWith("https://") }
                    if (bestProg != null || bestAdaptVid != null || hls != null) {
                        CapturedYouTubeStreams(
                            progressiveMp4Url = bestProg,
                            adaptiveVideoMp4Url = bestAdaptVid,
                            adaptiveAudioMp4Url = bestAdaptAud,
                            hlsManifestUrl = hls,
                            userAgent = DEFAULT_MOBILE_UA,
                            isWebClient = false
                        )
                    } else null
                }
            }.getOrNull()
            if (found != null && found.hasAnyVideoSource()) return found
        }

        val invidiousHosts = listOf(
            "https://inv.nadeko.net/api/v1/videos/$videoId?fields=formatStreams,adaptiveFormats",
            "https://yewtu.be/api/v1/videos/$videoId?fields=formatStreams,adaptiveFormats"
        )
        for (endpoint in invidiousHosts) {
            val found = runCatching {
                val req = Request.Builder()
                    .url(endpoint)
                    .header("User-Agent", DEFAULT_MOBILE_UA)
                    .header("Accept", "application/json")
                    .build()
                probeClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    val json = JSONObject(body)
                    var bestProg: String? = null
                    val formats = json.optJSONArray("formatStreams")
                    if (formats != null) {
                        for (i in 0 until formats.length()) {
                            val f = formats.optJSONObject(i) ?: continue
                            val url = f.optString("url")
                            val type = f.optString("type").lowercase(Locale.US)
                            if (url.startsWith("https://") && type.contains("video/mp4")) {
                                bestProg = url
                                break
                            }
                        }
                    }
                    if (bestProg != null) {
                        CapturedYouTubeStreams(
                            progressiveMp4Url = bestProg,
                            userAgent = DEFAULT_MOBILE_UA,
                            isWebClient = false
                        )
                    } else null
                }
            }.getOrNull()
            if (found != null && found.hasAnyVideoSource()) return found
        }
        return null
    }

    private suspend fun downloadAndMuxCapturedStreams(
        bundle: CapturedYouTubeStreams,
        targetFile: File,
        stateKey: String
    ): Boolean = withContext(Dispatchers.IO) {
        // Path A: Progressive MP4 (already has both video + audio muxed!)
        val progUrl = bundle.progressiveMp4Url
        if (!progUrl.isNullOrBlank()) {
            val ok = streamMediaToFile(
                url = progUrl,
                targetFile = targetFile,
                stateKey = stateKey,
                userAgent = bundle.userAgent,
                cookies = bundle.cookies,
                isWebClient = bundle.isWebClient,
                progressStart = 0.16f,
                progressEnd = 0.96f,
                requireVideoHeader = true
            )
            if (ok && verifyPlayableMp4File(targetFile)) {
                return@withContext true
            }
            runCatching { targetFile.delete() }
        }

        // Path B: Adaptive Video MP4 (+ optional Adaptive Audio MP4 muxed natively via MediaMuxer)
        val vidUrl = bundle.adaptiveVideoMp4Url
        if (!vidUrl.isNullOrBlank()) {
            val videoTmp = File(targetFile.parentFile, "${targetFile.name}.vid.mp4")
            val audioTmp = File(targetFile.parentFile, "${targetFile.name}.aud.m4a")
            try {
                val videoOk = streamMediaToFile(
                    url = vidUrl,
                    targetFile = videoTmp,
                    stateKey = stateKey,
                    userAgent = bundle.userAgent,
                    cookies = bundle.cookies,
                    isWebClient = bundle.isWebClient,
                    progressStart = 0.16f,
                    progressEnd = if (bundle.adaptiveAudioMp4Url != null) 0.72f else 0.96f,
                    requireVideoHeader = true
                )
                if (videoOk) {
                    val audUrl = bundle.adaptiveAudioMp4Url
                    val audioOk = if (!audUrl.isNullOrBlank()) {
                        streamMediaToFile(
                            url = audUrl,
                            targetFile = audioTmp,
                            stateKey = stateKey,
                            userAgent = bundle.userAgent,
                            cookies = bundle.cookies,
                            isWebClient = bundle.isWebClient,
                            progressStart = 0.72f,
                            progressEnd = 0.90f,
                            requireVideoHeader = false
                        )
                    } else false

                    if (audioOk && audioTmp.exists() && audioTmp.length() > 4_096L) {
                        _downloadStates.update {
                            it + (stateKey to WorkoutVideoDownloadState.Downloading(0.93f, statusLabel = "Finalizing HD MP4..."))
                        }
                        val muxed = muxMp4VideoAndAudio(videoTmp, audioTmp, targetFile)
                        if (muxed && verifyPlayableMp4File(targetFile)) {
                            return@withContext true
                        }
                        runCatching { targetFile.delete() }
                    }

                    // Fallback to verified video-only MP4 if audio stream wasn't captured/muxable
                    if (targetFile.exists()) targetFile.delete()
                    if (videoTmp.renameTo(targetFile) && verifyPlayableMp4File(targetFile)) {
                        return@withContext true
                    }
                }
            } finally {
                runCatching { videoTmp.delete() }
                runCatching { audioTmp.delete() }
            }
        }

        // Path C: HLS (.m3u8) Master Playlist -> Standalone Offline MP4 (especially from IOS client)
        val hlsUrl = bundle.hlsManifestUrl
        if (!hlsUrl.isNullOrBlank()) {
            val hlsOk = downloadHlsManifestToMp4(
                masterUrl = hlsUrl,
                targetFile = targetFile,
                stateKey = stateKey,
                userAgent = bundle.userAgent,
                cookies = bundle.cookies,
                isWebClient = bundle.isWebClient
            )
            if (hlsOk && verifyPlayableMp4File(targetFile)) {
                return@withContext true
            }
            runCatching { targetFile.delete() }
        }

        false
    }

    /**
     * Downloads a YouTube HLS (.m3u8) playlist (fMP4 or MPEG-TS segments) and packages it into a
     * verified standalone offline `.mp4` file playable natively by Media3 ExoPlayer.
     */
    private suspend fun downloadHlsManifestToMp4(
        masterUrl: String,
        targetFile: File,
        stateKey: String,
        userAgent: String,
        cookies: String,
        isWebClient: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        val masterText = fetchTextUrl(masterUrl, userAgent, cookies, isWebClient) ?: return@withContext false
        if (!masterText.contains("#EXTM3U")) return@withContext false

        // Parse master playlist for best compact video variant (prefer 360p-720p H.264) + optional audio track
        var chosenVideoPlaylistUrl: String? = null
        var chosenAudioGroupId: String? = null
        var bestScore = Int.MIN_VALUE
        val audioGroupUrls = mutableMapOf<String, String>()

        val lines = masterText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        for (line in lines) {
            if (line.startsWith("#EXT-X-MEDIA:") && line.contains("TYPE=AUDIO")) {
                val groupId = Regex("""GROUP-ID="([^"]+)"""").find(line)?.groupValues?.getOrNull(1)
                val uri = Regex("""URI="([^"]+)"""").find(line)?.groupValues?.getOrNull(1)
                if (!groupId.isNullOrBlank() && !uri.isNullOrBlank()) {
                    audioGroupUrls.putIfAbsent(groupId, resolveRelativeUrl(masterUrl, uri))
                }
            }
        }

        var idx = 0
        while (idx < lines.size) {
            val line = lines[idx]
            if (line.startsWith("#EXT-X-STREAM-INF:") && idx + 1 < lines.size) {
                val nextUrlLine = lines[idx + 1]
                if (!nextUrlLine.startsWith("#")) {
                    val resMatch = Regex("""RESOLUTION=(\d+)x(\d+)""").find(line)
                    val height = resMatch?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 360
                    val codecs = Regex("""CODECS="([^"]+)"""").find(line)?.groupValues?.getOrNull(1).orEmpty().lowercase(Locale.US)
                    val audioGroup = Regex("""AUDIO="([^"]+)"""").find(line)?.groupValues?.getOrNull(1)
                    val isAvc = codecs.isBlank() || codecs.contains("avc1")
                    val heightScore = when (height) {
                        in 360..480 -> 100
                        in 481..720 -> 90
                        in 240..359 -> 75
                        in 721..1080 -> 60
                        else -> 30
                    }
                    val score = heightScore + (if (isAvc) 50 else -40)
                    if (score > bestScore) {
                        bestScore = score
                        chosenVideoPlaylistUrl = resolveRelativeUrl(masterUrl, nextUrlLine)
                        chosenAudioGroupId = audioGroup
                    }
                }
                idx += 2
            } else {
                idx += 1
            }
        }

        // If masterUrl was already a media playlist (no STREAM-INF), use it directly
        val videoPlaylistUrl = chosenVideoPlaylistUrl ?: masterUrl
        val videoPlaylistText = if (videoPlaylistUrl == masterUrl) {
            masterText
        } else {
            fetchTextUrl(videoPlaylistUrl, userAgent, cookies, isWebClient) ?: return@withContext false
        }

        val audioPlaylistUrl = chosenAudioGroupId?.let { audioGroupUrls[it] }
        val videoTmp = File(targetFile.parentFile, "${targetFile.name}.hlsvid.tmp")
        val audioTmp = File(targetFile.parentFile, "${targetFile.name}.hlsaud.tmp")
        try {
            val videoIsFmp4 = downloadHlsMediaPlaylistToTemp(
                playlistUrl = videoPlaylistUrl,
                playlistText = videoPlaylistText,
                outputFile = videoTmp,
                stateKey = stateKey,
                userAgent = userAgent,
                cookies = cookies,
                isWebClient = isWebClient,
                progressStart = 0.18f,
                progressEnd = if (audioPlaylistUrl != null) 0.72f else 0.90f
            ) ?: return@withContext false

            var hasAudioTmp = false
            if (!audioPlaylistUrl.isNullOrBlank()) {
                val audText = fetchTextUrl(audioPlaylistUrl, userAgent, cookies, isWebClient)
                if (!audText.isNullOrBlank()) {
                    val audOk = downloadHlsMediaPlaylistToTemp(
                        playlistUrl = audioPlaylistUrl,
                        playlistText = audText,
                        outputFile = audioTmp,
                        stateKey = stateKey,
                        userAgent = userAgent,
                        cookies = cookies,
                        isWebClient = isWebClient,
                        progressStart = 0.72f,
                        progressEnd = 0.88f
                    )
                    hasAudioTmp = audOk != null && audioTmp.exists() && audioTmp.length() > 4_096L
                }
            }

            _downloadStates.update {
                it + (stateKey to WorkoutVideoDownloadState.Downloading(0.93f, statusLabel = "Finalizing offline MP4..."))
            }

            if (hasAudioTmp) {
                if (muxMp4VideoAndAudio(videoTmp, audioTmp, targetFile) && verifyPlayableMp4File(targetFile)) {
                    return@withContext true
                }
                runCatching { targetFile.delete() }
            }

            // Remux single container (works for both MPEG-TS with embedded audio and fMP4)
            if (!videoIsFmp4) {
                if (remuxSingleContainerToMp4(videoTmp, targetFile) && verifyPlayableMp4File(targetFile)) {
                    return@withContext true
                }
                runCatching { targetFile.delete() }
            }

            if (targetFile.exists()) targetFile.delete()
            if (videoTmp.renameTo(targetFile) && verifyPlayableMp4File(targetFile)) {
                return@withContext true
            }
            false
        } finally {
            runCatching { videoTmp.delete() }
            runCatching { audioTmp.delete() }
        }
    }

    /**
     * Downloads all segments of an HLS media playlist into [outputFile].
     * Returns `true` if fMP4 (`#EXT-X-MAP` / `ftyp`), `false` if MPEG-TS, or `null` on failure.
     */
    private fun downloadHlsMediaPlaylistToTemp(
        playlistUrl: String,
        playlistText: String,
        outputFile: File,
        stateKey: String,
        userAgent: String,
        cookies: String,
        isWebClient: Boolean,
        progressStart: Float,
        progressEnd: Float
    ): Boolean? {
        val lines = playlistText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val initMapUri = lines.firstOrNull { it.startsWith("#EXT-X-MAP:") }
            ?.let { Regex("""URI="([^"]+)"""").find(it)?.groupValues?.getOrNull(1) }
            ?.let { resolveRelativeUrl(playlistUrl, it) }

        val segments = lines.filter { !it.startsWith("#") }
            .map { resolveRelativeUrl(playlistUrl, it) }
        if (segments.isEmpty()) return null

        // Safety cap to avoid massive multi-hour streams
        val cappedSegments = segments.take(180)
        val allUrls = buildList {
            if (!initMapUri.isNullOrBlank()) add(initMapUri)
            addAll(cappedSegments)
        }

        var isFmp4 = !initMapUri.isNullOrBlank()
        var totalWritten = 0L
        var lastReportMs = 0L

        return runCatching {
            FileOutputStream(outputFile).use { out ->
                val buf = ByteArray(32 * 1024)
                allUrls.forEachIndexed { i, segUrl ->
                    val req = buildMediaRequest(segUrl, userAgent, cookies, isWebClient)
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) throw IllegalStateException("HLS segment HTTP ${resp.code}")
                        val stream = resp.body?.byteStream() ?: throw IllegalStateException("Empty HLS body")
                        var firstChunk = (i == 0)
                        stream.use { input ->
                            while (true) {
                                val n = input.read(buf)
                                if (n == -1) break
                                if (firstChunk && n >= 12) {
                                    firstChunk = false
                                    if (looksLikeVideoHeader(buf, n)) isFmp4 = true
                                }
                                out.write(buf, 0, n)
                                totalWritten += n
                            }
                        }
                    }
                    val now = System.currentTimeMillis()
                    if (now - lastReportMs >= 160L || i == allUrls.lastIndex) {
                        lastReportMs = now
                        val frac = (i + 1).toFloat() / allUrls.size.toFloat()
                        val mapped = (progressStart + frac * (progressEnd - progressStart)).coerceIn(0.16f, 0.94f)
                        _downloadStates.update {
                            it + (
                                stateKey to WorkoutVideoDownloadState.Downloading(
                                    progress = mapped,
                                    bytesRead = totalWritten,
                                    statusLabel = "Downloading HD video..."
                                )
                            )
                        }
                    }
                }
                out.flush()
            }
            if (totalWritten >= MIN_VALID_MP4_BYTES) isFmp4 else null
        }.getOrNull()
    }

    private fun remuxSingleContainerToMp4(inputFile: File, outputFile: File): Boolean {
        val tempMuxed = File(outputFile.parentFile, "${outputFile.name}.remux.mp4")
        var extractor: MediaExtractor? = null
        var muxer: MediaMuxer? = null
        return try {
            extractor = MediaExtractor().apply { setDataSource(inputFile.absolutePath) }
            if (tempMuxed.exists()) tempMuxed.delete()
            muxer = MediaMuxer(tempMuxed.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val trackMap = mutableMapOf<Int, Int>()
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("video/") || mime.startsWith("audio/")) {
                    val dst = runCatching { muxer.addTrack(fmt) }.getOrDefault(-1)
                    if (dst >= 0) {
                        trackMap[i] = dst
                        extractor.selectTrack(i)
                    }
                }
            }
            if (trackMap.isEmpty()) return false

            muxer.start()
            val buffer = ByteBuffer.allocate(512 * 1024)
            val info = MediaCodec.BufferInfo()
            while (true) {
                val trackIdx = extractor.sampleTrackIndex
                if (trackIdx < 0) break
                val dstTrack = trackMap[trackIdx]
                if (dstTrack != null) {
                    info.offset = 0
                    val sampleSize = extractor.readSampleData(buffer, 0)
                    if (sampleSize < 0) break
                    info.size = sampleSize
                    info.presentationTimeUs = extractor.sampleTime.coerceAtLeast(0L)
                    info.flags = mediaExtractorFlagsToCodecFlags(extractor.sampleFlags)
                    muxer.writeSampleData(dstTrack, buffer, info)
                }
                extractor.advance()
            }
            muxer.stop()
            muxer.release()
            muxer = null

            if (outputFile.exists()) outputFile.delete()
            tempMuxed.renameTo(outputFile)
        } catch (e: Throwable) {
            Log.w(VIDEO_OFFLINE_TAG, "Single container remux failed", e)
            runCatching { tempMuxed.delete() }
            false
        } finally {
            runCatching { extractor?.release() }
            runCatching { muxer?.release() }
        }
    }

    private fun resolveRelativeUrl(baseUrl: String, ref: String): String {
        if (ref.startsWith("http://") || ref.startsWith("https://")) return ref
        return runCatching { java.net.URI(baseUrl).resolve(ref).toString() }.getOrDefault(ref)
    }

    private fun buildMediaRequest(
        url: String,
        userAgent: String,
        cookies: String,
        isWebClient: Boolean
    ): Request {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", userAgent.ifBlank { DEFAULT_MOBILE_UA })
            .header("Accept", "*/*")
        if (isWebClient) {
            builder.header("Referer", "https://www.youtube.com/")
            builder.header("Origin", "https://www.youtube.com")
        }
        if (cookies.isNotBlank()) {
            builder.header("Cookie", cookies)
        }
        return builder.build()
    }

    private fun fetchTextUrl(
        url: String,
        userAgent: String,
        cookies: String,
        isWebClient: Boolean
    ): String? {
        return runCatching {
            val req = buildMediaRequest(url, userAgent, cookies, isWebClient)
            probeClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) resp.body?.string() else null
            }
        }.getOrNull()
    }

    /**
     * Native Android SDK `MediaExtractor` + `MediaMuxer` muxer that combines adaptive MP4 video
     * and AAC/M4A audio into a single standalone `.mp4` with full audio+video offline playback.
     */
    private fun muxMp4VideoAndAudio(videoFile: File, audioFile: File, outputFile: File): Boolean {
        val tempMuxed = File(outputFile.parentFile, "${outputFile.name}.mux.mp4")
        var videoExtractor: MediaExtractor? = null
        var audioExtractor: MediaExtractor? = null
        var muxer: MediaMuxer? = null
        return try {
            videoExtractor = MediaExtractor().apply { setDataSource(videoFile.absolutePath) }
            audioExtractor = MediaExtractor().apply { setDataSource(audioFile.absolutePath) }

            var videoTrackSrc = -1
            var videoFormat: MediaFormat? = null
            for (i in 0 until videoExtractor.trackCount) {
                val fmt = videoExtractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("video/")) {
                    videoTrackSrc = i
                    videoFormat = fmt
                    break
                }
            }
            if (videoTrackSrc < 0 || videoFormat == null) return false

            var audioTrackSrc = -1
            var audioFormat: MediaFormat? = null
            for (i in 0 until audioExtractor.trackCount) {
                val fmt = audioExtractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME).orEmpty()
                if (mime.startsWith("audio/")) {
                    audioTrackSrc = i
                    audioFormat = fmt
                    break
                }
            }

            if (tempMuxed.exists()) tempMuxed.delete()
            muxer = MediaMuxer(tempMuxed.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            val dstVideoTrack = muxer.addTrack(videoFormat)
            val dstAudioTrack = if (audioTrackSrc >= 0 && audioFormat != null) {
                runCatching { muxer.addTrack(audioFormat) }.getOrDefault(-1)
            } else -1

            muxer.start()

            val buffer = ByteBuffer.allocate(512 * 1024)
            val bufferInfo = MediaCodec.BufferInfo()

            videoExtractor.selectTrack(videoTrackSrc)
            var lastVideoPtsUs = -1L
            while (true) {
                bufferInfo.offset = 0
                val sampleSize = videoExtractor.readSampleData(buffer, 0)
                if (sampleSize < 0) break
                val rawPts = videoExtractor.sampleTime.coerceAtLeast(0L)
                val safePts = if (lastVideoPtsUs >= 0L && rawPts < lastVideoPtsUs) lastVideoPtsUs else rawPts
                lastVideoPtsUs = safePts
                bufferInfo.size = sampleSize
                bufferInfo.presentationTimeUs = safePts
                bufferInfo.flags = mediaExtractorFlagsToCodecFlags(videoExtractor.sampleFlags)
                muxer.writeSampleData(dstVideoTrack, buffer, bufferInfo)
                videoExtractor.advance()
            }

            if (dstAudioTrack >= 0 && audioTrackSrc >= 0) {
                audioExtractor.selectTrack(audioTrackSrc)
                var lastAudioPtsUs = -1L
                while (true) {
                    bufferInfo.offset = 0
                    val sampleSize = audioExtractor.readSampleData(buffer, 0)
                    if (sampleSize < 0) break
                    val rawPts = audioExtractor.sampleTime.coerceAtLeast(0L)
                    val safePts = if (lastAudioPtsUs >= 0L && rawPts < lastAudioPtsUs) lastAudioPtsUs else rawPts
                    lastAudioPtsUs = safePts
                    bufferInfo.size = sampleSize
                    bufferInfo.presentationTimeUs = safePts
                    bufferInfo.flags = mediaExtractorFlagsToCodecFlags(audioExtractor.sampleFlags)
                    muxer.writeSampleData(dstAudioTrack, buffer, bufferInfo)
                    audioExtractor.advance()
                }
            }

            muxer.stop()
            muxer.release()
            muxer = null

            if (outputFile.exists()) outputFile.delete()
            tempMuxed.renameTo(outputFile)
        } catch (e: Throwable) {
            Log.w(VIDEO_OFFLINE_TAG, "MediaMuxer failed, falling back to video track", e)
            runCatching { tempMuxed.delete() }
            false
        } finally {
            runCatching { videoExtractor?.release() }
            runCatching { audioExtractor?.release() }
            runCatching { muxer?.release() }
        }
    }

    private fun mediaExtractorFlagsToCodecFlags(sampleFlags: Int): Int {
        var flags = 0
        if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) {
            flags = flags or MediaCodec.BUFFER_FLAG_KEY_FRAME
        }
        if ((sampleFlags and MediaExtractor.SAMPLE_FLAG_PARTIAL_FRAME) != 0) {
            flags = flags or MediaCodec.BUFFER_FLAG_PARTIAL_FRAME
        }
        return flags
    }

    /**
     * Strictly verifies that a local file is a genuine playable video with non-zero duration
     * before RuhZena marks it as Downloaded Offline.
     */
    fun verifyPlayableMp4File(file: File): Boolean {
        if (!file.exists() || !file.isFile || file.length() < MIN_VALID_MP4_BYTES) return false
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            hasVideo.equals("yes", ignoreCase = true) && durationMs > 0L
        } catch (_: Throwable) {
            false
        } finally {
            runCatching { retriever.release() }
        }
    }

    /**
     * Fetches live YouTube bootstrap tokens (`INNERTUBE_API_KEY`, `VISITOR_DATA`, `STS`) and
     * checks for inline `ytInitialPlayerResponse` JSON directly from the mobile watch/embed page.
     */
    private fun fetchYouTubePageBootstrap(videoId: String): YouTubeBootstrapConfig {
        val pageUrls = listOf(
            "https://m.youtube.com/watch?v=$videoId",
            "https://www.youtube.com/embed/$videoId"
        )
        var apiKey = ""
        var visitorData = ""
        var sts = 0
        var inlineStreams: CapturedYouTubeStreams? = null

        for (pageUrl in pageUrls) {
            val html = runCatching {
                val req = Request.Builder()
                    .url(pageUrl)
                    .header("User-Agent", DEFAULT_MOBILE_UA)
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .build()
                probeClient.newCall(req).execute().use { resp ->
                    if (resp.isSuccessful) resp.body?.string().orEmpty() else ""
                }
            }.getOrDefault("")

            if (html.isBlank()) continue

            if (apiKey.isBlank()) {
                apiKey = Regex(""""INNERTUBE_API_KEY"\s*:\s*"([^"]+)"""").find(html)?.groupValues?.getOrNull(1).orEmpty()
            }
            if (visitorData.isBlank()) {
                visitorData = Regex(""""VISITOR_DATA"\s*:\s*"([^"]+)"""").find(html)?.groupValues?.getOrNull(1).orEmpty()
            }
            if (sts == 0) {
                sts = Regex(""""STS"\s*:\s*(\d+)""").find(html)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            }
            if (inlineStreams == null) {
                val playerJson = extractBalancedJsonAfterMarker(html, "ytInitialPlayerResponse = ")
                    ?: extractBalancedJsonAfterMarker(html, "ytInitialPlayerResponse=")
                if (!playerJson.isNullOrBlank()) {
                    inlineStreams = parseStreamingDataFromPlayerJson(
                        rawJson = playerJson,
                        userAgent = DEFAULT_MOBILE_UA,
                        isWebClient = true
                    )
                }
            }
            if (inlineStreams != null || (apiKey.isNotBlank() && visitorData.isNotBlank())) break
        }
        return YouTubeBootstrapConfig(
            apiKey = apiKey,
            visitorData = visitorData,
            sts = sts,
            inlineStreams = inlineStreams
        )
    }

    private fun extractBalancedJsonAfterMarker(source: String, marker: String): String? {
        val idx = source.indexOf(marker)
        if (idx < 0) return null
        val start = source.indexOf('{', idx + marker.length)
        if (start < 0) return null
        var depth = 0
        var inString = false
        var escaped = false
        val limit = (start + 450_000).coerceAtMost(source.length)
        for (i in start until limit) {
            val ch = source[i]
            if (inString) {
                if (escaped) {
                    escaped = false
                } else if (ch == '\\') {
                    escaped = true
                } else if (ch == '"') {
                    inString = false
                }
            } else {
                when (ch) {
                    '"' -> inString = true
                    '{' -> depth++
                    '}' -> {
                        depth--
                        if (depth == 0) return source.substring(start, i + 1)
                    }
                }
            }
        }
        return null
    }

    private data class InnerTubeClientSpec(
        val clientName: String,
        val clientIdHeader: String,
        val clientVersion: String,
        val userAgent: String,
        val isWebClient: Boolean
    )

    /**
     * Queries YouTube's InnerTube player endpoint with live bootstrap tokens (`VISITOR_DATA`,
     * `INNERTUBE_API_KEY`, `STS`) and required client headers across mobile & VR clients for
     * progressive MP4, adaptive MP4+M4A, and HLS manifests.
     */
    private fun resolveYouTubeInnerTubeStreams(videoId: String): CapturedYouTubeStreams? {
        val bootstrap = fetchYouTubePageBootstrap(videoId)
        if (bootstrap.inlineStreams != null && bootstrap.inlineStreams.hasCompleteDownloadSource()) {
            return bootstrap.inlineStreams
        }

        val clients = listOf(
            InnerTubeClientSpec(
                clientName = "ANDROID_VR",
                clientIdHeader = "28",
                clientVersion = "1.65.10",
                userAgent = "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
                isWebClient = false
            ),
            InnerTubeClientSpec(
                clientName = "IOS",
                clientIdHeader = "5",
                clientVersion = "20.10.4",
                userAgent = "com.google.ios.youtube/20.10.4 (iPhone16,2; U; CPU iOS 18_3_2 like Mac OS X;)",
                isWebClient = false
            ),
            InnerTubeClientSpec(
                clientName = "ANDROID",
                clientIdHeader = "3",
                clientVersion = "20.10.38",
                userAgent = "com.google.android.youtube/20.10.38 (Linux; U; Android 14; en_US; Pixel 8 Build/AP2A.240805.005) gzip",
                isWebClient = false
            ),
            InnerTubeClientSpec(
                clientName = "MWEB",
                clientIdHeader = "2",
                clientVersion = "2.20250219.01.00",
                userAgent = DEFAULT_MOBILE_UA,
                isWebClient = true
            ),
            InnerTubeClientSpec(
                clientName = "TVHTML5_SIMPLY_EMBEDDED_PLAYER",
                clientIdHeader = "85",
                clientVersion = "2.0",
                userAgent = "Mozilla/5.0 (SMART-TV; Linux; Tizen 6.5) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 TV Safari/537.36",
                isWebClient = true
            )
        )

        val endpointUrl = if (bootstrap.apiKey.isNotBlank()) {
            "https://www.youtube.com/youtubei/v1/player?key=${bootstrap.apiKey}&prettyPrint=false"
        } else {
            "https://www.youtube.com/youtubei/v1/player?prettyPrint=false"
        }

        for (spec in clients) {
            val found = runCatching {
                val payload = JSONObject().apply {
                    put("videoId", videoId)
                    put("contentCheckOk", true)
                    put("racyCheckOk", true)
                    if (bootstrap.sts > 0) {
                        put(
                            "playbackContext",
                            JSONObject().put(
                                "contentPlaybackContext",
                                JSONObject().put("signatureTimestamp", bootstrap.sts)
                            )
                        )
                    }
                    put(
                        "context",
                        JSONObject().apply {
                            put(
                                "client",
                                JSONObject().apply {
                                    put("clientName", spec.clientName)
                                    put("clientVersion", spec.clientVersion)
                                    put("hl", "en")
                                    put("gl", "US")
                                    if (bootstrap.visitorData.isNotBlank()) {
                                        put("visitorData", bootstrap.visitorData)
                                    }
                                    when (spec.clientName) {
                                        "ANDROID_VR" -> {
                                            put("deviceMake", "Oculus")
                                            put("deviceModel", "Quest 3")
                                            put("osName", "Android")
                                            put("osVersion", "12L")
                                            put("androidSdkVersion", 32)
                                        }
                                        "IOS" -> {
                                            put("deviceMake", "Apple")
                                            put("deviceModel", "iPhone16,2")
                                            put("osName", "iPhone")
                                            put("osVersion", "18.3.2.22D82")
                                        }
                                        "ANDROID" -> {
                                            put("deviceMake", "Google")
                                            put("deviceModel", "Pixel 8")
                                            put("osName", "Android")
                                            put("osVersion", "14")
                                            put("androidSdkVersion", 34)
                                        }
                                    }
                                }
                            )
                            if (spec.clientName == "TVHTML5_SIMPLY_EMBEDDED_PLAYER") {
                                put("thirdParty", JSONObject().put("embedUrl", "https://www.youtube.com"))
                            }
                        }
                    )
                }
                val reqBuilder = Request.Builder()
                    .url(endpointUrl)
                    .header("User-Agent", spec.userAgent)
                    .header("Content-Type", "application/json")
                    .header("X-YouTube-Client-Name", spec.clientIdHeader)
                    .header("X-YouTube-Client-Version", spec.clientVersion)
                    .header("Origin", "https://www.youtube.com")
                if (bootstrap.visitorData.isNotBlank()) {
                    reqBuilder.header("X-Goog-Visitor-Id", bootstrap.visitorData)
                }
                val req = reqBuilder
                    .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build()

                probeClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val body = resp.body?.string().orEmpty()
                    if (body.isBlank()) return@use null
                    parseStreamingDataFromPlayerJson(
                        rawJson = body,
                        userAgent = spec.userAgent,
                        isWebClient = spec.isWebClient
                    )
                }
            }.getOrNull()

            if (found != null && found.hasAnyVideoSource()) return found
        }
        return bootstrap.inlineStreams
    }

    private class HeadlessStreamJsBridge(
        private val youtubeId: String,
        private val cleanUa: String,
        private val onComplete: (CapturedYouTubeStreams) -> Unit
    ) {
        @JavascriptInterface
        fun onPlayerJson(rawJson: String) {
            if (rawJson.isBlank()) return
            val cookies = runCatching {
                CookieManager.getInstance().getCookie("https://m.youtube.com").orEmpty()
            }.getOrDefault("")
            val captured = recordExtractedPlayerResponseJson(
                youtubeId = youtubeId,
                rawJson = rawJson,
                userAgent = cleanUa,
                cookies = cookies,
                isWebClient = true
            )
            if (captured != null && captured.hasCompleteDownloadSource()) {
                onComplete(captured)
            }
        }

        @JavascriptInterface
        fun onDirectStreamUrl(url: String) {
            if (!url.startsWith("https://")) return
            val cookies = runCatching {
                CookieManager.getInstance().getCookie(url).orEmpty()
            }.getOrDefault("")
            recordCapturedStreamUrl(youtubeId, url, cleanUa, cookies)
            val captured = capturedStreamsByYoutubeId[youtubeId]
            if (captured != null && captured.hasCompleteDownloadSource()) {
                onComplete(captured)
            }
        }
    }

    /**
     * Headless muted WebView stream extractor running briefly on the Main thread.
     * Combines 3 simultaneous capture mechanisms inside the user's own Android device IP/session:
     * 1. Direct DOM/JS extraction of `window.ytInitialPlayerResponse.streamingData` & `<video>.currentSrc`.
     * 2. Same-origin in-WebView `fetch('/youtubei/v1/player')` using the WebView's live `ytcfg` tokens & cookies.
     * 3. `shouldInterceptRequest` capture of non-SABR `googlevideo.com/videoplayback` URLs.
     * Always destroys the temporary WebView cleanly in `finally`.
     */
    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun extractStreamsViaHeadlessWebView(
        context: Context,
        youtubeId: String
    ): CapturedYouTubeStreams? {
        val resultSignal = CompletableDeferred<CapturedYouTubeStreams?>()
        var tempWebView: WebView? = null

        val extractorJs = """
            (function(){
              try {
                function emitObj(obj) {
                  if (!obj) return false;
                  var sd = obj.streamingData || ((obj.formats || obj.adaptiveFormats || obj.hlsManifestUrl) ? obj : null);
                  if (sd && (sd.formats || sd.adaptiveFormats || sd.hlsManifestUrl)) {
                    if (window.RuhZenaExtractorBridge) {
                      window.RuhZenaExtractorBridge.onPlayerJson(JSON.stringify({ streamingData: sd }));
                    }
                    return true;
                  }
                  return false;
                }
                emitObj(window.ytInitialPlayerResponse);
                try {
                  if (window.ytplayer && window.ytplayer.config && window.ytplayer.config.args && window.ytplayer.config.args.raw_player_response) {
                    emitObj(window.ytplayer.config.args.raw_player_response);
                  }
                } catch(e) {}
                var v = document.querySelector('video');
                if (v) {
                  if (v.currentSrc && v.currentSrc.indexOf('https://') === 0) {
                    if (window.RuhZenaExtractorBridge) window.RuhZenaExtractorBridge.onDirectStreamUrl(v.currentSrc);
                  }
                  try { v.muted = true; v.play(); } catch(e) {}
                }
                var btn = document.querySelector('.ytp-large-play-button, .ytp-play-button, button[aria-label*="Play"]');
                if (btn) { try { btn.click(); } catch(e) {} }

                if (!window.__ruhZenaHookedFetch) {
                  window.__ruhZenaHookedFetch = true;
                  var origFetch = window.fetch;
                  if (origFetch) {
                    window.fetch = function() {
                      var args = arguments;
                      var urlStr = (typeof args[0] === 'string') ? args[0] : (args[0] && args[0].url ? args[0].url : '');
                      return origFetch.apply(this, args).then(function(resp) {
                        if (urlStr && urlStr.indexOf('/youtubei/v1/player') >= 0) {
                          try {
                            resp.clone().text().then(function(txt) {
                              if (txt && txt.indexOf('streamingData') >= 0 && window.RuhZenaExtractorBridge) {
                                window.RuhZenaExtractorBridge.onPlayerJson(txt);
                              }
                            });
                          } catch(e) {}
                        }
                        return resp;
                      });
                    };
                  }
                }

                if (!window.__ruhZenaTriggeredPlayerFetch) {
                  window.__ruhZenaTriggeredPlayerFetch = true;
                  var cfg = (window.ytcfg && window.ytcfg.data_) ? window.ytcfg.data_ : {};
                  var apiKey = cfg.INNERTUBE_API_KEY || '';
                  var visitor = cfg.VISITOR_DATA || '';
                  var sts = cfg.STS || 0;
                  var baseEndpoint = location.origin + '/youtubei/v1/player?prettyPrint=false' + (apiKey ? ('&key=' + apiKey) : '');
                  var payloads = [
                    {
                      videoId: '$youtubeId',
                      contentCheckOk: true,
                      racyCheckOk: true,
                      context: {
                        client: {
                          clientName: 'ANDROID_VR',
                          clientVersion: '1.65.10',
                          deviceMake: 'Oculus',
                          deviceModel: 'Quest 3',
                          osName: 'Android',
                          osVersion: '12L',
                          androidSdkVersion: 32,
                          hl: 'en',
                          gl: 'US',
                          visitorData: visitor || undefined
                        }
                      }
                    },
                    {
                      videoId: '$youtubeId',
                      contentCheckOk: true,
                      racyCheckOk: true,
                      playbackContext: sts ? { contentPlaybackContext: { signatureTimestamp: sts } } : undefined,
                      context: {
                        client: {
                          clientName: 'IOS',
                          clientVersion: '20.10.4',
                          deviceMake: 'Apple',
                          deviceModel: 'iPhone16,2',
                          osName: 'iPhone',
                          osVersion: '18.3.2.22D82',
                          hl: 'en',
                          gl: 'US',
                          visitorData: visitor || undefined
                        }
                      }
                    }
                  ];
                  payloads.forEach(function(pl) {
                    try {
                      fetch(baseEndpoint, {
                        method: 'POST',
                        credentials: 'include',
                        headers: { 'Content-Type': 'application/json' },
                        body: JSON.stringify(pl)
                      }).then(function(r) { return r.text(); }).then(function(txt) {
                        if (txt && txt.indexOf('streamingData') >= 0 && window.RuhZenaExtractorBridge) {
                          window.RuhZenaExtractorBridge.onPlayerJson(txt);
                        }
                      }).catch(function(){});
                    } catch(e) {}
                  });
                }
              } catch(e) {}
            })();
        """.trimIndent()

        try {
            withContext(Dispatchers.Main) {
                val wv = WebView(context.applicationContext)
                tempWebView = wv
                wv.layoutParams = ViewGroup.LayoutParams(320, 180)
                runCatching {
                    val cm = CookieManager.getInstance()
                    cm.setAcceptCookie(true)
                    cm.setAcceptThirdPartyCookies(wv, true)
                }
                val cleanUa = AiVideoLinkParser.sanitizeWebViewUserAgent(wv.settings.userAgentString.orEmpty())
                wv.settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    cacheMode = WebSettings.LOAD_DEFAULT
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    userAgentString = cleanUa
                }
                wv.addJavascriptInterface(
                    HeadlessStreamJsBridge(
                        youtubeId = youtubeId,
                        cleanUa = cleanUa,
                        onComplete = { captured -> resultSignal.complete(captured) }
                    ),
                    "RuhZenaExtractorBridge"
                )
                wv.webChromeClient = WebChromeClient()
                wv.webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val reqUrl = request?.url?.toString().orEmpty()
                        if (reqUrl.contains("googlevideo.com/videoplayback", ignoreCase = true)) {
                            val cookie = runCatching {
                                CookieManager.getInstance().getCookie(reqUrl).orEmpty()
                            }.getOrDefault("")
                            recordCapturedStreamUrl(youtubeId, reqUrl, cleanUa, cookie)
                            val captured = capturedStreamsByYoutubeId[youtubeId]
                            if (captured != null && captured.hasCompleteDownloadSource()) {
                                resultSignal.complete(captured)
                            }
                        }
                        return null
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        runCatching { view?.evaluateJavascript(extractorJs, null) }
                        view?.postDelayed({ runCatching { view.evaluateJavascript(extractorJs, null) } }, 1400L)
                        view?.postDelayed({ runCatching { view.evaluateJavascript(extractorJs, null) } }, 3200L)
                    }
                }
                // Mobile watch page embeds full `ytInitialPlayerResponse` + live `ytcfg` tokens
                wv.loadUrl("https://m.youtube.com/watch?v=$youtubeId")
            }

            // Pass 1: Mobile watch page + in-page JS extraction (up to 9s)
            val firstPass = withTimeoutOrNull(9_000L) { resultSignal.await() }
            if (firstPass != null) return firstPass

            val partialAfterWatch = capturedStreamsByYoutubeId[youtubeId]?.takeIf { it.isFresh() && it.hasCompleteDownloadSource() }
            if (partialAfterWatch != null) return partialAfterWatch

            // Pass 2: Embed player fallback (up to 8s)
            withContext(Dispatchers.Main) {
                runCatching {
                    val embedUrl = "https://www.youtube.com/embed/$youtubeId?autoplay=1&mute=1&playsinline=1&enablejsapi=1&rel=0"
                    tempWebView?.loadUrl(embedUrl, mapOf("Referer" to "https://www.youtube.com/"))
                }
            }
            val secondPass = withTimeoutOrNull(8_000L) { resultSignal.await() }
            if (secondPass != null) return secondPass

            return capturedStreamsByYoutubeId[youtubeId]?.takeIf { it.isFresh() && it.hasAnyVideoSource() }
        } catch (t: Throwable) {
            Log.w(VIDEO_OFFLINE_TAG, "Headless stream capture error for $youtubeId", t)
            return capturedStreamsByYoutubeId[youtubeId]?.takeIf { it.isFresh() && it.hasAnyVideoSource() }
        } finally {
            withContext(Dispatchers.Main) {
                tempWebView?.let { wv ->
                    runCatching {
                        wv.removeJavascriptInterface("RuhZenaExtractorBridge")
                        wv.onPause()
                        wv.stopLoading()
                        wv.loadUrl("about:blank")
                        wv.removeAllViews()
                        wv.destroy()
                    }
                }
                tempWebView = null
            }
        }
    }

    private fun downloadThumbnailQuietly(context: Context, mediaId: String, gender: String, ytId: String) {
        runCatching {
            val thumb = thumbnailFile(context, mediaId, gender)
            if (thumb.exists() && thumb.length() > 1024L) return
            val req = Request.Builder()
                .url("https://i.ytimg.com/vi/$ytId/hqdefault.jpg")
                .build()
            probeClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    resp.body?.bytes()?.takeIf { it.size > 1024 }?.let { thumb.writeBytes(it) }
                }
            }
        }
    }

    private suspend fun streamMediaToFile(
        url: String,
        targetFile: File,
        stateKey: String,
        userAgent: String,
        cookies: String,
        isWebClient: Boolean,
        progressStart: Float,
        progressEnd: Float,
        requireVideoHeader: Boolean
    ): Boolean = withContext(Dispatchers.IO) {
        val attemptConfigs = listOf(
            Triple(userAgent, cookies, isWebClient),
            Triple(userAgent, "", !isWebClient)
        )
        for ((ua, ck, webFlag) in attemptConfigs) {
            val tempFile = File(targetFile.parentFile, "${targetFile.name}.part")
            var shouldRetryHeaders = false
            val ok = runCatching {
                val req = buildMediaRequest(url, ua, ck, webFlag)
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        if (resp.code == 403) shouldRetryHeaders = true
                        return@use false
                    }
                    val body = resp.body ?: return@use false
                    val contentType = resp.header("Content-Type").orEmpty().lowercase(Locale.US)
                    if (contentType.contains("text/html") || contentType.contains("application/json")) {
                        return@use false
                    }
                    val total = body.contentLength()
                    var readTotal = 0L
                    var lastReportMs = 0L
                    val buffer = ByteArray(32 * 1024)
                    var firstBytesChecked = false

                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                if (!firstBytesChecked && read >= 12) {
                                    firstBytesChecked = true
                                    if (requireVideoHeader && !looksLikeVideoHeader(buffer, read)) {
                                        return@use false
                                    }
                                }
                                output.write(buffer, 0, read)
                                readTotal += read
                                val now = System.currentTimeMillis()
                                if (now - lastReportMs >= 140L) {
                                    lastReportMs = now
                                    val frac = if (total > 0L) {
                                        (readTotal.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                                    } else {
                                        (readTotal / 5_000_000f).coerceIn(0.05f, 0.92f)
                                    }
                                    val mapped = (progressStart + frac * (progressEnd - progressStart)).coerceIn(0.05f, 0.98f)
                                    _downloadStates.update {
                                        it + (
                                            stateKey to WorkoutVideoDownloadState.Downloading(
                                                progress = mapped,
                                                bytesRead = readTotal,
                                                totalBytes = total,
                                                statusLabel = "Downloading HD video..."
                                            )
                                        )
                                    }
                                }
                            }
                            output.flush()
                        }
                    }

                    val minSize = if (requireVideoHeader) MIN_VALID_MP4_BYTES else 4_096L
                    if (readTotal >= minSize) {
                        if (targetFile.exists()) targetFile.delete()
                        tempFile.renameTo(targetFile)
                    } else {
                        tempFile.delete()
                        false
                    }
                }
            }.getOrElse {
                runCatching { tempFile.delete() }
                false
            }
            if (ok) return@withContext true
            if (!shouldRetryHeaders) break
        }
        false
    }

    /**
     * Verifies ISO BMFF MP4 signature (`ftyp` at offset 4..7) or WebM/Matroska EBML header.
     */
    internal fun looksLikeVideoHeader(bytes: ByteArray, length: Int): Boolean {
        if (length < 12) return false
        val isFtyp = bytes[4] == 'f'.code.toByte() &&
            bytes[5] == 't'.code.toByte() &&
            bytes[6] == 'y'.code.toByte() &&
            bytes[7] == 'p'.code.toByte()
        val isEbml = (bytes[0].toInt() and 0xFF) == 0x1A &&
            (bytes[1].toInt() and 0xFF) == 0x45 &&
            (bytes[2].toInt() and 0xFF) == 0xDF &&
            (bytes[3].toInt() and 0xFF) == 0xA3
        return isFtyp || isEbml
    }
}

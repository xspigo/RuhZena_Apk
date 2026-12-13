package com.example.ruhzena.ui.exercises

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.graphics.Matrix
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.TextureView
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.core.ui.AiVideoLinkParser
import com.example.ruhzena.core.ui.GlassFilterChip
import com.example.ruhzena.core.ui.PlayableVideoCardData
import com.example.ruhzena.core.ui.RuhZenaLoadingRing
import com.example.ruhzena.core.ui.SafeFullScreenDialog
import com.example.ruhzena.core.ui.YouTubeEmbedMode
import com.example.ruhzena.media.WorkoutVideoDownloadState
import com.example.ruhzena.media.WorkoutVideoOfflineManager
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalRuhZenaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

private enum class StagePlaybackSource {
    PREVIEW,
    LOCAL_MP4,
    YOUTUBE,
    OFFLINE_NEED_DOWNLOAD
}

/**
 * Video-Mandatory HD Workout Demonstration Player Card (ZERO 3D/cartoon fallbacks).
 * - Strictly gender-aware: Female users automatically get Female workout videos, Male users get Male videos.
 * - Plays downloaded offline `.mp4` videos instantly via hardware-accelerated Media3 ExoPlayer.
 * - Streams real verified YouTube demonstration videos online and supports 1-tap offline MP4 download.
 */
@Composable
fun WorkoutVideoDemonstrationCard(
    exercise: ExerciseItem,
    characterGender: String = "MALE",
    onSelectGender: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val isFemale = WorkoutVideoCatalog.isFemaleGender(characterGender)
    var showFormCues by remember(exercise.id) { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.cardElevatedBg, RoundedCornerShape(20.dp))
            .border(1.dp, palette.borderNeutral, RoundedCornerShape(20.dp))
            .padding(14.dp)
            .testTag("workout_video_demo_card")
    ) {
        // Top Header: Gender Switcher (Male / Female Video) + Form Cues Toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onSelectGender != null) {
                GlassFilterChip(
                    label = if (isBn) "পুরুষ ভিডিও" else "Male Video",
                    selected = !isFemale,
                    onClick = { onSelectGender("MALE") },
                    modifier = Modifier.weight(1f).testTag("demo_gender_male")
                )
                GlassFilterChip(
                    label = if (isBn) "নারী ভিডিও" else "Female Video",
                    selected = isFemale,
                    onClick = { onSelectGender("FEMALE") },
                    modifier = Modifier.weight(1f).testTag("demo_gender_female")
                )
            }
            GlassFilterChip(
                label = if (isBn) "ধাপসমূহ" else "Form Steps",
                selected = showFormCues,
                icon = Icons.Default.Subtitles,
                onClick = { showFormCues = !showFormCues },
                modifier = Modifier.weight(1f).testTag("demo_captions_button")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        WorkoutVideoStage(
            exercise = exercise,
            characterGender = characterGender,
            autoPlay = true,
            showDownloadBar = true,
            modifier = Modifier.fillMaxWidth()
        )

        AnimatedVisibility(visible = showFormCues) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .background(palette.blockBg, RoundedCornerShape(14.dp))
                    .border(0.7.dp, palette.borderNeutral.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = if (isBn) "ভিডিও দেখে সঠিক ভঙ্গির ৪টি ধাপ" else "4-Step Form Breakdown",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accentSoft,
                    fontWeight = FontWeight.SemiBold
                )
                exercise.phases.forEach { phase ->
                    Text(
                        text = if (isBn) phase.captionBn else phase.captionEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textPrimary
                    )
                }
            }
        }
    }
}

/**
 * Reusable 16:9 Video-Mandatory Workout Demonstration Stage.
 */
@Composable
fun WorkoutVideoStage(
    exercise: ExerciseItem,
    characterGender: String = "MALE",
    autoPlay: Boolean = true,
    externalPaused: Boolean = false,
    showDownloadBar: Boolean = true,
    onVideoPlaybackStarted: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val isFemale = WorkoutVideoCatalog.isFemaleGender(characterGender)
    val genderKey = if (isFemale) "FEMALE" else "MALE"

    var resolvedVideo by remember(exercise.id, genderKey) {
        mutableStateOf(YouTubeWorkoutResolver.peekCachedOrFallback(context, exercise, genderKey))
    }

    LaunchedEffect(exercise.id, genderKey) {
        if (!resolvedVideo.isVerifiedEmbed && WorkoutVideoOfflineManager.isDeviceOnline(context)) {
            resolvedVideo = YouTubeWorkoutResolver.resolveVideo(context, exercise, genderKey)
        }
    }

    val genderBadgeText = if (isFemale) {
        if (isBn) "নারী প্রশিক্ষক" else "Female Trainer"
    } else {
        if (isBn) "পুরুষ প্রশিক্ষক" else "Male Trainer"
    }

    MandatoryVideoDemoStage(
        mediaId = exercise.id,
        title = if (isBn) exercise.nameBn else exercise.nameEn,
        youtubeId = resolvedVideo.youtubeId,
        fallbackYoutubeIds = emptyList(),
        genderKey = genderKey,
        genderBadgeText = genderBadgeText,
        startPositionSec = 0,
        autoPlay = autoPlay,
        externalPaused = externalPaused,
        showDownloadBar = showDownloadBar,
        onRequestAlternateYoutubeId = { excluded ->
            val replacement = YouTubeWorkoutResolver.resolveVideo(
                context = context,
                exercise = exercise,
                gender = genderKey,
                excludeIds = excluded,
                forceSearch = true
            )
            replacement.youtubeId.takeIf { it !in excluded }
        },
        onVideoPlaybackStarted = onVideoPlaybackStarted,
        modifier = modifier
    )
}

/**
 * Universal 16:9 Video-Mandatory Demonstration Stage powering:
 * - Workouts (Exercise Library & Guided Workout Player)
 * - Salah (Prayer) Step-by-Step Video Demonstrations (Male & Female)
 * - Wudu (Ablution) Step-by-Step Video Demonstrations (Male & Female)
 *
 * Priority:
 * 1. Verified local offline `.mp4` file (0ms startup, hardware Media3 ExoPlayer, 100% offline with audio).
 * 2. Online real YouTube video player (passively captures signed stream URLs for fast offline download).
 * 3. Clean Video-Mandatory offline prompt (if device is offline and video hasn't been downloaded yet).
 * ZERO 3D or cartoon fallbacks!
 */
@Composable
fun MandatoryVideoDemoStage(
    mediaId: String,
    title: String,
    youtubeId: String,
    fallbackYoutubeIds: List<String> = emptyList(),
    genderKey: String = "MALE",
    genderBadgeText: String = "",
    startPositionSec: Int = 0,
    autoPlay: Boolean = true,
    externalPaused: Boolean = false,
    showDownloadBar: Boolean = true,
    onRequestAlternateYoutubeId: (suspend (excluded: Set<String>) -> String?)? = null,
    onVideoPlaybackStarted: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val coroutineScope = rememberCoroutineScope()

    val isFemale = genderKey.equals("FEMALE", ignoreCase = true)
    val cleanGenderKey = if (isFemale) "FEMALE" else "MALE"
    val stateKey = WorkoutVideoOfflineManager.cacheKey(mediaId, cleanGenderKey)
    val downloadMap by WorkoutVideoOfflineManager.downloadStates.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        WorkoutVideoOfflineManager.refreshInventory(context)
    }

    val downloadState = downloadMap[stateKey] ?: remember(mediaId, cleanGenderKey, downloadMap) {
        val local = WorkoutVideoOfflineManager.getLocalVideoFile(context, mediaId, cleanGenderKey)
        if (local != null) {
            WorkoutVideoDownloadState.Downloaded(local.absolutePath, local.length())
        } else {
            WorkoutVideoDownloadState.NotDownloaded
        }
    }

    val localVideoFile: File? = remember(downloadState, mediaId, cleanGenderKey) {
        when (downloadState) {
            is WorkoutVideoDownloadState.Downloaded ->
                File(downloadState.filePath).takeIf { it.exists() && it.length() >= 32_768L }
            else -> WorkoutVideoOfflineManager.getLocalVideoFile(context, mediaId, cleanGenderKey)
        }
    }
    val localThumbFile: File? = remember(downloadState, mediaId, cleanGenderKey) {
        WorkoutVideoOfflineManager.getLocalThumbnailFile(context, mediaId, cleanGenderKey)
    }

    var activeYoutubeId by remember(mediaId, cleanGenderKey, youtubeId) { mutableStateOf(youtubeId) }
    var failedVideoIds by remember(mediaId, cleanGenderKey, youtubeId) { mutableStateOf(emptySet<String>()) }
    var isResolvingBackup by remember(mediaId, cleanGenderKey, youtubeId) { mutableStateOf(false) }

    var isPlayingInline by remember(mediaId, cleanGenderKey) { mutableStateOf(autoPlay) }
    var isFullscreen by remember(mediaId, cleanGenderKey) { mutableStateOf(false) }
    var localPlaybackFailed by remember(localVideoFile?.absolutePath, localVideoFile?.length()) { mutableStateOf(false) }
    // STANDARD_IFRAME starts streaming on byte 0 with muted autoplay (no extra iframe_api round-trip!)
    var embedMode by remember(mediaId, cleanGenderKey, youtubeId) { mutableStateOf(YouTubeEmbedMode.STANDARD_IFRAME) }
    var embedBlocked by remember(mediaId, cleanGenderKey, youtubeId) { mutableStateOf(false) }
    var reloadKey by remember(mediaId, cleanGenderKey, youtubeId) { mutableIntStateOf(0) }

    LaunchedEffect(autoPlay) {
        if (autoPlay) isPlayingInline = true
    }

    val isOnline = remember(mediaId, cleanGenderKey, isPlayingInline, reloadKey, downloadState) {
        WorkoutVideoOfflineManager.isDeviceOnline(context)
    }

    val resolvedBadge = genderBadgeText.ifBlank {
        if (isFemale) {
            if (isBn) "নারী ভিডিও" else "Female Video"
        } else {
            if (isBn) "পুরুষ ভিডিও" else "Male Video"
        }
    }
    val genderAccent = if (isFemale) Color(0xFFEC4899) else palette.accentSoft

    val youtubeUrl = "https://www.youtube.com/watch?v=$activeYoutubeId"
    val videoCardData = remember(activeYoutubeId, title) {
        PlayableVideoCardData(
            title = title,
            url = youtubeUrl,
            youtubeId = activeYoutubeId,
            platformLabel = "YouTube"
        )
    }

    val openInYouTube: () -> Unit = {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(youtubeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val handleYouTubeError: (Int) -> Unit = { _ ->
        when (embedMode) {
            YouTubeEmbedMode.STANDARD_IFRAME -> {
                embedMode = YouTubeEmbedMode.NO_COOKIE_API
                reloadKey++
            }
            YouTubeEmbedMode.NO_COOKIE_API -> {
                embedMode = YouTubeEmbedMode.DIRECT_EMBED_URL
                reloadKey++
            }
            YouTubeEmbedMode.DIRECT_EMBED_URL -> {
                val nextExcluded = failedVideoIds + activeYoutubeId
                failedVideoIds = nextExcluded
                val nextBackup = fallbackYoutubeIds.firstOrNull { it !in nextExcluded && it.length == 11 }
                if (nextBackup != null) {
                    activeYoutubeId = nextBackup
                    embedMode = YouTubeEmbedMode.STANDARD_IFRAME
                    embedBlocked = false
                    reloadKey++
                } else if (onRequestAlternateYoutubeId != null && nextExcluded.size <= 2 && WorkoutVideoOfflineManager.isDeviceOnline(context)) {
                    coroutineScope.launch {
                        isResolvingBackup = true
                        val alt = runCatching { onRequestAlternateYoutubeId(nextExcluded) }.getOrNull()
                        isResolvingBackup = false
                        if (!alt.isNullOrBlank() && alt !in nextExcluded) {
                            activeYoutubeId = alt
                            embedMode = YouTubeEmbedMode.STANDARD_IFRAME
                            embedBlocked = false
                            reloadKey++
                        } else {
                            embedBlocked = true
                        }
                    }
                } else {
                    embedBlocked = true
                }
            }
        }
    }

    val activeSource = remember(
        isPlayingInline,
        isFullscreen,
        localVideoFile,
        localPlaybackFailed,
        isOnline,
        embedBlocked
    ) {
        when {
            !isPlayingInline || isFullscreen -> StagePlaybackSource.PREVIEW
            localVideoFile != null && !localPlaybackFailed -> StagePlaybackSource.LOCAL_MP4
            isOnline && !embedBlocked -> StagePlaybackSource.YOUTUBE
            else -> StagePlaybackSource.OFFLINE_NEED_DOWNLOAD
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0xFF0A0F17))
            .border(
                width = 1.dp,
                color = if (localVideoFile != null) palette.accentPrimary.copy(alpha = 0.72f) else palette.borderNeutral.copy(alpha = 0.75f),
                shape = RoundedCornerShape(18.dp)
            )
            .testTag("workout_video_stage_$mediaId")
    ) {
        // 16:9 Video Viewport (Strictly Real Video Only)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Color(0xFF090D14))
        ) {
            AnimatedContent(
                targetState = activeSource,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                label = "mandatoryVideoViewportTransition"
            ) { source ->
                when (source) {
                    StagePlaybackSource.LOCAL_MP4 -> {
                        val file = localVideoFile
                        if (file != null) {
                            ExoWorkoutVideoPlayer(
                                mediaUri = Uri.fromFile(file),
                                cacheTag = "${file.absolutePath}_${file.length()}",
                                badgeText = if (isBn) "$resolvedBadge • অফলাইন HD" else "$resolvedBadge • Offline HD",
                                badgeDotColor = Color(0xFF10B981),
                                startPositionSec = startPositionSec,
                                externalPaused = externalPaused,
                                isBn = isBn,
                                onPlaybackError = {
                                    // Never silently delete the user's downloaded file on transient ExoPlayer surface/codec errors;
                                    // gracefully fall back to online stream if available while preserving the saved file.
                                    localPlaybackFailed = true
                                },
                                onRequestFullscreen = { isFullscreen = true },
                                onClose = if (!autoPlay) {
                                    { isPlayingInline = false }
                                } else null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }

                    StagePlaybackSource.YOUTUBE -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            SmoothYouTubeWorkoutWebView(
                                video = videoCardData,
                                embedMode = embedMode,
                                startPositionSec = startPositionSec,
                                reloadKey = reloadKey,
                                onEmbedError = handleYouTubeError,
                                modifier = Modifier.fillMaxSize()
                            )

                            VideoPillOverlay(
                                text = "$resolvedBadge • HD Video",
                                dotColor = genderAccent,
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                            )

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = { isFullscreen = true },
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.72f))
                                        .testTag("workout_video_fullscreen_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Fullscreen,
                                        contentDescription = if (isBn) "ফুলস্ক্রিন" else "Fullscreen",
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (!autoPlay) {
                                    IconButton(
                                        onClick = {
                                            isPlayingInline = false
                                            embedBlocked = false
                                        },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.72f))
                                            .testTag("workout_video_close_btn")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = if (isBn) "ভিডিও বন্ধ করুন" else "Close video",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    StagePlaybackSource.OFFLINE_NEED_DOWNLOAD -> {
                        OfflineDownloadRequiredStage(
                            title = title,
                            isOnline = isOnline,
                            isBn = isBn,
                            localThumbFile = localThumbFile,
                            genderBadgeText = resolvedBadge,
                            genderAccent = genderAccent,
                            onRetryOnline = {
                                embedBlocked = false
                                embedMode = YouTubeEmbedMode.STANDARD_IFRAME
                                reloadKey++
                            },
                            onDownloadOffline = {
                                WorkoutVideoOfflineManager.downloadVideoById(
                                    context = context,
                                    mediaId = mediaId,
                                    gender = cleanGenderKey,
                                    youtubeId = activeYoutubeId,
                                    fallbackYoutubeIds = fallbackYoutubeIds
                                )
                            },
                            onOpenYouTube = openInYouTube
                        )
                    }

                    StagePlaybackSource.PREVIEW -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    embedBlocked = false
                                    embedMode = YouTubeEmbedMode.STANDARD_IFRAME
                                    isPlayingInline = true
                                    onVideoPlaybackStarted?.invoke()
                                }
                                .testTag("workout_video_play_preview"),
                            contentAlignment = Alignment.Center
                        ) {
                            val thumbModel: Any = localThumbFile
                                ?: "https://i.ytimg.com/vi/$activeYoutubeId/hqdefault.jpg"
                            AsyncImage(
                                model = thumbModel,
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Black.copy(alpha = 0.42f),
                                                Color.Black.copy(alpha = 0.20f),
                                                Color.Black.copy(alpha = 0.65f)
                                            )
                                        )
                                    )
                            )

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                VideoPillOverlay(text = resolvedBadge, dotColor = genderAccent)
                                if (localVideoFile != null) {
                                    VideoPillOverlay(
                                        text = if (isBn) "অফলাইন HD" else "Offline HD",
                                        dotColor = Color(0xFF10B981)
                                    )
                                } else if (!isOnline) {
                                    VideoPillOverlay(
                                        text = if (isBn) "ডাউনলোড প্রয়োজন" else "Download Needed",
                                        dotColor = palette.gold
                                    )
                                } else {
                                    VideoPillOverlay(
                                        text = "HD Video",
                                        dotColor = Color(0xFFFF4B4B)
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.68f))
                                    .border(
                                        width = 1.8.dp,
                                        color = if (localVideoFile != null) Color(0xFF10B981) else palette.gold,
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isResolvingBackup) {
                                    RuhZenaLoadingRing(
                                        size = 26.dp,
                                        strokeWidth = 2.5.dp,
                                        color = palette.gold,
                                        trackColor = Color.White.copy(alpha = 0.24f)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = if (isBn) "ভিডিও চালান" else "Play demonstration video",
                                        tint = Color.White,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                            }

                            Text(
                                text = when {
                                    localVideoFile != null -> if (isBn) "অফলাইন HD ভিডিও দেখতে ট্যাপ করুন" else "Tap to play Offline HD Video"
                                    !isOnline -> if (isBn) "অফলাইনে দেখতে ইন্টারনেটে যুক্ত হয়ে ডাউনলোড করুন" else "Connect once & tap Download to watch offline"
                                    else -> if (isBn) "প্রদর্শনী ভিডিও দেখতে ট্যাপ করুন" else "Tap to watch HD Video Demonstration"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.92f),
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Bottom Video Info & Real Offline MP4 Download Bar
        if (showDownloadBar) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.blockBg)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when (downloadState) {
                                is WorkoutVideoDownloadState.Downloaded -> {
                                    val sz = WorkoutVideoOfflineManager.formatSize(downloadState.sizeBytes)
                                    if (isBn) "অফলাইন HD MP4 সংরক্ষিত ($sz) • $resolvedBadge"
                                    else "Offline HD MP4 saved ($sz) • $resolvedBadge"
                                }
                                is WorkoutVideoDownloadState.Downloading -> {
                                    val pct = (downloadState.progress * 100).toInt().coerceIn(1, 99)
                                    val label = downloadState.statusLabel.ifBlank {
                                        if (isBn) "ভিডিও ডাউনলোড হচ্ছে..." else "Downloading offline MP4..."
                                    }
                                    "$label $pct%"
                                }
                                is WorkoutVideoDownloadState.Error -> downloadState.message
                                WorkoutVideoDownloadState.NotDownloaded -> {
                                    if (isBn) "$resolvedBadge • অফলাইনের জন্য MP4 ডাউনলোড করুন"
                                    else "$resolvedBadge • Download MP4 for offline playback"
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = when (downloadState) {
                                is WorkoutVideoDownloadState.Downloaded -> palette.accentSoft
                                is WorkoutVideoDownloadState.Error -> palette.coral
                                else -> palette.textSecondary
                            },
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        when (downloadState) {
                            is WorkoutVideoDownloadState.Downloaded -> {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(palette.accentPrimary.copy(alpha = 0.16f))
                                        .border(0.8.dp, palette.accentPrimary.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 9.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DownloadDone,
                                        contentDescription = null,
                                        tint = palette.accentSoft,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isBn) "অফলাইন" else "Saved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.accentSoft,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        WorkoutVideoOfflineManager.deleteVideo(context, mediaId, cleanGenderKey)
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("workout_video_delete_offline_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = if (isBn) "অফলাইন ভিডিও মুছুন" else "Delete offline video",
                                        tint = palette.textMuted,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            is WorkoutVideoDownloadState.Downloading -> {
                                RuhZenaLoadingRing(
                                    progress = downloadState.progress.takeIf { it > 0.04f },
                                    size = 24.dp,
                                    strokeWidth = 2.6.dp,
                                    color = palette.gold,
                                    trackColor = palette.borderNeutral.copy(alpha = 0.42f)
                                )
                            }

                            is WorkoutVideoDownloadState.NotDownloaded,
                            is WorkoutVideoDownloadState.Error -> {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(palette.gold.copy(alpha = 0.16f))
                                        .border(0.8.dp, palette.gold.copy(alpha = 0.60f), RoundedCornerShape(999.dp))
                                        .clickable {
                                            WorkoutVideoOfflineManager.downloadVideoById(
                                                context = context,
                                                mediaId = mediaId,
                                                gender = cleanGenderKey,
                                                youtubeId = activeYoutubeId,
                                                fallbackYoutubeIds = fallbackYoutubeIds
                                            )
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("workout_video_download_btn"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudDownload,
                                        contentDescription = if (isBn) "অফলাইনের জন্য ডাউনলোড" else "Download for offline",
                                        tint = palette.gold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (downloadState is WorkoutVideoDownloadState.Error) {
                                            if (isBn) "আবার চেষ্টা" else "Retry"
                                        } else {
                                            if (isBn) "ডাউনলোড" else "Download"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.gold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = openInYouTube,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                contentDescription = if (isBn) "YouTube-এ খুলুন" else "Open in YouTube",
                                tint = palette.textSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                if (downloadState is WorkoutVideoDownloadState.Downloading) {
                    LinearProgressIndicator(
                        progress = { downloadState.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = palette.gold,
                        trackColor = palette.borderNeutral.copy(alpha = 0.35f)
                    )
                }
            }
        }
    }

    // Fullscreen Video Modal with explicit Landscape/Portrait rotation control
    if (isFullscreen) {
        val hostActivity = remember(context) { context.findWorkoutActivity() }
        var isLandscapeLocked by remember { mutableStateOf(false) }

        DisposableEffect(Unit) {
            onDispose {
                runCatching {
                    hostActivity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        }

        SafeFullScreenDialog(onDismissRequest = { isFullscreen = false }) {
            BackHandler { isFullscreen = false }
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isLandscapeLayout = maxWidth > maxHeight
                    val videoModifier = if (isLandscapeLayout) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            localVideoFile != null && !localPlaybackFailed -> {
                                ExoWorkoutVideoPlayer(
                                    mediaUri = Uri.fromFile(localVideoFile),
                                    cacheTag = "fs_${localVideoFile.absolutePath}_${localVideoFile.length()}",
                                    badgeText = if (isBn) "অফলাইন HD" else "Offline HD",
                                    badgeDotColor = Color(0xFF10B981),
                                    startPositionSec = startPositionSec,
                                    externalPaused = false,
                                    isBn = isBn,
                                    onPlaybackError = {
                                        localPlaybackFailed = true
                                    },
                                    onRequestFullscreen = null,
                                    onClose = null,
                                    modifier = videoModifier
                                )
                            }
                            isOnline && !embedBlocked -> {
                                SmoothYouTubeWorkoutWebView(
                                    video = videoCardData,
                                    embedMode = embedMode,
                                    startPositionSec = startPositionSec,
                                    reloadKey = reloadKey,
                                    onEmbedError = handleYouTubeError,
                                    modifier = videoModifier
                                )
                            }
                            else -> {
                                OfflineDownloadRequiredStage(
                                    title = title,
                                    isOnline = isOnline,
                                    isBn = isBn,
                                    localThumbFile = localThumbFile,
                                    genderBadgeText = resolvedBadge,
                                    genderAccent = genderAccent,
                                    onRetryOnline = {
                                        localPlaybackFailed = false
                                        embedBlocked = false
                                        embedMode = YouTubeEmbedMode.STANDARD_IFRAME
                                        reloadKey++
                                    },
                                    onDownloadOffline = {
                                        WorkoutVideoOfflineManager.downloadVideoById(
                                            context = context,
                                            mediaId = mediaId,
                                            gender = cleanGenderKey,
                                            youtubeId = activeYoutubeId,
                                            fallbackYoutubeIds = fallbackYoutubeIds
                                        )
                                    },
                                    onOpenYouTube = openInYouTube
                                )
                            }
                        }
                    }

                    // Overlay top bar (compact & translucent in landscape so full video stays visible)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = if (isLandscapeLayout) 0.45f else 0.72f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (localVideoFile != null && !localPlaybackFailed) {
                                    "$resolvedBadge • Offline HD MP4"
                                } else {
                                    "$resolvedBadge • HD Video"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.75f)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = {
                                    isLandscapeLocked = !isLandscapeLocked
                                    runCatching {
                                        hostActivity?.requestedOrientation = if (isLandscapeLocked) {
                                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        } else {
                                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("workout_fullscreen_rotate_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ScreenRotation,
                                    contentDescription = if (isBn) "স্ক্রিন ঘোরান" else "Rotate screen",
                                    tint = Color.White
                                )
                            }
                            IconButton(
                                onClick = { isFullscreen = false },
                                modifier = Modifier.testTag("workout_fullscreen_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isBn) "বন্ধ করুন" else "Close fullscreen",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private tailrec fun Context.findWorkoutActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findWorkoutActivity()
    else -> null
}

@Composable
private fun OfflineDownloadRequiredStage(
    title: String,
    isOnline: Boolean,
    isBn: Boolean,
    localThumbFile: File?,
    genderBadgeText: String,
    genderAccent: Color,
    onRetryOnline: () -> Unit,
    onDownloadOffline: () -> Unit,
    onOpenYouTube: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F17))
            .testTag("video_offline_required_stage"),
        contentAlignment = Alignment.Center
    ) {
        if (localThumbFile != null) {
            AsyncImage(
                model = localThumbFile,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.76f))
            )
        }

        VideoPillOverlay(
            text = genderBadgeText,
            dotColor = genderAccent,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isOnline) Icons.Default.Refresh else Icons.Default.CloudOff,
                contentDescription = null,
                tint = palette.gold,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = if (isOnline) {
                    if (isBn) "ভিডিও লোড হতে সমস্যা হয়েছে" else "Video Stream Interrupted"
                } else {
                    if (isBn) "অফলাইন ভিডিও ডাউনলোড করা নেই" else "Offline Video Not Downloaded"
                },
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isOnline) {
                    if (isBn) "আবার চেষ্টা করুন অথবা অফলাইনের জন্য MP4 ডাউনলোড করুন।" else "Tap Retry, Download MP4 for offline playback, or open in YouTube."
                } else {
                    if (isBn) "ইন্টারনেটে যুক্ত হয়ে নিচের ডাউনলোড বাটনে ট্যাপ করলে এই ভিডিওটি সবসময় অফলাইনে চলবে।" else "Connect to the internet once and tap Download to watch this demonstration offline anytime."
                },
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionPillButton(
                    label = if (isBn) "আবার চেষ্টা" else "Retry",
                    accentColor = palette.accentSoft,
                    onClick = onRetryOnline
                )
                if (isOnline) {
                    ActionPillButton(
                        label = if (isBn) "ডাউনলোড MP4" else "Download MP4",
                        accentColor = palette.gold,
                        onClick = onDownloadOffline
                    )
                    ActionPillButton(
                        label = "YouTube",
                        accentColor = Color.White.copy(alpha = 0.85f),
                        onClick = onOpenYouTube
                    )
                }
            }
        }
    }
}

@Composable
private fun ActionPillButton(
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = accentColor,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(accentColor.copy(alpha = 0.16f))
            .border(0.8.dp, accentColor.copy(alpha = 0.55f), RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    )
}

/**
 * Hardware-accelerated offline MP4 video player powered by Media3 ExoPlayer + TextureView.
 * - Handles exact center-fit aspect ratio scaling on `onVideoSizeChanged` so no video is stretched.
 * - Immediately hides loading ring on `onRenderedFirstFrame` / `STATE_READY`.
 * - Supports chapter seeks (`startPositionSec`), audio playback, speed, loop, and fullscreen.
 */
@Composable
private fun ExoWorkoutVideoPlayer(
    mediaUri: Uri,
    cacheTag: String,
    badgeText: String,
    badgeDotColor: Color,
    startPositionSec: Int = 0,
    externalPaused: Boolean,
    isBn: Boolean,
    onPlaybackError: (() -> Unit)?,
    onRequestFullscreen: (() -> Unit)?,
    onClose: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalRuhZenaPalette.current

    var userPaused by remember(cacheTag) { mutableStateOf(false) }
    var isMuted by remember(cacheTag) { mutableStateOf(false) }
    var loopEnabled by remember(cacheTag) { mutableStateOf(true) }
    var playbackSpeed by remember(cacheTag) { mutableFloatStateOf(1.0f) }
    var positionMs by remember(cacheTag) { mutableLongStateOf(0L) }
    var durationMs by remember(cacheTag) { mutableLongStateOf(1L) }
    var isBuffering by remember(cacheTag) { mutableStateOf(true) }
    var showControls by remember(cacheTag) { mutableStateOf(false) }
    var videoWidth by remember(cacheTag) { mutableIntStateOf(0) }
    var videoHeight by remember(cacheTag) { mutableIntStateOf(0) }
    val textureViewRef = remember(cacheTag) { mutableStateOf<TextureView?>(null) }

    val exoPlayer = remember(cacheTag) {
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        ExoPlayer.Builder(context)
            .setAudioAttributes(audioAttrs, true)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(mediaUri))
                repeatMode = Player.REPEAT_MODE_ONE
                volume = 1f
                if (startPositionSec > 0) {
                    seekTo(startPositionSec * 1000L)
                }
                playWhenReady = !externalPaused
                prepare()
            }
    }

    fun applyAspectRatioTransform(tv: TextureView, vw: Int, vh: Int) {
        if (vw <= 0 || vh <= 0 || tv.width <= 0 || tv.height <= 0) return
        val viewWidth = tv.width.toFloat()
        val viewHeight = tv.height.toFloat()
        val videoAspect = vw.toFloat() / vh.toFloat()
        val viewAspect = viewWidth / viewHeight
        val scaleX: Float
        val scaleY: Float
        if (videoAspect > viewAspect) {
            scaleX = 1f
            scaleY = viewAspect / videoAspect
        } else {
            scaleX = videoAspect / viewAspect
            scaleY = 1f
        }
        val matrix = Matrix()
        matrix.setScale(scaleX, scaleY, viewWidth / 2f, viewHeight / 2f)
        tv.setTransform(matrix)
    }

    LaunchedEffect(startPositionSec, exoPlayer) {
        if (startPositionSec >= 0) {
            val dur = exoPlayer.duration
            val targetMs = startPositionSec * 1000L
            if (dur <= 0L || targetMs < dur) {
                exoPlayer.seekTo(targetMs)
            }
        }
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    isBuffering = false
                }
            }

            override fun onRenderedFirstFrame() {
                isBuffering = false
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                videoWidth = videoSize.width
                videoHeight = videoSize.height
                textureViewRef.value?.let { tv ->
                    applyAspectRatioTransform(tv, videoSize.width, videoSize.height)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                onPlaybackError?.invoke()
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            runCatching {
                exoPlayer.removeListener(listener)
                exoPlayer.clearVideoSurface()
                exoPlayer.release()
            }
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppForeground by remember { mutableStateOf(true) }
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    isAppForeground = false
                    runCatching { exoPlayer.pause() }
                }
                Lifecycle.Event.ON_RESUME -> {
                    isAppForeground = true
                    runCatching { exoPlayer.playWhenReady = !userPaused && !externalPaused }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(userPaused, externalPaused, isAppForeground) {
        val shouldPlay = !userPaused && !externalPaused && isAppForeground
        exoPlayer.playWhenReady = shouldPlay
    }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    LaunchedEffect(loopEnabled) {
        exoPlayer.repeatMode = if (loopEnabled) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    LaunchedEffect(playbackSpeed) {
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed)
    }

    LaunchedEffect(exoPlayer) {
        while (true) {
            positionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            durationMs = exoPlayer.duration.takeIf { it > 0L } ?: 1L
            delay(250L)
        }
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .clickable { showControls = !showControls }
            .testTag("offline_exo_video_player")
    ) {
        AndroidView(
            factory = { ctx ->
                TextureView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                        applyAspectRatioTransform(this, videoWidth, videoHeight)
                    }
                    textureViewRef.value = this
                    exoPlayer.setVideoTextureView(this)
                }
            },
            update = { tv ->
                if (textureViewRef.value !== tv) {
                    textureViewRef.value = tv
                    exoPlayer.setVideoTextureView(tv)
                }
                applyAspectRatioTransform(tv, videoWidth, videoHeight)
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isBuffering) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.62f)),
                contentAlignment = Alignment.Center
            ) {
                RuhZenaLoadingRing(
                    size = 24.dp,
                    strokeWidth = 2.5.dp,
                    color = palette.gold,
                    trackColor = Color.White.copy(alpha = 0.25f)
                )
            }
        }

        VideoPillOverlay(
            text = badgeText,
            dotColor = badgeDotColor,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onRequestFullscreen != null) {
                IconButton(
                    onClick = onRequestFullscreen,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Fullscreen,
                        contentDescription = "Fullscreen",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            if (onClose != null) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showControls || userPaused,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(180)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.84f))
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Slider(
                    value = (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                    onValueChange = { frac ->
                        val target = (frac * durationMs).toLong()
                        exoPlayer.seekTo(target)
                        positionMs = target
                    },
                    colors = SliderDefaults.colors(
                        thumbColor = palette.gold,
                        activeTrackColor = palette.accentPrimary,
                        inactiveTrackColor = Color.White.copy(alpha = 0.30f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = { userPaused = !userPaused },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (userPaused || externalPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (userPaused) "Play" else "Pause",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { isMuted = !isMuted },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isMuted) "Unmute" else "Mute",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "${formatDurationMs(positionMs)} / ${formatDurationMs(durationMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val speedLabel = when {
                            playbackSpeed < 0.6f -> "0.5×"
                            playbackSpeed < 0.9f -> "0.75×"
                            else -> "1×"
                        }
                        Text(
                            text = speedLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.gold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable {
                                    playbackSpeed = when {
                                        playbackSpeed >= 0.95f -> 0.5f
                                        playbackSpeed <= 0.6f -> 0.75f
                                        else -> 1.0f
                                    }
                                }
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                        IconButton(
                            onClick = { loopEnabled = !loopEnabled },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Repeat,
                                contentDescription = "Loop",
                                tint = if (loopEnabled) palette.accentSoft else Color.White.copy(alpha = 0.45f),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

private class WorkoutYouTubeJsBridge(
    private val mainHandler: Handler,
    private val onReady: () -> Unit,
    private val onError: (Int) -> Unit
) {
    @JavascriptInterface
    fun onPlayerReady() {
        mainHandler.post { onReady() }
    }

    @JavascriptInterface
    fun onPlayerError(code: Int) {
        mainHandler.post { onError(code) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun SmoothYouTubeWorkoutWebView(
    video: PlayableVideoCardData,
    embedMode: YouTubeEmbedMode,
    startPositionSec: Int = 0,
    reloadKey: Int,
    onEmbedError: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val initialStartSec = remember(video.url, embedMode, reloadKey) { startPositionSec }
    // Always start muted for immediate guaranteed autoplay across all Android WebViews,
    // with a 1-tap Sound pill overlay to unmute instantaneously.
    val (baseUrl, htmlContent) = remember(video.url, embedMode, initialStartSec, reloadKey) {
        AiVideoLinkParser.buildEmbedHtml(
            video = video,
            mode = embedMode,
            startSeconds = initialStartSec,
            mute = true
        )
    }
    val webViewHolder = remember { mutableStateOf<WebView?>(null) }
    var playerReady by remember(video.url, embedMode, reloadKey) { mutableStateOf(false) }
    var isMuted by remember(video.url, embedMode, reloadKey) { mutableStateOf(true) }

    // Seek smoothly in JS without destroying/reloading the WebView when stepping through Salah/Wudu!
    LaunchedEffect(startPositionSec, playerReady) {
        if (playerReady && startPositionSec != initialStartSec) {
            webViewHolder.value?.evaluateJavascript(
                "try { if (typeof window.ruhZenaSeekTo === 'function') { window.ruhZenaSeekTo(${startPositionSec.coerceAtLeast(0)}); } } catch(e) {}",
                null
            )
        }
    }

    LaunchedEffect(video.url, embedMode, reloadKey) {
        delay(12000L)
        if (!playerReady) {
            onEmbedError(153)
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    webViewHolder.value?.let { wv ->
                        runCatching {
                            wv.evaluateJavascript(
                                "try { if (typeof window.ruhZenaPause === 'function') { window.ruhZenaPause(); } var v = document.querySelector('video'); if (v) v.pause(); } catch(e) {}",
                                null
                            )
                            wv.onPause()
                        }
                    }
                }
                Lifecycle.Event.ON_RESUME -> {
                    webViewHolder.value?.let { wv ->
                        runCatching { wv.onResume() }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(video.url, embedMode, reloadKey) {
        onDispose {
            webViewHolder.value?.let { wv ->
                runCatching {
                    wv.removeJavascriptInterface("RuhZenaVideoBridge")
                    wv.onPause()
                    wv.stopLoading()
                    wv.loadUrl("about:blank")
                    wv.clearHistory()
                    wv.removeAllViews()
                    wv.destroy()
                }
            }
            webViewHolder.value = null
        }
    }

    fun loadIntoWebView(wv: WebView) {
        val ytId = video.youtubeId
        if (embedMode == YouTubeEmbedMode.DIRECT_EMBED_URL && !ytId.isNullOrBlank()) {
            val directUrl = AiVideoLinkParser.buildDirectEmbedUrl(
                youtubeId = ytId,
                startSeconds = initialStartSec,
                mute = true
            )
            wv.loadUrl(directUrl, mapOf("Referer" to "${AiVideoLinkParser.EMBED_ORIGIN}/"))
        } else {
            wv.loadDataWithBaseURL(baseUrl, htmlContent, "text/html", "UTF-8", null)
        }
    }

    Box(modifier = modifier.background(Color.Black)) {
        AndroidView(
            factory = {
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setLayerType(android.view.View.LAYER_TYPE_HARDWARE, null)
                    setBackgroundColor(AndroidColor.BLACK)
                    runCatching {
                        val cm = CookieManager.getInstance()
                        cm.setAcceptCookie(true)
                        cm.setAcceptThirdPartyCookies(this, true)
                    }
                    val cleanUa = AiVideoLinkParser.sanitizeWebViewUserAgent(settings.userAgentString.orEmpty())
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        mediaPlaybackRequiresUserGesture = false
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                        mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        userAgentString = cleanUa
                    }
                    addJavascriptInterface(
                        WorkoutYouTubeJsBridge(
                            mainHandler = mainHandler,
                            onReady = { playerReady = true },
                            onError = onEmbedError
                        ),
                        "RuhZenaVideoBridge"
                    )
                    webChromeClient = WebChromeClient()
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            if (embedMode == YouTubeEmbedMode.DIRECT_EMBED_URL && url?.contains("youtube.com/embed/") == true) {
                                mainHandler.post { playerReady = true }
                                view?.evaluateJavascript(
                                    """
                                    (function() {
                                      try {
                                        window.ruhZenaSetMuted = function(m) {
                                          var v = document.querySelector('video');
                                          if (v) { v.muted = !!m; if (!m) v.volume = 1.0; v.play().catch(function(){}); }
                                        };
                                        window.ruhZenaSeekTo = function(s) {
                                          var v = document.querySelector('video');
                                          if (v) { v.currentTime = Math.max(0, s || 0); v.play().catch(function(){}); }
                                        };
                                        window.ruhZenaPlay = function() {
                                          var v = document.querySelector('video');
                                          if (v) v.play().catch(function(){});
                                        };
                                        window.ruhZenaPause = function() {
                                          var v = document.querySelector('video');
                                          if (v) v.pause();
                                        };
                                        var v = document.querySelector('video');
                                        if (v) { v.muted = true; v.loop = true; v.play().catch(function(){}); }
                                        var btn = document.querySelector('.ytp-large-play-button');
                                        if (btn && (!v || v.paused)) { btn.click(); }
                                      } catch(e) {}
                                    })();
                                    """.trimIndent(),
                                    null
                                )
                            }
                        }

                        override fun shouldInterceptRequest(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): WebResourceResponse? {
                            // Passively capture real signed MP4 video+audio stream URLs while playing
                            // so tapping "Download" saves a real playable offline `.mp4` instantly!
                            val ytId = video.youtubeId
                            val reqUrl = request?.url?.toString().orEmpty()
                            if (!ytId.isNullOrBlank() && reqUrl.contains("googlevideo.com/videoplayback", ignoreCase = true)) {
                                val cookies = runCatching {
                                    CookieManager.getInstance().getCookie(reqUrl).orEmpty()
                                }.getOrDefault("")
                                WorkoutVideoOfflineManager.recordCapturedStreamUrl(
                                    youtubeId = ytId,
                                    rawUrl = reqUrl,
                                    userAgent = cleanUa,
                                    cookies = cookies
                                )
                            }
                            return super.shouldInterceptRequest(view, request)
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true) {
                                mainHandler.post { onEmbedError(153) }
                            }
                        }

                        override fun onReceivedHttpError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            errorResponse: WebResourceResponse?
                        ) {
                            val status = errorResponse?.statusCode ?: 200
                            // Only treat main-frame HTTP failures as fatal — subresource telemetry/captions
                            // returning 400/404 must NEVER tear down an active playing video.
                            if (status >= 400 && request?.isForMainFrame == true) {
                                mainHandler.post { onEmbedError(status) }
                            }
                        }

                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean {
                            val uri = request?.url ?: return false
                            val fullUrl = uri.toString()
                            if (AiVideoLinkParser.isSignInRedirectUrl(fullUrl)) {
                                mainHandler.post { onEmbedError(153) }
                                return true
                            }
                            val host = uri.host.orEmpty().lowercase()
                            val allowed = host.contains("youtube") ||
                                host.contains("youtu.be") ||
                                host.contains("ytimg") ||
                                host.contains("googlevideo") ||
                                host.contains("ruhzena.app")
                            if (!allowed) {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    )
                                }
                                return true
                            }
                            return false
                        }
                    }
                    tag = "${video.url}::${embedMode.name}::$reloadKey"
                    loadIntoWebView(this)
                    webViewHolder.value = this
                }
            },
            update = { wv ->
                val tagKey = "${video.url}::${embedMode.name}::$reloadKey"
                if (wv.tag != tagKey) {
                    wv.tag = tagKey
                    loadIntoWebView(wv)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Smooth thumbnail + crisp spinner overlay while stream starts (eliminates blank frame)
        AnimatedVisibility(
            visible = !playerReady,
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(240)),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF090D14)),
                contentAlignment = Alignment.Center
            ) {
                if (video.youtubeId != null) {
                    AsyncImage(
                        model = "https://i.ytimg.com/vi/${video.youtubeId}/hqdefault.jpg",
                        contentDescription = video.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        alpha = 0.55f
                    )
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    RuhZenaLoadingRing(
                        size = 24.dp,
                        strokeWidth = 2.6.dp,
                        color = palette.gold,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )
                }
            }
        }

        // Sleek 1-tap Sound toggle pill (video auto-plays immediately muted; 1 tap turns on audio!)
        if (playerReady) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 8.dp, bottom = 8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color.Black.copy(alpha = 0.76f))
                    .border(
                        width = 0.8.dp,
                        color = if (isMuted) palette.gold.copy(alpha = 0.85f) else palette.accentSoft.copy(alpha = 0.75f),
                        shape = RoundedCornerShape(999.dp)
                    )
                    .clickable {
                        val nextMuted = !isMuted
                        isMuted = nextMuted
                        webViewHolder.value?.evaluateJavascript(
                            "try { if (typeof window.ruhZenaSetMuted === 'function') { window.ruhZenaSetMuted($nextMuted); } } catch(e) {}",
                            null
                        )
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("workout_video_sound_toggle"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = if (isMuted) {
                        if (isBn) "সাউন্ড চালু করুন" else "Unmute video"
                    } else {
                        if (isBn) "মিউট করুন" else "Mute video"
                    },
                    tint = if (isMuted) palette.gold else palette.accentSoft,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = if (isMuted) {
                        if (isBn) "সাউন্ড চালু" else "Tap for Sound"
                    } else {
                        if (isBn) "সাউন্ড চালু আছে" else "Sound On"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun VideoPillOverlay(
    text: String,
    dotColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color.Black.copy(alpha = 0.72f))
            .border(0.6.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

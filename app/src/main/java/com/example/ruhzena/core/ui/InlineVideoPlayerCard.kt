package com.example.ruhzena.core.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.SmartDisplay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import coil.compose.AsyncImage
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ui.theme.LocalRuhZenaPalette

data class PlayableVideoCardData(
    val title: String,
    val url: String,
    val youtubeId: String? = null,
    val platformLabel: String = "Web Video"
)

enum class YouTubeEmbedMode {
    STANDARD_IFRAME,
    NO_COOKIE_API,
    DIRECT_EMBED_URL
}

object AiVideoLinkParser {
    const val EMBED_ORIGIN = "https://ruhzena.app"

    fun buildDirectEmbedUrl(
        youtubeId: String,
        startSeconds: Int = 0,
        mute: Boolean = false
    ): String {
        val startVal = startSeconds.coerceAtLeast(0)
        val startSuffix = if (startVal > 0) "&start=$startVal" else ""
        val muteSuffix = if (mute) "&mute=1" else ""
        return "https://www.youtube.com/embed/$youtubeId?playsinline=1&autoplay=1$muteSuffix&rel=0&fs=0&modestbranding=1&iv_load_policy=3$startSuffix"
    }

    private val youtubeIdRegexes = listOf(
        Regex("""(?:youtube\.com/watch\?(?:[^#\s]*&)?v=|youtu\.be/|youtube\.com/embed/|youtube-nocookie\.com/embed/|youtube\.com/shorts/)([A-Za-z0-9_-]{11})""", RegexOption.IGNORE_CASE)
    )
    private val videoTagRegex = Regex("""\[\[VIDEO:([^|\]]+)\|(https?://[^\]]+)]]""", RegexOption.IGNORE_CASE)
    private val directVideoExtRegex = Regex("""\.(mp4|webm|m3u8)(\?.*)?$""", RegexOption.IGNORE_CASE)
    private val vimeoRegex = Regex("""vimeo\.com/(?:video/)?(\d+)""", RegexOption.IGNORE_CASE)

    fun extractYouTubeId(url: String): String? {
        for (regex in youtubeIdRegexes) {
            val id = regex.find(url)?.groupValues?.getOrNull(1)
            if (!id.isNullOrBlank()) return id
        }
        return null
    }

    fun isPlayableVideoUrl(url: String): Boolean {
        val trimmed = url.trim()
        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) return false
        return extractYouTubeId(trimmed) != null ||
            vimeoRegex.containsMatchIn(trimmed) ||
            directVideoExtRegex.containsMatchIn(trimmed)
    }

    fun parseVideoItems(
        sourceLinks: List<String> = emptyList(),
        videoLinks: List<String> = emptyList(),
        rawText: String = ""
    ): List<PlayableVideoCardData> {
        val results = mutableListOf<PlayableVideoCardData>()
        val seenKeys = mutableSetOf<String>()

        fun addCandidate(titleHint: String?, rawUrl: String) {
            val cleanUrl = rawUrl.trim().trimEnd('.', ',', ';', ')')
            if (!isPlayableVideoUrl(cleanUrl)) return
            val ytId = extractYouTubeId(cleanUrl)
            val dedupKey = ytId ?: cleanUrl.lowercase()
            if (!seenKeys.add(dedupKey)) return
            val platform = when {
                ytId != null -> "YouTube"
                vimeoRegex.containsMatchIn(cleanUrl) -> "Vimeo"
                else -> "Web Video"
            }
            val resolvedTitle = titleHint?.trim()
                ?.takeIf { it.isNotBlank() && !it.startsWith("http") }
                ?: if (ytId != null) "Watch Video on YouTube" else "Play Web Video"
            results.add(
                PlayableVideoCardData(
                    title = resolvedTitle.take(100),
                    url = if (ytId != null) "https://www.youtube.com/watch?v=$ytId" else cleanUrl,
                    youtubeId = ytId,
                    platformLabel = platform
                )
            )
        }

        // 1. Explicit verified videoLinks ("Title|URL")
        videoLinks.forEach { entry ->
            if ("|" in entry) {
                val parts = entry.split("|", limit = 2)
                addCandidate(parts[0], parts[1])
            } else {
                addCandidate(null, entry)
            }
        }

        // 2. Inline [[VIDEO:Title|URL]] tags if still present
        videoTagRegex.findAll(rawText).forEach { m ->
            addCandidate(m.groupValues[1], m.groupValues[2])
        }

        // 3. Only check sourceLinks if explicitly supplied by caller
        sourceLinks.forEach { entry ->
            if ("|" in entry) {
                val parts = entry.split("|", limit = 2)
                addCandidate(parts[0], parts[1])
            } else {
                addCandidate(null, entry)
            }
        }

        return results.take(3)
    }

    fun isSignInRedirectUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains("accounts.google.com") ||
            lower.contains("myaccount.google.com") ||
            lower.contains("accounts.youtube.com") ||
            lower.contains("servicelogin") ||
            lower.contains("youtube.com/signin") ||
            lower.contains("consent.youtube.com")
    }

    fun sanitizeWebViewUserAgent(rawUa: String): String {
        val cleaned = rawUa
            .replace("; wv)", ")")
            .replace("; wv;", ";")
            .replace(Regex("""\bVersion/\d+\.\d+\s*"""), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return cleaned.ifBlank {
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
        }
    }

    fun buildEmbedHtml(
        video: PlayableVideoCardData,
        mode: YouTubeEmbedMode = YouTubeEmbedMode.STANDARD_IFRAME,
        startSeconds: Int = 0,
        mute: Boolean = false
    ): Pair<String, String> {
        val ytId = video.youtubeId
        if (ytId != null) {
            val startVal = startSeconds.coerceAtLeast(0)
            val muteInt = if (mute) 1 else 0
            return when (mode) {
                YouTubeEmbedMode.NO_COOKIE_API -> {
                    // Always use a valid external HTTPS app origin (never youtube.com / youtube-nocookie.com)
                    // so YouTube's embed server accepts the Referer header and never returns Error 153.
                    val appOrigin = EMBED_ORIGIN
                    val html = """
                    <!DOCTYPE html>
                    <html>
                    <head>
                      <meta charset="utf-8" />
                      <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                      <meta name="referrer" content="strict-origin-when-cross-origin" />
                      <style>
                        * { margin: 0; padding: 0; box-sizing: border-box; background: #090B0E; }
                        html, body, #player { width: 100%; height: 100%; overflow: hidden; }
                      </style>
                    </head>
                    <body>
                      <div id="player"></div>
                      <script>
                        var readyFired = false;
                        var loadTimer = setTimeout(function() {
                          if (!readyFired && window.RuhZenaVideoBridge) {
                            window.RuhZenaVideoBridge.onPlayerError(153);
                          }
                        }, 9500);

                        var tag = document.createElement('script');
                        tag.src = 'https://www.youtube.com/iframe_api';
                        tag.onerror = function() {
                          clearTimeout(loadTimer);
                          if (window.RuhZenaVideoBridge) window.RuhZenaVideoBridge.onPlayerError(153);
                        };
                        var firstScriptTag = document.getElementsByTagName('script')[0];
                        firstScriptTag.parentNode.insertBefore(tag, firstScriptTag);

                        var player = null;
                        window.ruhZenaSetMuted = function(shouldMute) {
                          try {
                            if (!player) return;
                            if (shouldMute) { player.mute(); } else { player.unMute(); player.setVolume(100); }
                            player.playVideo();
                          } catch (e) {}
                        };
                        window.ruhZenaSeekTo = function(sec) {
                          try {
                            if (!player) return;
                            player.seekTo(Math.max(0, sec || 0), true);
                            player.playVideo();
                          } catch (e) {}
                        };
                        window.ruhZenaPlay = function() {
                          try { if (player) player.playVideo(); } catch (e) {}
                        };
                        window.ruhZenaPause = function() {
                          try { if (player) player.pauseVideo(); } catch (e) {}
                        };

                        function onYouTubeIframeAPIReady() {
                          try {
                            player = new YT.Player('player', {
                              width: '100%',
                              height: '100%',
                              host: 'https://www.youtube-nocookie.com',
                              videoId: '$ytId',
                              playerVars: {
                                playsinline: 1,
                                autoplay: 1,
                                mute: $muteInt,
                                rel: 0,
                                fs: 0,
                                start: $startVal,
                                modestbranding: 1,
                                iv_load_policy: 3,
                                enablejsapi: 1,
                                origin: '$appOrigin',
                                widget_referrer: '$appOrigin'
                              },
                              events: {
                                onReady: function(e) {
                                  readyFired = true;
                                  clearTimeout(loadTimer);
                                  if (window.RuhZenaVideoBridge) window.RuhZenaVideoBridge.onPlayerReady();
                                  try {
                                    if ($muteInt === 1) { e.target.mute(); }
                                    e.target.playVideo();
                                  } catch (err) {}
                                },
                                onStateChange: function(e) {
                                  if (e && e.data === 0) {
                                    try {
                                      e.target.seekTo($startVal, true);
                                      e.target.playVideo();
                                    } catch (err) {}
                                  }
                                },
                                onError: function(e) {
                                  clearTimeout(loadTimer);
                                  if (window.RuhZenaVideoBridge) window.RuhZenaVideoBridge.onPlayerError(e.data || 150);
                                }
                              }
                            });
                          } catch (ex) {
                            clearTimeout(loadTimer);
                            if (window.RuhZenaVideoBridge) window.RuhZenaVideoBridge.onPlayerError(153);
                          }
                        }
                      </script>
                    </body>
                    </html>
                    """.trimIndent()
                    appOrigin to html
                }

                YouTubeEmbedMode.STANDARD_IFRAME, YouTubeEmbedMode.DIRECT_EMBED_URL -> {
                    val appOrigin = EMBED_ORIGIN
                    val startSuffix = if (startVal > 0) "&start=$startVal" else ""
                    val muteSuffix = if (mute) "&mute=1" else ""
                    val embedUrl = "https://www.youtube.com/embed/$ytId?playsinline=1&autoplay=1$muteSuffix&enablejsapi=1&rel=0&fs=0&modestbranding=1&iv_load_policy=3&origin=$appOrigin$startSuffix"
                    val html = """
                        <!DOCTYPE html>
                        <html>
                        <head>
                          <meta charset="utf-8" />
                          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
                          <meta name="referrer" content="strict-origin-when-cross-origin" />
                          <style>
                            * { margin: 0; padding: 0; box-sizing: border-box; background: #090B0E; }
                            html, body, iframe { width: 100%; height: 100%; border: 0; display: block; overflow: hidden; }
                          </style>
                          <script>
                            var readySent = false;
                            function notifyReady() {
                              if (!readySent) {
                                readySent = true;
                                if (window.RuhZenaVideoBridge) window.RuhZenaVideoBridge.onPlayerReady();
                              }
                            }
                            function postYtCmd(func, args) {
                              try {
                                var f = document.getElementById('ytFrame');
                                if (!f || !f.contentWindow) return;
                                f.contentWindow.postMessage(JSON.stringify({
                                  event: 'command',
                                  func: func,
                                  args: args || []
                                }), '*');
                              } catch (e) {}
                            }
                            window.ruhZenaSetMuted = function(shouldMute) {
                              if (shouldMute) {
                                postYtCmd('mute');
                              } else {
                                postYtCmd('unMute');
                                postYtCmd('setVolume', [100]);
                              }
                              postYtCmd('playVideo');
                            };
                            window.ruhZenaSeekTo = function(sec) {
                              postYtCmd('seekTo', [Math.max(0, sec || 0), true]);
                              postYtCmd('playVideo');
                            };
                            window.ruhZenaPlay = function() { postYtCmd('playVideo'); };
                            window.ruhZenaPause = function() { postYtCmd('pauseVideo'); };
                            window.ruhZenaOnFrameLoad = function() {
                              try {
                                var f = document.getElementById('ytFrame');
                                if (f && f.contentWindow) {
                                  f.contentWindow.postMessage(JSON.stringify({ event: 'listening', id: 1 }), '*');
                                }
                              } catch (e) {}
                              notifyReady();
                              setTimeout(function() {
                                if ($muteInt === 1) { postYtCmd('mute'); }
                                postYtCmd('playVideo');
                              }, 220);
                              setTimeout(function() {
                                postYtCmd('playVideo');
                              }, 950);
                            };
                            window.addEventListener('message', function(ev) {
                              try {
                                if (!ev || !ev.data) return;
                                var msg = typeof ev.data === 'string' ? JSON.parse(ev.data) : ev.data;
                                if (!msg) return;
                                if (msg.event === 'onReady') {
                                  notifyReady();
                                  if ($muteInt === 1) { postYtCmd('mute'); }
                                  postYtCmd('playVideo');
                                } else if (msg.event === 'onStateChange' && msg.info === 0) {
                                  postYtCmd('seekTo', [$startVal, true]);
                                  postYtCmd('playVideo');
                                } else if (msg.event === 'onError' && window.RuhZenaVideoBridge) {
                                  window.RuhZenaVideoBridge.onPlayerError(msg.info || 150);
                                }
                              } catch (e) {}
                            });
                          </script>
                        </head>
                        <body>
                          <iframe
                            id="ytFrame"
                            src="$embedUrl"
                            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share; fullscreen"
                            allowfullscreen
                            referrerpolicy="strict-origin-when-cross-origin"
                            onload="window.ruhZenaOnFrameLoad();"
                            onerror="if (window.RuhZenaVideoBridge) window.RuhZenaVideoBridge.onPlayerError(153);">
                          </iframe>
                        </body>
                        </html>
                    """.trimIndent()
                    appOrigin to html
                }
            }
        }

        val vimeoId = vimeoRegex.find(video.url)?.groupValues?.getOrNull(1)
        if (vimeoId != null) {
            val html = """
                <!DOCTYPE html>
                <html>
                <head><meta name="viewport" content="width=device-width, initial-scale=1.0" />
                <style>*{margin:0;padding:0;background:#090B0E;}html,body,iframe{width:100%;height:100%;border:0;}</style></head>
                <body><iframe src="https://player.vimeo.com/video/$vimeoId?autoplay=1&dnt=1" allow="autoplay; fullscreen; picture-in-picture" allowfullscreen referrerpolicy="strict-origin-when-cross-origin"></iframe></body>
                </html>
            """.trimIndent()
            return EMBED_ORIGIN to html
        }

        val safeUrl = video.url.replace("\"", "&quot;")
        val html = """
            <!DOCTYPE html>
            <html>
            <head><meta name="viewport" content="width=device-width, initial-scale=1.0" />
            <style>*{margin:0;padding:0;background:#090B0E;}html,body,video{width:100%;height:100%;object-fit:contain;}</style></head>
            <body><video controls autoplay playsinline src="$safeUrl"></video></body>
            </html>
        """.trimIndent()
        return EMBED_ORIGIN to html
    }
}

/**
 * Sleek inline playable YouTube & Web Video player embedded directly inside RuhZena AI chat messages.
 * Uses a valid external HTTPS app origin so playback never triggers YouTube Error 153 or forces
 * Google Sign-In, with 3-tier automatic mode fallback (Standard Iframe -> No-Cookie API -> Direct Embed) and fullscreen.
 */
@Composable
fun InlineVideoPlayerCard(
    video: PlayableVideoCardData,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val context = LocalContext.current
    var isPlayingInline by remember(video.url) { mutableStateOf(false) }
    var isFullscreen by remember(video.url) { mutableStateOf(false) }
    var embedMode by remember(video.url) { mutableStateOf(YouTubeEmbedMode.STANDARD_IFRAME) }
    var embedBlocked by remember(video.url) { mutableStateOf(false) }
    var reloadKey by remember(video.url) { mutableIntStateOf(0) }

    val openExternal: () -> Unit = {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(video.url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    val handleEmbedFailure: (Int) -> Unit = {
        if (video.youtubeId != null) {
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
                    embedBlocked = true
                }
            }
        } else {
            embedBlocked = true
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.blockBg)
            .border(1.dp, palette.borderAccent.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .testTag("ai_inline_video_card")
    ) {
        AnimatedContent(
            targetState = isPlayingInline && !isFullscreen,
            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
            label = "inlineVideoPlayerState"
        ) { playing ->
            if (playing) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(Color.Black)
                ) {
                    if (embedBlocked) {
                        SignInFreeFallbackOverlay(
                            video = video,
                            isBn = isBn,
                            onRetry = {
                                embedBlocked = false
                                embedMode = when (embedMode) {
                                    YouTubeEmbedMode.STANDARD_IFRAME -> YouTubeEmbedMode.NO_COOKIE_API
                                    YouTubeEmbedMode.NO_COOKIE_API -> YouTubeEmbedMode.DIRECT_EMBED_URL
                                    YouTubeEmbedMode.DIRECT_EMBED_URL -> YouTubeEmbedMode.STANDARD_IFRAME
                                }
                                reloadKey++
                            },
                            onOpenExternal = openExternal
                        )
                    } else {
                        EmbeddedVideoWebView(
                            video = video,
                            embedMode = embedMode,
                            reloadKey = reloadKey,
                            onEmbedError = handleEmbedFailure,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Floating quick controls (Fullscreen + Close inline player)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!embedBlocked) {
                            IconButton(
                                onClick = { isFullscreen = true },
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.72f))
                                    .testTag("ai_video_fullscreen_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fullscreen,
                                    contentDescription = if (isBn) "ফুলস্ক্রিন" else "Fullscreen",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                isPlayingInline = false
                                embedBlocked = false
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.72f))
                                .testTag("ai_video_close_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isBn) "ভিডিও বন্ধ করুন" else "Close player",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            } else {
                // Lightweight rich video preview thumbnail with glowing Play button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF14181F),
                                    Color(0xFF1F242D),
                                    Color(0xFF101318)
                                )
                            )
                        )
                        .clickable {
                            embedBlocked = false
                            embedMode = YouTubeEmbedMode.STANDARD_IFRAME
                            isPlayingInline = true
                        }
                        .testTag("ai_video_play_preview"),
                    contentAlignment = Alignment.Center
                ) {
                    if (video.youtubeId != null) {
                        AsyncImage(
                            model = "https://i.ytimg.com/vi/${video.youtubeId}/hqdefault.jpg",
                            contentDescription = video.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.25f),
                                            Color.Black.copy(alpha = 0.45f)
                                        )
                                    )
                                )
                        )
                    }

                    // Platform badge top-left
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.74f))
                            .padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartDisplay,
                            contentDescription = null,
                            tint = if (video.youtubeId != null) Color(0xFFFF4B4B) else palette.gold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = video.platformLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    // Glowing Center Play Button
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.68f))
                            .border(1.5.dp, palette.gold.copy(alpha = 0.9f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = if (isBn) "ভিডিও চালান" else "Play video inside AI",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    // Tap to play hint pill bottom-right
                    Text(
                        text = if (isBn) "সাইন-ইন ছাড়াই প্লে করুন" else "Play here • No sign-in",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.72f))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Video Title + Open External Source Link row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable {
                        embedBlocked = false
                        isPlayingInline = !isPlayingInline
                    },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled,
                    contentDescription = null,
                    tint = palette.gold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = video.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isPlayingInline) {
                            if (isBn) "এআই পেজে সরাসরি চলছে" else "Playing inside RuhZena AI"
                        } else {
                            if (isBn) "ট্যাপ করে সরাসরি দেখুন • ${video.platformLabel}" else "Tap to watch inline • ${video.platformLabel}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = openExternal,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = if (isBn) "সোর্সে খুলুন" else "Open source video",
                    tint = palette.accentSoft,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }

    if (isFullscreen) {
        val activity = remember(context) { context.findHostingActivity() }
        var isLandscapeLocked by remember { mutableStateOf(false) }

        DisposableEffect(Unit) {
            onDispose {
                runCatching {
                    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        }

        SafeFullScreenDialog(onDismissRequest = { isFullscreen = false }) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color.Black
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val isLandscapeLayout = maxWidth > maxHeight
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        EmbeddedVideoWebView(
                            video = video,
                            embedMode = embedMode,
                            reloadKey = reloadKey,
                            onEmbedError = handleEmbedFailure,
                            modifier = if (isLandscapeLayout) {
                                Modifier.fillMaxSize()
                            } else {
                                Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                            }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.56f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = video.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            IconButton(
                                onClick = {
                                    isLandscapeLocked = !isLandscapeLocked
                                    runCatching {
                                        activity?.requestedOrientation = if (isLandscapeLocked) {
                                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        } else {
                                            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("ai_video_fullscreen_rotate_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ScreenRotation,
                                    contentDescription = if (isBn) "স্ক্রিন ঘোরান" else "Rotate screen",
                                    tint = Color.White
                                )
                            }
                            IconButton(onClick = { isFullscreen = false }) {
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

private tailrec fun Context.findHostingActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostingActivity()
    else -> null
}

@Composable
private fun SignInFreeFallbackOverlay(
    video: PlayableVideoCardData,
    isBn: Boolean,
    onRetry: () -> Unit,
    onOpenExternal: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D1117)),
        contentAlignment = Alignment.Center
    ) {
        if (video.youtubeId != null) {
            AsyncImage(
                model = "https://i.ytimg.com/vi/${video.youtubeId}/hqdefault.jpg",
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                alpha = 0.25f
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (isBn) "এই ভিডিওটি এম্বেড প্লেব্যাকে সীমাবদ্ধ" else "Embedded playback restricted by video host",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isBn) "সাইন-ইন ছাড়াই সরাসরি YouTube অ্যাপে দেখুন অথবা আবার চেষ্টা করুন।" else "Open directly in YouTube (no web sign-in prompt) or retry alternate player.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.80f),
                textAlign = TextAlign.Center
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onOpenExternal,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.gold,
                        contentColor = Color(0xFF101318)
                    )
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isBn) "YouTube-এ দেখুন" else "Watch in YouTube",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(onClick = onRetry) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isBn) "আবার চেষ্টা" else "Retry",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }
        }
    }
}

private class VideoPlayerJsBridge(
    private val mainHandler: Handler,
    private val onError: (Int) -> Unit
) {
    @JavascriptInterface
    fun onPlayerReady() {
        // Ready to stream without requiring user sign-in
    }

    @JavascriptInterface
    fun onPlayerError(code: Int) {
        mainHandler.post { onError(code) }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbeddedVideoWebView(
    video: PlayableVideoCardData,
    embedMode: YouTubeEmbedMode,
    reloadKey: Int,
    onEmbedError: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val (baseUrl, htmlContent) = remember(video.url, embedMode) {
        AiVideoLinkParser.buildEmbedHtml(video, embedMode)
    }
    val webViewHolder = remember { mutableStateOf<WebView?>(null) }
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
                startSeconds = 0,
                mute = false
            )
            wv.loadUrl(directUrl, mapOf("Referer" to "${AiVideoLinkParser.EMBED_ORIGIN}/"))
        } else {
            wv.loadDataWithBaseURL(baseUrl, htmlContent, "text/html", "UTF-8", null)
        }
    }

    AndroidView(
        factory = {
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                setBackgroundColor(android.graphics.Color.BLACK)
                runCatching {
                    val cm = CookieManager.getInstance()
                    cm.setAcceptCookie(true)
                    cm.setAcceptThirdPartyCookies(this, true)
                }
                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    mediaPlaybackRequiresUserGesture = false
                    loadWithOverviewMode = true
                    useWideViewPort = true
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    userAgentString = AiVideoLinkParser.sanitizeWebViewUserAgent(userAgentString.orEmpty())
                }
                addJavascriptInterface(
                    VideoPlayerJsBridge(mainHandler = mainHandler, onError = onEmbedError),
                    "RuhZenaVideoBridge"
                )
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (embedMode == YouTubeEmbedMode.DIRECT_EMBED_URL && url?.contains("youtube.com/embed/") == true) {
                            view?.evaluateJavascript(
                                """
                                (function() {
                                  try {
                                    var v = document.querySelector('video');
                                    if (v) { v.play().catch(function(){}); }
                                    var btn = document.querySelector('.ytp-large-play-button');
                                    if (btn && (!v || v.paused)) { btn.click(); }
                                  } catch(e) {}
                                })();
                                """.trimIndent(),
                                null
                            )
                        }
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val uri = request?.url ?: return false
                        val fullUrl = uri.toString()
                        // NEVER trap the user inside a Google Sign-In or consent wall
                        if (AiVideoLinkParser.isSignInRedirectUrl(fullUrl)) {
                            mainHandler.post { onEmbedError(153) }
                            return true
                        }
                        val host = uri.host.orEmpty().lowercase()
                        val allowed = host.contains("youtube") ||
                            host.contains("youtu.be") ||
                            host.contains("ytimg") ||
                            host.contains("googlevideo") ||
                            host.contains("vimeo") ||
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
        modifier = modifier
    )
}


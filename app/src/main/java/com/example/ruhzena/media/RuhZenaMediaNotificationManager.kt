package com.example.ruhzena.media

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaStyleNotificationHelper
import com.example.MainActivity
import com.example.R
import com.example.ruhzena.notifications.NotificationActionReceiver
import com.example.ruhzena.notifications.RuhZenaNotificationHelper

/**
 * Native Media3 MediaStyle Notification Player for RuhZena audio:
 *  - Quran Recitation & Hifz Loops (bound to active MediaSession for Android 11–16+ System Media Controls)
 *  - Hisn al-Muslim / Dua Audio
 *  - Voice Reader (Stories, Lessons & AI Replies)
 *  - Full Muezzin Adhan
 */
object RuhZenaMediaNotificationManager {

    const val CHANNEL_MEDIA_PLAYBACK = "ruhzena_media_player_v3"
    const val MEDIA_NOTIFICATION_ID = 4401

    enum class AudioSource {
        QURAN,
        SPEECH,
        ADHAN
    }

    enum class GlassThemeVariant {
        QURAN_EMERALD,
        HIFZ_VIOLET,
        ADHAN_GOLD,
        VOICE_CYAN
    }

    data class ActiveMediaControl(
        val source: AudioSource,
        val title: String,
        val subtitle: String,
        val badge: String,
        val isPlaying: Boolean,
        val canSkip: Boolean = false,
        val positionMs: Long = 0L,
        val durationMs: Long = 0L,
        val metaPill: String = "",
        val themeVariant: GlassThemeVariant = when (source) {
            AudioSource.QURAN -> GlassThemeVariant.QURAN_EMERALD
            AudioSource.ADHAN -> GlassThemeVariant.ADHAN_GOLD
            AudioSource.SPEECH -> GlassThemeVariant.VOICE_CYAN
        },
        val onPlayPause: () -> Unit,
        val onPrev: (() -> Unit)? = null,
        val onNext: (() -> Unit)? = null,
        val onStop: () -> Unit
    )

    @Volatile
    private var activeControl: ActiveMediaControl? = null

    @Volatile
    private var activeMediaSession: MediaSession? = null

    @Volatile
    private var cachedIcon: Bitmap? = null

    fun attachMediaSession(session: MediaSession?) {
        activeMediaSession = session
    }

    private fun appLargeIcon(context: Context): Bitmap? {
        cachedIcon?.let { if (!it.isRecycled) return it }
        return runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.ruhzena_emblem)?.also {
                cachedIcon = it
            }
        }.getOrNull()
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        runCatching { manager.deleteNotificationChannel("ruhzena_media_glass_v1") }
        runCatching { manager.deleteNotificationChannel("ruhzena_media_glass_v2") }
        val existing = manager.getNotificationChannel(CHANNEL_MEDIA_PLAYBACK)
        if (existing != null) return
        val channel = NotificationChannel(
            CHANNEL_MEDIA_PLAYBACK,
            "RuhZena Audio Player",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Playback controls for Quran, Duas, Voice Reader, and Adhan"
            setSound(null, null)
            enableVibration(false)
            setShowBadge(false)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }
        manager.createNotificationChannel(channel)
    }

    fun showOrUpdate(context: Context, control: ActiveMediaControl) {
        activeControl = control
        if (!RuhZenaNotificationHelper.hasNotificationPermission(context)) return
        ensureChannel(context)
        val notification = buildNotification(
            context = context,
            control = control,
            mediaSession = if (control.source == AudioSource.QURAN) activeMediaSession else null
        )
        runCatching {
            NotificationManagerCompat.from(context).notify(MEDIA_NOTIFICATION_ID, notification)
        }
    }

    @OptIn(UnstableApi::class)
    fun buildCurrentOrFallbackNotification(
        context: Context,
        mediaSession: MediaSession? = activeMediaSession,
        actionFactory: MediaNotification.ActionFactory? = null,
        fallbackTitle: String = "RuhZena Quran Player",
        fallbackSubtitle: String = "Quran Audio",
        isPlaying: Boolean = true
    ): Notification {
        ensureChannel(context)
        val session = mediaSession ?: activeMediaSession
        val existing = activeControl
        val control = if (existing != null) {
            if (existing.source == AudioSource.QURAN && session != null) {
                existing.copy(isPlaying = session.player.isPlaying || session.player.playWhenReady)
            } else {
                existing
            }
        } else {
            val player = session?.player
            ActiveMediaControl(
                source = AudioSource.QURAN,
                title = fallbackTitle,
                subtitle = fallbackSubtitle,
                badge = "Quran",
                isPlaying = isPlaying,
                canSkip = (player?.mediaItemCount ?: 0) > 1,
                onPlayPause = {
                    player?.let { p ->
                        if (p.isPlaying || p.playWhenReady) {
                            p.playWhenReady = false
                            p.pause()
                        } else {
                            p.playWhenReady = true
                            p.play()
                        }
                    }
                },
                onPrev = {
                    player?.let { p ->
                        if (p.hasPreviousMediaItem()) {
                            p.seekToPreviousMediaItem()
                            p.play()
                        }
                    }
                },
                onNext = {
                    player?.let { p ->
                        if (p.hasNextMediaItem()) {
                            p.seekToNextMediaItem()
                            p.play()
                        }
                    }
                },
                onStop = {
                    player?.let { p ->
                        p.playWhenReady = false
                        p.stop()
                    }
                    dismiss(context, AudioSource.QURAN)
                }
            )
        }
        return buildNotification(
            context = context,
            control = control,
            mediaSession = if (control.source == AudioSource.QURAN) session else null,
            actionFactory = actionFactory
        )
    }

    @OptIn(UnstableApi::class)
    fun buildNotification(
        context: Context,
        control: ActiveMediaControl,
        mediaSession: MediaSession? = if (control.source == AudioSource.QURAN) activeMediaSession else null,
        actionFactory: MediaNotification.ActionFactory? = null
    ): Notification {
        ensureChannel(context)
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_audio_source", control.source.name)
        }
        val openAppPi = PendingIntent.getActivity(
            context,
            4400,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPausePi = mediaActionPendingIntent(context, 4401, NotificationActionReceiver.ACTION_MEDIA_PLAY_PAUSE)
        val prevPi = mediaActionPendingIntent(context, 4402, NotificationActionReceiver.ACTION_MEDIA_PREV)
        val nextPi = mediaActionPendingIntent(context, 4403, NotificationActionReceiver.ACTION_MEDIA_NEXT)
        val stopPi = mediaActionPendingIntent(context, 4404, NotificationActionReceiver.ACTION_MEDIA_STOP)

        val playPauseIcon = if (control.isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }
        val playPauseText = if (control.isPlaying) "Pause" else "Play"

        val accentColor = when (control.themeVariant) {
            GlassThemeVariant.QURAN_EMERALD -> 0xFF14B8A6.toInt()
            GlassThemeVariant.HIFZ_VIOLET -> 0xFFA78BFA.toInt()
            GlassThemeVariant.ADHAN_GOLD -> 0xFFCFA75E.toInt()
            GlassThemeVariant.VOICE_CYAN -> 0xFF0EA5E9.toInt()
        }

        val cleanSubText = when (control.source) {
            AudioSource.QURAN -> if (control.metaPill.isNotBlank()) "Quran • ${control.metaPill}" else "Quran"
            AudioSource.ADHAN -> "Adhan"
            AudioSource.SPEECH -> "Voice Reader"
        }

        val hasDuration = control.durationMs > 0L
        val subtitleWithTime = if (hasDuration && mediaSession == null) {
            "${control.subtitle} • ${formatTimeMs(control.positionMs)} / ${formatTimeMs(control.durationMs)}"
        } else {
            control.subtitle
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_MEDIA_PLAYBACK)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setLargeIcon(appLargeIcon(context))
            .setSubText(cleanSubText)
            .setContentTitle(control.title)
            .setContentText(subtitleWithTime)
            .setColor(accentColor)
            .setColorized(true)
            .setOngoing(control.isPlaying)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(openAppPi)
            .setDeleteIntent(stopPi)

        // Track action indices so MediaStyle shows compact transport buttons in collapsed shade & lock screen
        val compactActionIndices = mutableListOf<Int>()
        var nextIndex = 0

        if (control.canSkip && control.onPrev != null) {
            if (mediaSession != null && actionFactory != null) {
                builder.addAction(
                    actionFactory.createMediaAction(
                        mediaSession,
                        androidx.core.graphics.drawable.IconCompat.createWithResource(context, android.R.drawable.ic_media_previous),
                        "Previous",
                        Player.COMMAND_SEEK_TO_PREVIOUS
                    )
                )
            } else {
                builder.addAction(android.R.drawable.ic_media_previous, "Previous", prevPi)
            }
            compactActionIndices.add(nextIndex)
            nextIndex++
        }

        if (control.source != AudioSource.ADHAN) {
            if (mediaSession != null && actionFactory != null) {
                builder.addAction(
                    actionFactory.createMediaAction(
                        mediaSession,
                        androidx.core.graphics.drawable.IconCompat.createWithResource(context, playPauseIcon),
                        playPauseText,
                        Player.COMMAND_PLAY_PAUSE
                    )
                )
            } else {
                builder.addAction(playPauseIcon, playPauseText, playPausePi)
            }
            compactActionIndices.add(nextIndex)
            nextIndex++
        }

        if (control.canSkip && control.onNext != null) {
            if (mediaSession != null && actionFactory != null) {
                builder.addAction(
                    actionFactory.createMediaAction(
                        mediaSession,
                        androidx.core.graphics.drawable.IconCompat.createWithResource(context, android.R.drawable.ic_media_next),
                        "Next",
                        Player.COMMAND_SEEK_TO_NEXT
                    )
                )
            } else {
                builder.addAction(android.R.drawable.ic_media_next, "Next", nextPi)
            }
            compactActionIndices.add(nextIndex)
            nextIndex++
        }

        val stopLabel = if (control.source == AudioSource.ADHAN) "Stop Adhan" else "Stop"
        if (mediaSession != null && actionFactory != null) {
            builder.addAction(
                actionFactory.createMediaAction(
                    mediaSession,
                    androidx.core.graphics.drawable.IconCompat.createWithResource(context, android.R.drawable.ic_menu_close_clear_cancel),
                    stopLabel,
                    Player.COMMAND_STOP
                )
            )
        } else {
            builder.addAction(android.R.drawable.ic_menu_close_clear_cancel, stopLabel, stopPi)
        }
        if (compactActionIndices.size < 3) {
            compactActionIndices.add(nextIndex)
        }

        // Attach Media3 MediaStyle when bound to our MediaSession so Android 11-16+ displays
        // full interactive media transport controls (Prev / Play-Pause / Next / Stop + scrubber)
        // in the notification bar, Quick Settings panel, and Lock Screen!
        if (mediaSession != null) {
            val style = MediaStyleNotificationHelper.MediaStyle(mediaSession)
                .setShowActionsInCompactView(*compactActionIndices.take(3).toIntArray())
            builder.setStyle(style)
        }

        return builder.build()
    }

    fun dismiss(context: Context, source: AudioSource? = null) {
        if (source != null && activeControl?.source != source) return
        activeControl = null
        runCatching {
            NotificationManagerCompat.from(context).cancel(MEDIA_NOTIFICATION_ID)
        }
    }

    fun handleAction(context: Context, action: String) {
        val current = activeControl
        if (current != null) {
            when (action) {
                NotificationActionReceiver.ACTION_MEDIA_PLAY_PAUSE -> current.onPlayPause()
                NotificationActionReceiver.ACTION_MEDIA_PREV -> current.onPrev?.invoke()
                NotificationActionReceiver.ACTION_MEDIA_NEXT -> current.onNext?.invoke()
                NotificationActionReceiver.ACTION_MEDIA_STOP -> {
                    current.onStop()
                    dismiss(context)
                }
            }
            return
        }
        // Fallback directly to active MediaSession player if notification outlived activeControl
        val player = activeMediaSession?.player ?: return
        when (action) {
            NotificationActionReceiver.ACTION_MEDIA_PLAY_PAUSE -> {
                if (player.isPlaying || player.playWhenReady) {
                    player.playWhenReady = false
                    player.pause()
                } else {
                    player.playWhenReady = true
                    player.play()
                }
            }
            NotificationActionReceiver.ACTION_MEDIA_PREV -> {
                if (player.hasPreviousMediaItem()) {
                    player.seekToPreviousMediaItem()
                    player.play()
                }
            }
            NotificationActionReceiver.ACTION_MEDIA_NEXT -> {
                if (player.hasNextMediaItem()) {
                    player.seekToNextMediaItem()
                    player.play()
                }
            }
            NotificationActionReceiver.ACTION_MEDIA_STOP -> {
                player.playWhenReady = false
                player.stop()
                dismiss(context)
            }
        }
    }

    private fun formatTimeMs(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val min = totalSec / 60L
        val sec = totalSec % 60L
        return "$min:${sec.toString().padStart(2, '0')}"
    }

    private fun mediaActionPendingIntent(context: Context, requestCode: Int, action: String): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

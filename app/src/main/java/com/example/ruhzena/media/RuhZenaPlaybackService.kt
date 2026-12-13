package com.example.ruhzena.media

import android.app.PendingIntent
import android.content.Intent
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.google.common.collect.ImmutableList

class RuhZenaPlaybackService : MediaSessionService() {
    private var mediaSession: MediaSession? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        RuhZenaMediaNotificationManager.ensureChannel(this)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_SPEECH)
            .build()

        // Ultra-low-latency load control so Surah & Dua audio begins playing almost instantly on tap
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 1500,
                /* maxBufferMs = */ 30_000,
                /* bufferForPlaybackMs = */ 200,
                /* bufferForPlaybackAfterRebufferMs = */ 450
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(5000)
            .setReadTimeoutMs(8000)
            .setAllowCrossProtocolRedirects(true)

        // Wrap HTTP factory in DefaultDataSource.Factory so ExoPlayer supports local file://
        // downloaded Qari MP3s, asset:/// bundled human recordings, content://, AND https:// streams!
        val dataSourceFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)

        val player = ExoPlayer.Builder(this)
            .setLoadControl(loadControl)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true)
            .build()

        val sessionActivityIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val sessionActivityPi = PendingIntent.getActivity(
            this,
            4410,
            sessionActivityIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val session = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityPi)
            .build()
        mediaSession = session
        RuhZenaMediaNotificationManager.attachMediaSession(session)

        // Use our unified Media3 MediaStyle Notification Player with full transport controls
        // (Previous, Play/Pause, Next, Stop) synced with the live MediaSession.
        setMediaNotificationProvider(object : MediaNotification.Provider {
            override fun createNotification(
                mediaSession: MediaSession,
                customLayout: ImmutableList<CommandButton>,
                actionFactory: MediaNotification.ActionFactory,
                onNotificationChangedCallback: MediaNotification.Provider.Callback
            ): MediaNotification {
                val meta = mediaSession.player.mediaMetadata
                val notif = RuhZenaMediaNotificationManager.buildCurrentOrFallbackNotification(
                    context = this@RuhZenaPlaybackService,
                    mediaSession = mediaSession,
                    actionFactory = actionFactory,
                    fallbackTitle = meta.title?.toString().orEmpty().ifBlank { "RuhZena Quran Player" },
                    fallbackSubtitle = meta.artist?.toString().orEmpty().ifBlank { "Quran Recitation" },
                    isPlaying = mediaSession.player.isPlaying || mediaSession.player.playWhenReady
                )
                return MediaNotification(RuhZenaMediaNotificationManager.MEDIA_NOTIFICATION_ID, notif)
            }

            override fun handleCustomCommand(
                session: MediaSession,
                action: String,
                extras: Bundle
            ): Boolean = false
        })
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onTaskRemoved(rootIntent: Intent?) {
        // When the user swipes/closes the app completely from Recents, stop all playback and close the service.
        // Note: pressing Home / minimizing does NOT trigger onTaskRemoved, so background playback stays active.
        val app = application as? com.example.ruhzena.RuhZenaApplication
        runCatching { app?.audioController?.stopPlayback() }
        runCatching { app?.speechPlayer?.stop() }
        runCatching {
            mediaSession?.player?.let { player ->
                player.playWhenReady = false
                player.stop()
                player.clearMediaItems()
            }
        }
        runCatching { RuhZenaMediaNotificationManager.dismiss(this) }
        runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
        stopSelf()
        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {
        runCatching { RuhZenaMediaNotificationManager.attachMediaSession(null) }
        runCatching { RuhZenaMediaNotificationManager.dismiss(this) }
        mediaSession?.run {
            player.playWhenReady = false
            player.stop()
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }
}

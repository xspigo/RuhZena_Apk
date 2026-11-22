package com.example.ruhzena.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.RemoteInput
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object RuhZenaNotificationHelper {
    // Versioned _v4 channels with IMPORTANCE_HIGH & crisp custom sounds so every alert pops up audibly
    const val CHANNEL_PRAYER = "ruhzena_prayer_v4"
    const val CHANNEL_HYDRATION = "ruhzena_hydration_v4"
    const val CHANNEL_WELLNESS = "ruhzena_wellness_v4"
    const val CHANNEL_SPIRITUAL = "ruhzena_spiritual_v4"
    const val CHANNEL_MOTIVATION = "ruhzena_motivation_v4"
    const val CHANNEL_STATUS = "ruhzena_status_silent_v4"

    const val KEY_WATER_ML_INPUT = "key_water_ml_input"

    private val legacyChannels = listOf(
        "ruhzena_prayer", "ruhzena_prayer_v2", "ruhzena_prayer_v3",
        "ruhzena_hydration", "ruhzena_hydration_v2", "ruhzena_hydration_v3",
        "ruhzena_wellness", "ruhzena_wellness_v2", "ruhzena_wellness_v3",
        "ruhzena_spiritual", "ruhzena_spiritual_v2", "ruhzena_spiritual_v3",
        "ruhzena_motivation", "ruhzena_motivation_v2", "ruhzena_motivation_v3"
    )

    @Volatile
    private var activeAlertPlayer: MediaPlayer? = null

    fun prayerAdhanUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_adhan_prayer}")

    fun prayerRingtoneUri(context: Context): Uri = prayerAdhanUri(context)

    fun waterDropUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_water_drop}")

    fun hikmahBellUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_hikmah_bell}")

    fun signatureNotificationUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_notification}")

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        legacyChannels.forEach { oldId ->
            runCatching { manager.deleteNotificationChannel(oldId) }
        }

        val notifAudioAttr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val prayerAudioAttr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val prayerChannel = NotificationChannel(
            CHANNEL_PRAYER,
            "Prayer & Adhan Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Melodic Adhan prayer call ringtone for Salah times"
            setSound(prayerAdhanUri(context), prayerAudioAttr)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 340, 150, 340, 150, 420)
            enableLights(true)
        }

        val hydrationChannel = NotificationChannel(
            CHANNEL_HYDRATION,
            "Hydration Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Interactive water reminders with direct ml logging, 5m snooze, and mute"
            setSound(waterDropUri(context), notifAudioAttr)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 180, 90, 180)
        }

        val wellnessChannel = NotificationChannel(
            CHANNEL_WELLNESS,
            "Workout & Sleep Rhythm",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Workout and sleep schedule alerts"
            setSound(signatureNotificationUri(context), notifAudioAttr)
            enableVibration(true)
        }

        val spiritualChannel = NotificationChannel(
            CHANNEL_SPIRITUAL,
            "Adhkar & Spiritual Nudges",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Morning/Evening Adhkar and habit consistency alerts"
            setSound(signatureNotificationUri(context), notifAudioAttr)
            enableVibration(true)
        }

        val motivationChannel = NotificationChannel(
            CHANNEL_MOTIVATION,
            "Hourly Hikmah & Daily Duas",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Hourly wisdom, short Sunnah Duas, and daily motivation"
            setSound(hikmahBellUri(context), notifAudioAttr)
            enableVibration(true)
        }

        val statusChannel = NotificationChannel(
            CHANNEL_STATUS,
            "Quick Action Confirmations",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Silent confirmations for water logging, snooze, and mute timers"
            setSound(null, null)
            enableVibration(false)
        }

        manager.createNotificationChannels(
            listOf(prayerChannel, hydrationChannel, wellnessChannel, spiritualChannel, motivationChannel, statusChannel)
        )
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Plays the crisp custom notification alert directly if the device is not in silent/vibrate mode,
     * ensuring audible playback across both physical devices and emulators.
     */
    fun triggerAudibleAlert(context: Context, soundUri: Uri, isPrayer: Boolean) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (am != null && am.ringerMode != AudioManager.RINGER_MODE_NORMAL) return
            activeAlertPlayer?.let { prev ->
                runCatching {
                    if (prev.isPlaying) prev.stop()
                    prev.release()
                }
            }
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (isPrayer) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(if (isPrayer) AudioAttributes.CONTENT_TYPE_MUSIC else AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                setDataSource(context.applicationContext, soundUri)
                isLooping = false
                setOnCompletionListener { mp ->
                    runCatching { mp.release() }
                    if (activeAlertPlayer === mp) activeAlertPlayer = null
                }
                setOnErrorListener { mp, _, _ ->
                    runCatching { mp.release() }
                    if (activeAlertPlayer === mp) activeAlertPlayer = null
                    true
                }
                prepare()
                start()
            }
            activeAlertPlayer = player
        }
    }

    fun stopActiveAlertSound() {
        activeAlertPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
            activeAlertPlayer = null
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        notificationId: Int,
        title: String,
        body: String,
        reminderType: String = "",
        toneUri: String = "",
        vibrationEnabled: Boolean = true,
        isWaterReminder: Boolean = false,
        isBn: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            if (reminderType.isNotBlank()) putExtra("reminder_type", reminderType)
            if (isWaterReminder) putExtra("open_hydration", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaultSound = when (channelId) {
            CHANNEL_PRAYER -> prayerAdhanUri(context)
            CHANNEL_HYDRATION -> waterDropUri(context)
            CHANNEL_MOTIVATION -> hikmahBellUri(context)
            else -> signatureNotificationUri(context)
        }
        val resolvedSoundUri: Uri = if (toneUri.isNotBlank()) {
            runCatching { Uri.parse(toneUri) }.getOrElse { defaultSound }
        } else {
            defaultSound
        }

        val categoryLabel = when (channelId) {
            CHANNEL_PRAYER -> if (isBn) "নামাজ • আযান" else "Salah • Adhan"
            CHANNEL_HYDRATION -> if (isBn) "হাইড্রেশন" else "Hydration"
            CHANNEL_MOTIVATION -> if (isBn) "প্রতি ঘণ্টার হিকমাহ" else "Hourly Hikmah"
            CHANNEL_SPIRITUAL -> if (isBn) "আযকার ও দ্বীন" else "Adhkar & Deen"
            else -> if (isBn) "রূহযেনা সুস্থতা" else "RuhZena Wellness"
        }
        val accentColor = when (channelId) {
            CHANNEL_PRAYER -> 0xFFCFA75E.toInt()
            CHANNEL_HYDRATION -> 0xFF38BDF8.toInt()
            CHANNEL_MOTIVATION -> 0xFFA7B7C9.toInt()
            else -> 0xFF9BA8B8.toInt()
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setSubText(categoryLabel)
            .setColor(accentColor)
            .setColorized(true)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .setSummaryText("RuhZena • $categoryLabel")
                    .bigText(body)
            )
            .setCategory(
                if (channelId == CHANNEL_PRAYER) NotificationCompat.CATEGORY_ALARM
                else NotificationCompat.CATEGORY_REMINDER
            )
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setSound(resolvedSoundUri)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        if (!vibrationEnabled) {
            builder.setVibrate(longArrayOf(0L))
        } else {
            builder.setVibrate(
                if (channelId == CHANNEL_PRAYER) longArrayOf(0, 340, 150, 340, 150, 420)
                else longArrayOf(0, 180, 90, 180)
            )
        }

        // Interactive Action Buttons directly inside the Notification Shade!
        val effectiveType = reminderType.ifBlank {
            if (isWaterReminder) RuhZenaReminderWorker.TYPE_WATER else RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION
        }

        if (isWaterReminder) {
            // Action 1: Direct inline custom ml typing right inside the notification!
            val remoteInput = RemoteInput.Builder(KEY_WATER_ML_INPUT)
                .setLabel(if (isBn) "কত মি.লি. পানি? (যেমন: 300)" else "Enter water ml (e.g. 300)")
                .setChoices(arrayOf("200", "250", "350", "500"))
                .build()
            val waterInputIntent = Intent(context, NotificationActionReceiver::class.java).apply {
                action = NotificationActionReceiver.ACTION_WATER_CUSTOM_INPUT
                putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
                putExtra(NotificationActionReceiver.EXTRA_REMINDER_TYPE, effectiveType)
                putExtra(NotificationActionReceiver.EXTRA_IS_BN, isBn)
            }
            val mutableFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val waterInputPi = PendingIntent.getBroadcast(
                context,
                notificationId * 10 + 1,
                waterInputIntent,
                mutableFlags
            )
            val waterLogAction = NotificationCompat.Action.Builder(
                android.R.drawable.ic_input_add,
                if (isBn) "পানি লিখুন (ml)" else "Log ml",
                waterInputPi
            )
                .addRemoteInput(remoteInput)
                .setAllowGeneratedReplies(false)
                .build()
            builder.addAction(waterLogAction)
        } else {
            // Action 1: Done
            val donePi = broadcastActionPendingIntent(
                context = context,
                requestCode = notificationId * 10 + 1,
                action = NotificationActionReceiver.ACTION_DONE,
                notificationId = notificationId,
                reminderType = effectiveType,
                isBn = isBn
            )
            builder.addAction(
                android.R.drawable.checkbox_on_background,
                if (isBn) "সম্পন্ন" else "Done",
                donePi
            )
        }

        // Action 2: Snooze 5 minutes
        val snoozePi = broadcastActionPendingIntent(
            context = context,
            requestCode = notificationId * 10 + 2,
            action = NotificationActionReceiver.ACTION_SNOOZE_5,
            notificationId = notificationId,
            reminderType = effectiveType,
            isBn = isBn
        )
        builder.addAction(
            android.R.drawable.ic_lock_idle_alarm,
            if (isBn) "৫ মি. পরে" else "Snooze 5m",
            snoozePi
        )

        // Action 3: Mute -> reveals 1h / 4h / 8h duration options directly in notification shade!
        val muteMenuPi = broadcastActionPendingIntent(
            context = context,
            requestCode = notificationId * 10 + 3,
            action = NotificationActionReceiver.ACTION_SHOW_MUTE_OPTIONS,
            notificationId = notificationId,
            reminderType = effectiveType,
            isBn = isBn
        )
        builder.addAction(
            android.R.drawable.ic_lock_silent_mode,
            if (isBn) "মিউট" else "Mute",
            muteMenuPi
        )

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }

        // Also trigger direct audio playback so Adhan / Water / Hikmah sound is guaranteed crisp & audible
        triggerAudibleAlert(context, resolvedSoundUri, isPrayer = channelId == CHANNEL_PRAYER)
    }

    /**
     * Clicking "Mute" on any notification transforms it cleanly in-place into an interactive
     * duration selector (1h / 4h / 8h) right inside the notification shade, plus tapping the body
     * opens the full in-app Mute Duration Picker (1h / 2h / 4h / 8h / 24h).
     */
    fun showMuteDurationChooserNotification(
        context: Context,
        notificationId: Int,
        reminderType: String,
        isBn: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)
        stopActiveAlertSound()

        val openMuteIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_mute_picker", true)
        }
        val bodyPi = PendingIntent.getActivity(
            context,
            notificationId * 10 + 9,
            openMuteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_STATUS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setSubText(if (isBn) "মিউট সময়কাল" else "Mute Duration")
            .setColor(0xFFCFA75E.toInt())
            .setContentTitle(if (isBn) "কত ঘণ্টার জন্য নোটিফিকেশন মিউট করবেন?" else "Mute RuhZena alerts for how many hours?")
            .setContentText(if (isBn) "নিচের সময় বাছুন অথবা আরও অপশনের জন্য ট্যাপ করুন।" else "Pick a duration below, or tap for 1h–24h options.")
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(bodyPi)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        listOf(1, 4, 8).forEachIndexed { idx, hours ->
            val mutePi = broadcastActionPendingIntent(
                context = context,
                requestCode = notificationId * 10 + 4 + idx,
                action = NotificationActionReceiver.ACTION_MUTE_HOURS,
                notificationId = notificationId,
                reminderType = reminderType,
                isBn = isBn,
                muteHours = hours
            )
            val label = if (isBn) "$hours ঘণ্টা" else "${hours}h"
            builder.addAction(android.R.drawable.ic_lock_silent_mode, label, mutePi)
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }

    /**
     * Silent confirmation toast-notification after logging custom water ml, snoozing 5m, or muting.
     */
    fun showSilentConfirmation(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        showUnmuteAction: Boolean = false,
        isBn: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPi = PendingIntent.getActivity(
            context,
            notificationId * 10 + 8,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_STATUS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(0xFF9BA8B8.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setSilent(true)
            .setTimeoutAfter(8_000L)
            .setContentIntent(openPi)
            .setPriority(NotificationCompat.PRIORITY_LOW)

        if (showUnmuteAction) {
            val unmutePi = broadcastActionPendingIntent(
                context = context,
                requestCode = notificationId * 10 + 7,
                action = NotificationActionReceiver.ACTION_UNMUTE,
                notificationId = notificationId,
                reminderType = "",
                isBn = isBn
            )
            builder.addAction(
                android.R.drawable.ic_lock_silent_mode_off,
                if (isBn) "আনমিউট করুন" else "Unmute",
                unmutePi
            )
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }

    private fun broadcastActionPendingIntent(
        context: Context,
        requestCode: Int,
        action: String,
        notificationId: Int,
        reminderType: String,
        isBn: Boolean,
        muteHours: Int = 0
    ): PendingIntent {
        val intent = Intent(context, NotificationActionReceiver::class.java).apply {
            this.action = action
            putExtra(NotificationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
            putExtra(NotificationActionReceiver.EXTRA_REMINDER_TYPE, reminderType)
            putExtra(NotificationActionReceiver.EXTRA_IS_BN, isBn)
            if (muteHours > 0) {
                putExtra(NotificationActionReceiver.EXTRA_MUTE_HOURS, muteHours)
            }
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

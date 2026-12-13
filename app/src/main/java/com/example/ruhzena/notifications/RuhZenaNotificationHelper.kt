package com.example.ruhzena.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.ruhzena.data.local.UserPreferencesRepository
import com.example.ruhzena.media.AdhanMuezzin
import com.example.ruhzena.media.FullAdhanAudioManager
import com.example.ruhzena.media.RuhZenaMediaNotificationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object RuhZenaNotificationHelper {
    // Versioned _v7 channels with distinct studio-mastered alert signatures per category
    const val CHANNEL_PRAYER = "ruhzena_prayer_v7"
    const val CHANNEL_HYDRATION = "ruhzena_hydration_v7"
    const val CHANNEL_WELLNESS = "ruhzena_wellness_v7"
    const val CHANNEL_SPIRITUAL = "ruhzena_spiritual_v7"
    const val CHANNEL_MOTIVATION = "ruhzena_motivation_v7"
    const val CHANNEL_STATUS = "ruhzena_status_silent_v7"

    const val KEY_WATER_ML_INPUT = "key_water_ml_input"
    const val DEST_HYDRATION = "HYDRATION"

    private val legacyChannels = listOf(
        "ruhzena_prayer", "ruhzena_prayer_v2", "ruhzena_prayer_v3", "ruhzena_prayer_v4", "ruhzena_prayer_v5", "ruhzena_prayer_v6",
        "ruhzena_hydration", "ruhzena_hydration_v2", "ruhzena_hydration_v3", "ruhzena_hydration_v4", "ruhzena_hydration_v5", "ruhzena_hydration_v6",
        "ruhzena_wellness", "ruhzena_wellness_v2", "ruhzena_wellness_v3", "ruhzena_wellness_v4", "ruhzena_wellness_v5", "ruhzena_wellness_v6",
        "ruhzena_spiritual", "ruhzena_spiritual_v2", "ruhzena_spiritual_v3", "ruhzena_spiritual_v4", "ruhzena_spiritual_v5", "ruhzena_spiritual_v6",
        "ruhzena_motivation", "ruhzena_motivation_v2", "ruhzena_motivation_v3", "ruhzena_motivation_v4", "ruhzena_motivation_v5", "ruhzena_motivation_v6",
        "ruhzena_status_silent_v4", "ruhzena_status_silent_v5", "ruhzena_status_silent_v6"
    )

    @Volatile
    private var activeAlertPlayer: MediaPlayer? = null

    @Volatile
    private var cachedEmblemBitmap: Bitmap? = null

    private fun appLargeIcon(context: Context): Bitmap? {
        cachedEmblemBitmap?.let { if (!it.isRecycled) return it }
        return runCatching {
            BitmapFactory.decodeResource(context.resources, R.drawable.ruhzena_emblem)?.also {
                cachedEmblemBitmap = it
            }
        }.getOrNull()
    }

    fun prayerAdhanUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_adhan_prayer}")

    fun prayerRingtoneUri(context: Context): Uri = prayerAdhanUri(context)

    fun waterDropUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_water_drop}")

    fun hikmahBellUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_hikmah_bell}")

    fun signatureNotificationUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_notification}")

    fun spiritualChimeUri(context: Context): Uri =
        Uri.parse("android.resource://${context.packageName}/${R.raw.ruhzena_chime}")

    fun createChannels(context: Context, isBn: Boolean = false) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return

        legacyChannels.forEach { oldId ->
            runCatching { manager.deleteNotificationChannel(oldId) }
        }

        val notifAudioAttr = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        // Prayer channel is silent on the channel itself so FullAdhanAudioManager plays the
        // full Muezzin Adhan (or immediate Maqam Hijaz fallback) cleanly via USAGE_ALARM with zero overlap.
        val prayerChannel = NotificationChannel(
            CHANNEL_PRAYER,
            if (isBn) "নামাজ ও আযানের অ্যালার্ট" else "Prayer & Adhan Alerts",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isBn) "সঠিক ওয়াক্তে বিশুদ্ধ আযানসহ নামাজের রিমাইন্ডার" else "Exact-time Salah alerts with authentic Adhan audio"
            setSound(null, null)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 260, 140, 260)
            enableLights(true)
            lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
        }

        val hydrationChannel = NotificationChannel(
            CHANNEL_HYDRATION,
            if (isBn) "পানি পানের রুটিন রিমাইন্ডার" else "Hydration Routine Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isBn) "ডায়েটিশিয়ান রুটিন অনুযায়ী সারাদিন পানি পানের রিমাইন্ডার (+২৫০ মি.লি., স্নুজ ও মিউট)" else "Dietitian-paced daily hydration check-ins with quick +250 ml logging, snooze, and mute"
            setSound(waterDropUri(context), notifAudioAttr)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 150, 90, 150)
        }

        val wellnessChannel = NotificationChannel(
            CHANNEL_WELLNESS,
            if (isBn) "ব্যায়াম ও ঘুমের রিমাইন্ডার" else "Workout & Sleep Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isBn) "দৈনিক শরীরচর্চা ও ঘুমানোর সুন্নাহ প্রস্তুতির নোটিফিকেশন" else "Movement and bedtime rhythm notifications"
            setSound(signatureNotificationUri(context), notifAudioAttr)
            enableVibration(true)
        }

        val spiritualChannel = NotificationChannel(
            CHANNEL_SPIRITUAL,
            if (isBn) "আযকার ও দৈনিক শিক্ষা" else "Adhkar & Daily Reflection",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isBn) "সকাল-সন্ধ্যার আযকার এবং দৈনিক ইসলামিক শিক্ষার রিমাইন্ডার" else "Morning/Evening Adhkar and daily Islamic reflection reminders"
            setSound(spiritualChimeUri(context), notifAudioAttr)
            enableVibration(true)
        }

        val motivationChannel = NotificationChannel(
            CHANNEL_MOTIVATION,
            if (isBn) "প্রতি ঘণ্টার হিকমাহ ও দুআ" else "Hourly Hikmah & Duas",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = if (isBn) "প্রতি ঘণ্টায় প্রামাণিক হিকমাহ, হাদিস ও সুন্নাহ দুআ" else "Hourly authentic Hikmah quotes and short Sunnah Duas"
            setSound(hikmahBellUri(context), notifAudioAttr)
            enableVibration(true)
        }

        val statusChannel = NotificationChannel(
            CHANNEL_STATUS,
            if (isBn) "দ্রুত নিশ্চিতকরণ" else "Quick Confirmations",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = if (isBn) "পানি লগ, স্নুজ ও মিউট টাইমারের নীরব নিশ্চিতকরণ" else "Silent confirmations for water logging, snooze, and mute timers"
            setSound(null, null)
            enableVibration(false)
        }

        manager.createNotificationChannels(
            listOf(prayerChannel, hydrationChannel, wellnessChannel, spiritualChannel, motivationChannel, statusChannel)
        )
        RuhZenaMediaNotificationManager.ensureChannel(context)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Suspend helper for exact prayer alarms so BroadcastReceiver waits until Adhan MediaPlayer
     * has actually started before calling pendingResult.finish().
     */
    suspend fun triggerPrayerAdhanNow(
        context: Context,
        prayerTitle: String = "Adhan • Call to Prayer"
    ): Boolean {
        val appCtx = context.applicationContext
        val muezzinId = runCatching {
            UserPreferencesRepository(appCtx).preferencesFlow.first().adhanMuezzinId
        }.getOrDefault(AdhanMuezzin.MAKKAH.id)
        return FullAdhanAudioManager.playFullAdhanNow(
            context = appCtx,
            muezzinId = muezzinId,
            prayerTitle = prayerTitle
        )
    }

    fun triggerAudibleAlert(
        context: Context,
        soundUri: Uri,
        isPrayer: Boolean,
        prayerTitle: String = "Adhan • Call to Prayer"
    ) {
        if (isPrayer) {
            CoroutineScope(Dispatchers.IO).launch {
                triggerPrayerAdhanNow(context.applicationContext, prayerTitle)
            }
            return
        }
        // Non-prayer preview tones (used only when explicitly triggered as a manual preview)
        runCatching {
            activeAlertPlayer?.let { prev ->
                runCatching {
                    if (prev.isPlaying) prev.stop()
                    prev.release()
                }
            }
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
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

    fun stopActiveAlertSound(context: Context? = null) {
        activeAlertPlayer?.let { mp ->
            runCatching {
                if (mp.isPlaying) mp.stop()
                mp.release()
            }
            activeAlertPlayer = null
        }
        FullAdhanAudioManager.stop(context)
    }

    /**
     * Clean, native Material notification for Hourly Hikmah:
     * - No TTS voice model names, no Pause button
     * - Tapping the notification body OR "Open in App" opens that exact Hikmah inside RuhZena
     * - "Done" button dismisses it cleanly
     */
    fun showHourlyHikmahNotification(
        context: Context,
        notificationId: Int,
        quoteText: String,
        sourceText: String,
        hikmahId: Int,
        titleText: String = "",
        toneUri: String = "",
        vibrationEnabled: Boolean = true,
        isBn: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context, isBn = isBn)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("reminder_type", RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION)
            putExtra("hikmah_id", hikmahId)
            putExtra("cancel_notification_id", notificationId)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            notificationId * 10 + (hikmahId % 97),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val donePendingIntent = broadcastActionPendingIntent(
            context = context,
            requestCode = notificationId * 10 + 1,
            action = NotificationActionReceiver.ACTION_DONE,
            notificationId = notificationId,
            reminderType = RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION,
            isBn = isBn
        )

        // Strip any existing surrounding quote marks so notifications never show double quotes (""..."")
        val cleanQuote = quoteText.trim().trim('"', '“', '”', '‘', '’', '\'', ' ')
        val subHeader = if (isBn) "প্রতি ঘণ্টার হিকমাহ" else "Hourly Hikmah"
        val cleanTitle = titleText.trim().ifBlank { subHeader }
        val cleanSource = sourceText.trim()
        val expandedText = if (cleanSource.isNotBlank()) {
            "“$cleanQuote”\n— $cleanSource"
        } else {
            "“$cleanQuote”"
        }

        val defaultSound = hikmahBellUri(context)
        val resolvedSoundUri: Uri = if (toneUri.isNotBlank()) {
            runCatching { Uri.parse(toneUri) }.getOrElse { defaultSound }
        } else {
            defaultSound
        }

        val openActionLabel = if (isBn) "অ্যাপে খুলুন" else "Open in App"
        val doneActionLabel = if (isBn) "সম্পন্ন" else "Done"

        val builder = NotificationCompat.Builder(context, CHANNEL_MOTIVATION)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(0xFFCFA75E.toInt())
            .setSubText(subHeader)
            .setContentTitle(cleanTitle)
            .setContentText("“$cleanQuote”")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(cleanTitle)
                    .bigText(expandedText)
            )
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(resolvedSoundUri)
            .addAction(0, openActionLabel, openPendingIntent)
            .addAction(0, doneActionLabel, donePendingIntent)

        if (!vibrationEnabled) {
            builder.setVibrate(longArrayOf(0L))
        } else {
            builder.setVibrate(longArrayOf(0, 140, 80, 140))
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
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
        isBn: Boolean = false,
        triggerAdhanAsync: Boolean = true
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context, isBn = isBn)

        val isPrayer = channelId == CHANNEL_PRAYER
        val effectiveType = reminderType.ifBlank {
            if (isWaterReminder) RuhZenaReminderWorker.TYPE_WATER else RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION
        }
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("reminder_type", effectiveType)
            putExtra("cancel_notification_id", notificationId)
            if (isWaterReminder) putExtra("open_hydration", true)
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val defaultSound = when (channelId) {
            CHANNEL_PRAYER -> prayerAdhanUri(context)
            CHANNEL_HYDRATION -> waterDropUri(context)
            CHANNEL_MOTIVATION -> hikmahBellUri(context)
            CHANNEL_SPIRITUAL -> spiritualChimeUri(context)
            else -> signatureNotificationUri(context)
        }
        val resolvedSoundUri: Uri = if (toneUri.isNotBlank()) {
            runCatching { Uri.parse(toneUri) }.getOrElse { defaultSound }
        } else {
            defaultSound
        }

        val subTextLabel = when (channelId) {
            CHANNEL_PRAYER -> if (isBn) "নামাজের সময় • আযান" else "Salah • Adhan"
            CHANNEL_HYDRATION -> if (isBn) "হাইড্রেশন" else "Hydration"
            CHANNEL_MOTIVATION -> if (isBn) "হিকমাহ" else "Hikmah"
            CHANNEL_SPIRITUAL -> if (isBn) "আযকার ও দ্বীন" else "Adhkar & Deen"
            else -> if (isBn) "রূহযেনা" else "Wellness"
        }
        val accentColor = when (channelId) {
            CHANNEL_PRAYER -> 0xFFCFA75E.toInt()
            CHANNEL_HYDRATION -> 0xFF38BDF8.toInt()
            CHANNEL_MOTIVATION -> 0xFF22D3EE.toInt()
            else -> 0xFF14B8A6.toInt()
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(accentColor)
            .setSubText(subTextLabel)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(title)
                    .bigText(body)
            )
            .setCategory(
                if (isPrayer) NotificationCompat.CATEGORY_ALARM
                else NotificationCompat.CATEGORY_REMINDER
            )
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        when {
            isPrayer -> {
                val stopAdhanPi = broadcastActionPendingIntent(
                    context = context,
                    requestCode = notificationId * 10 + 1,
                    action = NotificationActionReceiver.ACTION_DONE,
                    notificationId = notificationId,
                    reminderType = effectiveType,
                    isBn = isBn
                )
                builder.addAction(0, if (isBn) "আযান থামান" else "Stop Adhan", stopAdhanPi)
                builder.addAction(0, if (isBn) "অ্যাপে খুলুন" else "Open in App", openPendingIntent)
            }
            isWaterReminder -> {
                val addWaterPi = broadcastActionPendingIntent(
                    context = context,
                    requestCode = notificationId * 10 + 6,
                    action = NotificationActionReceiver.ACTION_WATER_250,
                    notificationId = notificationId,
                    reminderType = effectiveType,
                    isBn = isBn
                )
                val snoozePi = broadcastActionPendingIntent(
                    context = context,
                    requestCode = notificationId * 10 + 2,
                    action = NotificationActionReceiver.ACTION_SNOOZE_5,
                    notificationId = notificationId,
                    reminderType = effectiveType,
                    isBn = isBn
                )
                val mutePi = broadcastActionPendingIntent(
                    context = context,
                    requestCode = notificationId * 10 + 3,
                    action = NotificationActionReceiver.ACTION_SHOW_MUTE_OPTIONS,
                    notificationId = notificationId,
                    reminderType = effectiveType,
                    isBn = isBn
                )
                builder.addAction(0, if (isBn) "+২৫০ মি.লি." else "+250 ml", addWaterPi)
                builder.addAction(0, if (isBn) "৫ মি. পরে" else "Snooze 5m", snoozePi)
                builder.addAction(0, if (isBn) "মিউট" else "Mute", mutePi)
            }
            else -> {
                val donePi = broadcastActionPendingIntent(
                    context = context,
                    requestCode = notificationId * 10 + 1,
                    action = NotificationActionReceiver.ACTION_DONE,
                    notificationId = notificationId,
                    reminderType = effectiveType,
                    isBn = isBn
                )
                val snoozePi = broadcastActionPendingIntent(
                    context = context,
                    requestCode = notificationId * 10 + 2,
                    action = NotificationActionReceiver.ACTION_SNOOZE_5,
                    notificationId = notificationId,
                    reminderType = effectiveType,
                    isBn = isBn
                )
                val mutePi = broadcastActionPendingIntent(
                    context = context,
                    requestCode = notificationId * 10 + 3,
                    action = NotificationActionReceiver.ACTION_SHOW_MUTE_OPTIONS,
                    notificationId = notificationId,
                    reminderType = effectiveType,
                    isBn = isBn
                )
                builder.addAction(0, if (isBn) "সম্পন্ন" else "Done", donePi)
                builder.addAction(0, if (isBn) "৫ মি. পরে" else "Snooze 5m", snoozePi)
                builder.addAction(0, if (isBn) "মিউট" else "Mute", mutePi)
            }
        }

        if (!isPrayer) {
            builder.setSound(resolvedSoundUri)
        }

        if (!vibrationEnabled) {
            builder.setVibrate(longArrayOf(0L))
        } else {
            builder.setVibrate(
                if (isPrayer) longArrayOf(0, 260, 140, 260)
                else longArrayOf(0, 150, 90, 150)
            )
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }

        if (isPrayer && triggerAdhanAsync) {
            triggerAudibleAlert(
                context = context,
                soundUri = resolvedSoundUri,
                isPrayer = true,
                prayerTitle = title
            )
        }
    }

    /**
     * Native Material duration chooser notification (1h / 4h / 8h).
     */
    fun showMuteDurationChooserNotification(
        context: Context,
        notificationId: Int,
        reminderType: String,
        isBn: Boolean
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context, isBn = isBn)
        stopActiveAlertSound(context)

        val openMuteIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_mute_picker", true)
            putExtra("cancel_notification_id", notificationId)
        }
        val bodyPi = PendingIntent.getActivity(
            context,
            notificationId * 10 + 9,
            openMuteIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (isBn) "কত ঘণ্টার জন্য মিউট করবেন?" else "Mute alerts for how long?"
        val body = if (isBn) "নিচ থেকে সময় বেছে নিন অথবা আরও অপশনের জন্য ট্যাপ করুন।" else "Choose a mute duration below, or tap for more options."

        val pi1h = broadcastActionPendingIntent(context, notificationId * 10 + 4, NotificationActionReceiver.ACTION_MUTE_HOURS, notificationId, reminderType, isBn, 1)
        val pi4h = broadcastActionPendingIntent(context, notificationId * 10 + 5, NotificationActionReceiver.ACTION_MUTE_HOURS, notificationId, reminderType, isBn, 4)
        val pi8h = broadcastActionPendingIntent(context, notificationId * 10 + 6, NotificationActionReceiver.ACTION_MUTE_HOURS, notificationId, reminderType, isBn, 8)

        val builder = NotificationCompat.Builder(context, CHANNEL_STATUS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(0xFFCFA75E.toInt())
            .setSubText(if (isBn) "মিউট" else "Mute")
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setSilent(true)
            .setContentIntent(bodyPi)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(0, if (isBn) "১ ঘণ্টা" else "1 Hour", pi1h)
            .addAction(0, if (isBn) "৪ ঘণ্টা" else "4 Hours", pi4h)
            .addAction(0, if (isBn) "৮ ঘণ্টা" else "8 Hours", pi8h)

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        }
    }

    /**
     * Clean silent Material confirmation after logging water, snoozing, or muting.
     */
    fun showSilentConfirmation(
        context: Context,
        notificationId: Int,
        title: String,
        body: String,
        showUnmuteAction: Boolean = false,
        destination: String = "",
        isBn: Boolean = false
    ) {
        if (!hasNotificationPermission(context)) return
        createChannels(context, isBn = isBn)

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("cancel_notification_id", notificationId)
            if (destination == DEST_HYDRATION) {
                putExtra("open_hydration", true)
                putExtra("reminder_type", RuhZenaReminderWorker.TYPE_WATER)
            }
        }
        val openPi = PendingIntent.getActivity(
            context,
            notificationId * 10 + 8,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_STATUS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setColor(0xFF14B8A6.toInt())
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
            builder.addAction(0, if (isBn) "আনমিউট" else "Unmute", unmutePi)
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

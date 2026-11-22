package com.example.ruhzena.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.data.islamic.DailyPrayerSchedule
import com.example.ruhzena.data.islamic.PrayerCalcMethod
import com.example.ruhzena.data.islamic.PrayerCalculator
import com.example.ruhzena.data.local.RuhZenaDatabase
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.data.local.UserPreferencesRepository
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

class RuhZenaReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val type = inputData.getString(KEY_TYPE) ?: return Result.success()
        if (!RuhZenaNotificationHelper.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }
        val prefs = UserPreferencesRepository(applicationContext).preferencesFlow.first()

        // Respect user's timed Mute duration cleanly
        if (System.currentTimeMillis() < prefs.mutedUntilEpochMs) {
            if (type == TYPE_PRAYER_EXACT && prefs.prayerRemindersEnabled) {
                ReminderScheduler.scheduleNextExactPrayer(applicationContext, prefs)
            }
            return Result.success()
        }

        if (isWithinQuietHours(prefs)) {
            if (type == TYPE_PRAYER_EXACT && prefs.prayerRemindersEnabled) {
                ReminderScheduler.scheduleNextExactPrayer(applicationContext, prefs)
            }
            return Result.success()
        }

        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val waterTodayMl = runCatching {
            RuhZenaDatabase.getInstance(applicationContext).waterLogDao().getTotalMlForDateSnapshot(todayKey)
        }.getOrDefault(0)

        dispatchNotification(applicationContext, type, prefs, waterTodayMl)

        if (type == TYPE_PRAYER_EXACT && prefs.prayerRemindersEnabled) {
            ReminderScheduler.scheduleNextExactPrayer(applicationContext, prefs)
        }
        return Result.success()
    }

    private fun isWithinQuietHours(prefs: UserPreferences): Boolean {
        if (!prefs.quietHoursEnabled) return false
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        val start = prefs.quietStartHour
        val end = prefs.quietEndHour
        return if (start <= end) {
            hour in start until end
        } else {
            hour >= start || hour < end
        }
    }

    companion object {
        const val KEY_TYPE = "reminder_type"
        const val TYPE_WATER = "water"
        const val TYPE_ADHKAR = "adhkar"
        const val TYPE_WORKOUT = "workout"
        const val TYPE_BEDTIME = "bedtime"
        const val TYPE_LESSON = "lesson"
        const val TYPE_PRAYER = "prayer"
        const val TYPE_PRAYER_EXACT = "prayer_exact"
        const val TYPE_HOURLY_MOTIVATION = "hourly_motivation"

        fun isInRamadanDaylightFast(
            prefs: UserPreferences,
            schedule: DailyPrayerSchedule,
            now: Calendar
        ): Boolean {
            if (!prefs.ramadanModeEnabled) return false
            val nowMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
            return nowMinutes in schedule.fajrMinutes until schedule.maghribMinutes
        }

        fun dispatchNotification(
            context: Context,
            type: String,
            prefs: UserPreferences,
            waterTodayMl: Int,
            ignoreRamadanFastSkip: Boolean = false,
            forcePreview: Boolean = false
        ) {
            val isBn = prefs.language == AppLanguage.BANGLA
            val tz = runCatching { TimeZone.getTimeZone(prefs.locationTimeZoneId) }.getOrDefault(TimeZone.getDefault())
            val now = Calendar.getInstance(tz)
            val method = PrayerCalcMethod.fromId(prefs.prayerCalcMethod)
            val asrShadow = if (prefs.asrJuristicMethod == "HANAFI") 2.0 else 1.0
            val schedule = PrayerCalculator.calculateForDate(
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                method = method,
                calendar = now,
                timeZone = tz,
                asrShadowFactorOverride = asrShadow
            )
            val nextPrayer = PrayerCalculator.getNextPrayer(schedule, now)
            val hour = now.get(Calendar.HOUR_OF_DAY)

            when (type) {
                TYPE_WATER -> if (forcePreview || prefs.waterRemindersEnabled) {
                    if (!forcePreview && !ignoreRamadanFastSkip && isInRamadanDaylightFast(prefs, schedule, now)) {
                        return
                    }
                    val remaining = (prefs.hydrationGoalMl - waterTodayMl).coerceAtLeast(0)
                    val body = if (isBn) {
                        "আজ ${waterTodayMl}/${prefs.hydrationGoalMl} মি.লি. পান হয়েছে (বাকি ${remaining} মি.লি.)। নিচের 'পানি লিখুন' বাটনে সরাসরি পরিমাণ লিখুন অথবা ৫ মি. স্নুজ করুন।"
                    } else {
                        "Logged ${waterTodayMl}/${prefs.hydrationGoalMl} ml today ($remaining ml left). Tap 'Log ml' to enter your exact amount or Snooze 5m."
                    }
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_HYDRATION,
                        notificationId = 1001,
                        title = if (isBn) "পানি পানের রিমাইন্ডার" else "Hydration Check-In",
                        body = body,
                        reminderType = TYPE_WATER,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isWaterReminder = true,
                        isBn = isBn
                    )
                }

                TYPE_ADHKAR -> if (forcePreview || prefs.adhkarRemindersEnabled) {
                    val morning = hour < 13
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_SPIRITUAL,
                        notificationId = 1002,
                        title = if (isBn) (if (morning) "সকালের আযকার" else "সন্ধ্যার আযকার") else (if (morning) "Morning Adhkar" else "Evening Adhkar"),
                        body = if (isBn) "অন্তরের প্রশান্তির জন্য আজকের সুন্নাহ সম্মত যিকির পাঠ করুন।" else "Take 2 minutes for verified prophetic remembrances to anchor your day.",
                        reminderType = TYPE_ADHKAR,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isBn = isBn
                    )
                }

                TYPE_WORKOUT -> if (forcePreview || prefs.workoutRemindersEnabled) {
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_WELLNESS,
                        notificationId = 1003,
                        title = if (isBn) "ব্যায়াম ও শরীরচর্চা" else "Movement & Strength Session",
                        body = if (isBn) "আপনার ব্যক্তিগত হোম ওয়ার্কআউট শুরু করতে প্রস্তুত?" else "Ready for your personalized home movement routine?",
                        reminderType = TYPE_WORKOUT,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isBn = isBn
                    )
                }

                TYPE_BEDTIME -> if (forcePreview || prefs.bedtimeRemindersEnabled) {
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_WELLNESS,
                        notificationId = 1004,
                        title = if (isBn) "ঘুমানোর প্রস্তুতি" else "Wind-Down & Bedtime Sunnah",
                        body = if (isBn) "স্ক্রিন থেকে দূরে সরে ঘুমানোর পূর্বে সুন্নাহ দুআ পাঠ করুন।" else "Dim screens, recite Bedtime Adhkar, and prepare for restorative rest.",
                        reminderType = TYPE_BEDTIME,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isBn = isBn
                    )
                }

                TYPE_LESSON -> if (forcePreview || prefs.lessonRemindersEnabled) {
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_SPIRITUAL,
                        notificationId = 1005,
                        title = if (isBn) "আজকের প্রামাণিক শিক্ষা" else "Daily Islamic Reflection",
                        body = if (isBn) "রূহযেনায় আজকের কুরআন ও সহীহ হাদিসের সংক্ষিপ্ত শিক্ষা দেখুন।" else "Explore today's sourced Quranic & Hadith reflection in RuhZena.",
                        reminderType = TYPE_LESSON,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isBn = isBn
                    )
                }

                TYPE_PRAYER, TYPE_PRAYER_EXACT -> if (forcePreview || prefs.prayerRemindersEnabled) {
                    val pLabel = localizedPrayerName(nextPrayer.prayerKey, isBn)
                    val title = if (isBn) "$pLabel নামাজের সময় (${nextPrayer.timeFormatted})" else "$pLabel Prayer Alert (${nextPrayer.timeFormatted})"
                    val body = if (isBn) {
                        "${prefs.locationName} অনুযায়ী $pLabel শুরু হতে আর মাত্র ${nextPrayer.minutesRemaining} মিনিট বাকি। অজু ও প্রস্তুতি নিন।"
                    } else {
                        "$pLabel in ${prefs.locationName} is in ${nextPrayer.minutesRemaining} min at ${nextPrayer.timeFormatted}. Prepare with calm Wudu."
                    }
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_PRAYER,
                        notificationId = 1006,
                        title = title,
                        body = body,
                        reminderType = TYPE_PRAYER,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isBn = isBn
                    )
                }

                TYPE_HOURLY_MOTIVATION -> if (forcePreview || prefs.hourlyMotivationEnabled) {
                    val insight = MotivationKnowledgeCatalog.forHour(hour)
                    val title = if (isBn) {
                        "ঘণ্টাভিত্তিক হিকমাহ • ${insight.themeBn}"
                    } else {
                        "Hourly Hikmah • ${insight.themeEn}"
                    }
                    val body = if (isBn) {
                        "${insight.motivationBn}\n\n${insight.knowledgeBn} (${insight.reference})"
                    } else {
                        "${insight.motivationEn}\n\n${insight.knowledgeEn} (${insight.reference})"
                    }
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_MOTIVATION,
                        notificationId = 1007,
                        title = title,
                        body = body,
                        reminderType = TYPE_HOURLY_MOTIVATION,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isBn = isBn
                    )
                }
            }
        }

        private fun localizedPrayerName(key: String, isBn: Boolean): String = when (key) {
            "FAJR" -> if (isBn) "ফজর" else "Fajr"
            "DHUHR" -> if (isBn) "যোহর" else "Dhuhr"
            "ASR" -> if (isBn) "আসর" else "Asr"
            "MAGHRIB" -> if (isBn) "মাগরিব" else "Maghrib"
            "ISHA" -> if (isBn) "ইশা" else "Isha"
            else -> key
        }
    }
}

object ReminderScheduler {
    fun syncSchedules(context: Context, prefs: UserPreferences) {
        val wm = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
        if (!RuhZenaNotificationHelper.hasNotificationPermission(context)) {
            wm.cancelAllWorkByTag("ruhzena_reminder")
            return
        }

        // Remove legacy bogus 4h periodic prayer worker so ONLY exact prayer times notify
        wm.cancelUniqueWork("ruhzena_prayer")

        // Compute future initial delays so opening the app NEVER fires an immediate spam burst!
        val now = Calendar.getInstance()
        val minutesToNextHour = (60 - now.get(Calendar.MINUTE)).coerceAtLeast(20).toLong()
        val adhkarDelay = minutesUntilNextOf(now, listOf(6 to 30, 17 to 30), minDelayMinutes = 30L)
        val workoutDelay = minutesUntilNextOf(now, listOf(18 to 0), minDelayMinutes = 30L)
        val bedtimeDelay = minutesUntilNextOf(now, listOf(22 to 0), minDelayMinutes = 30L)
        val lessonDelay = minutesUntilNextOf(now, listOf(20 to 0), minDelayMinutes = 30L)

        scheduleOrCancel(wm, "ruhzena_water", RuhZenaReminderWorker.TYPE_WATER, 2L, initialDelayMinutes = 120L, enabled = prefs.waterRemindersEnabled)
        scheduleOrCancel(wm, "ruhzena_adhkar", RuhZenaReminderWorker.TYPE_ADHKAR, 12L, initialDelayMinutes = adhkarDelay, enabled = prefs.adhkarRemindersEnabled)
        scheduleOrCancel(wm, "ruhzena_workout", RuhZenaReminderWorker.TYPE_WORKOUT, 24L, initialDelayMinutes = workoutDelay, enabled = prefs.workoutRemindersEnabled)
        scheduleOrCancel(wm, "ruhzena_bedtime", RuhZenaReminderWorker.TYPE_BEDTIME, 24L, initialDelayMinutes = bedtimeDelay, enabled = prefs.bedtimeRemindersEnabled)
        scheduleOrCancel(wm, "ruhzena_lesson", RuhZenaReminderWorker.TYPE_LESSON, 24L, initialDelayMinutes = lessonDelay, enabled = prefs.lessonRemindersEnabled)
        scheduleOrCancel(wm, "ruhzena_hourly_motivation", RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION, 1L, initialDelayMinutes = minutesToNextHour, enabled = prefs.hourlyMotivationEnabled)

        if (prefs.prayerRemindersEnabled) {
            scheduleNextExactPrayer(context, prefs)
        } else {
            wm.cancelUniqueWork("ruhzena_next_prayer_exact")
        }
    }

    fun scheduleSnooze(context: Context, reminderType: String, delayMinutes: Long = 5L) {
        val wm = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
        val request = OneTimeWorkRequestBuilder<RuhZenaReminderWorker>()
            .addTag("ruhzena_reminder")
            .setInitialDelay(delayMinutes.coerceAtLeast(1L), TimeUnit.MINUTES)
            .setInputData(workDataOf(RuhZenaReminderWorker.KEY_TYPE to reminderType))
            .build()
        wm.enqueueUniqueWork("ruhzena_snooze_$reminderType", ExistingWorkPolicy.REPLACE, request)
    }

    fun scheduleNextExactPrayer(context: Context, prefs: UserPreferences) {
        val wm = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
        val tz = runCatching { TimeZone.getTimeZone(prefs.locationTimeZoneId) }.getOrDefault(TimeZone.getDefault())
        val now = Calendar.getInstance(tz)
        val method = PrayerCalcMethod.fromId(prefs.prayerCalcMethod)
        val asrShadow = if (prefs.asrJuristicMethod == "HANAFI") 2.0 else 1.0
        val schedule = PrayerCalculator.calculateForDate(
            latitude = prefs.latitude,
            longitude = prefs.longitude,
            method = method,
            calendar = now,
            timeZone = tz,
            asrShadowFactorOverride = asrShadow
        )
        val nextPrayer = PrayerCalculator.getNextPrayer(schedule, now)
        // Fire 10 min before next prayer (minimum 5 min delay to prevent instant launch spam)
        val delayMinutes = (nextPrayer.minutesRemaining - 10).coerceAtLeast(5).toLong()

        val request = OneTimeWorkRequestBuilder<RuhZenaReminderWorker>()
            .addTag("ruhzena_reminder")
            .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
            .setInputData(workDataOf(RuhZenaReminderWorker.KEY_TYPE to RuhZenaReminderWorker.TYPE_PRAYER_EXACT))
            .build()
        wm.enqueueUniqueWork("ruhzena_next_prayer_exact", ExistingWorkPolicy.REPLACE, request)
    }

    private fun minutesUntilNextOf(
        now: Calendar,
        targets: List<Pair<Int, Int>>,
        minDelayMinutes: Long
    ): Long {
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        var best = Long.MAX_VALUE
        for ((h, m) in targets) {
            val targetMin = h * 60 + m
            val diff = if (targetMin > nowMin + minDelayMinutes) {
                (targetMin - nowMin).toLong()
            } else {
                (24 * 60 - nowMin + targetMin).toLong()
            }
            if (diff < best) best = diff
        }
        return best.coerceAtLeast(minDelayMinutes)
    }

    private fun scheduleOrCancel(
        wm: WorkManager,
        uniqueName: String,
        type: String,
        repeatHours: Long,
        initialDelayMinutes: Long,
        enabled: Boolean
    ) {
        if (!enabled) {
            wm.cancelUniqueWork(uniqueName)
            return
        }
        val request = PeriodicWorkRequestBuilder<RuhZenaReminderWorker>(repeatHours, TimeUnit.HOURS)
            .addTag("ruhzena_reminder")
            .setInitialDelay(initialDelayMinutes.coerceAtLeast(15L), TimeUnit.MINUTES)
            .setInputData(workDataOf(RuhZenaReminderWorker.KEY_TYPE to type))
            .build()
        // KEEP prevents app relaunch from resetting the delay timer or firing immediately
        wm.enqueueUniquePeriodicWork(uniqueName, ExistingPeriodicWorkPolicy.KEEP, request)
    }
}

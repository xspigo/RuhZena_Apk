package com.example.ruhzena.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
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
        val isPrayer = type == TYPE_PRAYER_EXACT || type == TYPE_PRAYER

        if (System.currentTimeMillis() < prefs.mutedUntilEpochMs) {
            if (isPrayer && prefs.prayerRemindersEnabled) {
                ReminderScheduler.scheduleNextExactPrayer(applicationContext, prefs, minFutureOffsetMs = 70_000L)
            }
            return Result.success()
        }

        // Quiet hours never silence Salah Adhan
        if (!isPrayer && isWithinQuietHours(prefs)) {
            return Result.success()
        }

        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val waterTodayMl = runCatching {
            RuhZenaDatabase.getInstance(applicationContext).waterLogDao().getTotalMlForDateSnapshot(todayKey)
        }.getOrDefault(0)

        val isPeriodicBackup = inputData.getBoolean(KEY_IS_PERIODIC_BACKUP, false)
        if (type == TYPE_HOURLY_MOTIVATION && isPeriodicBackup) {
            if (!prefs.hourlyMotivationEnabled) return Result.success()
            val hourKey = "hikmah_${SimpleDateFormat("yyyy-MM-dd_HH", Locale.US).format(Date())}"
            if (ReminderScheduler.hasAlreadyFiredEvent(applicationContext, TYPE_HOURLY_MOTIVATION, hourKey) ||
                ReminderScheduler.isWithinCooldown(applicationContext, TYPE_HOURLY_MOTIVATION)
            ) {
                ReminderScheduler.scheduleNextHourlyHikmahAlarm(applicationContext)
                return Result.success()
            }
            ReminderScheduler.markEventFired(applicationContext, TYPE_HOURLY_MOTIVATION, hourKey)
            dispatchNotification(applicationContext, type, prefs, waterTodayMl)
            ReminderScheduler.scheduleNextHourlyHikmahAlarm(applicationContext)
            return Result.success()
        }

        if (type == TYPE_WATER && isPeriodicBackup) {
            if (!prefs.waterRemindersEnabled) return Result.success()
            val tz = runCatching { TimeZone.getTimeZone(prefs.locationTimeZoneId) }.getOrDefault(TimeZone.getDefault())
            val now = Calendar.getInstance(tz)
            val dueSlot = ClinicalHydrationRoutine.findRecentDueSlot(prefs.ramadanModeEnabled, now, windowMinutes = 65)
            if (dueSlot != null) {
                val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }
                val slotEventKey = "water_${dateFmt.format(now.time)}_${"%02d%02d".format(Locale.US, dueSlot.hour, dueSlot.minute)}"
                if (!ReminderScheduler.hasAlreadyFiredEvent(applicationContext, TYPE_WATER, slotEventKey) &&
                    !ReminderScheduler.isWithinCooldown(applicationContext, TYPE_WATER)
                ) {
                    ReminderScheduler.markEventFired(applicationContext, TYPE_WATER, slotEventKey)
                    dispatchNotification(applicationContext, TYPE_WATER, prefs, waterTodayMl)
                }
            }
            ReminderScheduler.scheduleNextWaterAlarm(applicationContext, prefs)
            return Result.success()
        }

        dispatchNotification(applicationContext, type, prefs, waterTodayMl)

        if (isPrayer && prefs.prayerRemindersEnabled) {
            ReminderScheduler.scheduleNextExactPrayer(applicationContext, prefs, minFutureOffsetMs = 70_000L)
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
        const val KEY_IS_PERIODIC_BACKUP = "is_periodic_backup"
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
            forcePreview: Boolean = false,
            exactPrayerKeyOverride: String? = null,
            exactPrayerTimeOverride: String? = null,
            triggerAdhanAsync: Boolean = true
        ): String {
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
                        return ""
                    }
                    // Gently pause once daily hydration goal is fully achieved (unless manually previewed)
                    if (!forcePreview && waterTodayMl >= prefs.hydrationGoalMl) {
                        return ""
                    }
                    val activeSlot = ClinicalHydrationRoutine.nearestSlotForNow(prefs.ramadanModeEnabled, now)
                    val remaining = (prefs.hydrationGoalMl - waterTodayMl).coerceAtLeast(0)
                    val suggestedMl = ClinicalHydrationRoutine.recommendedSipMl(activeSlot, prefs.hydrationGoalMl, remaining)
                    val title = if (isBn) {
                        "${activeSlot.titleBn} • ~${suggestedMl} মি.লি."
                    } else {
                        "${activeSlot.titleEn} • ~${suggestedMl} ml"
                    }
                    val body = if (isBn) {
                        "${activeSlot.tipBn} আজ ${waterTodayMl}/${prefs.hydrationGoalMl} মি.লি. পান হয়েছে (বাকি ${remaining} মি.লি.)।"
                    } else {
                        "${activeSlot.tipEn} Logged ${waterTodayMl}/${prefs.hydrationGoalMl} ml today ($remaining ml left)."
                    }
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_HYDRATION,
                        notificationId = 1001,
                        title = title,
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
                    val activeKey = exactPrayerKeyOverride ?: nextPrayer.prayerKey
                    val activeTime = exactPrayerTimeOverride ?: nextPrayer.timeFormatted
                    val pLabel = localizedPrayerName(activeKey, isBn)
                    val title = if (isBn) "$pLabel-এর আযান ($activeTime)" else "$pLabel Adhan • $activeTime"
                    val body = if (isBn) {
                        "${prefs.locationName} অনুযায়ী এখন $pLabel নামাজের ওয়াক্ত হয়েছে। আল্লাহু আকবার — নামাজের জন্য প্রস্তুত হোন।"
                    } else {
                        "It is now time for $pLabel prayer in ${prefs.locationName} ($activeTime). Hayya 'alas-Salah."
                    }
                    RuhZenaNotificationHelper.showNotification(
                        context = context,
                        channelId = RuhZenaNotificationHelper.CHANNEL_PRAYER,
                        notificationId = 1006,
                        title = title,
                        body = body,
                        reminderType = TYPE_PRAYER_EXACT,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isBn = isBn,
                        triggerAdhanAsync = triggerAdhanAsync
                    )
                    return title
                }

                TYPE_HOURLY_MOTIVATION -> if (forcePreview || prefs.hourlyMotivationEnabled) {
                    val insight = MotivationKnowledgeCatalog.forHour(hour)
                    val titleText = if (isBn) insight.titleBn else insight.titleEn
                    val quoteText = if (isBn) insight.bodyBn else insight.bodyEn
                    RuhZenaNotificationHelper.showHourlyHikmahNotification(
                        context = context,
                        notificationId = 1007,
                        quoteText = quoteText,
                        sourceText = insight.reference,
                        hikmahId = insight.id,
                        titleText = titleText,
                        toneUri = prefs.notificationToneUri,
                        vibrationEnabled = prefs.notificationVibrationEnabled,
                        isBn = isBn
                    )
                }
            }
            return ""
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
    private const val DEDUP_PREFS = "ruhzena_notif_dedup"

    private const val REQ_PRAYER = 7001
    private const val REQ_WATER = 7002
    private const val REQ_ADHKAR = 7003
    private const val REQ_WORKOUT = 7004
    private const val REQ_BEDTIME = 7005
    private const val REQ_LESSON = 7006
    private const val REQ_HOURLY = 7007

    fun syncSchedules(context: Context, prefs: UserPreferences) {
        val appCtx = context.applicationContext
        val wm = runCatching { WorkManager.getInstance(appCtx) }.getOrNull()

        // Always cancel legacy periodic/repeating WorkManager prayer & reminder jobs so there is
        // ZERO 10-15 minute duplicate spam — AlarmManager now owns exact-time delivery!
        wm?.cancelUniqueWork("ruhzena_prayer")
        wm?.cancelUniqueWork("ruhzena_next_prayer_exact")
        wm?.cancelUniqueWork("ruhzena_water")
        wm?.cancelUniqueWork("ruhzena_adhkar")
        wm?.cancelUniqueWork("ruhzena_workout")
        wm?.cancelUniqueWork("ruhzena_bedtime")
        wm?.cancelUniqueWork("ruhzena_lesson")
        wm?.cancelUniqueWork("ruhzena_hourly_motivation")

        if (!RuhZenaNotificationHelper.hasNotificationPermission(appCtx)) {
            cancelAllExactAlarms(appCtx)
            return
        }

        if (prefs.prayerRemindersEnabled) {
            scheduleNextExactPrayer(appCtx, prefs, minFutureOffsetMs = 20_000L)
        } else {
            cancelExactAlarm(appCtx, REQ_PRAYER, RuhZenaReminderWorker.TYPE_PRAYER_EXACT)
        }

        if (prefs.waterRemindersEnabled) {
            scheduleNextWaterAlarm(appCtx, prefs)
            // Dual-layer OS-safe backup: ensures all 8 clinical hydration routine checkpoints deliver
            // even on aggressive OEM battery savers, while strict slot-key dedup prevents double alerts.
            val waterBackupReq = PeriodicWorkRequestBuilder<RuhZenaReminderWorker>(60, TimeUnit.MINUTES)
                .setInitialDelay(25, TimeUnit.MINUTES)
                .setInputData(
                    workDataOf(
                        RuhZenaReminderWorker.KEY_TYPE to RuhZenaReminderWorker.TYPE_WATER,
                        RuhZenaReminderWorker.KEY_IS_PERIODIC_BACKUP to true
                    )
                )
                .build()
            wm?.enqueueUniquePeriodicWork(
                "ruhzena_water_routine_backup",
                ExistingPeriodicWorkPolicy.KEEP,
                waterBackupReq
            )
        } else {
            cancelExactAlarm(appCtx, REQ_WATER, RuhZenaReminderWorker.TYPE_WATER)
            wm?.cancelUniqueWork("ruhzena_water_routine_backup")
        }

        if (prefs.adhkarRemindersEnabled) {
            scheduleNextDailyAlarm(appCtx, RuhZenaReminderWorker.TYPE_ADHKAR, listOf(6 to 30, 17 to 30), minDelayMinutes = 10L)
        } else {
            cancelExactAlarm(appCtx, REQ_ADHKAR, RuhZenaReminderWorker.TYPE_ADHKAR)
        }

        if (prefs.workoutRemindersEnabled) {
            scheduleNextDailyAlarm(appCtx, RuhZenaReminderWorker.TYPE_WORKOUT, listOf(18 to 0), minDelayMinutes = 10L)
        } else {
            cancelExactAlarm(appCtx, REQ_WORKOUT, RuhZenaReminderWorker.TYPE_WORKOUT)
        }

        if (prefs.bedtimeRemindersEnabled) {
            scheduleNextDailyAlarm(appCtx, RuhZenaReminderWorker.TYPE_BEDTIME, listOf(22 to 0), minDelayMinutes = 10L)
        } else {
            cancelExactAlarm(appCtx, REQ_BEDTIME, RuhZenaReminderWorker.TYPE_BEDTIME)
        }

        if (prefs.lessonRemindersEnabled) {
            scheduleNextDailyAlarm(appCtx, RuhZenaReminderWorker.TYPE_LESSON, listOf(20 to 0), minDelayMinutes = 10L)
        } else {
            cancelExactAlarm(appCtx, REQ_LESSON, RuhZenaReminderWorker.TYPE_LESSON)
        }

        if (prefs.hourlyMotivationEnabled) {
            scheduleNextHourlyHikmahAlarm(appCtx)
            // Reliable OS-safe backup: guarantees Hourly Hikmah delivers even on aggressive OEM battery savers
            // while sharing strict hour-key deduplication so it NEVER double-fires!
            val hourlyBackupReq = PeriodicWorkRequestBuilder<RuhZenaReminderWorker>(1, TimeUnit.HOURS)
                .setInitialDelay(15, TimeUnit.MINUTES)
                .setInputData(
                    workDataOf(
                        RuhZenaReminderWorker.KEY_TYPE to RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION,
                        RuhZenaReminderWorker.KEY_IS_PERIODIC_BACKUP to true
                    )
                )
                .build()
            wm?.enqueueUniquePeriodicWork(
                "ruhzena_hourly_motivation_backup",
                ExistingPeriodicWorkPolicy.KEEP,
                hourlyBackupReq
            )
        } else {
            cancelExactAlarm(appCtx, REQ_HOURLY, RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION)
            wm?.cancelUniqueWork("ruhzena_hourly_motivation_backup")
        }
    }

    fun scheduleSnooze(context: Context, reminderType: String, delayMinutes: Long = 5L) {
        val wm = runCatching { WorkManager.getInstance(context) }.getOrNull() ?: return
        val request = OneTimeWorkRequestBuilder<RuhZenaReminderWorker>()
            .addTag("ruhzena_reminder_snooze")
            .setInitialDelay(delayMinutes.coerceAtLeast(1L), TimeUnit.MINUTES)
            .setInputData(workDataOf(RuhZenaReminderWorker.KEY_TYPE to reminderType))
            .build()
        wm.enqueueUniqueWork("ruhzena_snooze_$reminderType", ExistingWorkPolicy.REPLACE, request)
    }

    /**
     * Schedules the next Salah Adhan at its EXACT calculated minute (never 10–15 min early,
     * never repeating in a 5-min loop). Checks all 5 prayers today, and if all have passed,
     * calculates tomorrow's exact Fajr timestamp.
     */
    fun scheduleNextExactPrayer(
        context: Context,
        prefs: UserPreferences,
        minFutureOffsetMs: Long = 20_000L
    ) {
        val appCtx = context.applicationContext
        val tz = runCatching { TimeZone.getTimeZone(prefs.locationTimeZoneId) }.getOrDefault(TimeZone.getDefault())
        val nowMs = System.currentTimeMillis()
        val thresholdMs = nowMs + minFutureOffsetMs
        val method = PrayerCalcMethod.fromId(prefs.prayerCalcMethod)
        val asrShadow = if (prefs.asrJuristicMethod == "HANAFI") 2.0 else 1.0

        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }

        // Check today (offset 0) and tomorrow (offset 1) to find the exact next Adhan > thresholdMs
        for (dayOffset in 0..1) {
            val dayCal = Calendar.getInstance(tz).apply {
                timeInMillis = nowMs
                add(Calendar.DAY_OF_YEAR, dayOffset)
            }
            val schedule = PrayerCalculator.calculateForDate(
                latitude = prefs.latitude,
                longitude = prefs.longitude,
                method = method,
                calendar = dayCal,
                timeZone = tz,
                asrShadowFactorOverride = asrShadow
            )
            val dateKey = dayFmt.format(dayCal.time)
            val slots = listOf(
                "FAJR" to schedule.fajrMinutes,
                "DHUHR" to schedule.dhuhrMinutes,
                "ASR" to schedule.asrMinutes,
                "MAGHRIB" to schedule.maghribMinutes,
                "ISHA" to schedule.ishaMinutes
            )
            for ((prayerKey, totalMinutes) in slots) {
                val eventKey = "${dateKey}_$prayerKey"
                if (hasAlreadyFiredEvent(appCtx, RuhZenaReminderWorker.TYPE_PRAYER_EXACT, eventKey)) {
                    continue
                }
                val triggerCal = Calendar.getInstance(tz).apply {
                    timeInMillis = dayCal.timeInMillis
                    set(Calendar.HOUR_OF_DAY, (totalMinutes / 60).coerceIn(0, 23))
                    set(Calendar.MINUTE, (totalMinutes % 60).coerceIn(0, 59))
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val triggerMs = triggerCal.timeInMillis
                if (triggerMs > thresholdMs) {
                    val formattedTime = PrayerCalculator.formatMinutes(totalMinutes)
                    scheduleAlarm(
                        context = appCtx,
                        requestCode = REQ_PRAYER,
                        triggerAtMillis = triggerMs,
                        type = RuhZenaReminderWorker.TYPE_PRAYER_EXACT,
                        eventKey = eventKey,
                        prayerKey = prayerKey,
                        prayerTime = formattedTime
                    )
                    return
                }
            }
        }
    }

    fun scheduleNextWaterAlarm(context: Context, prefs: UserPreferences) {
        val appCtx = context.applicationContext
        val tz = runCatching { TimeZone.getTimeZone(prefs.locationTimeZoneId) }.getOrDefault(TimeZone.getDefault())
        val nowMs = System.currentTimeMillis()
        val thresholdMs = nowMs + 90_000L
        val slots = ClinicalHydrationRoutine.slotsForMode(prefs.ramadanModeEnabled)
        val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = tz }

        var bestTriggerMs = Long.MAX_VALUE
        var bestEventKey = ""

        for (dayOffset in 0..1) {
            for (slot in slots) {
                val cal = Calendar.getInstance(tz).apply {
                    timeInMillis = nowMs
                    add(Calendar.DAY_OF_YEAR, dayOffset)
                    set(Calendar.HOUR_OF_DAY, slot.hour)
                    set(Calendar.MINUTE, slot.minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                val triggerMs = cal.timeInMillis
                if (triggerMs <= thresholdMs) continue
                val key = "water_${dateFmt.format(cal.time)}_${"%02d%02d".format(Locale.US, slot.hour, slot.minute)}"
                if (hasAlreadyFiredEvent(appCtx, RuhZenaReminderWorker.TYPE_WATER, key)) continue
                if (triggerMs < bestTriggerMs) {
                    bestTriggerMs = triggerMs
                    bestEventKey = key
                }
            }
        }
        if (bestTriggerMs == Long.MAX_VALUE) return

        scheduleAlarm(
            context = appCtx,
            requestCode = REQ_WATER,
            triggerAtMillis = bestTriggerMs,
            type = RuhZenaReminderWorker.TYPE_WATER,
            eventKey = bestEventKey
        )
    }

    fun scheduleNextHourlyHikmahAlarm(context: Context) {
        val cal = Calendar.getInstance().apply {
            add(Calendar.HOUR_OF_DAY, 1)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Only skip to the following hour if the upcoming :00 is less than 2 minutes away
        if (cal.timeInMillis - System.currentTimeMillis() < 2 * 60_000L) {
            cal.add(Calendar.HOUR_OF_DAY, 1)
        }
        val keyFmt = SimpleDateFormat("yyyy-MM-dd_HH", Locale.US)
        scheduleAlarm(
            context = context.applicationContext,
            requestCode = REQ_HOURLY,
            triggerAtMillis = cal.timeInMillis,
            type = RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION,
            eventKey = "hikmah_${keyFmt.format(cal.time)}"
        )
    }

    fun scheduleNextDailyAlarm(
        context: Context,
        type: String,
        targets: List<Pair<Int, Int>>,
        minDelayMinutes: Long = 10L
    ) {
        val nowMs = System.currentTimeMillis()
        val thresholdMs = nowMs + minDelayMinutes * 60_000L
        var bestMs = Long.MAX_VALUE
        for (dayOffset in 0..1) {
            for ((hour, minute) in targets) {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = nowMs
                    add(Calendar.DAY_OF_YEAR, dayOffset)
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                if (cal.timeInMillis > thresholdMs && cal.timeInMillis < bestMs) {
                    bestMs = cal.timeInMillis
                }
            }
        }
        if (bestMs == Long.MAX_VALUE) return
        val reqCode = when (type) {
            RuhZenaReminderWorker.TYPE_ADHKAR -> REQ_ADHKAR
            RuhZenaReminderWorker.TYPE_WORKOUT -> REQ_WORKOUT
            RuhZenaReminderWorker.TYPE_BEDTIME -> REQ_BEDTIME
            RuhZenaReminderWorker.TYPE_LESSON -> REQ_LESSON
            else -> REQ_ADHKAR
        }
        val keyFmt = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US)
        scheduleAlarm(
            context = context.applicationContext,
            requestCode = reqCode,
            triggerAtMillis = bestMs,
            type = type,
            eventKey = "${type}_${keyFmt.format(Date(bestMs))}"
        )
    }

    private fun scheduleAlarm(
        context: Context,
        requestCode: Int,
        triggerAtMillis: Long,
        type: String,
        eventKey: String,
        prayerKey: String = "",
        prayerTime: String = ""
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RuhZenaExactAlarmReceiver::class.java).apply {
            action = RuhZenaExactAlarmReceiver.ACTION_EXACT_REMINDER
            putExtra(RuhZenaExactAlarmReceiver.EXTRA_REMINDER_TYPE, type)
            putExtra(RuhZenaExactAlarmReceiver.EXTRA_EVENT_KEY, eventKey)
            if (prayerKey.isNotBlank()) putExtra(RuhZenaExactAlarmReceiver.EXTRA_PRAYER_KEY, prayerKey)
            if (prayerTime.isNotBlank()) putExtra(RuhZenaExactAlarmReceiver.EXTRA_PRAYER_TIME, prayerTime)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            val isPrayerAlarm = type == RuhZenaReminderWorker.TYPE_PRAYER_EXACT ||
                type == RuhZenaReminderWorker.TYPE_PRAYER
            val canExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (isPrayerAlarm && canExact) {
                val showIntent = Intent(context, com.example.MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    putExtra("reminder_type", RuhZenaReminderWorker.TYPE_PRAYER_EXACT)
                }
                val showPi = PendingIntent.getActivity(
                    context,
                    requestCode + 500,
                    showIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                alarmManager.setAlarmClock(AlarmManager.AlarmClockInfo(triggerAtMillis, showPi), pi)
            } else if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }
    }

    private fun cancelExactAlarm(context: Context, requestCode: Int, type: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, RuhZenaExactAlarmReceiver::class.java).apply {
            action = RuhZenaExactAlarmReceiver.ACTION_EXACT_REMINDER
            putExtra(RuhZenaExactAlarmReceiver.EXTRA_REMINDER_TYPE, type)
        }
        val pi = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pi != null) {
            alarmManager.cancel(pi)
            pi.cancel()
        }
    }

    private fun cancelAllExactAlarms(context: Context) {
        cancelExactAlarm(context, REQ_PRAYER, RuhZenaReminderWorker.TYPE_PRAYER_EXACT)
        cancelExactAlarm(context, REQ_WATER, RuhZenaReminderWorker.TYPE_WATER)
        cancelExactAlarm(context, REQ_ADHKAR, RuhZenaReminderWorker.TYPE_ADHKAR)
        cancelExactAlarm(context, REQ_WORKOUT, RuhZenaReminderWorker.TYPE_WORKOUT)
        cancelExactAlarm(context, REQ_BEDTIME, RuhZenaReminderWorker.TYPE_BEDTIME)
        cancelExactAlarm(context, REQ_LESSON, RuhZenaReminderWorker.TYPE_LESSON)
        cancelExactAlarm(context, REQ_HOURLY, RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION)
    }

    fun hasAlreadyFiredEvent(context: Context, type: String, eventKey: String): Boolean {
        if (eventKey.isBlank()) return false
        val prefs = context.getSharedPreferences(DEDUP_PREFS, Context.MODE_PRIVATE)
        return prefs.getString("last_event_$type", "") == eventKey
    }

    fun isWithinCooldown(context: Context, type: String): Boolean {
        val prefs = context.getSharedPreferences(DEDUP_PREFS, Context.MODE_PRIVATE)
        val lastMs = prefs.getLong("last_ts_$type", 0L)
        val cooldownMs = when (type) {
            RuhZenaReminderWorker.TYPE_PRAYER_EXACT, RuhZenaReminderWorker.TYPE_PRAYER -> 30 * 60_000L
            RuhZenaReminderWorker.TYPE_HOURLY_MOTIVATION -> 50 * 60_000L
            RuhZenaReminderWorker.TYPE_WATER -> 70 * 60_000L
            else -> 60 * 60_000L
        }
        return (System.currentTimeMillis() - lastMs) < cooldownMs
    }

    fun markEventFired(context: Context, type: String, eventKey: String) {
        val prefs = context.getSharedPreferences(DEDUP_PREFS, Context.MODE_PRIVATE)
        prefs.edit()
            .putLong("last_ts_$type", System.currentTimeMillis())
            .apply {
                if (eventKey.isNotBlank()) putString("last_event_$type", eventKey)
            }
            .apply()
    }
}

data class HydrationRoutineSlot(
    val hour: Int,
    val minute: Int,
    val shareFraction: Double,
    val titleEn: String,
    val titleBn: String,
    val tipEn: String,
    val tipBn: String
)

/**
 * Evidence-based Clinical / Sports-Dietitian Daily Hydration Routine.
 * Spaces fluid intake evenly across 8 physiological checkpoints (every ~2h from morning wake-up
 * to a light pre-sleep sip) to maximize absorption without kidney overload or nighttime sleep disruption.
 * Automatically adapts to a 6-slot Iftar-to-Suhoor rehydration schedule when Ramadan Mode is active.
 */
object ClinicalHydrationRoutine {
    val standardSlots: List<HydrationRoutineSlot> = listOf(
        HydrationRoutineSlot(
            hour = 7, minute = 30, shareFraction = 0.14,
            titleEn = "Morning Rehydration",
            titleBn = "সকালের প্রথম পানি পান",
            tipEn = "Restore overnight fluid loss gently after waking to activate metabolism and mental clarity.",
            tipBn = "ঘুম থেকে ওঠার পর রাতের পানিশূন্যতা দূর করতে ধীরে ধীরে ১ গ্লাস পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 9, minute = 30, shareFraction = 0.12,
            titleEn = "Mid-Morning Focus",
            titleBn = "মধ্য-সকালের হাইড্রেশন",
            tipEn = "Steady mid-morning hydration prevents mild dehydration headaches and sustains focus.",
            tipBn = "কাজের মনোযোগ ধরে রাখতে ও ক্লান্তি এড়াতে এখন ১ গ্লাস পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 11, minute = 30, shareFraction = 0.13,
            titleEn = "Pre-Lunch Hydration",
            titleBn = "দুপুরের খাবারের আগে পানি",
            tipEn = "Drinking 20–30 minutes before lunch supports digestion and healthy appetite control.",
            tipBn = "দুপুরের খাবারের ২০–৩০ মিনিট আগে পানি পান হজমশক্তি ও পরিমিত আহারে সাহায্য করে।"
        ),
        HydrationRoutineSlot(
            hour = 14, minute = 0, shareFraction = 0.14,
            titleEn = "Afternoon Energy Boost",
            titleBn = "দুপুর পরবর্তী সতেজতা",
            tipEn = "Beat the post-lunch fatigue dip naturally with steady water instead of extra sugar or caffeine.",
            tipBn = "দুপুরের ক্লান্তি কাটাতে এবং শরীর সতেজ রাখতে এখন পরিমিত পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 16, minute = 0, shareFraction = 0.14,
            titleEn = "Mid-Afternoon / Pre-Activity",
            titleBn = "বিকেলের হাইড্রেশন",
            tipEn = "Prime muscles, joints, and circulation ahead of evening movement or exercise.",
            tipBn = "বিকেলের কাজ বা শরীরচর্চার আগে পেশি ও রক্তসঞ্চালন সতেজ রাখতে পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 18, minute = 0, shareFraction = 0.13,
            titleEn = "Early Evening Replenishment",
            titleBn = "সন্ধ্যার পানিশূন্যতা পূরণ",
            tipEn = "Replenish daytime fluid loss smoothly as you transition into your evening routine.",
            tipBn = "সারাদিনের ঘাটতি পূরণ করতে সন্ধ্যায় ধীরে ধীরে বসে ৩ চুমুকে পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 20, minute = 0, shareFraction = 0.12,
            titleEn = "Post-Dinner Balance",
            titleBn = "রাতের খাবারের পর হাইড্রেশন",
            tipEn = "Support evening digestion and stay comfortably on track toward your daily goal.",
            tipBn = "রাতের খাবারের পর হজম ও দৈনিক লক্ষ্য পূরণে এখন ১ গ্লাস পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 21, minute = 30, shareFraction = 0.08,
            titleEn = "Light Pre-Sleep Sip",
            titleBn = "ঘুমের আগে হালকা পানি",
            tipEn = "Take a small glass 1–2 hours before sleep to stay hydrated without interrupting deep rest.",
            tipBn = "গভীর ঘুম যেন ব্যাহত না হয়, তাই ঘুমের ১–২ ঘণ্টা আগে অল্প পরিমাণ পানি পান করুন।"
        )
    )

    val ramadanSlots: List<HydrationRoutineSlot> = listOf(
        HydrationRoutineSlot(
            hour = 18, minute = 30, shareFraction = 0.18,
            titleEn = "Iftar Rehydration",
            titleBn = "ইফতারের পর পানি পান",
            tipEn = "Rehydrate gradually with slow sips after breaking your fast to protect digestion.",
            tipBn = "ইফতারের পর একসাথে বেশি না খেয়ে ধীরে ধীরে পানি পান করে পানিশূন্যতা পূরণ করুন।"
        ),
        HydrationRoutineSlot(
            hour = 20, minute = 0, shareFraction = 0.16,
            titleEn = "Post-Maghrib Balance",
            titleBn = "মাগরিবের পর হাইড্রেশন",
            tipEn = "Continue steady fluid replenishment before Isha and Taraweeh prayers.",
            tipBn = "ইশা ও তারাবিহর আগে শরীরের পানির ভারসাম্য বজায় রাখতে পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 21, minute = 30, shareFraction = 0.18,
            titleEn = "Post-Taraweeh Replenishment",
            titleBn = "তারাবিহ পরবর্তী পানি পান",
            tipEn = "Restore fluids lost during evening prayers so your body recovers smoothly overnight.",
            tipBn = "ইশা ও তারাবিহ নামাজের পর শরীরের সতেজতা ফিরিয়ে আনতে পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 23, minute = 0, shareFraction = 0.14,
            titleEn = "Night Hydration Check",
            titleBn = "রাতের হাইড্রেশন চেক",
            tipEn = "A measured glass before resting helps prevent early-morning dehydration.",
            tipBn = "ঘুমানোর আগে পরিমিত পানি পান করুন যাতে সেহরির আগে শরীর পানিশূন্য না হয়।"
        ),
        HydrationRoutineSlot(
            hour = 3, minute = 30, shareFraction = 0.18,
            titleEn = "Suhoor Rehydration",
            titleBn = "সেহরির হাইড্রেশন",
            tipEn = "Begin Suhoor with steady water intake to hydrate cells ahead of the daytime fast.",
            tipBn = "সারাদিনের রোজার প্রস্তুতিতে সেহরির শুরুতেই ধীরে ধীরে পর্যাপ্ত পানি পান করুন।"
        ),
        HydrationRoutineSlot(
            hour = 4, minute = 15, shareFraction = 0.16,
            titleEn = "Final Pre-Fajr Hydration",
            titleBn = "ফজরের আগে শেষ পানি পান",
            tipEn = "Finish your Suhoor hydration calmly before Fajr enters.",
            tipBn = "ফজরের ওয়াক্ত শুরু হওয়ার আগে আপনার সেহরির শেষ গ্লাস পানি শান্তভাবে পান করুন।"
        )
    )

    fun slotsForMode(ramadanMode: Boolean): List<HydrationRoutineSlot> =
        if (ramadanMode) ramadanSlots else standardSlots

    fun nearestSlotForNow(ramadanMode: Boolean, now: Calendar): HydrationRoutineSlot {
        val slots = slotsForMode(ramadanMode)
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        return slots.minByOrNull { slot ->
            val diff = kotlin.math.abs((slot.hour * 60 + slot.minute) - nowMin)
            minOf(diff, 1440 - diff)
        } ?: slots.first()
    }

    fun findRecentDueSlot(
        ramadanMode: Boolean,
        now: Calendar,
        windowMinutes: Int = 65
    ): HydrationRoutineSlot? {
        val slots = slotsForMode(ramadanMode)
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        return slots.firstOrNull { slot ->
            val slotMin = slot.hour * 60 + slot.minute
            val elapsed = nowMin - slotMin
            elapsed in 0..windowMinutes
        }
    }

    fun recommendedSipMl(slot: HydrationRoutineSlot, dailyGoalMl: Int, remainingMl: Int): Int {
        val raw = (dailyGoalMl * slot.shareFraction).toInt()
        val rounded = ((raw + 25) / 50) * 50
        val clamped = rounded.coerceIn(150, 400)
        return if (remainingMl > 0) minOf(clamped, remainingMl.coerceAtLeast(150)) else clamped
    }
}

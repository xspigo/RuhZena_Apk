package com.example.ruhzena.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.core.i18n.LocalStrings
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.core.ui.GoldSourceTag
import com.example.ruhzena.core.ui.SectionHeader
import com.example.ruhzena.core.ui.StatusPillBadge
import com.example.ruhzena.data.islamic.DailyPrayerSchedule
import com.example.ruhzena.data.islamic.HijriCalendarHelper
import com.example.ruhzena.data.islamic.IslamicContentData
import com.example.ruhzena.data.islamic.NextPrayerInfo
import com.example.ruhzena.data.islamic.PrayerCalculator
import com.example.ruhzena.data.islamic.SurahCatalog
import com.example.ruhzena.data.local.HabitCheckEntity
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.data.local.WaterLogEntity
import com.example.ruhzena.data.local.WorkoutLogEntity
import com.example.ruhzena.notifications.MotivationKnowledgeCatalog
import com.example.ruhzena.ui.components.HomeDigitalAnalyticsCard
import com.example.ruhzena.ui.components.HomeHourlyHikmahCard
import com.example.ruhzena.ui.components.TutorialTargetKeys
import com.example.ruhzena.ui.components.tutorialTarget
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalRuhZenaPalette
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun HomeDashboardScreen(
    prefs: UserPreferences,
    isOnline: Boolean,
    nextPrayer: NextPrayerInfo,
    prayerSchedule: DailyPrayerSchedule,
    waterMlToday: Int,
    workoutsTodayCount: Int,
    habitsDoneCount: Int,
    totalHabitsCount: Int,
    caloriesToday: Int,
    mealsTodayCount: Int,
    weeklyWaterLogs: List<WaterLogEntity> = emptyList(),
    habitChecks30Days: List<HabitCheckEntity> = emptyList(),
    recentWorkouts: List<WorkoutLogEntity> = emptyList(),
    onOpenSettings: () -> Unit,
    onOpenSearch: () -> Unit = {},
    onOpenMotivationWindow: () -> Unit,
    onDismissMotivationBanner: () -> Unit = {},
    speakingItemId: String? = null,
    onSpeakArabic: (itemId: String, arabicText: String, fallbackSpeech: String) -> Unit = { _, _, _ -> },
    onSpeakLocalized: (itemId: String, text: String) -> Unit = { _, _ -> },
    onQuickAction: (HomeQuickDestination) -> Unit
) {
    val strings = LocalStrings.current
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val context = LocalContext.current

    val prayerDisplayName = when (nextPrayer.prayerKey) {
        "FAJR" -> strings.fajr
        "DHUHR" -> strings.dhuhr
        "ASR" -> strings.asr
        "MAGHRIB" -> strings.maghrib
        else -> strings.isha
    }
    val remH = nextPrayer.minutesRemaining / 60
    val remM = nextPrayer.minutesRemaining % 60
    val countdownStr = if (remH > 0) "${remH}h ${remM}m" else "${remM}m"

    val lastSurah = remember(prefs.lastReadSurah) { SurahCatalog.getMeta(prefs.lastReadSurah) }
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val dailyLesson = remember(dayOfYear) { IslamicContentData.lessonsList[dayOfYear % IslamicContentData.lessonsList.size] }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_list"),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Futuristic Header
        item(key = "home_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ruhzena_emblem),
                        contentDescription = strings.appName,
                        modifier = Modifier.size(34.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (prefs.userName.isNotBlank()) "${strings.salamGreeting}, ${prefs.userName}" else strings.salamGreeting,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = strings.appName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .tutorialTarget(TutorialTargetKeys.BTN_SEARCH)
                            .testTag("global_search_button")
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = palette.textPrimary)
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .tutorialTarget(TutorialTargetKeys.BTN_SETTINGS)
                            .testTag("home_settings_button")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = strings.settingsTitle, tint = palette.textPrimary)
                    }
                }
            }
        }

        // Live Day of Week, Date, Hijri Date & Live Clock Time Card (supports weekly Amal tracking!)
        item(key = "home_live_date_clock") {
            LiveDateDayTimeBanner(isBn = isBn, prefs = prefs)
        }

        // Next Prayer Hero Glass Card with Bespoke Sanctuary Artwork & Inline 5-Prayer Strip
        item(key = "home_next_prayer_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .border(
                        width = 1.15.dp,
                        brush = Brush.verticalGradient(listOf(palette.borderAccent, palette.gold.copy(alpha = 0.45f))),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .clickable { onQuickAction(HomeQuickDestination.PRAYER_QIBLA) }
                    .tutorialTarget(TutorialTargetKeys.CARD_NEXT_PRAYER)
                    .testTag("home_next_prayer_card")
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_sanctuary_hero_bg),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(if (palette.isLight) 0.22f else 0.50f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (palette.isLight) {
                                    listOf(
                                        palette.cardElevatedBg.copy(alpha = 0.80f),
                                        palette.surfaceBg.copy(alpha = 0.94f)
                                    )
                                } else {
                                    listOf(
                                        palette.voidBg.copy(alpha = 0.48f),
                                        palette.voidBg.copy(alpha = 0.86f)
                                    )
                                }
                            )
                        )
                )
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.nextPrayerLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentSoft,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = prayerDisplayName,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = nextPrayer.timeFormatted,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = palette.gold
                                )
                            }
                            Text(
                                text = "${prefs.locationName} • ${strings.prayerInPrefix} $countdownStr",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            palette.accentPrimary.copy(alpha = 0.28f),
                                            palette.accentContainer
                                        )
                                    ),
                                    CircleShape
                                )
                                .border(1.dp, palette.borderAccent, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Explore, contentDescription = strings.qiblaAction, tint = palette.gold, modifier = Modifier.size(22.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    val slots = remember(prayerSchedule, strings) {
                        listOf(
                            Triple("FAJR", strings.fajr, prayerSchedule.fajrMinutes),
                            Triple("DHUHR", strings.dhuhr, prayerSchedule.dhuhrMinutes),
                            Triple("ASR", strings.asr, prayerSchedule.asrMinutes),
                            Triple("MAGHRIB", strings.maghrib, prayerSchedule.maghribMinutes),
                            Triple("ISHA", strings.isha, prayerSchedule.ishaMinutes)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        slots.forEach { (key, label, mins) ->
                            val active = nextPrayer.prayerKey == key
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (active) palette.accentContainer.copy(alpha = 0.92f) else palette.blockBg.copy(alpha = 0.78f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        if (active) 1.dp else 0.7.dp,
                                        if (active) palette.gold else palette.borderNeutral.copy(alpha = 0.45f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .padding(vertical = 6.dp, horizontal = 3.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) palette.accentSoft else palette.textMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = PrayerCalculator.formatMinutes(mins).substringBefore(" "),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (active) palette.gold else palette.textPrimary,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Rhythm Telemetry (2x2 Bento)
        item(key = "home_daily_overview") {
            SectionHeader(title = strings.dailyOverviewTitle)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val waterPct = (waterMlToday.toFloat() / prefs.hydrationGoalMl.coerceAtLeast(1)).coerceIn(0f, 1f)
                MetricGlassTile(
                    title = strings.hydrationLabel,
                    value = "$waterMlToday ml",
                    subtitle = "/ ${prefs.hydrationGoalMl} ml",
                    progress = waterPct,
                    icon = Icons.Default.WaterDrop,
                    accentColor = palette.sky,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_metric_water"),
                    onClick = { onQuickAction(HomeQuickDestination.HYDRATION) }
                )
                MetricGlassTile(
                    title = strings.habitsLabel,
                    value = "$habitsDoneCount / $totalHabitsCount",
                    subtitle = if (isBn) "আজকের লক্ষ্য" else "Today",
                    progress = if (totalHabitsCount > 0) habitsDoneCount.toFloat() / totalHabitsCount else 0f,
                    icon = Icons.Default.CheckCircle,
                    accentColor = palette.accentSoft,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_metric_habits"),
                    onClick = { onQuickAction(HomeQuickDestination.HABITS) }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetricGlassTile(
                    title = strings.workoutLabel,
                    value = "$workoutsTodayCount",
                    subtitle = if (isBn) "সেশন আজ" else "Sessions today",
                    progress = if (workoutsTodayCount > 0) 1f else 0.12f,
                    icon = Icons.Default.FitnessCenter,
                    accentColor = palette.gold,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_metric_workouts"),
                    onClick = { onQuickAction(HomeQuickDestination.WORKOUTS) }
                )
                val calPct = (caloriesToday / 2100f).coerceIn(0f, 1f)
                MetricGlassTile(
                    title = strings.nutritionLabel,
                    value = "$caloriesToday kcal",
                    subtitle = if (isBn) "$mealsTodayCount টি খাবার" else "$mealsTodayCount meals",
                    progress = calPct,
                    icon = Icons.Default.Restaurant,
                    accentColor = palette.amber,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_metric_nutrition"),
                    onClick = { onQuickAction(HomeQuickDestination.NUTRITION) }
                )
            }
        }

        // Unified Futuristic Multi-Stream Live Analytics Deck (with direct Full Command Center trigger)
        item(key = "home_analytics_deck") {
            HomeDigitalAnalyticsCard(
                isBn = isBn,
                hydrationGoalMl = prefs.hydrationGoalMl,
                waterMlToday = waterMlToday,
                habitsDoneToday = habitsDoneCount,
                totalHabits = totalHabitsCount,
                workoutsToday = workoutsTodayCount,
                caloriesToday = caloriesToday,
                weeklyWaterLogs = weeklyWaterLogs,
                habitChecks30Days = habitChecks30Days,
                recentWorkouts = recentWorkouts,
                onOpenFullAnalytics = { onQuickAction(HomeQuickDestination.MY_DAY_JOURNEY) }
            )
        }

        // Quick Access Compact 3x2 Grid with Lively Jewel Accents
        item(key = "home_quick_actions") {
            SectionHeader(title = strings.quickActionsTitle)
            Spacer(modifier = Modifier.height(6.dp))
            val actions = remember(strings) {
                listOf(
                    Triple(strings.qiblaAction, Icons.Default.Explore, HomeQuickDestination.PRAYER_QIBLA),
                    Triple(strings.tasbihAction, Icons.Default.RadioButtonChecked, HomeQuickDestination.TASBIH),
                    Triple(strings.adhkarAction, Icons.Default.Spa, HomeQuickDestination.ADHKAR),
                    Triple(strings.duaAction, Icons.Default.VolunteerActivism, HomeQuickDestination.DUA),
                    Triple(strings.journalAction, Icons.AutoMirrored.Filled.MenuBook, HomeQuickDestination.JOURNAL),
                    Triple(strings.aiCoachAction, Icons.Default.AutoAwesome, HomeQuickDestination.AI_CHAT)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                actions.chunked(3).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (label, icon, dest) ->
                            GlassCard(
                                cornerRadius = 15.dp,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                                onClick = { onQuickAction(dest) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("quick_action_${dest.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(icon, contentDescription = null, tint = palette.accentSoft, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Continue Reading Quran Card (auto-synced silently from middle of Quran reader viewport)
        item(key = "home_continue_reading") {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_continue_reading_card"),
                accentBorder = true,
                elevated = true,
                contentPadding = PaddingValues(14.dp),
                onClick = { onQuickAction(HomeQuickDestination.QURAN_CONTINUE) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .background(palette.accentContainer, RoundedCornerShape(12.dp))
                                .border(1.dp, palette.gold.copy(alpha = 0.55f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = palette.gold, modifier = Modifier.size(21.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = strings.continueReadingQuran,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.gold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${lastSurah.number}. ${if (isBn) lastSurah.banglaName else lastSurah.englishName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isBn) {
                                    "আয়াত ${prefs.lastReadAyah} / ${lastSurah.ayahCount}"
                                } else {
                                    "Ayah ${prefs.lastReadAyah} of ${lastSurah.ayahCount}"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = lastSurah.arabicName,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = ArabicFontFamily,
                                textDirection = TextDirection.Rtl
                            ),
                            color = palette.gold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        StatusPillBadge(
                            label = if (isBn) "পড়া চালিয়ে যান" else "Resume",
                            accentColor = palette.accentSoft
                        )
                    }
                }
            }
        }

        // Islamic Learning Hub Card (Wudu, Salah, Hajj, 5-Level Arabic, History & Kids)
        item(key = "home_learning_hub") {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_learning_hub_card"),
                contentPadding = PaddingValues(13.dp),
                onClick = { onQuickAction(HomeQuickDestination.LEARNING_HUB) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(palette.accentContainer, RoundedCornerShape(10.dp))
                                .border(0.8.dp, palette.borderAccent, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, contentDescription = null, tint = palette.gold, modifier = Modifier.size(20.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isBn) "ইসলামিক শিক্ষা" else "Islamic Learning",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                text = if (isBn) {
                                    "ধাপে ধাপে পাঠ ও কুইজ, সালাত ও অজু গাইড, আরবি লিখন ও অডিও গল্প"
                                } else {
                                    "Step-by-step path & quizzes, Salah & Wudu guide, Arabic studio & stories"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = palette.accentSoft,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Unified Analytics & Monthly Progress is now accessed directly via the Unified Live Analytics Deck above

        // Illuminated Sanctuary Hourly Hikmah Card
        if (!prefs.motivationBannerDismissed) {
            item(key = "home_hourly_hikmah") {
                val hourlyInsight = remember {
                    val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    MotivationKnowledgeCatalog.forHour(currentHour, 0)
                }
                HomeHourlyHikmahCard(
                    themeLabel = if (isBn) hourlyInsight.themeBn else hourlyInsight.themeEn,
                    quoteText = if (isBn) hourlyInsight.motivationBn else hourlyInsight.motivationEn,
                    reflectionExcerpt = if (isBn) hourlyInsight.knowledgeBn else hourlyInsight.knowledgeEn,
                    sourceLabel = hourlyInsight.reference,
                    isBn = isBn,
                    onOpen = onOpenMotivationWindow,
                    onDismiss = onDismissMotivationBanner,
                    modifier = Modifier.testTag("home_motivation_window_card")
                )
            }
        }

        // Daily Verified Islamic Insight Card
        item(key = "home_daily_lesson") {
            val dailyArabicSpeechId = "home_daily_ar_${dailyLesson.id}"
            val dailyBodySpeechId = "home_daily_body_${dailyLesson.id}"
            val isSpeakingArabic = speakingItemId == dailyArabicSpeechId
            val isSpeakingBody = speakingItemId == dailyBodySpeechId
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(strings.dailyIslamicLesson, style = MaterialTheme.typography.labelMedium, color = palette.accentSoft)
                    StatusPillBadge(label = dailyLesson.grading, accentColor = palette.gold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isBn) dailyLesson.titleBn else dailyLesson.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dailyLesson.arabicText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = ArabicFontFamily,
                        fontSize = 19.sp,
                        lineHeight = 30.sp,
                        textDirection = TextDirection.Rtl
                    ),
                    color = palette.gold,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    com.example.ruhzena.core.ui.GlassFilterChip(
                        label = if (isSpeakingArabic) {
                            if (isBn) "থামান" else "Stop"
                        } else {
                            if (isBn) "আরবি শুনুন" else "Listen Arabic"
                        },
                        selected = isSpeakingArabic,
                        icon = if (isSpeakingArabic) Icons.Default.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                        onClick = {
                            onSpeakArabic(
                                dailyArabicSpeechId,
                                dailyLesson.arabicText,
                                if (isBn) dailyLesson.transliterationBn else dailyLesson.transliterationEn
                            )
                        },
                        modifier = Modifier.testTag("home_daily_listen_arabic")
                    )
                    com.example.ruhzena.core.ui.GlassFilterChip(
                        label = if (isSpeakingBody) {
                            if (isBn) "থামান" else "Stop"
                        } else {
                            if (isBn) "ব্যাখ্যা শুনুন" else "Listen"
                        },
                        selected = isSpeakingBody,
                        icon = if (isSpeakingBody) Icons.Default.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                        onClick = {
                            val spoken = if (isBn) "${dailyLesson.titleBn}. ${dailyLesson.bodyBn}" else "${dailyLesson.titleEn}. ${dailyLesson.bodyEn}"
                            onSpeakLocalized(dailyBodySpeechId, spoken)
                        },
                        modifier = Modifier.testTag("home_daily_listen_body")
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isBn) dailyLesson.bodyBn else dailyLesson.bodyEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                GoldSourceTag(
                    sourceText = "${dailyLesson.sourceRef} ↗",
                    modifier = Modifier.clickable {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(dailyLesson.sourceUrl)))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun MetricGlassTile(
    title: String,
    value: String,
    subtitle: String,
    progress: Float,
    icon: ImageVector,
    accentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    GlassCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(title, style = MaterialTheme.typography.labelMedium, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(modifier = Modifier.height(6.dp))
        val animatedProgress by animateFloatAsState(
            targetValue = progress.coerceIn(0f, 1f),
            animationSpec = tween(durationMillis = 620),
            label = "metricProgress"
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(palette.blockBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress.coerceAtLeast(0.03f))
                    .height(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.65f),
                                accentColor
                            )
                        )
                    )
            )
        }
    }
}

@Composable
private fun LiveDateDayTimeBanner(
    isBn: Boolean,
    prefs: UserPreferences
) {
    val palette = LocalRuhZenaPalette.current
    val tz = remember(prefs.locationTimeZoneId) {
        TimeZone.getTimeZone(prefs.locationTimeZoneId.ifBlank { TimeZone.getDefault().id })
    }
    val locale = remember(isBn) { if (isBn) Locale("bn", "BD") else Locale.getDefault() }

    // Update date/Hijri metadata once per minute rather than every second
    var minuteBucket by remember { mutableLongStateOf(System.currentTimeMillis() / 60_000L) }
    LaunchedEffect(Unit) {
        while (true) {
            val now = System.currentTimeMillis()
            minuteBucket = now / 60_000L
            val delayToNextMinute = (60_000L - (now % 60_000L)).coerceIn(1_000L, 60_000L)
            delay(delayToNextMinute)
        }
    }

    val snapshotMillis = minuteBucket * 60_000L
    val cal = remember(minuteBucket, tz) {
        Calendar.getInstance(tz).apply { timeInMillis = snapshotMillis }
    }
    val hijri = remember(cal.get(Calendar.DAY_OF_YEAR), prefs.hijriOffsetDays, tz) {
        HijriCalendarHelper.toHijri(cal, prefs.hijriOffsetDays)
    }

    val dayOfWeekText = remember(cal.get(Calendar.DAY_OF_WEEK), locale, tz) {
        SimpleDateFormat("EEEE", locale).apply { timeZone = tz }.format(Date(snapshotMillis))
    }
    val gregorianDateText = remember(cal.get(Calendar.DAY_OF_YEAR), locale, tz) {
        SimpleDateFormat("d MMMM yyyy", locale).apply { timeZone = tz }.format(Date(snapshotMillis))
    }
    val hijriDateText = "${hijri.day} ${if (isBn) hijri.monthNameBn else hijri.monthNameEn} ${hijri.year} AH"

    val weeklyAmalHint = when {
        cal.get(Calendar.DAY_OF_WEEK) == Calendar.FRIDAY ->
            if (isBn) "জুমা • সূরা কাহাফ ও বেশি দরূদ পাঠ" else "Jumu'ah • Surah Al-Kahf & Salawat"
        cal.get(Calendar.DAY_OF_WEEK) == Calendar.MONDAY ->
            if (isBn) "সোমবার সুন্নাহ রোজা ও আমল" else "Monday Sunnah Fast & Weekly Amal"
        cal.get(Calendar.DAY_OF_WEEK) == Calendar.THURSDAY ->
            if (isBn) "বৃহস্পতিবার সুন্নাহ রোজা • আমল পেশ" else "Thursday Sunnah Fast • Deeds Raised"
        hijri.day in 13..15 ->
            if (isBn) "আইয়্যামে বীজ • সুন্নাহ রোজার দিন" else "Ayyam al-Bid • White Days Fast"
        else ->
            if (isBn) "দৈনিক আমল • সকাল-সন্ধ্যার আযকার" else "Daily Amal • Morning & Evening Adhkar"
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_live_date_time_card"),
        cornerRadius = 18.dp,
        accentBorder = true,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "$dayOfWeekText • $gregorianDateText",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = hijriDateText,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            LiveClockPill(tz = tz)
        }
        Spacer(modifier = Modifier.height(6.dp))
        StatusPillBadge(
            label = weeklyAmalHint,
            accentColor = palette.gold
        )
    }
}

@Composable
private fun LiveClockPill(tz: TimeZone) {
    val palette = LocalRuhZenaPalette.current
    val formatter = remember(tz) { SimpleDateFormat("hh:mm:ss a", Locale.US).apply { timeZone = tz } }
    val reusableDate = remember { Date() }
    var clockText by remember(tz) {
        reusableDate.time = System.currentTimeMillis()
        mutableStateOf(formatter.format(reusableDate))
    }
    LaunchedEffect(tz) {
        while (true) {
            val now = System.currentTimeMillis()
            reusableDate.time = now
            clockText = formatter.format(reusableDate)
            delay(1000L - (now % 1000L))
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .background(palette.accentContainer.copy(alpha = 0.72f), RoundedCornerShape(10.dp))
            .border(0.8.dp, palette.gold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Schedule,
            contentDescription = null,
            tint = palette.gold,
            modifier = Modifier.size(13.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = clockText,
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = palette.gold,
            maxLines = 1
        )
    }
}

enum class HomeQuickDestination {
    QURAN_CONTINUE, PRAYER_QIBLA, TASBIH, ADHKAR, DUA, HYDRATION, WORKOUTS, NUTRITION, HABITS, JOURNAL, AI_CHAT, LEARNING_HUB, MY_DAY_JOURNEY
}

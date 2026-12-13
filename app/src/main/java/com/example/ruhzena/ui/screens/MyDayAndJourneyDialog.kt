package com.example.ruhzena.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.core.i18n.LocalStrings
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.core.ui.SafeFullScreenDialog
import com.example.ruhzena.core.ui.StatusPillBadge
import com.example.ruhzena.data.islamic.DailyPrayerSchedule
import com.example.ruhzena.data.islamic.IslamicAcademyCurriculum
import com.example.ruhzena.data.islamic.NextPrayerInfo
import com.example.ruhzena.data.islamic.PrayerCalculator
import com.example.ruhzena.data.islamic.SurahCatalog
import com.example.ruhzena.data.local.HabitCheckEntity
import com.example.ruhzena.data.local.HabitEntity
import com.example.ruhzena.data.local.MealLogEntity
import com.example.ruhzena.data.local.UserPreferences
import com.example.ruhzena.data.local.WaterLogEntity
import com.example.ruhzena.data.local.WorkoutLogEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalRuhZenaPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class TelemetryRange(val days: Int) { DAYS_7(7), DAYS_30(30) }

private data class UnifiedDaySnapshot(
    val dateKey: String,
    val dayShort: String,
    val dayNumber: String,
    val waterMl: Int,
    val calories: Int,
    val habitsDone: Int,
    val workoutMins: Int,
    val activePillars: Int,
    val waterNorm: Float,
    val caloriesNorm: Float,
    val habitsNorm: Float,
    val workoutNorm: Float
)

/**
 * Unified Futuristic Telemetry Command Center.
 * Consolidates Monthly Records, Today's Live Agenda, Hydration, Habits, Workouts, Nutrition,
 * Prayer Timeline, Quran, and Islamic Learning into ONE fluid, animated dashboard with zero
 * fragmented sub-pages.
 */
@Composable
fun MyDayAndJourneyDialog(
    prefs: UserPreferences,
    nextPrayer: NextPrayerInfo,
    prayerSchedule: DailyPrayerSchedule,
    waterMlToday: Int,
    mealsToday: List<MealLogEntity>,
    workoutsTodayCount: Int,
    habits: List<HabitEntity>,
    habitChecksToday: List<HabitCheckEntity>,
    waterLogsLast7Days: List<WaterLogEntity>,
    mealsLast7Days: List<MealLogEntity>,
    workoutsLast7Days: List<WorkoutLogEntity>,
    waterLogsLast30Days: List<WaterLogEntity> = waterLogsLast7Days,
    mealsLast30Days: List<MealLogEntity> = mealsLast7Days,
    workoutsLast30Days: List<WorkoutLogEntity> = workoutsLast7Days,
    habitChecksLast30Days: List<HabitCheckEntity> = habitChecksToday,
    bookmarksCount: Int = 0,
    journalEntriesCount: Int = 0,
    onToggleHabit: (HabitEntity, Boolean) -> Unit,
    onAskRuhZebaAi: ((String, String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val strings = LocalStrings.current
    val reducedMotion = LocalReducedMotion.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA

    var range by remember { mutableStateOf(TelemetryRange.DAYS_7) }

    val doneIds = remember(habitChecksToday) { habitChecksToday.map { it.habitId }.toSet() }
    val habitsDoneToday = remember(habits, doneIds) { habits.count { doneIds.contains(it.id) } }
    val uncheckedHabits = remember(habits, doneIds) { habits.filterNot { doneIds.contains(it.id) } }
    val caloriesToday = remember(mealsToday) { mealsToday.sumOf { it.calories } }
    val safeWaterGoal = prefs.hydrationGoalMl.coerceAtLeast(1500)
    val safeHabitsTotal = habits.size.coerceAtLeast(1)

    // Unified 30-day dataset powering both the Multi-Stream Wave Graph and Constellation Heatmap
    val last30Snapshots: List<UnifiedDaySnapshot> = remember(
        waterLogsLast30Days, mealsLast30Days, workoutsLast30Days, habitChecksLast30Days,
        waterMlToday, caloriesToday, habitsDoneToday, workoutsTodayCount, safeWaterGoal, safeHabitsTotal
    ) {
        val waterByDay = waterLogsLast30Days.groupBy { it.dateKey }.mapValues { (_, l) -> l.sumOf { it.amountMl } }
        val calByDay = mealsLast30Days.groupBy { it.dateKey }.mapValues { (_, l) -> l.sumOf { it.calories } }
        val workoutByDay = workoutsLast30Days.groupBy { it.dateKey }.mapValues { (_, l) -> l.sumOf { it.durationMinutes } }
        val habitsByDay = habitChecksLast30Days.groupBy { it.dateKey }.mapValues { (_, l) -> l.map { it.habitId }.toSet().size }

        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val shortFmt = SimpleDateFormat("EEE", Locale.US)
        val numFmt = SimpleDateFormat("d", Locale.US)

        (29 downTo 0).map { ago ->
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -ago)
            val key = keyFmt.format(cal.time)
            val isToday = ago == 0

            val wMl = if (isToday) maxOf(waterMlToday, waterByDay[key] ?: 0) else (waterByDay[key] ?: 0)
            val cals = if (isToday) maxOf(caloriesToday, calByDay[key] ?: 0) else (calByDay[key] ?: 0)
            val hDone = if (isToday) maxOf(habitsDoneToday, habitsByDay[key] ?: 0) else (habitsByDay[key] ?: 0)
            val rawMins = workoutByDay[key] ?: 0
            val wkMins = if (isToday && rawMins == 0 && workoutsTodayCount > 0) workoutsTodayCount * 20 else rawMins

            var active = 0
            if (wMl > 0) active++
            if (cals > 0) active++
            if (hDone > 0) active++
            if (wkMins > 0) active++

            UnifiedDaySnapshot(
                dateKey = key,
                dayShort = shortFmt.format(cal.time).take(3),
                dayNumber = numFmt.format(cal.time),
                waterMl = wMl,
                calories = cals,
                habitsDone = hDone,
                workoutMins = wkMins,
                activePillars = active,
                waterNorm = (wMl / safeWaterGoal.toFloat()).coerceIn(0f, 1f),
                caloriesNorm = (cals / 2200f).coerceIn(0f, 1f),
                habitsNorm = (hDone / safeHabitsTotal.toFloat()).coerceIn(0f, 1f),
                workoutNorm = (wkMins / 30f).coerceIn(0f, 1f)
            )
        }
    }

    val visibleSeries = remember(last30Snapshots, range) {
        if (range == TelemetryRange.DAYS_7) last30Snapshots.takeLast(7) else last30Snapshots
    }
    var inspectedIdx by remember(range) { mutableIntStateOf(visibleSeries.lastIndex.coerceAtLeast(0)) }
    val inspectedDay = visibleSeries.getOrElse(inspectedIdx) { visibleSeries.last() }

    // Today's 5 live pillar scores for the animated Concentric Telemetry Orb
    val waterFrac = (waterMlToday.toFloat() / safeWaterGoal).coerceIn(0f, 1f)
    val habitsFrac = (habitsDoneToday.toFloat() / safeHabitsTotal).coerceIn(0f, 1f)
    val workoutFrac = if (workoutsTodayCount > 0) 1f else (last30Snapshots.last().workoutNorm)
    val nutritionFrac = (caloriesToday / 2100f).coerceIn(0f, 1f)
    val deenFrac = remember(prefs.tasbihTotalCount, prefs.hifzRevisionStreak, prefs.lastReadAyah) {
        val base = if (prefs.lastReadAyah > 1) 0.45f else 0.25f
        val tasbihBoost = (prefs.tasbihTotalCount.coerceAtMost(100) / 100f) * 0.35f
        val streakBoost = if (prefs.hifzRevisionStreak > 0) 0.20f else 0.08f
        (base + tasbihBoost + streakBoost).coerceIn(0.12f, 1f)
    }
    val overallScoreTarget = ((waterFrac * 0.25f + habitsFrac * 0.25f + workoutFrac * 0.20f + nutritionFrac * 0.12f + deenFrac * 0.18f) * 100f)
        .toInt()
        .coerceIn(0, 100)

    // Animated ring sweeps & score counter
    val animScore by animateIntAsState(
        targetValue = overallScoreTarget,
        animationSpec = tween(durationMillis = if (reducedMotion) 1 else 900, easing = FastOutSlowInEasing),
        label = "commandScore"
    )
    val animRing1 by animateFloatAsState(targetValue = waterFrac, animationSpec = tween(780, easing = FastOutSlowInEasing), label = "r1")
    val animRing2 by animateFloatAsState(targetValue = habitsFrac, animationSpec = tween(860, easing = FastOutSlowInEasing), label = "r2")
    val animRing3 by animateFloatAsState(targetValue = workoutFrac, animationSpec = tween(940, easing = FastOutSlowInEasing), label = "r3")
    val animRing4 by animateFloatAsState(targetValue = deenFrac, animationSpec = tween(1020, easing = FastOutSlowInEasing), label = "r4")

    val waveDrawProgress = remember(range) { Animatable(0f) }
    LaunchedEffect(range, visibleSeries) {
        if (reducedMotion) {
            waveDrawProgress.snapTo(1f)
        } else {
            waveDrawProgress.snapTo(0f)
            waveDrawProgress.animateTo(1f, tween(820, easing = FastOutSlowInEasing))
        }
    }

    val haloRadiusMultiplier = 1.12f

    // 30-Day Aggregated Metrics
    val activeDaysCount = remember(last30Snapshots) { last30Snapshots.count { it.activePillars > 0 } }
    val totalWaterLiters = remember(waterLogsLast30Days) { waterLogsLast30Days.sumOf { it.amountMl } / 1000f }
    val waterGoalDaysMet = remember(waterLogsLast30Days, safeWaterGoal) {
        waterLogsLast30Days.groupBy { it.dateKey }.count { (_, logs) -> logs.sumOf { it.amountMl } >= safeWaterGoal }
    }
    val totalWorkouts30 = workoutsLast30Days.size
    val totalWorkoutMins30 = workoutsLast30Days.sumOf { it.durationMinutes }
    val totalWorkoutKcal30 = workoutsLast30Days.sumOf { it.estimatedCalories }
    val avgDailyCalories = remember(mealsLast30Days) {
        val grouped = mealsLast30Days.groupBy { it.dateKey }
        if (grouped.isEmpty()) 0 else grouped.values.sumOf { day -> day.sumOf { it.calories } } / grouped.size
    }
    val bestHabitStreak = habits.maxOfOrNull { it.bestStreak } ?: 0
    val completedModulesCount = remember(prefs.completedLearningStepsCsv) {
        prefs.completedLearningStepsCsv.split(",").mapNotNull { it.trim().toIntOrNull() }.toSet().size
    }
    val masteredLettersCount = remember(prefs.arabicMasteredLettersCsv) {
        prefs.arabicMasteredLettersCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet().size
    }
    val lastSurah = SurahCatalog.getMeta(prefs.lastReadSurah)

    val scheduleRows = remember(prayerSchedule, prefs.ramadanModeEnabled, isBn, strings) {
        listOf(
            Triple("FAJR", strings.fajr, prayerSchedule.fajrMinutes),
            Triple("DHUHR", strings.dhuhr, prayerSchedule.dhuhrMinutes),
            Triple("ASR", strings.asr, prayerSchedule.asrMinutes),
            Triple("MAGHRIB", strings.maghrib, prayerSchedule.maghribMinutes),
            Triple("ISHA", strings.isha, prayerSchedule.ishaMinutes)
        )
    }

    SafeFullScreenDialog(onDismissRequest = onDismiss) {
        BackHandler { onDismiss() }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("my_day_journey_dialog"),
            color = palette.voidBg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Sleek Top Command Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.accentContainer)
                                .border(1.dp, palette.borderAccent, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Insights, contentDescription = null, tint = palette.accentSoft, modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(
                                text = if (isBn) "ইউনিফাইড অ্যানালিটিক্স হাব" else "Unified Analytics Command",
                                style = MaterialTheme.typography.titleLarge,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${prefs.locationName} • ${if (isBn) "সব ডেটা এক পর্দায়" else "All metrics live on one screen"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentSoft,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_my_day_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = strings.closeAction, tint = palette.textPrimary)
                    }
                }

                // ONE Unified Futuristic Scrollable Command Center (ZERO tabs / ZERO fragmented pages)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("unified_analytics_command_list"),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. Futuristic Hero Stage with Bespoke Telemetry Art + Animated Concentric Rings
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .border(1.2.dp, palette.borderAccent, RoundedCornerShape(22.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_analytics_telemetry_bg),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(if (palette.isLight) 0.24f else 0.56f)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = if (palette.isLight) {
                                                listOf(
                                                    palette.cardElevatedBg.copy(alpha = 0.84f),
                                                    palette.surfaceBg.copy(alpha = 0.94f)
                                                )
                                            } else {
                                                listOf(
                                                    palette.voidBg.copy(alpha = 0.56f),
                                                    palette.voidBg.copy(alpha = 0.88f)
                                                )
                                            }
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isBn) "আজকের সামগ্রিক ভারসাম্য" else "DAILY VITALITY INDEX",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.gold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusPillBadge(
                                        label = "$activeDaysCount/30 ${if (isBn) "সক্রিয় দিন" else "active days"}",
                                        accentColor = palette.accentSoft
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // 4-Ring Glowing Concentric Telemetry Gauge
                                    Box(
                                        modifier = Modifier.size(134.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val strokeW = 7.5.dp.toPx()
                                            val track = palette.textMuted.copy(alpha = 0.16f)
                                            fun drawGlowRing(inset: Float, frac: Float, color: Color) {
                                                val d = (size.minDimension - inset * 2f).coerceAtLeast(10f)
                                                val tl = Offset(inset, inset)
                                                val sz = Size(d, d)
                                                drawArc(
                                                    color = track,
                                                    startAngle = 0f,
                                                    sweepAngle = 360f,
                                                    useCenter = false,
                                                    topLeft = tl,
                                                    size = sz,
                                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                                )
                                                val sweep = (frac.coerceIn(0.03f, 1f) * 360f)
                                                drawArc(
                                                    color = color.copy(alpha = 0.24f),
                                                    startAngle = -90f,
                                                    sweepAngle = sweep,
                                                    useCenter = false,
                                                    topLeft = tl,
                                                    size = sz,
                                                    style = Stroke(width = strokeW * 1.75f, cap = StrokeCap.Round)
                                                )
                                                drawArc(
                                                    color = color,
                                                    startAngle = -90f,
                                                    sweepAngle = sweep,
                                                    useCenter = false,
                                                    topLeft = tl,
                                                    size = sz,
                                                    style = Stroke(width = strokeW, cap = StrokeCap.Round)
                                                )
                                            }
                                            drawGlowRing(5.dp.toPx(), animRing1, palette.sky)
                                            drawGlowRing(15.5.dp.toPx(), animRing2, palette.accentSoft)
                                            drawGlowRing(26.dp.toPx(), animRing3, palette.gold)
                                            drawGlowRing(36.5.dp.toPx(), animRing4, palette.amber)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "$animScore",
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.ExtraBold
                                                ),
                                                color = palette.textPrimary
                                            )
                                            Text(
                                                text = if (isBn) "স্কোর" else "SCORE",
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = palette.accentSoft
                                            )
                                        }
                                    }

                                    // 4 Live Pillar Bars right next to the Gauge
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PillarLiveRow(
                                            label = strings.hydrationLabel,
                                            value = "$waterMlToday / $safeWaterGoal ml",
                                            color = palette.sky
                                        )
                                        PillarLiveRow(
                                            label = strings.habitsLabel,
                                            value = "$habitsDoneToday / ${habits.size} ${if (isBn) "সম্পন্ন" else "done"}",
                                            color = palette.accentSoft
                                        )
                                        PillarLiveRow(
                                            label = strings.workoutLabel,
                                            value = "$workoutsTodayCount ${if (isBn) "সেশন" else "today"}",
                                            color = palette.gold
                                        )
                                        PillarLiveRow(
                                            label = strings.nutritionLabel,
                                            value = "$caloriesToday kcal",
                                            color = palette.amber
                                        )
                                    }
                                }

                                if (prefs.ramadanModeEnabled) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(palette.gold.copy(alpha = 0.14f))
                                            .border(0.8.dp, palette.gold.copy(alpha = 0.50f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isBn) {
                                                "সেহরি শেষ: ${PrayerCalculator.formatMinutes(prayerSchedule.fajrMinutes)} • ইফতার: ${PrayerCalculator.formatMinutes(prayerSchedule.maghribMinutes)}"
                                            } else {
                                                "Suhoor: ${PrayerCalculator.formatMinutes(prayerSchedule.fajrMinutes)} • Iftar: ${PrayerCalculator.formatMinutes(prayerSchedule.maghribMinutes)}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.gold,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Unified Multi-Stream Wave Telemetry Graph (Inline 7D / 30D toggle, ZERO sub-pages)
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true, accentBorder = true) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isBn) "মাল্টি-স্ট্রিম প্রবণতা গ্রাফ" else "Unified Multi-Stream Telemetry",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isBn) "পানি, অভ্যাস, ব্যায়াম ও ক্যালোরি একসাথে"
                                        else "Hydration, Habits, Workouts & Calories plotted live",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(palette.blockBg)
                                        .border(0.8.dp, palette.borderNeutral, RoundedCornerShape(50))
                                        .padding(2.dp)
                                ) {
                                    listOf(TelemetryRange.DAYS_7 to "7D", TelemetryRange.DAYS_30 to "30D").forEach { (r, lbl) ->
                                        val sel = range == r
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(50))
                                                .background(if (sel) palette.accentContainer else Color.Transparent)
                                                .clickable { range = r }
                                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                                .testTag("analytics_range_${lbl.lowercase()}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = lbl,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = if (sel) palette.accentSoft else palette.textMuted
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Holographic 4-Stream Wave Canvas
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(158.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(palette.voidBg.copy(alpha = if (palette.isLight) 0.70f else 0.86f))
                                    .border(0.9.dp, palette.borderAccent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 10.dp, vertical = 12.dp)
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val padX = 10f
                                    val padTop = 8f
                                    val padBottom = 8f
                                    val plotW = (size.width - padX * 2f).coerceAtLeast(10f)
                                    val plotH = (size.height - padTop - padBottom).coerceAtLeast(10f)
                                    val count = visibleSeries.size.coerceAtLeast(2)

                                    val gridColor = palette.textMuted.copy(alpha = 0.14f)
                                    for (g in 0..3) {
                                        val gy = padTop + plotH * (g / 3f)
                                        drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                                    }

                                    val selX = padX + (plotW * inspectedIdx.coerceIn(0, count - 1) / (count - 1).toFloat())
                                    drawLine(
                                        color = palette.accentSoft.copy(alpha = 0.36f),
                                        start = Offset(selX, padTop),
                                        end = Offset(selX, padTop + plotH),
                                        strokeWidth = 1.8f
                                    )

                                    fun plotCurve(vals: List<Float>, color: Color, fill: Boolean, strokeW: Float) {
                                        val pts = vals.mapIndexed { idx, v ->
                                            val x = padX + (plotW * idx / (count - 1).toFloat())
                                            val y = padTop + plotH * (1f - v.coerceIn(0f, 1f))
                                            Offset(x, y)
                                        }
                                        val path = Path().apply {
                                            moveTo(pts.first().x, pts.first().y)
                                            for (i in 0 until pts.size - 1) {
                                                val p0 = pts[i]
                                                val p1 = pts[i + 1]
                                                val cx = (p0.x + p1.x) * 0.5f
                                                cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                            }
                                        }
                                        if (fill) {
                                            val fillPath = Path().apply {
                                                addPath(path)
                                                lineTo(pts.last().x, padTop + plotH)
                                                lineTo(pts.first().x, padTop + plotH)
                                                close()
                                            }
                                            drawPath(
                                                path = fillPath,
                                                brush = Brush.verticalGradient(
                                                    listOf(color.copy(alpha = 0.24f), Color.Transparent),
                                                    startY = padTop,
                                                    endY = padTop + plotH
                                                )
                                            )
                                        }
                                        drawPath(path, color.copy(alpha = 0.22f), style = Stroke(strokeW * 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                        drawPath(path, color, style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round))

                                        val sp = pts[inspectedIdx.coerceIn(pts.indices)]
                                        drawCircle(color.copy(alpha = 0.24f), radius = 8.5f * haloRadiusMultiplier, center = sp)
                                        drawCircle(palette.voidBg, radius = 4.6f, center = sp)
                                        drawCircle(color, radius = 4.6f, center = sp, style = Stroke(2.2f))
                                    }

                                    clipRect(right = size.width * waveDrawProgress.value) {
                                        plotCurve(visibleSeries.map { it.caloriesNorm }, palette.amber, fill = false, strokeW = 2.0f)
                                        plotCurve(visibleSeries.map { it.workoutNorm }, palette.gold, fill = false, strokeW = 2.3f)
                                        plotCurve(visibleSeries.map { it.habitsNorm }, palette.accentSoft, fill = true, strokeW = 2.7f)
                                        plotCurve(visibleSeries.map { it.waterNorm }, palette.sky, fill = false, strokeW = 2.6f)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Live Inspector Strip showing all 4 metrics for the tapped day
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.blockBg)
                                    .border(0.7.dp, palette.borderNeutral.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${inspectedDay.dayShort} ${inspectedDay.dayNumber}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = palette.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                TelemetryDotValue("${inspectedDay.waterMl}ml", palette.sky)
                                TelemetryDotValue("${inspectedDay.habitsDone}/${habits.size}", palette.accentSoft)
                                TelemetryDotValue("${inspectedDay.workoutMins}m", palette.gold)
                                TelemetryDotValue("${inspectedDay.calories}kc", palette.amber)
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Interactive Day Scrubber Row
                            val scrubberIndices = remember(visibleSeries.size) {
                                if (visibleSeries.size <= 7) {
                                    visibleSeries.indices.toList()
                                } else {
                                    listOf(0, 5, 10, 15, 20, 25, visibleSeries.lastIndex).distinct()
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                scrubberIndices.forEach { idx ->
                                    val pt = visibleSeries[idx]
                                    val sel = idx == inspectedIdx
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (sel) palette.accentContainer else Color.Transparent)
                                            .border(
                                                if (sel) 0.9.dp else 0.dp,
                                                if (sel) palette.borderAccent else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { inspectedIdx = idx }
                                            .padding(horizontal = 8.dp, vertical = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (range == TelemetryRange.DAYS_7) pt.dayShort else pt.dayNumber,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                            color = if (sel) palette.accentSoft else palette.textMuted
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Animated 30-Day Constellation Activity Matrix
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isBn) "৩০-দিনের ধারাবাহিকতা ম্যাট্রিক্স" else "30-Day Constellation Heatmap",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                StatusPillBadge(
                                    label = "$activeDaysCount / 30",
                                    accentColor = palette.gold
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                last30Snapshots.chunked(10).forEachIndexed { rowIdx, rowDays ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        rowDays.forEachIndexed { colIdx, day ->
                                            val globalIdx = rowIdx * 10 + colIdx
                                            val bg = when (day.activePillars) {
                                                0 -> palette.blockBg
                                                1 -> palette.accentPrimary.copy(alpha = 0.30f)
                                                2 -> palette.accentPrimary.copy(alpha = 0.58f)
                                                3 -> palette.accentSoft.copy(alpha = 0.82f)
                                                else -> palette.gold
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(28.dp)
                                                    .clip(RoundedCornerShape(7.dp))
                                                    .background(bg)
                                                    .border(
                                                        width = if (range == TelemetryRange.DAYS_30 && globalIdx == inspectedIdx) 1.3.dp else 0.6.dp,
                                                        color = if (range == TelemetryRange.DAYS_30 && globalIdx == inspectedIdx) palette.gold else palette.borderNeutral.copy(alpha = 0.45f),
                                                        shape = RoundedCornerShape(7.dp)
                                                    )
                                                    .clickable {
                                                        range = TelemetryRange.DAYS_30
                                                        inspectedIdx = globalIdx
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = day.dayNumber,
                                                    style = MaterialTheme.typography.labelSmall.copy(
                                                        fontFamily = JetBrainsMonoFontFamily,
                                                        fontWeight = if (day.activePillars > 0) FontWeight.Bold else FontWeight.Normal
                                                    ),
                                                    color = if (day.activePillars >= 3) palette.voidBg else palette.textSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Compact 5-Prayer Live Timeline Strip
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isBn) "আজকের নামাজের সময়সূচি" else "Today's Prayer Timeline",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                StatusPillBadge(label = nextPrayer.timeFormatted, accentColor = palette.gold)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                scheduleRows.forEach { (key, label, mins) ->
                                    val isNext = nextPrayer.prayerKey == key
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (isNext) palette.accentContainer else palette.blockBg)
                                            .border(
                                                width = if (isNext) 1.dp else 0.6.dp,
                                                color = if (isNext) palette.gold else palette.borderNeutral.copy(alpha = 0.45f),
                                                shape = RoundedCornerShape(10.dp)
                                            )
                                            .padding(vertical = 7.dp, horizontal = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isNext) palette.accentSoft else palette.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = PrayerCalculator.formatMinutes(mins).substringBefore(" "),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontFamily = JetBrainsMonoFontFamily,
                                                fontWeight = if (isNext) FontWeight.Bold else FontWeight.Medium
                                            ),
                                            color = if (isNext) palette.gold else palette.textPrimary,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. Unified 2x2 Futuristic Bento Records Matrix (All Sections in ONE Glance)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AnalyticsBentoCard(
                                    icon = Icons.AutoMirrored.Filled.MenuBook,
                                    accent = palette.gold,
                                    title = if (isBn) "কুরআন ও ইবাদত" else "Quran & Dhikr",
                                    primaryStat = "${lastSurah.number}. ${if (isBn) lastSurah.banglaName else lastSurah.englishName}",
                                    secondaryStat = "Ayah ${prefs.lastReadAyah} • ${prefs.tasbihTotalCount} tasbih",
                                    footerStat = "$bookmarksCount saved • ${prefs.hifzRevisionStreak}d Hifz",
                                    modifier = Modifier.weight(1f)
                                )
                                AnalyticsBentoCard(
                                    icon = Icons.Default.School,
                                    accent = palette.accentSoft,
                                    title = if (isBn) "ইসলামিক শিক্ষা" else "Islamic Learning",
                                    primaryStat = "$completedModulesCount / ${IslamicAcademyCurriculum.guidedModules.size}",
                                    secondaryStat = if (isBn) "ধাপ সম্পন্ন" else "Guided modules passed",
                                    footerStat = "$masteredLettersCount / 28 Arabic letters",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AnalyticsBentoCard(
                                    icon = Icons.Default.FitnessCenter,
                                    accent = palette.coral,
                                    title = if (isBn) "ফিটনেস (৩০ দিন)" else "Fitness (30d)",
                                    primaryStat = "$totalWorkouts30 ${if (isBn) "সেশন" else "sessions"}",
                                    secondaryStat = "$totalWorkoutMins30 min active",
                                    footerStat = "$totalWorkoutKcal30 kcal burned",
                                    modifier = Modifier.weight(1f)
                                )
                                AnalyticsBentoCard(
                                    icon = Icons.Default.WaterDrop,
                                    accent = palette.sky,
                                    title = if (isBn) "পানি ও পুষ্টি (৩০ দিন)" else "Hydration & Fuel",
                                    primaryStat = String.format(Locale.US, "%.1f L", totalWaterLiters),
                                    secondaryStat = "$waterGoalDaysMet goal days • avg $avgDailyCalories kc",
                                    footerStat = "${bestHabitStreak}d streak • $journalEntriesCount notes",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 6. Interactive Today's Remaining Habits Queue
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isBn) "আজকের বাকি অভ্যাস (${uncheckedHabits.size})" else "Remaining Habits Today (${uncheckedHabits.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            StatusPillBadge(
                                label = "$habitsDoneToday/${habits.size}",
                                accentColor = palette.accentSoft
                            )
                        }
                    }

                    if (uncheckedHabits.isEmpty()) {
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = palette.accentSoft)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = if (isBn) "মাশাআল্লাহ! আজকের সব অভ্যাস সম্পন্ন হয়েছে।" else "MashaAllah! Every tracked habit for today is completed.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textPrimary
                                    )
                                }
                            }
                        }
                    } else {
                        items(uncheckedHabits, key = { it.id }) { habit ->
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("my_day_habit_${habit.id}"),
                                contentPadding = PaddingValues(12.dp),
                                onClick = { onToggleHabit(habit, false) }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Default.RadioButtonUnchecked, contentDescription = habit.title, tint = palette.accentSoft)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column {
                                            Text(habit.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                            Text(
                                                text = "${habit.category} • ${strings.streakLabel}: ${habit.currentStreak}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.gold
                                            )
                                        }
                                    }
                                    StatusPillBadge(label = if (isBn) "সম্পন্ন" else "Done", accentColor = palette.accentSoft)
                                }
                            }
                        }
                    }

                    // 7. AI Progress Coaching Action (Connects Unified Analytics -> RuhZena AI)
                    if (onAskRuhZebaAi != null) {
                        item {
                            EmeraldActionButton(
                                text = if (isBn) "আমার অগ্রগতি বিশ্লেষণ করে AI পরামর্শ নিন" else "Analyze My Progress with RuhZena AI",
                                icon = Icons.Default.AutoAwesome,
                                onClick = {
                                    val prompt = if (isBn) {
                                        "আমার আজকের ও গত ৩০ দিনের অগ্রগতি বিশ্লেষণ করে একটি ব্যক্তিগত উন্নতি পরিকল্পনা দিন: আজ পানি ${waterMlToday}ml/${safeWaterGoal}ml, অভ্যাস $habitsDoneToday/${habits.size}, ব্যায়াম $workoutsTodayCount সেশন, ক্যালোরি $caloriesToday kcal, গত ৩০ দিনে সক্রিয় দিন $activeDaysCount/30, মোট ব্যায়াম $totalWorkouts30 সেশন ($totalWorkoutMins30 মিনিট)।"
                                    } else {
                                        "Analyze my RuhZena wellness & deen progress and give me an actionable improvement plan: Today's water $waterMlToday/${safeWaterGoal}ml, habits $habitsDoneToday/${habits.size}, workouts today $workoutsTodayCount, calories $caloriesToday kcal, 30-day active days $activeDaysCount/30, 30-day workouts $totalWorkouts30 sessions ($totalWorkoutMins30 min), best habit streak $bestHabitStreak days."
                                    }
                                    onDismiss()
                                    onAskRuhZebaAi("EXPERT", prompt)
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("analytics_ask_ai_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PillarLiveRow(
    label: String,
    value: String,
    color: Color
) {
    val palette = LocalRuhZenaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(palette.blockBg.copy(alpha = 0.72f))
            .border(0.6.dp, color.copy(alpha = 0.36f), RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(modifier = Modifier.size(7.dp).background(color, CircleShape))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = palette.textPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun TelemetryDotValue(
    text: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.size(6.dp).background(color, CircleShape))
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
    }
}

@Composable
private fun AnalyticsBentoCard(
    icon: ImageVector,
    accent: Color,
    title: String,
    primaryStat: String,
    secondaryStat: String,
    footerStat: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    GlassCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .border(0.7.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = primaryStat,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = secondaryStat,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = footerStat,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

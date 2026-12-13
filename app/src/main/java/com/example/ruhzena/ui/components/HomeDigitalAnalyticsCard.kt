package com.example.ruhzena.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.data.local.HabitCheckEntity
import com.example.ruhzena.data.local.WaterLogEntity
import com.example.ruhzena.data.local.WorkoutLogEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalRuhZenaPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private enum class TelemetryStreamFocus { ALL, HYDRATION, HABITS, WORKOUTS }

private data class DayTelemetryPoint(
    val dateKey: String,
    val label: String,
    val waterMl: Int,
    val waterNorm: Float,
    val habitsDone: Int,
    val habitsNorm: Float,
    val workoutMins: Int,
    val workoutNorm: Float,
    val balanceScore: Int,
    val balanceNorm: Float
)

/**
 * Unified Futuristic Live Analytics Deck for the Home Dashboard.
 * Displays ALL core wellness & discipline metrics simultaneously in ONE glowing multi-stream
 * holographic telemetry canvas + animated concentric Vitality Orb — no fragmented pages.
 */
@Composable
fun HomeDigitalAnalyticsCard(
    isBn: Boolean,
    hydrationGoalMl: Int,
    waterMlToday: Int,
    habitsDoneToday: Int,
    totalHabits: Int,
    workoutsToday: Int,
    caloriesToday: Int,
    weeklyWaterLogs: List<WaterLogEntity>,
    habitChecks30Days: List<HabitCheckEntity>,
    recentWorkouts: List<WorkoutLogEntity>,
    modifier: Modifier = Modifier,
    onOpenFullAnalytics: (() -> Unit)? = null
) {
    val palette = LocalRuhZenaPalette.current
    val reducedMotion = LocalReducedMotion.current
    var focusStream by remember { mutableStateOf(TelemetryStreamFocus.ALL) }
    var selectedDayIdx by remember { mutableIntStateOf(6) }

    val daySlots = remember(isBn) {
        val keyFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val shortFmt = SimpleDateFormat("EEE", Locale.US)
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -6)
        (0..6).map {
            val key = keyFmt.format(cal.time)
            val labelEn = shortFmt.format(cal.time).take(3)
            val labelBn = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SATURDAY -> "শনি"
                Calendar.SUNDAY -> "রবি"
                Calendar.MONDAY -> "সোম"
                Calendar.TUESDAY -> "মঙ্গল"
                Calendar.WEDNESDAY -> "বুধ"
                Calendar.THURSDAY -> "বৃহঃ"
                else -> "শুক্র"
            }
            cal.add(Calendar.DAY_OF_YEAR, 1)
            key to (if (isBn) labelBn else labelEn)
        }
    }

    val telemetryPoints: List<DayTelemetryPoint> = remember(
        daySlots, weeklyWaterLogs, habitChecks30Days, recentWorkouts,
        waterMlToday, habitsDoneToday, totalHabits, workoutsToday, caloriesToday, hydrationGoalMl
    ) {
        val waterByDay = weeklyWaterLogs.groupBy { it.dateKey }.mapValues { (_, list) -> list.sumOf { it.amountMl } }
        val habitsByDay = habitChecks30Days.groupBy { it.dateKey }.mapValues { (_, list) -> list.map { it.habitId }.toSet().size }
        val workoutsByDay = recentWorkouts.groupBy { it.dateKey }.mapValues { (_, list) -> list.sumOf { it.durationMinutes } }
        val safeWaterGoal = hydrationGoalMl.coerceAtLeast(1500).toFloat()
        val safeHabits = totalHabits.coerceAtLeast(1).toFloat()

        daySlots.mapIndexed { idx, (key, label) ->
            val isToday = idx == 6
            val ml = if (isToday) maxOf(waterMlToday, waterByDay[key] ?: 0) else (waterByDay[key] ?: 0)
            val done = if (isToday) maxOf(habitsDoneToday, habitsByDay[key] ?: 0) else (habitsByDay[key] ?: 0)
            val rawMins = workoutsByDay[key] ?: 0
            val mins = if (isToday && rawMins == 0 && workoutsToday > 0) workoutsToday * 20 else rawMins

            val wNorm = (ml / safeWaterGoal).coerceIn(0f, 1f)
            val hNorm = (done / safeHabits).coerceIn(0f, 1f)
            val wkNorm = (mins / 30f).coerceIn(0f, 1f)
            val calBoost = if (isToday && caloriesToday > 0) 0.10f else 0f
            val balNorm = (wNorm * 0.38f + hNorm * 0.38f + wkNorm * 0.24f + calBoost).coerceIn(0f, 1f)

            DayTelemetryPoint(
                dateKey = key,
                label = label,
                waterMl = ml,
                waterNorm = wNorm,
                habitsDone = done,
                habitsNorm = hNorm,
                workoutMins = mins,
                workoutNorm = wkNorm,
                balanceScore = (balNorm * 100f).toInt(),
                balanceNorm = balNorm
            )
        }
    }

    val selectedPoint = telemetryPoints.getOrElse(selectedDayIdx) { telemetryPoints.last() }
    val todayPoint = telemetryPoints.last()

    // Smooth one-shot left-to-right reveal on initial mount (never resets while scrolling)
    val drawProgress = remember { Animatable(if (reducedMotion) 1f else 0f) }
    LaunchedEffect(Unit) {
        if (reducedMotion) {
            drawProgress.snapTo(1f)
        } else if (drawProgress.value < 1f) {
            drawProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
    }

    // Static soft glow halo on selected telemetry node (avoids continuous 60fps Home redraws)
    val pulseRadius = 1.18f

    val animatedWaterRing by animateFloatAsState(
        targetValue = todayPoint.waterNorm,
        animationSpec = tween(720, easing = FastOutSlowInEasing),
        label = "ringWater"
    )
    val animatedHabitRing by animateFloatAsState(
        targetValue = todayPoint.habitsNorm,
        animationSpec = tween(820, easing = FastOutSlowInEasing),
        label = "ringHabit"
    )
    val animatedWorkoutRing by animateFloatAsState(
        targetValue = todayPoint.workoutNorm,
        animationSpec = tween(920, easing = FastOutSlowInEasing),
        label = "ringWorkout"
    )

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_digital_analytics_card"),
        elevated = true,
        accentBorder = true
    ) {
        // Unified Futuristic Header with Animated Concentric Vitality Orb
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Animated Concentric 3-Stream Vitality Ring Orb
                Box(
                    modifier = Modifier.size(52.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 4.2.dp.toPx()
                        val trackColor = palette.textMuted.copy(alpha = 0.16f)

                        fun drawConcentricRing(inset: Float, progress: Float, color: Color) {
                            val diameter = (size.minDimension - inset * 2f).coerceAtLeast(8f)
                            val tl = Offset(inset, inset)
                            val arcSize = Size(diameter, diameter)
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = tl,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                            drawArc(
                                color = color,
                                startAngle = -90f,
                                sweepAngle = (progress.coerceIn(0.03f, 1f) * 360f),
                                useCenter = false,
                                topLeft = tl,
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round)
                            )
                        }

                        drawConcentricRing(3.dp.toPx(), animatedWaterRing, palette.sky)
                        drawConcentricRing(9.dp.toPx(), animatedHabitRing, palette.accentSoft)
                        drawConcentricRing(15.dp.toPx(), animatedWorkoutRing, palette.gold)
                    }
                    Text(
                        text = "${todayPoint.balanceScore}",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        ),
                        color = palette.textPrimary
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Insights,
                            contentDescription = null,
                            tint = palette.accentSoft,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (isBn) "ইউনিফাইড অ্যানালিটিক্স" else "Unified Live Analytics",
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (isBn) {
                            "পানি • অভ্যাস • ব্যায়াম — এক পর্দায় সব ডেটা"
                        } else {
                            "Hydration • Habits • Workouts • Score in one view"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (onOpenFullAnalytics != null) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    palette.accentPrimary.copy(alpha = 0.22f),
                                    palette.gold.copy(alpha = 0.20f)
                                )
                            )
                        )
                        .border(0.9.dp, palette.borderAccent, RoundedCornerShape(50))
                        .clickable(onClick = onOpenFullAnalytics)
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("home_my_day_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isBn) "সম্পূর্ণ" else "Full",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentSoft,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = if (isBn) "সম্পূর্ণ ড্যাশবোর্ড" else "Open full analytics",
                        tint = palette.gold,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Stream Spotlight Legend (ALL streams live by default, tap any dot to spotlight)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StreamLegendPill(
                label = if (isBn) "সব" else "All",
                dotColor = palette.amber,
                selected = focusStream == TelemetryStreamFocus.ALL,
                onClick = { focusStream = TelemetryStreamFocus.ALL },
                modifier = Modifier.weight(0.85f).testTag("home_graph_tab_balance")
            )
            StreamLegendPill(
                label = if (isBn) "পানি" else "Water",
                dotColor = palette.sky,
                selected = focusStream == TelemetryStreamFocus.HYDRATION,
                onClick = {
                    focusStream = if (focusStream == TelemetryStreamFocus.HYDRATION) {
                        TelemetryStreamFocus.ALL
                    } else TelemetryStreamFocus.HYDRATION
                },
                modifier = Modifier.weight(1f).testTag("home_graph_tab_hydration")
            )
            StreamLegendPill(
                label = if (isBn) "অভ্যাস" else "Habits",
                dotColor = palette.accentSoft,
                selected = focusStream == TelemetryStreamFocus.HABITS,
                onClick = {
                    focusStream = if (focusStream == TelemetryStreamFocus.HABITS) {
                        TelemetryStreamFocus.ALL
                    } else TelemetryStreamFocus.HABITS
                },
                modifier = Modifier.weight(1f).testTag("home_graph_tab_habits")
            )
            StreamLegendPill(
                label = if (isBn) "ব্যায়াম" else "Workout",
                dotColor = palette.gold,
                selected = focusStream == TelemetryStreamFocus.WORKOUTS,
                onClick = {
                    focusStream = if (focusStream == TelemetryStreamFocus.WORKOUTS) {
                        TelemetryStreamFocus.ALL
                    } else TelemetryStreamFocus.WORKOUTS
                },
                modifier = Modifier.weight(1.1f).testTag("home_graph_tab_workouts")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        val stageShape = remember { RoundedCornerShape(16.dp) }
        val stageBgBrush = remember(palette) {
            Brush.verticalGradient(
                listOf(
                    palette.voidBg.copy(alpha = if (palette.isLight) 0.72f else 0.86f),
                    palette.surfaceBg.copy(alpha = if (palette.isLight) 0.55f else 0.70f)
                )
            )
        }

        // Holographic Multi-Stream Telemetry Wave Stage (zero per-frame Path/Brush allocations via drawWithCache)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .clip(stageShape)
                .background(stageBgBrush)
                .border(0.9.dp, palette.borderAccent.copy(alpha = 0.36f), stageShape)
                .padding(horizontal = 12.dp, vertical = 12.dp)
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithCache {
                        val padX = 12f
                        val padTop = 10f
                        val padBottom = 10f
                        val plotW = (size.width - padX * 2f).coerceAtLeast(10f)
                        val plotH = (size.height - padTop - padBottom).coerceAtLeast(10f)
                        val gridColor = palette.textMuted.copy(alpha = 0.14f)

                        fun buildStream(values: List<Float>, color: Color, alphaMultiplier: Float): Triple<List<Offset>, Pair<Path, Path>, Brush> {
                            val pts = List(values.size) { idx ->
                                val x = padX + (plotW * idx / 6f)
                                val y = padTop + plotH * (1f - values[idx].coerceIn(0f, 1f))
                                Offset(x, y)
                            }
                            val curvePath = Path().apply {
                                if (pts.isNotEmpty()) {
                                    moveTo(pts.first().x, pts.first().y)
                                    for (i in 0 until pts.size - 1) {
                                        val p0 = pts[i]
                                        val p1 = pts[i + 1]
                                        val cx = (p0.x + p1.x) * 0.5f
                                        cubicTo(cx, p0.y, cx, p1.y, p1.x, p1.y)
                                    }
                                }
                            }
                            val fillPath = Path().apply {
                                if (pts.isNotEmpty()) {
                                    addPath(curvePath)
                                    lineTo(pts.last().x, padTop + plotH)
                                    lineTo(pts.first().x, padTop + plotH)
                                    close()
                                }
                            }
                            val fillBrush = Brush.verticalGradient(
                                colors = listOf(
                                    color.copy(alpha = 0.28f * alphaMultiplier),
                                    color.copy(alpha = 0.02f * alphaMultiplier)
                                ),
                                startY = padTop,
                                endY = padTop + plotH
                            )
                            return Triple(pts, curvePath to fillPath, fillBrush)
                        }

                        val waterAlpha = if (focusStream == TelemetryStreamFocus.ALL || focusStream == TelemetryStreamFocus.HYDRATION) 1f else 0.18f
                        val habitAlpha = if (focusStream == TelemetryStreamFocus.ALL || focusStream == TelemetryStreamFocus.HABITS) 1f else 0.18f
                        val workoutAlpha = if (focusStream == TelemetryStreamFocus.ALL || focusStream == TelemetryStreamFocus.WORKOUTS) 1f else 0.18f

                        val workoutGeom = buildStream(telemetryPoints.map { it.workoutNorm }, palette.gold, workoutAlpha)
                        val habitGeom = buildStream(telemetryPoints.map { it.habitsNorm }, palette.accentSoft, habitAlpha)
                        val waterGeom = buildStream(telemetryPoints.map { it.waterNorm }, palette.sky, waterAlpha)

                        val workoutStrokeW = if (focusStream == TelemetryStreamFocus.WORKOUTS) 3.4f else 2.4f
                        val habitStrokeW = if (focusStream == TelemetryStreamFocus.HABITS) 3.4f else 2.6f
                        val waterStrokeW = if (focusStream == TelemetryStreamFocus.HYDRATION) 3.4f else 2.6f

                        val workoutHaloStroke = Stroke(width = workoutStrokeW * 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val workoutCoreStroke = Stroke(width = workoutStrokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val habitHaloStroke = Stroke(width = habitStrokeW * 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val habitCoreStroke = Stroke(width = habitStrokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val waterHaloStroke = Stroke(width = waterStrokeW * 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val waterCoreStroke = Stroke(width = waterStrokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        val nodeStroke = Stroke(width = 2.4f)

                        val fillWorkout = focusStream == TelemetryStreamFocus.WORKOUTS
                        val fillHabit = focusStream == TelemetryStreamFocus.HABITS || focusStream == TelemetryStreamFocus.ALL
                        val fillWater = focusStream == TelemetryStreamFocus.HYDRATION

                        onDrawBehind {
                            for (g in 0..3) {
                                val gy = padTop + plotH * (g / 3f)
                                drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                            }
                            for (v in 0..6) {
                                val gx = padX + (plotW * v / 6f)
                                drawLine(
                                    color = if (v == selectedDayIdx) palette.accentSoft.copy(alpha = 0.30f) else gridColor.copy(alpha = 0.55f),
                                    start = Offset(gx, padTop),
                                    end = Offset(gx, padTop + plotH),
                                    strokeWidth = if (v == selectedDayIdx) 1.8f else 0.8f
                                )
                            }

                            fun drawCachedStream(
                                geom: Triple<List<Offset>, Pair<Path, Path>, Brush>,
                                color: Color,
                                alphaMultiplier: Float,
                                haloStroke: Stroke,
                                coreStroke: Stroke,
                                fillArea: Boolean
                            ) {
                                val (pts, paths, fillBrush) = geom
                                if (pts.isEmpty()) return
                                val (curvePath, fillPath) = paths
                                if (fillArea) {
                                    drawPath(path = fillPath, brush = fillBrush)
                                }
                                drawPath(path = curvePath, color = color.copy(alpha = 0.24f * alphaMultiplier), style = haloStroke)
                                drawPath(path = curvePath, color = color.copy(alpha = alphaMultiplier), style = coreStroke)
                                val selPt = pts[selectedDayIdx.coerceIn(pts.indices)]
                                if (alphaMultiplier >= 0.7f) {
                                    drawCircle(color = color.copy(alpha = 0.26f * alphaMultiplier), radius = 10f * pulseRadius, center = selPt)
                                    drawCircle(color = palette.voidBg, radius = 5.2f, center = selPt)
                                    drawCircle(color = color.copy(alpha = alphaMultiplier), radius = 5.2f, center = selPt, style = nodeStroke)
                                }
                            }

                            clipRect(right = size.width * drawProgress.value) {
                                drawCachedStream(workoutGeom, palette.gold, workoutAlpha, workoutHaloStroke, workoutCoreStroke, fillWorkout)
                                drawCachedStream(habitGeom, palette.accentSoft, habitAlpha, habitHaloStroke, habitCoreStroke, fillHabit)
                                drawCachedStream(waterGeom, palette.sky, waterAlpha, waterHaloStroke, waterCoreStroke, fillWater)
                            }
                        }
                    }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Live Multi-Metric Inspector Bar for the Selected Day (ALL metrics at once)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(palette.blockBg.copy(alpha = 0.85f))
                .border(0.7.dp, palette.borderNeutral.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                .padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedPoint.label,
                style = MaterialTheme.typography.labelMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold
            )
            InspectorMetricChip(label = "${selectedPoint.waterMl}ml", color = palette.sky)
            InspectorMetricChip(label = "${selectedPoint.habitsDone}/${totalHabits.coerceAtLeast(1)}", color = palette.accentSoft)
            InspectorMetricChip(label = "${selectedPoint.workoutMins}m", color = palette.gold)
            InspectorMetricChip(label = "${selectedPoint.balanceScore}%", color = palette.amber)
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Interactive 7-Day Scrubber Strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            telemetryPoints.forEachIndexed { idx, pt ->
                val isSel = idx == selectedDayIdx
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSel) palette.accentContainer else Color.Transparent)
                        .border(
                            width = if (isSel) 0.9.dp else 0.dp,
                            color = if (isSel) palette.borderAccent else Color.Transparent,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedDayIdx = idx }
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pt.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSel) palette.accentSoft else palette.textMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun StreamLegendPill(
    label: String,
    dotColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) dotColor.copy(alpha = 0.16f) else palette.blockBg.copy(alpha = 0.65f))
            .border(
                width = if (selected) 1.dp else 0.6.dp,
                color = if (selected) dotColor.copy(alpha = 0.72f) else palette.borderNeutral.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .background(dotColor, CircleShape)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) palette.textPrimary else palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun InspectorMetricChip(
    label: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = color
        )
    }
}

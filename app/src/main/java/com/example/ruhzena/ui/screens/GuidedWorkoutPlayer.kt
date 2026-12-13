package com.example.ruhzena.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.ruhzena.core.ui.RuhZenaLoadingRing
import com.example.ruhzena.ui.exercises.YouTubeWorkoutResolver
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.core.ui.GlassFilterChip
import com.example.ruhzena.core.ui.SafeFullScreenDialog
import com.example.ruhzena.core.ui.StatusPillBadge
import com.example.ruhzena.media.WorkoutVideoDownloadState
import com.example.ruhzena.media.WorkoutVideoOfflineManager
import com.example.ruhzena.ui.exercises.ExerciseLibrary
import com.example.ruhzena.ui.exercises.WorkoutProgram
import com.example.ruhzena.ui.exercises.WorkoutVideoCatalog
import com.example.ruhzena.ui.exercises.WorkoutVideoStage
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalRuhZenaPalette
import kotlinx.coroutines.delay

/**
 * Video-first Guided Workout Phases:
 * 1. WATCH_DEMO — User watches the gender-matched YouTube or Offline HD demonstration video at their
 *    own pace (NO rushing countdown!) and taps "I'm Ready — Start Set" when ready.
 * 2. GET_READY — Short crisp 3-second launch countdown into active movement.
 * 3. ACTIVE_EXERCISE — Timed or rep-based work set with optional one-tap "Watch Demo (Pause Timer)".
 * 4. REST — Recovery countdown with Up Next video preview & pause-rest option.
 * 5. COMPLETED — Summary & automatic workout logging.
 */
private enum class GuidedPhase { WATCH_DEMO, GET_READY, ACTIVE_EXERCISE, REST, COMPLETED }

@Composable
fun GuidedWorkoutPreviewDialog(
    program: WorkoutProgram,
    isBn: Boolean,
    characterGender: String = "MALE",
    onDismiss: () -> Unit,
    onStartWorkout: () -> Unit
) {
    val context = LocalContext.current
    val palette = LocalRuhZenaPalette.current
    val isFemale = WorkoutVideoCatalog.isFemaleGender(characterGender)
    val genderKey = if (isFemale) "FEMALE" else "MALE"
    val downloadMap by WorkoutVideoOfflineManager.downloadStates.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        WorkoutVideoOfflineManager.refreshInventory(context)
    }

    val uniqueExerciseIds = remember(program.id) { program.stations.map { it.exerciseId }.distinct() }
    val downloadedCount = remember(downloadMap, uniqueExerciseIds, genderKey) {
        uniqueExerciseIds.count { id ->
            val key = WorkoutVideoOfflineManager.cacheKey(id, genderKey)
            downloadMap[key] is WorkoutVideoDownloadState.Downloaded ||
                WorkoutVideoOfflineManager.isDownloaded(context, id, genderKey)
        }
    }
    val anyDownloading = remember(downloadMap, uniqueExerciseIds, genderKey) {
        uniqueExerciseIds.any { id ->
            val key = WorkoutVideoOfflineManager.cacheKey(id, genderKey)
            downloadMap[key] is WorkoutVideoDownloadState.Downloading
        }
    }
    val allDownloaded = downloadedCount >= uniqueExerciseIds.size && uniqueExerciseIds.isNotEmpty()

    SafeFullScreenDialog(onDismissRequest = onDismiss) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = palette.voidBg
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusPillBadge(label = "${program.level} • ${program.accentTag}", accentColor = palette.gold)
                        StatusPillBadge(
                            label = if (isFemale) {
                                if (isBn) "নারী ভিডিও" else "Female Videos"
                            } else {
                                if (isBn) "পুরুষ ভিডিও" else "Male Videos"
                            },
                            accentColor = if (isFemale) Color(0xFFEC4899) else palette.accentSoft
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isBn) program.titleBn else program.titleEn,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = if (isBn) program.subtitleBn else program.subtitleEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )

                Spacer(modifier = Modifier.height(10.dp))
                GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = true, contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        PreviewStatMetric("${program.durationMinutes} min", if (isBn) "সময়" else "Duration")
                        PreviewStatMetric("~${program.estimatedKcal} kcal", if (isBn) "ক্যালোরি" else "Burn")
                        PreviewStatMetric("${program.stations.size}", if (isBn) "ব্যায়াম" else "Exercises")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // One-tap Offline Download Banner for the Entire Workout Program
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    accentBorder = allDownloaded,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (allDownloaded) {
                                    if (isBn) "সব ভিডিও অফলাইনে প্রস্তুত" else "All Videos Ready Offline"
                                } else if (anyDownloading) {
                                    if (isBn) "অফলাইন ভিডিও ডাউনলোড হচ্ছে..." else "Downloading Offline Videos..."
                                } else {
                                    if (isBn) "অফলাইনের জন্য সব ভিডিও সেভ করুন" else "Save All Demos for Offline"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = if (allDownloaded) palette.accentSoft else palette.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "$downloadedCount / ${uniqueExerciseIds.size} ${if (isBn) "ভিডিও সংরক্ষিত" else "videos saved offline"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (anyDownloading) {
                            RuhZenaLoadingRing(
                                progress = if (uniqueExerciseIds.isNotEmpty() && downloadedCount > 0) {
                                    (downloadedCount.toFloat() / uniqueExerciseIds.size.toFloat()).coerceIn(0f, 1f)
                                } else {
                                    null
                                },
                                size = 24.dp,
                                strokeWidth = 2.6.dp,
                                color = palette.gold,
                                trackColor = palette.borderNeutral.copy(alpha = 0.42f)
                            )
                        } else if (allDownloaded) {
                            Icon(
                                imageVector = Icons.Default.DownloadDone,
                                contentDescription = null,
                                tint = palette.accentSoft,
                                modifier = Modifier.size(24.dp)
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(palette.gold.copy(alpha = 0.16f))
                                    .border(0.9.dp, palette.gold.copy(alpha = 0.65f), RoundedCornerShape(999.dp))
                                    .clickable {
                                        WorkoutVideoOfflineManager.downloadProgramVideos(context, program, genderKey)
                                    }
                                    .padding(horizontal = 12.dp, vertical = 7.dp)
                                    .testTag("download_program_offline_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CloudDownload,
                                    contentDescription = if (isBn) "সব ডাউনলোড করুন" else "Download all",
                                    tint = palette.gold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isBn) "ডাউনলোড" else "Download All",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.gold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = if (isBn) "সেশনের ব্যায়াম তালিকা (প্রতিটি শুরুতে ভিডিও গাইড থাকবে)" else "Workout Sequence (Video Demo Before Each Move)",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.accentSoft
                )
                Spacer(modifier = Modifier.height(6.dp))

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(program.stations) { index, station ->
                        val ex = ExerciseLibrary.findById(station.exerciseId)
                        val exKey = WorkoutVideoOfflineManager.cacheKey(ex.id, genderKey)
                        val exState = downloadMap[exKey]
                        val isSavedOffline = exState is WorkoutVideoDownloadState.Downloaded ||
                            WorkoutVideoOfflineManager.isDownloaded(context, ex.id, genderKey)
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(palette.accentPrimary.copy(alpha = 0.16f), CircleShape)
                                            .border(0.8.dp, palette.accentPrimary.copy(alpha = 0.5f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.accentSoft
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (isBn) ex.nameBn else ex.nameEn,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.textPrimary
                                        )
                                        Text(
                                            text = if (isSavedOffline) {
                                                if (isBn) "অফলাইন ভিডিও প্রস্তুত" else "Offline HD video ready"
                                            } else {
                                                if (isBn) "YouTube ভিডিও ডেমো" else "YouTube video demo"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSavedOffline) palette.accentSoft else palette.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                val targetLabel = when {
                                    station.durationSec != null -> "${station.durationSec}s"
                                    station.targetReps != null -> "×${station.targetReps}"
                                    else -> "12 reps"
                                }
                                StatusPillBadge(label = targetLabel, accentColor = palette.gold)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                EmeraldActionButton(
                    text = if (isBn) "গাইডেড ওয়ার্কআউট শুরু করুন" else "START WORKOUT",
                    icon = Icons.Default.PlayArrow,
                    onClick = onStartWorkout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("start_guided_workout_button")
                )
                Spacer(modifier = Modifier.height(22.dp))
            }
        }
    }
}

@Composable
private fun PreviewStatMetric(value: String, label: String) {
    val palette = LocalRuhZenaPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFontFamily, fontWeight = FontWeight.Bold),
            color = palette.textPrimary
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textMuted)
    }
}

@Composable
fun GuidedWorkoutSessionDialog(
    program: WorkoutProgram,
    isBn: Boolean,
    characterGender: String = "MALE",
    onDismiss: () -> Unit,
    onCompleteWorkout: (title: String, exerciseCount: Int, durationMin: Int, kcal: Int) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalRuhZenaPalette.current
    val haptics = LocalHapticFeedback.current
    var stationIndex by remember(program.id) { mutableIntStateOf(0) }
    var phase by remember(program.id) { mutableStateOf(GuidedPhase.WATCH_DEMO) }
    var isPaused by remember(program.id) { mutableStateOf(false) }
    var autoSkipDemos by remember(program.id) { mutableStateOf(false) }
    var showFormTips by remember(program.id) { mutableStateOf(false) }
    var rewatchOverlayActive by remember(program.id) { mutableStateOf(false) }
    var countdownSec by remember(program.id) { mutableIntStateOf(3) }
    var workoutLogged by remember(program.id) { mutableStateOf(false) }

    val totalStations = program.stations.size
    val currentStation = program.stations[stationIndex.coerceIn(0, totalStations - 1)]
    val currentExercise = ExerciseLibrary.findById(currentStation.exerciseId)

    fun enterStation(index: Int) {
        stationIndex = index.coerceIn(0, totalStations - 1)
        showFormTips = false
        rewatchOverlayActive = false
        isPaused = false
        if (autoSkipDemos) {
            countdownSec = 3
            phase = GuidedPhase.GET_READY
        } else {
            // Give the user full unhurried time to watch the exercise video demonstration first!
            countdownSec = 0
            phase = GuidedPhase.WATCH_DEMO
        }
    }

    fun startQuickCountdownToSet() {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        countdownSec = 3
        phase = GuidedPhase.GET_READY
        isPaused = false
        rewatchOverlayActive = false
    }

    fun startActiveSetNow() {
        val st = program.stations[stationIndex]
        countdownSec = st.durationSec ?: 0
        phase = GuidedPhase.ACTIVE_EXERCISE
        isPaused = false
        showFormTips = false
        rewatchOverlayActive = false
    }

    fun moveToNextStationOrComplete(allowRest: Boolean = true) {
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        rewatchOverlayActive = false
        if (stationIndex >= totalStations - 1) {
            phase = GuidedPhase.COMPLETED
        } else if (allowRest && currentStation.restAfterSec > 0 && phase == GuidedPhase.ACTIVE_EXERCISE) {
            countdownSec = currentStation.restAfterSec
            phase = GuidedPhase.REST
            isPaused = false
        } else {
            enterStation(stationIndex + 1)
        }
    }

    // Timer ONLY ticks during GET_READY (3s), REST (unless paused to watch next demo), and timed ACTIVE_EXERCISE
    // NEVER ticks during WATCH_DEMO so the user has full calm time to watch the video!
    LaunchedEffect(phase, stationIndex, isPaused, rewatchOverlayActive) {
        if (isPaused || rewatchOverlayActive) return@LaunchedEffect
        val isTimedActive = phase == GuidedPhase.ACTIVE_EXERCISE && currentStation.durationSec != null
        val shouldTick = phase == GuidedPhase.GET_READY || phase == GuidedPhase.REST || isTimedActive
        while (shouldTick && !isPaused && !rewatchOverlayActive && countdownSec > 0) {
            delay(1000L)
            countdownSec -= 1
        }
        if (!isPaused && !rewatchOverlayActive && countdownSec == 0) {
            when (phase) {
                GuidedPhase.GET_READY -> startActiveSetNow()
                GuidedPhase.REST -> enterStation(stationIndex + 1)
                GuidedPhase.ACTIVE_EXERCISE -> if (currentStation.durationSec != null) {
                    moveToNextStationOrComplete(allowRest = true)
                }
                GuidedPhase.WATCH_DEMO, GuidedPhase.COMPLETED -> Unit
            }
        }
    }

    LaunchedEffect(phase) {
        if (phase == GuidedPhase.COMPLETED && !workoutLogged) {
            workoutLogged = true
            onCompleteWorkout(
                if (isBn) program.titleBn else program.titleEn,
                program.stations.size,
                program.durationMinutes,
                program.estimatedKcal
            )
        }
    }

    SafeFullScreenDialog(onDismissRequest = onDismiss) {
        BackHandler(onBack = onDismiss)
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = palette.voidBg
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize()
            ) {
                val compactPhone = maxHeight < 680.dp
                val ringSize = if (compactPhone) 104.dp else 124.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 20.dp)
                ) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isBn) program.titleBn else program.titleEn,
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (phase == GuidedPhase.COMPLETED) {
                                    if (isBn) "সম্পন্ন!" else "Session Completed"
                                } else {
                                    "${if (isBn) "ব্যায়াম" else "Exercise"} ${stationIndex + 1} / $totalStations"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accentSoft
                            )
                        }
                        if (phase != GuidedPhase.COMPLETED) {
                            GlassFilterChip(
                                label = if (isBn) "ডেমো স্কিপ" else "Auto-Skip",
                                selected = autoSkipDemos,
                                icon = Icons.Default.FastForward,
                                onClick = { autoSkipDemos = !autoSkipDemos },
                                modifier = Modifier.testTag("guided_auto_skip_demo_chip")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("guided_close_button")) {
                            Icon(Icons.Default.Close, contentDescription = "Exit workout", tint = palette.textSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    // Station Progress Segmented Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        for (i in 0 until totalStations) {
                            val barColor = when {
                                phase == GuidedPhase.COMPLETED || i < stationIndex -> palette.accentPrimary
                                i == stationIndex -> palette.gold
                                else -> palette.borderNeutral.copy(alpha = 0.45f)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(barColor)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    AnimatedContent(
                        targetState = phase to stationIndex,
                        transitionSpec = {
                            (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(240, easing = FastOutSlowInEasing)) { it / 10 } +
                                scaleIn(initialScale = 0.97f, animationSpec = tween(220))) togetherWith
                                (fadeOut(tween(150)) + slideOutHorizontally(tween(160)) { -it / 12 })
                        },
                        modifier = Modifier.weight(1f),
                        label = "workoutPhaseTransition"
                    ) { (activePhase, _) ->
                        Column(modifier = Modifier.fillMaxSize()) {
                            when (activePhase) {
                                // ==================== PHASE 1: WATCH VIDEO DEMO (NO RUSHING TIMER) ====================
                                GuidedPhase.WATCH_DEMO -> {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        StatusPillBadge(
                                            label = if (isBn) "ভিডিও প্রদর্শনী দেখুন • টাইমার বন্ধ" else "WATCH DEMONSTRATION • NO RUSH",
                                            accentColor = palette.gold
                                        )
                                        Text(
                                            text = if (isBn) currentExercise.nameBn else currentExercise.nameEn,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = palette.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        val targetDesc = when {
                                            currentStation.durationSec != null ->
                                                if (isBn) "লক্ষ্য: ${currentStation.durationSec} সেকেন্ড • বিশ্রাম ${currentStation.restAfterSec}সে"
                                                else "Target: ${currentStation.durationSec}s work • ${currentStation.restAfterSec}s rest"
                                            currentStation.targetReps != null ->
                                                if (isBn) "লক্ষ্য: ${currentStation.targetReps} বার • বিশ্রাম ${currentStation.restAfterSec}সে"
                                                else "Target: ${currentStation.targetReps} reps • ${currentStation.restAfterSec}s rest"
                                            else -> if (isBn) currentExercise.setsRepsBn else currentExercise.setsRepsEn
                                        }
                                        Text(
                                            text = targetDesc,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.accentSoft
                                        )

                                        // Full Gender-Matched YouTube / Offline HD Demonstration Player
                                        WorkoutVideoStage(
                                            exercise = currentExercise,
                                            characterGender = characterGender,
                                            autoPlay = true,
                                            showDownloadBar = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        // Key Form & Breathing Summary Card
                                        GlassCard(
                                            modifier = Modifier.fillMaxWidth(),
                                            contentPadding = PaddingValues(12.dp)
                                        ) {
                                            Text(
                                                text = if (isBn) "সঠিক ভঙ্গি ও শ্বাস-প্রশ্বাস" else "Key Form & Breathing",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = palette.accentSoft
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            (if (isBn) currentExercise.postureBn else currentExercise.postureEn).take(3).forEach { tip ->
                                                Text(
                                                    text = "• $tip",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textPrimary
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = if (isBn) currentExercise.breathingBn else currentExercise.breathingEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.gold
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 22.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (stationIndex > 0) {
                                            IconButton(
                                                onClick = { enterStation(stationIndex - 1) },
                                                modifier = Modifier
                                                    .size(48.dp)
                                                    .background(palette.surfaceBg, CircleShape)
                                                    .border(1.dp, palette.borderNeutral, CircleShape)
                                            ) {
                                                Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = palette.textPrimary)
                                            }
                                        }
                                        EmeraldActionButton(
                                            text = if (isBn) "আমি প্রস্তুত — ব্যায়াম শুরু করুন" else "I'm Ready — Start Exercise",
                                            icon = Icons.Default.PlayArrow,
                                            onClick = { startQuickCountdownToSet() },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("guided_ready_start_button")
                                        )
                                    }
                                }

                                // ==================== PHASE 2: QUICK 3-2-1 LAUNCH COUNTDOWN ====================
                                GuidedPhase.GET_READY -> {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        StatusPillBadge(
                                            label = if (isBn) "অবস্থান নিন" else "GET IN POSITION",
                                            accentColor = palette.gold
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = if (isBn) currentExercise.nameBn else currentExercise.nameEn,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = palette.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(18.dp))
                                        AnimatedCountdownRing(
                                            remainingSeconds = countdownSec,
                                            totalSeconds = 3,
                                            accentColor = palette.accentSoft,
                                            ringSize = ringSize + 18.dp
                                        )
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = if (isBn) currentExercise.breathingBn else currentExercise.breathingEn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 22.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        GlassFilterChip(
                                            label = if (isBn) "ভিডিও দেখুন" else "Watch Demo",
                                            selected = false,
                                            icon = Icons.Default.OndemandVideo,
                                            onClick = { phase = GuidedPhase.WATCH_DEMO },
                                            modifier = Modifier.weight(0.9f)
                                        )
                                        EmeraldActionButton(
                                            text = if (isBn) "এখনই শুরু" else "Start Now",
                                            icon = Icons.Default.PlayArrow,
                                            onClick = { startActiveSetNow() },
                                            modifier = Modifier
                                                .weight(1.2f)
                                                .testTag("guided_skip_ready_button")
                                        )
                                    }
                                }

                                // ==================== PHASE 3: ACTIVE EXERCISE SET ====================
                                GuidedPhase.ACTIVE_EXERCISE -> {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Smooth reference video stage (auto-plays immediately for continuous visual form guidance)
                                        WorkoutVideoStage(
                                            exercise = currentExercise,
                                            characterGender = characterGender,
                                            autoPlay = true,
                                            externalPaused = isPaused && !rewatchOverlayActive,
                                            showDownloadBar = true,
                                            onVideoPlaybackStarted = {
                                                // Pause workout timer automatically whenever user watches video mid-set
                                                rewatchOverlayActive = true
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        if (rewatchOverlayActive) {
                                            GlassCard(
                                                modifier = Modifier.fillMaxWidth(),
                                                accentBorder = true,
                                                contentPadding = PaddingValues(10.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = if (isBn) "ভিডিও দেখার সময় টাইমার বিরতিতে আছে" else "Timer paused while watching demo",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = palette.gold,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                    GlassFilterChip(
                                                        label = if (isBn) "সেট চালিয়ে যান" else "Resume Set",
                                                        selected = true,
                                                        icon = Icons.Default.PlayArrow,
                                                        onClick = {
                                                            rewatchOverlayActive = false
                                                            isPaused = false
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = if (isBn) currentExercise.nameBn else currentExercise.nameEn,
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = palette.textPrimary,
                                            textAlign = TextAlign.Center
                                        )

                                        val stationDur = currentStation.durationSec
                                        if (stationDur != null) {
                                            AnimatedCountdownRing(
                                                remainingSeconds = countdownSec,
                                                totalSeconds = stationDur.coerceAtLeast(1),
                                                accentColor = if (isPaused || rewatchOverlayActive) palette.gold else palette.accentSoft,
                                                ringSize = ringSize
                                            )
                                        } else {
                                            Text(
                                                text = "× ${currentStation.targetReps ?: 12}",
                                                style = MaterialTheme.typography.displayMedium.copy(
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = palette.gold
                                            )
                                            Text(
                                                text = if (isBn) "নিয়ন্ত্রিত ও সঠিক ভঙ্গিতে পুনরাবৃত্তি সম্পন্ন করুন" else "Complete target reps with clean controlled form",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textSecondary
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GlassFilterChip(
                                                label = if (isBn) "ভিডিও দেখুন (বিরতি)" else "Watch Demo (Pause)",
                                                selected = rewatchOverlayActive,
                                                icon = Icons.Default.OndemandVideo,
                                                onClick = { rewatchOverlayActive = !rewatchOverlayActive },
                                                modifier = Modifier.testTag("guided_watch_demo_pause_btn")
                                            )
                                            GlassFilterChip(
                                                label = if (isBn) "সঠিক ভঙ্গি" else "Form Tips",
                                                selected = showFormTips,
                                                icon = Icons.Default.Info,
                                                onClick = { showFormTips = !showFormTips }
                                            )
                                        }

                                        AnimatedVisibility(visible = showFormTips) {
                                            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                                                Text(
                                                    text = if (isBn) currentExercise.musclesBn else currentExercise.musclesEn,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = palette.accentSoft
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                (if (isBn) currentExercise.postureBn else currentExercise.postureEn).forEach { tip ->
                                                    Text("• $tip", style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                                                }
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "${if (isBn) "সহজ বিকল্প" else "Easier Option"}: ${if (isBn) currentExercise.easierAltBn else currentExercise.easierAltEn}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.gold
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(bottom = 22.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (stationIndex > 0) enterStation(stationIndex - 1)
                                            },
                                            enabled = stationIndex > 0,
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(palette.surfaceBg, CircleShape)
                                                .border(1.dp, palette.borderNeutral, CircleShape)
                                        ) {
                                            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = palette.textPrimary)
                                        }

                                        IconButton(
                                            onClick = {
                                                rewatchOverlayActive = false
                                                isPaused = !isPaused
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(palette.surfaceBg, CircleShape)
                                                .border(1.dp, palette.borderNeutral, CircleShape)
                                                .testTag("guided_pause_button")
                                        ) {
                                            Icon(
                                                imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                                contentDescription = if (isPaused) "Resume" else "Pause",
                                                tint = palette.gold
                                            )
                                        }

                                        val isFinalStation = stationIndex >= totalStations - 1
                                        EmeraldActionButton(
                                            text = if (isFinalStation) {
                                                if (isBn) "সম্পন্ন" else "Done"
                                            } else {
                                                if (isBn) "পরবর্তী" else "Next"
                                            },
                                            icon = if (isFinalStation) Icons.Default.Check else Icons.Default.SkipNext,
                                            onClick = { moveToNextStationOrComplete(allowRest = true) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("guided_done_next_button")
                                        )

                                        IconButton(
                                            onClick = { moveToNextStationOrComplete(allowRest = false) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(palette.surfaceBg, CircleShape)
                                                .border(1.dp, palette.borderNeutral, CircleShape)
                                        ) {
                                            Icon(Icons.Default.SkipNext, contentDescription = "Skip", tint = palette.textPrimary)
                                        }
                                    }
                                }

                                // ==================== PHASE 4: REST + UP NEXT VIDEO PREVIEW ====================
                                GuidedPhase.REST -> {
                                    val nextIdx = (stationIndex + 1).coerceAtMost(totalStations - 1)
                                    val nextSt = program.stations[nextIdx]
                                    val nextEx = ExerciseLibrary.findById(nextSt.exerciseId)

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .verticalScroll(rememberScrollState()),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        StatusPillBadge(
                                            label = if (isPaused) {
                                                if (isBn) "বিশ্রাম বিরতিতে" else "REST PAUSED"
                                            } else {
                                                if (isBn) "বিশ্রাম ও শ্বাস স্বাভাবিক করুন" else "TAKE A REST"
                                            },
                                            accentColor = palette.sky
                                        )
                                        AnimatedCountdownRing(
                                            remainingSeconds = countdownSec,
                                            totalSeconds = currentStation.restAfterSec.coerceAtLeast(countdownSec).coerceAtLeast(1),
                                            accentColor = palette.gold,
                                            ringSize = ringSize
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            GlassFilterChip(
                                                label = "+20s",
                                                selected = false,
                                                icon = Icons.Default.Add,
                                                onClick = { countdownSec += 20 },
                                                modifier = Modifier.testTag("guided_add_rest_button")
                                            )
                                            GlassFilterChip(
                                                label = if (isPaused) {
                                                    if (isBn) "চালু" else "Resume"
                                                } else {
                                                    if (isBn) "বিরতি" else "Pause"
                                                },
                                                selected = isPaused,
                                                icon = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                                onClick = { isPaused = !isPaused }
                                            )
                                            GlassFilterChip(
                                                label = if (isBn) "পরবর্তী দেখুন" else "Watch Next",
                                                selected = true,
                                                icon = Icons.Default.SkipNext,
                                                onClick = { enterStation(stationIndex + 1) },
                                                modifier = Modifier.testTag("guided_skip_rest_button")
                                            )
                                        }

                                        val nextStation = program.stations[nextIdx]
                                        val nextPreview = remember(nextEx.id, characterGender) {
                                            YouTubeWorkoutResolver.peekCachedOrFallback(context, nextEx, characterGender)
                                        }
                                        val nextThumbnailUrl = remember(nextPreview.youtubeId) {
                                            "https://img.youtube.com/vi/${nextPreview.youtubeId}/hqdefault.jpg"
                                        }
                                        val nextPrescription = remember(nextStation, isBn) {
                                            when {
                                                nextStation.durationSec != null -> "${nextStation.durationSec}s"
                                                nextStation.targetReps != null -> if (isBn) "${nextStation.targetReps} বার" else "${nextStation.targetReps} reps"
                                                else -> if (isBn) "১২ বার" else "12 reps"
                                            }
                                        }

                                        GlassCard(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("guided_rest_up_next_photo_card"),
                                            accentBorder = true,
                                            onClick = { enterStation(stationIndex + 1) }
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = if (isBn) "পরবর্তী ব্যায়াম (${nextIdx + 1}/$totalStations)" else "UP NEXT (${nextIdx + 1}/$totalStations)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = palette.accentSoft,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                StatusPillBadge(
                                                    label = nextPrescription,
                                                    accentColor = palette.gold
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = if (isBn) nextEx.nameBn else nextEx.nameEn,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = palette.textPrimary
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(16f / 9f)
                                                    .clip(RoundedCornerShape(16.dp))
                                                    .background(palette.blockBg)
                                                    .border(1.dp, palette.borderAccent.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.FitnessCenter,
                                                    contentDescription = null,
                                                    tint = palette.accentSoft.copy(alpha = 0.4f),
                                                    modifier = Modifier.size(44.dp)
                                                )
                                                AsyncImage(
                                                    model = nextThumbnailUrl,
                                                    contentDescription = if (isBn) nextEx.nameBn else nextEx.nameEn,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(
                                                            Brush.verticalGradient(
                                                                colors = listOf(
                                                                    Color.Transparent,
                                                                    Color.Black.copy(alpha = 0.65f)
                                                                )
                                                            )
                                                        )
                                                )
                                                Row(
                                                    modifier = Modifier
                                                        .align(Alignment.BottomStart)
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = if (isBn) nextEx.musclesBn else nextEx.musclesEn,
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Text(
                                                            text = (if (isBn) nextEx.postureBn.firstOrNull() else nextEx.postureEn.firstOrNull())
                                                                ?: (if (isBn) nextEx.breathingBn else nextEx.breathingEn),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White.copy(alpha = 0.85f),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Surface(
                                                        shape = RoundedCornerShape(999.dp),
                                                        color = palette.accentPrimary.copy(alpha = 0.92f)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.PlayArrow,
                                                                contentDescription = null,
                                                                tint = palette.onAccent,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = if (isBn) "শুরু" else "Start",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = palette.onAccent,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(16.dp))
                                    }
                                }

                                // ==================== PHASE 5: COMPLETED ====================
                                GuidedPhase.COMPLETED -> {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(84.dp)
                                                .background(palette.accentPrimary.copy(alpha = 0.16f), CircleShape)
                                                .border(1.5.dp, palette.accentPrimary, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = palette.gold, modifier = Modifier.size(44.dp))
                                        }
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            text = if (isBn) "মাশাআল্লাহ! সেশন সম্পন্ন" else "Workout Completed!",
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = palette.textPrimary
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (isBn) "শরীর আল্লাহর আমানত। আজকের সেশনটি সংরক্ষিত হয়েছে।" else "Alhamdulillah — session saved to your local training log.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = palette.textSecondary,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceEvenly
                                            ) {
                                                PreviewStatMetric("${program.stations.size}", if (isBn) "ব্যায়াম" else "Exercises")
                                                PreviewStatMetric("${program.durationMinutes} min", if (isBn) "সময়" else "Minutes")
                                                PreviewStatMetric("~${program.estimatedKcal} kcal", if (isBn) "ক্যালোরি" else "Kcal")
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    EmeraldActionButton(
                                        text = if (isBn) "সম্পন্ন" else "Done",
                                        icon = Icons.Default.Check,
                                        onClick = onDismiss,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("guided_finish_done_button")
                                    )
                                    Spacer(modifier = Modifier.height(22.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AnimatedCountdownRing(
    remainingSeconds: Int,
    totalSeconds: Int,
    accentColor: Color,
    ringSize: Dp = 124.dp
) {
    val palette = LocalRuhZenaPalette.current
    val targetFraction = (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = 360f * targetFraction,
        animationSpec = tween(durationMillis = 420),
        label = "countdownSweep"
    )
    Box(
        modifier = Modifier.size(ringSize),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 8.dp.toPx()
            drawArc(
                color = palette.borderNeutral.copy(alpha = 0.25f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth)
            )
            drawArc(
                color = accentColor,
                startAngle = -90f,
                sweepAngle = animatedSweep,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
        }
        Text(
            text = "00:${remainingSeconds.toString().padStart(2, '0')}",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = accentColor
        )
    }
}

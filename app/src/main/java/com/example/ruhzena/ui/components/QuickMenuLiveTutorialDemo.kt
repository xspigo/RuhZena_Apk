package com.example.ruhzena.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ui.theme.LocalRuhZenaPalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Interactive + Auto-Playing Live Gesture Demonstration Stage for the Circular Quick Menu.
 * 1) Plays a real animated finger demonstration showing Hold -> Swipe Up -> Glide onto Meal Camera -> Release.
 * 2) Lets the user immediately grab & drag the mini AI button right inside the tutorial to try it live!
 */
@Composable
fun QuickMenuLiveTutorialDemo(
    shortcuts: List<PortalQuickLaunch>,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    val demoItems = remember(shortcuts) {
        val base = shortcuts.ifEmpty { PortalQuickLaunch.defaultUrgentShortcuts }
        base.take(6)
    }

    var isAutoPlaying by remember { mutableStateOf(true) }
    var autoReplayKey by remember { mutableIntStateOf(0) }
    var autoPhase by remember { mutableIntStateOf(0) } // 0=rest, 1=hold, 2=swipeUp, 3=glideToOrb, 4=released
    var userDragging by remember { mutableStateOf(false) }
    var userMenuOpen by remember { mutableStateOf(false) }
    var userFingerStagePos by remember { mutableStateOf<Offset?>(null) }
    var hoveredIdx by remember { mutableIntStateOf(-1) } // -1=none, 0..N-1=orb, -2=center settings
    var launchedLabel by remember { mutableStateOf<String?>(null) }

    val autoFingerX = remember { Animatable(0f) }
    val autoFingerY = remember { Animatable(0f) }
    val autoRingProgress = remember { Animatable(0f) }

    val primaryTargetIndex = remember(demoItems) {
        val mealIdx = demoItems.indexOf(PortalQuickLaunch.MEAL_SCANNER)
        if (mealIdx >= 0) mealIdx else 0
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .testTag("tutorial_live_gesture_stage")
    ) {
        val stageWidthPx = with(density) { maxWidth.toPx() }
        val stageHeightDp = 312.dp
        val stageHeightPx = with(density) { stageHeightDp.toPx() }
        val ringCenterX = stageWidthPx / 2f
        val ringCenterY = with(density) { 122.dp.toPx() }
        val ringRadiusPx = with(density) { 78.dp.toPx() }.coerceAtMost((stageWidthPx - with(density) { 112.dp.toPx() }) / 2f)
        val dockAiCenter = Offset(ringCenterX, stageHeightPx - with(density) { 30.dp.toPx() })

        val orbCenters = remember(demoItems, ringCenterX, ringCenterY, ringRadiusPx) {
            demoItems.indices.map { idx ->
                val rad = -PI / 2.0 + (2.0 * PI * idx / demoItems.size.coerceAtLeast(1))
                Offset(
                    x = ringCenterX + (ringRadiusPx * cos(rad)).toFloat(),
                    y = ringCenterY + (ringRadiusPx * sin(rad)).toFloat()
                )
            }
        }
        val ringCenterOffset = Offset(ringCenterX, ringCenterY)
        val targetOrbCenter = orbCenters.getOrElse(primaryTargetIndex) { ringCenterOffset }

        // Smooth looping Live Auto-Demonstration until the user touches to try it themselves
        LaunchedEffect(isAutoPlaying, autoReplayKey, dockAiCenter, targetOrbCenter) {
            if (!isAutoPlaying) return@LaunchedEffect
            while (isAutoPlaying) {
                launchedLabel = null
                hoveredIdx = -1
                autoPhase = 0
                autoRingProgress.snapTo(0f)
                autoFingerX.snapTo(dockAiCenter.x)
                autoFingerY.snapTo(dockAiCenter.y)
                delay(450L)

                // Phase 1: Hold AI button
                autoPhase = 1
                delay(420L)

                // Phase 2: Swipe upward -> Circular Quick Menu springs open
                autoPhase = 2
                autoRingProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                autoFingerY.animateTo(
                    targetValue = ringCenterY + (dockAiCenter.y - ringCenterY) * 0.35f,
                    animationSpec = tween(420, easing = FastOutSlowInEasing)
                )

                // Phase 3: Glide finger smoothly onto target orb (Meal Camera)
                autoPhase = 3
                val steps = 14
                val startX = autoFingerX.value
                val startY = autoFingerY.value
                for (s in 1..steps) {
                    val t = s / steps.toFloat()
                    autoFingerX.snapTo(startX + (targetOrbCenter.x - startX) * t)
                    autoFingerY.snapTo(startY + (targetOrbCenter.y - startY) * t)
                    if (s >= steps - 3) hoveredIdx = primaryTargetIndex
                    delay(26L)
                }
                hoveredIdx = primaryTargetIndex
                delay(650L)

                // Phase 4: Release -> Launched confirmation pulse!
                autoPhase = 4
                val launchedAction = demoItems[primaryTargetIndex]
                launchedLabel = if (isBn) launchedAction.titleBn else launchedAction.titleEn
                autoRingProgress.animateTo(0f, tween(240))
                hoveredIdx = -1
                delay(1350L)
            }
        }

        val liveRingScale by animateFloatAsState(
            targetValue = if (isAutoPlaying) {
                autoRingProgress.value
            } else if (userMenuOpen) {
                1f
            } else {
                0f
            },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "tutorialLiveRingScale"
        )

        val activeFingerPos: Offset? = when {
            !isAutoPlaying && userDragging -> userFingerStagePos
            isAutoPlaying && autoPhase in 1..3 -> Offset(autoFingerX.value, autoFingerY.value)
            else -> null
        }

        val liveStepBanner = when {
            launchedLabel != null -> if (isBn) "✓ খুলেছে: $launchedLabel!" else "✓ Opened $launchedLabel!"
            hoveredIdx >= 0 && hoveredIdx < demoItems.size -> {
                val item = demoItems[hoveredIdx]
                if (isBn) "ছেড়ে দিন • ${item.titleBn}" else "Release • ${item.titleEn}"
            }
            hoveredIdx == -2 -> if (isBn) "ছেড়ে দিন • সেটিংস" else "Release • Settings"
            !isAutoPlaying && userDragging -> if (isBn) "যেকোনো বৃত্তে আঙুল নিয়ে ছেড়ে দিন" else "Glide onto any circle & release"
            !isAutoPlaying -> if (isBn) "নিজে চেষ্টা করুন: AI বোতাম চেপে ওপরে স্লাইড করুন" else "Try it live: Hold & swipe up from AI below"
            autoPhase == 1 -> if (isBn) "১. নিচের AI বোতাম চেপে ধরুন..." else "1. Hold the AI emblem..."
            autoPhase == 2 -> if (isBn) "২. ওপরে স্লাইড করুন — বৃত্ত খুলে যাবে" else "2. Swipe up — circles bloom open"
            autoPhase == 3 -> {
                val targetName = if (isBn) demoItems[primaryTargetIndex].titleBn else demoItems[primaryTargetIndex].titleEn
                if (isBn) "৩. '$targetName' বৃত্তে আঙুল নিয়ে ছেড়ে দিন" else "3. Glide onto '$targetName' & release"
            }
            else -> if (isBn) "লাইভ ডেমো চলছে — নিজেও টেনে চেষ্টা করতে পারেন!" else "Live demo playing — or hold AI below to try!"
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Live step pill + mode toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedContent(
                    targetState = liveStepBanner,
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                    modifier = Modifier.weight(1f),
                    label = "liveDemoStepBanner"
                ) { text ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (launchedLabel != null) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF34D399),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Text(
                            text = text,
                            style = MaterialTheme.typography.labelMedium,
                            color = when {
                                launchedLabel != null -> Color(0xFF34D399)
                                hoveredIdx != -1 -> palette.gold
                                else -> Color(0xFFF8FAFC)
                            },
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                if (!isAutoPlaying) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.22f))
                            .clickable {
                                userDragging = false
                                userMenuOpen = false
                                userFingerStagePos = null
                                hoveredIdx = -1
                                launchedLabel = null
                                isAutoPlaying = true
                                autoReplayKey++
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("tutorial_replay_live_demo_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Replay,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (isBn) "ডেমো" else "Auto",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.gold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Interactive Live Phone Preview Stage
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(stageHeightDp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF0B1422),
                                Color(0xFF070D17)
                            )
                        )
                    )
                    .border(
                        width = 1.dp,
                        color = if (userDragging) palette.gold.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .pointerInput(orbCenters, ringCenterOffset, dockAiCenter) {
                        val hitRadiusPx = with(density) { 38.dp.toPx() }
                        val aiHitRadiusPx = with(density) { 46.dp.toPx() }
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val downPos = down.position
                            // Only start interactive drag when pressing near the mini AI orb or anywhere in lower dock
                            val startedOnAi = hypot(
                                downPos.x - dockAiCenter.x,
                                downPos.y - dockAiCenter.y
                            ) <= aiHitRadiusPx || downPos.y >= stageHeightPx - with(density) { 64.dp.toPx() }

                            if (!startedOnAi) return@awaitEachGesture

                            isAutoPlaying = false
                            launchedLabel = null
                            userDragging = true
                            userMenuOpen = true
                            userFingerStagePos = downPos
                            hoveredIdx = -1
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) break
                                change.consume()
                                val pos = change.position
                                userFingerStagePos = pos

                                // Hit test 6 orbital circles + center Settings orb
                                var bestHit = -1
                                var bestDist = hitRadiusPx
                                orbCenters.forEachIndexed { idx, center ->
                                    val d = hypot(pos.x - center.x, pos.y - center.y)
                                    if (d < bestDist) {
                                        bestDist = d
                                        bestHit = idx
                                    }
                                }
                                if (bestHit == -1) {
                                    val centerDist = hypot(pos.x - ringCenterOffset.x, pos.y - ringCenterOffset.y)
                                    if (centerDist < hitRadiusPx) {
                                        bestHit = -2
                                    }
                                }
                                if (bestHit != hoveredIdx) {
                                    hoveredIdx = bestHit
                                    if (bestHit != -1) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            }

                            // Release -> trigger live feedback!
                            val finalHit = hoveredIdx
                            userDragging = false
                            userFingerStagePos = null
                            if (finalHit >= 0 && finalHit < demoItems.size) {
                                val item = demoItems[finalHit]
                                launchedLabel = if (isBn) item.titleBn else item.titleEn
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            } else if (finalHit == -2) {
                                launchedLabel = if (isBn) "কুইক মেনু সেটিংস" else "Quick Menu Settings"
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            }
                            hoveredIdx = -1
                            userMenuOpen = false
                        }
                    }
            ) {
                // Luminous gesture trail from AI orb to current finger position
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Soft ambient radial glow behind the circular menu
                    if (liveRingScale > 0.05f) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    palette.gold.copy(alpha = 0.12f * liveRingScale),
                                    palette.accentPrimary.copy(alpha = 0.05f * liveRingScale),
                                    Color.Transparent
                                ),
                                center = ringCenterOffset,
                                radius = ringRadiusPx * 1.45f
                            ),
                            center = ringCenterOffset,
                            radius = ringRadiusPx * 1.45f
                        )
                    }
                    // Dashed swipe trail showing exact finger path
                    activeFingerPos?.let { finger ->
                        drawLine(
                            brush = Brush.linearGradient(
                                listOf(palette.accentSoft.copy(alpha = 0.45f), palette.gold.copy(alpha = 0.9f)),
                                start = dockAiCenter,
                                end = finger
                            ),
                            start = dockAiCenter,
                            end = finger,
                            strokeWidth = 5f,
                            cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    }
                }

                // Center Settings Orb (scales smoothly with ring expansion)
                if (liveRingScale > 0.05f) {
                    val centerHovered = hoveredIdx == -2
                    val centerScale = liveRingScale * if (centerHovered) 1.22f else 1f
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .zIndex(2f)
                            .offset {
                                IntOffset(
                                    (ringCenterOffset.x - with(density) { 30.dp.toPx() }).roundToInt(),
                                    (ringCenterOffset.y - with(density) { 26.dp.toPx() }).roundToInt()
                                )
                            }
                            .width(60.dp)
                            .graphicsLayer {
                                scaleX = centerScale
                                scaleY = centerScale
                                alpha = liveRingScale.coerceIn(0f, 1f)
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (centerHovered) palette.gold else Color(0xEE1E293B)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = null,
                                tint = if (centerHovered) Color(0xFF0A0E14) else palette.gold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = if (isBn) "সেটিংস" else "Settings",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = if (centerHovered) palette.gold else Color(0xFFCBD5E1),
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // 6 Floating Borderless Circular Orbs blooming radially from the AI orb!
                    demoItems.forEachIndexed { idx, action ->
                        val targetCenter = orbCenters[idx]
                        val curX = dockAiCenter.x + (targetCenter.x - dockAiCenter.x) * liveRingScale
                        val curY = dockAiCenter.y + (targetCenter.y - dockAiCenter.y) * liveRingScale
                        val isHovered = hoveredIdx == idx
                        val orbTint = when (action) {
                            PortalQuickLaunch.MEAL_SCANNER -> Color(0xFF34D399)
                            PortalQuickLaunch.QUICK_WATER -> Color(0xFF38BDF8)
                            PortalQuickLaunch.URGE_RESET -> palette.coral
                            else -> palette.gold
                        }
                        val itemScale = liveRingScale * if (isHovered) 1.25f else 1f
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .zIndex(if (isHovered) 3f else 1f)
                                .offset {
                                    IntOffset(
                                        (curX - with(density) { 36.dp.toPx() }).roundToInt(),
                                        (curY - with(density) { 26.dp.toPx() }).roundToInt()
                                    )
                                }
                                .width(72.dp)
                                .graphicsLayer {
                                    scaleX = itemScale
                                    scaleY = itemScale
                                    alpha = liveRingScale.coerceIn(0f, 1f)
                                }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .shadow(
                                        elevation = if (isHovered) 16.dp else 6.dp,
                                        shape = CircleShape,
                                        spotColor = orbTint.copy(alpha = 0.7f)
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        if (isHovered) orbTint else orbTint.copy(alpha = 0.24f)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = if (isHovered) Color(0xFF0A0E14) else orbTint,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isBn) action.titleBn else action.titleEn,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                                color = if (isHovered) orbTint else Color(0xFFF1F5F9),
                                fontWeight = if (isHovered) FontWeight.ExtraBold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (launchedLabel != null) {
                    // Celebratory feedback pill right in the center after release
                    Row(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .offset(y = (-24).dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color(0xFF0F2B23))
                            .border(1.dp, Color(0xFF34D399).copy(alpha = 0.7f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (isBn) "$launchedLabel চালু হয়েছে!" else "$launchedLabel Opened!",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFD1FAE5),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Mini Simulated Bottom Dock with Interactive Center AI Orb
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 10.dp)
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(21.dp))
                        .background(Color(0xE0141C2B))
                        .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(21.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(2) {
                            Box(
                                modifier = Modifier
                                    .size(width = 24.dp, height = 6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                            )
                        }
                        val aiPressed = activeFingerPos != null
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .scale(if (aiPressed) 1.14f else 1f)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(palette.accentPrimary, palette.gold)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "AI Demo Handle",
                                tint = Color(0xFF06111B),
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        repeat(2) {
                            Box(
                                modifier = Modifier
                                    .size(width = 24.dp, height = 6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.White.copy(alpha = 0.14f))
                            )
                        }
                    }
                }

                // Glowing Live Finger Pointer Cursor (visible during auto-play or live drag)
                activeFingerPos?.let { pos ->
                    Box(
                        modifier = Modifier
                            .zIndex(6f)
                            .offset {
                                IntOffset(
                                    (pos.x - with(density) { 18.dp.toPx() }).roundToInt(),
                                    (pos.y - with(density) { 18.dp.toPx() }).roundToInt()
                                )
                            }
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(palette.gold.copy(alpha = 0.28f))
                            .border(1.8.dp, palette.gold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

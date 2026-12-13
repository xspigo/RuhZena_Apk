package com.example.ruhzena.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.media.LocalRuhZenaSound
import com.example.ui.theme.LocalRuhZenaPalette
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

enum class DockDestination(val testTag: String) {
    HOME("nav_home"),
    DEEN("nav_spirituality"),
    AI("nav_ai"),
    LEARN("nav_learn"),
    LIFE("nav_life")
}

/**
 * Full customizable catalog of urgent & high-utility Quick Jump destinations.
 * Users can pick and reorder 4–8 active shortcuts right from Settings!
 */
enum class PortalQuickLaunch(
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val icon: ImageVector,
    val testTag: String,
    val isUrgentDefault: Boolean = false
) {
    MEAL_SCANNER(
        "Meal Camera", "খাবারের ছবি",
        "Auto-open camera to scan", "সরাসরি ক্যামেরা খুলবে",
        Icons.Default.CameraAlt, "portal_meal_scanner", isUrgentDefault = true
    ),
    CONTINUE_QURAN(
        "Continue Quran", "কুরআন পড়ুন",
        "Resume last ayah instantly", "শেষ আয়াত থেকে শুরু",
        Icons.Default.MenuBook, "portal_continue_quran", isUrgentDefault = true
    ),
    PRAYER_QIBLA(
        "Prayer & Qibla", "নামাজ ও কিবলা",
        "Live Salah times & compass", "নামাজের সময় ও কিবলা",
        Icons.Default.Explore, "portal_prayer_qibla", isUrgentDefault = true
    ),
    DAILY_DUAS(
        "Daily Duas", "দৈনিক দুআ",
        "Every daily life Sunnah Dua", "সকল দৈনন্দিন দুআ",
        Icons.Default.VolunteerActivism, "portal_daily_duas", isUrgentDefault = true
    ),
    TASBIH_3D(
        "Tasbih", "তাসবিহ",
        "Dhikr bead counter", "যিকির ও তাসবিহ",
        Icons.Default.RadioButtonChecked, "portal_tasbih", isUrgentDefault = true
    ),
    QUICK_WATER(
        "+250ml Water", "+২৫০ মি.লি. পানি",
        "Instant hydration log", "তাৎক্ষণিক পানি লগ",
        Icons.Default.WaterDrop, "portal_quick_water", isUrgentDefault = true
    ),
    URGE_RESET(
        "Calm Reset", "প্রশান্তি ও শ্বাস",
        "Emergency breathing calm", "জরুরি শ্বাস ও নিয়ন্ত্রণ",
        Icons.Default.Air, "portal_urge_reset"
    ),
    NEW_AI_CHAT(
        "New AI Chat", "নতুন এআই চ্যাট",
        "Start a fresh AI thread", "নতুন কথোপকথন শুরু",
        Icons.Default.AddComment, "portal_new_ai_chat"
    ),
    WORKOUTS_3D(
        "Workouts", "ব্যায়াম",
        "Video exercise guides & programs", "ভিডিও ব্যায়াম গাইড ও প্রোগ্রাম",
        Icons.Default.FitnessCenter, "portal_workouts"
    ),
    ARABIC_STUDIO(
        "Arabic Studio", "আরবি লেখা",
        "Alphabet & handwriting practice", "আরবি হরফ ও অনুশীলন",
        Icons.Default.Draw, "portal_arabic_studio"
    ),
    HABITS_JOURNAL(
        "Habits & Log", "অভ্যাস ও জার্নাল",
        "Daily streaks & reflection", "অভ্যাস ও জার্নাল",
        Icons.Default.CheckCircle, "portal_habits"
    ),
    HIFZ_COMPANION(
        "Hifz Loop", "হিফজ লুপ",
        "Ayah memorization repeater", "কুরআন মুখস্থ লুপ",
        Icons.Default.Repeat, "portal_hifz"
    ),
    STORIES(
        "Stories", "ইসলামী গল্প",
        "Detailed prophet stories", "নবীদের পূর্ণ গল্প",
        Icons.Default.AutoStories, "portal_stories"
    ),
    BOOKMARKS(
        "Bookmarks", "বুকমার্ক",
        "Saved verses & duas", "সংরক্ষিত আয়াত ও দুআ",
        Icons.Default.Bookmark, "portal_bookmarks"
    ),
    GLOBAL_SEARCH(
        "Instant Search", "দ্রুত খুঁজুন",
        "Find any Surah, Dua or topic", "সূরা, দুআ বা বিষয় খুঁজুন",
        Icons.Default.Search, "portal_global_search"
    );

    companion object {
        val defaultUrgentShortcuts: List<PortalQuickLaunch> =
            entries.filter { it.isUrgentDefault }

        fun fromCsv(csv: String?): List<PortalQuickLaunch> {
            if (csv.isNullOrBlank()) return defaultUrgentShortcuts
            val parsed = csv.split(',')
                .mapNotNull { token ->
                    val clean = token.trim()
                    entries.firstOrNull { it.name.equals(clean, ignoreCase = true) }
                }
                .distinct()
                .take(8)
            return if (parsed.size >= 3) parsed else defaultUrgentShortcuts
        }

        fun toCsv(list: List<PortalQuickLaunch>): String =
            list.distinct().take(8).joinToString(",") { it.name }
    }
}

/**
 * Shared gesture state connecting the center AI dock emblem and the Quick Jump Deck overlay.
 * Enables seamless 1-fluid motion: Hold/Swipe Up on AI emblem -> Glide finger over any shortcut -> Release to launch!
 */
@Stable
class QuickMenuGestureState {
    var isDragSelecting by mutableStateOf(false)
    var hoveredAction by mutableStateOf<PortalQuickLaunch?>(null)
    var isHoveringCustomize by mutableStateOf(false)
    val tileBounds = mutableStateMapOf<PortalQuickLaunch, Rect>()
    var customizeBounds by mutableStateOf<Rect?>(null)

    fun findActionAt(rootOffset: Offset): PortalQuickLaunch? {
        // 1. Exact hit inside a shortcut tile
        tileBounds.entries.firstOrNull { (_, rect) -> rect.contains(rootOffset) }?.let { return it.key }
        // 2. Generous 18px magnetic halo so thumb selection feels effortless
        val haloPx = 18f
        return tileBounds.entries.firstOrNull { (_, rect) ->
            rootOffset.x in (rect.left - haloPx)..(rect.right + haloPx) &&
                rootOffset.y in (rect.top - haloPx)..(rect.bottom + haloPx)
        }?.key
    }

    fun isAtCustomize(rootOffset: Offset): Boolean {
        val rect = customizeBounds ?: return false
        val haloPx = 18f
        return rootOffset.x in (rect.left - haloPx)..(rect.right + haloPx) &&
            rootOffset.y in (rect.top - haloPx)..(rect.bottom + haloPx)
    }

    fun clearDragState() {
        isDragSelecting = false
        hoveredAction = null
        isHoveringCustomize = false
    }
}

@Composable
fun rememberQuickMenuGestureState(): QuickMenuGestureState = remember { QuickMenuGestureState() }

/**
 * Symmetrical 5-Slot Brushed-Silver Liquid Glass Floating Navigation Dock.
 * Tap center emblem = open RuhZena AI;
 * Hold or swipe up -> glide finger to any Quick Jump tool (or center Settings) -> release to launch immediately!
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SanctuaryCompassDock(
    selected: DockDestination,
    portalExpanded: Boolean,
    onSelect: (DockDestination) -> Unit,
    onTogglePortal: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    gestureState: QuickMenuGestureState? = null,
    onQuickLaunch: (PortalQuickLaunch) -> Unit = {},
    onOpenQuickMenuSettings: () -> Unit = {}
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val haptics = LocalHapticFeedback.current

    val dockShape = remember { RoundedCornerShape(28.dp) }
    val dockBgBrush = remember(palette) {
        Brush.verticalGradient(listOf(palette.cardElevatedBg, palette.navBarBg))
    }
    val dockBorderBrush = remember(palette) {
        Brush.linearGradient(listOf(palette.borderAccent, palette.borderNeutral))
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
            .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .shadow(
                    elevation = if (palette.isLight) 6.dp else 8.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = if (palette.isLight) 0.14f else 0.45f),
                    spotColor = palette.accentPrimary.copy(alpha = 0.20f)
                )
                .clip(dockShape)
                .background(dockBgBrush)
                .border(
                    width = 1.dp,
                    brush = dockBorderBrush,
                    shape = dockShape
                )
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockTabSlot(
                label = if (isBn) "হোম" else "Home",
                selected = selected == DockDestination.HOME,
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home,
                onClick = {
                    if (portalExpanded) onTogglePortal(false)
                    onSelect(DockDestination.HOME)
                },
                modifier = Modifier
                    .weight(1f)
                    .tutorialTarget(TutorialTargetKeys.DOCK_HOME)
                    .testTag(DockDestination.HOME.testTag)
            )
            DockTabSlot(
                label = if (isBn) "দ্বীন" else "Deen",
                selected = selected == DockDestination.DEEN,
                selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                onClick = {
                    if (portalExpanded) onTogglePortal(false)
                    onSelect(DockDestination.DEEN)
                },
                modifier = Modifier
                    .weight(1f)
                    .tutorialTarget(TutorialTargetKeys.DOCK_DEEN)
                    .testTag(DockDestination.DEEN.testTag)
            )

            CenterAiEmblemTab(
                selected = selected == DockDestination.AI,
                portalExpanded = portalExpanded,
                gestureState = gestureState,
                onClick = {
                    if (portalExpanded) {
                        onTogglePortal(false)
                    } else {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSelect(DockDestination.AI)
                    }
                },
                onOpenPortalForDrag = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePortal(true)
                },
                onClosePortal = {
                    onTogglePortal(false)
                },
                onLaunchFromDrag = { action ->
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePortal(false)
                    onQuickLaunch(action)
                },
                onLaunchCustomizeFromDrag = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePortal(false)
                    onOpenQuickMenuSettings()
                },
                modifier = Modifier
                    .weight(1f)
                    .tutorialTarget(TutorialTargetKeys.DOCK_CENTER_AI)
                    .testTag(DockDestination.AI.testTag)
            )

            DockTabSlot(
                label = if (isBn) "শিক্ষা" else "Learn",
                selected = selected == DockDestination.LEARN,
                selectedIcon = Icons.Filled.School,
                unselectedIcon = Icons.Outlined.School,
                onClick = {
                    if (portalExpanded) onTogglePortal(false)
                    onSelect(DockDestination.LEARN)
                },
                modifier = Modifier
                    .weight(1f)
                    .tutorialTarget(TutorialTargetKeys.DOCK_LEARN)
                    .testTag(DockDestination.LEARN.testTag)
            )
            DockTabSlot(
                label = if (isBn) "জীবন" else "Life",
                selected = selected == DockDestination.LIFE,
                selectedIcon = Icons.Filled.SelfImprovement,
                unselectedIcon = Icons.Outlined.SelfImprovement,
                onClick = {
                    if (portalExpanded) onTogglePortal(false)
                    onSelect(DockDestination.LIFE)
                },
                modifier = Modifier
                    .weight(1f)
                    .tutorialTarget(TutorialTargetKeys.DOCK_LIFE)
                    .testTag(DockDestination.LIFE.testTag)
            )
        }
    }
}

@Composable
private fun CenterAiEmblemTab(
    selected: Boolean,
    portalExpanded: Boolean,
    gestureState: QuickMenuGestureState?,
    onClick: () -> Unit,
    onOpenPortalForDrag: () -> Unit,
    onClosePortal: () -> Unit,
    onLaunchFromDrag: (PortalQuickLaunch) -> Unit,
    onLaunchCustomizeFromDrag: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val sound = LocalRuhZenaSound.current
    val haptics = LocalHapticFeedback.current
    val isActive = selected || portalExpanded
    val iconScale by animateFloatAsState(
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "centerAiTabScale"
    )
    val tintColor = if (isActive) palette.accentSoft else palette.textSecondary
    val labelColor = if (isActive) palette.accentSoft else palette.textMuted

    val emblemOriginRef = remember { object { var origin = Offset.Zero } }
    val latestPortalExpanded by rememberUpdatedState(portalExpanded)
    val latestOnClick by rememberUpdatedState(onClick)
    val latestOnOpenPortalForDrag by rememberUpdatedState(onOpenPortalForDrag)
    val latestOnClosePortal by rememberUpdatedState(onClosePortal)
    val latestOnLaunchFromDrag by rememberUpdatedState(onLaunchFromDrag)
    val latestOnLaunchCustomizeFromDrag by rememberUpdatedState(onLaunchCustomizeFromDrag)

    val slotShape = remember { RoundedCornerShape(20.dp) }
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .onGloballyPositioned { coords ->
                emblemOriginRef.origin = coords.positionInRoot()
            }
            .clip(slotShape)
            .background(if (isActive) palette.accentContainer else Color.Transparent)
            .border(
                width = if (isActive) 1.dp else 0.dp,
                color = if (isActive) palette.borderAccent else Color.Transparent,
                shape = slotShape
            )
            .pointerInput(gestureState) {
                coroutineScope {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val downPos = down.position
                        var menuOpenedByThisGesture = false
                        var maxUpwardDrag = 0f
                        var cancelled = false
                        val wasAlreadyOpen = latestPortalExpanded

                        // Long-hold timer (210ms) pops open Quick Menu right under the finger
                        val holdJob = launch {
                            delay(210L)
                            if (!menuOpenedByThisGesture) {
                                menuOpenedByThisGesture = true
                                gestureState?.isDragSelecting = true
                                sound?.playFoldDropdown(opening = true)
                                latestOnOpenPortalForDrag()
                            }
                        }

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    break
                                }
                                val currentPos = change.position
                                val dy = currentPos.y - downPos.y
                                if (-dy > maxUpwardDrag) maxUpwardDrag = -dy

                                // Immediate swipe-up opens Quick Menu even faster than waiting 210ms
                                if (!menuOpenedByThisGesture && dy < -18f) {
                                    holdJob.cancel()
                                    menuOpenedByThisGesture = true
                                    gestureState?.isDragSelecting = true
                                    sound?.playFoldDropdown(opening = true)
                                    latestOnOpenPortalForDrag()
                                }

                                if (menuOpenedByThisGesture && gestureState != null) {
                                    change.consume()
                                    val rootFingerPos = emblemOriginRef.origin + currentPos
                                    val hit = gestureState.findActionAt(rootFingerPos)
                                    val hitCustomize = hit == null && gestureState.isAtCustomize(rootFingerPos)
                                    if (hit != gestureState.hoveredAction || hitCustomize != gestureState.isHoveringCustomize) {
                                        gestureState.hoveredAction = hit
                                        gestureState.isHoveringCustomize = hitCustomize
                                        if (hit != null || hitCustomize) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            sound?.playClick(pitch = 1.15f)
                                        }
                                    }
                                }
                            }
                        } catch (_: Throwable) {
                            cancelled = true
                        } finally {
                            holdJob.cancel()
                        }

                        if (cancelled) {
                            gestureState?.clearDragState()
                            return@awaitEachGesture
                        }

                        if (!menuOpenedByThisGesture) {
                            // Crisp quick tap -> open AI or close already-open Quick Menu
                            sound?.playClick(pitch = 1.08f)
                            latestOnClick()
                        } else {
                            val selectedAction = gestureState?.hoveredAction
                            val selectedCustomize = gestureState?.isHoveringCustomize == true
                            gestureState?.clearDragState()
                            when {
                                selectedAction != null -> {
                                    sound?.playClick(pitch = 1.2f)
                                    latestOnLaunchFromDrag(selectedAction)
                                }
                                selectedCustomize -> {
                                    sound?.playClick(pitch = 1.18f)
                                    latestOnLaunchCustomizeFromDrag()
                                }
                                maxUpwardDrag > 46f -> {
                                    // Finger dragged up into empty area without landing on a tile -> dismiss cleanly
                                    sound?.playFoldDropdown(opening = false)
                                    latestOnClosePortal()
                                }
                                wasAlreadyOpen -> {
                                    sound?.playFoldDropdown(opening = false)
                                    latestOnClosePortal()
                                }
                                else -> {
                                    // Pure hold in place without dragging -> keep menu open for tap selection!
                                }
                            }
                        }
                    }
                }
            }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (portalExpanded) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close Quick Jump",
                tint = tintColor,
                modifier = Modifier.size(22.dp).scale(iconScale)
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.ruhzena_emblem),
                contentDescription = "RuhZena AI (Hold & Slide Up for Quick Jump)",
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.tint(tintColor, BlendMode.SrcIn),
                modifier = Modifier.size(24.dp).scale(iconScale)
            )
        }
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = "AI",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
            ),
            color = labelColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DockTabSlot(
    label: String,
    selected: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val sound = LocalRuhZenaSound.current
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dockTabScale"
    )
    val slotShape = remember { RoundedCornerShape(20.dp) }
    Column(
        modifier = modifier
            .heightIn(min = 52.dp)
            .clip(slotShape)
            .background(if (selected) palette.accentContainer else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) palette.borderAccent else Color.Transparent,
                shape = slotShape
            )
            .clickable {
                sound?.playClick()
                onClick()
            }
            .padding(horizontal = 4.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else unselectedIcon,
            contentDescription = label,
            tint = if (selected) palette.accentSoft else palette.textSecondary,
            modifier = Modifier.size(22.dp).scale(iconScale)
        )
        Spacer(modifier = Modifier.height(1.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = if (selected) palette.accentSoft else palette.textMuted,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Borderless Circular Orbital Quick Menu anchored gracefully above the bottom AI emblem.
 * No box container and no outer borders — pure floating circular orbs with soft radial glow,
 * magnetic Hold + Swipe-Up -> Glide -> Release selection, 1-tap accessibility, and center Settings orb.
 */
@Composable
fun SanctuaryPortalOverlay(
    visible: Boolean,
    activeShortcuts: List<PortalQuickLaunch> = PortalQuickLaunch.defaultUrgentShortcuts,
    onDismiss: () -> Unit,
    onLaunch: (PortalQuickLaunch) -> Unit,
    onEditInSettings: () -> Unit = {},
    gestureState: QuickMenuGestureState? = null
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val haptics = LocalHapticFeedback.current
    val items = remember(activeShortcuts) {
        activeShortcuts.ifEmpty { PortalQuickLaunch.defaultUrgentShortcuts }.take(8)
    }
    val hoveredAction = gestureState?.hoveredAction
    val isHoveringCustomize = gestureState?.isHoveringCustomize == true
    val isDragSelecting = gestureState?.isDragSelecting == true

    DisposableEffect(visible) {
        onDispose {
            if (!visible) {
                gestureState?.tileBounds?.clear()
                gestureState?.customizeBounds = null
            }
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(150)),
        exit = fadeOut(tween(130))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = if (palette.isLight) 0.52f else 0.74f),
                            Color.Black.copy(alpha = if (palette.isLight) 0.68f else 0.86f)
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("sanctuary_portal_overlay"),
            contentAlignment = Alignment.BottomCenter
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = scaleIn(
                    initialScale = 0.72f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + slideInVertically(
                    initialOffsetY = { it / 3 },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) + fadeIn(tween(170)),
                exit = scaleOut(targetScale = 0.8f, animationSpec = tween(130)) + fadeOut(tween(120)),
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(start = 12.dp, end = 12.dp, top = 16.dp, bottom = 104.dp)
            ) {
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    val density = androidx.compose.ui.platform.LocalDensity.current
                    val compactPhone = maxWidth < 360.dp
                    val orbDiameter = if (compactPhone) 54.dp else 60.dp
                    val slotWidth = if (compactPhone) 76.dp else 84.dp
                    val slotHeight = orbDiameter + 24.dp
                    val maxSafeRadius = ((maxWidth - slotWidth - 8.dp) / 2f).coerceIn(92.dp, 134.dp)
                    val ringRadius = if (items.size <= 6) {
                        maxSafeRadius.coerceAtMost(122.dp)
                    } else {
                        maxSafeRadius.coerceAtMost(130.dp)
                    }
                    val ringBoxSize = (ringRadius * 2) + slotHeight + 12.dp

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Floating borderless status headline above the circular ring
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        ) {
                            if (hoveredAction != null) {
                                Text(
                                    text = if (isBn) "ছেড়ে দিন • ${hoveredAction.titleBn}" else "Release • ${hoveredAction.titleEn}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.gold,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isBn) hoveredAction.subtitleBn else hoveredAction.subtitleEn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE2E8F0),
                                    textAlign = TextAlign.Center
                                )
                            } else if (isHoveringCustomize) {
                                Text(
                                    text = if (isBn) "ছেড়ে দিন • কুইক মেনু সেটিংস" else "Release • Quick Menu Settings",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.gold,
                                    fontWeight = FontWeight.ExtraBold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isBn) "যেকোনো শর্টকাট বদলান বা সাজান" else "Customize & swap your circular tools",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFE2E8F0),
                                    textAlign = TextAlign.Center
                                )
                            } else {
                                Text(
                                    text = if (isBn) "কুইক মেনু" else "Quick Menu",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isDragSelecting) {
                                        if (isBn) "যেকোনো বৃত্তে আঙুল নিয়ে ছেড়ে দিন" else "Glide finger onto any circle & release"
                                    } else {
                                        if (isBn) "ট্যাপ করুন বা আঙুল স্লাইড করে খুলুন" else "Tap a circle or hold & slide from AI"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCBD5E1),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Pure Borderless 360° Circular Orbital Menu (NO box, NO borders)
                        Box(
                            modifier = Modifier
                                .size(width = (ringRadius * 2) + slotWidth + 8.dp, height = ringBoxSize),
                            contentAlignment = Alignment.Center
                        ) {
                            // Subtle soft ambient center halo (no lines, no borders)
                            Box(
                                modifier = Modifier
                                    .size(ringRadius * 1.45f)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                palette.gold.copy(alpha = 0.08f),
                                                palette.accentPrimary.copy(alpha = 0.04f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )

                            // Center circular Settings / Customize orb — crisp unclipped label, zIndex on top,
                            // accessible via BOTH direct 1-tap AND drag-glide release!
                            val customizeScale by animateFloatAsState(
                                targetValue = if (isHoveringCustomize) 1.20f else 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                ),
                                label = "portalCustomizeScale"
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .zIndex(4f)
                                    .widthIn(min = 76.dp)
                                    .heightIn(min = 72.dp)
                                    .scale(customizeScale)
                                    .onGloballyPositioned { coords ->
                                        gestureState?.customizeBounds = coords.boundsInRoot()
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onDismiss()
                                        onEditInSettings()
                                    }
                                    .padding(horizontal = 4.dp, vertical = 4.dp)
                                    .testTag("portal_edit_shortcuts_btn")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(if (compactPhone) 48.dp else 52.dp)
                                        .shadow(
                                            elevation = if (isHoveringCustomize) 20.dp else 12.dp,
                                            shape = CircleShape,
                                            spotColor = palette.gold.copy(alpha = if (isHoveringCustomize) 0.8f else 0.35f)
                                        )
                                        .clip(CircleShape)
                                        .background(
                                            Brush.radialGradient(
                                                colors = if (isHoveringCustomize) {
                                                    listOf(
                                                        palette.gold.copy(alpha = 0.95f),
                                                        palette.gold.copy(alpha = 0.65f)
                                                    )
                                                } else {
                                                    listOf(
                                                        Color(0xF02B3444),
                                                        Color(0xF012171F)
                                                    )
                                                }
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = if (isBn) "কুইক মেনু সেটিংস" else "Quick Menu Settings",
                                        tint = if (isHoveringCustomize) Color(0xFF0A0E14) else palette.gold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isBn) "সেটিংস" else "Settings",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isHoveringCustomize) palette.gold else Color(0xFFF1F5F9),
                                    fontWeight = if (isHoveringCustomize) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            // Floating circular shortcut orbs placed symmetrically around the circle (12 o'clock = Meal Camera!)
                            val radiusPx = with(density) { ringRadius.toPx() }
                            val count = items.size.coerceAtLeast(1)
                            items.forEachIndexed { index, action ->
                                val angleRad = -PI / 2.0 + (2.0 * PI * index / count)
                                val offsetX = (radiusPx * cos(angleRad)).roundToInt()
                                val offsetY = (radiusPx * sin(angleRad)).roundToInt()
                                val isHovered = hoveredAction == action

                                val orbScale by animateFloatAsState(
                                    targetValue = if (isHovered) 1.22f else 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    ),
                                    label = "portalOrbScale_${action.name}"
                                )
                                val accentTint = when (action) {
                                    PortalQuickLaunch.MEAL_SCANNER -> Color(0xFF34D399)
                                    PortalQuickLaunch.CONTINUE_QURAN,
                                    PortalQuickLaunch.PRAYER_QIBLA -> palette.gold
                                    PortalQuickLaunch.QUICK_WATER -> Color(0xFF38BDF8)
                                    PortalQuickLaunch.URGE_RESET -> palette.coral
                                    PortalQuickLaunch.NEW_AI_CHAT -> Color(0xFFA78BFA)
                                    PortalQuickLaunch.WORKOUTS_3D -> Color(0xFFFB923C)
                                    else -> Color(0xFFE2E8F0)
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .offset { IntOffset(offsetX, offsetY) }
                                        .width(slotWidth)
                                        .scale(orbScale)
                                        .onGloballyPositioned { coords ->
                                            gestureState?.tileBounds?.set(action, coords.boundsInRoot())
                                        }
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onLaunch(action)
                                        }
                                        .testTag(action.testTag)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(orbDiameter)
                                            .shadow(
                                                elevation = if (isHovered) 22.dp else 12.dp,
                                                shape = CircleShape,
                                                spotColor = accentTint.copy(alpha = if (isHovered) 0.85f else 0.45f)
                                            )
                                            .clip(CircleShape)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = if (isHovered) {
                                                        listOf(
                                                            accentTint.copy(alpha = 0.92f),
                                                            accentTint.copy(alpha = 0.62f)
                                                        )
                                                    } else {
                                                        listOf(
                                                            accentTint.copy(alpha = 0.24f),
                                                            Color(0xEE141A24)
                                                        )
                                                    }
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = action.icon,
                                            contentDescription = if (isBn) action.titleBn else action.titleEn,
                                            tint = if (isHovered) Color(0xFF0A0E14) else accentTint,
                                            modifier = Modifier.size(if (compactPhone) 24.dp else 26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = if (isBn) action.titleBn else action.titleEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isHovered) accentTint else Color.White,
                                        fontWeight = if (isHovered) FontWeight.ExtraBold else FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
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
    }
}

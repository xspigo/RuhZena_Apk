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
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.media.LocalRuhZenaSound
import com.example.ui.theme.LocalRuhZenaPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class DockDestination(val testTag: String) {
    HOME("nav_home"),
    DEEN("nav_spirituality"),
    AI("nav_ai"),
    LEARN("nav_learn"),
    LIFE("nav_life")
}

enum class PortalQuickLaunch(
    val titleEn: String,
    val titleBn: String,
    val icon: ImageVector,
    val testTag: String
) {
    ARABIC_STUDIO("Arabic Studio", "আরবি লেখা", Icons.Default.Draw, "portal_arabic_studio"),
    WORKOUTS_3D("Workouts", "ব্যায়াম", Icons.Default.FitnessCenter, "portal_workouts"),
    MEAL_SCANNER("Meal Scanner", "খাবার স্ক্যান", Icons.Default.CameraAlt, "portal_meal_scanner"),
    PRAYER_QIBLA("Prayer & Qibla", "নামাজ ও কিবলা", Icons.Default.Explore, "portal_prayer_qibla"),
    TASBIH_3D("Tasbih", "তাসবিহ", Icons.Default.RadioButtonChecked, "portal_tasbih"),
    HABITS_JOURNAL("Habits & Log", "অভ্যাস ও জার্নাল", Icons.Default.CheckCircle, "portal_habits")
}

/**
 * Symmetrical 5-Slot Brushed-Silver Liquid Glass Floating Navigation Dock.
 * Center AI slot displays the monochrome (colorless-tinted) RuhZena app logo mark
 * with "AI" directly below it, matching all other tabs' exact silver/slate color.
 * Tap = open RuhZena AI; Long-press or swipe up = open Radial Quick Jump Portal.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SanctuaryCompassDock(
    selected: DockDestination,
    portalExpanded: Boolean,
    onSelect: (DockDestination) -> Unit,
    onTogglePortal: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val haptics = LocalHapticFeedback.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = if (palette.isLight) 10.dp else 18.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = Color.Black.copy(alpha = if (palette.isLight) 0.14f else 0.55f),
                    spotColor = palette.accentPrimary.copy(alpha = 0.22f)
                )
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(
                            palette.cardElevatedBg,
                            palette.navBarBg
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            palette.borderAccent,
                            palette.borderNeutral
                        )
                    ),
                    shape = RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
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
                modifier = Modifier.weight(1f).testTag(DockDestination.HOME.testTag)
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
                modifier = Modifier.weight(1f).testTag(DockDestination.DEEN.testTag)
            )

            // Center Monochrome App-Logo Mark AI Tab (aligned flush with other tabs, zero extra color)
            AiLogoDockTabSlot(
                selected = selected == DockDestination.AI,
                portalExpanded = portalExpanded,
                onClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    if (portalExpanded) {
                        onTogglePortal(false)
                    } else {
                        onSelect(DockDestination.AI)
                    }
                },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onTogglePortal(!portalExpanded)
                },
                onSwipeUp = {
                    if (!portalExpanded) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        onTogglePortal(true)
                    }
                },
                onSwipeDown = {
                    if (portalExpanded) onTogglePortal(false)
                },
                modifier = Modifier.weight(1f).testTag(DockDestination.AI.testTag)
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
                modifier = Modifier.weight(1f).testTag(DockDestination.LEARN.testTag)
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
                modifier = Modifier.weight(1f).testTag(DockDestination.LIFE.testTag)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AiLogoDockTabSlot(
    selected: Boolean,
    portalExpanded: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSwipeUp: () -> Unit,
    onSwipeDown: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val sound = LocalRuhZenaSound.current
    val isActive = selected || portalExpanded
    val tintColor = if (isActive) palette.accentSoft else palette.textSecondary
    val labelColor = if (isActive) palette.accentSoft else palette.textMuted
    val iconScale by animateFloatAsState(
        targetValue = if (isActive) 1.12f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "aiLogoScale"
    )

    Column(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (isActive) palette.accentContainer else Color.Transparent)
            .border(
                width = if (isActive) 1.dp else 0.dp,
                color = if (isActive) palette.borderAccent else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .pointerInput(portalExpanded) {
                var totalDrag = 0f
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (totalDrag < -24f) onSwipeUp()
                        else if (totalDrag > 24f) onSwipeDown()
                        totalDrag = 0f
                    },
                    onDragCancel = { totalDrag = 0f }
                ) { _, dragAmount ->
                    totalDrag += dragAmount
                }
            }
            .combinedClickable(
                onClick = {
                    sound?.playClick(pitch = 1.08f)
                    onClick()
                },
                onLongClick = {
                    sound?.playFoldDropdown(opening = !portalExpanded)
                    onLongClick()
                }
            )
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
            // Exact RuhZena App Logo Mark rendered monochromatically (zero original colors, pure nav tint)
            Image(
                painter = painterResource(id = R.drawable.ruhzena_emblem),
                contentDescription = "RuhZena AI (Hold for Quick Jump)",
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
    Column(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) palette.accentContainer else Color.Transparent)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) palette.borderAccent else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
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
 * Spring-animated Radial Glass Portal Wheel overlay anchored above the center AI logo tab.
 */
@Composable
fun SanctuaryPortalOverlay(
    visible: Boolean,
    onDismiss: () -> Unit,
    onLaunch: (PortalQuickLaunch) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val haptics = LocalHapticFeedback.current

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(160))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (palette.isLight) 0.35f else 0.62f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("sanctuary_portal_overlay"),
            contentAlignment = Alignment.BottomCenter
        ) {
            Box(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(bottom = 94.dp)
                    .size(320.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.cardElevatedBg.copy(alpha = 0.94f))
                        .border(0.9.dp, palette.gold.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = if (isBn) "দ্রুত নেভিগেশন" else "Quick Jump",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.gold,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                val items = PortalQuickLaunch.entries
                val anglesDeg = listOf(168.0, 138.0, 108.0, 72.0, 42.0, 12.0)
                val radiusPx = 128.dp

                items.forEachIndexed { idx, action ->
                    val rad = anglesDeg[idx] * PI / 180.0
                    val xDp = (cos(rad) * radiusPx.value).dp
                    val yDp = (-sin(rad) * radiusPx.value - 18f).dp

                    AnimatedVisibility(
                        visible = visible,
                        enter = scaleIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(tween(160 + idx * 30)),
                        exit = scaleOut(tween(120)) + fadeOut(tween(120)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .offset { IntOffset(xDp.roundToPx(), yDp.roundToPx()) }
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(18.dp))
                                .clickable {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onLaunch(action)
                                }
                                .padding(4.dp)
                                .testTag(action.testTag)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .shadow(8.dp, CircleShape, spotColor = palette.accentPrimary)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(palette.cardElevatedBg, palette.surfaceBg)
                                        )
                                    )
                                    .border(1.1.dp, palette.borderAccent, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = if (isBn) action.titleBn else action.titleEn,
                                    tint = palette.accentSoft,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isBn) action.titleBn else action.titleEn,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

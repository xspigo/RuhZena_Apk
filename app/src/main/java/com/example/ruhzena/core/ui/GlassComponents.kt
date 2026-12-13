package com.example.ruhzena.core.ui

import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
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
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.LayoutModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.core.view.WindowCompat
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import com.example.ruhzena.media.LocalRuhZenaSound
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalRuhZenaPalette
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Subtle ambient futuristic aurora & geometric starlight backdrop rendered behind the main app
 * canvas. Automatically pauses motion when Reduced Motion is enabled and adapts luminance for
 * both Dark and Bright themes so text contrast remains razor sharp.
 */
@Composable
fun RuhZenaAuroraBackdrop(
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    Spacer(
        modifier = modifier
            .fillMaxSize()
            .drawWithCache {
                val w = size.width
                val h = size.height
                val alphaScale = if (palette.isLight) 0.55f else 1.0f

                val orb1Center = Offset(w * 0.85f, h * 0.16f)
                val orb1Radius = (w * 0.72f).coerceAtLeast(1f)
                val orb1Brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentPrimary.copy(alpha = 0.14f * alphaScale),
                        palette.accentSoft.copy(alpha = 0.05f * alphaScale),
                        Color.Transparent
                    ),
                    center = orb1Center,
                    radius = orb1Radius
                )

                val orb2Center = Offset(w * 0.18f, h * 0.78f)
                val orb2Radius = (w * 0.65f).coerceAtLeast(1f)
                val orb2Brush = Brush.radialGradient(
                    colors = listOf(
                        palette.gold.copy(alpha = 0.11f * alphaScale),
                        palette.amber.copy(alpha = 0.03f * alphaScale),
                        Color.Transparent
                    ),
                    center = orb2Center,
                    radius = orb2Radius
                )

                val motifCenter = Offset(w * 0.88f, h * 0.11f)
                val motifR = (w * 0.18f).coerceAtMost(140f)
                val latticeColor = palette.gold.copy(alpha = if (palette.isLight) 0.055f else 0.075f)
                val innerRingColor = palette.accentSoft.copy(alpha = if (palette.isLight) 0.045f else 0.06f)
                val starPath = Path().apply {
                    for (i in 0 until 8) {
                        val a = (i * PI / 4.0) + 0.12
                        val r = if (i % 2 == 0) motifR else motifR * 0.66f
                        val px = motifCenter.x + (r * cos(a)).toFloat()
                        val py = motifCenter.y + (r * sin(a)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                val outerStroke = Stroke(width = 1.2f)
                val innerStroke = Stroke(width = 1.0f)
                val starStroke = Stroke(width = 1.1f)

                onDrawBehind {
                    drawCircle(brush = orb1Brush, radius = orb1Radius, center = orb1Center)
                    drawCircle(brush = orb2Brush, radius = orb2Radius, center = orb2Center)
                    drawCircle(color = latticeColor, radius = motifR, center = motifCenter, style = outerStroke)
                    drawCircle(color = innerRingColor, radius = motifR * 0.66f, center = motifCenter, style = innerStroke)
                    drawPath(starPath, color = latticeColor, style = starStroke)
                }
            }
    )
}

/**
 * Zero-subcomposition tactile spring press-scale modifier built on Modifier.Node.
 * Animates directly in the graphicsLayer placement phase without recomposing the card or button
 * and without legacy Modifier.composed allocation overhead during LazyColumn scrolling.
 */
fun Modifier.pressBounceScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.965f
): Modifier = this.then(PressBounceElement(interactionSource, pressedScale))

private data class PressBounceElement(
    val interactionSource: MutableInteractionSource,
    val pressedScale: Float
) : ModifierNodeElement<PressBounceNode>() {
    override fun create(): PressBounceNode = PressBounceNode(interactionSource, pressedScale)

    override fun update(node: PressBounceNode) {
        node.updateParams(interactionSource, pressedScale)
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "pressBounceScale"
        properties["pressedScale"] = pressedScale
    }
}

private class PressBounceNode(
    private var interactionSource: MutableInteractionSource,
    private var pressedScale: Float
) : Modifier.Node(), LayoutModifierNode, CompositionLocalConsumerModifierNode {

    private val scaleAnim = Animatable(1f)
    private var collectJob: Job? = null

    fun updateParams(newSource: MutableInteractionSource, newPressedScale: Float) {
        pressedScale = newPressedScale
        if (interactionSource !== newSource) {
            interactionSource = newSource
            if (isAttached) restartCollection()
        }
    }

    override fun onAttach() {
        restartCollection()
    }

    override fun onDetach() {
        collectJob?.cancel()
        collectJob = null
    }

    private fun restartCollection() {
        collectJob?.cancel()
        collectJob = coroutineScope.launch {
            var activePresses = 0
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> activePresses++
                    is PressInteraction.Release, is PressInteraction.Cancel -> {
                        activePresses = (activePresses - 1).coerceAtLeast(0)
                    }
                    else -> return@collect
                }
                val reduced = currentValueOf(LocalReducedMotion)
                val target = if (activePresses > 0 && !reduced) pressedScale else 1f
                launch {
                    scaleAnim.animateTo(
                        targetValue = target,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    )
                }
            }
        }
    }

    override fun MeasureScope.measure(
        measurable: Measurable,
        constraints: Constraints
    ): MeasureResult {
        val placeable = measurable.measure(constraints)
        return layout(placeable.width, placeable.height) {
            val s = scaleAnim.value
            if (s == 1f) {
                // Zero offscreen hardware layer allocation while idle or scrolling!
                placeable.place(0, 0)
            } else {
                placeable.placeWithLayer(0, 0) {
                    scaleX = s
                    scaleY = s
                }
            }
        }
    }
}

/**
 * Silky 90Hz/120Hz GPU-accelerated circular loading & download ring.
 *
 * Unlike Material 3's CircularProgressIndicator (which collapses into a tiny stationary dot
 * at 0% progress or when system animator_duration_scale is disabled), this ring ALWAYS renders
 * a crisp visible track and a smoothly sweeping/rotating luminous arc.
 */
@Composable
fun RuhZenaLoadingRing(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    size: Dp = 22.dp,
    strokeWidth: Dp = 2.5.dp,
    color: Color = LocalRuhZenaPalette.current.gold,
    trackColor: Color = LocalRuhZenaPalette.current.borderNeutral.copy(alpha = 0.36f)
) {
    val reducedMotion = LocalReducedMotion.current
    val isIndeterminate = progress == null || progress <= 0.02f

    var spinAngle by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isIndeterminate, reducedMotion) {
        if (reducedMotion) return@LaunchedEffect
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dtSec = ((frameNanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.06f)
                    val degPerSec = if (isIndeterminate) 330f else 180f
                    spinAngle = (spinAngle + degPerSec * dtSec) % 360f
                }
                lastNanos = frameNanos
            }
        }
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (progress ?: 0f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "ruhzenaLoadingRingProgress"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                if (isIndeterminate && !reducedMotion) {
                    rotationZ = spinAngle
                }
            }
    ) {
        val strokePx = strokeWidth.toPx().coerceAtLeast(2f)
        val inset = strokePx / 2f
        val arcDiameter = (this.size.minDimension - strokePx).coerceAtLeast(4f)
        val topLeft = Offset(inset, inset)
        val arcSize = Size(arcDiameter, arcDiameter)
        val stroke = Stroke(width = strokePx, cap = StrokeCap.Round)

        // Subtle background track ring
        drawArc(
            color = trackColor,
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = stroke
        )

        if (isIndeterminate) {
            // Luminous 255-degree sweeping arc — NEVER collapses into a dot!
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = 255f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
        } else {
            // Determinate progress arc with minimum 32-degree visibility + subtle active pulse
            val sweep = (animatedProgress * 360f).coerceIn(32f, 360f)
            drawArc(
                color = color,
                startAngle = -90f,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke
            )
            if (animatedProgress < 0.99f && !reducedMotion) {
                // Orbiting secondary shimmer sliver so active download is unmistakable between chunks
                drawArc(
                    color = color.copy(alpha = 0.42f),
                    startAngle = spinAngle - 90f,
                    sweepAngle = 56f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx * 0.72f, cap = StrokeCap.Round)
                )
            }
        }
    }
}

/**
 * Crisp Brushed-Silver & Graphite Liquid-Glass Card with refined diagonal specular sheen
 * and crisp metallic refraction borders.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    accentBorder: Boolean = false,
    cornerRadius: Dp = 18.dp,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val bgBrush = remember(palette, elevated) {
        Brush.verticalGradient(
            colors = listOf(
                if (elevated) palette.cardElevatedBg else palette.cardBg,
                if (elevated) palette.cardBg else palette.surfaceBg
            )
        )
    }
    val topHighlightColor = remember(palette, accentBorder) {
        (if (accentBorder) palette.accentSoft else palette.highlightTop).copy(
            alpha = if (palette.isLight) 0.55f else 0.34f
        )
    }
    val borderColor = remember(palette, accentBorder) {
        if (accentBorder) palette.borderAccent else palette.borderNeutral
    }

    val cardModifier = if (onClick != null) {
        val sound = LocalRuhZenaSound.current
        val interactionSource = remember { MutableInteractionSource() }
        modifier
            .pressBounceScale(interactionSource, pressedScale = 0.985f)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = palette.accentPrimary.copy(alpha = 0.16f)),
                onClick = {
                    sound?.playClick()
                    onClick()
                }
            )
    } else {
        modifier
    }

    Column(
        modifier = cardModifier
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val cr = androidx.compose.ui.geometry.CornerRadius(radiusPx, radiusPx)
                val insetX = radiusPx * 0.6f
                val strokePx = 1.dp.toPx()
                onDrawBehind {
                    drawRoundRect(brush = bgBrush, cornerRadius = cr)
                    drawLine(
                        color = topHighlightColor,
                        start = Offset(insetX, strokePx * 0.7f),
                        end = Offset((size.width - insetX).coerceAtLeast(insetX), strokePx * 0.7f),
                        strokeWidth = strokePx
                    )
                }
            }
            .border(width = if (accentBorder) 1.1.dp else 0.9.dp, color = borderColor, shape = shape)
            .padding(contentPadding),
        content = content
    )
}

data class SegmentedTabItem<T>(
    val value: T,
    val label: String,
    val testTag: String = ""
)

data class FoldedDropdownOption<T>(
    val value: T,
    val label: String,
    val subtitle: String = "",
    val icon: ImageVector? = null,
    val testTag: String = ""
)

/**
 * 3D Folded-Page Falling Dropdown Selector.
 * Replaces cluttered horizontal sliding tab strips with an origami/folded-page unfolding cascade:
 * each option swings down sequentially from its top crease (`rotationX = -86° -> 0°`) with spring physics.
 */
@Composable
fun <T> FoldedPageDropdown(
    options: List<FoldedDropdownOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    sectionLabel: String = "",
    triggerTestTag: String = "folded_dropdown_trigger"
) {
    val palette = LocalRuhZenaPalette.current
    val sound = LocalRuhZenaSound.current
    val reducedMotion = LocalReducedMotion.current
    val density = LocalDensity.current
    var expanded by remember { mutableStateOf(false) }
    var triggerWindowPos by remember { mutableStateOf(Offset.Zero) }
    var triggerSize by remember { mutableStateOf(IntSize.Zero) }

    val selectedOption = remember(options, selected) {
        options.firstOrNull { it.value == selected } ?: options.firstOrNull()
    }
    val chevronAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dropdownChevron"
    )
    val closedShape = RoundedCornerShape(16.dp)
    val openTopShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 0.dp, bottomEnd = 0.dp)

    @Composable
    fun TriggerBarContent(
        isExpandedBar: Boolean,
        barModifier: Modifier,
        onToggle: () -> Unit
    ) {
        Surface(
            onClick = onToggle,
            shape = if (isExpandedBar) openTopShape else closedShape,
            color = palette.cardElevatedBg,
            border = BorderStroke(
                width = if (isExpandedBar) 1.25.dp else 1.dp,
                color = if (isExpandedBar) palette.borderAccent else palette.borderNeutral
            ),
            modifier = barModifier
                .fillMaxWidth()
                .minimumInteractiveComponentSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (selectedOption?.icon != null) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(palette.accentContainer)
                                .border(0.9.dp, palette.borderAccent, RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = selectedOption.icon,
                                contentDescription = null,
                                tint = palette.accentSoft,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        if (sectionLabel.isNotBlank()) {
                            Text(
                                text = sectionLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = selectedOption?.label.orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(if (isExpandedBar) palette.accentContainer else palette.pillBg)
                        .border(
                            width = if (isExpandedBar) 1.dp else 0.8.dp,
                            color = if (isExpandedBar) palette.borderAccent else palette.borderNeutral,
                            shape = CircleShape
                        )
                        .let { m -> if (isExpandedBar) m.testTag("${triggerTestTag}_close_arrow") else m },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isExpandedBar) "Collapse menu" else "Expand menu",
                        tint = palette.accentSoft,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = chevronAngle }
                    )
                }
            }
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        // Inline Anchor Trigger Bar (tracks exact window coordinates so the locked dropdown unfolds right beneath it)
        TriggerBarContent(
            isExpandedBar = false,
            barModifier = Modifier
                .onGloballyPositioned { coords ->
                    triggerWindowPos = coords.positionInWindow()
                    triggerSize = coords.size
                }
                .testTag(triggerTestTag),
            onToggle = {
                val next = !expanded
                expanded = next
                sound?.playFoldDropdown(opening = next)
            }
        )

        // Locked Inline Folded-Page Unfolding Dropdown:
        // - Unfolds directly downward from the exact trigger bar with 3D origami crease animation
        // - Locks all background touches/scrolls so the underlying screen (e.g. Tasbih tapper) NEVER scrolls or fires
        // - Closes ONLY on tapping the header arrow, picking an item, or pressing Back
        if (expanded) {
            var panelVisible by remember { mutableStateOf(false) }
            var closing by remember { mutableStateOf(false) }
            var searchQuery by remember { mutableStateOf("") }
            var popupOrigin by remember { mutableStateOf(Offset.Zero) }
            var popupHeightPx by remember { mutableStateOf(0) }

            LaunchedEffect(Unit) {
                panelVisible = true
            }
            LaunchedEffect(closing) {
                if (closing) {
                    panelVisible = false
                    delay(if (reducedMotion) 20L else 185L)
                    expanded = false
                }
            }

            fun requestClose() {
                if (!closing) {
                    sound?.playFoldDropdown(opening = false)
                    closing = true
                }
            }

            val filteredOptions = remember(options, searchQuery) {
                val q = searchQuery.trim().lowercase()
                if (q.isBlank()) options
                else options.filter {
                    it.label.lowercase().contains(q) || it.subtitle.lowercase().contains(q)
                }
            }

            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(0, 0),
                onDismissRequest = { requestClose() },
                properties = PopupProperties(
                    focusable = true,
                    dismissOnBackPress = true,
                    dismissOnClickOutside = false,
                    clippingEnabled = false
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            if (palette.isLight) Color.Black.copy(alpha = 0.20f)
                            else Color.Black.copy(alpha = 0.42f)
                        )
                        .onGloballyPositioned { coords ->
                            popupOrigin = coords.positionInWindow()
                            popupHeightPx = coords.size.height
                        }
                        // Consume all background taps & drags so underlying page stays 100% locked
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                ) {
                    val anchorX = (triggerWindowPos.x - popupOrigin.x).roundToInt().coerceAtLeast(0)
                    val anchorY = (triggerWindowPos.y - popupOrigin.y).roundToInt().coerceAtLeast(0)
                    val anchorWidthDp = with(density) {
                        if (triggerSize.width > 0) triggerSize.width.toDp() else 320.dp
                    }
                    val maxMenuHeightDp = with(density) {
                        val bottomMarginPx = 36.dp.toPx()
                        val remainingPx = (popupHeightPx - anchorY - triggerSize.height - bottomMarginPx)
                        if (popupHeightPx > 0 && remainingPx > 0f) {
                            remainingPx.toDp().coerceIn(180.dp, 380.dp)
                        } else {
                            340.dp
                        }
                    }

                    Column(
                        modifier = Modifier
                            .offset { IntOffset(anchorX, anchorY) }
                            .width(anchorWidthDp)
                            .testTag("${triggerTestTag}_menu")
                    ) {
                        // Exact Anchored Header with Locked Up-Arrow Collapse Button
                        TriggerBarContent(
                            isExpandedBar = true,
                            barModifier = Modifier,
                            onToggle = { requestClose() }
                        )

                        // 3D Folded-Page Unfolding Menu Panel attached directly below the trigger bar
                        AnimatedVisibility(
                            visible = panelVisible,
                            enter = expandVertically(
                                expandFrom = Alignment.Top,
                                animationSpec = tween(
                                    durationMillis = if (reducedMotion) 1 else 230,
                                    easing = FastOutSlowInEasing
                                )
                            ) + fadeIn(tween(if (reducedMotion) 1 else 160)),
                            exit = shrinkVertically(
                                shrinkTowards = Alignment.Top,
                                animationSpec = tween(
                                    durationMillis = if (reducedMotion) 1 else 170,
                                    easing = FastOutSlowInEasing
                                )
                            ) + fadeOut(tween(if (reducedMotion) 1 else 120))
                        ) {
                            Surface(
                                shape = RoundedCornerShape(
                                    topStart = 0.dp,
                                    topEnd = 0.dp,
                                    bottomStart = 18.dp,
                                    bottomEnd = 18.dp
                                ),
                                color = palette.surfaceBg,
                                border = BorderStroke(1.2.dp, palette.borderAccent.copy(alpha = 0.78f)),
                                shadowElevation = 10.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = maxMenuHeightDp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (options.size > 8) {
                                        OutlinedTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            singleLine = true,
                                            placeholder = {
                                                Text(
                                                    text = "Search...",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textMuted
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Default.Search,
                                                    contentDescription = null,
                                                    tint = palette.textSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            },
                                            trailingIcon = if (searchQuery.isNotBlank()) {
                                                {
                                                    IconButton(onClick = { searchQuery = "" }) {
                                                        Icon(
                                                            imageVector = Icons.Default.Close,
                                                            contentDescription = "Clear search",
                                                            tint = palette.textSecondary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                            } else null,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = palette.accentPrimary,
                                                unfocusedBorderColor = palette.borderNeutral,
                                                focusedTextColor = palette.textPrimary,
                                                unfocusedTextColor = palette.textPrimary,
                                                focusedContainerColor = palette.cardElevatedBg,
                                                unfocusedContainerColor = palette.cardElevatedBg
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }

                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f, fill = false),
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                        contentPadding = PaddingValues(bottom = 4.dp)
                                    ) {
                                        itemsIndexed(
                                            items = filteredOptions,
                                            key = { idx, item -> "${item.label}_$idx" }
                                        ) { idx, opt ->
                                            val isSel = opt.value == selected
                                            // Signature 3D origami folded-page swing-down per item
                                            val foldRot = remember(idx) {
                                                Animatable(if (reducedMotion || idx >= 7) 0f else -68f)
                                            }
                                            LaunchedEffect(idx) {
                                                if (!reducedMotion && idx < 7) {
                                                    delay(idx * 24L)
                                                    foldRot.animateTo(
                                                        targetValue = 0f,
                                                        animationSpec = spring(
                                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                                            stiffness = Spring.StiffnessMediumLow
                                                        )
                                                    )
                                                }
                                            }
                                            Surface(
                                                onClick = {
                                                    sound?.playClick(pitch = 1.06f)
                                                    onSelect(opt.value)
                                                    expanded = false
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSel) palette.accentContainer else palette.cardElevatedBg,
                                                border = BorderStroke(
                                                    width = if (isSel) 1.25.dp else 0.8.dp,
                                                    color = if (isSel) palette.borderAccent else palette.borderNeutral.copy(alpha = 0.65f)
                                                ),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .graphicsLayer {
                                                        rotationX = foldRot.value
                                                        transformOrigin = TransformOrigin(0.5f, 0f)
                                                        cameraDistance = 14f * density.density
                                                    }
                                                    .let { m -> if (opt.testTag.isNotBlank()) m.testTag(opt.testTag) else m }
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    if (opt.icon != null) {
                                                        Icon(
                                                            imageVector = opt.icon,
                                                            contentDescription = null,
                                                            tint = if (isSel) palette.accentSoft else palette.textSecondary,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = opt.label,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                                            color = if (isSel) palette.accentSoft else palette.textPrimary,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        if (opt.subtitle.isNotBlank()) {
                                                            Text(
                                                                text = opt.subtitle,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = palette.textSecondary,
                                                                maxLines = 2,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                    if (isSel) {
                                                        Icon(
                                                            imageVector = Icons.Default.Check,
                                                            contentDescription = "Selected",
                                                            tint = palette.accentSoft,
                                                            modifier = Modifier.size(18.dp)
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
                }
            }
        }
    }
}

@Composable
private fun <T> FoldedPageLeafItem(
    option: FoldedDropdownOption<T>,
    index: Int,
    total: Int,
    selected: Boolean,
    reducedMotion: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val rotX = remember { Animatable(if (reducedMotion) 0f else -86f) }
    val leafAlpha = remember { Animatable(if (reducedMotion) 1f else 0f) }

    LaunchedEffect(Unit) {
        if (!reducedMotion) {
            delay(index * 42L)
            leafAlpha.snapTo(1f)
            rotX.animateTo(
                targetValue = 0f,
                animationSpec = spring(
                    dampingRatio = 0.64f,
                    stiffness = 380f
                )
            )
        }
    }

    val shape = when {
        total == 1 -> RoundedCornerShape(14.dp)
        index == 0 -> RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp, bottomStart = 4.dp, bottomEnd = 4.dp)
        index == total - 1 -> RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp, bottomStart = 14.dp, bottomEnd = 14.dp)
        else -> RoundedCornerShape(4.dp)
    }

    val leafBg = if (selected) palette.accentContainer else palette.cardBg
    val leafBorder = if (selected) palette.borderAccent else palette.borderNeutral

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationX = rotX.value
                alpha = leafAlpha.value
                transformOrigin = TransformOrigin(0.5f, 0f)
                cameraDistance = 14f * density
            }
            .clip(shape)
            .background(leafBg)
            .border(width = if (selected) 1.1.dp else 0.85.dp, color = leafBorder, shape = shape)
            .clickable(onClick = onClick)
            .then(if (option.testTag.isNotBlank()) Modifier.testTag(option.testTag) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (option.icon != null) {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = null,
                        tint = if (selected) palette.gold else palette.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) palette.accentSoft else palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (option.subtitle.isNotBlank()) {
                        Text(
                            text = option.subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Selected",
                    tint = palette.gold,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun <T> SegmentedGlassTabRow(
    items: List<SegmentedTabItem<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    scrollable: Boolean = false
) {
    val palette = LocalRuhZenaPalette.current
    val sound = LocalRuhZenaSound.current
    val containerShape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(palette.surfaceBg, containerShape)
            .border(1.dp, palette.borderNeutral, containerShape)
            .padding(4.dp)
    ) {
        if (scrollable) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(items.size) { idx ->
                    val item = items[idx]
                    val isSel = item.value == selected
                    SegmentedPillButton(
                        label = item.label,
                        selected = isSel,
                        onClick = {
                            sound?.playClick()
                            onSelect(item.value)
                        },
                        modifier = if (item.testTag.isNotBlank()) Modifier.testTag(item.testTag) else Modifier
                    )
                }
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items.forEach { item ->
                    val isSel = item.value == selected
                    SegmentedPillButton(
                        label = item.label,
                        selected = isSel,
                        onClick = {
                            sound?.playClick()
                            onSelect(item.value)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .then(if (item.testTag.isNotBlank()) Modifier.testTag(item.testTag) else Modifier)
                    )
                }
            }
        }
    }
}

@Composable
private fun SegmentedPillButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val bg = if (selected) palette.accentContainer else Color.Transparent
    val borderCol = if (selected) palette.borderAccent else Color.Transparent
    val textCol = if (selected) palette.accentSoft else palette.textSecondary
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 40.dp),
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = if (selected) BorderStroke(1.dp, borderCol) else null
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = textCol,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun EmeraldActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val palette = LocalRuhZenaPalette.current
    val sound = LocalRuhZenaSound.current
    val interactionSource = remember { MutableInteractionSource() }
    val shape = remember { RoundedCornerShape(16.dp) }
    val gradientBrush = remember(palette) {
        Brush.horizontalGradient(
            colors = listOf(
                palette.accentPrimary,
                palette.accentSoft
            )
        )
    }
    Button(
        onClick = {
            sound?.playClick(pitch = 1.04f)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .pressBounceScale(interactionSource, pressedScale = 0.965f)
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(shape)
            .then(
                if (enabled) {
                    Modifier
                        .background(gradientBrush, shape)
                        .border(0.9.dp, palette.highlightTop.copy(alpha = 0.45f), shape)
                } else {
                    Modifier.background(palette.pillBg, shape)
                }
            ),
        shape = shape,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = palette.onAccent,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = palette.textMuted
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            softWrap = true,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val palette = LocalRuhZenaPalette.current
    val sound = LocalRuhZenaSound.current
    val bgColor = if (selected) palette.accentContainer else palette.pillBg
    val borderColor = if (selected) palette.borderAccent else palette.borderNeutral
    val contentColor = if (selected) palette.accentSoft else palette.textSecondary

    Surface(
        onClick = {
            sound?.playClick()
            onClick()
        },
        modifier = modifier.minimumInteractiveComponentSize(),
        shape = RoundedCornerShape(50),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalRuhZenaPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun StatusPillBadge(
    label: String,
    accentColor: Color? = null,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    val palette = LocalRuhZenaPalette.current
    val resolvedAccent = accentColor ?: palette.accentSoft
    Row(
        modifier = modifier
            .background(
                color = palette.pillBg,
                shape = RoundedCornerShape(50)
            )
            .border(
                width = 0.9.dp,
                color = resolvedAccent.copy(alpha = 0.55f),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = resolvedAccent,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
        } else {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(resolvedAccent, CircleShape)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = resolvedAccent,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GoldSourceTag(
    sourceText: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    Row(
        modifier = modifier
            .background(palette.pillBg, RoundedCornerShape(8.dp))
            .border(0.9.dp, palette.gold.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = sourceText,
            style = MaterialTheme.typography.labelSmall,
            color = palette.gold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Crisp, spring-animated, theme-aware toggle switch used across the entire RuhZena app.
 * Replaces stiff dark default M3 Switch controls with high-contrast Bright & Dark tracks,
 * smooth spring thumb travel, subtle border highlight, and tactile sound feedback.
 */
@Composable
fun RuhZenaSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalRuhZenaPalette.current
    val sound = LocalRuhZenaSound.current
    val reducedMotion = LocalReducedMotion.current

    val thumbProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = if (reducedMotion) {
            tween(durationMillis = 80)
        } else {
            spring(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessMedium
            )
        },
        label = "ruhzenaSwitchThumb"
    )

    val checkedTrackColor = if (palette.isLight) Color(0xFF1A8460) else Color(0xFF38B88C)
    val uncheckedTrackColor = if (palette.isLight) Color(0xFFD5DCE6) else Color(0xFF2B323E)
    val trackColor by animateColorAsState(
        targetValue = if (checked) checkedTrackColor else uncheckedTrackColor,
        animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
        label = "ruhzenaSwitchTrack"
    )
    val trackBorderColor by animateColorAsState(
        targetValue = if (checked) {
            checkedTrackColor.copy(alpha = 0.9f)
        } else if (palette.isLight) {
            Color(0xFFB5C0CF)
        } else {
            Color(0xFF424B5B)
        },
        animationSpec = tween(durationMillis = 180),
        label = "ruhzenaSwitchBorder"
    )
    val thumbColor = if (checked) Color.White else if (palette.isLight) Color.White else Color(0xFFE2E8F0)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    sound?.playClick(pitch = if (checked) 0.96f else 1.08f)
                    onCheckedChange(!checked)
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        val trackWidth = 50.dp
        val trackHeight = 28.dp
        val thumbSize = 22.dp
        val padding = 3.dp
        val travelDp = trackWidth - thumbSize - padding * 2

        Box(
            modifier = Modifier
                .width(trackWidth)
                .height(trackHeight)
                .clip(CircleShape)
                .background(if (enabled) trackColor else trackColor.copy(alpha = 0.5f))
                .border(1.dp, trackBorderColor, CircleShape)
                .padding(padding),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .size(thumbSize)
                    .graphicsLayer {
                        val travelPx = travelDp.toPx()
                        translationX = travelPx * thumbProgress
                        val stretch = 1f + (0.08f * (1f - kotlin.math.abs(thumbProgress * 2f - 1f)))
                        scaleX = stretch
                        scaleY = 1f / (0.98f + 0.02f * stretch)
                    }
                    .clip(CircleShape)
                    .background(thumbColor)
                    .border(
                        width = 0.6.dp,
                        color = if (checked) checkedTrackColor.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.10f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = checkedTrackColor,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
    }
}

/**
 * Universal phone-safe full-screen Dialog wrapper.
 * Uses proper edge-to-edge (`decorFitsSystemWindows = false`) + explicit `systemBars + displayCutout + ime`
 * insets AND a bottom safety cushion so bottom buttons are NEVER clipped behind 3-button nav bars,
 * gesture pills, or curved display edges on ANY Android phone or OS version (Android 9–16 / targetSdk 36).
 */
@Composable
fun SafeFullScreenDialog(
    onDismissRequest: () -> Unit,
    centerContent: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val reducedMotion = LocalReducedMotion.current
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val dialogView = LocalView.current
        SideEffect {
            (dialogView.parent as? DialogWindowProvider)?.window?.let { win ->
                WindowCompat.setDecorFitsSystemWindows(win, false)
                win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
                win.setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
                val controller = WindowCompat.getInsetsController(win, dialogView)
                controller.isAppearanceLightStatusBars = palette.isLight
                controller.isAppearanceLightNavigationBars = palette.isLight
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                    val attrs = win.attributes
                    attrs.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                    win.attributes = attrs
                }
                @Suppress("DEPRECATION")
                win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            }
        }

        val alphaAnim = remember { Animatable(if (reducedMotion) 1f else 0f) }
        val scaleAnim = remember { Animatable(if (reducedMotion) 1f else 0.95f) }
        val offsetYAnim = remember { Animatable(if (reducedMotion) 0f else 28f) }
        LaunchedEffect(reducedMotion) {
            if (!reducedMotion) {
                launch { alphaAnim.animateTo(1f, tween(210, easing = FastOutSlowInEasing)) }
                launch {
                    scaleAnim.animateTo(
                        1f,
                        spring(dampingRatio = 0.84f, stiffness = Spring.StiffnessMediumLow)
                    )
                }
                launch {
                    offsetYAnim.animateTo(
                        0f,
                        spring(dampingRatio = 0.86f, stiffness = Spring.StiffnessMediumLow)
                    )
                }
            } else {
                alphaAnim.snapTo(1f)
                scaleAnim.snapTo(1f)
                offsetYAnim.snapTo(0f)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(bottom = 20.dp)
                .graphicsLayer {
                    alpha = alphaAnim.value
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                    translationY = offsetYAnim.value
                },
            contentAlignment = if (centerContent) Alignment.Center else Alignment.TopStart,
            content = content
        )
    }
}

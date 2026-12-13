package com.example.ruhzena.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ruhzena.core.ui.GoldSourceTag
import com.example.ruhzena.core.ui.StatusPillBadge
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalReducedMotion
import com.example.ui.theme.LocalRuhZenaPalette
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun buildOctagramPath(center: Offset, outerRadius: Float, innerRadius: Float, rotationRad: Double = 0.0): Path {
    return Path().apply {
        for (i in 0 until 16) {
            val angle = rotationRad + (i * PI / 8.0)
            val r = if (i % 2 == 0) outerRadius else innerRadius
            val x = center.x + (r * cos(angle)).toFloat()
            val y = center.y + (r * sin(angle)).toFloat()
            if (i == 0) moveTo(x, y) else lineTo(x, y)
        }
        close()
    }
}

private fun DrawScope.drawIlluminatedSanctuaryFrame(
    isLight: Boolean,
    gold: Color,
    accentSoft: Color,
    bgBrush: Brush,
    topGlowBrush: Brush,
    topStar: Path,
    bottomStar: Path,
    topCenter: Offset,
    bottomCenter: Offset,
    starOuterR: Float
) {
    val cornerPx = 22.dp.toPx()
    val insetPx = 6.dp.toPx()
    val innerCornerPx = 16.dp.toPx()

    drawRoundRect(
        brush = bgBrush,
        cornerRadius = CornerRadius(cornerPx, cornerPx)
    )
    drawRoundRect(
        brush = topGlowBrush,
        cornerRadius = CornerRadius(cornerPx, cornerPx)
    )

    // Subtle geometric 8-point Rub el Hizb star filigree in corners
    val filigreeAlpha = if (isLight) 0.11f else 0.12f
    val ringAlpha = if (isLight) 0.08f else 0.09f
    drawPath(topStar, color = gold.copy(alpha = filigreeAlpha), style = Stroke(width = 1.2f))
    drawCircle(
        color = accentSoft.copy(alpha = ringAlpha),
        radius = starOuterR * 0.56f,
        center = topCenter,
        style = Stroke(width = 1.0f)
    )
    drawPath(bottomStar, color = accentSoft.copy(alpha = filigreeAlpha * 0.85f), style = Stroke(width = 1.1f))
    drawCircle(
        color = gold.copy(alpha = ringAlpha * 0.8f),
        radius = starOuterR * 0.42f,
        center = bottomCenter,
        style = Stroke(width = 0.9f)
    )

    // Inner manuscript double-hairline frame
    drawRoundRect(
        color = gold.copy(alpha = if (isLight) 0.24f else 0.18f),
        topLeft = Offset(insetPx, insetPx),
        size = Size((size.width - insetPx * 2f).coerceAtLeast(1f), (size.height - insetPx * 2f).coerceAtLeast(1f)),
        cornerRadius = CornerRadius(innerCornerPx, innerCornerPx),
        style = Stroke(width = 0.9f)
    )

    // Top specular gold sheen line
    drawLine(
        brush = Brush.horizontalGradient(
            listOf(Color.Transparent, gold.copy(alpha = if (isLight) 0.65f else 0.55f), Color.Transparent)
        ),
        start = Offset(cornerPx, 1f),
        end = Offset(size.width - cornerPx, 1f),
        strokeWidth = 1.4.dp.toPx()
    )
}

/**
 * Editorial "Illuminated Sanctuary" showcase card for Hourly Hikmah quotes & reflections.
 * Features GPU-cached geometric Islamic 8-point star filigree, gilded manuscript hairline
 * framing, expressive quote typography, animated transitions, and Listen / Copy / Share actions.
 */
@Composable
fun HikmahQuoteShowcaseCard(
    itemKey: Any,
    themeBadge: String,
    indexBadge: String,
    quoteText: String,
    reflectionTitle: String,
    reflectionBody: String,
    sourceLabel: String,
    sourceUrl: String = "",
    isBn: Boolean = false,
    isSpeaking: Boolean = false,
    onListenClick: (() -> Unit)? = null,
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val reducedMotion = LocalReducedMotion.current
    val context = LocalContext.current
    val shape = remember { RoundedCornerShape(22.dp) }

    var copied by remember(itemKey) { mutableStateOf(false) }
    var slideDirection by remember { mutableIntStateOf(1) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    val outerBorderBrush = remember(palette) {
        Brush.linearGradient(
            colors = listOf(
                palette.gold.copy(alpha = if (palette.isLight) 0.65f else 0.55f),
                palette.accentSoft.copy(alpha = if (palette.isLight) 0.32f else 0.28f),
                palette.gold.copy(alpha = if (palette.isLight) 0.45f else 0.36f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.2.dp, outerBorderBrush, shape)
            .drawWithCache {
                val bgColors = if (palette.isLight) {
                    listOf(Color(0xFFFAF6EC), Color(0xFFF0F6F3), Color(0xFFF6F1E4))
                } else {
                    listOf(Color(0xFF0A1D1B), Color(0xFF0D1A28), Color(0xFF071216))
                }
                val bgBrush = Brush.linearGradient(
                    colors = bgColors,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
                val topGlowBrush = Brush.radialGradient(
                    colors = listOf(
                        palette.gold.copy(alpha = if (palette.isLight) 0.14f else 0.16f),
                        palette.accentPrimary.copy(alpha = if (palette.isLight) 0.06f else 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.84f, size.height * 0.12f),
                    radius = (size.width * 0.65f).coerceAtLeast(120f)
                )
                val starR = (size.width * 0.15f).coerceIn(36f, 64f)
                val topCenter = Offset(size.width - starR * 0.52f, starR * 0.54f)
                val bottomCenter = Offset(starR * 0.36f, size.height - starR * 0.32f)
                val topStar = buildOctagramPath(topCenter, starR, starR * 0.68f, rotationRad = 0.18)
                val bottomStar = buildOctagramPath(bottomCenter, starR * 0.78f, starR * 0.52f, rotationRad = -0.15)

                onDrawBehind {
                    drawIlluminatedSanctuaryFrame(
                        isLight = palette.isLight,
                        gold = palette.gold,
                        accentSoft = palette.accentSoft,
                        bgBrush = bgBrush,
                        topGlowBrush = topGlowBrush,
                        topStar = topStar,
                        bottomStar = bottomStar,
                        topCenter = topCenter,
                        bottomCenter = bottomCenter,
                        starOuterR = starR
                    )
                }
            }
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Top illuminated crest bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(palette.gold.copy(alpha = if (palette.isLight) 0.18f else 0.16f))
                            .border(0.9.dp, palette.gold.copy(alpha = 0.5f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    StatusPillBadge(
                        label = themeBadge,
                        accentColor = palette.gold
                    )
                }
                if (indexBadge.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = indexBadge,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = palette.gold.copy(alpha = 0.88f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Animated quote body & reflection inset
            AnimatedContent(
                targetState = itemKey,
                transitionSpec = {
                    if (reducedMotion) {
                        fadeIn(tween(80)) togetherWith fadeOut(tween(80))
                    } else {
                        val dir = slideDirection
                        (fadeIn(tween(240, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { w -> (w / 10) * dir } +
                            scaleIn(initialScale = 0.985f, animationSpec = tween(240)))
                            .togetherWith(
                                fadeOut(tween(150, easing = FastOutSlowInEasing)) +
                                    slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { w -> -(w / 14) * dir }
                            )
                            .using(SizeTransform(clip = false))
                    }
                },
                label = "hikmahQuoteTransition"
            ) { _ ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Editorial quote block with oversized gilded quotation mark
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "“",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 42.sp,
                                lineHeight = 36.sp
                            ),
                            color = palette.gold.copy(alpha = if (palette.isLight) 0.55f else 0.48f),
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(
                            text = quoteText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 18.sp,
                                lineHeight = 26.sp,
                                letterSpacing = 0.15.sp
                            ),
                            color = palette.textPrimary,
                            modifier = Modifier
                                .weight(1f)
                                .padding(top = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Gilded ornamental diamond divider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(0.8.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, palette.gold.copy(alpha = 0.45f))
                                    )
                                )
                        )
                        Text(
                            text = "  ✦  ",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.gold.copy(alpha = 0.85f)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(0.8.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(palette.gold.copy(alpha = 0.45f), Color.Transparent)
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Illuminated Sunnah / Reflection inset
                    val insetShape = RoundedCornerShape(14.dp)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(insetShape)
                            .background(
                                if (palette.isLight) {
                                    palette.accentContainer.copy(alpha = 0.52f)
                                } else {
                                    Color(0xFF0E2625).copy(alpha = 0.72f)
                                }
                            )
                            .border(
                                width = 0.9.dp,
                                color = palette.gold.copy(alpha = if (palette.isLight) 0.28f else 0.24f),
                                shape = insetShape
                            )
                            .padding(12.dp)
                    ) {
                        Text(
                            text = reflectionTitle.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp
                            ),
                            color = palette.accentSoft
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = reflectionBody,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = 22.sp,
                                fontStyle = FontStyle.Normal
                            ),
                            color = palette.textPrimary.copy(alpha = 0.94f)
                        )
                        if (sourceLabel.isNotBlank()) {
                            Spacer(modifier = Modifier.height(9.dp))
                            val sourceModifier = if (sourceUrl.isNotBlank()) {
                                Modifier
                                    .clickable {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(sourceUrl)))
                                        }
                                    }
                                    .testTag("motivation_source_link")
                            } else {
                                Modifier
                            }
                            GoldSourceTag(
                                sourceText = if (sourceUrl.isNotBlank()) {
                                    "$sourceLabel • ${sourceUrl.removePrefix("https://")} ↗"
                                } else {
                                    sourceLabel
                                },
                                modifier = sourceModifier
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tactile Action Dock: Listen • Copy • Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onListenClick != null) {
                    HikmahActionPill(
                        label = if (isSpeaking) (if (isBn) "থামান" else "Stop") else (if (isBn) "শুনুন" else "Listen"),
                        icon = if (isSpeaking) Icons.Default.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                        highlighted = isSpeaking,
                        onClick = onListenClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("hikmah_listen_action")
                    )
                }

                HikmahActionPill(
                    label = if (copied) (if (isBn) "কপি হয়েছে" else "Copied") else (if (isBn) "কপি" else "Copy"),
                    icon = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                    highlighted = copied,
                    onClick = {
                        val formatted = buildString {
                            append("“").append(quoteText.trim()).append("”\n\n")
                            if (reflectionBody.isNotBlank()) append(reflectionBody.trim()).append("\n")
                            if (sourceLabel.isNotBlank()) append("— ").append(sourceLabel.trim())
                            append("\n\nShared from RuhZena")
                        }
                        runCatching {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("RuhZena Hikmah", formatted))
                        }
                        copied = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hikmah_copy_action")
                )

                HikmahActionPill(
                    label = if (isBn) "শেয়ার" else "Share",
                    icon = Icons.Default.Share,
                    highlighted = false,
                    onClick = {
                        val formatted = buildString {
                            append("“").append(quoteText.trim()).append("”\n\n")
                            if (reflectionBody.isNotBlank()) append(reflectionBody.trim()).append("\n")
                            if (sourceLabel.isNotBlank()) append("— ").append(sourceLabel.trim())
                            append("\n\n— RuhZena Hourly Hikmah")
                        }
                        runCatching {
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, themeBadge)
                                putExtra(Intent.EXTRA_TEXT, formatted)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, if (isBn) "হিকমাহ শেয়ার করুন" else "Share Hikmah"))
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("hikmah_share_action")
                )
            }

            if (onPrevious != null && onNext != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HikmahNavPill(
                        label = if (isBn) "আগের হিকমাহ" else "Previous",
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        iconFirst = true,
                        emphasized = false,
                        onClick = {
                            slideDirection = -1
                            onPrevious()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("prev_insight_button")
                    )
                    HikmahNavPill(
                        label = if (isBn) "পরবর্তী হিকমাহ" else "Next Hikmah",
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        iconFirst = false,
                        emphasized = true,
                        onClick = {
                            slideDirection = 1
                            onNext()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("next_insight_button")
                    )
                }
            }
        }
    }
}

/**
 * Compact jewel-framed Hourly Hikmah preview card for the Home Dashboard.
 */
@Composable
fun HomeHourlyHikmahCard(
    themeLabel: String,
    quoteText: String,
    reflectionExcerpt: String,
    sourceLabel: String,
    isBn: Boolean,
    onOpen: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val shape = remember { RoundedCornerShape(20.dp) }
    val borderBrush = remember(palette) {
        Brush.linearGradient(
            listOf(
                palette.gold.copy(alpha = if (palette.isLight) 0.58f else 0.50f),
                palette.accentSoft.copy(alpha = 0.28f),
                palette.gold.copy(alpha = 0.36f)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.1.dp, borderBrush, shape)
            .drawWithCache {
                val bgColors = if (palette.isLight) {
                    listOf(Color(0xFFFAF6EC), Color(0xFFEFF6F3))
                } else {
                    listOf(Color(0xFF0A1D1B), Color(0xFF0D1B2A))
                }
                val bgBrush = Brush.linearGradient(bgColors, Offset.Zero, Offset(size.width, size.height))
                val topGlow = Brush.radialGradient(
                    colors = listOf(
                        palette.gold.copy(alpha = if (palette.isLight) 0.13f else 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.88f, size.height * 0.15f),
                    radius = (size.width * 0.55f).coerceAtLeast(100f)
                )
                val starR = (size.width * 0.12f).coerceIn(30f, 50f)
                val topCenter = Offset(size.width - starR * 0.45f, starR * 0.48f)
                val bottomCenter = Offset(starR * 0.28f, size.height - starR * 0.25f)
                val topStar = buildOctagramPath(topCenter, starR, starR * 0.68f, 0.2)
                val bottomStar = buildOctagramPath(bottomCenter, starR * 0.7f, starR * 0.46f, -0.1)

                onDrawBehind {
                    drawIlluminatedSanctuaryFrame(
                        isLight = palette.isLight,
                        gold = palette.gold,
                        accentSoft = palette.accentSoft,
                        bgBrush = bgBrush,
                        topGlowBrush = topGlow,
                        topStar = topStar,
                        bottomStar = bottomStar,
                        topCenter = topCenter,
                        bottomCenter = bottomCenter,
                        starOuterR = starR
                    )
                }
            }
            .clickable(onClick = onOpen)
            .padding(start = 16.dp, end = 10.dp, top = 12.dp, bottom = 14.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isBn) "প্রতি ঘণ্টার হিকমাহ • $themeLabel" else "HOURLY HIKMAH • ${themeLabel.uppercase()}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.75.sp
                        ),
                        color = palette.gold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isBn) "বন্ধ করুন" else "Dismiss",
                        tint = palette.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "“",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        lineHeight = 28.sp
                    ),
                    color = palette.gold.copy(alpha = 0.55f),
                    modifier = Modifier.padding(end = 6.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quoteText,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.5.sp,
                            lineHeight = 22.sp
                        ),
                        color = palette.textPrimary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (reflectionExcerpt.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = reflectionExcerpt,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sourceLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (isBn) "হিকমাহ পড়ুন" else "Open Hikmah",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = palette.accentSoft
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = palette.accentSoft,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HikmahActionPill(
    label: String,
    icon: ImageVector,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val pillShape = RoundedCornerShape(12.dp)
    val bg = when {
        highlighted -> palette.gold.copy(alpha = if (palette.isLight) 0.22f else 0.20f)
        palette.isLight -> Color.White.copy(alpha = 0.72f)
        else -> Color(0xFF102426).copy(alpha = 0.85f)
    }
    val stroke = if (highlighted) palette.gold.copy(alpha = 0.7f) else palette.borderNeutral.copy(alpha = 0.8f)
    val tint = if (highlighted) palette.gold else palette.textPrimary

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(pillShape)
            .background(bg, pillShape)
            .border(0.9.dp, stroke, pillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun HikmahNavPill(
    label: String,
    icon: ImageVector,
    iconFirst: Boolean,
    emphasized: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalRuhZenaPalette.current
    val pillShape = RoundedCornerShape(13.dp)
    val bgBrush = if (emphasized) {
        Brush.horizontalGradient(
            listOf(
                palette.accentPrimary.copy(alpha = if (palette.isLight) 0.18f else 0.28f),
                palette.gold.copy(alpha = if (palette.isLight) 0.20f else 0.24f)
            )
        )
    } else {
        Brush.horizontalGradient(
            listOf(
                palette.cardBg.copy(alpha = 0.6f),
                palette.surfaceBg.copy(alpha = 0.6f)
            )
        )
    }
    val borderColor = if (emphasized) palette.gold.copy(alpha = 0.55f) else palette.borderNeutral
    val contentColor = if (emphasized) palette.textPrimary else palette.textSecondary

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(pillShape)
            .background(bgBrush, pillShape)
            .border(1.dp, borderColor, pillShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (iconFirst) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (!iconFirst) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(icon, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
        }
    }
}

package com.example.ruhzena.core.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ArabicFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalRuhZenaPalette
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

/**
 * Rich, futuristic Markdown renderer for RuhZena AI responses (both final and live-streaming).
 * Supports:
 *  - Resilient Verdict & Callout Boxes:
 *      :::verdict Title ... :::, :::warning, :::evidence, :::tip, :::steps, :::box,
 *      ```verdict ... ```, > [!VERDICT], inline :::verdict ... :::, and ### Final Verdict blocks
 *  - ChatGPT-style Copyable Panels (:::copy Title ... :::) & Code Blocks (```lang ... ```)
 *    with built-in 1-tap Copy / Copied ✓ header bar
 *  - Multi-Font Typography:
 *      [serif]...[/serif], [arabic]...[/arabic] (+ automatic Arabic script styling),
 *      [mono]...[/mono], [display]...[/display], [cursive]...[/cursive]
 *  - Structured Markdown Tables, Headings, Blockquotes, Bold, Italic, Underline, Highlight,
 *    Strikethrough, Inline Code, Clickable Links, Lists, and Dividers.
 */
@Composable
fun RuhZenaMarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    baseColor: Color = LocalRuhZenaPalette.current.textPrimary,
    baseStyle: TextStyle = MaterialTheme.typography.bodyMedium
) {
    val palette = LocalRuhZenaPalette.current
    val uriHandler = LocalUriHandler.current
    val highlightBg = palette.gold.copy(alpha = if (palette.isLight) 0.28f else 0.25f)
    val highlightText = if (palette.isLight) Color(0xFF1A1405) else Color(0xFFFFF2CC)
    val boldColor = if (palette.isLight) Color(0xFF0A0E17) else Color(0xFFFFFFFF)
    val underlineColor = palette.accentSoft
    val linkColor = palette.gold
    val codeBg = palette.blockBg
    val codeText = palette.sky
    val accentHeading = palette.gold

    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }

    val inlineStyleConfig = remember(
        baseColor, boldColor, underlineColor, highlightBg, highlightText, codeBg, codeText, linkColor, accentHeading
    ) {
        InlineStyleConfig(
            baseColor = baseColor,
            boldColor = boldColor,
            underlineColor = underlineColor,
            highlightBg = highlightBg,
            highlightText = highlightText,
            codeBg = codeBg,
            codeText = codeText,
            linkColor = linkColor,
            displayColor = accentHeading
        )
    }

    val openUrl: (String) -> Unit = remember(uriHandler) {
        { url -> runCatching { uriHandler.openUri(url) } }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        RenderMarkdownBlockList(
            blocks = blocks,
            baseColor = baseColor,
            boldColor = boldColor,
            accentHeading = accentHeading,
            baseStyle = baseStyle,
            inlineStyleConfig = inlineStyleConfig,
            openUrl = openUrl
        )
    }
}

@Composable
private fun RenderMarkdownBlockList(
    blocks: List<MdBlock>,
    baseColor: Color,
    boldColor: Color,
    accentHeading: Color,
    baseStyle: TextStyle,
    inlineStyleConfig: InlineStyleConfig,
    openUrl: (String) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val clipboardManager = LocalClipboardManager.current

    blocks.forEach { block ->
        when (block) {
            is MdBlock.Heading -> {
                val hStyle = when (block.level) {
                    1 -> MaterialTheme.typography.titleLarge.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.ExtraBold
                    )
                    2 -> MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    else -> MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                }
                val hColor = if (block.level <= 2) boldColor else accentHeading
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildInlineAnnotated(
                        raw = block.text,
                        cfg = inlineStyleConfig.copy(baseColor = hColor),
                        onOpenUrl = openUrl
                    ),
                    style = hStyle,
                    color = hColor
                )
            }

            is MdBlock.CalloutBox -> {
                val isVerdict = block.kind == CalloutKind.VERDICT
                val (accent, icon, defaultTitle) = when (block.kind) {
                    CalloutKind.VERDICT -> Triple(palette.gold, Icons.Default.Verified, "Final Verdict")
                    CalloutKind.WARNING -> Triple(palette.coral, Icons.Default.Warning, "Important Reality Check")
                    CalloutKind.EVIDENCE -> Triple(palette.gold, Icons.AutoMirrored.Filled.MenuBook, "Evidence & Sources")
                    CalloutKind.TIP -> Triple(palette.accentSoft, Icons.Default.Lightbulb, "Practical Guidance")
                    CalloutKind.BOX -> Triple(palette.sky, Icons.Default.Info, "Key Summary")
                }
                val resolvedTitle = block.title.trim().removePrefix(":").trim().ifBlank { defaultTitle }
                val innerBlocks = remember(block.body) { parseMarkdownBlocks(block.body) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                if (isVerdict) {
                                    listOf(
                                        accent.copy(alpha = if (palette.isLight) 0.14f else 0.22f),
                                        palette.accentPrimary.copy(alpha = if (palette.isLight) 0.05f else 0.11f),
                                        if (palette.isLight) palette.cardBg else palette.blockBg.copy(alpha = 0.90f)
                                    )
                                } else {
                                    listOf(
                                        accent.copy(alpha = if (palette.isLight) 0.10f else 0.15f),
                                        if (palette.isLight) palette.cardBg else palette.blockBg.copy(alpha = 0.86f)
                                    )
                                }
                            )
                        )
                        .border(
                            width = if (isVerdict) 1.3.dp else 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    accent.copy(alpha = if (isVerdict) 0.85f else 0.55f),
                                    accent.copy(alpha = if (isVerdict) 0.35f else 0.25f)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 13.dp, vertical = 11.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(accent.copy(alpha = if (palette.isLight) 0.20f else 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = resolvedTitle,
                                tint = accent,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = resolvedTitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = OutfitFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.2.sp
                            ),
                            color = accent,
                            modifier = Modifier.weight(1f)
                        )
                        if (isVerdict) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(accent.copy(alpha = 0.18f))
                                    .border(0.7.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "VERDICT",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 9.sp,
                                        letterSpacing = 0.8.sp
                                    ),
                                    color = accent
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.9.dp)
                            .background(accent.copy(alpha = 0.28f))
                    )
                    RenderMarkdownBlockList(
                        blocks = innerBlocks,
                        baseColor = palette.textPrimary,
                        boldColor = boldColor,
                        accentHeading = accent,
                        baseStyle = baseStyle,
                        inlineStyleConfig = inlineStyleConfig.copy(baseColor = palette.textPrimary),
                        openUrl = openUrl
                    )
                }
            }

            is MdBlock.CopyPanel -> {
                var copied by remember(block.body) { mutableStateOf(false) }
                LaunchedEffect(copied) {
                    if (copied) {
                        delay(2000L)
                        copied = false
                    }
                }
                val badgeColor by animateColorAsState(
                    targetValue = if (copied) palette.accentSoft else palette.gold,
                    label = "copy_panel_badge"
                )
                val panelTitle = block.title.trim().ifBlank { "Copyable Panel" }
                val cleanCopyText = remember(block.body) { stripInlineFormattingForCopy(block.body) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(15.dp))
                        .background(if (palette.isLight) palette.cardBg else palette.voidBg.copy(alpha = 0.78f))
                        .border(1.dp, palette.gold.copy(alpha = 0.38f), RoundedCornerShape(15.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(palette.gold.copy(alpha = if (palette.isLight) 0.14f else 0.14f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = panelTitle,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = palette.gold
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(badgeColor.copy(alpha = 0.16f))
                                .border(0.7.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(cleanCopyText))
                                    copied = true
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Copy text",
                                tint = badgeColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (copied) "Copied" else "Copy",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = badgeColor
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.7.dp)
                            .background(palette.borderNeutral)
                    )
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = buildInlineAnnotated(
                                raw = block.body,
                                cfg = inlineStyleConfig,
                                onOpenUrl = openUrl
                            ),
                            style = baseStyle.copy(
                                lineHeight = (baseStyle.lineHeight.value.takeIf { it > 0 } ?: 22f).sp
                            ),
                            color = palette.textPrimary
                        )
                    }
                }
            }

            is MdBlock.Table -> {
                RuhZenaTableBlock(
                    table = block,
                    baseColor = baseColor,
                    boldColor = boldColor,
                    inlineStyleConfig = inlineStyleConfig,
                    openUrl = openUrl
                )
            }

            is MdBlock.CodeBlock -> {
                var copied by remember(block.code) { mutableStateOf(false) }
                LaunchedEffect(copied) {
                    if (copied) {
                        delay(2000L)
                        copied = false
                    }
                }
                val copyTint by animateColorAsState(
                    targetValue = if (copied) palette.accentSoft else palette.sky,
                    label = "code_copy_tint"
                )
                val scrollState = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(13.dp))
                        .background(if (palette.isLight) palette.cardBg else palette.voidBg.copy(alpha = 0.78f))
                        .border(0.9.dp, palette.borderNeutral, RoundedCornerShape(13.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (palette.isLight) palette.blockBg else palette.blockBg.copy(alpha = 0.85f))
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = block.label.ifBlank { "COPYABLE TEXT" }.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            ),
                            color = palette.sky
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(copyTint.copy(alpha = 0.14f))
                                .clickable {
                                    clipboardManager.setText(AnnotatedString(block.code))
                                    copied = true
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Copy block",
                                tint = copyTint,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (copied) "Copied" else "Copy",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = copyTint
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.6.dp)
                            .background(palette.borderNeutral)
                    )
                    Text(
                        text = block.code,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            lineHeight = 19.sp
                        ),
                        color = palette.sky,
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(scrollState)
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    )
                }
            }

            is MdBlock.Blockquote -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .clip(RoundedCornerShape(10.dp))
                        .background(palette.gold.copy(alpha = if (palette.isLight) 0.08f else 0.10f))
                        .padding(end = 10.dp, top = 7.dp, bottom = 7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.5.dp)
                            .fillMaxHeight()
                            .background(palette.gold, RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = buildInlineAnnotated(
                            raw = block.text,
                            cfg = inlineStyleConfig.copy(baseColor = palette.textPrimary),
                            onOpenUrl = openUrl
                        ),
                        style = baseStyle.copy(
                            fontFamily = FontFamily.Serif,
                            fontStyle = FontStyle.Italic,
                            lineHeight = (baseStyle.lineHeight.value.takeIf { it > 0 } ?: 22f).sp
                        ),
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            is MdBlock.Bullet -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = block.marker,
                        style = baseStyle.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.gold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = buildInlineAnnotated(
                            raw = block.text,
                            cfg = inlineStyleConfig,
                            onOpenUrl = openUrl
                        ),
                        style = baseStyle.copy(
                            lineHeight = (baseStyle.lineHeight.value.takeIf { it > 0 } ?: 21f).sp
                        ),
                        color = baseColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            MdBlock.Divider -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .height(1.dp)
                        .background(palette.borderNeutral)
                )
            }

            is MdBlock.Paragraph -> {
                Text(
                    text = buildInlineAnnotated(
                        raw = block.text,
                        cfg = inlineStyleConfig,
                        onOpenUrl = openUrl
                    ),
                    style = baseStyle.copy(
                        lineHeight = (baseStyle.lineHeight.value.takeIf { it > 0 } ?: 21f).sp
                    ),
                    color = baseColor
                )
            }
        }
    }
}

@Composable
private fun RuhZenaTableBlock(
    table: MdBlock.Table,
    baseColor: Color,
    boldColor: Color,
    inlineStyleConfig: InlineStyleConfig,
    openUrl: (String) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val clipboardManager = LocalClipboardManager.current
    val colCount = table.headers.size.coerceAtLeast(1)
    var copied by remember(table) { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }
    val copyTint by animateColorAsState(
        targetValue = if (copied) palette.accentSoft else palette.gold,
        label = "table_copy_tint"
    )
    val plainTableCopy = remember(table) {
        buildString {
            if (table.title.isNotBlank()) appendLine(table.title)
            appendLine(table.headers.joinToString(" | ") { stripInlineFormattingForCopy(it) })
            table.rows.forEach { row ->
                appendLine((0 until colCount).joinToString(" | ") { c ->
                    stripInlineFormattingForCopy(row.getOrElse(c) { "" })
                })
            }
        }.trim()
    }

    val outerBorderColor = palette.gold.copy(alpha = if (palette.isLight) 0.48f else 0.42f)
    val gridLineColor = palette.borderNeutral.copy(alpha = if (palette.isLight) 0.85f else 0.78f)
    val headerBg = if (palette.isLight) Color(0xFFF6F1E4) else palette.gold.copy(alpha = 0.18f)
    val altRowBg = if (palette.isLight) Color(0xFFF5F7FA) else palette.surfaceBg.copy(alpha = 0.42f)
    val tableSurfaceBg = if (palette.isLight) palette.cardBg else palette.blockBg.copy(alpha = 0.90f)

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val availableWidthDp = maxWidth.value.coerceAtLeast(240f)
        val colWidthsDp = remember(table, availableWidthDp) {
            computeTableColumnWidthsDp(
                headers = table.headers,
                rows = table.rows,
                availableWidthDp = availableWidthDp
            )
        }
        val dividerThicknessDp = 0.8f
        val totalGridWidthDp = colWidthsDp.sum() + (colCount - 1).coerceAtLeast(0) * dividerThicknessDp
        val isHorizontallyScrollable = totalGridWidthDp > availableWidthDp + 2f
        val scrollState = rememberScrollState()

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(tableSurfaceBg)
                .border(1.dp, outerBorderColor, RoundedCornerShape(14.dp))
        ) {
            // Crisp top bar with optional title / grid dimensions + Scroll hint + 1-tap Copy
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            if (palette.isLight) {
                                listOf(Color(0xFFF8F4EA), Color(0xFFEEF2F7))
                            } else {
                                listOf(
                                    palette.gold.copy(alpha = 0.15f),
                                    palette.accentPrimary.copy(alpha = 0.10f)
                                )
                            }
                        )
                    )
                    .padding(horizontal = 11.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.GridOn,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = table.title.ifBlank { "${table.rows.size} rows × $colCount columns" },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.3.sp
                        ),
                        color = palette.gold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (isHorizontallyScrollable) {
                        Text(
                            text = "Swipe ↔",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = palette.textSecondary
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(copyTint.copy(alpha = 0.14f))
                            .border(0.7.dp, copyTint.copy(alpha = 0.38f), RoundedCornerShape(999.dp))
                            .clickable {
                                clipboardManager.setText(AnnotatedString(plainTableCopy))
                                copied = true
                            }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "Copy table",
                            tint = copyTint,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (copied) "Copied" else "Copy",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = copyTint
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.9.dp)
                    .background(outerBorderColor)
            )

            // Aligned Grid (Rows + Columns with crisp vertical & horizontal dividers)
            Box(
                modifier = if (isHorizontallyScrollable) {
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                } else {
                    Modifier.fillMaxWidth()
                }
            ) {
                Column(modifier = Modifier.width(totalGridWidthDp.dp)) {
                    // Header row
                    Row(
                        modifier = Modifier
                            .width(totalGridWidthDp.dp)
                            .height(IntrinsicSize.Min)
                            .background(headerBg)
                    ) {
                        for (c in 0 until colCount) {
                            if (c > 0) {
                                Box(
                                    modifier = Modifier
                                        .width(dividerThicknessDp.dp)
                                        .fillMaxHeight()
                                        .background(outerBorderColor.copy(alpha = 0.65f))
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(colWidthsDp[c].dp)
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                Text(
                                    text = buildInlineAnnotated(
                                        raw = table.headers.getOrElse(c) { "" },
                                        cfg = inlineStyleConfig.copy(baseColor = boldColor),
                                        onOpenUrl = openUrl
                                    ),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFamily = OutfitFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        lineHeight = 17.sp
                                    ),
                                    color = boldColor
                                )
                            }
                        }
                    }

                    // Crisp accent separator beneath header
                    Box(
                        modifier = Modifier
                            .width(totalGridWidthDp.dp)
                            .height(1.2.dp)
                            .background(outerBorderColor)
                    )

                    // Data rows
                    table.rows.forEachIndexed { rIdx, row ->
                        if (rIdx > 0) {
                            Box(
                                modifier = Modifier
                                    .width(totalGridWidthDp.dp)
                                    .height(dividerThicknessDp.dp)
                                    .background(gridLineColor)
                            )
                        }
                        val rowBg = if (rIdx % 2 == 1) altRowBg else Color.Transparent
                        Row(
                            modifier = Modifier
                                .width(totalGridWidthDp.dp)
                                .height(IntrinsicSize.Min)
                                .background(rowBg)
                        ) {
                            for (c in 0 until colCount) {
                                if (c > 0) {
                                    Box(
                                        modifier = Modifier
                                            .width(dividerThicknessDp.dp)
                                            .fillMaxHeight()
                                            .background(gridLineColor)
                                    )
                                }
                                val cellText = row.getOrElse(c) { "" }
                                Box(
                                    modifier = Modifier
                                        .width(colWidthsDp[c].dp)
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = buildInlineAnnotated(
                                            raw = cellText,
                                            cfg = inlineStyleConfig,
                                            onOpenUrl = openUrl
                                        ),
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = if (c == 0) FontWeight.SemiBold else FontWeight.Normal,
                                            lineHeight = 18.sp
                                        ),
                                        color = if (c == 0) boldColor else baseColor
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

internal fun computeTableColumnWidthsDp(
    headers: List<String>,
    rows: List<List<String>>,
    availableWidthDp: Float
): List<Float> {
    val colCount = headers.size.coerceAtLeast(1)
    val desired = FloatArray(colCount) { c ->
        val headerLen = stripInlineFormattingForCopy(headers.getOrElse(c) { "" }).length
        val maxRowLen = rows.maxOfOrNull { r ->
            stripInlineFormattingForCopy(r.getOrElse(c) { "" }).length
        } ?: 0
        val effectiveChars = maxOf(headerLen, minOf(maxRowLen, 34))
        // ~7.2dp per character + 24dp horizontal padding, clamped cleanly
        val minW = if (colCount <= 3) 82f else 78f
        val maxW = if (colCount <= 2) 230f else 195f
        (effectiveChars * 7.2f + 24f).coerceIn(minW, maxW)
    }

    val dividerTotal = (colCount - 1).coerceAtLeast(0) * 0.8f
    val usableAvailable = (availableWidthDp - dividerTotal).coerceAtLeast(180f)
    val sumDesired = desired.sum().coerceAtLeast(1f)

    // When all columns comfortably fit inside the screen width, distribute proportionally to fill 100% cleanly
    return if (sumDesired <= usableAvailable) {
        val scale = usableAvailable / sumDesired
        desired.map { it * scale }
    } else {
        desired.toList()
    }
}

private data class InlineStyleConfig(
    val baseColor: Color,
    val boldColor: Color,
    val underlineColor: Color,
    val highlightBg: Color,
    val highlightText: Color,
    val codeBg: Color,
    val codeText: Color,
    val linkColor: Color,
    val displayColor: Color
)

internal enum class CalloutKind {
    VERDICT, WARNING, EVIDENCE, TIP, BOX
}

internal sealed interface MdBlock {
    data class Heading(val level: Int, val text: String) : MdBlock
    data class CalloutBox(val kind: CalloutKind, val title: String, val body: String) : MdBlock
    data class CopyPanel(val title: String, val body: String) : MdBlock
    data class Table(
        val headers: List<String>,
        val rows: List<List<String>>,
        val title: String = ""
    ) : MdBlock
    data class CodeBlock(val label: String, val code: String) : MdBlock
    data class Blockquote(val text: String) : MdBlock
    data class Bullet(val marker: String, val text: String) : MdBlock
    data class Paragraph(val text: String) : MdBlock
    data object Divider : MdBlock
}

private val numberedListRegex = Regex("^(\\d+\\.)\\s+(.*)$")
private val bulletListRegex = Regex("^[-*•]\\s+(.*)$")
private val headingRegex = Regex("^(#{1,4})\\s+(.*)$")
private val quoteRegex = Regex("^>\\s?(.*)$")
private val dividerRegex = Regex("^[-*_]{3,}$")

// Resilient callout openers: accepts optional leading bold/quote, optional colon, spaces, table/grid blocks, etc.
private val calloutOpenRegex = Regex(
    "^(?:\\*{1,2})?:::\\s*(verdict|ruling|final\\s*verdict|warning|caution|evidence|source|sources|tip|steps|alternative|box|summary|note|key|copy|copyable|template|panel|table|grid)(?:\\s*[:\\-–—]?\\s*(.*?))?(?:\\*{1,2})?$",
    RegexOption.IGNORE_CASE
)
private val calloutInlineRegex = Regex(
    "^(?:\\*{1,2})?:::\\s*(verdict|ruling|warning|caution|evidence|tip|box|copy|copyable|panel)\\s+(.+?)\\s*:::\\s*(?:\\*{1,2})?$",
    RegexOption.IGNORE_CASE
)
private val calloutCloseRegex = Regex("^(?:\\*{1,2})?:::\\s*(?:\\*{1,2})?$")
private val admonitionTagRegex = Regex("^\\[!(VERDICT|RULING|WARNING|CAUTION|EVIDENCE|TIP|NOTE|KEY|IMPORTANT|COPY)](?:\\s*(.*))?$", RegexOption.IGNORE_CASE)
private val standaloneVerdictHeadingRegex = Regex(
    "^(?:#{1,4}\\s*|(?:\\*{2}|__))?(?:(?:final|islamic|shariah|scholarly|clear|bottom[- ]line)\\s+)?(verdict|ruling|hukm)(?:\\s*[:\\-–—])?(?:\\*{2}|__)?\\s*(.*)$",
    RegexOption.IGNORE_CASE
)
private val tableSeparatorRegex = Regex("^\\|?\\s*:?-{1,}:?\\s*(\\|\\s*:?-{1,}:?\\s*)+\\|?$")
private val asciiBorderLineRegex = Regex("^\\+(?:[-=]+\\+)+$")
private val unicodeBorderLineRegex = Regex("^[┌├└╔╠╚][─━═┬┼┴╦╬╩]+[┐┤┘╗╣╝]$")

private fun isCopyToken(token: String): Boolean =
    token.lowercase() in setOf("copy", "copyable", "template", "panel")

private fun isTableToken(token: String): Boolean =
    token.lowercase() in setOf("table", "grid")

private fun mapCalloutKind(token: String): CalloutKind = when (token.lowercase().replace("\\s+".toRegex(), " ")) {
    "verdict", "ruling", "final verdict" -> CalloutKind.VERDICT
    "warning", "caution", "important" -> CalloutKind.WARNING
    "evidence", "source", "sources" -> CalloutKind.EVIDENCE
    "tip", "steps", "alternative" -> CalloutKind.TIP
    else -> CalloutKind.BOX
}

private fun splitTableRow(line: String): List<String> {
    var inner = line.trim()
    val delim = when {
        inner.contains('│') -> '│'
        inner.contains('║') -> '║'
        else -> '|'
    }
    if (inner.startsWith(delim)) inner = inner.drop(1)
    if (inner.endsWith(delim)) inner = inner.dropLast(1)
    return inner.split(delim).map { it.trim() }
}

private fun isBoxTableRowLine(trimmed: String): Boolean {
    return (trimmed.startsWith("│") && trimmed.endsWith("│") && trimmed.count { it == '│' } >= 3) ||
        (trimmed.startsWith("║") && trimmed.endsWith("║") && trimmed.count { it == '║' } >= 3) ||
        (trimmed.startsWith("|") && trimmed.endsWith("|") && trimmed.count { it == '|' } >= 3)
}

private fun isTableBorderLine(trimmed: String): Boolean =
    asciiBorderLineRegex.matches(trimmed) ||
        unicodeBorderLineRegex.matches(trimmed) ||
        tableSeparatorRegex.matches(trimmed)

/**
 * Attempts to convert a list of lines representing a Unicode box-drawing table (`┌─┬─┐ / │ A │ B │`),
 * ASCII `+---+---+` table, Markdown pipe table, or `Key: Value` pairs inside a `:::table` block
 * into a structured [MdBlock.Table].
 */
private fun tryParseFlexibleTable(lines: List<String>, title: String = ""): MdBlock.Table? {
    val nonEmpty = lines.map { it.trim() }.filter { it.isNotEmpty() }
    if (nonEmpty.isEmpty()) return null

    // 1. Pipe / Box-drawing rows (ignoring border lines)
    val contentRows = nonEmpty
        .filterNot { isTableBorderLine(it) }
        .filter { it.contains('|') || it.contains('│') || it.contains('║') }
        .map { splitTableRow(it) }
        .filter { row -> row.size >= 2 && row.any { it.isNotBlank() } }

    if (contentRows.size >= 2) {
        val headers = contentRows.first()
        val dataRows = contentRows.drop(1)
        return MdBlock.Table(headers = headers, rows = dataRows, title = title)
    }

    // 2. If inside :::table / :::grid and written as "Key: Value" lines, turn into crisp 2-column table
    if (title.isNotBlank() || nonEmpty.size >= 2) {
        val kvPairs = nonEmpty.mapNotNull { line ->
            val cleanLine = line.removePrefix("- ").removePrefix("• ").removePrefix("* ").trim()
            val colonIdx = cleanLine.indexOf(':')
            if (colonIdx in 2..42) {
                val k = cleanLine.substring(0, colonIdx).trim().trim('*', '_')
                val v = cleanLine.substring(colonIdx + 1).trim()
                if (k.isNotBlank() && v.isNotBlank()) listOf(k, v) else null
            } else {
                null
            }
        }
        if (kvPairs.size >= 2 && kvPairs.size == nonEmpty.size) {
            return MdBlock.Table(
                headers = listOf("Item", "Details"),
                rows = kvPairs,
                title = title
            )
        }
    }
    return null
}

internal fun parseMarkdownBlocks(raw: String): List<MdBlock> {
    val lines = raw.replace("\r\n", "\n").split("\n")
    val out = mutableListOf<MdBlock>()
    val paraBuffer = mutableListOf<String>()
    val quoteBuffer = mutableListOf<String>()

    fun flushPara() {
        if (paraBuffer.isNotEmpty()) {
            out.add(MdBlock.Paragraph(paraBuffer.joinToString("\n")))
            paraBuffer.clear()
        }
    }

    fun flushQuote() {
        if (quoteBuffer.isNotEmpty()) {
            val firstLine = quoteBuffer.firstOrNull().orEmpty().trim()
            val admMatch = admonitionTagRegex.matchEntire(firstLine)
            if (admMatch != null) {
                val token = admMatch.groupValues[1]
                val customTitle = admMatch.groupValues[2].trim().ifBlank {
                    token.lowercase().replaceFirstChar { it.uppercase() }
                }
                val body = quoteBuffer.drop(1).joinToString("\n").trim()
                if (body.isNotBlank()) {
                    if (isCopyToken(token)) {
                        out.add(MdBlock.CopyPanel(customTitle, body))
                    } else {
                        out.add(MdBlock.CalloutBox(mapCalloutKind(token), customTitle, body))
                    }
                } else {
                    out.add(MdBlock.Blockquote(quoteBuffer.joinToString("\n")))
                }
            } else {
                out.add(MdBlock.Blockquote(quoteBuffer.joinToString("\n")))
            }
            quoteBuffer.clear()
        }
    }

    var idx = 0
    while (idx < lines.size) {
        val line = lines[idx]
        val trimmed = line.trim()

        // 0. Single-line inline callout (e.g. :::verdict Haram due to ToS violation :::)
        val inlineBoxMatch = calloutInlineRegex.matchEntire(trimmed)
        if (inlineBoxMatch != null) {
            flushPara()
            flushQuote()
            val token = inlineBoxMatch.groupValues[1]
            val body = inlineBoxMatch.groupValues[2].trim()
            if (body.isNotBlank()) {
                if (isCopyToken(token)) {
                    out.add(MdBlock.CopyPanel("Copyable Panel", body))
                } else {
                    val kind = mapCalloutKind(token)
                    val title = if (kind == CalloutKind.VERDICT) "Final Verdict" else token.replaceFirstChar { it.uppercase() }
                    out.add(MdBlock.CalloutBox(kind, title, body))
                }
            }
            idx++
            continue
        }

        // 1. Structured Callout / Copyable Box / Table Block (:::verdict, :::box, :::copy, :::table, :::grid)
        val boxMatch = calloutOpenRegex.matchEntire(trimmed)
        if (boxMatch != null && !calloutCloseRegex.matches(trimmed)) {
            flushPara()
            flushQuote()
            val token = boxMatch.groupValues[1]
            val rawTitle = boxMatch.groupValues[2].trim().trim('*', '_', ':').trim()
            val bodyLines = mutableListOf<String>()
            idx++
            while (idx < lines.size && !calloutCloseRegex.matches(lines[idx].trim())) {
                // Stop gracefully if the model forgot closing ::: and started a brand new ::: block
                if (calloutOpenRegex.matches(lines[idx].trim())) break
                bodyLines.add(lines[idx])
                idx++
            }
            if (idx < lines.size && calloutCloseRegex.matches(lines[idx].trim())) {
                idx++
            }
            val body = bodyLines.joinToString("\n").trim()
            if (body.isNotBlank()) {
                when {
                    isTableToken(token) -> {
                        val parsedTable = tryParseFlexibleTable(bodyLines, title = rawTitle)
                        if (parsedTable != null) {
                            out.add(parsedTable)
                        } else {
                            out.add(MdBlock.CalloutBox(CalloutKind.BOX, rawTitle.ifBlank { "Structured Summary" }, body))
                        }
                    }
                    isCopyToken(token) -> {
                        out.add(MdBlock.CopyPanel(rawTitle.ifBlank { "Copyable Panel" }, body))
                    }
                    else -> {
                        val kind = mapCalloutKind(token)
                        val title = rawTitle.ifBlank {
                            if (kind == CalloutKind.VERDICT) "Final Verdict" else token.lowercase().replaceFirstChar { it.uppercase() }
                        }
                        out.add(MdBlock.CalloutBox(kind, title, body))
                    }
                }
            } else if (rawTitle.isNotBlank()) {
                if (isCopyToken(token)) {
                    out.add(MdBlock.CopyPanel("Copyable Panel", rawTitle))
                } else {
                    val kind = mapCalloutKind(token)
                    out.add(MdBlock.CalloutBox(kind, if (kind == CalloutKind.VERDICT) "Final Verdict" else token.replaceFirstChar { it.uppercase() }, rawTitle))
                }
            }
            continue
        }

        // 2. Fenced Code / Copyable / Verdict / Table Block (```lang ... ```)
        if (trimmed.startsWith("```")) {
            flushPara()
            flushQuote()
            val label = trimmed.removePrefix("```").trim()
            val codeLines = mutableListOf<String>()
            idx++
            while (idx < lines.size && !lines[idx].trim().startsWith("```")) {
                codeLines.add(lines[idx])
                idx++
            }
            if (idx < lines.size && lines[idx].trim().startsWith("```")) {
                idx++
            }
            val code = codeLines.joinToString("\n").trimEnd()
            if (code.isNotBlank()) {
                val labelLower = label.lowercase()
                val looksLikeBoxOrAsciiTable = codeLines.any {
                    unicodeBorderLineRegex.matches(it.trim()) || asciiBorderLineRegex.matches(it.trim())
                }
                when {
                    labelLower in setOf("table", "grid") || (labelLower in setOf("", "text", "markdown", "md") && looksLikeBoxOrAsciiTable) -> {
                        val parsedTable = tryParseFlexibleTable(codeLines)
                        if (parsedTable != null) {
                            out.add(parsedTable)
                        } else {
                            out.add(MdBlock.CodeBlock(label, code))
                        }
                    }
                    labelLower in setOf("verdict", "ruling", "warning", "evidence", "tip") -> {
                        val kind = mapCalloutKind(labelLower)
                        out.add(MdBlock.CalloutBox(kind, if (kind == CalloutKind.VERDICT) "Final Verdict" else label.replaceFirstChar { it.uppercase() }, code))
                    }
                    labelLower in setOf("copy", "copyable", "panel", "template", "dua", "text") -> {
                        out.add(MdBlock.CopyPanel(label.replaceFirstChar { it.uppercase() }, code))
                    }
                    else -> {
                        out.add(MdBlock.CodeBlock(label, code))
                    }
                }
            }
            continue
        }

        // 3a. Standard Markdown Table (Header line + |---|---| separator + rows)
        if (trimmed.contains("|") && idx + 1 < lines.size && tableSeparatorRegex.matches(lines[idx + 1].trim())) {
            flushPara()
            flushQuote()
            val headers = splitTableRow(trimmed)
            idx += 2
            val tableRows = mutableListOf<List<String>>()
            while (idx < lines.size && lines[idx].trim().contains("|") && lines[idx].trim().isNotBlank()) {
                val rowTrimmed = lines[idx].trim()
                if (!tableSeparatorRegex.matches(rowTrimmed)) {
                    tableRows.add(splitTableRow(rowTrimmed))
                }
                idx++
            }
            if (headers.isNotEmpty()) {
                out.add(MdBlock.Table(headers, tableRows))
            }
            continue
        }

        // 3b. Unicode box-drawing table (┌──┬──┐ / │ Col │ Col │) OR ASCII +---+---+ table
        if (asciiBorderLineRegex.matches(trimmed) || unicodeBorderLineRegex.matches(trimmed) ||
            ((trimmed.startsWith("│") || trimmed.startsWith("║")) && isBoxTableRowLine(trimmed))
        ) {
            val blockLines = mutableListOf<String>()
            var look = idx
            while (look < lines.size) {
                val t = lines[look].trim()
                if (t.isEmpty()) break
                if (isTableBorderLine(t) || isBoxTableRowLine(t)) {
                    blockLines.add(t)
                    look++
                } else {
                    break
                }
            }
            val parsedTable = tryParseFlexibleTable(blockLines)
            if (parsedTable != null) {
                flushPara()
                flushQuote()
                out.add(parsedTable)
                idx = look
                continue
            }
        }

        // 3c. Loose pipe-separated table (model forgot the |---|---| separator line)
        if (trimmed.startsWith("|") && trimmed.endsWith("|") && trimmed.count { it == '|' } >= 3 &&
            idx + 1 < lines.size && isBoxTableRowLine(lines[idx + 1].trim())
        ) {
            val blockLines = mutableListOf<String>()
            var look = idx
            while (look < lines.size && isBoxTableRowLine(lines[look].trim())) {
                blockLines.add(lines[look].trim())
                look++
            }
            val parsedTable = tryParseFlexibleTable(blockLines)
            if (parsedTable != null) {
                flushPara()
                flushQuote()
                out.add(parsedTable)
                idx = look
                continue
            }
        }

        if (trimmed.isEmpty()) {
            flushPara()
            flushQuote()
            idx++
            continue
        }

        // 4. Standalone Verdict Heading / Bold Verdict line (fallback if LLM forgot :::verdict wrapper)
        val verdictMatch = standaloneVerdictHeadingRegex.matchEntire(trimmed)
        if (verdictMatch != null && (trimmed.startsWith("#") || trimmed.startsWith("**") || trimmed.startsWith("__") || trimmed.endsWith(":"))) {
            flushPara()
            flushQuote()
            val trailingOnSameLine = verdictMatch.groupValues[2].trim().trimStart(':').trim()
            val bodyLines = mutableListOf<String>()
            if (trailingOnSameLine.isNotBlank()) {
                bodyLines.add(trailingOnSameLine)
            }
            idx++
            while (idx < lines.size) {
                val nextTrim = lines[idx].trim()
                if (nextTrim.isEmpty()) {
                    if (bodyLines.isNotEmpty()) break
                    idx++
                    continue
                }
                if (headingRegex.matches(nextTrim) || dividerRegex.matches(nextTrim) || calloutOpenRegex.matches(nextTrim) || nextTrim.startsWith("```")) {
                    break
                }
                bodyLines.add(lines[idx])
                idx++
            }
            val body = bodyLines.joinToString("\n").trim()
            if (body.isNotBlank()) {
                out.add(MdBlock.CalloutBox(CalloutKind.VERDICT, "Final Verdict", body))
                continue
            } else {
                out.add(MdBlock.Heading(3, "Final Verdict"))
                continue
            }
        }

        val qMatch = quoteRegex.matchEntire(trimmed)
        if (qMatch != null) {
            flushPara()
            quoteBuffer.add(qMatch.groupValues[1].trim())
            idx++
            continue
        } else {
            flushQuote()
        }
        if (dividerRegex.matches(trimmed)) {
            flushPara()
            out.add(MdBlock.Divider)
            idx++
            continue
        }
        val hMatch = headingRegex.matchEntire(trimmed)
        if (hMatch != null) {
            flushPara()
            val level = hMatch.groupValues[1].length.coerceIn(1, 3)
            out.add(MdBlock.Heading(level, hMatch.groupValues[2].trim()))
            idx++
            continue
        }
        val bMatch = bulletListRegex.matchEntire(trimmed)
        if (bMatch != null) {
            flushPara()
            out.add(MdBlock.Bullet("•", bMatch.groupValues[1].trim()))
            idx++
            continue
        }
        val nMatch = numberedListRegex.matchEntire(trimmed)
        if (nMatch != null) {
            flushPara()
            out.add(MdBlock.Bullet(nMatch.groupValues[1], nMatch.groupValues[2].trim()))
            idx++
            continue
        }
        paraBuffer.add(line)
        idx++
    }
    flushPara()
    flushQuote()
    return out
}

private fun isArabicScriptChar(ch: Char): Boolean {
    val code = ch.code
    return (code in 0x0600..0x06FF) || (code in 0x0750..0x077F) || (code in 0x08A0..0x08FF) || (code in 0xFB50..0xFDFF) || (code in 0xFE70..0xFEFF)
}

private fun buildInlineAnnotated(
    raw: String,
    cfg: InlineStyleConfig,
    onOpenUrl: (String) -> Unit
): AnnotatedString = buildAnnotatedString {
    appendInlineRecursive(raw, cfg, onOpenUrl, depth = 0)
}

private fun AnnotatedString.Builder.appendInlineRecursive(
    raw: String,
    cfg: InlineStyleConfig,
    onOpenUrl: (String) -> Unit,
    depth: Int
) {
    if (depth > 5) {
        append(raw)
        return
    }
    var i = 0
    val len = raw.length
    while (i < len) {
        // Custom Multi-Font Tags: [serif], [arabic], [mono], [display], [cursive]
        if (raw[i] == '[') {
            val fontHandled = tryParseFontTag(raw, i, cfg, onOpenUrl, depth)
            if (fontHandled > i) {
                i = fontHandled
                continue
            }

            // Markdown clickable link: [label](https://...)
            val closeBracket = raw.indexOf(']', i + 1)
            if (closeBracket > i + 1 && closeBracket + 1 < len && raw[closeBracket + 1] == '(') {
                val closeParen = raw.indexOf(')', closeBracket + 2)
                if (closeParen > closeBracket + 2) {
                    val label = raw.substring(i + 1, closeBracket)
                    val url = raw.substring(closeBracket + 2, closeParen).trim()
                    if (url.startsWith("http://") || url.startsWith("https://")) {
                        val linkStyle = TextLinkStyles(
                            style = SpanStyle(
                                color = cfg.linkColor,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline
                            )
                        )
                        val annotation = LinkAnnotation.Url(
                            url = url,
                            styles = linkStyle,
                            linkInteractionListener = { onOpenUrl(url) }
                        )
                        pushLink(annotation)
                        append("$label ↗")
                        pop()
                        i = closeParen + 1
                        continue
                    }
                }
            }
        }

        // Bare URL: https://... or http://...
        if (raw.startsWith("https://", i) || raw.startsWith("http://", i)) {
            var end = i
            while (end < len && !raw[end].isWhitespace() && raw[end] !in listOf(')', ']', ',', ';', '"', '\'')) {
                end++
            }
            while (end > i && raw[end - 1] in listOf('.', '!', '?')) end--
            val url = raw.substring(i, end)
            if (url.length > 10) {
                val cleanDisplay = url.removePrefix("https://").removePrefix("http://").removeSuffix("/")
                val annotation = LinkAnnotation.Url(
                    url = url,
                    styles = TextLinkStyles(
                        style = SpanStyle(
                            color = cfg.linkColor,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = TextDecoration.Underline
                        )
                    ),
                    linkInteractionListener = { onOpenUrl(url) }
                )
                pushLink(annotation)
                append("$cleanDisplay ↗")
                pop()
                i = end
                continue
            }
        }

        // HTML underline: <u>text</u>
        if (raw.startsWith("<u>", i, ignoreCase = true)) {
            val end = raw.indexOf("</u>", i + 3, ignoreCase = true)
            if (end > i + 3) {
                withStyle(
                    SpanStyle(
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Medium,
                        color = cfg.underlineColor
                    )
                ) {
                    appendInlineRecursive(raw.substring(i + 3, end), cfg, onOpenUrl, depth + 1)
                }
                i = end + 4
                continue
            }
        }

        // Strikethrough: ~~text~~
        if (raw.startsWith("~~", i)) {
            val end = raw.indexOf("~~", i + 2)
            if (end > i + 2) {
                withStyle(
                    SpanStyle(
                        textDecoration = TextDecoration.LineThrough,
                        color = cfg.baseColor.copy(alpha = 0.72f)
                    )
                ) {
                    appendInlineRecursive(raw.substring(i + 2, end), cfg, onOpenUrl, depth + 1)
                }
                i = end + 2
                continue
            }
        }

        // Bold + Italic: ***text***
        if (raw.startsWith("***", i)) {
            val end = raw.indexOf("***", i + 3)
            if (end > i + 3) {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic,
                        color = cfg.boldColor
                    )
                ) {
                    appendInlineRecursive(raw.substring(i + 3, end), cfg, onOpenUrl, depth + 1)
                }
                i = end + 3
                continue
            }
        }

        // Bold: **text**
        if (raw.startsWith("**", i)) {
            val end = raw.indexOf("**", i + 2)
            if (end > i + 2) {
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.ExtraBold,
                        color = cfg.boldColor
                    )
                ) {
                    appendInlineRecursive(raw.substring(i + 2, end), cfg, onOpenUrl, depth + 1)
                }
                i = end + 2
                continue
            }
        }

        // Highlight: ==text==
        if (raw.startsWith("==", i)) {
            val end = raw.indexOf("==", i + 2)
            if (end > i + 2) {
                withStyle(
                    SpanStyle(
                        background = cfg.highlightBg,
                        color = cfg.highlightText,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(" ")
                    appendInlineRecursive(raw.substring(i + 2, end), cfg, onOpenUrl, depth + 1)
                    append(" ")
                }
                i = end + 2
                continue
            }
        }

        // Underline: __text__
        if (raw.startsWith("__", i)) {
            val end = raw.indexOf("__", i + 2)
            if (end > i + 2) {
                withStyle(
                    SpanStyle(
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.SemiBold,
                        color = cfg.underlineColor
                    )
                ) {
                    appendInlineRecursive(raw.substring(i + 2, end), cfg, onOpenUrl, depth + 1)
                }
                i = end + 2
                continue
            }
        }

        // Inline Code: `code`
        if (raw[i] == '`') {
            val end = raw.indexOf('`', i + 1)
            if (end > i + 1) {
                withStyle(
                    SpanStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        background = cfg.codeBg,
                        color = cfg.codeText
                    )
                ) {
                    append(" ${raw.substring(i + 1, end)} ")
                }
                i = end + 1
                continue
            }
        }

        // Italic: *text*
        if (raw[i] == '*' && i + 1 < len && raw[i + 1] != ' ' && raw[i + 1] != '*') {
            val end = raw.indexOf('*', i + 1)
            if (end > i + 1 && raw[end - 1] != ' ') {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = cfg.baseColor)) {
                    appendInlineRecursive(raw.substring(i + 1, end), cfg, onOpenUrl, depth + 1)
                }
                i = end + 1
                continue
            }
        }

        // Italic: _text_
        if (raw[i] == '_' && (i == 0 || !raw[i - 1].isLetterOrDigit()) && i + 1 < len && raw[i + 1] != ' ' && raw[i + 1] != '_') {
            val end = raw.indexOf('_', i + 1)
            if (end > i + 1 && raw[end - 1] != ' ' && (end + 1 == len || !raw[end + 1].isLetterOrDigit())) {
                withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = cfg.baseColor)) {
                    appendInlineRecursive(raw.substring(i + 1, end), cfg, onOpenUrl, depth + 1)
                }
                i = end + 1
                continue
            }
        }

        // Automatic crisp Arabic script styling for inline Quranic / Dua runs
        if (isArabicScriptChar(raw[i])) {
            var end = i + 1
            while (end < len && (isArabicScriptChar(raw[end]) || raw[end] == ' ' || raw[end] == '،' || raw[end] == '؛' || raw[end] == '؟' || raw[end] == '۝')) {
                end++
            }
            while (end > i + 1 && raw[end - 1] == ' ') end--
            withStyle(
                SpanStyle(
                    fontFamily = ArabicFontFamily,
                    fontSize = 19.sp,
                    color = cfg.boldColor
                )
            ) {
                append(raw.substring(i, end))
            }
            i = end
            continue
        }

        append(raw[i])
        i++
    }
}

private fun AnnotatedString.Builder.tryParseFontTag(
    raw: String,
    startIndex: Int,
    cfg: InlineStyleConfig,
    onOpenUrl: (String) -> Unit,
    depth: Int
): Int {
    val tags = listOf(
        "serif" to SpanStyle(fontFamily = FontFamily.Serif, fontStyle = FontStyle.Normal),
        "arabic" to SpanStyle(fontFamily = ArabicFontFamily, fontSize = 20.sp, color = cfg.boldColor),
        "mono" to SpanStyle(fontFamily = JetBrainsMonoFontFamily, color = cfg.codeText),
        "display" to SpanStyle(fontFamily = OutfitFontFamily, fontWeight = FontWeight.ExtraBold, color = cfg.displayColor),
        "cursive" to SpanStyle(fontFamily = FontFamily.Cursive, fontSize = 18.sp, color = cfg.displayColor)
    )
    for ((tagName, style) in tags) {
        val openTag = "[$tagName]"
        val closeTag = "[/$tagName]"
        if (raw.startsWith(openTag, startIndex, ignoreCase = true)) {
            val end = raw.indexOf(closeTag, startIndex + openTag.length, ignoreCase = true)
            if (end > startIndex + openTag.length) {
                withStyle(style) {
                    appendInlineRecursive(raw.substring(startIndex + openTag.length, end), cfg, onOpenUrl, depth + 1)
                }
                return end + closeTag.length
            }
        }
    }
    return startIndex
}

private fun stripInlineFormattingForCopy(text: String): String = text
    .replace(Regex("\\[/?(serif|arabic|mono|display|cursive)]", RegexOption.IGNORE_CASE), "")
    .replace(Regex("\\*\\*\\*(.*?)\\*\\*\\*"), "$1")
    .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
    .replace(Regex("__(.*?)__"), "$1")
    .replace(Regex("==(.*?)=="), "$1")
    .replace(Regex("</?u>", RegexOption.IGNORE_CASE), "")
    .trim()

/**
 * Strips markdown symbols and custom font/control tags cleanly so expressive voice TTS
 * reads natural prose without saying "asterisk" or "bracket".
 */
fun stripMarkdownForSpeech(markdown: String): String = markdown
    .replace(Regex("\\[\\[CHAT_TITLE:[^\\]]+]]"), "")
    .replace(Regex("\\[\\[ACTION:[^\\]]+]]"), "")
    .replace(Regex("\\[/?(serif|arabic|mono|display|cursive)]", RegexOption.IGNORE_CASE), "")
    .replace(Regex("```[\\s\\S]*?```"), " ")
    .replace(Regex("^:::[^\\n]*$", RegexOption.MULTILINE), " ")
    .replace(Regex("\\[!(VERDICT|RULING|WARNING|CAUTION|EVIDENCE|TIP|NOTE|KEY|IMPORTANT|COPY)]", RegexOption.IGNORE_CASE), "")
    .replace(Regex("\\[([^\\]]+)\\]\\((https?://[^)]+)\\)"), "$1")
    .replace(Regex("https?://\\S+"), "")
    .replace(Regex("</?u>", RegexOption.IGNORE_CASE), "")
    .replace(Regex("^#{1,6}\\s*", RegexOption.MULTILINE), "")
    .replace(Regex("^>\\s*", RegexOption.MULTILINE), "")
    .replace(Regex("\\|"), ", ")
    .replace(Regex("~~(.*?)~~"), "$1")
    .replace(Regex("\\*\\*\\*(.*?)\\*\\*\\*"), "$1")
    .replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
    .replace(Regex("__(.*?)__"), "$1")
    .replace(Regex("==(.*?)=="), "$1")
    .replace(Regex("\\*(.*?)\\*"), "$1")
    .replace(Regex("(?<![A-Za-z0-9])_([^_]+)_(?![A-Za-z0-9])"), "$1")
    .replace(Regex("`([^`]*)`"), "$1")
    .replace(Regex("^[-*•]\\s+", RegexOption.MULTILINE), "")
    .replace(Regex("\\s+"), " ")
    .trim()

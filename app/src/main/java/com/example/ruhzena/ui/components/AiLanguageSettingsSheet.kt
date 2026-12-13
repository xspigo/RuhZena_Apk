package com.example.ruhzena.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ruhzena.ai.agent.AiLanguageOption
import com.example.ruhzena.ai.agent.AiWorldLanguages
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.core.ui.GlassFilterChip
import com.example.ui.theme.LocalRuhZenaPalette

/**
 * Searchable, vast 100+ world language selector sheet for RuhZena AI responses.
 * Accessible directly from the AI header AND from Settings -> Appearance & Language.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiLanguageSettingsSheet(
    selectedLanguageCode: String,
    onSelectLanguageCode: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val activeOption = remember(selectedLanguageCode) {
        AiWorldLanguages.findByCode(selectedLanguageCode)
    }
    val filteredLanguages = remember(searchQuery) {
        AiWorldLanguages.search(searchQuery)
    }
    val quickPopular = remember {
        AiWorldLanguages.popularCodes.map { AiWorldLanguages.findByCode(it) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surfaceBg,
        contentColor = palette.textPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 4.dp)
                .testTag("ai_language_settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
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
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(palette.accentPrimary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isBn) "AI কথা বলার ভাষা (${AiWorldLanguages.all.size - 1}+ ভাষা)"
                            else "AI Response Language (${AiWorldLanguages.all.size - 1}+ Languages)",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBn) "সক্রিয়: ${activeOption.displayLabel}"
                            else "Active: ${activeOption.displayLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.accentSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("ai_language_sheet_close")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isBn) "বন্ধ করুন" else "Close",
                        tint = palette.textSecondary
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = if (isBn) "যেকোনো ভাষা খুঁজুন (যেমন: English, Arabic, Urdu, Spanish...)"
                        else "Search any language (e.g. Arabic, Urdu, Turkish, Spanish...)",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = palette.accentSoft
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isBn) "মুছুন" else "Clear search",
                                tint = palette.textMuted
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accentSoft,
                    unfocusedBorderColor = palette.borderNeutral,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    cursorColor = palette.gold
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_language_search_input")
            )

            if (searchQuery.isBlank()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickPopular.forEach { option ->
                        val isSelected = activeOption.code.equals(option.code, ignoreCase = true)
                        GlassFilterChip(
                            label = if (option.isAuto) {
                                if (isBn) "অটো" else "Auto"
                            } else {
                                option.nativeName
                            },
                            selected = isSelected,
                            onClick = {
                                onSelectLanguageCode(option.code)
                                onDismiss()
                            },
                            modifier = Modifier.testTag("ai_lang_quick_${option.code}")
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 240.dp, max = 420.dp),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(
                    items = filteredLanguages,
                    key = { it.code }
                ) { option ->
                    val isSelected = activeOption.code.equals(option.code, ignoreCase = true)
                    AiLanguageOptionRow(
                        option = option,
                        selected = isSelected,
                        isBn = isBn,
                        onClick = {
                            onSelectLanguageCode(option.code)
                            onDismiss()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiLanguageOptionRow(
    option: AiLanguageOption,
    selected: Boolean,
    isBn: Boolean,
    onClick: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) palette.accentContainer else palette.blockBg
            )
            .border(
                width = if (selected) 1.2.dp else 0.7.dp,
                color = if (selected) palette.borderAccent else palette.borderNeutral.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp)
            .testTag("ai_lang_item_${option.code}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            if (option.isAuto) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = palette.gold,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (option.isAuto && isBn) "অটো-ম্যাচ (আপনার বার্তার ভাষা)" else option.nameEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) palette.gold else palette.textPrimary,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (option.isAuto) {
                        if (isBn) "আপনি যে ভাষায় লিখবেন AI সেই ভাষাতেই উত্তর দেবে"
                        else "Automatically replies strictly in the language you write"
                    } else {
                        "${option.nativeName} • ${option.region}"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (selected) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(palette.gold),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = if (isBn) "নির্বাচিত" else "Selected",
                    tint = Color(0xFF0A0E14),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

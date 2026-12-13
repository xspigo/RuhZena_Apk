package com.example.ruhzena.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.core.ui.GlassFilterChip
import com.example.ruhzena.core.ui.StatusPillBadge
import com.example.ruhzena.media.ActiveTtsEngine
import com.example.ruhzena.media.RuhZenaSpeechPlayer
import com.example.ruhzena.media.kokoro.KokoroInstallState
import com.example.ruhzena.media.kokoro.KokoroVoiceCatalog
import com.example.ruhzena.media.kokoro.KokoroVoiceGender
import com.example.ruhzena.media.neural.OnlineNeuralVoiceCatalog
import com.example.ui.theme.LocalRuhZenaPalette
import kotlin.math.abs

/**
 * Unified RuhZena Voice Studio Card with TWO cleanly separated TTS systems:
 *  1. Online Multilingual Neural TTS (100% Free, Unlimited, No API Key — accurate Arabic, English,
 *     Mixed Arabic-English, Bangla, Urdu, Turkish, Indonesian, Malay & French neural voices with
 *     automatic offline fallback).
 *  2. Offline Built-in TTS (100% Offline Android Device Voice — separate voice picker & preview,
 *     zero internet required).
 * Quran recitation ALWAYS uses authentic recorded Qari audio (never TTS).
 */
@Composable
fun KokoroVoiceSettingsCard(
    selectedVoiceId: String,
    selectedOnlineVoiceId: String = OnlineNeuralVoiceCatalog.AUTO_VOICE_ID,
    characterGender: String,
    legacySpeechVoiceStyle: String,
    installState: KokoroInstallState = KokoroInstallState.NotInstalled,
    installedVoices: Set<String> = emptySet(),
    downloadingVoiceId: String? = null,
    speakingItemId: String? = null,
    loadingSpeechItemId: String? = null,
    isBangla: Boolean,
    ttsSpeechSpeed: Float = 1.0f,
    ttsEngineMode: String = RuhZenaSpeechPlayer.TTS_ENGINE_ONLINE_NEURAL,
    activeTtsEngine: ActiveTtsEngine = ActiveTtsEngine.ONLINE_NEURAL,
    ttsEngineNotice: String? = null,
    onSelectTtsEngineMode: (String) -> Unit = {},
    onSelectOnlineVoice: (String) -> Unit = {},
    onPreviewOnlineVoice: (String) -> Unit = {},
    onSelectSpeechSpeed: (Float) -> Unit = {},
    onSelectVoice: (String) -> Unit,
    onPreviewVoice: (String) -> Unit,
    onDownloadModel: () -> Unit = {},
    onCancelDownload: () -> Unit = {},
    onUninstallModel: () -> Unit = {}
) {
    val palette = LocalRuhZenaPalette.current
    var offlineDropdownExpanded by remember { mutableStateOf(false) }
    var onlineDropdownExpanded by remember { mutableStateOf(false) }

    val isOnlineMode = !ttsEngineMode.equals(RuhZenaSpeechPlayer.TTS_ENGINE_OFFLINE_NATIVE, ignoreCase = true) &&
        !ttsEngineMode.equals("NATIVE_OFFLINE", ignoreCase = true)

    // Offline voice state
    val isOfflineAuto = KokoroVoiceCatalog.isAutoMode(selectedVoiceId)
    val effectiveOfflineVoice = remember(selectedVoiceId, characterGender, legacySpeechVoiceStyle) {
        KokoroVoiceCatalog.resolveEffectiveVoice(selectedVoiceId, characterGender, legacySpeechVoiceStyle)
    }
    val autoResolvedOfflineVoice = remember(characterGender, legacySpeechVoiceStyle) {
        KokoroVoiceCatalog.resolveEffectiveVoice(KokoroVoiceCatalog.AUTO_VOICE_ID, characterGender, legacySpeechVoiceStyle)
    }

    // Online neural voice state (completely separate from offline voice)
    val isOnlineAuto = OnlineNeuralVoiceCatalog.isAuto(selectedOnlineVoiceId)
    val selectedOnlineVoice = remember(selectedOnlineVoiceId) {
        OnlineNeuralVoiceCatalog.findById(selectedOnlineVoiceId)
    }
    val cleanOnlineId = selectedOnlineVoice?.id ?: OnlineNeuralVoiceCatalog.AUTO_VOICE_ID

    val offlinePreviewId = "kokoro_preview_${effectiveOfflineVoice.id}"
    val onlinePreviewId = "online_neural_preview_$cleanOnlineId"
    val activePreviewId = if (isOnlineMode) onlinePreviewId else offlinePreviewId
    val isPreviewLoading = loadingSpeechItemId == activePreviewId
    val isPreviewPlaying = speakingItemId == activePreviewId

    val activeEngineBadgeLabel = when {
        isOnlineMode && activeTtsEngine == ActiveTtsEngine.ONLINE_FALLBACK_OFFLINE ->
            if (isBangla) "ফলব্যাক: অফলাইন" else "Fallback: Offline"
        isOnlineMode ->
            if (isBangla) "অনলাইন নিউরাল (ফ্রি)" else "Online Neural (Free)"
        else ->
            if (isBangla) "অফলাইন বিল্ট-ইন" else "Offline Built-in"
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kokoro_voice_settings_card"),
        accentBorder = true,
        elevated = true
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            // Header + Live Active Engine Status Pill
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
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.accentPrimary.copy(alpha = 0.16f))
                            .border(0.9.dp, palette.borderAccent, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = null,
                            tint = palette.accentSoft,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (isBangla) "রূহযেনা ভয়েস ইঞ্জিন (TTS)" else "RuhZena Voice Engine (TTS)",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isBangla) {
                                "আলাদা অনলাইন বহুভাষিক নিউরাল ও অফলাইন বিল্ট-ইন ভয়েস"
                            } else {
                                "Separate Free Online Multilingual Neural & Offline Built-in TTS"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                StatusPillBadge(
                    label = activeEngineBadgeLabel,
                    accentColor = if (isOnlineMode && activeTtsEngine != ActiveTtsEngine.ONLINE_FALLBACK_OFFLINE) {
                        palette.gold
                    } else {
                        palette.accentSoft
                    },
                    icon = if (isOnlineMode && activeTtsEngine != ActiveTtsEngine.ONLINE_FALLBACK_OFFLINE) {
                        Icons.Default.Cloud
                    } else {
                        Icons.Default.OfflinePin
                    }
                )
            }

            // Separate Online vs Offline TTS System Switcher
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = if (isBangla) "টিটিএস সিস্টেম (অনলাইন / অফলাইন)" else "TTS System (Online / Offline)",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassFilterChip(
                        label = if (isBangla) "অনলাইন নিউরাল (ফ্রি)" else "Online Neural (Free)",
                        selected = isOnlineMode,
                        icon = Icons.Default.Cloud,
                        onClick = { onSelectTtsEngineMode(RuhZenaSpeechPlayer.TTS_ENGINE_ONLINE_NEURAL) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tts_engine_online_btn")
                    )
                    GlassFilterChip(
                        label = if (isBangla) "অফলাইন বিল্ট-ইন" else "Offline Built-in",
                        selected = !isOnlineMode,
                        icon = Icons.Default.OfflinePin,
                        onClick = { onSelectTtsEngineMode(RuhZenaSpeechPlayer.TTS_ENGINE_OFFLINE_NATIVE) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tts_engine_offline_btn")
                    )
                }
            }

            // Status / Fallback / Quran Qari Integrity Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accentPrimary.copy(alpha = 0.10f))
                    .border(0.8.dp, palette.borderAccent, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = if (isOnlineMode) palette.gold else palette.accentSoft,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = when {
                        !ttsEngineNotice.isNullOrBlank() -> ttsEngineNotice
                        isOnlineMode -> if (isBangla) {
                            "সম্পূর্ণ ফ্রি ও সীমাহীন অনলাইন বহুভাষিক নিউরাল ভয়েস (স্পষ্ট আরবি, ইংরেজি ও বাংলা)। ইন্টারনেট না থাকলে অটো অফলাইন ভয়েসে চলবে। কুরআন তিলাওয়াত সর্বদা আসল ক্বারীর কণ্ঠেই থাকবে।"
                        } else {
                            "100% free unlimited Online Multilingual Neural TTS — accurate Arabic, English, mixed AR/EN & Bangla with zero API keys, and automatic Offline fallback. Quran recitation always uses authentic recorded Qari audio."
                        }
                        else -> if (isBangla) {
                            "সম্পূর্ণ অফলাইন বিল্ট-ইন ডিভাইস ভয়েস চালু আছে — ইন্টারনেট ছাড়াই সাথে সাথে বাজবে।"
                        } else {
                            "Offline Built-in TTS active — works 100% offline with zero internet usage and instant playback."
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textPrimary
                )
            }

            if (isOnlineMode) {
                // ── ONLINE MULTILINGUAL NEURAL VOICE PICKER (SEPARATE FROM OFFLINE) ──
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.blockBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.borderAccent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onlineDropdownExpanded = true }
                            .testTag("online_neural_voice_dropdown_trigger")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(palette.gold.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Cloud,
                                        contentDescription = null,
                                        tint = palette.gold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isOnlineAuto || selectedOnlineVoice == null) {
                                            if (isBangla) "অটো বহুভাষিক (আরবি, ইংরেজি ও বাংলা)" else "Auto Multilingual (Arabic, English & More)"
                                        } else {
                                            selectedOnlineVoice.displayName
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (isOnlineAuto || selectedOnlineVoice == null) {
                                            if (isBangla) "ভাষা ও প্রোফাইল অনুযায়ী সেরা নিউরাল কণ্ঠ" else "Picks native Saudi Arabic, Multilingual EN/AR, or Bangla automatically"
                                        } else {
                                            selectedOnlineVoice.subtitle
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (onlineDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isBangla) "অনলাইন ভয়েস নির্বাচন করুন" else "Select online neural voice",
                                tint = palette.gold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = onlineDropdownExpanded,
                        onDismissRequest = { onlineDropdownExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .heightIn(max = 380.dp)
                            .background(palette.surfaceBg)
                            .border(1.dp, palette.borderAccent, RoundedCornerShape(14.dp))
                            .testTag("online_neural_voice_dropdown_menu")
                    ) {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = if (isBangla) "অটো বহুভাষিক (প্রস্তাবিত)" else "Auto Multilingual (Recommended)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOnlineAuto) palette.gold else palette.textPrimary
                                        )
                                        Text(
                                            text = if (isBangla) {
                                                "আরবির জন্য সৌদি ফুসহা, ইংরেজি/মিশ্রর জন্য মাল্টিলিঙ্গুয়াল নিউরাল"
                                            } else {
                                                "Saudi Fusha for Arabic • Multilingual Neural for English & mixed AR/EN"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                },
                                trailingIcon = {
                                    if (isOnlineAuto) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = palette.gold)
                                    }
                                },
                                onClick = {
                                    onlineDropdownExpanded = false
                                    onSelectOnlineVoice(OnlineNeuralVoiceCatalog.AUTO_VOICE_ID)
                                },
                                modifier = Modifier.testTag("online_voice_opt_auto")
                            )

                            HorizontalDivider(color = palette.borderNeutral)

                            Text(
                                text = if (isBangla) "বহুভাষিক (ইংরেজি + আরবি একসাথে)" else "MULTILINGUAL (ENGLISH + ARABIC)",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.gold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            OnlineNeuralVoiceCatalog.curatedVoices.filter { it.isMultilingual }.forEach { voice ->
                                val isSelected = !isOnlineAuto && selectedOnlineVoice?.id == voice.id
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = voice.displayName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) palette.gold else palette.textPrimary
                                            )
                                            Text(
                                                text = voice.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = palette.gold)
                                        }
                                    },
                                    onClick = {
                                        onlineDropdownExpanded = false
                                        onSelectOnlineVoice(voice.id)
                                    },
                                    modifier = Modifier.testTag("online_voice_opt_${voice.id}")
                                )
                            }

                            HorizontalDivider(color = palette.borderNeutral)

                            Text(
                                text = if (isBangla) "বিশুদ্ধ আরবি নিউরাল ভয়েস" else "DEDICATED ARABIC NEURAL VOICES",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentSoft,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            OnlineNeuralVoiceCatalog.curatedVoices.filter { !it.isMultilingual }.forEach { voice ->
                                val isSelected = !isOnlineAuto && selectedOnlineVoice?.id == voice.id
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = voice.displayName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) palette.accentSoft else palette.textPrimary
                                            )
                                            Text(
                                                text = voice.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = palette.accentSoft)
                                        }
                                    },
                                    onClick = {
                                        onlineDropdownExpanded = false
                                        onSelectOnlineVoice(voice.id)
                                    },
                                    modifier = Modifier.testTag("online_voice_opt_${voice.id}")
                                )
                            }
                        }
                    }
                }
            } else {
                // ── OFFLINE BUILT-IN ANDROID VOICE PICKER (SEPARATE FROM ONLINE) ──
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = palette.blockBg,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.borderAccent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { offlineDropdownExpanded = true }
                            .testTag("kokoro_voice_dropdown_trigger")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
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
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (effectiveOfflineVoice.gender == KokoroVoiceGender.FEMALE) {
                                                palette.gold.copy(alpha = 0.16f)
                                            } else {
                                                palette.accentPrimary.copy(alpha = 0.18f)
                                            }
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.GraphicEq,
                                        contentDescription = null,
                                        tint = if (effectiveOfflineVoice.gender == KokoroVoiceGender.FEMALE) palette.gold else palette.accentSoft,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isOfflineAuto) {
                                            if (isBangla) {
                                                "অটো (${effectiveOfflineVoice.displayName} • ${effectiveOfflineVoice.accent})"
                                            } else {
                                                "Auto • ${effectiveOfflineVoice.displayName} (${effectiveOfflineVoice.accent} ${effectiveOfflineVoice.gender.label})"
                                            }
                                        } else {
                                            effectiveOfflineVoice.fullDropdownLabel
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${effectiveOfflineVoice.toneDescription} • ${if (isBangla) "অফলাইন প্রস্তুত" else "Ready Offline"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (offlineDropdownExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = if (isBangla) "অফলাইন ভয়েস নির্বাচন করুন" else "Select offline voice",
                                tint = palette.accentSoft,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = offlineDropdownExpanded,
                        onDismissRequest = { offlineDropdownExpanded = false },
                        modifier = Modifier
                            .fillMaxWidth(0.86f)
                            .heightIn(max = 380.dp)
                            .background(palette.surfaceBg)
                            .border(1.dp, palette.borderAccent, RoundedCornerShape(14.dp))
                            .testTag("kokoro_voice_dropdown_menu")
                    ) {
                        Column(
                            modifier = Modifier
                                .heightIn(max = 360.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Text(
                                            text = if (isBangla) "অটো (প্রোফাইল জেন্ডার অনুযায়ী)" else "Auto (Match Profile Gender)",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isOfflineAuto) palette.accentSoft else palette.textPrimary
                                        )
                                        Text(
                                            text = if (isBangla) {
                                                "বর্তমানে: ${autoResolvedOfflineVoice.displayName} (${autoResolvedOfflineVoice.gender.label})"
                                            } else {
                                                "Currently resolves to ${autoResolvedOfflineVoice.fullDropdownLabel}"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                },
                                trailingIcon = {
                                    if (isOfflineAuto) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = palette.accentSoft)
                                    }
                                },
                                onClick = {
                                    offlineDropdownExpanded = false
                                    onSelectVoice(KokoroVoiceCatalog.AUTO_VOICE_ID)
                                },
                                modifier = Modifier.testTag("kokoro_voice_opt_auto")
                            )

                            HorizontalDivider(color = palette.borderNeutral)

                            Text(
                                text = if (isBangla) "নারী ভয়েস (${KokoroVoiceCatalog.femaleVoices.size})" else "FEMALE VOICES (${KokoroVoiceCatalog.femaleVoices.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.gold,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            KokoroVoiceCatalog.femaleVoices.forEach { voice ->
                                val isSelected = !isOfflineAuto && effectiveOfflineVoice.id == voice.id
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = voice.fullDropdownLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) palette.gold else palette.textPrimary
                                            )
                                            Text(
                                                text = voice.toneDescription,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = palette.gold)
                                        }
                                    },
                                    onClick = {
                                        offlineDropdownExpanded = false
                                        onSelectVoice(voice.id)
                                    },
                                    modifier = Modifier.testTag("kokoro_voice_opt_${voice.id}")
                                )
                            }

                            HorizontalDivider(color = palette.borderNeutral)

                            Text(
                                text = if (isBangla) "পুরুষ ভয়েস (${KokoroVoiceCatalog.maleVoices.size})" else "MALE VOICES (${KokoroVoiceCatalog.maleVoices.size})",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = palette.accentSoft,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                            KokoroVoiceCatalog.maleVoices.forEach { voice ->
                                val isSelected = !isOfflineAuto && effectiveOfflineVoice.id == voice.id
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = voice.fullDropdownLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) palette.accentSoft else palette.textPrimary
                                            )
                                            Text(
                                                text = voice.toneDescription,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textSecondary
                                            )
                                        }
                                    },
                                    trailingIcon = {
                                        if (isSelected) {
                                            Icon(Icons.Default.Check, contentDescription = null, tint = palette.accentSoft)
                                        }
                                    },
                                    onClick = {
                                        offlineDropdownExpanded = false
                                        onSelectVoice(voice.id)
                                    },
                                    modifier = Modifier.testTag("kokoro_voice_opt_${voice.id}")
                                )
                            }
                        }
                    }
                }
            }

            // Speaking Pace Selector (shared across Online Neural & Offline Built-in TTS)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Speed,
                        contentDescription = null,
                        tint = palette.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (isBangla) "ভয়েস স্পিড" else "Speaking Pace",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.textSecondary
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        0.85f to (if (isBangla) "শান্ত (0.85x)" else "Calm 0.85x"),
                        1.0f to (if (isBangla) "স্বাভাবিক (1.0x)" else "Natural 1.0x"),
                        1.15f to (if (isBangla) "দ্রুত (1.15x)" else "Crisp 1.15x")
                    ).forEach { (speedVal, label) ->
                        val active = abs(ttsSpeechSpeed - speedVal) < 0.05f
                        GlassFilterChip(
                            label = label,
                            selected = active,
                            onClick = { onSelectSpeechSpeed(speedVal) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("tts_speed_${(speedVal * 100).toInt()}")
                        )
                    }
                }
            }

            // Dedicated Preview Button for the currently selected TTS System
            EmeraldActionButton(
                text = when {
                    isPreviewLoading -> if (isBangla) "নিউরাল ভয়েস তৈরি হচ্ছে..." else "Synthesizing Online Neural Voice..."
                    isPreviewPlaying -> if (isBangla) "প্রিভিউ থামান" else "Stop Voice Preview"
                    isOnlineMode -> {
                        val label = selectedOnlineVoice?.displayName ?: if (isBangla) "অটো বহুভাষিক" else "Auto Multilingual"
                        if (isBangla) "অনলাইন ভয়েস শুনুন • $label" else "Preview Online Voice • $label"
                    }
                    else -> {
                        if (isBangla) "অফলাইন ভয়েস শুনুন • ${effectiveOfflineVoice.displayName}"
                        else "Preview Offline Voice • ${effectiveOfflineVoice.displayName}"
                    }
                },
                icon = if (isPreviewPlaying || isPreviewLoading) Icons.Default.StopCircle else Icons.Default.PlayArrow,
                onClick = {
                    if (isOnlineMode) onPreviewOnlineVoice(cleanOnlineId)
                    else onPreviewVoice(effectiveOfflineVoice.id)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("kokoro_preview_voice_btn")
            )
        }
    }
}

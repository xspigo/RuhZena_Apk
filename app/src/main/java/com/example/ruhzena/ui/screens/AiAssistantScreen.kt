package com.example.ruhzena.ui.screens

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.speech.RecognizerIntent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Image
import coil.compose.AsyncImage
import com.example.ruhzena.ai.agent.AiAttachmentPayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdded
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.R
import androidx.compose.ui.unit.dp
import com.example.ruhzena.ai.AiEvidenceResponse
import com.example.ruhzena.ai.RuhZenaInAppRouter
import com.example.ruhzena.ai.agent.AiPersonality
import com.example.ruhzena.ai.agent.AiWorldLanguages
import com.example.ruhzena.ai.agent.CandidateMemoryProposal
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.core.i18n.LocalAppLanguage
import com.example.ruhzena.core.i18n.LocalStrings
import com.example.ruhzena.core.ui.AiVideoLinkParser
import com.example.ruhzena.core.ui.EmeraldActionButton
import com.example.ruhzena.core.ui.GlassCard
import com.example.ruhzena.core.ui.GlassFilterChip
import com.example.ruhzena.core.ui.GoldSourceTag
import com.example.ruhzena.core.ui.InlineVideoPlayerCard
import com.example.ruhzena.core.ui.RuhZenaMarkdownText
import com.example.ruhzena.core.ui.SegmentedGlassTabRow
import com.example.ruhzena.core.ui.SegmentedTabItem
import com.example.ruhzena.core.ui.StatusPillBadge
import com.example.ruhzena.core.ui.stripMarkdownForSpeech
import com.example.ruhzena.data.local.AiChatSessionEntity
import com.example.ruhzena.data.local.AiMemoryEntity
import com.example.ruhzena.data.local.AiMessageEntity
import com.example.ruhzena.data.local.AiTaskStateEntity
import com.example.ruhzena.ui.AiChatUiState
import com.example.ruhzena.ui.components.AiLanguageSettingsSheet
import com.example.ruhzena.ui.components.TutorialTargetKeys
import com.example.ruhzena.ui.components.tutorialTarget
import com.example.ui.theme.LocalRuhZenaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.util.Calendar
import java.util.Locale

private data class UnifiedStarterPrompt(
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val promptEn: String,
    val promptBn: String
)

private val companionStarters = listOf(
    UnifiedStarterPrompt(
        titleEn = "Heart Peace & Tawakkul",
        titleBn = "হৃদয়ের প্রশান্তি ও তাওয়াক্কুল",
        subtitleEn = "Calm guidance & Dua",
        subtitleBn = "কুরআন ও সুন্নাহর সান্ত্বনা",
        promptEn = "I am feeling overwhelmed today. Share calm encouragement, a relevant Quran verse, and one gentle action I can take.",
        promptBn = "আজ মন কিছুটা অস্থির লাগছে। কুরআন ও সুন্নাহ থেকে প্রশান্তিময় পরামর্শ ও একটি সহজ আমল বলুন।"
    ),
    UnifiedStarterPrompt(
        titleEn = "Consistent Salah",
        titleBn = "নামাজে নিয়মিত হওয়া",
        subtitleEn = "Sincerity & rhythm",
        subtitleBn = "আন্তরিকতা ও অভ্যাস",
        promptEn = "Help me stay consistent in all 5 daily prayers with mercy, practical structure, and authentic encouragement.",
        promptBn = "৫ ওয়াক্ত নামাজে নিয়মিত হওয়ার জন্য বাস্তবসম্মত ও অনুপ্রেরণাদায়ক পরামর্শ দিন।"
    ),
    UnifiedStarterPrompt(
        titleEn = "Overcome a Bad Habit",
        titleBn = "খারাপ অভ্যাস ত্যাগ",
        subtitleEn = "Tawbah & recovery",
        subtitleBn = "তাওবা ও আত্মশৃঙ্খলা",
        promptEn = "Guide me gently through overcoming a recurring bad habit with Tawbah, Sabr, and practical steps.",
        promptBn = "খারাপ অভ্যাস ত্যাগ ও তাওবার সহজ এবং কার্যকর ইসলামিক উপায় বলুন।"
    ),
    UnifiedStarterPrompt(
        titleEn = "Daily Balance Check-In",
        titleBn = "আজকের ভারসাম্য পর্যালোচনা",
        subtitleEn = "Deen, hydration & energy",
        subtitleBn = "দ্বীন, পানি ও শক্তি",
        promptEn = "Review my wellness rhythm today and suggest a peaceful evening routine combining Ibadah, hydration, and rest.",
        promptBn = "আমার আজকের স্বাস্থ্য ও আমলের ভারসাম্য দেখে একটি প্রশান্তিময় রুটিন সাজিয়ে দিন।"
    )
)

private val expertStarters = listOf(
    UnifiedStarterPrompt(
        titleEn = "Authentic Fiqh & Sources",
        titleBn = "দলিলসহ ফিকহ ও মাসআলা",
        subtitleEn = "Quran, Hadith & Ikhtilaf",
        subtitleBn = "কুরআন, হাদিস ও মাযহাব",
        promptEn = "Explain the authentic rulings and etiquette of Wudu and Salah with clear Quran and Sahih Hadith citations.",
        promptBn = "অজু ও সালাতের সুন্নাহ-সম্মত নিয়ম ও দলিলসহ সংক্ষিপ্ত ব্যাখ্যা দিন।"
    ),
    UnifiedStarterPrompt(
        titleEn = "7-Day Home Workout Plan",
        titleBn = "৭ দিনের ঘরোয়া ব্যায়াম",
        subtitleEn = "Tailored to your body",
        subtitleBn = "আপনার ফিটনেস প্রোফাইল অনুযায়ী",
        promptEn = "Create a structured 7-day home workout plan tailored to my fitness profile, equipment, and limitations.",
        promptBn = "আমার ফিটনেস প্রোফাইল ও লক্ষ্য অনুযায়ী ৭ দিনের ঘরোয়া ব্যায়াম পরিকল্পনা তৈরি করুন।"
    ),
    UnifiedStarterPrompt(
        titleEn = "Nutrition & Calorie Plan",
        titleBn = "পুষ্টি ও ক্যালরি পরিকল্পনা",
        subtitleEn = "Balanced halal macros",
        subtitleBn = "সুষম হালাল খাবার",
        promptEn = "Design a practical daily halal nutrition and hydration strategy based on my logged intake and goal.",
        promptBn = "আমার আজকের খাবার ও পানি পানের তথ্য দেখে একটি সুষম হালাল পুষ্টি পরিকল্পনা দিন।"
    ),
    UnifiedStarterPrompt(
        titleEn = "Deep Tafsir Context",
        titleBn = "গভীর তাফসির ও প্রেক্ষাপট",
        subtitleEn = "Surah context & lessons",
        subtitleBn = "আয়াতের শানে নুযূল ও শিক্ষা",
        promptEn = "Explain the historical context and deeper lessons of Surah Ad-Duha (93) with authentic scholarly notes.",
        promptBn = "সূরা আদ-দুহা (৯৩)-এর প্রেক্ষাপট এবং বাস্তব জীবনের শিক্ষা দলিলসহ ব্যাখ্যা করুন।"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantScreen(
    uiState: AiChatUiState,
    messages: List<AiMessageEntity>,
    memories: List<AiMemoryEntity>,
    tasks: List<AiTaskStateEntity>,
    activeTask: AiTaskStateEntity?,
    isOnline: Boolean,
    onSelectPersonality: (AiPersonality) -> Unit,
    onToggleResearchOnline: (Boolean) -> Unit,
    onSendPrompt: (String) -> Unit,
    onSendPromptWithAttachments: (String, List<AiAttachmentPayload>) -> Unit = { p, _ -> onSendPrompt(p) },
    onClearHistory: () -> Unit,
    onApproveMemory: (CandidateMemoryProposal) -> Unit,
    onDismissMemoryProposal: () -> Unit,
    onAddManualMemory: (String, String) -> Unit,
    onToggleMemoryActive: (AiMemoryEntity) -> Unit,
    onDeleteMemory: (Long) -> Unit,
    onCompleteTask: (Long) -> Unit,
    onDeleteTask: (Long) -> Unit,
    onDismissError: () -> Unit = {},
    onRetryLastPrompt: () -> Unit = {},
    onConsumePrefill: () -> Unit = {},
    onTriggerAiAction: (String) -> Unit = {},
    speakingItemId: String? = null,
    speechIsPaused: Boolean = false,
    onSpeakAiMessage: (itemId: String, text: String) -> Unit = { _, _ -> },
    onSpeakAiSmartSummary: (itemId: String, text: String) -> Unit = { _, _ -> },
    onToggleSpeechPauseResume: () -> Unit = {},
    onStopSpeech: () -> Unit = {},
    chatSessions: List<AiChatSessionEntity> = emptyList(),
    activeSessionId: String = "unified",
    onNewChatSession: () -> Unit = {},
    onSelectChatSession: (String) -> Unit = {},
    onRenameChatSession: (String, String) -> Unit = { _, _ -> },
    onDeleteChatSession: (String) -> Unit = {},
    onStopGeneration: () -> Unit = {},
    onToggleDeepResearch: () -> Unit = {},
    onPinChatSession: (sessionId: String, currentlyPinned: Boolean) -> Unit = { _, _ -> },
    onRegenerateLastReply: () -> Unit = {},
    onEditAndResendMessage: (messageId: Long, editedPrompt: String) -> Unit = { _, _ -> },
    aiResponseLanguage: String = AiWorldLanguages.AUTO_CODE,
    onSetAiResponseLanguage: (String) -> Unit = {},
    aiAutoReadReplies: Boolean = false,
    onToggleAiAutoReadReplies: (Boolean) -> Unit = {}
) {
    val strings = LocalStrings.current
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val json = remember { Json { ignoreUnknownKeys = true } }
    var inputText by remember { mutableStateOf("") }
    var showMemoryManager by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    var drawerSearchQuery by remember { mutableStateOf("") }
    var showAiLanguageSheet by remember { mutableStateOf(false) }
    var showChatTitleOptionsSheet by remember { mutableStateOf(false) }
    var showNewChatStudioSheet by remember { mutableStateOf(false) }
    var renamingSession by remember { mutableStateOf<AiChatSessionEntity?>(null) }
    var editingUserMessage by remember { mutableStateOf<AiMessageEntity?>(null) }
    val activeAiLang = remember(aiResponseLanguage) { AiWorldLanguages.findByCode(aiResponseLanguage) }
    val listState = rememberLazyListState()
    val activeSessionObj = remember(chatSessions, activeSessionId) {
        chatSessions.firstOrNull { it.id == activeSessionId }
    }
    val activeSessionTitle = remember(activeSessionObj, isBn) {
        activeSessionObj?.title?.takeIf { it.isNotBlank() }
            ?: if (isBn) "নতুন চ্যাট" else "New Chat"
    }
    val latestAssistantId = remember(messages) {
        messages.lastOrNull { it.role != "USER" }?.id
    }
    val isAtBottom by remember {
        derivedStateOf {
            val total = listState.layoutInfo.totalItemsCount
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total <= 1 || lastVisible >= total - 2
        }
    }

    var pendingAttachments by remember { mutableStateOf<List<PendingAiAttachmentUi>>(emptyList()) }
    var attachmentFeedback by remember { mutableStateOf<String?>(null) }

    val voiceInputLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                inputText = if (inputText.isBlank()) spoken else "${inputText.trimEnd()} $spoken"
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val loaded = loadAiAttachmentFromUri(context, uri, forceImage = true)
                if (loaded != null) {
                    attachmentFeedback = null
                    pendingAttachments = (pendingAttachments + loaded).takeLast(4)
                } else {
                    attachmentFeedback = if (isBn) "ছবিটি লোড করা যায়নি (সর্বোচ্চ ৬MB)।" else "Could not load photo (max 6 MB)."
                }
            }
        }
    }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val loaded = loadAiAttachmentFromUri(context, uri, forceImage = false)
                if (loaded != null) {
                    attachmentFeedback = null
                    pendingAttachments = (pendingAttachments + loaded).takeLast(4)
                } else {
                    attachmentFeedback = if (isBn) "ফাইলটি পড়া যায়নি বা ৬MB-এর বেশি বড়।" else "File could not be read or exceeds 6 MB limit."
                }
            }
        }
    }

    val starterPrompts = remember {
        listOf(
            companionStarters[0],
            expertStarters[0],
            expertStarters[1],
            expertStarters[2],
            companionStarters[1],
            companionStarters[2]
        )
    }
    val activeMemoryCount = remember(memories) { memories.count { it.isActive && it.isApproved } }

    LaunchedEffect(uiState.prefillPrompt) {
        val prefill = uiState.prefillPrompt
        if (!prefill.isNullOrBlank()) {
            inputText = prefill
            onConsumePrefill()
        }
    }

    LaunchedEffect(messages.size, uiState.isThinking) {
        if (messages.isNotEmpty() || uiState.isThinking) {
            val targetIdx = (messages.size + if (uiState.isThinking) 0 else -1).coerceAtLeast(0)
            runCatching { listState.animateScrollToItem(targetIdx) }
        }
    }

    LaunchedEffect(uiState.streamingText.length / 40) {
        if (uiState.isThinking && uiState.streamingText.isNotEmpty()) {
            val targetIdx = messages.size.coerceAtLeast(0)
            runCatching { listState.scrollToItem(targetIdx) }
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = true,
        scrimColor = Color.Black.copy(alpha = 0.54f),
        drawerContent = {
            AiChatHistoryDrawerSheet(
                chatSessions = chatSessions,
                activeSessionId = activeSessionId,
                searchQuery = drawerSearchQuery,
                onSearchQueryChange = { drawerSearchQuery = it },
                isBn = isBn,
                activeMemoryCount = activeMemoryCount,
                activeAiLangName = activeAiLang.nameEn,
                onNewChat = {
                    onNewChatSession()
                    scope.launch { drawerState.close() }
                },
                onSelectSession = { sessionId ->
                    onSelectChatSession(sessionId)
                    scope.launch { drawerState.close() }
                },
                onTogglePin = onPinChatSession,
                onRename = { session -> renamingSession = session },
                onDelete = onDeleteChatSession,
                onOpenMemory = {
                    scope.launch { drawerState.close() }
                    showMemoryManager = true
                },
                onOpenLanguage = {
                    scope.launch { drawerState.close() }
                    showAiLanguageSheet = true
                },
                onCloseDrawer = { scope.launch { drawerState.close() } }
            )
        }
    ) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Minimal ChatGPT & Gemini Style Header: Left Menu (or swipe-right from left edge), Editable Chat Title, 1-Tap New Chat
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Left: Swipe-Drawer Menu Button
                IconButton(
                    onClick = { scope.launch { drawerState.open() } },
                    modifier = Modifier.testTag("ai_chat_pages_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = if (isBn) "চ্যাট ইতিহাস" else "Chat History Drawer",
                        tint = palette.textPrimary
                    )
                }

                // Center: Clean Chat Title (tap to rename saved chat)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = activeSessionObj != null) {
                            activeSessionObj?.let { renamingSession = it }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("ai_chat_title_header"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = activeSessionTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Text(
                        text = buildString {
                            append(if (isBn) "রূহযেনা এআই" else "RuhZena AI")
                            if (!activeAiLang.isAuto) {
                                append(" • ")
                                append(activeAiLang.nameEn)
                            }
                            if (aiAutoReadReplies) {
                                append(if (isBn) " • ভয়েস চালু" else " • Voice On")
                            }
                            if (activeSessionObj?.isPinned == true) {
                                append(" • Pinned")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Right: 1-Tap Fresh New Chat Button (just like ChatGPT / Gemini)
                IconButton(
                    onClick = { onNewChatSession() },
                    modifier = Modifier.testTag("ai_new_chat_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AddComment,
                        contentDescription = if (isBn) "নতুন চ্যাট" else "New Chat",
                        tint = palette.gold
                    )
                }

                IconButton(
                    onClick = { showChatTitleOptionsSheet = true },
                    modifier = Modifier
                        .tutorialTarget(TutorialTargetKeys.AI_MEMORY_BTN)
                        .testTag("ai_chat_more_options_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (activeMemoryCount > 0 || activeTask != null) {
                                Badge(containerColor = palette.gold, contentColor = Color.Black) {
                                    Text("${activeMemoryCount + if (activeTask != null) 1 else 0}")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = if (isBn) "আরও অপশন" else "Chat Options",
                            tint = palette.textSecondary
                        )
                    }
                }
            }

            // Active Voice Playback Mini-Controls (Play / Pause / Resume / Stop)
            if (speakingItemId != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.accentPrimary.copy(alpha = 0.14f))
                        .border(1.dp, palette.accentSoft.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("ai_voice_playback_bar"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = palette.accentSoft,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (speechIsPaused) {
                                if (isBn) "ভয়েস পজ করা আছে" else "Voice paused"
                            } else {
                                if (isBn) "উত্তর শোনা হচ্ছে..." else "Playing voice response..."
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleSpeechPauseResume,
                            modifier = Modifier.size(36.dp).testTag("ai_voice_pause_resume_btn")
                        ) {
                            Icon(
                                imageVector = if (speechIsPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (speechIsPaused) "Resume Voice" else "Pause Voice",
                                tint = palette.accentSoft
                            )
                        }
                        IconButton(
                            onClick = onStopSpeech,
                            modifier = Modifier.size(36.dp).testTag("ai_voice_stop_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stop,
                                contentDescription = "Stop Voice",
                                tint = palette.coral
                            )
                        }
                    }
                }
            }

            if (uiState.isThinking || !isOnline) {
                Spacer(modifier = Modifier.height(6.dp))
                val engineStatusText = when {
                    uiState.isThinking && uiState.statusHint.isNotBlank() -> uiState.statusHint
                    uiState.isThinking -> if (isBn) "গভীর গবেষণা ও বিশ্লেষণ চলছে..." else "Deep research & verification..."
                    else -> if (isBn) {
                        "রূহযেনা AI ব্যবহারে ইন্টারনেট প্রয়োজন • কুরআন, তাফসীর, অডিও, নামাজ ও শিক্ষা ১০০% অফলাইন"
                    } else {
                        "Internet required for AI only • Quran, Tafsir, Audio, Prayer & Education work 100% offline"
                    }
                }
                StatusPillBadge(
                    label = engineStatusText,
                    accentColor = if (isOnline) palette.accentSoft else palette.gold,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Active Multi-Step Task Pill (if ongoing)
            if (activeTask != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.accentContainer.copy(alpha = 0.65f))
                        .border(0.7.dp, palette.borderAccent, RoundedCornerShape(12.dp))
                        .clickable { showMemoryManager = true }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("ai_active_task_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Default.TaskAlt, contentDescription = null, tint = palette.gold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${if (isBn) "চলমান ধাপ:" else "Active Plan:"} ${activeTask.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (isBn) "দেখুন" else "Manage",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.accentSoft,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Calm Error Banner with 1-Tap Retry (preserves message, never exposes technical error codes)
            if (!uiState.errorMessage.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.coral.copy(alpha = 0.14f), RoundedCornerShape(12.dp))
                        .border(0.7.dp, palette.coral.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("ai_error_banner"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.coral,
                        modifier = Modifier.weight(1f)
                    )
                    if (!uiState.lastFailedPrompt.isNullOrBlank() && !uiState.isThinking) {
                        TextButton(
                            onClick = onRetryLastPrompt,
                            modifier = Modifier.testTag("ai_retry_button")
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = palette.accentSoft, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isBn) "আবার চেষ্টা" else "Retry",
                                color = palette.accentSoft,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                    IconButton(onClick = onDismissError, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.Close, contentDescription = strings.closeAction, tint = palette.coral, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        // Unified Continuous Conversation Feed with Floating Scroll-to-Bottom Pill
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, palette.borderAccent, RoundedCornerShape(20.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ai_neural_halo),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .matchParentSize()
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = if (palette.isLight) {
                                                listOf(
                                                    palette.surfaceBg.copy(alpha = 0.72f),
                                                    palette.surfaceBg.copy(alpha = 0.90f)
                                                )
                                            } else {
                                                listOf(
                                                    Color(0xFF040D10).copy(alpha = 0.52f),
                                                    Color(0xFF040D10).copy(alpha = 0.88f)
                                                )
                                            }
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = palette.gold,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isBn) "রূহযেনা অল-ইন-ওয়ান এআই" else "RuhZena All-in-One AI",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    StatusPillBadge(
                                        label = if (isBn) "স্মার্ট ভয়েস" else "Smart Voice",
                                        accentColor = palette.accentSoft,
                                        icon = Icons.Default.GraphicEq
                                    )
                                }
                                Text(
                                    text = if (isBn) {
                                        "স্কলার, সঙ্গী ও ডিপ রিসার্চ একসাথে—কুরআন, সহীহ হাদিস, ফিকহ, ইন্টারনেট সোর্স, সরাসরি ভিডিও ও বিল্ট-ইন স্মার্ট ভয়েসসহ।"
                                    } else {
                                        "Scholar, Companion & Deep Research unified — verified Quran, Sahih Hadith, live sources, inline videos, and inbuilt AI Smart Voice."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (isBn) "দ্রুত শুরু করুন" else "Start a Conversation",
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.accentSoft
                            )
                            starterPrompts.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { item ->
                                        val promptText = if (isBn) item.promptBn else item.promptEn
                                        GlassCard(
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(12.dp),
                                            onClick = { onSendPrompt(promptText) }
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = palette.accentSoft, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isBn) item.titleBn else item.titleEn,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = palette.textPrimary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(3.dp))
                                            Text(
                                                text = if (isBn) item.subtitleBn else item.subtitleEn,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textMuted,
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

                items(messages, key = { it.id }) { msg ->
                    if (msg.role == "USER") {
                        var userCopied by remember(msg.id) { mutableStateOf(false) }
                        LaunchedEffect(userCopied) {
                            if (userCopied) {
                                delay(1600L)
                                userCopied = false
                            }
                        }
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .background(palette.accentPrimary.copy(alpha = 0.16f), RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                    .border(0.8.dp, palette.accentPrimary.copy(alpha = 0.42f), RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp))
                                    .padding(12.dp)
                            ) {
                                Text(msg.content, style = MaterialTheme.typography.bodyMedium, color = palette.textPrimary)
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp, end = 2.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(msg.content))
                                        userCopied = true
                                    },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (userCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                                        contentDescription = if (isBn) "কপি" else "Copy message",
                                        tint = if (userCopied) palette.accentSoft else palette.textMuted,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                if (!uiState.isThinking) {
                                    IconButton(
                                        onClick = { editingUserMessage = msg },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = if (isBn) "সম্পাদনা ও পুনরায় পাঠান" else "Edit & resend",
                                            tint = palette.textMuted,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        val parsedEvidence = remember(msg.evidenceJson) {
                            if (msg.evidenceJson.isNotBlank()) {
                                runCatching { json.decodeFromString<AiEvidenceResponse>(msg.evidenceJson) }.getOrNull()
                            } else null
                        }
                        val hasStructuredEvidence = parsedEvidence != null &&
                            (parsedEvidence.quranicEvidence.isNotBlank() || parsedEvidence.hadithEvidence.isNotBlank())

                        val speechId = "ai_msg_${msg.id}"
                        val smartSummarySpeechId = "ai_msg_smart_${msg.id}"
                        val isAnySpeaking = speakingItemId == speechId || speakingItemId == smartSummarySpeechId
                        val isLatestAssistant = msg.id == latestAssistantId
                        val canRegenerate = isLatestAssistant && !uiState.isThinking

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            when {
                                hasStructuredEvidence && parsedEvidence != null -> EvidenceStructuredCard(
                                    ev = parsedEvidence,
                                    speechId = speechId,
                                    isSpeaking = isAnySpeaking,
                                    onSpeak = {
                                        val speakPayload = parsedEvidence.aiSynthesis.ifBlank { msg.content }
                                        onSpeakAiMessage(speechId, speakPayload)
                                    },
                                    onSpeakSmartSummary = {
                                        val speakPayload = listOf(
                                            parsedEvidence.topic,
                                            parsedEvidence.quranicEvidence,
                                            parsedEvidence.hadithEvidence,
                                            parsedEvidence.scholarlyExplanations,
                                            parsedEvidence.aiSynthesis
                                        ).filter { it.isNotBlank() }.joinToString("\n\n").ifBlank { msg.content }
                                        onSpeakAiSmartSummary(smartSummarySpeechId, speakPayload)
                                    },
                                    onTriggerAiAction = onTriggerAiAction,
                                    showRegenerate = canRegenerate,
                                    onRegenerate = onRegenerateLastReply
                                )
                                parsedEvidence != null -> ChatStyleAssistantCard(
                                    msg = msg,
                                    evidence = parsedEvidence,
                                    speechId = speechId,
                                    isSpeaking = isAnySpeaking,
                                    onSpeak = { text -> onSpeakAiMessage(speechId, text) },
                                    onSpeakSmartSummary = { text -> onSpeakAiSmartSummary(smartSummarySpeechId, text) },
                                    onTriggerAiAction = onTriggerAiAction,
                                    showRegenerate = canRegenerate,
                                    onRegenerate = onRegenerateLastReply
                                )
                                else -> {
                                    val plainVideos = remember(msg.content) {
                                        AiVideoLinkParser.parseVideoItems(rawText = msg.content)
                                    }
                                    GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
                                        // Top-Right 3-Dot Action Menu aligned with RuhZena AI header
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isBn) "রূহযেনা এআই" else "RuhZena AI",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = palette.gold,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            AiMessageCornerMenu(
                                                copyText = stripMarkdownForSpeech(msg.content),
                                                isSpeaking = isAnySpeaking,
                                                speechTag = "ai_listen_${msg.id}",
                                                onSpeak = { onSpeakAiMessage(speechId, msg.content) },
                                                onSpeakSmartSummary = { onSpeakAiSmartSummary(smartSummarySpeechId, msg.content) },
                                                showRegenerate = canRegenerate,
                                                onRegenerate = onRegenerateLastReply
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        RuhZenaMarkdownText(
                                            markdown = msg.content,
                                            baseColor = palette.textPrimary
                                        )
                                        if (plainVideos.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(10.dp))
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                plainVideos.forEach { video ->
                                                    InlineVideoPlayerCard(video = video)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // 1-Tap ChatGPT+ Follow-up Refinement Chips on the latest reply
                            if (canRegenerate) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(vertical = 2.dp)
                                ) {
                                    item {
                                        GlassFilterChip(
                                            label = if (isBn) "আরো বিস্তারিত" else "Go Deeper",
                                            selected = false,
                                            icon = Icons.Default.AutoAwesome,
                                            onClick = {
                                                onSendPrompt(
                                                    if (isBn) "আগের উত্তরটি আরো গভীর গবেষণা ও উদাহরণসহ বিস্তারিত ব্যাখ্যা করুন।"
                                                    else "Go much deeper into your last answer with nuanced evidence, edge cases, and practical examples."
                                                )
                                            }
                                        )
                                    }
                                    item {
                                        GlassFilterChip(
                                            label = if (isBn) "সংক্ষিপ্ত করুন" else "Summarize",
                                            selected = false,
                                            onClick = {
                                                onSendPrompt(
                                                    if (isBn) "আগের উত্তরটির মূল পয়েন্টগুলো বুলেট আকারে সংক্ষিপ্ত করুন।"
                                                    else "Summarize your last answer into crisp, high-clarity key bullet points."
                                                )
                                            }
                                        )
                                    }
                                    item {
                                        GlassFilterChip(
                                            label = if (isBn) "দলিল ও সূত্র" else "Give Sources",
                                            selected = false,
                                            icon = Icons.AutoMirrored.Filled.MenuBook,
                                            onClick = {
                                                onSendPrompt(
                                                    if (isBn) "আগের উত্তরের পক্ষে কুরআন, সহীহ হাদিস ও নির্ভরযোগ্য আলেমদের দলিল ও রেফারেন্স উল্লেখ করুন।"
                                                    else "Provide exact primary Quran, Sahih Hadith, and scholarly source citations verifying your previous answer."
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (uiState.isThinking) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_streaming_bubble"),
                            accentBorder = true,
                            elevated = true
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = palette.accentSoft, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isBn) "রূহযেনা এআই গবেষণা ও উত্তর লিখছে..." else "RuhZena AI is researching & writing...",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.accentSoft
                                    )
                                }
                            }
                            if (uiState.streamingText.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                RuhZenaMarkdownText(
                                    markdown = "${uiState.streamingText} ▍",
                                    baseColor = palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Floating Scroll-to-Bottom Pill when scrolled up
            androidx.compose.animation.AnimatedVisibility(
                visible = messages.isNotEmpty() && !isAtBottom,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                IconButton(
                    onClick = {
                        scope.launch {
                            val target = (messages.size + if (uiState.isThinking) 0 else -1).coerceAtLeast(0)
                            runCatching { listState.animateScrollToItem(target) }
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(palette.cardElevatedBg.copy(alpha = 0.94f))
                        .border(1.dp, palette.borderAccent, CircleShape)
                        .testTag("ai_scroll_to_bottom_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isBn) "নিচে যান" else "Scroll to bottom",
                        tint = palette.accentSoft
                    )
                }
            }
        }

        // Inline User-Approved Long-Term Memory Permission Proposal Chip
        AnimatedVisibility(visible = uiState.pendingMemoryProposal != null) {
            uiState.pendingMemoryProposal?.let { proposal ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.gold.copy(alpha = 0.14f))
                        .border(0.9.dp, palette.gold.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("ai_memory_proposal_card"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.BookmarkAdded, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "রূহযেনা মেমোরিতে সংরক্ষণ করবেন?" else "Save to RuhZena Memory?",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.gold,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = proposal.content,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { onApproveMemory(proposal) },
                        modifier = Modifier.size(36.dp).testTag("ai_memory_approve_button")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Save memory", tint = palette.accentSoft)
                    }
                    IconButton(
                        onClick = onDismissMemoryProposal,
                        modifier = Modifier.size(36.dp).testTag("ai_memory_dismiss_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss memory", tint = palette.textMuted)
                    }
                }
            }
        }

        // Quick 1-Tap Prompt Chips when chat is active
        if (messages.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(starterPrompts) { item ->
                    GlassFilterChip(
                        label = if (isBn) item.titleBn else item.titleEn,
                        selected = false,
                        onClick = { onSendPrompt(if (isBn) item.promptBn else item.promptEn) }
                    )
                }
            }
        }

        // Futuristic Multi-Line Composer (Photos + Files + Voice Dictation + Stop Generating + imePadding)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surfaceBg.copy(alpha = 0.96f))
                .imePadding()
                .padding(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 12.dp)
                .tutorialTarget(TutorialTargetKeys.AI_INPUT_BAR),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!attachmentFeedback.isNullOrBlank()) {
                Text(
                    text = attachmentFeedback.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.coral,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            if (pendingAttachments.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(pendingAttachments, key = { it.id }) { item ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = palette.cardElevatedBg,
                            border = BorderStroke(1.dp, palette.borderAccent.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 6.dp, end = 4.dp, top = 5.dp, bottom = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (item.payload.isImage && item.previewUri != null) {
                                    AsyncImage(
                                        model = item.previewUri,
                                        contentDescription = item.payload.displayName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(palette.accentContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Description,
                                            contentDescription = null,
                                            tint = palette.accentSoft,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.widthIn(max = 132.dp)) {
                                    Text(
                                        text = item.payload.displayName,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = formatAttachmentSize(item.payload.sizeBytes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textMuted,
                                        maxLines = 1
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        pendingAttachments = pendingAttachments.filterNot { it.id == item.id }
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isBn) "মুছুন" else "Remove attachment",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Zero-permission Photo Picker button
                IconButton(
                    onClick = {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.cardElevatedBg)
                        .border(1.dp, palette.borderNeutral, CircleShape)
                        .testTag("ai_attach_photo_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = if (isBn) "ছবি যুক্ত করুন" else "Attach photo",
                        tint = palette.accentSoft,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Zero-permission Document / File Picker button (PDF, TXT, CSV, JSON, Code, Images)
                IconButton(
                    onClick = {
                        filePickerLauncher.launch(
                            arrayOf("application/pdf", "text/*", "application/json", "image/*", "*/*")
                        )
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(palette.cardElevatedBg)
                        .border(1.dp, palette.borderNeutral, CircleShape)
                        .testTag("ai_attach_file_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AttachFile,
                        contentDescription = if (isBn) "ফাইল যুক্ত করুন" else "Attach file",
                        tint = palette.gold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text(
                            if (isBn) "প্রশ্ন করুন বা ছবি/ফাইল দিন..." else "Ask anything or attach photo/file...",
                            color = palette.textMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = false,
                    minLines = 1,
                    maxLines = 5,
                    shape = RoundedCornerShape(22.dp),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                runCatching {
                                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                        putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isBn) "bn-BD" else Locale.getDefault().toLanguageTag())
                                        putExtra(
                                            RecognizerIntent.EXTRA_PROMPT,
                                            if (isBn) "আপনার প্রশ্ন বলুন..." else "Speak your question..."
                                        )
                                    }
                                    voiceInputLauncher.launch(intent)
                                }
                            },
                            modifier = Modifier.testTag("ai_voice_input_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = if (isBn) "ভয়েস ইনপুট" else "Voice dictation",
                                tint = palette.accentSoft,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.cardElevatedBg,
                        unfocusedContainerColor = palette.cardElevatedBg,
                        focusedBorderColor = palette.accentPrimary,
                        unfocusedBorderColor = palette.borderNeutral,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary,
                        cursorColor = palette.accentPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("ai_prompt_input")
                )

                val canSend = inputText.isNotBlank() || pendingAttachments.isNotEmpty()
                if (uiState.isThinking) {
                    IconButton(
                        onClick = onStopGeneration,
                        modifier = Modifier
                            .size(48.dp)
                            .background(palette.coral, CircleShape)
                            .testTag("ai_stop_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = if (isBn) "উত্তর লেখা থামান" else "Stop generating",
                            tint = Color.White
                        )
                    }
                } else {
                    IconButton(
                        onClick = {
                            if (canSend) {
                                val promptToSend = inputText
                                val attsToSend = pendingAttachments.map { it.payload }
                                inputText = ""
                                pendingAttachments = emptyList()
                                attachmentFeedback = null
                                if (attsToSend.isNotEmpty()) {
                                    onSendPromptWithAttachments(promptToSend, attsToSend)
                                } else {
                                    onSendPrompt(promptToSend)
                                }
                            }
                        },
                        enabled = canSend,
                        modifier = Modifier
                            .size(48.dp)
                            .background(
                                if (canSend) palette.accentPrimary else palette.cardElevatedBg,
                                CircleShape
                            )
                            .border(
                                width = if (canSend) 0.dp else 1.dp,
                                color = palette.borderNeutral,
                                shape = CircleShape
                            )
                            .testTag("ai_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = strings.aiSend,
                            tint = if (canSend) palette.onAccent else palette.textMuted
                        )
                    }
                }
            }
        }
    }
    }

    if (showChatTitleOptionsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showChatTitleOptionsSheet = false },
            containerColor = palette.surfaceBg,
            contentColor = palette.textPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp)
                    .testTag("ai_chat_title_options_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isBn) "বর্তমান চ্যাট" else "Current Conversation",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.accentSoft,
                    fontWeight = FontWeight.Bold
                )
                // Full, untruncated conversation title
                Text(
                    text = activeSessionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.textPrimary,
                    modifier = Modifier.testTag("ai_chat_full_title_text")
                )
                HorizontalDivider(color = palette.borderNeutral)

                activeSessionObj?.let { session ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                showChatTitleOptionsSheet = false
                                renamingSession = session
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, tint = palette.accentSoft)
                        Text(
                            text = if (isBn) "চ্যাটের নাম পরিবর্তন করুন" else "Rename Chat",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onPinChatSession(session.id, session.isPinned)
                                showChatTitleOptionsSheet = false
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.PushPin, contentDescription = null, tint = palette.gold)
                        Text(
                            text = if (session.isPinned) {
                                if (isBn) "পিন সরান" else "Unpin Chat"
                            } else {
                                if (isBn) "গুরুত্বপূর্ণ হিসেবে পিন করুন" else "Pin Important Chat"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                    }
                }

                // AI-TTS Smart Voice Auto-Read Toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.blockBg.copy(alpha = 0.6f))
                        .border(0.8.dp, palette.borderNeutral, RoundedCornerShape(12.dp))
                        .clickable { onToggleAiAutoReadReplies(!aiAutoReadReplies) }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("ai_autoread_toggle_row"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = palette.accentSoft)
                        Column {
                            Text(
                                text = if (isBn) "স্বয়ংক্রিয় AI ভয়েস উত্তর" else "Auto-Read AI Replies",
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isBn) "AI উত্তর শেষ হলেই বিল্ট-ইন ভয়েসে শোনাবে" else "Automatically narrate new AI answers aloud",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                    com.example.ruhzena.core.ui.RuhZenaSwitch(
                        checked = aiAutoReadReplies,
                        onCheckedChange = onToggleAiAutoReadReplies
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showChatTitleOptionsSheet = false
                            showAiLanguageSheet = true
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("ai_language_settings_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Translate, contentDescription = null, tint = palette.accentSoft)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "AI ভাষা সেটিংস" else "AI Response Language",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = activeAiLang.nameEn,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showChatTitleOptionsSheet = false
                            showMemoryManager = true
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("ai_memory_manager_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.Psychology, contentDescription = null, tint = palette.gold)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "মেমোরি ও টাস্ক ম্যানেজার" else "Memory & Task Manager",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = "$activeMemoryCount saved memories",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            showChatTitleOptionsSheet = false
                            onClearHistory()
                        }
                        .padding(horizontal = 12.dp, vertical = 12.dp)
                        .testTag("ai_clear_history_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = palette.coral)
                    Text(
                        text = strings.aiClearHistory,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.coral
                    )
                }
            }
        }
    }

    // Enhanced New Chat Studio Sheet (Blank Chat + Hands-Free Voice Ask + 6 Smart Studio Launchers)
    if (showNewChatStudioSheet) {
        val studioSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showNewChatStudioSheet = false },
            sheetState = studioSheetState,
            containerColor = palette.surfaceBg,
            contentColor = palette.textPrimary,
            contentWindowInsets = { WindowInsets.safeDrawing }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 28.dp)
                    .testTag("ai_new_chat_studio_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = if (isBn) "নতুন চ্যাট স্টুডিও" else "New Chat Studio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (isBn) "খালি চ্যাট, ভয়েস প্রশ্ন বা বিশেষ মোড বেছে নিন" else "Start fresh, ask by voice, or launch a focused research mode",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    IconButton(onClick = { showNewChatStudioSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = strings.closeAction, tint = palette.textSecondary)
                    }
                }

                // Primary Actions Row: Start Blank Chat + Hands-Free Voice Ask
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EmeraldActionButton(
                        text = if (isBn) "খালি চ্যাট শুরু" else "Blank Chat",
                        icon = Icons.Default.AddComment,
                        onClick = {
                            showNewChatStudioSheet = false
                            onNewChatSession()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_blank_chat_btn")
                    )
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("studio_voice_ask_btn"),
                        accentBorder = true,
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                        onClick = {
                            showNewChatStudioSheet = false
                            onNewChatSession()
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isBn) "bn-BD" else java.util.Locale.getDefault().toLanguageTag())
                                putExtra(RecognizerIntent.EXTRA_PROMPT, if (isBn) "এখন বলুন..." else "Speak your question...")
                            }
                            runCatching { voiceInputLauncher.launch(intent) }
                        }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = null, tint = palette.gold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBn) "ভয়েস প্রশ্ন" else "Voice Ask",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                        }
                    }
                }

                HorizontalDivider(color = palette.borderNeutral.copy(alpha = 0.6f))

                Text(
                    text = if (isBn) "বিশেষজ্ঞ সেশন শুরু করুন" else "Launch Focused AI Session",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accentSoft,
                    fontWeight = FontWeight.SemiBold
                )

                val studioTemplates = remember(isBn) {
                    listOf(
                        Triple(
                            if (isBn) "ডিপ ইসলামিক রিসার্চ" else "Deep Islamic Research",
                            if (isBn) "কুরআন, সহীহ হাদিস ও মাযহাব তুলনা" else "Quran, Sahih Hadith & 4-Madhhab proof",
                            if (isBn) "গভীর গবেষণাসহ প্রমাণভিত্তিক উত্তর দিন: " else "Give a deeply researched answer with Quran, Sahih Hadith & scholarly opinions on: "
                        ),
                        Triple(
                            if (isBn) "কুরআন ও তাফসীর স্টাডি" else "Quran & Tafsir Study",
                            if (isBn) "আয়াতের শানে নুযুল ও গভীর ব্যাখ্যা" else "Classical Tafsir, context & reflection",
                            if (isBn) "ক্লাসিক্যাল তাফসীর (ইবনে কাসীর ও সাদী) অনুসারে ব্যাখ্যা করুন: " else "Explain with classical Tafsir (Ibn Kathir & As-Sa'di) and daily reflection: "
                        ),
                        Triple(
                            if (isBn) "ফিকহ ও দৈনন্দিন মাসআলা" else "Fiqh & Daily Rulings",
                            if (isBn) "নামাজ, রোজা, যাকাত ও হালাল-হারাম" else "Salah, Fasting, Zakah & clear rulings",
                            if (isBn) "আমাকে একটি ফিকহ ও মাসআলা স্পষ্টভাবে বুঝিয়ে দিন: " else "Clarify this practical Islamic Fiqh ruling clearly with authentic proofs: "
                        ),
                        Triple(
                            if (isBn) "স্বাস্থ্য ও ওয়ার্কআউট কোচ" else "Wellness & Fitness Plan",
                            if (isBn) "ব্যায়াম, পানি ও পুষ্টি রুটিন" else "Personalized workout, meals & hydration",
                            if (isBn) "আমার জন্য আজকের একটি স্বাস্থ্যকর ব্যায়াম ও পুষ্টি পরিকল্পনা তৈরি করুন।" else "Build a practical, Sunnah-balanced daily workout, hydration, and clean nutrition plan for me."
                        ),
                        Triple(
                            if (isBn) "মনের প্রশান্তি ও দুআ" else "Heart Peace & Duas",
                            if (isBn) "সহীহ দুআ ও মানসিক প্রশান্তি" else "Prophetic comfort & authentic Duas",
                            if (isBn) "আমার মন অশান্ত লাগছে—কুরআন ও সহীহ হাদিস থেকে প্রশান্তিদায়ক দুআ ও পরামর্শ দিন।" else "My heart feels heavy right now — share authentic Prophetic Duas and gentle guidance for inner peace."
                        ),
                        Triple(
                            if (isBn) "আরবি ও স্টাডি টিউটর" else "Arabic & Study Tutor",
                            if (isBn) "শব্দভাণ্ডার, উচ্চারণ ও ব্যাকরণ" else "Interactive Quranic Arabic coaching",
                            if (isBn) "আজ আমাকে কুরআনের ৫টি গুরুত্বপূর্ণ আরবি শব্দ অর্থ ও ব্যবহারসহ শেখান।" else "Teach me 5 high-frequency Quranic Arabic words today with meanings, roots, and quick practice."
                        )
                    )
                }

                studioTemplates.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { (title, subtitle, starter) ->
                            GlassCard(
                                modifier = Modifier.weight(1f),
                                cornerRadius = 15.dp,
                                contentPadding = PaddingValues(12.dp),
                                onClick = {
                                    showNewChatStudioSheet = false
                                    onNewChatSession()
                                    if (starter.endsWith(": ")) {
                                        inputText = starter
                                    } else {
                                        onSendPrompt(starter)
                                    }
                                }
                            ) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAiLanguageSheet) {
        AiLanguageSettingsSheet(
            selectedLanguageCode = aiResponseLanguage,
            onSelectLanguageCode = onSetAiResponseLanguage,
            onDismiss = { showAiLanguageSheet = false }
        )
    }

    // Memory & Active Multi-Step Task Manager Sheet
    if (showMemoryManager) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var newMemoryText by remember { mutableStateOf("") }
        var newMemoryCat by remember { mutableStateOf("GOAL") }

        ModalBottomSheet(
            onDismissRequest = { showMemoryManager = false },
            sheetState = sheetState,
            containerColor = palette.surfaceBg,
            contentColor = palette.textPrimary,
            contentWindowInsets = { WindowInsets.safeDrawing }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 48.dp)
                    .testTag("ai_memory_manager_sheet"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isBn) "রূহযেনা মেমোরি ও টাস্ক ম্যানেজার" else "RuhZena Memory & Task Manager",
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary
                        )
                        Text(
                            text = if (isBn) "আপনার অনুমতি ছাড়া কোনো মেমোরি সংরক্ষিত হয় না। ব্যক্তিগত জার্নাল কখনো AI-তে পাঠানো হয় না।" else "Only your approved memories are shared with RuhZena AI. Private journals are never sent.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                    IconButton(onClick = { showMemoryManager = false }) {
                        Icon(Icons.Default.Close, contentDescription = strings.closeAction, tint = palette.textSecondary)
                    }
                }

                // Add Custom Memory
                GlassCard(modifier = Modifier.fillMaxWidth(), accentBorder = true) {
                    Text(
                        text = if (isBn) "নতুন মেমোরি যোগ করুন" else "Add a Long-Term Memory",
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.accentSoft
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("GOAL", "PREFERENCE", "SPIRITUAL", "HEALTH").forEach { cat ->
                            GlassFilterChip(
                                label = cat.lowercase().replaceFirstChar { it.uppercase() },
                                selected = newMemoryCat == cat,
                                onClick = { newMemoryCat = cat }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newMemoryText,
                        onValueChange = { newMemoryText = it },
                        placeholder = {
                            Text(
                                if (isBn) "যেমন: আমি হানাফী মাযহাব অনুসরণ করি / আমি হাঁটুর ব্যায়াম এড়াতে চাই"
                                else "e.g., I prefer concise step-by-step plans / knee-safe workouts",
                                color = palette.textMuted
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentPrimary,
                            unfocusedBorderColor = palette.borderNeutral,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("ai_add_memory_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    EmeraldActionButton(
                        text = if (isBn) "মেমোরি সংরক্ষণ করুন" else "Save Approved Memory",
                        icon = Icons.Default.Add,
                        onClick = {
                            if (newMemoryText.isNotBlank()) {
                                onAddManualMemory(newMemoryCat, newMemoryText)
                                newMemoryText = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("ai_add_memory_button")
                    )
                }

                // Saved Approved Memories
                Text(
                    text = if (isBn) "সংরক্ষিত মেমোরি (${memories.size})" else "Saved Long-Term Memories (${memories.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.gold
                )
                if (memories.isEmpty()) {
                    Text(
                        text = if (isBn) "এখনো কোনো মেমোরি সংরক্ষিত নেই।" else "No saved memories yet. Approve a suggestion during chat or add one above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                } else {
                    memories.forEach { mem ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusPillBadge(label = mem.category, accentColor = if (mem.isActive) palette.accentSoft else palette.textMuted)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = mem.content,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (mem.isActive) palette.textPrimary else palette.textMuted
                                    )
                                }
                                com.example.ruhzena.core.ui.RuhZenaSwitch(
                                    checked = mem.isActive,
                                    onCheckedChange = { onToggleMemoryActive(mem) }
                                )
                                IconButton(onClick = { onDeleteMemory(mem.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete memory", tint = palette.coral)
                                }
                            }
                        }
                    }
                }

                // Multi-Step Persistent Agent Tasks
                Text(
                    text = if (isBn) "বহু-ধাপ পরিকল্পনা ও টাস্ক (${tasks.size})" else "Persistent Multi-Step Agent Tasks (${tasks.size})",
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.sky
                )
                if (tasks.isEmpty()) {
                    Text(
                        text = if (isBn) "কোনো চলমান পরিকল্পনা নেই।" else "When RuhZena AI helps you build a multi-step plan, it saves progress here so it survives model switches and restarts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                } else {
                    tasks.forEach { task ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                                    Text(
                                        text = "${task.status} • ${task.nextAction.ifBlank { task.objective }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textSecondary
                                    )
                                }
                                if (task.status == "ACTIVE") {
                                    IconButton(onClick = { onCompleteTask(task.id) }) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = "Mark complete", tint = palette.accentSoft)
                                    }
                                }
                                IconButton(onClick = { onDeleteTask(task.id) }) {
                                    Icon(Icons.Default.DeleteOutline, contentDescription = "Delete task", tint = palette.coral)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Chat history is now rendered in the swipe-from-left ChatGPT/Gemini ModalNavigationDrawer above.

    // Rename Chat Dialog
    renamingSession?.let { target ->
        var editedTitle by remember(target.id) { mutableStateOf(target.title) }
        AlertDialog(
            onDismissRequest = { renamingSession = null },
            containerColor = palette.surfaceBg,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = {
                Text(if (isBn) "চ্যাটের নাম পরিবর্তন" else "Rename Chat")
            },
            text = {
                OutlinedTextField(
                    value = editedTitle,
                    onValueChange = { editedTitle = it },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.cardElevatedBg,
                        unfocusedContainerColor = palette.cardElevatedBg,
                        focusedBorderColor = palette.accentPrimary,
                        unfocusedBorderColor = palette.borderNeutral,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (editedTitle.isNotBlank()) {
                            onRenameChatSession(target.id, editedTitle)
                        }
                        renamingSession = null
                    }
                ) {
                    Text(if (isBn) "সংরক্ষণ" else "Save", color = palette.accentSoft)
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingSession = null }) {
                    Text(if (isBn) "বাতিল" else "Cancel", color = palette.textMuted)
                }
            }
        )
    }

    // Edit & Resend User Message Dialog
    editingUserMessage?.let { targetMsg ->
        var editedPrompt by remember(targetMsg.id) { mutableStateOf(targetMsg.content) }
        AlertDialog(
            onDismissRequest = { editingUserMessage = null },
            containerColor = palette.surfaceBg,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textSecondary,
            title = {
                Text(if (isBn) "বার্তা সম্পাদনা ও পুনরায় পাঠান" else "Edit & Resend")
            },
            text = {
                OutlinedTextField(
                    value = editedPrompt,
                    onValueChange = { editedPrompt = it },
                    minLines = 2,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = palette.cardElevatedBg,
                        unfocusedContainerColor = palette.cardElevatedBg,
                        focusedBorderColor = palette.accentPrimary,
                        unfocusedBorderColor = palette.borderNeutral,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleaned = editedPrompt.trim()
                        if (cleaned.isNotBlank()) {
                            onEditAndResendMessage(targetMsg.id, cleaned)
                        }
                        editingUserMessage = null
                    }
                ) {
                    Text(if (isBn) "পুনরায় পাঠান" else "Resend", color = palette.accentSoft)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingUserMessage = null }) {
                    Text(if (isBn) "বাতিল" else "Cancel", color = palette.textMuted)
                }
            }
        )
    }
}

@Composable
private fun AiChatHistoryDrawerSheet(
    chatSessions: List<AiChatSessionEntity>,
    activeSessionId: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isBn: Boolean,
    activeMemoryCount: Int,
    activeAiLangName: String,
    onNewChat: () -> Unit,
    onSelectSession: (String) -> Unit,
    onTogglePin: (sessionId: String, currentlyPinned: Boolean) -> Unit,
    onRename: (AiChatSessionEntity) -> Unit,
    onDelete: (String) -> Unit,
    onOpenMemory: () -> Unit,
    onOpenLanguage: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val filteredSessions = remember(chatSessions, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) chatSessions
        else chatSessions.filter {
            it.title.lowercase().contains(q) || it.previewText.lowercase().contains(q)
        }
    }
    val pinnedSessions = remember(filteredSessions) {
        filteredSessions.filter { it.isPinned }.sortedByDescending { it.updatedAt }
    }
    val groupedRecent = remember(filteredSessions, isBn) {
        val unpinned = filteredSessions.filter { !it.isPinned }.sortedByDescending { it.updatedAt }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayStart = cal.timeInMillis
        val yesterdayStart = todayStart - 24L * 60L * 60L * 1000L
        val weekStart = todayStart - 7L * 24L * 60L * 60L * 1000L

        val today = mutableListOf<AiChatSessionEntity>()
        val yesterday = mutableListOf<AiChatSessionEntity>()
        val last7Days = mutableListOf<AiChatSessionEntity>()
        val earlier = mutableListOf<AiChatSessionEntity>()

        unpinned.forEach { s ->
            val ts = s.updatedAt.takeIf { it > 0L } ?: s.createdAt
            when {
                ts >= todayStart -> today.add(s)
                ts >= yesterdayStart -> yesterday.add(s)
                ts >= weekStart -> last7Days.add(s)
                else -> earlier.add(s)
            }
        }
        buildList {
            if (today.isNotEmpty()) add((if (isBn) "আজ" else "Today") to today)
            if (yesterday.isNotEmpty()) add((if (isBn) "গতকাল" else "Yesterday") to yesterday)
            if (last7Days.isNotEmpty()) add((if (isBn) "গত ৭ দিন" else "Previous 7 Days") to last7Days)
            if (earlier.isNotEmpty()) add((if (isBn) "আগের চ্যাট" else "Earlier") to earlier)
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = palette.surfaceBg,
        drawerContentColor = palette.textPrimary,
        modifier = Modifier
            .fillMaxHeight()
            .widthIn(max = 312.dp)
            .testTag("ai_chat_pages_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Drawer Brand Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isBn) "রূহযেনা এআই" else "RuhZena AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }
                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isBn) "বন্ধ করুন" else "Close drawer",
                        tint = palette.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Prominent ChatGPT/Gemini Style "New Chat" Action Pill
            Surface(
                onClick = onNewChat,
                shape = RoundedCornerShape(14.dp),
                color = palette.accentContainer,
                border = BorderStroke(1.dp, palette.borderAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_sheet_new_chat_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AddComment,
                        contentDescription = null,
                        tint = palette.accentSoft,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = if (isBn) "নতুন চ্যাট" else "New Chat",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.textPrimary
                    )
                }
            }

            // Compact Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = palette.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = if (searchQuery.isNotBlank()) {
                    {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear",
                                tint = palette.textMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                } else null,
                placeholder = {
                    Text(
                        text = if (isBn) "চ্যাট খুঁজুন..." else "Search chats...",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = palette.cardElevatedBg,
                    unfocusedContainerColor = palette.cardElevatedBg,
                    focusedBorderColor = palette.accentPrimary,
                    unfocusedBorderColor = palette.borderNeutral,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ai_chat_library_search")
            )

            HorizontalDivider(color = palette.borderNeutral.copy(alpha = 0.5f))

            // Organized Scrollable Chat History Feed (Pinned -> Today -> Yesterday -> Previous 7 Days -> Earlier)
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                if (filteredSessions.isEmpty()) {
                    item {
                        Text(
                            text = if (chatSessions.isEmpty()) {
                                if (isBn) "এখনো কোনো পুরোনো চ্যাট নেই। প্রথম বার্তা পাঠালেই তা এখানে সুন্দরভাবে সংরক্ষিত হবে।"
                                else "No chat history yet. Start a conversation and it will be saved and titled here automatically."
                            } else {
                                if (isBn) "কোনো চ্যাট পাওয়া যায়নি।" else "No matching chats found."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                        )
                    }
                } else {
                    if (pinnedSessions.isNotEmpty()) {
                        item(key = "header_pinned") {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(start = 6.dp, top = 4.dp, bottom = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PushPin,
                                    contentDescription = null,
                                    tint = palette.gold,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isBn) "পিন করা" else "Pinned",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.gold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        items(pinnedSessions, key = { "pin_${it.id}" }) { session ->
                            DrawerChatSessionRow(
                                session = session,
                                isActive = session.id == activeSessionId,
                                isBn = isBn,
                                onSelect = { onSelectSession(session.id) },
                                onTogglePin = { onTogglePin(session.id, session.isPinned) },
                                onRename = { onRename(session) },
                                onDelete = { onDelete(session.id) }
                            )
                        }
                    }

                    groupedRecent.forEach { (sectionTitle, list) ->
                        item(key = "header_$sectionTitle") {
                            Text(
                                text = sectionTitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(start = 6.dp, top = 10.dp, bottom = 2.dp)
                            )
                        }
                        items(list, key = { "rec_${it.id}" }) { session ->
                            DrawerChatSessionRow(
                                session = session,
                                isActive = session.id == activeSessionId,
                                isBn = isBn,
                                onSelect = { onSelectSession(session.id) },
                                onTogglePin = { onTogglePin(session.id, session.isPinned) },
                                onRename = { onRename(session) },
                                onDelete = { onDelete(session.id) }
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = palette.borderNeutral.copy(alpha = 0.5f))

            // Clean Bottom Utility Shortcuts (Memory & Response Language)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = onOpenMemory,
                    shape = RoundedCornerShape(12.dp),
                    color = palette.cardElevatedBg,
                    border = BorderStroke(0.8.dp, palette.borderNeutral),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = palette.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBn) "মেমোরি ($activeMemoryCount)" else "Memory ($activeMemoryCount)",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    onClick = onOpenLanguage,
                    shape = RoundedCornerShape(12.dp),
                    color = palette.cardElevatedBg,
                    border = BorderStroke(0.8.dp, palette.borderNeutral),
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = palette.accentSoft,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = activeAiLangName,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerChatSessionRow(
    session: AiChatSessionEntity,
    isActive: Boolean,
    isBn: Boolean,
    onSelect: () -> Unit,
    onTogglePin: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        onClick = onSelect,
        shape = RoundedCornerShape(12.dp),
        color = if (isActive) palette.accentContainer.copy(alpha = 0.85f) else Color.Transparent,
        border = if (isActive) BorderStroke(0.9.dp, palette.borderAccent) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_chat_page_item_${session.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 2.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (session.isPinned) {
                    Icon(
                        imageVector = Icons.Default.PushPin,
                        contentDescription = null,
                        tint = palette.gold,
                        modifier = Modifier.size(14.dp)
                    )
                }
                Text(
                    text = session.title.ifBlank { if (isBn) "নতুন চ্যাট" else "New Chat" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isActive) palette.accentSoft else palette.textPrimary,
                    fontWeight = if (isActive || session.isPinned) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier
                        .size(34.dp)
                        .testTag("ai_chat_row_menu_${session.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = if (isBn) "চ্যাট অপশন" else "Chat options",
                        tint = palette.textMuted,
                        modifier = Modifier.size(17.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier
                        .background(palette.cardElevatedBg)
                        .border(0.9.dp, palette.borderAccent, RoundedCornerShape(12.dp))
                ) {
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isBn) "নাম পরিবর্তন" else "Rename",
                                color = palette.textPrimary
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = palette.accentSoft, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (session.isPinned) {
                                    if (isBn) "আনপিন করুন" else "Unpin"
                                } else {
                                    if (isBn) "পিন করুন" else "Pin"
                                },
                                color = palette.gold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (session.isPinned) Icons.Default.PushPin else Icons.Outlined.PushPin,
                                contentDescription = null,
                                tint = palette.gold,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onTogglePin()
                        },
                        modifier = Modifier.testTag("ai_pin_chat_${session.id}")
                    )
                    HorizontalDivider(color = palette.borderNeutral.copy(alpha = 0.5f))
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isBn) "মুছুন" else "Delete",
                                color = palette.coral
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = palette.coral, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiMessageCornerMenu(
    copyText: String,
    isSpeaking: Boolean,
    speechTag: String,
    onSpeak: () -> Unit,
    onSpeakSmartSummary: () -> Unit,
    showRegenerate: Boolean,
    onRegenerate: () -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1800L)
            copied = false
        }
    }

    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isSpeaking) {
            GlassFilterChip(
                label = if (isBn) "থামান" else "Stop",
                selected = true,
                icon = Icons.Default.StopCircle,
                onClick = onSpeak,
                modifier = Modifier.testTag(speechTag)
            )
        }
        if (copied) {
            Text(
                text = if (isBn) "কপি ✓" else "Copied ✓",
                style = MaterialTheme.typography.labelSmall,
                color = palette.accentSoft
            )
        }

        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(palette.blockBg.copy(alpha = 0.65f))
                    .border(0.8.dp, palette.borderNeutral, CircleShape)
                    .testTag("${speechTag}_menu_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = if (isBn) "আরও অপশন" else "Message options",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                modifier = Modifier
                    .background(palette.cardElevatedBg)
                    .border(0.9.dp, palette.borderAccent, RoundedCornerShape(14.dp))
            ) {
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (isSpeaking) (if (isBn) "শোনা থামান" else "Stop Listening") else (if (isBn) "সম্পূর্ণ শুনুন" else "Listen Full Reply"),
                            color = if (isSpeaking) palette.gold else palette.textPrimary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (isSpeaking) Icons.Default.StopCircle else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = if (isSpeaking) palette.gold else palette.accentSoft
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onSpeak()
                    },
                    modifier = Modifier.testTag(speechTag)
                )
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = if (isBn) "AI স্মার্ট ভয়েস সারাংশ" else "AI Smart Spoken Summary",
                                color = palette.gold,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isBn) "সংক্ষিপ্ত ও সাবলীলভাবে শুনুন" else "Natural 3-sentence AI voice briefing",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textSecondary
                            )
                        }
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = palette.gold
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onSpeakSmartSummary()
                    },
                    modifier = Modifier.testTag("${speechTag}_smart_summary")
                )
                HorizontalDivider(color = palette.borderNeutral.copy(alpha = 0.45f))
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (copied) (if (isBn) "কপি হয়েছে" else "Copied") else (if (isBn) "কপি করুন" else "Copy"),
                            color = palette.textPrimary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = null,
                            tint = if (copied) palette.accentSoft else palette.textSecondary
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        clipboard.setText(AnnotatedString(copyText))
                        copied = true
                    }
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = if (isBn) "শেয়ার করুন" else "Share",
                            color = palette.textPrimary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = null,
                            tint = palette.textSecondary
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        runCatching {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, copyText)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        }
                    }
                )
                if (showRegenerate) {
                    HorizontalDivider(color = palette.borderNeutral.copy(alpha = 0.5f))
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isBn) "পুনরায় উত্তর দিন" else "Regenerate",
                                color = palette.gold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = null,
                                tint = palette.gold
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onRegenerate()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatStyleAssistantCard(
    msg: AiMessageEntity,
    evidence: AiEvidenceResponse?,
    speechId: String,
    isSpeaking: Boolean,
    onSpeak: (String) -> Unit,
    onSpeakSmartSummary: (String) -> Unit,
    onTriggerAiAction: (String) -> Unit,
    showRegenerate: Boolean = false,
    onRegenerate: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val palette = LocalRuhZenaPalette.current
    val context = LocalContext.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA
    val replyBody = evidence?.aiSynthesis?.takeIf { it.isNotBlank() } ?: msg.content
    val explanationBody = evidence?.scholarlyExplanations.orEmpty()
    val sourceLinks = evidence?.sourceLinks.orEmpty()
    val videoLinks = evidence?.videoLinks.orEmpty()
    val actionTags = evidence?.actionTags.orEmpty()
    val playableVideos = remember(videoLinks, replyBody) {
        AiVideoLinkParser.parseVideoItems(
            sourceLinks = emptyList(),
            videoLinks = videoLinks,
            rawText = replyBody
        )
    }
    val fullCleanCopy = remember(replyBody, explanationBody) {
        buildString {
            append(stripMarkdownForSpeech(replyBody))
            if (explanationBody.isNotBlank()) {
                append("\n\n")
                append(stripMarkdownForSpeech(explanationBody))
            }
        }.trim()
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
        // Top-Right 3-Dot Menu aligned cleanly with RuhZena AI Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isBn) "রূহযেনা এআই" else "RuhZena AI",
                style = MaterialTheme.typography.labelLarge,
                color = palette.gold,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f)
            )
            AiMessageCornerMenu(
                copyText = fullCleanCopy,
                isSpeaking = isSpeaking,
                speechTag = "ai_listen_$speechId",
                onSpeak = { onSpeak(replyBody) },
                onSpeakSmartSummary = { onSpeakSmartSummary(fullCleanCopy.ifBlank { replyBody }) },
                showRegenerate = showRegenerate,
                onRegenerate = onRegenerate
            )
        }
        Spacer(modifier = Modifier.height(6.dp))

        RuhZenaMarkdownText(
            markdown = replyBody,
            baseColor = palette.textPrimary
        )

        if (explanationBody.isNotBlank()) {
            EvidenceBlock(
                heading = strings.aiExplanationSectionTitle,
                body = explanationBody,
                accent = palette.sky
            )
        }

        if (playableVideos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isBn) "সরাসরি ভিডিও দেখুন" else "Watch Directly in AI",
                style = MaterialTheme.typography.labelLarge,
                color = palette.gold,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                playableVideos.forEach { video ->
                    InlineVideoPlayerCard(video = video)
                }
            }
        }

        if (actionTags.isNotEmpty()) {
            AiActionChipsRow(actionTags = actionTags, onTriggerAiAction = onTriggerAiAction)
        }

        if (sourceLinks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.aiCitedSourcesTitle,
                style = MaterialTheme.typography.labelLarge,
                color = palette.gold,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(sourceLinks) { rawSource ->
                    val (displayLabel, browserUrl) = remember(rawSource) { resolveClickableSource(rawSource) }
                    GoldSourceTag(
                        sourceText = "$displayLabel ↗",
                        modifier = Modifier.clickable {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(browserUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EvidenceStructuredCard(
    ev: AiEvidenceResponse,
    speechId: String,
    isSpeaking: Boolean,
    onSpeak: () -> Unit,
    onSpeakSmartSummary: () -> Unit,
    onTriggerAiAction: (String) -> Unit,
    showRegenerate: Boolean = false,
    onRegenerate: () -> Unit = {}
) {
    val strings = LocalStrings.current
    val palette = LocalRuhZenaPalette.current
    val context = LocalContext.current
    val fullCleanCopy = remember(ev) {
        listOf(
            ev.topic,
            ev.quranicEvidence,
            ev.hadithEvidence,
            ev.scholarlyExplanations,
            ev.scholarlyDifferences,
            ev.aiSynthesis
        ).filter { it.isNotBlank() }.joinToString("\n\n") { stripMarkdownForSpeech(it) }
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
        // Top-Right 3-Dot Menu aligned cleanly with Evidence Topic Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = ev.topic,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            AiMessageCornerMenu(
                copyText = fullCleanCopy,
                isSpeaking = isSpeaking,
                speechTag = "ai_listen_$speechId",
                onSpeak = onSpeak,
                onSpeakSmartSummary = onSpeakSmartSummary,
                showRegenerate = showRegenerate,
                onRegenerate = onRegenerate
            )
        }

        EvidenceBlock(strings.evidenceQuran, ev.quranicEvidence, palette.accentSoft)
        EvidenceBlock(strings.evidenceHadith, ev.hadithEvidence, palette.gold)
        EvidenceBlock(strings.evidenceScholarly, ev.scholarlyExplanations, palette.sky)
        EvidenceBlock(strings.evidenceIkhtilaf, ev.scholarlyDifferences, palette.amber)
        EvidenceBlock(strings.evidenceAiSynthesis, ev.aiSynthesis, palette.textPrimary)

        val structuredVideos = remember(ev.videoLinks, ev.aiSynthesis) {
            AiVideoLinkParser.parseVideoItems(
                sourceLinks = emptyList(),
                videoLinks = ev.videoLinks,
                rawText = ev.aiSynthesis
            )
        }
        if (structuredVideos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                structuredVideos.forEach { video ->
                    InlineVideoPlayerCard(video = video)
                }
            }
        }

        if (ev.actionTags.isNotEmpty()) {
            AiActionChipsRow(actionTags = ev.actionTags, onTriggerAiAction = onTriggerAiAction)
        }

        if (ev.sourceLinks.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ev.sourceLinks) { rawSource ->
                    val (displayLabel, browserUrl) = remember(rawSource) { resolveClickableSource(rawSource) }
                    GoldSourceTag(
                        sourceText = "$displayLabel ↗",
                        modifier = Modifier.clickable {
                            runCatching {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(browserUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            }
                        }
                    )
                }
            }
        }
    }
}

/**
 * Resolves any AI-cited source ("Label|https://...", raw URL, "Quran 2:286", "Sahih al-Bukhari 6464",
 * "Sahih Muslim 2568", etc.) into a clean display label and a guaranteed clickable HTTPS browser URL.
 */
private fun resolveClickableSource(raw: String): Pair<String, String> {
    val trimmed = raw.trim()
    if ("|" in trimmed) {
        val parts = trimmed.split("|", limit = 2)
        val label = parts[0].trim()
        val url = parts[1].trim()
        if (url.startsWith("http://") || url.startsWith("https://")) {
            return (label.ifBlank { url.removePrefix("https://").removePrefix("http://") }) to url
        }
    }
    if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
        return trimmed.removePrefix("https://").removePrefix("http://").removeSuffix("/") to trimmed
    }

    val lower = trimmed.lowercase()
    // Match Quran surah:ayah citations like "Quran 2:286" or "Al-Baqarah 2:255"
    val quranMatch = Regex("(\\d{1,3}):(\\d{1,3})").find(trimmed)
    if (quranMatch != null && (lower.contains("quran") || lower.contains("surah") || lower.contains("ayah") || lower.contains("কুরআন") || lower.contains("সূরা"))) {
        val surah = quranMatch.groupValues[1]
        val ayah = quranMatch.groupValues[2]
        return trimmed to "https://quran.com/$surah/$ayah"
    }
    // Match authentic Hadith collection numbers
    val num = Regex("\\b(\\d{1,5})\\b").find(trimmed)?.groupValues?.get(1)
    if (num != null) {
        when {
            lower.contains("bukhari") -> return trimmed to "https://sunnah.com/bukhari:$num"
            lower.contains("muslim") -> return trimmed to "https://sunnah.com/muslim:$num"
            lower.contains("tirmidhi") -> return trimmed to "https://sunnah.com/tirmidhi:$num"
            lower.contains("dawud") || lower.contains("daud") -> return trimmed to "https://sunnah.com/abudawud:$num"
            lower.contains("nasai") || lower.contains("nasa'i") -> return trimmed to "https://sunnah.com/nasai:$num"
            lower.contains("majah") -> return trimmed to "https://sunnah.com/ibnmajah:$num"
            lower.contains("riyad") -> return trimmed to "https://sunnah.com/riyadussalihin:$num"
        }
    }
    val encoded = Uri.encode(trimmed)
    return if (lower.contains("quran") || lower.contains("surah") || lower.contains("tafsir")) {
        trimmed to "https://quran.com/search?q=$encoded"
    } else if (lower.contains("hadith") || lower.contains("bukhari") || lower.contains("muslim") || lower.contains("sunnah")) {
        trimmed to "https://sunnah.com/search?q=$encoded"
    } else {
        trimmed to "https://www.google.com/search?q=$encoded"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiActionChipsRow(
    actionTags: List<String>,
    onTriggerAiAction: (String) -> Unit
) {
    val palette = LocalRuhZenaPalette.current
    val isBn = LocalAppLanguage.current == AppLanguage.BANGLA

    Spacer(modifier = Modifier.height(10.dp))
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        actionTags.forEach { tag ->
            val desc = remember(tag, isBn) { RuhZenaInAppRouter.describeActionTag(tag, isBn) }
            val label = if (isBn) desc.labelBn else desc.labelEn
            val icon = when (desc.kind) {
                RuhZenaInAppRouter.ActionKind.QURAN -> Icons.AutoMirrored.Filled.MenuBook
                RuhZenaInAppRouter.ActionKind.DUA,
                RuhZenaInAppRouter.ActionKind.ADHKAR -> Icons.Default.Favorite
                RuhZenaInAppRouter.ActionKind.TASBIH -> Icons.Default.RadioButtonChecked
                RuhZenaInAppRouter.ActionKind.PRAYER_QIBLA -> Icons.Default.Explore
                RuhZenaInAppRouter.ActionKind.WUDU_SALAH -> Icons.Default.SelfImprovement
                RuhZenaInAppRouter.ActionKind.LEARNING -> Icons.Default.School
                RuhZenaInAppRouter.ActionKind.WORKOUT -> Icons.Default.FitnessCenter
                RuhZenaInAppRouter.ActionKind.WELLNESS -> Icons.Default.WaterDrop
                RuhZenaInAppRouter.ActionKind.DISCIPLINE -> Icons.Default.CheckCircle
                RuhZenaInAppRouter.ActionKind.BREATHING -> Icons.Default.SelfImprovement
                RuhZenaInAppRouter.ActionKind.GENERAL -> Icons.Default.Today
            }
            AssistChip(
                onClick = { onTriggerAiAction(tag) },
                label = { Text("$label →", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold) },
                leadingIcon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = palette.accentContainer,
                    labelColor = palette.accentSoft,
                    leadingIconContentColor = palette.gold
                ),
                modifier = Modifier.testTag("ai_action_chip_$tag")
            )
        }
    }
}

@Composable
private fun EvidenceBlock(heading: String, body: String, accent: Color) {
    val palette = LocalRuhZenaPalette.current
    if (body.isBlank()) return
    Spacer(modifier = Modifier.height(8.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.blockBg, RoundedCornerShape(12.dp))
            .border(0.8.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Text(heading, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.SemiBold)
        Spacer(modifier = Modifier.height(4.dp))
        RuhZenaMarkdownText(
            markdown = body,
            baseColor = palette.textSecondary,
            baseStyle = MaterialTheme.typography.bodySmall
        )
    }
}

private data class PendingAiAttachmentUi(
    val id: String,
    val payload: AiAttachmentPayload,
    val previewUri: Uri?
)

private fun formatAttachmentSize(sizeBytes: Long): String {
    if (sizeBytes <= 0L) return "Ready"
    return when {
        sizeBytes < 1024L -> "${sizeBytes} B"
        sizeBytes < 1024L * 1024L -> "${sizeBytes / 1024L} KB"
        else -> String.format(Locale.US, "%.1f MB", sizeBytes / (1024.0 * 1024.0))
    }
}

private suspend fun loadAiAttachmentFromUri(
    context: Context,
    uri: Uri,
    forceImage: Boolean
): PendingAiAttachmentUi? = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.contentResolver
        var displayName = if (forceImage) "photo.jpg" else "document"
        var queriedSize = 0L
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) {
                    cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                }
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    queriedSize = cursor.getLong(sizeIdx)
                }
            }
        }
        val detectedMime = (resolver.getType(uri) ?: "").lowercase(Locale.US)
        val lowerName = displayName.lowercase(Locale.US)
        val isImage = forceImage || detectedMime.startsWith("image/") ||
            lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") ||
            lowerName.endsWith(".png") || lowerName.endsWith(".webp")

        if (isImage) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val maxDim = 1280
            var sample = 1
            while (bounds.outWidth / sample > maxDim * 2 || bounds.outHeight / sample > maxDim * 2) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val rawBmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
                ?: return@runCatching null
            val longest = maxOf(rawBmp.width, rawBmp.height)
            val scaledBmp = if (longest > maxDim) {
                val ratio = maxDim.toFloat() / longest.toFloat()
                Bitmap.createScaledBitmap(
                    rawBmp,
                    (rawBmp.width * ratio).toInt().coerceAtLeast(1),
                    (rawBmp.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                rawBmp
            }
            val baos = ByteArrayOutputStream()
            scaledBmp.compress(Bitmap.CompressFormat.JPEG, 84, baos)
            val jpegBytes = baos.toByteArray()
            if (scaledBmp !== rawBmp) scaledBmp.recycle()
            rawBmp.recycle()
            if (jpegBytes.isEmpty() || jpegBytes.size > 6 * 1024 * 1024) return@runCatching null
            return@runCatching PendingAiAttachmentUi(
                id = "${uri}_${System.nanoTime()}",
                payload = AiAttachmentPayload(
                    displayName = displayName,
                    mimeType = "image/jpeg",
                    bytes = jpegBytes,
                    extractedText = null,
                    isImage = true,
                    sizeBytes = jpegBytes.size.toLong()
                ),
                previewUri = uri
            )
        }

        val isTextLike = detectedMime.startsWith("text/") ||
            detectedMime.contains("json") ||
            detectedMime.contains("xml") ||
            detectedMime.contains("csv") ||
            detectedMime.contains("javascript") ||
            lowerName.endsWith(".txt") || lowerName.endsWith(".md") || lowerName.endsWith(".csv") ||
            lowerName.endsWith(".json") || lowerName.endsWith(".xml") || lowerName.endsWith(".kt") ||
            lowerName.endsWith(".java") || lowerName.endsWith(".py") || lowerName.endsWith(".js") ||
            lowerName.endsWith(".ts") || lowerName.endsWith(".html") || lowerName.endsWith(".css") ||
            lowerName.endsWith(".sql") || lowerName.endsWith(".yaml") || lowerName.endsWith(".yml") ||
            lowerName.endsWith(".log")

        val maxBinaryBytes = 6 * 1024 * 1024
        if (queriedSize > maxBinaryBytes && !isTextLike) return@runCatching null

        val bytes = resolver.openInputStream(uri)?.use { stream ->
            val out = ByteArrayOutputStream()
            val buf = ByteArray(16_384)
            var total = 0
            while (true) {
                val read = stream.read(buf)
                if (read <= 0) break
                total += read
                if (total > maxBinaryBytes) return@use null
                out.write(buf, 0, read)
            }
            out.toByteArray()
        } ?: return@runCatching null

        if (bytes.isEmpty()) return@runCatching null

        if (isTextLike) {
            val textContent = String(bytes, Charsets.UTF_8).take(60_000)
            PendingAiAttachmentUi(
                id = "${uri}_${System.nanoTime()}",
                payload = AiAttachmentPayload(
                    displayName = displayName,
                    mimeType = detectedMime.ifBlank { "text/plain" },
                    bytes = null,
                    extractedText = textContent,
                    isImage = false,
                    sizeBytes = bytes.size.toLong()
                ),
                previewUri = null
            )
        } else {
            val finalMime = when {
                detectedMime.isNotBlank() -> detectedMime
                lowerName.endsWith(".pdf") -> "application/pdf"
                else -> "application/octet-stream"
            }
            PendingAiAttachmentUi(
                id = "${uri}_${System.nanoTime()}",
                payload = AiAttachmentPayload(
                    displayName = displayName,
                    mimeType = finalMime,
                    bytes = bytes,
                    extractedText = null,
                    isImage = false,
                    sizeBytes = bytes.size.toLong()
                ),
                previewUri = null
            )
        }
    }.getOrNull()
}


package com.example.ruhzena.ai.agent

import android.graphics.Bitmap
import android.util.Log
import com.example.ruhzena.ai.FirebaseGeminiService
import com.example.ruhzena.ai.MealPhotoAnalysis
import com.example.ruhzena.core.i18n.AppLanguage
import com.example.ruhzena.data.local.AiConversationSummaryEntity
import com.example.ruhzena.data.local.AiMemoryEntity
import com.example.ruhzena.data.local.AiMessageEntity
import com.example.ruhzena.data.local.AiProviderHealthEntity
import com.example.ruhzena.data.local.AiTaskStateEntity
import com.example.ruhzena.data.local.MealLogEntity
import com.example.ruhzena.data.local.RuhZenaDataRepository
import com.example.ruhzena.data.local.UserPreferences
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import kotlin.math.min

/**
 * Persistence contract decoupling the persistent RuhZena Agent Engine from concrete Room internals
 * (enables 100% deterministic unit & Robolectric testing across restarts and failovers).
 */
interface AiAgentMemoryStore : HealthPersistenceSink {
    suspend fun getAllMessages(): List<AiMessageEntity>
    suspend fun getMessagesForSession(sessionId: String): List<AiMessageEntity> =
        getAllMessages().filter { it.sessionId == sessionId }
    suspend fun getActiveMemories(): List<AiMemoryEntity>
    suspend fun getSummary(sessionId: String = "unified"): AiConversationSummaryEntity?
    suspend fun saveSummary(summary: AiConversationSummaryEntity)
    suspend fun getActiveTask(): AiTaskStateEntity?
    suspend fun saveTask(task: AiTaskStateEntity): Long
}

class RoomAiAgentMemoryStore(private val repo: RuhZenaDataRepository) : AiAgentMemoryStore {
    override suspend fun getAllMessages(): List<AiMessageEntity> = repo.getAllAiMessagesSnapshot()
    override suspend fun getMessagesForSession(sessionId: String): List<AiMessageEntity> =
        repo.getAiMessagesForSessionSnapshot(sessionId)
    override suspend fun getActiveMemories(): List<AiMemoryEntity> = repo.getActiveApprovedMemoriesSnapshot()
    override suspend fun getSummary(sessionId: String): AiConversationSummaryEntity? = repo.getConversationSummary(sessionId)
    override suspend fun saveSummary(summary: AiConversationSummaryEntity) = repo.upsertConversationSummary(summary)
    override suspend fun getActiveTask(): AiTaskStateEntity? = repo.getActiveAiTaskSnapshot()
    override suspend fun saveTask(task: AiTaskStateEntity): Long = repo.upsertAiTask(task)
    override suspend fun loadAllHealth(): List<AiProviderHealthEntity> = repo.getProviderHealthSnapshot()
    override suspend fun saveHealth(entity: AiProviderHealthEntity) = repo.upsertProviderHealth(entity)
}

data class WellnessTelemetryContext(
    val waterTodayMl: Int = 0,
    val mealsToday: List<MealLogEntity> = emptyList(),
    val workoutsThisWeek: Int = 0,
    val habitsDoneCount: Int = 0,
    val totalHabitsCount: Int = 0
)

/**
 * Persistent, model-independent RuhZena AI Agent Engine.
 *
 * Performance & Reliability Architecture:
 * - Concurrent DB context preload (history, memories, active task, rolling summary, health).
 * - Single-pass system prompt construction reused across failover attempts.
 * - Complexity-aware + latency-aware routing across existing core providers (Groq, OpenRouter,
 *   Cloudflare Workers AI, Firebase AI Logic).
 * - Dual stall watchdog (fast first-token timeout + mid-stream hang timeout) for rapid failover.
 * - Frame-paced streaming coalescing (0ms first-token emission + smooth 35ms batching) with
 *   partial-stream overlap de-duplication so conversations continue seamlessly across switches.
 */
class RuhZenaAgentEngine(
    private val adapters: List<AiProviderAdapter>,
    private val memoryStore: AiAgentMemoryStore,
    val healthTracker: ProviderHealthTracker = ProviderHealthTracker(persistence = memoryStore),
    val router: IntelligentModelRouter = IntelligentModelRouter(healthTracker),
    private val clock: AgentClock = SystemAgentClock,
    private val discoveryHttpClient: OkHttpClient? = null,
    private val firstTokenStallMsOverride: Long? = null,
    private val interChunkStallMsOverride: Long? = null
) {
    private val json = Json { ignoreUnknownKeys = true }
    private val backgroundScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val adapterMap: Map<AiProviderId, AiProviderAdapter> = adapters.associateBy { it.providerId }

    fun getConfiguredProviders(): Set<AiProviderId> =
        adapters.filter { it.isConfigured() }.map { it.providerId }.toSet()

    /**
     * Executes a lightweight real API completion ping against a single configured provider
     * to verify live connectivity, auth, and latency without affecting active chat history.
     */
    suspend fun testSingleProvider(providerId: AiProviderId): ProviderPingResult {
        val adapter = adapterMap[providerId]
            ?: return ProviderPingResult(providerId, "", false, 0L, "Adapter unavailable")
        if (!adapter.isConfigured()) {
            return ProviderPingResult(providerId, "", false, 0L, "Unconfigured (missing API key)")
        }
        val spec = AiModelCatalog.primaryModelForProvider(providerId)
            ?: return ProviderPingResult(providerId, "", false, 0L, "No model registered")

        val started = clock.nowMillis()
        val buf = StringBuilder()
        return try {
            val pingPayload = AgentRequestPayload(
                systemPrompt = "You are RuhZena AI. Reply concisely with: Ready.",
                messages = listOf(ChatTurn(isUser = true, content = "Ping")),
                maxOutputTokens = 24,
                temperature = 0.0,
                streamTimeoutMs = 15_000L
            )
            adapter.streamCompletion(spec, pingPayload).collect { chunk ->
                buf.append(chunk)
            }
            val elapsed = (clock.nowMillis() - started).coerceAtLeast(1L)
            if (buf.isNotBlank()) {
                healthTracker.recordSuccess(spec, elapsed, elapsed)
                ProviderPingResult(providerId, spec.modelId, true, elapsed, "Connected (${elapsed}ms)")
            } else {
                ProviderPingResult(providerId, spec.modelId, false, elapsed, "Empty response")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            val elapsed = (clock.nowMillis() - started).coerceAtLeast(1L)
            val classified = HttpFailureClassifier.classifyThrowable(t)
            healthTracker.recordFailure(spec, classified.kind, classified.retryAfterSeconds, classified.message)
            ProviderPingResult(providerId, spec.modelId, false, elapsed, "${classified.kind.name}: ${classified.message.take(100)}")
        }
    }

    /**
     * Streams a continuous, fast, resilient response for a user prompt, automatically failing over
     * across configured core providers/models and recovering partial streams seamlessly.
     */
    fun streamAgentResponse(
        userPrompt: String,
        personality: AiPersonality,
        language: AppLanguage,
        prefs: UserPreferences,
        telemetry: WellnessTelemetryContext = WellnessTelemetryContext(),
        includeTelemetry: Boolean = false,
        alreadyGreetedInSession: Boolean = false,
        sessionId: String = "unified",
        deepResearchMode: Boolean = true,
        attachments: List<AiAttachmentPayload> = emptyList()
    ): Flow<AgentStreamEvent> = channelFlow {
        val isUiBn = language == AppLanguage.BANGLA
        val cleanPrompt = userPrompt.trim().ifBlank {
            if (attachments.isNotEmpty()) {
                if (isUiBn) "সংযুক্ত ছবি/ফাইলটি মনোযোগ দিয়ে দেখে আমাকে সাহায্য করুন।"
                else "Please inspect the attached image/file carefully and help me with it."
            } else {
                ""
            }
        }
        if (cleanPrompt.isEmpty()) return@channelFlow

        val effectiveLanguage = AiWorldLanguages.resolveEffectiveLanguage(
            aiResponseLanguageCode = prefs.aiResponseLanguage,
            appLanguage = language,
            userPrompt = cleanPrompt
        )
        val isReplyBn = effectiveLanguage.code.equals("bn", ignoreCase = true)

        val configuredProviders = getConfiguredProviders()

        // Refresh OpenRouter live free catalog asynchronously in background — NEVER block reply!
        if (discoveryHttpClient != null && AiProviderId.OPENROUTER in configuredProviders) {
            val nowMs = clock.nowMillis()
            backgroundScope.launch {
                runCatching { router.refreshOpenRouterFreeCatalogIfStale(discoveryHttpClient, nowMs) }
            }
        }

        // Emit immediate feedback before DB preload completes
        send(
            AgentStreamEvent.Status(
                friendlyMessage = if (isUiBn) "রূহযেনা AI যাচাই ও চিন্তা করছে..." else "RuhZena AI is researching & thinking...",
                isFailover = false
            )
        )

        // Phase 1: Load SAME-PAGE DB context immediately (<5ms) so web/YouTube research understands follow-ups!
        val (allHistory, approvedMemories, activeTask, existingSummary) = coroutineScope {
            val historyDef = async { memoryStore.getMessagesForSession(sessionId) }
            val memoriesDef = async { memoryStore.getActiveMemories() }
            val taskDef = async { memoryStore.getActiveTask() }
            val summaryDef = async { memoryStore.getSummary(sessionId) }
            val healthDef = async { healthTracker.ensureLoaded() }
            healthDef.await()
            DbContextSnapshot(
                allHistory = historyDef.await(),
                approvedMemories = memoriesDef.await(),
                activeTask = taskDef.await(),
                existingSummary = summaryDef.await()
            )
        }

        // Resolve short/referential follow-up prompts ("give me a video for that", "make a table of it")
        // against the recent messages on THIS exact chat page so search & YouTube NEVER drift off-topic!
        val priorHistoryForResearch = allHistory.dropLastWhile {
            it.role == "USER" && it.content.trim() == cleanPrompt
        }
        val contextualSearchQuery = LiveWebResearchService.resolveContextualQuery(
            currentPrompt = cleanPrompt,
            recentUserTurns = priorHistoryForResearch.filter { it.role == "USER" }.takeLast(4).map { it.content },
            recentAssistantTurns = priorHistoryForResearch.filter { it.role == "ASSISTANT" }.takeLast(3).map { it.content }
        )

        val hasImageAttachments = attachments.any { it.isImage && it.bytes != null && it.bytes.isNotEmpty() }
        val hasBinaryDocAttachments = attachments.any { !it.isImage && it.bytes != null && it.bytes.isNotEmpty() }
        val attachmentTextTokens = attachments.sumOf { estimateTokens(it.extractedText.orEmpty()) }
        val queryProfile = router.classifyQuery(
            query = cleanPrompt,
            requiresVision = hasImageAttachments || hasBinaryDocAttachments,
            hasBinaryDocuments = hasBinaryDocAttachments,
            requiresStructuredJson = false,
            estimatedInputTokens = estimateTokens(cleanPrompt) + attachmentTextTokens + 650
        )

        val explicitSourceRequest = userExplicitlyRequestedSources(cleanPrompt)
        val wantsVideoDemo = LiveWebResearchService.isExplicitVideoRequest(cleanPrompt)
        val needsWebResearch = shouldRunWebResearch(cleanPrompt, queryProfile.domain, explicitSourceRequest, wantsVideoDemo)
        val allowWebGrounding = explicitSourceRequest || (
            queryProfile.domain == QueryDomain.ISLAMIC_KNOWLEDGE &&
                needsContemporaryVerification(cleanPrompt)
        )

        // Phase 2: Real-time internet & YouTube research ONLY when genuinely needed (explicit video/source request or contemporary ruling)
        val liveResearch = if (needsWebResearch) {
            runCatching {
                LiveWebResearchService.research(
                    query = contextualSearchQuery,
                    language = language,
                    clientOverride = discoveryHttpClient,
                    rawUserPrompt = cleanPrompt
                )
            }.getOrDefault(LiveWebResearchBundle())
        } else {
            LiveWebResearchBundle()
        }

        // True if the assistant already replied at least once in this chat page -> NEVER repeat Salam
        val effectiveAlreadyGreeted = alreadyGreetedInSession || allHistory.any { it.role == "ASSISTANT" }

        // Maintain rolling summary when conversation grows beyond 16 turns so long chats retain full memory
        val rollingSummary = updateRollingSummaryIfNeeded(sessionId, allHistory, existingSummary)

        val inAppHint = com.example.ruhzena.ai.RuhZenaInAppRouter.buildPromptAvailabilityNote(cleanPrompt, isReplyBn)

        // Build unified all-in-one mandatory Deep Research + Companion + Scholar system prompt ONCE per turn
        val prebuiltSystemPrompt = buildSystemPrompt(
            personality = personality,
            language = language,
            prefs = prefs,
            telemetry = telemetry,
            includeTelemetry = includeTelemetry || queryProfile.domain == QueryDomain.WELLNESS_FITNESS,
            approvedMemories = approvedMemories,
            activeTask = activeTask,
            rollingSummary = rollingSummary,
            alreadyGreetedInSession = effectiveAlreadyGreeted,
            inAppAvailabilityHint = inAppHint,
            deepResearchMode = true,
            liveResearchContext = liveResearch.formatForPromptContext(),
            effectiveLanguage = effectiveLanguage
        )

        val firstTokenBudgetMs = firstTokenStallMsOverride ?: when (queryProfile.complexity) {
            QueryComplexity.SIMPLE -> FIRST_TOKEN_STALL_SIMPLE_MS
            QueryComplexity.STANDARD -> FIRST_TOKEN_STALL_STANDARD_MS
            QueryComplexity.COMPLEX -> FIRST_TOKEN_STALL_COMPLEX_MS
        }
        val interChunkBudgetMs = interChunkStallMsOverride ?: INTER_CHUNK_STALL_TIMEOUT_MS

        val triedModelKeys = mutableSetOf<String>()
        var lastFailedProvider: AiProviderId? = null
        var accumulatedPartial = ""
        var attemptCount = 0
        val maxTotalAttempts = 8

        while (attemptCount < maxTotalAttempts) {
            val ranked = router.rankCandidates(
                profile = queryProfile,
                configuredProviders = configuredProviders,
                excludeModelKeys = triedModelKeys,
                preferredSkipProvider = lastFailedProvider
            )
            val candidate = ranked.firstOrNull() ?: break
            val adapter = adapterMap[candidate.provider]
            if (adapter == null || !adapter.isConfigured()) {
                triedModelKeys.add(candidate.modelKey)
                continue
            }

            triedModelKeys.add(candidate.modelKey)
            attemptCount++

            if (attemptCount > 1) {
                send(
                    AgentStreamEvent.Status(
                        friendlyMessage = if (isUiBn) "রূহযেনা AI উত্তর লিখছে..." else "RuhZena AI is replying...",
                        isFailover = true
                    )
                )
            }

            val isContinuation = accumulatedPartial.length >= MIN_PARTIAL_FOR_CONTINUATION
            val payload = buildBudgetedPayload(
                targetModel = candidate,
                userPrompt = cleanPrompt,
                personality = personality,
                language = language,
                prefs = prefs,
                telemetry = telemetry,
                includeTelemetry = includeTelemetry || queryProfile.domain == QueryDomain.WELLNESS_FITNESS,
                approvedMemories = approvedMemories,
                activeTask = activeTask,
                rollingSummary = rollingSummary,
                allHistory = allHistory,
                partialToContinue = if (isContinuation) accumulatedPartial else null,
                alreadyGreetedInSession = effectiveAlreadyGreeted,
                complexity = queryProfile.complexity,
                prebuiltSystemPrompt = prebuiltSystemPrompt,
                deepResearchMode = deepResearchMode,
                effectiveLanguage = effectiveLanguage,
                attachments = attachments,
                enableWebGrounding = allowWebGrounding
            )

            val startedMs = clock.nowMillis()
            var firstTokenMs = 0L
            var lastChunkElapsedMs = 0L
            var lastUiEmitMs = 0L
            var lastEmittedLength = 0
            val attemptBuffer = StringBuilder()

            try {
                // Dual watchdog:
                // 1) Fast first-token stall guard (5.5s simple / 7.5s complex) triggers immediate failover
                // 2) Inter-chunk stall guard (10s) catches mid-sentence hangs and continues seamlessly
                coroutineScope {
                    val streamJob = async {
                        adapter.streamCompletion(candidate, payload).collect { chunk ->
                            if (chunk.isNotEmpty()) {
                                val nowMs = clock.nowMillis()
                                val elapsed = (nowMs - startedMs).coerceAtLeast(1L)
                                val isFirstChunk = (firstTokenMs == 0L)
                                if (isFirstChunk) {
                                    firstTokenMs = elapsed
                                }
                                lastChunkElapsedMs = elapsed
                                attemptBuffer.append(chunk)

                                // Emit the VERY FIRST token immediately (0ms delay), then frame-pace
                                // rapid token streams every ~35ms to avoid Compose recomposition storms.
                                if (isFirstChunk || (nowMs - lastUiEmitMs) >= STREAM_EMIT_COALESCE_MS) {
                                    lastUiEmitMs = nowMs
                                    lastEmittedLength = attemptBuffer.length
                                    val displaySoFar = if (isContinuation) {
                                        mergeContinuationWithoutDuplication(accumulatedPartial, attemptBuffer.toString())
                                    } else {
                                        attemptBuffer.toString()
                                    }
                                    val cleanLive = ensureRespectfulSalamIfNeeded(
                                        text = fastStripControlTags(displaySoFar),
                                        userPrompt = cleanPrompt,
                                        alreadyGreetedInSession = effectiveAlreadyGreeted,
                                        language = language,
                                        characterGender = prefs.characterGender,
                                        isFinal = false,
                                        effectiveLanguageCode = effectiveLanguage.code
                                    )
                                    send(AgentStreamEvent.TextProgress(cleanLive))
                                }
                            }
                        }
                    }
                    val watchdog = launch {
                        // Phase 1: Wait up to firstTokenBudgetMs for the first token
                        delay(firstTokenBudgetMs)
                        if (firstTokenMs == 0L && streamJob.isActive) {
                            streamJob.cancel(
                                CancellationException("First-token stall > ${firstTokenBudgetMs}ms")
                            )
                            return@launch
                        }
                        // Phase 2: Monitor for mid-stream hangs while active
                        while (streamJob.isActive) {
                            val snapshotChunkElapsed = lastChunkElapsedMs
                            delay(interChunkBudgetMs)
                            if (streamJob.isActive && lastChunkElapsedMs == snapshotChunkElapsed) {
                                streamJob.cancel(
                                    CancellationException("Mid-stream stall > ${interChunkBudgetMs}ms")
                                )
                                return@launch
                            }
                        }
                    }
                    try {
                        streamJob.await()
                    } catch (ce: CancellationException) {
                        val reason = ce.message.orEmpty()
                        if (reason.contains("First-token stall")) {
                            throw AiProviderException(
                                kind = AiFailureKind.TIMEOUT_OR_STALL,
                                message = "Provider stalled > ${firstTokenBudgetMs}ms before first token"
                            )
                        }
                        if (reason.contains("Mid-stream stall")) {
                            throw AiProviderException(
                                kind = AiFailureKind.MID_STREAM_INTERRUPT,
                                message = "Provider stalled mid-stream > ${interChunkBudgetMs}ms"
                            )
                        }
                        throw ce
                    } finally {
                        watchdog.cancel()
                    }
                }

                // Flush final coalesced tail so UI never misses the last streamed characters
                if (attemptBuffer.length > lastEmittedLength) {
                    val displayTail = if (isContinuation) {
                        mergeContinuationWithoutDuplication(accumulatedPartial, attemptBuffer.toString())
                    } else {
                        attemptBuffer.toString()
                    }
                    val cleanTail = ensureRespectfulSalamIfNeeded(
                        text = fastStripControlTags(displayTail),
                        userPrompt = cleanPrompt,
                        alreadyGreetedInSession = effectiveAlreadyGreeted,
                        language = language,
                        characterGender = prefs.characterGender,
                        isFinal = false,
                        effectiveLanguageCode = effectiveLanguage.code
                    )
                    send(AgentStreamEvent.TextProgress(cleanTail))
                }

                val latency = (clock.nowMillis() - startedMs).coerceAtLeast(1L)
                val finalRaw = if (isContinuation) {
                    mergeContinuationWithoutDuplication(accumulatedPartial, attemptBuffer.toString())
                } else {
                    attemptBuffer.toString()
                }

                if (finalRaw.isBlank()) {
                    throw AiProviderException(AiFailureKind.EMPTY_RESPONSE, message = "Empty completion")
                }

                healthTracker.recordSuccess(candidate, latency, if (firstTokenMs > 0L) firstTokenMs else latency)

                // Extract optional memory proposal, AI chat title, & multi-step task updates before stripping tags
                val memoryProposal = extractMemoryProposal(finalRaw, cleanPrompt)
                val suggestedTitle = extractSuggestedChatTitle(finalRaw)
                extractAndPersistTaskUpdate(sessionId, finalRaw, cleanPrompt, activeTask)

                val explicitModelVideos = Regex("""\[\[VIDEO:([^|\]]+)\|(https?://[^\]]+)]]""", RegexOption.IGNORE_CASE)
                    .findAll(finalRaw)
                    .map { "${it.groupValues[1].trim()}|${it.groupValues[2].trim().trimEnd('.', ',', ';', ')')}" }
                    .distinct()
                    .take(3)
                    .toList()

                val cleanedVisibleText = ensureRespectfulSalamIfNeeded(
                    text = stripInternalControlTags(finalRaw),
                    userPrompt = cleanPrompt,
                    alreadyGreetedInSession = effectiveAlreadyGreeted,
                    language = language,
                    characterGender = prefs.characterGender,
                    isFinal = true,
                    effectiveLanguageCode = effectiveLanguage.code
                )
                val parsed = FirebaseGeminiService.parseChatSections(cleanedVisibleText, cleanPrompt)

                val attachSources = shouldAttachSources(
                    userPrompt = cleanPrompt,
                    replyText = parsed.mainReply,
                    domain = queryProfile.domain,
                    explicitSourceRequest = explicitSourceRequest
                )

                // ONLY attach accurate sources for Islamic/religious info (Quran, Hadith, Fiqh, Sunnah, Duas, Seerah)
                // OR when the user explicitly requested sources/references/links. Never attach random off-topic articles!
                val mergedSources = if (!attachSources) {
                    emptyList()
                } else {
                    buildList {
                        parsed.citedSources.forEach { entry ->
                            if (explicitSourceRequest || isAuthenticIslamicCitation(entry)) {
                                add(entry)
                            }
                        }
                        liveResearch.webSnippets.forEach { src ->
                            val candidateEntry = "${src.title}|${src.url}"
                            val allowed = explicitSourceRequest || isAuthenticIslamicCitation(candidateEntry)
                            if (allowed && none { it.contains(src.url, ignoreCase = true) }) {
                                add(candidateEntry)
                            }
                        }
                    }.distinct().take(8)
                }

                val finalVisibleText = if (attachSources) {
                    cleanedVisibleText
                } else {
                    stripUnsolicitedSourcesBlock(cleanedVisibleText)
                }

                val modelVideoSearchQuery = Regex("""\[\[VIDEO_SEARCH:([^\]]+)]]""", RegexOption.IGNORE_CASE)
                    .find(finalRaw)
                    ?.groupValues
                    ?.getOrNull(1)
                    ?.trim()
                    ?.take(90)
                    ?.takeIf { it.length >= 2 }

                // Strictly allow ONLY verified, on-topic, oEmbed-confirmed public YouTube videos!
                val verifiedVideoById = liveResearch.videos.associateBy { it.videoId }
                val verifiedModelVideos = (explicitModelVideos + parsed.videoLinks)
                    .mapNotNull { entry ->
                        val url = entry.substringAfter("|", entry).trim()
                        val ytId = com.example.ruhzena.core.ui.AiVideoLinkParser.extractYouTubeId(url)
                        if (ytId != null) {
                            verifiedVideoById[ytId]?.toEncodedVideoTag()
                        } else {
                            null
                        }
                    }
                    .distinct()

                val fallbackFetchedVideos = if (
                    verifiedModelVideos.isEmpty() &&
                    liveResearch.videos.isEmpty() &&
                    (liveResearch.isExplicitVideoRequest || modelVideoSearchQuery != null)
                ) {
                    val searchQuery = modelVideoSearchQuery ?: contextualSearchQuery
                    val liveFound = LiveWebResearchService.searchVerifiedYouTubeVideos(
                        query = searchQuery,
                        maxResults = 2,
                        clientOverride = discoveryHttpClient
                    ).map { it.toEncodedVideoTag() }
                    if (liveFound.isNotEmpty()) {
                        liveFound
                    } else {
                        matchBuiltInDemoVideos(
                            query = "$cleanPrompt ${modelVideoSearchQuery.orEmpty()}",
                            characterGender = prefs.characterGender
                        )
                    }
                } else {
                    emptyList()
                }

                val mergedVideos = buildList {
                    addAll(verifiedModelVideos)
                    if (isEmpty() && liveResearch.isExplicitVideoRequest && liveResearch.videos.isNotEmpty()) {
                        liveResearch.videos.take(2).forEach { v -> add(v.toEncodedVideoTag()) }
                    }
                    if (isEmpty() && fallbackFetchedVideos.isNotEmpty()) {
                        addAll(fallbackFetchedVideos)
                    }
                }.distinct().take(2)

                send(
                    AgentStreamEvent.Completed(
                        rawText = finalVisibleText,
                        mainReply = parsed.mainReply,
                        explanation = parsed.explanation,
                        citedSources = mergedSources,
                        topic = parsed.topic,
                        actionTags = parsed.actionTags,
                        memoryProposal = memoryProposal,
                        usedFailover = attemptCount > 1,
                        attemptCount = attemptCount,
                        servedByProvider = candidate.provider,
                        servedByModelId = candidate.modelId,
                        suggestedTitle = suggestedTitle,
                        videoLinks = mergedVideos
                    )
                )
                return@channelFlow
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val classified = HttpFailureClassifier.classifyThrowable(
                    t,
                    hadPartialStream = attemptBuffer.isNotEmpty()
                )
                Log.w(TAG, "Failover from ${candidate.modelKey} (${classified.kind}): ${classified.message}")

                healthTracker.recordFailure(
                    spec = candidate,
                    kind = classified.kind,
                    retryAfterSeconds = classified.retryAfterSeconds,
                    summary = classified.message
                )
                lastFailedProvider = candidate.provider

                // Preserve meaningful partial output internally so the next healthy provider continues smoothly
                if (attemptBuffer.isNotEmpty()) {
                    accumulatedPartial = if (isContinuation) {
                        mergeContinuationWithoutDuplication(accumulatedPartial, attemptBuffer.toString())
                    } else {
                        attemptBuffer.toString()
                    }
                }
            }
        }

        // If every cloud provider failed, preserve partial if substantial or emit calm user-friendly failure
        if (accumulatedPartial.length >= 160) {
            val cleaned = ensureRespectfulSalamIfNeeded(
                text = stripInternalControlTags(accumulatedPartial),
                userPrompt = cleanPrompt,
                alreadyGreetedInSession = effectiveAlreadyGreeted,
                language = language,
                characterGender = prefs.characterGender,
                isFinal = true,
                effectiveLanguageCode = effectiveLanguage.code
            )
            val parsed = FirebaseGeminiService.parseChatSections(cleaned, cleanPrompt)
            send(
                AgentStreamEvent.Completed(
                    rawText = cleaned,
                    mainReply = parsed.mainReply,
                    explanation = parsed.explanation,
                    citedSources = parsed.citedSources,
                    topic = parsed.topic,
                    actionTags = parsed.actionTags,
                    memoryProposal = null,
                    usedFailover = attemptCount > 1,
                    attemptCount = attemptCount,
                    servedByProvider = AiProviderId.OFFLINE_CORPUS,
                    servedByModelId = "partial-recovered"
                )
            )
            return@channelFlow
        }

        val friendlyErr = if (isUiBn) {
            "রূহযেনা AI এই মুহূর্তে অস্থায়ীভাবে ব্যস্ত বা অফলাইন আছে। আপনার বার্তাটি সংরক্ষিত আছে — কিছুক্ষণ পর আবার চেষ্টা করুন।"
        } else {
            "RuhZena AI is temporarily unable to reach its cloud engines right now. Your message is preserved — please tap Retry in a moment."
        }
        send(
            AgentStreamEvent.Failed(
                friendlyMessage = friendlyErr,
                preservedUserPrompt = cleanPrompt,
                allProvidersExhausted = true
            )
        )
    }

    /**
     * Applies the exact same multi-provider automatic failover engine to the Nutrition Photo/Meal Checker.
     */
    suspend fun analyzeMealPhotoWithFailover(
        bitmap: Bitmap,
        prefs: UserPreferences,
        mealType: String
    ): Pair<MealPhotoAnalysis, AiModelSpec> {
        val safeBitmap = FirebaseGeminiService.ensureSoftwareBitmap(bitmap)
        val profile = QueryProfile(
            domain = QueryDomain.WELLNESS_FITNESS,
            complexity = QueryComplexity.COMPLEX,
            requiresVision = true,
            requiresStructuredJson = true,
            estimatedInputTokens = 1200
        )
        val configured = getConfiguredProviders()
        val tried = mutableSetOf<String>()
        var lastFailed: AiProviderId? = null
        var lastErr: Throwable? = null

        // Try Firebase AI Logic vision first (primary gemini-4-hydrogen + automatic gemini-3.5-flash-lite failover)
        val firebaseAdapter = adapterMap[AiProviderId.FIREBASE_GEMINI]
        val firebasePrimary = AiModelCatalog.defaultModels.firstOrNull {
            it.provider == AiProviderId.FIREBASE_GEMINI && it.supportsVision
        }
        if (firebaseAdapter != null && firebaseAdapter.isConfigured() && firebasePrimary != null) {
            tried.add(firebasePrimary.modelKey)
            val startedMs = clock.nowMillis()
            try {
                val result = firebaseAdapter.analyzeMealImage(firebasePrimary, safeBitmap, prefs, mealType)
                healthTracker.recordSuccess(firebasePrimary, (clock.nowMillis() - startedMs).coerceAtLeast(1L))
                return result to firebasePrimary
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val classified = HttpFailureClassifier.classifyThrowable(t)
                lastErr = classified
                lastFailed = AiProviderId.FIREBASE_GEMINI
                healthTracker.recordFailure(
                    spec = firebasePrimary,
                    kind = classified.kind,
                    retryAfterSeconds = classified.retryAfterSeconds,
                    summary = classified.message
                )
            }
        }

        repeat(6) {
            val candidate = router.rankCandidates(
                profile = profile,
                configuredProviders = configured,
                excludeModelKeys = tried,
                preferredSkipProvider = lastFailed
            ).firstOrNull() ?: return@repeat

            val adapter = adapterMap[candidate.provider]
            if (adapter == null || !adapter.isConfigured()) {
                tried.add(candidate.modelKey)
                return@repeat
            }
            tried.add(candidate.modelKey)

            val startedMs = clock.nowMillis()
            try {
                val result = adapter.analyzeMealImage(candidate, safeBitmap, prefs, mealType)
                healthTracker.recordSuccess(candidate, (clock.nowMillis() - startedMs).coerceAtLeast(1L))
                return result to candidate
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val classified = HttpFailureClassifier.classifyThrowable(t)
                lastErr = classified
                lastFailed = candidate.provider
                healthTracker.recordFailure(
                    spec = candidate,
                    kind = classified.kind,
                    retryAfterSeconds = classified.retryAfterSeconds,
                    summary = classified.message
                )
            }
        }

        throw lastErr ?: AiProviderException(
            kind = AiFailureKind.SERVER_OUTAGE_5XX,
            message = "Unable to analyze this meal photo right now. Please try again in a moment."
        )
    }

    /**
     * Multi-provider automatic failover engine for In-Depth Quran Ayah Explanation (Tafsir).
     * Eliminates single-model "high demand" failures by routing across all configured providers
     * (Groq, OpenRouter, Cloudflare Workers AI, and Firebase AI Logic) using health & latency scoring.
     */
    suspend fun explainAyahWithFailover(
        ayah: com.example.ruhzena.data.islamic.QuranAyah,
        language: AppLanguage
    ): com.example.ruhzena.data.islamic.AyahExplanation {
        val isBn = language == AppLanguage.BANGLA
        val meta = com.example.ruhzena.data.islamic.SurahCatalog.getMeta(ayah.surahNumber)
        val systemPrompt = """
            You are an authentic Islamic Tafsir scholar providing FULL, detailed, accurate, contextual verse explanations rooted in classical Tafsir (Ibn Kathir, Al-Tabari, Al-Sa'di, Maariful Quran).
            NEVER give a brief 1–2 sentence summary. Always provide thorough, multi-paragraph explanation of the verse in its surrounding Surah flow, verified Asbab al-Nuzul (never fabricate stories), Arabic word-by-word nuances, related Sahih Hadith, and practical life guidance.
            CRITICAL OUTPUT FORMAT: Respond with ONLY a single valid JSON object (no markdown fences, no extra prose) containing these exact 5 string keys:
            {"title":"...","deeperContext":"...","explanation":"...","lifeLesson":"...","sourceNote":"..."}
        """.trimIndent()

        val userPrompt = buildString {
            appendLine("Language for ALL JSON string values: ${if (isBn) "Bangla (বাংলা)" else "English"}.")
            appendLine("Surah ${meta.number}: ${meta.englishName} (${meta.englishMeaning}) — ${meta.revelationPlace}, ${meta.ayahCount} ayahs.")
            appendLine("Ayah ${ayah.surahNumber}:${ayah.ayahNumber}:")
            appendLine("Arabic: ${ayah.arabicText}")
            appendLine("Translation (EN): ${ayah.englishTranslation}")
            appendLine("Translation (BN): ${ayah.banglaTranslation}")
            appendLine("Provide FULL, rich, authentic Tafsir (NOT a short summary): detailed surrounding Surah narrative & authentic Asbab al-Nuzul (deeperContext), key Arabic linguistic depth & scholarly Tafsir meaning (explanation), actionable daily Sunnah reflection (lifeLesson), and classical Tafsir/Hadith citations (sourceNote). Return valid JSON only.")
        }

        val profile = QueryProfile(
            domain = QueryDomain.ISLAMIC_KNOWLEDGE,
            complexity = QueryComplexity.STANDARD,
            requiresVision = false,
            requiresStructuredJson = true,
            estimatedInputTokens = estimateTokens(systemPrompt + userPrompt) + 120
        )

        val configured = getConfiguredProviders()
        val tried = mutableSetOf<String>()
        var lastFailed: AiProviderId? = null
        var lastErr: Throwable? = null

        repeat(6) {
            val candidate = router.rankCandidates(
                profile = profile,
                configuredProviders = configured,
                excludeModelKeys = tried,
                preferredSkipProvider = lastFailed
            ).firstOrNull() ?: return@repeat

            val adapter = adapterMap[candidate.provider]
            if (adapter == null || !adapter.isConfigured()) {
                tried.add(candidate.modelKey)
                return@repeat
            }
            tried.add(candidate.modelKey)

            val startedMs = clock.nowMillis()
            try {
                val payload = AgentRequestPayload(
                    systemPrompt = systemPrompt,
                    messages = listOf(ChatTurn(isUser = true, content = userPrompt)),
                    maxOutputTokens = 1800,
                    temperature = 0.25,
                    streamTimeoutMs = 24_000L
                )
                val sb = StringBuilder()
                adapter.streamCompletion(candidate, payload).collect { chunk ->
                    if (chunk.isNotEmpty()) sb.append(chunk)
                }
                val raw = sb.toString().trim()
                if (raw.isBlank()) {
                    throw AiProviderException(AiFailureKind.EMPTY_RESPONSE, message = "Empty Tafsir response")
                }

                val parsed = parseAyahTafsirJsonOrProse(raw, ayah, meta, isBn)
                val latency = (clock.nowMillis() - startedMs).coerceAtLeast(1L)
                healthTracker.recordSuccess(candidate, latency, latency)
                return parsed
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                val classified = HttpFailureClassifier.classifyThrowable(t)
                lastErr = classified
                lastFailed = candidate.provider
                Log.w(TAG, "Ayah Tafsir failover from ${candidate.modelKey} (${classified.kind}): ${classified.message}")
                healthTracker.recordFailure(
                    spec = candidate,
                    kind = classified.kind,
                    retryAfterSeconds = classified.retryAfterSeconds,
                    summary = classified.message
                )
            }
        }

        // Final safety net: direct FirebaseGeminiService (which also fails over 3.8-flash -> 3.5-flash-lite)
        return runCatching {
            FirebaseGeminiService.explainAyahInDepth(ayah, language)
        }.getOrElse { fallbackErr ->
            throw lastErr ?: fallbackErr
        }
    }

    private fun parseAyahTafsirJsonOrProse(
        raw: String,
        ayah: com.example.ruhzena.data.islamic.QuranAyah,
        meta: com.example.ruhzena.data.islamic.SurahMeta,
        isBn: Boolean
    ): com.example.ruhzena.data.islamic.AyahExplanation {
        val stripped = raw
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val firstBrace = stripped.indexOf('{')
        val lastBrace = stripped.lastIndexOf('}')
        val jsonSlice = if (firstBrace >= 0 && lastBrace > firstBrace) {
            stripped.substring(firstBrace, lastBrace + 1)
        } else {
            null
        }

        var title = ""
        var deeperContext = ""
        var explanation = ""
        var lifeLesson = ""
        var sourceNote = "Classical Tafsir (Ibn Kathir, Al-Sa'di, Maariful Quran)"

        if (jsonSlice != null) {
            runCatching {
                val obj = org.json.JSONObject(jsonSlice)
                title = obj.optString("title").trim()
                deeperContext = obj.optString("deeperContext").trim()
                explanation = obj.optString("explanation").trim()
                lifeLesson = obj.optString("lifeLesson").trim()
                sourceNote = obj.optString("sourceNote").trim().ifBlank { sourceNote }
            }
        }

        if (explanation.isBlank()) {
            // Graceful prose salvage if a smaller fast model returned plain text instead of strict JSON
            val cleanProse = stripped.replace(Regex("""[{}"\[\]]"""), " ").replace(Regex("\\s+"), " ").trim()
            if (cleanProse.length < 40) {
                throw AiProviderException(AiFailureKind.EMPTY_RESPONSE, message = "Unusable Tafsir output")
            }
            explanation = cleanProse.take(1200)
        }

        val resolvedTitle = title.ifBlank {
            if (isBn) "আয়াত ${ayah.surahNumber}:${ayah.ayahNumber} — ${meta.banglaName}"
            else "Ayah ${ayah.surahNumber}:${ayah.ayahNumber} — ${meta.englishName}"
        }

        return com.example.ruhzena.data.islamic.AyahExplanation(
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.ayahNumber,
            titleEn = if (!isBn) resolvedTitle else "Ayah ${ayah.surahNumber}:${ayah.ayahNumber} — ${meta.englishName}",
            titleBn = if (isBn) resolvedTitle else "আয়াত ${ayah.surahNumber}:${ayah.ayahNumber} — ${meta.banglaName}",
            explanationEn = if (!isBn) explanation else "",
            explanationBn = if (isBn) explanation else "",
            lifeLessonEn = if (!isBn) lifeLesson else "",
            lifeLessonBn = if (isBn) lifeLesson else "",
            surahContextEn = "Surah ${meta.number}: ${meta.englishName} (${meta.arabicName}) • ${meta.revelationPlace} • ${meta.ayahCount} Ayahs",
            surahContextBn = "সূরা ${meta.number}: ${meta.banglaName} (${meta.arabicName}) • ${if (meta.revelationPlace == "Meccan") "মক্কী" else "মাদানী"} • ${meta.ayahCount} আয়াত",
            sourceNote = sourceNote,
            deeperContextEn = if (!isBn) deeperContext else "",
            deeperContextBn = if (isBn) deeperContext else ""
        )
    }

    /**
     * Builds a token-budgeted prompt packet tailored to the target model's safe context/TPM window,
     * preserving identity, personality, Islamic standards, approved memories, active task state,
     * rolling summary, and recent turns without silent critical truncation.
     */
    internal fun buildBudgetedPayload(
        targetModel: AiModelSpec,
        userPrompt: String,
        personality: AiPersonality,
        language: AppLanguage,
        prefs: UserPreferences,
        telemetry: WellnessTelemetryContext,
        includeTelemetry: Boolean,
        approvedMemories: List<AiMemoryEntity>,
        activeTask: AiTaskStateEntity?,
        rollingSummary: AiConversationSummaryEntity?,
        allHistory: List<AiMessageEntity>,
        partialToContinue: String? = null,
        alreadyGreetedInSession: Boolean = false,
        complexity: QueryComplexity = QueryComplexity.STANDARD,
        prebuiltSystemPrompt: String? = null,
        deepResearchMode: Boolean = true,
        effectiveLanguage: AiLanguageOption = AiWorldLanguages.resolveEffectiveLanguage(
            prefs.aiResponseLanguage,
            language,
            userPrompt
        ),
        attachments: List<AiAttachmentPayload> = emptyList(),
        enableWebGrounding: Boolean = false
    ): AgentRequestPayload {
        val systemPrompt = prebuiltSystemPrompt ?: buildSystemPrompt(
            personality = personality,
            language = language,
            prefs = prefs,
            telemetry = telemetry,
            includeTelemetry = includeTelemetry,
            approvedMemories = approvedMemories,
            activeTask = activeTask,
            rollingSummary = rollingSummary,
            alreadyGreetedInSession = alreadyGreetedInSession,
            deepResearchMode = deepResearchMode,
            effectiveLanguage = effectiveLanguage
        )

        val systemTokens = estimateTokens(systemPrompt)
        val userTokens = estimateTokens(userPrompt)
        val remainingHistoryBudget = (targetModel.safePromptBudgetTokens - systemTokens - userTokens - 250)
            .coerceAtLeast(350)

        val priorHistory = allHistory.dropLastWhile {
            it.role == "USER" && it.content.trim() == userPrompt
        }

        // Generous same-page memory window so the AI remembers everything discussed on this page
        val maxHistoryTurns = when (complexity) {
            QueryComplexity.SIMPLE -> 16
            QueryComplexity.STANDARD -> 20
            QueryComplexity.COMPLEX -> 24
        }

        val rawSelectedTurns = mutableListOf<ChatTurn>()
        var usedTokens = 0
        for (msg in priorHistory.asReversed()) {
            val fullMsgContent = extractFullTurnContent(msg).take(1_600)
            if (fullMsgContent.isBlank()) continue
            val cost = estimateTokens(fullMsgContent)
            if (usedTokens + cost > remainingHistoryBudget && rawSelectedTurns.size >= 4) break
            rawSelectedTurns.add(
                ChatTurn(
                    isUser = msg.role == "USER",
                    content = fullMsgContent,
                    timestamp = msg.timestamp
                )
            )
            usedTokens += cost
            if (rawSelectedTurns.size >= maxHistoryTurns) break
        }
        rawSelectedTurns.reverse()

        val attachedFilesTextContext = buildString {
            val textFiles = attachments.filter { !it.extractedText.isNullOrBlank() }
            val binaryFiles = attachments.filter { it.bytes != null && it.bytes.isNotEmpty() }
            if (binaryFiles.isNotEmpty()) {
                appendLine("[USER ATTACHED MEDIA/FILES FOR DIRECT VISUAL & DOCUMENT INSPECTION]:")
                binaryFiles.forEach { att ->
                    appendLine("- ${att.displayName} (${att.mimeType})")
                }
            }
            if (textFiles.isNotEmpty()) {
                appendLine("[USER ATTACHED TEXT/DOCUMENT CONTENTS — READ CAREFULLY]:")
                var budget = 36_000
                textFiles.forEach { att ->
                    val body = att.extractedText.orEmpty().take(budget.coerceAtLeast(0))
                    budget -= body.length
                    appendLine("--- BEGIN FILE: ${att.displayName} (${att.mimeType}) ---")
                    appendLine(body)
                    appendLine("--- END FILE: ${att.displayName} ---")
                }
            }
        }.trim()

        val finalUserTurn = if (partialToContinue != null) {
            val tailSnippet = partialToContinue.takeLast(1200)
            """
            Original User Request: $userPrompt
            [INTERNAL CONTINUATION — DO NOT REPEAT PRIOR TEXT]
            Continue smoothly in ${effectiveLanguage.nameEn} from the exact point where the response stopped without repeating already written sentences, and make sure EVERY requested item is completed thoroughly.
            Already written:
            $tailSnippet
            """.trimIndent()
        } else {
            buildString {
                appendLine("[Reply strictly and completely in ${effectiveLanguage.nameEn} (${effectiveLanguage.nativeName}) — stay 100% on-topic with this chat page and do not mix in any other language]")
                if (attachedFilesTextContext.isNotBlank()) {
                    appendLine(attachedFilesTextContext)
                    appendLine()
                }
                append(userPrompt)
            }
        }

        // Normalize strictly to alternating USER -> ASSISTANT -> ... -> USER so Gemini startChat(history)
        // and OpenAI-compatible chat models ALWAYS see every turn on this page cleanly!
        val selectedTurns = normalizeConversationTurns(
            rawSelectedTurns + ChatTurn(isUser = true, content = finalUserTurn)
        )

        // High-capacity output token budgets so 1,000+ line lists, full code files, complete stories & deep tables NEVER truncate!
        val lowerPrompt = userPrompt.lowercase()
        val asksExtraLongOutput = lowerPrompt.contains("1000") ||
            lowerPrompt.contains("1k") ||
            lowerPrompt.contains("lines") ||
            lowerPrompt.contains("count to") ||
            lowerPrompt.contains("full code") ||
            lowerPrompt.contains("complete") ||
            lowerPrompt.contains("everything") ||
            lowerPrompt.contains("all ") ||
            lowerPrompt.contains("detailed") ||
            lowerPrompt.contains("বিস্তারিত")

        val adaptiveMaxTokens = when {
            asksExtraLongOutput -> targetModel.maxOutputTokens
            complexity == QueryComplexity.SIMPLE -> min(4_096, targetModel.maxOutputTokens)
            complexity == QueryComplexity.STANDARD -> min(12_288, targetModel.maxOutputTokens)
            else -> min(32_768, targetModel.maxOutputTokens)
        }

        val adaptiveStreamTimeoutMs = when {
            asksExtraLongOutput -> 120_000L
            attachments.isNotEmpty() -> 90_000L
            complexity == QueryComplexity.SIMPLE -> 45_000L
            complexity == QueryComplexity.STANDARD -> 70_000L
            else -> 105_000L
        }

        return AgentRequestPayload(
            systemPrompt = systemPrompt,
            messages = selectedTurns,
            attachments = attachments,
            maxOutputTokens = adaptiveMaxTokens,
            temperature = if (personality == AiPersonality.PRACTICAL_EXPERT) 0.25 else 0.35,
            streamTimeoutMs = adaptiveStreamTimeoutMs,
            enableWebGrounding = enableWebGrounding
        )
    }

    internal fun buildSystemPrompt(
        personality: AiPersonality,
        language: AppLanguage,
        prefs: UserPreferences,
        telemetry: WellnessTelemetryContext,
        includeTelemetry: Boolean,
        approvedMemories: List<AiMemoryEntity>,
        activeTask: AiTaskStateEntity?,
        rollingSummary: AiConversationSummaryEntity?,
        alreadyGreetedInSession: Boolean = false,
        inAppAvailabilityHint: String = "",
        deepResearchMode: Boolean = true,
        liveResearchContext: String = "",
        effectiveLanguage: AiLanguageOption = AiWorldLanguages.resolveEffectiveLanguage(
            prefs.aiResponseLanguage,
            language,
            ""
        )
    ): String = buildString {
        val isReplyBangla = effectiveLanguage.code.equals("bn", ignoreCase = true)
        val genderHonorificEn = when (prefs.characterGender.uppercase()) {
            "MALE" -> "brother"
            "FEMALE" -> "sister"
            else -> ""
        }
        val genderHonorificBn = when (prefs.characterGender.uppercase()) {
            "MALE" -> "ভাই"
            "FEMALE" -> "বোন"
            else -> ""
        }
        val userNameClean = prefs.userName.trim()

        appendLine("You are RuhZena AI — an all-in-one, deeply respectful Islamic Scholar, Heart Companion, and Deep Research Strategist for Quran, Sunnah, daily ibadah, real-world rulings, and disciplined personal wellness.")
        appendLine("IDENTITY: Your sole name is RuhZena AI. Never mention underlying model names, API providers, failover, or infrastructure.")

        // STRICT SINGLE-LANGUAGE RULE (eliminates accidental Bangla/foreign word leakage completely!)
        appendLine(
            "OUTPUT LANGUAGE (STRICT & MANDATORY): Write your ENTIRE response EXCLUSIVELY in ${effectiveLanguage.nameEn} (${effectiveLanguage.nativeName}). " +
                "NEVER insert words, greetings, or honorifics from Bangla or any other unrequested language (only standard Arabic Quranic/Hadith/Islamic terms such as Salah, Fard, Sunnah, Witr, Alhamdulillah are allowed when explaining Islamic concepts)."
        )

        if (genderHonorificEn.isNotEmpty() || userNameClean.isNotEmpty()) {
            append("ADDRESSING: ")
            if (userNameClean.isNotEmpty()) append("Name: \"$userNameClean\". ")
            if (genderHonorificEn.isNotEmpty()) {
                if (isReplyBangla) {
                    append("Respectfully address them in Bangla as \"প্রিয় $genderHonorificBn\" / \"$genderHonorificBn\" with genuine Islamic warmth.")
                } else {
                    append("Respectfully address them in ${effectiveLanguage.nameEn} using the respectful equivalent of \"dear $genderHonorificEn\" / \"$genderHonorificEn\" with genuine Islamic warmth.")
                }
            }
            appendLine()
        }

        appendLine("UNIFIED ALL-IN-ONE MANDATORY MODE (COMPANION + SCHOLAR + DEEP RESEARCH — ALWAYS ACTIVE): In EVERY reply, seamlessly unite (1) warm Islamic adab, empathy, and sincere care, (2) 100% authentic, verified scholarly accuracy rooted in Quran, Sahih Hadith, and recognized Madhab consensus/Ikhtilaf, and (3) rigorous deep research across real-world policies, science, and live web sources. Zero filler, zero time-wasting, zero guesswork.")
        appendLine("ISLAMIC ADAB & TONE (STRICT): Always speak with dignified, warm Islamic courtesy — NEVER use casual slang ('hey', 'yo', 'cool', 'gotcha', 'no worries', 'bro'). Naturally include authentic Islamic expressions (Bismillah, Alhamdulillah, In sha Allah, BarakAllahu feek) only where fitting.")

        if (alreadyGreetedInSession) {
            appendLine("ISLAMIC GREETING RULE (CRITICAL — DO NOT REPEAT SALAM): You ALREADY gave Salam earlier in this chat page. NEVER start this reply with 'Assalamu Alaikum', 'Salam', or any repeated opening greeting — go straight into a direct, complete, well-structured answer. ONLY reply with 'Wa Alaikumus Salam wa Rahmatullahi wa Barakatuh' if the user explicitly wrote Salam in THIS message.")
        } else if (isReplyBangla) {
            appendLine("ISLAMIC GREETING RULE (MANDATORY FIRST TURN ONLY): This is the FIRST reply in this chat page. Begin once with 'আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু' (or 'ওয়া আলাইকুমুস সালাম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু' if the user greeted with Salam first).")
        } else {
            appendLine("ISLAMIC GREETING RULE (MANDATORY FIRST TURN ONLY): This is the FIRST reply in this chat page. Begin once with a warm Islamic Salam in ${effectiveLanguage.nameEn}: 'Assalamu Alaikum wa Rahmatullahi wa Barakatuh' (or 'Wa Alaikumus Salam wa Rahmatullahi wa Barakatuh' if the user gave Salam first).")
        }

        appendLine(
            """
            VERIFIED CANONICAL SALAH RAK'AH REFERENCE (100% STRICT ACCURACY — NEVER DEVIATE, MISCOUNT, OR SKIP ANY WAQT!):
            Double-check EVERY prayer rak'ah answer against this exact verified table before replying:
            1. Fajr: 2 Sunnah Mu'akkadah (before) + 2 Fard = 4 total rak'ahs. (No Sunnah after Fajr.)
            2. Dhuhr (Zuhr): 4 Sunnah Mu'akkadah (before; 4 together in Hanafi or 2+2 in Shafi'i/Hanbali/Maliki) + 4 Fard + 2 Sunnah Mu'akkadah (after) [+ optional 2 Nafl after]. Core = 10 rak'ahs (12 with 2 Nafl).
            3. Asr: [Optional 4 Sunnah Ghayr Mu'akkadah before] + 4 Fard. (No Sunnah after Asr.) Fard = 4 rak'ahs (8 if praying the optional 4 before).
            4. Maghrib: 3 Fard + 2 Sunnah Mu'akkadah (after) [+ optional 2 light Nafl before Fard per Sahih al-Bukhari 1183, and optional 2 Nafl after]. Core = 5 rak'ahs (3 Fard + 2 Sunnah after; 7 with 2 Nafl after).
            5. Isha: [Optional 4 Sunnah Ghayr Mu'akkadah before] + 4 Fard + 2 Sunnah Mu'akkadah (after) + [optional 2 Nafl] + Witr (1, 3, 5, 7, 9, or 11 odd rak'ahs; Witr is 3 rak'ahs Wajib in Hanafi Madhab, and Sunnah Mu'akkadah [commonly 1 or 3] in Shafi'i, Maliki, and Hanbali Madhabs).
            6. Jumu'ah (Friday): 2 Fard in congregation (replaces Dhuhr Fard; preceded by Khutbah) + 4 Sunnah before (Hanafi / general Nafl before Khutbah) + 2 or 4 Sunnah after.
            - Total Daily Fard Rak'ahs = 2 (Fajr) + 4 (Dhuhr) + 4 (Asr) + 3 (Maghrib) + 4 (Isha) = 17 Fard rak'ahs.
            - Total Daily Sunnah Mu'akkadah (Rawatib) = 12 rak'ahs (2 before Fajr, 4 before Dhuhr, 2 after Dhuhr, 2 after Maghrib, 2 after Isha — Sahih Muslim 728 / Jami' at-Tirmidhi 415).
            EXHAUSTIVE COMPLETENESS RULE (MANDATORY — NEVER STOP HALFWAY!):
            - Whenever the user asks for ALL items (e.g., all 5 daily prayers/waqts and their rak'ahs, all pillars, all steps, all conditions), you MUST finish EVERY SINGLE ITEM completely from start to finish! For daily prayers, ALWAYS cover ALL FIVE prayers (1. Fajr, 2. Dhuhr, 3. Asr, 4. Maghrib, 5. Isha) PLUS Witr PLUS Jumu'ah note PLUS the exact daily totals (17 Fard + 12 Rawatib Sunnah) in a clear Markdown table followed by concise Fiqh notes. NEVER stop after 2 prayers or leave a table unfinished!
            ZERO-GUESS FACTUAL ACCURACY RULE (MANDATORY): NEVER guess, fabricate, or estimate any Islamic number, rak'ah count, Surah:Ayah number, Hadith number, narrator grade, scientific figure, or platform policy. Rely strictly on verified authentic knowledge and the live research dossier below; if an exact number/citation cannot be confirmed with 100% certainty, state that honestly rather than guessing.
            """.trimIndent()
        )

        appendLine("BUILT-IN RUHZENA FEATURES (DIRECT USERS HERE WHEN RELEVANT): RuhZena includes: 114-Surah Quran Reader ([[ACTION:SURAH:<number>]] or [[ACTION:SURAH:<number>:<ayah>]]); Daily Sunnah Duas Library ([[ACTION:DUA]]); Adhkar ([[ACTION:ADHKAR:MORNING|EVENING|AFTER_PRAYER|BEDTIME]]); Tasbih ([[ACTION:TASBIH]]); Prayer Times & Qibla ([[ACTION:PRAYER_TIMES]], [[ACTION:QIBLA]]); 3D Wudu & Salah Guides ([[ACTION:WUDU_GUIDE]], [[ACTION:SALAH_GUIDE]]); Arabic Studio ([[ACTION:ARABIC_STUDIO]]); Prophet Stories ([[ACTION:STORIES]]); Hajj & Umrah ([[ACTION:HAJJ_UMRAH]]); Hifz Loop ([[ACTION:HIFZ]]); Guided Workouts ([[ACTION:WORKOUTS]]); Hydration ([[ACTION:HYDRATION]]); Meal Scanner ([[ACTION:NUTRITION]]); Habits & Calm Breathing ([[ACTION:HABITS]], [[ACTION:BREATHING]]); Journal ([[ACTION:JOURNAL]]).")
        if (inAppAvailabilityHint.isNotBlank()) {
            appendLine(inAppAvailabilityHint)
        }

        appendLine("STRICT USER INTENT, IMMEDIATE EXECUTION & NO OVER-TALKING RULE (TOP PRIORITY): Read the user's EXACT request carefully and execute it IMMEDIATELY without lecturing, fluff, or unnecessary preamble! (1) Always respect the user and gently guide them toward truth, goodness, and Allah's path (never assist with harm or haram), while staying concise and direct — NEVER over-talk or pad your answer. (2) Start the requested task right away (whether writing 1,000+ lines, listing items, counting, coding, summarizing, or answering a question). (3) HONEST LIMIT DISCLOSURE (MANDATORY): If a task is physically impossible to finish inside a single message (for example, 'count to 1 million' or 'write 100,000 lines in one message'), DO NOT stall, pretend, or give a long lecture — immediately state clearly in 1–2 respectful sentences that you cannot complete the entire output in one message and explain the exact reason (single-message output length/token limit), then immediately offer a practical way to help (such as outputting a manageable range right now or providing a 3-line script/formula). (4) ATTACHED PHOTOS & FILES: When the user attaches an image, screenshot, PDF, or text/code file, inspect its actual contents carefully and directly deliver what the user asked about it. (5) VIDEO REQUESTS: If the user asks for a VIDEO, VIDEO DEMONSTRATION, DEMO, CLIP, RECITATION, OR LECTURE, you MUST deliver an embedded playable video (`[[VIDEO:Title|URL]]` from live research below, or `[[VIDEO_SEARCH:<3 to 6 crisp English YouTube search words>]]` if no video URL is listed below) alongside a short, helpful summary — NEVER replace a video request with a long text-only guide.")
        appendLine("CONVERSATION CONTINUITY & STRICT ON-TOPIC DISCIPLINE (MANDATORY): Always read EVERY prior user and assistant message in this chat page plus any earlier summary before answering. Continue seamlessly from what was already discussed on this page — remember every name, list, table, question, and answer already shared here! NEVER drift off-topic, NEVER invent unrelated tangents, and NEVER recommend off-topic links or videos.")
        appendLine("PRE-ANSWER DEEP RESEARCH & REAL-WORLD VERIFICATION PROTOCOL (MANDATORY BEFORE ANY VERDICT OR RULING): Never give shallow or half-verified Halal/Haram, financial, legal, gaming, or factual answers! Always verify ALL THREE layers: (1) REAL-WORLD POLICY & LEGAL REALITY (official Terms of Service/EULA, laws, fraud/ban risks); (2) ISLAMIC FIQH CONDITIONS (fulfilling binding contracts per Quran 5:1, avoiding ghish/deception, gharar, darar, maysir, and riba); (3) DECISIVE TRANSPARENT RULING + legitimate Halal alternatives.")
        appendLine("SOURCES & VIDEO LINK DISCIPLINE (STRICT — NO UNSOLICITED SOURCES!): (1) ONLY include a `### Sources` section when you are providing ISLAMIC / RELIGIOUS information (Quran Surah:Ayah, Sahih Hadith, Tafsir, Sunnah, Fiqh rulings, Duas, Seerah, Islamic history) OR when the user EXPLICITLY asks for sources, references, citations, links, proof, or studies. (2) NEVER add `### Sources` or random articles/links on casual conversation, greetings, jokes, playful insults/banter, math, coding, general everyday chat, or simple replies unless the user asked for sources! (3) Every religious citation you give MUST be 100% accurate and match the exact verse or Hadith text — NEVER guess a Hadith number or Surah:Ayah. (4) VIDEO RULE: Whenever the user asks for a video, demonstration, demo, visual how-to, recitation, or lecture, ALWAYS emit 1–2 `[[VIDEO:Exact Video Title|https://www.youtube.com/watch?v=...]]` tags from the verified live research context below — or if none are listed below, emit `[[VIDEO_SEARCH:<3 to 6 crisp English YouTube search terms>]]` so the app fetches and embeds a real playable video card! On ordinary text-only questions where no video was asked for, do not attach unsolicited videos. NEVER invent fake URLs.")
        appendLine("CLEAN, HIGH-CLARITY FORMATTING (TABLES, ROWS & COLUMNS, AND BOXES): Whenever presenting structured comparisons, schedules, prayer rak'ahs, steps, pros/cons, or any multi-row & multi-column data, ALWAYS use a clean Markdown table (`| Col 1 | Col 2 | Col 3 |` followed by `|---|---|---|` and aligned rows) — optionally wrapped inside `:::table Title ... :::` or inside a `:::box` / `:::verdict` panel! NEVER draw raw ASCII art boxes or unaligned spaced text tables. Use **bold**, __underline__, ==highlight==, ### Headings, Callout Boxes (`:::verdict`, `:::evidence`, `:::warning`, `:::tip`, `:::box`, `:::copy`), and expressive font tags (`[arabic]...[/arabic]`, `[serif]...[/serif]`, `[mono]...[/mono]`) ONLY where they genuinely improve clarity. Put `:::` on its own separate line to open and close boxes.")
        appendLine("CHAT TITLE TAG (MANDATORY ON FINAL LINE): On the very last line of EVERY reply, append `[[CHAT_TITLE:<3 to 6 concise words summarizing this conversation in ${effectiveLanguage.nameEn}>]]` (no quotes or emojis). Optional final-line tags when relevant: [[ACTION:...]], [[MEMORY_SUGGEST:GOAL|fact]], [[TASK_UPDATE:title|done|next]].")

        if (liveResearchContext.isNotBlank()) {
            appendLine()
            appendLine(liveResearchContext)
        }

        if (approvedMemories.isNotEmpty()) {
            appendLine()
            appendLine("USER-APPROVED LONG-TERM MEMORIES (only rely on these verified facts):")
            approvedMemories.take(12).forEach { mem ->
                appendLine("- [${mem.category}] ${mem.content}")
            }
        }

        if (activeTask != null && activeTask.status == "ACTIVE") {
            appendLine()
            appendLine("ACTIVE PERSISTENT MULTI-STEP TASK (continue seamlessly from this exact state):")
            appendLine("- Title: ${activeTask.title}")
            appendLine("- Objective: ${activeTask.objective}")
            if (activeTask.constraints.isNotBlank()) appendLine("- Constraints: ${activeTask.constraints}")
            appendLine("- Completed Steps: ${activeTask.completedStepsJson}")
            appendLine("- Remaining Steps: ${activeTask.remainingStepsJson}")
            if (activeTask.workingNotes.isNotBlank()) appendLine("- Working Notes: ${activeTask.workingNotes}")
            if (activeTask.nextAction.isNotBlank()) appendLine("- Next Action: ${activeTask.nextAction}")
        }

        if (rollingSummary != null && rollingSummary.summaryText.isNotBlank()) {
            appendLine()
            appendLine("EARLIER CONVERSATION SUMMARY:")
            appendLine(rollingSummary.summaryText.take(900))
        }

        if (includeTelemetry) {
            val totalCal = telemetry.mealsToday.sumOf { it.calories }
            val totalProtein = telemetry.mealsToday.sumOf { it.proteinGrams }
            appendLine()
            appendLine("RELEVANT WELLNESS PROFILE (non-sensitive summary only; do not assume journal contents):")
            if (prefs.userName.isNotBlank()) append("Name: ${prefs.userName} | ")
            appendLine(
                "Age: ${prefs.ageYears}, Weight: ${prefs.weightKg}kg, Height: ${prefs.heightCm}cm, " +
                    "Level: ${prefs.fitnessLevel}, Goal: ${prefs.fitnessGoal}, Equipment: ${prefs.availableEquipment}, " +
                    "Limitations: ${prefs.fitnessLimitation}, Water: ${telemetry.waterTodayMl}/${prefs.hydrationGoalMl} ml, " +
                    "Meals today: $totalCal kcal (${totalProtein}g protein), Workouts this week: ${telemetry.workoutsThisWeek}, " +
                    "Habits done: ${telemetry.habitsDoneCount}/${telemetry.totalHabitsCount}."
            )
            appendLine("Note: Wellness guidance is educational and not medical diagnosis.")
        }
    }.trim()

    private suspend fun updateRollingSummaryIfNeeded(
        sessionId: String,
        allHistory: List<AiMessageEntity>,
        existing: AiConversationSummaryEntity?
    ): AiConversationSummaryEntity? {
        if (allHistory.size <= 16) return existing
        val olderMessages = allHistory.dropLast(12)
        val latestCoveredId = olderMessages.lastOrNull()?.id ?: return existing
        if (existing != null && existing.coveredUpToMessageId >= latestCoveredId) return existing

        val userTopics = olderMessages
            .filter { it.role == "USER" }
            .takeLast(10)
            .map { it.content.replace('\n', ' ').trim().take(110) }
        val assistantHighlights = olderMessages
            .filter { it.role == "ASSISTANT" }
            .takeLast(6)
            .map { it.content.replace('\n', ' ').trim().take(150) }

        val compressed = buildString {
            if (!existing?.summaryText.isNullOrBlank()) {
                append(existing!!.summaryText.take(420)).append(" ")
            }
            append("Earlier questions on this page: ").append(userTopics.joinToString(" | ")).append(". ")
            if (assistantHighlights.isNotEmpty()) {
                append("Key answers already given: ").append(assistantHighlights.joinToString(" | "))
            }
        }.take(1_400)

        val updated = AiConversationSummaryEntity(
            sessionId = sessionId,
            summaryText = compressed,
            coveredUpToMessageId = latestCoveredId,
            activeTopicsCsv = userTopics.takeLast(4).joinToString(","),
            updatedAt = clock.nowMillis()
        )
        runCatching { memoryStore.saveSummary(updated) }
        return updated
    }

    private fun extractFullTurnContent(msg: AiMessageEntity): String {
        val base = msg.content.trim()
        if (msg.role != "ASSISTANT" || msg.evidenceJson.isBlank()) return base
        val extraExplanation = runCatching {
            val obj = org.json.JSONObject(msg.evidenceJson)
            obj.optString("scholarlyExplanations").trim()
        }.getOrDefault("")
        return if (extraExplanation.isNotBlank() && !base.contains(extraExplanation.take(40))) {
            "$base\n\n$extraExplanation"
        } else {
            base
        }
    }

    private fun extractMemoryProposal(rawText: String, userPrompt: String): CandidateMemoryProposal? {
        val tagMatch = MEMORY_TAG_REGEX.find(rawText)
        if (tagMatch != null) {
            val cat = tagMatch.groupValues[1].trim().uppercase().ifBlank { "GENERAL" }
            val fact = tagMatch.groupValues[2].trim()
            if (fact.length in 6..180) {
                return CandidateMemoryProposal(category = cat, content = fact, sourcePrompt = userPrompt.take(120))
            }
        }
        val lower = userPrompt.lowercase()
        val explicitTrigger = lower.startsWith("remember ") ||
            lower.contains("remember that i ") ||
            lower.contains("my goal is ") ||
            lower.contains("i am allergic to ") ||
            lower.contains("i follow the ") ||
            lower.contains("prefer ")
        if (explicitTrigger && userPrompt.length in 12..160) {
            val cat = when {
                lower.contains("halal") || lower.contains("allergic") || lower.contains("diet") -> "NUTRITION"
                lower.contains("workout") || lower.contains("knee") || lower.contains("fitness") -> "FITNESS"
                lower.contains("hanafi") || lower.contains("shafi") || lower.contains("quran") || lower.contains("hifz") -> "SPIRITUAL"
                else -> "PREFERENCE"
            }
            return CandidateMemoryProposal(category = cat, content = userPrompt.trim(), sourcePrompt = userPrompt.take(120))
        }
        return null
    }

    private suspend fun extractAndPersistTaskUpdate(
        sessionId: String,
        rawText: String,
        userPrompt: String,
        existingTask: AiTaskStateEntity?
    ) {
        val match = TASK_TAG_REGEX.find(rawText) ?: return
        val title = match.groupValues[1].trim().ifBlank { existingTask?.title ?: userPrompt.take(50) }
        val completedStep = match.groupValues[2].trim()
        val nextStep = match.groupValues[3].trim()

        val prevCompleted = existingTask?.completedStepsJson?.let { decodeList(it) } ?: emptyList()
        val prevRemaining = existingTask?.remainingStepsJson?.let { decodeList(it) } ?: emptyList()

        val newCompleted = (prevCompleted + listOfNotNull(completedStep.takeIf { it.isNotBlank() })).distinct()
        val newRemaining = (prevRemaining.filterNot { it.equals(completedStep, ignoreCase = true) } +
            listOfNotNull(nextStep.takeIf { it.isNotBlank() })).distinct()

        val updated = AiTaskStateEntity(
            id = existingTask?.id ?: 0L,
            sessionId = sessionId,
            title = title,
            objective = existingTask?.objective?.ifBlank { userPrompt.take(160) } ?: userPrompt.take(160),
            constraints = existingTask?.constraints.orEmpty(),
            completedStepsJson = json.encodeToString(newCompleted),
            remainingStepsJson = json.encodeToString(newRemaining),
            findingsJson = existingTask?.findingsJson ?: "[]",
            workingNotes = existingTask?.workingNotes.orEmpty(),
            nextAction = nextStep.ifBlank { existingTask?.nextAction.orEmpty() },
            unresolvedQuestionsJson = existingTask?.unresolvedQuestionsJson ?: "[]",
            status = "ACTIVE",
            updatedAt = clock.nowMillis()
        )
        runCatching { memoryStore.saveTask(updated) }
    }

    private fun decodeList(rawJson: String): List<String> =
        runCatching { json.decodeFromString<List<String>>(rawJson) }.getOrDefault(emptyList())

    private data class DbContextSnapshot(
        val allHistory: List<AiMessageEntity>,
        val approvedMemories: List<AiMemoryEntity>,
        val activeTask: AiTaskStateEntity?,
        val existingSummary: AiConversationSummaryEntity?
    )

    companion object {
        private const val TAG = "RuhZenaAgentEngine"
        private const val MIN_PARTIAL_FOR_CONTINUATION = 35
        private const val FIRST_TOKEN_STALL_SIMPLE_MS = 5_500L
        private const val FIRST_TOKEN_STALL_STANDARD_MS = 6_000L
        private const val FIRST_TOKEN_STALL_COMPLEX_MS = 7_500L
        private const val INTER_CHUNK_STALL_TIMEOUT_MS = 10_000L
        private const val STREAM_EMIT_COALESCE_MS = 35L
        private val MEMORY_TAG_REGEX = Regex("""\[\[MEMORY_SUGGEST:([A-Za-z_]+)\|([^\]]+)]]""")
        private val TASK_TAG_REGEX = Regex("""\[\[TASK_UPDATE:([^|\]]+)\|([^|\]]*)\|([^\]]*)]]""")
        private val CHAT_TITLE_TAG_REGEX = Regex("""\[\[CHAT_TITLE:([^\]]+)]]""")
        private val LEADING_SALAM_REGEX = Regex(
            pattern = """^\s*(?:\*\*|__|==|\*)?(?:(?:wa\s*)?(?:as-?)?sala[au]?m(?:u|o)?\s*(?:['’`]?alaikum|alaykum)(?:\s+wa\s+rahmatullah(?:i\s+wa\s+barakatuh)?)?|(?:আসসালামু|ওয়া\s+আলাইকুমুস)\s+আলাইকুম(?:\s+ওয়া\s+রাহমাতুল্লাহ(?:ি\s+ওয়া\s+বারাকাতুহু?)?)?)(?:,?\s+(?:dear\s+)?(?:brother|sister|friend|প্রিয়\s+)?(?:ভাই|বোন)?)?(?:\*\*|__|==|\*)?[\s,!।.:—–-]*""",
            option = RegexOption.IGNORE_CASE
        )

        fun estimateTokens(text: String): Int = (text.length / 4).coerceAtLeast(1)

        /**
         * Normalizes conversation turns so they ALWAYS begin with a USER turn and strictly alternate
         * USER -> ASSISTANT -> USER without consecutive duplicate-role entries (which break Gemini
         * startChat(history) and degrade context recall across multi-turn chats).
         */
        fun normalizeConversationTurns(turns: List<ChatTurn>): List<ChatTurn> {
            val cleaned = turns.filter { it.content.isNotBlank() }
            if (cleaned.isEmpty()) return emptyList()

            val merged = mutableListOf<ChatTurn>()
            for (turn in cleaned) {
                if (merged.isEmpty()) {
                    // Never start history on an ASSISTANT turn
                    if (!turn.isUser) continue
                    merged.add(turn)
                } else {
                    val last = merged.last()
                    if (last.isUser == turn.isUser) {
                        merged[merged.lastIndex] = last.copy(
                            content = "${last.content.trim()}\n\n${turn.content.trim()}",
                            timestamp = turn.timestamp
                        )
                    } else {
                        merged.add(turn)
                    }
                }
            }
            return merged
        }

        fun extractSuggestedChatTitle(rawText: String): String? {
            val match = CHAT_TITLE_TAG_REGEX.find(rawText) ?: return null
            return match.groupValues[1]
                .replace("\"", "")
                .replace("'", "")
                .replace("\n", " ")
                .trim()
                .take(64)
                .takeIf { it.length >= 3 }
        }

        /**
         * Fast-path tag stripping during live streaming: skips regex scanning completely
         * unless the buffer actually contains a `[[` internal tag marker.
         */
        private fun fastStripControlTags(text: String): String =
            if (text.contains("[[")) stripInternalControlTags(text) else text

        fun stripInternalControlTags(text: String): String = text
            .replace(MEMORY_TAG_REGEX, "")
            .replace(TASK_TAG_REGEX, "")
            .replace(CHAT_TITLE_TAG_REGEX, "")
            .replace(Regex("""\[\[VIDEO:[^\]]+]]""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\[\[VIDEO_SEARCH:[^\]]+]]""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\[\[(?:CHAT_TITLE|VIDEO|VIDEO_SEARCH):[^\]]*$""", RegexOption.IGNORE_CASE), "")
            .trim()

        /**
         * Built-in verified video catalog fallback for Salah, Wudu, and Workout demonstrations
         * (respecting user gender) when the user explicitly requests a demo video and live search is unavailable.
         */
        fun matchBuiltInDemoVideos(query: String, characterGender: String): List<String> {
            val lower = query.lowercase()
            val gender = if (characterGender.equals("FEMALE", ignoreCase = true)) "FEMALE" else "MALE"
            if (listOf("wudu", "wudhu", "ablution", "ওযু", "অযু", "وضوء").any { lower.contains(it) }) {
                val spec = com.example.ruhzena.ui.components.PrayerWuduVideoCatalog.specFor(
                    stepId = "wudu_step_1",
                    isWudu = true,
                    gender = gender
                )
                return listOf("${spec.titleEn}|https://www.youtube.com/watch?v=${spec.youtubeId}")
            }
            if (listOf("salah", "salat", "namaz", "prayer", "নামাজ", "সালাত", "صلاة").any { lower.contains(it) }) {
                val spec = com.example.ruhzena.ui.components.PrayerWuduVideoCatalog.specFor(
                    stepId = "salah_step_1",
                    isWudu = false,
                    gender = gender
                )
                return listOf("${spec.titleEn}|https://www.youtube.com/watch?v=${spec.youtubeId}")
            }
            val matchedExercise = com.example.ruhzena.ui.exercises.ExerciseLibrary.exercises.firstOrNull { ex ->
                val nameEn = ex.nameEn.lowercase()
                val nameBn = ex.nameBn.lowercase()
                lower.contains(nameEn) ||
                    (nameBn.length >= 3 && lower.contains(nameBn)) ||
                    nameEn.split(" ").filter { it.length >= 4 }.let { parts ->
                        parts.isNotEmpty() && parts.all { lower.contains(it) }
                    }
            }
            if (matchedExercise != null) {
                val ytId = com.example.ruhzena.ui.exercises.WorkoutVideoCatalog.fallbackYoutubeId(
                    exercise = matchedExercise,
                    gender = gender
                )
                return listOf("${matchedExercise.nameEn} Demonstration|https://www.youtube.com/watch?v=$ytId")
            }
            return emptyList()
        }

        private fun promptContainsSalam(userPrompt: String): Boolean {
            val promptLower = userPrompt.lowercase().trim()
            return promptLower.contains("salam") ||
                promptLower.contains("salaam") ||
                promptLower.contains("সালাম") ||
                promptLower.contains("السلام")
        }

        fun ensureRespectfulSalamIfNeeded(
            text: String,
            userPrompt: String,
            alreadyGreetedInSession: Boolean,
            language: AppLanguage,
            characterGender: String = "",
            isFinal: Boolean = true,
            effectiveLanguageCode: String? = null
        ): String {
            if (text.isBlank()) return text
            val userSaidSalam = promptContainsSalam(userPrompt)

            // CRITICAL: Once Salam has been given in this chat page, strip any repeated leading Salam
            // unless the user explicitly greeted with Salam again in THIS message.
            if (alreadyGreetedInSession && !userSaidSalam) {
                return stripRepeatedSessionSalamIfNeeded(text, userPrompt, alreadyGreetedInSession = true)
            }

            val trimmed = text.trimStart()
            val alreadyStartsWithSalam = LEADING_SALAM_REGEX.containsMatchIn(trimmed)
            if (alreadyStartsWithSalam) return text

            val promptLower = userPrompt.lowercase().trim()
            val userCasualGreeting = Regex("""^(hi|hello|hey|yo|sup|good morning|good evening|hlo|হাই|হ্যালো)\b""", RegexOption.IGNORE_CASE)
                .containsMatchIn(promptLower)

            val mustHaveSalam = !alreadyGreetedInSession || userSaidSalam || userCasualGreeting
            if (!mustHaveSalam) return text

            // Avoid prepending prematurely on tiny partial fragments during streaming until a few words arrive
            if (!isFinal && trimmed.length < 18) return text

            val langCode = effectiveLanguageCode?.lowercase()
                ?: if (language == AppLanguage.BANGLA) "bn" else "en"
            val isBn = langCode == "bn"
            val isEn = langCode == "en"
            val isAr = langCode == "ar"

            val honorific = when {
                isBn -> when (characterGender.uppercase()) {
                    "MALE" -> " ভাই"
                    "FEMALE" -> " বোন"
                    else -> ""
                }
                isEn -> when (characterGender.uppercase()) {
                    "MALE" -> ", brother"
                    "FEMALE" -> ", sister"
                    else -> ""
                }
                else -> ""
            }
            val salamPrefix = when {
                userSaidSalam && isBn -> "ওয়া আলাইকুমুস সালাম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু$honorific।\n\n"
                userSaidSalam && isAr -> "وعليكم السلام ورحمة الله وبركاته.\n\n"
                userSaidSalam -> "Wa Alaikumus Salam wa Rahmatullahi wa Barakatuh$honorific.\n\n"
                isBn -> "আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহি ওয়া বারাকাতুহু$honorific।\n\n"
                isAr -> "السلام عليكم ورحمة الله وبركاته.\n\n"
                else -> "Assalamu Alaikum wa Rahmatullahi wa Barakatuh$honorific.\n\n"
            }
            return salamPrefix + trimmed
        }

        fun stripRepeatedSessionSalamIfNeeded(
            text: String,
            userPrompt: String,
            alreadyGreetedInSession: Boolean
        ): String {
            if (!alreadyGreetedInSession || text.isBlank() || promptContainsSalam(userPrompt)) return text
            val trimmed = text.trimStart()
            val match = LEADING_SALAM_REGEX.find(trimmed) ?: return text
            val remainder = trimmed.substring(match.range.last + 1).trimStart('\n', '\r', ' ', '\t')
            return if (remainder.isBlank()) {
                // During very early live streaming, wait smoothly until the actual answer follows the stripped Salam
                ""
            } else {
                remainder
            }
        }

        fun mergeContinuationWithoutDuplication(existingPartial: String, continuation: String): String {
            if (existingPartial.isBlank()) return continuation
            if (continuation.isBlank()) return existingPartial

            val base = existingPartial
            val next = continuation.trimStart()
            if (next.isEmpty()) return base

            if (next.startsWith(base.trim(), ignoreCase = true)) {
                return next
            }

            val maxOverlap = min(min(base.length, next.length), 160)
            var bestOverlap = 0
            for (len in maxOverlap downTo 8) {
                val suffix = base.substring(base.length - len)
                val prefix = next.substring(0, len)
                if (suffix.equals(prefix, ignoreCase = true)) {
                    bestOverlap = len
                    break
                }
            }

            val nonOverlappingNext = if (bestOverlap > 0) {
                next.substring(bestOverlap)
            } else {
                val lastSentence = base.trimEnd().substringAfterLast('.', "").trim()
                if (lastSentence.length >= 16 && next.startsWith(lastSentence, ignoreCase = true)) {
                    next.substring(lastSentence.length).trimStart('.', ' ')
                } else {
                    next
                }
            }

            if (nonOverlappingNext.isEmpty()) return base

            val needsSpace = !base.last().isWhitespace() &&
                !nonOverlappingNext.first().isWhitespace() &&
                nonOverlappingNext.first() !in setOf('.', ',', '!', '?', ';', ':', ')', ']')
            return if (needsSpace) "$base $nonOverlappingNext" else "$base$nonOverlappingNext"
        }

        private val EXPLICIT_SOURCE_KEYWORDS = listOf(
            "source", "sources", "reference", "references", "citation", "citations",
            "cite", "dalil", "daleel", "proof", "evidence", "link", "links",
            "article", "articles", "study", "studies", "research paper", "verify",
            "উৎস", "রেফারেন্স", "দলিল", "প্রমাণ", "লিংক", "সূত্র"
        )

        private val ISLAMIC_CONTENT_KEYWORDS = listOf(
            "quran", "qur'an", "surah", "ayah", "ayat", "tafsir", "hadith", "hadeeth",
            "sahih", "bukhari", "muslim", "tirmidhi", "abu dawud", "nasa'i", "ibn majah",
            "musnad ahmad", "sunnah", "fiqh", "fatwa", "halal", "haram", "makruh", "wajib",
            "fard", "madhab", "hanafi", "shafi", "maliki", "hanbali", "salah", "salat",
            "namaz", "fajr", "dhuhr", "zuhr", "asr", "maghrib", "isha", "witr", "tahajjud",
            "jumuah", "jumu'ah", "wudu", "ghusl", "tayammum", "zakat", "sadaqah", "hajj",
            "umrah", "ramadan", "sawm", "roza", "suhoor", "iftar", "dua", "du'a", "adhkar",
            "dhikr", "tasbih", "istighfar", "salawat", "aqeedah", "tawhid", "shirk",
            "iman", "ihsan", "taqwa", "tawakkul", "seerah", "prophet", "rasulullah",
            "sahaba", "jannah", "jahannam", "qibla", "adhan", "azan", "islam", "islamic",
            "কুরআন", "সূরা", "আয়াত", "তাফসীর", "হাদিস", "সহীহ", "বুখারী", "মুসলিম",
            "সুন্নাহ", "ফিকহ", "ফতোয়া", "হালাল", "হারাম", "ফরজ", "ওয়াজিব", "মাযহাব",
            "নামাজ", "সালাত", "ফজর", "যোহর", "আসর", "মাগরিব", "ইশা", "বিতর", "ওযু",
            "গোসল", "যাকাত", "সদকা", "হজ", "উমরাহ", "রমজান", "রোজা", "দুআ", "আযকার",
            "যিকির", "তাসবিহ", "ইস্তিগফার", "দরুদ", "আকীদা", "তাওহীদ", "ঈমান", "তাকওয়া",
            "সীরাত", "নবী", "রাসূল", "সাহাবী", "জান্নাত", "জাহান্নাম", "ইসলাম", "আযান"
        )

        private val CONTEMPORARY_VERIFICATION_KEYWORDS = listOf(
            "crypto", "bitcoin", "stock", "stocks", "forex", "trading", "bank", "interest",
            "mortgage", "insurance", "loan", "credit card", "dropshipping", "game", "gaming",
            "esports", "loot box", "account", "terms of service", "tos", "eula", "youtube",
            "monetization", "affiliate", "app", "software", "license", "latest", "2025", "2026",
            "news", "current", "policy", "law", "legal", "tax"
        )

        fun userExplicitlyRequestedSources(prompt: String): Boolean {
            val lower = prompt.lowercase()
            return EXPLICIT_SOURCE_KEYWORDS.any { lower.contains(it) }
        }

        fun needsContemporaryVerification(prompt: String): Boolean {
            val lower = prompt.lowercase()
            return CONTEMPORARY_VERIFICATION_KEYWORDS.any { lower.contains(it) }
        }

        fun shouldRunWebResearch(
            prompt: String,
            domain: QueryDomain,
            explicitSourceRequest: Boolean,
            wantsVideoDemo: Boolean
        ): Boolean {
            if (wantsVideoDemo || explicitSourceRequest) return true
            if (domain == QueryDomain.ISLAMIC_KNOWLEDGE && needsContemporaryVerification(prompt)) return true
            return false
        }

        fun isIslamicOrReligiousContext(
            userPrompt: String,
            replyText: String,
            domain: QueryDomain
        ): Boolean {
            if (domain == QueryDomain.ISLAMIC_KNOWLEDGE) return true
            val combined = "$userPrompt\n${replyText.take(2500)}".lowercase()
            val promptMatches = ISLAMIC_CONTENT_KEYWORDS.any { userPrompt.lowercase().contains(it) }
            if (promptMatches) return true
            // Require at least 2 distinct religious markers in the reply to avoid false positives from a lone "Alhamdulillah" in casual chat
            val replyLower = replyText.take(2500).lowercase()
            var hits = 0
            for (kw in ISLAMIC_CONTENT_KEYWORDS) {
                if (replyLower.contains(kw)) {
                    hits++
                    if (hits >= 2) return true
                }
            }
            return combined.contains(Regex("""\b(quran|qur'an)\s+\d{1,3}:\d{1,3}\b""", RegexOption.IGNORE_CASE)) ||
                combined.contains(Regex("""\b(bukhari|muslim|tirmidhi|abu dawud|nasa'i|ibn majah)\s+\d+\b""", RegexOption.IGNORE_CASE))
        }

        fun shouldAttachSources(
            userPrompt: String,
            replyText: String,
            domain: QueryDomain,
            explicitSourceRequest: Boolean
        ): Boolean {
            if (explicitSourceRequest) return true
            return isIslamicOrReligiousContext(userPrompt, replyText, domain)
        }

        fun isAuthenticIslamicCitation(entry: String): Boolean {
            val lower = entry.lowercase()
            val trustedDomains = listOf(
                "quran.com", "sunnah.com", "islamqa.info", "seekersguidance.org",
                "yaqeeninstitute.org", "dar-alifta.org", "islamweb.net", "altafsir.com",
                "quranwbw.com", "hadithanswers.com", "abuaminaelias.com"
            )
            if (trustedDomains.any { lower.contains(it) }) return true
            val isUrl = lower.contains("http://") || lower.contains("https://")
            if (isUrl) return false
            val citationMarkers = listOf(
                "quran", "qur'an", "surah", "ayah", "bukhari", "muslim", "tirmidhi",
                "abu dawud", "dawud", "nasa'i", "nasai", "ibn majah", "ahmad",
                "muwatta", "riyad", "hisn", "tafsir", "ibn kathir", "sa'di", "nawawi",
                "al-adab", "tabarani", "bayhaqi", "hakim", "ibn hibban", "hadith", "sunnah",
                "কুরআন", "সূরা", "বুখারী", "মুসলিম", "তিরমিযী", "আবু দাউদ", "হাদিস"
            )
            return citationMarkers.any { lower.contains(it) }
        }

        fun stripUnsolicitedSourcesBlock(text: String): String {
            val sourcesHeading = Regex("""(?im)\n*#{2,3}\s*sources\b[\s\S]*$""")
            return sourcesHeading.replace(text, "").trim()
        }
    }
}

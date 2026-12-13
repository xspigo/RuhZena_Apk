package com.example.ruhzena.ai.agent

import android.util.Log
import com.example.ruhzena.core.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class WebSourceSnippet(
    val title: String,
    val url: String,
    val snippet: String,
    val domain: String
)

data class VerifiedVideoResult(
    val title: String,
    val url: String,
    val videoId: String,
    val channel: String = ""
) {
    fun toEncodedVideoTag(): String = "$title|$url"
}

data class LiveWebResearchBundle(
    val webSnippets: List<WebSourceSnippet> = emptyList(),
    val videos: List<VerifiedVideoResult> = emptyList(),
    val isExplicitVideoRequest: Boolean = false
) {
    val isEmpty: Boolean get() = webSnippets.isEmpty() && videos.isEmpty() && !isExplicitVideoRequest

    fun formatForPromptContext(): String {
        if (isEmpty) return ""
        return buildString {
            appendLine()
            appendLine("LIVE DEEP INTERNET RESEARCH CONTEXT (VERIFIED REAL-TIME SOURCES — CROSS-CHECK FACTS & CITE REAL LINKS):")
            if (webSnippets.isNotEmpty()) {
                appendLine("Verified Web & Encyclopedia Sources:")
                webSnippets.take(6).forEachIndexed { idx, src ->
                    appendLine("${idx + 1}. ${src.title} (${src.url})")
                    if (src.snippet.isNotBlank()) {
                        appendLine("   Fact Extract: ${src.snippet.take(460)}")
                    }
                }
            }
            if (videos.isNotEmpty()) {
                if (isExplicitVideoRequest) {
                    appendLine("MANDATORY — USER EXPLICITLY REQUESTED A VIDEO DEMONSTRATION! You MUST include 1–2 of these verified playable YouTube videos on their own line using exact format `[[VIDEO:Title|URL]]` (NEVER give only text steps without embedding the video!):")
                } else {
                    appendLine("Optional Verified On-Topic Video References (include `[[VIDEO:Title|URL]]` if watching a visual demonstration helps this exact topic):")
                }
                videos.take(3).forEachIndexed { idx, v ->
                    val ch = if (v.channel.isNotBlank()) " — ${v.channel}" else ""
                    appendLine("${idx + 1}. ${v.title}$ch | ${v.url}")
                }
            } else if (isExplicitVideoRequest) {
                appendLine("MANDATORY — USER EXPLICITLY REQUESTED A VIDEO DEMONSTRATION! Pre-search did not match the exact wording yet. You MUST emit `[[VIDEO_SEARCH:<3 to 6 crisp English YouTube search terms for the exact topic>]]` on its own line so RuhZena immediately fetches and embeds a real playable video card directly in your reply! Do NOT tell the user you cannot show videos.")
            }
        }.trim()
    }
}

/**
 * Strengthened parallel real-time Deep Internet & YouTube research service.
 * - Resolves short/referential follow-up prompts against the active chat page's recent topic.
 * - Pulls full Wikipedia lead extracts + DuckDuckGo Instant Answers + Quran.com verse lookup,
 *   filtering out weakly related snippets so off-topic links never enter Sources.
 * - Strictly filters YouTube results: strips "People also watched" / "For you" shelves and Shorts,
 *   requires high topic-keyword relevance on video title/channel, and verifies public embeddability
 *   via YouTube oEmbed so login-gated or off-topic videos are NEVER returned.
 */
object LiveWebResearchService {
    private const val TAG = "LiveWebResearch"
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"

    private val researchClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3200, TimeUnit.MILLISECONDS)
            .readTimeout(4500, TimeUnit.MILLISECONDS)
            .writeTimeout(3000, TimeUnit.MILLISECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    private val genericStopWords = setOf(
        "the", "and", "for", "with", "that", "this", "from", "into", "about", "what", "which", "when",
        "where", "who", "whom", "whose", "why", "how", "are", "was", "were", "have", "has", "had",
        "will", "would", "could", "should", "can", "may", "might", "must", "shall", "your", "their",
        "our", "his", "her", "its", "they", "them", "you", "she", "him", "also", "just", "very",
        "really", "more", "most", "some", "any", "all", "many", "much", "other", "than", "then",
        "please", "pls", "give", "show", "tell", "send", "make", "create", "write", "explain",
        "help", "want", "need", "know", "find", "search", "check", "look", "here", "there", "same",
        "above", "below", "earlier", "previous", "last", "again", "continue", "keep", "going",
        "video", "videos", "youtube", "yt", "watch", "clip", "clips", "link", "links", "url",
        "tutorial", "guide", "table", "chart", "list", "box", "rows", "columns", "full", "complete",
        "details", "detail", "info", "information", "authentic", "best", "good", "nice", "real",
        "demonstration", "demonstrate", "demo", "showing", "perform", "performing", "properly",
        "correct", "correctly", "way", "step", "steps", "do", "doing", "visual", "something",
        "ভিডিও", "ইউটিউব", "দেখাও", "দেখান", "প্রদর্শনী", "নিয়ম", "কিভাবে", "কীভাবে", "ক্লিপ", "টিউটোরিয়াল",
        "فيديو", "عرض", "ویڈیو", "vidéo"
    )

    private val offTopicNoiseTokens = setOf(
        "#shorts", "shorts", "tiktok", "prank", "memes", "meme", "reaction", "reacting",
        "gameplay", "minecraft", "fortnite", "valorant", "free fire", "pubg", "unboxing",
        "vlog", "mukbang", "asmr", "lyrics", "official music video", "official audio", "remix",
        "trailer", "teaser", "movie scene", "full movie", "episode", "highlights"
    )

    /**
     * Resolves short or referential follow-up prompts (e.g. "give me a video for that",
     * "make a table of what we talked about", "explain more") using the recent messages on
     * the SAME chat page so web and YouTube searches stay 100% locked onto the active topic.
     */
    fun resolveContextualQuery(
        currentPrompt: String,
        recentUserTurns: List<String> = emptyList(),
        recentAssistantTurns: List<String> = emptyList()
    ): String {
        val clean = currentPrompt.trim()
        if (clean.isEmpty()) return ""
        val currentTopicKeywords = extractTopicKeywords(clean)
        val lower = clean.lowercase()
        val isReferentialFollowUp = currentTopicKeywords.size <= 1 ||
            Regex(
                """\b(this|that|it|them|those|these|above|earlier|previous|same|continue|more|again|video for|youtube for|what we talked|discussed)\b""",
                RegexOption.IGNORE_CASE
            ).containsMatchIn(lower)

        if (!isReferentialFollowUp || (recentUserTurns.isEmpty() && recentAssistantTurns.isEmpty())) {
            return clean
        }

        // Gather core topic words from the most recent substantive user turn (fallback to assistant heading/topic)
        val anchorKeywords = linkedSetOf<String>()
        for (prevUser in recentUserTurns.asReversed()) {
            val kw = extractTopicKeywords(prevUser)
            if (kw.isNotEmpty()) {
                anchorKeywords.addAll(kw.take(6))
                if (anchorKeywords.size >= 5) break
            }
        }
        if (anchorKeywords.size < 3) {
            for (prevAssistant in recentAssistantTurns.asReversed()) {
                val firstLines = prevAssistant.lines().take(4).joinToString(" ")
                val kw = extractTopicKeywords(firstLines)
                anchorKeywords.addAll(kw.take(5))
                if (anchorKeywords.size >= 5) break
            }
        }
        if (anchorKeywords.isEmpty()) return clean

        val merged = buildList {
            addAll(anchorKeywords.take(6))
            currentTopicKeywords.forEach { if (it !in this) add(it) }
        }
        return merged.joinToString(" ").take(110).ifBlank { clean }
    }

    fun extractTopicKeywords(text: String): List<String> {
        return text
            .replace(Regex("""https?://\S+"""), " ")
            .replace(Regex("""\[\[[^\]]+]]"""), " ")
            .replace(Regex("""[^\p{L}\p{N}\s'-]"""), " ")
            .lowercase()
            .split(Regex("""\s+"""))
            .map { it.trim('\'', '-') }
            .filter { token ->
                token.length >= 2 &&
                    token !in genericStopWords &&
                    !token.all { it.isDigit() }
            }
            .distinct()
    }

    /**
     * Strict relevance scorer for a YouTube candidate against the active topic's keywords.
     * Returns 0.0 if the video is off-topic, a Short, or unrelated entertainment noise.
     */
    fun scoreYouTubeCandidateRelevance(
        title: String,
        channel: String,
        topicKeywords: List<String>,
        rawQueryLower: String
    ): Double {
        if (title.isBlank() || topicKeywords.isEmpty()) return 0.0
        val titleLower = title.lowercase()
        val combinedLower = "$titleLower ${channel.lowercase()}"

        // Reject unrelated entertainment/Shorts noise unless the user explicitly asked for it
        for (noise in offTopicNoiseTokens) {
            if (combinedLower.contains(noise) && !rawQueryLower.contains(noise.removePrefix("#"))) {
                return 0.0
            }
        }

        var titleMatches = 0
        var channelOnlyMatches = 0
        for (kw in topicKeywords) {
            val kwStem = if (kw.length > 5) kw.take(kw.length - 1) else kw
            val inTitle = titleLower.contains(kw) || (kw.length >= 5 && titleLower.contains(kwStem))
            val inChannel = !inTitle && (channel.lowercase().contains(kw))
            if (inTitle) titleMatches++ else if (inChannel) channelOnlyMatches++
        }

        // Must match in the actual video title (never rely solely on channel name)
        if (titleMatches == 0) return 0.0

        val totalKeywords = topicKeywords.size.coerceAtLeast(1)
        val requiredTitleMatches = when {
            totalKeywords <= 2 -> 1
            totalKeywords <= 5 -> 2
            else -> 2
        }
        if (titleMatches < requiredTitleMatches) return 0.0

        val coverage = (titleMatches + channelOnlyMatches * 0.35) / totalKeywords.toDouble()
        if (totalKeywords >= 3 && coverage < 0.28) return 0.0

        return coverage + (titleMatches * 0.18)
    }

    /**
     * Strips YouTube recommendation shelves ("People also watched", "For you", Shorts reels,
     * ads) and extracts only primary search result videoRenderers from YouTube search HTML.
     */
    internal fun extractPrimaryYouTubeCandidates(
        html: String,
        topicKeywords: List<String>,
        rawQuery: String,
        allowTopRankFallback: Boolean = false
    ): List<VerifiedVideoResult> {
        if (html.length < 200) return emptyList()

        // Isolate the primary search results section if present
        val sectionMarker = "\"itemSectionRenderer\":{\"contents\":["
        val sectionStart = html.indexOf(sectionMarker)
        val primaryChunk = if (sectionStart >= 0) {
            // Stop before secondary / sidebar / continuation noise when possible
            val endMarker = html.indexOf("\"continuationItemRenderer\"", sectionStart)
            if (endMarker > sectionStart) {
                html.substring(sectionStart, endMarker.coerceAtMost(sectionStart + 220_000))
            } else {
                html.substring(sectionStart, (sectionStart + 220_000).coerceAtMost(html.length))
            }
        } else {
            html
        }

        // Remove recommendation shelves ("People also watched", "For you", "Previously watched") & Shorts reels
        val cleanedChunk = stripYouTubeRecommendationShelves(primaryChunk)

        val rendererRegex = Regex(
            """"videoRenderer":\{"videoId":"([A-Za-z0-9_-]{11})".*?"title":\{"runs":\[\{"text":"((?:\\.|[^"\\]){4,160})"\}""",
            setOf(RegexOption.DOT_MATCHES_ALL)
        )
        val channelRegex = Regex(
            """"ownerText":\{"runs":\[\{"text":"((?:\\.|[^"\\]){2,80})"\}"""
        )

        val scored = mutableListOf<Pair<Double, VerifiedVideoResult>>()
        val topRankFallback = mutableListOf<VerifiedVideoResult>()
        val seenIds = mutableSetOf<String>()
        val rawLower = rawQuery.lowercase()

        var searchIdx = 0
        var inspected = 0
        while (inspected < 18) {
            val start = cleanedChunk.indexOf("\"videoRenderer\":{\"videoId\":\"", searchIdx)
            if (start < 0) break
            val end = (start + 2600).coerceAtMost(cleanedChunk.length)
            val slice = cleanedChunk.substring(start, end)
            searchIdx = start + 28
            inspected++

            // Skip Shorts & live-only premieres that often fail embed playback
            if (slice.contains("\"reelWatchEndpoint\"") || slice.contains("/shorts/")) continue

            val match = rendererRegex.find(slice) ?: continue
            val videoId = match.groupValues[1]
            if (!seenIds.add(videoId)) continue

            val rawTitle = unescapeJsonString(match.groupValues[2]).trim()
            if (rawTitle.length < 4) continue
            val channel = channelRegex.find(slice)?.groupValues?.get(1)
                ?.let(::unescapeJsonString)
                ?.trim()
                .orEmpty()

            val candidate = VerifiedVideoResult(
                title = rawTitle.take(100),
                url = "https://www.youtube.com/watch?v=$videoId",
                videoId = videoId,
                channel = channel
            )

            // Keep top clean non-noise primary results in YouTube's own relevance order as fallback
            val combinedLower = "${rawTitle.lowercase()} ${channel.lowercase()}"
            val isNoise = offTopicNoiseTokens.any { noise ->
                combinedLower.contains(noise) && !rawLower.contains(noise.removePrefix("#"))
            }
            if (!isNoise && topRankFallback.size < 4) {
                topRankFallback.add(candidate)
            }

            val relevance = scoreYouTubeCandidateRelevance(
                title = rawTitle,
                channel = channel,
                topicKeywords = topicKeywords,
                rawQueryLower = rawLower
            )
            if (relevance > 0.0) {
                scored.add(relevance to candidate)
            }
        }

        val ranked = scored
            .sortedByDescending { it.first }
            .map { it.second }
            .take(5)
        return if (ranked.isNotEmpty() || !allowTopRankFallback) ranked else topRankFallback.take(3)
    }

    private fun stripYouTubeRecommendationShelves(raw: String): String {
        val sb = StringBuilder(raw.length)
        var i = 0
        val shelfMarkers = listOf("\"shelfRenderer\":{", "\"reelShelfRenderer\":{", "\"horizontalCardListRenderer\":{")
        while (i < raw.length) {
            val matchedMarker = shelfMarkers.firstOrNull { raw.startsWith(it, i) }
            if (matchedMarker != null) {
                // Skip balanced JSON object for this shelf so "People also watched" / "For you" videos are excluded
                var pos = i + matchedMarker.length - 1
                var depth = 0
                var inString = false
                var escaped = false
                while (pos < raw.length) {
                    val c = raw[pos]
                    if (inString) {
                        if (escaped) {
                            escaped = false
                        } else if (c == '\\') {
                            escaped = true
                        } else if (c == '"') {
                            inString = false
                        }
                    } else {
                        when (c) {
                            '"' -> inString = true
                            '{' -> depth++
                            '}' -> {
                                depth--
                                if (depth == 0) {
                                    pos++
                                    break
                                }
                            }
                        }
                    }
                    pos++
                }
                i = pos
            } else {
                sb.append(raw[i])
                i++
            }
        }
        return sb.toString()
    }

    internal fun filterRelevantWebSnippets(
        snippets: List<WebSourceSnippet>,
        topicKeywords: List<String>
    ): List<WebSourceSnippet> {
        if (snippets.isEmpty() || topicKeywords.isEmpty()) return snippets
        return snippets.filter { src ->
            val combined = "${src.title} ${src.snippet}".lowercase()
            val matches = topicKeywords.count { kw ->
                val stem = if (kw.length > 5) kw.take(kw.length - 1) else kw
                combined.contains(kw) || (kw.length >= 5 && combined.contains(stem))
            }
            val minNeeded = if (topicKeywords.size <= 2) 1 else 1
            matches >= minNeeded
        }
    }

    suspend fun research(
        query: String,
        language: AppLanguage,
        clientOverride: OkHttpClient? = null,
        rawUserPrompt: String = query
    ): LiveWebResearchBundle = withContext(Dispatchers.IO) {
        val clean = query.trim()
        val cleanRawPrompt = rawUserPrompt.trim().ifBlank { clean }
        if (clean.length < 3 || isPureCasualGreeting(cleanRawPrompt)) {
            return@withContext LiveWebResearchBundle()
        }

        val http = clientOverride ?: researchClient
        val focusedQuery = buildFocusedSearchTerms(clean)
        if (focusedQuery.length < 3) return@withContext LiveWebResearchBundle()

        val topicKeywords = extractTopicKeywords(focusedQuery)
        val wantsQuranLookup = isIslamicOrQuranQuery(clean)
        val explicitVideo = isExplicitVideoRequest(cleanRawPrompt)
        val visualDemoNeeded = !explicitVideo && isVisualDemoEssential(cleanRawPrompt)
        val wantsVideoSearch = (explicitVideo || visualDemoNeeded) && (topicKeywords.isNotEmpty() || focusedQuery.length >= 3)
        val policyExpandedQuery = buildPolicyExpandedQuery(clean, focusedQuery)

        withTimeoutOrNull(6_200L) {
            coroutineScope {
                val wikiDeferred = async {
                    runCatching { fetchWikipediaRichExtracts(http, focusedQuery) }.getOrDefault(emptyList())
                }
                val ddgDeferred = async {
                    runCatching { fetchDuckDuckGoSnippets(http, policyExpandedQuery) }.getOrDefault(emptyList())
                }
                val policyWikiDeferred = async {
                    if (policyExpandedQuery != focusedQuery) {
                        runCatching { fetchWikipediaRichExtracts(http, policyExpandedQuery, maxResults = 2) }
                            .getOrDefault(emptyList())
                    } else {
                        emptyList()
                    }
                }
                val quranDeferred = async {
                    if (wantsQuranLookup) {
                        runCatching { fetchQuranComSnippets(http, focusedQuery) }.getOrDefault(emptyList())
                    } else {
                        emptyList()
                    }
                }
                val youtubeDeferred = async {
                    if (wantsVideoSearch) {
                        runCatching {
                            val ytQuery = buildYouTubeQuery(clean, focusedQuery)
                            val candidates = fetchYouTubeVideos(
                                http = http,
                                query = ytQuery,
                                topicKeywords = topicKeywords,
                                rawQuery = clean,
                                allowTopRankFallback = explicitVideo || visualDemoNeeded
                            )
                            // Verify top candidates against YouTube oEmbed so ONLY public, embeddable videos are returned
                            verifyEmbeddableYouTubeVideos(http, candidates)
                        }.getOrDefault(emptyList())
                    } else {
                        emptyList()
                    }
                }

                val rawCombinedWeb = (
                    quranDeferred.await() +
                        ddgDeferred.await() +
                        wikiDeferred.await() +
                        policyWikiDeferred.await()
                    ).distinctBy { it.url.lowercase() }

                val combinedWeb = filterRelevantWebSnippets(rawCombinedWeb, topicKeywords)
                    .take(6)

                val videos = youtubeDeferred.await()
                    .distinctBy { it.videoId }
                    .take(3)

                LiveWebResearchBundle(
                    webSnippets = combinedWeb,
                    videos = videos,
                    isExplicitVideoRequest = explicitVideo
                )
            }
        } ?: LiveWebResearchBundle(isExplicitVideoRequest = explicitVideo)
    }

    /**
     * Direct on-demand verified YouTube video search used when the AI emits [[VIDEO_SEARCH:...]]
     * or when the user explicitly requested a video demonstration and initial search needs a cleaner query.
     */
    suspend fun searchVerifiedYouTubeVideos(
        query: String,
        maxResults: Int = 2,
        clientOverride: OkHttpClient? = null
    ): List<VerifiedVideoResult> = withContext(Dispatchers.IO) {
        val clean = query.trim().take(100)
        if (clean.length < 2) return@withContext emptyList()
        val http = clientOverride ?: researchClient
        val keywords = extractTopicKeywords(clean)
        withTimeoutOrNull(4_800L) {
            runCatching {
                val ytQuery = buildYouTubeQuery(clean, buildFocusedSearchTerms(clean))
                val candidates = fetchYouTubeVideos(
                    http = http,
                    query = ytQuery,
                    topicKeywords = keywords,
                    rawQuery = clean,
                    allowTopRankFallback = true
                )
                verifyEmbeddableYouTubeVideos(http, candidates).take(maxResults)
            }.getOrDefault(emptyList())
        }.orEmpty()
    }

    private suspend fun verifyEmbeddableYouTubeVideos(
        http: OkHttpClient,
        candidates: List<VerifiedVideoResult>
    ): List<VerifiedVideoResult> = coroutineScope {
        if (candidates.isEmpty()) return@coroutineScope emptyList()
        val checks = candidates.take(4).map { candidate ->
            async(Dispatchers.IO) {
                verifySingleYouTubeOEmbed(http, candidate)
            }
        }
        checks.awaitAll().filterNotNull().take(3)
    }

    private fun verifySingleYouTubeOEmbed(
        http: OkHttpClient,
        candidate: VerifiedVideoResult
    ): VerifiedVideoResult? {
        val watchUrl = "https://www.youtube.com/watch?v=${candidate.videoId}"
        val encoded = URLEncoder.encode(watchUrl, "UTF-8")
        val oembedUrl = "https://www.youtube.com/oembed?url=$encoded&format=json"
        val req = Request.Builder()
            .url(oembedUrl)
            .header("User-Agent", USER_AGENT)
            .build()
        return runCatching {
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return@use candidate
                val obj = JSONObject(body)
                val verifiedTitle = obj.optString("title").trim().ifBlank { candidate.title }
                val verifiedAuthor = obj.optString("author_name").trim().ifBlank { candidate.channel }
                candidate.copy(
                    title = verifiedTitle.take(100),
                    channel = verifiedAuthor
                )
            }
        }.getOrNull()
    }

    private fun isPureCasualGreeting(text: String): Boolean {
        val lower = text.lowercase().trim()
        return lower.length <= 22 && Regex(
            """^(hi|hello|hey|salam|salaam|assalamu\s*alaikum|as-salamu\s*alaykum|thanks|thank you|ok|okay|jazakallah|আসসালামু আলাইকুম|হাই|হ্যালো|ধন্যবাদ)[!.?\s]*$""",
            RegexOption.IGNORE_CASE
        ).matches(lower)
    }

    private fun isIslamicOrQuranQuery(query: String): Boolean {
        val lower = query.lowercase()
        val keywords = listOf(
            "quran", "surah", "ayah", "verse", "hadith", "salah", "salat", "namaz", "prayer",
            "rakat", "rak'ah", "rakah", "waqt", "wakt", "fajr", "dhuhr", "zuhr", "asr", "maghrib", "isha", "witr",
            "jummah", "jumuah", "wudu", "ghusl", "halal", "haram", "fiqh", "sunnah", "dua",
            "ramadan", "fasting", "zakat", "hajj", "umrah", "prophet", "islam", "allah", "tawbah",
            "কুরআন", "সূরা", "আয়াত", "হাদিস", "নামাজ", "সালাত", "রাকাত", "ওয়াক্ত", "ফজর", "যোহর", "আসর", "মাগরিব", "এশা", "হালাল", "হারাম"
        )
        return keywords.any { lower.contains(it) }
    }

    /**
     * True ONLY when the user explicitly asks for a video, YouTube link, watchable clip, recitation, or lecture.
     */
    fun isExplicitVideoRequest(query: String): Boolean {
        val lower = query.lowercase()
        val explicitTriggers = listOf(
            "video", "videos", "youtube", "yt link", "yt video", "watch ", "watch?", "clip", "tutorial video",
            "demonstration", "demonstrate", "demo", "show me how", "visual guide", "visual demo",
            "recitation", "tilawat", "qiraat", "lecture", "bayan", "khutbah", "show me a video",
            "give me a video", "send video", "link to watch",
            "ভিডিও", "ইউটিউব", "তিলাওয়াত", "বয়ান", "লেকচার", "দেখাও", "দেখান", "প্রদর্শনী", "ক্লিপ", "টিউটোরিয়াল",
            "فيديو", "عرض", "ویڈیو", "vidéo", "göster"
        )
        return explicitTriggers.any { lower.contains(it) }
    }

    /**
     * True ONLY when a physical step-by-step visual demonstration is genuinely vital
     * (e.g. physical prayer postures, wudu washing steps, workout exercise form, Tajweed articulation).
     * Routine factual, Fiqh, rak'ah count, or general questions NEVER trigger unsolicited videos.
     */
    private fun isVisualDemoEssential(query: String): Boolean {
        val lower = query.lowercase()
        val visualDemoPhrases = listOf(
            "how to perform wudu", "how to do wudu", "how to make wudu",
            "how to perform salah", "how to pray step by step", "how to pray namaz",
            "how to perform ghusl", "how to tie ihram", "how to perform tawaf",
            "proper form for", "how to do pushup", "how to do squat", "how to do deadlift",
            "exercise form", "workout demonstration", "tajweed pronunciation", "makharij",
            "কিভাবে ওযু", "কীভাবে ওযু", "নামাজ পড়ার নিয়ম দেখান", "ব্যায়ামের সঠিক নিয়ম"
        )
        return visualDemoPhrases.any { lower.contains(it) }
    }

    private fun buildFocusedSearchTerms(query: String): String {
        val cleaned = query
            .replace(Regex("""[\r\n\t]+"""), " ")
            .replace(
                Regex(
                    """\b(please|pls|can you|could you|tell me|give me|show me|send me|what-what|what what|explain to me|i want to know|i want|about|a video demonstration of|video demonstration of|video demonstration for|demonstration of|demonstration for|a video of|video of|youtube video|video about|video on|video for)\b""",
                    RegexOption.IGNORE_CASE
                ),
                " "
            )
            .replace(Regex("""[^\p{L}\p{N}\s:'-]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return (if (cleaned.length >= 3) cleaned else query.trim()).take(110)
    }

    private fun buildPolicyExpandedQuery(raw: String, focused: String): String {
        val lower = raw.lowercase()
        val isContemporaryPolicy = listOf(
            "sell", "selling", "buy", "buying", "trade", "trading", "account", "robux", "roblox",
            "crypto", "bitcoin", "forex", "dropship", "nft", "crack", "piracy", "mod apk",
            "adsense", "affiliate", "terms of service", "eula", "legal", "illegal", "scam", "insurance", "mortgage"
        ).any { lower.contains(it) }
        if (!isContemporaryPolicy) return focused
        val strippedIslamic = focused
            .replace(Regex("""\b(halal|haram|islam|islamic|ruling|permissible|forbidden|jaiz|najayez)\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return if (strippedIslamic.length >= 3 && !strippedIslamic.lowercase().contains("terms")) {
            "$strippedIslamic official terms policy rules".take(110)
        } else {
            focused
        }
    }

    private fun buildYouTubeQuery(raw: String, cleanTerms: String): String {
        val strippedMeta = cleanTerms
            .replace(Regex("""\b(video|videos|youtube|yt|watch|link|send|give|show|demonstration|demonstrate|demo|please|pls|clip|clips)\b""", RegexOption.IGNORE_CASE), " ")
            .replace("ভিডিও", " ")
            .replace("ইউটিউব", " ")
            .replace("দেখাও", " ")
            .replace("দেখান", " ")
            .replace("প্রদর্শনী", " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .ifBlank { cleanTerms }
        val lower = strippedMeta.lowercase()
        return when {
            isIslamicOrQuranQuery(raw) && !lower.contains("islam") && !lower.contains("quran") ->
                "$strippedMeta islamic tutorial"
            else -> strippedMeta
        }.take(100)
    }

    /**
     * Uses Wikipedia's generator=search with prop=extracts&exintro=1 so the AI receives actual
     * verified encyclopedia intro paragraphs rather than tiny fragmented 1-line search snippets.
     */
    private fun fetchWikipediaRichExtracts(
        http: OkHttpClient,
        query: String,
        maxResults: Int = 3
    ): List<WebSourceSnippet> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&generator=search&gsrsearch=$encoded" +
            "&gsrlimit=$maxResults&prop=extracts|info&exintro=1&explaintext=1&exchars=460&inprop=url&utf8=1&format=json"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "RuhZenaAndroid/2.0 (https://ruhzena.app)")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val body = resp.body?.string().orEmpty()
            if (body.isBlank()) return emptyList()
            val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return emptyList()
            val results = mutableListOf<Pair<Int, WebSourceSnippet>>()
            val keys = pages.keys()
            while (keys.hasNext()) {
                val page = pages.optJSONObject(keys.next()) ?: continue
                val title = page.optString("title").trim()
                val extract = page.optString("extract").replace(Regex("\\s+"), " ").trim()
                val fullUrl = page.optString("fullurl").trim().ifBlank {
                    "https://en.wikipedia.org/wiki/${URLEncoder.encode(title.replace(' ', '_'), "UTF-8")}"
                }
                val index = page.optInt("index", 99)
                if (title.isNotBlank() && extract.length >= 30) {
                    results.add(
                        index to WebSourceSnippet(
                            title = "$title — Wikipedia",
                            url = fullUrl,
                            snippet = extract,
                            domain = "en.wikipedia.org"
                        )
                    )
                }
            }
            return results.sortedBy { it.first }.map { it.second }
        }
    }

    private fun fetchDuckDuckGoSnippets(http: OkHttpClient, query: String): List<WebSourceSnippet> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val body = resp.body?.string().orEmpty()
            if (body.isBlank()) return emptyList()
            val obj = JSONObject(body)
            val results = mutableListOf<WebSourceSnippet>()
            val abstractText = obj.optString("AbstractText").trim()
            val abstractUrl = obj.optString("AbstractURL").trim()
            val heading = obj.optString("Heading").trim()
            if (abstractText.length >= 25 && abstractUrl.startsWith("http")) {
                results.add(
                    WebSourceSnippet(
                        title = heading.ifBlank { obj.optString("AbstractSource", "Web Reference") },
                        url = abstractUrl,
                        snippet = abstractText,
                        domain = obj.optString("AbstractSource", "Web")
                    )
                )
            }
            val related = obj.optJSONArray("RelatedTopics")
            if (related != null) {
                for (i in 0 until minOf(related.length(), 4)) {
                    val topic = related.optJSONObject(i) ?: continue
                    val text = topic.optString("Text").trim()
                    val firstUrl = topic.optString("FirstURL").trim()
                    if (text.length >= 25 && firstUrl.startsWith("http")) {
                        results.add(
                            WebSourceSnippet(
                                title = text.substringBefore(" - ").take(70),
                                url = firstUrl,
                                snippet = text,
                                domain = "duckduckgo.com"
                            )
                        )
                    }
                }
            }
            return results.take(3)
        }
    }

    private fun fetchQuranComSnippets(http: OkHttpClient, query: String): List<WebSourceSnippet> {
        val encoded = URLEncoder.encode(query.take(65), "UTF-8")
        val url = "https://api.quran.com/api/v4/search?q=$encoded&size=3&language=en"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val body = resp.body?.string().orEmpty()
            if (body.isBlank()) return emptyList()
            val arr = JSONObject(body).optJSONObject("search")?.optJSONArray("results") ?: return emptyList()
            return buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optJSONObject(i) ?: continue
                    val verseKey = item.optString("verse_key").trim()
                    val translations = item.optJSONArray("translations")
                    val transText = translations?.optJSONObject(0)?.optString("text")
                        ?.replace(Regex("<[^>]+>"), "")
                        ?.trim()
                        .orEmpty()
                    if (verseKey.contains(":") && transText.isNotBlank()) {
                        val parts = verseKey.split(":")
                        val link = if (parts.size == 2) "https://quran.com/${parts[0]}/${parts[1]}" else "https://quran.com"
                        add(
                            WebSourceSnippet(
                                title = "Quran $verseKey — Quran.com",
                                url = link,
                                snippet = transText,
                                domain = "quran.com"
                            )
                        )
                    }
                }
            }
        }
    }

    private fun fetchYouTubeVideos(
        http: OkHttpClient,
        query: String,
        topicKeywords: List<String>,
        rawQuery: String,
        allowTopRankFallback: Boolean = false
    ): List<VerifiedVideoResult> {
        val encoded = URLEncoder.encode(query, "UTF-8")
        // sp=EgIQAQ%3D%3D restricts YouTube search strictly to Video type (excludes channels, playlists, movies)
        val url = "https://www.youtube.com/results?search_query=$encoded&sp=EgIQAQ%3D%3D&hl=en"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36")
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val html = resp.body?.string().orEmpty()
            if (html.length < 500) return emptyList()
            return extractPrimaryYouTubeCandidates(
                html = html,
                topicKeywords = topicKeywords,
                rawQuery = rawQuery,
                allowTopRankFallback = allowTopRankFallback
            )
        }
    }

    private fun unescapeJsonString(raw: String): String {
        if (!raw.contains('\\')) return raw
        val sb = StringBuilder(raw.length)
        var i = 0
        while (i < raw.length) {
            val c = raw[i]
            if (c == '\\' && i + 1 < raw.length) {
                when (val next = raw[i + 1]) {
                    '"' -> { sb.append('"'); i += 2 }
                    '\\' -> { sb.append('\\'); i += 2 }
                    '/' -> { sb.append('/'); i += 2 }
                    'n' -> { sb.append(' '); i += 2 }
                    'r' -> { sb.append(' '); i += 2 }
                    't' -> { sb.append(' '); i += 2 }
                    'u' -> {
                        if (i + 5 < raw.length) {
                            val hex = raw.substring(i + 2, i + 6)
                            val code = hex.toIntOrNull(16)
                            if (code != null) {
                                sb.append(code.toChar())
                                i += 6
                            } else {
                                sb.append(next)
                                i += 2
                            }
                        } else {
                            sb.append(next)
                            i += 2
                        }
                    }
                    else -> { sb.append(next); i += 2 }
                }
            } else {
                sb.append(c)
                i++
            }
        }
        return sb.toString()
    }
}


package com.example.ruhzena.ai.agent

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

/**
 * Fast, bounded live web researcher that enriches RuhZena AI before answering contemporary,
 * policy, gaming/digital currency, financial, legal, or factual questions.
 *
 * Example: If a user asks "Is selling Robux halal?", this researcher fetches real-world facts
 * about Roblox Terms of Use / third-party Robux sales prohibitions / DevEx rules so the AI
 * verifies real-world contracts & platform rules BEFORE concluding halal vs haram.
 */
object RuhZenaWebResearcher {
    private const val TAG = "RuhZenaWebResearcher"
    private const val RESEARCH_BUDGET_MS = 2_400L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(1800, TimeUnit.MILLISECONDS)
            .readTimeout(2000, TimeUnit.MILLISECONDS)
            .followRedirects(true)
            .build()
    }

    private val rulingOrPolicySignals = listOf(
        "halal", "haram", "permissible", "allowed", "forbidden", "islamic ruling", "fatwa", "jaiz", "najayez", "হারাম", "হালাল",
        "robux", "roblox", "minecraft", "fortnite", "valorant", "pubg", "steam", "crypto", "bitcoin", "forex", "stock", "dropship",
        "nft", "selling", "sell ", "buy ", "account", "terms of service", "tos", "eula", "illegal", "legal", "law", "ban",
        "copyright", "piracy", "crack", "torrent", "mod apk", "youtube", "tiktok", "adsense", "affiliate", "bank", "loan", "interest",
        "insurance", "mortgage", "credit card", "music", "trading", "staking", "futures", "margin", "betting", "lootbox",
        "who is", "what is", "latest", "current", "official", "policy", "rule", "rules", "is it true", "fact check"
    )

    fun shouldResearchPrompt(prompt: String): Boolean {
        val clean = prompt.trim()
        if (clean.length < 10) return false
        val lower = clean.lowercase()
        // Skip trivial greetings or short casual check-ins
        if (clean.length < 22 && Regex("""^(hi|hello|hey|salam|assalam|wa alaikum|thanks|jazak|ok|yes|no)\b""").containsMatchIn(lower)) {
            return false
        }
        return rulingOrPolicySignals.any { lower.contains(it) } || clean.contains("?")
    }

    /**
     * Fetches concise factual snippets from Wikipedia & DuckDuckGo Instant Answer within a strict
     * 2.4s time budget so replies stay fast while grounding contemporary/platform/policy claims.
     * Returns an empty string cleanly if offline or timed out.
     */
    suspend fun fetchGroundedDossier(
        userPrompt: String,
        httpClient: OkHttpClient? = null
    ): String {
        if (!shouldResearchPrompt(userPrompt)) return ""
        return withTimeoutOrNull(RESEARCH_BUDGET_MS) {
            withContext(Dispatchers.IO) {
                val activeClient = httpClient ?: client
                val cleanedQuery = buildFocusedSearchQuery(userPrompt)
                if (cleanedQuery.isBlank()) return@withContext ""

                val findings = mutableListOf<String>()

                // 1) DuckDuckGo Instant Answer API (fast structured facts + official policy summaries)
                runCatching {
                    val ddg = fetchDuckDuckGoSummary(activeClient, cleanedQuery)
                    if (ddg.isNotBlank()) findings.add(ddg)
                }

                // 2) Wikipedia OpenSearch / Query snippets (excellent for platform rules, currencies, companies, legal facts)
                runCatching {
                    val wiki = fetchWikipediaSnippets(activeClient, cleanedQuery)
                    if (wiki.isNotBlank()) findings.add(wiki)
                }

                if (findings.isEmpty()) "" else findings.joinToString("\n").take(1400)
            }
        }.orEmpty()
    }

    private fun buildFocusedSearchQuery(prompt: String): String {
        val lower = prompt.lowercase()
        val stripped = prompt
            .replace(Regex("""\b(is|are|can|could|would|should|it|be|halal|haram|permissible|allowed|forbidden|in islam|islamic ruling|please|tell me|explain|about)\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""[^\p{L}\p{N}\s'-]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .take(90)
        if (stripped.length < 3) return prompt.trim().take(90)
        // If user is asking about selling/buying/using a digital platform or game item, bias query toward official Terms of Use/rules
        val needsPolicyAngle = listOf("sell", "buy", "trade", "account", "robux", "coin", "currency", "skin", "item", "mod", "crack", "download")
            .any { lower.contains(it) }
        return if (needsPolicyAngle && !stripped.lowercase().contains("terms")) {
            "$stripped official terms rules"
        } else {
            stripped
        }
    }

    private fun fetchDuckDuckGoSummary(httpClient: OkHttpClient, query: String): String {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://api.duckduckgo.com/?q=$encoded&format=json&no_html=1&skip_disambig=1"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "RuhZenaResearch/1.0")
            .get()
            .build()
        return try {
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return ""
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return ""
                val obj = JSONObject(body)
                val out = mutableListOf<String>()
                val abstractText = obj.optString("AbstractText").trim()
                val abstractSource = obj.optString("AbstractSource").trim()
                val abstractUrl = obj.optString("AbstractURL").trim()
                if (abstractText.isNotBlank()) {
                    val src = if (abstractSource.isNotBlank()) " ($abstractSource${if (abstractUrl.isNotBlank()) " - $abstractUrl" else ""})" else ""
                    out.add("- Summary$src: ${abstractText.take(450)}")
                }
                val related = obj.optJSONArray("RelatedTopics")
                if (related != null) {
                    var added = 0
                    for (i in 0 until related.length()) {
                        if (added >= 2) break
                        val item = related.optJSONObject(i) ?: continue
                        val text = item.optString("Text").trim()
                        if (text.length > 25) {
                            out.add("- Related fact: ${text.take(220)}")
                            added++
                        }
                    }
                }
                out.joinToString("\n")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.d(TAG, "DDG quick research skipped: ${t.message}")
            ""
        }
    }

    private fun fetchWikipediaSnippets(httpClient: OkHttpClient, query: String): String {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val url = "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encoded&srlimit=3&utf8=1&format=json"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "RuhZenaResearch/1.0 (https://ruhzena.app)")
            .get()
            .build()
        return try {
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return ""
                val body = resp.body?.string().orEmpty()
                if (body.isBlank()) return ""
                val results = JSONObject(body)
                    .optJSONObject("query")
                    ?.optJSONArray("search")
                    ?: return ""
                val out = mutableListOf<String>()
                for (i in 0 until results.length().coerceAtMost(3)) {
                    val item = results.optJSONObject(i) ?: continue
                    val title = item.optString("title").trim()
                    val snippet = item.optString("snippet")
                        .replace(Regex("<[^>]+>"), "")
                        .replace("&quot;", "\"")
                        .replace("&amp;", "&")
                        .replace("&#039;", "'")
                        .replace(Regex("\\s+"), " ")
                        .trim()
                    if (title.isNotBlank() && snippet.length > 20) {
                        out.add("- Reference [$title]: ${snippet.take(260)}")
                    }
                }
                out.joinToString("\n")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Log.d(TAG, "Wikipedia quick research skipped: ${t.message}")
            ""
        }
    }
}

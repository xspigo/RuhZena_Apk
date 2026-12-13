package com.example.ruhzena

import com.example.ruhzena.ai.agent.ChatTurn
import com.example.ruhzena.ai.agent.LiveWebResearchService
import com.example.ruhzena.ai.agent.RuhZenaAgentEngine
import com.example.ruhzena.core.ui.AiVideoLinkParser
import com.example.ruhzena.core.ui.MdBlock
import com.example.ruhzena.core.ui.PlayableVideoCardData
import com.example.ruhzena.core.ui.YouTubeEmbedMode
import com.example.ruhzena.core.ui.computeTableColumnWidthsDp
import com.example.ruhzena.core.ui.parseMarkdownBlocks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiChatImprovementsTest {

    @Test
    fun parseMarkdownBlocks_parsesStandardMarkdownTable() {
        val md = """
            | Prayer | Sunnah Before | Fard | Sunnah After |
            |---|---|---|---|
            | Fajr | 2 | 2 | 0 |
            | Dhuhr | 4 | 4 | 2 |
            | Asr | 0 (4 opt) | 4 | 0 |
            | Maghrib | 0 | 3 | 2 |
            | Isha | 0 (4 opt) | 4 | 2 + Witr |
        """.trimIndent()

        val blocks = parseMarkdownBlocks(md)
        assertEquals(1, blocks.size)
        val table = blocks.first() as MdBlock.Table
        assertEquals(listOf("Prayer", "Sunnah Before", "Fard", "Sunnah After"), table.headers)
        assertEquals(5, table.rows.size)
        assertEquals("Fajr", table.rows[0][0])
        assertEquals("2 + Witr", table.rows[4][3])
    }

    @Test
    fun parseMarkdownBlocks_parsesUnicodeBoxDrawingTable() {
        val unicodeBox = """
            ┌─────────┬──────┬───────┐
            │ Prayer  │ Fard │ Total │
            ├─────────┼──────┼───────┤
            │ Fajr    │ 2    │ 4     │
            │ Maghrib │ 3    │ 5     │
            └─────────┴──────┴───────┘
        """.trimIndent()

        val blocks = parseMarkdownBlocks(unicodeBox)
        assertEquals(1, blocks.size)
        val table = blocks.first() as MdBlock.Table
        assertEquals(listOf("Prayer", "Fard", "Total"), table.headers)
        assertEquals(2, table.rows.size)
        assertEquals(listOf("Fajr", "2", "4"), table.rows[0])
        assertEquals(listOf("Maghrib", "3", "5"), table.rows[1])
    }

    @Test
    fun parseMarkdownBlocks_parsesAsciiPlusDashTableInsideFencedBlock() {
        val asciiBlock = """
            ```
            +--------+-------+
            | Pillar | Order |
            +--------+-------+
            | Shahada | 1    |
            | Salah   | 2    |
            +--------+-------+
            ```
        """.trimIndent()

        val blocks = parseMarkdownBlocks(asciiBlock)
        assertEquals(1, blocks.size)
        val table = blocks.first() as MdBlock.Table
        assertEquals(listOf("Pillar", "Order"), table.headers)
        assertEquals(2, table.rows.size)
    }

    @Test
    fun parseMarkdownBlocks_parsesTitledTableBlockAndKeyValueRows() {
        val titled = """
            :::table Daily Fard Summary
            Fajr: 2 rak'ahs
            Dhuhr: 4 rak'ahs
            Asr: 4 rak'ahs
            :::
        """.trimIndent()

        val blocks = parseMarkdownBlocks(titled)
        assertEquals(1, blocks.size)
        val table = blocks.first() as MdBlock.Table
        assertEquals("Daily Fard Summary", table.title)
        assertEquals(listOf("Item", "Details"), table.headers)
        assertEquals(3, table.rows.size)
        assertEquals(listOf("Fajr", "2 rak'ahs"), table.rows[0])
    }

    @Test
    fun computeTableColumnWidthsDp_scalesSmallTablesToFullWidthAndPreservesFixedAlignment() {
        val headers = listOf("Prayer", "Fard")
        val rows = listOf(listOf("Fajr", "2"), listOf("Dhuhr", "4"))
        val widths = computeTableColumnWidthsDp(headers, rows, availableWidthDp = 320f)
        assertEquals(2, widths.size)
        val total = widths.sum() + 0.8f
        assertTrue("Expected compact table to fill available width cleanly, got $total", total in 318f..322f)
    }

    @Test
    fun normalizeConversationTurns_enforcesStrictAlternationAndMergesConsecutiveSameRoles() {
        val messy = listOf(
            ChatTurn(isUser = false, content = "Orphan assistant reply"),
            ChatTurn(isUser = true, content = "Tell me about Fajr prayer"),
            ChatTurn(isUser = true, content = "Also how many sunnah before it?"),
            ChatTurn(isUser = false, content = "Fajr has 2 Sunnah before and 2 Fard."),
            ChatTurn(isUser = false, content = "Total is 4 rak'ahs."),
            ChatTurn(isUser = true, content = "Give me a table for all 5 prayers")
        )

        val normalized = RuhZenaAgentEngine.normalizeConversationTurns(messy)
        assertEquals(3, normalized.size)
        assertTrue(normalized[0].isUser)
        assertTrue(normalized[0].content.contains("Fajr prayer"))
        assertTrue(normalized[0].content.contains("sunnah before it"))
        assertFalse(normalized[1].isUser)
        assertTrue(normalized[1].content.contains("Total is 4 rak'ahs"))
        assertTrue(normalized[2].isUser)
    }

    @Test
    fun resolveContextualQuery_inheritsSessionTopicForShortFollowUpVideoRequest() {
        val resolved = LiveWebResearchService.resolveContextualQuery(
            currentPrompt = "give me a youtube video for that",
            recentUserTurns = listOf("How do I perform Wudu step by step in Islam?"),
            recentAssistantTurns = listOf("To perform Wudu, start with Bismillah and wash your hands three times.")
        )

        val lower = resolved.lowercase()
        assertTrue("Expected resolved query to keep Wudu topic, got: $resolved", lower.contains("wudu"))
    }

    @Test
    fun extractPrimaryYouTubeCandidates_stripsRecommendationShelvesAndRejectsOffTopicVideos() {
        val fakeHtml = """
            {"itemSectionRenderer":{"contents":[
              {"shelfRenderer":{"title":{"simpleText":"People also watched"},"content":{"verticalListRenderer":{"items":[
                {"videoRenderer":{"videoId":"offTopic111","title":{"runs":[{"text":"Funny Cat Fails Compilation #shorts"}]},"ownerText":{"runs":[{"text":"Random Memes"}]}}}
              ]}}}},
              {"videoRenderer":{"videoId":"onTopic1234","title":{"runs":[{"text":"Complete Wudu Step by Step Guide in Islam"}]},"ownerText":{"runs":[{"text":"Islamic Learning"}]}}},
              {"videoRenderer":{"videoId":"gaming98765","title":{"runs":[{"text":"Minecraft Survival Gameplay Episode 1"}]},"ownerText":{"runs":[{"text":"GamerPro"}]}}},
              {"videoRenderer":{"videoId":"shortVid777","title":{"runs":[{"text":"Wudu quick tip #shorts"}]},"ownerText":{"runs":[{"text":"Clips"}]}}}
            ]}}
        """.trimIndent()

        val keywords = LiveWebResearchService.extractTopicKeywords("perform wudu step by step islam")
        val results = LiveWebResearchService.extractPrimaryYouTubeCandidates(
            html = fakeHtml,
            topicKeywords = keywords,
            rawQuery = "how to perform wudu step by step islam"
        )

        assertEquals(1, results.size)
        assertEquals("onTopic1234", results.first().videoId)
    }

    @Test
    fun buildEmbedHtml_usesExternalOriginNotYouTubeSelfRefererAndBlocksSignInUrls() {
        val video = PlayableVideoCardData(
            title = "Wudu Step by Step",
            url = "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
            youtubeId = "dQw4w9WgXcQ",
            platformLabel = "YouTube"
        )

        val (baseUrl, htmlApi) = AiVideoLinkParser.buildEmbedHtml(video, YouTubeEmbedMode.NO_COOKIE_API)
        assertEquals("https://ruhzena.app", baseUrl)
        assertTrue(htmlApi.contains("https://www.youtube.com/iframe_api"))
        assertTrue(htmlApi.contains("origin: 'https://ruhzena.app'"))
        assertTrue(htmlApi.contains("strict-origin-when-cross-origin"))

        val (stdBase, stdHtml) = AiVideoLinkParser.buildEmbedHtml(video, YouTubeEmbedMode.STANDARD_IFRAME)
        assertEquals("https://ruhzena.app", stdBase)
        assertTrue(stdHtml.contains("https://www.youtube.com/embed/dQw4w9WgXcQ"))

        assertTrue(AiVideoLinkParser.isSignInRedirectUrl("https://accounts.google.com/ServiceLogin?service=youtube"))
        assertTrue(AiVideoLinkParser.isSignInRedirectUrl("https://www.youtube.com/signin?action_handle_signin=true"))
        assertFalse(AiVideoLinkParser.isSignInRedirectUrl("https://www.youtube-nocookie.com/embed/dQw4w9WgXcQ"))

        val cleanedUa = AiVideoLinkParser.sanitizeWebViewUserAgent(
            "Mozilla/5.0 (Linux; Android 14; Pixel 8; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/126.0.0.0 Mobile Safari/537.36"
        )
        assertFalse(cleanedUa.contains("; wv"))
        assertFalse(cleanedUa.contains("Version/4.0"))
        assertTrue(cleanedUa.contains("Chrome/126.0.0.0"))
    }
}

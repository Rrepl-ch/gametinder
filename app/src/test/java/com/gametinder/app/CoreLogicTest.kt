package com.gametinder.app

import com.gametinder.app.core.common.HtmlCleaner
import com.gametinder.app.core.common.ParsedSteamInput
import com.gametinder.app.core.common.SteamUrlParser
import com.gametinder.app.core.updater.VersionComparator
import com.gametinder.app.data.remote.openrouter.OpenRouterJsonExtractor
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreLogicTest {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    @Test
    fun htmlCleaner_stripsTagsAndDecodesEntities() {
        val raw = "<p>Hello &amp; <b>world</b>!<br/>It&#39;s &laquo;great&raquo;</p>"
        val clean = HtmlCleaner.clean(raw)
        assertEquals("Hello & world!\nIt's «great»", clean)
    }

    @Test
    fun htmlCleaner_shortPreviewTruncatesWithEllipsis() {
        val raw = "<p>" + "Word ".repeat(60) + "</p>"
        val short = HtmlCleaner.toShortPreview(raw, maxLength = 50)
        assertTrue(short.endsWith("…"))
        assertTrue(short.length <= 51)
    }

    @Test
    fun steamUrlParser_parsesProfileUrlAndVanityUrl() {
        assertEquals(
            ParsedSteamInput.SteamId64("76561198012345678"),
            SteamUrlParser.parse("https://steamcommunity.com/profiles/76561198012345678/")
        )
        assertEquals(
            ParsedSteamInput.VanityUrl("my_custom-id"),
            SteamUrlParser.parse("steamcommunity.com/id/my_custom-id?l=russian")
        )
        assertEquals(
            ParsedSteamInput.SteamId64("76561198012345678"),
            SteamUrlParser.parse("76561198012345678")
        )
        assertNull(SteamUrlParser.parse("https://example.com/not-steam"))
    }

    @Test
    fun openRouterJsonExtractor_handlesMarkdownFencesAndProse() {
        val raw = """
            Вот твои рекомендации:
            ```json
            [
              {"title": "Hollow Knight", "year": 2017, "ai_reason": "Атмосферная метроидвания с шикарным миром."},
              {"title": "Hades", "year": 2020, "ai_reason": "Динамичный рогалик с отличным сюжетом."}
            ]
            ```
            Приятной игры!
        """.trimIndent()
        val parsed = OpenRouterJsonExtractor.extractRecommendations(raw, json)
        assertEquals(2, parsed.size)
        assertEquals("Hollow Knight", parsed[0].title)
        assertEquals(2017, parsed[0].year)
        assertEquals("Hades", parsed[1].title)
    }

    @Test
    fun openRouterJsonExtractor_handlesThinkTagsAndTruncatedArray() {
        val raw = """
            <think>I should pick great atmospheric PC games.</think>
            [
              {"title": "Disco Elysium", "year": "2019", "reason": "Гениальный детективный сюжет."},
              {"name": "Outer Wilds", "year": 2019, "ai_reason": "Захватывающее исследование космоса."},
              {"title": "Cut Off Game", "year": 2024, "ai_reason": "Незаконч
        """.trimIndent()
        val parsed = OpenRouterJsonExtractor.extractRecommendations(raw, json)
        assertEquals(2, parsed.size)
        assertEquals("Disco Elysium", parsed[0].title)
        assertEquals(2019, parsed[0].year)
        assertEquals("Outer Wilds", parsed[1].title)
    }

    @Test
    fun versionComparator_comparesSemverProperly() {
        assertTrue(VersionComparator.isNewer("v1.0.1", "1.0.0"))
        assertTrue(VersionComparator.isNewer("v1.2.0", "1.1.9"))
        assertTrue(VersionComparator.isNewer("2.0.0", "1.9.9"))
        assertFalse(VersionComparator.isNewer("v1.0.0", "1.0.0"))
        assertFalse(VersionComparator.isNewer("v0.9.9", "1.0.0"))
    }
}

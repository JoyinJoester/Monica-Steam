package takagi.ru.monica.steam.navigation

import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import org.junit.Assert.assertThrows
import takagi.ru.monica.R
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.guides.data.SteamGuidesService
import takagi.ru.monica.steam.guides.ui.SteamGuidesScreen
import takagi.ru.monica.steam.store.ui.SteamGameDetailNavigation
import takagi.ru.monica.steam.store.ui.SteamGameDetailSection

/** Real native list/reader UI, with explicit offline HTML fixtures instead of live Steam data. */
class SteamGuidesIssue17Test {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()
    @Before fun preparePage() { prepareM3eFixture(compose.activity) }

    @Test fun publicGuideListOpensNativeReaderAndReturnsToList() {
        mount(status = 200)
        waitForText("Synthetic guide")
        capture("guides-list-offline")
        compose.onNodeWithText("Synthetic guide").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Offline reader introduction").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Offline reader introduction").performScrollTo().assertIsDisplayed()
        capture("guide-reader-offline")
        compose.onNodeWithContentDescription(m3eFixtureContext(compose.activity).getString(R.string.back)).performClick()
        compose.onNodeWithText("Synthetic guide").assertExists()
        compose.onNodeWithText("Offline reader introduction").assertDoesNotExist()
    }

    @Test fun rateLimitedListShowsFailureAndRetryInsteadOfEmptyState() {
        mount(status = 429)
        val error = m3eFixtureContext(compose.activity).getString(R.string.steam_guides_load_failed)
        waitForText(error)
        compose.onNodeWithText(error).assertIsDisplayed()
        compose.onNodeWithText(m3eFixtureContext(compose.activity).getString(R.string.steam_guides_empty)).assertDoesNotExist()
        capture("guides-rate-limit-offline")
    }

    @Test fun failedNextPageKeepsExistingGuidesAndAllowsExplicitRetry() {
        var nextPageCalls = 0
        mountClient { chain ->
            val nextPage = chain.request().url.queryParameter("p") == "2"
            if (nextPage) nextPageCalls++
            response(chain, if (nextPage && nextPageCalls == 1) 429 else 200,
                guideList(if (nextPage) "Second page" else "First page", if (nextPage) "2" else "1", !nextPage))
        }
        waitForText("First page")
        val more = m3eFixtureContext(compose.activity).getString(R.string.steam_guides_load_more)
        compose.onNodeWithText(more).performScrollTo().performClick()
        waitForText(m3eFixtureContext(compose.activity).getString(R.string.steam_guides_load_failed))
        compose.onNodeWithText("First page").assertExists()
        compose.onNodeWithText(more).performScrollTo().assertIsDisplayed()
        capture("guides-pagination-error-offline")
        compose.onNodeWithText(more).performClick()
        waitForText("Second page")
        compose.onNodeWithText("First page").assertExists()
        compose.onNodeWithText(more).assertDoesNotExist()
    }

    @Test fun changingSortDiscardsAnInFlightPreviousPage() {
        val requested = AtomicBoolean(false)
        val finished = AtomicBoolean(false)
        val release = CountDownLatch(1)
        try {
            mountClient { chain ->
                val nextPage = chain.request().url.queryParameter("p") == "2"
                val recent = chain.request().url.queryParameter("browsefilter") == "mostrecent"
                if (nextPage) {
                    requested.set(true)
                    assertTrue("Fixture released before timeout", release.await(15, TimeUnit.SECONDS))
                    finished.set(true)
                }
                response(chain, 200, guideList(
                    if (nextPage) "Obsolete page" else if (recent) "Recent guide" else "Original guide",
                    if (nextPage) "3" else if (recent) "2" else "1", !recent && !nextPage))
            }
            waitForText("Original guide")
            compose.onNodeWithText(m3eFixtureContext(compose.activity).getString(R.string.steam_guides_load_more)).performScrollTo().performClick()
            compose.waitUntil(10000) { requested.get() }
            compose.onNodeWithText(m3eFixtureContext(compose.activity).getString(R.string.steam_guides_sort_recent)).performScrollTo().performClick()
            waitForText("Recent guide")
            release.countDown()
            compose.waitUntil(10000) { finished.get() }
            compose.waitForIdle()
            compose.onNodeWithText("Recent guide").assertExists()
            compose.onNodeWithText("Obsolete page").assertDoesNotExist()
            compose.onNodeWithText("Original guide").assertDoesNotExist()
        } finally {
            release.countDown()
        }
    }


    @Test fun completeGuideContentRemainsReadableAndReaderScrollable() {
        val chinese = InstrumentationRegistry.getArguments().getString("visualLocale") == "zh-CN"
        val title = if (chinese) "从第一局开始：移动、瞄准与团队配合" else "Your first match: movement, aim and playing together"
        val intro = if (chinese) "一份写给新玩家的实用指南。了解地图、管理经济，并和队友一起制定计划。" else "A practical guide for new players. Learn the map, manage your economy and build a plan with your team."
        val chapter = if (chinese) "把每一回合当作团队合作" else "Make every round a team effort"
        val body = if (chinese) "先观察小地图，再决定下一步。保持简短、清晰的交流，告诉队友你看到了什么。失败一局后也可以调整策略，不必急着独自行动。" else "Check the minimap before making your next move. Keep communication brief and clear: tell your team what you saw. After a difficult round, adapt your plan and stay together."
        val lastChapter = if(chinese) "练习与复盘" else "Practice and review"
        mountClient { chain ->
            val reader = chain.request().url.encodedPath.contains("filedetails")
            response(chain, 200, if (reader) """
                <div class="workshopItemTitle">$title</div><div class="guideTopDescription">$intro</div>
                <div class="subSection detailBox" id="chapter1"><div class="subSectionTitle">$chapter</div><div class="subSectionDesc">$body<br><br>$body</div></div>
                <div class="subSection detailBox" id="chapter2"><div class="subSectionTitle">$lastChapter</div><div class="subSectionDesc">$body<br><br>$body</div></div>
            """ else (1..4).joinToString("") { number ->
                val itemTitle = if(number == 1) title else if(chinese) "地图路线与回合策略 · $number" else "Map routes and round strategy · $number"
                val author = if(chinese) "社区玩家" else "Community player"
                """<div class="guides_browse_box"><a class="workshopItemCollection" href="/sharedfiles/filedetails/?id=$number">
                <div class="workshopItemTitle">$itemTitle</div>
                <div class="workshopItemAuthorName">$author</div><div class="workshopItemShortDesc">$intro</div></a></div>"""
            })
        }
        waitForText(title)
        compose.onNodeWithText(title, useUnmergedTree = true).assertIsDisplayed().assertReadableText()
        capture("guides-complete-list")
        compose.onNodeWithText(title).performClick()
        waitForText(intro)
        capture("guide-complete-reader-top")
        compose.onNodeWithContentDescription(m3eFixtureContext(compose.activity).getString(R.string.steam_guides_sections_title)).performClick()
        capture("guide-complete-contents")
        compose.onNode(hasText(lastChapter) and hasClickAction()).performScrollTo().performClick()
        compose.waitForIdle()
        capture("guide-complete-reader-scrolled")
        compose.onAllNodesWithText(lastChapter, useUnmergedTree = true).onLast().assertIsDisplayed().assertReadableText()
    }

    @Test fun emptyGuideListAndLoadingHaveExplicitPageStates() {
        val started = AtomicBoolean(false)
        val release = CountDownLatch(1)
        try {
            mountClient { chain ->
                started.set(true)
                assertTrue(release.await(30, TimeUnit.SECONDS))
                response(chain, 200, "<div class='guides_browse_box'></div>")
            }
            compose.waitUntil(10000) { started.get() }
            capture("guides-loading")
            release.countDown()
            val empty = m3eFixtureContext(compose.activity).getString(R.string.steam_guides_empty)
            waitForText(empty)
            compose.onNodeWithText(empty).performScrollTo().assertIsDisplayed()
            capture("guides-empty")
        } finally { release.countDown() }
    }

    @Test fun longGuideIntroductionCanExpandWithoutLosingText() {
        val introduction = "A complete introduction with context for the reader. ".repeat(12).trim()
        mountClient { chain ->
            response(chain, 200, if (chain.request().url.encodedPath.contains("filedetails")) """
                <div class="workshopItemTitle">Long introduction</div>
                <div class="guideTopDescription">$introduction</div>
                <div class="subSection detailBox" id="chapter"><div class="subSectionTitle">Start here</div>
                <div class="subSectionDesc">The complete chapter remains available.</div></div>
            """ else guideList("Long introduction", "1", false))
        }
        waitForText("Long introduction")
        compose.onNodeWithText("Long introduction").performClick()
        waitForText(introduction)
        val intro = compose.onNodeWithText(introduction)
        intro.performScrollTo().assertIsDisplayed()
        // A real collapsed paragraph must fail the same check used for essential labels.
        assertThrows(AssertionError::class.java) { intro.assertReadableText() }
        intro.performClick()
        intro.assertReadableText()
        capture("guide-expanded-introduction")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("The complete chapter remains available."))
        compose.onNodeWithText("The complete chapter remains available.").assertIsDisplayed()
    }

    private fun waitForText(text: String) {
        try {
            compose.waitUntil(10000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        } catch (error: Throwable) {
            android.util.Log.e("Issue17Guides", compose.onRoot(useUnmergedTree = true).printToString(maxDepth = 20))
            capture("guide-failure-${text.hashCode()}")
            throw error
        }
    }

    private fun guideList(title: String, id: String, hasMore: Boolean) = """
        <div class="guides_browse_box"><a class="workshopItemCollection" href="/sharedfiles/filedetails/?id=$id">
        <div class="workshopItemTitle">$title</div></a></div>
        ${if (hasMore) "<div class='workshopBrowsePagingControls'><a class='pagebtn' href='?p=2'>&gt;</a></div>" else ""}
    """

    private fun response(chain: Interceptor.Chain, code: Int, body: String) =
        Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code)
            .message("Offline fixture").body(body.toResponseBody()).build()

    private fun mountClient(intercept: (Interceptor.Chain) -> Response) {
        val service = SteamGuidesService(OkHttpClient.Builder().addInterceptor(intercept).build())
        compose.setContent { SteamM3eTestTheme {
            SteamGuidesScreen(730, "Synthetic game", {}, {}, service = service,
                gameHeader = { back -> SteamGameDetailNavigation(SteamGameDetailSection.GUIDES, true, {}, back) })
        } }
    }

    private fun mount(status: Int) {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            android.util.Log.i("Issue17Guides", "Offline response $status: ${chain.request().url.encodedPath}")
            val body = if (chain.request().url.encodedPath.contains("filedetails")) {
                """<div class="workshopItemTitle">Synthetic guide</div>
                <div class="guideTopDescription">Offline reader introduction</div>
                <div class="subSection detailBox" id="chapter"><div class="subSectionTitle">Movement</div>
                <div class="subSectionDesc">Read the whole chapter.<br>Keep the original text.</div></div>"""
            } else {
                """<div class="guides_browse_box"><a class="workshopItemCollection" href="/sharedfiles/filedetails/?id=123">
                <div class="workshopItemTitle">Synthetic guide</div><div class="workshopItemAuthorName">Offline author</div>
                <div class="workshopItemShortDesc">Local verification fixture.</div></a></div>"""
            }
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(status)
                .message("Offline fixture").body(body.toResponseBody()).build()
        }.build()
        val service = SteamGuidesService(client)
        if (status == 200) {
            val parsed = kotlinx.coroutines.runBlocking {
                service.fetchGuides(730, takagi.ru.monica.steam.guides.domain.SteamGuidesSort.TOP_RATED).getOrThrow()
            }
            org.junit.Assert.assertEquals(listOf("Synthetic guide"), parsed.items.map { it.title })
        }
        compose.setContent { SteamM3eTestTheme {
            SteamGuidesScreen(730, "Synthetic game", {}, {}, service = service,
                gameHeader = { back -> SteamGameDetailNavigation(SteamGameDetailSection.GUIDES, true, {}, back) })
        } }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        captureM3ePage(name)
    }
}

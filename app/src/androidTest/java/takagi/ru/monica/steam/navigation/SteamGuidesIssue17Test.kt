package takagi.ru.monica.steam.navigation

import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import takagi.ru.monica.R
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.guides.data.SteamGuidesService
import takagi.ru.monica.steam.guides.ui.SteamGuidesScreen

/** Real native list/reader UI, with explicit offline HTML fixtures instead of live Steam data. */
class SteamGuidesIssue17Test {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()

    @Test fun publicGuideListOpensNativeReaderAndReturnsToList() {
        mount(status = 200)
        waitForText("Synthetic guide")
        capture("guides-list-offline")
        compose.onNodeWithText("Synthetic guide").performScrollTo().performClick()
        compose.waitUntil(10000) { compose.onAllNodesWithText("Offline reader introduction").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Offline reader introduction").performScrollTo().assertIsDisplayed()
        capture("guide-reader-offline")
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.back)).performClick()
        compose.onNodeWithText("Synthetic guide").assertExists()
        compose.onNodeWithText("Offline reader introduction").assertDoesNotExist()
    }

    @Test fun rateLimitedListShowsFailureAndRetryInsteadOfEmptyState() {
        mount(status = 429)
        val error = compose.activity.getString(R.string.steam_guides_load_failed)
        waitForText(error)
        compose.onNodeWithText(error).assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.steam_guides_empty)).assertDoesNotExist()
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
        val more = compose.activity.getString(R.string.steam_guides_load_more)
        compose.onNodeWithText(more).performScrollTo().performClick()
        waitForText(compose.activity.getString(R.string.steam_guides_load_failed))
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
            compose.onNodeWithText(compose.activity.getString(R.string.steam_guides_load_more)).performScrollTo().performClick()
            compose.waitUntil(10000) { requested.get() }
            compose.onNodeWithText(compose.activity.getString(R.string.steam_guides_sort_recent)).performScrollTo().performClick()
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
        compose.setContent { MaterialTheme {
            SteamGuidesScreen(730, "Synthetic game", {}, {}, service = service)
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
        compose.setContent { MaterialTheme {
            SteamGuidesScreen(730, "Synthetic game", {}, {}, service = service)
        } }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val image = instrumentation.uiAutomation.takeScreenshot() ?: error("Missing screenshot")
        val file = File(instrumentation.targetContext.filesDir, "issue17/$name.png")
        file.parentFile!!.mkdirs()
        file.outputStream().use { image.compress(Bitmap.CompressFormat.PNG, 100, it) }
        image.recycle()
    }
}

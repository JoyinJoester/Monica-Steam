package takagi.ru.monica.steam.guides

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import takagi.ru.monica.steam.guides.data.SteamGuidesService
import takagi.ru.monica.steam.guides.domain.SteamGuidesSort

class SteamGuidesServiceIssue17Test {
    @Test fun filtersAreEncodedAndRequestsHaveNoAccountCredentials() = runTest {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val request = chain.request()
            assertEquals("steamcommunity.com", request.url.host)
            assertEquals("/app/730/guides/", request.url.encodedPath)
            assertEquals("mostrecent", request.url.queryParameter("browsefilter"))
            assertEquals("2", request.url.queryParameter("p"))
            assertEquals("map & movement", request.url.queryParameter("searchText"))
            assertNull(request.header("Cookie"))
            assertNull(request.header("Authorization"))
            Response.Builder().request(request).protocol(Protocol.HTTP_1_1)
                .code(200).message("Synthetic")
                .body("<div class='guides_browse_box'></div>".toResponseBody()).build()
        }.build()
        val page = SteamGuidesService(client).fetchGuides(730, SteamGuidesSort.RECENT, 2, "map & movement").getOrThrow()
        assertEquals(2, page.page)
        assertTrue(page.items.isEmpty())
        assertFalse(page.hasMore)
    }

    @Test fun rateLimitsAndUnrecognizedHtmlRemainErrors() = runTest {
        for (status in listOf(429, 200)) {
            var calls = 0
            val client = OkHttpClient.Builder().addInterceptor { chain ->
                calls++
                Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                    .code(status).message("Unavailable")
                    .body("<html>Temporarily unavailable</html>".toResponseBody()).build()
            }.build()
            assertTrue(SteamGuidesService(client).fetchGuides(730, SteamGuidesSort.TOP_RATED).isFailure)
            assertEquals(1, calls)
        }
    }

    @Test fun cancelledReaderDoesNotPublishAnErrorPage() = runTest {
        val client = OkHttpClient.Builder().addInterceptor { throw CancellationException("Reader closed") }.build()
        try {
            SteamGuidesService(client).fetchGuideDetail("123")
            fail("Cancellation must propagate")
        } catch (_: CancellationException) {
            // Navigation owns the cancelled request.
        }
    }
}

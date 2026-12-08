package takagi.ru.monica.steam.guides

import kotlinx.coroutines.test.runTest
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import takagi.ru.monica.steam.guides.data.SteamGuidesService
import takagi.ru.monica.steam.guides.domain.SteamGuidesSort

class SteamGuidesServiceTest {
    @Test fun browseRequestCarriesSortSearchAndPageWithoutLosingCharacters() = runTest {
        val search = "résumé & 中文"
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val url = chain.request().url
            assertEquals("steamcommunity.com", url.host)
            assertEquals("/app/730/guides/", url.encodedPath)
            assertEquals("mostrecent", url.queryParameter("browsefilter"))
            assertEquals("mostrecent", url.queryParameter("browsesort"))
            assertEquals("2", url.queryParameter("p"))
            assertEquals(search, url.queryParameter("searchText"))
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("Synthetic")
                .body("<div class='guides_browse_box'></div>".toResponseBody()).build()
        }.build()
        val page = SteamGuidesService(client).fetchGuides(730, SteamGuidesSort.RECENT, 2, search).getOrThrow()
        assertEquals(2, page.page)
        assertTrue(page.items.isEmpty())
        assertFalse(page.hasMore)
    }

    @Test fun rateLimitRemainsAnErrorWithoutRetryingOrInventingAnEmptyPage() = runTest {
        var calls = 0
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            calls++
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(429).message("Limited")
                .body("Try later".toResponseBody()).build()
        }.build()
        val result = SteamGuidesService(client).fetchGuides(730, SteamGuidesSort.POPULAR)
        assertTrue(result.isFailure)
        assertEquals(1, calls)
    }

    @Test fun invalidGuideIdDoesNotReachTheNetwork() = runTest {
        val client = OkHttpClient.Builder().addInterceptor { error("Network must not be used") }.build()
        assertTrue(SteamGuidesService(client).fetchGuideDetail("123&other=456").isFailure)
    }
}

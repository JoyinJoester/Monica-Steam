package takagi.ru.monica.steam.guides.data

import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import takagi.ru.monica.steam.guides.domain.SteamGuideDetail
import takagi.ru.monica.steam.guides.domain.SteamGuidesPage
import takagi.ru.monica.steam.guides.domain.SteamGuidesSort
import takagi.ru.monica.steam.network.SteamHttpClientProvider

internal class SteamGuidesService(
    baseClient: OkHttpClient = SteamHttpClientProvider.client
) {
    private val client = baseClient.newBuilder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun fetchGuides(
        appId: Int,
        sort: SteamGuidesSort,
        page: Int = 1,
        searchText: String = ""
    ): Result<SteamGuidesPage> = withContext(Dispatchers.IO) {
        try {
            require(appId > 0) { "Invalid game" }
            val url = "https://steamcommunity.com/app/$appId/guides/".toHttpUrl().newBuilder()
                .addQueryParameter("browsefilter", sort.queryParam)
                .addQueryParameter("browsesort", sort.queryParam)
                .addQueryParameter("p", page.coerceAtLeast(1).toString())
                .addQueryParameter("l", steamCommunityLanguage())
                .apply {
                    if (searchText.isNotBlank()) addQueryParameter("searchText", searchText.trim())
                }
                .build()
            val html = executeGet(url.toString())
            Result.success(SteamGuidesParser.parseList(html, page))
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            Result.failure(error)
        }
    }

    suspend fun fetchGuideDetail(guideId: String): Result<SteamGuideDetail> = withContext(Dispatchers.IO) {
        try {
            require(guideId.isNotBlank() && guideId.all(Char::isDigit)) { "Invalid guide" }
            val url = "https://steamcommunity.com/sharedfiles/filedetails/".toHttpUrl().newBuilder()
                .addQueryParameter("id", guideId)
                .addQueryParameter("l", steamCommunityLanguage())
                .build()
            val html = executeGet(url.toString())
            val detail = SteamGuidesParser.parseDetail(html, guideId)
                ?: error("Could not parse guide content")
            Result.success(detail)
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Throwable) {
            Result.failure(error)
        }
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("Steam guides HTTP ${response.code}")
            val body = response.body ?: error("Missing guide response")
            val source = body.source()
            source.request(MAX_HTML_BYTES + 1)
            check(source.buffer.size <= MAX_HTML_BYTES) { "Guide response too large" }
            return source.readString(body.contentType()?.charset(Charsets.UTF_8) ?: Charsets.UTF_8)
        }
    }

    private fun steamCommunityLanguage(): String {
        val locale = Locale.getDefault()
        return when (locale.language.lowercase(Locale.US)) {
            "zh" -> if (locale.country.uppercase(Locale.US) in setOf("TW", "HK", "MO")) "tchinese" else "schinese"
            "ja" -> "japanese"
            "ru" -> "russian"
            "vi" -> "vietnamese"
            else -> "english"
        }
    }

    private companion object {
        const val MAX_HTML_BYTES = 8L * 1024 * 1024
        const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
    }
}

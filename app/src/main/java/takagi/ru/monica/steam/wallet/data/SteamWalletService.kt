package takagi.ru.monica.steam.wallet.data

import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.network.SteamHttpClientProvider
import takagi.ru.monica.steam.store.data.buildSteamStoreRequest
import takagi.ru.monica.steam.wallet.domain.SteamWalletLoadResult
import takagi.ru.monica.steam.wallet.domain.SteamWalletSnapshot

internal class SteamWalletService(
    baseClient: OkHttpClient = SteamHttpClientProvider.client
) {
    private val client = baseClient.newBuilder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .build()

    suspend fun fetchWallet(account: SteamAccount): SteamWalletLoadResult {
        val secure = account.steamLoginSecure?.takeIf(String::isNotBlank)
            ?: account.accessToken?.takeIf(String::isNotBlank)?.let { "${account.steamId}||$it" }
            ?: return SteamWalletLoadResult.SessionRequired

        return withContext(Dispatchers.IO) {
            try {
                val accountHtml = fetchAuthenticatedHtml("/account/", secure)
                    ?: return@withContext SteamWalletLoadResult.SessionRequired
                if (SteamWalletParser.isLoginPage(accountHtml)) {
                    return@withContext SteamWalletLoadResult.SessionRequired
                }
                val summary = SteamWalletParser.parseAccountSummary(accountHtml)
                currentCoroutineContext().ensureActive()
                val historyHtml = try {
                    fetchAuthenticatedHtml("/account/history/", secure)
                } catch (cancelled: CancellationException) {
                    throw cancelled
                } catch (_: Exception) {
                    null
                }
                currentCoroutineContext().ensureActive()
                if (summary == null && historyHtml != null && SteamWalletParser.isLoginPage(historyHtml)) {
                    return@withContext SteamWalletLoadResult.SessionRequired
                }
                val transactions = historyHtml?.let(SteamWalletParser::parseTransactions)
                if (summary == null && transactions == null) {
                    return@withContext SteamWalletLoadResult.Failed("Wallet data unavailable")
                }
                SteamWalletLoadResult.Success(
                    SteamWalletSnapshot(
                        accountId = account.id,
                        steamId = account.steamId,
                        balanceText = summary?.balanceText,
                        pendingBalanceText = summary?.pendingBalanceText,
                        countryCode = summary?.countryCode.orEmpty(),
                        currencyCode = summary?.currencyCode.orEmpty(),
                        transactions = transactions
                    )
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Throwable) {
                SteamWalletLoadResult.Failed(error.message)
            }
        }
    }

    private fun fetchAuthenticatedHtml(path: String, steamLoginSecure: String): String? {
        val request = buildSteamStoreRequest(
            path = path,
            query = mapOf("l" to "english"),
            steamLoginSecure = steamLoginSecure
        ).newBuilder()
            .header("User-Agent", MOBILE_USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml")
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        client.newCall(request).execute().use { response ->
            if (response.isRedirect) return null
            if (!response.isSuccessful) {
                throw IllegalStateException("Steam wallet HTTP ${response.code}")
            }
            val body = response.body ?: error("Missing wallet response")
            val source = body.source()
            source.request(MAX_HTML_BYTES + 1)
            check(source.buffer.size <= MAX_HTML_BYTES) { "Wallet response too large" }
            return source.readString(body.contentType()?.charset(Charsets.UTF_8) ?: Charsets.UTF_8)
        }
    }

    companion object {
        private const val MAX_HTML_BYTES = 4L * 1024 * 1024
        const val OFFICIAL_HISTORY_URL = "https://store.steampowered.com/account/history/"
        private const val MOBILE_USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/126.0 Mobile Safari/537.36"
    }
}

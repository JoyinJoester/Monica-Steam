package takagi.ru.monica.steam.wallet

import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.CancellationException
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.wallet.data.SteamWalletService
import takagi.ru.monica.steam.wallet.domain.SteamWalletLoadResult

class SteamWalletServiceIssue17Test {
    @Test fun redirectRequiresSessionAndDoesNotFollowLocationWithCredentials() = runTest {
        var calls = 0
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            calls++
            assertEquals("store.steampowered.com", chain.request().url.host)
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(302)
                .message("Found").header("Location", "https://example.invalid/collect")
                .body("".toResponseBody()).build()
        }.build()
        assertEquals(SteamWalletLoadResult.SessionRequired, SteamWalletService(client).fetchWallet(account()))
        assertEquals(1, calls)
    }

    @Test fun unavailableHistoryDoesNotEraseKnownBalanceOrPretendEmptyTransactions() = runTest {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val accountPage = chain.request().url.encodedPath == "/account/"
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(if (accountPage) 200 else 503).message("Synthetic")
                .body((if (accountPage) "<span id='header_wallet_balance'>US$ 12.34</span>" else "unavailable").toResponseBody())
                .build()
        }.build()
        val result = SteamWalletService(client).fetchWallet(account()) as SteamWalletLoadResult.Success
        assertEquals("US$ 12.34", result.snapshot.balanceText)
        assertEquals(7L, result.snapshot.accountId)
        assertNull(result.snapshot.transactions)
    }

    @Test fun missingAuthenticationDoesNotContactSteam() = runTest {
        val client = OkHttpClient.Builder().addInterceptor { error("Unexpected network request") }.build()
        assertEquals(SteamWalletLoadResult.SessionRequired,
            SteamWalletService(client).fetchWallet(account().copy(accessToken = null, steamLoginSecure = null)))
    }

    @Test fun unrecognisedAccountPageAndUnavailableHistoryDoNotClaimSessionExpired() = runTest {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(if (chain.request().url.encodedPath == "/account/") 200 else 503)
                .message("Synthetic").body("<html>Temporarily unavailable</html>".toResponseBody()).build()
        }.build()
        assertTrue(SteamWalletService(client).fetchWallet(account()) is SteamWalletLoadResult.Failed)
    }

    @Test fun cancellingOptionalHistoryIsNotReportedAsSuccessfulRefresh() = runTest {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            if (chain.request().url.encodedPath == "/account/history/") throw CancellationException("Cancelled")
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("Synthetic")
                .body("<span id='header_wallet_balance'>US$ 12.34</span>".toResponseBody()).build()
        }.build()
        try {
            SteamWalletService(client).fetchWallet(account())
            fail("Cancellation must propagate")
        } catch (_: CancellationException) {
            // The caller owns cancellation, including when only history was pending.
        }
    }

    @Test fun excessiveHtmlFailsExplicitly() = runTest {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(200).message("Synthetic")
                .body("x".repeat(4 * 1024 * 1024 + 1).toResponseBody()).build()
        }.build()
        assertTrue(SteamWalletService(client).fetchWallet(account()) is SteamWalletLoadResult.Failed)
    }

    private fun account() = SteamAccount(
        id = 7, steamId = "76561198000000001", accountName = "Synthetic", displayName = "Synthetic",
        deviceId = "android:test", sharedSecret = "", identitySecret = null, revocationCode = null,
        tokenGid = null, accessToken = "synthetic-token", refreshToken = null,
        steamLoginSecure = "76561198000000001||synthetic-token", rawSteamGuardJson = "{}",
        selected = true, sortOrder = 0, createdAt = 1, updatedAt = 1
    )
}

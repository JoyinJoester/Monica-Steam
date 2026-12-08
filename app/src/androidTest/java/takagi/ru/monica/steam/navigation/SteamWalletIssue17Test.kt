package takagi.ru.monica.steam.navigation

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.flow.first
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertTrue
import takagi.ru.monica.R
import takagi.ru.monica.security.SecurityManager
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.data.*
import takagi.ru.monica.steam.importer.SteamMaFilePayload
import takagi.ru.monica.steam.wallet.data.SteamWalletService
import takagi.ru.monica.steam.wallet.ui.SteamWalletScreen

/** Production account flow and wallet UI; all HTTP responses are intercepted offline. */
class SteamWalletIssue17Test {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()
    private val context get() = m3eFixtureContext(InstrumentationRegistry.getInstrumentation().targetContext)
    private val ownedIds = mutableListOf<Long>()
    private var previousId: Long? = null

    @Before fun seedAccounts() = runBlocking {
        prepareM3eFixture(compose.activity)
        check(context.packageName.endsWith(".issue17"))
        val security = SecurityManager(context)
        if (!security.isMasterPasswordSet()) security.setMasterPassword("Synthetic-Issue17-Only-20261208")
        val dao = SteamDatabase.getDatabase(context).steamAccountDao()
        previousId = dao.getSelected()?.id
        val repository = SteamAccountRepository(dao, security)
        for ((steamId, name) in listOf(FIRST to "Synthetic wallet A", SECOND to "Synthetic wallet B")) {
            check(repository.getAccounts().none { it.steamId == steamId })
            ownedIds += repository.upsertFromMaFile(SteamMaFilePayload(
                steamId, name, name, "", "", null, null, null,
                "offline-fixture", null, "$steamId||offline-fixture", "{}"))
        }
        dao.selectAccount(ownedIds.first())
    }

    @After fun removeOwnedAccounts() = runBlocking {
        val dao = SteamDatabase.getDatabase(context).steamAccountDao()
        ownedIds.forEach { dao.deleteById(it) }
        previousId?.let { dao.selectAccount(it) }
        withTimeout(5000) {
            SteamAccountSourceRepository.get(context).state.first { state ->
                state.accounts.none { it.id in ownedIds }
            }
        }
        Unit
    }

    @Test fun unavailableHistoryKeepsKnownBalanceAndExplicitFailure() {
        mount { account, history ->
            if (history) 503 to "Offline failure" else 200 to summary(account)
        }
        waitForText("US$ 12.34")
        val unavailable = context.getString(R.string.steam_wallet_history_unavailable)
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(unavailable))
        compose.onNodeWithText(unavailable).performScrollTo().assertIsDisplayed()
        capture("wallet-history-unavailable-offline")
    }

    @Test fun switchingAccountCannotPublishDelayedPreviousWallet() {
        val started = AtomicBoolean(false)
        val returned = AtomicBoolean(false)
        val release = CountDownLatch(1)
        try {
            mount { account, history ->
                if (account == FIRST && history) {
                    started.set(true)
                    assertTrue(release.await(15, TimeUnit.SECONDS))
                    returned.set(true)
                }
                200 to if (history) "<table class='wallet_history_table'></table>" else summary(account)
            }
            compose.waitUntil(10000) { started.get() }
            SteamAccountSourceRepository.get(context).selectAccount(ownedIds.last())
            waitForText("US$ 99.99")
            release.countDown()
            compose.waitUntil(10000) { returned.get() }
            compose.waitForIdle()
            compose.onNodeWithText("US$ 99.99").assertExists()
            compose.onNodeWithText("US$ 12.34").assertDoesNotExist()
            compose.onNodeWithText("Synthetic wallet A").assertDoesNotExist()
            capture("wallet-account-b-offline")
        } finally {
            release.countDown()
        }
    }


    @Test fun populatedWalletKeepsHistoryReadableAndReachable() {
        val chinese = InstrumentationRegistry.getArguments().getString("visualLocale") == "zh-CN"
        val title = if (chinese) "星露谷物语与原声音轨组合包" else "Stardew Valley and soundtrack bundle"
        val credit = if(chinese) "钱包充值" else "Funds added to wallet"
        mount { account, history ->
            200 to if (!history) summary(account) else """
                <table class="wallet_history_table">
                <tr class="wallet_table_row"><td class="wht_date">8 Dec 2026</td><td class="wht_items">$title</td><td class="wht_type">Purchase</td><td class="wht_total">US$ 14.99</td><td class="wht_wallet_change">-US$ 14.99</td><td class="wht_wallet_balance">US$ 12.34</td></tr>
                <tr class="wallet_table_row"><td class="wht_date">7 Dec 2026</td><td class="wht_items">$credit</td><td class="wht_type">Wallet credit</td><td class="wht_total">US$ 25.00</td><td class="wht_wallet_change">+US$ 25.00</td><td class="wht_wallet_balance">US$ 27.33</td></tr>
                </table>
            """
        }
        waitForText("US$ 12.34")
        capture("wallet-populated-top")
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(title))
        capture("wallet-populated-history")
        compose.onNodeWithText(title, useUnmergedTree = true).assertIsDisplayed().assertReadableText()
    }

    private fun summary(account: String) =
        "<span id='header_wallet_balance'>US$ ${if (account == FIRST) "12.34" else "99.99"}</span>"

    private fun mount(answer: (String, Boolean) -> Pair<Int, String>) {
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            val cookie = chain.request().header("Cookie").orEmpty()
            val account = if (FIRST in cookie) FIRST else SECOND
            val (code, body) = answer(account, chain.request().url.encodedPath == "/account/history/")
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1).code(code)
                .message("Offline fixture").body(body.toResponseBody()).build()
        }.build()
        val service = SteamWalletService(client)
        compose.setContent { SteamM3eTestTheme { SteamWalletScreen({}, service = service) } }
    }

    private fun waitForText(text: String) {
        compose.waitUntil(10000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        captureM3ePage(name)
    }

    private companion object {
        const val FIRST = "76561198000017001"
        const val SECOND = "76561198000017002"
    }
}

package takagi.ru.monica.steam.wallet

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import takagi.ru.monica.steam.wallet.data.SteamWalletParser
import takagi.ru.monica.steam.wallet.domain.SteamWalletTransactionKind

class SteamWalletParserTest {

    @Test
    fun parseAccountSummary_extractsBalancePendingAndRegion() {
        val html = """
            <html>
              <body>
                <script>var g_Account = {"wallet_country":"CN"};</script>
                <div class="accountData price">
                  <a href="/account/history/">¥ 128.50 (¥ 12.00 Pending)</a>
                </div>
              </body>
            </html>
        """.trimIndent()

        val summary = SteamWalletParser.parseAccountSummary(html)
        assertNotNull(summary)
        assertEquals("¥ 128.50", summary!!.balanceText)
        assertEquals("¥ 12.00 Pending", summary.pendingBalanceText)
        assertEquals("CN", summary.countryCode)
        assertEquals("CNY", summary.currencyCode)
    }

    @Test
    fun parseAccountSummary_rejectsLoginRedirectPage() {
        val html = """
            <html>
              <body>
                <h1>Sign in to Steam</h1>
                <form action="https://store.steampowered.com/login/"></form>
              </body>
            </html>
        """.trimIndent()

        assertTrue(SteamWalletParser.isLoginPage(html))
        assertNull(SteamWalletParser.parseAccountSummary(html))
        assertNull(SteamWalletParser.parseTransactions(html))
    }

    @Test
    fun parseTransactions_parsesStoreMarketCreditAndRefundRows() {
        val html = """
            <html>
              <body>
                <table class="wallet_history_table">
                  <tr class="wallet_table_row">
                    <td class="wht_date">Dec 1, 2026</td>
                    <td class="wht_items">Hades II</td>
                    <td class="wht_type">Purchase</td>
                    <td class="wht_total">¥ 108.00</td>
                    <td class="wht_wallet_change">-¥ 108.00</td>
                    <td class="wht_wallet_balance">¥ 20.50</td>
                  </tr>
                  <tr class="wallet_table_row">
                    <td class="wht_date">Nov 28, 2026</td>
                    <td class="wht_items">Steam Community Market</td>
                    <td class="wht_type">Market Transaction</td>
                    <td class="wht_total">¥ 15.20</td>
                    <td class="wht_wallet_change">+¥ 15.20</td>
                    <td class="wht_wallet_balance">¥ 128.50</td>
                  </tr>
                  <tr class="wallet_table_row">
                    <td class="wht_date">Nov 20, 2026</td>
                    <td class="wht_items">Wallet Credit</td>
                    <td class="wht_type">Funds Added</td>
                    <td class="wht_total">¥ 100.00</td>
                    <td class="wht_wallet_change">+¥ 100.00</td>
                    <td class="wht_wallet_balance">¥ 113.30</td>
                  </tr>
                  <tr class="wallet_table_row">
                    <td class="wht_date">Nov 10, 2026</td>
                    <td class="wht_items">Test Game <span class="wht_refunded">Refunded</span></td>
                    <td class="wht_type">Refund</td>
                    <td class="wht_total">¥ 30.00</td>
                    <td class="wht_wallet_change">+¥ 30.00</td>
                    <td class="wht_wallet_balance">¥ 43.30</td>
                  </tr>
                </table>
              </body>
            </html>
        """.trimIndent()

        val items = SteamWalletParser.parseTransactions(html)
        assertNotNull(items)
        assertEquals(4, items!!.size)
        assertEquals(SteamWalletTransactionKind.STORE_PURCHASE, items[0].kind)
        assertEquals("Hades II", items[0].title)
        assertEquals("-¥ 108.00", items[0].walletChangeText)
        assertEquals("¥ 20.50", items[0].balanceAfterText)

        assertEquals(SteamWalletTransactionKind.MARKET, items[1].kind)
        assertEquals(SteamWalletTransactionKind.CREDIT, items[2].kind)
        assertEquals(SteamWalletTransactionKind.REFUND, items[3].kind)
        assertTrue(items[3].isRefunded)
    }

    @Test
    fun parseTransactions_emptyTableReturnsEmptyListWithoutFakingRows() {
        val html = """<html><body><table class="wallet_history_table"></table></body></html>"""
        val items = SteamWalletParser.parseTransactions(html)
        assertNotNull(items)
        assertTrue(items!!.isEmpty())
    }
}

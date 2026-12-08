package takagi.ru.monica.steam.wallet

import org.junit.Assert.*
import org.junit.Test
import takagi.ru.monica.steam.wallet.data.SteamWalletParser
import takagi.ru.monica.steam.wallet.domain.SteamWalletTransactionKind

class SteamWalletParserIssue17Test {
    @Test fun unknownWalletPageIsNotAnEmptyWallet() {
        assertNull(SteamWalletParser.parseAccountSummary("<html>Service unavailable</html>"))
        assertNull(SteamWalletParser.parseTransactions("<html>Service unavailable</html>"))
        assertEquals(emptyList<Any>(), SteamWalletParser.parseTransactions("<table class='wallet_history_table'></table>"))
    }

    @Test fun balanceAndPendingRemainSeparateWithoutInventingCurrency() {
        val summary = SteamWalletParser.parseAccountSummary("<div class='accountData price'>¥ 123.45 (¥ 6.00 pending)</div>")!!
        assertEquals("¥ 123.45", summary.balanceText)
        assertEquals("¥ 6.00 pending", summary.pendingBalanceText)
        // Yen/yuan and an unqualified dollar sign do not identify a currency.
        assertEquals("", summary.currencyCode)
        assertEquals("", SteamWalletParser.parseAccountSummary("<span id='header_wallet_balance'>$ 20.00</span>")!!.currencyCode)
    }

    @Test fun transactionsPreserveActualTotalAndWalletChange() {
        val transactions = SteamWalletParser.parseTransactions("""
            <table class="wallet_history_table"><tr class="wallet_table_row">
              <td class="wht_date">Dec 1, 2026</td><td class="wht_items">Synthetic Game</td>
              <td class="wht_type">Purchase</td><td class="wht_total">$ 10.00</td>
              <td class="wht_wallet_change">-$ 4.00</td><td class="wht_wallet_balance">$ 6.00</td>
            </tr><tr class="wallet_table_row">
              <td class="wht_date">Dec 2, 2026</td><td class="wht_items">Synthetic Game</td>
              <td class="wht_type">Refund</td><td class="wht_total">$ 10.00</td>
              <td class="wht_wallet_change">+$ 4.00</td>
            </tr></table>
        """)!!
        assertEquals(2, transactions.size)
        assertEquals(SteamWalletTransactionKind.STORE_PURCHASE, transactions[0].kind)
        assertEquals("-$ 4.00", transactions[0].walletChangeText)
        assertEquals("$ 10.00", transactions[0].totalText)
        assertEquals(SteamWalletTransactionKind.REFUND, transactions[1].kind)
        assertTrue(transactions[1].isRefunded)
    }

    @Test fun unrecognisedCountryDoesNotInventUsd() {
        val summary = SteamWalletParser.parseAccountSummary("""
            <script>wallet_country = 'ZZ';</script>
            <span id="header_wallet_balance">12.34</span>
        """)!!
        assertEquals("", summary.currencyCode)
    }
}

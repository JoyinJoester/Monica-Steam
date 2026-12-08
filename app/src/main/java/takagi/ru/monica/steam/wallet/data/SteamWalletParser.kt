package takagi.ru.monica.steam.wallet.data

import org.jsoup.Jsoup
import org.jsoup.nodes.Element
import takagi.ru.monica.steam.community.eligibility.domain.steamCurrencyForCountry
import takagi.ru.monica.steam.store.data.SteamStoreRegionParser
import takagi.ru.monica.steam.wallet.domain.SteamWalletAccountSummary
import takagi.ru.monica.steam.wallet.domain.SteamWalletTransaction
import takagi.ru.monica.steam.wallet.domain.SteamWalletTransactionKind

internal object SteamWalletParser {
    private val LOGIN_FORM = Regex("(?i)<form[^>]+action\\s*=\\s*['\"][^'\"]*/login")
    private val PENDING_REGEX = Regex("(?i)\\(([^()]*pending[^()]*)\\)")

    fun isLoginPage(html: String): Boolean {
        if (html.isBlank()) return false
        val lowered = html.lowercase()
        if ("need_password=1" in lowered) return true
        val text = Jsoup.parse(html).body()?.text().orEmpty().lowercase()
        return "sign in to steam" in text && LOGIN_FORM.containsMatchIn(html)
    }

    fun parseAccountSummary(html: String): SteamWalletAccountSummary? {
        if (html.isBlank() || isLoginPage(html)) return null
        val document = Jsoup.parse(html)
        val rawBalance = document.selectFirst(".accountData.price a, .accountData.price")
            ?.text()
            ?.cleanWhitespace()
            ?.takeIf(String::isNotBlank)
            ?: document.selectFirst("#header_wallet_balance")
                ?.text()
                ?.cleanWhitespace()
                ?.takeIf(String::isNotBlank)

        val pendingFromElement = document.selectFirst(".accountData.pending_balance, .wallet_balance_pending")
            ?.text()
            ?.cleanWhitespace()
            ?.takeIf(String::isNotBlank)
        val pendingFromParenthetical = rawBalance?.let { text ->
            PENDING_REGEX.find(text)?.groupValues?.getOrNull(1)?.cleanWhitespace()
        }
        val cleanedBalance = rawBalance
            ?.replace(PENDING_REGEX, "")
            ?.cleanWhitespace()
            ?.takeIf(String::isNotBlank)

        val countryCode = SteamStoreRegionParser.parseCountryCode(html).orEmpty()
        val explicitCurrency = inferCurrencyFromBalance(cleanedBalance.orEmpty())
        val currencyCode = explicitCurrency.ifBlank {
            // Only regions whose Steam currency is known; a national currency is not
            // necessarily a Steam wallet currency (for example Turkey uses USD).
            if (countryCode in KNOWN_STEAM_CURRENCY_REGIONS) steamCurrencyForCountry(countryCode) else ""
        }

        if (cleanedBalance == null && countryCode.isBlank()) return null
        return SteamWalletAccountSummary(
            balanceText = cleanedBalance,
            pendingBalanceText = pendingFromElement ?: pendingFromParenthetical,
            countryCode = countryCode,
            currencyCode = currencyCode
        )
    }

    fun parseTransactions(html: String): List<SteamWalletTransaction>? {
        if (html.isBlank() || isLoginPage(html)) return null
        val document = Jsoup.parse(html)
        val rows = document.select("tr.wallet_table_row, .wallet_history_table tr.wallet_table_row")
        if (rows.isEmpty()) {
            return if (document.selectFirst(".wallet_history_table") != null) emptyList() else null
        }
        return rows.mapNotNull(::parseRow)
    }

    private fun parseRow(row: Element): SteamWalletTransaction? {
        val dateText = row.selectFirst(".wht_date")?.text()?.cleanWhitespace().orEmpty()
        val itemsText = row.selectFirst(".wht_items")?.text()?.cleanWhitespace().orEmpty()
        val typeText = row.selectFirst(".wht_type")?.text()?.cleanWhitespace().orEmpty()
        val totalText = row.selectFirst(".wht_total")?.text()?.cleanWhitespace().orEmpty()
        val walletChangeText = row.selectFirst(".wht_wallet_change")?.text()?.cleanWhitespace().orEmpty()
        val balanceAfterText = row.selectFirst(".wht_wallet_balance")?.text()?.cleanWhitespace().orEmpty()
        if (dateText.isBlank() && itemsText.isBlank() && totalText.isBlank() && walletChangeText.isBlank()) {
            return null
        }
        val normalized = "$typeText $itemsText".lowercase()
        val refunded = row.selectFirst(".wht_refunded, .wht_item_refunded, .wth_item_refunded") != null ||
            REFUND_WORDS.any(normalized::contains)
        val kind = when {
            refunded -> SteamWalletTransactionKind.REFUND
            MARKET_WORDS.any(normalized::contains) -> SteamWalletTransactionKind.MARKET
            isWalletCredit(normalized, walletChangeText) -> SteamWalletTransactionKind.CREDIT
            "gift" in normalized && "purchase" in normalized -> SteamWalletTransactionKind.GIFT_PURCHASE
            "purchase" in normalized -> SteamWalletTransactionKind.STORE_PURCHASE
            else -> SteamWalletTransactionKind.OTHER
        }
        val title = itemsText.ifBlank { typeText }.ifBlank { dateText }
        return SteamWalletTransaction(
            dateText = dateText,
            title = title,
            typeText = typeText,
            kind = kind,
            walletChangeText = walletChangeText,
            totalText = totalText,
            balanceAfterText = balanceAfterText,
            isRefunded = refunded
        )
    }

    private fun isWalletCredit(normalized: String, walletChangeText: String): Boolean {
        if ("wallet" in normalized && listOf("add", "credit", "redeem", "fund", "code").any(normalized::contains)) {
            return true
        }
        if ("funds added" in normalized) return true
        return walletChangeText.trim().startsWith("+") && "market" !in normalized && "refund" !in normalized
    }

    private fun inferCurrencyFromBalance(text: String): String = when {
        "NT$" in text -> "TWD"
        "HK$" in text -> "HKD"
        "US$" in text -> "USD"
        "S$" in text -> "SGD"
        "A$" in text -> "AUD"
        "NZ$" in text -> "NZD"
        "C$" in text || "CDN$" in text -> "CAD"
        "R$" in text -> "BRL"
        "€" in text -> "EUR"
        "£" in text -> "GBP"
        "₽" in text -> "RUB"
        "₴" in text -> "UAH"
        "₹" in text -> "INR"
        "₩" in text -> "KRW"
        "฿" in text -> "THB"
        "₫" in text -> "VND"
        else -> ""
    }

    private fun String.cleanWhitespace(): String =
        replace('\u00A0', ' ').replace(Regex("\\s+"), " ").trim()

    private val KNOWN_STEAM_CURRENCY_REGIONS = setOf(
        "CN", "US", "GB", "JP", "KR", "HK", "TW", "UA", "IN", "ID", "MY", "PH", "SG", "TH", "VN",
        "BR", "CA", "AU", "NZ", "MX", "CL", "CO", "PE", "ZA", "PK", "BD", "BT", "NP", "LK", "AR", "TR",
        "RU", "PL", "CH", "NO", "SA", "AE", "QA", "IL", "KZ", "KW",
        "AT", "BE", "HR", "CY", "EE", "FI", "FR", "DE", "GR", "IE", "IT", "LV", "LT", "LU", "MT",
        "NL", "PT", "SK", "SI", "ES"
    )
    private val REFUND_WORDS = listOf("refund", "refunded", "chargeback", "reversal")
    private val MARKET_WORDS = listOf("market transaction", "community market")
}

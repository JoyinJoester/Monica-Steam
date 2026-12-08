package takagi.ru.monica.steam.wallet.domain

enum class SteamWalletTransactionKind {
    CREDIT,
    STORE_PURCHASE,
    GIFT_PURCHASE,
    MARKET,
    REFUND,
    OTHER
}

data class SteamWalletTransaction(
    val dateText: String,
    val title: String,
    val typeText: String,
    val kind: SteamWalletTransactionKind,
    val walletChangeText: String,
    val totalText: String,
    val balanceAfterText: String,
    val isRefunded: Boolean = false
)

data class SteamWalletAccountSummary(
    val balanceText: String?,
    val pendingBalanceText: String?,
    val countryCode: String,
    val currencyCode: String
)

data class SteamWalletSnapshot(
    val accountId: Long,
    val steamId: String,
    val balanceText: String?,
    val pendingBalanceText: String?,
    val countryCode: String,
    val currencyCode: String,
    val transactions: List<SteamWalletTransaction>?,
    val fetchedAt: Long = System.currentTimeMillis()
)

sealed interface SteamWalletLoadResult {
    data class Success(val snapshot: SteamWalletSnapshot) : SteamWalletLoadResult
    data object SessionRequired : SteamWalletLoadResult
    data class Failed(val message: String?) : SteamWalletLoadResult
}

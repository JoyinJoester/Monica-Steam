package takagi.ru.monica.steam.market

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.R
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.market.ui.SteamBatchSellSheet
import takagi.ru.monica.steam.token.presentation.SteamInventoryMarketUiState

class SteamBatchSellIssue17Test {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()
    private val stack = SteamInventoryItemStack(SteamInventoryItem(
        appId = 730, contextId = "2", assetId = "synthetic-asset", classId = "synthetic-class", instanceId = "0",
        amount = 1, marketHashName = "Synthetic item", name = "Synthetic item", type = "test", iconUrl = "",
        marketable = true, tradable = true, commodity = false, publisherFeePercent = null
    ), listOf("synthetic-asset"))

    @Test fun refreshAndCollapseAreReachableAndMissingModeCannotSubmit() {
        var bulkRefresh = 0
        var itemRefresh = 0
        var sold = 0
        val state = SteamInventoryMarketUiState(batchQuotes = mapOf(stack.item.stackKey to
            SteamMarketQuote(SteamMarketPrice("$ 1.17", null, 1), emptyList())))
        compose.setContent { MaterialTheme {
            SteamBatchSellSheet(stacks = listOf(stack), wallet = SteamWalletInfo.Fallback,
                marketState = state, canAutoConfirm = false, onDismissRequest = {}, onLoadQuotes = {},
                onRefreshAllQuotes = { bulkRefresh++ }, onRefreshItemQuote = { itemRefresh++ },
                onSell = { _, _ -> sold++ }, onSellSucceeded = {}, onConsumeActionResult = {})
        } }
        compose.onNodeWithText(text(R.string.steam_market_batch_refresh_all)).performScrollTo().performClick()
        assertEquals(1, bulkRefresh)
        compose.onNodeWithContentDescription(text(R.string.steam_market_batch_refresh_item)).performScrollTo().performClick()
        assertEquals(1, itemRefresh)
        compose.onNodeWithText(text(R.string.steam_market_batch_collapse_items)).performScrollTo().performClick()
        compose.onNodeWithText("Synthetic item").assertDoesNotExist()
        compose.onNodeWithText(compose.activity.getString(R.string.steam_market_batch_expand_items, 1)).performScrollTo().performClick()
        compose.onNodeWithText("Synthetic item").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText(text(R.string.steam_market_price_mode_median)).performScrollTo().performClick()
        compose.onNodeWithText(text(R.string.steam_market_verify_and_list)).performScrollTo().assertIsNotEnabled()
        assertEquals(0, sold)
    }

    @Test fun refreshingOneItemDisablesSaleUntilQuoteCompletes() {
        var state by mutableStateOf(SteamInventoryMarketUiState(batchQuotes = mapOf(stack.item.stackKey to
            SteamMarketQuote(SteamMarketPrice("$ 1.17", "$ 1.17", 1), emptyList())),
            batchQuoteRefreshingKeys = setOf(stack.item.stackKey)))
        compose.setContent { MaterialTheme {
            SteamBatchSellSheet(stacks = listOf(stack), wallet = SteamWalletInfo.Fallback,
                marketState = state, canAutoConfirm = false, onDismissRequest = {}, onLoadQuotes = {},
                onSell = { _, _ -> error("Must not sell while refreshing") }, onSellSucceeded = {}, onConsumeActionResult = {})
        } }
        compose.onNodeWithText(text(R.string.steam_market_verify_and_list)).performScrollTo().assertIsNotEnabled()
        compose.runOnIdle { state = state.copy(batchQuoteRefreshingKeys = emptySet()) }
        compose.onNodeWithText(text(R.string.steam_market_verify_and_list)).assertIsEnabled()
    }

    private fun text(id: Int) = compose.activity.getString(id)
}

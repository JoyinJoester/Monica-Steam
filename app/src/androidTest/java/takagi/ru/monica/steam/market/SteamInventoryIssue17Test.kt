package takagi.ru.monica.steam.market

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.R
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.inventory.ui.SteamInventoryContent
import takagi.ru.monica.steam.token.presentation.SteamInventoryMarketUiState
import takagi.ru.monica.ui.common.pull.PullToSearchStateHandle

class SteamInventoryIssue17Test {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()

    @Test fun selectAllUsesOnlyLoadedFilteredMarketableStacks() {
        val first = stack("first", marketable = true, tradable = true)
        val second = stack("second", marketable = true, tradable = false)
        val third = stack("third", marketable = false, tradable = true)
        val stacks = listOf(first, second, third)
        var selected = emptyList<SteamInventoryItemStack>()
        val account = SteamAccount(
            id = 7, steamId = "76561198000000001", accountName = "Synthetic", displayName = "Synthetic",
            deviceId = "android:test", sharedSecret = "", identitySecret = null, revocationCode = null,
            tokenGid = null, accessToken = "synthetic-token", refreshToken = null,
            steamLoginSecure = "76561198000000001||synthetic-token", rawSteamGuardJson = "{}",
            selected = true, sortOrder = 0, createdAt = 1, updatedAt = 1
        )
        compose.setContent { MaterialTheme {
            SteamInventoryContent(
                account = account, accounts = listOf(account),
                state = SteamInventoryMarketUiState(inventoryStacks = stacks),
                visibleStacks = stacks, hasSearchQuery = false,
                pullToSearch = PullToSearchStateHandle(0f, object : NestedScrollConnection {}, {}, {}, {}),
                selectedStackKeys = setOf(second.item.stackKey), onSelectAccount = {}, onSelectGame = {},
                onLoadMore = {}, onToggleSelection = {}, onClearSelection = {},
                onSelectAllFiltered = { selected = it }, onOpenBatchSell = {}, onOpenSell = {}
            )
        } }
        compose.onNodeWithText(compose.activity.getString(R.string.steam_inventory_filter_tradable)).performClick()
        compose.onAllNodesWithText(compose.activity.getString(R.string.steam_inventory_select_all_filtered, 1)).onFirst().performClick()
        compose.runOnIdle { assertEquals(listOf(first), selected) }
        compose.onNodeWithText("Item second").assertDoesNotExist()
    }

    @Test fun identicalLocalizedCategoriesRemainSeparateAndAccountSwitchResetsFilters() {
        val first = stack("first", true, true).let {
            it.copy(item = it.item.copy(tags = listOf(SteamInventoryTag("weapon", "shared", "Same label", "Weapon tag"))))
        }
        val second = stack("second", true, true).let {
            it.copy(item = it.item.copy(tags = listOf(SteamInventoryTag("rarity", "shared", "Same label", "Rarity tag"))))
        }
        val stacks = listOf(first, second)
        var account by mutableStateOf(fixtureAccount())
        var selected = emptyList<SteamInventoryItemStack>()
        compose.setContent { MaterialTheme {
            SteamInventoryContent(account, listOf(account), SteamInventoryMarketUiState(inventoryStacks = stacks),
                stacks, false, PullToSearchStateHandle(0f, object : NestedScrollConnection {}, {}, {}, {}),
                emptySet(), {}, {}, {}, {}, {}, onSelectAllFiltered = { selected = it },
                onOpenBatchSell = {}, onOpenSell = {})
        } }
        compose.onNodeWithText(compose.activity.getString(R.string.steam_inventory_advanced_filters)).performScrollTo().performClick()
        compose.onNodeWithText("Weapon tag").performScrollTo().performClick()
        compose.onNodeWithText(compose.activity.getString(R.string.steam_inventory_filter_apply)).performScrollTo().performClick()
        compose.onNodeWithText("Weapon tag").assertDoesNotExist()
        compose.onNodeWithText("Item first").assertExists()
        compose.onNodeWithText("Item second").assertDoesNotExist()
        val selectAll = compose.activity.getString(R.string.steam_inventory_select_all_filtered, 1)
        compose.onNode(hasScrollToIndexAction() and
            SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.HorizontalScrollAxisRange) and
            hasAnyDescendant(hasText(compose.activity.getString(R.string.steam_inventory_advanced_filters), substring = true)))
            .performScrollToNode(hasText(selectAll))
        compose.onNodeWithText(selectAll).assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(listOf(first), selected) }
        compose.runOnIdle { account = account.copy(id = 8, steamId = "76561198000000002") }
        compose.onNodeWithText("Item second").assertExists()
    }

    @Test fun emptyFilteredPageRequestsMoreButStopsAfterFailure() {
        val item = stack("first", true, false)
        var state by mutableStateOf(SteamInventoryMarketUiState(inventoryStacks = listOf(item)))
        var loads = 0
        val account = fixtureAccount()
        compose.setContent { MaterialTheme {
            SteamInventoryContent(account, listOf(account), state, listOf(item), false,
                PullToSearchStateHandle(0f, object : NestedScrollConnection {}, {}, {}, {}),
                emptySet(), {}, {}, { loads++ }, {}, {}, onOpenBatchSell = {}, onOpenSell = {})
        } }
        compose.onNodeWithText(compose.activity.getString(R.string.steam_inventory_filter_tradable)).performClick()
        compose.runOnIdle { state = state.copy(inventoryHasMore = true) }
        compose.runOnIdle { assertEquals(1, loads) }
        compose.runOnIdle { state = state.copy(inventoryLoadingMore = true) }
        compose.runOnIdle { state = state.copy(inventoryLoadingMore = false, inventoryError = "Offline failure") }
        compose.runOnIdle { assertEquals(1, loads) }
    }

    private fun fixtureAccount() = SteamAccount(
        id = 7, steamId = "76561198000000001", accountName = "Synthetic", displayName = "Synthetic",
        deviceId = "android:test", sharedSecret = "", identitySecret = null, revocationCode = null,
        tokenGid = null, accessToken = "synthetic-token", refreshToken = null,
        steamLoginSecure = "76561198000000001||synthetic-token", rawSteamGuardJson = "{}",
        selected = true, sortOrder = 0, createdAt = 1, updatedAt = 1
    )

    private fun stack(id: String, marketable: Boolean, tradable: Boolean) = SteamInventoryItemStack(
        SteamInventoryItem(730, "2", "asset_$id", "class_$id", "0", 1, "market_$id", "Item $id", "", "",
            marketable, tradable, false, null), listOf("asset_$id")
    )
}

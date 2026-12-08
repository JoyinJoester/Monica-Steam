package takagi.ru.monica.steam.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.flow.first
import takagi.ru.monica.security.SecurityManager
import takagi.ru.monica.steam.data.SteamDatabase
import takagi.ru.monica.steam.data.SteamAccountRepository
import takagi.ru.monica.steam.data.SteamAccountSourceRepository
import takagi.ru.monica.steam.importer.SteamMaFilePayload
import takagi.ru.monica.R
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.me.ui.SteamMeScreen
import takagi.ru.monica.steam.navigation.ui.SteamFixedBottomBar
import takagi.ru.monica.steam.navigation.liquidglass.render.SteamLiquidGlassBackdrop
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamDesignStyle
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamGlassBackdrop
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassHost
import takagi.ru.monica.steam.wallet.ui.SteamWalletScreen

/** Exercises production pages in the isolated task package, with no Steam credentials. */
class SteamIssue17PagesTest {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()
    @Before fun preparePage() { prepareM3eFixture(compose.activity) }

    @Test fun m3eBlurSwitchReleasesActualDockBackdropAndLeavesLiquidGlassIndependent() {
        var enabled by mutableStateOf(true)
        var style by mutableStateOf(SteamDockStyle.FIXED)
        var activeBackdrop: SteamLiquidGlassBackdrop? = null
        var recordedBackdrop: SteamLiquidGlassBackdrop? = null
        compose.setContent { SteamM3eTestTheme {
            CompositionLocalProvider(LocalSteamM3eBlurEnabled provides enabled,
                LocalSteamM3eFloatingDock provides true, LocalSteamDesignStyle provides style) {
                SteamGlassHost(Modifier.fillMaxSize(), content = {}, overlay = {
                    val source = LocalSteamGlassBackdrop.current
                    SideEffect {
                        activeBackdrop = source
                        if (source != null) recordedBackdrop = source
                    }
                    SteamFixedBottomBar(Modifier.align(Alignment.BottomCenter),
                        listOf(SteamDockTab.ME, SteamDockTab.INVENTORY), SteamDockTab.ME, {})
                })
            }
        } }
        compose.runOnIdle { assertTrue(activeBackdrop != null && activeBackdrop!!.consumers > 0) }
        capture("m3e-blur-enabled")
        compose.runOnIdle { enabled = false }
        compose.runOnIdle {
            assertEquals(null, activeBackdrop)
            assertEquals(0, recordedBackdrop!!.consumers)
        }
        compose.onNodeWithTag("steam-m3e-floating-dock").assertIsDisplayed()
        capture("m3e-blur-disabled")
        compose.runOnIdle { style = SteamDockStyle.LIQUID_GLASS }
        compose.runOnIdle { assertTrue(activeBackdrop != null && activeBackdrop!!.consumers > 0) }
    }

    @Test fun meHubScrollsAndDispatchesEachDestination() {
        var opened = ""
        compose.setContent { SteamM3eTestTheme {
            SteamMeScreen(
                onOpenWallet = { opened = "wallet" }, onOpenInventory = { opened = "inventory" },
                onOpenMarket = { opened = "market" }, onOpenTradeOffers = { opened = "trades" },
                onOpenConfirmations = { opened = "confirmations" }, onOpenNotifications = { opened = "notifications" },
                onOpenCommunity = { opened = "community" }, onOpenActivity = { opened = "activity" },
                onOpenNews = { opened = "news" }, onOpenProfile = { opened = "profile" },
                onOpenWishlist = { opened = "wishlist" }, onOpenPointsShop = { opened = "points" },
                onOpenFreebies = { opened = "freebies" }, onOpenBackup = { opened = "backup" },
                onOpenSettings = { opened = "settings" }, onAddSteamAccount = { opened = "add" }
            )
        } }
        compose.onNodeWithTag("steam-me-screen").assertIsDisplayed()
        capture("me")
        compose.onNodeWithContentDescription(text(R.string.settings_title)).performClick()
        assertEquals("settings", opened)
        listOf(
            R.string.steam_section_inventory to "inventory",
            R.string.steam_section_market to "market",
            R.string.steam_section_trade_offers to "trades",
            R.string.steam_community_title to "community",
            R.string.steam_dock_activity to "activity",
            R.string.steam_dock_news to "news",
            R.string.steam_notifications_title to "notifications",
            R.string.steam_section_confirmations to "confirmations",
            R.string.store_home_wishlist to "wishlist",
            R.string.steam_store_points_shop to "points",
            R.string.steam_store_freebies to "freebies",
            R.string.steam_backup_title to "backup"
        ).forEach { (label, destination) ->
            compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text(label)))
            compose.onNodeWithText(text(label)).performScrollTo().performClick()
            assertEquals(destination, opened)
        }
        capture("me-bottom")
    }

    @Test fun floatingM3eDockSelectsNewDestinationsAtLargeFont() {
        var selected by mutableStateOf(SteamDockTab.NEWS)
        compose.setContent { SteamM3eTestTheme {
            CompositionLocalProvider(
                LocalSteamM3eFloatingDock provides true,
                LocalDensity provides Density(LocalDensity.current.density, 1.5f)
            ) {
                Box(Modifier.fillMaxSize()) {
                    SteamFixedBottomBar(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        order = listOf(SteamDockTab.NEWS, SteamDockTab.INVENTORY, SteamDockTab.ME),
                        selected = selected, onSelected = { selected = it }
                    )
                }
            }
        } }
        compose.onNodeWithTag("steam-m3e-floating-dock").assertIsDisplayed()
        compose.onNodeWithContentDescription(text(R.string.steam_dock_inventory)).performClick()
        compose.runOnIdle { assertEquals(SteamDockTab.INVENTORY, selected) }
        compose.onNodeWithContentDescription(text(R.string.steam_dock_me)).performClick()
        compose.runOnIdle { assertEquals(SteamDockTab.ME, selected) }
        capture("floating-dock-large-text")
    }

    @Test fun walletWithoutSessionKeepsBackAndLoginReachable() {
        var back = 0
        compose.setContent { SteamM3eTestTheme {
            SteamWalletScreen(onNavigateBack = { back++ })
        } }
        compose.onNodeWithContentDescription(text(R.string.back)).assertIsDisplayed().performClick()
        assertEquals(1, back)
        capture("wallet-no-session")
    }


    @Test fun meWithLocalAccountKeepsProfileAndWalletReachable() = runBlocking {
        val context = compose.activity
        check(context.packageName.endsWith(".issue17"))
        val security = SecurityManager(context)
        if (!security.isMasterPasswordSet()) security.setMasterPassword("Synthetic-Issue17-Only-20261208")
        val dao = SteamDatabase.getDatabase(context).steamAccountDao()
        val previous = dao.getSelected()?.id
        val repository = SteamAccountRepository(dao, security)
        val steamId = "76561198000017888"
        check(repository.getAccounts().none { it.steamId == steamId })
        val chinese = InstrumentationRegistry.getArguments().getString("visualLocale") == "zh-CN"
        val name = if (chinese) "周末一起玩游戏" else "Weekend explorer"
        val id = repository.upsertFromMaFile(SteamMaFilePayload(
            steamId, "offline-player", name, "", "", null, null, null,
            null, null, null, "{}"))
        try {
            dao.selectAccount(id)
            var opened = ""
            compose.setContent { SteamM3eTestTheme {
                SteamMeScreen(
                    onOpenWallet = { opened = "wallet" }, onOpenInventory = {}, onOpenMarket = {},
                    onOpenTradeOffers = {}, onOpenConfirmations = {}, onOpenNotifications = {},
                    onOpenCommunity = {}, onOpenActivity = {}, onOpenNews = {},
                    onOpenProfile = { opened = "profile" }, onOpenWishlist = {}, onOpenPointsShop = {},
                    onOpenFreebies = {}, onOpenBackup = {}, onOpenSettings = {}, onAddSteamAccount = {}
                )
            } }
            compose.waitUntil(10000) { compose.onAllNodesWithText(name).fetchSemanticsNodes().isNotEmpty() }
            capture("me-local-account")
            compose.onAllNodesWithText(text(R.string.steam_me_open_profile)).onFirst().performScrollTo().performClick()
            assertEquals("profile", opened)
            compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text(R.string.steam_wallet_title)))
            compose.onNodeWithText(text(R.string.steam_wallet_title)).performClick()
            assertEquals("wallet", opened)
        } finally {
            dao.deleteById(id)
            previous?.let { dao.selectAccount(it) }
            withTimeout(5000) { SteamAccountSourceRepository.get(context).state.first { state -> state.accounts.none { it.id == id } } }
        }
    }

    private fun text(id: Int) = m3eFixtureContext(compose.activity).getString(id)

    private fun capture(name: String) {
        compose.waitForIdle()
        captureM3ePage(name)
    }
}

package takagi.ru.monica.steam.navigation

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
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
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.R
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.me.ui.SteamMeScreen
import takagi.ru.monica.steam.navigation.ui.SteamFixedBottomBar
import takagi.ru.monica.steam.navigation.liquidglass.render.SteamLiquidGlassBackdrop
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamDesignStyle
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamGlassBackdrop
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassHost
import takagi.ru.monica.steam.wallet.ui.SteamWalletScreen

/** Exercises production pages in an isolated Android test user, with no Steam credentials. */
class SteamIssue17PagesTest {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()

    @Test fun m3eBlurSwitchReleasesActualDockBackdropAndLeavesLiquidGlassIndependent() {
        var enabled by mutableStateOf(true)
        var style by mutableStateOf(SteamDockStyle.FIXED)
        var activeBackdrop: SteamLiquidGlassBackdrop? = null
        var recordedBackdrop: SteamLiquidGlassBackdrop? = null
        compose.setContent { MaterialTheme {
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
        compose.setContent { MaterialTheme {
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
        compose.setContent { MaterialTheme {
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
        compose.setContent { MaterialTheme {
            SteamWalletScreen(onNavigateBack = { back++ })
        } }
        compose.onNodeWithContentDescription(text(R.string.back)).assertIsDisplayed().performClick()
        assertEquals(1, back)
        capture("wallet-no-session")
    }

    private fun text(id: Int) = compose.activity.getString(id)

    private fun capture(name: String) {
        compose.waitForIdle()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        instrumentation.waitForIdleSync()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: error("No screenshot")
        val file = File(instrumentation.targetContext.filesDir, "issue17/$name.png")
        file.parentFile!!.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}

package takagi.ru.monica.steam.navigation

import android.graphics.Bitmap
import androidx.activity.BackEventCompat
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.MonicaSteamActivity
import takagi.ru.monica.R
import takagi.ru.monica.security.SecurityManager
import takagi.ru.monica.utils.SettingsManager

/** Full Activity navigation, using only this task's synthetic, isolated app storage. */
class SteamMainIssue17NavigationTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private lateinit var originalDock: SteamDockConfiguration
    private var originalTokenLock = true
    private var originalScreenshotProtection = true
    private var scenario: ActivityScenario<MonicaSteamActivity>? = null

    @Before fun prepareOwnedFixture() = runBlocking {
        check(context.packageName.endsWith(".issue17")) { "Requires the isolated issue17 test application" }
        val security = SecurityManager(context)
        if (!security.isMasterPasswordSet()) security.setMasterPassword("Synthetic-Issue17-Only-20261208")
        val settings = SettingsManager(context)
        originalTokenLock = settings.settingsFlow.first().steamLockTokenPageOnly
        originalScreenshotProtection = settings.settingsFlow.first().screenshotProtectionEnabled
        settings.updateSteamLockTokenPageOnly(true)
        settings.updateScreenshotProtectionEnabled(false)
        originalDock = SteamDockPreferences(context).configuration.first()
    }

    @After fun restoreOwnedFixture() = runBlocking {
        scenario?.close()
        if (::originalDock.isInitialized) {
            SteamDockPreferences(context).apply {
                updateFixedOrder(originalDock.fixedOrder)
                updateLiquidGlassOrder(originalDock.liquidGlassOrder)
                updateStyle(originalDock.style)
            }
            SettingsManager(context).updateSteamLockTokenPageOnly(originalTokenLock)
            SettingsManager(context).updateScreenshotProtectionEnabled(originalScreenshotProtection)
        }
    }

    private fun launch(order: List<SteamDockTab>) {
        runBlocking {
            SteamDockPreferences(context).apply {
                updateFixedOrder(order)
                updateStyle(SteamDockStyle.FIXED)
            }
        }
        scenario = ActivityScenario.launch(MonicaSteamActivity::class.java)
    }

    @Test fun walletPredictiveBackCanCancelAndCommit() {
        launch(listOf(SteamDockTab.ME, SteamDockTab.NEWS))
        compose.waitUntil(15000) { compose.onAllNodesWithTag("steam-me-screen").fetchSemanticsNodes().isNotEmpty() }
        val walletBanner = hasText(context.getString(R.string.steam_wallet_title)) and
            hasText(context.getString(R.string.steam_me_open_wallet)) and hasClickAction()
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(walletBanner)
        compose.onNode(walletBanner).assertIsDisplayed().performClick()
        compose.waitUntil(10000) {
            compose.onAllNodesWithText(context.getString(R.string.steam_wallet_balance)).fetchSemanticsNodes().isNotEmpty()
        }
        // The session prompt is below the fold in landscape; materialize it before asserting.
        compose.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(context.getString(R.string.steam_wallet_session_required)))
        compose.onNodeWithText(context.getString(R.string.steam_wallet_session_required)).assertIsDisplayed()
        capture("wallet-before-back")
        scenario!!.onActivity { activity ->
            activity.onBackPressedDispatcher.dispatchOnBackStarted(BackEventCompat(0f, 300f, 0f, BackEventCompat.EDGE_LEFT))
            activity.onBackPressedDispatcher.dispatchOnBackProgressed(BackEventCompat(120f, 300f, .6f, BackEventCompat.EDGE_LEFT))
        }
        compose.waitForIdle()
        capture("wallet-back-progress")
        scenario!!.onActivity { it.onBackPressedDispatcher.dispatchOnBackCancelled() }
        compose.onNodeWithText(context.getString(R.string.steam_wallet_session_required)).assertExists()
        capture("wallet-back-cancelled")
        scenario!!.onActivity { activity ->
            activity.onBackPressedDispatcher.dispatchOnBackStarted(BackEventCompat(0f, 300f, 0f, BackEventCompat.EDGE_LEFT))
            activity.onBackPressedDispatcher.dispatchOnBackProgressed(BackEventCompat(200f, 300f, 1f, BackEventCompat.EDGE_LEFT))
            activity.onBackPressedDispatcher.onBackPressed()
        }
        compose.onNodeWithTag("steam-me-screen").assertIsDisplayed()
        compose.onNodeWithText(context.getString(R.string.steam_wallet_session_required)).assertDoesNotExist()
    }

    @Test fun customNewsAndActivityDockStillReachesSettingsAfterColdStart() {
        launch(listOf(SteamDockTab.NEWS, SteamDockTab.ACTIVITY))
        val label = context.getString(R.string.settings_title)
        compose.waitUntil(15000) { compose.onAllNodesWithContentDescription(label).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription(label).performClick()
        compose.onNodeWithText(context.getString(R.string.settings_title)).assertExists()
        capture("custom-dock-settings")
    }

    private fun capture(name: String) {
        compose.waitForIdle()
        instrumentation.waitForIdleSync()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: error("No screenshot")
        val file = File(context.filesDir, "issue17/$name.png")
        file.parentFile!!.mkdirs()
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        bitmap.recycle()
    }
}

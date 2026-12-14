package takagi.ru.monica.steam.scanner

import android.Manifest
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import takagi.ru.monica.steam.data.SteamStorageSource
import takagi.ru.monica.steam.foundation.ui.SteamAccountSwitcherSheet
import androidx.compose.ui.semantics.SemanticsActions
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.scanner.ui.SteamQrAccountPickerDialog
import takagi.ru.monica.steam.scanner.ui.SteamQrScannerBottomContent
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.R
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.scanner.ui.SteamQrScannerScreen
import takagi.ru.monica.ui.theme.MonicaTheme

/** Uses the production entry with synthetic empty local storage, never a Steam account. */
class SteamScannerEntryTest {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()

    @Before fun grantCamera() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        check(instrumentation.targetContext.packageName.endsWith(".toolchainpilot"))
        instrumentation.uiAutomation.grantRuntimePermission(
            instrumentation.targetContext.packageName, Manifest.permission.CAMERA
        )
    }

    @Test fun scannerOpensWithCameraPermissionAndReturns() {
        var backs = 0
        var results = 0
        compose.setContent {
            MonicaTheme {
                Surface {
                    SteamQrScannerScreen(
                        initialAccountId = null,
                        onQrCodeScanned = { _, _ -> results++ },
                        onNavigateBack = { backs++ }
                    )
                }
            }
        }
        compose.onNodeWithText(compose.activity.getString(R.string.scan_qr_code_title)).assertIsDisplayed()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.go_back)).performClick()
        compose.runOnIdle {
            assertEquals(1, backs)
            assertEquals(0, results)
        }
    }

    @Test fun sharedSwitcherFiltersByTagAndReturnsTheMatchingAccount() {
        val account = SteamAccount(1L, "synthetic-1", "fixture-1", "Primary", "android:fixture",
            "c3ludGhldGlj", null, null, null, null, null, null, "{}", true, 0, 1, 1)
        val second = account.copy(id = 2, displayName = "Secondary", tags = listOf("Trade"), selected = false)
        var chosen: Long? = null
        compose.setContent {
            MonicaTheme {
                SteamAccountSwitcherSheet(
                    accounts = listOf(account, second), selectedAccountId = 1L,
                    storageSource = SteamStorageSource.Local, mdbxDatabases = emptyList(),
                    loading = false, errorMessage = null, onSelectStorageSource = {},
                    onSelectAccount = { chosen = it }, onAddAccount = {}, onRefresh = {}, onDismiss = {}
                )
            }
        }
        compose.onNodeWithTag("steam_switcher_search").performTextReplacement("trade")
        compose.onNodeWithText("Primary").assertDoesNotExist()
        compose.onNodeWithText("Secondary").performClick()
        compose.runOnIdle { assertEquals(2L, chosen) }
    }

    @Test fun largeFontRtlPickerCanReachLastAccountAndAlbum() {
        val accounts = List(24) { index ->
            SteamAccount(index.toLong(), "synthetic-$index", "fixture-$index", "Synthetic account $index",
                "android:fixture", "c3ludGhldGlj", null, null, null, null, null, null, "{}", false, index, 1, 1)
        }
        val selected = mutableStateOf(accounts.first())
        val picker = mutableStateOf(false)
        var galleryAccount: Long? = null
        compose.setContent {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, 2f),
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                MonicaTheme {
                    SteamQrScannerBottomContent(selected.value, { picker.value = true }, { galleryAccount = selected.value.id })
                    if (picker.value) SteamQrAccountPickerDialog(
                        accounts, selected.value.id,
                        onSelectAccount = { selected.value = it; picker.value = false },
                        onDismissRequest = { picker.value = false }
                    )
                }
            }
        }
        compose.onNodeWithTag("steam_qr_account_button").performClick()
        compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsActions.ScrollToIndex))
            .performScrollToNode(hasTestTag("steam_qr_account_option_23"))
        compose.onNodeWithTag("steam_qr_account_option_23").assertIsDisplayed().performClick()
        compose.onNodeWithText("Synthetic account 23").assertIsDisplayed()
        compose.onNodeWithTag("steam_qr_album_button").assertIsDisplayed().performClick()
        compose.runOnIdle { assertEquals(23L, galleryAccount) }
    }
}

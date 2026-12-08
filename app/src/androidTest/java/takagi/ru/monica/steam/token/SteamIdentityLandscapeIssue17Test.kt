package takagi.ru.monica.steam.token

import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.assertEquals
import takagi.ru.monica.R
import takagi.ru.monica.data.Language
import takagi.ru.monica.ui.screens.LanguageSelectionDialog
import takagi.ru.monica.steam.SteamComposeFixtureActivity
import takagi.ru.monica.steam.token.identity.ui.SteamIdentityInfoCard

class SteamIdentityLandscapeIssue17Test {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()

    @Test fun friendCodeDetailsScrollInLandscapeWithLargeText() {
        compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        compose.waitUntil(5000) {
            compose.activity.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        }
        compose.setContent { MaterialTheme {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.5f)) {
                Box(Modifier.fillMaxSize()) { SteamIdentityInfoCard("76561198000000001") }
            }
        } }
        compose.onNodeWithText(compose.activity.getString(R.string.steam_identity_friend_code)).performClick()
        compose.onNodeWithText("76561198000000001").performScrollTo().assertIsDisplayed()
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: error("No screenshot")
        File(instrumentation.targetContext.filesDir, "issue17-identity-landscape.png").outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        bitmap.recycle()
    }

    @Test fun languageDialogCanReachLastOptionInLandscape() {
        compose.activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        compose.waitUntil(5000) {
            compose.activity.resources.configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        }
        var selected: Language? = null
        compose.setContent { MaterialTheme {
            CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, 1.5f)) {
                LanguageSelectionDialog(Language.values().first(), { selected = it }, {})
            }
        } }
        // Scroll the actual dialog, then activate its last radio control.
        compose.onAllNodes(isSelectable()).onLast().performScrollTo().performClick()
        compose.runOnIdle { assertEquals(Language.values().last(), selected) }
    }
}

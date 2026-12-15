package takagi.ru.monica.steam

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import takagi.ru.monica.R
import takagi.ru.monica.data.Language
import takagi.ru.monica.steam.foundation.ui.SteamListFilterChip
import takagi.ru.monica.steam.navigation.SteamDockStyle
import takagi.ru.monica.ui.components.LocalExpansionAnimationsEnabled
import takagi.ru.monica.ui.components.MonicaExpandableContent
import takagi.ru.monica.ui.components.MonicaScrollableLazyColumn
import takagi.ru.monica.ui.components.OutlinedTextField
import takagi.ru.monica.ui.password.TopActionsMenuItem
import takagi.ru.monica.ui.screens.LanguageSelectionDialog
import takagi.ru.monica.ui.screens.MonicaSteamSharedSettingsHost
import takagi.ru.monica.ui.screens.SettingsScreenMode
import takagi.ru.monica.ui.screens.SteamSettingsAdditionalGroup
import takagi.ru.monica.ui.screens.buildMonicaSteamSettingsHomeSections
import takagi.ru.monica.utils.SettingsManager
import takagi.ru.monica.viewmodel.SettingsViewModel

class SteamSharedComponentsTest {
    @get:Rule val compose = createAndroidComposeRule<SteamComposeFixtureActivity>()

    @Test fun accountListWrapsShortContentAndDragsToLastAccount() {
        var count by mutableStateOf(1)
        compose.setContent {
            MaterialTheme {
                MonicaScrollableLazyColumn(Modifier.heightIn(max = 240.dp).testTag("accounts")) {
                    items(count) { index -> Text("Account $index", Modifier.height(48.dp)) }
                }
            }
        }
        compose.onNodeWithTag("accounts").assertHeightIsEqualTo(48.dp)
        val scrollbar = compose.onNodeWithTag("expressive_list_scrollbar")
        scrollbar.assertDoesNotExist()
        compose.runOnIdle { count = 80 }
        scrollbar.performTouchInput {
            swipe(Offset(center.x, 1f), Offset(center.x, height.toFloat() - 1f), 500)
        }
        compose.onNodeWithText("Account 79").assertIsDisplayed()
        compose.runOnIdle { count = 1 }
        scrollbar.assertDoesNotExist()
        compose.onNodeWithText("Account 0").assertIsDisplayed()
    }

    @Test fun languageDialogTracksSelectionAndReturnsToSystem() {
        var language by mutableStateOf(Language.SYSTEM)
        compose.setContent {
            MaterialTheme { LanguageSelectionDialog(language, { language = it }, {}) }
        }
        for (option in Language.entries.reversed()) {
            val tag = "language_option_${option.name}"
            compose.onNodeWithTag("language_options").performScrollToNode(hasTestTag(tag))
            compose.onNodeWithTag(tag).performClick().assertIsSelected()
            compose.runOnIdle { assertEquals(option, language) }
        }
    }

    @Test fun controlledFieldReflectsFilteringAndExternalReset() {
        var value by mutableStateOf("")
        compose.setContent {
            MaterialTheme {
                OutlinedTextField(value, { value = it.filter(Char::isDigit) }, saveTextState = false)
            }
        }
        compose.waitUntil(5_000) { compose.activity.hasWindowFocus() }
        val field = compose.onNode(hasSetTextAction())
        field.performTextReplacement("12xyz34")
        field.assertTextEquals("1234")
        compose.runOnIdle { value = "" }
        field.assertTextEquals("")
    }

    @Test fun menuHonoursDisabledItemsAndTogglesReducedMotionContent() {
        var expanded by mutableStateOf(false)
        compose.setContent {
            MaterialTheme {
                CompositionLocalProvider(LocalExpansionAnimationsEnabled provides false) {
                    Column {
                        TopActionsMenuItem({ Text("Disabled") }, { error("Disabled action") }, enabled = false)
                        SteamListFilterChip(selected = expanded, onClick = { expanded = !expanded }, label = { Text("Toggle") })
                        MonicaExpandableContent(expanded) { Text("Details") }
                    }
                }
            }
        }
        compose.onNodeWithText("Disabled").assertIsNotEnabled().performTouchInput { click() }
        compose.onNodeWithText("Toggle").performTouchInput { click() }
        compose.onNodeWithText("Details").assertIsDisplayed()
        compose.onNodeWithText("Toggle").performTouchInput { click() }
        compose.onNodeWithText("Details").assertDoesNotExist()
    }

    @Test fun settingsSearchFiltersRealEntriesAndRestoresHomeScroll() {
        val homeScroll = ScrollState(0)
        showSettings(SettingsManager(compose.activity), homeScroll, SettingsScreenMode.COMPACT_HOME)
        val masterPassword = compose.onNodeWithText(compose.activity.getString(R.string.master_password_and_locking))
        val search = compose.onNodeWithTag("settings_search_fab")
        masterPassword.assertExists()
        runBlocking { homeScroll.scrollTo(120) }
        compose.runOnIdle { assertEquals(120, homeScroll.value) }
        search.performClick()
        val input = compose.onNodeWithTag("settings_search_input")
        input.performTextInput(compose.activity.getString(R.string.haptic_strength))
        compose.onNodeWithText(compose.activity.getString(R.string.steam_settings_navigation_title))
            .assertIsDisplayed()
        masterPassword.assertDoesNotExist()
        compose.onNodeWithTag("settings_search_close").performClick()
        search.assertIsDisplayed()
        masterPassword.assertExists()
        compose.runOnIdle { assertEquals(120, homeScroll.value) }
        search.performClick()
        input.assert(SemanticsMatcher.expectValue(SemanticsProperties.EditableText, AnnotatedString("")))
        compose.runOnIdle { compose.activity.onBackPressedDispatcher.onBackPressed() }
        search.assertIsDisplayed()
    }

    @Test fun hapticSettingsPersistAndRestoreLastEnabledStrength() {
        val manager = SettingsManager(compose.activity)
        val original = runBlocking { manager.settingsFlow.first() }
        fun awaitSaved(enabled: Boolean) = runBlocking {
            withTimeout(5_000) {
                manager.settingsFlow.first { it.hapticFeedbackEnabled == enabled && it.hapticFeedbackStrength == 2 }
            }
        }
        try {
            runBlocking { manager.updateHapticFeedbackStrength(1) }
            showSettings(manager, ScrollState(0), SettingsScreenMode.ADDITIONAL)
            val slider = compose.onNodeWithTag("haptic_strength_slider")
            val toggle = compose.onNodeWithText(compose.activity.getString(R.string.haptic_feedback))
            slider.performScrollTo().performSemanticsAction(SemanticsActions.SetProgress) { it(2f) }
            awaitSaved(true)
            slider.performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
            awaitSaved(false)
            toggle.assertIsOff().performScrollTo().performClick()
            awaitSaved(true)
            toggle.assertIsOn()
            slider.assertRangeInfoEquals(ProgressBarRangeInfo(2f, 0f..2f, 1))
        } finally {
            runBlocking {
                manager.updateHapticFeedbackStrength(original.hapticFeedbackStrength)
                manager.updateHapticFeedbackEnabled(original.hapticFeedbackEnabled)
            }
        }
    }

    private fun showSettings(manager: SettingsManager, scroll: ScrollState, mode: SettingsScreenMode) {
        val context = compose.activity
        val viewModel = SettingsViewModel(manager)
        val sections = buildMonicaSteamSettingsHomeSections(
            context = context,
            screenshotProtectionEnabled = true,
            onScreenshotProtectionChange = {},
            onOpenMasterPassword = {},
            onOpenDataManagement = {},
            onOpenAppearance = {},
            onOpenNavigation = {},
            onOpenSteamExperience = {},
            onOpenNotifications = {},
        )
        compose.setContent {
            MaterialTheme {
                val settings by viewModel.settings.collectAsState()
                MonicaSteamSharedSettingsHost(
                    settings = settings,
                    settingsManager = manager,
                    settingsViewModel = viewModel,
                    scrollState = scroll,
                    screenMode = mode,
                    screenTitle = null,
                    onNavigateBack = {},
                    onOpenMaFileTransfer = {},
                    onOpenWebDavBackup = {},
                    onOpenMdbx = {},
                    onOpenDock = {},
                    onOpenColors = {},
                    designStyle = SteamDockStyle.FIXED,
                    onOpenDesignStyle = {},
                    onOpenMasterPasswordLocking = {},
                    onOpenPlus = {},
                    onOpenDeveloper = {},
                    onOpenExtensions = {},
                    onOpenNetworkOptimization = {},
                    onOpenStoreHints = {},
                    onOpenDataManagement = {},
                    onOpenAppearance = {},
                    onOpenSteamFeatures = {},
                    compactHomeSections = sections,
                    additionalGroup = SteamSettingsAdditionalGroup.NAVIGATION,
                    showNavigationBack = false,
                    modifier = Modifier.height(480.dp),
                    context = context,
                )
            }
        }
    }
}

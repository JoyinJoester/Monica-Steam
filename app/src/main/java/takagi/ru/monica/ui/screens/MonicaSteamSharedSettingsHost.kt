package takagi.ru.monica.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.ScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Vibration
import takagi.ru.monica.ui.components.HapticStrengthControl
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import takagi.ru.monica.R
import takagi.ru.monica.data.AppSettings
import takagi.ru.monica.data.InterfaceScale
import takagi.ru.monica.data.ProgressBarStyle
import takagi.ru.monica.steam.navigation.SteamDockStyle
import takagi.ru.monica.steam.navigation.SteamDockTab
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.links.ui.SteamLinkHandlingSettingsEntry
import takagi.ru.monica.steam.quickaccess.SteamQuickAccessInstaller
import takagi.ru.monica.steam.foundation.ui.SteamUiScalePreferences
import takagi.ru.monica.steam.foundation.ui.SteamAvatarShapeOption
import takagi.ru.monica.steam.foundation.ui.SteamAvatarShapePreferences
import takagi.ru.monica.steam.foundation.translation.SteamTranslationSettingsEntry
import takagi.ru.monica.steam.network.optimization.ui.components.SteamNetworkOptimizationPullCard
import takagi.ru.monica.steam.network.optimization.ui.components.SteamNetworkOptimizationPullMaxDistance
import takagi.ru.monica.steam.network.optimization.ui.components.SteamNetworkOptimizationPullTriggerDistance
import takagi.ru.monica.steam.store.hints.ui.SteamStoreHintSettingsEntry
import takagi.ru.monica.utils.SettingsManager
import takagi.ru.monica.viewmodel.SettingsViewModel

/**
 * Steam-only adapter around Monica's native settings surface.
 * The adapter keeps Steam backup/MDBX as the only product-specific data actions
 * while the shared screen remains unchanged for the main Monica application.
 */
@Composable
internal fun MonicaSteamSharedSettingsHost(
    settings: AppSettings,
    settingsManager: SettingsManager,
    settingsViewModel: SettingsViewModel,
    scrollState: ScrollState,
    screenMode: SettingsScreenMode,
    screenTitle: String?,
    onNavigateBack: () -> Unit,
    onOpenMaFileTransfer: () -> Unit,
    onOpenWebDavBackup: () -> Unit,
    onOpenMdbx: () -> Unit,
    onOpenDock: () -> Unit,
    onOpenColors: () -> Unit,
    designStyle: SteamDockStyle,
    onOpenDesignStyle: () -> Unit,
    onOpenMasterPasswordLocking: () -> Unit,
    onOpenPlus: () -> Unit,
    onOpenDeveloper: () -> Unit,
    onOpenExtensions: () -> Unit,
    onOpenNetworkOptimization: () -> Unit,
    onOpenStoreHints: () -> Unit,
    onOpenTranslation: () -> Unit = {},
    onOpenDataManagement: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenSteamFeatures: () -> Unit,
    compactHomeSections: List<SettingsNavigationSection> = emptyList(),
    compactHomeColumns: Int = 1,
    additionalGroup: SteamSettingsAdditionalGroup = SteamSettingsAdditionalGroup.NONE,
    showNavigationBack: Boolean,
    modifier: Modifier,
    context: Context
) {
    val uiScalePreferences = remember(context) { SteamUiScalePreferences(context) }
    val currentUiScale by uiScalePreferences.scale.collectAsState(
        initial = InterfaceScale.DEFAULT_PERCENT
    )
    val avatarShapePreferences = remember(context) { SteamAvatarShapePreferences(context) }
    val currentPlainAvatarShape by avatarShapePreferences.plainShape.collectAsState(
        initial = SteamAvatarShapeOption.SQUARE
    )
    val currentFramedAvatarShape by avatarShapePreferences.framedShape.collectAsState(
        initial = SteamAvatarShapeOption.SQUARE
    )
    val coroutineScope = rememberCoroutineScope()
    var showUiScaleSheet by remember { mutableStateOf(false) }
    var showPlainAvatarShapeSheet by remember { mutableStateOf(false) }
    var showFramedAvatarShapeSheet by remember { mutableStateOf(false) }
    var showProgressBarStyleDialog by remember { mutableStateOf(false) }
    var showAppLauncherIconSheet by remember { mutableStateOf(false) }
    val dockContentClearance = LocalSteamDockContentClearance.current
    val inlineAppSupportItems = screenMode == SettingsScreenMode.COMPACT_HOME

    SettingsScreen(
        viewModel = settingsViewModel,
        scrollState = scrollState,
        onNavigateBack = onNavigateBack,
        onResetPassword = {},
        onSecurityQuestions = {},
        onNavigateToMasterPasswordLocking = onOpenMasterPasswordLocking,
        onNavigateToSyncBackup = {},
        onNavigateToAutofill = {},
        onNavigateToPasskeySettings = {},
        onNavigateToBottomNavSettings = onOpenDock,
        onNavigateToColorScheme = onOpenColors,
        onSecurityAnalysis = {},
        onNavigateToDeveloperSettings = onOpenDeveloper,
        requireDeveloperAuthentication = false,
        onNavigateToPermissionManagement = {},
        onNavigateToMonicaPlus = onOpenPlus,
        onNavigateToExtensions = onOpenExtensions,
        onNavigateToPageCustomization = {},
        onNavigateToMdbx = onOpenMdbx,
        showTopBar = showNavigationBack,
        showReduceAnimations = false,
        showSyncBackupSurface = false,
        showAutofillSurface = false,
        showMdbxSurface = true,
        steamBackupTitle = context.getString(R.string.steam_backup_title),
        steamBackupDescription = context.getString(R.string.steam_backup_description),
        onNavigateToSteamBackup = onOpenMaFileTransfer,
        webDavBackupTitle = context.getString(R.string.webdav_backup),
        webDavBackupDescription = context.getString(R.string.steam_settings_webdav_backup_description),
        onNavigateToWebDavBackup = onOpenWebDavBackup,
        surfacePolicy = SettingsSurfacePolicy(
            showSecurityAnalysis = false,
            showMasterPasswordLocking = true,
            showScreenshotProtection = true,
            showPermissionManagement = false,
            showTrash = false,
            showClearData = false,
            showExtensions = settings.isPlusActivated && inlineAppSupportItems,
            showPageCustomization = false,
            showUpdateCheck = inlineAppSupportItems,
            showPreviewFeatures = false,
            showDeveloperSettings = inlineAppSupportItems,
            showLanguage = inlineAppSupportItems,
            showBottomNavigation = false,
            showAppSupportItemsOnCompactHome = inlineAppSupportItems
        ),
        screenMode = screenMode,
        screenTitle = screenTitle,
        homeHeaderContent = { pullOffset, triggerDistance, isArmed ->
            SteamNetworkOptimizationPullCard(
                pullOffset = pullOffset,
                triggerDistance = triggerDistance,
                isArmed = isArmed,
                onOpen = onOpenNetworkOptimization
            )
        },
        homeHeaderSearchTexts = listOf(
            context.getString(R.string.steam_network_auto_card_title),
            context.getString(R.string.steam_network_auto_card_subtitle),
            context.getString(R.string.steam_network_optimization_title),
            context.getString(R.string.steam_network_optimization_description),
            "DNS",
            "DoH",
            "Hosts"
        ),
        homeHeaderPullTriggerDistance = SteamNetworkOptimizationPullTriggerDistance,
        homeHeaderPullMaxDistance = SteamNetworkOptimizationPullMaxDistance,
        onHomeHeaderPullTriggered = onOpenNetworkOptimization,
        compactHomeSections = compactHomeSections,
        compactHomeColumns = compactHomeColumns,
        appearanceSectionTitle = context.getString(R.string.settings_appearance_entry_title),
        applicationSectionTitle = context.getString(
            R.string.steam_settings_application_preferences_title
        ),
        onNavigateToDataManagement = onOpenDataManagement,
        onNavigateToAppearance = onOpenAppearance,
        additionalSettingsEntryTitle = context.getString(R.string.steam_settings_features_title),
        additionalSettingsEntryDescription = context.getString(
            R.string.steam_settings_features_description
        ),
        onNavigateToAdditionalSettings = onOpenSteamFeatures,
        additionalSettingsEntrySearchTexts = listOf(
            context.getString(R.string.steam_store_hint_settings_title),
            context.getString(R.string.steam_store_hint_settings_description),
            context.getString(R.string.steam_translate_settings_title),
            context.getString(R.string.steam_translate_settings_desc),
            context.getString(R.string.steam_link_handling_title),
            context.getString(R.string.steam_link_handling_description)
        ),
        additionalSettingsContent = {
            when (additionalGroup) {
                SteamSettingsAdditionalGroup.NONE -> Unit
                SteamSettingsAdditionalGroup.NAVIGATION -> SettingsSection(
                    title = context.getString(R.string.steam_settings_navigation_title)
                ) {
                    SettingsItem(
                        icon = Icons.Default.ViewList,
                        title = context.getString(R.string.bottom_nav_settings),
                        subtitle = context.getString(R.string.steam_dock_entry_subtitle),
                        onClick = onOpenDock
                    )
                    SettingsItemWithSwitch(
                        icon = Icons.Default.Speed,
                        title = context.getString(R.string.reduce_animations),
                        subtitle = context.getString(R.string.reduce_animations_description),
                        checked = settings.reduceAnimations,
                        onCheckedChange = settingsViewModel::updateReduceAnimations
                    )
                    SettingsItemWithSwitch(
                        icon = Icons.Default.Vibration,
                        title = context.getString(R.string.haptic_feedback),
                        subtitle = context.getString(R.string.haptic_feedback_description),
                        checked = settings.hapticFeedbackEnabled,
                        onCheckedChange = settingsViewModel::updateHapticFeedbackEnabled,
                        feedbackOnEnable = true
                    )
                    HapticStrengthControl(
                        enabled = settings.hapticFeedbackEnabled,
                        strength = settings.hapticFeedbackStrength,
                        onStrengthChange = settingsViewModel::updateHapticFeedbackStrength
                    )
                }
                SteamSettingsAdditionalGroup.STEAM_EXPERIENCE -> SettingsSection(
                    title = context.getString(R.string.steam_settings_features_title)
                ) {
                    SteamLinkHandlingSettingsEntry()
                    SteamStoreHintSettingsEntry(onClick = onOpenStoreHints)
                    SteamTranslationSettingsEntry(onClick = onOpenTranslation)
                }
            }
        },
        additionalAppearanceContent = {
            SettingsItem(
                icon = Icons.Default.AutoAwesome,
                title = context.getString(R.string.steam_design_style_title),
                subtitle = context.getString(
                    when (designStyle) {
                        SteamDockStyle.FIXED -> R.string.steam_dock_style_fixed
                        SteamDockStyle.LIQUID_GLASS -> R.string.steam_dock_style_liquid_glass
                    }
                ),
                onClick = onOpenDesignStyle
            )
            InterfaceScaleSettingsItem(
                scalePercent = currentUiScale,
                onClick = { showUiScaleSheet = true }
            )
            SteamAvatarShapeSettingsItem(
                currentShape = currentPlainAvatarShape,
                onClick = { showPlainAvatarShapeSheet = true }
            )
            SteamAvatarFrameShapeSettingsItem(
                currentShape = currentFramedAvatarShape,
                onClick = { showFramedAvatarShapeSheet = true }
            )
            SettingsItemWithSwitch(
                icon = Icons.Default.SpaceBar,
                title = context.getString(R.string.steam_guard_code_grouping_title),
                subtitle = context.getString(R.string.steam_guard_code_grouping_description),
                checked = settings.steamGuardCodeGroupingEnabled,
                onCheckedChange = { enabled ->
                    coroutineScope.launch {
                        settingsManager.updateSteamGuardCodeGroupingEnabled(enabled)
                    }
                }
            )
            SettingsItem(
                icon = if (settings.validatorProgressBarStyle == ProgressBarStyle.WAVE) {
                    Icons.Default.Waves
                } else {
                    Icons.Default.Straighten
                },
                title = context.getString(R.string.validator_progress_bar_style),
                subtitle = getProgressBarStyleDisplayName(
                    settings.validatorProgressBarStyle,
                    context
                ),
                onClick = { showProgressBarStyleDialog = true }
            )
            AppLauncherIconSettingsItem(
                currentIcon = settings.appLauncherIcon,
                onClick = { showAppLauncherIconSheet = true }
            )
        },
        additionalAppearanceSearchTexts = listOf(
            context.getString(R.string.steam_design_style_title),
            context.getString(R.string.steam_dock_style_fixed),
            context.getString(R.string.steam_dock_style_liquid_glass),
            context.getString(R.string.steam_design_style_liquid_glass_description),
            context.getString(R.string.interface_scale_title),
            context.getString(R.string.interface_scale_description),
            context.getString(R.string.steam_avatar_shape_title),
            context.getString(R.string.steam_avatar_shape_description),
            context.getString(R.string.steam_avatar_frame_shape_title),
            context.getString(R.string.steam_avatar_frame_shape_description),
            context.getString(R.string.steam_guard_code_grouping_title),
            context.getString(R.string.steam_guard_code_grouping_description),
            context.getString(R.string.validator_progress_bar_style),
            context.getString(R.string.progress_bar_style_linear),
            context.getString(R.string.progress_bar_style_wave),
            context.getString(R.string.icon_settings_app_icon_title),
            context.getString(R.string.icon_settings_app_icon_modern_title),
            context.getString(R.string.icon_settings_app_icon_classic_title),
            context.getString(R.string.icon_settings_app_icon_classic_subtitle),
            "桌面图标",
            "launcher icon",
            "DPI"
        ),
        contentBottomPadding = dockContentClearance + 16.dp,
        modifier = modifier
    )

    if (showUiScaleSheet) {
        InterfaceScaleSelectionSheet(
            currentPercent = currentUiScale,
            onPercentChanged = { scalePercent ->
                coroutineScope.launch {
                    uiScalePreferences.updateScale(scalePercent)
                }
            },
            onDismiss = { showUiScaleSheet = false }
        )
    }
    if (showPlainAvatarShapeSheet) {
        SteamAvatarShapeSelectionSheet(
            currentShape = currentPlainAvatarShape,
            onShapeSelected = { shape ->
                coroutineScope.launch {
                    avatarShapePreferences.updatePlainShape(shape)
                }
            },
            onDismiss = { showPlainAvatarShapeSheet = false }
        )
    }
    if (showFramedAvatarShapeSheet) {
        SteamAvatarFrameShapeSelectionSheet(
            currentShape = currentFramedAvatarShape,
            onShapeSelected = { shape ->
                coroutineScope.launch {
                    avatarShapePreferences.updateFramedShape(shape)
                }
            },
            onDismiss = { showFramedAvatarShapeSheet = false }
        )
    }
    if (showProgressBarStyleDialog) {
        ProgressBarStyleDialog(
            currentStyle = settings.validatorProgressBarStyle,
            onStyleSelected = { style ->
                settingsViewModel.updateValidatorProgressBarStyle(style)
                showProgressBarStyleDialog = false
            },
            onDismiss = { showProgressBarStyleDialog = false }
        )
    }
    if (showAppLauncherIconSheet) {
        AppLauncherIconSelectionSheet(
            currentIcon = settings.appLauncherIcon,
            onIconSelected = { icon ->
                settingsViewModel.updateAppLauncherIcon(icon)
                showAppLauncherIconSheet = false
            },
            onDismiss = { showAppLauncherIconSheet = false }
        )
    }
}

@Composable
internal fun SteamWidgetExtensionContent(context: Context) {
    SettingsSection(title = context.getString(R.string.steam_widget_section)) {
        SettingsItem(
            icon = Icons.Default.Widgets,
            title = context.getString(R.string.steam_widget_account_title),
            subtitle = context.getString(R.string.steam_widget_account_add_description),
            onClick = {
                if (!SteamQuickAccessInstaller.requestPinAccountWidget(context)) {
                    Toast.makeText(
                        context,
                        R.string.steam_quick_access_widget_unsupported,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
        SettingsItem(
            icon = Icons.Default.ViewList,
            title = context.getString(R.string.steam_widget_recent_title),
            subtitle = context.getString(R.string.steam_widget_recent_add_description),
            onClick = {
                if (!SteamQuickAccessInstaller.requestPinRecentGamesWidget(context)) {
                    Toast.makeText(
                        context,
                        R.string.steam_quick_access_widget_unsupported,
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }
}

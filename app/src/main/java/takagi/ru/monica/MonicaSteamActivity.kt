package takagi.ru.monica

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.CancellationException
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import takagi.ru.monica.steam.navigation.SteamDockPreferences
import takagi.ru.monica.steam.navigation.SteamDockStyle
import takagi.ru.monica.steam.navigation.SteamDockTab
import takagi.ru.monica.steam.navigation.label
import takagi.ru.monica.steam.navigation.shouldEnableSteamLiquidGlassRuntimeEffects
import takagi.ru.monica.steam.navigation.shouldShowSteamDock
import takagi.ru.monica.steam.navigation.liquidglass.render.rememberSteamLiquidGlassBackdrop
import takagi.ru.monica.steam.navigation.liquidglass.render.steamLiquidGlassBackdropSource
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamLiquidGlassDock
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamLiquidGlassDockVisibility
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamDesignStyle
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamGlassBackdrop
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamGlassEffectsEnabled
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamPopupBackdrop
import takagi.ru.monica.steam.navigation.ui.SteamAdaptiveNavigationRail
import takagi.ru.monica.steam.navigation.ui.SteamFixedBottomBar
import takagi.ru.monica.steam.navigation.ui.SteamDockContentClearance
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.navigation.ui.steamWindowHorizontalPadding
import takagi.ru.monica.steam.navigation.ui.steamWindowStartPadding
import takagi.ru.monica.steam.navigation.ui.steamWindowTopPadding
import takagi.ru.monica.steam.navigation.ui.steamWindowBottomOnlyPadding
import takagi.ru.monica.steam.navigation.ui.rememberSteamAdaptiveLayout
import takagi.ru.monica.data.PasswordDatabase
import takagi.ru.monica.data.ThemeMode
import takagi.ru.monica.repository.PasswordRepository
import takagi.ru.monica.repository.MdbxRepository
import takagi.ru.monica.repository.MdbxRepositoryFactory
import takagi.ru.monica.repository.SecureItemRepository
import takagi.ru.monica.security.SecurityManager
import takagi.ru.monica.steam.security.SteamAppLockGate
import takagi.ru.monica.steam.security.SteamStartupGate
import takagi.ru.monica.steam.security.shouldProtectSteamSensitiveSurface
import takagi.ru.monica.steam.scanner.ui.SteamQrScannerScreen
import takagi.ru.monica.steam.community.ui.SteamCommunityScreen
import takagi.ru.monica.steam.backup.ui.SteamMaFileTransferScreen
import takagi.ru.monica.steam.backup.ui.rememberSteamMaFileTransferState
import takagi.ru.monica.steam.health.ui.SteamHealthScreen
import takagi.ru.monica.steam.friends.chat.ui.SteamChatScreen
import takagi.ru.monica.steam.library.ui.SteamLibraryScreen
import takagi.ru.monica.steam.links.domain.SteamExternalLinkRouter
import takagi.ru.monica.steam.links.domain.SteamExternalLinkTarget
import takagi.ru.monica.steam.workshop.SteamWorkshopBulkNotifications
import takagi.ru.monica.steam.workshop.SteamWorkshopTaskProgressHost
import takagi.ru.monica.steam.me.ui.SteamMeScreen
import takagi.ru.monica.steam.profile.viewer.ui.SteamStandaloneProfileScreen
import takagi.ru.monica.steam.space.ui.SteamStandaloneSpaceScreen
import takagi.ru.monica.steam.token.ui.SteamScreen
import takagi.ru.monica.steam.wallet.ui.SteamWalletScreen
import takagi.ru.monica.steam.foundation.ui.setSteamUiScaledContent
import takagi.ru.monica.steam.store.share.domain.SteamStoreGameShare
import takagi.ru.monica.steam.store.ui.SteamStoreScreen
import takagi.ru.monica.steam.alerts.SteamAlerts
import takagi.ru.monica.steam.friends.chat.background.SteamChatBackground
import takagi.ru.monica.steam.friends.chat.background.SteamChatNotificationTarget
import takagi.ru.monica.ui.base.BaseMonicaActivity
import takagi.ru.monica.ui.screens.MonicaSteamSettingsScreen
import takagi.ru.monica.ui.screens.WebDavBackupScreen
import takagi.ru.monica.ui.screens.MdbxLocalCreateScreen
import takagi.ru.monica.ui.screens.MdbxLocalOpenScreen
import takagi.ru.monica.ui.screens.MdbxManagerScreen
import takagi.ru.monica.ui.screens.MdbxOneDriveCreateScreen
import takagi.ru.monica.ui.screens.MdbxOneDriveOpenScreen
import takagi.ru.monica.ui.screens.MdbxWebDavCreateScreen
import takagi.ru.monica.ui.screens.MdbxWebDavOpenScreen
import takagi.ru.monica.steam.navigation.steamPageTransition
import takagi.ru.monica.steam.navigation.SteamTabPageHost
import takagi.ru.monica.ui.LocalHapticFeedbackEnabled
import takagi.ru.monica.ui.LocalHapticFeedbackStrength
import takagi.ru.monica.ui.LocalReduceAnimations
import takagi.ru.monica.ui.theme.MonicaTheme
import takagi.ru.monica.viewmodel.MdbxViewModel
import takagi.ru.monica.viewmodel.PasswordViewModel
import takagi.ru.monica.viewmodel.SettingsViewModel
import takagi.ru.monica.utils.AutoBackupManager

private object DisabledHapticFeedback : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

private enum class MonicaSteamPage {
    STEAM,
    ME,
    WALLET,
    NEWS,
    NOTIFICATIONS,
    CONFIRMATIONS,
    WISHLIST,
    INVENTORY,
    PROFILE,
    ACTIVITY,
    MARKET,
    SCANNER,
    HEALTH,
    COMMUNITY,
    LIBRARY,
    STORE,
    CHAT,
    MAFILE_TRANSFER,
    WEBDAV_BACKUP,
    MDBX,
    MDBX_CREATE,
    MDBX_OPEN,
    MDBX_WEBDAV_CREATE,
    MDBX_WEBDAV_OPEN,
    MDBX_ONEDRIVE_CREATE,
    MDBX_ONEDRIVE_OPEN,
    SETTINGS
}

private const val MONICA_BACK_EXIT_TIMEOUT_MS = 2_000L
private const val STEAM_AUTO_BACKUP_PREFS_NAME = "webdav_config"
private const val STEAM_AUTO_BACKUP_ENABLED_KEY = "auto_backup_enabled"
private const val STEAM_LAST_BACKUP_TIME_KEY = "last_backup_time"
private const val STEAM_AUTO_BACKUP_INIT_DELAY_MS = 1_500L
private const val STEAM_AUTO_BACKUP_INTERVAL_HOURS = 12L

@Composable
private fun SteamStartupSurface() {
    MonicaTheme(darkTheme = isSystemInDarkTheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {}
    }
}

class MonicaSteamActivity : BaseMonicaActivity() {
    override fun onDestroy() {
        if (isFinishing) takagi.ru.monica.steam.session.SteamTemporaryAccounts.shared.clear()
        super.onDestroy()
    }
    private val pendingChatNotificationRequest =
        MutableStateFlow<SteamChatNotificationTarget?>(null)
    private val pendingExternalSteamLink = MutableStateFlow<SteamExternalLinkTarget?>(null)
    private val pendingWorkshopTask = MutableStateFlow<String?>(null)

    override fun shouldEnforceSharedSessionLock(): Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        consumeChatNotificationIntent(intent)
        consumeExternalSteamLinkIntent(intent)
        consumeWorkshopTaskIntent(intent)

        lifecycleScope.launch {
            SteamAlerts.sync(this@MonicaSteamActivity)
        }
        initializeWebDavAutoBackupDeferred()

        setSteamUiScaledContent steamContent@{
            val loadedSettings by settingsManager.settingsFlow.collectAsState(
                initial = null
            )
            val dockPreferences = remember {
                SteamDockPreferences(this@MonicaSteamActivity.applicationContext)
            }
            val loadedDockConfiguration by dockPreferences.configuration.collectAsState(
                initial = null
            )
            val settings = loadedSettings
            val dockConfiguration = loadedDockConfiguration
            if (settings == null || dockConfiguration == null) {
                SteamStartupSurface()
                return@steamContent
            }

            val dockStyle = dockConfiguration.style
            val liquidGlassDockOrder = dockConfiguration.liquidGlassOrder
            val fixedDockOrder = dockConfiguration.fixedOrder
            val activeDockOrder = SteamDockTab.normalizeActiveOrder(
                when (dockStyle) {
                    SteamDockStyle.LIQUID_GLASS -> liquidGlassDockOrder
                    SteamDockStyle.FIXED -> fixedDockOrder
                }
            )
            val homePage = activeDockOrder.firstOrNull()?.toPage() ?: MonicaSteamPage.STEAM
            val systemDarkTheme = isSystemInDarkTheme()
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDarkTheme
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            MonicaTheme(
                darkTheme = darkTheme,
                oledPureBlackEnabled = settings.oledPureBlackEnabled,
                colorScheme = settings.colorScheme,
                customPrimaryColor = settings.customPrimaryColor,
                customSecondaryColor = settings.customSecondaryColor,
                customTertiaryColor = settings.customTertiaryColor,
                customNeutralColor = settings.customNeutralColor,
                customNeutralVariantColor = settings.customNeutralVariantColor
            ) {
                val steamSettingsViewModel: SettingsViewModel = viewModel {
                    SettingsViewModel(settingsManager)
                }
                val passwordDatabase = remember {
                    PasswordDatabase.getDatabase(this@MonicaSteamActivity.applicationContext)
                }
                val securityManager = remember {
                    SecurityManager(this@MonicaSteamActivity.applicationContext)
                }
                val chatNotificationRequest by pendingChatNotificationRequest.collectAsState()
                val externalSteamLink by pendingExternalSteamLink.collectAsState()
                val workshopTaskKey by pendingWorkshopTask.collectAsState()
                val mdbxRepository: MdbxRepository = remember(passwordDatabase, securityManager) {
                    MdbxRepositoryFactory.create(
                        context = this@MonicaSteamActivity.applicationContext,
                        database = passwordDatabase,
                        securityManager = securityManager
                    )
                }
                val passwordRepository = remember(passwordDatabase, mdbxRepository) {
                    PasswordRepository(
                        passwordDatabase.passwordEntryDao(),
                        passwordDatabase.categoryDao(),
                        passwordDatabase.bitwardenFolderDao(),
                        passwordDatabase.secureItemDao(),
                        passwordDatabase.passkeyDao(),
                        passwordDatabase.passwordArchiveSyncMetaDao(),
                        passwordDatabase.passwordHistoryDao(),
                        mdbxRepository = mdbxRepository
                    )
                }
                val secureItemRepository = remember(passwordDatabase, mdbxRepository, securityManager) {
                    SecureItemRepository(
                        passwordDatabase.secureItemDao(),
                        mdbxRepository,
                        securityManager::decryptDataIfMonicaCiphertext
                    )
                }
                val passwordViewModel: PasswordViewModel = viewModel {
                    PasswordViewModel(
                        repository = passwordRepository,
                        securityManager = securityManager
                    )
                }
                val mdbxViewModel: MdbxViewModel = viewModel {
                    MdbxViewModel(
                        application,
                        passwordDatabase.localMdbxDatabaseDao(),
                        passwordDatabase.mdbxRemoteSourceDao(),
                        passwordDatabase.passwordEntryDao(),
                        passwordDatabase.secureItemDao(),
                        passwordDatabase.passkeyDao(),
                        passwordDatabase.attachmentDao(),
                        passwordDatabase.customFieldDao(),
                        securityManager
                    )
                }
                var scannerAccountId by rememberSaveable { mutableStateOf<Long?>(null) }
                var currentPage by rememberSaveable { mutableStateOf(homePage) }
                var pageHistory by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
                var pendingQrResult by rememberSaveable { mutableStateOf<String?>(null) }
                var pendingQrAccountId by rememberSaveable { mutableStateOf<Long?>(null) }
                var pendingStoreAppId by rememberSaveable { mutableStateOf<Int?>(null) }
                var pendingStoreWebUrl by rememberSaveable { mutableStateOf<String?>(null) }
                var pendingWorkshopShare by rememberSaveable { mutableStateOf<String?>(null) }
                var pendingCommunitySteamId by rememberSaveable { mutableStateOf<String?>(null) }
                var pendingChatPartnerSteamId by rememberSaveable { mutableStateOf<String?>(null) }
                var pendingChatGameShare by rememberSaveable {
                    mutableStateOf<SteamStoreGameShare?>(null)
                }
                var pendingChatGameSharePartnerSteamId by rememberSaveable {
                    mutableStateOf<String?>(null)
                }
                var pendingSteamNotifications by rememberSaveable { mutableStateOf(false) }
                var pendingSteamSectionName by rememberSaveable { mutableStateOf<String?>(null) }
                var pendingProfileSteamId by rememberSaveable { mutableStateOf<String?>(null) }
                var pendingStoreWishlist by rememberSaveable { mutableStateOf(false) }
                var pendingStorePointsShop by rememberSaveable { mutableStateOf(false) }
                var pendingStoreFreebies by rememberSaveable { mutableStateOf(false) }
                var pendingAddSteamAccount by rememberSaveable { mutableStateOf(false) }
                var isSteamChatThreadOpen by rememberSaveable { mutableStateOf(false) }
                var isStoreCollectionOpen by remember { mutableStateOf(false) }
                var isStoreDetailOpen by remember { mutableStateOf(false) }
                var isLibraryDetailOpen by remember { mutableStateOf(false) }
                var isLibraryStoreCollectionOpen by remember { mutableStateOf(false) }
                var activePlatformViewCount by remember { mutableIntStateOf(0) }
                val isPlatformViewActive = activePlatformViewCount > 0
                val onPlatformViewVisibilityChanged: (Boolean) -> Unit = { active ->
                    activePlatformViewCount = (
                        activePlatformViewCount + if (active) 1 else -1
                    ).coerceAtLeast(0)
                }
                var predictiveBackProgress by remember { mutableFloatStateOf(0f) }
                var predictiveBackEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
                var pageEntryNonce by remember { mutableIntStateOf(0) }
                val dockHasSettingsEntry = SteamDockTab.SETTINGS in activeDockOrder || SteamDockTab.ME in activeDockOrder
                val needDirectSettingsAction = !dockHasSettingsEntry
                val blurBackdropAllowed = dockStyle == SteamDockStyle.LIQUID_GLASS || dockConfiguration.m3eBlurEnabled
                val composeScope = rememberCoroutineScope()
                val liquidGlassBackdrop = rememberSteamLiquidGlassBackdrop()
                val density = LocalDensity.current
                val imeVisible = WindowInsets.ime.getBottom(density) > 0
                val adaptiveLayout = rememberSteamAdaptiveLayout()
                val useNavigationRail = adaptiveLayout.useNavigationRail && !imeVisible
                val dockVisible = shouldShowSteamDock(
                    hasConfiguration = true,
                    isDockPage = currentPage.isDockPage(activeDockOrder) &&
                        !(currentPage == MonicaSteamPage.STORE && (isStoreCollectionOpen || isStoreDetailOpen)) &&
                        !(currentPage == MonicaSteamPage.LIBRARY && (isLibraryStoreCollectionOpen || isLibraryDetailOpen)),
                    chatThreadOpen = isSteamChatThreadOpen,
                    platformViewActive = isPlatformViewActive,
                    imeVisible = imeVisible
                )
                val liquidGlassEffectsEnabled = shouldEnableSteamLiquidGlassRuntimeEffects(
                    dockStyle = dockStyle,
                    dockVisible = dockVisible,
                    platformViewActive = isPlatformViewActive
                )
                var appliedInitialDockPage by rememberSaveable { mutableStateOf(false) }
                LaunchedEffect(dockConfiguration, homePage) {
                    if (!appliedInitialDockPage) {
                        currentPage = homePage
                        pageHistory = emptyList()
                        appliedInitialDockPage = true
                    }
                }

                LaunchedEffect(chatNotificationRequest) {
                    val request = chatNotificationRequest ?: return@LaunchedEffect
                    val activated = SteamChatBackground.activateNotificationTarget(
                        this@MonicaSteamActivity,
                        request
                    )
                    pendingChatNotificationRequest.value = null
                    if (activated) {
                        appliedInitialDockPage = true
                        pageHistory = emptyList()
                        pendingChatGameShare = null
                        pendingChatGameSharePartnerSteamId = null
                        pendingChatPartnerSteamId = request.partnerSteamId
                        currentPage = MonicaSteamPage.CHAT
                    } else {
                        Toast.makeText(
                            this@MonicaSteamActivity,
                            R.string.steam_chat_background_target_unavailable,
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

                LaunchedEffect(externalSteamLink) {
                    when (val target = externalSteamLink ?: return@LaunchedEffect) {
                        is SteamExternalLinkTarget.WorkshopSubscriptions -> {
                            pendingStoreAppId = null
                            pendingStoreWebUrl = null
                            pendingWorkshopShare = target.code
                            currentPage = MonicaSteamPage.STORE
                        }
                        is SteamExternalLinkTarget.StoreApp -> {
                            pendingStoreWebUrl = null
                            pendingStoreAppId = target.appId
                            currentPage = MonicaSteamPage.STORE
                        }
                        is SteamExternalLinkTarget.CommunityProfile -> {
                            pendingCommunitySteamId = target.steamId
                            currentPage = MonicaSteamPage.COMMUNITY
                        }
                        is SteamExternalLinkTarget.Web -> {
                            pendingStoreAppId = null
                            pendingStoreWebUrl = target.url
                            currentPage = MonicaSteamPage.STORE
                        }
                    }
                    appliedInitialDockPage = true
                    pageHistory = emptyList()
                    pendingExternalSteamLink.value = null
                }

                LaunchedEffect(currentPage, activeDockOrder) {
                    if (currentPage.isDockPage(activeDockOrder) && pageHistory.isNotEmpty()) {
                        pageHistory = emptyList()
                    }
                    if (
                        currentPage != MonicaSteamPage.STEAM &&
                        currentPage != MonicaSteamPage.CHAT
                    ) {
                        isSteamChatThreadOpen = false
                    }
                }

                fun navigateTo(page: MonicaSteamPage) {
                    pageEntryNonce++
                    if (page == currentPage) return
                    pageHistory = if (page.isDockPage(activeDockOrder)) {
                        emptyList()
                    } else {
                        pageHistory + currentPage.name
                    }
                    currentPage = page
                }

                fun navigateBack() {
                    val parent = pageHistory.lastOrNull()
                        ?.let { name -> runCatching { MonicaSteamPage.valueOf(name) }.getOrNull() }
                    if (parent == null) {
                        pageHistory = emptyList()
                        currentPage = homePage
                    } else {
                        pageHistory = pageHistory.dropLast(1)
                        currentPage = parent
                    }
                    scannerAccountId = null
                }

                fun openSteamAccountAddition() {
                    pendingAddSteamAccount = true
                    navigateTo(MonicaSteamPage.STEAM)
                }

                val maFileTransferState = rememberSteamMaFileTransferState(
                    enabled = currentPage == MonicaSteamPage.MAFILE_TRANSFER
                )

                CompositionLocalProvider(
                    LocalHapticFeedbackEnabled provides settings.hapticFeedbackEnabled,
                    LocalHapticFeedbackStrength provides settings.hapticFeedbackStrength,
                    LocalHapticFeedback provides if (settings.hapticFeedbackEnabled) {
                        LocalHapticFeedback.current
                    } else {
                        DisabledHapticFeedback
                    },
                    LocalReduceAnimations provides settings.reduceAnimations,
                    takagi.ru.monica.ui.components.LocalExpansionAnimationsEnabled provides !settings.reduceAnimations,
                    LocalSteamDesignStyle provides dockStyle,
                    takagi.ru.monica.steam.navigation.LocalSteamM3eFloatingDock provides dockConfiguration.m3eFloatingDock,
                    takagi.ru.monica.steam.navigation.LocalSteamM3eBlurEnabled provides dockConfiguration.m3eBlurEnabled,
                    LocalSteamGlassEffectsEnabled provides !isPlatformViewActive,
                    LocalSteamPopupBackdrop provides liquidGlassBackdrop.takeIf { !isPlatformViewActive && blurBackdropAllowed }
                ) {
                    SteamStartupGate(
                        settings = settings,
                        settingsManager = settingsManager,
                        settingsViewModel = steamSettingsViewModel,
                        passwordViewModel = passwordViewModel,
                        securityManager = securityManager
                    ) {
                    SteamWorkshopTaskProgressHost(workshopTaskKey) { pendingWorkshopTask.value = null }
                    val canPredictiveBack = pageHistory.isNotEmpty() ||
                        !currentPage.isDockPage(activeDockOrder) ||
                        currentPage != homePage
                    PredictiveBackHandler(enabled = canPredictiveBack) { progressFlow ->
                        try {
                            progressFlow.collect { backEvent ->
                                predictiveBackProgress = backEvent.progress
                                predictiveBackEdge = backEvent.swipeEdge
                            }
                            predictiveBackProgress = 0f
                            if (pageHistory.isNotEmpty() || !currentPage.isDockPage(activeDockOrder)) {
                                navigateBack()
                            } else if (currentPage != homePage) {
                                currentPage = homePage
                            }
                        } catch (cancelled: CancellationException) {
                            predictiveBackProgress = 0f
                            throw cancelled
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                contentWindowInsets = WindowInsets(0, 0, 0, 0)
                            ) {
                                    CompositionLocalProvider(
                                        LocalSteamDockContentClearance provides if (dockVisible) {
                                            SteamDockContentClearance
                                        } else {
                                            0.dp
                                        }
                                    ) {
                                        SteamTabPageHost(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(
                                                    start = if (useNavigationRail && dockVisible) 80.dp else 0.dp
                                                )
                                                .steamWindowHorizontalPadding()
                                                .graphicsLayer {
                                                    if (predictiveBackProgress > 0f && !settings.reduceAnimations) {
                                                        val p = predictiveBackProgress.coerceIn(0f, 1f)
                                                        val scale = 1f - 0.06f * p
                                                        scaleX = scale
                                                        scaleY = scale
                                                        val dir = if (predictiveBackEdge == BackEventCompat.EDGE_RIGHT) -1f else 1f
                                                        translationX = dir * 20.dp.toPx() * p
                                                        shape = RoundedCornerShape((24f * p).dp)
                                                        clip = true
                                                    }
                                                }
                                                .steamLiquidGlassBackdropSource(
                                                    backdrop = liquidGlassBackdrop,
                                                    enabled = liquidGlassEffectsEnabled ||
                                                        (!isPlatformViewActive && blurBackdropAllowed && liquidGlassBackdrop.consumers > 0)
                                                ),
                                            targetPage = currentPage,
                                            retainedPages = remember(activeDockOrder) {
                                                activeDockOrder.map { it.toPage() }.toSet()
                                            },
                                            retentionEnabled = !isPlatformViewActive,
                                            label = "monica_steam_page_transition",
                                            transitionSpec = { initialPage, targetPage ->
                                                steamPageTransition(settings.reduceAnimations,
                                                    forward = if (initialPage.isDockPage(activeDockOrder) && targetPage.isDockPage(activeDockOrder)) {
                                                        activeDockOrder.indexOf(targetPage.toDockTab()) > activeDockOrder.indexOf(initialPage.toDockTab())
                                                    } else !targetPage.isDockPage(activeDockOrder))
                                            }
                                        ) { page ->
                                            when (page) {
                        MonicaSteamPage.SCANNER -> {
                            SteamQrScannerScreen(
                                initialAccountId = scannerAccountId,
                                onQrCodeScanned = { qrData, accountId ->
                                    pendingQrResult = qrData
                                    pendingQrAccountId = accountId
                                    navigateBack()
                                    scannerAccountId = null
                                },
                                onNavigateBack = {
                                    navigateBack()
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.SETTINGS -> {
                            MonicaSteamSettingsScreen(
                                settings = settings,
                                settingsManager = settingsManager,
                                settingsViewModel = steamSettingsViewModel,
                                passwordViewModel = passwordViewModel,
                                securityManager = securityManager,
                                onNavigateBack = { navigateBack() },
                                onOpenMaFileTransfer = {
                                    navigateTo(MonicaSteamPage.MAFILE_TRANSFER)
                                },
                                onOpenWebDavBackup = {
                                    navigateTo(MonicaSteamPage.WEBDAV_BACKUP)
                                },
                                onOpenMdbx = { navigateTo(MonicaSteamPage.MDBX) },
                                dockStyle = dockStyle,
                                onDockStyleChange = { style ->
                                    composeScope.launch { dockPreferences.updateStyle(style) }
                                },
                                liquidGlassDockOrder = liquidGlassDockOrder,
                                onLiquidGlassDockOrderChange = { order ->
                                    composeScope.launch {
                                        dockPreferences.updateLiquidGlassOrder(order)
                                    }
                                },
                                fixedDockOrder = fixedDockOrder,
                                onFixedDockOrderChange = { order ->
                                    composeScope.launch {
                                        dockPreferences.updateFixedOrder(order)
                                    }
                                },
                                m3eFloatingDock = dockConfiguration.m3eFloatingDock,
                                onM3eFloatingDockChange = { enabled ->
                                    composeScope.launch {
                                        dockPreferences.updateM3eFloatingDock(enabled)
                                    }
                                },
                                m3eBlurEnabled = dockConfiguration.m3eBlurEnabled,
                                onM3eBlurEnabledChange = { enabled ->
                                    composeScope.launch {
                                        dockPreferences.updateM3eBlurEnabled(enabled)
                                    }
                                },
                                showNavigationBack = !MonicaSteamPage.SETTINGS.isDockPage(activeDockOrder),
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.ME -> {
                            SteamMeScreen(
                                onOpenWallet = { navigateTo(MonicaSteamPage.WALLET) },
                                onOpenInventory = { navigateTo(MonicaSteamPage.INVENTORY) },
                                onOpenMarket = { navigateTo(MonicaSteamPage.MARKET) },
                                onOpenTradeOffers = {
                                    pendingSteamSectionName = "TRADE_OFFERS"
                                    navigateTo(MonicaSteamPage.STEAM)
                                },
                                onOpenConfirmations = { navigateTo(MonicaSteamPage.CONFIRMATIONS) },
                                onOpenNotifications = { navigateTo(MonicaSteamPage.NOTIFICATIONS) },
                                onOpenCommunity = { steamId ->
                                    pendingCommunitySteamId = steamId
                                    navigateTo(MonicaSteamPage.COMMUNITY)
                                },
                                onOpenActivity = { navigateTo(MonicaSteamPage.ACTIVITY) },
                                onOpenNews = { navigateTo(MonicaSteamPage.NEWS) },
                                onOpenProfile = { steamId ->
                                    pendingProfileSteamId = steamId
                                    navigateTo(MonicaSteamPage.PROFILE)
                                },
                                onOpenWishlist = {
                                    navigateTo(MonicaSteamPage.WISHLIST)
                                },
                                onOpenPointsShop = {
                                    pendingStorePointsShop = true
                                    navigateTo(MonicaSteamPage.STORE)
                                },
                                onOpenFreebies = {
                                    pendingStoreFreebies = true
                                    navigateTo(MonicaSteamPage.STORE)
                                },
                                onOpenBackup = { navigateTo(MonicaSteamPage.MAFILE_TRANSFER) },
                                onOpenSettings = { navigateTo(MonicaSteamPage.SETTINGS) },
                                onAddSteamAccount = ::openSteamAccountAddition,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.WALLET -> {
                            SteamWalletScreen(
                                onNavigateBack = { navigateBack() },
                                onAddSteamAccount = ::openSteamAccountAddition,
                                onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                showNavigationBack = true,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.NEWS -> {
                            SteamStandaloneSpaceScreen(
                                newsOnly = true,
                                showNavigationBack = !MonicaSteamPage.NEWS.isDockPage(activeDockOrder),
                                onBack = { navigateBack() },
                                onOpenGame = { appId ->
                                    pendingStoreAppId = appId
                                    navigateTo(MonicaSteamPage.STORE)
                                },
                                onMessage = { partnerSteamId ->
                                    pendingChatPartnerSteamId = partnerSteamId
                                    navigateTo(MonicaSteamPage.CHAT)
                                },
                                onManageAccounts = ::openSteamAccountAddition,
                                onOpenSettings = if (needDirectSettingsAction) ({ navigateTo(MonicaSteamPage.SETTINGS) }) else null,
                                onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.ACTIVITY -> {
                            SteamStandaloneSpaceScreen(
                                newsOnly = false,
                                showNavigationBack = !MonicaSteamPage.ACTIVITY.isDockPage(activeDockOrder),
                                onBack = { navigateBack() },
                                onOpenGame = { appId ->
                                    pendingStoreAppId = appId
                                    navigateTo(MonicaSteamPage.STORE)
                                },
                                onMessage = { partnerSteamId ->
                                    pendingChatPartnerSteamId = partnerSteamId
                                    navigateTo(MonicaSteamPage.CHAT)
                                },
                                onManageAccounts = ::openSteamAccountAddition,
                                onOpenSettings = if (needDirectSettingsAction) ({ navigateTo(MonicaSteamPage.SETTINGS) }) else null,
                                onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.PROFILE -> {
                            SteamStandaloneProfileScreen(
                                requestedSteamId = pendingProfileSteamId,
                                showNavigationBack = !MonicaSteamPage.PROFILE.isDockPage(activeDockOrder),
                                onNavigateBack = {
                                    pendingProfileSteamId = null
                                    navigateBack()
                                },
                                onOpenSettings = if (needDirectSettingsAction) ({ navigateTo(MonicaSteamPage.SETTINGS) }) else null,
                                onAddSteamAccount = ::openSteamAccountAddition,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.WISHLIST -> {
                            SteamStoreScreen(
                                showNavigationBack = !MonicaSteamPage.WISHLIST.isDockPage(activeDockOrder),
                                onNavigateBack = { navigateBack() },
                                onOpenSettings = { navigateTo(MonicaSteamPage.SETTINGS) },
                                onOpenNotifications = { navigateTo(MonicaSteamPage.NOTIFICATIONS) },
                                onOpenWallet = { navigateTo(MonicaSteamPage.WALLET) },
                                onAddSteamAccount = ::openSteamAccountAddition,
                                onOpenChatShare = { partnerSteamId, share ->
                                    pendingChatPartnerSteamId = partnerSteamId
                                    pendingChatGameShare = share
                                    pendingChatGameSharePartnerSteamId = partnerSteamId
                                    navigateTo(MonicaSteamPage.CHAT)
                                },
                                initialWishlistOpen = true,
                                standaloneWishlist = true,
                                entryNonce = pageEntryNonce,
                                showDirectSettingsAction = needDirectSettingsAction,
                                onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.NOTIFICATIONS,
                        MonicaSteamPage.CONFIRMATIONS,
                        MonicaSteamPage.INVENTORY,
                        MonicaSteamPage.MARKET -> {
                            val sectionName = when (page) {
                                MonicaSteamPage.NOTIFICATIONS -> "NOTIFICATIONS"
                                MonicaSteamPage.CONFIRMATIONS -> "CONFIRMATIONS"
                                MonicaSteamPage.INVENTORY -> "INVENTORY"
                                MonicaSteamPage.MARKET -> "MARKET"
                                else -> "CODE"
                            }
                            SteamAppLockGate(
                                enabled = shouldProtectSteamSensitiveSurface(
                                    tokenPageOnly = settings.steamLockTokenPageOnly,
                                    startupVerificationBypass = settings.disablePasswordVerification
                                ),
                                allowStartupVerificationBypass = false,
                                settings = settings,
                                settingsViewModel = steamSettingsViewModel,
                                passwordViewModel = passwordViewModel,
                                securityManager = securityManager
                            ) {
                                SteamScreen(
                                    initialSectionName = sectionName,
                                    entryNonce = pageEntryNonce,
                                    showNavigationBack = !page.isDockPage(activeDockOrder),
                                    onNavigateBack = { navigateBack() },
                                    showDirectSettingsAction = needDirectSettingsAction,
                                    showStandaloneSettingsEntry = true,
                                    onOpenStandaloneSettings = { navigateTo(MonicaSteamPage.SETTINGS) },
                                    onOpenBackup = { navigateTo(MonicaSteamPage.MAFILE_TRANSFER) },
                                    onOpenCommunity = { steamId ->
                                        pendingCommunitySteamId = steamId
                                        navigateTo(MonicaSteamPage.COMMUNITY)
                                    },
                                    onOpenMe = { navigateTo(MonicaSteamPage.ME) },
                                    onOpenStoreApp = { appId ->
                                        pendingStoreAppId = appId
                                        navigateTo(MonicaSteamPage.STORE)
                                    },
                                    onOpenChat = { partnerSteamId ->
                                        pendingChatGameShare = null
                                        pendingChatGameSharePartnerSteamId = null
                                        pendingChatPartnerSteamId = partnerSteamId
                                        navigateTo(MonicaSteamPage.CHAT)
                                    },
                                    onScanSteamQrCode = { accountId ->
                                        scannerAccountId = accountId
                                        navigateTo(MonicaSteamPage.SCANNER)
                                    },
                                    onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        MonicaSteamPage.HEALTH -> {
                            SteamHealthScreen(
                                onNavigateBack = { navigateBack() },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.COMMUNITY -> {
                            SteamCommunityScreen(
                                onNavigateBack = { navigateBack() },
                                initialSteamId = pendingCommunitySteamId,
                                onInitialSteamIdConsumed = { pendingCommunitySteamId = null },
                                onOpenStoreApp = { appId ->
                                    pendingStoreAppId = appId
                                    navigateTo(MonicaSteamPage.STORE)
                                },
                                onOpenStore = { navigateTo(MonicaSteamPage.STORE) },
                                onAddSteamAccount = ::openSteamAccountAddition,
                                showNavigationBack = !MonicaSteamPage.COMMUNITY.isDockPage(activeDockOrder),
                                onOpenSettings = if (needDirectSettingsAction) ({ navigateTo(MonicaSteamPage.SETTINGS) }) else null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.LIBRARY -> {
                            SteamLibraryScreen(
                                onNavigateBack = { navigateBack() },
                                showNavigationBack = false,
                                onOpenSettings = { navigateTo(MonicaSteamPage.SETTINGS) },
                                onOpenNotifications = {
                                    pendingSteamNotifications = true
                                    navigateTo(MonicaSteamPage.STEAM)
                                },
                                onAddSteamAccount = ::openSteamAccountAddition,
                                onCollectionVisibilityChanged = { isLibraryStoreCollectionOpen = it },
                                onDetailVisibilityChanged = { isLibraryDetailOpen = it },
                                onOpenChatShare = { partnerSteamId, share ->
                                    pendingChatPartnerSteamId = partnerSteamId
                                    pendingChatGameShare = share
                                    pendingChatGameSharePartnerSteamId = partnerSteamId
                                    navigateTo(MonicaSteamPage.CHAT)
                                },
                                onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                onOpenStoreApp = { appId ->
                                    pendingStoreAppId = appId
                                    navigateTo(MonicaSteamPage.STORE)
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.STORE -> {
                            SteamStoreScreen(
                                showNavigationBack = false,
                                onOpenSettings = { navigateTo(MonicaSteamPage.SETTINGS) },
                                onOpenNotifications = {
                                    navigateTo(MonicaSteamPage.NOTIFICATIONS)
                                },
                                onOpenWallet = {
                                    navigateTo(MonicaSteamPage.WALLET)
                                },
                                onAddSteamAccount = ::openSteamAccountAddition,
                                onOpenChatShare = { partnerSteamId, share ->
                                    pendingChatPartnerSteamId = partnerSteamId
                                    pendingChatGameShare = share
                                    pendingChatGameSharePartnerSteamId = partnerSteamId
                                    navigateTo(MonicaSteamPage.CHAT)
                                },
                                initialAppId = pendingStoreAppId.takeIf { currentPage == MonicaSteamPage.STORE },
                                onInitialAppIdConsumed = { pendingStoreAppId = null },
                                initialWebUrl = pendingStoreWebUrl.takeIf { currentPage == MonicaSteamPage.STORE },
                                onInitialWebUrlConsumed = { pendingStoreWebUrl = null },
                                initialWorkshopShare = pendingWorkshopShare.takeIf { currentPage == MonicaSteamPage.STORE },
                                onInitialWorkshopShareConsumed = { pendingWorkshopShare = null },
                                initialWishlistOpen = pendingStoreWishlist && currentPage == MonicaSteamPage.STORE,
                                onInitialWishlistConsumed = { pendingStoreWishlist = false },
                                initialPointsShopOpen = pendingStorePointsShop && currentPage == MonicaSteamPage.STORE,
                                onInitialPointsShopConsumed = { pendingStorePointsShop = false },
                                initialFreebiesOpen = pendingStoreFreebies && currentPage == MonicaSteamPage.STORE,
                                onInitialFreebiesConsumed = { pendingStoreFreebies = false },
                                onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                onCollectionVisibilityChanged = { isStoreCollectionOpen = it },
                                onDetailVisibilityChanged = { isStoreDetailOpen = it },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.CHAT -> {
                            SteamChatScreen(
                                standalone = true,
                                requestedPartnerSteamId = pendingChatPartnerSteamId.takeIf {
                                    currentPage == MonicaSteamPage.CHAT
                                },
                                onConsumeRequestedPartner = {
                                    pendingChatPartnerSteamId = null
                                },
                                requestedGameShare = pendingChatGameShare.takeIf {
                                    currentPage == MonicaSteamPage.CHAT
                                },
                                requestedGameSharePartnerSteamId =
                                    pendingChatGameSharePartnerSteamId,
                                onConsumeRequestedGameShare = {
                                    pendingChatGameShare = null
                                    pendingChatGameSharePartnerSteamId = null
                                },
                                onThreadVisibilityChange = { open ->
                                    if (currentPage == MonicaSteamPage.CHAT) {
                                        isSteamChatThreadOpen = open
                                    }
                                },
                                onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                onOpenStoreApp = { appId ->
                                    pendingStoreAppId = appId
                                    navigateTo(MonicaSteamPage.STORE)
                                },
                                onAddSteamAccount = ::openSteamAccountAddition,
                                onOpenSettings = if (needDirectSettingsAction) ({ navigateTo(MonicaSteamPage.SETTINGS) }) else null,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        MonicaSteamPage.MAFILE_TRANSFER,
                        MonicaSteamPage.WEBDAV_BACKUP -> {
                            SteamAppLockGate(
                                enabled = shouldProtectSteamSensitiveSurface(
                                    tokenPageOnly = settings.steamLockTokenPageOnly,
                                    startupVerificationBypass = settings.disablePasswordVerification
                                ),
                                allowStartupVerificationBypass = false,
                                settings = settings,
                                settingsViewModel = steamSettingsViewModel,
                                passwordViewModel = passwordViewModel,
                                securityManager = securityManager
                            ) {
                                if (page == MonicaSteamPage.MAFILE_TRANSFER) {
                                    SteamMaFileTransferScreen(
                                        onNavigateBack = { navigateBack() },
                                        biometricEnabled = settings.biometricEnabled,
                                        transferState = maFileTransferState,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    WebDavBackupScreen(
                                        passwordRepository = passwordRepository,
                                        secureItemRepository = secureItemRepository,
                                        onNavigateBack = { navigateBack() },
                                        steamMaFileOnly = true
                                    )
                                }
                            }
                        }

                        MonicaSteamPage.MDBX -> {
                            MdbxManagerScreen(
                                viewModel = mdbxViewModel,
                                onNavigateBack = { navigateBack() },
                                onNavigateToLocalCreate = { navigateTo(MonicaSteamPage.MDBX_CREATE) },
                                onNavigateToLocalOpen = { navigateTo(MonicaSteamPage.MDBX_OPEN) },
                                onNavigateToWebDavCreate = {
                                    navigateTo(MonicaSteamPage.MDBX_WEBDAV_CREATE)
                                },
                                onNavigateToWebDavOpen = {
                                    navigateTo(MonicaSteamPage.MDBX_WEBDAV_OPEN)
                                },
                                onNavigateToOneDriveCreate = {
                                    navigateTo(MonicaSteamPage.MDBX_ONEDRIVE_CREATE)
                                },
                                onNavigateToOneDriveOpen = {
                                    navigateTo(MonicaSteamPage.MDBX_ONEDRIVE_OPEN)
                                },
                                localOnly = false,
                                oneDriveEnabled = true
                            )
                        }

                        MonicaSteamPage.MDBX_CREATE -> {
                            MdbxLocalCreateScreen(
                                viewModel = mdbxViewModel,
                                onNavigateBack = { navigateBack() }
                            )
                        }

                        MonicaSteamPage.MDBX_OPEN -> {
                            MdbxLocalOpenScreen(
                                viewModel = mdbxViewModel,
                                onNavigateBack = { navigateBack() }
                            )
                        }

                        MonicaSteamPage.MDBX_WEBDAV_CREATE -> {
                            MdbxWebDavCreateScreen(
                                viewModel = mdbxViewModel,
                                onNavigateBack = { navigateBack() }
                            )
                        }

                        MonicaSteamPage.MDBX_WEBDAV_OPEN -> {
                            MdbxWebDavOpenScreen(
                                viewModel = mdbxViewModel,
                                onNavigateBack = { navigateBack() }
                            )
                        }

                        MonicaSteamPage.MDBX_ONEDRIVE_CREATE -> {
                            MdbxOneDriveCreateScreen(
                                viewModel = mdbxViewModel,
                                onNavigateBack = { navigateBack() }
                            )
                        }

                        MonicaSteamPage.MDBX_ONEDRIVE_OPEN -> {
                            MdbxOneDriveOpenScreen(
                                viewModel = mdbxViewModel,
                                onNavigateBack = { navigateBack() }
                            )
                        }

                        MonicaSteamPage.STEAM -> {
                            SteamAppLockGate(
                                enabled = shouldProtectSteamSensitiveSurface(
                                    tokenPageOnly = settings.steamLockTokenPageOnly,
                                    startupVerificationBypass =
                                        settings.disablePasswordVerification
                                ),
                                allowStartupVerificationBypass = false,
                                settings = settings,
                                settingsViewModel = steamSettingsViewModel,
                                passwordViewModel = passwordViewModel,
                                securityManager = securityManager
                            ) {
                                SteamScreen(
                                    showDirectSettingsAction = needDirectSettingsAction,
                                    showStandaloneSettingsEntry = true,
                                    onOpenStandaloneSettings = {
                                        navigateTo(MonicaSteamPage.SETTINGS)
                                    },
                                    onOpenBackup = {
                                        navigateTo(MonicaSteamPage.MAFILE_TRANSFER)
                                    },
                                    onOpenCommunity = { steamId ->
                                        pendingCommunitySteamId = steamId
                                        navigateTo(MonicaSteamPage.COMMUNITY)
                                    },
                                    openNotificationsOnEntry = pendingSteamNotifications && currentPage == MonicaSteamPage.STEAM,
                                    onNotificationsEntryConsumed = {
                                        pendingSteamNotifications = false
                                    },
                                    openAddAccountOnEntry = pendingAddSteamAccount && currentPage == MonicaSteamPage.STEAM,
                                    onAddAccountEntryConsumed = {
                                        pendingAddSteamAccount = false
                                    },
                                    requestedSectionName = pendingSteamSectionName.takeIf { currentPage == MonicaSteamPage.STEAM },
                                    onRequestedSectionConsumed = {
                                        pendingSteamSectionName = null
                                    },
                                    onOpenMe = { navigateTo(MonicaSteamPage.ME) },
                                    onOpenStoreApp = { appId ->
                                        pendingStoreAppId = appId
                                        navigateTo(MonicaSteamPage.STORE)
                                    },
                                    onOpenChat = { partnerSteamId ->
                                        pendingChatGameShare = null
                                        pendingChatGameSharePartnerSteamId = null
                                        pendingChatPartnerSteamId = partnerSteamId
                                        navigateTo(MonicaSteamPage.CHAT)
                                    },
                                    pendingSteamQrResult = pendingQrResult.takeIf { currentPage == MonicaSteamPage.STEAM },
                                    pendingSteamQrAccountId = pendingQrAccountId,
                                    onConsumePendingSteamQrResult = {
                                        pendingQrResult = null
                                        pendingQrAccountId = null
                                    },
                                    onScanSteamQrCode = { accountId ->
                                        scannerAccountId = accountId
                                        navigateTo(MonicaSteamPage.SCANNER)
                                    },
                                    onPlatformViewVisibilityChanged =
                                        onPlatformViewVisibilityChanged,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                                            }
                                        }
                                    }
                    }

                            CompositionLocalProvider(LocalSteamGlassBackdrop provides
                                liquidGlassBackdrop.takeIf { !isPlatformViewActive && blurBackdropAllowed }) {
                            if (useNavigationRail && dockVisible) {
                                SteamAdaptiveNavigationRail(
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .steamWindowStartPadding()
                                        .steamWindowTopPadding()
                                        .steamWindowBottomOnlyPadding()
                                        .zIndex(2f),
                                    order = activeDockOrder,
                                    selected = currentPage.toDockTab(),
                                    onSelected = { tab ->
                                        pageEntryNonce++
                                        pageHistory = emptyList()
                                        currentPage = tab.toPage()
                                    }
                                )
                            }
                            if (!useNavigationRail && !imeVisible) {
                                SteamLiquidGlassDockVisibility(
                                    visible = dockStyle == SteamDockStyle.LIQUID_GLASS && dockVisible,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .zIndex(1f)
                                ) {
                                    SteamLiquidGlassDock(
                                        order = liquidGlassDockOrder,
                                        selected = currentPage.toDockTab(),
                                        backdrop = liquidGlassBackdrop,
                                        runtimeEffectsEnabled = liquidGlassEffectsEnabled,
                                        onSelected = { tab ->
                                            pageEntryNonce++
                                            pageHistory = emptyList()
                                            currentPage = tab.toPage()
                                        }
                                    )
                                }
                            }
                            if (!useNavigationRail && dockStyle == SteamDockStyle.FIXED && dockVisible) {
                                SteamFixedBottomBar(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .zIndex(1f),
                                    order = fixedDockOrder,
                                    selected = currentPage.toDockTab(),
                                    onSelected = { tab ->
                                        pageEntryNonce++
                                        pageHistory = emptyList()
                                        currentPage = tab.toPage()
                                    }
                                )
                            }
                            }
                }
            }
                    }
                }
    }

}

}

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeChatNotificationIntent(intent)
        consumeExternalSteamLinkIntent(intent)
        consumeWorkshopTaskIntent(intent)
    }

    private fun consumeChatNotificationIntent(intent: Intent?) {
        SteamChatBackground.consumeNotification(intent)?.let { request ->
            pendingChatNotificationRequest.value = request
        }
    }

    private fun consumeWorkshopTaskIntent(intent: Intent?) {
        SteamWorkshopBulkNotifications.consumeOpenIntent(intent)?.let { pendingWorkshopTask.value = it }
    }

    private fun consumeExternalSteamLinkIntent(intent: Intent?) {
        if (intent?.action != Intent.ACTION_VIEW) return
        SteamExternalLinkRouter.route(intent.dataString)?.let { target ->
            pendingExternalSteamLink.value = target
        }
    }

    private fun initializeWebDavAutoBackupDeferred() {
        lifecycleScope.launch {
            delay(STEAM_AUTO_BACKUP_INIT_DELAY_MS)
            runCatching {
                val prefs = getSharedPreferences(STEAM_AUTO_BACKUP_PREFS_NAME, MODE_PRIVATE)
                if (!prefs.getBoolean(STEAM_AUTO_BACKUP_ENABLED_KEY, false)) return@runCatching
                val lastBackupTime = prefs.getLong(STEAM_LAST_BACKUP_TIME_KEY, 0L)
                if (shouldTriggerWebDavAutoBackup(lastBackupTime, System.currentTimeMillis())) {
                    AutoBackupManager(this@MonicaSteamActivity).triggerBackupNow(
                        steamMaFileOnly = true
                    )
                }
            }.onFailure { error ->
                takagi.ru.monica.steam.diagnostics.SteamDiagLogger.append(
                    "webdav_auto_backup_init failed type=${error::class.java.simpleName}"
                )
            }
        }
    }

    private fun shouldTriggerWebDavAutoBackup(lastBackupTime: Long, currentTime: Long): Boolean {
        if (lastBackupTime == 0L) return true
        val calendar = java.util.Calendar.getInstance()
        calendar.timeInMillis = lastBackupTime
        val lastBackupDay = calendar.get(java.util.Calendar.DAY_OF_YEAR)
        val lastBackupYear = calendar.get(java.util.Calendar.YEAR)
        calendar.timeInMillis = currentTime
        val currentDay = calendar.get(java.util.Calendar.DAY_OF_YEAR)
        val currentYear = calendar.get(java.util.Calendar.YEAR)
        val isNewDay = currentYear > lastBackupYear ||
            (currentYear == lastBackupYear && currentDay > lastBackupDay)
        if (!isNewDay) return false
        val hoursSinceLastBackup = (currentTime - lastBackupTime) / (1_000L * 60L * 60L)
        return hoursSinceLastBackup >= STEAM_AUTO_BACKUP_INTERVAL_HOURS
    }

}

private fun MonicaSteamPage.toDockTabOrNull(): SteamDockTab? = when (this) {
    MonicaSteamPage.STEAM -> SteamDockTab.TOKEN
    MonicaSteamPage.LIBRARY -> SteamDockTab.LIBRARY
    MonicaSteamPage.STORE -> SteamDockTab.STORE
    MonicaSteamPage.CHAT -> SteamDockTab.CHAT
    MonicaSteamPage.ME -> SteamDockTab.ME
    MonicaSteamPage.SETTINGS -> SteamDockTab.SETTINGS
    MonicaSteamPage.NEWS -> SteamDockTab.NEWS
    MonicaSteamPage.NOTIFICATIONS -> SteamDockTab.NOTIFICATIONS
    MonicaSteamPage.CONFIRMATIONS -> SteamDockTab.CONFIRMATIONS
    MonicaSteamPage.WISHLIST -> SteamDockTab.WISHLIST
    MonicaSteamPage.INVENTORY -> SteamDockTab.INVENTORY
    MonicaSteamPage.PROFILE -> SteamDockTab.PROFILE
    MonicaSteamPage.ACTIVITY -> SteamDockTab.ACTIVITY
    MonicaSteamPage.MARKET -> SteamDockTab.MARKET
    MonicaSteamPage.COMMUNITY -> SteamDockTab.COMMUNITY
    else -> null
}

private fun MonicaSteamPage.isDockPage(activeOrder: List<SteamDockTab>): Boolean =
    toDockTabOrNull()?.let { it in activeOrder } == true

private fun MonicaSteamPage.toDockTab(): SteamDockTab =
    toDockTabOrNull() ?: SteamDockTab.TOKEN

private fun SteamDockTab.toPage(): MonicaSteamPage = when (this) {
    SteamDockTab.TOKEN -> MonicaSteamPage.STEAM
    SteamDockTab.LIBRARY -> MonicaSteamPage.LIBRARY
    SteamDockTab.STORE -> MonicaSteamPage.STORE
    SteamDockTab.CHAT -> MonicaSteamPage.CHAT
    SteamDockTab.ME -> MonicaSteamPage.ME
    SteamDockTab.SETTINGS -> MonicaSteamPage.SETTINGS
    SteamDockTab.NEWS -> MonicaSteamPage.NEWS
    SteamDockTab.NOTIFICATIONS -> MonicaSteamPage.NOTIFICATIONS
    SteamDockTab.CONFIRMATIONS -> MonicaSteamPage.CONFIRMATIONS
    SteamDockTab.WISHLIST -> MonicaSteamPage.WISHLIST
    SteamDockTab.INVENTORY -> MonicaSteamPage.INVENTORY
    SteamDockTab.PROFILE -> MonicaSteamPage.PROFILE
    SteamDockTab.ACTIVITY -> MonicaSteamPage.ACTIVITY
    SteamDockTab.MARKET -> MonicaSteamPage.MARKET
    SteamDockTab.COMMUNITY -> MonicaSteamPage.COMMUNITY
}

internal fun initialSteamDockPage(order: List<SteamDockTab>): String {
    val first = order.distinct().firstOrNull() ?: return "STEAM"
    return when (first) {
        SteamDockTab.TOKEN -> "STEAM"
        else -> first.name
    }
}

package takagi.ru.monica.steam.library.ui

import androidx.compose.material3.MaterialShapes
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveLinearProgress
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveLoadingIndicator
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveShapeBadge
import takagi.ru.monica.steam.foundation.ui.SteamRefreshActionIcon
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassModalBottomSheet as ModalBottomSheet

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import takagi.ru.monica.steam.library.collections.*
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import takagi.ru.monica.ui.LocalReduceAnimations
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import takagi.ru.monica.steam.workshop.SteamWorkshopEntry
import takagi.ru.monica.steam.workshop.SteamWorkshopScreen
import takagi.ru.monica.steam.library.steamAchievementImageUrls
import takagi.ru.monica.R
import takagi.ru.monica.data.AppSettings
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.library.SteamAchievement
import takagi.ru.monica.steam.library.SteamGame
import takagi.ru.monica.steam.library.SteamGameAchievements
import takagi.ru.monica.steam.library.SteamGamePrice
import takagi.ru.monica.steam.library.achievementSummaryOrNull
import takagi.ru.monica.steam.library.isSteamSouthAsiaPriceCountry
import takagi.ru.monica.steam.navigation.ui.rememberSteamAdaptiveLayout
import takagi.ru.monica.steam.library.SteamLibraryFailureReason
import takagi.ru.monica.steam.library.SteamLibrarySnapshot
import takagi.ru.monica.steam.library.SteamLibraryViewModel
import takagi.ru.monica.steam.library.SteamRegionalPrice
import takagi.ru.monica.steam.library.sortedRegionalPricesForDisplay
import takagi.ru.monica.steam.library.resolvedSteamLibraryCurrency
import takagi.ru.monica.steam.library.analytics.domain.SteamPlayActivityHistory
import takagi.ru.monica.steam.library.analytics.ui.SteamGameDistributionCard
import takagi.ru.monica.steam.library.analytics.ui.SteamPlayHeatMapCard
import takagi.ru.monica.steam.library.filter.domain.countSteamLibraryGames
import takagi.ru.monica.steam.library.filter.ui.SteamLibraryFilterEntry
import takagi.ru.monica.steam.library.filter.ui.SteamLibraryFilterSheet
import takagi.ru.monica.steam.library.gamedata.domain.SteamGameDataPage
import takagi.ru.monica.steam.library.gamedata.domain.steamGameDataPage
import takagi.ru.monica.steam.library.gamedata.ui.SteamGameDataEntry
import takagi.ru.monica.steam.library.gamedata.ui.SteamGameDataWebScreen
import takagi.ru.monica.steam.library.screenshots.domain.SteamGameScreenshotsPage
import takagi.ru.monica.steam.library.screenshots.domain.steamGameScreenshotsPage
import takagi.ru.monica.steam.library.screenshots.ui.SteamGameScreenshotsEntry
import takagi.ru.monica.steam.library.screenshots.ui.SteamGameScreenshotsScreen
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.navigation.ui.steamWindowTopPadding
import takagi.ru.monica.steam.profile.SteamMiniProfileDecor
import takagi.ru.monica.steam.profile.SteamMiniProfileDecorRepository
import takagi.ru.monica.steam.profile.SteamRemoteImageCache
import takagi.ru.monica.steam.foundation.ui.SteamAccountAvatarButton
import takagi.ru.monica.steam.foundation.ui.SteamAvatarImage
import takagi.ru.monica.steam.foundation.ui.SteamEmptyState
import takagi.ru.monica.steam.foundation.ui.LocalSteamAvatarFrameShape
import takagi.ru.monica.steam.foundation.ui.SteamAccountSwitcherSheet
import takagi.ru.monica.steam.foundation.ui.SteamExpressivePullToRefresh
import takagi.ru.monica.steam.foundation.ui.SteamPageOverflowMenu
import takagi.ru.monica.steam.foundation.ui.SteamPageOverflowAction
import takagi.ru.monica.steam.profile.ui.SteamMiniProfileBackgroundLayer
import takagi.ru.monica.steam.profile.viewer.domain.SteamProfileViewerTarget
import takagi.ru.monica.steam.profile.viewer.ui.SteamProfileViewerScreen
import takagi.ru.monica.ui.components.ExpressiveTopBar
import takagi.ru.monica.steam.navigation.steamPageTransition
import takagi.ru.monica.ui.theme.GoogleSansFlexFontFamily
import takagi.ru.monica.utils.SettingsManager

private sealed interface SteamLibraryDestination {
    data object Overview : SteamLibraryDestination
    data object Collections : SteamLibraryDestination
    data object Account : SteamLibraryDestination
    data class Profile(val steamId: String) : SteamLibraryDestination
    data class Game(val appId: Int) : SteamLibraryDestination
    data class GameData(val appId: Int) : SteamLibraryDestination
    data class Workshop(val appId: Int) : SteamLibraryDestination
    data class Screenshots(val appId: Int) : SteamLibraryDestination
}

private fun SteamLibraryDestination.isSteamWebDestination(): Boolean =
    this is SteamLibraryDestination.GameData

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SteamLibraryScreen(
    onNavigateBack: () -> Unit,
    showNavigationBack: Boolean = true,
    onOpenSettings: () -> Unit = {},
    onOpenNotifications: () -> Unit = {},
    onAddSteamAccount: () -> Unit = {},
    onPlatformViewVisibilityChanged: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
    onCollectionVisibilityChanged: (Boolean) -> Unit = {},
    onDetailVisibilityChanged: (Boolean) -> Unit = {},
    onOpenStoreApp: (Int) -> Unit = {},
    onOpenChatShare: (String, takagi.ru.monica.steam.store.share.domain.SteamStoreGameShare) -> Unit = { _, _ -> }
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val reduceAnimations = LocalReduceAnimations.current
    val viewModel: SteamLibraryViewModel = viewModel(
        factory = remember(context) { SteamLibraryViewModel.factory(context) }
    )
    // A retained hidden page has a stopped lifecycle; avoid rebuilding its library UI.
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedGame = state.selectedGame
    var query by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var showAccountSheet by rememberSaveable { mutableStateOf(false) }
    var showAccountDetails by rememberSaveable { mutableStateOf(false) }
    var showSteamProfile by rememberSaveable { mutableStateOf(false) }
    var showRegionalPriceSheet by rememberSaveable { mutableStateOf(false) }
    var gameDataAppId by rememberSaveable { mutableStateOf<Int?>(null) }
    var workshopAppId by rememberSaveable { mutableStateOf<Int?>(null) }
    var screenshotsAppId by rememberSaveable { mutableStateOf<Int?>(null) }
    val selectedAccount = state.accounts.firstOrNull { it.id == state.selectedAccountId }
        ?: state.accounts.firstOrNull()
    val collectionScope = "${state.storageSource}|${state.selectedAccountId}|${selectedAccount?.steamId}"
    var showCollectionsPage by rememberSaveable(collectionScope) { mutableStateOf(false) }
    val collectionPageState = rememberSaveableStateHolder()
    val accountDetailsVisible = showAccountDetails && selectedAccount != null
    val reportDetailVisibility by androidx.compose.runtime.rememberUpdatedState(onDetailVisibilityChanged)
    androidx.compose.runtime.SideEffect { reportDetailVisibility(selectedGame != null) }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { reportDetailVisibility(false) } }
    val libraryDestination = when {
        workshopAppId != null && selectedGame != null -> SteamLibraryDestination.Workshop(requireNotNull(workshopAppId))
        screenshotsAppId != null && selectedGame != null ->
            SteamLibraryDestination.Screenshots(requireNotNull(screenshotsAppId))
        gameDataAppId != null && selectedGame != null ->
            SteamLibraryDestination.GameData(requireNotNull(gameDataAppId))
        selectedGame != null -> SteamLibraryDestination.Game(selectedGame.appId)
        showCollectionsPage -> SteamLibraryDestination.Collections
        showSteamProfile && selectedAccount?.hasRealSteamId == true ->
            SteamLibraryDestination.Profile(selectedAccount.steamId)
        accountDetailsVisible -> SteamLibraryDestination.Account
        else -> SteamLibraryDestination.Overview
    }
    BackHandler(
        enabled = workshopAppId != null || screenshotsAppId != null || gameDataAppId != null || selectedGame != null ||
            showSteamProfile || accountDetailsVisible || showCollectionsPage
    ) {
        when {
            workshopAppId != null -> workshopAppId = null
            screenshotsAppId != null -> screenshotsAppId = null
            gameDataAppId != null -> gameDataAppId = null
            selectedGame != null -> viewModel.closeGame()
            showCollectionsPage -> showCollectionsPage = false
            showSteamProfile -> showSteamProfile = false
            else -> showAccountDetails = false
        }
    }
    AnimatedContent(
        targetState = libraryDestination,
        modifier = modifier,
        transitionSpec = {
            if (initialState.isSteamWebDestination() || targetState.isSteamWebDestination()) {
                EnterTransition.None togetherWith ExitTransition.None
            } else {
                steamPageTransition(reduceAnimations, forward = targetState != SteamLibraryDestination.Overview)
            }
        },
        label = "SteamLibraryNavigation"
    ) { destination ->
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (destination is SteamLibraryDestination.Overview) {
                    ExpressiveTopBar(
                        title = stringResource(R.string.steam_library_title),
                        searchQuery = query,
                        onSearchQueryChange = { query = it },
                        isSearchExpanded = searchExpanded,
                        onSearchExpandedChange = { searchExpanded = it },
                        searchHint = stringResource(R.string.steam_library_search_hint),
                        modifier = Modifier.steamWindowTopPadding(),
                        navigationIcon = if (showNavigationBack) {
                            {
                                IconButton(onClick = onNavigateBack) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = stringResource(R.string.back)
                                    )
                                }
                            }
                        } else null,
                        actions = {
                            SteamAccountAvatarButton(
                                account = selectedAccount,
                                onClick = { showAccountSheet = true },
                                enabled = state.accounts.isNotEmpty() ||
                                    state.mdbxDatabases.isNotEmpty()
                            )
                            IconButton(onClick = { searchExpanded = true }) {
                                Icon(
                                    Icons.Default.Search,
                                    contentDescription = stringResource(R.string.steam_library_search)
                                )
                            }
                            SteamPageOverflowMenu(
                                refreshing = state.loadingLibrary,
                                onRefresh = viewModel::refreshLibrary,
                                onOpenNotifications = onOpenNotifications,
                                onOpenSettings = onOpenSettings,
                                additionalActions = listOf(
                                    SteamPageOverflowAction(
                                        label = steamCollectionsMenuLabel(state.collectionSelection, state.collections),
                                        icon = Icons.Default.Folder,
                                        enabled = state.snapshot != null,
                                        onClick = { showCollectionsPage = true }
                                    ),
                                    SteamPageOverflowAction(
                                        label = stringResource(
                                            if (state.syncingAchievementProgress) {
                                                R.string.steam_library_force_resync_achievements
                                            } else {
                                                R.string.steam_library_sync_all_achievements
                                            }
                                        ),
                                        icon = Icons.Default.Sync,
                                        enabled = selectedAccount != null &&
                                            state.snapshot?.accountId == selectedAccount.id &&
                                            !state.loadingLibrary,
                                        onClick = {
                                            val forceRestart = state.syncingAchievementProgress
                                            val started = viewModel.syncAllAchievementProgress()
                                            android.widget.Toast.makeText(
                                                context,
                                                if (started) {
                                                    if (forceRestart) {
                                                        R.string.steam_library_force_resync_started
                                                    } else {
                                                        R.string.steam_library_sync_started
                                                    }
                                                } else {
                                                    R.string.steam_library_sync_unavailable
                                                },
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                )
                            )
                        }
                    )
                }
            }
        ) { padding ->
            val reduceMotion = LocalReduceAnimations.current
            val motionScheme = MaterialTheme.motionScheme
            AnimatedContent(
                targetState = destination,
                transitionSpec = {
                    val accountScale = (initialState == SteamLibraryDestination.Overview && targetState == SteamLibraryDestination.Account) ||
                        (initialState == SteamLibraryDestination.Account && targetState == SteamLibraryDestination.Overview)
                    if (reduceMotion || !accountScale) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else if (targetState == SteamLibraryDestination.Account) {
                        (scaleIn(
                            initialScale = 0.90f,
                            animationSpec = motionScheme.defaultSpatialSpec()
                        ) + fadeIn(motionScheme.fastEffectsSpec())) togetherWith
                            (scaleOut(
                                targetScale = 1.04f,
                                animationSpec = motionScheme.fastSpatialSpec()
                            ) + fadeOut(motionScheme.fastEffectsSpec()))
                    } else {
                        (scaleIn(
                            initialScale = 1.04f,
                            animationSpec = motionScheme.defaultSpatialSpec()
                        ) + fadeIn(motionScheme.fastEffectsSpec())) togetherWith
                            (scaleOut(
                                targetScale = 0.90f,
                                animationSpec = motionScheme.fastSpatialSpec()
                            ) + fadeOut(motionScheme.fastEffectsSpec()))
                    }
                },
                label = "steam_library_destination_transition"
            ) { currentDestination ->
            when (currentDestination) {
                SteamLibraryDestination.Collections -> collectionPageState.SaveableStateProvider(collectionScope) {
                    SteamCollectionsScreen(state.collections, state.snapshot?.games.orEmpty(), state.collectionSelection,
                        onSelect = viewModel::selectCollection, onRefresh = viewModel::refreshCollections,
                        onChange = viewModel::changeCollection, onBack = { showCollectionsPage = false },
                        onOpenGame = { viewModel.openGame(it, loadDetails = false) }, modifier = Modifier.fillMaxSize().padding(padding))
                }
                is SteamLibraryDestination.Workshop -> SteamWorkshopScreen(
                    appId = currentDestination.appId,
                    gameName = selectedGame?.name.orEmpty(),
                    account = selectedAccount,
                    source = state.storageSource,
                    onBack = { workshopAppId = null },
                    modifier = Modifier.fillMaxSize().padding(padding)
                )
                is SteamLibraryDestination.Game -> {
                    val game = selectedGame
                        ?: state.snapshot?.games?.firstOrNull { it.appId == currentDestination.appId }
                    if (game != null) {
                        takagi.ru.monica.steam.store.ui.SteamStoreScreen(
                            initialAppId = game.appId,
                            initialPersonalStats = true,
                            initialDetailName = game.name,
                            onDetailClosed = viewModel::closeGame,
                            onNavigateBack = viewModel::closeGame,
                            onAddSteamAccount = onAddSteamAccount,
                            onOpenChatShare = onOpenChatShare,
                            onCollectionVisibilityChanged = onCollectionVisibilityChanged,
                            onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                            modifier = Modifier.fillMaxSize().padding(padding),
                            viewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                                key = "library_game_detail",
                                factory = takagi.ru.monica.steam.store.presentation.SteamStoreViewModel.factory(context)
                            )
                        )
                    }
                }
                is SteamLibraryDestination.GameData -> {
                    val account = selectedAccount
                    val page = steamGameDataPage(
                        steamId = account?.steamId,
                        appId = currentDestination.appId
                    )
                    if (account != null && page != null) {
                        SteamGameDataWebScreen(
                            page = page,
                            account = account,
                            onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                            onClose = { gameDataAppId = null },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        )
                    } else {
                        LaunchedEffect(currentDestination.appId, account?.steamId) {
                            gameDataAppId = null
                        }
                    }
                }
                is SteamLibraryDestination.Screenshots -> {
                    val account = selectedAccount
                    val game = selectedGame
                        ?: state.snapshot?.games?.firstOrNull { it.appId == currentDestination.appId }
                    val page = steamGameScreenshotsPage(
                        steamId = account?.steamId,
                        appId = currentDestination.appId
                    )
                    if (account != null && page != null && game != null) {
                        SteamGameScreenshotsScreen(
                            page = page,
                            account = account,
                            gameName = game.name,
                            onBack = { screenshotsAppId = null },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        )
                    } else {
                        LaunchedEffect(currentDestination.appId, account?.steamId) {
                            screenshotsAppId = null
                        }
                    }
                }
                SteamLibraryDestination.Account -> {
                    val context = androidx.compose.ui.platform.LocalContext.current
                    val settingsManager = remember(context) {
                        SettingsManager(context.applicationContext)
                    }
                    val appSettings by settingsManager.settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())
                    selectedAccount?.let { account ->
                        SteamAccountDetail(
                            account = account,
                            snapshot = state.snapshot,
                            playActivity = state.playActivity,
                            fromCache = state.snapshotFromCache,
                            loading = state.loadingLibrary,
                            failure = state.libraryFailure,
                            appSettings = appSettings,
                            onNavigateBack = { showAccountDetails = false },
                            onOpenSteamProfile = { showSteamProfile = true },
                            onOpenStoreApp = onOpenStoreApp,
                            onRefresh = viewModel::refreshLibrary,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        )
                    }
                }
                is SteamLibraryDestination.Profile -> {
                    selectedAccount?.let { account ->
                        SteamProfileViewerScreen(
                            viewerAccount = account,
                            target = SteamProfileViewerTarget(
                                steamId = currentDestination.steamId,
                                fallbackName = account.displayName.ifBlank { account.accountName }
                            ),
                            onNavigateBack = { showSteamProfile = false },
                            modifier = Modifier.fillMaxSize().padding(padding),
                            knownSelfGames = state.snapshot?.games.orEmpty()
                        )
                    }
                }
                SteamLibraryDestination.Overview -> SteamExpressivePullToRefresh(
                    showIndicator = false,
                    refreshing = state.loadingLibrary,
                    onRefresh = viewModel::refreshLibrary,
                    modifier = Modifier.fillMaxSize().padding(padding)
                ) {
                    SteamLibraryOverview(
                        state = state,
                        query = query,
                        onOpenGame = { viewModel.openGame(it, loadDetails = false) },
                        onOpenAccountDetails = { showAccountDetails = true },
                        onRetry = viewModel::refreshLibrary,
                        onSyncAllAchievements = { viewModel.syncAllAchievementProgress() },
                        onRefreshCollections = viewModel::refreshCollections,
                        onSelectCollection = viewModel::selectCollection,
                        onAddAccount = onAddSteamAccount,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            }
        }
    }
    if (showAccountSheet && selectedGame == null && !accountDetailsVisible) {
        SteamAccountSwitcherSheet(
            accounts = state.accounts,
            selectedAccountId = state.selectedAccountId,
            storageSource = state.storageSource,
            mdbxDatabases = state.mdbxDatabases,
            loading = state.accountsLoading,
            errorMessage = state.accountSourceError,
            onSelectStorageSource = viewModel::selectStorageSource,
            onSelectAccount = { accountId ->
                viewModel.selectAccount(accountId)
                showAccountSheet = false
            },
            onAddAccount = onAddSteamAccount,
            onRefresh = viewModel::refreshAccountSource,
            onDismiss = { showAccountSheet = false }
        )
    }
    if (showRegionalPriceSheet && selectedGame != null) {
        SteamRegionalPriceSheet(
            game = selectedGame,
            loading = state.loadingRegionalPrices,
            failure = state.regionalPriceFailure,
            onRetry = { viewModel.loadRegionalPrices(selectedGame, force = true) },
            onDismiss = { showRegionalPriceSheet = false }
        )
    }
}

@Composable
private fun SteamLibraryOverview(
    state: takagi.ru.monica.steam.library.SteamLibraryUiState,
    query: String,
    onOpenGame: (SteamGame) -> Unit,
    onOpenAccountDetails: () -> Unit,
    onRetry: () -> Unit,
    onSyncAllAchievements: () -> Unit,
    onRefreshCollections: () -> Unit,
    onSelectCollection: (String?) -> Unit,
    onAddAccount: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val adaptiveLayout = rememberSteamAdaptiveLayout()
    val gameColumns = if (adaptiveLayout.useTwoPaneLayout) 2 else 1
    val dockContentClearance = LocalSteamDockContentClearance.current
    val context = androidx.compose.ui.platform.LocalContext.current
    val settingsManager = remember(context) { SettingsManager(context.applicationContext) }
    val appSettings by settingsManager.settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())
    val filterPreferences = remember(context) {
        SteamLibraryFilterPreferences(context.applicationContext)
    }
    var filterSelection by remember(state.selectedAccountId) {
        mutableStateOf(filterPreferences.load(state.selectedAccountId))
    }
    var showFilterSheet by rememberSaveable(state.selectedAccountId) { mutableStateOf(false) }
    val snapshot = state.snapshot
    val collectionScope = "${state.storageSource}|${state.selectedAccountId}|${state.accounts.firstOrNull { it.id == state.selectedAccountId }?.steamId}"
    val selectedCollection = state.collectionSelection
    val collectionSnapshot = state.collections.snapshot
    LaunchedEffect(collectionSnapshot) {
        if (collectionSnapshot != null && selectedCollection != null &&
            (selectedCollection == "" && !collectionSnapshot.canIdentifyUnfiled ||
            selectedCollection != "" && collectionSnapshot.collections.none { it.id == selectedCollection && it.editable })) onSelectCollection(null)
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, collectionScope) {
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) onRefreshCollections() }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }
    val collectionSourceGames = remember(snapshot, collectionSnapshot, selectedCollection) {
        val ids = collectionGames(snapshot?.games.orEmpty().map { it.appId }.toSet(), selectedCollection, collectionSnapshot)
        snapshot?.games.orEmpty().filter { it.appId in ids }
    }
    val sections = remember(collectionSourceGames, query, filterSelection) {
        buildSteamLibrarySections(collectionSourceGames, query, filterSelection)
    }
    val filteredCount = remember(sections) { sections.sumOf { it.games.size } }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = dockContentClearance + 16.dp)
    ) {
        item {
            SteamAccountHeroSwitcher(
                accounts = state.accounts,
                selectedAccountId = state.selectedAccountId,
                snapshot = snapshot,
                appSettings = appSettings,
                onOpenAccountDetails = onOpenAccountDetails
            )
        }
        if (
            appSettings.showAchievementSyncCard &&
            (state.syncingAchievementProgress || state.achievementProgressFailure != null)
        ) {
            item(key = "achievement_progress_sync_status") {
                SteamAchievementSyncStatus(
                    syncing = state.syncingAchievementProgress,
                    completedGames = state.achievementSyncCompletedGames,
                    totalGames = state.achievementSyncTotalGames,
                    failureMessage = state.achievementProgressFailure?.let {
                        if (state.achievementProgressPartialFailure) {
                            stringResource(R.string.steam_library_achievement_sync_partial_failure)
                        } else {
                            libraryFailureLabel(it)
                        }
                    },
                    onRetry = onSyncAllAchievements,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
        if (snapshot == null) {
            item {
                if (state.accounts.isEmpty()) {
                    SteamEmptyState(
                        icon = Icons.Default.SportsEsports,
                        title = stringResource(R.string.steam_empty_title),
                        message = stringResource(R.string.steam_library_no_accounts),
                        modifier = Modifier.fillParentMaxHeight(0.8f)
                    ) {
                        Button(onClick = onAddAccount) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.steam_add_account_button))
                        }
                    }
                } else {
                    LibraryStateMessage(
                        failure = state.libraryFailure,
                        loading = state.loadingLibrary,
                        onRetry = onRetry,
                        modifier = Modifier.fillParentMaxHeight(0.8f)
                    )
                }
            }
            return@LazyColumn
        }
        item {
            SteamLibraryFilterEntry(
                selection = filterSelection,
                filteredCount = filteredCount,
                totalCount = snapshot.games.distinctBy(SteamGame::appId).size,
                onClick = { showFilterSheet = true },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
        if (sections.all { it.games.isEmpty() }) {
            item {
                SteamLibraryEmptySearch(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
                )
            }
        } else {
            sections.forEach { section ->
                if (section.games.isNotEmpty()) {
                    item(key = "section_${section.type.name}") {
                        SteamGameSectionHeader(section)
                    }
                    if (gameColumns == 1) {
                        itemsIndexed(
                            items = section.games,
                            key = { _, game -> steamLibraryGameLazyKey(section.type, game) }
                        ) { _, game ->
                            SteamGameLibraryRow(game = game, onClick = { onOpenGame(game) })
                        }
                    } else {
                        items(
                            items = section.games.chunked(gameColumns),
                            key = { row ->
                                row.joinToString("_") { game ->
                                    steamLibraryGameLazyKey(section.type, game)
                                }
                            }
                        ) { row ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                row.forEach { game ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        SteamGameLibraryRow(
                                            game = game,
                                            onClick = { onOpenGame(game) }
                                        )
                                    }
                                }
                                repeat(gameColumns - row.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    val sheetSnapshot = snapshot
    if (showFilterSheet && sheetSnapshot != null) {
        SteamLibraryFilterSheet(
            selection = filterSelection,
            totalCount = sheetSnapshot.games.distinctBy(SteamGame::appId).size,
            filteredCount = { pending ->
                countSteamLibraryGames(collectionSourceGames, query, pending)
            },
            onApply = { applied ->
                filterSelection = applied
                filterPreferences.save(state.selectedAccountId, applied)
                showFilterSheet = false
            },
            onDismiss = { showFilterSheet = false }
        )
    }
}

@Composable
private fun SteamAccountHeroSwitcher(
    accounts: List<SteamAccount>,
    selectedAccountId: Long?,
    snapshot: SteamLibrarySnapshot?,
    appSettings: AppSettings,
    onOpenAccountDetails: () -> Unit
) {
    if (accounts.isEmpty()) {
        Spacer(modifier = Modifier.height(8.dp))
        return
    }
    val account = accounts.firstOrNull { it.id == selectedAccountId } ?: accounts.first()
    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
        SteamAccountHeroCard(
            account = account,
            snapshot = snapshot.takeIf { account.id == selectedAccountId },
            appSettings = appSettings,
            onClick = onOpenAccountDetails
        )
    }
}

@Composable
private fun SteamAccountHeroCard(
    account: SteamAccount,
    snapshot: SteamLibrarySnapshot?,
    appSettings: AppSettings,
    onClick: () -> Unit
) {
    val decor = rememberSteamMiniProfileDecor(account)
    val displayName = decor?.personaName?.takeIf(String::isNotBlank)
        ?: account.displayName.ifBlank { account.accountName.ifBlank { account.visibleSteamId } }
    val levelLabel = decor?.level?.let { level ->
        stringResource(R.string.steam_library_level, level)
    }
    val gamesLabel = snapshot?.let {
        stringResource(R.string.steam_library_games_short, it.gameCount)
    }
    val identityFacts = listOfNotNull(levelLabel, gamesLabel).joinToString(" · ")

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SteamLibraryLayoutTokens.OverviewHeroCornerRadius),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = SteamLibraryLayoutTokens.OverviewHeroMinHeight)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primaryContainer,
                            MaterialTheme.colorScheme.tertiaryContainer
                        )
                    )
                )
        ) {
            if (account.hasRealSteamId) {
                SteamMiniProfileBackgroundLayer(
                    steamId = account.steamId,
                    enabled = true,
                    allowMotion = !appSettings.reduceAnimations,
                    modifier = Modifier.matchParentSize()
                )
            }
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.44f),
                                Color.Black.copy(alpha = 0.28f),
                                Color.Black.copy(alpha = 0.80f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = SteamLibraryLayoutTokens.OverviewHeroMinHeight)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SteamFramedAvatar(account = account, decor = decor, compact = true)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = displayName.ifBlank { "Steam" },
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = GoogleSansFlexFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 23.sp,
                                letterSpacing = 0.sp
                            ),
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (identityFacts.isNotEmpty()) {
                            Text(
                                text = identityFacts,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = GoogleSansFlexFontFamily,
                                    letterSpacing = 0.sp
                                ),
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = stringResource(R.string.steam_library_open_account_details),
                        tint = Color.White.copy(alpha = 0.88f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HeroMetric(
                        label = stringResource(R.string.steam_library_total_playtime),
                        value = snapshot?.let { formatHeroPlaytime(it.totalPlaytimeMinutes) } ?: "—",
                        modifier = Modifier.weight(0.95f)
                    )
                    HeroMetric(
                        label = stringResource(R.string.steam_library_inventory_count),
                        value = snapshot?.inventoryItemCount?.toString() ?: "—",
                        modifier = Modifier.weight(0.85f)
                    )
                    HeroMetric(
                        label = stringResource(R.string.steam_library_estimated_value),
                        value = snapshot?.takeIf { it.pricedGameCount > 0 }?.let {
                            formatAccountHeroPrice(
                                resolvedSteamLibraryCurrency(it),
                                it.estimatedReplacementValueMinor
                            )
                        } ?: "—",
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamAccountDetail(
    account: SteamAccount,
    snapshot: SteamLibrarySnapshot?,
    playActivity: SteamPlayActivityHistory?,
    fromCache: Boolean,
    loading: Boolean,
    failure: SteamLibraryFailureReason?,
    appSettings: AppSettings,
    onNavigateBack: () -> Unit,
    onOpenSteamProfile: () -> Unit,
    onOpenStoreApp: (Int) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockContentClearance = LocalSteamDockContentClearance.current
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = dockContentClearance + 16.dp)
    ) {
        item {
            SteamAccountDetailHero(
                account = account,
                snapshot = snapshot,
                appSettings = appSettings,
                loading = loading,
                onNavigateBack = onNavigateBack,
                onRefresh = onRefresh
            )
        }
        item {
            FilledTonalButton(
                onClick = onOpenSteamProfile,
                enabled = account.hasRealSteamId,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
                    .heightIn(min = 52.dp)
            ) {
                Icon(Icons.Default.Person, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.steam_profile_open_game_profile))
            }
        }
        if (snapshot == null) {
            item {
                LibraryStateMessage(
                    failure = failure,
                    loading = loading,
                    onRetry = onRefresh,
                    modifier = Modifier.padding(16.dp)
                )
            }
            return@LazyColumn
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.steam_library_account_overview),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = GoogleSansFlexFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        letterSpacing = 0.sp
                    )
                )
                SteamAccountValueCard(
                    label = stringResource(R.string.steam_library_estimated_value),
                    value = if (snapshot.pricedGameCount > 0) {
                        formatPrice(
                            resolvedSteamLibraryCurrency(snapshot),
                            snapshot.estimatedReplacementValueMinor
                        )
                    } else {
                        stringResource(R.string.steam_library_price_unavailable)
                    }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SteamAccountDetailMetric(
                        label = stringResource(R.string.steam_library_game_count),
                        value = snapshot.gameCount.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    SteamAccountDetailMetric(
                        label = stringResource(R.string.steam_library_inventory_count),
                        value = snapshot.inventoryItemCount?.toString() ?: "—",
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SteamAccountDetailMetric(
                        label = stringResource(R.string.steam_library_total_playtime),
                        value = formatPlaytime(snapshot.totalPlaytimeMinutes),
                        modifier = Modifier.weight(1f)
                    )
                    SteamAccountDetailMetric(
                        label = stringResource(R.string.steam_library_recent_playtime),
                        value = formatPlaytime(snapshot.recentPlaytimeMinutes),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SteamAccountDetailMetric(
                        label = stringResource(R.string.steam_library_played_games),
                        value = snapshot.games.count { it.playtimeForeverMinutes > 0 }.toString(),
                        modifier = Modifier.weight(1f)
                    )
                    SteamAccountDetailMetric(
                        label = stringResource(R.string.steam_library_unplayed_games),
                        value = snapshot.games.count { it.playtimeForeverMinutes == 0 }.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Text(
                    text = stringResource(
                        R.string.steam_library_price_coverage,
                        snapshot.pricedGameCount,
                        snapshot.gameCount,
                        (snapshot.priceCoverage * 100).toInt()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                snapshot.inventoryFailure?.let {
                    Text(
                        text = stringResource(R.string.steam_library_inventory_cache_kept),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(
                            R.string.steam_library_last_updated,
                            formatDateTime(snapshot.fetchedAt)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (fromCache) {
                        Text(
                            text = stringResource(R.string.steam_library_offline_cache),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SteamGameDistributionCard(
                    snapshot = snapshot,
                    onOpenGame = onOpenStoreApp
                )
                SteamPlayHeatMapCard(history = playActivity)
            }
        }
    }
}

@Composable
private fun SteamAccountDetailHero(
    account: SteamAccount,
    snapshot: SteamLibrarySnapshot?,
    appSettings: AppSettings,
    loading: Boolean,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit
) {
    val decor = rememberSteamMiniProfileDecor(account)
    val displayName = decor?.personaName?.takeIf(String::isNotBlank)
        ?: account.displayName.ifBlank { account.accountName.ifBlank { account.visibleSteamId } }
    val background = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(320.dp)
            .clipToBounds()
            .background(MaterialTheme.colorScheme.primaryContainer)
    ) {
        if (account.hasRealSteamId) {
            SteamMiniProfileBackgroundLayer(
                steamId = account.steamId,
                enabled = true,
                allowMotion = !appSettings.reduceAnimations,
                modifier = Modifier.matchParentSize()
            )
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Black.copy(alpha = 0.18f),
                        0.55f to Color.Black.copy(alpha = 0.38f),
                        0.82f to background.copy(alpha = 0.9f),
                        1f to background
                    )
                )
        )
        Surface(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 8.dp, top = 8.dp)
                .size(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            tonalElevation = 2.dp
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
        }
        Surface(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(end = 8.dp, top = 8.dp)
                .size(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            tonalElevation = 2.dp
        ) {
            IconButton(onClick = onRefresh, enabled = !loading) {
                SteamRefreshActionIcon(loading, Icons.Default.Refresh, stringResource(R.string.refresh))
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SteamFramedAvatar(account = account, decor = decor)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayName.ifBlank { "Steam" },
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = GoogleSansFlexFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp,
                            lineHeight = 34.sp,
                            letterSpacing = 0.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = listOfNotNull(
                            decor?.level?.let { stringResource(R.string.steam_library_level, it) },
                            snapshot?.let { stringResource(R.string.steam_library_games_short, it.gameCount) }
                        ).joinToString(" · "),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = account.visibleSteamId,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamAccountDetailMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.heightIn(min = 112.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val metricSize = when {
                value.length > 12 -> 17.sp
                value.length > 9 -> 20.sp
                value.length > 6 -> 24.sp
                else -> 30.sp
            }
            val metricLine = when {
                value.length > 12 -> 21.sp
                value.length > 9 -> 24.sp
                value.length > 6 -> 28.sp
                else -> 34.sp
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = GoogleSansFlexFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = metricSize,
                    lineHeight = metricLine,
                    letterSpacing = 0.sp,
                    fontFeatureSettings = "tnum"
                ),
                softWrap = true
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontFamily = GoogleSansFlexFontFamily,
                    letterSpacing = 0.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                softWrap = true
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamAccountValueCard(
    label: String,
    value: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 152.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    modifier = Modifier.weight(1f)
                )
                SteamExpressiveShapeBadge(
                    icon = Icons.Default.Storefront,
                    polygon = MaterialShapes.Gem,
                    containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    size = 38.dp,
                    iconSize = 18.dp
                )
            }
            Text(
                text = value,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = GoogleSansFlexFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = accountValueTextSize(value),
                    lineHeight = accountValueLineHeight(value),
                    letterSpacing = 0.sp,
                    fontFeatureSettings = "tnum"
                ),
                softWrap = true
            )
        }
    }
}

private fun accountValueTextSize(value: String) = when {
    value.length > 18 -> 24.sp
    value.length > 14 -> 28.sp
    value.length > 10 -> 32.sp
    else -> 36.sp
}

private fun accountValueLineHeight(value: String) = when {
    value.length > 18 -> 29.sp
    value.length > 14 -> 33.sp
    value.length > 10 -> 37.sp
    else -> 41.sp
}

@Composable
private fun rememberSteamMiniProfileDecor(account: SteamAccount): SteamMiniProfileDecor? {
    val context = androidx.compose.ui.platform.LocalContext.current
    val decorRepository = remember(context) {
        SteamMiniProfileDecorRepository.get(context.applicationContext)
    }
    val decor by produceState<SteamMiniProfileDecor?>(
        initialValue = null,
        key1 = account.steamId
    ) {
        value = if (account.hasRealSteamId) decorRepository.load(account.steamId) else null
    }
    return decor
}

@Composable
private fun SteamFramedAvatar(
    account: SteamAccount,
    decor: SteamMiniProfileDecor?,
    compact: Boolean = false
) {
    val frame = rememberSteamRemoteImage(decor?.avatarFrameUrl)
    val frameSize = if (compact) SteamLibraryLayoutTokens.OverviewHeroFrameSize else 82.dp
    val avatarSize = if (compact) SteamLibraryLayoutTokens.OverviewHeroAvatarSize else 68.dp
    val avatarShape = LocalSteamAvatarFrameShape.current
    Box(modifier = Modifier.size(frameSize), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(avatarSize)
                .clip(avatarShape)
        ) {
            SteamAvatarImage(
                account = account,
                size = avatarSize,
                modifier = Modifier.fillMaxSize(),
                shape = avatarShape
            )
        }
        frame?.let { image ->
            Image(
                bitmap = image,
                contentDescription = stringResource(R.string.steam_library_avatar_frame),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}

@Composable
private fun HeroMetric(label: String, value: String, modifier: Modifier = Modifier) {
    val valueSize = when {
        value.length > 12 -> 12.sp
        value.length > 9 -> 13.sp
        else -> 15.sp
    }
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = GoogleSansFlexFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = valueSize,
                lineHeight = (valueSize.value + 3f).sp,
                letterSpacing = 0.sp,
                fontFeatureSettings = "tnum"
            ),
            color = Color.White,
            softWrap = true
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = GoogleSansFlexFontFamily,
                letterSpacing = 0.sp
            ),
            color = Color.White.copy(alpha = 0.82f),
            softWrap = true
        )
    }
}

@Composable
private fun SteamGameSectionHeader(section: SteamLibraryGameSection) {
    Text(
        text = steamLibrarySectionLabel(section.type, section.games.size),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 16.dp, bottom = 8.dp)
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SteamGameLibraryRow(game: SteamGame, onClick: () -> Unit, modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null, selected: Boolean? = null, showDivider: Boolean = true, enabled: Boolean = true, smallIcon: Boolean = false) {
    val achievementSummary = game.achievementSummaryOrNull()
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = if (smallIcon) 68.dp else 84.dp)
                .combinedClickable(enabled = enabled, onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = if (smallIcon) 12.dp else 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (smallIcon) 12.dp else 10.dp)
        ) {
            if (smallIcon) GameIcon(game, size = 44.dp, modifier = Modifier.testTag("collection_game_icon_${game.appId}")) else SteamGameBanner(game)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = game.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (game.isFamilyShared) {
                        SteamFamilySharedBadge()
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = formatGameHours(game.playtimeForeverMinutes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (game.playtimeRecentMinutes > 0) {
                        Text(
                            text = stringResource(
                                R.string.steam_library_recent_increment,
                                formatGameHours(game.playtimeRecentMinutes)
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }
            }
            if (selected != null) { Checkbox(selected, null) }
            if (achievementSummary != null && selected == null) {
                val achievementColor = if (achievementSummary.isPerfect) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
                Column(
                    modifier = Modifier.widthIn(min = 64.dp),
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (achievementSummary.isPerfect) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = stringResource(
                                    R.string.steam_library_perfect_achievement
                                ),
                                tint = achievementColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = stringResource(
                                R.string.steam_library_achievement_percent,
                                achievementSummary.percent
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = achievementColor,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = stringResource(
                            R.string.steam_library_achievement_short,
                            achievementSummary.unlocked,
                            achievementSummary.total
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = achievementColor,
                        maxLines = 1
                    )
                }
            } else if (selected == null && game.achievementTotalCount == 0) {
                Text(
                    text = "-/-",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
        if (showDivider) HorizontalDivider(modifier = Modifier.padding(start = 144.dp, end = 16.dp))
    }
}

@Composable
private fun SteamFamilySharedBadge() {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Groups,
                contentDescription = null,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.steam_library_family_shared),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SteamGameBanner(game: SteamGame) {
    val image = rememberSteamRemoteImage(steamGameImageUrls(game))
    Surface(
        modifier = Modifier
            .width(112.dp)
            .height(64.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        shape = RoundedCornerShape(14.dp)
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = game.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.SportsEsports, contentDescription = game.name)
            }
        }
    }
}

internal fun steamGameImageUrls(game: SteamGame): List<String> {
    val iconUrl = game.iconHash.takeIf(String::isNotBlank)?.let {
        "https://media.steampowered.com/steamcommunity/public/images/apps/${game.appId}/$it.jpg"
    }
    return listOfNotNull(
        game.headerImageUrl.takeIf(String::isNotBlank),
        "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/${game.appId}/header.jpg",
        "https://cdn.akamai.steamstatic.com/steam/apps/${game.appId}/header.jpg",
        "https://shared.fastly.steamstatic.com/store_item_assets/steam/apps/${game.appId}/capsule_231x87.jpg",
        "https://cdn.akamai.steamstatic.com/steam/apps/${game.appId}/capsule_231x87.jpg",
        iconUrl
    ).distinct()
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamLibraryEmptySearch(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SteamExpressiveShapeBadge(
                icon = Icons.Default.Search,
                polygon = MaterialShapes.Cookie9Sided,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                size = 56.dp,
                iconSize = 26.dp
            )
            Text(
                text = stringResource(R.string.steam_library_no_matching_games),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun steamLibrarySectionLabel(type: SteamLibraryGameSectionType, count: Int): String {
    return stringResource(
        when (type) {
            SteamLibraryGameSectionType.RECENT -> R.string.steam_library_section_recent
            SteamLibraryGameSectionType.PLAYED -> R.string.steam_library_section_played
            SteamLibraryGameSectionType.UNPLAYED -> R.string.steam_library_section_unplayed
            SteamLibraryGameSectionType.RESULTS -> R.string.steam_library_section_results
        },
        count
    )
}

internal fun steamAchievementLazyKey(index: Int, achievement: SteamAchievement): String =
    "${achievement.apiName.ifBlank { "achievement" }}-$index"

internal fun steamRegionalPriceLazyKey(index: Int, price: SteamRegionalPrice): String =
    "${price.countryCode.uppercase(Locale.ROOT)}-$index"

@Composable
private fun LibrarySummary(snapshot: SteamLibrarySnapshot) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryCell(
                label = stringResource(R.string.steam_library_game_count),
                value = snapshot.gameCount.toString(),
                modifier = Modifier.weight(1f)
            )
            SummaryCell(
                label = stringResource(R.string.steam_library_total_playtime),
                value = formatPlaytime(snapshot.totalPlaytimeMinutes),
                modifier = Modifier.weight(1f)
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SummaryCell(
                label = stringResource(R.string.steam_library_recent_playtime),
                value = formatPlaytime(snapshot.recentPlaytimeMinutes),
                modifier = Modifier.weight(1f)
            )
            SummaryCell(
                label = stringResource(R.string.steam_library_estimated_value),
                value = if (snapshot.pricedGameCount == 0) "-" else {
                    formatPrice(
                        resolvedSteamLibraryCurrency(snapshot),
                        snapshot.estimatedReplacementValueMinor
                    )
                },
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            stringResource(
                R.string.steam_library_price_coverage,
                snapshot.pricedGameCount,
                snapshot.gameCount,
                (snapshot.priceCoverage * 100).toInt()
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        snapshot.priceFailure?.let { failure ->
            Text(
                libraryFailureLabel(failure),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.tertiary
            )
        }
    }
}

@Composable
private fun SummaryCell(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = MaterialTheme.shapes.small
    ) {
        Column(Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SteamGameDetail(
    game: SteamGame,
    priceRegion: String,
    gameDataPage: SteamGameDataPage?,
    screenshotsPage: SteamGameScreenshotsPage?,
    achievements: SteamGameAchievements?,
    loading: Boolean,
    fromCache: Boolean,
    failure: SteamLibraryFailureReason?,
    onRetry: () -> Unit,
    onNavigateBack: () -> Unit,
    onOpenRegionalPrices: () -> Unit,
    onOpenStoreApp: (Int) -> Unit,
    onOpenGameData: () -> Unit,
    onOpenScreenshots: () -> Unit,
    onOpenWorkshop: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dockContentClearance = LocalSteamDockContentClearance.current
    var filterName by rememberSaveable(game.appId) {
        mutableStateOf(SteamAchievementFilter.ALL.name)
    }
    val filter = SteamAchievementFilter.entries
        .firstOrNull { it.name == filterName }
        ?: SteamAchievementFilter.ALL
    var selectedSetId by rememberSaveable(game.appId) { mutableStateOf<Long?>(null) }
    val sets = remember(achievements) { achievements?.selectableSets.orEmpty() }
    val effectiveSetId = selectedSetId.takeIf { id -> sets.any { it.groupId == id } }
    val visibleAchievements = remember(achievements, filter, effectiveSetId) {
        val members = achievements?.achievementsInSet(effectiveSetId).orEmpty()
        when (filter) {
            SteamAchievementFilter.ALL -> members
                .sortedByDescending(SteamAchievement::achieved)
            SteamAchievementFilter.COMPLETED -> members.filter { it.achieved }
            SteamAchievementFilter.INCOMPLETE -> members.filterNot { it.achieved }
        }
    }
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = dockContentClearance + 24.dp)
    ) {
        item {
            SteamGameDetailHero(
                game = game,
                priceRegion = priceRegion,
                achievements = achievements,
                onNavigateBack = onNavigateBack,
                onOpenRegionalPrices = onOpenRegionalPrices
            )
        }
        item {
            FilledTonalButton(
                onClick = { onOpenStoreApp(game.appId) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .heightIn(min = 48.dp)
            ) {
                Icon(
                    Icons.Default.Storefront,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.steam_library_open_store))
            }
        }
        item {
            SteamWorkshopEntry(game.appId, onOpenWorkshop, Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }
        if (gameDataPage != null || screenshotsPage != null) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (gameDataPage != null) {
                        SteamGameDataEntry(
                            onClick = onOpenGameData,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (screenshotsPage != null) {
                        SteamGameScreenshotsEntry(
                            onClick = onOpenScreenshots,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        item {
            if (loading) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SteamExpressiveLoadingIndicator(size = 28.dp)
                    Text(stringResource(R.string.steam_library_loading_achievements))
                }
            }
            if (fromCache) {
                Text(
                    stringResource(R.string.steam_library_achievements_cached),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }
            failure?.let {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        libraryFailureLabel(it),
                        color = MaterialTheme.colorScheme.error
                    )
                    FilledTonalButton(onClick = onRetry, enabled = !loading) {
                        Text(stringResource(R.string.steam_library_retry))
                    }
                }
            }
        }
        if (achievements != null) {
            if (sets.isNotEmpty()) item(key = "achievement_sets") {
                SteamAchievementSetSelector(sets, effectiveSetId, { selectedSetId = it }, achievements::setProgress,
                    Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            }
            if (achievements.achievements.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SteamAchievementFilterSplitButton(
                            selectedFilter = filter,
                            onSelectFilter = { filterName = it.name }
                        )
                    }
                }
            }
            if (achievements.achievements.isEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.steam_library_no_achievements),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                if (visibleAchievements.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(
                                if (filter == SteamAchievementFilter.COMPLETED) {
                                    R.string.steam_library_no_completed_achievements
                                } else {
                                    R.string.steam_library_no_incomplete_achievements
                                }
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                itemsIndexed(visibleAchievements, key = ::steamAchievementLazyKey) { _, achievement ->
                    AchievementItem(achievement, achievements.appId)
                }
            }
        }
    }
}

@Composable
private fun SteamGameDetailHero(
    game: SteamGame,
    priceRegion: String,
    achievements: SteamGameAchievements?,
    onNavigateBack: () -> Unit,
    onOpenRegionalPrices: () -> Unit
) {
    val image = rememberSteamRemoteImage(steamGameImageUrls(game))
    val background = MaterialTheme.colorScheme.background
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(360.dp)
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = game.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit,
                alignment = Alignment.TopCenter
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.SportsEsports,
                    contentDescription = game.name,
                    modifier = Modifier.size(64.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to background.copy(alpha = 0.48f),
                        0.2f to Color.Transparent,
                        0.5f to background.copy(alpha = 0.12f),
                        0.72f to background.copy(alpha = 0.88f),
                        1f to background
                    )
                )
        )
        Surface(
            modifier = Modifier
                .statusBarsPadding()
                .padding(start = 8.dp, top = 8.dp)
                .size(48.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
            tonalElevation = 2.dp
        ) {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back)
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = game.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (game.isFamilyShared) {
                SteamFamilySharedBadge()
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SteamGameDetailMetric(
                    label = if (priceRegion.isNotBlank()) {
                        stringResource(
                            R.string.steam_library_region_price,
                            regionalCountryName(priceRegion)
                        )
                    } else {
                        stringResource(R.string.steam_library_store_price)
                    },
                    value = game.price?.takeIf(SteamGamePrice::isAvailable)?.let {
                        if (it.finalPriceMinor == 0L) stringResource(R.string.steam_library_free)
                        else formatPrice(it.currency, it.finalPriceMinor)
                    } ?: stringResource(R.string.steam_library_price_unavailable),
                    onClick = onOpenRegionalPrices,
                    modifier = Modifier.weight(1f)
                )
                SteamGameDetailMetric(
                    label = stringResource(R.string.steam_library_total_playtime),
                    value = formatGameHours(game.playtimeForeverMinutes),
                    modifier = Modifier.weight(1f)
                )
                SteamGameDetailMetric(
                    label = stringResource(R.string.steam_library_recent_playtime),
                    value = formatGameHours(game.playtimeRecentMinutes),
                    modifier = Modifier.weight(1f)
                )
            }
            achievements?.let {
                Text(
                    text = stringResource(
                        R.string.steam_library_achievement_progress,
                        it.completed.size,
                        it.achievements.size,
                        (it.completionRate * 100).toInt()
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SteamGameDetailMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .heightIn(min = 72.dp)
            .clickable(enabled = onClick != null) { onClick?.invoke() },
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (onClick != null) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteamRegionalPriceSheet(
    game: SteamGame,
    loading: Boolean,
    failure: SteamLibraryFailureReason?,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    val sortedPrices = remember(game.regionalPrices) {
        sortedRegionalPricesForDisplay(game.regionalPrices)
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        tonalElevation = 0.dp
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 640.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.steam_library_regional_prices),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = game.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (loading) {
                item {
                    SteamExpressiveLinearProgress(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    )
                }
            }
            if (failure != null) {
                item {
                    Row(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = libraryFailureLabel(failure),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalButton(
                            onClick = onRetry,
                            enabled = !loading,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(stringResource(R.string.steam_library_retry))
                        }
                    }
                }
            }
            if (!loading && game.regionalPrices.isEmpty() && failure == null) {
                item {
                    Text(
                        text = stringResource(R.string.steam_library_regional_prices_empty),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
            if (sortedPrices.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.steam_library_regional_region),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = stringResource(R.string.steam_library_regional_local_price),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.25f)
                        )
                        Text(
                            text = stringResource(R.string.steam_library_regional_cny_price),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.25f)
                        )
                    }
                }
            }
            itemsIndexed(sortedPrices, key = ::steamRegionalPriceLazyKey) { _, price ->
                SteamRegionalPriceRow(price)
            }
            item {
                Text(
                    text = stringResource(R.string.steam_library_regional_price_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun SteamRegionalPriceRow(price: SteamRegionalPrice) {
    val discount = if (price.originalPriceMinor > price.finalPriceMinor &&
        price.originalPriceMinor > 0L
    ) {
        ((price.originalPriceMinor - price.finalPriceMinor) * 100L /
            price.originalPriceMinor).toInt()
    } else {
        0
    }
    val unavailable = stringResource(R.string.steam_library_price_unavailable)
    val localFinal = when {
        !price.isAvailable -> unavailable
        price.finalPriceMinor == 0L -> stringResource(R.string.steam_library_free)
        else -> formatPrice(price.currency, price.finalPriceMinor)
    }
    val localOriginal = if (price.isAvailable) {
        formatPrice(price.currency, price.originalPriceMinor)
    } else {
        unavailable
    }
    val cnyFinal = price.cnyFinalPriceMinor?.let(::formatCnyPrice) ?: unavailable
    val cnyOriginal = price.cnyOriginalPriceMinor?.let(::formatCnyPrice) ?: unavailable

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 76.dp)
            .padding(horizontal = 24.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = regionalCountryName(price.countryCode),
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (discount > 0) {
                    stringResource(R.string.steam_library_regional_discount, discount)
                } else {
                    price.currency
                },
                style = MaterialTheme.typography.labelSmall,
                color = if (discount > 0) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SteamRegionalPriceColumn(
            finalPrice = localFinal,
            originalPrice = localOriginal,
            discounted = discount > 0,
            modifier = Modifier.weight(1.25f)
        )
        SteamRegionalPriceColumn(
            finalPrice = cnyFinal,
            originalPrice = cnyOriginal,
            discounted = discount > 0,
            modifier = Modifier.weight(1.25f)
        )
    }
    HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp))
}

@Composable
private fun SteamRegionalPriceColumn(
    finalPrice: String,
    originalPrice: String,
    discounted: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.End) {
        Text(
            text = finalPrice,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = originalPrice,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textDecoration = if (discounted) TextDecoration.LineThrough else null,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun regionalCountryName(countryCode: String): String {
    return if (isSteamSouthAsiaPriceCountry(countryCode)) {
        stringResource(R.string.steam_region_south_asia)
    } else {
        Locale("", countryCode).getDisplayCountry(Locale.getDefault())
            .ifBlank { countryCode }
    }
}

internal enum class SteamAchievementFilter {
    ALL,
    COMPLETED,
    INCOMPLETE
}

@Composable
private fun GameIcon(game: SteamGame, large: Boolean = false, size: androidx.compose.ui.unit.Dp = if (large) 64.dp else 48.dp, modifier: Modifier = Modifier) {
    val iconUrl = game.iconHash.takeIf(String::isNotBlank)?.let {
        "https://media.steampowered.com/steamcommunity/public/images/apps/${game.appId}/$it.jpg"
    }
    val bitmap = rememberSteamRemoteImage(iconUrl)
    Surface(
        modifier = modifier.size(size),
        color = MaterialTheme.colorScheme.primaryContainer,
        shape = MaterialTheme.shapes.small
    ) {
        bitmap?.let { loadedBitmap ->
            Image(
                bitmap = loadedBitmap,
                contentDescription = game.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } ?: run {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Icon(Icons.Default.SportsEsports, contentDescription = game.name)
            }
        }
    }
}

@Composable
private fun rememberSteamRemoteImage(url: String?): ImageBitmap? {
    return rememberSteamRemoteImage(listOfNotNull(url))
}

@Composable
private fun rememberSteamRemoteImage(urls: List<String>): ImageBitmap? {
    val context = androidx.compose.ui.platform.LocalContext.current
    val cache = remember(context) { SteamRemoteImageCache.get(context.applicationContext) }
    val bitmap by produceState<ImageBitmap?>(
        initialValue = null,
        key1 = urls
    ) {
        value = urls.firstNotNullOfOrNull { candidate ->
            cache.load(candidate)?.asImageBitmap()
        }
    }
    return bitmap
}

@Composable
private fun LibraryStateMessage(
    failure: SteamLibraryFailureReason?,
    loading: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (loading) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }
    SteamEmptyState(
        icon = when (failure) {
            SteamLibraryFailureReason.PRIVATE_PROFILE -> Icons.Default.Warning
            SteamLibraryFailureReason.SESSION_REQUIRED -> Icons.Default.Error
            SteamLibraryFailureReason.RATE_LIMITED -> Icons.Default.Warning
            SteamLibraryFailureReason.NETWORK -> Icons.Default.Help
            SteamLibraryFailureReason.INVALID_RESPONSE, null -> Icons.Default.Help
        },
        title = stringResource(R.string.steam_library_title),
        message = libraryFailureLabel(failure),
        modifier = modifier
    ) {
        FilledTonalButton(onClick = onRetry) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Text(
                text = stringResource(R.string.refresh),
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}

@Composable
internal fun libraryFailureLabel(failure: SteamLibraryFailureReason?): String {
    return stringResource(
        when (failure) {
            SteamLibraryFailureReason.PRIVATE_PROFILE -> R.string.steam_library_private_profile
            SteamLibraryFailureReason.SESSION_REQUIRED -> R.string.steam_library_session_required
            SteamLibraryFailureReason.RATE_LIMITED -> R.string.steam_library_rate_limited
            SteamLibraryFailureReason.NETWORK -> R.string.steam_library_network_error
            SteamLibraryFailureReason.INVALID_RESPONSE, null -> R.string.steam_library_unavailable
        }
    )
}

private fun formatPlaytime(minutes: Long): String {
    val hours = minutes / 60L
    val remaining = minutes % 60L
    return if (hours == 0L) "${remaining}m" else "${hours}h ${remaining}m"
}

private fun formatPlaytime(minutes: Int): String = formatPlaytime(minutes.toLong())

private fun formatHeroPlaytime(minutes: Long): String {
    val hours = minutes / 60.0
    return if (hours >= 100.0) {
        String.format(Locale.getDefault(), "%.0fh", hours)
    } else {
        String.format(Locale.getDefault(), "%.1fh", hours)
    }
}

private fun formatGameHours(minutes: Int): String {
    val hours = minutes / 60.0
    return if (hours >= 100.0) {
        String.format(Locale.getDefault(), "%.0fh", hours)
    } else {
        String.format(Locale.getDefault(), "%.1fh", hours)
    }
}

private fun formatPrice(currency: String, minor: Long): String {
    return "$currency ${minor / 100}.${(minor % 100).toString().padStart(2, '0')}"
}

private fun formatCnyPrice(minor: Long): String {
    return "¥${minor / 100}.${(minor % 100).toString().padStart(2, '0')}"
}

private fun formatCompactPrice(currency: String, minor: Long): String {
    val number = compactPriceNumber(minor)
    return listOf(currency.takeIf(String::isNotBlank), number).filterNotNull().joinToString(" ")
}

private fun formatAccountHeroPrice(currency: String, minor: Long): String {
    val prefix = when (currency.uppercase(Locale.ROOT)) {
        "CNY", "JPY" -> "¥"
        "USD" -> "\$"
        "EUR" -> "€"
        "GBP" -> "£"
        "KRW" -> "₩"
        else -> currency.uppercase(Locale.ROOT)
    }
    return "$prefix${compactPriceNumber(minor)}"
}

private fun compactPriceNumber(minor: Long): String {
    val major = minor / 100.0
    return when {
        major >= 1_000_000.0 -> String.format(Locale.getDefault(), "%.1fM", major / 1_000_000.0)
        major >= 10_000.0 -> String.format(Locale.getDefault(), "%.1fK", major / 1_000.0)
        else -> String.format(Locale.getDefault(), "%.0f", major)
    }
}

private fun formatDateTime(timestamp: Long): String {
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(timestamp))
}

package takagi.ru.monica.steam.token.ui

import takagi.ru.monica.ui.components.ExpressiveLazyListScrollbar
import takagi.ru.monica.ui.password.TopActionsMenuDivider
import takagi.ru.monica.ui.password.TopActionsMenuItem
import takagi.ru.monica.ui.components.OutlinedTextField
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveLinearProgress
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveLoadingIndicator
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveShapeBadge
import takagi.ru.monica.steam.foundation.ui.SteamRefreshActionIcon
import takagi.ru.monica.steam.foundation.ui.SteamTokenPageSettingsSheet
import takagi.ru.monica.steam.foundation.ui.rememberSteamPageSettingsStore
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialShapes
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassAlertDialog as AlertDialog

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassFloatingActionButton as FloatingActionButton
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassTopAppBar as TopAppBar
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.intl.Locale as ComposeLocale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.fragment.app.FragmentActivity
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import takagi.ru.monica.R
import takagi.ru.monica.ui.LocalReduceAnimations
import takagi.ru.monica.data.AppSettings
import takagi.ru.monica.data.ItemType
import takagi.ru.monica.data.LocalMdbxDatabase
import takagi.ru.monica.data.MdbxSourceType
import takagi.ru.monica.data.PasswordDatabase
import takagi.ru.monica.data.SecureItem
import takagi.ru.monica.data.UnifiedProgressBarMode
import takagi.ru.monica.data.model.OtpType
import takagi.ru.monica.data.model.TotpData
import takagi.ru.monica.security.SecurityManager
import takagi.ru.monica.steam.core.SteamTotp
import takagi.ru.monica.steam.confirmations.SteamConfirmationRiskEvaluator
import takagi.ru.monica.steam.confirmations.SteamConfirmationRiskLevel
import takagi.ru.monica.steam.confirmations.SteamConfirmationKind
import takagi.ru.monica.steam.confirmations.SteamConfirmationKindClassifier
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.data.filterSteamAccounts
import takagi.ru.monica.steam.data.sortSteamAccountsForDisplay
import takagi.ru.monica.steam.data.SteamAccountOrganization
import takagi.ru.monica.steam.data.SteamAccountTags
import takagi.ru.monica.ui.haptic.MonicaSwitch
import takagi.ru.monica.steam.data.hasAuthenticatedSession
import takagi.ru.monica.steam.data.hasAuthenticatorCode
import takagi.ru.monica.steam.data.SteamSecurityEvent
import takagi.ru.monica.steam.data.SteamSecurityEventSeverity
import takagi.ru.monica.steam.data.SteamMaFileTransferAction
import takagi.ru.monica.steam.data.SteamStorageSource
import takagi.ru.monica.steam.alerts.data.SteamLoginNotificationHelper
import takagi.ru.monica.steam.gifts.domain.steamGiftInboxUrl
import takagi.ru.monica.steam.foundation.ui.SteamConfirmationAccountCard
import takagi.ru.monica.steam.foundation.ui.SteamConfirmationAccountPickerSheet
import takagi.ru.monica.steam.foundation.ui.SteamExpressivePullToRefresh
import takagi.ru.monica.steam.foundation.ui.SteamEmptyState as EmptyState
import takagi.ru.monica.steam.foundation.ui.loadSteamRemoteImage as loadSteamConfirmationImage
import takagi.ru.monica.steam.inventory.ui.SteamInventoryContent
import takagi.ru.monica.steam.inventory.ui.SteamMarketListingsContent
import takagi.ru.monica.steam.inventory.ui.SteamSellItemSheet
import takagi.ru.monica.steam.market.SteamInventoryItemStack
import takagi.ru.monica.steam.market.SteamBatchSellEntry
import takagi.ru.monica.steam.market.SteamMarketListing
import takagi.ru.monica.steam.market.SteamWalletInfo
import takagi.ru.monica.steam.market.ui.SteamBatchSellSheet
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.navigation.ui.steamDockActionClearance
import takagi.ru.monica.steam.navigation.ui.steamWindowTopPadding
import takagi.ru.monica.steam.network.SteamAuthorizedDevice
import takagi.ru.monica.steam.network.SteamConfirmation
import takagi.ru.monica.steam.network.SteamConfirmationPartnerProfile
import takagi.ru.monica.steam.network.SteamConfirmationPartnerProfileService
import takagi.ru.monica.steam.network.SteamPendingLogin
import takagi.ru.monica.steam.gifts.domain.SteamGiftAction
import takagi.ru.monica.steam.gifts.domain.SteamPendingGift
import takagi.ru.monica.steam.notifications.ui.SteamNotificationsScreen
import takagi.ru.monica.steam.foundation.ui.SteamAvatarImage
import takagi.ru.monica.steam.friends.ui.SteamFriendsScreen
import takagi.ru.monica.steam.friends.ui.SteamOfficialAddFriendDialog
import takagi.ru.monica.steam.friends.chat.ui.SteamChatScreen
import takagi.ru.monica.steam.friends.chat.presentation.SteamChatViewModel
import takagi.ru.monica.steam.profile.ui.SteamMiniProfileBackgroundLayer
import takagi.ru.monica.steam.scanner.data.readLastSteamQrAccountId
import takagi.ru.monica.steam.scanner.data.saveLastSteamQrAccountId
import takagi.ru.monica.steam.web.domain.SteamWebClientMode
import takagi.ru.monica.steam.web.ui.SteamWebBrowserScreen
import takagi.ru.monica.steam.trade.SteamTradeOffer
import takagi.ru.monica.steam.trade.SteamTradeOfferAction
import takagi.ru.monica.steam.trade.ui.SteamTradeOffersContent
import takagi.ru.monica.steam.token.domain.*
import takagi.ru.monica.steam.token.identity.ui.SteamIdentityInfoCard
import takagi.ru.monica.steam.token.presentation.*
import takagi.ru.monica.steam.token.loginchallenge.ui.SteamLoginCaptchaContent
import takagi.ru.monica.ui.common.selection.SelectionActionBar
import takagi.ru.monica.ui.common.state.rememberSaveableLazyListState
import takagi.ru.monica.ui.common.pull.PullToSearchStateHandle
import takagi.ru.monica.ui.common.pull.rememberPullToSearchState
import takagi.ru.monica.ui.components.ExpressiveTopBar
import takagi.ru.monica.ui.components.M3IdentityVerifyDialog
import takagi.ru.monica.ui.components.MonicaModalBottomSheet
import takagi.ru.monica.steam.foundation.ui.SteamListChoiceChip as MonicaExpressiveFilterChip
import takagi.ru.monica.ui.components.TotpCodeCard
import takagi.ru.monica.ui.components.UnifiedCategoryFilterChipMenuDropdown
import takagi.ru.monica.ui.components.UnifiedCategoryFilterChipMenuOffset
import takagi.ru.monica.ui.components.UnifiedProgressBar
import takagi.ru.monica.ui.gestures.SwipeActions
import takagi.ru.monica.ui.haptic.rememberHapticFeedback
import takagi.ru.monica.steam.navigation.steamPageTransition
import takagi.ru.monica.ui.password.MonicaTopActionsDropdownMenu
import takagi.ru.monica.ui.rememberTotpTickerMillis
import takagi.ru.monica.util.TotpDataResolver
import takagi.ru.monica.util.TotpGenerator
import takagi.ru.monica.utils.BiometricHelper
import takagi.ru.monica.utils.ClipboardUtils
import takagi.ru.monica.utils.SettingsManager
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState


private data class LegacySteamAuthenticatorCodeSource(
    val item: SecureItem,
    val totpData: TotpData,
    val code: String
)

private enum class SteamSection(
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    @StringRes val searchHintRes: Int,
    val supportsRefresh: Boolean
) {
    CODE(
        labelRes = R.string.steam_section_code,
        icon = Icons.Default.Key,
        searchHintRes = R.string.steam_search_tokens_hint,
        supportsRefresh = false
    ),
    CONFIRMATIONS(
        labelRes = R.string.steam_section_confirmations,
        icon = Icons.Default.VerifiedUser,
        searchHintRes = R.string.steam_search_confirmations_hint,
        supportsRefresh = true
    ),
    FRIENDS(
        labelRes = R.string.steam_friends_title,
        icon = Icons.Default.Groups,
        searchHintRes = R.string.steam_friends_search_hint,
        supportsRefresh = true
    ),
    CHAT(
        labelRes = R.string.steam_chat_title,
        icon = Icons.Default.ChatBubble,
        searchHintRes = R.string.steam_chat_search_hint,
        supportsRefresh = true
    ),
    NOTIFICATIONS(
        labelRes = R.string.steam_notifications_title,
        icon = Icons.Default.Notifications,
        searchHintRes = R.string.steam_search_notifications_hint,
        supportsRefresh = true
    ),
    TRADE_OFFERS(
        labelRes = R.string.steam_section_trade_offers,
        icon = Icons.Default.SwapHoriz,
        searchHintRes = R.string.steam_search_trade_offers_hint,
        supportsRefresh = true
    ),
    INVENTORY(
        labelRes = R.string.steam_section_inventory,
        icon = Icons.Default.Inventory2,
        searchHintRes = R.string.steam_search_inventory_hint,
        supportsRefresh = true
    ),
    MARKET(
        labelRes = R.string.steam_section_market,
        icon = Icons.Default.Storefront,
        searchHintRes = R.string.steam_search_market_hint,
        supportsRefresh = true
    )
}

private sealed interface SteamTopBarMode {
    data object Root : SteamTopBarMode
    data object FriendDetail : SteamTopBarMode
    data object AddFriend : SteamTopBarMode
    data class AccountDetail(val accountId: Long) : SteamTopBarMode
}

private enum class SteamAddAccountMethod {
    MAFILE,
    KEY_ONLY,
    LOGIN,
    QR_LOGIN
}

private data class ConfirmationActionRequest(
    val confirmations: List<SteamConfirmation>,
    val accept: Boolean
)

private data class SteamGiftActionRequest(
    val gift: SteamPendingGift,
    val action: SteamGiftAction
)

private data class TradeOfferActionRequest(
    val offer: SteamTradeOffer,
    val action: SteamTradeOfferAction
)

private data class LoginActionRequest(
    val login: SteamPendingLogin
)

private data class SteamDeleteAccountsRequest(
    val accounts: List<SteamAccount>
)

private data class SteamTransferAccountsRequest(
    val accounts: List<SteamAccount>
)

private sealed interface SteamProtectedMarketAction {
    data class Sell(
        val entries: List<SteamBatchSellEntry>,
        val autoConfirm: Boolean
    ) : SteamProtectedMarketAction

    data class CancelListings(
        val listings: List<SteamMarketListing>
    ) : SteamProtectedMarketAction
}

private data class SteamTransferTarget(
    val source: SteamStorageSource,
    val label: String,
    val icon: ImageVector
)

private enum class SteamAuthenticatorRemovalMode {
    REMOTE,
    LOCAL_ONLY
}

@Composable
fun SteamScreen(
    showStandaloneSettingsEntry: Boolean = false,
    onOpenStandaloneSettings: () -> Unit = {},
    onOpenLibrary: () -> Unit = {},
    onOpenStoreApp: (Int) -> Unit = {},
    onOpenChat: (String?) -> Unit = {},
    onOpenBackup: () -> Unit = {},
    onOpenCommunity: (String?) -> Unit = {},
    openNotificationsOnEntry: Boolean = false,
    onNotificationsEntryConsumed: () -> Unit = {},
    openAddAccountOnEntry: Boolean = false,
    onAddAccountEntryConsumed: () -> Unit = {},
    initialSectionName: String = "CODE",
    requestedSectionName: String? = null,
    onRequestedSectionConsumed: () -> Unit = {},
    entryNonce: Int = 0,
    showNavigationBack: Boolean = false,
    onNavigateBack: () -> Unit = {},
    showDirectSettingsAction: Boolean = false,
    onOpenMe: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    pendingSteamQrResult: String? = null,
    pendingSteamQrAccountId: Long? = null,
    onConsumePendingSteamQrResult: () -> Unit = {},
    onScanSteamQrCode: ((Long?) -> Unit)? = null,
    onThreadVisibilityChange: (Boolean) -> Unit = {},
    onPlatformViewVisibilityChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    val pageLifecycle = LocalLifecycleOwner.current.lifecycle
    val pageState by pageLifecycle.currentStateFlow.collectAsState()
    val pageActive = pageState.isAtLeast(Lifecycle.State.STARTED)
    val reduceAnimations = LocalReduceAnimations.current
    val focusManager = LocalFocusManager.current
    val activity = context as? FragmentActivity
    val securityManager = remember(context) { SecurityManager(context.applicationContext) }
    val biometricHelper = remember(context) { BiometricHelper(context) }
    val viewModel: SteamViewModel = viewModel(
        factory = remember(context) { SteamViewModel.factory(context) }
    )
    val chatViewModel: SteamChatViewModel = viewModel(
        factory = remember(context) { SteamChatViewModel.factory(context) }
    )
    val passwordDatabase = remember(context) {
        PasswordDatabase.getDatabase(context.applicationContext)
    }
    val mdbxDatabasesState by passwordDatabase.localMdbxDatabaseDao()
        .getAllDatabases()
        .collectAsStateWithLifecycle(initialValue = null)
    val mdbxDatabases = mdbxDatabasesState.orEmpty().filter { database ->
        database.sourceTypeEnum == MdbxSourceType.LOCAL_INTERNAL ||
            database.sourceTypeEnum == MdbxSourceType.LOCAL_EXTERNAL ||
            database.sourceTypeEnum == MdbxSourceType.REMOTE_WEBDAV ||
            database.sourceTypeEnum == MdbxSourceType.REMOTE_ONEDRIVE
    }
    val mdbxDatabasesLoaded = mdbxDatabasesState != null
    val settingsManager = remember { SettingsManager(context.applicationContext) }
    val appSettings by settingsManager.settingsFlow.collectAsStateWithLifecycle(initialValue = AppSettings())
    val pageSettingsStore = rememberSteamPageSettingsStore()
    val tokenPageSettings by pageSettingsStore.token.collectAsState()
    val effectiveTokenAppSettings = remember(appSettings, tokenPageSettings) {
        appSettings.copy(
            steamGuardCodeGroupingEnabled = tokenPageSettings.effectiveCodeGrouping(
                appSettings.steamGuardCodeGroupingEnabled
            )
        )
    }
    var showTokenPageSettings by remember { mutableStateOf(false) }
    var contactsRefreshing by remember { mutableStateOf(false) }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val chatUiState by chatViewModel.uiState.collectAsStateWithLifecycle()
    var selectedSection by rememberSaveable(initialSectionName) {
        mutableStateOf(
            SteamSection.entries.firstOrNull { it.name == initialSectionName } ?: SteamSection.CODE
        )
    }
    val storedSelectedAccount = uiState.accounts.firstOrNull { it.id == uiState.selectedAccountId }
    val tokenAccounts = remember(uiState.accounts) {
        uiState.accounts.filter { it.hasAuthenticatorCode }
    }
    val sessionAccounts = remember(uiState.accounts) {
        uiState.accounts.filter { it.hasAuthenticatedSession }
    }
    val confirmationAccounts = remember(uiState.accounts) {
        uiState.accounts.filter { it.canUseConfirmations }
    }
    val selectedAccount = when (selectedSection) {
        SteamSection.CODE -> tokenAccounts.firstOrNull { it.id == storedSelectedAccount?.id }
            ?: tokenAccounts.firstOrNull()
        SteamSection.CONFIRMATIONS -> confirmationAccounts.firstOrNull { it.id == storedSelectedAccount?.id }
            ?: confirmationAccounts.firstOrNull()
        else -> sessionAccounts.firstOrNull { it.id == storedSelectedAccount?.id }
            ?: sessionAccounts.firstOrNull()
    }
    LaunchedEffect(
        selectedAccount?.id,
        selectedAccount?.steamId,
        selectedAccount?.accessToken,
        selectedAccount?.steamLoginSecure
    ) {
        chatViewModel.selectAccount(selectedAccount)
    }
    var detailAccountId by rememberSaveable { mutableStateOf<Long?>(null) }
    val detailAccount = uiState.accounts.firstOrNull { it.id == detailAccountId }
    var isChatThreadOpen by rememberSaveable { mutableStateOf(false) }
    var selectedFriendId by rememberSaveable { mutableStateOf<String?>(null) }
    var addFriendOpen by rememberSaveable { mutableStateOf(false) }
    var steamSearchQuery by rememberSaveable { mutableStateOf("") }
    var isSteamSearchExpanded by rememberSaveable { mutableStateOf(false) }
    var showTopActionsMenu by remember { mutableStateOf(false) }
    var showStorageSourceMenu by remember { mutableStateOf(false) }
    var showAddAccountDialog by remember { mutableStateOf(false) }
    var showOfficialAddFriend by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(openNotificationsOnEntry, pageActive) {
        if (openNotificationsOnEntry && pageActive) {
            selectedSection = SteamSection.NOTIFICATIONS
            steamSearchQuery = ""
            isSteamSearchExpanded = false
            selectedFriendId = null
            addFriendOpen = false
            viewModel.refreshSteamNotifications()
            onNotificationsEntryConsumed()
        }
    }
    var sellItemStack by remember { mutableStateOf<SteamInventoryItemStack?>(null) }
    var selectedInventoryStackKeys by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var selectedMarketListingIds by rememberSaveable { mutableStateOf<List<String>>(emptyList()) }
    var batchSellStacks by remember { mutableStateOf<List<SteamInventoryItemStack>>(emptyList()) }
    var pendingProtectedMarketAction by remember {
        mutableStateOf<SteamProtectedMarketAction?>(null)
    }
    var pendingProtectedConfirmationAction by remember {
        mutableStateOf<ConfirmationActionRequest?>(null)
    }
    var pendingProtectedTradeOfferAction by remember {
        mutableStateOf<TradeOfferActionRequest?>(null)
    }
    var confirmationPasswordInput by remember { mutableStateOf("") }
    var confirmationPasswordError by remember { mutableStateOf(false) }
    var tradeOfferPasswordInput by remember { mutableStateOf("") }
    var tradeOfferPasswordError by remember { mutableStateOf(false) }
    var protectedMarketPasswordInput by remember { mutableStateOf("") }
    var protectedMarketPasswordError by remember { mutableStateOf(false) }
    var addAccountMethod by remember { mutableStateOf<SteamAddAccountMethod?>(null) }
    var steamIdCompletionAccountId by rememberSaveable { mutableStateOf<Long?>(null) }
    val steamIdCompletionAccount = uiState.accounts.firstOrNull { it.id == steamIdCompletionAccountId }
    var steamAccountRebindAccountId by rememberSaveable { mutableStateOf<Long?>(null) }
    val steamAccountRebindAccount = uiState.accounts.firstOrNull { it.id == steamAccountRebindAccountId }
    var selectedTokenAccountIds by rememberSaveable { mutableStateOf<List<Long>>(emptyList()) }
    val dedicatedEntrySection = remember(initialSectionName) {
        SteamSection.entries.firstOrNull { it.name == initialSectionName }
            ?.takeIf { it != SteamSection.CODE }
    }
    LaunchedEffect(requestedSectionName, pageActive) {
        val target = requestedSectionName?.let { name ->
            SteamSection.entries.firstOrNull { it.name == name }
        }
        if (target != null && pageActive) {
            selectedSection = target
            detailAccountId = null
            steamSearchQuery = ""
            isSteamSearchExpanded = false
            selectedFriendId = null
            addFriendOpen = false
            selectedTokenAccountIds = emptyList()
            viewModel.clearSelectedConfirmations()
            when (target) {
                SteamSection.CONFIRMATIONS -> {
                    viewModel.refreshConfirmations()
                    viewModel.refreshSteamNotifications()
                }
                SteamSection.NOTIFICATIONS -> viewModel.refreshSteamNotifications()
                else -> Unit
            }
            onRequestedSectionConsumed()
        }
    }
    LaunchedEffect(dedicatedEntrySection, pageActive, entryNonce) {
        val target = dedicatedEntrySection
        if (target != null && pageActive) {
            selectedSection = target
            detailAccountId = null
            steamSearchQuery = ""
            isSteamSearchExpanded = false
            selectedFriendId = null
            addFriendOpen = false
            selectedTokenAccountIds = emptyList()
            viewModel.clearSelectedConfirmations()
        }
    }
    var lastSteamQrAccountId by remember { mutableStateOf(readLastSteamQrAccountId(context)) }
    var deleteRequest by remember { mutableStateOf<SteamDeleteAccountsRequest?>(null) }
    var transferRequest by remember { mutableStateOf<SteamTransferAccountsRequest?>(null) }
    var editRemarkAccount by remember(uiState.storageSource) { mutableStateOf<SteamAccount?>(null) }
    var removeAuthenticatorRequest by remember { mutableStateOf<SteamAccount?>(null) }
    var removeAuthenticatorVerifyAccount by remember { mutableStateOf<SteamAccount?>(null) }
    var removeAuthenticatorVerifyMode by remember { mutableStateOf(SteamAuthenticatorRemovalMode.REMOTE) }
    var removeAuthenticatorPasswordInput by remember { mutableStateOf("") }
    var removeAuthenticatorPasswordError by remember { mutableStateOf(false) }
    var scannedQrPayload by remember { mutableStateOf<String?>(null) }
    var pendingLoginAction by remember { mutableStateOf<LoginActionRequest?>(null) }
    var pendingGiftAction by remember { mutableStateOf<SteamGiftActionRequest?>(null) }
    var giftDeclineNote by rememberSaveable { mutableStateOf("") }
    var showGiftInbox by rememberSaveable { mutableStateOf(false) }
    var friendsRefreshRequest by rememberSaveable { mutableStateOf(0L) }
    var chatRefreshRequest by rememberSaveable { mutableStateOf(0L) }
    var requestedChatPartnerSteamId by rememberSaveable { mutableStateOf<String?>(null) }
    var autoPromptedLoginClientIds by remember(selectedAccount?.id) { mutableStateOf<Set<Long>>(emptySet()) }
    val notificationSnapshot = uiState.notifications.snapshot
    val pendingConfirmationCount = if (
        selectedAccount?.canUseConfirmations == true &&
        uiState.confirmationsAccountId == selectedAccount.id
    ) {
        uiState.confirmations.size
    } else {
        0
    }
    val pendingNotificationCount = notificationSnapshot?.unreadCount ?: 0
    val chatUnreadCount = chatUiState.unreadCount
    val pendingTopActionCount = pendingConfirmationCount + pendingNotificationCount
    val accountGroups = remember(tokenAccounts) {
        tokenAccounts.mapNotNull { it.groupName }.distinct().sorted()
    }
    var groupFilter by remember(uiState.storageSource) { mutableStateOf<String?>(null) }
    val activeGroup = groupFilter?.takeIf { it in accountGroups }
    val filteredSteamAccounts = remember(tokenAccounts, steamSearchQuery, activeGroup) {
        val candidates = if (activeGroup == null) tokenAccounts else tokenAccounts.filter { it.groupName == activeGroup }
        filterSteamAccounts(candidates, steamSearchQuery)
    }
    val filteredSteamConfirmations = remember(uiState.confirmations, steamSearchQuery) {
        filterSteamConfirmations(uiState.confirmations, steamSearchQuery)
    }
    val filteredInventoryStacks = remember(
        uiState.inventoryMarket.inventoryStacks,
        steamSearchQuery
    ) {
        filterSteamInventoryStacks(uiState.inventoryMarket.inventoryStacks, steamSearchQuery)
    }
    val filteredMarketListings = remember(uiState.inventoryMarket.listings, steamSearchQuery) {
        filterSteamMarketListings(uiState.inventoryMarket.listings, steamSearchQuery)
    }
    val filteredTradeOffers = remember(uiState.tradeOffers.snapshot, steamSearchQuery) {
        filterSteamTradeOffers(uiState.tradeOffers.snapshot?.all.orEmpty(), steamSearchQuery)
    }
    val steamLanguage = steamCommunityLanguage(ComposeLocale.current.language)
    val density = LocalDensity.current
    val steamSearchTriggerDistance = remember(density) { with(density) { 40.dp.toPx() } }
    val steamSearchMaxDragDistance = remember(density) { with(density) { 100.dp.toPx() } }
    val pullToSearch = rememberPullToSearchState(
        isSearchExpanded = isSteamSearchExpanded,
        searchTriggerDistance = steamSearchTriggerDistance,
        maxDragDistance = steamSearchMaxDragDistance,
        onSearchTriggered = { isSteamSearchExpanded = true }
    )
    val tokenQrAccount = remember(
        uiState.accounts,
        lastSteamQrAccountId,
        selectedAccount?.id,
        detailAccount,
        selectedSection,
        selectedTokenAccountIds
    ) {
        if (detailAccount == null &&
            selectedSection == SteamSection.CODE &&
            selectedTokenAccountIds.isEmpty()
        ) {
            val approvableAccounts = uiState.accounts.filter { it.canApproveLogins }
            approvableAccounts.firstOrNull { it.id == lastSteamQrAccountId }
                ?: approvableAccounts.firstOrNull { it.id == selectedAccount?.id }
                ?: approvableAccounts.firstOrNull()
        } else {
            null
        }
    }

    fun rememberLastSteamQrAccount(accountId: Long?) {
        lastSteamQrAccountId = accountId
        saveLastSteamQrAccountId(context, accountId)
    }

    fun clearSteamSearch() {
        isSteamSearchExpanded = false
        steamSearchQuery = ""
    }

    BackHandler(enabled = isSteamSearchExpanded && detailAccount == null) {
        clearSteamSearch()
        focusManager.clearFocus()
    }

    LaunchedEffect(steamSearchQuery) {
        selectedTokenAccountIds = emptyList()
        selectedInventoryStackKeys = emptyList()
        selectedMarketListingIds = emptyList()
        viewModel.clearSelectedConfirmations()
    }

    LaunchedEffect(selectedSection, uiState.storageSource, detailAccountId) {
        clearSteamSearch()
        selectedTokenAccountIds = emptyList()
        selectedInventoryStackKeys = emptyList()
        selectedMarketListingIds = emptyList()
        batchSellStacks = emptyList()
        pendingProtectedMarketAction = null
        protectedMarketPasswordInput = ""
        protectedMarketPasswordError = false
        pendingProtectedConfirmationAction = null
        confirmationPasswordInput = ""
        confirmationPasswordError = false
        viewModel.clearBatchMarketQuotes()
        viewModel.clearSelectedConfirmations()
    }

    LaunchedEffect(selectedAccount?.id) {
        selectedInventoryStackKeys = emptyList()
        selectedMarketListingIds = emptyList()
        batchSellStacks = emptyList()
        pendingProtectedMarketAction = null
        protectedMarketPasswordInput = ""
        protectedMarketPasswordError = false
        viewModel.clearBatchMarketQuotes()
    }

    LaunchedEffect(selectedSection, uiState.selectedAccountId, selectedAccount?.id) {
        if (selectedAccount != null && selectedAccount.id != uiState.selectedAccountId) {
            viewModel.selectAccount(selectedAccount.id)
        }
    }

    LaunchedEffect(steamIdCompletionAccount?.id, steamIdCompletionAccount?.hasRealSteamId) {
        if (steamIdCompletionAccount?.hasRealSteamId == true || steamIdCompletionAccount == null) {
            steamIdCompletionAccountId = null
        }
    }

    fun dismissRemoveAuthenticatorVerify() {
        removeAuthenticatorVerifyAccount = null
        removeAuthenticatorVerifyMode = SteamAuthenticatorRemovalMode.REMOTE
        removeAuthenticatorPasswordInput = ""
        removeAuthenticatorPasswordError = false
    }

    fun requestRemoveAuthenticatorVerification(
        account: SteamAccount,
        mode: SteamAuthenticatorRemovalMode
    ) {
        removeAuthenticatorRequest = null
        removeAuthenticatorVerifyAccount = account
        removeAuthenticatorVerifyMode = mode
        removeAuthenticatorPasswordInput = ""
        removeAuthenticatorPasswordError = false
    }

    fun confirmRemoveAuthenticator(
        account: SteamAccount,
        mode: SteamAuthenticatorRemovalMode
    ) {
        dismissRemoveAuthenticatorVerify()
        when (mode) {
            SteamAuthenticatorRemovalMode.REMOTE -> viewModel.removeAuthenticator(account.id)
            SteamAuthenticatorRemovalMode.LOCAL_ONLY -> {
                if (detailAccountId == account.id) {
                    detailAccountId = null
                    scannedQrPayload = null
                }
                viewModel.deleteLocalAuthenticator(account.id)
            }
        }
    }

    LaunchedEffect(selectedAccount?.id, dedicatedEntrySection) {
        selectedFriendId = null
        addFriendOpen = false
        if (selectedAccount == null && dedicatedEntrySection == null) {
            selectedSection = SteamSection.CODE
        }
    }

    LaunchedEffect(uiState.storageSource, mdbxDatabasesLoaded, mdbxDatabases.map { it.id }) {
        val source = uiState.storageSource
        if (
            mdbxDatabasesLoaded &&
            source is SteamStorageSource.Mdbx &&
            mdbxDatabases.none { it.id == source.databaseId }
        ) {
            viewModel.selectStorageSource(SteamStorageSource.Local)
        }
    }

    LaunchedEffect(detailAccountId, uiState.accounts) {
        if (detailAccountId != null && (detailAccount == null || !detailAccount.hasAuthenticatorCode)) {
            detailAccountId = null
        }
    }

    LaunchedEffect(uiState.accounts, filteredSteamAccounts) {
        val existingIds = uiState.accounts.map { it.id }.toSet()
        val tokenIds = filteredSteamAccounts.map { it.id }.toSet()
        val prunedSelection = selectedTokenAccountIds.filter { it in existingIds }
        val tokenSelection = prunedSelection.filter { it in tokenIds }
        if (tokenSelection != selectedTokenAccountIds) {
            selectedTokenAccountIds = tokenSelection
        }
        if (uiState.accounts.isNotEmpty() && lastSteamQrAccountId != null && lastSteamQrAccountId !in existingIds) {
            rememberLastSteamQrAccount(null)
        }
    }

    LaunchedEffect(selectedAccount?.id, selectedAccount?.canUseConfirmations) {
        if (selectedAccount != null) {
            viewModel.refreshSteamNotifications(silent = true)
        }
        if (selectedAccount?.canUseConfirmations == true) {
            viewModel.refreshConfirmations(silent = true)
        }
    }

    LaunchedEffect(selectedAccount?.id, selectedSection, steamLanguage) {
        if (selectedAccount != null) {
            when (selectedSection) {
                SteamSection.INVENTORY -> viewModel.refreshInventory(steamLanguage)
                SteamSection.MARKET -> viewModel.refreshMarketListings(steamLanguage)
                SteamSection.TRADE_OFFERS -> viewModel.refreshTradeOffers(steamLanguage)
                SteamSection.CODE, SteamSection.CONFIRMATIONS, SteamSection.FRIENDS,
                SteamSection.CHAT -> Unit
                SteamSection.NOTIFICATIONS -> viewModel.refreshSteamNotifications()
            }
        }
    }

    LaunchedEffect(
        selectedAccount?.id,
        selectedAccount?.canApproveLogins,
        selectedSection,
        detailAccountId
    ) {
        if (
            selectedAccount?.canApproveLogins == true &&
            detailAccountId == null &&
            selectedSection == SteamSection.CODE
        ) {
            viewModel.refreshPendingLogins(silent = true)
        }
    }

    LaunchedEffect(detailAccount?.id, detailAccount?.canApproveLogins) {
        if (detailAccount?.canApproveLogins == true) {
            viewModel.refreshPendingLogins(silent = true)
        }
    }

    LaunchedEffect(detailAccount?.id, detailAccount?.accessToken) {
        detailAccount?.let { account ->
            viewModel.refreshAuthorizedDevices(account.id, silent = true)
        }
    }

    LaunchedEffect(uiState.accounts.size) {
        if (uiState.accounts.isNotEmpty()) {
            showAddAccountDialog = false
            addAccountMethod = null
        }
    }

    LaunchedEffect(openAddAccountOnEntry, pageActive) {
        if (openAddAccountOnEntry && pageActive) {
            showAddAccountDialog = true
            onAddAccountEntryConsumed()
        }
    }

    LaunchedEffect(pendingSteamQrResult, pendingSteamQrAccountId, uiState.accounts, selectedAccount?.id, pageActive) {
        if (!pageActive) return@LaunchedEffect
        val qr = pendingSteamQrResult?.trim().orEmpty()
        if (qr.isNotBlank()) {
            val targetAccount = uiState.accounts.firstOrNull { it.id == pendingSteamQrAccountId }
                ?: selectedAccount
            if (pendingSteamQrAccountId == null || targetAccount?.id == pendingSteamQrAccountId) {
                targetAccount?.let { account ->
                    viewModel.selectAccount(account.id)
                    detailAccountId = account.id
                    rememberLastSteamQrAccount(account.id)
                }
                scannedQrPayload = qr
                onConsumePendingSteamQrResult()
            }
        }
    }

    if (detailAccount != null) {
        BackHandler {
            detailAccountId = null
            scannedQrPayload = null
        }
    }

    LaunchedEffect(uiState.message, pageActive) {
        if (!pageActive) return@LaunchedEffect
        uiState.message?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            if (message == context.getString(R.string.steam_account_rebind_done)) {
                steamAccountRebindAccountId = null
            }
            viewModel.clearMessage()
        }
    }

    LaunchedEffect(
        uiState.inventoryMarket.lastActionResult,
        sellItemStack,
        batchSellStacks,
        pageActive
    ) {
        if (!pageActive) return@LaunchedEffect
        val result = uiState.inventoryMarket.lastActionResult ?: return@LaunchedEffect
        if (result.action == SteamMarketActionType.CANCEL_LISTING) {
            if (result.affectedCount > 0) {
                selectedMarketListingIds = emptyList()
            }
            val cancellationMessage = if (
                result.affectedCount + result.failedCount > 1 || result.failedCount > 0
            ) {
                context.getString(
                    R.string.steam_market_cancel_batch_result,
                    result.affectedCount,
                    result.failedCount
                )
            } else {
                context.getString(
                    if (result.success) {
                        R.string.steam_market_cancel_success
                    } else {
                        R.string.steam_market_cancel_failed
                    }
                )
            }
            Toast.makeText(
                context,
                cancellationMessage,
                Toast.LENGTH_SHORT
            ).show()
            viewModel.consumeMarketActionResult()
        } else if (
            result.action == SteamMarketActionType.SELL &&
            sellItemStack == null &&
            batchSellStacks.isEmpty()
        ) {
            val message = when {
                !result.success -> result.message
                    ?: context.getString(R.string.steam_market_list_failed)
                result.autoConfirmed -> context.getString(
                    R.string.steam_market_sell_auto_confirmed,
                    result.affectedCount
                )
                result.requiresConfirmation -> context.getString(
                    R.string.steam_market_sell_needs_confirmation,
                    result.affectedCount
                )
                else -> context.getString(
                    R.string.steam_market_sell_success,
                    result.affectedCount
                )
            }
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            viewModel.consumeMarketActionResult()
        }
    }

    LaunchedEffect(selectedAccount?.id, selectedAccount?.canApproveLogins, uiState.pendingLogins, pageActive) {
        if (!pageActive) return@LaunchedEffect
        val activeIds = uiState.pendingLogins.map { it.clientId }.toSet()
        val promptedActiveIds = autoPromptedLoginClientIds.intersect(activeIds)
        if (promptedActiveIds != autoPromptedLoginClientIds) {
            autoPromptedLoginClientIds = promptedActiveIds
        }
        if (selectedAccount?.canApproveLogins == true && pendingLoginAction == null) {
            val login = uiState.pendingLogins.firstOrNull { it.clientId !in promptedActiveIds }
            if (login != null) {
                autoPromptedLoginClientIds = promptedActiveIds + login.clientId
                SteamLoginNotificationHelper.show(context, login)
                pendingLoginAction = LoginActionRequest(login)
            }
        }
    }

    pendingLoginAction?.let { request ->
        AlertDialog(
            onDismissRequest = { pendingLoginAction = null },
            title = {
                Text(stringResource(R.string.steam_login_request_title))
            },
            text = {
                LoginActionDetails(request.login)
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            viewModel.respondPendingLogin(request.login, false)
                            pendingLoginAction = null
                        }
                    ) {
                        Text(stringResource(R.string.steam_reject))
                    }
                    TextButton(
                        onClick = {
                            viewModel.respondPendingLogin(request.login, true)
                            pendingLoginAction = null
                        }
                    ) {
                        Text(stringResource(R.string.steam_approve))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingLoginAction = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showAddAccountDialog) {
        SteamAddMethodDialog(
            onDismissRequest = { showAddAccountDialog = false },
            onSelectMaFile = {
                showAddAccountDialog = false
                addAccountMethod = SteamAddAccountMethod.MAFILE
            },
            onSelectKeyOnly = {
                showAddAccountDialog = false
                addAccountMethod = SteamAddAccountMethod.KEY_ONLY
            },
            onSelectLogin = {
                showAddAccountDialog = false
                addAccountMethod = SteamAddAccountMethod.LOGIN
            },
            onSelectQrLogin = {
                showAddAccountDialog = false
                addAccountMethod = SteamAddAccountMethod.QR_LOGIN
            }
        )
    }

    when (addAccountMethod) {
        SteamAddAccountMethod.MAFILE -> {
            if (uiState.pendingMaFileSteamIdRequest == null) {
                SteamMaFileImportDialog(
                    onDismissRequest = { addAccountMethod = null },
                    onImportMaFile = viewModel::importMaFile
                )
            }
        }
        SteamAddAccountMethod.KEY_ONLY -> SteamKeyOnlyImportDialog(
            onDismissRequest = { addAccountMethod = null },
            onImport = { displayName, accountName, sharedSecret ->
                viewModel.importCodeOnlyKey(displayName, accountName, sharedSecret)
                addAccountMethod = null
            }
        )
        SteamAddAccountMethod.LOGIN -> SteamLoginImportDialog(
            pendingChallenge = uiState.pendingLoginChallenge,
            availableCodeAccounts = uiState.accounts,
            loading = uiState.loading,
            onDismissRequest = {
                viewModel.cancelSteamLoginChallenge()
                addAccountMethod = null
            },
            onBeginLogin = viewModel::beginSteamLogin,
            onSubmitLoginCode = viewModel::submitSteamLoginCode,
            allowSessionOnlyMode = true
        )
        SteamAddAccountMethod.QR_LOGIN -> SteamQrLoginImportDialog(
            pendingQrChallenge = uiState.pendingQrLoginChallenge,
            pendingChallenge = uiState.pendingLoginChallenge,
            availableCodeAccounts = uiState.accounts,
            loading = uiState.loading,
            onDismissRequest = {
                viewModel.cancelSteamLoginChallenge()
                addAccountMethod = null
            },
            onRestart = { sessionOnly, temporary ->
                viewModel.beginSteamQrLogin(sessionOnly = sessionOnly, temporary = temporary)
            },
            onSubmitLoginCode = viewModel::submitSteamLoginCode
        )
        null -> Unit
    }

    steamIdCompletionAccount?.let { account ->
        SteamLoginImportDialog(
            pendingChallenge = uiState.pendingLoginChallenge,
            availableCodeAccounts = uiState.accounts,
            loading = uiState.loading,
            onDismissRequest = {
                viewModel.cancelSteamLoginChallenge()
                steamIdCompletionAccountId = null
            },
            onBeginLogin = { userName, password, _, _, _ ->
                viewModel.beginSteamIdCompletionLogin(account.id, userName, password)
            },
            onSubmitLoginCode = viewModel::submitSteamLoginCode,
            titleRes = R.string.steam_steamid_completion_login_title,
            descriptionRes = R.string.steam_steamid_completion_login_message,
            showRemarkField = false
        )
    }

    steamAccountRebindAccount?.let { account ->
        SteamLoginImportDialog(
            pendingChallenge = uiState.pendingLoginChallenge,
            availableCodeAccounts = uiState.accounts,
            loading = uiState.loading,
            onDismissRequest = {
                viewModel.cancelSteamLoginChallenge()
                steamAccountRebindAccountId = null
            },
            onBeginLogin = { userName, password, _, _, _ ->
                viewModel.beginSteamAccountRebindLogin(account.id, userName, password)
            },
            onSubmitLoginCode = viewModel::submitSteamLoginCode,
            titleRes = R.string.steam_account_rebind_login_title,
            descriptionRes = R.string.steam_account_rebind_login_message,
            showRemarkField = false
        )
    }

    uiState.pendingMaFileSteamIdRequest?.let { request ->
        SteamMaFileSteamIdCompletionDialog(
            request = request,
            onDismissRequest = {
                viewModel.clearPendingMaFileSteamIdRequest()
                addAccountMethod = null
            },
            onUseSteamLogin = {
                viewModel.clearPendingMaFileSteamIdRequest()
                addAccountMethod = SteamAddAccountMethod.LOGIN
            },
            onImportCodeOnly = {
                viewModel.importMaFile(
                    request.maFileUri,
                    request.manifestUri,
                    request.password,
                    request.displayName,
                    "",
                    true
                )
                addAccountMethod = null
            },
            onImportMaFile = viewModel::importMaFile
        )
    }

    deleteRequest?.let { request ->
        val accountsToDelete = request.accounts
        AlertDialog(
            onDismissRequest = { deleteRequest = null },
            title = {
                Text(
                    stringResource(
                        if (accountsToDelete.size == 1) {
                            R.string.steam_delete_account_title
                        } else {
                            R.string.steam_delete_accounts_title
                        }
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        stringResource(
                            if (accountsToDelete.size == 1) {
                                R.string.steam_delete_account_message
                            } else {
                                R.string.steam_delete_accounts_message
                            },
                            if (accountsToDelete.size == 1) {
                                accountsToDelete.first().displayName
                            } else {
                                accountsToDelete.size
                            }
                        )
                    )
                    accountsToDelete.take(8).forEach { account ->
                        Text(
                            text = account.displayName.ifBlank {
                                account.accountName.ifBlank { account.visibleSteamId }
                            }.ifBlank { "Steam" },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        accountsToDelete.forEach { account ->
                            viewModel.deleteAccount(account.id)
                        }
                        selectedTokenAccountIds = emptyList()
                        if (accountsToDelete.any { it.id == detailAccountId }) {
                            detailAccountId = null
                        }
                        deleteRequest = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteRequest = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    transferRequest?.let { request ->
        SteamMaFileTransferSheet(
            selectedCount = request.accounts.size,
            currentSource = uiState.storageSource,
            mdbxDatabases = mdbxDatabases,
            onDismissRequest = { transferRequest = null },
            onTransfer = { targetSource, action ->
                viewModel.transferAccounts(
                    accountIds = request.accounts.map { it.id },
                    targetSource = targetSource,
                    action = action
                )
                selectedTokenAccountIds = emptyList()
                transferRequest = null
            }
        )
    }

    editRemarkAccount?.takeIf { editing -> uiState.accounts.any { it.id == editing.id && it.steamId == editing.steamId } }?.let { account ->
        SteamRemarkEditDialog(
            account = uiState.accounts.firstOrNull { it.id == account.id } ?: account,
            onDismissRequest = { editRemarkAccount = null },
            canOrganize = uiState.storageSource == SteamStorageSource.Local && !account.isTemporary,
            onSave = { remark, organization ->
                viewModel.updateDisplayName(account.id, remark, organization)
                editRemarkAccount = null
            }
        )
    }

    removeAuthenticatorRequest?.let { account ->
        AlertDialog(
            onDismissRequest = { removeAuthenticatorRequest = null },
            title = { Text(stringResource(R.string.steam_remove_authenticator_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(
                            R.string.steam_remove_authenticator_message,
                            account.displayName
                                .ifBlank { account.accountName.ifBlank { account.visibleSteamId } }
                                .ifBlank { "Steam" }
                        )
                    )
                    Text(
                        text = stringResource(R.string.steam_remove_authenticator_local_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Column(horizontalAlignment = Alignment.End) {
                    TextButton(
                        onClick = {
                            requestRemoveAuthenticatorVerification(
                                account,
                                SteamAuthenticatorRemovalMode.LOCAL_ONLY
                            )
                        }
                    ) {
                        Text(stringResource(R.string.steam_remove_authenticator_local_action))
                    }
                    TextButton(
                        onClick = {
                            requestRemoveAuthenticatorVerification(
                                account,
                                SteamAuthenticatorRemovalMode.REMOTE
                            )
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.steam_remove_authenticator_remote_action),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { removeAuthenticatorRequest = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    removeAuthenticatorVerifyAccount?.let { account ->
        val accountLabel = account.displayName
            .ifBlank { account.accountName.ifBlank { account.visibleSteamId } }
            .ifBlank { "Steam" }
        val removalMode = removeAuthenticatorVerifyMode
        val biometricAction = if (
            activity != null &&
            appSettings.biometricEnabled &&
            biometricHelper.isBiometricAvailable()
        ) {
            {
                biometricHelper.authenticate(
                    activity = activity,
                    title = context.getString(R.string.verify_identity),
                    subtitle = context.getString(
                        when (removalMode) {
                            SteamAuthenticatorRemovalMode.REMOTE -> R.string.steam_remove_authenticator_remote_action
                            SteamAuthenticatorRemovalMode.LOCAL_ONLY -> R.string.steam_remove_authenticator_local_action
                        }
                    ),
                    description = context.getString(R.string.biometric_login_description),
                    onSuccess = {
                        confirmRemoveAuthenticator(account, removalMode)
                    },
                    onError = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    },
                    onFailed = {}
                )
            }
        } else {
            null
        }

        M3IdentityVerifyDialog(
            title = stringResource(R.string.verify_identity),
            message = stringResource(
                when (removalMode) {
                    SteamAuthenticatorRemovalMode.REMOTE -> R.string.steam_remove_authenticator_verify_message
                    SteamAuthenticatorRemovalMode.LOCAL_ONLY -> R.string.steam_remove_authenticator_local_verify_message
                },
                accountLabel
            ),
            passwordValue = removeAuthenticatorPasswordInput,
            onPasswordChange = {
                removeAuthenticatorPasswordInput = it
                removeAuthenticatorPasswordError = false
            },
            onDismiss = { dismissRemoveAuthenticatorVerify() },
            onConfirm = {
                if (securityManager.verifyMasterPassword(removeAuthenticatorPasswordInput)) {
                    confirmRemoveAuthenticator(account, removalMode)
                } else {
                    removeAuthenticatorPasswordError = true
                }
            },
            confirmText = stringResource(
                when (removalMode) {
                    SteamAuthenticatorRemovalMode.REMOTE -> R.string.steam_remove_authenticator_remote_action
                    SteamAuthenticatorRemovalMode.LOCAL_ONLY -> R.string.steam_remove_authenticator_local_action
                }
            ),
            destructiveConfirm = true,
            isPasswordError = removeAuthenticatorPasswordError,
            passwordErrorText = stringResource(R.string.current_password_incorrect),
            onBiometricClick = biometricAction,
            biometricHintText = if (biometricAction == null) {
                stringResource(R.string.biometric_not_available)
            } else {
                null
            }
        )
    }

    sellItemStack?.let { stack ->
        SteamSellItemSheet(
            stack = stack,
            wallet = uiState.inventoryMarket.overview?.wallet ?: SteamWalletInfo.Fallback,
            marketState = uiState.inventoryMarket,
            canAutoConfirm = selectedAccount?.canUseConfirmations == true,
            onDismissRequest = {
                sellItemStack = null
                viewModel.clearMarketQuote()
            },
            onLoadQuote = { viewModel.loadMarketQuote(stack.item) },
            onSell = { priceReceive, quantity, autoConfirm ->
                viewModel.sellInventoryItems(
                    stack = stack,
                    priceReceive = priceReceive,
                    quantity = quantity,
                    autoConfirm = autoConfirm
                )
            },
            onConsumeActionResult = viewModel::consumeMarketActionResult
        )
    }

    fun dismissProtectedMarketAction() {
        pendingProtectedMarketAction = null
        protectedMarketPasswordInput = ""
        protectedMarketPasswordError = false
    }

    fun requestProtectedMarketAction(action: SteamProtectedMarketAction) {
        if (uiState.inventoryMarket.actionLoading) return
        pendingProtectedMarketAction = action
        protectedMarketPasswordInput = ""
        protectedMarketPasswordError = false
    }

    fun executeProtectedMarketAction(action: SteamProtectedMarketAction) {
        if (pendingProtectedMarketAction != action) return
        dismissProtectedMarketAction()
        when (action) {
            is SteamProtectedMarketAction.Sell -> {
                viewModel.sellInventoryBatch(action.entries, action.autoConfirm)
            }
            is SteamProtectedMarketAction.CancelListings -> {
                viewModel.cancelMarketListings(action.listings)
            }
        }
    }

    fun dismissProtectedConfirmationAction() {
        pendingProtectedConfirmationAction = null
        confirmationPasswordInput = ""
        confirmationPasswordError = false
    }

    fun requestProtectedConfirmationAction(
        confirmations: List<SteamConfirmation>,
        accept: Boolean
    ) {
        if (confirmations.isEmpty() || uiState.loading) return
        pendingProtectedConfirmationAction = ConfirmationActionRequest(
            confirmations = confirmations.toList(),
            accept = accept
        )
        confirmationPasswordInput = ""
        confirmationPasswordError = false
    }

    fun executeProtectedConfirmationAction(action: ConfirmationActionRequest) {
        if (pendingProtectedConfirmationAction != action) return
        dismissProtectedConfirmationAction()
        viewModel.respondConfirmations(action.confirmations, action.accept)
    }

    fun dismissProtectedTradeOfferAction() {
        pendingProtectedTradeOfferAction = null
        tradeOfferPasswordInput = ""
        tradeOfferPasswordError = false
    }

    fun requestProtectedTradeOfferAction(
        offer: SteamTradeOffer,
        action: SteamTradeOfferAction
    ) {
        if (uiState.tradeOffers.actionLoadingOfferId != null) return
        pendingProtectedTradeOfferAction = TradeOfferActionRequest(offer, action)
        tradeOfferPasswordInput = ""
        tradeOfferPasswordError = false
    }

    fun executeProtectedTradeOfferAction(action: TradeOfferActionRequest) {
        if (pendingProtectedTradeOfferAction != action) return
        dismissProtectedTradeOfferAction()
        viewModel.respondTradeOffer(
            offer = action.offer,
            action = action.action,
            language = steamLanguage
        )
    }

    if (batchSellStacks.isNotEmpty()) {
        SteamBatchSellSheet(
            stacks = batchSellStacks,
            wallet = uiState.inventoryMarket.overview?.wallet ?: SteamWalletInfo.Fallback,
            marketState = uiState.inventoryMarket,
            canAutoConfirm = selectedAccount?.canUseConfirmations == true,
            onDismissRequest = {
                batchSellStacks = emptyList()
                viewModel.clearBatchMarketQuotes()
            },
            onLoadQuotes = { viewModel.loadBatchMarketQuotes(batchSellStacks) },
            onRefreshAllQuotes = { viewModel.loadBatchMarketQuotes(batchSellStacks, preserveExisting = false) },
            onRefreshItemQuote = viewModel::refreshBatchMarketQuote,
            onSell = { entries: List<SteamBatchSellEntry>, autoConfirm: Boolean ->
                requestProtectedMarketAction(
                    SteamProtectedMarketAction.Sell(
                        entries = entries.toList(),
                        autoConfirm = autoConfirm
                    )
                )
            },
            onSellSucceeded = {
                selectedInventoryStackKeys = emptyList()
                batchSellStacks = emptyList()
                viewModel.clearBatchMarketQuotes()
            },
            onConsumeActionResult = viewModel::consumeMarketActionResult
        )
    }

    pendingProtectedMarketAction?.let { action ->
        val isCancellation = action is SteamProtectedMarketAction.CancelListings
        val affectedCount = when (action) {
            is SteamProtectedMarketAction.Sell -> action.entries.sumOf { it.quantity }
            is SteamProtectedMarketAction.CancelListings -> action.listings.size
        }
        val message = stringResource(
            if (isCancellation) {
                R.string.steam_market_cancel_verify_message
            } else {
                R.string.steam_market_sell_verify_message
            },
            affectedCount
        )
        val confirmText = stringResource(
            if (isCancellation) {
                R.string.steam_market_verify_and_cancel
            } else {
                R.string.steam_market_verify_and_list
            }
        )
        val masterPasswordAvailable = securityManager.isMasterPasswordSet()
        val biometricAction = if (
            activity != null &&
            appSettings.biometricEnabled &&
            biometricHelper.isBiometricAvailable()
        ) {
            {
                biometricHelper.authenticate(
                    activity = activity,
                    title = context.getString(R.string.verify_identity),
                    subtitle = confirmText,
                    description = message,
                    onSuccess = { executeProtectedMarketAction(action) },
                    onError = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    },
                    onFailed = {}
                )
            }
        } else {
            null
        }

        M3IdentityVerifyDialog(
            title = stringResource(R.string.verify_identity),
            message = message,
            passwordValue = protectedMarketPasswordInput,
            onPasswordChange = {
                protectedMarketPasswordInput = it
                protectedMarketPasswordError = false
            },
            onDismiss = { dismissProtectedMarketAction() },
            onConfirm = {
                if (
                    masterPasswordAvailable &&
                    securityManager.verifyMasterPassword(protectedMarketPasswordInput)
                ) {
                    executeProtectedMarketAction(action)
                } else {
                    protectedMarketPasswordError = true
                }
            },
            confirmText = confirmText,
            confirmEnabled = masterPasswordAvailable && protectedMarketPasswordInput.isNotBlank(),
            destructiveConfirm = isCancellation,
            isPasswordError = protectedMarketPasswordError,
            passwordErrorText = stringResource(R.string.current_password_incorrect),
            onBiometricClick = biometricAction,
            biometricHintText = when {
                biometricAction != null -> null
                !masterPasswordAvailable -> stringResource(R.string.steam_market_auth_unavailable)
                else -> stringResource(R.string.biometric_not_available)
            }
        )
    }

    pendingProtectedConfirmationAction?.let { action ->
        val actionTitle = stringResource(
            if (action.accept) {
                R.string.steam_approve_confirmation_title
            } else {
                R.string.steam_reject_confirmation_title
            }
        )
        val highRiskCount = action.confirmations.count {
            SteamConfirmationRiskEvaluator.evaluate(it).level == SteamConfirmationRiskLevel.HIGH
        }
        val message = stringResource(
            if (action.accept) {
                R.string.steam_confirmation_verify_approve_message
            } else {
                R.string.steam_confirmation_verify_reject_message
            },
            action.confirmations.size,
            highRiskCount
        )
        val masterPasswordAvailable = securityManager.isMasterPasswordSet()
        val biometricAction = if (
            activity != null &&
            appSettings.biometricEnabled &&
            biometricHelper.isBiometricAvailable()
        ) {
            {
                biometricHelper.authenticate(
                    activity = activity,
                    title = context.getString(R.string.verify_identity),
                    subtitle = actionTitle,
                    description = message,
                    onSuccess = { executeProtectedConfirmationAction(action) },
                    onError = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    },
                    onFailed = {}
                )
            }
        } else {
            null
        }

        M3IdentityVerifyDialog(
            title = stringResource(R.string.verify_identity),
            message = message,
            passwordValue = confirmationPasswordInput,
            onPasswordChange = {
                confirmationPasswordInput = it
                confirmationPasswordError = false
            },
            onDismiss = { dismissProtectedConfirmationAction() },
            onConfirm = {
                if (
                    masterPasswordAvailable &&
                    securityManager.verifyMasterPassword(confirmationPasswordInput)
                ) {
                    executeProtectedConfirmationAction(action)
                } else {
                    confirmationPasswordError = true
                }
            },
            confirmText = actionTitle,
            confirmEnabled = masterPasswordAvailable && confirmationPasswordInput.isNotBlank(),
            destructiveConfirm = !action.accept,
            isPasswordError = confirmationPasswordError,
            passwordErrorText = stringResource(R.string.current_password_incorrect),
            onBiometricClick = biometricAction,
            biometricHintText = when {
                biometricAction != null -> null
                !masterPasswordAvailable -> stringResource(R.string.steam_confirmation_auth_unavailable)
                else -> stringResource(R.string.biometric_not_available)
            }
        )
    }

    pendingProtectedTradeOfferAction?.let { request ->
        val actionTitle = stringResource(
            when (request.action) {
                SteamTradeOfferAction.ACCEPT -> R.string.steam_trade_accept
                SteamTradeOfferAction.DECLINE -> R.string.steam_trade_decline
                SteamTradeOfferAction.CANCEL -> R.string.steam_trade_cancel_offer
            }
        )
        val message = stringResource(
            when (request.action) {
                SteamTradeOfferAction.ACCEPT -> R.string.steam_trade_verify_accept
                SteamTradeOfferAction.DECLINE -> R.string.steam_trade_verify_decline
                SteamTradeOfferAction.CANCEL -> R.string.steam_trade_verify_cancel
            }
        )
        val masterPasswordAvailable = securityManager.isMasterPasswordSet()
        val biometricAction = if (
            activity != null &&
            appSettings.biometricEnabled &&
            biometricHelper.isBiometricAvailable()
        ) {
            {
                biometricHelper.authenticate(
                    activity = activity,
                    title = context.getString(R.string.verify_identity),
                    subtitle = actionTitle,
                    description = message,
                    onSuccess = { executeProtectedTradeOfferAction(request) },
                    onError = { error ->
                        Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                    },
                    onFailed = {}
                )
            }
        } else {
            null
        }

        M3IdentityVerifyDialog(
            title = stringResource(R.string.verify_identity),
            message = message,
            passwordValue = tradeOfferPasswordInput,
            onPasswordChange = {
                tradeOfferPasswordInput = it
                tradeOfferPasswordError = false
            },
            onDismiss = { dismissProtectedTradeOfferAction() },
            onConfirm = {
                if (
                    masterPasswordAvailable &&
                    securityManager.verifyMasterPassword(tradeOfferPasswordInput)
                ) {
                    executeProtectedTradeOfferAction(request)
                } else {
                    tradeOfferPasswordError = true
                }
            },
            confirmText = actionTitle,
            confirmEnabled = masterPasswordAvailable && tradeOfferPasswordInput.isNotBlank(),
            destructiveConfirm = request.action != SteamTradeOfferAction.ACCEPT,
            isPasswordError = tradeOfferPasswordError,
            passwordErrorText = stringResource(R.string.current_password_incorrect),
            onBiometricClick = biometricAction,
            biometricHintText = when {
                biometricAction != null -> null
                !masterPasswordAvailable -> stringResource(R.string.steam_confirmation_auth_unavailable)
                else -> stringResource(R.string.biometric_not_available)
            }
        )
    }

    if (showGiftInbox) {
        Dialog(
            onDismissRequest = { showGiftInbox = false },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false
            )
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                SteamWebBrowserScreen(
                    url = selectedAccount?.let { steamGiftInboxUrl(it.steamId) }.orEmpty(),
                    steamLoginSecure = selectedAccount?.steamLoginSecure
                        ?: selectedAccount?.accessToken?.let { token ->
                            "${selectedAccount?.steamId}||$token"
                        },
                    expectedSteamId = selectedAccount?.steamId,
                    temporarySession = selectedAccount?.isTemporary == true,
                    title = stringResource(R.string.steam_gift_inbox_title),
                    requireAuthenticatedSession = true,
                    clientMode = SteamWebClientMode.COMMUNITY_DESKTOP,
                    onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                    onClose = { showGiftInbox = false },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    if (showOfficialAddFriend) {
        SteamOfficialAddFriendDialog(
            account = selectedAccount,
            onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
            onDismiss = { showOfficialAddFriend = false }
        )
    }

    pendingGiftAction?.let { request ->
        AlertDialog(
            onDismissRequest = {
                pendingGiftAction = null
                giftDeclineNote = ""
            },
            title = {
                Text(
                    stringResource(
                        when (request.action) {
                            SteamGiftAction.ADD_TO_LIBRARY -> R.string.steam_gift_accept_library_title
                            SteamGiftAction.KEEP_IN_INVENTORY -> R.string.steam_gift_accept_inventory_title
                            SteamGiftAction.DECLINE -> R.string.steam_gift_decline_title
                        }
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(request.gift.name)
                    if (request.action == SteamGiftAction.DECLINE) {
                        OutlinedTextField(
                            value = giftDeclineNote,
                            saveTextState = false,
                            onValueChange = { giftDeclineNote = it.take(200) },
                            label = { Text(stringResource(R.string.steam_gift_decline_note)) },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 2,
                            maxLines = 4
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.respondGift(request.gift, request.action, giftDeclineNote)
                        pendingGiftAction = null
                        giftDeclineNote = ""
                    }
                ) {
                    Text(
                        stringResource(
                            if (request.action == SteamGiftAction.DECLINE) {
                                R.string.steam_reject
                            } else {
                                R.string.steam_approve
                            }
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingGiftAction = null
                        giftDeclineNote = ""
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            if (!(selectedSection == SteamSection.CHAT && isChatThreadOpen)) {
                AnimatedContent(
                targetState = when {
                    detailAccount != null -> SteamTopBarMode.AccountDetail(detailAccount.id)
                    selectedSection == SteamSection.FRIENDS && addFriendOpen -> {
                        SteamTopBarMode.AddFriend
                    }
                    selectedSection == SteamSection.FRIENDS && selectedFriendId != null -> {
                        SteamTopBarMode.FriendDetail
                    }
                    else -> SteamTopBarMode.Root
                },
                transitionSpec = {
                    steamPageTransition(reduceAnimations)
                },
                label = "SteamTopBarNavigation"
            ) { topBarMode ->
                when (topBarMode) {
                    is SteamTopBarMode.AccountDetail -> {
                        val animatedDetailAccount = uiState.accounts.firstOrNull {
                            it.id == topBarMode.accountId
                        }
                        SteamDetailTopBar(
                            title = stringResource(R.string.nav_steam),
                            onNavigateBack = {
                                detailAccountId = null
                                scannedQrPayload = null
                            },
                            onRemoveAuthenticator = animatedDetailAccount?.let { account ->
                                { removeAuthenticatorRequest = account }
                            },
                            onRebindAccount = animatedDetailAccount?.let { account ->
                                { steamAccountRebindAccountId = account.id }
                            }
                        )
                    }
                    SteamTopBarMode.FriendDetail -> SteamDetailTopBar(
                        title = stringResource(R.string.steam_friend_details_title),
                        onNavigateBack = { selectedFriendId = null }
                    )
                    SteamTopBarMode.AddFriend -> SteamDetailTopBar(
                        title = stringResource(R.string.steam_friend_add_title),
                        onNavigateBack = { addFriendOpen = false },
                        compactTitle = true,
                        onOpenOfficialAddFriend = { showOfficialAddFriend = true }
                    )
                    SteamTopBarMode.Root -> SteamRootTopBar(
                        refreshing = uiState.loading || when (selectedSection) {
                            SteamSection.CONFIRMATIONS -> uiState.confirmationsRefreshing
                            SteamSection.NOTIFICATIONS -> uiState.notifications.loading
                            SteamSection.FRIENDS -> contactsRefreshing
                            SteamSection.TRADE_OFFERS -> uiState.tradeOffers.loading
                            SteamSection.INVENTORY -> uiState.inventoryMarket.inventoryLoading
                            SteamSection.MARKET -> uiState.inventoryMarket.listingsLoading
                            else -> false
                        },
                        title = if (selectedSection == SteamSection.CODE) {
                            stringResource(R.string.steam_dock_token)
                        } else {
                            stringResource(selectedSection.labelRes)
                        },
                        showNavigationBack = showNavigationBack,
                        onNavigateBack = onNavigateBack,
                        onOpenDirectSettings = if (showDirectSettingsAction) onOpenStandaloneSettings else null,
                        searchQuery = steamSearchQuery,
                        onSearchQueryChange = { query ->
                            steamSearchQuery = query
                            selectedTokenAccountIds = emptyList()
                            viewModel.clearSelectedConfirmations()
                        },
                        isSearchExpanded = isSteamSearchExpanded,
                        onSearchExpandedChange = { expanded ->
                            isSteamSearchExpanded = expanded
                            if (!expanded) steamSearchQuery = ""
                        },
                        searchHint = stringResource(selectedSection.searchHintRes),
                        pendingActionCount = pendingTopActionCount,
                        onOpenSearch = { isSteamSearchExpanded = true },
                        storageSourceMenu = {
                            SteamStorageSourceMenu(
                                expanded = showStorageSourceMenu,
                                onDismissRequest = { showStorageSourceMenu = false },
                                selectedSource = uiState.storageSource,
                                mdbxDatabases = mdbxDatabases,
                                onSelectSource = { source ->
                                    showStorageSourceMenu = false
                                    clearSteamSearch()
                                    selectedTokenAccountIds = emptyList()
                                    detailAccountId = null
                                    scannedQrPayload = null
                                    viewModel.clearSelectedConfirmations()
                                    viewModel.selectStorageSource(source)
                                }
                            )
                        },
                        onOpenStorageSourceMenu = { showStorageSourceMenu = true },
                        topActionsMenu = {
                            SteamTopActionsMenu(
                                expanded = showTopActionsMenu,
                                onDismissRequest = { showTopActionsMenu = false },
                                selectedSection = selectedSection,
                                pendingConfirmationCount = pendingConfirmationCount,
                                pendingNotificationCount = pendingNotificationCount,
                                onSelectSection = { section ->
                                    showTopActionsMenu = false
                                    clearSteamSearch()
                                    selectedFriendId = null
                                    addFriendOpen = false
                                    selectedTokenAccountIds = emptyList()
                                    viewModel.clearSelectedConfirmations()
                                    if (section == SteamSection.CHAT) {
                                        onOpenChat(null)
                                    } else if (selectedSection != section) {
                                        selectedSection = section
                                    }
                                },
                                onRefreshCurrent = {
                                    showTopActionsMenu = false
                                    when (selectedSection) {
                                        SteamSection.CODE -> Unit
                                        SteamSection.CONFIRMATIONS -> {
                                            viewModel.refreshConfirmations()
                                            viewModel.refreshSteamNotifications()
                                        }
                                        SteamSection.NOTIFICATIONS -> viewModel.refreshSteamNotifications()
                                        SteamSection.FRIENDS -> friendsRefreshRequest++
                                        SteamSection.CHAT -> chatRefreshRequest++
                                        SteamSection.TRADE_OFFERS -> viewModel.refreshTradeOffers(steamLanguage)
                                        SteamSection.INVENTORY -> viewModel.refreshInventory(steamLanguage)
                                        SteamSection.MARKET -> viewModel.refreshMarketListings(steamLanguage)
                                    }
                                },
                                onAddAccount = {
                                    showTopActionsMenu = false
                                    clearSteamSearch()
                                    showAddAccountDialog = true
                                },
                                onOpenBackup = {
                                    showTopActionsMenu = false
                                    clearSteamSearch()
                                    onOpenBackup()
                                },
                                onOpenMe = onOpenMe?.let { openMe ->
                                    {
                                        showTopActionsMenu = false
                                        clearSteamSearch()
                                        openMe()
                                    }
                                },
                                onOpenPageSettings = {
                                    showTopActionsMenu = false
                                    showTokenPageSettings = true
                                },
                                onOpenCommunity = {
                                    showTopActionsMenu = false
                                    clearSteamSearch()
                                    onOpenCommunity(selectedAccount?.steamId)
                                },
                                showStandaloneSettingsEntry = showStandaloneSettingsEntry,
                                onOpenStandaloneSettings = {
                                    showTopActionsMenu = false
                                    clearSteamSearch()
                                    onOpenStandaloneSettings()
                                }
                            )
                        },
                        onOpenTopActionsMenu = { showTopActionsMenu = true }
                    )
                }
                }
            }
        },
        floatingActionButton = {
            if (!(selectedSection == SteamSection.CHAT && isChatThreadOpen)) {
                val scanQr = onScanSteamQrCode
                val detailQrAccount = detailAccount?.takeIf { it.canApproveLogins }
                val account = detailQrAccount ?: tokenQrAccount
                AnimatedVisibility(
                    visible = scanQr != null && account != null,
                    enter = fadeIn(animationSpec = tween(160)) +
                        scaleIn(initialScale = 0.9f, animationSpec = tween(180)),
                    exit = fadeOut(animationSpec = tween(120)) +
                        scaleOut(targetScale = 0.9f, animationSpec = tween(140))
                ) {
                    if (scanQr != null && account != null && account.hasRealSteamId) {
                        FloatingActionButton(
                            onClick = {
                                val freshAccount = detailQrAccount
                                    ?: uiState.accounts.firstOrNull {
                                        it.canApproveLogins && it.id == readLastSteamQrAccountId(context)
                                    }
                                    ?: account
                                rememberLastSteamQrAccount(freshAccount.id)
                                scanQr(freshAccount.id)
                            },
                            modifier = Modifier.steamDockActionClearance()
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCodeScanner,
                                contentDescription = stringResource(R.string.scan_qr_code)
                            )
                        }
                    }
                }
            }
        }
    ) { contentPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            AnimatedContent(
                targetState = detailAccount?.id,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(contentPadding),
                transitionSpec = {
                    steamPageTransition(reduceAnimations)
                },
                label = "SteamDetailNavigation"
            ) { animatedDetailAccountId ->
                val animatedDetailAccount = uiState.accounts.firstOrNull { it.id == animatedDetailAccountId }
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (animatedDetailAccount != null) {
                        SteamAccountDetailContent(
                            account = animatedDetailAccount,
                            appSettings = effectiveTokenAppSettings,
                            pendingLogins = uiState.pendingLogins,
                            authorizedDevices = uiState.authorizedDevices,
                            pendingScannedQr = scannedQrPayload,
                            onScannedQrHandled = { scannedQrPayload = null },
                            onEditRemark = { editRemarkAccount = animatedDetailAccount },
                            onCompleteSteamIdLogin = { steamIdCompletionAccountId = animatedDetailAccount.id },
                            onRefreshLogins = { viewModel.refreshPendingLogins() },
                            onRefreshAuthorizedDevices = { viewModel.refreshAuthorizedDevices(animatedDetailAccount.id) },
                            onRevokeAuthorizedDevice = { device, userName, password ->
                                viewModel.revokeAuthorizedDevice(
                                    animatedDetailAccount.id,
                                    device,
                                    userName,
                                    password
                                )
                            },
                            onRespondPending = viewModel::respondPendingLogin,
                            onRespondQr = viewModel::respondQr
                        )
                    } else if (selectedAccount == null && uiState.accounts.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset { IntOffset(0, pullToSearch.currentOffset.toInt()) }
                                .pointerInput(Unit) {
                                    detectVerticalDragGestures(
                                        onVerticalDrag = { _, dragAmount ->
                                            pullToSearch.onVerticalDrag(dragAmount)
                                        },
                                        onDragEnd = pullToSearch.onDragEnd,
                                        onDragCancel = pullToSearch.onDragCancel
                                    )
                                }
                        ) {
                            SteamEmptyAccountContent(
                                onAddAccount = { showAddAccountDialog = true }
                            )
                        }
                    } else if (selectedAccount == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset { IntOffset(0, pullToSearch.currentOffset.toInt()) }
                                .pointerInput(selectedSection) {
                                    detectVerticalDragGestures(
                                        onVerticalDrag = { _, dragAmount ->
                                            pullToSearch.onVerticalDrag(dragAmount)
                                        },
                                        onDragEnd = pullToSearch.onDragEnd,
                                        onDragCancel = pullToSearch.onDragCancel
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                when (selectedSection) {
                                    SteamSection.CODE -> stringResource(
                                        R.string.steam_token_page_login_only_hidden
                                    )
                                    SteamSection.CONFIRMATIONS -> stringResource(
                                        R.string.steam_confirmation_authenticator_required
                                    )
                                    else -> stringResource(
                                        R.string.steam_authenticated_session_required
                                    )
                                }
                            )
                        }
                    } else {
                        when (selectedSection) {
                            SteamSection.CODE -> SteamCodeContent(
                                accounts = filteredSteamAccounts,
                                selectedAccountIds = selectedTokenAccountIds,
                                appSettings = effectiveTokenAppSettings,
                                groups = accountGroups,
                                selectedGroup = activeGroup,
                                onSelectGroup = { group ->
                                    groupFilter = group
                                    selectedTokenAccountIds = emptyList()
                                },
                                isSearchActive = isSteamSearchExpanded || steamSearchQuery.isNotBlank() || activeGroup != null,
                                pullToSearch = pullToSearch,
                                onToggleSelection = { account ->
                                    selectedTokenAccountIds = if (account.id in selectedTokenAccountIds) {
                                        selectedTokenAccountIds - account.id
                                    } else {
                                        selectedTokenAccountIds + account.id
                                    }
                                },
                                onClearSelection = {
                                    selectedTokenAccountIds = emptyList()
                                },
                                onSelectAll = {
                                    val visibleIds = filteredSteamAccounts.map { it.id }
                                    selectedTokenAccountIds = if (
                                        visibleIds.isNotEmpty() &&
                                        visibleIds.all { it in selectedTokenAccountIds }
                                    ) {
                                        selectedTokenAccountIds - visibleIds.toSet()
                                    } else {
                                        (selectedTokenAccountIds + visibleIds).distinct()
                                    }
                                },
                                onDeleteSelected = {
                                    val targets = filteredSteamAccounts.filter { it.id in selectedTokenAccountIds }
                                    if (targets.isNotEmpty()) {
                                        deleteRequest = SteamDeleteAccountsRequest(targets)
                                    }
                                },
                                onTransferSelected = {
                                    val targets = filteredSteamAccounts.filter { it.id in selectedTokenAccountIds }
                                    if (targets.isNotEmpty()) {
                                        transferRequest = SteamTransferAccountsRequest(targets)
                                    }
                                },
                                onUpdateSortOrders = viewModel::updateSortOrders,
                                onOpenDetail = { account ->
                                    clearSteamSearch()
                                    selectedTokenAccountIds = emptyList()
                                    detailAccountId = account.id
                                }
                            )
                            SteamSection.CONFIRMATIONS -> SteamConfirmationsContent(
                                account = selectedAccount,
                                accounts = confirmationAccounts,
                                confirmations = filteredSteamConfirmations,
                                confirmationsRefreshing = uiState.confirmationsRefreshing,
                                confirmationRefreshError = uiState.confirmationRefreshError,
                                history = uiState.confirmationHistory,
                                hasSearchQuery = steamSearchQuery.isNotBlank(),
                                pullToSearch = pullToSearch,
                                selectedIds = uiState.selectedConfirmationIds,
                                onSelectAccount = viewModel::selectAccount,
                                onToggle = viewModel::toggleConfirmation,
                                onSelectVisible = { ids ->
                                    viewModel.selectConfirmations(
                                        ids.ifEmpty {
                                            filteredSteamConfirmations.map { it.id }.toSet()
                                        }
                                    )
                                },
                                onClearSelection = viewModel::clearSelectedConfirmations,
                                onRefresh = viewModel::refreshConfirmations,
                                onRequestResponse = ::requestProtectedConfirmationAction
                            )
                            SteamSection.FRIENDS -> SteamFriendsScreen(
                                onRefreshingChanged = { contactsRefreshing = it },                                searchQuery = steamSearchQuery,
                                refreshRequest = friendsRefreshRequest,
                                selectedFriendId = selectedFriendId,
                                onSelectedFriendIdChange = { friendId ->
                                    if (friendId != null) {
                                        clearSteamSearch()
                                        focusManager.clearFocus()
                                    }
                                    selectedFriendId = friendId
                                },
                                addFriendOpen = addFriendOpen,
                                onAddFriendOpenChange = { open ->
                                    if (open) {
                                        clearSteamSearch()
                                        focusManager.clearFocus()
                                        selectedFriendId = null
                                    }
                                    addFriendOpen = open
                                },
                                onStartChat = { partnerSteamId ->
                                    clearSteamSearch()
                                    selectedFriendId = null
                                    onOpenChat(partnerSteamId)
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            SteamSection.CHAT -> SteamChatScreen(
                                onAddSteamAccount = { showAddAccountDialog = true },
                                searchQuery = steamSearchQuery,
                                refreshRequest = chatRefreshRequest,
                                requestedPartnerSteamId = requestedChatPartnerSteamId,
                                onConsumeRequestedPartner = {
                                    requestedChatPartnerSteamId = null
                                },
                                onThreadVisibilityChange = { open ->
                                    isChatThreadOpen = open
                                    onThreadVisibilityChange(open)
                                },
                                onOpenStoreApp = onOpenStoreApp,
                                onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
                                modifier = Modifier.fillMaxSize()
                            )
                            SteamSection.NOTIFICATIONS -> SteamNotificationsScreen(
                                account = selectedAccount,
                                state = uiState.notifications,
                                searchQuery = steamSearchQuery,
                                onGiftAction = { gift, action ->
                                    pendingGiftAction = SteamGiftActionRequest(gift, action)
                                },
                                onNotificationOpened = viewModel::markSteamNotificationRead,
                                onOpenWeb = { showGiftInbox = true },
                                onOpenStoreApp = onOpenStoreApp,
                                onRefresh = viewModel::refreshSteamNotifications,
                                modifier = Modifier.fillMaxSize()
                            )
                            SteamSection.TRADE_OFFERS -> SteamTradeOffersContent(
                                account = selectedAccount,
                                accounts = sessionAccounts,
                                state = uiState.tradeOffers,
                                visibleOffers = filteredTradeOffers,
                                hasSearchQuery = steamSearchQuery.isNotBlank(),
                                pullToSearch = pullToSearch,
                                onSelectAccount = { accountId ->
                                    clearSteamSearch()
                                    viewModel.selectAccount(accountId)
                                },
                                onRefresh = { viewModel.refreshTradeOffers(steamLanguage) },
                                onRequestAction = ::requestProtectedTradeOfferAction
                            )
                            SteamSection.INVENTORY -> SteamInventoryContent(
                                account = selectedAccount,
                                accounts = sessionAccounts,
                                state = uiState.inventoryMarket,
                                visibleStacks = filteredInventoryStacks,
                                hasSearchQuery = steamSearchQuery.isNotBlank(),
                                pullToSearch = pullToSearch,
                                selectedStackKeys = selectedInventoryStackKeys.toSet(),
                                onSelectAccount = { accountId ->
                                    clearSteamSearch()
                                    selectedInventoryStackKeys = emptyList()
                                    viewModel.selectAccount(accountId)
                                },
                                onSelectGame = { game ->
                                    clearSteamSearch()
                                    selectedInventoryStackKeys = emptyList()
                                    viewModel.selectInventoryGame(game, steamLanguage)
                                },
                                onLoadMore = viewModel::loadMoreInventory,
                                onToggleSelection = { stack ->
                                    val key = stack.item.stackKey
                                    selectedInventoryStackKeys = if (key in selectedInventoryStackKeys) {
                                        selectedInventoryStackKeys - key
                                    } else {
                                        selectedInventoryStackKeys + key
                                    }
                                },
                                onClearSelection = { selectedInventoryStackKeys = emptyList() },
                                onSelectAllFiltered = { stacks ->
                                    selectedInventoryStackKeys = stacks
                                        .filter { it.item.marketable }
                                        .map { it.item.stackKey }
                                        .distinct()
                                },
                                onOpenBatchSell = {
                                    batchSellStacks = uiState.inventoryMarket.inventoryStacks
                                        .filter { it.item.stackKey in selectedInventoryStackKeys }
                                        .filter { it.item.marketable }
                                },
                                onOpenSell = { stack ->
                                    clearSteamSearch()
                                    selectedInventoryStackKeys = emptyList()
                                    sellItemStack = stack
                                }
                            )
                            SteamSection.MARKET -> SteamMarketListingsContent(
                                account = selectedAccount,
                                accounts = sessionAccounts,
                                state = uiState.inventoryMarket,
                                visibleListings = filteredMarketListings,
                                hasSearchQuery = steamSearchQuery.isNotBlank(),
                                pullToSearch = pullToSearch,
                                selectedListingIds = selectedMarketListingIds.toSet(),
                                onSelectAccount = { accountId ->
                                    clearSteamSearch()
                                    selectedMarketListingIds = emptyList()
                                    viewModel.selectAccount(accountId)
                                },
                                onLoadMore = viewModel::loadMoreMarketListings,
                                onToggleSelection = { listing ->
                                    val id = listing.listingId
                                    selectedMarketListingIds = if (id in selectedMarketListingIds) {
                                        selectedMarketListingIds - id
                                    } else {
                                        selectedMarketListingIds + id
                                    }
                                },
                                onClearSelection = { selectedMarketListingIds = emptyList() },
                                onSelectAll = {
                                    val visibleIds = filteredMarketListings.map { it.listingId }
                                    selectedMarketListingIds = if (
                                        visibleIds.isNotEmpty() &&
                                        visibleIds.all { it in selectedMarketListingIds }
                                    ) {
                                        selectedMarketListingIds - visibleIds.toSet()
                                    } else {
                                        (selectedMarketListingIds + visibleIds).distinct()
                                    }
                                },
                                onRequestCancelListings = { listings ->
                                    if (listings.isNotEmpty()) {
                                        requestProtectedMarketAction(
                                            SteamProtectedMarketAction.CancelListings(
                                                listings = listings.toList()
                                            )
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
            }


        }
    }

    if (showTokenPageSettings) {
        SteamTokenPageSettingsSheet(
            globalCodeGrouping = appSettings.steamGuardCodeGroupingEnabled,
            onDismiss = { showTokenPageSettings = false },
            onOpenGlobalSettings = onOpenStandaloneSettings
        )
    }

}

@Composable
private fun SteamRootTopBar(
    refreshing: Boolean,
    title: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isSearchExpanded: Boolean,
    onSearchExpandedChange: (Boolean) -> Unit,
    searchHint: String,
    pendingActionCount: Int,
    onOpenSearch: () -> Unit,
    onOpenStorageSourceMenu: () -> Unit,
    storageSourceMenu: @Composable () -> Unit,
    onOpenTopActionsMenu: () -> Unit,
    topActionsMenu: @Composable () -> Unit,
    showNavigationBack: Boolean = false,
    onNavigateBack: () -> Unit = {},
    onOpenDirectSettings: (() -> Unit)? = null
) {
    ExpressiveTopBar(
        modifier = Modifier.steamWindowTopPadding(),
        title = title,
        searchQuery = searchQuery,
        onSearchQueryChange = onSearchQueryChange,
        isSearchExpanded = isSearchExpanded,
        onSearchExpandedChange = onSearchExpandedChange,
        searchHint = searchHint,
        collapsedTitleEndPadding = if (onOpenDirectSettings != null) 216.dp else 180.dp,
        navigationIcon = if (showNavigationBack) {
            {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = stringResource(R.string.back)
                    )
                }
            }
        } else null,
        actions = {
            if (onOpenDirectSettings != null) {
                IconButton(onClick = onOpenDirectSettings) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = stringResource(R.string.settings_title),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box {
                IconButton(onClick = onOpenStorageSourceMenu) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = stringResource(R.string.database_source_label),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                storageSourceMenu()
            }
            IconButton(onClick = onOpenSearch) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.topbar_search_hint),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = onOpenTopActionsMenu) {
                    BadgedBox(
                        badge = {
                            if (pendingActionCount > 0) {
                                Badge(
                                    modifier = Modifier.offset(x = (-3).dp, y = 3.dp)
                                ) {
                                    Text(badgeCountText(pendingActionCount))
                                }
                            }
                        }
                    ) {
                        SteamRefreshActionIcon(refreshing, Icons.Default.MoreVert, stringResource(R.string.more_options))
                    }
                }
                topActionsMenu()
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteamDetailTopBar(
    title: String,
    onNavigateBack: () -> Unit,
    compactTitle: Boolean = false,
    onOpenOfficialAddFriend: (() -> Unit)? = null,
    onRemoveAuthenticator: (() -> Unit)? = null,
    onRebindAccount: (() -> Unit)? = null
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = if (compactTitle) {
                    MaterialTheme.typography.titleMedium
                } else {
                    MaterialTheme.typography.titleLarge
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        actions = {
            if (onOpenOfficialAddFriend != null) {
                IconButton(onClick = onOpenOfficialAddFriend) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = stringResource(R.string.steam_friend_add_on_steam),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (onRebindAccount != null) {
                IconButton(onClick = onRebindAccount) {
                    Icon(
                        imageVector = Icons.Default.Login,
                        contentDescription = stringResource(R.string.steam_account_rebind_action),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (onRemoveAuthenticator != null) {
                IconButton(onClick = onRemoveAuthenticator) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.steam_remove_authenticator_action),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@Composable
private fun SteamTopActionsMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    selectedSection: SteamSection,
    pendingConfirmationCount: Int,
    pendingNotificationCount: Int,
    onSelectSection: (SteamSection) -> Unit,
    onRefreshCurrent: () -> Unit,
    onAddAccount: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenMe: (() -> Unit)? = null,
    onOpenPageSettings: () -> Unit = {},
    onOpenCommunity: () -> Unit,
    showStandaloneSettingsEntry: Boolean,
    onOpenStandaloneSettings: () -> Unit
) {
    // Keep the Token overflow focused on Guard core flows; Inventory/Market/Trade/Community live in the Me hub
    // unless the user is currently viewing one of those sections.
    val visibleSections = buildList {
        add(SteamSection.CODE)
        add(SteamSection.CONFIRMATIONS)
        add(SteamSection.NOTIFICATIONS)
        if (onOpenMe == null) {
            add(SteamSection.TRADE_OFFERS)
            add(SteamSection.INVENTORY)
            add(SteamSection.MARKET)
        } else if (selectedSection in setOf(SteamSection.TRADE_OFFERS, SteamSection.INVENTORY, SteamSection.MARKET)) {
            add(selectedSection)
        }
    }
    MonicaTopActionsDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest
    ) {
        visibleSections.forEach { section ->
            TopActionsMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(section.labelRes),
                            modifier = Modifier.weight(1f)
                        )
                        if (section == SteamSection.CONFIRMATIONS && pendingConfirmationCount > 0) {
                            Badge {
                                Text(badgeCountText(pendingConfirmationCount))
                            }
                        }
                        if (section == SteamSection.NOTIFICATIONS && pendingNotificationCount > 0) {
                            Badge {
                                Text(badgeCountText(pendingNotificationCount))
                            }
                        }
                    }
                },
                leadingIcon = {
                    Icon(section.icon, contentDescription = null)
                },
                trailingIcon = {
                    if (section == selectedSection) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                onClick = { onSelectSection(section) }
            )
        }

        TopActionsMenuDivider()

        if (onOpenMe != null) {
            TopActionsMenuItem(
                text = { Text(stringResource(R.string.steam_me_title)) },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                onClick = onOpenMe
            )
        } else {
            TopActionsMenuItem(
                text = { Text(stringResource(R.string.steam_community_title)) },
                leadingIcon = { Icon(Icons.Default.Groups, contentDescription = null) },
                onClick = onOpenCommunity
            )
        }

        if (selectedSection.supportsRefresh) {
            TopActionsMenuItem(
                text = { Text(stringResource(R.string.refresh)) },
                leadingIcon = { Icon(Icons.Default.Refresh, contentDescription = null) },
                onClick = onRefreshCurrent
            )
        }

        TopActionsMenuItem(
            text = { Text(stringResource(R.string.steam_add_account_button)) },
            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null) },
            onClick = onAddAccount
        )

        TopActionsMenuItem(
            text = { Text(stringResource(R.string.steam_page_settings_title)) },
            leadingIcon = { Icon(Icons.Default.Tune, contentDescription = null) },
            onClick = onOpenPageSettings
        )

        if (onOpenMe == null) {
            TopActionsMenuItem(
                text = { Text(stringResource(R.string.steam_backup_title)) },
                leadingIcon = { Icon(Icons.Default.Backup, contentDescription = null) },
                onClick = onOpenBackup
            )
        }

        if (showStandaloneSettingsEntry) {
            TopActionsMenuItem(
                text = { Text(stringResource(R.string.settings_title)) },
                leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) },
                onClick = onOpenStandaloneSettings
            )
        }

    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SteamStorageSourceMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    selectedSource: SteamStorageSource,
    mdbxDatabases: List<LocalMdbxDatabase>,
    onSelectSource: (SteamStorageSource) -> Unit
) {
    UnifiedCategoryFilterChipMenuDropdown(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        offset = UnifiedCategoryFilterChipMenuOffset
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.category_selection_menu_databases),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MonicaExpressiveFilterChip(
                    selected = selectedSource is SteamStorageSource.Local,
                    onClick = { onSelectSource(SteamStorageSource.Local) },
                    label = stringResource(R.string.category_selection_menu_local_database),
                    leadingIcon = Icons.Default.Smartphone
                )
                mdbxDatabases.forEach { database ->
                    MonicaExpressiveFilterChip(
                        selected = selectedSource is SteamStorageSource.Mdbx &&
                            selectedSource.databaseId == database.id,
                        onClick = { onSelectSource(SteamStorageSource.Mdbx(database.id)) },
                        label = database.name.ifBlank { "MDBX" },
                        leadingIcon = Icons.Default.Storage,
                        statusDotColor = Color(0xFF22C55E)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamMaFileTransferSheet(
    selectedCount: Int,
    currentSource: SteamStorageSource,
    mdbxDatabases: List<LocalMdbxDatabase>,
    onDismissRequest: () -> Unit,
    onTransfer: (SteamStorageSource, SteamMaFileTransferAction) -> Unit
) {
    val localLabel = stringResource(R.string.category_selection_menu_local_database)
    val targets = remember(currentSource, mdbxDatabases, localLabel) {
        buildList {
            if (currentSource !is SteamStorageSource.Local) {
                add(
                    SteamTransferTarget(
                        source = SteamStorageSource.Local,
                        label = localLabel,
                        icon = Icons.Default.Smartphone
                    )
                )
            }
            mdbxDatabases
                .filterNot { database ->
                    currentSource is SteamStorageSource.Mdbx &&
                        currentSource.databaseId == database.id
                }
                .forEach { database ->
                    add(
                        SteamTransferTarget(
                            source = SteamStorageSource.Mdbx(database.id),
                            label = database.name.ifBlank { "MDBX" },
                            icon = Icons.Default.Storage
                        )
                    )
                }
        }
    }
    var selectedAction by remember { mutableStateOf(SteamMaFileTransferAction.MOVE) }
    var selectedTarget by remember(
        currentSource,
        mdbxDatabases.map { it.id }
    ) { mutableStateOf<SteamStorageSource?>(targets.firstOrNull()?.source) }

    LaunchedEffect(targets) {
        if (selectedTarget == null || targets.none { it.source == selectedTarget }) {
            selectedTarget = targets.firstOrNull()?.source
        }
    }

    MonicaModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Folder,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.steam_transfer_mafile_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.steam_transfer_mafile_count, selectedCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = stringResource(R.string.steam_transfer_mafile_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MonicaExpressiveFilterChip(
                    selected = selectedAction == SteamMaFileTransferAction.MOVE,
                    onClick = { selectedAction = SteamMaFileTransferAction.MOVE },
                    label = stringResource(R.string.move),
                    leadingIcon = Icons.Default.Folder
                )
                MonicaExpressiveFilterChip(
                    selected = selectedAction == SteamMaFileTransferAction.COPY,
                    onClick = { selectedAction = SteamMaFileTransferAction.COPY },
                    label = stringResource(R.string.copy),
                    leadingIcon = Icons.Default.ContentCopy
                )
            }

            Text(
                text = stringResource(R.string.category_selection_menu_databases),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            if (targets.isEmpty()) {
                Text(
                    text = stringResource(R.string.steam_transfer_mafile_no_target),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    targets.forEach { target ->
                        SteamTransferTargetRow(
                            target = target,
                            selected = target.source == selectedTarget,
                            onClick = { selectedTarget = target.source }
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismissRequest) {
                    Text(stringResource(R.string.cancel))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    enabled = selectedTarget != null,
                    onClick = {
                        selectedTarget?.let { target ->
                            onTransfer(target, selectedAction)
                        }
                    }
                ) {
                    Text(
                        stringResource(
                            if (selectedAction == SteamMaFileTransferAction.COPY) {
                                R.string.copy
                            } else {
                                R.string.move
                            }
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamTransferTargetRow(
    target: SteamTransferTarget,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = target.icon,
                contentDescription = null,
                tint = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
            Text(
                text = target.label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun SteamCodeContent(
    accounts: List<SteamAccount>,
    selectedAccountIds: List<Long>,
    groups: List<String>,
    selectedGroup: String?,
    onSelectGroup: (String?) -> Unit,
    appSettings: AppSettings,
    isSearchActive: Boolean,
    pullToSearch: PullToSearchStateHandle,
    onToggleSelection: (SteamAccount) -> Unit,
    onClearSelection: () -> Unit,
    onSelectAll: () -> Unit,
    onDeleteSelected: () -> Unit,
    onTransferSelected: () -> Unit,
    onUpdateSortOrders: (List<Pair<Long, Int>>) -> Unit,
    onOpenDetail: (SteamAccount) -> Unit
) {
    val dockContentClearance = LocalSteamDockContentClearance.current
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = rememberHapticFeedback()
    val selectedIds = selectedAccountIds.toSet()
    val selectionMode = selectedIds.isNotEmpty()
    val sharedTickSeconds = rememberTotpTickerMillis(smooth = false) / 1000L
    val lazyListState = rememberSaveableLazyListState()
    val orderedAccounts = remember(accounts) { sortSteamAccountsForDisplay(accounts) }
    var localAccounts by remember(orderedAccounts.map { it.id }) { mutableStateOf(orderedAccounts) }
    val reorderEnabled = selectionMode && !isSearchActive

    LaunchedEffect(orderedAccounts) {
        localAccounts = reconcileSteamAccountsAfterSourceUpdate(
            current = localAccounts,
            incoming = orderedAccounts
        )
    }

    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        if (reorderEnabled) {
            val fromAccount = localAccounts.getOrNull(from.index)
            val toAccount = localAccounts.getOrNull(to.index)
            if (fromAccount != null && toAccount != null && fromAccount.pinned == toAccount.pinned) {
                localAccounts = localAccounts.toMutableList().apply {
                    add(to.index, removeAt(from.index))
                }
            }
        }
    }

    LaunchedEffect(reorderableLazyListState.isAnyItemDragging) {
        if (!reorderableLazyListState.isAnyItemDragging && reorderEnabled) {
            val newOrders = localAccounts.mapIndexed { index, account -> account.id to index }
            if (newOrders.isNotEmpty()) {
                onUpdateSortOrders(newOrders)
            }
        }
    }

    fun copyCode(code: String) {
        if (code.isNotBlank()) {
            clipboard.setText(AnnotatedString(code))
            Toast.makeText(
                context,
                context.getString(R.string.verification_code_copied),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            if (groups.isNotEmpty()) {
                androidx.compose.foundation.lazy.LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        MonicaExpressiveFilterChip(
                            selected = selectedGroup == null,
                            onClick = { onSelectGroup(null) },
                            label = stringResource(R.string.steam_organize_all)
                        )
                    }
                    items(groups.size, key = { groups[it] }) { index ->
                        val group = groups[index]
                        MonicaExpressiveFilterChip(
                            selected = selectedGroup == group,
                            onClick = { onSelectGroup(group) },
                            label = group
                        )
                    }
                }
            }
            if (appSettings.validatorUnifiedProgressBar == UnifiedProgressBarMode.ENABLED &&
                accounts.isNotEmpty()
            ) {
                UnifiedProgressBar(
                    style = appSettings.validatorProgressBarStyle,
                    currentSeconds = sharedTickSeconds,
                    period = 30,
                    smoothProgress = appSettings.validatorSmoothProgress,
                    timeOffset = 0L
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .offset { IntOffset(0, pullToSearch.currentOffset.toInt()) }
            ) {
                if (localAccounts.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onVerticalDrag = { _, dragAmount ->
                                        pullToSearch.onVerticalDrag(dragAmount)
                                    },
                                    onDragEnd = pullToSearch.onDragEnd,
                                    onDragCancel = pullToSearch.onDragCancel
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        EmptyState(stringResource(R.string.no_results))
                    }
                } else {
                    LazyColumn(
                        state = lazyListState,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(pullToSearch.gestureModifier),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 16.dp,
                            end = 16.dp,
                            bottom = dockContentClearance +
                                if (selectionMode) 80.dp else 16.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                    items(localAccounts, key = { it.id }) { account ->
                        ReorderableItem(
                            reorderableLazyListState,
                            key = account.id,
                            enabled = reorderEnabled
                        ) { isDragging ->
                        val elevation by animateDpAsState(
                            if (isDragging) 8.dp else 0.dp,
                            label = "steam_token_drag_elevation"
                        )
                        val dragModifier = if (reorderEnabled) {
                            Modifier.longPressDraggableHandle(
                                onDragStarted = { haptic.performLongPress() },
                                onDragStopped = { haptic.performSuccess() }
                            )
                        } else {
                            Modifier
                        }
                        val totpItem = remember(account) { account.toSteamTotpUiItem() }
                        val totpData = remember(account) { account.toSteamTotpUiData() }
                        val miniProfileBackgroundRequested =
                            appSettings.steamMiniProfileBackgroundEnabled && account.hasRealSteamId
                        var miniProfileBackgroundAvailable by remember(
                            account.steamId,
                            miniProfileBackgroundRequested
                        ) { mutableStateOf(false) }
                        SwipeActions(
                            onSwipeLeft = {
                                if (account.id !in selectedIds) {
                                    onToggleSelection(account)
                                }
                            },
                            onSwipeRight = { onToggleSelection(account) },
                            isSwiped = account.id in selectedIds,
                            enabled = !isDragging,
                            allowSwipeLeft = false,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .graphicsLayer {
                                        shadowElevation = elevation.toPx()
                                    }
                                    .then(dragModifier)
                            ) {
                                TotpCodeCard(
                                    item = totpItem,
                                    parsedTotpData = totpData,
                                    onCardClick = {
                                        if (selectionMode) {
                                            onToggleSelection(account)
                                        } else {
                                            onOpenDetail(account)
                                        }
                                    },
                                    onToggleSelect = { onToggleSelection(account) },
                                    onLongClick = {
                                        copyCode(SteamTotp.generateAuthCode(account.sharedSecret, System.currentTimeMillis() / 1000L))
                                    },
                                    isSelectionMode = selectionMode,
                                    isSelected = account.id in selectedIds,
                                    leadingContent = {
                                        SteamAvatarImage(
                                            account = account,
                                            size = 40.dp
                                        )
                                    },
                                    onCopyCode = ::copyCode,
                                    sharedTickSeconds = sharedTickSeconds,
                                    appSettings = appSettings,
                                    immersiveBackgroundVisible = miniProfileBackgroundAvailable,
                                    backgroundContent = if (miniProfileBackgroundRequested) {
                                        {
                                            SteamMiniProfileBackgroundLayer(
                                                steamId = account.steamId,
                                                enabled = true,
                                                allowMotion = !appSettings.reduceAnimations,
                                                onAvailabilityChanged = {
                                                    miniProfileBackgroundAvailable = it
                                                },
                                                modifier = Modifier.matchParentSize()
                                            )
                                        }
                                    } else {
                                        null
                                    }
                                )
                            }
                        }
                        }
                    }
                    }
                    ExpressiveLazyListScrollbar(
                        listState = lazyListState,
                        interactionEnabled = !reorderableLazyListState.isAnyItemDragging,
                        modifier = Modifier.align(Alignment.CenterEnd)
                            .padding(bottom = dockContentClearance + if (selectionMode) 80.dp else 0.dp)
                    )
                }
            }
        }

        if (selectionMode) {
            SelectionActionBar(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .steamDockActionClearance()
                    .padding(16.dp),
                selectedCount = selectedIds.size,
                onExit = onClearSelection,
                onSelectAll = onSelectAll,
                onMoveToCategory = onTransferSelected,
                onDelete = onDeleteSelected
            )
        }
    }
}

internal fun reconcileSteamAccountsAfterSourceUpdate(
    current: List<SteamAccount>,
    incoming: List<SteamAccount>
): List<SteamAccount> {
    if (current.size != incoming.size) return incoming
    if (current.indices.any { index -> current[index].id != incoming[index].id }) return incoming

    val onlyPersistedSortOrderChanged = current.indices.all { index ->
        val currentAccount = current[index]
        val incomingAccount = incoming[index]
        currentAccount.copy(sortOrder = incomingAccount.sortOrder) == incomingAccount
    }
    return if (onlyPersistedSortOrderChanged) current else incoming
}

@Composable
private fun SteamAccountDetailContent(
    account: SteamAccount,
    appSettings: AppSettings,
    pendingLogins: List<SteamPendingLogin>,
    authorizedDevices: List<SteamAuthorizedDevice>,
    pendingScannedQr: String?,
    onScannedQrHandled: () -> Unit,
    onEditRemark: () -> Unit,
    onCompleteSteamIdLogin: () -> Unit,
    onRefreshLogins: () -> Unit,
    onRefreshAuthorizedDevices: () -> Unit,
    onRevokeAuthorizedDevice: (SteamAuthorizedDevice, String, String) -> Unit,
    onRespondPending: (SteamPendingLogin, Boolean) -> Unit,
    onRespondQr: (String, Boolean) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val totpItem = remember(account) { account.toSteamTotpUiItem() }
    val totpData = remember(account) { account.toSteamTotpUiData() }
    val miniProfileBackgroundRequested =
        appSettings.steamMiniProfileBackgroundEnabled && account.hasRealSteamId
    var miniProfileBackgroundAvailable by remember(
        account.steamId,
        miniProfileBackgroundRequested
    ) { mutableStateOf(false) }
    var scannedQrAction by remember(account.id) { mutableStateOf<String?>(null) }

    LaunchedEffect(pendingScannedQr, account.id) {
        val qr = pendingScannedQr?.trim().orEmpty()
        if (qr.isNotBlank()) {
            scannedQrAction = qr
            onScannedQrHandled()
        }
    }

    scannedQrAction?.let { rawQr ->
        SteamScannedQrActionDialog(
            account = account,
            rawQr = rawQr,
            onDismiss = { scannedQrAction = null },
            onRespondQr = onRespondQr
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            TotpCodeCard(
                item = totpItem,
                parsedTotpData = totpData,
                leadingContent = {
                    SteamAvatarImage(
                        account = account,
                        size = 40.dp
                    )
                },
                appSettings = appSettings,
                immersiveBackgroundVisible = miniProfileBackgroundAvailable,
                backgroundContent = if (miniProfileBackgroundRequested) {
                    {
                        SteamMiniProfileBackgroundLayer(
                            steamId = account.steamId,
                            enabled = true,
                            allowMotion = !appSettings.reduceAnimations,
                            onAvailabilityChanged = {
                                miniProfileBackgroundAvailable = it
                            },
                            modifier = Modifier.matchParentSize()
                        )
                    }
                } else {
                    null
                },
                onCopyCode = { code ->
                    copySteamText(
                        context = context,
                        clipboard = clipboard,
                        label = context.getString(R.string.verification_code_copied),
                        value = code
                    )
                }
            )
        }
        if (!account.hasRealSteamId) {
            item {
                SteamMissingSteamIdPromptCard(
                    hasIdentitySecret = !account.identitySecret.isNullOrBlank(),
                    onLogin = onCompleteSteamIdLogin
                )
            }
        } else {
            item {
                SteamAccountCredentialCard(
                    account = account,
                    context = context,
                    clipboard = clipboard,
                    onEditRemark = onEditRemark
                )
            }
            item {
                SteamIdentityInfoCard(steamId64 = account.steamId)
            }
            item {
                SteamLoginApprovalSection(
                    account = account,
                    pendingLogins = pendingLogins,
                    onRefresh = onRefreshLogins,
                    onRespondPending = onRespondPending,
                    onRespondQr = onRespondQr
                )
            }
            item {
                SteamAuthorizedDevicesSection(
                    account = account,
                    devices = authorizedDevices,
                    onRefresh = onRefreshAuthorizedDevices,
                    onRevokeDevice = onRevokeAuthorizedDevice
                )
            }
        }
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamMissingSteamIdPromptCard(
    hasIdentitySecret: Boolean,
    onLogin: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SteamExpressiveShapeBadge(
                    icon = Icons.Default.VerifiedUser,
                    polygon = MaterialShapes.SoftBurst,
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    size = 42.dp,
                    iconSize = 20.dp
                )
                Text(
                    text = stringResource(R.string.steam_steamid_completion_title),
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
            }
            Text(
                text = stringResource(
                    if (hasIdentitySecret) {
                        R.string.steam_steamid_completion_desc
                    } else {
                        R.string.steam_steamid_completion_code_only_desc
                    }
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(onClick = onLogin, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Login, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.steam_steamid_completion_login_button))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamAccountCredentialCard(
    account: SteamAccount,
    context: Context,
    clipboard: ClipboardManager,
    onEditRemark: () -> Unit
) {
    var revocationCodeVisible by rememberSaveable(account.id) { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SteamExpressiveShapeBadge(
                    icon = Icons.Default.Key,
                    polygon = MaterialShapes.Clover4Leaf,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    size = 42.dp,
                    iconSize = 20.dp
                )
                Text(
                    text = stringResource(R.string.steam_credentials_label),
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
            }
            SteamRemarkInfoRow(
                account = account,
                onEditRemark = onEditRemark
            )
            SteamDetailInfoRow(
                label = stringResource(R.string.steam_account_label),
                value = account.accountName.ifBlank { account.visibleSteamId }.ifBlank { "Steam" },
                context = context,
                clipboard = clipboard
            )
            SteamDetailInfoRow(
                label = stringResource(R.string.steam_device_label),
                value = account.deviceId,
                context = context,
                clipboard = clipboard
            )
            SteamSensitiveInfoRow(
                label = stringResource(R.string.steam_revocation_code_label),
                value = account.revocationCode.orEmpty(),
                visible = revocationCodeVisible,
                onToggleVisibility = { revocationCodeVisible = !revocationCodeVisible },
                context = context
            )
        }
    }

}

@Composable
private fun SteamRemarkInfoRow(
    account: SteamAccount,
    onEditRemark: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.steam_remark_label),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = account.remarkNameOrEmpty().ifBlank { stringResource(R.string.steam_empty_field) },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        IconButton(onClick = onEditRemark) {
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = stringResource(R.string.steam_edit_remark_title)
            )
        }
    }
}

@Composable
private fun SteamSensitiveInfoRow(
    label: String,
    value: String,
    visible: Boolean,
    onToggleVisibility: () -> Unit,
    context: Context,
    @StringRes copiedMessageRes: Int = R.string.steam_revocation_code_copied
) {
    val hasValue = value.isNotBlank()
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = when {
                    !hasValue -> stringResource(R.string.steam_empty_field)
                    visible -> value
                    else -> "•".repeat(8)
                },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (hasValue) {
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = if (visible) stringResource(R.string.hide) else stringResource(R.string.show)
                )
            }
            IconButton(
                onClick = {
                    ClipboardUtils.copyToClipboard(
                        context = context,
                        text = value,
                        label = label,
                        sensitive = true
                    )
                    Toast.makeText(
                        context,
                        context.getString(copiedMessageRes),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = stringResource(R.string.copy)
                )
            }
        }
    }
}

@Composable
private fun SteamDetailInfoRow(
    label: String,
    value: String,
    context: Context,
    clipboard: ClipboardManager,
    copyable: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value.ifBlank { stringResource(R.string.steam_empty_field) },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (copyable && value.isNotBlank()) {
            IconButton(
                onClick = {
                    copySteamText(
                        context = context,
                        clipboard = clipboard,
                        label = label,
                        value = value
                    )
                }
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = stringResource(R.string.copy)
                )
            }
        }
    }
}

@Composable
private fun SteamRemarkEditDialog(
    account: SteamAccount,
    onDismissRequest: () -> Unit,
    canOrganize: Boolean,
    onSave: (String, SteamAccountOrganization?) -> Unit
) {
    var remark by remember(account.id, account.displayName) {
        mutableStateOf(account.remarkNameOrEmpty())
    }

    var group by remember(account.id) { mutableStateOf(account.groupName.orEmpty()) }
    val originalTags = remember(account.tags) { account.tags.joinToString(", ") }
    var tags by remember(account.id) { mutableStateOf(originalTags) }
    val tagValues = remember(tags, originalTags) {
        if (tags == originalTags) account.tags
        else tags.split(',', '，').map { it.trim() }.filter { it.isNotEmpty() }
    }
    val invalidTags = tagValues.size > SteamAccountTags.MAX_TAGS || tagValues.any { it.length > SteamAccountTags.MAX_TAG_LENGTH }
    var note by remember(account.id) { mutableStateOf(account.note) }
    var pinned by remember(account.id) { mutableStateOf(account.pinned) }
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(R.string.steam_edit_remark_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = remark,
                    saveTextState = false,
                    onValueChange = { remark = it },
                    label = { Text(stringResource(R.string.steam_remark_optional_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                if (canOrganize) {
                    OutlinedTextField(
                        value = group,
                        saveTextState = false, onValueChange = { group = it }, singleLine = true,
                        label = { Text(stringResource(R.string.steam_organize_group)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = tags,
                        saveTextState = false, onValueChange = { tags = it }, isError = invalidTags,
                        supportingText = if (invalidTags) {
                            { Text(stringResource(R.string.steam_tag_limits, SteamAccountTags.MAX_TAGS, SteamAccountTags.MAX_TAG_LENGTH)) }
                        } else null,
                        label = { Text(stringResource(R.string.steam_organize_tags)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = note,
                        saveTextState = false, onValueChange = { note = it }, maxLines = 4,
                        label = { Text(stringResource(R.string.steam_organize_note)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.steam_organize_pin), Modifier.weight(1f))
                        MonicaSwitch(checked = pinned, onCheckedChange = { pinned = it })
                    }
                }
                Text(
                    text = account.accountName.ifBlank { account.visibleSteamId }.ifBlank { "Steam" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        },
        confirmButton = {
            TextButton(enabled = !canOrganize || !invalidTags, onClick = {
                val organization = if (canOrganize) {
                    SteamAccountOrganization(group, SteamAccountTags.normalize(tagValues), note, pinned)
                } else null
                onSave(remark, organization)
            }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

private fun SteamAccount.toSteamTotpUiItem(): SecureItem {
    return SecureItem(
        id = id,
        itemType = ItemType.TOTP,
        title = displayName.ifBlank { accountName.ifBlank { visibleSteamId } }.ifBlank { "Steam" },
        itemData = "steam://${sharedSecret}"
    )
}

private fun SteamAccount.toSteamTotpUiData(): TotpData {
    return TotpData(
        secret = "steam://${sharedSecret}",
        issuer = "Steam",
        accountName = accountName.ifBlank { visibleSteamId },
        period = 30,
        digits = 5,
        otpType = OtpType.STEAM,
        link = "https://store.steampowered.com",
        associatedApp = "com.valvesoftware.android.steam.community",
        steamDeviceId = deviceId,
        steamSharedSecretBase64 = sharedSecret,
        steamRevocationCode = revocationCode.orEmpty(),
        steamIdentitySecret = identitySecret.orEmpty(),
        steamTokenGid = tokenGid.orEmpty(),
        steamRawJson = rawSteamGuardJson
    )
}

private fun SteamAccount.remarkNameOrEmpty(): String {
    val remark = displayName.trim()
    val account = accountName.ifBlank { visibleSteamId }.trim()
    return remark.takeIf {
        it.isNotBlank() &&
            it != account &&
            it != steamId
    }.orEmpty()
}

private fun copySteamText(
    context: Context,
    clipboard: ClipboardManager,
    label: String,
    value: String
) {
    if (value.isBlank()) return
    clipboard.setText(AnnotatedString(value))
    Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
}

@Composable
private fun DetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            modifier = Modifier.width(120.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SteamConfirmationsContent(
    account: SteamAccount?,
    accounts: List<SteamAccount>,
    confirmations: List<SteamConfirmation>,
    confirmationsRefreshing: Boolean,
    confirmationRefreshError: String?,
    history: List<SteamSecurityEvent>,
    hasSearchQuery: Boolean,
    pullToSearch: PullToSearchStateHandle,
    selectedIds: Set<String>,
    onSelectAccount: (Long) -> Unit,
    onToggle: (String) -> Unit,
    onSelectVisible: (Set<String>) -> Unit,
    onClearSelection: () -> Unit,
    onRefresh: () -> Unit,
    onRequestResponse: (List<SteamConfirmation>, Boolean) -> Unit
) {
    val dockContentClearance = LocalSteamDockContentClearance.current
    var pendingAction by remember { mutableStateOf<ConfirmationActionRequest?>(null) }
    var showBulkActionDialog by remember { mutableStateOf(false) }
    var showAccountPicker by remember { mutableStateOf(false) }
    var pendingAccountSwitchId by remember { mutableStateOf<Long?>(null) }
    var selectedKindName by rememberSaveable { mutableStateOf("ALL") }
    var detailConfirmation by remember { mutableStateOf<SteamConfirmation?>(null) }
    val selectedKind = SteamConfirmationKind.entries
        .firstOrNull { it.name == selectedKindName }
    val visibleConfirmations = remember(confirmations, selectedKind) {
        if (selectedKind == null) confirmations
        else confirmations.filter { SteamConfirmationKindClassifier.classify(it) == selectedKind }
    }
    val selectedConfirmations = visibleConfirmations.filter { it.id in selectedIds }
    val selectionMode = selectedIds.isNotEmpty()

    LaunchedEffect(showAccountPicker, pendingAccountSwitchId) {
        val accountId = pendingAccountSwitchId
        if (!showAccountPicker && accountId != null) {
            pendingAccountSwitchId = null
            onSelectAccount(accountId)
        }
    }

    if (showAccountPicker) {
        SteamConfirmationAccountPickerSheet(
            accounts = accounts,
            selectedAccountId = account?.id,
            onSelectAccount = { selected ->
                pendingAccountSwitchId = selected.id
                showAccountPicker = false
            },
            onDismissRequest = { showAccountPicker = false }
        )
    }

    detailConfirmation?.let { confirmation ->
        SteamConfirmationDetailSheet(
            account = account,
            confirmation = confirmation,
            onDismissRequest = { detailConfirmation = null },
            onApprove = {
                detailConfirmation = null
                pendingAction = ConfirmationActionRequest(
                    confirmations = listOf(confirmation),
                    accept = true
                )
            },
            onReject = {
                detailConfirmation = null
                pendingAction = ConfirmationActionRequest(
                    confirmations = listOf(confirmation),
                    accept = false
                )
            }
        )
    }

    pendingAction?.let { request ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = {
                Text(
                    stringResource(
                        if (request.accept) {
                            R.string.steam_approve_confirmation_title
                        } else {
                            R.string.steam_reject_confirmation_title
                        }
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.steam_confirmation_count, request.confirmations.size))
                    request.confirmations.take(8).forEach { confirmation ->
                        Text(
                            text = confirmation.headline.ifBlank {
                                confirmation.summary.ifBlank { confirmation.id }
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (request.confirmations.size > 8) {
                        Text(
                            text = stringResource(
                                R.string.steam_more_items,
                                request.confirmations.size - 8
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRequestResponse(request.confirmations, request.accept)
                        pendingAction = null
                    }
                ) {
                    Text(
                        stringResource(
                            if (request.accept) R.string.steam_approve else R.string.steam_reject
                        )
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showBulkActionDialog) {
        AlertDialog(
            onDismissRequest = { showBulkActionDialog = false },
            title = { Text(stringResource(R.string.steam_confirmation_action_title)) },
            text = {
                Text(stringResource(R.string.steam_confirmation_action_message, selectedConfirmations.size))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingAction = ConfirmationActionRequest(
                            confirmations = selectedConfirmations,
                            accept = true
                        )
                        showBulkActionDialog = false
                    }
                ) {
                    Text(stringResource(R.string.steam_approve))
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showBulkActionDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                    TextButton(
                        onClick = {
                            pendingAction = ConfirmationActionRequest(
                                confirmations = selectedConfirmations,
                                accept = false
                            )
                            showBulkActionDialog = false
                        }
                    ) {
                        Text(
                            text = stringResource(R.string.steam_reject),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        SteamExpressivePullToRefresh(
            showIndicator = false,
            refreshing = confirmationsRefreshing,
            onRefresh = onRefresh,
            enabled = account?.canUseConfirmations == true,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, pullToSearch.currentOffset.toInt()) }
                    .then(pullToSearch.gestureModifier),
                contentPadding = PaddingValues(
                    bottom = dockContentClearance + if (selectionMode) 80.dp else 16.dp
                )
            ) {
                item(key = "confirmation_account") {
                    SteamConfirmationAccountCard(
                        account = account,
                        onClick = { showAccountPicker = true },
                        modifier = Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp)
                    )
                }
                if (history.isNotEmpty()) {
                    item(key = "confirmation_history") {
                        SteamConfirmationHistoryCard(
                            events = history.take(3),
                            modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 16.dp)
                        )
                    }
                }
                confirmationRefreshError?.takeIf(String::isNotBlank)?.let { message ->
                    item(key = "confirmation_error") {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, top = 10.dp, end = 16.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = message,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                TextButton(
                                    onClick = onRefresh,
                                    enabled = !confirmationsRefreshing
                                ) {
                                    Text(stringResource(R.string.refresh))
                                }
                            }
                        }
                    }
                }
                if (confirmations.isNotEmpty()) {
                    item(key = "confirmation_filters") {
                        FlowRow(
                            modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MonicaExpressiveFilterChip(
                                selected = selectedKind == null,
                                onClick = {
                                    selectedKindName = "ALL"
                                    onClearSelection()
                                },
                                label = stringResource(R.string.steam_confirmation_filter_all)
                            )
                            SteamConfirmationKind.entries.forEach { kind ->
                                MonicaExpressiveFilterChip(
                                    selected = selectedKind == kind,
                                    onClick = {
                                        selectedKindName = kind.name
                                        onClearSelection()
                                    },
                                    label = steamConfirmationKindLabel(kind)
                                )
                            }
                        }
                    }
                }
                if (account == null || !account.canUseConfirmations || visibleConfirmations.isEmpty()) {
                    item(key = "confirmation_empty") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 240.dp)
                                .padding(horizontal = 16.dp)
                                .pointerInput(account?.id, hasSearchQuery) {
                                    detectVerticalDragGestures(
                                        onVerticalDrag = { _, dragAmount ->
                                            pullToSearch.onVerticalDrag(dragAmount)
                                        },
                                        onDragEnd = pullToSearch.onDragEnd,
                                        onDragCancel = pullToSearch.onDragCancel
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            EmptyState(
                                when {
                                    account == null || !account.canUseConfirmations -> {
                                        steamConfirmationUnavailableText(account)
                                    }
                                    confirmationRefreshError != null -> stringResource(R.string.steam_confirmation_list_unavailable)
                                    hasSearchQuery || confirmations.isNotEmpty() -> stringResource(R.string.no_results)
                                    else -> stringResource(R.string.steam_no_confirmations)
                                }
                            )
                        }
                    }
                } else {
                    items(visibleConfirmations, key = { "confirmation_${it.id}" }) { confirmation ->
                        Box(
                            modifier = Modifier.padding(start = 16.dp, top = 10.dp, end = 16.dp)
                        ) {
                            SwipeActions(
                                onSwipeLeft = {},
                                onSwipeRight = { onToggle(confirmation.id) },
                                isSwiped = confirmation.id in selectedIds,
                                allowSwipeLeft = false,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                ConfirmationRow(
                                    confirmation = confirmation,
                                    selected = confirmation.id in selectedIds,
                                    selectionMode = selectionMode,
                                    onClick = {
                                        if (selectionMode) {
                                            onToggle(confirmation.id)
                                        } else {
                                            detailConfirmation = confirmation
                                        }
                                    },
                                    onLongClick = { onToggle(confirmation.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
        if (selectionMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .steamDockActionClearance()
                    .padding(start = 16.dp, end = 24.dp, bottom = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SelectionActionBar(
                    selectedCount = selectedConfirmations.size,
                    onExit = onClearSelection,
                    onSelectAll = {
                        onSelectVisible(visibleConfirmations.map { it.id }.toSet())
                    },
                    onDelete = null
                )

                Spacer(modifier = Modifier.weight(1f))

                FloatingActionButton(
                    onClick = { showBulkActionDialog = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.steam_confirmation_action_title)
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamConfirmationHistoryCard(
    events: List<SteamSecurityEvent>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.steam_confirmation_recent_history),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            events.forEach { event ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = event.summary,
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (event.severity == SteamSecurityEventSeverity.WARNING) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = formatSteamLoginTime(event.occurredAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamAuthorizedDevicesSection(
    account: SteamAccount,
    devices: List<SteamAuthorizedDevice>,
    onRefresh: () -> Unit,
    onRevokeDevice: (SteamAuthorizedDevice, String, String) -> Unit
) {
    var pendingRevokeDevice by remember { mutableStateOf<SteamAuthorizedDevice?>(null) }
    var revokeUserName by remember(account.id, account.accountName) {
        mutableStateOf(account.accountName)
    }
    var revokePassword by remember { mutableStateOf("") }

    pendingRevokeDevice?.let { device ->
        AlertDialog(
            onDismissRequest = {
                pendingRevokeDevice = null
                revokeUserName = account.accountName
                revokePassword = ""
            },
            title = { Text(stringResource(R.string.steam_authorized_devices_label)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AuthorizedDeviceDetails(device)
                    Text(stringResource(R.string.steam_authorized_device_revoke_password_warning))
                    OutlinedTextField(
                        value = revokeUserName,
                        saveTextState = false,
                        onValueChange = { revokeUserName = it },
                        label = { Text(stringResource(R.string.steam_login_account_label)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = revokePassword,
                        saveTextState = false,
                        onValueChange = { revokePassword = it },
                        label = { Text(stringResource(R.string.steam_login_password_label)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = revokeUserName.isNotBlank() && revokePassword.isNotBlank(),
                    onClick = {
                        onRevokeDevice(device, revokeUserName.trim(), revokePassword)
                        pendingRevokeDevice = null
                        revokeUserName = account.accountName
                        revokePassword = ""
                    }
                ) {
                    Text(
                        text = stringResource(R.string.remove),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        pendingRevokeDevice = null
                        revokeUserName = account.accountName
                        revokePassword = ""
                    }
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.steam_authorized_devices_label),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onRefresh,
                    enabled = !account.accessToken.isNullOrBlank()
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = stringResource(R.string.refresh)
                    )
                }
            }

            if (account.accessToken.isNullOrBlank()) {
                EmptyState(stringResource(R.string.steam_no_authorized_device_session))
            } else if (devices.isEmpty()) {
                EmptyState(stringResource(R.string.steam_no_authorized_devices))
            } else {
                devices.forEach { device ->
                    SteamAuthorizedDeviceRow(
                        device = device,
                        onRequestRevoke = {
                            pendingRevokeDevice = device
                            revokeUserName = account.accountName
                            revokePassword = ""
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamAuthorizedDeviceRow(
    device: SteamAuthorizedDevice,
    onRequestRevoke: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = device.description.ifBlank { stringResource(R.string.steam_unknown_device) },
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = stringResource(
                        if (device.isCurrent) {
                            R.string.steam_current_device
                        } else if (device.loggedIn) {
                            R.string.steam_device_logged_in
                        } else {
                            R.string.steam_device_logged_out
                        }
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (device.isCurrent || device.loggedIn) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
            AuthorizedDeviceDetails(device)
            if (!device.isCurrent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onRequestRevoke) {
                        Text(
                            text = stringResource(R.string.remove),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }

}

@Composable
private fun AuthorizedDeviceDetails(device: SteamAuthorizedDevice) {
    val lastSeen = device.lastSeen
    Text(
        text = steamPlatformLabel(device.platformType),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
    if (lastSeen != null) {
        Text(
            text = listOf(
                lastSeen.location.takeIf { it.isNotBlank() },
                lastSeen.timeSeconds.takeIf { it > 0L }?.let {
                    formatSteamLoginTime(it * 1000L)
                }
            ).filterNotNull().joinToString(" · "),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun steamPlatformLabel(platformType: Int): String {
    return when (platformType) {
        1 -> stringResource(R.string.steam_platform_client)
        2 -> stringResource(R.string.steam_platform_web)
        3 -> stringResource(R.string.steam_platform_mobile)
        else -> stringResource(R.string.steam_platform_unknown)
    }
}

@Composable
private fun steamConfirmationKindLabel(kind: SteamConfirmationKind): String {
    return stringResource(
        when (kind) {
            SteamConfirmationKind.GIFT -> R.string.steam_confirmation_kind_gift
            SteamConfirmationKind.TRADE -> R.string.steam_confirmation_kind_trade
            SteamConfirmationKind.MARKET -> R.string.steam_confirmation_kind_market
            SteamConfirmationKind.SECURITY -> R.string.steam_confirmation_kind_security
            SteamConfirmationKind.FAMILY -> R.string.steam_confirmation_kind_family
            SteamConfirmationKind.OTHER -> R.string.steam_confirmation_kind_other
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteamConfirmationDetailSheet(
    account: SteamAccount?,
    confirmation: SteamConfirmation,
    onDismissRequest: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val kind = remember(confirmation) {
        SteamConfirmationKindClassifier.classify(confirmation)
    }
    val risk = remember(confirmation) {
        SteamConfirmationRiskEvaluator.evaluate(confirmation)
    }
    val riskLabel = stringResource(
        when (risk.level) {
            SteamConfirmationRiskLevel.LOW -> R.string.steam_confirmation_risk_low
            SteamConfirmationRiskLevel.MEDIUM -> R.string.steam_confirmation_risk_medium
            SteamConfirmationRiskLevel.HIGH -> R.string.steam_confirmation_risk_high
        }
    )
    val isTradeConfirmation = kind == SteamConfirmationKind.TRADE
    val partnerSteamId = confirmation.partnerSteamId.takeIf { it.isNotBlank() }
    val partnerProfileService = remember { SteamConfirmationPartnerProfileService() }
    var partnerProfile by remember(confirmation.id, partnerSteamId) {
        mutableStateOf<SteamConfirmationPartnerProfile?>(null)
    }
    var partnerProfileLoading by remember(confirmation.id, partnerSteamId) {
        mutableStateOf(false)
    }
    var partnerProfileLoaded by remember(confirmation.id, partnerSteamId) {
        mutableStateOf(false)
    }

    LaunchedEffect(account?.id, confirmation.id, partnerSteamId, isTradeConfirmation) {
        if (!isTradeConfirmation || account == null || partnerSteamId == null) {
            partnerProfileLoading = false
            partnerProfileLoaded = true
            return@LaunchedEffect
        }
        partnerProfileLoading = true
        partnerProfile = withContext(Dispatchers.IO) {
            runCatching {
                partnerProfileService.fetch(account, partnerSteamId)
            }.getOrNull()
        }
        partnerProfileLoading = false
        partnerProfileLoaded = true
    }

    MonicaModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SteamConfirmationItemImage(confirmation)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.steam_confirmation_details_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = steamConfirmationKindLabel(kind),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when (risk.level) {
                        SteamConfirmationRiskLevel.LOW -> MaterialTheme.colorScheme.secondaryContainer
                        SteamConfirmationRiskLevel.MEDIUM -> MaterialTheme.colorScheme.tertiaryContainer
                        SteamConfirmationRiskLevel.HIGH -> MaterialTheme.colorScheme.errorContainer
                    }
                ) {
                    Text(
                        text = riskLabel,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Text(
                text = confirmation.headline.ifBlank {
                    steamConfirmationKindLabel(kind)
                },
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (isTradeConfirmation) {
                SteamConfirmationPartnerProfileCard(
                    profile = partnerProfile,
                    fallbackName = confirmation.headline,
                    loading = partnerProfileLoading,
                    loaded = partnerProfileLoaded
                )
            }
            if (confirmation.summary.isNotBlank()) {
                Text(
                    text = confirmation.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.steam_confirmation_review_message),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    if (confirmation.type.isNotBlank()) {
                        Text(
                            text = stringResource(
                                R.string.steam_confirmation_original_type,
                                confirmation.type
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (confirmation.creationTime > 0L) {
                        Text(
                            text = formatSteamLoginTime(confirmation.creationTime * 1000L),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) {
                    Text(stringResource(R.string.steam_reject))
                }
                Button(
                    onClick = onApprove,
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp)
                ) {
                    Text(stringResource(R.string.steam_approve))
                }
            }
        }
    }
}

@Composable
private fun SteamConfirmationPartnerProfileCard(
    profile: SteamConfirmationPartnerProfile?,
    fallbackName: String,
    loading: Boolean,
    loaded: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SteamConfirmationPartnerAvatar(profile?.avatarUrl.orEmpty())
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = stringResource(R.string.steam_confirmation_partner_title),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = profile?.personaName ?: fallbackName.ifBlank {
                        stringResource(R.string.steam_confirmation_partner_unknown)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                when {
                    loading -> Text(
                        text = stringResource(R.string.steam_confirmation_partner_loading),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    profile != null -> {
                        val levelText = profile.steamLevel?.let {
                            stringResource(R.string.steam_confirmation_partner_level, it)
                        } ?: stringResource(R.string.steam_confirmation_partner_level_unknown)
                        val registeredText = profile.timeCreated.takeIf { it > 0L }?.let {
                            stringResource(
                                R.string.steam_confirmation_partner_registered,
                                formatSteamRegistrationTime(it * 1000L)
                            )
                        }
                        Text(
                            text = listOfNotNull(levelText, registeredText).joinToString(" · "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    loaded -> Text(
                        text = stringResource(R.string.steam_confirmation_partner_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamConfirmationPartnerAvatar(url: String) {
    val context = LocalContext.current
    var image by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        image = if (url.isBlank()) {
            null
        } else {
            loadSteamConfirmationImage(context, url)
        }
    }
    Surface(
        modifier = Modifier.size(48.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        image?.let {
            Image(
                bitmap = it,
                contentDescription = stringResource(R.string.steam_confirmation_partner_avatar),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } ?: Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.VerifiedUser,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ConfirmationRow(
    confirmation: SteamConfirmation,
    selected: Boolean,
    selectionMode: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val risk = remember(
        confirmation.id,
        confirmation.type,
        confirmation.headline,
        confirmation.summary,
        confirmation.creationTime
    ) {
        SteamConfirmationRiskEvaluator.evaluate(confirmation)
    }
    val riskLabel = stringResource(
        when (risk.level) {
            SteamConfirmationRiskLevel.LOW -> R.string.steam_confirmation_risk_low
            SteamConfirmationRiskLevel.MEDIUM -> R.string.steam_confirmation_risk_medium
            SteamConfirmationRiskLevel.HIGH -> R.string.steam_confirmation_risk_high
        }
    )
    val typeLabel = steamConfirmationKindLabel(
        SteamConfirmationKindClassifier.classify(confirmation)
    )
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SteamConfirmationItemImage(confirmation = confirmation)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = confirmation.headline.ifBlank { confirmation.type },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = confirmation.summary.ifBlank { confirmation.id },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(typeLabel)
                        if (confirmation.creationTime > 0L) {
                            append(" · ")
                            append(formatSteamLoginTime(confirmation.creationTime * 1000L))
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = when (risk.level) {
                    SteamConfirmationRiskLevel.LOW -> MaterialTheme.colorScheme.secondaryContainer
                    SteamConfirmationRiskLevel.MEDIUM -> MaterialTheme.colorScheme.tertiaryContainer
                    SteamConfirmationRiskLevel.HIGH -> MaterialTheme.colorScheme.errorContainer
                }
            ) {
                Text(
                    text = riskLabel,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = when (risk.level) {
                        SteamConfirmationRiskLevel.LOW -> MaterialTheme.colorScheme.onSecondaryContainer
                        SteamConfirmationRiskLevel.MEDIUM -> MaterialTheme.colorScheme.onTertiaryContainer
                        SteamConfirmationRiskLevel.HIGH -> MaterialTheme.colorScheme.onErrorContainer
                    }
                )
            }
            if (selectionMode || selected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = stringResource(R.string.select_all),
                    tint = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }
        }
    }
}

@Composable
private fun SteamConfirmationItemImage(confirmation: SteamConfirmation) {
    val context = LocalContext.current
    var image by remember(confirmation.imageUrl) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(confirmation.imageUrl) {
        image = loadSteamConfirmationImage(context, confirmation.imageUrl)
    }

    Surface(
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        val snapshot = image
        if (snapshot != null) {
            Image(
                bitmap = snapshot,
                contentDescription = stringResource(R.string.steam_confirmation_item_image),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SteamScannedQrActionDialog(
    account: SteamAccount,
    rawQr: String,
    onDismiss: () -> Unit,
    onRespondQr: (String, Boolean) -> Unit
) {
    val unavailableReason = if (account.canApproveLogins) {
        null
    } else {
        steamLoginApprovalUnavailableText(account)
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.steam_qr_login_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(rawQr, maxLines = 4, overflow = TextOverflow.Ellipsis)
                unavailableReason?.let { reason ->
                    Text(
                        text = reason,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        onRespondQr(rawQr, false)
                        onDismiss()
                    },
                    enabled = unavailableReason == null
                ) {
                    Text(stringResource(R.string.steam_reject))
                }
                TextButton(
                    onClick = {
                        onRespondQr(rawQr, true)
                        onDismiss()
                    },
                    enabled = unavailableReason == null
                ) {
                    Text(stringResource(R.string.steam_approve))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun SteamLoginApprovalSection(
    account: SteamAccount,
    pendingLogins: List<SteamPendingLogin>,
    onRefresh: () -> Unit,
    onRespondPending: (SteamPendingLogin, Boolean) -> Unit,
    onRespondQr: (String, Boolean) -> Unit
) {
    var qrText by remember { mutableStateOf("") }
    var pendingAction by remember { mutableStateOf<LoginActionRequest?>(null) }
    var pendingQrAction by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val loginApprovalUnavailableReason = if (account.canApproveLogins) {
        null
    } else {
        steamLoginApprovalUnavailableText(account)
    }

    pendingAction?.let { request ->
        AlertDialog(
            onDismissRequest = { pendingAction = null },
            title = {
                Text(stringResource(R.string.steam_login_request_title))
            },
            text = {
                LoginActionDetails(request.login)
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            onRespondPending(request.login, false)
                            pendingAction = null
                        }
                    ) {
                        Text(stringResource(R.string.steam_reject))
                    }
                    TextButton(
                        onClick = {
                            onRespondPending(request.login, true)
                            pendingAction = null
                        }
                    ) {
                        Text(stringResource(R.string.steam_approve))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingAction = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    pendingQrAction?.let { (rawQr, approve) ->
        AlertDialog(
            onDismissRequest = { pendingQrAction = null },
            title = {
                Text(
                    stringResource(
                        if (approve) {
                            R.string.steam_approve_qr_login_title
                        } else {
                            R.string.steam_reject_qr_login_title
                        }
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(rawQr, maxLines = 4, overflow = TextOverflow.Ellipsis)
                    loginApprovalUnavailableReason?.let { reason ->
                        Text(
                            text = reason,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRespondQr(rawQr, approve)
                        pendingQrAction = null
                    },
                    enabled = loginApprovalUnavailableReason == null
                ) {
                    Text(stringResource(if (approve) R.string.steam_approve else R.string.steam_reject))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingQrAction = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.steam_login_approval_label),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onRefresh, enabled = account.canApproveLogins) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.refresh))
                }
            }

            if (!account.canApproveLogins) {
                EmptyState(
                    steamLoginApprovalUnavailableText(account)
                )
            } else if (pendingLogins.isEmpty()) {
                EmptyState(stringResource(R.string.steam_no_pending_logins))
            } else {
                pendingLogins.forEach { login ->
                    PendingLoginRow(
                        login = login,
                        onOpenDetails = { target ->
                            pendingAction = LoginActionRequest(target)
                        }
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = qrText,
                    saveTextState = false,
                    onValueChange = { qrText = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.steam_qr_link_label)) },
                    leadingIcon = { Icon(Icons.Default.QrCodeScanner, contentDescription = null) },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { pendingQrAction = qrText to true },
                        enabled = account.canApproveLogins && qrText.isNotBlank()
                    ) {
                        Text(stringResource(R.string.steam_approve))
                    }
                    OutlinedButton(
                        onClick = { pendingQrAction = qrText to false },
                        enabled = account.canApproveLogins && qrText.isNotBlank()
                    ) {
                        Text(stringResource(R.string.steam_reject))
                    }
                }
            }
        }
    }
}

@Composable
private fun LoginActionDetails(login: SteamPendingLogin) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DetailLine(
            stringResource(R.string.steam_device_label),
            login.deviceName.ifBlank { stringResource(R.string.steam_unknown_device) }
        )
        DetailLine(stringResource(R.string.steam_location_label), login.location.ifBlank { "-" })
        DetailLine(stringResource(R.string.steam_time_label), formatSteamLoginTime(login.detectedAtMillis))
        DetailLine(stringResource(R.string.steam_ip_label), login.ip.ifBlank { "-" })
        DetailLine(stringResource(R.string.steam_client_label), login.clientId.toString())
    }
}

@Composable
private fun PendingLoginRow(
    login: SteamPendingLogin,
    onOpenDetails: (SteamPendingLogin) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenDetails(login) },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = login.deviceName.ifBlank { stringResource(R.string.steam_login_fallback_title) },
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(login.location.ifBlank { "-" }, formatSteamLoginTime(login.detectedAtMillis))
                        .filter { it.isNotBlank() }
                        .joinToString(" · ")
                        .ifBlank {
                            stringResource(R.string.steam_client_id_fallback, login.clientId)
                        },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = { onOpenDetails(login) }) {
                Text(stringResource(R.string.details))
            }
        }
    }
}

private fun formatSteamLoginTime(timestampMillis: Long): String {
    return SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestampMillis))
}

private fun formatSteamRegistrationTime(timestampMillis: Long): String {
    return java.text.DateFormat.getDateInstance(
        java.text.DateFormat.MEDIUM,
        Locale.getDefault()
    ).format(Date(timestampMillis))
}

@Composable
private fun SteamEmptyAccountContent(
    onAddAccount: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        takagi.ru.monica.steam.foundation.ui.SteamEmptyState(
            icon = Icons.Default.VerifiedUser,
            title = stringResource(R.string.steam_empty_title),
            message = stringResource(R.string.steam_empty_message)
        ) {
            Button(onClick = onAddAccount) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.steam_add_account_button))
            }
        }
    }
}

@Composable
private fun SteamAddMethodDialog(
    onDismissRequest: () -> Unit,
    onSelectMaFile: () -> Unit,
    onSelectKeyOnly: () -> Unit,
    onSelectLogin: () -> Unit,
    onSelectQrLogin: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(R.string.steam_add_account_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onSelectMaFile,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.steam_add_method_mafile))
                }
                OutlinedButton(
                    onClick = onSelectKeyOnly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Key, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.steam_add_method_key_only))
                }
                OutlinedButton(
                    onClick = onSelectLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Login, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.steam_add_method_login))
                }
                OutlinedButton(
                    onClick = onSelectQrLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.steam_add_method_qr_login))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun SteamKeyOnlyImportDialog(
    onDismissRequest: () -> Unit,
    onImport: (String, String, String) -> Unit
) {
    var displayName by remember { mutableStateOf("") }
    var accountName by remember { mutableStateOf("") }
    var sharedSecret by remember { mutableStateOf("") }
    val canImport = accountName.isNotBlank() && sharedSecret.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(R.string.steam_key_only_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.steam_key_only_desc),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = displayName,
                    saveTextState = false,
                    onValueChange = { displayName = it },
                    label = { Text(stringResource(R.string.steam_remark_optional_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = accountName,
                    saveTextState = false,
                    onValueChange = { accountName = it },
                    label = { Text(stringResource(R.string.steam_login_account_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = sharedSecret,
                    saveTextState = false,
                    onValueChange = { sharedSecret = it },
                    label = { Text(stringResource(R.string.steam_key_only_secret_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onImport(displayName.trim(), accountName.trim(), sharedSecret.trim())
                },
                enabled = canImport
            ) {
                Text(stringResource(R.string.steam_key_only_import_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun SteamMaFileImportDialog(
    onDismissRequest: () -> Unit,
    onImportMaFile: (Uri, Uri?, String, String, String) -> Unit,
) {
    var maFileUri by remember { mutableStateOf<Uri?>(null) }
    var manifestUri by remember { mutableStateOf<Uri?>(null) }
    var maFilePassword by remember { mutableStateOf("") }
    var maFileDisplayName by remember { mutableStateOf("") }
    val maFilePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        maFileUri = uri
    }
    val manifestPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        manifestUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(R.string.steam_mafile_title)) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { maFilePicker.launch("*/*") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.steam_mafile_button))
                }
                OutlinedButton(
                    onClick = { manifestPicker.launch("application/json") },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.steam_manifest_button))
                }
                Text(
                    text = maFileUri?.lastPathSegment ?: stringResource(R.string.steam_no_mafile_selected),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                OutlinedTextField(
                    value = maFilePassword,
                    saveTextState = false,
                    onValueChange = { maFilePassword = it },
                    label = { Text(stringResource(R.string.steam_mafile_password_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = maFileDisplayName,
                    saveTextState = false,
                    onValueChange = { maFileDisplayName = it },
                    label = { Text(stringResource(R.string.steam_remark_optional_label)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    maFileUri?.let { uri ->
                        onImportMaFile(uri, manifestUri, maFilePassword, maFileDisplayName, "")
                    }
                },
                enabled = maFileUri != null
            ) {
                Text(stringResource(R.string.steam_import_button))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}

@Composable
private fun SteamMaFileSteamIdCompletionDialog(
    request: SteamMaFileSteamIdRequestUi,
    onDismissRequest: () -> Unit,
    onUseSteamLogin: () -> Unit,
    onImportCodeOnly: () -> Unit,
    onImportMaFile: (Uri, Uri?, String, String, String) -> Unit,
) {
    var steamIdInput by remember { mutableStateOf("") }
    val normalizedInput = steamIdInput.trim()
    val steamIdInvalid = normalizedInput.isNotEmpty() && !normalizedInput.isValidSteamIdOrAccountId()

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = { Text(stringResource(R.string.steam_mafile_steamid_completion_title)) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.steam_mafile_steamid_completion_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.steam_mafile_code_only_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = request.fileName.ifBlank { stringResource(R.string.steam_no_mafile_selected) },
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                OutlinedButton(
                    onClick = onUseSteamLogin,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Login, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.steam_mafile_use_login_button))
                }
                OutlinedTextField(
                    value = steamIdInput,
                    saveTextState = false,
                    onValueChange = { steamIdInput = it.filterNot(Char::isWhitespace) },
                    label = { Text(stringResource(R.string.steam_mafile_steamid_label)) },
                    supportingText = {
                        Text(
                            if (steamIdInvalid) {
                                stringResource(R.string.steam_mafile_invalid_steamid_message)
                            } else {
                                stringResource(R.string.steam_mafile_steamid_supporting)
                            }
                        )
                    },
                    isError = steamIdInvalid,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onImportMaFile(
                        request.maFileUri,
                        request.manifestUri,
                        request.password,
                        request.displayName,
                        normalizedInput
                    )
                },
                enabled = normalizedInput.isNotBlank() && !steamIdInvalid
            ) {
                Text(stringResource(R.string.steam_import_button))
            }
        },
        dismissButton = {
            Row {
                TextButton(onClick = onImportCodeOnly) {
                    Text(stringResource(R.string.steam_mafile_code_only_button))
                }
                TextButton(onClick = onDismissRequest) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}

private fun String.isValidSteamIdOrAccountId(): Boolean {
    if (matches(Regex("""7656119\d{10}"""))) return true
    val accountId = takeIf { it.matches(Regex("""\d{1,10}""")) }
        ?.toLongOrNull()
        ?: return false
    return accountId in 1L..4_294_967_295L
}

@Composable
private fun steamLoginApprovalUnavailableText(account: SteamAccount?): String {
    return when {
        account == null -> stringResource(R.string.steam_no_login_session)
        !account.hasRealSteamId -> stringResource(R.string.steam_no_login_missing_steamid)
        account.sharedSecret.isBlank() -> stringResource(R.string.steam_no_login_missing_shared_secret)
        account.accessToken.isNullOrBlank() && account.refreshToken.isNullOrBlank() ->
            stringResource(R.string.steam_no_login_missing_session_detail)
        else -> stringResource(R.string.steam_no_login_session)
    }
}

@Composable
private fun steamConfirmationUnavailableText(account: SteamAccount?): String {
    return when {
        account == null -> stringResource(R.string.steam_no_confirmation_session)
        !account.hasRealSteamId -> stringResource(R.string.steam_no_confirmation_missing_steamid)
        account.identitySecret.isNullOrBlank() -> stringResource(R.string.steam_no_confirmation_missing_identity_secret)
        account.accessToken.isNullOrBlank() && account.refreshToken.isNullOrBlank() ->
            stringResource(R.string.steam_no_confirmation_missing_session_detail)
        else -> stringResource(R.string.steam_no_confirmation_session)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteamLoginModeSelector(
    sessionOnly: Boolean,
    onSessionOnlyChange: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(R.string.steam_login_mode_label),
            style = MaterialTheme.typography.labelLarge
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            listOf(
                false to R.string.steam_login_mode_migrate,
                true to R.string.steam_login_mode_session_only
            ).forEachIndexed { index, (isSessionOnly, labelRes) ->
                SegmentedButton(
                    selected = sessionOnly == isSessionOnly,
                    onClick = { onSessionOnlyChange(isSessionOnly) },
                    shape = SegmentedButtonDefaults.itemShape(index, 2),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(labelRes), maxLines = 1)
                }
            }
        }
        Text(
            text = stringResource(
                if (sessionOnly) {
                    R.string.steam_login_mode_session_only_description
                } else {
                    R.string.steam_login_mode_migrate_description
                }
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteamQrLoginImportDialog(
    pendingQrChallenge: SteamQrLoginChallengeUi?,
    pendingChallenge: SteamLoginChallengeUi?,
    availableCodeAccounts: List<SteamAccount>,
    loading: Boolean,
    onDismissRequest: () -> Unit,
    onRestart: (Boolean, Boolean) -> Unit,
    onSubmitLoginCode: (String) -> Unit
) {
    val context = LocalContext.current
    val pickerSecurityManager = remember(context) { SecurityManager(context) }
    val passwordDatabase = remember(context) { PasswordDatabase.getDatabase(context) }
    val legacyTotpItems by passwordDatabase.secureItemDao()
        .getActiveItemsByType(ItemType.TOTP)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var challengeCode by remember { mutableStateOf("") }
    var showMonicaCodePicker by remember { mutableStateOf(false) }
    var sessionOnly by rememberSaveable { mutableStateOf(true) }
    var temporary by rememberSaveable { mutableStateOf(false) }
    var started by rememberSaveable { mutableStateOf(false) }
    val waitingForCode = pendingChallenge != null
    val requiresCode = pendingChallenge?.requiresCode == true
    val hasLegacySteamCode = remember(legacyTotpItems, pickerSecurityManager, pendingChallenge?.pendingSessionId) {
        val currentSeconds = System.currentTimeMillis() / 1000L
        legacyTotpItems.any {
            it.toLegacySteamAuthenticatorCodeSource(pickerSecurityManager, currentSeconds) != null
        }
    }
    val canUseMonicaCode = pendingChallenge?.canUseMonicaCode == true &&
        (availableCodeAccounts.any { it.sharedSecret.isNotBlank() } || hasLegacySteamCode)

    LaunchedEffect(
        pendingChallenge?.pendingSessionId,
        pendingChallenge?.confirmationType,
        pendingChallenge?.captchaImageUrl
    ) {
        challengeCode = ""
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                stringResource(
                    if (waitingForCode) {
                        R.string.steam_verification_required
                    } else {
                        R.string.steam_qr_login_import_title
                    }
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (pendingChallenge != null) {
                    if (pendingChallenge.canPoll) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = stringResource(R.string.steam_login_waiting_approval),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = pendingChallenge.message,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pendingChallenge.isCaptcha) {
                        SteamLoginCaptchaContent(
                            imageUrl = pendingChallenge.captchaImageUrl.orEmpty()
                        )
                    }
                    if (requiresCode) {
                        OutlinedTextField(
                            value = challengeCode,
                            saveTextState = false,
                            onValueChange = { challengeCode = it },
                            label = {
                                Text(
                                    stringResource(
                                        if (pendingChallenge.isCaptcha) {
                                            R.string.steam_login_captcha_code_label
                                        } else {
                                            R.string.steam_code_label
                                        }
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        if (canUseMonicaCode) {
                            OutlinedButton(
                                onClick = { showMonicaCodePicker = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Key, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.steam_use_monica_code))
                            }
                        }
                    }
                } else {
                    if (!started && pendingQrChallenge == null) {
                        Text(
                            text = stringResource(R.string.steam_qr_login_import_message),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SteamLoginModeSelector(
                            sessionOnly = sessionOnly,
                            onSessionOnlyChange = { sessionOnly = it; if (!it) temporary = false }
                        )
                        if (sessionOnly) SteamTemporaryLoginOption(
                            checked = temporary, onCheckedChange = { temporary = it }, enabled = !loading
                        )
                    }
                    if (pendingQrChallenge != null) {
                        SteamQrLoginCodeImage(
                            challengeUrl = pendingQrChallenge.challengeUrl,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                        SteamExpressiveLinearProgress(modifier = Modifier.fillMaxWidth())
                        Text(
                            text = stringResource(R.string.steam_qr_login_import_waiting),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else if (loading) {
                        SteamExpressiveLoadingIndicator(size = 36.dp)
                        Text(
                            text = stringResource(R.string.steam_qr_login_import_starting),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = stringResource(
                                if (started) {
                                    R.string.steam_qr_login_import_failed
                                } else {
                                    R.string.steam_qr_login_select_mode_hint
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (waitingForCode && requiresCode) {
                TextButton(
                    onClick = { onSubmitLoginCode(challengeCode) },
                    enabled = challengeCode.isNotBlank()
                ) {
                    Text(stringResource(R.string.steam_submit_code_button))
                }
            } else {
                TextButton(
                    onClick = {
                        started = true
                        onRestart(sessionOnly, sessionOnly && temporary)
                    },
                    enabled = !loading
                ) {
                    Text(
                        stringResource(
                            if (started) {
                                R.string.steam_qr_login_import_refresh
                            } else {
                                R.string.steam_qr_login_generate
                            }
                        )
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    )

    if (showMonicaCodePicker) {
        SteamAuthenticatorCodePickerBottomSheet(
            accounts = availableCodeAccounts,
            legacyTotpItems = legacyTotpItems,
            securityManager = pickerSecurityManager,
            preferredSteamId = pendingChallenge?.steamId,
            onSelectCode = { code ->
                challengeCode = code
                showMonicaCodePicker = false
            },
            onDismissRequest = { showMonicaCodePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteamAuthenticatorCodePickerBottomSheet(
    accounts: List<SteamAccount>,
    legacyTotpItems: List<SecureItem>,
    securityManager: SecurityManager,
    preferredSteamId: String?,
    onSelectCode: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    val currentSeconds = rememberTotpTickerMillis(smooth = false) / 1000L
    val secondsRemaining = SteamTotp.secondsRemaining(currentSeconds)
    var authenticatorQuery by rememberSaveable { mutableStateOf("") }
    val codeAccounts = remember(accounts, preferredSteamId) {
        accounts
            .filter { it.sharedSecret.isNotBlank() }
            .sortedWith(
                compareByDescending<SteamAccount> { it.matchesSteamId(preferredSteamId) }
                    .thenBy { it.sortOrder }
                    .thenBy { it.id }
            )
    }
    val legacyCodeItems = remember(legacyTotpItems, securityManager, currentSeconds) {
        legacyTotpItems
            .mapNotNull { item ->
                item.toLegacySteamAuthenticatorCodeSource(securityManager, currentSeconds)
            }
            .sortedWith(compareBy<LegacySteamAuthenticatorCodeSource> { it.item.sortOrder }.thenBy { it.item.id })
    }
    val filteredAccounts = remember(codeAccounts, authenticatorQuery) {
        val query = authenticatorQuery.trim()
        if (query.isBlank()) {
            codeAccounts
        } else {
            codeAccounts.filter { account ->
                listOf(
                    account.displayName,
                    account.accountName,
                    account.visibleSteamId,
                    account.steamId
                ).any { it.contains(query, ignoreCase = true) }
            }
        }
    }
    val filteredLegacyCodeItems = remember(legacyCodeItems, authenticatorQuery) {
        val query = authenticatorQuery.trim()
        if (query.isBlank()) {
            legacyCodeItems
        } else {
            legacyCodeItems.filter { source ->
                listOf(
                    source.item.title,
                    source.totpData.issuer,
                    source.totpData.accountName
                ).any { it.contains(query, ignoreCase = true) }
            }
        }
    }
    val filteredCount = filteredAccounts.size + filteredLegacyCodeItems.size

    MonicaModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.steam_authenticator_code_picker_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.password_picker_results_count, filteredCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = authenticatorQuery,
                saveTextState = false,
                onValueChange = { authenticatorQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text(stringResource(R.string.search_authenticator)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(18.dp)
            )

            if (filteredCount == 0) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.steam_authenticator_code_picker_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredAccounts, key = { it.id }) { account ->
                        val code = remember(account.sharedSecret, currentSeconds / 30L) {
                            runCatching {
                                SteamTotp.generateAuthCode(account.sharedSecret, currentSeconds)
                            }.getOrDefault("")
                        }
                        SteamAuthenticatorCodePickerRow(
                            account = account,
                            code = code,
                            secondsRemaining = secondsRemaining,
                            highlighted = account.matchesSteamId(preferredSteamId),
                            onClick = {
                                if (code.isNotBlank()) {
                                    onSelectCode(code)
                                }
                            }
                        )
                    }
                    items(filteredLegacyCodeItems, key = { "legacy-${it.item.id}" }) { source ->
                        LegacySteamAuthenticatorCodePickerRow(
                            source = source,
                            secondsRemaining = secondsRemaining,
                            onClick = {
                                if (source.code.isNotBlank()) {
                                    onSelectCode(source.code)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SteamAuthenticatorCodePickerRow(
    account: SteamAccount,
    code: String,
    secondsRemaining: Int,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = code.isNotBlank(), onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (highlighted) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SteamAvatarImage(account = account, size = 38.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = account.displayName.ifBlank { account.accountName }
                        .ifBlank { account.visibleSteamId }
                        .ifBlank { "Steam" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = account.accountName.ifBlank { account.visibleSteamId }
                        .ifBlank { account.steamId },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = code.ifBlank { "-" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.steam_seconds_remaining, secondsRemaining),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LegacySteamAuthenticatorCodePickerRow(
    source: LegacySteamAuthenticatorCodeSource,
    secondsRemaining: Int,
    onClick: () -> Unit
) {
    val title = source.item.title
        .ifBlank { source.totpData.accountName }
        .ifBlank { source.totpData.issuer }
        .ifBlank { stringResource(R.string.otp_type_steam) }
    val subtitle = listOf(
        source.totpData.accountName,
        source.totpData.issuer,
        stringResource(R.string.authenticator)
    )
        .map { it.trim() }
        .filter { it.isNotBlank() && it != title }
        .distinct()
        .joinToString(" / ")
        .ifBlank { stringResource(R.string.otp_type_steam) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = source.code.isNotBlank(), onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(38.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = source.code.ifBlank { "-" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(R.string.steam_seconds_remaining, secondsRemaining),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun SecureItem.toLegacySteamAuthenticatorCodeSource(
    securityManager: SecurityManager,
    currentSeconds: Long
): LegacySteamAuthenticatorCodeSource? {
    val totpData = TotpDataResolver.parseStoredItemData(
        itemData = itemData,
        fallbackIssuer = title,
        fallbackAccountName = title,
        decryptIfNeeded = { raw -> securityManager.decryptData(raw) }
    ) ?: return null

    val normalized = TotpDataResolver.normalizeTotpData(totpData)
    if (normalized.otpType != OtpType.STEAM) return null

    val code = runCatching {
        TotpGenerator.generateOtp(normalized, currentSeconds = currentSeconds)
    }.getOrDefault("").trim()
    if (!code.isSteamGuardFiveCharacterCode()) return null

    return LegacySteamAuthenticatorCodeSource(
        item = this,
        totpData = normalized,
        code = code
    )
}

private fun String.isSteamGuardFiveCharacterCode(): Boolean {
    return length == 5 && any { it.isLetter() }
}

private fun SteamAccount.matchesSteamId(steamIdCandidate: String?): Boolean {
    val candidate = steamIdCandidate?.trim().orEmpty()
    return candidate.isNotBlank() && (steamId == candidate || visibleSteamId == candidate)
}

@Composable
private fun SteamQrLoginCodeImage(
    challengeUrl: String,
    modifier: Modifier = Modifier
) {
    val qrBitmap = remember(challengeUrl) {
        createSteamQrLoginBitmap(challengeUrl)
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = androidx.compose.ui.graphics.Color.White,
        contentColor = androidx.compose.ui.graphics.Color.Black,
        tonalElevation = 0.dp
    ) {
        if (qrBitmap != null) {
            Image(
                bitmap = qrBitmap,
                contentDescription = stringResource(R.string.steam_qr_login_import_image_description),
                modifier = Modifier
                    .size(220.dp)
                    .padding(14.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.steam_qr_login_import_failed),
                    color = androidx.compose.ui.graphics.Color.Black
                )
            }
        }
    }
}

private fun createSteamQrLoginBitmap(content: String, size: Int = 768): ImageBitmap? {
    if (content.isBlank()) return null
    return runCatching {
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        for (y in 0 until size) {
            for (x in 0 until size) {
                bitmap.setPixel(
                    x,
                    y,
                    if (matrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE
                )
            }
        }
        bitmap.asImageBitmap()
    }.getOrNull()
}

@Composable
internal fun SteamLoginImportDialog(
    pendingChallenge: SteamLoginChallengeUi?,
    availableCodeAccounts: List<SteamAccount>,
    loading: Boolean,
    onDismissRequest: () -> Unit,
    onBeginLogin: (String, String, String, Boolean, Boolean) -> Unit,
    onSubmitLoginCode: (String) -> Unit,
    @StringRes titleRes: Int = R.string.steam_login_title,
    @StringRes descriptionRes: Int? = null,
    showRemarkField: Boolean = true,
    allowSessionOnlyMode: Boolean = false
) {
    val context = LocalContext.current
    val pickerSecurityManager = remember(context) { SecurityManager(context) }
    val passwordDatabase = remember(context) { PasswordDatabase.getDatabase(context) }
    val legacyTotpItems by passwordDatabase.secureItemDao()
        .getActiveItemsByType(ItemType.TOTP)
        .collectAsStateWithLifecycle(initialValue = emptyList())
    var loginName by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginDisplayName by remember { mutableStateOf("") }
    var challengeCode by remember { mutableStateOf("") }
    var showMonicaCodePicker by remember { mutableStateOf(false) }
    var sessionOnly by rememberSaveable { mutableStateOf(allowSessionOnlyMode) }
    var temporary by rememberSaveable { mutableStateOf(false) }
    val waitingForCode = pendingChallenge != null
    val requiresCode = pendingChallenge?.requiresCode == true
    val hasLegacySteamCode = remember(legacyTotpItems, pickerSecurityManager, pendingChallenge?.pendingSessionId) {
        val currentSeconds = System.currentTimeMillis() / 1000L
        legacyTotpItems.any {
            it.toLegacySteamAuthenticatorCodeSource(pickerSecurityManager, currentSeconds) != null
        }
    }
    val canUseMonicaCode = pendingChallenge?.canUseMonicaCode == true &&
        (availableCodeAccounts.any { it.sharedSecret.isNotBlank() } || hasLegacySteamCode)

    LaunchedEffect(
        pendingChallenge?.pendingSessionId,
        pendingChallenge?.confirmationType,
        pendingChallenge?.captchaImageUrl
    ) {
        challengeCode = ""
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                stringResource(
                    if (waitingForCode) {
                        R.string.steam_verification_required
                    } else {
                        titleRes
                    }
                )
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pendingChallenge == null) {
                    if (allowSessionOnlyMode) {
                        SteamLoginModeSelector(
                            sessionOnly = sessionOnly,
                            onSessionOnlyChange = { sessionOnly = it; if (!it) temporary = false }
                        )
                    }
                    descriptionRes?.let { resId ->
                        Text(
                            text = stringResource(resId),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedTextField(
                        value = loginName,
                        saveTextState = false,
                        onValueChange = { loginName = it },
                        label = { Text(stringResource(R.string.steam_login_account_label)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = loginPassword,
                        saveTextState = false,
                        onValueChange = { loginPassword = it },
                        label = { Text(stringResource(R.string.steam_login_password_label)) },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    if (showRemarkField) {
                        OutlinedTextField(
                            value = loginDisplayName,
                            saveTextState = false,
                            onValueChange = { loginDisplayName = it },
                            label = { Text(stringResource(R.string.steam_remark_optional_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                    if (allowSessionOnlyMode && sessionOnly) SteamTemporaryLoginOption(
                        checked = temporary, onCheckedChange = { temporary = it }, enabled = !loading
                    )
                } else {
                    if (pendingChallenge.canPoll) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(20.dp),
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = stringResource(R.string.steam_login_waiting_approval),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = pendingChallenge.message,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pendingChallenge.isCaptcha) {
                        SteamLoginCaptchaContent(
                            imageUrl = pendingChallenge.captchaImageUrl.orEmpty()
                        )
                    }
                    if (requiresCode) {
                        OutlinedTextField(
                            value = challengeCode,
                            saveTextState = false,
                            onValueChange = { challengeCode = it },
                            label = {
                                Text(
                                    stringResource(
                                        if (pendingChallenge.isCaptcha) {
                                            R.string.steam_login_captcha_code_label
                                        } else {
                                            R.string.steam_code_label
                                        }
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        if (canUseMonicaCode) {
                            OutlinedButton(
                                onClick = { showMonicaCodePicker = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.Key, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.steam_use_monica_code))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (!waitingForCode || requiresCode) {
                TextButton(
                    onClick = {
                        if (waitingForCode) {
                            onSubmitLoginCode(challengeCode)
                        } else {
                            onBeginLogin(loginName, loginPassword, loginDisplayName, sessionOnly,
                                allowSessionOnlyMode && sessionOnly && temporary)
                        }
                    },
                    enabled = if (waitingForCode) {
                        !loading && challengeCode.isNotBlank()
                    } else {
                        !loading && loginName.isNotBlank() && loginPassword.isNotBlank()
                    }
                ) {
                    if (loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            stringResource(
                                if (waitingForCode) {
                                    R.string.steam_submit_code_button
                                } else if (temporary && sessionOnly && allowSessionOnlyMode) {
                                    R.string.steam_temporary_login
                                } else if (sessionOnly && allowSessionOnlyMode) {
                                    R.string.steam_login_session_only_button
                                } else {
                                    R.string.steam_login_button
                                }
                            )
                        )
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text(stringResource(R.string.cancel))
            }
        }
    )

    if (showMonicaCodePicker) {
        SteamAuthenticatorCodePickerBottomSheet(
            accounts = availableCodeAccounts,
            legacyTotpItems = legacyTotpItems,
            securityManager = pickerSecurityManager,
            preferredSteamId = pendingChallenge?.steamId,
            onSelectCode = { code ->
                challengeCode = code
                showMonicaCodePicker = false
            },
            onDismissRequest = { showMonicaCodePicker = false }
        )
    }

}

private fun badgeCountText(count: Int): String {
    return if (count > 99) {
        "99+"
    } else {
        count.toString()
    }
}

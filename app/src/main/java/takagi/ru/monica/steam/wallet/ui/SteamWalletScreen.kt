package takagi.ru.monica.steam.wallet.ui

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassTopAppBar as TopAppBar
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCard
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Redeem
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import java.util.Locale
import takagi.ru.monica.R
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.data.SteamAccountSourceRepository
import takagi.ru.monica.steam.data.hasAuthenticatedSession
import takagi.ru.monica.steam.foundation.ui.SteamAccountSwitcherSheet
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveActionRow
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveContainedLoadingIndicator
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveLoadingIndicator
import takagi.ru.monica.steam.foundation.ui.SteamExpressivePullToRefresh
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveShapeBadge
import takagi.ru.monica.steam.foundation.ui.SteamRefreshActionIcon
import takagi.ru.monica.steam.foundation.ui.steamExpressiveSegmentedShape
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.store.wallet.domain.SteamStoreWalletLinks
import takagi.ru.monica.steam.wallet.data.SteamWalletService
import takagi.ru.monica.steam.wallet.domain.SteamWalletLoadResult
import takagi.ru.monica.steam.wallet.domain.SteamWalletSnapshot
import takagi.ru.monica.steam.wallet.domain.SteamWalletTransaction
import takagi.ru.monica.steam.wallet.domain.SteamWalletTransactionKind
import takagi.ru.monica.steam.web.ui.SteamWebBrowserScreen

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
    ExperimentalLayoutApi::class
)
@Composable
internal fun SteamWalletScreen(
    onNavigateBack: () -> Unit,
    onAddSteamAccount: () -> Unit = {},
    onPlatformViewVisibilityChanged: (Boolean) -> Unit = {},
    showNavigationBack: Boolean = true,
    modifier: Modifier = Modifier,
    service: SteamWalletService = remember { SteamWalletService() }
) {
    val context = LocalContext.current
    val accountSource = remember(context) {
        SteamAccountSourceRepository.get(context.applicationContext)
    }
    val accountState by accountSource.state.collectAsState()
    val sessionAccounts = remember(accountState.accounts) {
        accountState.accounts.filter { it.hasAuthenticatedSession }
    }
    val selectedAccount = remember(accountState.accounts, accountState.selectedAccountId, sessionAccounts) {
        sessionAccounts.firstOrNull { it.id == accountState.selectedAccountId }
            ?: sessionAccounts.firstOrNull()
    }
    val dockClearance = LocalSteamDockContentClearance.current
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val fontScale = LocalDensity.current.fontScale
    val useWideHeader = screenWidthDp >= 600 && fontScale < 1.3f

    var showAccountSheet by rememberSaveable { mutableStateOf(false) }
    var webUrl by rememberSaveable { mutableStateOf<String?>(null) }
    var webTitle by rememberSaveable { mutableStateOf("") }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var loading by remember(selectedAccount?.id, selectedAccount?.steamId) { mutableStateOf(selectedAccount != null) }
    var result by remember(selectedAccount?.id, selectedAccount?.steamId) {
        mutableStateOf<SteamWalletLoadResult?>(null)
    }

    LaunchedEffect(
        selectedAccount?.id,
        selectedAccount?.steamId,
        selectedAccount?.steamLoginSecure,
        selectedAccount?.accessToken,
        refreshNonce
    ) {
        val account = selectedAccount
        if (account == null) {
            loading = false
            result = SteamWalletLoadResult.SessionRequired
            return@LaunchedEffect
        }
        loading = true
        result = service.fetchWallet(account)
        loading = false
    }

    if (showAccountSheet) {
        SteamAccountSwitcherSheet(
            accounts = sessionAccounts,
            selectedAccountId = selectedAccount?.id,
            storageSource = accountState.storageSource,
            mdbxDatabases = accountState.mdbxDatabases,
            loading = accountState.loading,
            errorMessage = accountState.errorMessage,
            onSelectStorageSource = accountSource::selectStorageSource,
            onSelectAccount = { accountId ->
                accountSource.selectAccount(accountId)
                showAccountSheet = false
            },
            onAddAccount = {
                showAccountSheet = false
                onAddSteamAccount()
            },
            onRefresh = accountSource::refreshCurrentSource,
            onDismiss = { showAccountSheet = false }
        )
    }

    val openWeb = { url: String, title: String ->
        webTitle = title
        webUrl = url
    }

    webUrl?.let { targetUrl ->
        SteamWebBrowserScreen(
            url = targetUrl,
            title = webTitle.ifBlank { stringResource(R.string.steam_wallet_title) },
            steamLoginSecure = selectedAccount?.steamLoginSecure
                ?: selectedAccount?.accessToken?.let { token -> "${selectedAccount.steamId}||$token" },
            expectedSteamId = selectedAccount?.steamId,
            temporarySession = selectedAccount?.isTemporary == true,
            requireAuthenticatedSession = true,
            onPlatformViewVisibilityChanged = onPlatformViewVisibilityChanged,
            onClose = {
                webUrl = null
                refreshNonce++
            },
            modifier = modifier.fillMaxSize()
        )
        return
    }

    val walletTitle = stringResource(R.string.steam_wallet_title)
    val addFundsLabel = stringResource(R.string.steam_wallet_add_funds)
    val redeemCardLabel = stringResource(R.string.steam_wallet_redeem_card)
    val officialHistoryLabel = stringResource(R.string.steam_wallet_official_history)
    val openWalletLabel = stringResource(R.string.steam_wallet_open_official)
    val scheme = MaterialTheme.colorScheme

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = walletTitle,
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    if (showNavigationBack) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.back)
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showAccountSheet = true },
                        enabled = accountState.accounts.isNotEmpty() || accountState.mdbxDatabases.isNotEmpty()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwitchAccount,
                            contentDescription = stringResource(R.string.steam_switch_account)
                        )
                    }
                    IconButton(
                        onClick = { refreshNonce++ },
                        enabled = !loading && selectedAccount != null
                    ) {
                        SteamRefreshActionIcon(
                            refreshing = loading,
                            icon = Icons.Rounded.Refresh,
                            label = stringResource(R.string.refresh)
                        )
                    }
                }
            )
        }
    ) { padding ->
        val horizontalPadding = if (screenWidthDp >= 600) 24.dp else 16.dp
        val maxContentWidth = 840.dp
        SteamExpressivePullToRefresh(
            refreshing = loading,
            onRefresh = { refreshNonce++ },
            enabled = selectedAccount != null,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = 8.dp,
                    bottom = dockClearance + 28.dp
                ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                val currentResult = result
                val showWalletHeader = selectedAccount != null &&
                    currentResult != SteamWalletLoadResult.SessionRequired &&
                    currentResult !is SteamWalletLoadResult.Failed

                if (showWalletHeader) {
                    val snapshot = (currentResult as? SteamWalletLoadResult.Success)?.snapshot
                        ?.takeIf { it.accountId == selectedAccount?.id && it.steamId == selectedAccount?.steamId }

                    val quickActions = listOf(
                        WalletQuickActionItem(
                            icon = Icons.Rounded.AddCard,
                            label = addFundsLabel,
                            onClick = { openWeb(SteamStoreWalletLinks.WALLET_BALANCE_URL, addFundsLabel) }
                        ),
                        WalletQuickActionItem(
                            icon = Icons.Rounded.Redeem,
                            label = redeemCardLabel,
                            onClick = { openWeb(SteamStoreWalletLinks.REDEEM_GIFT_CARD_URL, redeemCardLabel) }
                        ),
                        WalletQuickActionItem(
                            icon = Icons.Rounded.History,
                            label = openWalletLabel,
                            onClick = { openWeb(SteamStoreWalletLinks.WALLET_BALANCE_URL, walletTitle) }
                        )
                    )

                    if (useWideHeader) {
                        item(key = "wallet_wide_top") {
                            Row(
                                modifier = Modifier
                                    .widthIn(max = maxContentWidth)
                                    .fillMaxWidth()
                                    .padding(bottom = 18.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                SteamWalletHeroCard(
                                    account = selectedAccount,
                                    snapshot = snapshot,
                                    loading = loading,
                                    modifier = Modifier
                                        .weight(1.15f)
                                        .heightIn(min = 166.dp)
                                )
                                SteamWalletQuickActionsList(
                                    items = quickActions,
                                    modifier = Modifier.weight(0.85f)
                                )
                            }
                        }
                    } else {
                        item(key = "wallet_hero") {
                            SteamWalletHeroCard(
                                account = selectedAccount,
                                snapshot = snapshot,
                                loading = loading,
                                modifier = Modifier
                                    .widthIn(max = maxContentWidth)
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp)
                            )
                        }

                        item(key = "wallet_actions") {
                            Box(
                                modifier = Modifier
                                    .widthIn(max = maxContentWidth)
                                    .fillMaxWidth()
                                    .padding(bottom = 18.dp)
                            ) {
                                if (fontScale >= 1.3f) {
                                    SteamWalletQuickActionsList(items = quickActions)
                                } else {
                                    SteamWalletQuickActionsGrid(items = quickActions)
                                }
                            }
                        }
                    }
                }

                when (currentResult) {
                    null -> {
                        if (loading) {
                            item(key = "wallet_loading") {
                                Box(
                                    modifier = Modifier
                                        .widthIn(max = maxContentWidth)
                                        .fillMaxWidth()
                                        .padding(vertical = 40.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    SteamExpressiveContainedLoadingIndicator(size = 48.dp)
                                }
                            }
                        }
                    }

                    SteamWalletLoadResult.SessionRequired -> {
                        item(key = "wallet_session_required") {
                            SteamWalletStatusCard(
                                icon = Icons.Rounded.AccountBalanceWallet,
                                polygon = MaterialShapes.Cookie9Sided,
                                message = stringResource(R.string.steam_wallet_session_required),
                                primaryLabel = stringResource(R.string.steam_add_account_button),
                                primaryIcon = Icons.Rounded.Add,
                                onPrimary = onAddSteamAccount,
                                secondaryLabel = openWalletLabel,
                                secondaryIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                                onSecondary = {
                                    openWeb(SteamStoreWalletLinks.WALLET_BALANCE_URL, walletTitle)
                                },
                                modifier = Modifier
                                    .widthIn(max = 560.dp)
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                            )
                        }
                    }

                    is SteamWalletLoadResult.Failed -> {
                        item(key = "wallet_failed") {
                            SteamWalletStatusCard(
                                icon = Icons.Rounded.CloudOff,
                                polygon = MaterialShapes.SoftBurst,
                                message = stringResource(R.string.steam_wallet_load_failed),
                                primaryLabel = stringResource(R.string.steam_store_retry),
                                primaryIcon = Icons.Rounded.Refresh,
                                onPrimary = { refreshNonce++ },
                                secondaryLabel = openWalletLabel,
                                secondaryIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                                onSecondary = {
                                    openWeb(SteamStoreWalletLinks.WALLET_BALANCE_URL, walletTitle)
                                },
                                isError = true,
                                modifier = Modifier
                                    .widthIn(max = maxContentWidth)
                                    .fillMaxWidth()
                            )
                        }
                    }

                    is SteamWalletLoadResult.Success -> {
                        item(key = "wallet_history_header") {
                            FlowRow(
                                modifier = Modifier
                                    .widthIn(max = maxContentWidth)
                                    .fillMaxWidth()
                                    .padding(start = 6.dp, end = 2.dp, bottom = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                itemVerticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.steam_wallet_recent_activity),
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = scheme.primary,
                                    modifier = Modifier.padding(end = 12.dp)
                                )
                                TextButton(
                                    onClick = {
                                        openWeb(SteamWalletService.OFFICIAL_HISTORY_URL, officialHistoryLabel)
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = officialHistoryLabel,
                                        style = MaterialTheme.typography.labelMediumEmphasized
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }

                        val transactions = currentResult.snapshot.transactions
                        if (transactions == null) {
                            item(key = "wallet_history_unavailable") {
                                SteamWalletStatusCard(
                                    icon = Icons.Rounded.History,
                                    polygon = MaterialShapes.Clover4Leaf,
                                    message = stringResource(R.string.steam_wallet_history_unavailable),
                                    primaryLabel = officialHistoryLabel,
                                    primaryIcon = Icons.AutoMirrored.Rounded.OpenInNew,
                                    onPrimary = {
                                        openWeb(SteamWalletService.OFFICIAL_HISTORY_URL, officialHistoryLabel)
                                    },
                                    modifier = Modifier
                                        .widthIn(max = maxContentWidth)
                                        .fillMaxWidth()
                                )
                            }
                        } else if (transactions.isEmpty()) {
                            item(key = "wallet_history_empty") {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = scheme.surfaceContainerLow,
                                    modifier = Modifier
                                        .widthIn(max = maxContentWidth)
                                        .fillMaxWidth()
                                ) {
                                    Text(
                                        text = stringResource(R.string.steam_wallet_no_transactions),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = scheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 24.dp, vertical = 28.dp)
                                    )
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = transactions,
                                key = { index, tx -> "${index}_${tx.dateText}_${tx.title}_${tx.totalText}" }
                            ) { index, tx ->
                                val shape = steamExpressiveSegmentedShape(
                                    index = index,
                                    count = transactions.size
                                )
                                SteamWalletTransactionRow(
                                    transaction = tx,
                                    shape = shape,
                                    modifier = Modifier
                                        .widthIn(max = maxContentWidth)
                                        .fillMaxWidth()
                                        .padding(
                                            bottom = if (index < transactions.lastIndex) 2.dp else 0.dp
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamWalletHeroCard(
    account: SteamAccount?,
    snapshot: SteamWalletSnapshot?,
    loading: Boolean,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val fontScale = LocalDensity.current.fontScale
    val screenWidthDp = LocalConfiguration.current.screenWidthDp

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = scheme.primaryContainer,
        contentColor = scheme.onPrimaryContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.steam_wallet_balance),
                    style = MaterialTheme.typography.labelLargeEmphasized,
                    color = scheme.onPrimaryContainer.copy(alpha = 0.82f),
                    modifier = Modifier.padding(end = 10.dp)
                )
                account?.let {
                    Text(
                        text = it.displayName.ifBlank { it.accountName },
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            when {
                loading && snapshot == null -> {
                    Box(modifier = Modifier.padding(vertical = 8.dp)) {
                        SteamExpressiveLoadingIndicator(
                            size = 28.dp,
                            color = scheme.onPrimaryContainer
                        )
                    }
                }

                !snapshot?.balanceText.isNullOrBlank() -> {
                    val balance = snapshot!!.balanceText!!
                    val balanceStyle = if (fontScale >= 1.2f || screenWidthDp < 400 || balance.length > 10) {
                        MaterialTheme.typography.displaySmallEmphasized
                    } else {
                        MaterialTheme.typography.displayMediumEmphasized
                    }
                    Text(
                        text = balance,
                        style = balanceStyle,
                        color = scheme.onPrimaryContainer
                    )
                }

                else -> {
                    Text(
                        text = stringResource(R.string.steam_wallet_balance_unavailable),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.88f)
                    )
                }
            }

            snapshot?.pendingBalanceText?.takeIf(String::isNotBlank)?.let { pending ->
                Text(
                    text = stringResource(R.string.steam_wallet_pending, pending),
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onPrimaryContainer.copy(alpha = 0.82f)
                )
            }

            val activeLocale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
            val regionDisplay = remember(snapshot?.countryCode, snapshot?.currencyCode, activeLocale) {
                formatWalletRegion(
                    countryCode = snapshot?.countryCode.orEmpty(),
                    currencyCode = snapshot?.currencyCode.orEmpty(),
                    displayLocale = activeLocale
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Public,
                    contentDescription = null,
                    tint = scheme.onPrimaryContainer.copy(alpha = 0.76f),
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = regionDisplay.ifBlank { stringResource(R.string.steam_wallet_region_unknown) },
                    style = MaterialTheme.typography.labelMedium,
                    color = scheme.onPrimaryContainer.copy(alpha = 0.82f)
                )
            }
        }
    }
}

private data class WalletQuickActionItem(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamWalletQuickActionsGrid(
    items: List<WalletQuickActionItem>,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items.forEach { action ->
            Surface(
                onClick = action.onClick,
                shape = RoundedCornerShape(22.dp),
                color = scheme.surfaceContainerLow,
                contentColor = scheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.labelMediumEmphasized,
                        color = scheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamWalletQuickActionsList(
    items: List<WalletQuickActionItem>,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items.forEachIndexed { index, action ->
            Surface(
                onClick = action.onClick,
                shape = steamExpressiveSegmentedShape(index = index, count = items.size),
                color = scheme.surfaceContainerLow,
                contentColor = scheme.onSurface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .padding(horizontal = 16.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = action.icon,
                        contentDescription = null,
                        tint = scheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = scheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamWalletTransactionRow(
    transaction: SteamWalletTransaction,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val icon = when (transaction.kind) {
        SteamWalletTransactionKind.CREDIT -> Icons.Rounded.AddCard
        SteamWalletTransactionKind.STORE_PURCHASE -> Icons.Rounded.ShoppingBag
        SteamWalletTransactionKind.GIFT_PURCHASE -> Icons.Rounded.CardGiftcard
        SteamWalletTransactionKind.MARKET -> Icons.Rounded.Storefront
        SteamWalletTransactionKind.REFUND -> Icons.Rounded.Replay
        SteamWalletTransactionKind.OTHER -> Icons.Rounded.ReceiptLong
    }
    val kindLabel = stringResource(
        when (transaction.kind) {
            SteamWalletTransactionKind.CREDIT -> R.string.steam_wallet_kind_credit
            SteamWalletTransactionKind.STORE_PURCHASE -> R.string.steam_wallet_kind_store
            SteamWalletTransactionKind.GIFT_PURCHASE -> R.string.steam_wallet_kind_gift
            SteamWalletTransactionKind.MARKET -> R.string.steam_wallet_kind_market
            SteamWalletTransactionKind.REFUND -> R.string.steam_wallet_kind_refund
            SteamWalletTransactionKind.OTHER -> R.string.steam_wallet_kind_other
        }
    )
    val amountDisplay = transaction.walletChangeText.ifBlank { transaction.totalText }
    val isPositive = amountDisplay.trim().startsWith("+") ||
        transaction.kind == SteamWalletTransactionKind.CREDIT ||
        transaction.kind == SteamWalletTransactionKind.REFUND

    val fontScale = LocalDensity.current.fontScale
    val compactAmountRow = fontScale >= 1.3f

    Surface(
        shape = shape,
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        if (compactAmountRow) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isPositive) scheme.secondaryContainer else scheme.surfaceContainerHigh
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isPositive) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = transaction.title,
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = scheme.onSurface
                        )
                        val subtitle = listOf(
                            transaction.dateText,
                            kindLabel,
                            if (transaction.isRefunded) stringResource(R.string.steam_wallet_refunded) else ""
                        ).filter(String::isNotBlank).joinToString(" · ")
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (amountDisplay.isNotBlank() || transaction.balanceAfterText.isNotBlank()) {
                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 48.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        if (amountDisplay.isNotBlank()) {
                            Text(
                                text = amountDisplay,
                                style = MaterialTheme.typography.titleMediumEmphasized,
                                color = if (isPositive) scheme.primary else scheme.onSurface
                            )
                        }
                        if (transaction.balanceAfterText.isNotBlank()) {
                            Text(
                                text = stringResource(R.string.steam_wallet_balance_after, transaction.balanceAfterText),
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(
                            if (isPositive) scheme.secondaryContainer else scheme.surfaceContainerHigh
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isPositive) scheme.onSecondaryContainer else scheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = transaction.title,
                        style = MaterialTheme.typography.titleSmallEmphasized,
                        color = scheme.onSurface
                    )
                    val subtitle = listOf(
                        transaction.dateText,
                        kindLabel,
                        if (transaction.isRefunded) stringResource(R.string.steam_wallet_refunded) else ""
                    ).filter(String::isNotBlank).joinToString(" · ")
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = scheme.onSurfaceVariant
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (amountDisplay.isNotBlank()) {
                        Text(
                            text = amountDisplay,
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            color = if (isPositive) scheme.primary else scheme.onSurface,
                            maxLines = 1
                        )
                    }
                    if (transaction.balanceAfterText.isNotBlank()) {
                        Text(
                            text = stringResource(R.string.steam_wallet_balance_after, transaction.balanceAfterText),
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamWalletStatusCard(
    icon: ImageVector,
    polygon: RoundedPolygon,
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    modifier: Modifier = Modifier,
    primaryIcon: ImageVector? = null,
    secondaryLabel: String? = null,
    secondaryIcon: ImageVector? = null,
    onSecondary: (() -> Unit)? = null,
    isError: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = if (isError) scheme.errorContainer else scheme.surfaceContainerLow
    val contentColor = if (isError) scheme.onErrorContainer else scheme.onSurface
    val bodyColor = if (isError) scheme.onErrorContainer.copy(alpha = 0.9f) else scheme.onSurfaceVariant
    val badgeBg = if (isError) scheme.error else scheme.primaryContainer
    val badgeFg = if (isError) scheme.onError else scheme.onPrimaryContainer

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SteamExpressiveShapeBadge(
                    icon = icon,
                    polygon = polygon,
                    containerColor = badgeBg,
                    contentColor = badgeFg,
                    size = 44.dp,
                    iconSize = 21.dp
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = bodyColor,
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 2.dp)
                )
            }
            SteamExpressiveActionRow {
                Button(
                    onClick = onPrimary,
                    shape = CircleShape,
                    colors = if (isError) {
                        ButtonDefaults.buttonColors(
                            containerColor = scheme.error,
                            contentColor = scheme.onError
                        )
                    } else {
                        ButtonDefaults.buttonColors()
                    },
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.heightIn(min = 42.dp)
                ) {
                    if (primaryIcon != null) {
                        Icon(
                            imageVector = primaryIcon,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        maxLines = 1
                    )
                }
                if (secondaryLabel != null && onSecondary != null) {
                    OutlinedButton(
                        onClick = onSecondary,
                        shape = CircleShape,
                        border = BorderStroke(
                            1.dp,
                            if (isError) scheme.onErrorContainer.copy(alpha = 0.4f) else scheme.outline
                        ),
                        colors = if (isError) {
                            ButtonDefaults.outlinedButtonColors(contentColor = scheme.onErrorContainer)
                        } else {
                            ButtonDefaults.outlinedButtonColors()
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier.heightIn(min = 42.dp)
                    ) {
                        if (secondaryIcon != null) {
                            Icon(
                                imageVector = secondaryIcon,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(
                            text = secondaryLabel,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

private fun formatWalletRegion(
    countryCode: String,
    currencyCode: String,
    displayLocale: Locale = Locale.getDefault()
): String {
    val cc = countryCode.trim().uppercase(Locale.US)
    val countryName = if (cc.length == 2) {
        Locale("", cc).getDisplayCountry(displayLocale).trim().ifBlank { cc }
    } else ""
    return listOf(countryName, currencyCode.trim().uppercase(Locale.US))
        .filter(String::isNotBlank)
        .joinToString(" · ")
}

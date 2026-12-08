package takagi.ru.monica.steam.wallet.ui

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassTopAppBar as TopAppBar
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AddCard
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.util.Locale
import takagi.ru.monica.R
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.data.SteamAccountSourceRepository
import takagi.ru.monica.steam.data.hasAuthenticatedSession
import takagi.ru.monica.steam.foundation.ui.SteamAccountSwitcherSheet
import takagi.ru.monica.steam.foundation.ui.SteamExpressivePullToRefresh
import takagi.ru.monica.steam.foundation.ui.SteamRefreshActionIcon
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.store.wallet.domain.SteamStoreWalletLinks
import takagi.ru.monica.steam.wallet.data.SteamWalletService
import takagi.ru.monica.steam.wallet.domain.SteamWalletLoadResult
import takagi.ru.monica.steam.wallet.domain.SteamWalletSnapshot
import takagi.ru.monica.steam.wallet.domain.SteamWalletTransaction
import takagi.ru.monica.steam.wallet.domain.SteamWalletTransactionKind
import takagi.ru.monica.steam.web.ui.SteamWebBrowserScreen

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(walletTitle, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    if (showNavigationBack) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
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
                            imageVector = Icons.Default.SwitchAccount,
                            contentDescription = stringResource(R.string.steam_switch_account)
                        )
                    }
                    IconButton(
                        onClick = { refreshNonce++ },
                        enabled = !loading && selectedAccount != null
                    ) {
                        SteamRefreshActionIcon(
                            refreshing = loading,
                            icon = Icons.Default.Refresh,
                            label = stringResource(R.string.refresh)
                        )
                    }
                }
            )
        }
    ) { padding ->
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
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = dockClearance + 28.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val snapshot = (result as? SteamWalletLoadResult.Success)?.snapshot
                    ?.takeIf { it.accountId == selectedAccount?.id && it.steamId == selectedAccount?.steamId }

                item(key = "wallet_hero") {
                    SteamWalletHeroCard(
                        account = selectedAccount,
                        snapshot = snapshot,
                        loading = loading
                    )
                }

                item(key = "wallet_actions") {
                    SteamWalletQuickActionsRow(
                        enabled = selectedAccount != null,
                        onAddFunds = { openWeb(SteamStoreWalletLinks.WALLET_BALANCE_URL, addFundsLabel) },
                        onRedeemCode = { openWeb(SteamStoreWalletLinks.REDEEM_GIFT_CARD_URL, redeemCardLabel) },
                        onOfficialHistory = { openWeb(SteamWalletService.OFFICIAL_HISTORY_URL, officialHistoryLabel) }
                    )
                }

                when (val current = result) {
                    null -> {
                        if (loading) {
                            item(key = "wallet_loading") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 36.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator()
                                }
                            }
                        }
                    }

                    SteamWalletLoadResult.SessionRequired -> {
                        item(key = "wallet_session_required") {
                            SteamWalletStatusCard(
                                message = stringResource(R.string.steam_wallet_session_required),
                                primaryLabel = stringResource(R.string.steam_add_account_button),
                                onPrimary = onAddSteamAccount,
                                secondaryLabel = stringResource(R.string.steam_wallet_open_official),
                                onSecondary = {
                                    openWeb(SteamStoreWalletLinks.WALLET_BALANCE_URL, walletTitle)
                                }
                            )
                        }
                    }

                    is SteamWalletLoadResult.Failed -> {
                        item(key = "wallet_failed") {
                            SteamWalletStatusCard(
                                message = stringResource(R.string.steam_wallet_load_failed),
                                primaryLabel = stringResource(R.string.steam_store_retry),
                                onPrimary = { refreshNonce++ },
                                secondaryLabel = stringResource(R.string.steam_wallet_open_official),
                                onSecondary = {
                                    openWeb(SteamWalletService.OFFICIAL_HISTORY_URL, officialHistoryLabel)
                                }
                            )
                        }
                    }

                    is SteamWalletLoadResult.Success -> {
                        item(key = "wallet_history_header") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = stringResource(R.string.steam_wallet_recent_activity),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                FilledTonalButton(
                                    onClick = {
                                        openWeb(SteamWalletService.OFFICIAL_HISTORY_URL, officialHistoryLabel)
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(officialHistoryLabel, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        val transactions = current.snapshot.transactions
                        if (transactions == null) {
                            item(key = "wallet_history_unavailable") {
                                SteamWalletStatusCard(
                                    message = stringResource(R.string.steam_wallet_history_unavailable),
                                    primaryLabel = officialHistoryLabel,
                                    onPrimary = {
                                        openWeb(SteamWalletService.OFFICIAL_HISTORY_URL, officialHistoryLabel)
                                    }
                                )
                            }
                        } else if (transactions.isEmpty()) {
                            item(key = "wallet_history_empty") {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ReceiptLong,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.steam_wallet_no_transactions),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = transactions,
                                key = { index, tx -> "${index}_${tx.dateText}_${tx.title}_${tx.totalText}" }
                            ) { index, tx ->
                                val shape = RoundedCornerShape(
                                    topStart = if (index == 0) 24.dp else 6.dp,
                                    topEnd = if (index == 0) 24.dp else 6.dp,
                                    bottomStart = if (index == transactions.lastIndex) 24.dp else 6.dp,
                                    bottomEnd = if (index == transactions.lastIndex) 24.dp else 6.dp
                                )
                                SteamWalletTransactionRow(transaction = tx, shape = shape)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SteamWalletHeroCard(
    account: SteamAccount?,
    snapshot: SteamWalletSnapshot?,
    loading: Boolean
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = scheme.primaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            scheme.primaryContainer,
                            scheme.tertiaryContainer.copy(alpha = 0.78f)
                        )
                    )
                )
                .padding(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(scheme.primary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = scheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = stringResource(R.string.steam_wallet_balance),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = scheme.onPrimaryContainer
                        )
                    }
                    account?.let {
                        Text(
                            text = it.displayName.ifBlank { it.accountName },
                            style = MaterialTheme.typography.labelLarge,
                            color = scheme.onPrimaryContainer.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (loading && snapshot == null) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp,
                            color = scheme.onPrimaryContainer
                        )
                        Text(
                            text = stringResource(R.string.loading),
                            style = MaterialTheme.typography.titleMedium,
                            color = scheme.onPrimaryContainer
                        )
                    }
                } else {
                    Text(
                        text = snapshot?.balanceText ?: stringResource(R.string.steam_wallet_balance_unavailable),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer
                    )
                }

                snapshot?.pendingBalanceText?.takeIf(String::isNotBlank)?.let { pending ->
                    Text(
                        text = stringResource(R.string.steam_wallet_pending, pending),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.85f)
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
                Surface(
                    shape = CircleShape,
                    color = scheme.surface.copy(alpha = 0.35f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = regionDisplay.ifBlank { stringResource(R.string.steam_wallet_region_unknown) },
                            style = MaterialTheme.typography.labelMedium,
                            color = scheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SteamWalletQuickActionsRow(
    enabled: Boolean,
    onAddFunds: () -> Unit,
    onRedeemCode: () -> Unit,
    onOfficialHistory: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        WalletQuickActionTile(
            icon = Icons.Default.AddCard,
            label = stringResource(R.string.steam_wallet_add_funds),
            enabled = enabled,
            onClick = onAddFunds,
            modifier = Modifier.weight(1f)
        )
        WalletQuickActionTile(
            icon = Icons.Default.Redeem,
            label = stringResource(R.string.steam_wallet_redeem_card),
            enabled = enabled,
            onClick = onRedeemCode,
            modifier = Modifier.weight(1f)
        )
        WalletQuickActionTile(
            icon = Icons.Default.History,
            label = stringResource(R.string.steam_wallet_open_official),
            enabled = enabled,
            onClick = onOfficialHistory,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun WalletQuickActionTile(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SteamWalletTransactionRow(
    transaction: SteamWalletTransaction,
    shape: RoundedCornerShape
) {
    val icon = when (transaction.kind) {
        SteamWalletTransactionKind.CREDIT -> Icons.Default.AddCard
        SteamWalletTransactionKind.STORE_PURCHASE -> Icons.Default.ShoppingBag
        SteamWalletTransactionKind.GIFT_PURCHASE -> Icons.Default.CardGiftcard
        SteamWalletTransactionKind.MARKET -> Icons.Default.Storefront
        SteamWalletTransactionKind.REFUND -> Icons.Default.Replay
        SteamWalletTransactionKind.OTHER -> Icons.Default.ReceiptLong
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

    Surface(
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isPositive) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHighest
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPositive) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = transaction.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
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
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isPositive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
                if (transaction.balanceAfterText.isNotBlank()) {
                    Text(
                        text = stringResource(R.string.steam_wallet_balance_after, transaction.balanceAfterText),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SteamWalletStatusCard(
    message: String,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String? = null,
    onSecondary: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onPrimary) {
                    Text(primaryLabel)
                }
                if (secondaryLabel != null && onSecondary != null) {
                    OutlinedButton(onClick = onSecondary) {
                        Text(secondaryLabel)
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

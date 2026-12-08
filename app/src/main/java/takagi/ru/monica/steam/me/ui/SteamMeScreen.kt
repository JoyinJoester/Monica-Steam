package takagi.ru.monica.steam.me.ui

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwitchAccount
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import takagi.ru.monica.R
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.data.SteamAccountSourceRepository
import takagi.ru.monica.steam.data.hasAuthenticatedSession
import takagi.ru.monica.steam.foundation.ui.LocalSteamAvatarShape
import takagi.ru.monica.steam.foundation.ui.SteamAccountSwitcherSheet
import takagi.ru.monica.steam.foundation.ui.SteamAvatarImage
import takagi.ru.monica.steam.foundation.ui.steamExpressiveSegmentedShape
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.navigation.ui.SteamAdaptiveLayoutMode
import takagi.ru.monica.steam.navigation.ui.rememberSteamAdaptiveLayout
import takagi.ru.monica.steam.navigation.ui.steamWindowTopPadding
import takagi.ru.monica.steam.wallet.data.SteamWalletService
import takagi.ru.monica.steam.wallet.domain.SteamWalletLoadResult
import takagi.ru.monica.steam.wallet.domain.SteamWalletSnapshot
import takagi.ru.monica.ui.components.ExpressiveTopBar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SteamMeScreen(
    onOpenWallet: () -> Unit,
    onOpenInventory: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenTradeOffers: () -> Unit,
    onOpenConfirmations: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenCommunity: (String?) -> Unit,
    onOpenActivity: () -> Unit,
    onOpenNews: () -> Unit,
    onOpenProfile: (String) -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenPointsShop: () -> Unit,
    onOpenFreebies: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddSteamAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accountSource = remember(context) {
        SteamAccountSourceRepository.get(context.applicationContext)
    }
    val accountState by accountSource.state.collectAsState()
    val selectedAccount = remember(accountState.accounts, accountState.selectedAccountId) {
        accountState.accounts.firstOrNull { it.id == accountState.selectedAccountId }
            ?: accountState.accounts.firstOrNull { it.hasAuthenticatedSession }
            ?: accountState.accounts.firstOrNull()
    }
    val dockClearance = LocalSteamDockContentClearance.current
    val adaptive = rememberSteamAdaptiveLayout()
    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val fontScale = LocalDensity.current.fontScale
    val useExpandedColumns = screenWidthDp >= 800 && fontScale < 1.25f
    val useCompactAssetTiles = screenWidthDp >= 360 && fontScale < 1.3f

    var showAccountSheet by rememberSaveable { mutableStateOf(false) }
    val walletService = remember { SteamWalletService() }
    var walletSnapshot by remember(selectedAccount?.id, selectedAccount?.steamId) {
        mutableStateOf<SteamWalletSnapshot?>(null)
    }

    LaunchedEffect(
        selectedAccount?.id,
        selectedAccount?.steamId,
        selectedAccount?.steamLoginSecure,
        selectedAccount?.accessToken
    ) {
        walletSnapshot = null
        val acct = selectedAccount?.takeIf { it.hasAuthenticatedSession }
        if (acct == null) {
            walletSnapshot = null
            return@LaunchedEffect
        }
        val res = walletService.fetchWallet(acct)
        if (res is SteamWalletLoadResult.Success && res.snapshot.accountId == acct.id) {
            walletSnapshot = res.snapshot
        }
    }

    if (showAccountSheet) {
        SteamAccountSwitcherSheet(
            accounts = accountState.accounts,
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

    val assetItems = listOf(
        SteamMeActionEntry(
            icon = Icons.Rounded.Inventory2,
            title = stringResource(R.string.steam_section_inventory),
            onClick = onOpenInventory
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.Storefront,
            title = stringResource(R.string.steam_section_market),
            onClick = onOpenMarket
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.SwapHoriz,
            title = stringResource(R.string.steam_section_trade_offers),
            onClick = onOpenTradeOffers
        )
    )
    val communityItems = listOf(
        SteamMeActionEntry(
            icon = Icons.Rounded.Groups,
            title = stringResource(R.string.steam_community_title),
            onClick = { onOpenCommunity(selectedAccount?.steamId) }
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.DynamicFeed,
            title = stringResource(R.string.steam_dock_activity),
            onClick = onOpenActivity
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.Newspaper,
            title = stringResource(R.string.steam_dock_news),
            onClick = onOpenNews
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.Notifications,
            title = stringResource(R.string.steam_notifications_title),
            onClick = onOpenNotifications
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.VerifiedUser,
            title = stringResource(R.string.steam_section_confirmations),
            onClick = onOpenConfirmations
        )
    )
    val accountItems = listOf(
        SteamMeActionEntry(
            icon = Icons.Rounded.FavoriteBorder,
            title = stringResource(R.string.store_home_wishlist),
            onClick = onOpenWishlist
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.AutoAwesome,
            title = stringResource(R.string.steam_store_points_shop),
            onClick = onOpenPointsShop
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.CardGiftcard,
            title = stringResource(R.string.steam_store_freebies),
            onClick = onOpenFreebies
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.Backup,
            title = stringResource(R.string.steam_backup_title),
            onClick = onOpenBackup
        ),
        SteamMeActionEntry(
            icon = Icons.Rounded.Settings,
            title = stringResource(R.string.settings_title),
            onClick = onOpenSettings
        )
    )

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("steam-me-screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ExpressiveTopBar(
                title = stringResource(R.string.steam_me_title),
                searchQuery = "",
                onSearchQueryChange = {},
                isSearchExpanded = false,
                onSearchExpandedChange = {},
                modifier = Modifier.steamWindowTopPadding(),
                compact = adaptive.mode == SteamAdaptiveLayoutMode.LANDSCAPE,
                collapsedTitleEndPadding = 116.dp,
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
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.settings_title)
                        )
                    }
                }
            )
        }
    ) { padding ->
        val horizontalPadding = if (screenWidthDp >= 600) 24.dp else 16.dp
        val maxContentWidth = if (useExpandedColumns) 920.dp else 720.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 4.dp,
                bottom = dockClearance + 28.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "me_account") {
                SteamMeAccountCard(
                    account = selectedAccount,
                    onOpenProfile = {
                        selectedAccount?.steamId?.takeIf { selectedAccount.hasRealSteamId }?.let(onOpenProfile)
                    },
                    onAddAccount = onAddSteamAccount,
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth()
                )
            }

            item(key = "me_assets_group") {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SteamMeSectionLabel(title = stringResource(R.string.steam_me_section_assets))
                    SteamMeWalletRow(
                        snapshot = walletSnapshot,
                        onClick = onOpenWallet
                    )
                    if (useCompactAssetTiles) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            assetItems.forEach { entry ->
                                SteamMeQuickTile(
                                    entry = entry,
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    } else {
                        SteamMeSegmentedGroup(items = assetItems)
                    }
                }
            }

            item(key = "me_community_group") {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SteamMeSectionLabel(title = stringResource(R.string.steam_me_section_community))
                    if (useExpandedColumns) {
                        SteamMeTwoColumnCards(items = communityItems)
                    } else {
                        SteamMeSegmentedGroup(items = communityItems)
                    }
                }
            }

            item(key = "me_account_group") {
                Column(
                    modifier = Modifier
                        .widthIn(max = maxContentWidth)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SteamMeSectionLabel(title = stringResource(R.string.steam_me_section_account))
                    if (useExpandedColumns) {
                        SteamMeTwoColumnCards(items = accountItems)
                    } else {
                        SteamMeSegmentedGroup(items = accountItems)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamMeSectionLabel(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmallEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamMeAccountCard(
    account: SteamAccount?,
    onOpenProfile: () -> Unit,
    onAddAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val avatarShape = LocalSteamAvatarShape.current

    if (account == null) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = scheme.surfaceContainerHigh,
            contentColor = scheme.onSurface,
            modifier = modifier.fillMaxWidth()
        ) {
            FlowRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(end = 12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(scheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsEsports,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.steam_empty_title),
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = scheme.onSurface
                    )
                }
                Button(
                    onClick = onAddAccount,
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                    modifier = Modifier.heightIn(min = 42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.steam_add_account_button),
                        style = MaterialTheme.typography.labelLargeEmphasized,
                        maxLines = 1
                    )
                }
            }
        }
    } else {
        Surface(
            onClick = { if (account.hasRealSteamId) onOpenProfile() },
            enabled = account.hasRealSteamId,
            shape = RoundedCornerShape(28.dp),
            color = scheme.primaryContainer,
            contentColor = scheme.onPrimaryContainer,
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    SteamAvatarImage(
                        account = account,
                        size = 54.dp,
                        shape = avatarShape
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = account.displayName.ifBlank { account.accountName },
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = scheme.onPrimaryContainer
                        )
                        val identityLine = account.accountName
                            .takeIf { it.isNotBlank() && it != account.displayName }
                            ?: account.visibleSteamId.takeIf(String::isNotBlank)
                        if (!identityLine.isNullOrBlank()) {
                            Text(
                                text = identityLine,
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onPrimaryContainer.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (account.hasRealSteamId) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = null,
                            tint = scheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
                if (account.hasRealSteamId) {
                    FilledTonalButton(
                        onClick = onOpenProfile,
                        shape = CircleShape,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = scheme.surface.copy(alpha = 0.5f),
                            contentColor = scheme.onPrimaryContainer
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.heightIn(min = 38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.steam_me_open_profile),
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalLayoutApi::class)
@Composable
private fun SteamMeWalletRow(
    snapshot: SteamWalletSnapshot?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val balanceText = snapshot?.balanceText?.takeIf(String::isNotBlank)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = scheme.surfaceContainerHigh,
        contentColor = scheme.onSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 64.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(scheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = scheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            FlowRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.steam_wallet_title),
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = scheme.onSurface,
                    modifier = Modifier.padding(end = 12.dp)
                )
                if (balanceText != null) {
                    Text(
                        text = balanceText,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = scheme.primary
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant
            )
        }
    }
}

private data class SteamMeActionEntry(
    val icon: ImageVector,
    val title: String,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamMeQuickTile(
    entry: SteamMeActionEntry,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = entry.onClick,
        shape = RoundedCornerShape(22.dp),
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(scheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = scheme.onSecondaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmallEmphasized,
                color = scheme.onSurface,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SteamMeSegmentedGroup(
    items: List<SteamMeActionEntry>
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        items.forEachIndexed { index, entry ->
            SteamMeSegmentedRow(
                entry = entry,
                index = index,
                count = items.size
            )
        }
    }
}

@Composable
private fun SteamMeTwoColumnCards(
    items: List<SteamMeActionEntry>
) {
    val rows = remember(items) { items.chunked(2) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { pair ->
            if (pair.size == 1) {
                SteamMeSegmentedRow(
                    entry = pair[0],
                    index = 0,
                    count = 1
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { entry ->
                        SteamMeSegmentedRow(
                            entry = entry,
                            index = 0,
                            count = 1,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SteamMeSegmentedRow(
    entry: SteamMeActionEntry,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val shape = steamExpressiveSegmentedShape(index = index, count = count)
    Surface(
        onClick = entry.onClick,
        shape = shape,
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(scheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = scheme.primary,
                    modifier = Modifier.size(19.dp)
                )
            }
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleMedium,
                color = scheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

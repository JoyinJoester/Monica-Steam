package takagi.ru.monica.steam.me.ui

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import takagi.ru.monica.R
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.data.SteamAccountSourceRepository
import takagi.ru.monica.steam.data.hasAuthenticatedSession
import takagi.ru.monica.steam.foundation.ui.LocalSteamAvatarShape
import takagi.ru.monica.steam.foundation.ui.SteamAccountSwitcherSheet
import takagi.ru.monica.steam.foundation.ui.SteamAvatarImage
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.steam.navigation.ui.steamWindowTopPadding
import takagi.ru.monica.steam.wallet.data.SteamWalletService
import takagi.ru.monica.steam.wallet.domain.SteamWalletLoadResult
import takagi.ru.monica.steam.wallet.domain.SteamWalletSnapshot
import takagi.ru.monica.ui.components.ExpressiveTopBar

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        modifier = modifier.fillMaxSize().testTag("steam-me-screen"),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            ExpressiveTopBar(
                title = stringResource(R.string.steam_me_title),
                searchQuery = "",
                onSearchQueryChange = {},
                isSearchExpanded = false,
                onSearchExpandedChange = {},
                modifier = Modifier.steamWindowTopPadding(),
                compact = true,
                collapsedTitleEndPadding = 112.dp,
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
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings_title)
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = dockClearance + 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "me_hero") {
                SteamMeAccountHeroCard(
                    account = selectedAccount,
                    onOpenProfile = {
                        selectedAccount?.steamId?.takeIf { selectedAccount.hasRealSteamId }?.let(onOpenProfile)
                    },
                    onSwitchAccount = { showAccountSheet = true },
                    onAddAccount = onAddSteamAccount
                )
            }

            item(key = "me_wallet_banner") {
                SteamMeWalletPreviewCard(
                    snapshot = walletSnapshot,
                    onClick = onOpenWallet
                )
            }

            item(key = "me_assets_group") {
                SteamMeActionGroup(
                    title = stringResource(R.string.steam_me_section_assets),
                    items = listOf(
                        SteamMeActionEntry(
                            icon = Icons.Default.AccountBalanceWallet,
                            title = stringResource(R.string.steam_me_open_wallet),
                            subtitle = walletSnapshot?.balanceText ?: stringResource(R.string.steam_me_wallet_subtitle),
                            accent = MaterialTheme.colorScheme.primaryContainer,
                            onAccent = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = onOpenWallet
                        ),
                        SteamMeActionEntry(
                            icon = Icons.Default.Inventory2,
                            title = stringResource(R.string.steam_section_inventory),
                            subtitle = stringResource(R.string.steam_me_inventory_subtitle),
                            accent = MaterialTheme.colorScheme.secondaryContainer,
                            onAccent = MaterialTheme.colorScheme.onSecondaryContainer,
                            onClick = onOpenInventory
                        ),
                        SteamMeActionEntry(
                            icon = Icons.Default.Storefront,
                            title = stringResource(R.string.steam_section_market),
                            subtitle = stringResource(R.string.steam_me_market_subtitle),
                            accent = MaterialTheme.colorScheme.tertiaryContainer,
                            onAccent = MaterialTheme.colorScheme.onTertiaryContainer,
                            onClick = onOpenMarket
                        ),
                        SteamMeActionEntry(
                            icon = Icons.Default.SwapHoriz,
                            title = stringResource(R.string.steam_section_trade_offers),
                            subtitle = stringResource(R.string.steam_me_trades_subtitle),
                            accent = MaterialTheme.colorScheme.surfaceContainerHighest,
                            onAccent = MaterialTheme.colorScheme.onSurface,
                            onClick = onOpenTradeOffers
                        )
                    )
                )
            }

            item(key = "me_community_group") {
                SteamMeActionGroup(
                    title = stringResource(R.string.steam_me_section_community),
                    items = listOf(
                        SteamMeActionEntry(
                            icon = Icons.Default.Groups,
                            title = stringResource(R.string.steam_community_title),
                            subtitle = stringResource(R.string.steam_me_community_subtitle),
                            accent = MaterialTheme.colorScheme.primaryContainer,
                            onAccent = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = { onOpenCommunity(selectedAccount?.steamId) }
                        ),
                        SteamMeActionEntry(
                            icon = Icons.Default.DynamicFeed,
                            title = stringResource(R.string.steam_dock_activity),
                            subtitle = stringResource(R.string.steam_me_activity_subtitle),
                            accent = MaterialTheme.colorScheme.secondaryContainer,
                            onAccent = MaterialTheme.colorScheme.onSecondaryContainer,
                            onClick = onOpenActivity
                        ),
                        SteamMeActionEntry(
                            icon = Icons.Default.Newspaper,
                            title = stringResource(R.string.steam_dock_news),
                            subtitle = stringResource(R.string.steam_me_news_subtitle),
                            accent = MaterialTheme.colorScheme.tertiaryContainer,
                            onAccent = MaterialTheme.colorScheme.onTertiaryContainer,
                            onClick = onOpenNews
                        ),
                        SteamMeActionEntry(
                            icon = Icons.Default.Notifications,
                            title = stringResource(R.string.steam_notifications_title),
                            subtitle = stringResource(R.string.steam_me_notifications_subtitle),
                            accent = MaterialTheme.colorScheme.surfaceContainerHighest,
                            onAccent = MaterialTheme.colorScheme.onSurface,
                            onClick = onOpenNotifications
                        ),
                        SteamMeActionEntry(
                            icon = Icons.Default.VerifiedUser,
                            title = stringResource(R.string.steam_section_confirmations),
                            subtitle = stringResource(R.string.steam_me_confirmations_subtitle),
                            accent = MaterialTheme.colorScheme.primaryContainer,
                            onAccent = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = onOpenConfirmations
                        )
                    )
                )
            }

            item(key = "me_account_group") {
                SteamMeActionGroup(
                    title = stringResource(R.string.steam_me_section_account),
                    items = buildList {
                        if (selectedAccount?.hasRealSteamId == true) {
                            add(
                                SteamMeActionEntry(
                                    icon = Icons.Default.Person,
                                    title = stringResource(R.string.steam_me_open_profile),
                                    subtitle = selectedAccount.displayName.ifBlank { selectedAccount.accountName },
                                    accent = MaterialTheme.colorScheme.secondaryContainer,
                                    onAccent = MaterialTheme.colorScheme.onSecondaryContainer,
                                    onClick = { onOpenProfile(selectedAccount.steamId) }
                                )
                            )
                        }
                        add(
                            SteamMeActionEntry(
                                icon = Icons.Default.FavoriteBorder,
                                title = stringResource(R.string.store_home_wishlist),
                                subtitle = stringResource(R.string.steam_me_wishlist_subtitle),
                                accent = MaterialTheme.colorScheme.tertiaryContainer,
                                onAccent = MaterialTheme.colorScheme.onTertiaryContainer,
                                onClick = onOpenWishlist
                            )
                        )
                        add(
                            SteamMeActionEntry(
                                icon = Icons.Default.CardGiftcard,
                                title = stringResource(R.string.steam_store_points_shop),
                                subtitle = stringResource(R.string.steam_me_points_subtitle),
                                accent = MaterialTheme.colorScheme.primaryContainer,
                                onAccent = MaterialTheme.colorScheme.onPrimaryContainer,
                                onClick = onOpenPointsShop
                            )
                        )
                        add(
                            SteamMeActionEntry(
                                icon = Icons.Default.Redeem,
                                title = stringResource(R.string.steam_store_freebies),
                                subtitle = stringResource(R.string.steam_me_freebies_subtitle),
                                accent = MaterialTheme.colorScheme.secondaryContainer,
                                onAccent = MaterialTheme.colorScheme.onSecondaryContainer,
                                onClick = onOpenFreebies
                            )
                        )
                        add(
                            SteamMeActionEntry(
                                icon = Icons.Default.Backup,
                                title = stringResource(R.string.steam_backup_title),
                                subtitle = stringResource(R.string.steam_me_backup_subtitle),
                                accent = MaterialTheme.colorScheme.surfaceContainerHighest,
                                onAccent = MaterialTheme.colorScheme.onSurface,
                                onClick = onOpenBackup
                            )
                        )
                        add(
                            SteamMeActionEntry(
                                icon = Icons.Default.Settings,
                                title = stringResource(R.string.settings_title),
                                subtitle = stringResource(R.string.steam_me_settings_subtitle),
                                accent = MaterialTheme.colorScheme.surfaceContainerHighest,
                                onAccent = MaterialTheme.colorScheme.onSurface,
                                onClick = onOpenSettings
                            )
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun SteamMeAccountHeroCard(
    account: SteamAccount?,
    onOpenProfile: () -> Unit,
    onSwitchAccount: () -> Unit,
    onAddAccount: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val avatarShape = LocalSteamAvatarShape.current
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = scheme.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            scheme.primaryContainer.copy(alpha = 0.72f),
                            scheme.secondaryContainer.copy(alpha = 0.52f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            if (account == null) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.steam_empty_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = scheme.onPrimaryContainer
                    )
                    Text(
                        text = stringResource(R.string.steam_me_no_account_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = scheme.onPrimaryContainer.copy(alpha = 0.85f)
                    )
                    Button(onClick = onAddAccount) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.steam_add_account_button))
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SteamAvatarImage(
                            account = account,
                            size = 64.dp,
                            shape = avatarShape
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = account.displayName.ifBlank { account.accountName },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = scheme.onPrimaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = listOf(
                                account.accountName.takeIf { it.isNotBlank() && it != account.displayName },
                                account.visibleSteamId.takeIf(String::isNotBlank)
                            ).filterNotNull().joinToString(" · ")
                            if (sub.isNotBlank()) {
                                Text(
                                    text = sub,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = scheme.onPrimaryContainer.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (account.hasRealSteamId) {
                            Button(
                                onClick = onOpenProfile,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.steam_me_open_profile), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        FilledTonalButton(
                            onClick = onSwitchAccount,
                            modifier = if (account.hasRealSteamId) Modifier else Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.SwitchAccount, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.steam_switch_account), maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SteamMeWalletPreviewCard(
    snapshot: SteamWalletSnapshot?,
    onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = scheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(scheme.onTertiaryContainer.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = scheme.onTertiaryContainer
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.steam_wallet_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = scheme.onTertiaryContainer.copy(alpha = 0.82f)
                )
                Text(
                    text = snapshot?.balanceText ?: stringResource(R.string.steam_me_open_wallet),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = scheme.onTertiaryContainer,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = scheme.onTertiaryContainer
            )
        }
    }
}

private data class SteamMeActionEntry(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val accent: Color,
    val onAccent: Color,
    val onClick: () -> Unit
)

@Composable
private fun SteamMeActionGroup(
    title: String,
    items: List<SteamMeActionEntry>
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            items.forEachIndexed { index, entry ->
                val shape = RoundedCornerShape(
                    topStart = if (index == 0) 24.dp else 6.dp,
                    topEnd = if (index == 0) 24.dp else 6.dp,
                    bottomStart = if (index == items.lastIndex) 24.dp else 6.dp,
                    bottomEnd = if (index == items.lastIndex) 24.dp else 6.dp
                )
                Surface(
                    onClick = entry.onClick,
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(entry.accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = entry.icon,
                                contentDescription = null,
                                tint = entry.onAccent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = entry.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

package takagi.ru.monica.steam.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import takagi.ru.monica.R

internal fun SteamDockTab.icon(): ImageVector = icon(selected = true)

internal fun SteamDockTab.icon(selected: Boolean): ImageVector = when (this) {
    SteamDockTab.TOKEN -> if (selected) Icons.Filled.Security else Icons.Outlined.Security
    SteamDockTab.LIBRARY -> if (selected) Icons.Filled.SportsEsports else Icons.Outlined.SportsEsports
    SteamDockTab.STORE -> if (selected) Icons.Filled.Storefront else Icons.Outlined.Storefront
    SteamDockTab.CHAT -> if (selected) Icons.Filled.ChatBubble else Icons.Outlined.ChatBubbleOutline
    SteamDockTab.ME -> if (selected) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle
    SteamDockTab.SETTINGS -> if (selected) Icons.Filled.Settings else Icons.Outlined.Settings
    SteamDockTab.NEWS -> if (selected) Icons.Filled.Newspaper else Icons.Outlined.Newspaper
    SteamDockTab.NOTIFICATIONS -> if (selected) Icons.Filled.Notifications else Icons.Outlined.Notifications
    SteamDockTab.CONFIRMATIONS -> if (selected) Icons.Filled.VerifiedUser else Icons.Outlined.VerifiedUser
    SteamDockTab.WISHLIST -> if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
    SteamDockTab.INVENTORY -> if (selected) Icons.Filled.Inventory2 else Icons.Outlined.Inventory2
    SteamDockTab.PROFILE -> if (selected) Icons.Filled.Person else Icons.Outlined.Person
    SteamDockTab.ACTIVITY -> if (selected) Icons.Filled.DynamicFeed else Icons.Outlined.DynamicFeed
    SteamDockTab.MARKET -> if (selected) Icons.Filled.ShoppingBag else Icons.Outlined.ShoppingBag
    SteamDockTab.COMMUNITY -> if (selected) Icons.Filled.Groups else Icons.Outlined.Groups
}

@Composable
internal fun SteamDockTab.label(): String = when (this) {
    SteamDockTab.TOKEN -> stringResource(R.string.steam_dock_token)
    SteamDockTab.LIBRARY -> stringResource(R.string.steam_library_title)
    SteamDockTab.STORE -> stringResource(R.string.steam_store_title)
    SteamDockTab.CHAT -> stringResource(R.string.steam_chat_title)
    SteamDockTab.ME -> stringResource(R.string.steam_dock_me)
    SteamDockTab.SETTINGS -> stringResource(R.string.settings_title)
    SteamDockTab.NEWS -> stringResource(R.string.steam_dock_news)
    SteamDockTab.NOTIFICATIONS -> stringResource(R.string.steam_dock_notifications)
    SteamDockTab.CONFIRMATIONS -> stringResource(R.string.steam_dock_confirmations)
    SteamDockTab.WISHLIST -> stringResource(R.string.steam_dock_wishlist)
    SteamDockTab.INVENTORY -> stringResource(R.string.steam_dock_inventory)
    SteamDockTab.PROFILE -> stringResource(R.string.steam_dock_profile)
    SteamDockTab.ACTIVITY -> stringResource(R.string.steam_dock_activity)
    SteamDockTab.MARKET -> stringResource(R.string.steam_dock_market)
    SteamDockTab.COMMUNITY -> stringResource(R.string.steam_dock_community)
}

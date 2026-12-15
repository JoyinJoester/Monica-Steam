package takagi.ru.monica.steam.store.ui

import takagi.ru.monica.ui.password.TopActionsMenuItem
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassDropdownMenu as DropdownMenu
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import takagi.ru.monica.R
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveLinearProgress
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassRole
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassAvailable
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassSurface
import takagi.ru.monica.ui.theme.GoogleSansFlexFontFamily
import takagi.ru.monica.steam.store.domain.SteamStoreDetail
import takagi.ru.monica.steam.steamdb.data.SteamDbRepository
import takagi.ru.monica.steam.steamdb.domain.SteamDbQuery
import takagi.ru.monica.steam.steamdb.ui.SteamDbPriceSection

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamStoreDetailTopBar(name: String, onBack: () -> Unit, onShare: () -> Unit,
    onPurchase: () -> Unit, onReviews: () -> Unit, onOfficial: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val glass = steamGlassAvailable()
    Surface(
        modifier = if (glass) Modifier.steamGlassSurface(RectangleShape, MaterialTheme.colorScheme.surface, SteamGlassRole.TOOLBAR) else Modifier,
        color = if (glass) Color.Transparent else MaterialTheme.colorScheme.background
    ) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 56.dp).testTag("store_detail_topbar"), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
            Text(name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
            IconButton(onClick = onShare) { Icon(Icons.Default.Share, stringResource(R.string.share)) }
            Box {
                IconButton(onClick = { menu = true }) { Icon(Icons.Default.MoreVert, stringResource(R.string.more_options)) }
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    listOf(R.string.store_detail_purchase to onPurchase, R.string.store_detail_reviews to onReviews,
                        R.string.store_detail_official to onOfficial).forEach { (label, action) ->
                        TopActionsMenuItem(text = { Text(stringResource(label)) }, onClick = { menu = false; action() })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SteamStoreDetailHeader(detail: SteamStoreDetail, loading: Boolean,
    onRegionalPrices: () -> Unit, onImage: () -> Unit, modifier: Modifier = Modifier,
    steamDbRepository: SteamDbRepository = SteamDbRepository.shared,
    showGameName: Boolean = false, tags: @Composable () -> Unit = {}) {
    Column(modifier.fillMaxWidth().testTag("store_detail_header"), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (detail.headerImageUrl.isNotBlank()) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                SteamStoreImage(detail.headerImageUrl, Modifier.fillMaxWidth().height((maxWidth * (215f / 460f)).coerceAtMost(184.dp))
                    .clip(RoundedCornerShape(24.dp)).clickable(onClick = onImage), contentScale = ContentScale.Fit,
                    contentDescription = stringResource(R.string.steam_store_header_image_description))
            }
        }
        if (showGameName) Text(detail.name, style = MaterialTheme.typography.titleLarge)
        val metadata = listOfNotNull(detail.releaseDate.takeIf(String::isNotBlank), "Windows".takeIf { detail.windows },
            "macOS".takeIf { detail.mac }, "Linux".takeIf { detail.linux })
        if (metadata.isNotEmpty()) Text(metadata.joinToString(" · "), style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        tags()
        // Only compare the game's actual local price; a fallback region or a free
        // license must not look like a historical price for the account's region.
        val showHistory = !detail.isFree && detail.availableInAccountRegion != false && detail.finalPriceCents != null
        Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.testTag("store_detail_price_group")) {
            Surface(onClick = onRegionalPrices,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp,
                    bottomStart = if (showHistory) 6.dp else 24.dp, bottomEnd = if (showHistory) 6.dp else 24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow, modifier = Modifier.fillMaxWidth().testTag("store_detail_current_price")) {
                Row(Modifier.heightIn(min = 76.dp).padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        val region = detail.accountCountryCode ?: detail.priceCountryCode
                        Text(listOfNotNull(region?.let { regionalCountryName(it) }, stringResource(R.string.store_detail_current_region)).joinToString(" · "),
                            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (detail.availableInAccountRegion == false) {
                            Text(stringResource(R.string.steam_store_unavailable_account_region), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                            detail.priceCountryCode?.let {
                                Text(stringResource(R.string.steam_store_reference_region_price, regionalCountryName(it)) + " · " + detail.formattedFinalPrice,
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        } else {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp),
                                itemVerticalAlignment = Alignment.CenterVertically) {
                                Text(if (detail.isFree) stringResource(R.string.steam_library_free) else detail.formattedFinalPrice,
                                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                                if (detail.discountPercent > 0) {
                                    SteamStoreDiscountBadge(detail.discountPercent)
                                    Text(detail.formattedInitialPrice, style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, textDecoration = TextDecoration.LineThrough)
                                }
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = MaterialTheme.colorScheme.primary)
                        Text(stringResource(R.string.store_detail_compare), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            if (showHistory) {
                Surface(shape = RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 24.dp, bottomEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth().testTag("store_detail_history_price")) {
                    SteamDbPriceSection(
                        query = SteamDbQuery(detail.appId, detail.priceCountryCode, detail.currency),
                        repository = steamDbRepository, compact = true,
                        modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
                    )
                }
            }
        }
        if (loading) SteamExpressiveLinearProgress(Modifier.fillMaxWidth())
    }
}

@Composable
internal fun SteamStoreDiscountBadge(discount: Int) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
    ) {
        Text(
            text = "−$discount%",
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontFamily = GoogleSansFlexFontFamily,
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            )
        )
    }
}

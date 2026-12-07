package takagi.ru.monica.steam.navigation.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import takagi.ru.monica.steam.navigation.SteamDockTab
import takagi.ru.monica.steam.navigation.icon
import takagi.ru.monica.steam.navigation.label
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassRole
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassAvailable
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassSurface
import takagi.ru.monica.ui.LocalReduceAnimations

/** Material 3 Expressive bottom navigation bar for Steam's top-level pages. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamFixedBottomBar(
    modifier: Modifier = Modifier,
    order: List<SteamDockTab>,
    selected: SteamDockTab,
    onSelected: (SteamDockTab) -> Unit
) {
    val windowInsets = rememberSteamWindowBottomInsets()
    val glass = steamGlassAvailable()
    val colors = MaterialTheme.colorScheme
    val reduceMotion = LocalReduceAnimations.current
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = colors.onSecondaryContainer,
        selectedTextColor = colors.onSurface,
        indicatorColor = colors.secondaryContainer,
        unselectedIconColor = colors.onSurfaceVariant,
        unselectedTextColor = colors.onSurfaceVariant
    )
    NavigationBar(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (glass) {
                    Modifier.steamGlassSurface(
                        RectangleShape,
                        colors.surfaceContainer,
                        SteamGlassRole.TOOLBAR
                    )
                } else {
                    Modifier
                }
            ),
        tonalElevation = 0.dp,
        containerColor = if (glass) Color.Transparent else colors.surfaceContainer,
        contentColor = colors.onSurface,
        windowInsets = windowInsets
    ) {
        SteamDockTab.completeFixedOrder(order).forEach { tab ->
            key(tab) {
                val label = tab.label()
                val isSelected = selected == tab
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected && !reduceMotion) 1.08f else 1f,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "steam_bottom_bar_icon_scale"
                )
                NavigationBarItem(
                    selected = selected == tab,
                    onClick = { onSelected(tab) },
                    colors = itemColors,
                    icon = {
                        Icon(
                            imageVector = tab.icon(),
                            contentDescription = label,
                            modifier = Modifier.graphicsLayer {
                                scaleX = iconScale
                                scaleY = iconScale
                            }
                        )
                    },
                    label = {
                        Text(
                            text = label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = if (isSelected) {
                                MaterialTheme.typography.labelMediumEmphasized
                            } else {
                                MaterialTheme.typography.labelMedium
                            }
                        )
                    },
                    alwaysShowLabel = true
                )
            }
        }
    }
}

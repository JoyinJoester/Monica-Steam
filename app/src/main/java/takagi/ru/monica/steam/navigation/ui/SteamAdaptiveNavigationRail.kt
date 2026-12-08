package takagi.ru.monica.steam.navigation.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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

/** Compact top-level navigation rail for landscape phones and expanded windows. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamAdaptiveNavigationRail(
    order: List<SteamDockTab>,
    selected: SteamDockTab,
    onSelected: (SteamDockTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = steamGlassAvailable()
    val colors = MaterialTheme.colorScheme
    val reduceMotion = LocalReduceAnimations.current
    val itemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = colors.onSecondaryContainer,
        selectedTextColor = colors.onSurface,
        indicatorColor = colors.secondaryContainer,
        unselectedIconColor = colors.onSurfaceVariant,
        unselectedTextColor = colors.onSurfaceVariant
    )
    NavigationRail(
        modifier = modifier
            .fillMaxHeight()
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
        containerColor = if (glass) Color.Transparent else colors.surfaceContainer,
        contentColor = colors.onSurface,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            order.forEach { tab ->
                val label = tab.label()
                val isSelected = selected == tab
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected && !reduceMotion) 1.08f else 1f,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "steam_rail_icon_scale"
                )
                NavigationRailItem(
                    selected = isSelected,
                    onClick = { onSelected(tab) },
                    colors = itemColors,
                    icon = {
                        Icon(
                            imageVector = tab.icon(selected = isSelected),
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
                            maxLines = 2,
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

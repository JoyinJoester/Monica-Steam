package takagi.ru.monica.steam.navigation.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import takagi.ru.monica.steam.navigation.LocalSteamM3eFloatingDock
import takagi.ru.monica.steam.navigation.SteamDockTab
import takagi.ru.monica.steam.navigation.dockActiveSwipeTarget
import takagi.ru.monica.steam.navigation.icon
import takagi.ru.monica.steam.navigation.label
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassRole
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassAvailable
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassSurface
import takagi.ru.monica.ui.LocalReduceAnimations

/** Material 3 Expressive bottom navigation bar (standard or floating pill Dock). */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamFixedBottomBar(
    modifier: Modifier = Modifier,
    order: List<SteamDockTab>,
    selected: SteamDockTab,
    onSelected: (SteamDockTab) -> Unit
) {
    val activeTabs = remember(order) { SteamDockTab.normalizeActiveOrder(order) }
    val floatingDock = LocalSteamM3eFloatingDock.current
    if (floatingDock) {
        SteamM3eFloatingDockBar(
            modifier = modifier,
            tabs = activeTabs,
            selected = selected,
            onSelected = onSelected
        )
        return
    }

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
        activeTabs.forEach { tab ->
            key(tab) {
                val label = tab.label()
                val isSelected = selected == tab
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected && !reduceMotion) 1.08f else 1f,
                    animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                    label = "steam_bottom_bar_icon_scale"
                )
                NavigationBarItem(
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

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamM3eFloatingDockBar(
    tabs: List<SteamDockTab>,
    selected: SteamDockTab,
    onSelected: (SteamDockTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val glass = steamGlassAvailable()
    val reduceMotion = LocalReduceAnimations.current
    val swipeThresholdPx = with(LocalDensity.current) { 56.dp.toPx() }
    val showLabels = tabs.size <= 5 && LocalDensity.current.fontScale <= 1.3f
    val compactCapsule = tabs.size <= 3

    Box(
        modifier = modifier
            .fillMaxWidth()
            .steamWindowBottomPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .then(
                    if (compactCapsule) {
                        Modifier.widthIn(
                            min = if (showLabels) (tabs.size * 96).dp else (tabs.size * 70).dp,
                            max = if (showLabels) 360.dp else 280.dp
                        )
                    } else {
                        Modifier
                            .widthIn(max = 520.dp)
                            .fillMaxWidth()
                    }
                )
                .testTag("steam-m3e-floating-dock")
                .then(
                    if (glass) {
                        Modifier.steamGlassSurface(
                            CircleShape,
                            colors.surfaceContainerHigh,
                            SteamGlassRole.TOOLBAR
                        )
                    } else {
                        Modifier
                    }
                )
                .pointerInput(tabs, selected, swipeThresholdPx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val touchSlop = viewConfiguration.touchSlop
                        var locked = false
                        var completed = false
                        var totalDrag = 0f
                        while (true) {
                            val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                            val change = event.changes.firstOrNull { it.id == down.id } ?: break
                            val drag = change.position - down.position
                            totalDrag = drag.x
                            if (!locked) {
                                if (abs(drag.y) > touchSlop && abs(drag.y) >= abs(drag.x)) return@awaitEachGesture
                                if (abs(drag.x) > touchSlop && abs(drag.x) > abs(drag.y)) locked = true
                            }
                            if (locked) change.consume()
                            if (!change.pressed) {
                                completed = true
                                break
                            }
                        }
                        if (locked && completed) {
                            dockActiveSwipeTarget(tabs, selected, totalDrag, swipeThresholdPx)?.let(onSelected)
                        }
                    }
                },
            shape = CircleShape,
            color = if (glass) Color.Transparent else colors.surfaceContainerHigh,
            border = BorderStroke(
                width = 1.dp,
                color = colors.outlineVariant.copy(alpha = if (glass) 0.30f else 0.48f)
            ),
            tonalElevation = if (glass) 0.dp else 4.dp,
            shadowElevation = if (glass) 0.dp else 6.dp
        ) {
            Row(
                modifier = Modifier
                    .then(if (compactCapsule) Modifier else Modifier.fillMaxWidth())
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    key(tab) {
                        val isSelected = selected == tab
                        val label = tab.label()
                        val iconScale by animateFloatAsState(
                            targetValue = if (isSelected && !reduceMotion) 1.08f else 1f,
                            animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
                            label = "m3e_floating_dock_scale"
                        )
                        val pillColor by animateColorAsState(
                            targetValue = if (isSelected) colors.secondaryContainer else Color.Transparent,
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "m3e_floating_dock_pill"
                        )
                        val contentColor = if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant
                        val interaction = remember { MutableInteractionSource() }
                        val itemModifier = if (compactCapsule) {
                            Modifier.widthIn(
                                min = if (showLabels) 88.dp else 64.dp,
                                max = if (showLabels) 114.dp else 82.dp
                            )
                        } else {
                            Modifier.weight(1f)
                        }
                        Column(
                            modifier = itemModifier
                                .heightIn(min = 52.dp)
                                .clip(CircleShape)
                                .background(pillColor)
                                .semantics { this.selected = isSelected }
                                .clickable(
                                    interactionSource = interaction,
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelected(tab) }
                                )
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
                        ) {
                            Icon(
                                imageVector = tab.icon(selected = isSelected),
                                contentDescription = label,
                                tint = contentColor,
                                modifier = Modifier
                                    .size(if (showLabels) 22.dp else 24.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            if (showLabels) {
                                Text(
                                    text = label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = contentColor,
                                    style = if (isSelected) {
                                        MaterialTheme.typography.labelSmallEmphasized
                                    } else {
                                        MaterialTheme.typography.labelSmall
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package takagi.ru.monica.steam.foundation.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip as MaterialFilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableChipColors
import androidx.compose.material3.SelectableChipElevation
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamSheetGroupColor
import takagi.ru.monica.ui.LocalReduceAnimations

/** Expressive morphing choice chip shared across Steam filters and sheets. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamListFilterChip(
    selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit,
    modifier: Modifier = Modifier, enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null, trailingIcon: (@Composable () -> Unit)? = null,
    shape: Shape = RoundedCornerShape(20.dp),
    colors: SelectableChipColors = FilterChipDefaults.filterChipColors(),
    elevation: SelectableChipElevation? = null, border: BorderStroke? = null,
    interactionSource: MutableInteractionSource? = null
) {
    val palette = MaterialTheme.colorScheme
    val expressive = isSteamExpressiveStyle()
    val reduceMotion = LocalReduceAnimations.current
    val targetCorner = if (expressive) {
        if (selected) 24.dp else 14.dp
    } else {
        20.dp
    }
    val cornerRadius by animateDpAsState(
        targetValue = targetCorner,
        animationSpec = if (reduceMotion) {
            androidx.compose.animation.core.snap()
        } else {
            MaterialTheme.motionScheme.fastSpatialSpec()
        },
        label = "steam_filter_chip_corner"
    )
    MaterialFilterChip(
        selected = selected,
        onClick = onClick,
        label = label,
        modifier = modifier.heightIn(min = 48.dp),
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        shape = RoundedCornerShape(cornerRadius),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = if (expressive) palette.surfaceContainerHigh else steamSheetGroupColor(),
            labelColor = palette.onSurface,
            iconColor = palette.onSurfaceVariant,
            selectedContainerColor = palette.secondaryContainer,
            selectedLabelColor = palette.onSecondaryContainer,
            selectedLeadingIconColor = palette.onSecondaryContainer
        ),
        elevation = null,
        border = BorderStroke(0.dp, Color.Transparent),
        interactionSource = interactionSource
    )
}

/** String-label adapter preserves source icons and status dots without another visual style. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamListChoiceChip(
    selected: Boolean, onClick: () -> Unit, label: String, modifier: Modifier = Modifier,
    interactionSource: MutableInteractionSource? = null, leadingIcon: ImageVector? = null,
    selectedLeadingIcon: ImageVector? = leadingIcon, statusDotColor: Color? = null, animated: Boolean = true
) {
    if (isSteamExpressiveStyle()) {
        takagi.ru.monica.ui.components.MonicaExpressiveFilterChip(
            selected = selected,
            onClick = onClick,
            label = label,
            modifier = modifier.heightIn(min = 48.dp),
            interactionSource = interactionSource,
            leadingIcon = leadingIcon,
            selectedLeadingIcon = selectedLeadingIcon,
            statusDotColor = statusDotColor,
            animated = animated && !LocalReduceAnimations.current
        )
        return
    }
    val icon = if (selected) selectedLeadingIcon else leadingIcon
    SteamListFilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = label,
                    modifier = Modifier.weight(1f, fill = false),
                    style = if (selected) {
                        MaterialTheme.typography.labelLargeEmphasized
                    } else {
                        MaterialTheme.typography.labelLarge
                    }
                )
                statusDotColor?.let { Box(Modifier.size(6.dp).background(it, CircleShape)) }
            }
        },
        modifier = modifier,
        interactionSource = interactionSource,
        leadingIcon = if (icon != null) {
            { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) }
        } else if (selected) {
            { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
        } else {
            null
        }
    )
}

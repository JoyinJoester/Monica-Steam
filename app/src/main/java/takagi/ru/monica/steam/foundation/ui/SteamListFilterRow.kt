package takagi.ru.monica.steam.foundation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import takagi.ru.monica.steam.navigation.SteamDockStyle
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamDesignStyle
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassRole
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassSelectionRow
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassSurface
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop

/** One capsule in both styles: refracting glass in Liquid Glass, expressive pill track in M3E. */
@Composable
internal fun <T : Any> SteamListFilterRow(
    options: List<T>, selected: T, onSelect: (T) -> Unit,
    label: @Composable (T) -> String, modifier: Modifier = Modifier,
    count: (T) -> Int = { 0 },
    floatingSelection: Boolean = true,
    fillWidth: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val liquid = LocalSteamDesignStyle.current == SteamDockStyle.LIQUID_GLASS
    val shellBackdrop = rememberLayerBackdrop()
    val shell = if (liquid) {
        Modifier.steamGlassSurface(
            RoundedCornerShape(28.dp),
            colors.surfaceContainer,
            role = SteamGlassRole.FILTER
        )
    } else {
        Modifier
            .clip(CircleShape)
            .background(colors.surfaceContainerHigh, CircleShape)
    }
    Box(
        modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .then(if (liquid && floatingSelection) Modifier else shell)
    ) {
        // Every glass selector needs a sibling shell: nesting it inside the
        // backdrop clips its lifted lens, including search and sheet filters.
        if (liquid && floatingSelection) {
            Box(Modifier.matchParentSize().layerBackdrop(shellBackdrop).then(shell))
        }
        SteamGlassSelectionRow(
            options = options,
            selected = selected,
            onSelect = onSelect,
            indicatorColor = if (liquid) colors.primaryContainer else colors.secondaryContainer,
            modifier = Modifier.padding(4.dp),
            scrollable = true,
            dragFromAnyOption = true,
            surfaceBackdrop = shellBackdrop.takeIf { liquid && floatingSelection }
        ) { option, active, item, click ->
            val interaction = remember(option) { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            Surface(
                color = Color.Transparent,
                contentColor = when {
                    active && liquid -> colors.primary
                    active -> colors.onSecondaryContainer
                    else -> colors.onSurfaceVariant
                },
                shape = CircleShape,
                modifier = item
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .selectable(
                        selected = active,
                        interactionSource = interaction,
                        indication = null,
                        role = Role.Tab,
                        onClick = click
                    )
            ) {
                FilterLabel(
                    label = label(option),
                    count = count(option),
                    active = active,
                    modifier = Modifier
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                        .graphicsLayer {
                            // The moving lens magnifies its captured labels. Scaling
                            // the pressed target separately creates a second pulse.
                            alpha = if (!liquid && pressed) 0.72f else 1f
                        }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FilterLabel(label: String, count: Int, active: Boolean, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
    ) {
        Text(
            text = label,
            style = if (active) {
                MaterialTheme.typography.labelLargeEmphasized
            } else {
                MaterialTheme.typography.labelLarge
            },
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        if (count > 0) {
            Badge(
                containerColor = if (active) colors.primary else colors.surfaceContainerHighest,
                contentColor = if (active) colors.onPrimary else colors.onSurfaceVariant
            ) {
                Text(count.coerceAtMost(99).toString())
            }
        }
    }
}

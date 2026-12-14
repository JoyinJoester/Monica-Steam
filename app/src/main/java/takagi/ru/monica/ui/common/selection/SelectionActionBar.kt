package takagi.ru.monica.ui.common.selection

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.platform.testTag
import androidx.compose.material3.LocalContentColor
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import takagi.ru.monica.R
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassAvailable
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassSurface

data class SelectionActionBarAction(
    val icon: ImageVector,
    val contentDescription: String,
    val enabled: Boolean = true,
    val onClick: () -> Unit
)

@Composable
fun SelectionActionBar(
    modifier: Modifier = Modifier,
    selectedCount: Int,
    onExit: () -> Unit,
    onSelectAll: () -> Unit,
    onFavorite: (() -> Unit)? = null,
    onMoveToCategory: (() -> Unit)? = null,
    onStack: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
    showSelectionControls: Boolean = true,
    actions: List<SelectionActionBarAction> = emptyList(),
    selectAllContentDescription: String? = null,
    exitIcon: ImageVector = Icons.Default.Close,
    exitContentDescription: String? = null,
    containerColor: Color = Color.Unspecified,
    contentColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val glass = steamGlassAvailable()
    val colors = selectionBarColors(MaterialTheme.colorScheme, containerColor, contentColor)
    val countDescription = stringResource(R.string.selected_items, selectedCount)
    Surface(
        modifier = modifier.testTag("selection_action_bar").then(if (glass) Modifier.steamGlassSurface(RoundedCornerShape(28.dp), colors.container) else Modifier),
        shape = RoundedCornerShape(28.dp),
        tonalElevation = if (glass) 0.dp else 3.dp,
        shadowElevation = if (glass) 0.dp else 8.dp,
        color = if (glass) Color.Transparent else colors.container,
        contentColor = colors.actionContent
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (showSelectionControls) {
                Surface(
                    modifier = Modifier.semantics { contentDescription = countDescription },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = readableSelectionContent(MaterialTheme.colorScheme.onPrimary, MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = selectedCount.toString(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

            }
            Row(
                modifier = Modifier.weight(1f, fill = false).horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (showSelectionControls) {
                    ActionIcon(
                        icon = Icons.Outlined.CheckCircle,
                        contentDescription = selectAllContentDescription
                            ?: stringResource(id = R.string.select_all),
                        onClick = onSelectAll
                    )
                }

                actions.forEach { action ->
                    ActionIcon(
                        icon = action.icon,
                        contentDescription = action.contentDescription,
                        enabled = action.enabled,
                        onClick = action.onClick
                    )
                }

                onFavorite?.let {
                    ActionIcon(
                        icon = Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(id = R.string.favorite),
                        onClick = it
                    )
                }

                onMoveToCategory?.let {
                    ActionIcon(
                        icon = Icons.Default.Folder,
                        contentDescription = stringResource(id = R.string.move_to_category),
                        onClick = it
                    )
                }

                onStack?.let {
                    ActionIcon(
                        icon = Icons.Default.Layers,
                        contentDescription = stringResource(id = R.string.batch_stack),
                        onClick = it
                    )
                }

                onDelete?.let {
                    ActionIcon(
                        icon = Icons.Outlined.Delete,
                        tint = colors.deleteContent,
                        contentDescription = stringResource(id = R.string.delete),
                        onClick = it
                    )
                }

            }
            Spacer(modifier = Modifier.width(4.dp))

            ActionIcon(
                icon = exitIcon,
                contentDescription = exitContentDescription
                    ?: stringResource(id = R.string.close),
                onClick = onExit
            )
        }
    }
}

@Composable
private fun ActionIcon(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean = true,
    tint: Color = LocalContentColor.current,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(40.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) {
                tint
            } else {
                LocalContentColor.current.copy(alpha = 0.38f)
            }
        )
    }
}

internal data class SelectionBarColors(
    val container: Color,
    val content: Color,
    val actionContent: Color,
    val deleteContent: Color,
)

internal fun selectionContrast(a: Color, b: Color): Float {
    val first = a.luminance() + 0.05f
    val second = b.luminance() + 0.05f
    return maxOf(first, second) / minOf(first, second)
}

/** Preserve theme hues; use an opaque readable foreground for unusual custom palettes. */
internal fun readableSelectionContent(preferred: Color, background: Color): Color {
    val opaque = preferred.copy(alpha = 1f)
    if (selectionContrast(opaque, background) >= 4.5f) return opaque
    return if (selectionContrast(Color.Black, background) >= selectionContrast(Color.White, background))
        Color.Black else Color.White
}

internal fun selectionBarColors(
    scheme: ColorScheme,
    container: Color = Color.Unspecified,
    content: Color = scheme.onSurface,
): SelectionBarColors {
    // Keep the toolbar separate from list cards, including collapsed OLED roles.
    val preferred = if (container.isSpecified) container
        else lerp(scheme.surfaceContainerHighest, scheme.primary, 0.18f)
    val surface = separateSelectionSurface(preferred, scheme.surfaceContainerHighest)
    return SelectionBarColors(
        surface, readableSelectionContent(content, surface),
        readableSelectionContent(scheme.onSurfaceVariant, surface),
        readableSelectionContent(scheme.error, surface),
    )
}

private fun separateSelectionSurface(preferred: Color, background: Color): Color {
    val opaque = preferred.copy(alpha = 1f)
    if (selectionContrast(opaque, background) >= 1.25f) return opaque
    val edge = if (selectionContrast(Color.Black, background) >= selectionContrast(Color.White, background))
        Color.Black else Color.White
    for (step in 1..20) {
        val candidate = lerp(opaque, edge, step / 20f)
        if (selectionContrast(candidate, background) >= 1.25f) return candidate
    }
    return edge
}

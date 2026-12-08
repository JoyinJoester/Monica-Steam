package takagi.ru.monica.steam.foundation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LoadingIndicatorDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import takagi.ru.monica.steam.navigation.SteamDockStyle
import takagi.ru.monica.steam.navigation.liquidglass.ui.LocalSteamDesignStyle
import takagi.ru.monica.ui.LocalReduceAnimations

/** True when the app is using the Material 3 Expressive design style (as opposed to Liquid Glass). */
@Composable
internal fun isSteamExpressiveStyle(): Boolean =
    LocalSteamDesignStyle.current == SteamDockStyle.FIXED

/**
 * Connected M3E card corner shape for segmented list groups: generous outer
 * corners (24 dp) with crisp 6 dp inner corners between adjacent items.
 */
internal fun steamExpressiveSegmentedShape(
    index: Int,
    count: Int,
    outerRadius: Dp = 24.dp,
    innerRadius: Dp = 6.dp
): Shape {
    if (count <= 1) return RoundedCornerShape(outerRadius)
    return when (index) {
        0 -> RoundedCornerShape(
            topStart = outerRadius,
            topEnd = outerRadius,
            bottomStart = innerRadius,
            bottomEnd = innerRadius
        )
        count - 1 -> RoundedCornerShape(
            topStart = innerRadius,
            topEnd = innerRadius,
            bottomStart = outerRadius,
            bottomEnd = outerRadius
        )
        else -> RoundedCornerShape(innerRadius)
    }
}

/**
 * Official Material 3 Expressive morphing-polygon loading indicator.
 * Respects [LocalReduceAnimations] by freezing on the first polygon shape.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamExpressiveLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    size: Dp = 36.dp
) {
    if (LocalReduceAnimations.current) {
        LoadingIndicator(
            progress = { 0f },
            modifier = modifier.size(size),
            color = color,
            polygons = LoadingIndicatorDefaults.IndeterminateIndicatorPolygons
        )
    } else {
        LoadingIndicator(
            modifier = modifier.size(size),
            color = color
        )
    }
}

/**
 * Official Material 3 Expressive contained loading indicator for prominent
 * page-level or modal loading states.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamExpressiveContainedLoadingIndicator(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    indicatorColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 48.dp
) {
    if (LocalReduceAnimations.current) {
        ContainedLoadingIndicator(
            progress = { 0f },
            modifier = modifier.size(size),
            containerColor = containerColor,
            indicatorColor = indicatorColor,
            polygons = LoadingIndicatorDefaults.IndeterminateIndicatorPolygons
        )
    } else {
        ContainedLoadingIndicator(
            modifier = modifier.size(size),
            containerColor = containerColor,
            indicatorColor = indicatorColor
        )
    }
}

/**
 * Official Material 3 Expressive wavy linear progress bar (determinate or
 * indeterminate), cleanly falling back to a rounded flat bar when reduced
 * motion is requested.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamExpressiveLinearProgress(
    modifier: Modifier = Modifier,
    progress: (() -> Float)? = null,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    val reduceMotion = LocalReduceAnimations.current
    if (progress != null) {
        if (reduceMotion) {
            LinearProgressIndicator(
                progress = progress,
                modifier = modifier,
                color = color,
                trackColor = trackColor,
                strokeCap = StrokeCap.Round
            )
        } else {
            LinearWavyProgressIndicator(
                progress = progress,
                modifier = modifier,
                color = color,
                trackColor = trackColor
            )
        }
    } else {
        if (reduceMotion) {
            LinearProgressIndicator(
                modifier = modifier,
                color = color,
                trackColor = trackColor,
                strokeCap = StrokeCap.Round
            )
        } else {
            LinearWavyProgressIndicator(
                modifier = modifier,
                color = color,
                trackColor = trackColor
            )
        }
    }
}

/**
 * Geometric Material 3 Expressive icon badge powered by [MaterialShapes].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamExpressiveShapeBadge(
    icon: ImageVector,
    contentDescription: String? = null,
    modifier: Modifier = Modifier,
    polygon: RoundedPolygon = MaterialShapes.Cookie9Sided,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    size: Dp = 44.dp,
    iconSize: Dp = 22.dp
) {
    val shape = polygon.toShape()
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = contentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

/**
 * Expressive section header pairing an optional [MaterialShapes] micro-badge,
 * bold Google Sans Flex typography, optional count pill, and a compact tonal
 * action pill.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamExpressiveSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    polygon: RoundedPolygon = MaterialShapes.Cookie9Sided,
    badgeContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    badgeContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    countText: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    horizontalPadding: Dp = 16.dp
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (icon != null) {
            SteamExpressiveShapeBadge(
                icon = icon,
                polygon = polygon,
                containerColor = badgeContainerColor,
                contentColor = badgeContentColor,
                size = 34.dp,
                iconSize = 18.dp
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLargeEmphasized,
            color = colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!countText.isNullOrBlank()) {
            Surface(
                shape = CircleShape,
                color = colors.secondaryContainer,
                contentColor = colors.onSecondaryContainer
            ) {
                Text(
                    text = countText,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            FilledTonalButton(
                onClick = onAction,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.heightIn(min = 34.dp)
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    maxLines = 1
                )
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Responsive pill-button row that wraps cleanly at large font scales instead
 * of squeezing labels into multi-line capsules.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SteamExpressiveActionRow(
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 10.dp,
    verticalSpacing: Dp = 8.dp,
    content: @Composable () -> Unit
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
        verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        content()
    }
}

/**
 * Tonal M3E inline banner for recoverable notices and pagination/network errors.
 * Guarantees crisp foreground/container contrast in both light and dark themes.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamExpressiveInlineBanner(
    icon: ImageVector,
    message: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    isError: Boolean = false,
    actions: (@Composable () -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val containerColor = if (isError) colors.errorContainer else colors.surfaceContainerHigh
    val contentColor = if (isError) colors.onErrorContainer else colors.onSurface
    val badgeBg = if (isError) colors.error.copy(alpha = 0.16f) else colors.primaryContainer
    val badgeFg = if (isError) colors.onErrorContainer else colors.onPrimaryContainer

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeFg,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (!title.isNullOrBlank()) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = contentColor
                        )
                    }
                    Text(
                        text = message,
                        style = if (title.isNullOrBlank()) {
                            MaterialTheme.typography.bodyMediumEmphasized
                        } else {
                            MaterialTheme.typography.bodyMedium
                        },
                        color = if (title.isNullOrBlank()) contentColor else contentColor.copy(alpha = 0.88f)
                    )
                }
            }
            if (actions != null) {
                actions()
            }
        }
    }
}

package takagi.ru.monica.steam.library.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Date
import takagi.ru.monica.R
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveShapeBadge
import takagi.ru.monica.steam.library.SteamAchievement
import takagi.ru.monica.steam.library.steamAchievementImageUrls
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassRole
import takagi.ru.monica.steam.navigation.liquidglass.ui.steamGlassSurface
import takagi.ru.monica.steam.profile.SteamRemoteImageCache

/** One expressive achievement row shared by library details and personal statistics. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun AchievementItem(achievement: SteamAchievement, appId: Int = 0, compact: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    val concealed = achievement.hidden && !achievement.achieved
    val shape = RoundedCornerShape(22.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .then(
                if (compact) Modifier
                else Modifier.steamGlassSurface(shape, colors.surfaceContainerLow, SteamGlassRole.PANEL)
            )
            .testTag("achievement_row_${achievement.groupId}_${achievement.apiName}")
            .padding(if (compact) 4.dp else 14.dp)
            .heightIn(min = 68.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SteamAchievementIcon(achievement, appId, concealed)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (concealed) stringResource(R.string.steam_achievement_hidden) else achievement.displayName,
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = colors.onSurface,
                modifier = Modifier.testTag("achievement_title_${achievement.groupId}_${achievement.apiName}")
            )
            if (!concealed && achievement.description.isNotBlank()) {
                Text(
                    text = achievement.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
            if (achievement.archived) {
                Text(
                    text = stringResource(R.string.steam_achievement_archived),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
            achievement.unlockTimeSeconds?.let {
                Text(
                    text = stringResource(
                        R.string.steam_library_unlocked_at,
                        DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(it * 1000L))
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.primary
                )
            }
        }
        if (achievement.achieved) {
            SteamExpressiveShapeBadge(
                icon = Icons.Default.Check,
                polygon = MaterialShapes.SoftBurst,
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                size = 30.dp,
                iconSize = 16.dp
            )
        }
    }
}

@Composable
private fun SteamAchievementIcon(achievement: SteamAchievement, appId: Int, concealed: Boolean) {
    val context = LocalContext.current
    val urls = if (concealed) emptyList() else steamAchievementImageUrls(appId, achievement)
    val cache = remember(context) { SteamRemoteImageCache.get(context.applicationContext) }
    val image by produceState<ImageBitmap?>(null, urls) {
        value = urls.firstNotNullOfOrNull { cache.load(it)?.asImageBitmap() }
    }
    Surface(
        Modifier
            .size(56.dp)
            .testTag("achievement_icon_${achievement.groupId}_${achievement.apiName}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest
    ) {
        if (!concealed && image != null) {
            Image(
                requireNotNull(image),
                contentDescription = achievement.displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.EmojiEvents,
                    null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

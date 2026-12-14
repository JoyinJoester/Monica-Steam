package takagi.ru.monica.steam.foundation.ui

import takagi.ru.monica.ui.haptic.MonicaSwitch as Switch
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassModalBottomSheet as ModalBottomSheet
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import takagi.ru.monica.R

data class SteamLibraryPageSettings(
    val showHeroCard: Boolean = true,
    val showAchievementSyncCard: Boolean? = null
) {
    fun effectiveShowAchievementSyncCard(globalDefault: Boolean): Boolean =
        showAchievementSyncCard ?: globalDefault
}

data class SteamStorePageSettings(
    val showHints: Boolean? = null,
    val showTags: Boolean? = null
) {
    fun effectiveShowHints(globalDefault: Boolean): Boolean = showHints ?: globalDefault
    fun effectiveShowTags(globalDefault: Boolean): Boolean = showTags ?: globalDefault
}

data class SteamTokenPageSettings(
    val codeGroupingOverride: Boolean? = null
) {
    fun effectiveCodeGrouping(globalDefault: Boolean): Boolean =
        codeGroupingOverride ?: globalDefault
}

/**
 * Isolated per-page preferences. Writes only to each page's scoped keys so global
 * settings changes never clobber an explicit page-level preference.
 */
class SteamPageSettingsStore private constructor(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _library = MutableStateFlow(readLibrary())
    val library: StateFlow<SteamLibraryPageSettings> = _library.asStateFlow()

    private val _store = MutableStateFlow(readStore())
    val store: StateFlow<SteamStorePageSettings> = _store.asStateFlow()

    private val _token = MutableStateFlow(readToken())
    val token: StateFlow<SteamTokenPageSettings> = _token.asStateFlow()

    private fun readLibrary() = SteamLibraryPageSettings(
        showHeroCard = prefs.getBoolean(KEY_LIB_HERO, true),
        showAchievementSyncCard = readNullableBoolean(KEY_LIB_SYNC_CARD)
    )

    private fun readStore() = SteamStorePageSettings(
        showHints = readNullableBoolean(KEY_STORE_HINTS),
        showTags = readNullableBoolean(KEY_STORE_TAGS)
    )

    private fun readToken() = SteamTokenPageSettings(
        codeGroupingOverride = readNullableBoolean(KEY_TOKEN_GROUPING)
    )

    private fun readNullableBoolean(key: String): Boolean? =
        if (prefs.contains(key)) prefs.getBoolean(key, true) else null

    fun setLibraryShowHeroCard(show: Boolean) {
        prefs.edit().putBoolean(KEY_LIB_HERO, show).apply()
        _library.value = readLibrary()
    }

    fun setLibraryShowAchievementSyncCard(show: Boolean) {
        prefs.edit().putBoolean(KEY_LIB_SYNC_CARD, show).apply()
        _library.value = readLibrary()
    }

    fun resetLibrary() {
        prefs.edit()
            .remove(KEY_LIB_HERO)
            .remove(KEY_LIB_SYNC_CARD)
            .apply()
        _library.value = readLibrary()
    }

    fun setStoreShowHints(show: Boolean) {
        prefs.edit().putBoolean(KEY_STORE_HINTS, show).apply()
        _store.value = readStore()
    }

    fun setStoreShowTags(show: Boolean) {
        prefs.edit().putBoolean(KEY_STORE_TAGS, show).apply()
        _store.value = readStore()
    }

    fun resetStore() {
        prefs.edit()
            .remove(KEY_STORE_HINTS)
            .remove(KEY_STORE_TAGS)
            .apply()
        _store.value = readStore()
    }

    fun setTokenCodeGrouping(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_TOKEN_GROUPING, enabled).apply()
        _token.value = readToken()
    }

    fun resetToken() {
        prefs.edit().remove(KEY_TOKEN_GROUPING).apply()
        _token.value = readToken()
    }

    companion object {
        private const val PREFS_NAME = "monica_steam_per_page_settings"
        private const val KEY_LIB_HERO = "library_show_hero_card"
        private const val KEY_LIB_SYNC_CARD = "library_show_sync_card"
        private const val KEY_STORE_HINTS = "store_show_hints"
        private const val KEY_STORE_TAGS = "store_show_tags"
        private const val KEY_TOKEN_GROUPING = "token_code_grouping"

        @Volatile
        private var instance: SteamPageSettingsStore? = null

        fun get(context: Context): SteamPageSettingsStore =
            instance ?: synchronized(this) {
                instance ?: SteamPageSettingsStore(context).also { instance = it }
            }
    }
}

@Composable
internal fun rememberSteamPageSettingsStore(): SteamPageSettingsStore {
    val context = LocalContext.current
    return remember(context) { SteamPageSettingsStore.get(context) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SteamLibraryPageSettingsSheet(
    globalShowSyncCard: Boolean,
    onDismiss: () -> Unit,
    onOpenGlobalSettings: () -> Unit
) {
    val store = rememberSteamPageSettingsStore()
    val state by store.library.collectAsState()
    SteamPageSettingsSheetShell(
        title = stringResource(R.string.steam_page_settings_title),
        onDismiss = onDismiss,
        onReset = store::resetLibrary,
        onOpenGlobalSettings = {
            onDismiss()
            onOpenGlobalSettings()
        }
    ) {
        PageSettingSwitchRow(
            icon = Icons.Default.AccountBox,
            title = stringResource(R.string.steam_page_settings_library_hero_title),
            description = stringResource(R.string.steam_page_settings_library_hero_desc),
            checked = state.showHeroCard,
            onCheckedChange = store::setLibraryShowHeroCard
        )
        PageSettingSwitchRow(
            icon = Icons.Default.Sync,
            title = stringResource(R.string.steam_page_settings_library_sync_card_title),
            description = stringResource(R.string.steam_page_settings_library_sync_card_desc),
            checked = state.effectiveShowAchievementSyncCard(globalShowSyncCard),
            onCheckedChange = store::setLibraryShowAchievementSyncCard
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SteamStorePageSettingsSheet(
    globalShowHints: Boolean,
    globalShowTags: Boolean,
    onDismiss: () -> Unit,
    onOpenGlobalSettings: () -> Unit
) {
    val store = rememberSteamPageSettingsStore()
    val state by store.store.collectAsState()
    SteamPageSettingsSheetShell(
        title = stringResource(R.string.steam_page_settings_title),
        onDismiss = onDismiss,
        onReset = store::resetStore,
        onOpenGlobalSettings = {
            onDismiss()
            onOpenGlobalSettings()
        }
    ) {
        PageSettingSwitchRow(
            icon = Icons.Default.TipsAndUpdates,
            title = stringResource(R.string.steam_page_settings_store_hints_title),
            description = stringResource(R.string.steam_page_settings_store_hints_desc),
            checked = state.effectiveShowHints(globalShowHints),
            onCheckedChange = store::setStoreShowHints
        )
        PageSettingSwitchRow(
            icon = Icons.Default.Label,
            title = stringResource(R.string.steam_page_settings_store_tags_title),
            description = stringResource(R.string.steam_page_settings_store_tags_desc),
            checked = state.effectiveShowTags(globalShowTags),
            onCheckedChange = store::setStoreShowTags
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SteamTokenPageSettingsSheet(
    globalCodeGrouping: Boolean,
    onDismiss: () -> Unit,
    onOpenGlobalSettings: () -> Unit
) {
    val store = rememberSteamPageSettingsStore()
    val state by store.token.collectAsState()
    SteamPageSettingsSheetShell(
        title = stringResource(R.string.steam_page_settings_title),
        onDismiss = onDismiss,
        onReset = store::resetToken,
        onOpenGlobalSettings = {
            onDismiss()
            onOpenGlobalSettings()
        }
    ) {
        PageSettingSwitchRow(
            icon = Icons.Default.SpaceBar,
            title = stringResource(R.string.steam_page_settings_token_grouping_title),
            description = stringResource(R.string.steam_page_settings_token_grouping_desc),
            checked = state.effectiveCodeGrouping(globalCodeGrouping),
            onCheckedChange = store::setTokenCodeGrouping
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SteamPageSettingsSheetShell(
    title: String,
    onDismiss: () -> Unit,
    onReset: () -> Unit,
    onOpenGlobalSettings: () -> Unit,
    content: @Composable () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.steam_page_settings_scope_note),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.steam_page_settings_reset), maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onOpenGlobalSettings,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Settings, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.steam_page_settings_open_global), maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun PageSettingSwitchRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        onClick = takagi.ru.monica.ui.haptic.switchClick(checked, onCheckedChange = onCheckedChange),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

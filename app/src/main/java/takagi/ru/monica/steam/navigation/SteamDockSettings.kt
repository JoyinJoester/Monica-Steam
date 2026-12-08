package takagi.ru.monica.steam.navigation

import android.content.Context
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.math.abs

enum class SteamDockStyle {
    FIXED,
    LIQUID_GLASS;

    companion object {
        fun fromStoredValue(value: String?): SteamDockStyle =
            entries.firstOrNull { it.name == value } ?: FIXED
    }
}

enum class SteamDockTab {
    TOKEN,
    LIBRARY,
    STORE,
    CHAT,
    ME,
    SETTINGS,
    NEWS,
    NOTIFICATIONS,
    CONFIRMATIONS,
    WISHLIST,
    INVENTORY,
    PROFILE,
    ACTIVITY,
    MARKET,
    COMMUNITY;

    companion object {
        const val MIN_ACTIVE_TABS = 2
        const val MAX_ACTIVE_TABS = 5

        val DEFAULT_ORDER: List<SteamDockTab> = listOf(STORE, LIBRARY, CHAT)
        val LIQUID_GLASS_DEFAULT_ORDER: List<SteamDockTab> =
            listOf(STORE, LIBRARY, CHAT, TOKEN, SETTINGS)
        val FIXED_DEFAULT_ORDER: List<SteamDockTab> =
            listOf(STORE, LIBRARY, CHAT, TOKEN, SETTINGS)

        /** Recommended default Dock tabs for fresh installations featuring the Me hub. */
        val RECOMMENDED_DEFAULT_ORDER: List<SteamDockTab> =
            listOf(STORE, LIBRARY, CHAT, TOKEN, ME)

        val ALL_SELECTABLE_DESTINATIONS: List<SteamDockTab> = listOf(
            STORE,
            LIBRARY,
            CHAT,
            TOKEN,
            ME,
            NEWS,
            NOTIFICATIONS,
            CONFIRMATIONS,
            WISHLIST,
            INVENTORY,
            PROFILE,
            ACTIVITY,
            MARKET,
            COMMUNITY,
            SETTINGS
        )

        fun sanitizeOrder(order: List<SteamDockTab>): List<SteamDockTab> {
            return order.distinct().filter { it in DEFAULT_ORDER }
        }

        fun completeOrder(order: List<SteamDockTab>): List<SteamDockTab> {
            val result = sanitizeOrder(order).toMutableList()
            DEFAULT_ORDER.forEach { tab -> if (tab !in result) result += tab }
            return result
        }

        fun sanitizeLiquidGlassOrder(order: List<SteamDockTab>): List<SteamDockTab> {
            return order.distinct().filter { it in LIQUID_GLASS_DEFAULT_ORDER }
        }

        fun completeLiquidGlassOrder(order: List<SteamDockTab>): List<SteamDockTab> {
            val result = sanitizeLiquidGlassOrder(order).toMutableList()
            LIQUID_GLASS_DEFAULT_ORDER.forEach { tab -> if (tab !in result) result += tab }
            return result
        }

        fun sanitizeFixedOrder(order: List<SteamDockTab>): List<SteamDockTab> {
            return order.distinct().filter { it in FIXED_DEFAULT_ORDER }
        }

        fun completeFixedOrder(order: List<SteamDockTab>): List<SteamDockTab> {
            val result = sanitizeFixedOrder(order).toMutableList()
            FIXED_DEFAULT_ORDER.forEach { tab -> if (tab !in result) result += tab }
            return result
        }

        /**
         * Normalizes a user-configured Dock selection across all selectable destinations,
         * preserving custom order and bounding count to [MIN_ACTIVE_TABS]..[MAX_ACTIVE_TABS].
         */
        fun normalizeActiveOrder(
            order: List<SteamDockTab>,
            fallback: List<SteamDockTab> = RECOMMENDED_DEFAULT_ORDER
        ): List<SteamDockTab> {
            val distinct = order.distinct().take(MAX_ACTIVE_TABS)
            if (distinct.size >= MIN_ACTIVE_TABS) return distinct
            val filled = distinct.toMutableList()
            for (candidate in fallback) {
                if (filled.size >= MIN_ACTIVE_TABS) break
                if (candidate !in filled) filled += candidate
            }
            return filled
        }
    }
}

data class SteamDockConfiguration(
    val style: SteamDockStyle,
    val liquidGlassOrder: List<SteamDockTab>,
    val fixedOrder: List<SteamDockTab>,
    val m3eFloatingDock: Boolean = false,
    val m3eBlurEnabled: Boolean = true
)

internal val LocalSteamM3eFloatingDock = staticCompositionLocalOf { false }
internal val LocalSteamM3eBlurEnabled = staticCompositionLocalOf { true }

private val LEGACY_DEFAULT_DOCK_ORDER = listOf(
    SteamDockTab.LIBRARY,
    SteamDockTab.STORE,
    SteamDockTab.SETTINGS
)

/** Keeps custom orders while migrating the order used by pre-swipe builds. */
internal fun resolveStoredDockOrder(
    stored: List<SteamDockTab>,
    chatMigrationComplete: Boolean = false
): List<SteamDockTab> {
    val normalized = if (stored.distinct() == LEGACY_DEFAULT_DOCK_ORDER) {
        listOf(SteamDockTab.STORE, SteamDockTab.LIBRARY)
    } else {
        SteamDockTab.sanitizeOrder(stored)
    }
    if (chatMigrationComplete || SteamDockTab.CHAT in normalized) return normalized
    return normalized.toMutableList().apply {
        add(SteamDockTab.CHAT)
    }
}

internal fun dockSwipeTarget(
    order: List<SteamDockTab>,
    selected: SteamDockTab,
    totalDragPx: Float,
    thresholdPx: Float
): SteamDockTab? {
    if (thresholdPx <= 0f || abs(totalDragPx) < thresholdPx) return null
    val tabs = SteamDockTab.sanitizeOrder(order)
        .filterNot { it == SteamDockTab.TOKEN }
    if (tabs.isEmpty()) return null

    val selectedIndex = tabs.indexOf(selected)
    val targetIndex = when {
        selectedIndex < 0 && totalDragPx < 0f -> 0
        selectedIndex < 0 -> tabs.lastIndex
        totalDragPx < 0f -> selectedIndex + 1
        else -> selectedIndex - 1
    }
    return tabs.getOrNull(targetIndex)
}

internal fun dockActiveSwipeTarget(
    order: List<SteamDockTab>,
    selected: SteamDockTab,
    totalDragPx: Float,
    thresholdPx: Float
): SteamDockTab? {
    if (thresholdPx <= 0f || abs(totalDragPx) < thresholdPx) return null
    val tabs = SteamDockTab.normalizeActiveOrder(order)
    val selectedIndex = tabs.indexOf(selected)
    if (selectedIndex < 0) return null
    val targetIndex = if (totalDragPx < 0f) selectedIndex + 1 else selectedIndex - 1
    return tabs.getOrNull(targetIndex)
}

internal fun reorderDockOrder(
    order: List<SteamDockTab>,
    fromIndex: Int,
    toIndex: Int
): List<SteamDockTab> {
    val sanitized = SteamDockTab.sanitizeOrder(order)
    if (fromIndex !in sanitized.indices || toIndex !in sanitized.indices) return sanitized
    if (fromIndex == toIndex) return sanitized
    return sanitized.toMutableList().apply {
        add(toIndex, removeAt(fromIndex))
    }
}

internal fun reorderLiquidGlassDockOrder(
    order: List<SteamDockTab>,
    fromIndex: Int,
    toIndex: Int
): List<SteamDockTab> {
    val completed = SteamDockTab.completeLiquidGlassOrder(order)
    if (fromIndex !in completed.indices || toIndex !in completed.indices) return completed
    if (fromIndex == toIndex) return completed
    return completed.toMutableList().apply {
        add(toIndex, removeAt(fromIndex))
    }
}

internal fun reorderFixedDockOrder(
    order: List<SteamDockTab>,
    fromIndex: Int,
    toIndex: Int
): List<SteamDockTab> {
    val completed = SteamDockTab.completeFixedOrder(order)
    if (fromIndex !in completed.indices || toIndex !in completed.indices) return completed
    if (fromIndex == toIndex) return completed
    return completed.toMutableList().apply {
        add(toIndex, removeAt(fromIndex))
    }
}

internal fun reorderActiveDockOrder(
    order: List<SteamDockTab>,
    fromIndex: Int,
    toIndex: Int
): List<SteamDockTab> {
    val normalized = SteamDockTab.normalizeActiveOrder(order)
    if (fromIndex !in normalized.indices || toIndex !in normalized.indices) return normalized
    if (fromIndex == toIndex) return normalized
    return normalized.toMutableList().apply {
        add(toIndex, removeAt(fromIndex))
    }
}

private val Context.steamDockDataStore by preferencesDataStore(name = "monica_steam_dock")

class SteamDockPreferences internal constructor(private val dataStore: DataStore<Preferences>) {
    constructor(context: Context) : this(context.applicationContext.steamDockDataStore)

    val configuration: Flow<SteamDockConfiguration> = dataStore.data.map { preferences ->
        val storedM3eOrder = preferences[ORDER_KEY]
        val legacyOrder = if (storedM3eOrder == null) {
            SteamDockTab.DEFAULT_ORDER
        } else {
            resolveStoredDockOrder(
                stored = storedM3eOrder.parseDockTabs(),
                chatMigrationComplete = preferences[CHAT_MIGRATION_KEY] == true
            )
        }
        val storedGlass = preferences[LIQUID_GLASS_ORDER_KEY]?.parseDockTabs()
        val storedFixed = preferences[FIXED_ORDER_KEY]?.parseDockTabs()

        val resolvedGlass = when {
            !storedGlass.isNullOrEmpty() -> SteamDockTab.normalizeActiveOrder(
                storedGlass,
                fallback = SteamDockTab.RECOMMENDED_DEFAULT_ORDER
            )
            else -> SteamDockTab.RECOMMENDED_DEFAULT_ORDER
        }
        val resolvedFixed = when {
            !storedFixed.isNullOrEmpty() -> SteamDockTab.normalizeActiveOrder(
                storedFixed,
                fallback = SteamDockTab.RECOMMENDED_DEFAULT_ORDER
            )
            storedM3eOrder != null -> SteamDockTab.normalizeActiveOrder(
                resolveFixedDockOrder(stored = null, legacyOrder = legacyOrder),
                fallback = SteamDockTab.RECOMMENDED_DEFAULT_ORDER
            )
            else -> SteamDockTab.RECOMMENDED_DEFAULT_ORDER
        }

        SteamDockConfiguration(
            style = SteamDockStyle.fromStoredValue(preferences[STYLE_KEY]),
            liquidGlassOrder = resolvedGlass,
            fixedOrder = resolvedFixed,
            m3eFloatingDock = preferences[M3E_FLOATING_DOCK_KEY] == true,
            m3eBlurEnabled = preferences[M3E_BLUR_ENABLED_KEY] ?: true
        )
    }

    val style: Flow<SteamDockStyle> = configuration.map { it.style }
    val liquidGlassOrder: Flow<List<SteamDockTab>> =
        configuration.map { it.liquidGlassOrder }
    val fixedOrder: Flow<List<SteamDockTab>> =
        configuration.map { it.fixedOrder }

    suspend fun updateStyle(style: SteamDockStyle) {
        dataStore.edit { preferences ->
            preferences[STYLE_KEY] = style.name
        }
    }

    suspend fun updateLiquidGlassOrder(order: List<SteamDockTab>) {
        val normalized = SteamDockTab.normalizeActiveOrder(order)
        dataStore.edit { preferences ->
            preferences[LIQUID_GLASS_ORDER_KEY] = normalized.joinToString(",") { it.name }
        }
    }

    suspend fun updateFixedOrder(order: List<SteamDockTab>) {
        val normalized = SteamDockTab.normalizeActiveOrder(order)
        dataStore.edit { preferences ->
            preferences[FIXED_ORDER_KEY] = normalized.joinToString(",") { it.name }
        }
    }

    suspend fun updateM3eFloatingDock(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[M3E_FLOATING_DOCK_KEY] = enabled
        }
    }

    suspend fun updateM3eBlurEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[M3E_BLUR_ENABLED_KEY] = enabled
        }
    }

    private companion object {
        val STYLE_KEY = stringPreferencesKey("dock_style")
        val ORDER_KEY = stringPreferencesKey("dock_order")
        val LIQUID_GLASS_ORDER_KEY = stringPreferencesKey("liquid_glass_dock_order")
        val FIXED_ORDER_KEY = stringPreferencesKey("fixed_dock_order")
        val CHAT_MIGRATION_KEY = booleanPreferencesKey("chat_tab_migrated")
        val M3E_FLOATING_DOCK_KEY = booleanPreferencesKey("m3e_floating_dock")
        val M3E_BLUR_ENABLED_KEY = booleanPreferencesKey("m3e_blur_enabled")
    }
}

/** Preserve existing fixed orders; otherwise carry the old toolbar order into all five tabs. */
internal fun resolveFixedDockOrder(
    stored: List<SteamDockTab>?,
    legacyOrder: List<SteamDockTab>
): List<SteamDockTab> = SteamDockTab.completeFixedOrder(stored ?: legacyOrder)

private fun String?.parseDockTabs(): List<SteamDockTab> =
    this
        ?.split(',')
        ?.mapNotNull { value -> runCatching { SteamDockTab.valueOf(value) }.getOrNull() }
        .orEmpty()

package takagi.ru.monica.steam.navigation

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test
import takagi.ru.monica.steam.foundation.ui.SteamPageSettingsStore

class SteamPageSettingsIssue17Test {
    @Test fun explicitPageSettingsSurviveGlobalDefaultsAndOtherPageResets() {
        val store = SteamPageSettingsStore.get(InstrumentationRegistry.getInstrumentation().targetContext)
        try {
            store.setLibraryShowAchievementSyncCard(false)
            store.setStoreShowHints(false)
            store.setStoreShowTags(true)
            store.setTokenCodeGrouping(true)
            assertEquals(false, store.library.value.effectiveShowAchievementSyncCard(true))
            assertEquals(false, store.store.value.effectiveShowHints(true))
            assertEquals(true, store.store.value.effectiveShowTags(false))
            assertEquals(true, store.token.value.effectiveCodeGrouping(false))
            store.resetLibrary()
            assertEquals(true, store.library.value.effectiveShowAchievementSyncCard(true))
            assertEquals(false, store.store.value.effectiveShowHints(true))
            assertEquals(true, store.token.value.effectiveCodeGrouping(false))
            store.resetStore()
            assertEquals(true, store.store.value.effectiveShowHints(true))
            assertEquals(false, store.store.value.effectiveShowTags(false))
            assertEquals(true, store.token.value.effectiveCodeGrouping(false))
        } finally {
            store.resetLibrary()
            store.resetStore()
            store.resetToken()
        }
    }
}

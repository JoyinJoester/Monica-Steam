package takagi.ru.monica

import org.junit.Assert.assertEquals
import org.junit.Test
import takagi.ru.monica.steam.navigation.SteamDockTab

class MonicaSteamNavigationTest {
    @Test
    fun everyConfiguredDestinationCanBeTheColdStartPage() {
        SteamDockTab.entries.forEach { tab ->
            assertEquals(if (tab == SteamDockTab.TOKEN) "STEAM" else tab.name,
                initialSteamDockPage(listOf(tab, SteamDockTab.ME)))
        }
    }

    @Test
    fun firstDockItemControlsInitialPage() {
        assertEquals("STORE", initialSteamDockPage(listOf(SteamDockTab.STORE, SteamDockTab.TOKEN)))
        assertEquals("LIBRARY", initialSteamDockPage(listOf(SteamDockTab.LIBRARY, SteamDockTab.SETTINGS)))
        assertEquals("CHAT", initialSteamDockPage(listOf(SteamDockTab.CHAT)))
        assertEquals("STEAM", initialSteamDockPage(emptyList()))
    }
}

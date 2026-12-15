package takagi.ru.monica.steam.settings

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SteamSettingsScrollStateGuardTest {
    @Test
    fun settingsRootOwnsScrollStateAcrossChildPageNavigation() {
        val steamSettings = projectFile(
            "app/src/main/java/takagi/ru/monica/ui/screens/MonicaSteamSettingsScreen.kt"
        ).readText()
        val sharedHost = projectFile(
            "app/src/main/java/takagi/ru/monica/ui/screens/MonicaSteamSharedSettingsHost.kt"
        ).readText()
        val settingsScreen = projectFile(
            "app/src/main/java/takagi/ru/monica/ui/screens/SettingsScreen.kt"
        ).readText()

        assertTrue(steamSettings.contains("val settingsScrollState = rememberScrollState()"))
        assertTrue(settingsScreen.contains(".verticalScroll(if (searchOpen) searchScrollState else scrollState)"))
        assertFalse(steamSettings.contains("val connectivityScrollState = rememberScrollState()"))
        assertFalse(steamSettings.contains("appSupportScrollState"))
        listOf("dataManagement", "appearance", "steamFeatures", "navigation").forEach { page ->
            assertTrue(steamSettings.contains("val ${page}ScrollState = rememberScrollState()"))
            assertTrue(steamSettings.contains("scrollState = ${page}ScrollState"))
        }
        assertTrue(steamSettings.contains("scrollState = settingsScrollState"))
        assertTrue(sharedHost.contains("scrollState: ScrollState"))
        assertTrue(sharedHost.contains("scrollState = scrollState"))
        assertTrue(settingsScreen.contains("scrollState: ScrollState = rememberScrollState()"))
        assertFalse(settingsScreen.contains("val scrollState = rememberScrollState()"))
    }

    private fun projectFile(path: String): File {
        var directory = File(requireNotNull(System.getProperty("user.dir"))).canonicalFile
        while (directory.parentFile != null && !File(directory, "settings.gradle").exists()) {
            directory = requireNotNull(directory.parentFile)
        }
        return File(directory, path)
    }
}

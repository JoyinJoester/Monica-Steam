package takagi.ru.monica.steam.backup

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SteamStandaloneDataBoundaryTest {
    @Test
    fun standaloneSettingsExposeFullThemeSelection() {
        val activity = projectFile(
            "app/src/main/java/takagi/ru/monica/MonicaSteamActivity.kt"
        ).readText()
        val settings = projectFile(
            "app/src/main/java/takagi/ru/monica/ui/screens/MonicaSteamSettingsScreen.kt"
        ).readText()
        val buildScript = projectFile("app/build.gradle").readText()

        assertTrue(activity.contains("SettingsViewModel(settingsManager)"))
        assertTrue(settings.contains("ColorSchemeSelectionScreen("))
        assertTrue(settings.contains("CustomColorSettingsScreen("))
        assertTrue(settings.contains("onNavigateToCustomColors = { child = SteamSettingsChild.CUSTOM_COLORS }"))
        assertTrue(buildScript.contains("implementation libs.material"))
        assertFalse(buildScript.contains("compileOnly libs.material"))
    }

    @Test
    fun standaloneWebDavReusesMonicaFlowButLimitsPayloadToMaFiles() {
        val maFileScreen = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/backup/ui/SteamMaFileTransferScreen.kt"
        ).readText()
        val activity = projectFile(
            "app/src/main/java/takagi/ru/monica/MonicaSteamActivity.kt"
        ).readText()
        val webDavScreen = projectFile(
            "app/src/main/java/takagi/ru/monica/ui/screens/WebDavBackupScreen.kt"
        ).readText()
        val webDavHelper = projectFile(
            "app/src/main/java/takagi/ru/monica/utils/WebDavHelper.kt"
        ).readText()
        val manifest = projectFile("app/src/main/AndroidManifest.xml").readText()
        val buildScript = projectFile("app/build.gradle").readText()
        val settings = projectFile(
            "app/src/main/java/takagi/ru/monica/ui/screens/MonicaSteamSharedSettingsHost.kt"
        ).readText()
        val worker = projectFile(
            "app/src/main/java/takagi/ru/monica/workers/AutoBackupWorker.kt"
        ).readText()

        assertTrue(maFileScreen.contains("SteamMaFileZipCodec"))
        assertFalse(maFileScreen.contains("WebDav"))
        assertTrue(activity.contains("WebDavBackupScreen("))
        assertTrue(activity.contains("MonicaSteamPage.WEBDAV_BACKUP"))
        assertTrue(activity.contains("steamMaFileOnly = true"))
        assertTrue(webDavScreen.contains("createAndUploadBackup"))
        assertTrue(webDavScreen.contains("downloadAndRestoreBackup"))
        assertTrue(webDavScreen.contains("AutoBackupManager"))
        assertTrue(webDavScreen.contains("if (!steamMaFileOnly)"))
        assertTrue(webDavScreen.contains("showPasswordPicker && !steamMaFileOnly"))
        assertTrue(webDavScreen.contains("BackupContentScope.STEAM_MAFILE_ONLY"))
        assertTrue(webDavHelper.contains("STEAM_MAFILE_BACKUP_DIR"))
        assertTrue(webDavHelper.contains("createSteamMaFileBackups"))
        assertTrue(webDavHelper.contains("contentScope == BackupContentScope.STEAM_MAFILE_ONLY"))
        assertTrue(worker.contains("KEY_STEAM_MAFILE_ONLY"))
        assertTrue(worker.contains("BackupPreferences.steamMaFileOnly()"))
        assertFalse(manifest.contains("androidx.work.WorkManagerInitializer\"\n                tools:node=\"remove"))
        assertFalse(manifest.contains("SystemJobService\" tools:node=\"remove"))
        assertTrue(buildScript.contains("implementation libs.androidx.work.runtime.ktx"))
        assertFalse(buildScript.contains("compileOnly libs.androidx.work.runtime.ktx"))
        assertTrue(settings.contains("onNavigateToSteamBackup = onOpenMaFileTransfer"))
        assertTrue(settings.contains("onNavigateToWebDavBackup = onOpenWebDavBackup"))
        assertTrue(activity.contains("onOpenMaFileTransfer ="))
        assertTrue(activity.contains("onOpenWebDavBackup ="))
    }

    @Test
    fun standaloneMdbxRouteSupportsLocalWebDavAndOneDrive() {
        val activity = projectFile(
            "app/src/main/java/takagi/ru/monica/MonicaSteamActivity.kt"
        ).readText()
        val manager = projectFile(
            "app/src/main/java/takagi/ru/monica/ui/screens/MdbxManagerScreen.kt"
        ).readText()
        val steamScreen = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/token/ui/SteamScreen.kt"
        ).readText()

        assertTrue(activity.contains("localOnly = false"))
        assertTrue(activity.contains("MdbxLocalCreateScreen("))
        assertTrue(activity.contains("MdbxLocalOpenScreen("))
        assertTrue(activity.contains("MdbxWebDavCreateScreen("))
        assertTrue(activity.contains("MdbxWebDavOpenScreen("))
        assertTrue(activity.contains("MdbxOneDriveCreateScreen("))
        assertTrue(activity.contains("MdbxOneDriveOpenScreen("))
        assertTrue(activity.contains("oneDriveEnabled = true"))
        assertTrue(manager.contains("showWebDavSource = !localOnly"))
        assertTrue(manager.contains("showOneDriveSource = !localOnly && oneDriveEnabled"))
        assertTrue(steamScreen.contains("MdbxSourceType.LOCAL_INTERNAL"))
        assertTrue(steamScreen.contains("MdbxSourceType.LOCAL_EXTERNAL"))
        assertTrue(steamScreen.contains("MdbxSourceType.REMOTE_WEBDAV"))
        assertTrue(steamScreen.contains("MdbxSourceType.REMOTE_ONEDRIVE"))
    }

    @Test
    fun standaloneMdbxShipsItsRuntimeParser() {
        val buildScript = projectFile("app/build.gradle").readText()

        assertTrue(buildScript.contains("implementation 'app.keemobile:kotpass:0.10.0'"))
        assertFalse(buildScript.contains("compileOnly 'app.keemobile:kotpass:0.10.0'"))
    }

    private fun projectFile(path: String): File {
        var dir = File(requireNotNull(System.getProperty("user.dir"))).canonicalFile
        while (
            dir.parentFile != null &&
            !File(dir, "settings.gradle").exists() &&
            !File(dir, "settings.gradle.kts").exists()
        ) {
            dir = dir.parentFile!!.canonicalFile
        }
        return File(dir, path)
    }
}

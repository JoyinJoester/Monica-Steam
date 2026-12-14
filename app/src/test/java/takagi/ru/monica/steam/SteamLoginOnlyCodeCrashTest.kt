package takagi.ru.monica.steam

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class SteamLoginOnlyCodeCrashTest {
    @Test
    fun viewModelDoesNotGenerateCodesForAccountsWithoutAuthenticatorSecrets() {
        val source = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/token/presentation/SteamViewModel.kt"
        ).readText()
        val screen = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/token/ui/SteamScreen.kt"
        ).readText()
        assertTrue(!source.contains("SteamTotp.generateAuthCode("))
        assertTrue(screen.contains("uiState.accounts.filter { it.hasAuthenticatorCode }"))
    }

    private fun projectFile(path: String): File {
        var directory = File(requireNotNull(System.getProperty("user.dir"))).canonicalFile
        while (
            directory.parentFile != null &&
            !File(directory, "settings.gradle").exists() &&
            !File(directory, "settings.gradle.kts").exists()
        ) {
            directory = directory.parentFile!!.canonicalFile
        }
        return File(directory, path)
    }
}

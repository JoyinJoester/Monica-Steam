package takagi.ru.monica.steam

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SteamAccountSwitcherIntegrationGuardTest {
    @Test
    fun publicAccountSwitchersExposeTheExistingAddAccountFlow() {
        val switcher = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/foundation/ui/SteamAccountSwitcherSheet.kt"
        ).readText()
        val token = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/token/ui/SteamScreen.kt"
        ).readText()
        val activity = projectFile(
            "app/src/main/java/takagi/ru/monica/MonicaSteamActivity.kt"
        ).readText()
        val switcherHosts = listOf(
            "app/src/main/java/takagi/ru/monica/steam/community/ui/SteamCommunityScreen.kt",
            "app/src/main/java/takagi/ru/monica/steam/friends/chat/ui/SteamChatScreenDialogs.kt",
            "app/src/main/java/takagi/ru/monica/steam/library/ui/SteamLibraryScreen.kt",
            "app/src/main/java/takagi/ru/monica/steam/store/freebie/ui/SteamFreebieScreen.kt",
            "app/src/main/java/takagi/ru/monica/steam/store/ui/SteamStoreScreen.kt"
        ).map { projectFile(it).readText() }
        val addAccountCard = switcher.substringAfter("SteamSheetFooter {").substringBefore("private fun SteamSwitcherAccountCard(")

        assertTrue(switcher.contains("onAddAccount: () -> Unit"))
        assertTrue(switcher.contains("SteamSwitcherAccountCard("))
        assertTrue(switcher.contains("SteamSheetFooter {"))
        assertTrue(switcher.contains("private fun SteamSwitcherCard("))
        assertTrue(addAccountCard.contains("Icons.Default.PersonAdd"))
        assertTrue(addAccountCard.contains("R.string.steam_add_account_title"))
        assertTrue(switcher.contains("filterSteamAccounts(accounts, query)"))
        assertTrue(switcher.contains("heightIn(min = 80.dp)"))
        assertTrue(switcher.contains("steamSheetRowShape(index, visibleAccounts.size)"))
        assertFalse(addAccountCard.contains("ListItem("))
        assertTrue(switcher.indexOf("onDismiss()") < switcher.lastIndexOf("onAddAccount()"))
        switcherHosts.forEach { source ->
            assertTrue(source.contains("onAddSteamAccount"))
            assertTrue(source.contains("onAddAccount = onAddSteamAccount"))
        }

        assertTrue(token.contains("openAddAccountOnEntry: Boolean = false"))
        assertTrue(token.contains("LaunchedEffect(openAddAccountOnEntry, pageActive)"))
        assertTrue(token.contains("onAddAccountEntryConsumed()"))
        assertTrue(activity.contains("pendingAddSteamAccount"))
        assertTrue(activity.contains("openAddAccountOnEntry = pendingAddSteamAccount"))
        assertTrue(activity.contains("onAddAccountEntryConsumed = {"))
        assertEquals(
            8,
            Regex("onAddSteamAccount = ::openSteamAccountAddition")
                .findAll(activity)
                .count()
        )
    }

    private fun projectFile(path: String): File {
        var directory = File(requireNotNull(System.getProperty("user.dir"))).canonicalFile
        while (
            directory.parentFile != null &&
            !File(directory, "settings.gradle").exists() &&
            !File(directory, "settings.gradle.kts").exists()
        ) {
            directory = directory.parentFile!!
        }
        return File(directory, path)
    }
}

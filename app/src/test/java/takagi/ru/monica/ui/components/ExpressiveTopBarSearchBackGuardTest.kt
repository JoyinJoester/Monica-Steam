package takagi.ru.monica.ui.components

import java.io.File
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressiveTopBarSearchBackGuardTest {
    @Test
    fun expandedSearchConsumesBackAndReturnsToTheCollapsedState() {
        val source = projectFile(
            "app/src/main/java/takagi/ru/monica/ui/components/ExpressiveTopBar.kt"
        ).readText()
        val close = source.substringAfter("fun closeSearch() {").substringBefore("BackHandler(enabled")
        val handler = source
            .substringAfter("BackHandler(enabled = isSearchExpanded && windowFocused && searchBackEnabled)")
            .substringBefore("val searchInteractionSource")

        assertTrue(handler.contains("if (imeVisible)"))
        assertTrue(handler.contains("keyboardController?.hide()"))
        assertTrue(handler.contains("closeSearch()"))
        assertTrue(close.contains("onSearchExpandedChange(false)"))
        assertTrue(close.contains("onSearchQueryChange(\"\")"))
        assertTrue(close.contains("focusManager.clearFocus(force = true)"))
    }

    private fun projectFile(path: String): File {
        var directory = File(requireNotNull(System.getProperty("user.dir"))).canonicalFile
        while (
            directory.parentFile != null &&
            !File(directory, "settings.gradle").exists() &&
            !File(directory, "settings.gradle.kts").exists()
        ) {
            directory = requireNotNull(directory.parentFile)
        }
        return File(directory, path)
    }
}

package takagi.ru.monica.steam.library

import java.io.File
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SteamAccountHeroLayoutGuardTest {
    @Test
    fun heroUsesTwoLineIdentityAndContentDrivenHeight() {
        val screen = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/library/ui/SteamLibraryScreen.kt"
        ).readText()
        val hero = screen
            .substringAfter("private fun SteamAccountHeroCard(")
            .substringBefore("private fun SteamAccountDetail(")
        val tokens = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/library/ui/SteamLibraryLayoutTokens.kt"
        ).readText()

        assertTrue(tokens.contains("OverviewHeroMinHeight = 184.dp"))
        assertTrue(hero.contains("SteamLibraryLayoutTokens.OverviewHeroMinHeight"))
        assertTrue(hero.contains("compact = true"))
        assertTrue(hero.contains("maxLines = 2"))
        assertTrue(hero.contains("fontFamily = GoogleSansFlexFontFamily"))
        assertFalse(hero.contains(".aspectRatio(1.62f)"))
        assertFalse(hero.contains("style = MaterialTheme.typography.headlineSmall"))
    }

    @Test
    fun heroKeepsIdentityAndMetricsInSeparateLayoutGroups() {
        val screen = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/library/ui/SteamLibraryScreen.kt"
        ).readText()
        val hero = screen
            .substringAfter("private fun SteamAccountHeroCard(")
            .substringBefore("private fun SteamAccountDetail(")
        val metric = screen
            .substringAfter("private fun HeroMetric(")
            .substringBefore("private fun SteamGameSectionHeader(")

        assertTrue(hero.contains("verticalArrangement = Arrangement.SpaceBetween"))
        assertTrue(hero.contains("HeroMetric("))
        assertTrue(metric.contains("fontFeatureSettings = \"tnum\""))
        assertFalse(metric.contains("overflow = TextOverflow.Ellipsis"))
        assertFalse(metric.contains("maxLines ="))
    }

    @Test
    fun accountHeroUsesTheFramedAvatarShapeWithoutStrokeAndDefaultsToSquare() {
        val screen = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/library/ui/SteamLibraryScreen.kt"
        ).readText()
        val provider = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/foundation/ui/" +
                "SteamAvatarShapeProvider.kt"
        ).readText()
        val framedAvatar = screen
            .substringAfter("private fun SteamFramedAvatar(")
            .substringBefore("private fun HeroMetric(")

        assertTrue(framedAvatar.contains("val avatarShape = LocalSteamAvatarFrameShape.current"))
        assertTrue(framedAvatar.contains(".clip(avatarShape)"))
        assertTrue(framedAvatar.contains("shape = avatarShape"))
        assertFalse(framedAvatar.contains(".border("))
        assertFalse(framedAvatar.contains("RoundedCornerShape"))
        assertFalse(framedAvatar.contains("CircleShape"))
        assertTrue(provider.contains("LocalSteamAvatarFrameShape"))
        assertTrue(provider.contains("initial = SteamAvatarShapeOption.SQUARE"))
        assertTrue(provider.contains("SteamAvatarShapeOption.SQUARE -> RectangleShape"))
    }

    @Test
    fun accountDetailHeroClipsAnimatedBackgroundAtItsLayoutBoundary() {
        val screen = projectFile(
            "app/src/main/java/takagi/ru/monica/steam/library/ui/SteamLibraryScreen.kt"
        ).readText()
        val detailHero = screen
            .substringAfter("private fun SteamAccountDetailHero(")
            .substringBefore("private fun SteamAccountDetailMetric(")
        val heroBoundary = detailHero
            .substringAfter(".height(320.dp)")
            .substringBefore(".background(MaterialTheme.colorScheme.primaryContainer)")

        assertTrue(heroBoundary.contains(".clipToBounds()"))
        assertTrue(detailHero.contains("SteamMiniProfileBackgroundLayer("))
        assertTrue(detailHero.contains("modifier = Modifier.matchParentSize()"))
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

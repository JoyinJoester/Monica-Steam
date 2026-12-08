package takagi.ru.monica.steam.navigation

import android.app.Activity
import android.content.pm.ActivityInfo
import android.content.Context
import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import androidx.test.platform.app.InstrumentationRegistry
import java.util.Locale
import takagi.ru.monica.ui.theme.MonicaTheme

/** Use production M3 Expressive tokens and an opaque full-page background for visual checks.
 * Overrides stay in this composition; the device's language, font and theme are untouched.
 */
internal fun m3eFixtureContext(base: Context): Context {
    val args = InstrumentationRegistry.getArguments()
    val language = args.getString("visualLocale") ?: return base
    val config = Configuration(base.resources.configuration).apply {
        setLocale(Locale.forLanguageTag(language))
        fontScale = args.getString("visualFontScale")?.toFloatOrNull() ?: fontScale
    }
    return base.createConfigurationContext(config)
}

@Composable
internal fun SteamM3eTestTheme(content: @Composable () -> Unit) {
    val base = LocalContext.current
    val context = remember(base) { m3eFixtureContext(base) }
    val args = InstrumentationRegistry.getArguments()
    val dark = args.getString("visualDark") == "true"
    val scale = args.getString("visualFontScale")?.toFloatOrNull() ?: 1f
    CompositionLocalProvider(
        LocalContext provides context,
        LocalConfiguration provides context.resources.configuration,
        LocalDensity provides Density(LocalDensity.current.density, scale)
    ) {
        MonicaTheme(darkTheme = dark) {
            Surface(Modifier.fillMaxSize()) { content() }
        }
    }
}

internal fun prepareM3eFixture(activity: Activity) {
    val landscape = InstrumentationRegistry.getArguments().getString("visualLandscape") == "true"
    InstrumentationRegistry.getInstrumentation().runOnMainSync {
        activity.requestedOrientation = if (landscape) ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            else ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }
    InstrumentationRegistry.getInstrumentation().waitForIdleSync()
}

internal fun captureM3ePage(name: String) {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    instrumentation.waitForIdleSync()
    val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: error("Missing screenshot")
    val run = InstrumentationRegistry.getArguments().getString("visualRun") ?: "baseline"
    check(run.matches(Regex("[A-Za-z0-9_-]+")))
    val file = java.io.File(instrumentation.targetContext.filesDir, "m3eReadable/$run/$name.png")
    file.parentFile!!.mkdirs()
    file.outputStream().use { bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
    bitmap.recycle()
}

/** Essential labels must remain readable; a node existing in semantics is not enough. */
internal fun SemanticsNodeInteraction.assertReadableText(): SemanticsNodeInteraction {
    val layouts = mutableListOf<TextLayoutResult>()
    performSemanticsAction(SemanticsActions.GetTextLayoutResult) { action -> action(layouts) }
    assertTrue("Text layout should be observable", layouts.isNotEmpty())
    layouts.forEach { layout ->
        android.util.Log.i("SteamM3eLayout", "text=" + layout.layoutInput.text.text +
            " size=" + layout.size + " paragraph=" + layout.multiParagraph.width + "x" + layout.multiParagraph.height +
            " overflowWidth=" + layout.didOverflowWidth + " overflowHeight=" + layout.didOverflowHeight +
            " maxLines=" + layout.layoutInput.maxLines + " lines=" + layout.lineCount +
            " ellipsized=" + (0 until layout.lineCount).map { layout.isLineEllipsized(it) } +
            " lineBounds=" + (0 until layout.lineCount).map { layout.getLineLeft(it) to layout.getLineRight(it) })
        // FlowRow may retain a wider paragraph allocation than the final text node.
        // Check the painted lines, complete character range and height, not unused paragraph space.
        val clipped = layout.didOverflowHeight || (0 until layout.lineCount).any { line ->
            layout.isLineEllipsized(line) || layout.getLineLeft(line) < -1f ||
                layout.getLineRight(line) > layout.size.width + 1f
        } || layout.lineCount == 0 ||
            layout.getLineEnd(layout.lineCount - 1) < layout.layoutInput.text.length
        assertFalse("Essential text was clipped or ellipsized: " + layout.layoutInput.text.text, clipped)
    }
    return this
}

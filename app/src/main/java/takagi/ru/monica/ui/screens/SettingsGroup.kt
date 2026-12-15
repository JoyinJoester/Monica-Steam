package takagi.ru.monica.ui.screens

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import takagi.ru.monica.ui.components.SettingsPanelGroup

internal val LocalSettingsSectionContent = compositionLocalOf { false }

/** Monica Android's connected settings style: 24 dp outside, 4 dp inside, 2 dp gaps. */
@Composable
internal fun SettingsGroup(
    modifier: Modifier = Modifier,
    title: String = "",
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalSettingsSectionContent provides true) {
        SettingsPanelGroup(title = title, modifier = modifier.padding(horizontal = 16.dp)) {
            content()
        }
    }
}

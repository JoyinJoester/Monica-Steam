package takagi.ru.monica.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import takagi.ru.monica.R
import takagi.ru.monica.ui.LocalHapticFeedbackEnabled
import takagi.ru.monica.ui.haptic.HapticFeedbackHelper
import takagi.ru.monica.ui.haptic.InteractionHapticResult

/** The total switch remains independent; 0 on this slider disables it atomically. */
@Composable
fun HapticStrengthControl(
    enabled: Boolean,
    strength: Int,
    onStrengthChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(4.dp),
) {
    val context = LocalContext.current
    val view = LocalView.current
    val selected = if (enabled) strength.coerceIn(1, 2) else 0
    var draft by remember(selected) { mutableIntStateOf(selected) }
    var result by remember { mutableStateOf<InteractionHapticResult?>(null) }
    fun preview(level: Int) {
        result = HapticFeedbackHelper(context, view, enabled = level > 0, strength = level)
            .performSwitchToggle()
    }
    val strengthDescription = stringResource(R.string.haptic_strength_description)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Column(
            Modifier.fillMaxWidth().animateMonicaContentSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.haptic_strength), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                Text(draft.toString(), style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary)
            }
            Text(strengthDescription, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            // Preview the newly chosen strength once; avoid the slider's generic tick as well.
            CompositionLocalProvider(LocalHapticFeedbackEnabled provides false) {
                MonicaSlider(value = draft.toFloat(), onValueChange = {
                    val next = it.roundToInt().coerceIn(0, 2)
                    if (next != draft) { draft = next; preview(next) }
                }, valueRange = 0f..2f, steps = 1,
                    onValueChangeFinished = { onStrengthChange(draft) },
                    modifier = Modifier.testTag("haptic_strength_slider")
                        .semantics { contentDescription = strengthDescription })
            }
            if (draft > 0 && result == InteractionHapticResult.UNAVAILABLE) {
                Text(
                    stringResource(R.string.haptic_unavailable),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

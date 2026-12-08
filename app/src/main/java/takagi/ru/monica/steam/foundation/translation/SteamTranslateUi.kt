package takagi.ru.monica.steam.foundation.translation

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassTopAppBar as TopAppBar
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import takagi.ru.monica.R
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveLoadingIndicator
import takagi.ru.monica.steam.navigation.ui.LocalSteamDockContentClearance
import takagi.ru.monica.ui.screens.SettingsGroup
import takagi.ru.monica.ui.screens.SettingsItem

@StringRes
internal fun SteamTranslationProvider.labelRes(): Int = when (this) {
    SteamTranslationProvider.GOOGLE -> R.string.steam_translate_provider_google
    SteamTranslationProvider.MYMEMORY -> R.string.steam_translate_provider_mymemory
    SteamTranslationProvider.LINGVA -> R.string.steam_translate_provider_lingva
    SteamTranslationProvider.DISABLED -> R.string.steam_translate_provider_disabled
}

@StringRes
internal fun SteamTranslationProvider.descriptionRes(): Int = when (this) {
    SteamTranslationProvider.GOOGLE -> R.string.steam_translate_provider_google_desc
    SteamTranslationProvider.MYMEMORY -> R.string.steam_translate_provider_mymemory_desc
    SteamTranslationProvider.LINGVA -> R.string.steam_translate_provider_lingva_desc
    SteamTranslationProvider.DISABLED -> R.string.steam_translate_provider_disabled_desc
}

@Composable
internal fun rememberSteamTranslationProvider(): SteamTranslationProvider {
    val context = LocalContext.current
    val preferences = remember(context) { SteamTranslationPreferences(context.applicationContext) }
    val provider by preferences.providerFlow.collectAsState(initial = preferences.currentProvider())
    return provider
}

@Stable
internal class SteamTranslateTextState(
    val sourceText: String
) {
    var translatedText by mutableStateOf<String?>(null)
    var showingTranslated by mutableStateOf(false)
    var translating by mutableStateOf(false)
    var failed by mutableStateOf(false)

    val displayedText: String
        get() = if (showingTranslated && !translatedText.isNullOrBlank()) {
            translatedText!!
        } else {
            sourceText
        }
}

@Composable
internal fun rememberSteamTranslationTargetLanguage(): String {
    val configuration = LocalConfiguration.current
    val locale = remember(configuration) { configuration.locales[0] ?: java.util.Locale.getDefault() }
    return remember(locale) { SteamTranslationService.targetLanguageCode(locale) }
}

@Composable
internal fun rememberSteamTranslateText(sourceText: String): SteamTranslateTextState {
    val provider = rememberSteamTranslationProvider()
    val targetLanguage = rememberSteamTranslationTargetLanguage()
    val state = remember(sourceText, provider, targetLanguage) { SteamTranslateTextState(sourceText) }
    LaunchedEffect(provider, targetLanguage) {
        if (provider == SteamTranslationProvider.DISABLED) {
            state.showingTranslated = false
        }
    }
    return state
}

/**
 * User-triggered Translate / Show original control. Never translates automatically;
 * preserves source text and displays explicit failure feedback when a provider fails.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
internal fun SteamTranslateToggleButton(
    state: SteamTranslateTextState,
    modifier: Modifier = Modifier,
    compact: Boolean = true
) {
    val provider = rememberSteamTranslationProvider()
    val targetLanguage = rememberSteamTranslationTargetLanguage()
    if (provider == SteamTranslationProvider.DISABLED || state.sourceText.isBlank()) return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val failedToast = stringResource(R.string.steam_translate_failed)
    var requestJob by remember { mutableStateOf<Job?>(null) }
    DisposableEffect(state, provider, targetLanguage) {
        onDispose {
            requestJob?.cancel()
            state.translating = false
        }
    }

    val onClick: () -> Unit = {
        if (state.showingTranslated) {
            state.showingTranslated = false
        } else if (!state.translatedText.isNullOrBlank()) {
            state.showingTranslated = true
        } else if (!state.translating) {
            val capturedState = state
            val capturedTarget = targetLanguage
            val capturedProvider = provider
            capturedState.translating = true
            capturedState.failed = false
            requestJob = scope.launch {
                val result = SteamTranslationService.translate(
                    context = context,
                    text = capturedState.sourceText,
                    targetLanguage = capturedTarget,
                    providerOverride = capturedProvider
                )
                capturedState.translating = false
                result.onSuccess { translated ->
                    capturedState.translatedText = translated
                    capturedState.showingTranslated = true
                }.onFailure {
                    capturedState.failed = true
                    Toast.makeText(context, failedToast, Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val labelText = when {
        state.translating -> stringResource(R.string.steam_translate_translating)
        state.showingTranslated -> stringResource(R.string.steam_translate_show_original)
        else -> stringResource(R.string.steam_translate_action)
    }

    val scheme = MaterialTheme.colorScheme
    if (compact) {
        val containerColor by animateColorAsState(
            targetValue = if (state.showingTranslated) {
                scheme.primaryContainer
            } else {
                scheme.surfaceContainerHigh
            },
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "steam_translate_pill_bg"
        )
        val contentColor by animateColorAsState(
            targetValue = if (state.showingTranslated) {
                scheme.onPrimaryContainer
            } else {
                scheme.primary
            },
            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
            label = "steam_translate_pill_fg"
        )
        Surface(
            onClick = onClick,
            enabled = !state.translating,
            shape = CircleShape,
            color = containerColor,
            contentColor = contentColor,
            border = if (state.showingTranslated) {
                null
            } else {
                BorderStroke(1.dp, scheme.outlineVariant.copy(alpha = 0.45f))
            },
            modifier = modifier.heightIn(min = 34.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (state.translating) {
                    SteamExpressiveLoadingIndicator(
                        size = 16.dp,
                        color = contentColor
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Translate,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = labelText,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    maxLines = 1
                )
            }
        }
    } else {
        FilledTonalButton(
            onClick = onClick,
            enabled = !state.translating,
            shape = CircleShape,
            modifier = modifier.heightIn(min = 42.dp)
        ) {
            if (state.translating) {
                SteamExpressiveLoadingIndicator(
                    size = 18.dp,
                    color = scheme.onSecondaryContainer
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = labelText,
                style = MaterialTheme.typography.labelLargeEmphasized,
                maxLines = 1
            )
        }
    }
}

@Composable
internal fun SteamTranslationSettingsEntry(onClick: () -> Unit) {
    val provider = rememberSteamTranslationProvider()
    SettingsItem(
        icon = Icons.Default.Translate,
        title = stringResource(R.string.steam_translate_settings_title),
        subtitle = "${stringResource(provider.labelRes())} · ${stringResource(R.string.steam_translate_settings_desc)}",
        onClick = onClick
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SteamTranslationSettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val preferences = remember(context) { SteamTranslationPreferences(context.applicationContext) }
    val selected by preferences.providerFlow.collectAsState(initial = preferences.currentProvider())
    val dockClearance = LocalSteamDockContentClearance.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.steam_translate_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(top = 8.dp, bottom = dockClearance + 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = stringResource(R.string.steam_translate_settings_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = stringResource(R.string.steam_translate_settings_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
            item(key = "providers") {
                SettingsGroup(modifier = Modifier.selectableGroup()) {
                    SteamTranslationProvider.entries.forEach { provider ->
                        val isSelected = selected == provider
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(4.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = { preferences.setProvider(provider) }
                                )
                                .heightIn(min = 72.dp)
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("steam-translate-provider-${provider.storedValue}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = isSelected, onClick = null)
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = stringResource(provider.labelRes()),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                                Text(
                                    text = stringResource(provider.descriptionRes()),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
            item(key = "note") {
                Text(
                    text = stringResource(R.string.steam_translate_settings_note),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
        }
    }
}

package takagi.ru.monica.steam.profile.viewer.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import takagi.ru.monica.R
import takagi.ru.monica.steam.data.SteamAccountSourceRepository
import takagi.ru.monica.steam.data.hasAuthenticatedSession
import takagi.ru.monica.steam.profile.viewer.domain.SteamProfileViewerTarget

@Composable
fun SteamStandaloneProfileScreen(
    requestedSteamId: String? = null,
    showNavigationBack: Boolean = true,
    onNavigateBack: () -> Unit = {},
    onOpenSettings: (() -> Unit)? = null,
    onAddSteamAccount: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accountSource = remember(context) {
        SteamAccountSourceRepository.get(context.applicationContext)
    }
    val accountState by accountSource.state.collectAsState()
    val viewerAccount = remember(accountState.accounts, accountState.selectedAccountId) {
        accountState.accounts.firstOrNull { it.id == accountState.selectedAccountId && it.hasRealSteamId }
            ?: accountState.accounts.firstOrNull { it.hasAuthenticatedSession && it.hasRealSteamId }
            ?: accountState.accounts.firstOrNull { it.hasRealSteamId }
    }

    if (viewerAccount == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showNavigationBack) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.align(Alignment.TopStart).statusBarsPadding()
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                }
            }
            if (onOpenSettings != null) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ) {
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = stringResource(R.string.settings_title)
                        )
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = stringResource(R.string.steam_profile_sign_in_required),
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(onClick = onAddSteamAccount) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.steam_add_account_button))
                    }
                }
            }
        }
        return
    }

    val targetSteamId = requestedSteamId?.takeIf(String::isNotBlank) ?: viewerAccount.steamId
    SteamProfileViewerScreen(
        viewerAccount = viewerAccount,
        target = SteamProfileViewerTarget(
            steamId = targetSteamId,
            fallbackName = if (targetSteamId == viewerAccount.steamId) {
                viewerAccount.displayName.ifBlank { viewerAccount.accountName }
            } else {
                ""
            }
        ),
        onNavigateBack = onNavigateBack,
        showNavigationBack = showNavigationBack,
        interceptRootBack = false,
        onOpenSettings = onOpenSettings,
        modifier = modifier
    )
}

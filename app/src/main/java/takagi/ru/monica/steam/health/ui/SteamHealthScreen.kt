package takagi.ru.monica.steam.health.ui

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassTopAppBar as TopAppBar
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.RoundedPolygon
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.DateFormat
import java.util.Date
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import takagi.ru.monica.R
import takagi.ru.monica.steam.data.SteamAccount
import takagi.ru.monica.steam.data.SteamSecurityEvent
import takagi.ru.monica.steam.foundation.ui.SteamEmptyState
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveSectionHeader
import takagi.ru.monica.steam.foundation.ui.SteamExpressiveShapeBadge
import takagi.ru.monica.steam.foundation.ui.SteamRefreshActionIcon
import takagi.ru.monica.steam.foundation.ui.steamExpressiveSegmentedShape
import takagi.ru.monica.steam.health.SteamAccountHealthReport
import takagi.ru.monica.steam.health.SteamHealthCheck
import takagi.ru.monica.steam.health.SteamHealthCheckType
import takagi.ru.monica.steam.health.SteamHealthStatus
import takagi.ru.monica.steam.health.SteamHealthViewModel
import takagi.ru.monica.steam.io.SteamSafWriter
import takagi.ru.monica.ui.theme.GoogleSansFlexFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SteamHealthScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel: SteamHealthViewModel = viewModel(
        factory = remember(context) { SteamHealthViewModel.factory(context) }
    )
    val state by viewModel.uiState.collectAsState()
    var detailAccountId by rememberSaveable { mutableStateOf<Long?>(null) }
    val detailAccount = state.accounts.firstOrNull { it.id == detailAccountId }
    val diagnosticExported = stringResource(R.string.steam_health_diagnostic_exported)
    val diagnosticFailed = stringResource(R.string.steam_health_diagnostic_failed)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val saved = withContext(Dispatchers.IO) {
                    SteamSafWriter.writeText(
                        context = context,
                        uri = uri,
                        text = viewModel.diagnosticText()
                    )
                }
                Toast.makeText(
                    context,
                    if (saved) diagnosticExported else diagnosticFailed,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    BackHandler(enabled = detailAccount != null) { detailAccountId = null }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = detailAccount?.displayName?.ifBlank { detailAccount.accountName }
                            ?: stringResource(R.string.steam_health_title),
                        style = MaterialTheme.typography.titleLargeEmphasized,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (detailAccount != null) detailAccountId = null else onNavigateBack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    if (detailAccount == null) {
                        IconButton(
                            onClick = { exportLauncher.launch("monica-steam-health.txt") },
                            enabled = state.reports.isNotEmpty()
                        ) {
                            Icon(
                                Icons.Default.Download,
                                contentDescription = stringResource(R.string.steam_health_export_diagnostic)
                            )
                        }
                        IconButton(onClick = viewModel::refresh, enabled = !state.isChecking) {
                            SteamRefreshActionIcon(
                                refreshing = state.isChecking,
                                icon = Icons.Default.Refresh,
                                label = stringResource(R.string.refresh)
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (detailAccount == null) {
            SteamHealthOverview(
                accounts = state.accounts,
                reports = state.reports,
                networkUnavailable = state.networkUnavailable,
                lastClockOffset = state.clock.lastSuccessfulOffsetSeconds,
                lastClockAt = state.clock.lastSuccessfulAt,
                onOpenAccount = { detailAccountId = it },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            SteamHealthDetail(
                account = detailAccount,
                report = state.reports[detailAccount.id],
                events = state.events.filter { it.accountId == detailAccount.id },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamHealthOverview(
    accounts: List<SteamAccount>,
    reports: Map<Long, SteamAccountHealthReport>,
    networkUnavailable: Boolean,
    lastClockOffset: Long?,
    lastClockAt: Long?,
    onOpenAccount: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
    ) {
        item(key = "health_summary_bento") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HealthCount(
                    label = stringResource(R.string.steam_health_status_healthy),
                    count = reports.values.count { it.status == SteamHealthStatus.HEALTHY },
                    status = SteamHealthStatus.HEALTHY,
                    modifier = Modifier.weight(1f)
                )
                HealthCount(
                    label = stringResource(R.string.steam_health_status_attention),
                    count = reports.values.count { it.status == SteamHealthStatus.ATTENTION },
                    status = SteamHealthStatus.ATTENTION,
                    modifier = Modifier.weight(1f)
                )
                HealthCount(
                    label = stringResource(R.string.steam_health_status_critical),
                    count = reports.values.count { it.status == SteamHealthStatus.CRITICAL },
                    status = SteamHealthStatus.CRITICAL,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (networkUnavailable) {
            item(key = "health_clock_warning") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SteamExpressiveShapeBadge(
                            icon = Icons.Default.Warning,
                            polygon = MaterialShapes.SoftBurst,
                            containerColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.14f),
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            size = 42.dp,
                            iconSize = 20.dp
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                stringResource(R.string.steam_health_clock_unknown),
                                style = MaterialTheme.typography.titleSmallEmphasized
                            )
                            if (lastClockOffset != null && lastClockAt != null) {
                                Text(
                                    stringResource(
                                        R.string.steam_health_last_clock,
                                        formatSignedSeconds(lastClockOffset),
                                        formatDateTime(lastClockAt)
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
        item(key = "health_accounts_header") {
            Spacer(Modifier.height(8.dp))
            SteamExpressiveSectionHeader(
                title = stringResource(R.string.steam_health_accounts, accounts.size),
                icon = Icons.Default.VerifiedUser,
                polygon = MaterialShapes.Cookie9Sided
            )
            Spacer(Modifier.height(6.dp))
        }
        if (accounts.isEmpty()) {
            item(key = "health_empty") {
                SteamEmptyState(
                    icon = Icons.Default.Security,
                    title = stringResource(R.string.steam_health_title),
                    message = stringResource(R.string.steam_health_no_accounts)
                )
            }
        }
        itemsIndexed(accounts, key = { _, account -> account.id }) { index, account ->
            val report = reports[account.id]
            val status = report?.status ?: SteamHealthStatus.UNKNOWN
            val (badgeContainer, badgeContent) = healthStatusColors(status)
            Surface(
                shape = steamExpressiveSegmentedShape(index, accounts.size),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 1.dp)
                    .clickable { onOpenAccount(account.id) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HealthStatusIcon(status)
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = account.displayName.ifBlank { account.accountName },
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = report?.let {
                                stringResource(
                                    R.string.steam_health_checked_at,
                                    formatDateTime(it.checkedAt)
                                )
                            } ?: stringResource(R.string.steam_health_not_checked),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = badgeContainer,
                        contentColor = badgeContent
                    ) {
                        Text(
                            text = healthStatusLabel(status),
                            style = MaterialTheme.typography.labelMediumEmphasized,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HealthCount(
    label: String,
    count: Int,
    status: SteamHealthStatus,
    modifier: Modifier = Modifier
) {
    val (containerColor, contentColor) = healthStatusColors(status)
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HealthStatusIcon(status, size = 40.dp, iconSize = 20.dp)
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMediumEmphasized.copy(
                    fontFamily = GoogleSansFlexFontFamily,
                    fontFeatureSettings = "tnum"
                ),
                color = if (count > 0) contentColor else MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = CircleShape,
                color = containerColor.copy(alpha = if (count > 0) 0.9f else 0.45f),
                contentColor = contentColor
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmallEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SteamHealthDetail(
    account: SteamAccount,
    report: SteamAccountHealthReport?,
    events: List<SteamSecurityEvent>,
    modifier: Modifier = Modifier
) {
    val overallStatus = report?.status ?: SteamHealthStatus.UNKNOWN
    val (heroContainer, heroContent) = healthStatusColors(overallStatus)
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
    ) {
        item(key = "health_detail_hero") {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = heroContainer,
                contentColor = heroContent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    HealthStatusIcon(overallStatus, size = 50.dp, iconSize = 24.dp)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = healthStatusLabel(overallStatus),
                            style = MaterialTheme.typography.titleLargeEmphasized
                        )
                        Text(
                            text = report?.let { formatDateTime(it.checkedAt) }
                                ?: stringResource(R.string.steam_health_not_checked),
                            style = MaterialTheme.typography.bodyMedium,
                            color = heroContent.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
        item(key = "health_checks_header") {
            Spacer(Modifier.height(8.dp))
            SteamExpressiveSectionHeader(
                title = stringResource(R.string.steam_health_checks),
                icon = Icons.Default.VerifiedUser,
                polygon = MaterialShapes.Clover4Leaf
            )
            Spacer(Modifier.height(6.dp))
        }
        if (report == null) {
            item(key = "health_checks_empty") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        stringResource(R.string.steam_health_not_checked),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            itemsIndexed(report.checks, key = { _, check -> check.type }) { index, check ->
                val (chipBg, chipFg) = healthStatusColors(check.status)
                Surface(
                    shape = steamExpressiveSegmentedShape(index, report.checks.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 1.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        HealthStatusIcon(check.status, size = 38.dp, iconSize = 18.dp)
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = healthCheckLabel(check.type),
                                style = MaterialTheme.typography.titleSmallEmphasized
                            )
                            Text(
                                text = healthCheckDetail(check),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(shape = CircleShape, color = chipBg, contentColor = chipFg) {
                            Text(
                                text = healthStatusLabel(check.status),
                                style = MaterialTheme.typography.labelSmallEmphasized,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
        item(key = "health_history_header") {
            Spacer(Modifier.height(14.dp))
            SteamExpressiveSectionHeader(
                title = stringResource(R.string.steam_health_recent_history),
                icon = Icons.Default.History,
                polygon = MaterialShapes.Sunny,
                badgeContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                badgeContentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.height(6.dp))
        }
        val visibleEvents = events.take(20)
        if (visibleEvents.isEmpty()) {
            item(key = "health_history_empty") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        stringResource(R.string.steam_health_no_history),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            itemsIndexed(visibleEvents, key = { _, event -> event.id }) { index, event ->
                Surface(
                    shape = steamExpressiveSegmentedShape(index, visibleEvents.size),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = event.summary,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = formatDateTime(event.occurredAt),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun healthStatusColors(status: SteamHealthStatus): Pair<Color, Color> {
    val colors = MaterialTheme.colorScheme
    return when (status) {
        SteamHealthStatus.HEALTHY -> colors.primaryContainer to colors.onPrimaryContainer
        SteamHealthStatus.ATTENTION -> colors.tertiaryContainer to colors.onTertiaryContainer
        SteamHealthStatus.CRITICAL -> colors.errorContainer to colors.onErrorContainer
        SteamHealthStatus.UNKNOWN -> colors.surfaceContainerHighest to colors.onSurfaceVariant
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HealthStatusIcon(
    status: SteamHealthStatus,
    size: Dp = 42.dp,
    iconSize: Dp = 20.dp
) {
    val icon: ImageVector = when (status) {
        SteamHealthStatus.HEALTHY -> Icons.Default.CheckCircle
        SteamHealthStatus.ATTENTION -> Icons.Default.Warning
        SteamHealthStatus.CRITICAL -> Icons.Default.Error
        SteamHealthStatus.UNKNOWN -> Icons.Default.Help
    }
    val polygon: RoundedPolygon = when (status) {
        SteamHealthStatus.HEALTHY -> MaterialShapes.Cookie9Sided
        SteamHealthStatus.ATTENTION -> MaterialShapes.SoftBurst
        SteamHealthStatus.CRITICAL -> MaterialShapes.Sunny
        SteamHealthStatus.UNKNOWN -> MaterialShapes.Clover4Leaf
    }
    val (containerColor, contentColor) = healthStatusColors(status)
    SteamExpressiveShapeBadge(
        icon = icon,
        contentDescription = healthStatusLabel(status),
        polygon = polygon,
        containerColor = containerColor,
        contentColor = contentColor,
        size = size,
        iconSize = iconSize
    )
}

@Composable
private fun healthStatusLabel(status: SteamHealthStatus): String {
    return stringResource(
        when (status) {
            SteamHealthStatus.HEALTHY -> R.string.steam_health_status_healthy
            SteamHealthStatus.ATTENTION -> R.string.steam_health_status_attention
            SteamHealthStatus.CRITICAL -> R.string.steam_health_status_critical
            SteamHealthStatus.UNKNOWN -> R.string.steam_health_status_unknown
        }
    )
}

@Composable
private fun healthCheckLabel(type: SteamHealthCheckType): String {
    return stringResource(
        when (type) {
            SteamHealthCheckType.STEAM_ID -> R.string.steam_health_check_steam_id
            SteamHealthCheckType.DEVICE_ID -> R.string.steam_health_check_device_id
            SteamHealthCheckType.SHARED_SECRET -> R.string.steam_health_check_shared_secret
            SteamHealthCheckType.IDENTITY_SECRET -> R.string.steam_health_check_identity_secret
            SteamHealthCheckType.REVOCATION_CODE -> R.string.steam_health_check_recovery_code
            SteamHealthCheckType.SESSION -> R.string.steam_health_check_session
            SteamHealthCheckType.CLOCK -> R.string.steam_health_check_clock
        }
    )
}

@Composable
private fun healthCheckDetail(check: SteamHealthCheck): String {
    if (check.status == SteamHealthStatus.HEALTHY) {
        return stringResource(R.string.steam_health_check_ok)
    }
    return stringResource(
        when (check.type) {
            SteamHealthCheckType.STEAM_ID -> R.string.steam_health_fix_steam_id
            SteamHealthCheckType.DEVICE_ID -> R.string.steam_health_fix_device_id
            SteamHealthCheckType.SHARED_SECRET -> R.string.steam_health_fix_shared_secret
            SteamHealthCheckType.IDENTITY_SECRET -> R.string.steam_health_fix_identity_secret
            SteamHealthCheckType.REVOCATION_CODE -> R.string.steam_health_fix_recovery_code
            SteamHealthCheckType.SESSION -> R.string.steam_health_fix_session
            SteamHealthCheckType.CLOCK -> if (check.status == SteamHealthStatus.UNKNOWN) {
                R.string.steam_health_fix_clock_unknown
            } else {
                R.string.steam_health_fix_clock
            }
        }
    )
}

private fun formatDateTime(timestamp: Long): String {
    return DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(timestamp))
}

private fun formatSignedSeconds(seconds: Long): String {
    return if (seconds > 0L) "+${seconds}s" else "${seconds}s"
}

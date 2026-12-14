package takagi.ru.monica.steam.backup.ui

import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassTopAppBar as TopAppBar
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassScaffold as Scaffold
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.Role
import androidx.room.withTransaction
import takagi.ru.monica.steam.navigation.liquidglass.ui.SteamGlassAlertDialog as AlertDialog
import takagi.ru.monica.steam.data.SteamExportChoice
import takagi.ru.monica.steam.data.SteamAccountRevision
import takagi.ru.monica.steam.importer.SteamMaFileBackupCodec
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import java.io.ByteArrayOutputStream
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import takagi.ru.monica.R
import takagi.ru.monica.security.SecurityManager
import takagi.ru.monica.steam.backup.SteamMaFileZipCodec
import takagi.ru.monica.steam.backup.SteamMaFileImportPlan
import takagi.ru.monica.steam.backup.preview
import takagi.ru.monica.steam.data.SteamAccountRepository
import takagi.ru.monica.steam.data.SteamDatabase
import takagi.ru.monica.steam.io.SteamSafWriter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SteamMaFileTransferScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    biometricEnabled: Boolean = false,
    transferState: SteamMaFileTransferState = rememberSteamMaFileTransferState()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val securityManager = remember(context) { SecurityManager(context.applicationContext) }
    val database = remember(context) { SteamDatabase.getDatabase(context.applicationContext) }
    val repository = remember(context) {
        SteamAccountRepository(
            database.steamAccountDao(),
            securityManager
        )
    }
    val codec = remember { SteamMaFileZipCodec() }
    // Export selection only reads labels. Load credentials after authorization.
    val accountCount by remember(context) {
        database.steamAccountDao()
            .observeAccounts().map { it.size }
    }.collectAsState(initial = 0)
    var importPlan by remember { mutableStateOf<SteamMaFileImportPlan?>(null) }
    var exportChoices by remember { mutableStateOf<List<SteamExportChoice>?>(null) }
    var isWorking by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun showError(error: Throwable?) {
        val changed = context.getString(R.string.steam_transfer_changed)
        errorMessage = if (error?.message == changed) changed else context.getString(R.string.steam_mafile_operation_failed)
        statusMessage = null
    }

    fun confirmImport(plan: SteamMaFileImportPlan, replace: Set<String>) {
        importPlan = null
        isWorking = true
        scope.launch {
            try {
                val accepted = plan.accepted(replace)
                withContext(Dispatchers.IO) {
                    database.withTransaction {
                        check(plan.isCurrent(repository.getAccounts())) {
                            context.getString(R.string.steam_transfer_changed)
                        }
                        accepted.forEach { repository.upsertFromMaFile(it) }
                    }
                }
                statusMessage = context.getString(
                    R.string.steam_mafile_imported, accepted.size,
                    plan.skipped + plan.conflicts.size - replace.size
                )
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                showError(error)
            } finally {
                isWorking = false
            }
        }
    }

    fun exportTo(uri: Uri, selection: Set<SteamAccountRevision>?) {
        scope.launch {
            isWorking = true
            try {
                withContext(Dispatchers.IO) {
                    val accounts = checkNotNull(repository.exportAccounts(selection)) {
                        context.getString(R.string.steam_transfer_changed)
                    }
                    val bytes = if (selection?.size == 1) {
                        SteamMaFileBackupCodec.encode(accounts.single()).toByteArray(Charsets.UTF_8)
                    } else codec.encode(accounts)
                    try {
                        check(SteamSafWriter.writeBytes(context, uri, bytes)) {
                            "Cannot open export destination"
                        }
                    } finally {
                        bytes.fill(0)
                    }
                }
                statusMessage = context.getString(if (selection?.size == 1) R.string.steam_export_done else R.string.steam_mafile_exported)
                errorMessage = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                showError(error)
            } finally {
                isWorking = false
            }
        }
    }

    LaunchedEffect(transferState.importSource) {
        transferState.importSource?.let { uri ->
            isWorking = true
            try {
                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use {
                        it.readBytesLimited(SteamMaFileZipCodec.MAX_ARCHIVE_BYTES)
                    } ?: throw IOException("Cannot open mafile ZIP")
                }
                importPlan = try {
                    withContext(Dispatchers.IO) { codec.decode(bytes).preview(repository.getAccounts()) }
                } finally {
                    bytes.fill(0)
                }
                statusMessage = null
                errorMessage = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                showError(error)
            } finally {
                transferState.importSource = null
                isWorking = false
            }
        }
    }

    transferState.exportDestination?.let { destination ->
        SteamMaFileExportAuthentication(
            securityManager = securityManager,
            biometricEnabled = biometricEnabled,
            onAuthorized = {
                transferState.exportDestination = null
                exportTo(destination, transferState.exportSelection())
            },
            onDismiss = { transferState.exportDestination = null },
            onUnavailable = {
                transferState.exportDestination = null
                showError(null)
            }
        )
    }

    exportChoices?.let { choices ->
        TransferChoiceDialog(
            title = stringResource(R.string.steam_choose_export),
            message = stringResource(R.string.steam_choose_export_hint),
            options = choices.associate { it.revision to it.label },
            allowEmpty = false,
            onDismiss = { exportChoices = null },
            onConfirm = { selection ->
                exportChoices = null
                transferState.launchExport(selection)
            }
        )
    }
    importPlan?.let { plan ->
        val summary = stringResource(
            R.string.steam_preview_zip_summary, plan.additions.size, plan.conflicts.size, plan.skipped
        )
        TransferChoiceDialog(
            title = stringResource(R.string.steam_preview_zip),
            message = if (plan.conflicts.isEmpty()) summary else summary + "\n" + stringResource(R.string.steam_overwrite_choice),
            options = plan.conflicts.mapValues { (id, payload) -> "${payload.accountName} · $id" },
            allowEmpty = plan.additions.isNotEmpty(),
            onDismiss = { importPlan = null },
            onConfirm = { confirmImport(plan, it) }
        )
    }

    BackHandler(onBack = onNavigateBack)
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.steam_mafile_transfer_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = stringResource(R.string.steam_mafile_transfer_description),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.steam_mafile_local_title),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = stringResource(R.string.steam_backup_accounts, accountCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = {
                                statusMessage = null
                                errorMessage = null
                                transferState.launchExport(null)
                            },
                            enabled = !isWorking && transferState.exportDestination == null && accountCount > 0,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.steam_backup_export))
                        }
                        OutlinedButton(
                            onClick = {
                                statusMessage = null
                                errorMessage = null
                                isWorking = true
                                scope.launch {
                                    try {
                                        exportChoices = withContext(Dispatchers.IO) { repository.exportChoices() }
                                    } catch (cancelled: CancellationException) {
                                        throw cancelled
                                    } catch (error: Exception) {
                                        showError(error)
                                    } finally {
                                        isWorking = false
                                    }
                                }
                            },
                            enabled = !isWorking && accountCount > 0,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(stringResource(R.string.steam_choose_export)) }
                        OutlinedButton(
                            onClick = {
                                transferState.launchImport()
                            },
                            enabled = !isWorking,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.steam_backup_import))
                        }
                    }
                }
            }
            item {
                if (isWorking) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                    }
                }
                statusMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.primary)
                }
                errorMessage?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private fun java.io.InputStream.readBytesLimited(maxBytes: Int): ByteArray {
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0
    while (true) {
        val read = read(buffer)
        if (read < 0) break
        total += read
        if (total > maxBytes) throw IOException("mafile ZIP is too large")
        output.write(buffer, 0, read)
    }
    return output.toByteArray()
}

@Composable
private fun <T : Any> TransferChoiceDialog(
    title: String,
    message: String,
    options: Map<T, String>,
    allowEmpty: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (Set<T>) -> Unit
) {
    var checked by remember(options) { mutableStateOf(emptySet<T>()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                item { Text(message, Modifier.padding(bottom = 12.dp)) }
                items(options.entries.toList()) { (key, label) ->
                    val selected = key in checked
                    Row(
                        modifier = Modifier.fillMaxWidth().toggleable(selected, role = Role.Checkbox) {
                            checked = if (it) checked + key else checked - key
                        }.heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = selected, onCheckedChange = null)
                        Text(label, Modifier.padding(start = 12.dp))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = allowEmpty || checked.isNotEmpty(), onClick = { onConfirm(checked) }) {
                Text(stringResource(R.string.confirm))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}

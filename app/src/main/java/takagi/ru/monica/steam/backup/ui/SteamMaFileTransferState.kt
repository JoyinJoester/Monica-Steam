package takagi.ru.monica.steam.backup.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import takagi.ru.monica.steam.data.SteamAccountRevision

/** Only document locations and row revisions can cross the lock gates. */
internal class SteamMaFileTransferState(
    exportDestination: MutableState<Uri?>,
    importSource: MutableState<Uri?>,
    val launchExport: (Set<SteamAccountRevision>?) -> Unit,
    val exportSelection: () -> Set<SteamAccountRevision>?,
    val launchImport: () -> Unit
) {
    var exportDestination by exportDestination
    var importSource by importSource
}

/** Keep this above both app and page lock gates so returning from SAF can re-lock safely. */
@Composable
internal fun rememberSteamMaFileTransferState(enabled: Boolean = true): SteamMaFileTransferState {
    val exportDestination = remember { mutableStateOf<Uri?>(null) }
    val importSource = remember { mutableStateOf<Uri?>(null) }
    val currentEnabled by rememberUpdatedState(enabled)
    var pending by remember { mutableStateOf<ExportRequest?>(null) }
    var selected by remember { mutableStateOf<Set<SteamAccountRevision>?>(null) }
    fun receiveDocument(uri: Uri?) {
        val request = pending ?: return
        pending = null
        if (!currentEnabled || uri == null) return
        selected = request.selection
        exportDestination.value = uri
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/zip")
    ) { receiveDocument(it) }
    val singleLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/octet-stream")
    ) { receiveDocument(it) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) {
        uri -> if (currentEnabled) importSource.value = uri
    }
    LaunchedEffect(enabled) {
        if (!enabled) {
            pending = null
            selected = null
            exportDestination.value = null
            importSource.value = null
        }
    }
    return remember(exportLauncher, singleLauncher, importLauncher) {
        SteamMaFileTransferState(
            exportDestination = exportDestination,
            importSource = importSource,
            launchExport = { selection ->
                if (currentEnabled && pending == null && exportDestination.value == null) {
                    pending = ExportRequest(selection)
                    if (selection?.size == 1) {
                        singleLauncher.launch("steam_${System.currentTimeMillis()}.maFile")
                    } else {
                        exportLauncher.launch("steam_mafiles_${System.currentTimeMillis()}.zip")
                    }
                }
            },
            exportSelection = { selected },
            launchImport = {
                if (currentEnabled) importLauncher.launch(arrayOf("application/zip", "application/octet-stream"))
            }
        )
    }
}

private class ExportRequest(val selection: Set<SteamAccountRevision>?)

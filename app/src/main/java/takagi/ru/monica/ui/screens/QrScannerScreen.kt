package takagi.ru.monica.ui.screens

import takagi.ru.monica.ui.scanner.QrScannerGalleryActionButton
import takagi.ru.monica.ui.scanner.QrScannerOverlay
import takagi.ru.monica.ui.scanner.QrScannerPermissionView
import android.Manifest
import android.content.Context
import android.net.Uri
import android.os.SystemClock
import androidx.camera.view.PreviewView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.PermissionState
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import kotlinx.coroutines.delay
import takagi.ru.monica.R
import takagi.ru.monica.ui.scanner.QrCameraScanSession
import takagi.ru.monica.ui.scanner.QrScanRestartReason
import takagi.ru.monica.ui.scanner.QrScannerDiagnostics
import takagi.ru.monica.ui.scanner.candidateValues
import takagi.ru.monica.ui.scanner.createMlKitBarcodeScanner
import takagi.ru.monica.ui.scanner.toMlKitFormatList
import java.util.concurrent.atomic.AtomicBoolean

private val DEFAULT_SCANNER_FORMATS = listOf(
    BarcodeFormat.QR_CODE,
    BarcodeFormat.CODE_128,
    BarcodeFormat.CODE_39,
    BarcodeFormat.CODE_93,
    BarcodeFormat.EAN_13,
    BarcodeFormat.EAN_8,
    BarcodeFormat.UPC_A,
    BarcodeFormat.UPC_E,
    BarcodeFormat.ITF,
    BarcodeFormat.CODABAR,
    BarcodeFormat.DATA_MATRIX,
    BarcodeFormat.AZTEC,
    BarcodeFormat.PDF_417
)

/**
 * QR码扫描屏幕
 * 用于扫描TOTP密钥的QR码
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun QrScannerScreen(
    onQrCodeScanned: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    subtitle: String? = null,
    allowedFormats: Collection<BarcodeFormat> = DEFAULT_SCANNER_FORMATS,
    resultValidator: (String) -> Boolean = { true },
    invalidResultMessage: String? = null,
    diagnosticLabel: String? = null,
    onDiagnostic: ((String) -> Unit)? = null,
    bottomContent: @Composable (launchGallery: () -> Unit) -> Unit = { launchGallery ->
        DefaultQrScannerBottomContent(launchGallery = launchGallery)
    }
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    // 添加权限状态监听，在页面显示时自动检查权限
    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        when {
            cameraPermissionState.status.isGranted -> {
                QrCodeScanner(
                    onQrCodeScanned = onQrCodeScanned,
                    onNavigateBack = onNavigateBack,
                    title = title ?: stringResource(R.string.scan_qr_code_title),
                    subtitle = subtitle ?: stringResource(R.string.qr_align_hint),
                    allowedFormats = allowedFormats,
                    resultValidator = resultValidator,
                    invalidResultMessage = invalidResultMessage,
                    diagnosticLabel = diagnosticLabel,
                    onDiagnostic = onDiagnostic,
                    bottomContent = bottomContent
                )
            }
            else -> {
                CameraPermissionRequest(
                    permissionState = cameraPermissionState,
                    onNavigateBack = onNavigateBack
                )
            }
        }
    }
}

/**
 * 请求相机权限界面
 */
@OptIn(ExperimentalPermissionsApi::class)
@Composable
private fun CameraPermissionRequest(
    permissionState: PermissionState,
    onNavigateBack: () -> Unit
) {
    QrScannerPermissionView(
        onRequestPermission = { permissionState.launchPermissionRequest() },
        onNavigateBack = onNavigateBack
    )
}

@Composable
private fun QrCodeScanner(
    onQrCodeScanned: (String) -> Unit,
    onNavigateBack: () -> Unit,
    title: String,
    subtitle: String,
    allowedFormats: Collection<BarcodeFormat>,
    resultValidator: (String) -> Boolean,
    invalidResultMessage: String?,
    diagnosticLabel: String?,
    onDiagnostic: ((String) -> Unit)?,
    bottomContent: @Composable (launchGallery: () -> Unit) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mlKitFormats = remember(allowedFormats) { allowedFormats.toMlKitFormatList() }
    val galleryScanner = remember(mlKitFormats) { createMlKitBarcodeScanner(mlKitFormats) }
    val scanConsumed = remember { AtomicBoolean(false) }
    val diagnostics = remember(diagnosticLabel, onDiagnostic) {
        if (diagnosticLabel != null && onDiagnostic != null) {
            QrScannerDiagnostics(diagnosticLabel, onDiagnostic)
        } else {
            null
        }
    }
    val currentValidator = rememberUpdatedState(resultValidator)
    val currentOnQrCodeScanned = rememberUpdatedState(onQrCodeScanned)
    val currentInvalidResultMessage = rememberUpdatedState(invalidResultMessage)
    var scanGeneration by remember { mutableIntStateOf(0) }
    var pendingRestartReason by remember { mutableStateOf<QrScanRestartReason?>(null) }
    val previewView = remember(context, scanGeneration) {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    var warningMessage by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(warningMessage) {
        if (warningMessage != null) {
            delay(2500L)
            warningMessage = null
        }
    }
    var showOverlay by remember { mutableStateOf(false) }

    val acceptResult: (String?) -> Unit = acceptResult@{ raw ->
        val value = raw?.trim()?.takeIf { it.isNotBlank() } ?: return@acceptResult
        if (currentValidator.value(value) && scanConsumed.compareAndSet(false, true)) {
            diagnostics?.logResultAccepted()
            currentOnQrCodeScanned.value(value)
        }
    }

    val cameraSession = remember(
        context,
        lifecycleOwner,
        previewView,
        mlKitFormats,
        scanGeneration,
        diagnostics
    ) {
        QrCameraScanSession(
            context = context,
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            mlKitFormats = mlKitFormats,
            generation = scanGeneration,
            diagnostics = diagnostics,
            onCandidates = { candidates, _, _ ->
                val value = candidates.firstOrNull(currentValidator.value)
                if (value == null && candidates.isNotEmpty()) warningMessage = currentInvalidResultMessage.value
                value?.let(acceptResult)
                value != null
            },
            onRestartRequested = { reason ->
                if (!scanConsumed.get() && pendingRestartReason == null) {
                    pendingRestartReason = reason
                }
            }
        )
    }
    val currentCameraSession = rememberUpdatedState(cameraSession)

    // 图片选择器 - 使用 GetContent 以兼容所有设备
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            diagnostics?.logGalleryStart()
            processImageWithMlKit(
                context = context,
                uri = uri,
                scanner = galleryScanner,
                diagnostics = diagnostics,
                resultValidator = currentValidator.value,
                onResult = acceptResult,
                onInvalid = {
                    warningMessage = currentInvalidResultMessage.value ?: context.getString(R.string.qr_not_found)
                },
                onNotFound = {
                    warningMessage = context.getString(R.string.qr_not_found)
                }
            )
        }
    }

    DisposableEffect(galleryScanner) {
        onDispose { runCatching { galleryScanner.close() } }
    }

    DisposableEffect(cameraSession) {
        cameraSession.start()
        onDispose { cameraSession.close() }
    }

    LaunchedEffect(cameraSession, scanConsumed) {
        while (!scanConsumed.get()) {
            delay(QR_SCAN_HEALTH_TICK_MS)
            cameraSession.tick()
        }
    }

    LaunchedEffect(pendingRestartReason) {
        pendingRestartReason ?: return@LaunchedEffect
        delay(QR_SCAN_SESSION_RESTART_DELAY_MS)
        scanGeneration += 1
        pendingRestartReason = null
    }

    LaunchedEffect(diagnostics) {
        val activeDiagnostics = diagnostics ?: return@LaunchedEffect
        activeDiagnostics.logScannerStarted(
            requestedFormats = allowedFormats.size,
            mlKitFormats = mlKitFormats.size
        )
        while (!scanConsumed.get()) {
            delay(QR_SCAN_DIAG_HEARTBEAT_MS)
            activeDiagnostics.logHeartbeat(currentCameraSession.value.isProcessingFrame())
        }
    }

    LaunchedEffect(Unit) {
        showOverlay = true
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        QrScannerOverlay(
            title = title,
            subtitle = subtitle,
            warningMessage = warningMessage,
            showOverlay = showOverlay,
            onNavigateBack = onNavigateBack,
            bottomContent = {
                bottomContent { photoPickerLauncher.launch("image/*") }
            }
        )
    }
}

@Composable
private fun DefaultQrScannerBottomContent(
    launchGallery: () -> Unit
) {
    QrScannerGalleryActionButton(
        text = stringResource(R.string.qr_pick_from_gallery),
        onClick = launchGallery,
        modifier = Modifier.widthIn(min = 196.dp, max = 280.dp)
    )
}


private fun processImageWithMlKit(
    context: Context,
    uri: Uri,
    scanner: BarcodeScanner,
    diagnostics: QrScannerDiagnostics?,
    resultValidator: (String) -> Boolean,
    onResult: (String) -> Unit,
    onInvalid: () -> Unit,
    onNotFound: () -> Unit
) {
    val startedAt = SystemClock.elapsedRealtime()
    val image = runCatching { InputImage.fromFilePath(context, uri) }
        .getOrElse {
            diagnostics?.logGalleryDecodeFailed(it)
            onNotFound()
            return
        }

    scanner.process(image)
        .addOnSuccessListener { barcodes ->
            val candidates = barcodes
                .flatMap { it.candidateValues() }
                .distinct()
            when (val value = candidates.firstOrNull(resultValidator)) {
                null -> {
                    if (candidates.isEmpty()) {
                        diagnostics?.logGalleryResult(
                            durationMs = SystemClock.elapsedRealtime() - startedAt,
                            barcodeCount = barcodes.size,
                            candidateCount = candidates.size,
                            matched = false,
                            invalid = false
                        )
                        onNotFound()
                    } else {
                        diagnostics?.logGalleryResult(
                            durationMs = SystemClock.elapsedRealtime() - startedAt,
                            barcodeCount = barcodes.size,
                            candidateCount = candidates.size,
                            matched = false,
                            invalid = true
                        )
                        onInvalid()
                    }
                }
                else -> {
                    diagnostics?.logGalleryResult(
                        durationMs = SystemClock.elapsedRealtime() - startedAt,
                        barcodeCount = barcodes.size,
                        candidateCount = candidates.size,
                        matched = true,
                        invalid = false
                    )
                    onResult(value)
                }
            }
        }
        .addOnFailureListener {
            diagnostics?.logGalleryScanFailed(it)
            onNotFound()
        }
}

private const val QR_SCAN_DIAG_HEARTBEAT_MS = 30_000L
private const val QR_SCAN_HEALTH_TICK_MS = 500L
private const val QR_SCAN_SESSION_RESTART_DELAY_MS = 450L

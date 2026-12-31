package com.dailyplazaa.pos.feature.billing

import android.Manifest
import android.content.pm.PackageManager
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosModalBottomSheet
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosSheetActionIcon
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHeaderIcon
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetQuietCloseButton
import com.dailyplazaa.pos.core.designsystem.components.PosSheetScaffold
import com.dailyplazaa.pos.core.designsystem.components.PosSheetInlineHelpCard
import com.dailyplazaa.pos.core.designsystem.components.PosSheetTourId
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.buildSheetSpotlightSteps
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.components.CatalogItemForm
import com.dailyplazaa.pos.core.designsystem.components.CatalogItemFormDraft
import com.dailyplazaa.pos.core.domain.ports.BarcodeProductSuggestion
import com.dailyplazaa.pos.core.domain.rules.MoneyFormat
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.platform.scanner.BeepSoundPlayer
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * CameraX + ML Kit Barcode Scanner ModalBottomSheet ported from DailyPlazaa MVP:
 * - Unbinds ProcessCameraProvider cleanly in DisposableEffect.onDispose (fixes camera staying open)
 * - Uses AtomicBoolean single-decode guard + 1200ms debounce to prevent duplicate scans
 * - Uses PreviewView.ImplementationMode.COMPATIBLE so preview renders reliably inside ModalBottomSheet
 * - Supports inline Quick-Add card when a real product barcode is not yet in the local catalog
 */
@OptIn(ExperimentalMaterial3Api::class)
@androidx.camera.core.ExperimentalGetImage
@Composable
fun BarcodeScannerSheet(
    unmatchedBarcode: String?,
    suggestedBarcodeName: String? = null,
    suggestedBarcodeProduct: BarcodeProductSuggestion? = null,
    isSavingQuickAdd: Boolean = false,
    brandOptions: List<String> = emptyList(),
    variantOptions: List<String> = emptyList(),
    categoryOptions: List<String> = emptyList(),
    onBarcodeScanned: (String) -> Unit,
    onQuickAddBarcodeItem: (CatalogItemFormDraft) -> Unit,
    onDismissUnmatched: () -> Unit,
    onRequestCameraPermission: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val ext = MaterialTheme.extendedColors
    val maxHeight = (LocalConfiguration.current.screenHeightDp * 0.84f).dp

    val cameraGranted = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA,
    ) == PackageManager.PERMISSION_GRANTED

    var torchEnabled by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }
    var activeProvider by remember { mutableStateOf<ProcessCameraProvider?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var manualBarcode by rememberSaveable { mutableStateOf("") }
    var lastDecoded by remember { mutableStateOf<String?>(null) }
    var lastScannedAtMs by remember { mutableStateOf(0L) }
    val scanInFlight = remember { AtomicBoolean(false) }
    val isDisposed = remember { AtomicBoolean(false) }

    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }
    val scannerClient = remember { BarcodeScanning.getClient() }

    // Unblock scanner if user dismissed an unmatched barcode prompt to keep scanning
    LaunchedEffect(unmatchedBarcode, lastDecoded) {
        if (unmatchedBarcode == null && lastDecoded != null) {
            delay(BeepSoundPlayer.DEBOUNCE_MS)
            scanInFlight.set(false)
            lastDecoded = null
        }
    }

    LaunchedEffect(torchEnabled, boundCamera) {
        runCatching { boundCamera?.cameraControl?.enableTorch(torchEnabled) }
    }

    // MANDATORY cleanup ported from DailyPlazaa MVP BarcodeScannerSheet.kt
    DisposableEffect(Unit) {
        onDispose {
            isDisposed.set(true)
            runCatching { boundCamera?.cameraControl?.enableTorch(false) }
            runCatching { activeProvider?.unbindAll() }
            runCatching { scannerClient.close() }
            runCatching { analysisExecutor.shutdown() }
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "scannerLaser")
    val laserProgress by pulseTransition.animateFloat(
        initialValue = 0.14f,
        targetValue = 0.86f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "laserY",
    )
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "statusDot",
    )

    var showSheetHelp by remember { mutableStateOf(false) }
    PosModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .heightIn(max = maxHeight)
            .testTag(PosTestTags.SCANNER_SHEET),
    ) {
        PosSheetScaffold(
            title = stringResource(DesignR.string.scanner_title),
            subtitleContent = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ext.success.copy(alpha = dotAlpha)),
                    )
                    Text(
                        text = stringResource(DesignR.string.scanner_subtitle),
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            leading = { PosSheetHeaderIcon(icon = PosIcons.ScanBarcode) },
            trailing = {
                PosSheetHelpButton(expanded = showSheetHelp, onToggle = { showSheetHelp = !showSheetHelp })
                PosSheetActionIcon(
                    icon = if (torchEnabled) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    contentDescription = stringResource(DesignR.string.scanner_torch),
                    onClick = { torchEnabled = !torchEnabled },
                    tint = if (torchEnabled) ext.warningDark else MaterialTheme.colorScheme.onSurfaceVariant,
                    containerColor = if (torchEnabled) ext.warningContainer else Color.Transparent,
                    modifier = Modifier
                        .spotlightTarget(PosSpotlightIds.SHEET_SCANNER_TORCH)
                        .testTag(PosTestTags.SCANNER_TORCH_BTN),
                )
                PosSheetQuietCloseButton(onClick = onDismiss)
            },
            scrollable = true,
            contentSpacing = 12.dp,
        ) {
            PosSheetInlineHelpCard(
                visible = showSheetHelp,
                title = stringResource(DesignR.string.tutorial_bs_step1_title),
                description = stringResource(DesignR.string.tutorial_bs_step1_desc),
                tip = stringResource(DesignR.string.tutorial_bs_step1_tip),
                spotlightSteps = buildSheetSpotlightSteps(PosSheetTourId.BARCODE_SCANNER),
                tourCtaLabel = stringResource(DesignR.string.sheet_cta_scanner),
                onDismiss = { showSheetHelp = false },
            )

            // Compact Manual Barcode Entry Bar (replaced by Scanned/Rescan strip when filling the new-barcode form)
            if (unmatchedBarcode == null) Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .spotlightTarget(PosSpotlightIds.SHEET_SCANNER_MANUAL),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (manualBarcode.isEmpty()) {
                            Text(
                                text = stringResource(DesignR.string.scanner_manual_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        BasicTextField(
                            value = manualBarcode,
                            onValueChange = { manualBarcode = it.filter { ch -> ch.isDigit() } },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (manualBarcode.isNotBlank()) {
                                        onBarcodeScanned(manualBarcode)
                                        manualBarcode = ""
                                    }
                                },
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag(PosTestTags.SCANNER_MANUAL_INPUT),
                        )
                    }
                    Surface(
                        onClick = {
                            if (manualBarcode.isNotBlank()) {
                                onBarcodeScanned(manualBarcode)
                                manualBarcode = ""
                            }
                        },
                        enabled = manualBarcode.isNotBlank(),
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        color = if (manualBarcode.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .testTag(PosTestTags.SCANNER_MANUAL_ADD),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.add),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (manualBarcode.isNotBlank()) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }

            // Release CameraX immediately when filling the new-barcode form; auto-resumes on save/dismiss
            LaunchedEffect(unmatchedBarcode) {
                if (unmatchedBarcode != null) {
                    runCatching { activeProvider?.unbindAll() }
                } else {
                    scanInFlight.set(false)
                }
            }

            // Live Camera Viewfinder (paused when unmatchedBarcode form is open to save battery & avoid camera conflict)
            if (unmatchedBarcode != null) {
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(DesignR.string.scanner_status_scanned, unmatchedBarcode),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f),
                        )
                        Surface(
                            onClick = {
                                onDismissUnmatched()
                                scanInFlight.set(false)
                            },
                            shape = RoundedCornerShape(DailyPlazaRadii.lg),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.defaultMinSize(minHeight = 36.dp),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.scanner_rescan),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }
                    }
                }
            } else Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .spotlightTarget(PosSpotlightIds.SHEET_SCANNER_CAMERA)
                    .clip(RoundedCornerShape(DailyPlazaRadii.xxl))
                    .background(MaterialTheme.colorScheme.inverseSurface),
                contentAlignment = Alignment.Center,
            ) {
                if (!cameraGranted) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(16.dp),
                    ) {
                        Text(
                            text = stringResource(DesignR.string.scanner_permission_needed),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                        Button(
                            onClick = onRequestCameraPermission,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier.defaultMinSize(minHeight = 44.dp),
                        ) {
                            Text(text = stringResource(DesignR.string.continue_action))
                        }
                    }
                } else {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { viewContext ->
                            val previewView = PreviewView(viewContext).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            }
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(viewContext)
                            cameraProviderFuture.addListener({
                                if (isDisposed.get()) return@addListener
                                runCatching {
                                    val provider = cameraProviderFuture.get()
                                    activeProvider = provider
                                    val preview = Preview.Builder().build().also {
                                        it.surfaceProvider = previewView.surfaceProvider
                                    }
                                    val analysis = ImageAnalysis.Builder()
                                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                        .build()
                                    analysis.setAnalyzer(analysisExecutor) { imageProxy ->
                                        val mediaImage = imageProxy.image
                                        if (mediaImage != null && !scanInFlight.get()) {
                                            val image = InputImage.fromMediaImage(
                                                mediaImage,
                                                imageProxy.imageInfo.rotationDegrees,
                                            )
                                            scannerClient.process(image)
                                                .addOnSuccessListener { barcodes ->
                                                    val value = barcodes
                                                        .firstOrNull { !it.rawValue.isNullOrBlank() }
                                                        ?.rawValue
                                                        ?.trim()
                                                    val now = System.currentTimeMillis()
                                                    val isSameCooldown = value == lastDecoded && (now - lastScannedAtMs) < 2000L
                                                    if (!value.isNullOrBlank() && !isSameCooldown && scanInFlight.compareAndSet(false, true)) {
                                                        lastDecoded = value
                                                        lastScannedAtMs = now
                                                        onBarcodeScanned(value)
                                                    }
                                                }
                                                .addOnCompleteListener { imageProxy.close() }
                                        } else {
                                            imageProxy.close()
                                        }
                                    }
                                    provider.unbindAll()
                                    val selector = if (provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)) {
                                        CameraSelector.DEFAULT_BACK_CAMERA
                                    } else {
                                        CameraSelector.DEFAULT_FRONT_CAMERA
                                    }
                                    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.INITIALIZED)) {
                                        boundCamera = provider.bindToLifecycle(
                                            lifecycleOwner,
                                            selector,
                                            preview,
                                            analysis,
                                        )
                                    }
                                }.onFailure { err ->
                                    cameraError = err.localizedMessage
                                }
                            }, ContextCompat.getMainExecutor(viewContext))
                            previewView
                        },
                    )

                    // Dimmed mask + cutout + 4 corner brackets + animated horizontal laser
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val laserColor = MaterialTheme.colorScheme.error
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val padH = size.width * 0.14f
                        val padV = size.height * 0.16f
                        val left = padH
                        val top = padV
                        val right = size.width - padH
                        val bottom = size.height - padV

                        val maskPath = Path().apply {
                            addRect(Rect(0f, 0f, size.width, size.height))
                            addRoundRect(
                                RoundRect(
                                    rect = Rect(left, top, right, bottom),
                                    cornerRadius = CornerRadius(14.dp.toPx()),
                                ),
                            )
                            fillType = PathFillType.EvenOdd
                        }
                        drawPath(path = maskPath, color = Color.Black.copy(alpha = 0.42f))

                        val bracketLen = 24.dp.toPx()
                        val stroke = 3.dp.toPx()
                        drawLine(primaryColor, Offset(left, top), Offset(left + bracketLen, top), stroke, StrokeCap.Round)
                        drawLine(primaryColor, Offset(left, top), Offset(left, top + bracketLen), stroke, StrokeCap.Round)
                        drawLine(primaryColor, Offset(right, top), Offset(right - bracketLen, top), stroke, StrokeCap.Round)
                        drawLine(primaryColor, Offset(right, top), Offset(right, top + bracketLen), stroke, StrokeCap.Round)
                        drawLine(primaryColor, Offset(left, bottom), Offset(left + bracketLen, bottom), stroke, StrokeCap.Round)
                        drawLine(primaryColor, Offset(left, bottom), Offset(left, bottom - bracketLen), stroke, StrokeCap.Round)
                        drawLine(primaryColor, Offset(right, bottom), Offset(right - bracketLen, bottom), stroke, StrokeCap.Round)
                        drawLine(primaryColor, Offset(right, bottom), Offset(right, bottom - bracketLen), stroke, StrokeCap.Round)

                        val laserY = top + (bottom - top) * laserProgress
                        drawLine(
                            color = laserColor,
                            start = Offset(left + 8.dp.toPx(), laserY),
                            end = Offset(right - 8.dp.toPx(), laserY),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round,
                        )
                    }

                    // Center Auto-Focus Active Pill (matching 05_barcode_scanner_sheet.png)
                    if (lastDecoded == null && cameraError == null) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.align(Alignment.Center),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.65f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.scanner_autofocus_active),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                )
                            }
                            Text(
                                text = stringResource(DesignR.string.scanner_autofocus_sub),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f),
                            )
                        }
                    }

                    // Bottom status pill (ported from DailyPlazaa MVP CounterBarcodeScannerSheet)
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp),
                    ) {
                        val status = lastDecoded?.let { stringResource(DesignR.string.scanner_status_scanned, it) }
                            ?: stringResource(DesignR.string.scanner_status_align)
                        Text(
                            text = status,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        )
                    }

                    cameraError?.let { msg ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(DailyPlazaRadii.lg),
                            border = BorderStroke(1.dp, ext.errorBorder),
                            modifier = Modifier.padding(12.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.scanner_camera_error, msg),
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.errorDark,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Unified Add/Edit product form when a scanned barcode is not yet in catalog
            if (unmatchedBarcode != null) {
                var draft by rememberSaveable(unmatchedBarcode, stateSaver = CatalogItemFormDraft.Saver) {
                    mutableStateOf(CatalogItemFormDraft(barcode = unmatchedBarcode))
                }
                LaunchedEffect(suggestedBarcodeProduct, suggestedBarcodeName) {
                    val p = suggestedBarcodeProduct
                    if (p != null) {
                        draft = draft.copy(
                            name = if (draft.name.isBlank()) p.displayName else draft.name,
                            brand = if (draft.brand.isBlank()) p.brand.orEmpty() else draft.brand,
                            variant = if (draft.variant.isBlank()) p.packSize.orEmpty() else draft.variant,
                            category = if (draft.category.isBlank()) p.category.orEmpty() else draft.category,
                            imageUrl = if (!draft.hasPhoto && !draft.photoRemovedByUser) p.imageUrl else draft.imageUrl,
                            imageSource = if (!draft.hasPhoto && !draft.photoRemovedByUser && !p.imageUrl.isNullOrBlank()) p.source else draft.imageSource,
                        )
                    } else if (!suggestedBarcodeName.isNullOrBlank() && draft.name.isBlank()) {
                        draft = draft.copy(name = suggestedBarcodeName)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(DailyPlazaRadii.xxl),
                    color = ext.warningContainer,
                    border = BorderStroke(1.dp, ext.warningBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(DesignR.string.scanner_quick_add_title, unmatchedBarcode),
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.warningDark,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                onClick = {
                                    onDismissUnmatched()
                                    scanInFlight.set(false)
                                },
                                color = Color.Transparent,
                                modifier = Modifier.defaultMinSize(minWidth = 28.dp, minHeight = 28.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Close, contentDescription = null, tint = ext.warningDark, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        CatalogItemForm(
                            draft = draft,
                            onDraftChange = { draft = it },
                            onSubmit = { onQuickAddBarcodeItem(draft.copy(barcode = unmatchedBarcode)) },
                            submitLabel = stringResource(DesignR.string.product_form_save_add),
                            compactMode = true,
                            barcodeEditable = false,
                            showQtyStepper = true,
                            showLineTotal = true,
                            showSubmitButton = false,
                            isSaving = isSavingQuickAdd,
                            brandOptions = brandOptions,
                            variantOptions = variantOptions,
                            categoryOptions = categoryOptions,
                        )
                    }
                }
                val canSave = draft.name.trim().isNotEmpty() && (MoneyFormat.parseRupees(draft.rate) ?: 0.0) > 0.0
                Button(
                    onClick = { onQuickAddBarcodeItem(draft.copy(barcode = unmatchedBarcode)) },
                    enabled = canSave && !isSavingQuickAdd,
                    shape = RoundedCornerShape(DailyPlazaRadii.xl),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        disabledContainerColor = if (isSavingQuickAdd) MaterialTheme.colorScheme.primary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                        disabledContentColor = if (isSavingQuickAdd) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp),
                ) {
                    if (isSavingQuickAdd) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Text(
                            text = stringResource(DesignR.string.product_form_saving),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.AddShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = stringResource(DesignR.string.product_form_save_add),
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(start = 6.dp),
                        )
                    }
                }
            }


        }
    }
}

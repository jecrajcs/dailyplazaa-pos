package com.dailyplazaa.pos.core.designsystem.components

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.core.content.ContextCompat
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import java.util.Locale
import kotlin.math.abs
import kotlin.math.round


private fun sanitizeDecimal2(raw: String, maxIntDigits: Int = 6): String {
    val sb = StringBuilder()
    var dotSeen = false
    var intCount = 0
    var decCount = 0
    for (c in raw) {
        when {
            c.isDigit() -> {
                if (!dotSeen && intCount < maxIntDigits) {
                    sb.append(c)
                    intCount++
                } else if (dotSeen && decCount < 2) {
                    sb.append(c)
                    decCount++
                }
            }
            c == '.' && !dotSeen -> {
                if (intCount == 0) {
                    sb.append('0')
                    intCount = 1
                }
                sb.append('.')
                dotSeen = true
            }
        }
    }
    return sb.toString()
}

private fun formatRupeeNumber2(value: Double): String {
    val rounded = round(value * 100.0) / 100.0
    val whole = rounded.toLong()
    return if (abs(rounded - whole) < 0.0001) {
        whole.toString()
    } else {
        String.format(Locale.US, "%.2f", rounded)
    }
}

data class CatalogItemFormDraft(
    val name: String = "",
    val rate: String = "",
    val qty: Int = 1,
    val barcode: String = "",
    val brand: String = "",
    val variant: String = "",
    val mrp: String = "",
    val buyRate: String = "",
    val category: String = "",
    val iconKey: String = "box",
    val imageUrl: String? = null,
    val localImagePath: String? = null,
    val imageSource: String? = null,
    val capturedJpegBytes: ByteArray? = null,
    val photoRemovedByUser: Boolean = false,
) {
    val hasPhoto: Boolean
        get() = capturedJpegBytes != null || !localImagePath.isNullOrBlank() || !imageUrl.isNullOrBlank()

    companion object {
        val Saver: Saver<CatalogItemFormDraft, Any> = listSaver(
            save = { d ->
                listOf(
                    d.name,
                    d.rate,
                    d.qty,
                    d.barcode,
                    d.brand,
                    d.variant,
                    d.mrp,
                    d.buyRate,
                    d.category,
                    d.iconKey,
                    d.imageUrl,
                    d.localImagePath,
                    d.imageSource,
                    d.photoRemovedByUser,
                )
            },
            restore = { list ->
                CatalogItemFormDraft(
                    name = list[0] as String,
                    rate = list[1] as String,
                    qty = list[2] as Int,
                    barcode = list[3] as String,
                    brand = list[4] as String,
                    variant = list[5] as String,
                    mrp = list[6] as String,
                    buyRate = list[7] as String,
                    category = list[8] as String,
                    iconKey = list[9] as String,
                    imageUrl = list[10] as String?,
                    localImagePath = list[11] as String?,
                    imageSource = list[12] as String?,
                    photoRemovedByUser = list[13] as Boolean,
                )
            },
        )
    }
}

@Composable
fun CatalogItemForm(
    draft: CatalogItemFormDraft,
    onDraftChange: (CatalogItemFormDraft) -> Unit,
    onSubmit: () -> Unit,
    submitLabel: String,
    submitIcon: ImageVector = Icons.Rounded.AddShoppingCart,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    barcodeEditable: Boolean = true,
    showQtyStepper: Boolean = false,
    showLineTotal: Boolean = false,
    showSubmitButton: Boolean = true,
    isSaving: Boolean = false,
    brandOptions: List<String> = emptyList(),
    variantOptions: List<String> = emptyList(),
    categoryOptions: List<String> = emptyList(),
    onScanBarcodeClick: (() -> Unit)? = null,
) {
    val ext = MaterialTheme.extendedColors
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val nextKeyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Next) })
    val doneKeyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
    var detailsExpanded by rememberSaveable(compactMode) { mutableStateOf(!compactMode) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview(),
    ) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val savedPath = runCatching {
                val maxDim = 320
                val largest = max(bitmap.width, bitmap.height)
                val scaled = if (largest > maxDim && largest > 0) {
                    val ratio = maxDim.toFloat() / largest.toFloat()
                    Bitmap.createScaledBitmap(
                        bitmap,
                        (bitmap.width * ratio).toInt().coerceAtLeast(1),
                        (bitmap.height * ratio).toInt().coerceAtLeast(1),
                        true,
                    )
                } else {
                    bitmap
                }
                val dir = File(context.filesDir, "product_images").apply { if (!exists()) mkdirs() }
                val outFile = File(dir, "cam_${UUID.randomUUID()}.jpg")
                FileOutputStream(outFile).use { fos ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, fos)
                }
                if (scaled !== bitmap) scaled.recycle()
                outFile.absolutePath
            }.getOrNull()
            if (savedPath != null) {
                onDraftChange(
                    draft.copy(
                        capturedJpegBytes = null,
                        imageUrl = null,
                        localImagePath = savedPath,
                        imageSource = "camera",
                        photoRemovedByUser = false,
                    ),
                )
            }
        }
    }

    val launchCameraSafely: () -> Unit = {
        runCatching {
            cameraLauncher.launch(null)
        }.onFailure {
            Toast.makeText(context, "Camera open nahi ho paaya", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        if (granted) {
            launchCameraSafely()
        } else {
            Toast.makeText(context, "Photo lene ke liye Camera permission zaroori hai", Toast.LENGTH_SHORT).show()
        }
    }

    val openCamera: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchCameraSafely()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val rateValue = draft.rate.toDoubleOrNull() ?: 0.0
    val safeQty = draft.qty.coerceAtLeast(1)
    val canSubmit = draft.name.trim().isNotEmpty() && rateValue > 0.0

    val optionalFilledCount = remember(draft, showQtyStepper, barcodeEditable) {
        var c = 0
        if (draft.brand.isNotBlank()) c++
        if (draft.variant.isNotBlank()) c++
        if (draft.buyRate.isNotBlank()) c++
        if (draft.category.isNotBlank()) c++
        if (showQtyStepper && draft.mrp.isNotBlank()) c++
        if (barcodeEditable && draft.barcode.isNotBlank()) c++
        c
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(60.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(DailyPlazaRadii.xl))
                        .clickable { openCamera() },
                    contentAlignment = Alignment.Center,
                ) {
                    ProductThumbnail(
                        iconKey = draft.iconKey,
                        contentDescription = draft.name.ifBlank { stringResource(R.string.product_form_capture_photo) },
                        size = 60.dp,
                        cornerRadius = DailyPlazaRadii.xl,
                        localImagePath = draft.localImagePath,
                        imageUrl = draft.imageUrl,
                        previewBytes = draft.capturedJpegBytes,
                    )
                }
                if (!draft.hasPhoto) {
                    Surface(
                        onClick = { openCamera() },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        border = BorderStroke(1.5.dp, Color.White),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = (-2).dp, y = (-2).dp)
                            .size(22.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = stringResource(R.string.product_form_capture_photo),
                                tint = Color.White,
                                modifier = Modifier.size(12.dp),
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = {
                            onDraftChange(
                                draft.copy(
                                    imageUrl = null,
                                    localImagePath = null,
                                    imageSource = null,
                                    capturedJpegBytes = null,
                                    photoRemovedByUser = true,
                                ),
                            )
                        },
                        shape = CircleShape,
                        color = ext.errorDark,
                        border = BorderStroke(1.5.dp, Color.White),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-2).dp, y = 2.dp)
                            .size(22.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.product_form_remove_photo),
                                tint = Color.White,
                                modifier = Modifier.size(13.dp),
                            )
                        }
                    }
                }
            }

            PosOutlinedTextField(
                value = draft.name,
                onValueChange = { onDraftChange(draft.copy(name = it)) },
                label = stringResource(R.string.product_form_name),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                keyboardActions = nextKeyboardActions,
                modifier = Modifier.weight(1f),
            )
        }

        if (!draft.hasPhoto) {
            val presetIcons = remember {
                listOf("box", "grocery", "snacks", "drink", "household", "care", "hosiery", "medical", "bulb", "tube", "switch", "socket", "wire", "mcb", "fan", "tape", "tool", "pipe", "stationery", "drill", "electrical")
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                presetIcons.forEach { key ->
                    val selected = draft.iconKey == key
                    Surface(
                        onClick = { onDraftChange(draft.copy(iconKey = key)) },
                        shape = RoundedCornerShape(DailyPlazaRadii.lg),
                        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else Color.Transparent,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            ProductThumbnail(
                                iconKey = key,
                                contentDescription = key,
                                size = 36.dp,
                                cornerRadius = DailyPlazaRadii.md,
                            )
                        }
                    }
                }
            }
        }

        if (draft.imageSource == "open_food_facts" && draft.hasPhoto) {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.md),
                color = ext.warningContainer,
                border = BorderStroke(1.dp, ext.warningBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = ext.warningDark,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = stringResource(R.string.product_form_off_disclaimer),
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.warningDark,
                    )
                }
            }
        }

        if (showQtyStepper) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                PosOutlinedTextField(
                    value = draft.rate,
                    onValueChange = { onDraftChange(draft.copy(rate = sanitizeDecimal2(it))) },
                    label = stringResource(R.string.product_form_rate),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = nextKeyboardActions,
                    modifier = Modifier.weight(1.2f),
                )
                PosQuantityStepper(
                    qty = safeQty,
                    decrementEnabled = safeQty > 1,
                    onDecrement = { onDraftChange(draft.copy(qty = (safeQty - 1).coerceAtLeast(1))) },
                    onIncrement = { onDraftChange(draft.copy(qty = safeQty + 1)) },
                    outlinedField = true,
                    label = stringResource(R.string.qty_required_label),
                )
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PosOutlinedTextField(
                    value = draft.rate,
                    onValueChange = { onDraftChange(draft.copy(rate = sanitizeDecimal2(it))) },
                    label = stringResource(R.string.product_form_rate),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = nextKeyboardActions,
                    modifier = Modifier.weight(1f),
                )
                PosOutlinedTextField(
                    value = draft.mrp,
                    onValueChange = { onDraftChange(draft.copy(mrp = sanitizeDecimal2(it))) },
                    label = stringResource(R.string.product_form_mrp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = nextKeyboardActions,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Collapsible Optional Details header + body grouped so parent spacedBy(8.dp) doesn't double up with OutlinedTextField label headroom
        Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            onClick = { detailsExpanded = !detailsExpanded },
            shape = RoundedCornerShape(DailyPlazaRadii.lg),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = stringResource(R.string.product_form_more_details),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        if (optionalFilledCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                modifier = Modifier.size(20.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = optionalFilledCount.toString(),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 11.sp,
                                        ),
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                    if (!detailsExpanded) {
                        Text(
                            text = stringResource(R.string.product_form_more_details_hint),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                val chevronRotation by animateFloatAsState(
                    targetValue = if (detailsExpanded) 180f else 0f,
                    label = "optionalDetailsChevron",
                )
                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(20.dp)
                        .graphicsLayer { rotationZ = chevronRotation },
                )
            }
        }

        AnimatedVisibility(visible = detailsExpanded) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    TypeAheadSelectField(
                        value = draft.brand,
                        onValueChange = { onDraftChange(draft.copy(brand = it)) },
                        options = brandOptions,
                        label = stringResource(R.string.product_form_brand),
                        placeholder = stringResource(R.string.product_form_brand),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = nextKeyboardActions,
                        modifier = Modifier.weight(1f),
                    )
                    TypeAheadSelectField(
                        value = draft.variant,
                        onValueChange = { onDraftChange(draft.copy(variant = it)) },
                        options = variantOptions,
                        label = stringResource(R.string.product_form_variant),
                        placeholder = stringResource(R.string.product_form_variant),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        keyboardActions = nextKeyboardActions,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (showQtyStepper) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PosOutlinedTextField(
                            value = draft.mrp,
                            onValueChange = { onDraftChange(draft.copy(mrp = sanitizeDecimal2(it))) },
                            label = stringResource(R.string.product_form_mrp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = nextKeyboardActions,
                            modifier = Modifier.weight(1f),
                        )
                        PosOutlinedTextField(
                            value = draft.buyRate,
                            onValueChange = { onDraftChange(draft.copy(buyRate = sanitizeDecimal2(it))) },
                            label = stringResource(R.string.product_form_buy_rate),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = nextKeyboardActions,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    TypeAheadSelectField(
                        value = draft.category,
                        onValueChange = { onDraftChange(draft.copy(category = it)) },
                        options = categoryOptions,
                        label = stringResource(R.string.product_form_category),
                        placeholder = stringResource(R.string.product_form_category),
                        keyboardOptions = KeyboardOptions(imeAction = if (barcodeEditable) ImeAction.Next else ImeAction.Done),
                        keyboardActions = if (barcodeEditable) nextKeyboardActions else doneKeyboardActions,
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PosOutlinedTextField(
                            value = draft.buyRate,
                            onValueChange = { onDraftChange(draft.copy(buyRate = sanitizeDecimal2(it))) },
                            label = stringResource(R.string.product_form_buy_rate),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                    keyboardActions = nextKeyboardActions,
                            modifier = Modifier.weight(1f),
                        )
                        TypeAheadSelectField(
                            value = draft.category,
                            onValueChange = { onDraftChange(draft.copy(category = it)) },
                            options = categoryOptions,
                            label = stringResource(R.string.product_form_category),
                            placeholder = stringResource(R.string.product_form_category),
                            keyboardOptions = KeyboardOptions(imeAction = if (barcodeEditable) ImeAction.Next else ImeAction.Done),
                            keyboardActions = if (barcodeEditable) nextKeyboardActions else doneKeyboardActions,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                if (barcodeEditable) {
                    PosOutlinedTextField(
                        value = draft.barcode,
                        onValueChange = { onDraftChange(draft.copy(barcode = it.trim())) },
                        label = stringResource(R.string.product_form_barcode),
                        trailingIcon = onScanBarcodeClick?.let { onScan ->
                            {
                                IconButton(onClick = onScan) {
                                    Icon(
                                        imageVector = PosIcons.ScanBarcode,
                                        contentDescription = stringResource(R.string.product_form_barcode),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = doneKeyboardActions,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        }

        if (showLineTotal && rateValue > 0.0) {
            Surface(
                shape = RoundedCornerShape(DailyPlazaRadii.lg),
                color = ext.successContainer,
                border = BorderStroke(1.dp, ext.successBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.product_form_total),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ext.successDark,
                    )
                    Text(
                        text = "$safeQty × ₹${formatRupeeNumber2(rateValue)} = ₹${formatRupeeNumber2(safeQty * rateValue)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = ext.successDark,
                    )
                }
            }
        }

        if (showSubmitButton) {
            Button(
                onClick = onSubmit,
                enabled = canSubmit && !isSaving,
                shape = RoundedCornerShape(DailyPlazaRadii.xl),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    disabledContainerColor = if (isSaving) MaterialTheme.colorScheme.primary.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    disabledContentColor = if (isSaving) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp),
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        text = stringResource(R.string.product_form_saving),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                } else {
                    Icon(
                        imageVector = submitIcon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = submitLabel,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(start = 6.dp),
                    )
                }
            }
        }
    }
}

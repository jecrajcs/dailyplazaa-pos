package com.dailyplazaa.pos.feature.billing

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.automirrored.outlined.CallSplit
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import com.dailyplazaa.pos.core.designsystem.components.PosDialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyplazaa.pos.core.designsystem.R as DesignR
import com.dailyplazaa.pos.core.designsystem.components.PosCustomerName
import com.dailyplazaa.pos.core.designsystem.components.PosIcons
import com.dailyplazaa.pos.core.designsystem.components.PosOutlinedTextField
import com.dailyplazaa.pos.core.designsystem.components.PosSheetHelpButton
import com.dailyplazaa.pos.core.designsystem.components.PosSpotlightIds
import com.dailyplazaa.pos.core.designsystem.components.spotlightTarget
import com.dailyplazaa.pos.core.designsystem.components.PosSearchTextField
import com.dailyplazaa.pos.core.designsystem.components.PosQuantityStepper
import com.dailyplazaa.pos.core.designsystem.components.PosTestTags
import com.dailyplazaa.pos.core.designsystem.components.ProductThumbnail
import com.dailyplazaa.pos.core.designsystem.theme.DailyPlazaRadii
import com.dailyplazaa.pos.core.designsystem.theme.extendedColors
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.rules.MoneyFormat
import kotlin.math.roundToInt
import com.dailyplazaa.pos.core.domain.rules.ValidationRules
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import java.text.BreakIterator
import kotlinx.coroutines.delay

@Composable
fun BillingTopSearchHeader(
    state: BillingUiState,
    onIntent: (BillingIntent) -> Unit,
    onRequestScan: () -> Unit,
    isReadOnly: Boolean = false,
    onReadOnlyBlocked: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val quickRowState = rememberLazyListState()
    val quickItems = state.filteredCatalog.take(20)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(top = 0.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        SmartEntryBar(
            query = state.searchQuery,
            onQueryChange = { onIntent(BillingIntent.UpdateSearch(it)) },
            onAddAmount = { onIntent(BillingIntent.AddAmountFromSearch) },
            onAddText = { onIntent(BillingIntent.ParseSearchTextToPreview) },
            onScanClick = onRequestScan,
            enabled = !isReadOnly,
            onDisabledClick = onReadOnlyBlocked,
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .alpha(if (isReadOnly) 0.45f else 1f)
                .spotlightTarget(PosSpotlightIds.BILLING_SEARCH_BAR, topInsetDp = 8.dp),
        )

        // Render Quick-Add LazyRow only when items exist so empty state keeps uniform top/bottom padding
        if (quickItems.isNotEmpty()) {
            LazyRow(
                state = quickRowState,
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.BILLING_QUICK_ADD_ROW)
                    .testTag(PosTestTags.BILLING_QUICK_ADD_ROW),
            ) {
                items(
                    items = quickItems,
                    key = { it.itemId },
                ) { item ->
                    Box(modifier = Modifier.alpha(if (isReadOnly) 0.45f else 1f)) {
                        QuickAddCard(
                            item = item,
                            onClick = {
                                if (isReadOnly) onReadOnlyBlocked() else onIntent(BillingIntent.AddCatalogItem(item))
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BillingScreen(
    state: BillingUiState,
    onIntent: (BillingIntent) -> Unit,
    onRequestScan: () -> Unit,
    onRequestVoice: () -> Unit,
    onRequestCameraPermissionInSheet: () -> Unit,
    modifier: Modifier = Modifier,
    isReadOnly: Boolean = false,
    onReadOnlyBlocked: (String) -> Unit = {},
    onOpenTutorials: (() -> Unit)? = null,
    onOpenCartTour: (() -> Unit)? = null,
    showTopEntryPanel: Boolean = true,
) {
    val actionNewBill = stringResource(DesignR.string.read_only_action_new_bill)
    val actionEditCartItem = stringResource(DesignR.string.read_only_action_edit_cart_item)
    val actionRemoveCartItem = stringResource(DesignR.string.read_only_action_remove_cart_item)
    val actionChangeQty = stringResource(DesignR.string.read_only_action_change_qty)
    val actionApplyDiscount = stringResource(DesignR.string.read_only_action_apply_discount)
    val actionSelectCustomer = stringResource(DesignR.string.read_only_action_select_customer)
    val actionCompleteBill = stringResource(DesignR.string.read_only_action_complete_bill)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (showTopEntryPanel) {
            // Region 2A — Top Entry & Quick-Add Panel (Fixed Top)
            BillingTopSearchHeader(
                state = state,
                onIntent = onIntent,
                onRequestScan = onRequestScan,
                isReadOnly = isReadOnly,
                onReadOnlyBlocked = { onReadOnlyBlocked(actionNewBill) },
            )
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.surfaceVariant)
        }

        val activeCustomer = state.selectedCustomer
        if (state.cart.isEmpty() && activeCustomer != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable(
                        onClick = {
                            if (isReadOnly) onReadOnlyBlocked(actionSelectCustomer)
                            else onIntent(BillingIntent.OpenCustomerPicker(true, forCredit = false))
                        },
                    )
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = PosIcons.UserRound,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
                PosCustomerName(
                    name = activeCustomer.name,
                    isVerified = activeCustomer.isVerified,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.extendedColors.onSurfaceStrong,
                    modifier = Modifier.weight(1f),
                )
                Icon(
                    imageVector = PosIcons.ChevronDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.surfaceVariant)
        }

        // Region 2B — Scrollable Cart List
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .padding(top = 8.dp),
        ) {
            if (state.cart.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(DesignR.string.bill_items_count, state.cart.size),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.extendedColors.onSurfaceStrong,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .spotlightTarget(PosSpotlightIds.BILLING_NEWEST_CHIP)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.newest_on_top),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (onOpenCartTour != null) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onOpenCartTour),
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                    contentDescription = stringResource(DesignR.string.tutorial_menu_title),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            if (state.cart.isEmpty()) {
                EmptyCartState(
                    onScan = onRequestScan,
                    onSpeak = onRequestVoice,
                    isReadOnly = isReadOnly,
                    onOpenTutorials = onOpenTutorials,
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .testTag(PosTestTags.BILLING_CART_LIST),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp),
                ) {
                    itemsIndexed(
                        items = state.cart,
                        key = { _, item -> item.lineId },
                    ) { index, item ->
                        Box(
                            modifier = if (index == 0) {
                                Modifier.spotlightTarget(PosSpotlightIds.BILLING_FIRST_CART_ITEM)
                            } else {
                                Modifier
                            },
                        ) {
                            CartItemCard(
                                item = item,
                                isNewest = index == 0,
                                isReadOnly = isReadOnly,
                                onIncrement = {
                                    if (isReadOnly) onReadOnlyBlocked(actionChangeQty) else onIntent(BillingIntent.UpdateCartQty(item.lineId, 1))
                                },
                                onDecrement = {
                                    if (isReadOnly) onReadOnlyBlocked(actionChangeQty) else onIntent(BillingIntent.UpdateCartQty(item.lineId, -1))
                                },
                                onRename = {
                                    if (isReadOnly) onReadOnlyBlocked(actionEditCartItem) else onIntent(BillingIntent.OpenEditCartItemSheet(item))
                                },
                                onDelete = {
                                    if (isReadOnly) onReadOnlyBlocked(actionRemoveCartItem) else onIntent(BillingIntent.RemoveCartItem(item.lineId))
                                },
                            )
                        }
                    }
                }
            }
        }

        // Region 2C — Fixed Checkout Dock (visible when cart is not empty)
        if (state.cart.isNotEmpty()) {
            Box(modifier = Modifier.alpha(if (isReadOnly) 0.45f else 1f)) {
                CheckoutDock(
                    state = state,
                    onOpenDiscount = {
                        if (isReadOnly) onReadOnlyBlocked(actionApplyDiscount) else onIntent(BillingIntent.OpenDiscount(true))
                    },
                    onOpenCustomer = {
                        if (isReadOnly) onReadOnlyBlocked(actionSelectCustomer) else onIntent(BillingIntent.OpenCustomerPicker(true, forCredit = false))
                    },
                    onPay = { mode ->
                        if (isReadOnly) onReadOnlyBlocked(actionCompleteBill) else onIntent(BillingIntent.PayNow(mode))
                    },
                )
            }
        }
    }

    // Rename Dialog (centered 24.dp modal matching spec)
    state.renameLineTarget?.let { target ->
        var text by remember(target.lineId) { mutableStateOf(target.name) }
        PosDialog(
            onDismissRequest = { onIntent(BillingIntent.RequestRename(null)) },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Card(
                shape = RoundedCornerShape(DailyPlazaRadii.sheetTop),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(stringResource(DesignR.string.rename_item_title), style = MaterialTheme.typography.titleLarge)
                    PosOutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        label = stringResource(DesignR.string.rename_item_hint),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TextButton(
                            onClick = { onIntent(BillingIntent.RequestRename(null)) },
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Text(stringResource(DesignR.string.cancel), style = MaterialTheme.typography.labelLarge)
                        }
                        Button(
                            onClick = { onIntent(BillingIntent.ConfirmRename(target.lineId, text)) },
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
                        ) {
                            Text(stringResource(DesignR.string.save), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }

    // Contextual Billing ModalBottomSheets
    if (state.showScannerSheet) {
        val scannerBrandOptions = remember(state.catalog) { state.catalog.mapNotNull { it.brand?.trim()?.takeIf { b -> b.isNotEmpty() } }.distinct() }
        val scannerVariantOptions = remember(state.catalog) { state.catalog.mapNotNull { it.variant?.trim()?.takeIf { v -> v.isNotEmpty() } }.distinct() }
        val scannerCategoryOptions = remember(state.catalog) { state.catalog.mapNotNull { it.category?.trim()?.takeIf { c -> c.isNotEmpty() } }.distinct() }
        BarcodeScannerSheet(
            unmatchedBarcode = state.unmatchedBarcode,
            suggestedBarcodeName = state.suggestedBarcodeName,
            suggestedBarcodeProduct = state.suggestedBarcodeProduct,
            isSavingQuickAdd = state.isSavingQuickAdd,
            brandOptions = scannerBrandOptions,
            variantOptions = scannerVariantOptions,
            categoryOptions = scannerCategoryOptions,
            onBarcodeScanned = { code -> onIntent(BillingIntent.HandleBarcodeScanned(code)) },
            onQuickAddBarcodeItem = { draft ->
                onIntent(
                    BillingIntent.QuickAddBarcodeItem(
                        barcode = draft.barcode,
                        name = draft.name,
                        rate = MoneyFormat.parseRupees(draft.rate)?.roundToInt() ?: 0,
                        qty = draft.qty.coerceAtLeast(1),
                        brand = draft.brand,
                        variant = draft.variant,
                        mrp = MoneyFormat.parseRupees(draft.mrp)?.roundToInt(),
                        buyRate = MoneyFormat.parseRupees(draft.buyRate)?.roundToInt(),
                        category = draft.category,
                        iconKey = draft.iconKey,
                        imageUrl = draft.imageUrl,
                        imageSource = draft.imageSource,
                        capturedJpegBytes = draft.capturedJpegBytes,
                    ),
                )
            },
            onDismissUnmatched = { onIntent(BillingIntent.DismissUnmatchedBarcode) },
            onRequestCameraPermission = onRequestCameraPermissionInSheet,
            onDismiss = { onIntent(BillingIntent.OpenScanner(false)) },
        )
    }
    if (state.showDiscountSheet) {
        DiscountSheet(
            cart = state.cart,
            subtotal = state.subtotal,
            currentDiscount = state.discount,
            onApply = { onIntent(BillingIntent.ApplyDiscount(it)) },
            onDismiss = { onIntent(BillingIntent.OpenDiscount(false)) },
        )
    }
    if (state.showCustomerSheet) {
        CustomerPickerSheet(
            customers = state.customers,
            customerStats = state.customerStats,
            blockedCustomerIds = state.blockedCustomerIds,
            forCredit = state.customerPickerForCredit,
            selectedCustomer = state.selectedCustomer,
            onSelect = { onIntent(BillingIntent.SelectCustomer(it)) },
            onAddCustomer = { name, phone, role, age ->
                onIntent(BillingIntent.AddAndSelectCustomer(name, phone, role, age))
            },
            onUpdateCustomer = { updated ->
                onIntent(BillingIntent.UpdateCustomer(updated))
            },
            onDismiss = { onIntent(BillingIntent.OpenCustomerPicker(false)) },
        )
    }
    state.pendingConfirmPaymentMode?.let { pendingMode ->
        ConfirmPaymentSheet(
            mode = pendingMode,
            total = state.netTotal,
            itemCount = state.cart.sumOf { it.qty },
            customerName = state.selectedCustomer?.name,
            onConfirm = { onIntent(BillingIntent.ConfirmPayment(pendingMode)) },
            onDismiss = { onIntent(BillingIntent.DismissConfirmPayment) },
        )
    }
    if (state.showSplitSheet) {
        SplitPaymentSheet(
            netTotal = state.netTotal,
            discount = state.discount,
            initialDraft = state.splitDraft,
            selectedCustomer = state.selectedCustomer,
            onPickCustomer = { onIntent(BillingIntent.OpenCustomerPicker(true, forCredit = true)) },
            onSave = { onIntent(BillingIntent.SaveSplitBill(it)) },
            onDismiss = { onIntent(BillingIntent.OpenSplitSheet(false)) },
        )
    }
    if (state.parsedPreviewItems.isNotEmpty()) {
        ParsedItemsPreviewSheet(
            items = state.parsedPreviewItems,
            catalog = state.catalog,
            isEditingExisting = state.editingCartLineId != null,
            onDeleteExisting = state.editingCartLineId?.let { editId ->
                { onIntent(BillingIntent.RemoveCartItem(editId)) }
            },
            onItemsChange = { onIntent(BillingIntent.UpdateParsedPreview(it)) },
            onConfirm = { onIntent(BillingIntent.ConfirmParsedPreview) },
            onDismiss = { onIntent(BillingIntent.DismissParsedPreview) },
        )
    }
}

@Composable
private fun SmartEntryBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onAddAmount: () -> Unit,
    onAddText: () -> Unit,
    onScanClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDisabledClick: () -> Unit = {},
) {
    val ext = MaterialTheme.extendedColors
    val numericAmount = remember(query) { ValidationRules.isValidIntegerPrice(query) }
    var isFocused by remember { mutableStateOf(false) }

    val modes = listOf(
        stringResource(DesignR.string.search_mode_1),
        stringResource(DesignR.string.search_mode_2),
        stringResource(DesignR.string.search_mode_3),
        stringResource(DesignR.string.search_mode_4),
        stringResource(DesignR.string.search_mode_5),
        stringResource(DesignR.string.search_mode_6),
    )

    var phraseIndex by remember { mutableIntStateOf(0) }
    var typedText by remember { mutableStateOf("") }
    var cursorVisible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(450L)
            cursorVisible = !cursorVisible
        }
    }

    LaunchedEffect(isFocused, query.isEmpty(), enabled) {
        if (!enabled || isFocused || query.isNotEmpty()) return@LaunchedEffect
        while (true) {
            val target = modes[phraseIndex % modes.size]
            val graphemes = buildList {
                val it = BreakIterator.getCharacterInstance()
                it.setText(target)
                var start = it.first()
                var end = it.next()
                while (end != BreakIterator.DONE) {
                    add(target.substring(start, end))
                    start = end
                    end = it.next()
                }
            }
            for (i in 1..graphemes.size) {
                typedText = graphemes.take(i).joinToString("")
                delay(55L)
            }
            delay(1300L)
            for (i in graphemes.size - 1 downTo 0) {
                typedText = graphemes.take(i).joinToString("")
                delay(28L)
            }
            delay(280L)
            phraseIndex = (phraseIndex + 1) % modes.size
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        PosSearchTextField(
            value = query,
            onValueChange = onQueryChange,
            label = stringResource(DesignR.string.search_placeholder),
            shape = RoundedCornerShape(DailyPlazaRadii.xxl),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = {
                    when {
                        numericAmount != null -> onAddAmount()
                        query.trim().isNotEmpty() -> onAddText()
                    }
                },
            ),
            labelContent = {
                if (!isFocused && query.isEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = typedText.ifEmpty { stringResource(DesignR.string.search_placeholder) },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (cursorVisible && typedText.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .padding(start = 1.dp)
                                    .width(2.dp)
                                    .height(14.dp)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                        }
                    }
                } else {
                    Text(
                        text = stringResource(DesignR.string.search_placeholder),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            },
            trailingIcon = {
                if (numericAmount != null) {
                    Surface(
                        onClick = onAddAmount,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag(PosTestTags.BILLING_ADD_AMOUNT_BTN),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.add_amount_chip, numericAmount),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                } else if (query.trim().isNotEmpty()) {
                    Surface(
                        onClick = onAddText,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag(PosTestTags.BILLING_ADD_AMOUNT_BTN),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            Text(
                                text = stringResource(DesignR.string.add_text_chip),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                            )
                        }
                    }
                } else {
                    Surface(
                        onClick = onScanClick,
                        shape = RoundedCornerShape(DailyPlazaRadii.xl),
                        color = Color.Transparent,
                        modifier = Modifier
                            .padding(end = 2.dp)
                            .size(44.dp)
                            .testTag(PosTestTags.BILLING_SCAN_BTN),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = PosIcons.ScanBarcode,
                                contentDescription = stringResource(DesignR.string.scan_barcode),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .onFocusChanged { isFocused = it.isFocused }
                .testTag(PosTestTags.BILLING_SEARCH_INPUT),
        )
        if (!enabled) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(DailyPlazaRadii.xxl))
                    .clickable(onClick = onDisabledClick),
            )
        }
    }
}

@Composable
private fun QuickAddCard(
    item: CatalogItem,
    onClick: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .width(176.dp)
            .height(IntrinsicSize.Min)
            .defaultMinSize(minHeight = 58.dp),
    ) {
        Row(
            modifier = Modifier.padding(end = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProductThumbnail(
                iconKey = item.iconKey,
                contentDescription = item.name,
                size = 58.dp,
                cornerRadius = 0.dp,
                localImagePath = item.localImagePath,
                imageUrl = item.imageUrl,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 6.dp),
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.padding(top = 3.dp),
                ) {
                    if (item.hasSavings && item.mrp != null) {
                        Text(
                            text = "₹${item.mrp}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.LineThrough,
                            ),
                            color = ext.onSurfaceMuted,
                            softWrap = false,
                        )
                    }
                    Text(
                        text = "₹${item.rate}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = ext.successDark,
                        softWrap = false,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCartState(
    onScan: () -> Unit,
    onSpeak: () -> Unit,
    isReadOnly: Boolean = false,
    onOpenTutorials: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val ext = MaterialTheme.extendedColors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 4.dp, bottom = 12.dp),
    ) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = PosIcons.ReceiptIndianRupee,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = stringResource(DesignR.string.empty_cart_title),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(DesignR.string.empty_cart_subtitle),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
            }
            Row(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .fillMaxWidth()
                    .spotlightTarget(PosSpotlightIds.BILLING_EMPTY_ACTIONS),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                EmptyActionTile(
                    icon = PosIcons.ScanBarcode,
                    iconBg = MaterialTheme.colorScheme.primaryContainer,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = stringResource(DesignR.string.action_scan),
                    subtitle = stringResource(DesignR.string.action_scan_sub),
                    onClick = onScan,
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (isReadOnly) 0.45f else 1f),
                )
                EmptyActionTile(
                    icon = PosIcons.Mic,
                    iconBg = MaterialTheme.colorScheme.secondaryContainer,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    title = stringResource(DesignR.string.action_speak_ai),
                    subtitle = stringResource(DesignR.string.action_speak_ai_sub),
                    onClick = onSpeak,
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (isReadOnly) 0.45f else 1f),
                )
            }
        }
        if (onOpenTutorials != null) {
            Surface(
                onClick = onOpenTutorials,
                shape = CircleShape,
                color = Color.Transparent,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .defaultMinSize(minHeight = 36.dp)
                    .testTag(PosTestTags.BILLING_TUTORIAL_BTN),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                    Text(
                        text = stringResource(DesignR.string.tutorial_blank_screen_cta),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyActionTile(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = modifier.defaultMinSize(minHeight = 56.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.extendedColors.onSurfaceMuted,
                    maxLines = 1,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CartItemCard(
    item: CartItem,
    isNewest: Boolean,
    isReadOnly: Boolean = false,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    var flashHighlight by remember(item.lineId, item.qty, isNewest) { mutableStateOf(isNewest) }
    LaunchedEffect(item.lineId, item.qty, isNewest) {
        if (isNewest) {
            flashHighlight = true
            delay(2500L)
            flashHighlight = false
        }
    }
    val cardBg = if (flashHighlight) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val cardBorder = when {
        flashHighlight -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        isNewest -> BorderStroke(1.5.dp, ext.primaryBorder)
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }
    Surface(
        shape = RoundedCornerShape(DailyPlazaRadii.xxl),
        color = cardBg,
        border = cardBorder,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
        ) {
            ProductThumbnail(
                iconKey = item.iconKey,
                contentDescription = item.name,
                size = 64.dp,
                cornerRadius = DailyPlazaRadii.xl,
                localImagePath = item.localImagePath,
                imageUrl = item.imageUrl,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(DailyPlazaRadii.md))
                    .clickable(onClick = onRename),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                if (!item.variant.isNullOrBlank()) {
                    Text(
                        text = item.variant!!,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                        color = ext.onSurfaceMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp),
                ) {
                    if (item.mrp != null && item.mrp!! > item.rate) {
                        Text(
                            text = "₹${item.mrp!! * item.qty}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.LineThrough,
                            ),
                            color = ext.onSurfaceMuted,
                            softWrap = false,
                        )
                    }
                    Text(
                        text = "₹${item.lineSubtotal}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        softWrap = false,
                    )
                    if (item.qty > 1) {
                        Text(
                            text = "(₹${item.rate} × ${item.qty})",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = ext.successDark,
                            softWrap = false,
                        )
                    }
                }
            }

            val actionAlpha = if (isReadOnly) 0.45f else 1f
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onRename,
                        shape = RoundedCornerShape(DailyPlazaRadii.md),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, ext.primaryBorder),
                        modifier = Modifier
                            .size(32.dp)
                            .alpha(actionAlpha)
                            .then(if (isNewest) Modifier.spotlightTarget(PosSpotlightIds.BILLING_FIRST_ITEM_EDIT) else Modifier),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = PosIcons.Pencil,
                                contentDescription = stringResource(DesignR.string.edit),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Surface(
                        onClick = onDelete,
                        shape = RoundedCornerShape(DailyPlazaRadii.md),
                        color = MaterialTheme.colorScheme.errorContainer,
                        border = BorderStroke(1.dp, ext.errorBorder),
                        modifier = Modifier
                            .size(32.dp)
                            .alpha(actionAlpha)
                            .then(if (isNewest) Modifier.spotlightTarget(PosSpotlightIds.BILLING_FIRST_ITEM_DELETE) else Modifier),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = PosIcons.Trash2,
                                contentDescription = stringResource(DesignR.string.delete_item_desc),
                                tint = ext.errorDark,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                PosQuantityStepper(
                    qty = item.qty,
                    onDecrement = onDecrement,
                    onIncrement = onIncrement,
                    modifier = Modifier
                        .alpha(actionAlpha)
                        .then(if (isNewest) Modifier.spotlightTarget(PosSpotlightIds.BILLING_FIRST_ITEM_STEPPER) else Modifier),
                )
            }
        }
    }
}

@Composable
private fun CheckoutDock(
    state: BillingUiState,
    onOpenDiscount: () -> Unit,
    onOpenCustomer: () -> Unit,
    onPay: (PaymentMode) -> Unit,
) {
    val ext = MaterialTheme.extendedColors
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp)
            .testTag(PosTestTags.BILLING_CHECKOUT_DOCK),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.outlineVariant)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Row 1: Total + Pieces + Savings | Discount + Customer
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .spotlightTarget(PosSpotlightIds.BILLING_CHECKOUT_TOTAL),
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            if (state.discount > 0) {
                                Text(
                                    text = "₹${state.subtotal}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        textDecoration = TextDecoration.LineThrough,
                                    ),
                                    color = ext.onSurfaceMuted,
                                )
                            }
                            Text(
                                text = "₹${state.netTotal}",
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = stringResource(DesignR.string.total_pieces, state.totalPieces),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                        if (state.totalSavings > 0) {
                            Surface(
                                shape = CircleShape,
                                color = ext.successContainer,
                                border = BorderStroke(1.dp, ext.successBorder),
                                modifier = Modifier.padding(top = 5.dp),
                            ) {
                                Text(
                                    text = stringResource(DesignR.string.saved_amount, state.totalSavings),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = ext.successDark,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.spotlightTarget(PosSpotlightIds.BILLING_CUSTOMER_DISCOUNT),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val hasDisc = state.discount > 0
                        Surface(
                            onClick = onOpenDiscount,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (hasDisc) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, if (hasDisc) MaterialTheme.colorScheme.primary else ext.primaryBorder),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .spotlightTarget(PosSpotlightIds.BILLING_DISCOUNT_BTN)
                                .testTag(PosTestTags.BILLING_DISCOUNT_BTN),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = if (hasDisc) {
                                        stringResource(DesignR.string.discount_applied, state.discount)
                                    } else {
                                        stringResource(DesignR.string.add_discount)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (hasDisc) Color.White else MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenCustomer,
                            shape = RoundedCornerShape(DailyPlazaRadii.xl),
                            color = if (state.selectedCustomer != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (state.selectedCustomer != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 44.dp)
                                .widthIn(max = 148.dp)
                                .spotlightTarget(PosSpotlightIds.BILLING_CUSTOMER_BTN)
                                .testTag(PosTestTags.BILLING_CUSTOMER_BTN),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = PosIcons.UserRound,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = state.selectedCustomer?.name ?: stringResource(DesignR.string.customer),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Icon(
                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp),
                                )
                            }
                        }
                    }
                }

                // Row 2: 4 Payment Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .spotlightTarget(PosSpotlightIds.BILLING_PAY_MODES),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PayModeButton(
                        label = stringResource(DesignR.string.pay_cash),
                        icon = PosIcons.Banknote,
                        containerColor = ext.success,
                        contentColor = Color.White,
                        border = null,
                        onClick = { onPay(PaymentMode.CASH) },
                        modifier = Modifier
                            .weight(1f)
                            .spotlightTarget(PosSpotlightIds.BILLING_PAY_CASH)
                            .testTag(PosTestTags.BILLING_PAY_CASH),
                    )
                    PayModeButton(
                        label = stringResource(DesignR.string.pay_upi),
                        icon = PosIcons.QrCode,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White,
                        border = null,
                        onClick = { onPay(PaymentMode.UPI) },
                        modifier = Modifier
                            .weight(1f)
                            .spotlightTarget(PosSpotlightIds.BILLING_PAY_UPI)
                            .testTag(PosTestTags.BILLING_PAY_UPI),
                    )
                    val selectedCust = state.selectedCustomer
                    val isCreditBlocked = selectedCust != null && state.blockedCustomerIds.contains(selectedCust.customerId)
                    val canCredit = selectedCust != null && !isCreditBlocked
                    PayModeButton(
                        label = stringResource(DesignR.string.pay_credit),
                        icon = PosIcons.BookOpen,
                        containerColor = if (canCredit) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.errorContainer,
                        contentColor = if (canCredit) Color.White else ext.errorLight,
                        border = if (canCredit) null else BorderStroke(1.dp, ext.errorBorder),
                        onClick = { onPay(PaymentMode.CREDIT) },
                        modifier = Modifier
                            .weight(1f)
                            .spotlightTarget(PosSpotlightIds.BILLING_PAY_CREDIT)
                            .testTag(PosTestTags.BILLING_PAY_CREDIT),
                    )
                    PayModeButton(
                        label = stringResource(DesignR.string.pay_split),
                        icon = PosIcons.Split,
                        containerColor = ext.warningDark,
                        contentColor = Color.White,
                        border = null,
                        onClick = { onPay(PaymentMode.SPLIT) },
                        modifier = Modifier
                            .weight(1f)
                            .spotlightTarget(PosSpotlightIds.BILLING_PAY_SPLIT)
                            .testTag(PosTestTags.BILLING_PAY_SPLIT),
                    )
                }
            }
        }
    }
}

@Composable
private fun PayModeButton(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    border: BorderStroke?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = border,
        modifier = modifier.height(56.dp),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterVertically),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(18.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = contentColor,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

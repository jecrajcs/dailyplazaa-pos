package com.dailyplazaa.pos.feature.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.SplitPaymentDraft
import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.BarcodeLookupOutcome
import com.dailyplazaa.pos.core.domain.ports.BarcodeProductLookupPort
import com.dailyplazaa.pos.core.domain.ports.BarcodeScannerPort
import com.dailyplazaa.pos.core.domain.ports.PerformanceMonitorPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import com.dailyplazaa.pos.core.domain.ports.ProductImagePort
import com.dailyplazaa.pos.core.domain.rules.ValidationRules
import com.dailyplazaa.pos.core.domain.usecase.AddToCartUseCase
import com.dailyplazaa.pos.core.domain.usecase.ApplyDiscountUseCase
import com.dailyplazaa.pos.core.domain.usecase.SaveBillUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

@HiltViewModel
class BillingViewModel @Inject constructor(
    private val repository: PosRepositoryPort,
    private val analytics: AnalyticsPort,
    private val perf: PerformanceMonitorPort,
    private val scannerPort: BarcodeScannerPort,
    private val barcodeLookup: BarcodeProductLookupPort,
    private val productImage: ProductImagePort,
) : ViewModel() {

    private val addToCart = AddToCartUseCase()
    private val applyDiscount = ApplyDiscountUseCase()
    private val saveBill = SaveBillUseCase(repository, analytics, perf)

    private val _uiState = MutableStateFlow(BillingUiState())
    val uiState: StateFlow<BillingUiState> = _uiState.asStateFlow()

    private val onDeviceAiParser = OnDeviceAiBillingParser()

    private val _effects = MutableSharedFlow<BillingEffect>(extraBufferCapacity = 8)
    val effects: SharedFlow<BillingEffect> = _effects.asSharedFlow()

    @Volatile
    private var isReadOnlyMode: Boolean = false
    private val quickAddInFlight = AtomicBoolean(false)

    @Volatile
    private var lastReadOnlyToastAtMs: Long = 0L

    @Volatile
    private var pendingRestoredCustomerId: String? = null

    fun setReadOnly(readOnly: Boolean) {
        isReadOnlyMode = readOnly
        if (readOnly) {
            _uiState.update { state ->
                state.copy(
                    showScannerSheet = false,
                    unmatchedBarcode = null,
                    suggestedBarcodeName = null,
                    showDiscountSheet = false,
                    showCustomerSheet = false,
                    customerPickerForCredit = false,
                    creditPickerFromPayNow = false,
                    showSplitSheet = false,
                    renameLineTarget = null,
                    parsedPreviewItems = emptyList(),
                    editingCartLineId = null,
                )
            }
        }
    }

    init {
        viewModelScope.launch {
            combine(
                repository.observeCatalog(),
                repository.observeCustomers(),
                repository.observeBills(),
            ) { catalog, customers, bills ->
                val nowEpoch = System.currentTimeMillis()
                val activeBills = bills.filter { it.status == BillStatus.ACTIVE }
                val statsMap = customers.associate { customer ->
                    var totalUdhaar = 0
                    var isOverdue = false
                    var maxReminders = 0
                    activeBills.forEach { bill ->
                        val matches = bill.customerId == customer.customerId ||
                            (customer.phone.isNotBlank() && bill.customerPhone == customer.phone) ||
                            (bill.customerName != null && bill.customerName.equals(customer.name, ignoreCase = true))
                        if (matches && bill.udhaarAmt > 0) {
                            totalUdhaar += bill.udhaarAmt
                            maxReminders = maxOf(maxReminders, bill.reminderCount)
                            if (bill.isOverdue(nowEpoch)) {
                                isOverdue = true
                            }
                        }
                    }
                    customer.customerId to CustomerCreditStats(
                        totalUdhaar = totalUdhaar,
                        isOverdue = isOverdue,
                        maxReminders = maxReminders,
                    )
                }
                Triple(catalog, customers, statsMap)
            }.flowOn(Dispatchers.Default).collect { (catalog, customers, statsMap) ->
                val blockedIds = statsMap.filterValues { it.isCreditBlocked }.keys
                val pendingId = pendingRestoredCustomerId
                val matchedPending = if (pendingId != null) {
                    customers.firstOrNull { it.customerId == pendingId }
                } else {
                    null
                }
                if (matchedPending != null) {
                    pendingRestoredCustomerId = null
                }
                _uiState.update { state ->
                    val syncedSelected = when {
                        state.selectedCustomer != null ->
                            customers.firstOrNull { it.customerId == state.selectedCustomer.customerId }
                                ?: state.selectedCustomer
                        matchedPending != null -> matchedPending
                        else -> null
                    }
                    val catalogById = catalog.associateBy { it.itemId }
                    val syncedCart = if (state.cart.isEmpty()) {
                        state.cart
                    } else {
                        state.cart.map { line ->
                            val cat = line.itemId?.let { catalogById[it] }
                            if (cat != null && (line.imageUrl.isNullOrBlank() || line.localImagePath.isNullOrBlank())) {
                                line.copy(
                                    imageUrl = line.imageUrl ?: cat.imageUrl,
                                    localImagePath = line.localImagePath ?: cat.localImagePath,
                                )
                            } else {
                                line
                            }
                        }
                    }
                    state.copy(
                        catalog = catalog,
                        filteredCatalog = filterCatalog(catalog, state.searchQuery),
                        cart = syncedCart,
                        customers = customers,
                        selectedCustomer = syncedSelected,
                        customerStats = statsMap,
                        blockedCustomerIds = blockedIds,
                    )
                }
            }
        }

        // Restore persisted active cart draft first, then auto-save subsequent edits
        viewModelScope.launch {
            val rawDraft = runCatching { repository.getSetting(CartDraftSerializer.SETTING_KEY) }.getOrNull()
            val decoded = rawDraft?.let { CartDraftSerializer.decode(it) }
            if (decoded != null && decoded.cart.isNotEmpty() && _uiState.value.cart.isEmpty()) {
                val restoredCustomer = decoded.selectedCustomerId?.let { custId ->
                    _uiState.value.customers.firstOrNull { it.customerId == custId }
                }
                pendingRestoredCustomerId = if (restoredCustomer == null) decoded.selectedCustomerId else null
                _uiState.update { state ->
                    if (state.cart.isNotEmpty()) {
                        state
                    } else {
                        state.copy(
                            cart = decoded.cart,
                            discount = decoded.discount,
                            selectedCustomer = restoredCustomer,
                        )
                    }
                }
            }

            _uiState
                .map { state ->
                    Triple(
                        state.cart,
                        state.discount,
                        state.selectedCustomer?.customerId ?: pendingRestoredCustomerId,
                    )
                }
                .distinctUntilChanged()
                .drop(1)
                .collect { (cart, discount, customerId) ->
                    if (isReadOnlyMode) return@collect
                    if (cart.isEmpty()) {
                        pendingRestoredCustomerId = null
                        runCatching { repository.deleteSetting(CartDraftSerializer.SETTING_KEY) }
                    } else {
                        val payload = CartDraftSerializer.encode(
                            cart = cart,
                            discount = discount,
                            selectedCustomerId = customerId,
                        )
                        runCatching { repository.setSetting(CartDraftSerializer.SETTING_KEY, payload) }
                    }
                }
        }
    }


    private fun isAllowedInReadOnly(intent: BillingIntent): Boolean = when (intent) {
        is BillingIntent.UpdateSearch,
        BillingIntent.DismissUnmatchedBarcode,
        BillingIntent.DismissParsedPreview -> true
        is BillingIntent.OpenScanner -> !intent.open
        is BillingIntent.OpenDiscount -> !intent.open
        is BillingIntent.OpenCustomerPicker -> !intent.open
        is BillingIntent.OpenSplitSheet -> !intent.open
        is BillingIntent.RequestRename -> intent.item == null
        else -> false
    }

    fun onIntent(intent: BillingIntent) {
        if (isReadOnlyMode && !isAllowedInReadOnly(intent)) {
            val now = System.currentTimeMillis()
            if (now - lastReadOnlyToastAtMs >= 2500L) {
                lastReadOnlyToastAtMs = now
                _effects.tryEmit(BillingEffect.ShowMessageToast("Read-Only Mode: Update app from Play Store to create or edit bills."))
            }
            return
        }
        when (intent) {
            is BillingIntent.UpdateSearch -> {
                _uiState.update { state ->
                    state.copy(
                        searchQuery = intent.query,
                        filteredCatalog = filterCatalog(state.catalog, intent.query),
                    )
                }
            }
            BillingIntent.AddAmountFromSearch -> {
                val amount = ValidationRules.isValidIntegerPrice(_uiState.value.searchQuery) ?: return
                val generalItem = CartItem(
                    lineId = UUID.randomUUID().toString(),
                    itemId = null,
                    name = "General Item",
                    rate = amount,
                    qty = 1,
                    iconKey = "box",
                )
                _uiState.update { state ->
                    state.copy(
                        cart = addToCart(state.cart, generalItem),
                        searchQuery = "",
                        filteredCatalog = state.catalog,
                    )
                }
            }
            is BillingIntent.AddCatalogItem -> {
                val line = CartItem(
                    lineId = UUID.randomUUID().toString(),
                    itemId = intent.item.itemId,
                    name = intent.item.name,
                    variant = intent.item.variant,
                    mrp = intent.item.mrp,
                    rate = intent.item.rate,
                    qty = 1,
                    iconKey = intent.item.iconKey,
                    imageUrl = intent.item.imageUrl,
                    localImagePath = intent.item.localImagePath,
                )
                _uiState.update { state ->
                    state.copy(cart = addToCart(state.cart, line))
                }
            }
            is BillingIntent.UpdateCartQty -> {
                _uiState.update { state ->
                    val nextCart = addToCart.updateQty(state.cart, intent.lineId, intent.delta)
                    val nextDiscount = if (nextCart.isEmpty()) 0 else state.discount.coerceAtMost(nextCart.sumOf { it.lineSubtotal })
                    state.copy(cart = nextCart, discount = nextDiscount)
                }
            }
            is BillingIntent.RemoveCartItem -> {
                _uiState.update { state ->
                    val nextCart = state.cart.filterNot { it.lineId == intent.lineId }
                    val nextDiscount = if (nextCart.isEmpty()) 0 else state.discount.coerceAtMost(nextCart.sumOf { it.lineSubtotal })
                    val clearEdit = state.editingCartLineId == intent.lineId
                    state.copy(
                        cart = nextCart,
                        discount = nextDiscount,
                        parsedPreviewItems = if (clearEdit) emptyList() else state.parsedPreviewItems,
                        editingCartLineId = if (clearEdit) null else state.editingCartLineId,
                    )
                }
            }
            is BillingIntent.RequestRename -> {
                _uiState.update { it.copy(renameLineTarget = intent.item) }
            }
            is BillingIntent.ConfirmRename -> {
                val trimmed = intent.newName.trim()
                if (trimmed.isNotEmpty() && !ValidationRules.containsBlockedUom(trimmed)) {
                    _uiState.update { state ->
                        state.copy(
                            cart = state.cart.map {
                                if (it.lineId == intent.lineId) it.copy(name = trimmed) else it
                            },
                            renameLineTarget = null,
                        )
                    }
                } else {
                    _uiState.update { it.copy(renameLineTarget = null) }
                }
            }
            is BillingIntent.OpenScanner -> {
                _uiState.update {
                    it.copy(
                        showScannerSheet = intent.open,
                        unmatchedBarcode = if (!intent.open) null else it.unmatchedBarcode,
                        suggestedBarcodeName = if (!intent.open) null else it.suggestedBarcodeName,
                    )
                }
            }
            is BillingIntent.HandleBarcodeScanned -> {
                val code = intent.barcode.trim()
                if (code.isEmpty()) return
                viewModelScope.launch {
                    val found = repository.findCatalogItemByBarcode(code)
                    analytics.logBarcodeScanned(found != null)
                    // Play crisp confirmation beep immediately on every successful ML Kit decode
                    scannerPort.playScanBeep()
                    if (found != null) {
                        val line = CartItem(
                            lineId = UUID.randomUUID().toString(),
                            itemId = found.itemId,
                            name = found.name,
                            variant = found.variant,
                            mrp = found.mrp,
                            rate = found.rate,
                            qty = 1,
                            iconKey = found.iconKey,
                            imageUrl = found.imageUrl,
                            localImagePath = found.localImagePath,
                        )
                        // Add/increment item and keep scanner sheet open for continuous scanning
                        _uiState.update { state ->
                            state.copy(
                                cart = addToCart(state.cart, line),
                                showScannerSheet = true,
                                unmatchedBarcode = null,
                                suggestedBarcodeName = null,
                                suggestedBarcodeProduct = null,
                            )
                        }
                        _effects.emit(BillingEffect.ShowScannedToast(found.name, found.rate))
                    } else {
                        // Barcode not in catalog yet: keep sheet open with inline Quick-Add card
                        _uiState.update { it.copy(unmatchedBarcode = code, suggestedBarcodeName = null, suggestedBarcodeProduct = null) }
                        _effects.emit(BillingEffect.ShowBarcodeNotFound(code))
                        // Silent 2.5s background lookup — zero error UI on miss/offline/timeout
                        when (val lookup = barcodeLookup.lookup(code)) {
                            is BarcodeLookupOutcome.Found -> {
                                analytics.logBarcodeLookupResult(code, hit = true, reason = lookup.suggestion.source)
                                _uiState.update { current ->
                                    if (current.unmatchedBarcode == code) {
                                        current.copy(
                                            suggestedBarcodeName = lookup.suggestion.displayName,
                                            suggestedBarcodeProduct = lookup.suggestion,
                                        )
                                    } else {
                                        current
                                    }
                                }
                            }
                            is BarcodeLookupOutcome.Miss -> {
                                analytics.logBarcodeLookupResult(code, hit = false, reason = lookup.reason)
                            }
                        }
                    }
                }
            }
            is BillingIntent.QuickAddBarcodeItem -> {
                val cleanName = intent.name.trim()
                if (cleanName.isEmpty() || intent.rate <= 0) return
                if (!quickAddInFlight.compareAndSet(false, true)) return
                val cleanBarcode = intent.barcode.trim()
                _uiState.update { it.copy(isSavingQuickAdd = true) }
                viewModelScope.launch {
                  try {
                    val existingItem = repository.findCatalogItemByBarcode(cleanBarcode)
                    val localPath = when {
                        intent.capturedJpegBytes != null -> productImage.saveJpegBytes(cleanBarcode, intent.capturedJpegBytes)
                        !intent.imageUrl.isNullOrBlank() -> productImage.cacheRemoteThumbnail(cleanBarcode, intent.imageUrl)
                        else -> existingItem?.localImagePath
                    }
                    val finalImageUrl = intent.imageUrl?.trim()?.ifEmpty { null }
                        ?: if (intent.capturedJpegBytes == null) existingItem?.imageUrl else null
                    val finalImageSource = when {
                        intent.capturedJpegBytes != null -> "camera"
                        !intent.imageUrl.isNullOrBlank() -> intent.imageSource
                        localPath != null || !finalImageUrl.isNullOrBlank() -> existingItem?.imageSource
                        else -> null
                    }
                    val newItem = CatalogItem(
                        itemId = existingItem?.itemId ?: UUID.randomUUID().toString(),
                        name = cleanName,
                        variant = intent.variant?.trim()?.ifEmpty { null },
                        barcode = cleanBarcode,
                        mrp = intent.mrp,
                        rate = intent.rate,
                        buyRate = intent.buyRate,
                        brand = intent.brand?.trim()?.ifEmpty { null },
                        category = intent.category?.trim()?.ifEmpty { null },
                        iconKey = intent.iconKey.ifBlank { "box" },
                        imageUrl = finalImageUrl,
                        localImagePath = localPath,
                        imageSource = finalImageSource,
                    )
                    repository.upsertCatalogItem(newItem)
                    val line = CartItem(
                        lineId = UUID.randomUUID().toString(),
                        itemId = newItem.itemId,
                        name = newItem.name,
                        variant = newItem.variant,
                        mrp = newItem.mrp,
                        rate = newItem.rate,
                        qty = intent.qty.coerceAtLeast(1),
                        brand = newItem.brand,
                        category = newItem.category,
                        iconKey = newItem.iconKey,
                        imageUrl = newItem.imageUrl,
                        localImagePath = newItem.localImagePath,
                    )
                    _uiState.update { state ->
                        state.copy(
                            cart = addToCart(state.cart, line),
                            showScannerSheet = true,
                            unmatchedBarcode = null,
                            suggestedBarcodeName = null,
                            suggestedBarcodeProduct = null,
                            isSavingQuickAdd = false,
                        )
                    }
                    _effects.emit(BillingEffect.ShowScannedToast(newItem.name, newItem.rate))
                  } finally {
                    quickAddInFlight.set(false)
                    _uiState.update { it.copy(isSavingQuickAdd = false) }
                  }
                }
            }
            BillingIntent.DismissUnmatchedBarcode -> {
                _uiState.update { it.copy(unmatchedBarcode = null, suggestedBarcodeName = null, suggestedBarcodeProduct = null) }
            }
            is BillingIntent.OpenDiscount -> {
                _uiState.update { it.copy(showDiscountSheet = intent.open) }
            }
            is BillingIntent.ApplyDiscount -> {
                _uiState.update { state ->
                    val clamped = applyDiscount(state.subtotal, intent.amount)
                    state.copy(discount = clamped, showDiscountSheet = false)
                }
            }
            is BillingIntent.OpenCustomerPicker -> {
                _uiState.update {
                    it.copy(
                        showCustomerSheet = intent.open,
                        customerPickerForCredit = intent.forCredit,
                        creditPickerFromPayNow = if (!intent.open || !intent.forCredit) false else it.creditPickerFromPayNow,
                    )
                }
            }
            is BillingIntent.SelectCustomer -> {
                val state = _uiState.value
                if (intent.customer != null && state.blockedCustomerIds.contains(intent.customer.customerId) && state.customerPickerForCredit) {
                    viewModelScope.launch {
                        _effects.emit(BillingEffect.ShowCustomerBlocked(intent.customer.name))
                    }
                    return
                }
                val shouldConfirmCredit = state.creditPickerFromPayNow && intent.customer != null && state.cart.isNotEmpty()
                if (shouldConfirmCredit && !ValidationRules.isValidIndianMobile(intent.customer!!.phone)) {
                    viewModelScope.launch {
                        _effects.emit(BillingEffect.ShowCustomerPhoneRequiredForCredit(intent.customer.name))
                    }
                    return
                }
                pendingRestoredCustomerId = null
                _uiState.update {
                    it.copy(
                        selectedCustomer = intent.customer,
                        showCustomerSheet = false,
                        customerPickerForCredit = false,
                        creditPickerFromPayNow = false,
                        pendingConfirmPaymentMode = if (shouldConfirmCredit) PaymentMode.CREDIT else it.pendingConfirmPaymentMode,
                    )
                }
            }
            is BillingIntent.AddAndSelectCustomer -> {
                val cleanPhone = ValidationRules.normalizePhone(intent.phone)
                if (intent.name.isBlank()) return
                val shouldConfirmCredit = _uiState.value.creditPickerFromPayNow && _uiState.value.cart.isNotEmpty()
                viewModelScope.launch {
                    val customer = Customer(
                        customerId = UUID.randomUUID().toString(),
                        name = intent.name.trim(),
                        phone = cleanPhone,
                        role = intent.role,
                        ageGroup = intent.ageGroup,
                        createdAt = System.currentTimeMillis(),
                    )
                    repository.upsertCustomer(customer)
                    val phoneValid = ValidationRules.isValidIndianMobile(cleanPhone)
                    if (shouldConfirmCredit && !phoneValid) {
                        _effects.emit(BillingEffect.ShowCustomerPhoneRequiredForCredit(customer.name))
                    }
                    _uiState.update {
                        it.copy(
                            selectedCustomer = customer,
                            showCustomerSheet = false,
                            customerPickerForCredit = false,
                            creditPickerFromPayNow = false,
                            pendingConfirmPaymentMode = if (shouldConfirmCredit && phoneValid) PaymentMode.CREDIT else it.pendingConfirmPaymentMode,
                        )
                    }
                }
            }
            is BillingIntent.UpdateCustomer -> {
                val cleanName = intent.customer.name.trim()
                if (cleanName.isBlank()) return
                val updated = intent.customer.copy(
                    name = cleanName,
                    phone = ValidationRules.normalizePhone(intent.customer.phone),
                )
                viewModelScope.launch {
                    repository.upsertCustomer(updated)
                    _uiState.update { state ->
                        if (state.selectedCustomer?.customerId == updated.customerId) {
                            state.copy(selectedCustomer = updated)
                        } else {
                            state
                        }
                    }
                }
            }
            is BillingIntent.OpenSplitSheet -> {
                _uiState.update { state ->
                    val defaultPaid = (state.netTotal / 2).coerceAtLeast(0)
                    state.copy(
                        showSplitSheet = intent.open,
                        splitDraft = state.splitDraft.copy(paidNowAmount = defaultPaid),
                    )
                }
            }
            is BillingIntent.PayNow -> {
                val state = _uiState.value
                if (state.cart.isEmpty()) return
                when (intent.mode) {
                    PaymentMode.CREDIT -> {
                        if (state.selectedCustomer == null) {
                            _uiState.update {
                                it.copy(
                                    showCustomerSheet = true,
                                    customerPickerForCredit = true,
                                    creditPickerFromPayNow = true,
                                )
                            }
                            return
                        }
                        if (!ValidationRules.isValidIndianMobile(state.selectedCustomer.phone)) {
                            viewModelScope.launch {
                                _effects.emit(
                                    BillingEffect.ShowCustomerPhoneRequiredForCredit(state.selectedCustomer.name),
                                )
                            }
                            _uiState.update {
                                it.copy(
                                    showCustomerSheet = true,
                                    customerPickerForCredit = true,
                                    creditPickerFromPayNow = true,
                                )
                            }
                            return
                        }
                        if (state.blockedCustomerIds.contains(state.selectedCustomer.customerId)) {
                            viewModelScope.launch {
                                _effects.emit(BillingEffect.ShowCustomerBlocked(state.selectedCustomer.name))
                            }
                            return
                        }
                        persistBill(PaymentMode.CREDIT, null)
                    }
                    PaymentMode.SPLIT -> onIntent(BillingIntent.OpenSplitSheet(true))
                    PaymentMode.CASH, PaymentMode.UPI -> {
                        _uiState.update { it.copy(pendingConfirmPaymentMode = intent.mode) }
                    }
                }
            }
            is BillingIntent.SaveSplitBill -> {
                val state = _uiState.value
                if (state.cart.isEmpty()) return
                val remaining = (state.netTotal - intent.draft.paidNowAmount.coerceIn(0, state.netTotal))
                if (intent.draft.remainingMode == PaymentMode.CREDIT && remaining > 0) {
                    val cust = state.selectedCustomer
                    if (cust == null) {
                        _uiState.update {
                            it.copy(
                                showSplitSheet = false,
                                showCustomerSheet = true,
                                customerPickerForCredit = true,
                                creditPickerFromPayNow = false,
                            )
                        }
                        return
                    }
                    if (!ValidationRules.isValidIndianMobile(cust.phone)) {
                        viewModelScope.launch {
                            _effects.emit(BillingEffect.ShowCustomerPhoneRequiredForCredit(cust.name))
                        }
                        _uiState.update {
                            it.copy(
                                showSplitSheet = false,
                                showCustomerSheet = true,
                                customerPickerForCredit = true,
                                creditPickerFromPayNow = false,
                            )
                        }
                        return
                    }
                    if (state.blockedCustomerIds.contains(cust.customerId)) {
                        viewModelScope.launch {
                            _effects.emit(BillingEffect.ShowCustomerBlocked(cust.name))
                        }
                        return
                    }
                }
                persistBill(PaymentMode.SPLIT, intent.draft)
            }
            is BillingIntent.ExecuteVoiceCommand -> handleVoiceCommand(intent.command)
            is BillingIntent.AddConfirmedVoiceItems -> addConfirmedVoiceItems(intent.items)
            BillingIntent.ParseSearchTextToPreview -> parseSearchTextToPreview()
            is BillingIntent.UpdateParsedPreview -> {
                _uiState.update { it.copy(parsedPreviewItems = intent.items) }
            }
            BillingIntent.ConfirmParsedPreview -> {
                val state = _uiState.value
                val items = state.parsedPreviewItems
                val editingLineId = state.editingCartLineId
                if (items.isNotEmpty()) {
                    confirmAndSaveToCatalog(items, editingLineId)
                }
                _uiState.update { it.copy(parsedPreviewItems = emptyList(), editingCartLineId = null) }
            }
            is BillingIntent.ConfirmPayment -> {
                val state = _uiState.value
                _uiState.update { it.copy(pendingConfirmPaymentMode = null) }
                if (state.cart.isNotEmpty()) {
                    persistBill(intent.mode, null)
                }
            }
            BillingIntent.DismissConfirmPayment -> {
                _uiState.update { it.copy(pendingConfirmPaymentMode = null) }
            }
            BillingIntent.UndoLastBillToDraft -> undoLastSavedBillToDraft()
            BillingIntent.DismissParsedPreview -> {
                _uiState.update { it.copy(parsedPreviewItems = emptyList(), editingCartLineId = null) }
            }
            is BillingIntent.OpenEditCartItemSheet -> {
                _uiState.update {
                    it.copy(
                        parsedPreviewItems = listOf(intent.item),
                        editingCartLineId = intent.item.lineId,
                    )
                }
            }
        }
    }

    suspend fun checkVoiceParserCapability(): VoiceParserCapability =
        onDeviceAiParser.checkCapability()

    suspend fun downloadVoiceAiModel(): VoiceParserCapability =
        onDeviceAiParser.downloadModelWithUserConsent()

    suspend fun parseVoiceItemsSmart(
        raw: String,
        preferredEngine: VoiceParserEngine,
    ): Pair<List<CartItem>, VoiceParserEngine> {
        if (preferredEngine == VoiceParserEngine.SMART_AI) {
            val aiItems = onDeviceAiParser.parseSpokenText(raw, _uiState.value.catalog)
            if (aiItems.isNotEmpty()) {
                return aiItems to VoiceParserEngine.SMART_AI
            }
        }
        return previewVoiceItems(raw) to VoiceParserEngine.LOCAL
    }

    fun previewVoiceItems(raw: String): List<CartItem> {
        val normalized = normalizeDevanagariDigits(raw.trim())
        if (normalized.isEmpty()) return emptyList()
        return parseSpokenToCartItems(normalized, _uiState.value.catalog)
    }

    private fun parseSearchTextToPreview() {
        val trimmed = _uiState.value.searchQuery.trim()
        if (trimmed.isEmpty()) return
        if (ValidationRules.isValidIntegerPrice(trimmed) != null) {
            onIntent(BillingIntent.AddAmountFromSearch)
            return
        }
        val parsed = previewVoiceItems(trimmed)
        val preview = if (parsed.isNotEmpty()) {
            parsed
        } else {
            listOf(
                CartItem(
                    lineId = UUID.randomUUID().toString(),
                    itemId = null,
                    name = trimmed.replaceFirstChar { ch -> ch.uppercase() },
                    variant = null,
                    rate = 0,
                    qty = 1,
                    iconKey = "box",
                ),
            )
        }
        _uiState.update { it.copy(parsedPreviewItems = preview) }
    }

    private fun confirmAndSaveToCatalog(items: List<CartItem>, editingLineId: String?) {
        val valid = items.mapNotNull { item ->
            val cleanName = item.name.trim()
            if (cleanName.isNotEmpty() && item.rate > 0 && item.qty > 0) {
                val assignedId = item.itemId ?: UUID.randomUUID().toString()
                item.copy(itemId = assignedId, name = cleanName)
            } else {
                null
            }
        }
        if (valid.isEmpty()) return

        // Save confirmed entries into the catalog so they no longer show the unconfirmed pencil icon
        val catalogById = _uiState.value.catalog.associateBy { it.itemId }
        viewModelScope.launch {
            valid.forEach { confirmed ->
                val existing = catalogById[confirmed.itemId]
                val finalLocalPath = confirmed.localImagePath ?: existing?.localImagePath
                val finalImageUrl = confirmed.imageUrl ?: existing?.imageUrl
                val finalImageSource = when {
                    !confirmed.localImagePath.isNullOrBlank() && confirmed.localImagePath != existing?.localImagePath -> "camera"
                    finalLocalPath != null || !finalImageUrl.isNullOrBlank() -> existing?.imageSource ?: "camera"
                    else -> null
                }
                repository.upsertCatalogItem(
                    CatalogItem(
                        itemId = confirmed.itemId!!,
                        name = confirmed.name,
                        variant = confirmed.variant,
                        barcode = existing?.barcode,
                        mrp = confirmed.mrp,
                        rate = confirmed.rate,
                        buyRate = existing?.buyRate,
                        brand = confirmed.brand,
                        category = confirmed.category,
                        iconKey = confirmed.iconKey,
                        imageUrl = finalImageUrl,
                        localImagePath = finalLocalPath,
                        imageSource = finalImageSource,
                    ),
                )
            }
        }

        _uiState.update { state ->
            val updatedCart = if (editingLineId != null) {
                val edited = valid.first()
                state.cart.map { row -> if (row.lineId == editingLineId) edited.copy(lineId = editingLineId) else row }
            } else {
                var nextCart = state.cart
                valid.forEach { line -> nextCart = addToCart(nextCart, line) }
                nextCart
            }
            state.copy(
                cart = updatedCart,
                searchQuery = if (editingLineId == null) "" else state.searchQuery,
                filteredCatalog = if (editingLineId == null) state.catalog else state.filteredCatalog,
            )
        }
        val summary = valid.joinToString(", ") { "${it.name} ×${it.qty}" }
        val addedTotal = valid.sumOf { it.rate * it.qty }
        viewModelScope.launch {
            _effects.emit(BillingEffect.ShowScannedToast(summary, addedTotal))
        }
    }

    private fun addConfirmedVoiceItems(items: List<CartItem>) {
        confirmAndSaveToCatalog(items, editingLineId = null)
    }

    private fun handleVoiceCommand(raw: String) {
        val normalized = normalizeDevanagariDigits(raw.trim())
        if (normalized.isEmpty()) return
        val lowerWhole = normalized.lowercase()

        // Direct payment commands when no item/price is spoken
        val isPurePaymentCmd = !Regex("\\d").containsMatchIn(lowerWhole) && lowerWhole.split(Regex("\\s+")).size <= 3
        if (isPurePaymentCmd) {
            when {
                lowerWhole.contains("cash") || lowerWhole.contains("नकद") || lowerWhole.contains("nakad") -> {
                    onIntent(BillingIntent.PayNow(PaymentMode.CASH))
                    return
                }
                lowerWhole.contains("upi") || lowerWhole.contains("यूपीआई") || lowerWhole.contains("online") -> {
                    onIntent(BillingIntent.PayNow(PaymentMode.UPI))
                    return
                }
                lowerWhole.contains("credit") || lowerWhole.contains("udhaar") || lowerWhole.contains("उधार") -> {
                    onIntent(BillingIntent.PayNow(PaymentMode.CREDIT))
                    return
                }
                lowerWhole.contains("split") || lowerWhole.contains("आधा") -> {
                    onIntent(BillingIntent.OpenSplitSheet(true))
                    return
                }
            }
        }

        val catalog = _uiState.value.catalog
        val parsedLines = parseSpokenToCartItems(normalized, catalog)
        if (parsedLines.isNotEmpty()) {
            _uiState.update { state ->
                var updatedCart = state.cart
                parsedLines.forEach { line -> updatedCart = addToCart(updatedCart, line) }
                state.copy(cart = updatedCart, searchQuery = "", filteredCatalog = state.catalog)
            }
            val summary = parsedLines.joinToString(", ") { "${it.name} ×${it.qty}" }
            val addedTotal = parsedLines.sumOf { it.rate * it.qty }
            viewModelScope.launch {
                _effects.emit(BillingEffect.ShowScannedToast(summary, addedTotal))
            }
            return
        }

        onIntent(BillingIntent.UpdateSearch(normalized))
    }

    private fun normalizeDevanagariDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '\u0966'..'\u096F') {
                sb.append(('0'.code + (ch.code - 0x0966)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun parseSpokenToCartItems(text: String, catalog: List<CatalogItem>): List<CartItem> {
        val wordNums = linkedMapOf(
            "एक" to 1, "दो" to 2, "तीन" to 3, "चार" to 4, "पांच" to 5, "पाँच" to 5,
            "छह" to 6, "छ:" to 6, "सात" to 7, "आठ" to 8, "नौ" to 9, "दस" to 10,
            "one" to 1, "ek" to 1, "two" to 2, "do" to 2, "three" to 3, "teen" to 3,
            "four" to 4, "char" to 4, "five" to 5, "paanch" to 5, "panch" to 5,
            "six" to 6, "chhe" to 6, "seven" to 7, "saat" to 7, "eight" to 8, "aath" to 8,
            "nine" to 9, "nau" to 9, "ten" to 10, "das" to 10,
        )
        val stopWords = setOf(
            "का", "की", "के", "को", "में", "मे", "पर", "से", "जिसमें", "जिसमे", "वाला", "वाली", "वाले",
            "पीस", "नग", "यूनिट", "आइटम", "बिल", "सामान", "चीज़", "चीज", "जोड़ो", "जोडो", "जोड़", "जोड़ें", "जोड़ना",
            "डालो", "डाल", "डालें", "लगाओ", "लगा", "करो", "कर", "देना", "दीजिए", "कुल",
            "रुपये", "रुपए", "रुपया", "रुपयों", "रुपैये", "रुपे", "रुप",
            "ka", "ki", "ke", "ko", "mai", "mein", "me", "in", "to", "the", "a", "an", "for", "of", "jisme", "total",
            "wala", "wali", "wale", "pc", "pcs", "piece", "pieces", "unit", "units", "item", "items",
            "bill", "bil", "cheez", "saman", "saaman", "add", "put", "jodo", "jod", "jodna", "dalo", "dal", "lagao", "karo", "kar", "dena",
            "rs", "rupee", "rupees", "rupaye", "rupay", "rupaiye", "rupe", "inr", "please", "pls",
        )
        val variantWords = setOf(
            // Colors (EN / Hinglish / HI)
            "red", "लाल", "रेड", "blue", "नीला", "नीली", "ब्लू", "black", "काला", "काली", "ब्लैक",
            "white", "सफेद", "सफ़ेद", "व्हाइट", "green", "हरा", "हरी", "ग्रीन", "yellow", "पीला", "पीली", "येलो",
            "pink", "गुलाबी", "पिंक", "orange", "नारंगी", "ऑरेंज", "brown", "भूरा", "ब्राउन",
            "grey", "gray", "ग्रे", "purple", "बैंगनी", "पर्पल", "gold", "golden", "गोल्डन", "silver", "सिल्वर",
            "warm", "cool", "daylight", "multi", "multicolor",
            // Sizes / Forms / Flavors
            "small", "छोटा", "छोटी", "medium", "मीडियम", "large", "बड़ा", "बड़ी", "xl", "xxl",
            "mini", "मिनी", "jumbo", "जंबो", "regular", "रेगुलर", "family", "half", "आधा", "full", "फुल",
            "gel", "जेल", "ball", "बॉल", "masala", "मसाला", "plain", "प्लेन", "salted", "नमकीन",
            "spicy", "तीखा", "sweet", "मीठा", "chocolate", "चॉकलेट", "vanilla", "वनीला",
            "strawberry", "स्ट्रॉबेरी", "mango", "आम", "lemon", "नींबू", "neem", "नीम", "rose", "गुलाब",
            "mint", "पुदीना", "aloe", "एलोवेरा", "classic", "strong", "heavy", "light",
        )
        val specTokenRegex = Regex("^\\d+(?:w|watt|ml|l|ltr|litre|g|gm|gram|kg|mm|cm|m|inch|a|amp|v|gb|वाट|लीटर|ग्राम|किलो)$", RegexOption.IGNORE_CASE)
        val unitOnlyTokens = setOf("w", "watt", "ml", "l", "ltr", "litre", "g", "gm", "gram", "kg", "mm", "cm", "m", "inch", "a", "amp", "v", "gb", "वाट", "लीटर", "ग्राम", "किलो")

        fun isVariantToken(tok: String): Boolean {
            val tl = tok.lowercase()
            return tl in variantWords || specTokenRegex.matches(tl)
        }

        fun tokenToQty(tok: String): Int? {
            val tl = tok.lowercase()
            wordNums[tl]?.let { return it }
            val n = tl.toIntOrNull()
            return if (n != null && n in 1..50) n else null
        }

        fun formatVariant(tokens: List<String>): String? {
            val joined = tokens.joinToString(" ").trim()
            return if (joined.isEmpty()) null else joined.replaceFirstChar { it.uppercase() }
        }

        val kwAliases = listOf(
            listOf("बल्ब", "bulb", "bulbs", "led", "एलईडी") to listOf("bulb", "led"),
            listOf("स्विच", "switch", "switches") to listOf("switch"),
            listOf("टेप", "tape", "tapes") to listOf("tape"),
            listOf("कंसील्ड", "concealed", "पैनल", "panel", "12w") to listOf("concealed", "panel"),
            listOf("तार", "वायर", "wire", "wires", "cable") to listOf("wire", "cable"),
            listOf("पंखा", "फैन", "fan", "रेगुलेटर", "regulator") to listOf("fan", "regulator"),
            listOf("एमसीबी", "mcb") to listOf("mcb"),
            listOf("होल्डर", "holder", "holders") to listOf("holder"),
            listOf("सॉकेट", "socket", "sockets") to listOf("socket"),
            listOf("प्लग", "plug", "plugs") to listOf("plug"),
            listOf("ट्यूब", "tube", "batten") to listOf("tube", "batten"),
            listOf("बेल", "bell") to listOf("bell"),
        )
        val commandPhraseRegex = Regex(
            "(?:बिल\\s+में\\s+(?:जोड़\\s+दो|जोड़ो|जोडो|जोड़ें|डाल\\s+दो|डालो|लगा\\s+दो|लगाओ|कर\\s+दो|करो)" +
                "|bill\\s+(?:mai|mein|me)\\s+(?:jod\\s+do|jodo|dal\\s+do|dalo|add\\s+karo|kar\\s+do|karo|lagao)" +
                "|add\\s+(?:to|in)\\s+(?:the\\s+)?bill" +
                "|जोड़\\s+दो|डाल\\s+दो|लगा\\s+दो|कर\\s+दो|jod\\s+do|dal\\s+do|kar\\s+do|add\\s+karo" +
                "|बिल\\s+में|bill\\s+(?:mai|mein|me))",
            RegexOption.IGNORE_CASE,
        )
        val currencyTokenRegex = Regex("(₹|rs\\.?|rupees?|rupaye|rupay|rupaiye|रुपये|रुपए|रुपया|रुपयों|रुपैये|रुपे)", RegexOption.IGNORE_CASE)
        val punctuationRegex = Regex("[।.,?!\"'()\\[\\]{}]")

        val sanitizedWhole = text
            .replace(punctuationRegex, " ")
            .replace(commandPhraseRegex, " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (sanitizedWhole.isEmpty()) return emptyList()

        // Collapse immediate STT duplicate currency stutters (e.g., "₹5 ₹5" -> "₹5")
        val dedupedWhole = sanitizedWhole
            .replace(Regex("(₹\\s*\\d{1,5})\\s+\\1(?=\\s|$)", RegexOption.IGNORE_CASE), "$1")
            .replace(Regex("\\s+"), " ")
            .trim()

        // Split on explicit delimiters first, then further split continuous unpunctuated speech
        // right before every subsequent price anchor (e.g. "₹10 ki 2 pen 20 rupaye ki 1 copy")
        val priceAnchorRegex = Regex(
            "(?:₹\\s*\\d{1,5}|(?:rs\\.?|rupees?|rupaye|rupay|rupaiye|रुपये|रुपए|रुपया|रुपयों|रुपैये|रुपे)\\s*\\d{1,5}|\\d{1,5}\\s*(?:₹|rs\\.?|rupees?|rupaye|rupay|rupaiye|रुपये|रुपए|रुपया|रुपयों|रुपैये|रुपे|का|की|के|में|मे|ka|ki|ke|mein|me)(?=\\s|$))",
            RegexOption.IGNORE_CASE,
        )
        val rawParts = dedupedWhole.split(Regex(",|;|\\+|\\s+और\\s+|\\s+aur\\s+|\\s+and\\s+|\\s+तथा\\s+", RegexOption.IGNORE_CASE))
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        val parts = mutableListOf<String>()
        for (rawPart in rawParts) {
            val matches = priceAnchorRegex.findAll(rawPart).toList()
            if (matches.size <= 1) {
                parts.add(rawPart)
            } else {
                var startIdx = 0
                for (mIdx in 1 until matches.size) {
                    val splitAt = matches[mIdx].range.first
                    val chunk = rawPart.substring(startIdx, splitAt).trim()
                    if (chunk.isNotEmpty()) parts.add(chunk)
                    startIdx = splitAt
                }
                val lastChunk = rawPart.substring(startIdx).trim()
                if (lastChunk.isNotEmpty()) parts.add(lastChunk)
            }
        }

        val result = mutableListOf<CartItem>()
        // Track the last parsed anchor item so trailing variant-only clauses ("ek black") attach to it
        var lastAnchor: CartItem? = null
        var lastAnchorIndex = -1
        var lastAnchorWasSplit = false

        for (part in parts) {
            val low = part.lowercase()
            val hasCurrency = currencyTokenRegex.containsMatchIn(low)
            val allNums = Regex("(\\d{1,5})").findAll(low).mapNotNull { it.groupValues[1].toIntOrNull() }.toList()

            // Extract explicit price adjacent to currency or "ka/ki/ke/mein/का/की/के/में"
            val explicitAmtMatch = Regex(
                "(?:₹|rs\\.?|rupees?|rupaye|rupay|rupaiye|रुपये|रुपए|रुपया|रुपयों|रुपैये|रुपे)\\s*(\\d{1,5})" +
                    "|(\\d{1,5})\\s*(?:₹|rs\\.?|rupees?|rupaye|rupay|rupaiye|रुपये|रुपए|रुपया|रुपयों|रुपैये|रुपे|का|की|के|में|मे|ka|ki|ke|mein|me)(?=\\s|$)",
                RegexOption.IGNORE_CASE,
            ).find(part)
            val explicitAmt = explicitAmtMatch?.let { m ->
                (m.groupValues[1].ifEmpty { m.groupValues[2] }).toIntOrNull()
            }
            val isTotalPriceHint = Regex("(?:(?:₹|rs\\.?|rupees?|rupaye|rupay|रुपये|रुपए|रुपया|\\d+)\\s*(?:में|मे|mein)(?=\\s|$)|(?:total|कुल))", RegexOption.IGNORE_CASE)
                .containsMatchIn(part)

            val partWithoutPrice = if (explicitAmtMatch != null) {
                part.removeRange(explicitAmtMatch.range).replace(Regex("\\s+"), " ").trim()
            } else {
                part
            }
            val rawTokens = partWithoutPrice
                .replace(currencyTokenRegex, " ")
                .split(Regex("\\s+"))
                .map { it.trim() }
                .filter { it.isNotEmpty() && it.lowercase() !in stopWords }

            // Check if this part is a pure variant continuation clause (e.g., "ek black", "2 red")
            if (explicitAmt == null && lastAnchor != null && rawTokens.isNotEmpty()) {
                val qtyTok = tokenToQty(rawTokens.first())
                val restToks = if (qtyTok != null) rawTokens.drop(1) else rawTokens
                if (restToks.isNotEmpty() && restToks.all { isVariantToken(it) }) {
                    val vQty = qtyTok ?: 1
                    val vLabel = formatVariant(restToks)
                    val anchor = lastAnchor!!
                    if (!lastAnchorWasSplit && anchor.variant.isNullOrBlank() && lastAnchorIndex in result.indices) {
                        result[lastAnchorIndex] = anchor.copy(
                            lineId = UUID.randomUUID().toString(),
                            variant = vLabel,
                            qty = vQty,
                        )
                        lastAnchorWasSplit = true
                    } else {
                        result.add(
                            anchor.copy(
                                lineId = UUID.randomUUID().toString(),
                                variant = vLabel,
                                qty = vQty,
                            ),
                        )
                    }
                    continue
                }
            }

            // Detect inline variant breakdown inside the same clause:
            // e.g. "2 pen ek blue" or "2 pen 1 blue 1 black"
            var primaryQty = 1
            var cursor = 0
            if (rawTokens.isNotEmpty()) {
                // Combine "<num> <unit>" like "1 kg" or "500 ml" as spec, not primary qty
                val firstIsSpecPair = rawTokens.size >= 2 &&
                    rawTokens[0].toIntOrNull() != null &&
                    rawTokens[1].lowercase() in unitOnlyTokens
                val q = if (firstIsSpecPair) null else tokenToQty(rawTokens[0])
                if (q != null && (!hasCurrency || explicitAmt != null || rawTokens.size >= 2)) {
                    primaryQty = q
                    cursor = 1
                }
            }

            val baseNameTokens = mutableListOf<String>()
            val baseVariantTokens = mutableListOf<String>()
            val inlineSplits = mutableListOf<Pair<Int, String>>()

            var i = cursor
            while (i < rawTokens.size) {
                val tok = rawTokens[i]
                // Check "<num> <unit>" spec pair (e.g. "500 ml", "1 kg")
                if (i + 1 < rawTokens.size && tok.toIntOrNull() != null && rawTokens[i + 1].lowercase() in unitOnlyTokens) {
                    baseVariantTokens.add("$tok ${rawTokens[i + 1]}")
                    i += 2
                    continue
                }
                // Check inline split pattern:
                // 1) Variant split after base item name: "pen [ek blue] [ek black]"
                // 2) Generic group-list split when base name is empty ("₹5 ke 3 item [ek chaku] [ek pan] [ek tape]")
                val splitQty = tokenToQty(tok)
                if (splitQty != null && i + 1 < rawTokens.size) {
                    if (baseNameTokens.isNotEmpty() && isVariantToken(rawTokens[i + 1])) {
                        val vToks = mutableListOf<String>()
                        var j = i + 1
                        while (j < rawTokens.size && isVariantToken(rawTokens[j])) {
                            vToks.add(rawTokens[j])
                            j++
                        }
                        formatVariant(vToks)?.let { inlineSplits.add(splitQty to it) }
                        i = j
                        continue
                    } else if (baseNameTokens.isEmpty() && primaryQty >= 2) {
                        val nToks = mutableListOf<String>()
                        var j = i + 1
                        while (j < rawTokens.size && tokenToQty(rawTokens[j]) == null) {
                            nToks.add(rawTokens[j])
                            j++
                        }
                        val itemName = nToks.joinToString(" ").trim()
                        if (itemName.length >= 2) {
                            inlineSplits.add(splitQty to itemName.replaceFirstChar { it.uppercase() })
                            i = j
                            continue
                        }
                    }
                }
                if (isVariantToken(tok)) {
                    baseVariantTokens.add(tok)
                } else if (tok.toIntOrNull() == null && tok.lowercase() !in wordNums.keys) {
                    baseNameTokens.add(tok)
                }
                i++
            }

            // Token-based catalog matching using baseNameTokens
            val cleanedTokens = baseNameTokens
                .map { it.lowercase() }
                .map { tok ->
                    when {
                        tok.endsWith("es") && tok.length > 4 -> tok.dropLast(2)
                        tok.endsWith("s") && tok.length > 3 -> tok.dropLast(1)
                        else -> tok
                    }
                }
                .filter { it.length >= 2 }

            var matchedCat: CatalogItem? = catalog.firstOrNull { cat ->
                val catLow = cat.name.lowercase()
                low.contains(catLow) || (cleanedTokens.isNotEmpty() && cleanedTokens.all { tok ->
                    catLow.contains(tok) || (cat.variant?.lowercase()?.contains(tok) == true)
                })
            }
            if (matchedCat == null) {
                for ((spokenKeys, englishTargets) in kwAliases) {
                    if (spokenKeys.any { k -> partWithoutPrice.lowercase().contains(k) }) {
                        matchedCat = catalog.firstOrNull { cat ->
                            val catLow = cat.name.lowercase()
                            englishTargets.any { tgt -> catLow.contains(tgt) }
                        }
                        if (matchedCat != null) break
                    }
                }
            }
            if (matchedCat == null && cleanedTokens.isNotEmpty()) {
                matchedCat = catalog
                    .map { cat ->
                        val hay = "${cat.name} ${cat.variant.orEmpty()}".lowercase()
                        cat to cleanedTokens.count { tok -> hay.contains(tok) }
                    }
                    .filter { it.second > 0 }
                    .maxByOrNull { it.second }
                    ?.first
            }

            val singleVariant = formatVariant(baseVariantTokens)

            if (matchedCat != null) {
                val baseRate = matchedCat.rate
                if (inlineSplits.isNotEmpty()) {
                    val anchor = CartItem(
                        lineId = UUID.randomUUID().toString(),
                        itemId = matchedCat.itemId,
                        name = matchedCat.name,
                        variant = matchedCat.variant,
                        mrp = matchedCat.mrp,
                        rate = baseRate,
                        qty = primaryQty,
                        iconKey = matchedCat.iconKey,
                        imageUrl = matchedCat.imageUrl,
                        localImagePath = matchedCat.localImagePath,
                    )
                    lastAnchor = anchor
                    lastAnchorIndex = result.size
                    lastAnchorWasSplit = true
                    inlineSplits.forEach { (sq, sv) ->
                        result.add(anchor.copy(lineId = UUID.randomUUID().toString(), variant = sv, qty = sq))
                    }
                } else {
                    val item = CartItem(
                        lineId = UUID.randomUUID().toString(),
                        itemId = matchedCat.itemId,
                        name = matchedCat.name,
                        variant = singleVariant ?: matchedCat.variant,
                        mrp = matchedCat.mrp,
                        rate = baseRate,
                        qty = primaryQty,
                        iconKey = matchedCat.iconKey,
                        imageUrl = matchedCat.imageUrl,
                        localImagePath = matchedCat.localImagePath,
                    )
                    lastAnchor = item
                    lastAnchorIndex = result.size
                    lastAnchorWasSplit = false
                    result.add(item)
                }
                continue
            }

            // Uncatalogued / General Item with spoken price
            val fallbackAmt = explicitAmt ?: allNums.lastOrNull()
            if (fallbackAmt != null && fallbackAmt in 1..99999) {
                val rawCleanName = baseNameTokens.joinToString(" ").trim()
                val finalName = if (rawCleanName.length >= 2) {
                    rawCleanName.replaceFirstChar { it.uppercase() }
                } else {
                    "General Item"
                }
                val computedRate = if (isTotalPriceHint && primaryQty > 1 && fallbackAmt % primaryQty == 0) {
                    fallbackAmt / primaryQty
                } else {
                    fallbackAmt
                }
                val anchor = CartItem(
                    lineId = UUID.randomUUID().toString(),
                    itemId = null,
                    name = finalName,
                    variant = singleVariant,
                    rate = computedRate,
                    qty = primaryQty,
                    iconKey = "box",
                )
                if (inlineSplits.isNotEmpty()) {
                    lastAnchor = anchor.copy(variant = null)
                    lastAnchorIndex = result.size
                    lastAnchorWasSplit = true
                    val hasRealBaseName = baseNameTokens.isNotEmpty()
                    inlineSplits.forEach { (sq, sv) ->
                        if (hasRealBaseName) {
                            result.add(anchor.copy(lineId = UUID.randomUUID().toString(), variant = sv, qty = sq))
                        } else {
                            result.add(anchor.copy(lineId = UUID.randomUUID().toString(), name = sv, variant = null, qty = sq))
                        }
                    }
                } else {
                    lastAnchor = anchor
                    lastAnchorIndex = result.size
                    lastAnchorWasSplit = false
                    result.add(anchor)
                }
            }
        }
        return result
    }

    private data class UndoBillSnapshot(
        val billId: String,
        val cart: List<CartItem>,
        val discount: Int,
        val customer: Customer?,
    )

    private var lastUndoSnapshot: UndoBillSnapshot? = null

    private fun undoLastSavedBillToDraft() {
        val snap = lastUndoSnapshot ?: return
        lastUndoSnapshot = null
        viewModelScope.launch {
            val removed = repository.undoBillToDraft(snap.billId)
            if (removed) {
                _uiState.update {
                    it.copy(
                        cart = snap.cart,
                        discount = snap.discount,
                        selectedCustomer = snap.customer,
                        pendingConfirmPaymentMode = null,
                        showSplitSheet = false,
                    )
                }
                _effects.emit(BillingEffect.ShowBillUndoneToast)
            }
        }
    }

    private fun persistBill(mode: PaymentMode, splitDraft: SplitPaymentDraft?) {
        val state = _uiState.value
        val snapshotCart = state.cart
        val snapshotDiscount = state.discount
        val snapshotCustomer = state.selectedCustomer
        viewModelScope.launch {
            val saved = saveBill(
                cart = snapshotCart,
                discount = snapshotDiscount,
                mode = mode,
                customer = snapshotCustomer,
                splitDraft = splitDraft,
            )
            lastUndoSnapshot = UndoBillSnapshot(
                billId = saved.billId,
                cart = snapshotCart,
                discount = snapshotDiscount,
                customer = snapshotCustomer,
            )
            val hadCredit = saved.udhaarAmt > 0
            _uiState.update {
                it.copy(
                    cart = emptyList(),
                    discount = 0,
                    selectedCustomer = null,
                    showSplitSheet = false,
                    pendingConfirmPaymentMode = null,
                    searchQuery = "",
                    filteredCatalog = it.catalog,
                )
            }
            _effects.emit(
                BillingEffect.ShowBillSavedSnackbar(
                    billNo = saved.billNo,
                    total = saved.total,
                    billId = saved.billId,
                    canUndo = true,
                ),
            )
            if (hadCredit) {
                _effects.emit(BillingEffect.RequestNotificationPermissionForCredit)
            }
        }
    }

    private fun filterCatalog(catalog: List<CatalogItem>, query: String): List<CatalogItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return catalog
        val lower = trimmed.lowercase()
        val numeric = trimmed.removePrefix("₹").trim().toIntOrNull()
        return catalog.filter { item ->
            item.name.lowercase().contains(lower) ||
                (item.variant?.lowercase()?.contains(lower) == true) ||
                (item.barcode?.contains(trimmed) == true) ||
                (numeric != null && (item.rate == numeric || item.mrp == numeric))
        }
    }

    override fun onCleared() {
        super.onCleared()
        onDeviceAiParser.close()
    }
}

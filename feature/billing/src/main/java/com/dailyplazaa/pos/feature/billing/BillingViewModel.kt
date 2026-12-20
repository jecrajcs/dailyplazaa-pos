package com.dailyplazaa.pos.feature.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.SplitPaymentDraft
import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.BarcodeScannerPort
import com.dailyplazaa.pos.core.domain.ports.PerformanceMonitorPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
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
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class BillingViewModel @Inject constructor(
    private val repository: PosRepositoryPort,
    private val analytics: AnalyticsPort,
    private val perf: PerformanceMonitorPort,
    private val scannerPort: BarcodeScannerPort,
) : ViewModel() {

    private val addToCart = AddToCartUseCase()
    private val applyDiscount = ApplyDiscountUseCase()
    private val saveBill = SaveBillUseCase(repository, analytics, perf)

    private val _uiState = MutableStateFlow(BillingUiState())
    val uiState: StateFlow<BillingUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<BillingEffect>(extraBufferCapacity = 8)
    val effects: SharedFlow<BillingEffect> = _effects.asSharedFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.observeCatalog(),
                repository.observeCustomers(),
                repository.observeBills(),
            ) { catalog, customers, bills ->
                val blockedIds = bills
                    .filter { it.reminderCount >= Bill.MAX_REMINDERS && it.customerId != null }
                    .mapNotNull { it.customerId }
                    .toSet()
                Triple(catalog, customers, blockedIds)
            }.collect { (catalog, customers, blockedIds) ->
                _uiState.update { state ->
                    state.copy(
                        catalog = catalog,
                        filteredCatalog = filterCatalog(catalog, state.searchQuery),
                        customers = customers,
                        blockedCustomerIds = blockedIds,
                    )
                }
            }
        }
    }

    fun onIntent(intent: BillingIntent) {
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
                        )
                        // Add item AND close scanner sheet immediately (unbinding CameraX via onDispose)
                        _uiState.update { state ->
                            state.copy(
                                cart = addToCart(state.cart, line),
                                showScannerSheet = false,
                                unmatchedBarcode = null,
                            )
                        }
                        _effects.emit(BillingEffect.ShowScannedToast(found.name, found.rate))
                    } else {
                        // Barcode not in catalog yet: keep sheet open with inline Quick-Add card
                        _uiState.update { it.copy(unmatchedBarcode = code) }
                        _effects.emit(BillingEffect.ShowBarcodeNotFound(code))
                    }
                }
            }
            is BillingIntent.QuickAddBarcodeItem -> {
                val cleanName = intent.name.trim()
                if (cleanName.isEmpty() || intent.rate <= 0) return
                viewModelScope.launch {
                    val newItem = CatalogItem(
                        itemId = UUID.randomUUID().toString(),
                        name = cleanName,
                        barcode = intent.barcode.trim(),
                        rate = intent.rate,
                        iconKey = "box",
                    )
                    repository.upsertCatalogItem(newItem)
                    val line = CartItem(
                        lineId = UUID.randomUUID().toString(),
                        itemId = newItem.itemId,
                        name = newItem.name,
                        rate = newItem.rate,
                        qty = 1,
                        iconKey = newItem.iconKey,
                    )
                    _uiState.update { state ->
                        state.copy(
                            cart = addToCart(state.cart, line),
                            showScannerSheet = false,
                            unmatchedBarcode = null,
                        )
                    }
                    _effects.emit(BillingEffect.ShowScannedToast(newItem.name, newItem.rate))
                }
            }
            BillingIntent.DismissUnmatchedBarcode -> {
                _uiState.update { it.copy(unmatchedBarcode = null) }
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
                _uiState.update {
                    it.copy(
                        selectedCustomer = intent.customer,
                        showCustomerSheet = false,
                        customerPickerForCredit = false,
                    )
                }
            }
            is BillingIntent.AddAndSelectCustomer -> {
                val cleanPhone = ValidationRules.normalizePhone(intent.phone)
                if (intent.name.isBlank()) return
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
                    _uiState.update {
                        it.copy(
                            selectedCustomer = customer,
                            showCustomerSheet = false,
                            customerPickerForCredit = false,
                        )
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
                                it.copy(showCustomerSheet = true, customerPickerForCredit = true)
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
                    PaymentMode.CASH, PaymentMode.UPI -> persistBill(intent.mode, null)
                }
            }
            is BillingIntent.SaveSplitBill -> {
                val state = _uiState.value
                if (state.cart.isEmpty()) return
                val remaining = (state.netTotal - intent.draft.paidNowAmount.coerceIn(0, state.netTotal))
                if (intent.draft.remainingMode == PaymentMode.CREDIT && remaining > 0 && state.selectedCustomer == null) {
                    _uiState.update {
                        it.copy(showSplitSheet = false, showCustomerSheet = true, customerPickerForCredit = true)
                    }
                    return
                }
                persistBill(PaymentMode.SPLIT, intent.draft)
            }
            is BillingIntent.ExecuteVoiceCommand -> handleVoiceCommand(intent.command)
        }
    }

    private fun handleVoiceCommand(raw: String) {
        val text = raw.trim()
        if (text.isEmpty()) return
        val lower = text.lowercase()
        val qtyMatch = Regex("^(\\d+)\\s+(.+)$").find(text)
        val qty = qtyMatch?.groupValues?.get(1)?.toIntOrNull()?.coerceAtLeast(1) ?: 1
        val query = qtyMatch?.groupValues?.get(2)?.trim() ?: text

        val matched = _uiState.value.catalog.firstOrNull {
            it.name.lowercase().contains(query.lowercase()) ||
                (it.variant?.lowercase()?.contains(query.lowercase()) == true)
        }
        if (matched != null) {
            val line = CartItem(
                lineId = UUID.randomUUID().toString(),
                itemId = matched.itemId,
                name = matched.name,
                variant = matched.variant,
                mrp = matched.mrp,
                rate = matched.rate,
                qty = qty,
                iconKey = matched.iconKey,
            )
            _uiState.update { it.copy(cart = addToCart(it.cart, line)) }
            viewModelScope.launch {
                _effects.emit(BillingEffect.ShowScannedToast("${matched.name} ×$qty", matched.rate * qty))
            }
            return
        }

        val price = ValidationRules.isValidIntegerPrice(query)
        if (price != null) {
            val line = CartItem(
                lineId = UUID.randomUUID().toString(),
                itemId = null,
                name = "General Item",
                rate = price,
                qty = qty,
                iconKey = "box",
            )
            _uiState.update { it.copy(cart = addToCart(it.cart, line)) }
            return
        }

        if (lower.contains("cash") || lower.contains("नकद")) {
            onIntent(BillingIntent.PayNow(PaymentMode.CASH))
        } else if (lower.contains("upi") || lower.contains("यूपीआई")) {
            onIntent(BillingIntent.PayNow(PaymentMode.UPI))
        } else {
            onIntent(BillingIntent.UpdateSearch(text))
        }
    }

    private fun persistBill(mode: PaymentMode, splitDraft: SplitPaymentDraft?) {
        val state = _uiState.value
        viewModelScope.launch {
            val saved = saveBill(
                cart = state.cart,
                discount = state.discount,
                mode = mode,
                customer = state.selectedCustomer,
                splitDraft = splitDraft,
            )
            val hadCredit = saved.udhaarAmt > 0
            _uiState.update {
                it.copy(
                    cart = emptyList(),
                    discount = 0,
                    selectedCustomer = null,
                    showSplitSheet = false,
                    searchQuery = "",
                    filteredCatalog = it.catalog,
                )
            }
            _effects.emit(BillingEffect.ShowBillSavedSnackbar(saved.billNo, saved.total))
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
}

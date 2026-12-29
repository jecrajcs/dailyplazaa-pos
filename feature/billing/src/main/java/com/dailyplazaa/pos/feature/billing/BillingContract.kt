package com.dailyplazaa.pos.feature.billing

import com.dailyplazaa.pos.core.domain.model.AppRoute
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.SplitPaymentDraft
import com.dailyplazaa.pos.core.domain.ports.BarcodeProductSuggestion
import com.dailyplazaa.pos.core.domain.rules.PricingRules

data class CustomerCreditStats(
    val totalUdhaar: Int = 0,
    val isOverdue: Boolean = false,
    val maxReminders: Int = 0,
) {
    val isCreditBlocked: Boolean
        get() = totalUdhaar > 0 && maxReminders >= Bill.MAX_REMINDERS
}

data class BillingUiState(
    val searchQuery: String = "",
    val catalog: List<CatalogItem> = emptyList(),
    val filteredCatalog: List<CatalogItem> = emptyList(),
    val customers: List<Customer> = emptyList(),
    val customerStats: Map<String, CustomerCreditStats> = emptyMap(),
    val blockedCustomerIds: Set<String> = emptySet(),
    val cart: List<CartItem> = emptyList(),
    val discount: Int = 0,
    val selectedCustomer: Customer? = null,
    val showScannerSheet: Boolean = false,
    val unmatchedBarcode: String? = null,
    val suggestedBarcodeName: String? = null,
    val suggestedBarcodeProduct: BarcodeProductSuggestion? = null,
    val showDiscountSheet: Boolean = false,
    val showCustomerSheet: Boolean = false,
    val customerPickerForCredit: Boolean = false,
    val creditPickerFromPayNow: Boolean = false,
    val showSplitSheet: Boolean = false,
    val pendingConfirmPaymentMode: PaymentMode? = null,
    val renameLineTarget: CartItem? = null,
    val splitDraft: SplitPaymentDraft = SplitPaymentDraft(),
    val parsedPreviewItems: List<CartItem> = emptyList(),
    val editingCartLineId: String? = null,
    val isSavingQuickAdd: Boolean = false,
) {
    val subtotal: Int get() = PricingRules.cartSubtotal(cart)
    val netTotal: Int get() = PricingRules.netTotal(subtotal, discount)
    val totalPieces: Int get() = PricingRules.totalPieces(cart)
    val totalSavings: Int get() = PricingRules.totalSavings(cart, discount)
}

sealed interface BillingIntent {
    data class UpdateSearch(val query: String) : BillingIntent
    data object AddAmountFromSearch : BillingIntent
    data class AddCatalogItem(val item: CatalogItem) : BillingIntent
    data class UpdateCartQty(val lineId: String, val delta: Int) : BillingIntent
    data class RemoveCartItem(val lineId: String) : BillingIntent
    data class RequestRename(val item: CartItem?) : BillingIntent
    data class ConfirmRename(val lineId: String, val newName: String) : BillingIntent
    data class OpenScanner(val open: Boolean) : BillingIntent
    data class HandleBarcodeScanned(val barcode: String) : BillingIntent
    data class QuickAddBarcodeItem(
        val barcode: String,
        val name: String,
        val rate: Int,
        val qty: Int = 1,
        val brand: String? = null,
        val variant: String? = null,
        val mrp: Int? = null,
        val buyRate: Int? = null,
        val category: String? = null,
        val iconKey: String = "box",
        val imageUrl: String? = null,
        val imageSource: String? = null,
        val capturedJpegBytes: ByteArray? = null,
    ) : BillingIntent
    data object DismissUnmatchedBarcode : BillingIntent
    data class OpenDiscount(val open: Boolean) : BillingIntent
    data class ApplyDiscount(val amount: Int) : BillingIntent
    data class OpenCustomerPicker(val open: Boolean, val forCredit: Boolean = false) : BillingIntent
    data class SelectCustomer(val customer: Customer?) : BillingIntent
    data class AddAndSelectCustomer(
        val name: String,
        val phone: String,
        val role: String,
        val ageGroup: String,
    ) : BillingIntent
    data class UpdateCustomer(val customer: Customer) : BillingIntent
    data class OpenSplitSheet(val open: Boolean) : BillingIntent
    data class PayNow(val mode: PaymentMode) : BillingIntent
    data class SaveSplitBill(val draft: SplitPaymentDraft) : BillingIntent
    data class ExecuteVoiceCommand(val command: String, val activeRoute: AppRoute) : BillingIntent
    data class AddConfirmedVoiceItems(val items: List<CartItem>) : BillingIntent
    data object ParseSearchTextToPreview : BillingIntent
    data class UpdateParsedPreview(val items: List<CartItem>) : BillingIntent
    data object ConfirmParsedPreview : BillingIntent
    data object DismissParsedPreview : BillingIntent
    data class OpenEditCartItemSheet(val item: CartItem) : BillingIntent
    data class ConfirmPayment(val mode: PaymentMode) : BillingIntent
    data object DismissConfirmPayment : BillingIntent
    data object UndoLastBillToDraft : BillingIntent
}

sealed interface BillingEffect {
    data class ShowBillSavedSnackbar(val billNo: Int, val total: Int, val billId: String = "", val canUndo: Boolean = false) : BillingEffect
    data object ShowBillUndoneToast : BillingEffect
    data class ShowScannedToast(val itemName: String, val rate: Int) : BillingEffect
    data class ShowBarcodeNotFound(val barcode: String) : BillingEffect
    data class ShowMessageToast(val message: String) : BillingEffect
    data class ShowCustomerBlocked(val customerName: String) : BillingEffect
    data class ShowCustomerPhoneRequiredForCredit(val customerName: String) : BillingEffect
    data object RequestNotificationPermissionForCredit : BillingEffect
    data object RequestCameraPermissionForScanner : BillingEffect
}

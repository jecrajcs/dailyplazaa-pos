package com.dailyplazaa.pos.core.domain.model

enum class PaymentMode {
    CASH,
    UPI,
    CREDIT,
    SPLIT,
}

enum class PaymentDirection {
    PAYMENT,
    REFUND,
}

enum class BillStatus {
    ACTIVE,
    CANCELLED,
}

enum class RefundMode {
    CASH,
    UPI,
    UDHAAR_ADJUST,
}

enum class ReminderChannel {
    CALL,
    WHATSAPP,
    SMS,
}

enum class AppRoute {
    BILLING,
    BILL_BOOK,
    CUSTOMERS,
    SETTINGS,
    SHOP_PROFILE,
}

/**
 * Reusable structured address value object shared across parties
 * (Shop, Customer, Supplier, etc.) so addresses are never stored as raw blobs.
 */
data class PartyAddress(
    val line1: String = "",
    val line2: String = "",
    val landmark: String = "",
    val city: String = "",
    val state: String = "",
    val pincode: String = "",
) {
    val isEmpty: Boolean
        get() = line1.isBlank() && line2.isBlank() && landmark.isBlank() &&
            city.isBlank() && state.isBlank() && pincode.isBlank()

    /** Compact header/banner summary with dot-separated pincode: "Line 1, City, State • 474001". */
    fun formatCompact(): String {
        val locality = listOf(line1.ifBlank { line2 }, city, state)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
        val pin = pincode.trim()
        return when {
            locality.isNotBlank() && pin.isNotBlank() -> "$locality • $pin"
            locality.isNotBlank() -> locality
            pin.isNotBlank() -> pin
            else -> ""
        }
    }

    /** Full single-line address with dot-separated pincode. */
    fun formatSingleLine(): String {
        val streetParts = listOf(line1, line2, landmark, city, state)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
        val pin = pincode.trim()
        return when {
            streetParts.isNotBlank() && pin.isNotBlank() -> "$streetParts • $pin"
            streetParts.isNotBlank() -> streetParts
            pin.isNotBlank() -> pin
            else -> ""
        }
    }

    /** Two-line address for receipts and party detail cards. */
    fun formatMultiLine(): String {
        val streetLine = listOf(line1, line2, landmark)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString(", ")
        val cityState = listOf(city, state)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .joinToString(", ")
        val pin = pincode.trim()
        val regionPin = when {
            cityState.isNotBlank() && pin.isNotBlank() -> "$cityState • $pin"
            cityState.isNotBlank() -> cityState
            pin.isNotBlank() -> pin
            else -> ""
        }
        return listOf(streetLine, regionPin).filter { it.isNotBlank() }.joinToString("\n")
    }

    companion object {
        fun splitCityState(cityState: String): Pair<String, String> {
            val parts = cityState.split(",").map { it.trim() }.filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> parts.first() to parts.drop(1).joinToString(", ")
                parts.size == 1 -> parts.first() to ""
                else -> "" to ""
            }
        }
    }
}

data class Shop(
    val shopId: String = DEFAULT_SHOP_ID,
    val nameHi: String = "",
    val nameEn: String = "",
    val address: PartyAddress = PartyAddress(),
    val phone: String = "",
    val photoPath: String? = null,
    val isRegistered: Boolean = false,
    val pendingEditApproval: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null,
) {
    val displayName: String
        get() = nameEn.ifBlank { nameHi }

    val displayArea: String
        get() = address.formatCompact()

    val displayFullAddress: String
        get() = address.formatSingleLine()

    companion object {
        const val DEFAULT_SHOP_ID = "default_shop"
    }
}

data class CatalogItem(
    val itemId: String,
    val shopId: String = Shop.DEFAULT_SHOP_ID,
    val name: String,
    val variant: String? = null,
    val barcode: String? = null,
    val mrp: Int? = null,
    val rate: Int,
    val buyRate: Int? = null,
    val brand: String? = null,
    val category: String? = null,
    val iconKey: String = "box",
    val imageUrl: String? = null,
    val localImagePath: String? = null,
    val imageSource: String? = null,
) {
    val hasSavings: Boolean
        get() = mrp != null && mrp > rate
}

data class Customer(
    val customerId: String,
    val shopId: String = Shop.DEFAULT_SHOP_ID,
    val name: String,
    val phone: String,
    val role: String = "Regular",
    val ageGroup: String = "Adult",
    val address: PartyAddress = PartyAddress(),
    val createdAt: Long = 0L,
    val lastVisitAt: Long? = null,
    val isVerified: Boolean = false,
    val verifiedAt: Long? = null,
)

data class CartItem(
    val lineId: String,
    val itemId: String? = null,
    val name: String,
    val variant: String? = null,
    val mrp: Int? = null,
    val rate: Int,
    val qty: Int = 1,
    val brand: String? = null,
    val category: String? = null,
    val iconKey: String = "box",
    val imageUrl: String? = null,
    val localImagePath: String? = null,
) {
    init {
        require(qty >= 1) { "Piece-based retail requires integer quantity >= 1" }
        require(rate >= 0) { "Rate cannot be negative" }
    }

    val isUncatalogued: Boolean
        get() = itemId == null

    val lineSubtotal: Int
        get() = rate * qty

    val lineMrpTotal: Int
        get() = (mrp ?: rate) * qty

    val lineSavings: Int
        get() = if (mrp != null && mrp > rate) (mrp - rate) * qty else 0
}

data class BillItem(
    val billItemId: String,
    val billId: String,
    val itemId: String? = null,
    val itemName: String,
    val mrp: Int? = null,
    val rate: Int,
    val qty: Int,
    val returnedQty: Int = 0,
    val iconKey: String? = null,
    val localImagePath: String? = null,
    val imageUrl: String? = null,
) {
    val lineTotal: Int
        get() = rate * qty

    val netQty: Int
        get() = (qty - returnedQty).coerceAtLeast(0)
}

data class Bill(
    val billId: String,
    val billNo: Int,
    val customerId: String? = null,
    val customerName: String? = null,
    val customerPhone: String? = null,
    val mode: PaymentMode,
    val subtotal: Int,
    val discount: Int,
    val total: Int,
    val cashAmt: Int,
    val upiAmt: Int,
    val udhaarAmt: Int,
    val returnedTotal: Int = 0,
    val dueDateEpoch: Long? = null,
    val status: BillStatus = BillStatus.ACTIVE,
    val createdAt: Long,
    val items: List<BillItem> = emptyList(),
    val reminderCount: Int = 0,
) {
    val netTotal: Int
        get() = (total - returnedTotal).coerceAtLeast(0)

    fun isOverdue(nowEpoch: Long): Boolean =
        status == BillStatus.ACTIVE && udhaarAmt > 0 && dueDateEpoch != null && dueDateEpoch < nowEpoch

    val isReminderBlocked: Boolean
        get() = reminderCount >= MAX_REMINDERS

    companion object {
        const val MAX_REMINDERS = 10
    }
}

data class PaymentTransaction(
    val paymentId: String,
    val billId: String,
    val customerId: String? = null,
    val mode: String, // CASH, UPI, UDHAAR_ADJUST
    val direction: PaymentDirection,
    val amount: Int,
    val createdAt: Long,
)

data class ReminderLog(
    val reminderId: String,
    val billId: String,
    val customerId: String? = null,
    val channel: ReminderChannel,
    val sentAt: Long,
)

data class BillReturn(
    val returnId: String,
    val billId: String,
    val refundMode: RefundMode,
    val refundAmt: Int,
    val itemsJson: String,
    val createdAt: Long,
)

data class FinancialSummary(
    val cashInHand: Int = 0,
    val upiReceived: Int = 0,
    val totalOrders: Int = 0,
    val totalOrderValue: Int = 0,
    val pendingOrders: Int = 0,
    val pendingValue: Int = 0,
    val overdueOrders: Int = 0,
    val overdueValue: Int = 0,
)

data class TableRowCounts(
    val shops: Int = 0,
    val catalogItems: Int = 0,
    val customers: Int = 0,
    val bills: Int = 0,
    val billItems: Int = 0,
    val paymentTransactions: Int = 0,
    val reminderLogs: Int = 0,
    val billReturns: Int = 0,
    val appSettings: Int = 0,
)

data class AppSettingsState(
    val minUnblockPct: Int = 30,
    val includeSmsLink: Boolean = true,
    val crashDiagnosticsEnabled: Boolean = true,
    val languageCode: String = "en",
)

data class ProfitSummary(
    val mode: ProfitMode,
    val monthSales: Int,
    val allTimeSales: Int,
    val monthCost: Int,
    val totalCost: Int,
    val monthProfit: Int,
    val totalProfit: Int,
    val marginPct: Int,
    val pricedItemCount: Int,
    val totalCatalogCount: Int,
)

enum class ProfitMode {
    EXACT,
    PARTIAL,
    APPROX,
}

data class TopSellingItem(
    val name: String,
    val qty: Int,
    val revenue: Int,
)

data class ProRataDiscountLine(
    val lineId: String,
    val itemName: String,
    val originalTotal: Int,
    val discountShare: Int,
    val finalTotal: Int,
)

data class UncataloguedSoldItem(
    val itemName: String,
    val rate: Int,
    val soldCount: Int,
)

data class SplitPaymentDraft(
    val paidNowMode: PaymentMode = PaymentMode.CASH,
    val paidNowAmount: Int = 0,
    val remainingMode: PaymentMode = PaymentMode.CREDIT,
    val dueDays: Int = 7,
)

package com.dailyplazaa.pos.core.domain.usecase

import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillItem
import com.dailyplazaa.pos.core.domain.model.BillReturn
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.FinancialSummary
import com.dailyplazaa.pos.core.domain.model.PaymentDirection
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.PaymentTransaction
import com.dailyplazaa.pos.core.domain.model.RefundMode
import com.dailyplazaa.pos.core.domain.model.SplitPaymentDraft
import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.PerformanceMonitorPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import com.dailyplazaa.pos.core.domain.rules.PricingRules
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class AddToCartUseCase {
    /**
     * Adds an item with integer qty >= 1 and keeps the newest/updated line pinned at index 0.
     */
    operator fun invoke(
        currentCart: List<CartItem>,
        item: CartItem,
    ): List<CartItem> {
        require(item.qty >= 1) { "Quantity must be integer >= 1" }
        val existingIndex = currentCart.indexOfFirst {
            if (item.itemId != null) {
                it.itemId == item.itemId &&
                    it.rate == item.rate &&
                    (it.variant ?: "").equals(item.variant ?: "", ignoreCase = true)
            } else {
                false
            }
        }
        return if (existingIndex >= 0) {
            val existing = currentCart[existingIndex]
            val updated = existing.copy(qty = existing.qty + item.qty)
            listOf(updated) + currentCart.filterIndexed { i, _ -> i != existingIndex }
        } else {
            listOf(item) + currentCart
        }
    }

    fun updateQty(currentCart: List<CartItem>, lineId: String, delta: Int): List<CartItem> {
        return currentCart.mapNotNull { item ->
            if (item.lineId != lineId) {
                item
            } else {
                val nextQty = item.qty + delta
                if (nextQty < 1) null else item.copy(qty = nextQty)
            }
        }
    }
}

class ApplyDiscountUseCase {
    operator fun invoke(subtotal: Int, requestedDiscount: Int): Int =
        requestedDiscount.coerceIn(0, subtotal.coerceAtLeast(0))

    fun fromFinalTotal(subtotal: Int, finalTotal: Int): Int =
        (subtotal - finalTotal.coerceIn(0, subtotal.coerceAtLeast(0))).coerceAtLeast(0)
}

class SaveBillUseCase(
    private val repository: PosRepositoryPort,
    private val analytics: AnalyticsPort,
    private val perf: PerformanceMonitorPort,
) {
    suspend operator fun invoke(
        cart: List<CartItem>,
        discount: Int,
        mode: PaymentMode,
        customer: Customer?,
        splitDraft: SplitPaymentDraft? = null,
        dueDays: Int = 7,
        nowEpoch: Long = System.currentTimeMillis(),
    ): Bill {
        require(cart.isNotEmpty()) { "Cannot save an empty bill" }
        val subtotal = PricingRules.cartSubtotal(cart)
        val clampedDiscount = discount.coerceIn(0, subtotal)
        val total = PricingRules.netTotal(subtotal, clampedDiscount)

        val billId = UUID.randomUUID().toString()
        val billItems = cart.map { line ->
            BillItem(
                billItemId = UUID.randomUUID().toString(),
                billId = billId,
                itemId = line.itemId,
                itemName = line.name,
                mrp = line.mrp,
                rate = line.rate,
                qty = line.qty,
                iconKey = line.iconKey,
                localImagePath = line.localImagePath,
                imageUrl = line.imageUrl,
            )
        }

        val cashAmt: Int
        val upiAmt: Int
        val udhaarAmt: Int
        val payments = mutableListOf<PaymentTransaction>()

        when (mode) {
            PaymentMode.CASH -> {
                cashAmt = total
                upiAmt = 0
                udhaarAmt = 0
                if (total > 0) {
                    payments += PaymentTransaction(
                        paymentId = UUID.randomUUID().toString(),
                        billId = billId,
                        customerId = customer?.customerId,
                        mode = "CASH",
                        direction = PaymentDirection.PAYMENT,
                        amount = total,
                        createdAt = nowEpoch,
                    )
                }
            }
            PaymentMode.UPI -> {
                cashAmt = 0
                upiAmt = total
                udhaarAmt = 0
                if (total > 0) {
                    payments += PaymentTransaction(
                        paymentId = UUID.randomUUID().toString(),
                        billId = billId,
                        customerId = customer?.customerId,
                        mode = "UPI",
                        direction = PaymentDirection.PAYMENT,
                        amount = total,
                        createdAt = nowEpoch,
                    )
                }
            }
            PaymentMode.CREDIT -> {
                requireNotNull(customer) { "Customer is required for Credit bill" }
                cashAmt = 0
                upiAmt = 0
                udhaarAmt = total
            }
            PaymentMode.SPLIT -> {
                val draft = splitDraft ?: SplitPaymentDraft()
                val paidNow = draft.paidNowAmount.coerceIn(0, total)
                val remaining = (total - paidNow).coerceAtLeast(0)
                if (draft.remainingMode == PaymentMode.CREDIT && remaining > 0) {
                    requireNotNull(customer) { "Customer is required for remaining Credit amount" }
                }
                val c1 = if (draft.paidNowMode == PaymentMode.CASH) paidNow else 0
                val u1 = if (draft.paidNowMode == PaymentMode.UPI) paidNow else 0
                val u2 = if (draft.remainingMode == PaymentMode.UPI) remaining else 0
                val ud = if (draft.remainingMode == PaymentMode.CREDIT) remaining else 0

                cashAmt = c1
                upiAmt = u1 + u2
                udhaarAmt = ud

                if (paidNow > 0) {
                    payments += PaymentTransaction(
                        paymentId = UUID.randomUUID().toString(),
                        billId = billId,
                        customerId = customer?.customerId,
                        mode = if (draft.paidNowMode == PaymentMode.UPI) "UPI" else "CASH",
                        direction = PaymentDirection.PAYMENT,
                        amount = paidNow,
                        createdAt = nowEpoch,
                    )
                }
                if (u2 > 0) {
                    payments += PaymentTransaction(
                        paymentId = UUID.randomUUID().toString(),
                        billId = billId,
                        customerId = customer?.customerId,
                        mode = "UPI",
                        direction = PaymentDirection.PAYMENT,
                        amount = u2,
                        createdAt = nowEpoch,
                    )
                }
            }
        }

        val resolvedDueDays = splitDraft?.dueDays ?: dueDays
        val dueDateEpoch = if (udhaarAmt > 0) {
            nowEpoch + resolvedDueDays * 24L * 60L * 60L * 1000L
        } else {
            null
        }

        val bill = Bill(
            billId = billId,
            billNo = 0, // assigned atomically in Room repository
            customerId = customer?.customerId,
            customerName = customer?.name,
            customerPhone = customer?.phone,
            mode = mode,
            subtotal = subtotal,
            discount = clampedDiscount,
            total = total,
            cashAmt = cashAmt,
            upiAmt = upiAmt,
            udhaarAmt = udhaarAmt,
            dueDateEpoch = dueDateEpoch,
            createdAt = nowEpoch,
            items = billItems,
        )

        val saved = perf.trace("save_bill") {
            repository.saveBillTransaction(bill, billItems, payments)
        }
        analytics.logBillSaved(mode.name)
        return saved
    }
}

class SettleDueUseCase(
    private val repository: PosRepositoryPort,
    private val analytics: AnalyticsPort,
) {
    suspend operator fun invoke(
        bill: Bill,
        paymentMode: PaymentMode,
        paidAmount: Int,
        minUnblockPct: Int,
        nowEpoch: Long = System.currentTimeMillis(),
    ): Bill {
        require(paymentMode == PaymentMode.CASH || paymentMode == PaymentMode.UPI) {
            "Due settlement accepts CASH or UPI only"
        }
        val clamped = paidAmount.coerceIn(1, bill.udhaarAmt)
        val shouldUnblock = PricingRules.canUnblockCustomer(clamped, bill.udhaarAmt, minUnblockPct)
        val updated = repository.settleDueTransaction(
            billId = bill.billId,
            customerId = bill.customerId,
            mode = paymentMode.name,
            amount = clamped,
            nowEpoch = nowEpoch,
            unblockCustomerReminders = shouldUnblock,
        )
        analytics.logDueSettled(isPartial = clamped < bill.udhaarAmt)
        return updated
    }
}

class VoidBillUseCase(
    private val repository: PosRepositoryPort,
    private val analytics: AnalyticsPort,
) {
    suspend operator fun invoke(billId: String): Bill {
        val voided = repository.voidBill(billId)
        analytics.logBillVoided()
        return voided
    }
}

class RecordReturnUseCase(
    private val repository: PosRepositoryPort,
) {
    suspend operator fun invoke(
        bill: Bill,
        returnedQtyByLine: Map<String, Int>,
        refundMode: RefundMode,
        nowEpoch: Long = System.currentTimeMillis(),
    ): Bill {
        val validMap = returnedQtyByLine.filterValues { it > 0 }
        require(validMap.isNotEmpty()) { "Select at least 1 item to return" }
        val refundAmt = bill.items.sumOf { line ->
            val rQty = (validMap[line.billItemId] ?: 0).coerceIn(0, line.netQty)
            rQty * line.rate
        }.coerceAtMost(bill.netTotal)
        val json = validMap.entries.joinToString(prefix = "{", postfix = "}") { (k, v) ->
            "\"$k\":$v"
        }
        return repository.recordReturnTransaction(
            billReturn = BillReturn(
                returnId = UUID.randomUUID().toString(),
                billId = bill.billId,
                refundMode = refundMode,
                refundAmt = refundAmt,
                itemsJson = json,
                createdAt = nowEpoch,
            ),
            returnedQtyByLine = validMap,
            nowEpoch = nowEpoch,
        )
    }
}

class ObserveFinancialSummaryUseCase(
    private val repository: PosRepositoryPort,
) {
    operator fun invoke(nowEpoch: Long): Flow<FinancialSummary> =
        repository.observeFinancialSummary(nowEpoch)
}

class WipeAllDataUseCase(
    private val repository: PosRepositoryPort,
) {
    suspend operator fun invoke() {
        repository.wipeAllData()
    }
}

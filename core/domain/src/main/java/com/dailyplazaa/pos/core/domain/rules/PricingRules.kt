package com.dailyplazaa.pos.core.domain.rules

import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.ProRataDiscountLine
import com.dailyplazaa.pos.core.domain.model.ProfitMode
import com.dailyplazaa.pos.core.domain.model.ProfitSummary
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Pure Kotlin pricing rules for piece-based retail.
 * Integer rupee amounts and integer quantities >= 1 only.
 */
object PricingRules {
    const val DEFAULT_APPROX_MARGIN_PCT = 18

    fun cartSubtotal(items: List<CartItem>): Int = items.sumOf { it.lineSubtotal }

    fun cartMrpSavings(items: List<CartItem>): Int = items.sumOf { it.lineSavings }

    fun totalPieces(items: List<CartItem>): Int = items.sumOf { it.qty }

    fun netTotal(subtotal: Int, discount: Int): Int {
        val clampedDiscount = discount.coerceIn(0, subtotal.coerceAtLeast(0))
        return (subtotal - clampedDiscount).coerceAtLeast(0)
    }

    fun totalSavings(items: List<CartItem>, billDiscount: Int): Int =
        cartMrpSavings(items) + billDiscount.coerceAtLeast(0)

    fun roundOffDiscount(subtotal: Int, roundStep: Int = 10): Int {
        if (subtotal <= 0 || roundStep <= 0) return 0
        val remainder = subtotal % roundStep
        return if (remainder == 0) 0 else remainder
    }

    /**
     * Distributes bill-level discount proportionally across cart lines so the sum of
     * line discounts equals the exact clamped bill discount (largest-remainder adjustment on last line).
     */
    fun computeProRataDiscount(items: List<CartItem>, discount: Int): List<ProRataDiscountLine> {
        val subtotal = cartSubtotal(items)
        if (items.isEmpty() || subtotal <= 0) {
            return items.map {
                ProRataDiscountLine(it.lineId, it.name, it.lineSubtotal, 0, it.lineSubtotal)
            }
        }
        val clamped = discount.coerceIn(0, subtotal)
        var allocated = 0
        return items.mapIndexed { index, item ->
            val share = if (index == items.lastIndex) {
                (clamped - allocated).coerceIn(0, item.lineSubtotal)
            } else {
                ((item.lineSubtotal.toLong() * clamped) / subtotal).toInt().coerceIn(0, item.lineSubtotal)
            }
            allocated += share
            ProRataDiscountLine(
                lineId = item.lineId,
                itemName = item.name,
                originalTotal = item.lineSubtotal,
                discountShare = share,
                finalTotal = (item.lineSubtotal - share).coerceAtLeast(0),
            )
        }
    }

    /**
     * Minimum settlement required to unblock a customer with >= 10 overdue reminders:
     * paidAmt >= ceil(due * minUnblockPct / 100)
     */
    fun minUnblockAmount(pendingDue: Int, minUnblockPct: Int): Int {
        if (pendingDue <= 0) return 0
        val pct = minUnblockPct.coerceIn(1, 100)
        return ceil(pendingDue.toDouble() * pct / 100.0).toInt().coerceAtLeast(1)
    }

    fun canUnblockCustomer(paidAmt: Int, pendingDue: Int, minUnblockPct: Int): Boolean =
        paidAmt >= minUnblockAmount(pendingDue, minUnblockPct)

    fun calculateMarginPct(sellRate: Int, buyRate: Int): Int {
        if (sellRate <= 0) return 0
        return (((sellRate - buyRate).toDouble() / sellRate) * 100.0).roundToInt().coerceIn(0, 100)
    }

    /**
     * Computes exact / partial exact / approximate profit summary from bills and catalog purchase rates.
     */
    fun computeProfitSummary(
        bills: List<Bill>,
        catalog: List<CatalogItem>,
        monthStartEpoch: Long,
    ): ProfitSummary {
        val activeBills = bills.filter { it.status == BillStatus.ACTIVE }
        val catalogById = catalog.associateBy { it.itemId }
        val catalogByName = catalog.associateBy { it.name.trim().lowercase() }
        val pricedCount = catalog.count { it.buyRate != null && it.buyRate in 1..it.rate }
        val mode = when {
            catalog.isNotEmpty() && pricedCount == catalog.size -> ProfitMode.EXACT
            pricedCount > 0 -> ProfitMode.PARTIAL
            else -> ProfitMode.APPROX
        }

        var monthSales = 0
        var allTimeSales = 0
        var monthCost = 0
        var totalCost = 0

        for (bill in activeBills) {
            val isThisMonth = bill.createdAt >= monthStartEpoch
            val billNet = bill.netTotal
            allTimeSales += billNet
            if (isThisMonth) monthSales += billNet

            var billCost = 0
            if (bill.items.isNotEmpty()) {
                for (line in bill.items) {
                    val qty = line.netQty
                    val unitCost = line.itemId?.let { catalogById[it]?.buyRate }
                        ?: catalogByName[line.itemName.trim().lowercase()]?.buyRate
                        ?: ((line.rate * (100 - DEFAULT_APPROX_MARGIN_PCT)) / 100)
                    billCost += unitCost * qty
                }
            } else {
                billCost = (billNet * (100 - DEFAULT_APPROX_MARGIN_PCT)) / 100
            }

            totalCost += billCost
            if (isThisMonth) monthCost += billCost
        }

        val totalProfit = (allTimeSales - totalCost).coerceAtLeast(0)
        val monthProfit = (monthSales - monthCost).coerceAtLeast(0)
        val marginPct = if (allTimeSales > 0) {
            ((totalProfit.toDouble() / allTimeSales) * 100.0).roundToInt()
        } else {
            0
        }

        return ProfitSummary(
            mode = mode,
            monthSales = monthSales,
            allTimeSales = allTimeSales,
            monthCost = monthCost,
            totalCost = totalCost,
            monthProfit = monthProfit,
            totalProfit = totalProfit,
            marginPct = marginPct,
            pricedItemCount = pricedCount,
            totalCatalogCount = catalog.size,
        )
    }
}

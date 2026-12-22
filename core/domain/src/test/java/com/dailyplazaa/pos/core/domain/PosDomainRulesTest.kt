package com.dailyplazaa.pos.core.domain

import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillItem
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.PartyAddress
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.ProfitMode
import com.dailyplazaa.pos.core.domain.rules.PricingRules
import com.dailyplazaa.pos.core.domain.rules.ValidationRules
import com.dailyplazaa.pos.core.domain.usecase.AddToCartUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PosDomainRulesTest {

    @Test(expected = IllegalArgumentException::class)
    fun cartItemRejectsZeroQuantity() {
        CartItem(lineId = "l1", name = "LED Bulb", rate = 80, qty = 0)
    }

    @Test
    fun addToCartKeepsNewestAtIndexZeroAndIncrementsExistingCatalogItem() {
        val useCase = AddToCartUseCase()
        val bulb = CartItem(lineId = "l1", itemId = "i1", name = "LED Bulb 9W", mrp = 110, rate = 80, qty = 1)
        val tape = CartItem(lineId = "l2", itemId = "i2", name = "PVC Tape", mrp = 20, rate = 15, qty = 2)

        val step1 = useCase(emptyList(), bulb)
        val step2 = useCase(step1, tape)
        assertEquals("i2", step2.first().itemId)

        val step3 = useCase(step2, bulb.copy(lineId = "l3", qty = 1))
        assertEquals("i1", step3.first().itemId)
        assertEquals(2, step3.first().qty)
        assertEquals(2, step3.size)
    }

    @Test
    fun proRataDiscountSumsExactlyToBillDiscount() {
        val items = listOf(
            CartItem(lineId = "a", itemId = "i1", name = "Switch", rate = 35, qty = 3), // 105
            CartItem(lineId = "b", itemId = "i2", name = "Wire Coil", rate = 195, qty = 1), // 195
            CartItem(lineId = "c", itemId = "i3", name = "Bulb", rate = 80, qty = 1), // 80
        ) // subtotal = 380
        val lines = PricingRules.computeProRataDiscount(items, discount = 37)
        assertEquals(37, lines.sumOf { it.discountShare })
        assertEquals(343, lines.sumOf { it.finalTotal })
    }

    @Test
    fun partialUnblockThresholdUsesCeilRule() {
        // 30% of 1001 = 300.3 -> ceil = 301
        assertEquals(301, PricingRules.minUnblockAmount(pendingDue = 1001, minUnblockPct = 30))
        assertFalse(PricingRules.canUnblockCustomer(paidAmt = 300, pendingDue = 1001, minUnblockPct = 30))
        assertTrue(PricingRules.canUnblockCustomer(paidAmt = 301, pendingDue = 1001, minUnblockPct = 30))
    }

    @Test
    fun computeProfitSummaryHandlesPartialPurchaseRatesAndIgnoresCancelled() {
        val catalog = listOf(
            CatalogItem(itemId = "i1", name = "LED Bulb 9W", rate = 100, buyRate = 60),
            CatalogItem(itemId = "i2", name = "Switch", rate = 100, buyRate = null),
        )
        val bills = listOf(
            Bill(
                billId = "b1",
                billNo = 1,
                mode = PaymentMode.CASH,
                subtotal = 200,
                discount = 0,
                total = 200,
                cashAmt = 200,
                upiAmt = 0,
                udhaarAmt = 0,
                status = BillStatus.ACTIVE,
                createdAt = 1000L,
                items = listOf(
                    BillItem("bi1", "b1", "i1", "LED Bulb 9W", 120, 100, 1), // cost 60
                    BillItem("bi2", "b1", "i2", "Switch", 100, 100, 1), // approx 82
                ),
            ),
            Bill(
                billId = "b2",
                billNo = 2,
                mode = PaymentMode.CASH,
                subtotal = 500,
                discount = 0,
                total = 500,
                cashAmt = 500,
                upiAmt = 0,
                udhaarAmt = 0,
                status = BillStatus.CANCELLED,
                createdAt = 1000L,
            ),
        )

        val summary = PricingRules.computeProfitSummary(bills, catalog, monthStartEpoch = 500L)
        assertEquals(ProfitMode.PARTIAL, summary.mode)
        assertEquals(200, summary.allTimeSales)
        assertEquals(142, summary.totalCost)
        assertEquals(58, summary.totalProfit)
        assertEquals(1, summary.pricedItemCount)
        assertEquals(2, summary.totalCatalogCount)
    }

    @Test
    fun validationRulesRejectFractionalUomsAndValidateMobile() {
        assertTrue(ValidationRules.containsBlockedUom("Sugar 1 kg"))
        assertTrue(ValidationRules.containsBlockedUom("Oil 500 ml"))
        assertFalse(ValidationRules.containsBlockedUom("LED Bulb 9W"))
        assertTrue(ValidationRules.isValidIndianMobile("9876543210"))
        assertFalse(ValidationRules.isValidIndianMobile("12345"))
        assertNull(ValidationRules.isValidIntegerPrice("12.5"))
        assertEquals(150, ValidationRules.isValidIntegerPrice("₹150"))
        assertEquals("Modular • 1M", ValidationRules.formatVariantSpec("Modular - 1M"))
        assertEquals("B22 • White", ValidationRules.formatVariantSpec("B22, White"))
        assertEquals("C16 • Havells", ValidationRules.formatVariantSpec("C16 / Havells"))
        assertNull(ValidationRules.formatVariantSpec("   "))
    }

    @Test
    fun partyAddressFormatsStructuredFieldsWithDotSeparatedPincode() {
        val addr = PartyAddress(
            line1 = "Shop 12, Main Market",
            line2 = "Morar",
            city = "Gwalior",
            state = "MP",
            pincode = "474006",
        )
        assertEquals("Shop 12, Main Market, Gwalior, MP • 474006", addr.formatCompact())
        assertEquals("Shop 12, Main Market, Morar, Gwalior, MP • 474006", addr.formatSingleLine())
        assertEquals("Shop 12, Main Market, Morar\nGwalior, MP • 474006", addr.formatMultiLine())
        assertEquals("Gwalior" to "MP", PartyAddress.splitCityState("Gwalior, MP"))
    }
}

package com.dailyplazaa.pos.core.domain

import com.dailyplazaa.pos.core.domain.model.AppSettingsState
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillItem
import com.dailyplazaa.pos.core.domain.model.BillReturn
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.FinancialSummary
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.PaymentTransaction
import com.dailyplazaa.pos.core.domain.model.RefundMode
import com.dailyplazaa.pos.core.domain.model.ReminderChannel
import com.dailyplazaa.pos.core.domain.model.Shop
import com.dailyplazaa.pos.core.domain.model.SplitPaymentDraft
import com.dailyplazaa.pos.core.domain.model.TableRowCounts
import com.dailyplazaa.pos.core.domain.model.TopSellingItem
import com.dailyplazaa.pos.core.domain.model.UncataloguedSoldItem
import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.CrashReporterPort
import com.dailyplazaa.pos.core.domain.ports.PerformanceMonitorPort
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import com.dailyplazaa.pos.core.domain.usecase.RecordReturnUseCase
import com.dailyplazaa.pos.core.domain.usecase.SaveBillUseCase
import com.dailyplazaa.pos.core.domain.usecase.SettleDueUseCase
import com.dailyplazaa.pos.core.domain.usecase.VoidBillUseCase
import com.dailyplazaa.pos.core.domain.usecase.WipeAllDataUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PosUseCasesTest {

    private class FakeAnalytics : AnalyticsPort {
        val events = mutableListOf<Pair<String, Map<String, String>>>()
        override fun logBillSaved(mode: String) { events += "bill_saved" to mapOf("mode" to mode) }
        override fun logDueSettled(isPartial: Boolean) { events += "due_settled" to mapOf("is_partial" to isPartial.toString()) }
        override fun logBillVoided() { events += "bill_voided" to emptyMap() }
        override fun logShopRegistered() { events += "shop_registered" to emptyMap() }
        override fun logBarcodeScanned(found: Boolean) { events += "barcode_scanned" to mapOf("found" to found.toString()) }
        override fun logBarcodeLookupResult(barcode: String, hit: Boolean, reason: String) { events += (if (hit) "barcode_lookup_hit" else "barcode_lookup_miss") to mapOf("barcode" to barcode, "reason" to reason) }
    }

    private class FakeCrashReporter : CrashReporterPort {
        var isCollectionEnabled = true
        val recorded = mutableListOf<Throwable>()
        val keys = mutableMapOf<String, String>()
        override fun setEnabled(enabled: Boolean) { this.isCollectionEnabled = enabled }
        override fun setCustomKey(key: String, value: String) { keys[key] = value }
        override fun recordNonFatal(throwable: Throwable, context: Map<String, String>) {
            if (isCollectionEnabled) recorded += throwable
        }
        override fun log(message: String) {}
    }

    private class FakePerf : PerformanceMonitorPort {
        val traces = mutableListOf<String>()
        override suspend fun <T> trace(name: String, block: suspend () -> T): T {
            traces += name
            return block()
        }
    }

    private class FakeRepository : PosRepositoryPort {
        val bills = mutableListOf<Bill>()
        var nextNo = 1001
        var lastUnblockFlag = false
        var wiped = false

        override fun observeShop(): Flow<Shop> = flowOf(Shop())
        override suspend fun saveShop(shop: Shop) {}
        override fun observeCatalog(): Flow<List<CatalogItem>> = flowOf(emptyList())
        override suspend fun findCatalogItemByBarcode(barcode: String): CatalogItem? = null
        override suspend fun upsertCatalogItem(item: CatalogItem) {}
        override suspend fun updatePurchaseRate(itemId: String, buyRate: Int) {}
        override fun observeCustomers(): Flow<List<Customer>> = flowOf(emptyList())
        override suspend fun upsertCustomer(customer: Customer) {}
        override suspend fun getCustomerOverdueReminderCount(customerId: String): Int = 0
        override fun observeBills(): Flow<List<Bill>> = flowOf(bills)
        override fun observeFinancialSummary(nowEpoch: Long): Flow<FinancialSummary> = flowOf(FinancialSummary())
        override fun observeTableRowCounts(): Flow<TableRowCounts> = flowOf(TableRowCounts())
        override fun observeTopSellingItems(limit: Int): Flow<List<TopSellingItem>> = flowOf(emptyList())
        override fun observeUncataloguedSoldItems(): Flow<List<UncataloguedSoldItem>> = flowOf(emptyList())

        override suspend fun saveBillTransaction(
            bill: Bill,
            items: List<BillItem>,
            payments: List<PaymentTransaction>,
        ): Bill {
            val saved = bill.copy(billNo = nextNo++, items = items)
            bills += saved
            return saved
        }

        override suspend fun settleDueTransaction(
            billId: String,
            customerId: String?,
            mode: String,
            amount: Int,
            nowEpoch: Long,
            unblockCustomerReminders: Boolean,
        ): Bill {
            lastUnblockFlag = unblockCustomerReminders
            val idx = bills.indexOfFirst { it.billId == billId }
            val updated = bills[idx].copy(
                cashAmt = if (mode == "CASH") bills[idx].cashAmt + amount else bills[idx].cashAmt,
                upiAmt = if (mode == "UPI") bills[idx].upiAmt + amount else bills[idx].upiAmt,
                udhaarAmt = (bills[idx].udhaarAmt - amount).coerceAtLeast(0),
            )
            bills[idx] = updated
            return updated
        }

        override suspend fun voidBill(billId: String): Bill {
            val idx = bills.indexOfFirst { it.billId == billId }
            val updated = bills[idx].copy(status = BillStatus.CANCELLED)
            bills[idx] = updated
            return updated
        }

        override suspend fun undoBillToDraft(billId: String): Boolean {
            val idx = bills.indexOfFirst { it.billId == billId }
            if (idx < 0 || bills[idx].returnedTotal > 0) return false
            bills.removeAt(idx)
            return true
        }

        override suspend fun recordReturnTransaction(
            billReturn: BillReturn,
            returnedQtyByLine: Map<String, Int>,
            nowEpoch: Long,
        ): Bill {
            val idx = bills.indexOfFirst { it.billId == billReturn.billId }
            val cur = bills[idx]
            val updated = cur.copy(
                returnedTotal = cur.returnedTotal + billReturn.refundAmt,
                udhaarAmt = if (billReturn.refundMode == RefundMode.UDHAAR_ADJUST) {
                    (cur.udhaarAmt - billReturn.refundAmt).coerceAtLeast(0)
                } else {
                    cur.udhaarAmt
                },
            )
            bills[idx] = updated
            return updated
        }

        override suspend fun logReminder(billId: String, customerId: String?, channel: ReminderChannel, nowEpoch: Long) {}
        override fun observeSettings(): Flow<AppSettingsState> = flowOf(AppSettingsState())
        override suspend fun setSetting(key: String, value: String) {}
        override suspend fun wipeAllData() {
            bills.clear()
            wiped = true
        }
        override suspend fun seedDemoDataIfEmpty() {}
        override suspend fun resetDemoDatabase() { bills.clear() }
    }

    @Test
    fun saveBillLogsOnlyNonPiiAndSplitComputesExactAmounts() = runTest {
        val repo = FakeRepository()
        val analytics = FakeAnalytics()
        val perf = FakePerf()
        val saveBill = SaveBillUseCase(repo, analytics, perf)

        val customer = Customer("c1", name = "Rajesh Verma", phone = "9826111222")
        val cart = listOf(CartItem("l1", itemId = "i1", name = "LED Bulb", rate = 100, qty = 5)) // 500

        val saved = saveBill(
            cart = cart,
            discount = 50, // total 450
            mode = PaymentMode.SPLIT,
            customer = customer,
            splitDraft = SplitPaymentDraft(
                paidNowMode = PaymentMode.CASH,
                paidNowAmount = 200,
                remainingMode = PaymentMode.CREDIT,
                dueDays = 7,
            ),
        )

        assertEquals(450, saved.total)
        assertEquals(200, saved.cashAmt)
        assertEquals(250, saved.udhaarAmt)
        assertEquals(listOf("save_bill"), perf.traces)

        // Verify zero PII (no name, no phone, no rupee amount) in analytics events
        val params = analytics.events.single().second
        assertEquals("SPLIT", params["mode"])
        assertFalse(params.values.any { it.contains("Rajesh") || it.contains("9826111222") || it.contains("450") })
    }

    @Test
    fun settleDueVoidReturnAndWipeFlowCorrectly() = runTest {
        val repo = FakeRepository()
        val analytics = FakeAnalytics()
        val perf = FakePerf()
        val saveBill = SaveBillUseCase(repo, analytics, perf)
        val settleDue = SettleDueUseCase(repo, analytics)
        val voidBill = VoidBillUseCase(repo, analytics)
        val recordReturn = RecordReturnUseCase(repo)
        val wipeAll = WipeAllDataUseCase(repo)

        val customer = Customer("c1", name = "Suresh", phone = "9826333444")
        val bill = saveBill(
            cart = listOf(CartItem("l1", itemId = "i1", name = "Wire Coil", rate = 500, qty = 2)),
            discount = 0,
            mode = PaymentMode.CREDIT,
            customer = customer,
        )

        // 29% (< 30% unblock threshold) -> does NOT unblock
        settleDue(bill, PaymentMode.CASH, paidAmount = 290, minUnblockPct = 30)
        assertFalse(repo.lastUnblockFlag)
        assertEquals(710, repo.bills.first().udhaarAmt)

        // Return 1 piece (500) adjusted against remaining due (710 -> 210)
        val afterReturn = recordReturn(
            bill = repo.bills.first(),
            returnedQtyByLine = mapOf(bill.items.first().billItemId to 1),
            refundMode = RefundMode.UDHAAR_ADJUST,
        )
        assertEquals(500, afterReturn.returnedTotal)
        assertEquals(210, afterReturn.udhaarAmt)

        // Soft-void preserves bill row with CANCELLED status
        val voided = voidBill(bill.billId)
        assertEquals(BillStatus.CANCELLED, voided.status)
        assertEquals(1, repo.bills.size)

        // Permanent data wipe clears repository
        wipeAll()
        assertTrue(repo.wiped)
        assertTrue(repo.bills.isEmpty())
    }

    @Test
    fun crashReporterHonorsOptOutToggle() {
        val reporter = FakeCrashReporter()
        reporter.setEnabled(false)
        reporter.recordNonFatal(IllegalStateException("boom"))
        assertTrue(reporter.recorded.isEmpty())

        reporter.setEnabled(true)
        reporter.recordNonFatal(IllegalStateException("boom"))
        assertEquals(1, reporter.recorded.size)
    }
}

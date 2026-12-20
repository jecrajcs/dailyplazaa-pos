package com.dailyplazaa.pos.core.database

import androidx.room.withTransaction
import com.dailyplazaa.pos.core.database.entity.AppSettingEntity
import com.dailyplazaa.pos.core.database.entity.BillEntity
import com.dailyplazaa.pos.core.database.entity.BillItemEntity
import com.dailyplazaa.pos.core.database.entity.BillReturnEntity
import com.dailyplazaa.pos.core.database.entity.CatalogItemEntity
import com.dailyplazaa.pos.core.database.entity.CustomerEntity
import com.dailyplazaa.pos.core.database.entity.PaymentTransactionEntity
import com.dailyplazaa.pos.core.database.entity.ReminderLogEntity
import com.dailyplazaa.pos.core.database.entity.ShopEntity
import com.dailyplazaa.pos.core.domain.model.AppSettingsState
import com.dailyplazaa.pos.core.domain.model.Bill
import com.dailyplazaa.pos.core.domain.model.BillItem
import com.dailyplazaa.pos.core.domain.model.BillReturn
import com.dailyplazaa.pos.core.domain.model.BillStatus
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.dailyplazaa.pos.core.domain.model.Customer
import com.dailyplazaa.pos.core.domain.model.FinancialSummary
import com.dailyplazaa.pos.core.domain.model.PaymentDirection
import com.dailyplazaa.pos.core.domain.model.PaymentMode
import com.dailyplazaa.pos.core.domain.model.PaymentTransaction
import com.dailyplazaa.pos.core.domain.model.RefundMode
import com.dailyplazaa.pos.core.domain.model.ReminderChannel
import com.dailyplazaa.pos.core.domain.model.Shop
import com.dailyplazaa.pos.core.domain.model.TableRowCounts
import com.dailyplazaa.pos.core.domain.model.TopSellingItem
import com.dailyplazaa.pos.core.domain.model.UncataloguedSoldItem
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomPosRepositoryAdapter @Inject constructor(
    private val db: DailyPlazaPosDatabase,
) : PosRepositoryPort {

    private val shopDao = db.shopDao()
    private val catalogDao = db.catalogDao()
    private val customerDao = db.customerDao()
    private val billDao = db.billDao()
    private val ledgerDao = db.paymentLedgerDao()
    private val reminderDao = db.reminderDao()
    private val returnDao = db.billReturnDao()
    private val settingsDao = db.appSettingsDao()

    override fun observeShop(): Flow<Shop> = shopDao.observeShop().map { entity ->
        entity?.toDomain() ?: Shop()
    }

    override suspend fun saveShop(shop: Shop) {
        shopDao.upsert(shop.toEntity())
    }

    override fun observeCatalog(): Flow<List<CatalogItem>> =
        catalogDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun findCatalogItemByBarcode(barcode: String): CatalogItem? =
        catalogDao.findByBarcode(barcode.trim())?.toDomain()

    override suspend fun upsertCatalogItem(item: CatalogItem) {
        ensureDefaultShopExists()
        catalogDao.upsert(item.toEntity())
    }

    override suspend fun updatePurchaseRate(itemId: String, buyRate: Int) {
        catalogDao.updatePurchaseRate(itemId, buyRate)
    }

    override fun observeCustomers(): Flow<List<Customer>> =
        customerDao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun upsertCustomer(customer: Customer) {
        ensureDefaultShopExists()
        customerDao.upsert(customer.toEntity())
    }

    override suspend fun getCustomerOverdueReminderCount(customerId: String): Int =
        reminderDao.countForCustomer(customerId)

    override fun observeBills(): Flow<List<Bill>> = combine(
        billDao.observeAllBills(),
        billDao.observeAllBillItems(),
        customerDao.observeAll(),
        reminderDao.observeAll(),
    ) { bills, items, customers, reminders ->
        val itemsByBill = items.groupBy { it.billId }
        val customersById = customers.associateBy { it.customerId }
        val remindersByBill = reminders.groupBy { it.billId }
        bills.map { entity ->
            val customer = entity.customerId?.let { customersById[it] }
            Bill(
                billId = entity.billId,
                billNo = entity.billNo,
                customerId = entity.customerId,
                customerName = customer?.name,
                customerPhone = customer?.phone,
                mode = runCatching { PaymentMode.valueOf(entity.mode) }.getOrDefault(PaymentMode.CASH),
                subtotal = entity.subtotal,
                discount = entity.discount,
                total = entity.total,
                cashAmt = entity.cashAmt,
                upiAmt = entity.upiAmt,
                udhaarAmt = entity.udhaarAmt,
                returnedTotal = entity.returnedTotal,
                dueDateEpoch = entity.dueDateEpoch,
                status = runCatching { BillStatus.valueOf(entity.status) }.getOrDefault(BillStatus.ACTIVE),
                createdAt = entity.createdAt,
                items = itemsByBill[entity.billId].orEmpty().map { it.toDomain() },
                reminderCount = remindersByBill[entity.billId]?.size ?: 0,
            )
        }
    }

    override fun observeFinancialSummary(nowEpoch: Long): Flow<FinancialSummary> = combine(
        ledgerDao.observeCashInHand(),
        ledgerDao.observeUpiReceived(),
        ledgerDao.observeOrderTotals(),
        ledgerDao.observePendingTotals(nowEpoch),
    ) { cash, upi, orderTotals, pendingTotals ->
        FinancialSummary(
            cashInHand = cash,
            upiReceived = upi,
            totalOrders = orderTotals.totalOrders,
            totalOrderValue = orderTotals.totalOrderValue,
            pendingOrders = pendingTotals.pendingOrders,
            pendingValue = pendingTotals.pendingValue,
            overdueOrders = pendingTotals.overdueOrders,
            overdueValue = pendingTotals.overdueValue,
        )
    }

    override fun observeTableRowCounts(): Flow<TableRowCounts> {
        val part1 = combine(
            shopDao.observeCount(),
            catalogDao.observeCount(),
            customerDao.observeCount(),
            billDao.observeBillCount(),
            billDao.observeBillItemCount(),
        ) { s, cat, cust, b, bi -> intArrayOf(s, cat, cust, b, bi) }

        val part2 = combine(
            ledgerDao.observeCount(),
            reminderDao.observeCount(),
            returnDao.observeCount(),
            settingsDao.observeCount(),
        ) { pt, r, br, st -> intArrayOf(pt, r, br, st) }

        return combine(part1, part2) { a, b ->
            TableRowCounts(
                shops = a[0],
                catalogItems = a[1],
                customers = a[2],
                bills = a[3],
                billItems = a[4],
                paymentTransactions = b[0],
                reminderLogs = b[1],
                billReturns = b[2],
                appSettings = b[3],
            )
        }
    }

    override fun observeTopSellingItems(limit: Int): Flow<List<TopSellingItem>> =
        billDao.observeTopSellingItems(limit).map { rows ->
            rows.map { TopSellingItem(it.itemName, it.qty, it.revenue) }
        }

    override fun observeUncataloguedSoldItems(): Flow<List<UncataloguedSoldItem>> =
        billDao.observeUncataloguedSoldItems().map { rows ->
            rows.map { UncataloguedSoldItem(it.itemName, it.rate, it.soldCount) }
        }

    override suspend fun saveBillTransaction(
        bill: Bill,
        items: List<BillItem>,
        payments: List<PaymentTransaction>,
    ): Bill = db.withTransaction {
        ensureDefaultShopExists()
        val billNo = billDao.nextBillNumber()
        val billEntity = BillEntity(
            billId = bill.billId,
            billNo = billNo,
            customerId = bill.customerId,
            mode = bill.mode.name,
            subtotal = bill.subtotal,
            discount = bill.discount,
            total = bill.total,
            cashAmt = bill.cashAmt,
            upiAmt = bill.upiAmt,
            udhaarAmt = bill.udhaarAmt,
            returnedTotal = 0,
            dueDateEpoch = bill.dueDateEpoch,
            status = bill.status.name,
            createdAt = bill.createdAt,
        )
        billDao.insertBill(billEntity)
        billDao.insertBillItems(items.map { it.toEntity() })
        if (payments.isNotEmpty()) {
            ledgerDao.insertAll(payments.map { it.toEntity() })
        }
        bill.copy(billNo = billNo)
    }

    override suspend fun settleDueTransaction(
        billId: String,
        customerId: String?,
        mode: String,
        amount: Int,
        nowEpoch: Long,
        unblockCustomerReminders: Boolean,
    ): Bill = db.withTransaction {
        billDao.applyDueSettlement(billId, mode, amount)
        ledgerDao.insert(
            PaymentTransactionEntity(
                paymentId = UUID.randomUUID().toString(),
                billId = billId,
                customerId = customerId,
                mode = mode,
                direction = PaymentDirection.PAYMENT.name,
                amount = amount,
                createdAt = nowEpoch,
            ),
        )
        if (unblockCustomerReminders && customerId != null) {
            reminderDao.clearForCustomer(customerId)
        }
        observeBills().first().first { it.billId == billId }
    }

    override suspend fun voidBill(billId: String): Bill = db.withTransaction {
        billDao.markCancelled(billId)
        observeBills().first().first { it.billId == billId }
    }

    override suspend fun recordReturnTransaction(
        billReturn: BillReturn,
        returnedQtyByLine: Map<String, Int>,
        nowEpoch: Long,
    ): Bill = db.withTransaction {
        returnDao.insert(
            BillReturnEntity(
                returnId = billReturn.returnId,
                billId = billReturn.billId,
                refundMode = billReturn.refundMode.name,
                refundAmt = billReturn.refundAmt,
                itemsJson = billReturn.itemsJson,
                createdAt = billReturn.createdAt,
            ),
        )
        returnedQtyByLine.forEach { (lineId, qty) ->
            billDao.incrementReturnedQty(lineId, qty)
        }
        val adjustUdhaar = billReturn.refundMode == RefundMode.UDHAAR_ADJUST
        billDao.applyReturnTotal(billReturn.billId, billReturn.refundAmt, adjustUdhaar)
        if (!adjustUdhaar && billReturn.refundAmt > 0) {
            ledgerDao.insert(
                PaymentTransactionEntity(
                    paymentId = UUID.randomUUID().toString(),
                    billId = billReturn.billId,
                    customerId = null,
                    mode = billReturn.refundMode.name,
                    direction = PaymentDirection.REFUND.name,
                    amount = billReturn.refundAmt,
                    createdAt = nowEpoch,
                ),
            )
        }
        observeBills().first().first { it.billId == billReturn.billId }
    }

    override suspend fun logReminder(
        billId: String,
        customerId: String?,
        channel: ReminderChannel,
        nowEpoch: Long,
    ) {
        reminderDao.insert(
            ReminderLogEntity(
                reminderId = UUID.randomUUID().toString(),
                billId = billId,
                customerId = customerId,
                channel = channel.name,
                sentAt = nowEpoch,
            ),
        )
    }

    override fun observeSettings(): Flow<AppSettingsState> =
        settingsDao.observeAll().map { rows ->
            val map = rows.associate { it.settingKey to it.settingValue }
            AppSettingsState(
                minUnblockPct = map[KEY_MIN_UNBLOCK_PCT]?.toIntOrNull() ?: 30,
                includeSmsLink = map[KEY_INCLUDE_SMS_LINK]?.toBooleanStrictOrNull() ?: true,
                crashDiagnosticsEnabled = map[KEY_CRASH_DIAGNOSTICS]?.toBooleanStrictOrNull() ?: true,
                languageCode = map[KEY_LANGUAGE] ?: "en",
            )
        }

    override suspend fun setSetting(key: String, value: String) {
        settingsDao.upsert(AppSettingEntity(key, value))
    }

    override suspend fun wipeAllData() = db.withTransaction {
        returnDao.deleteAll()
        reminderDao.deleteAll()
        ledgerDao.deleteAll()
        billDao.deleteAllBillItems()
        billDao.deleteAllBills()
        customerDao.deleteAll()
        catalogDao.deleteAll()
        shopDao.deleteAll()
        settingsDao.deleteAll()
    }

    override suspend fun resetDemoDatabase() {
        wipeAllData()
        seedDemoDataIfEmpty()
    }

    override suspend fun seedDemoDataIfEmpty() = db.withTransaction {
        if (shopDao.getShop() != null) return@withTransaction
        val now = System.currentTimeMillis()
        val dayMs = 24L * 60L * 60L * 1000L

        shopDao.upsert(
            ShopEntity(
                shopId = Shop.DEFAULT_SHOP_ID,
                nameHi = "शर्मा इलेक्ट्रिकल्स",
                nameEn = "Sharma Electricals",
                colony = "Main Market",
                cityState = "Gwalior, MP",
                pincode = "474001",
                phone = "9826012345",
                photoPath = null,
                isRegistered = 0,
            ),
        )

        val catalog = listOf(
            CatalogItemEntity("item_bulb_9w", Shop.DEFAULT_SHOP_ID, "LED Bulb 9W", "Cool Day", "8901234500011", 110, 80, 58, "bulb"),
            CatalogItemEntity("item_bulb_12w", Shop.DEFAULT_SHOP_ID, "LED Bulb 12W", "Syska", "8901234500028", 160, 120, 88, "bulb"),
            CatalogItemEntity("item_switch_6a", Shop.DEFAULT_SHOP_ID, "Modular Switch 6A", "Anchor", "8901234500035", 45, 35, 22, "switch"),
            CatalogItemEntity("item_socket_16a", Shop.DEFAULT_SHOP_ID, "Power Socket 16A", "Roma", "8901234500042", 140, 110, 78, "socket"),
            CatalogItemEntity("item_tape_pvc", Shop.DEFAULT_SHOP_ID, "PVC Insulation Tape", "Steelgrip", "8901234500059", 20, 15, 9, "tape"),
            CatalogItemEntity("item_tube_20w", Shop.DEFAULT_SHOP_ID, "LED Tube Light 20W", "Philips", "8901234500066", 280, 220, 175, "tube"),
            CatalogItemEntity("item_mcb_16a", Shop.DEFAULT_SHOP_ID, "Single Pole MCB 16A", "Havells", "8901234500073", 260, 210, 160, "mcb"),
            CatalogItemEntity("item_holder", Shop.DEFAULT_SHOP_ID, "Batten Holder", "White", "8901234500080", 40, 30, 18, "socket"),
            CatalogItemEntity("item_plug_top", Shop.DEFAULT_SHOP_ID, "3-Pin Plug Top 6A", "Heavy", "8901234500097", 65, 50, 32, "socket"),
            CatalogItemEntity("item_wire_1mm", Shop.DEFAULT_SHOP_ID, "Copper Wire Coil 1mm", "90m Box", "8901234500103", 1250, 1080, null, "wire"),
            CatalogItemEntity("item_ext_board", Shop.DEFAULT_SHOP_ID, "Extension Board 4-Way", "2m Cord", "8901234500110", 350, 280, null, "switch"),
            CatalogItemEntity("item_regulator", Shop.DEFAULT_SHOP_ID, "Fan Regulator Step", "Modular", "8901234500127", 290, 230, 165, "fan"),
            CatalogItemEntity("item_elbow_pvc", Shop.DEFAULT_SHOP_ID, "Conduit Elbow 25mm", "PVC", "8901234500134", 18, 12, 7, "pipe"),
            CatalogItemEntity("item_tester", Shop.DEFAULT_SHOP_ID, "Line Tester", "Neon", "8901234500141", 35, 25, 14, "tape"),
            CatalogItemEntity("item_bell", Shop.DEFAULT_SHOP_ID, "Musical Door Bell", "2-Tone", "8901234500158", 220, 175, 125, "electrical"),
            CatalogItemEntity("item_clip", Shop.DEFAULT_SHOP_ID, "Wall Clip Packet", "100 pcs", "8901234500165", 45, 35, 20, "tape"),
        )
        catalogDao.upsertAll(catalog)

        val customers = listOf(
            CustomerEntity("cust_rajesh", Shop.DEFAULT_SHOP_ID, "Rajesh Verma", "9826111222", "Electrician", "Adult", now - 15 * dayMs),
            CustomerEntity("cust_suresh", Shop.DEFAULT_SHOP_ID, "Suresh Gupta", "9826333444", "Contractor", "Adult", now - 10 * dayMs),
            CustomerEntity("cust_meena", Shop.DEFAULT_SHOP_ID, "Meena Sharma", "9826555666", "Regular", "Senior", now - 5 * dayMs),
        )
        customerDao.upsertAll(customers)

        // Seed 3 realistic sample bills (Cash, UPI, and 1 Overdue Credit bill)
        billDao.insertBill(
            BillEntity(
                billId = "seed_b1",
                billNo = 1001,
                customerId = "cust_meena",
                mode = PaymentMode.CASH.name,
                subtotal = 270,
                discount = 20,
                total = 250,
                cashAmt = 250,
                upiAmt = 0,
                udhaarAmt = 0,
                returnedTotal = 0,
                dueDateEpoch = null,
                status = BillStatus.ACTIVE.name,
                createdAt = now - 2 * 60 * 60 * 1000L,
            ),
        )
        billDao.insertBillItems(
            listOf(
                BillItemEntity("seed_bi1", "seed_b1", "item_bulb_9w", "LED Bulb 9W", 110, 80, 3, 0),
                BillItemEntity("seed_bi2", "seed_b1", "item_holder", "Batten Holder", 40, 30, 1, 0),
            ),
        )
        ledgerDao.insert(
            PaymentTransactionEntity("seed_p1", "seed_b1", "cust_meena", "CASH", PaymentDirection.PAYMENT.name, 250, now - 2 * 60 * 60 * 1000L),
        )

        billDao.insertBill(
            BillEntity(
                billId = "seed_b2",
                billNo = 1002,
                customerId = "cust_rajesh",
                mode = PaymentMode.UPI.name,
                subtotal = 440,
                discount = 0,
                total = 440,
                cashAmt = 0,
                upiAmt = 440,
                udhaarAmt = 0,
                returnedTotal = 0,
                dueDateEpoch = null,
                status = BillStatus.ACTIVE.name,
                createdAt = now - 5 * 60 * 60 * 1000L,
            ),
        )
        billDao.insertBillItems(
            listOf(
                BillItemEntity("seed_bi3", "seed_b2", "item_tube_20w", "LED Tube Light 20W", 280, 220, 2, 0),
            ),
        )
        ledgerDao.insert(
            PaymentTransactionEntity("seed_p2", "seed_b2", "cust_rajesh", "UPI", PaymentDirection.PAYMENT.name, 440, now - 5 * 60 * 60 * 1000L),
        )

        billDao.insertBill(
            BillEntity(
                billId = "seed_b3",
                billNo = 1003,
                customerId = "cust_suresh",
                mode = PaymentMode.CREDIT.name,
                subtotal = 1080,
                discount = 0,
                total = 1080,
                cashAmt = 0,
                upiAmt = 0,
                udhaarAmt = 1080,
                returnedTotal = 0,
                dueDateEpoch = now - 2 * dayMs,
                status = BillStatus.ACTIVE.name,
                createdAt = now - 9 * dayMs,
            ),
        )
        billDao.insertBillItems(
            listOf(
                BillItemEntity("seed_bi4", "seed_b3", "item_wire_1mm", "Copper Wire Coil 1mm", 1250, 1080, 1, 0),
            ),
        )

        settingsDao.upsert(AppSettingEntity(KEY_MIN_UNBLOCK_PCT, "30"))
        settingsDao.upsert(AppSettingEntity(KEY_INCLUDE_SMS_LINK, "true"))
        settingsDao.upsert(AppSettingEntity(KEY_CRASH_DIAGNOSTICS, "true"))
    }

    private suspend fun ensureDefaultShopExists() {
        if (shopDao.getShop() == null) {
            shopDao.upsert(
                ShopEntity(
                    shopId = Shop.DEFAULT_SHOP_ID,
                    nameHi = "मेरी दुकान",
                    nameEn = "My Retail Shop",
                    colony = "",
                    cityState = "",
                    pincode = "",
                    phone = "",
                    photoPath = null,
                    isRegistered = 0,
                ),
            )
        }
    }

    companion object {
        const val KEY_MIN_UNBLOCK_PCT = "min_unblock_pct"
        const val KEY_INCLUDE_SMS_LINK = "include_sms_link"
        const val KEY_CRASH_DIAGNOSTICS = "crash_diagnostics_enabled"
        const val KEY_LANGUAGE = "language_code"
    }
}

private fun ShopEntity.toDomain() = Shop(
    shopId = shopId,
    nameHi = nameHi,
    nameEn = nameEn,
    colony = colony,
    cityState = cityState,
    pincode = pincode,
    phone = phone,
    photoPath = photoPath,
    isRegistered = isRegistered == 1,
    pendingEditApproval = pendingEditApproval == 1,
)

private fun Shop.toEntity() = ShopEntity(
    shopId = shopId,
    nameHi = nameHi,
    nameEn = nameEn,
    colony = colony,
    cityState = cityState,
    pincode = pincode,
    phone = phone,
    photoPath = photoPath,
    isRegistered = if (isRegistered) 1 else 0,
    pendingEditApproval = if (pendingEditApproval) 1 else 0,
)

private fun CatalogItemEntity.toDomain() = CatalogItem(
    itemId = itemId,
    shopId = shopId,
    name = name,
    variant = variant,
    barcode = barcode,
    mrp = mrp,
    rate = rate,
    buyRate = buyRate,
    iconKey = iconKey,
)

private fun CatalogItem.toEntity() = CatalogItemEntity(
    itemId = itemId,
    shopId = shopId,
    name = name,
    variant = variant,
    barcode = barcode,
    mrp = mrp,
    rate = rate,
    buyRate = buyRate,
    iconKey = iconKey,
)

private fun CustomerEntity.toDomain() = Customer(
    customerId = customerId,
    shopId = shopId,
    name = name,
    phone = phone,
    role = role,
    ageGroup = ageGroup,
    createdAt = createdAt,
)

private fun Customer.toEntity() = CustomerEntity(
    customerId = customerId,
    shopId = shopId,
    name = name,
    phone = phone,
    role = role,
    ageGroup = ageGroup,
    createdAt = createdAt,
)

private fun BillItemEntity.toDomain() = BillItem(
    billItemId = billItemId,
    billId = billId,
    itemId = itemId,
    itemName = itemName,
    mrp = mrp,
    rate = rate,
    qty = qty,
    returnedQty = returnedQty,
)

private fun BillItem.toEntity() = BillItemEntity(
    billItemId = billItemId,
    billId = billId,
    itemId = itemId,
    itemName = itemName,
    mrp = mrp,
    rate = rate,
    qty = qty,
    returnedQty = returnedQty,
)

private fun PaymentTransaction.toEntity() = PaymentTransactionEntity(
    paymentId = paymentId,
    billId = billId,
    customerId = customerId,
    mode = mode,
    direction = direction.name,
    amount = amount,
    createdAt = createdAt,
)

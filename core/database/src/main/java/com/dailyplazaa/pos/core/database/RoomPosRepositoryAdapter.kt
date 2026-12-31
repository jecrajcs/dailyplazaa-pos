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
import com.dailyplazaa.pos.core.database.entity.PartyAddressEntity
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
import com.dailyplazaa.pos.core.domain.model.PartyAddress
import com.dailyplazaa.pos.core.domain.model.Shop
import com.dailyplazaa.pos.core.domain.model.TableRowCounts
import com.dailyplazaa.pos.core.domain.model.TopSellingItem
import com.dailyplazaa.pos.core.domain.model.UncataloguedSoldItem
import com.dailyplazaa.pos.core.domain.ports.PosRepositoryPort
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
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

    private val repoScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val sharedSharing = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000L)

    private val shopFlow: Flow<Shop> = shopDao.observeShop()
        .map { entity -> entity?.toDomain() ?: Shop() }
        .distinctUntilChanged()
        .shareIn(repoScope, sharedSharing, replay = 1)

    private val catalogFlow: Flow<List<CatalogItem>> = catalogDao.observeAll()
        .map { list -> list.map { it.toDomain() } }
        .distinctUntilChanged()
        .shareIn(repoScope, sharedSharing, replay = 1)

    private val customersFlow: Flow<List<Customer>> = customerDao.observeAll()
        .map { list -> list.map { it.toDomain() } }
        .distinctUntilChanged()
        .shareIn(repoScope, sharedSharing, replay = 1)

    private val billsFlow: Flow<List<Bill>> = combine(
        billDao.observeAllBills(),
        billDao.observeAllBillItems(),
        customersFlow,
        reminderDao.observeAll(),
    ) { bills, items, customers, reminders ->
        assembleBills(bills, items, customers, reminders)
    }
        .distinctUntilChanged()
        .shareIn(repoScope, sharedSharing, replay = 1)

    private val uncataloguedSoldItemsFlow: Flow<List<UncataloguedSoldItem>> =
        billDao.observeUncataloguedSoldItems()
            .map { rows ->
                rows.map { UncataloguedSoldItem(it.itemName, it.rate, it.soldCount) }
            }
            .distinctUntilChanged()
            .shareIn(repoScope, sharedSharing, replay = 1)

    private val settingsFlow: Flow<AppSettingsState> = settingsDao.observeAll()
        .map { rows ->
            val map = rows.associate { it.settingKey to it.settingValue }
            AppSettingsState(
                minUnblockPct = map[KEY_MIN_UNBLOCK_PCT]?.toIntOrNull() ?: 30,
                includeSmsLink = map[KEY_INCLUDE_SMS_LINK]?.toBooleanStrictOrNull() ?: true,
                crashDiagnosticsEnabled = map[KEY_CRASH_DIAGNOSTICS]?.toBooleanStrictOrNull() ?: true,
                languageCode = map[KEY_LANGUAGE] ?: "en",
            )
        }
        .distinctUntilChanged()
        .shareIn(repoScope, sharedSharing, replay = 1)

    override fun observeShop(): Flow<Shop> = shopFlow

    override suspend fun saveShop(shop: Shop) = db.withTransaction {
        val entity = shop.toEntity()
        if (shopDao.exists(entity.shopId)) {
            shopDao.update(entity)
        } else {
            shopDao.insert(entity)
        }
    }

    override fun observeCatalog(): Flow<List<CatalogItem>> = catalogFlow

    override suspend fun findCatalogItemByBarcode(barcode: String): CatalogItem? =
        catalogDao.findByBarcode(barcode.trim())?.toDomain()

    override suspend fun upsertCatalogItem(item: CatalogItem) = db.withTransaction {
        ensureDefaultShopExists()
        val entity = item.toEntity()
        if (catalogDao.exists(entity.itemId)) {
            catalogDao.update(entity)
        } else {
            catalogDao.insert(entity)
        }
    }

    override suspend fun updatePurchaseRate(itemId: String, buyRate: Int) {
        catalogDao.updatePurchaseRate(itemId, buyRate)
    }

    override fun observeCustomers(): Flow<List<Customer>> = customersFlow

    override suspend fun upsertCustomer(customer: Customer) = db.withTransaction {
        ensureDefaultShopExists()
        val entity = customer.toEntity()
        if (customerDao.exists(entity.customerId)) {
            customerDao.update(entity)
        } else {
            customerDao.insert(entity)
        }
    }

    override suspend fun getCustomerOverdueReminderCount(customerId: String): Int =
        reminderDao.countForCustomer(customerId)

    override fun observeBills(): Flow<List<Bill>> = billsFlow

    override fun observePaymentsForBill(billId: String): Flow<List<PaymentTransaction>> =
        ledgerDao.observePaymentsForBill(billId).map { list ->
            list.map { e ->
                PaymentTransaction(
                    paymentId = e.paymentId,
                    billId = e.billId,
                    customerId = e.customerId,
                    mode = e.mode,
                    direction = runCatching { PaymentDirection.valueOf(e.direction) }.getOrDefault(PaymentDirection.PAYMENT),
                    amount = e.amount,
                    createdAt = e.createdAt,
                )
            }
        }

    private fun assembleBills(
        bills: List<BillEntity>,
        items: List<BillItemEntity>,
        customers: List<Customer>,
        reminders: List<ReminderLogEntity>,
    ): List<Bill> {
        val itemsByBill = items.groupBy { it.billId }
        val customersById = customers.associateBy { it.customerId }
        val remindersByBill = reminders.groupBy { it.billId }
        return bills.map { entity ->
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

    private suspend fun readBillFresh(billId: String): Bill = combine(
        billDao.observeAllBills(),
        billDao.observeAllBillItems(),
        customerDao.observeAll().map { list -> list.map { it.toDomain() } },
        reminderDao.observeAll(),
    ) { bills, items, customers, reminders ->
        assembleBills(bills, items, customers, reminders)
    }.first().first { it.billId == billId }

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

    override fun observeUncataloguedSoldItems(): Flow<List<UncataloguedSoldItem>> = uncataloguedSoldItemsFlow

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
        bill.customerId?.let { customerDao.updateLastVisit(it, bill.createdAt) }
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
        readBillFresh(billId)
    }

    override suspend fun voidBill(billId: String): Bill = db.withTransaction {
        billDao.markCancelled(billId)
        readBillFresh(billId)
    }

    override suspend fun undoBillToDraft(billId: String): Boolean = db.withTransaction {
        val existing = billDao.getBill(billId) ?: return@withTransaction false
        if (existing.returnedTotal > 0) return@withTransaction false
        ledgerDao.deleteByBillId(billId)
        billDao.deleteItemsByBillId(billId)
        billDao.deleteBillById(billId)
        true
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
        readBillFresh(billReturn.billId)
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

    override fun observeSettings(): Flow<AppSettingsState> = settingsFlow

    override suspend fun getSetting(key: String): String? =
        settingsDao.getValue(key)

    override suspend fun setSetting(key: String, value: String) = db.withTransaction {
        saveSettingInternal(key, value)
    }

    override suspend fun deleteSetting(key: String) {
        settingsDao.deleteByKey(key)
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

    override suspend fun seedDemoDataIfEmpty() {
        if (shopDao.exists(Shop.DEFAULT_SHOP_ID)) return
        db.withTransaction {
            if (shopDao.getShop() != null) return@withTransaction

            // Ensure only the blank unregistered shop parent row and default app preferences exist.
            // Zero dummy catalog items, customers, bills, payments, or reminders are seeded.
            shopDao.insert(
                ShopEntity(
                    shopId = Shop.DEFAULT_SHOP_ID,
                    nameHi = "",
                    nameEn = "",
                    address = PartyAddressEntity(),
                    phone = "",
                    photoPath = null,
                    isRegistered = 0,
                ),
            )

            saveSettingInternal(KEY_MIN_UNBLOCK_PCT, "30")
            saveSettingInternal(KEY_INCLUDE_SMS_LINK, "true")
            saveSettingInternal(KEY_CRASH_DIAGNOSTICS, "true")
        }
    }

    private suspend fun saveSettingInternal(key: String, value: String) {
        val entity = AppSettingEntity(key, value)
        if (settingsDao.exists(key)) {
            settingsDao.update(entity)
        } else {
            settingsDao.insert(entity)
        }
    }

    private suspend fun ensureDefaultShopExists() {
        if (!shopDao.exists(Shop.DEFAULT_SHOP_ID)) {
            shopDao.insert(
                ShopEntity(
                    shopId = Shop.DEFAULT_SHOP_ID,
                    nameHi = "",
                    nameEn = "",
                    address = PartyAddressEntity(),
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

private fun PartyAddressEntity.toDomain() = PartyAddress(
    line1 = line1,
    line2 = line2,
    landmark = landmark,
    city = city,
    state = state,
    pincode = pincode,
)

private fun PartyAddress.toEntity() = PartyAddressEntity(
    line1 = line1,
    line2 = line2,
    landmark = landmark,
    city = city,
    state = state,
    pincode = pincode,
)

private fun ShopEntity.toDomain() = Shop(
    shopId = shopId,
    nameHi = nameHi,
    nameEn = nameEn,
    address = address.toDomain(),
    phone = phone,
    photoPath = photoPath,
    isRegistered = isRegistered == 1,
    pendingEditApproval = pendingEditApproval == 1,
    latitude = latitude,
    longitude = longitude,
)

private fun Shop.toEntity() = ShopEntity(
    shopId = shopId,
    nameHi = nameHi,
    nameEn = nameEn,
    address = address.toEntity(),
    phone = phone,
    photoPath = photoPath,
    isRegistered = if (isRegistered) 1 else 0,
    pendingEditApproval = if (pendingEditApproval) 1 else 0,
    latitude = latitude,
    longitude = longitude,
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
    brand = brand,
    category = category,
    iconKey = iconKey,
    imageUrl = imageUrl,
    localImagePath = localImagePath,
    imageSource = imageSource,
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
    brand = brand,
    category = category,
    iconKey = iconKey,
    imageUrl = imageUrl,
    localImagePath = localImagePath,
    imageSource = imageSource,
)

private fun CustomerEntity.toDomain() = Customer(
    customerId = customerId,
    shopId = shopId,
    name = name,
    phone = phone,
    role = role,
    ageGroup = ageGroup,
    address = address.toDomain(),
    createdAt = createdAt,
    lastVisitAt = lastVisitAt,
    isVerified = isVerified == 1,
    verifiedAt = verifiedAt,
)

private fun Customer.toEntity() = CustomerEntity(
    customerId = customerId,
    shopId = shopId,
    name = name,
    phone = phone,
    role = role,
    ageGroup = ageGroup,
    address = address.toEntity(),
    createdAt = createdAt,
    lastVisitAt = lastVisitAt,
    isVerified = if (isVerified) 1 else 0,
    verifiedAt = verifiedAt,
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
    iconKey = iconKey,
    localImagePath = localImagePath,
    imageUrl = imageUrl,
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
    iconKey = iconKey,
    localImagePath = localImagePath,
    imageUrl = imageUrl,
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

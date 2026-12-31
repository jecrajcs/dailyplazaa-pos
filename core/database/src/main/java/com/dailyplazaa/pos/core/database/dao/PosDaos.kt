package com.dailyplazaa.pos.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailyplazaa.pos.core.database.entity.AppSettingEntity
import com.dailyplazaa.pos.core.database.entity.BillEntity
import com.dailyplazaa.pos.core.database.entity.BillItemEntity
import com.dailyplazaa.pos.core.database.entity.BillReturnEntity
import com.dailyplazaa.pos.core.database.entity.CatalogItemEntity
import com.dailyplazaa.pos.core.database.entity.CustomerEntity
import com.dailyplazaa.pos.core.database.entity.PaymentTransactionEntity
import com.dailyplazaa.pos.core.database.entity.ReminderLogEntity
import com.dailyplazaa.pos.core.database.entity.ShopEntity
import kotlinx.coroutines.flow.Flow

data class OrderTotalsTuple(
    val totalOrders: Int,
    val totalOrderValue: Int,
)

data class PendingTotalsTuple(
    val pendingOrders: Int,
    val pendingValue: Int,
    val overdueOrders: Int,
    val overdueValue: Int,
)

data class TopSellingTuple(
    val itemName: String,
    val qty: Int,
    val revenue: Int,
)

data class UncataloguedSoldTuple(
    val itemName: String,
    val rate: Int,
    val soldCount: Int,
)

@Dao
interface ShopDao {
    @Query("SELECT * FROM shops LIMIT 1")
    fun observeShop(): Flow<ShopEntity?>

    @Query("SELECT * FROM shops LIMIT 1")
    suspend fun getShop(): ShopEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM shops WHERE shop_id = :shopId)")
    suspend fun exists(shopId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(shop: ShopEntity)

    @Update
    suspend fun update(shop: ShopEntity)

    @Query("DELETE FROM shops")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM shops")
    fun observeCount(): Flow<Int>
}

@Dao
interface CatalogDao {
    @Query("SELECT * FROM catalog_items ORDER BY rowid DESC")
    fun observeAll(): Flow<List<CatalogItemEntity>>

    @Query("SELECT * FROM catalog_items WHERE barcode = :barcode LIMIT 1")
    suspend fun findByBarcode(barcode: String): CatalogItemEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM catalog_items WHERE item_id = :itemId)")
    suspend fun exists(itemId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(item: CatalogItemEntity)

    @Update
    suspend fun update(item: CatalogItemEntity)

    @Query("UPDATE catalog_items SET buy_rate = :buyRate WHERE item_id = :itemId")
    suspend fun updatePurchaseRate(itemId: String, buyRate: Int)

    @Query("DELETE FROM catalog_items")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM catalog_items")
    fun observeCount(): Flow<Int>
}

@Dao
interface CustomerDao {
    @Query("SELECT * FROM customers ORDER BY created_at DESC")
    fun observeAll(): Flow<List<CustomerEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM customers WHERE customer_id = :customerId)")
    suspend fun exists(customerId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(customer: CustomerEntity)

    @Update
    suspend fun update(customer: CustomerEntity)

    @Query("UPDATE customers SET last_visit_at = :timestamp WHERE customer_id = :customerId")
    suspend fun updateLastVisit(customerId: String, timestamp: Long)

    @Query("DELETE FROM customers")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM customers")
    fun observeCount(): Flow<Int>
}

@Dao
interface BillDao {
    @Query("SELECT * FROM bills ORDER BY created_at DESC, bill_no DESC")
    fun observeAllBills(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bill_items")
    fun observeAllBillItems(): Flow<List<BillItemEntity>>

    @Query("SELECT * FROM bills WHERE bill_id = :billId LIMIT 1")
    suspend fun getBill(billId: String): BillEntity?

    @Query("SELECT COALESCE(MAX(bill_no), 1000) + 1 FROM bills")
    suspend fun nextBillNumber(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBill(bill: BillEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertBillItems(items: List<BillItemEntity>)

    @Query("UPDATE bills SET status = 'CANCELLED' WHERE bill_id = :billId")
    suspend fun markCancelled(billId: String)

    @Query(
        """
        UPDATE bills
        SET cash_amt = CASE WHEN :mode = 'CASH' THEN cash_amt + :amount ELSE cash_amt END,
            upi_amt = CASE WHEN :mode = 'UPI' THEN upi_amt + :amount ELSE upi_amt END,
            udhaar_amt = MAX(0, udhaar_amt - :amount)
        WHERE bill_id = :billId
        """,
    )
    suspend fun applyDueSettlement(billId: String, mode: String, amount: Int)

    @Query("UPDATE bill_items SET returned_qty = returned_qty + :delta WHERE bill_item_id = :billItemId")
    suspend fun incrementReturnedQty(billItemId: String, delta: Int)

    @Query(
        """
        UPDATE bills
        SET returned_total = returned_total + :refundAmt,
            udhaar_amt = CASE WHEN :adjustUdhaar THEN MAX(0, udhaar_amt - :refundAmt) ELSE udhaar_amt END
        WHERE bill_id = :billId
        """,
    )
    suspend fun applyReturnTotal(billId: String, refundAmt: Int, adjustUdhaar: Boolean)

    @Query("DELETE FROM bill_items WHERE bill_id = :billId")
    suspend fun deleteItemsByBillId(billId: String)

    @Query("DELETE FROM bills WHERE bill_id = :billId")
    suspend fun deleteBillById(billId: String)

    @Query("DELETE FROM bills")
    suspend fun deleteAllBills()

    @Query("DELETE FROM bill_items")
    suspend fun deleteAllBillItems()

    @Query("SELECT COUNT(*) FROM bills")
    fun observeBillCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM bill_items")
    fun observeBillItemCount(): Flow<Int>

    @Query(
        """
        SELECT bi.item_name AS itemName,
               SUM(MAX(0, bi.qty - bi.returned_qty)) AS qty,
               SUM(MAX(0, bi.qty - bi.returned_qty) * bi.rate) AS revenue
        FROM bill_items bi
        INNER JOIN bills b ON b.bill_id = bi.bill_id
        WHERE b.status = 'ACTIVE'
        GROUP BY bi.item_name
        ORDER BY qty DESC, revenue DESC
        LIMIT :limit
        """,
    )
    fun observeTopSellingItems(limit: Int): Flow<List<TopSellingTuple>>

    @Query(
        """
        SELECT TRIM(bi.item_name) AS itemName,
               bi.rate AS rate,
               SUM(MAX(0, bi.qty - bi.returned_qty)) AS soldCount
        FROM bill_items bi
        INNER JOIN bills b ON b.bill_id = bi.bill_id
        WHERE b.status = 'ACTIVE'
          AND TRIM(bi.item_name) != ''
          AND (
            (bi.item_id IS NULL AND LOWER(TRIM(bi.item_name)) IN ('general item', 'सामान्य आइटम'))
            OR LOWER(TRIM(bi.item_name)) NOT IN (SELECT LOWER(TRIM(name)) FROM catalog_items)
          )
        GROUP BY LOWER(TRIM(bi.item_name)), bi.rate
        HAVING soldCount > 0
        ORDER BY soldCount DESC
        """,
    )
    fun observeUncataloguedSoldItems(): Flow<List<UncataloguedSoldTuple>>
}

@Dao
interface PaymentLedgerDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAll(payments: List<PaymentTransactionEntity>)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(payment: PaymentTransactionEntity)

    @Query("SELECT * FROM payment_transactions WHERE bill_id = :billId AND direction = 'PAYMENT' ORDER BY created_at ASC")
    fun observePaymentsForBill(billId: String): Flow<List<PaymentTransactionEntity>>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN pt.direction = 'REFUND' THEN -pt.amount ELSE pt.amount END), 0)
        FROM payment_transactions pt
        INNER JOIN bills b ON b.bill_id = pt.bill_id
        WHERE b.status = 'ACTIVE' AND pt.mode = 'CASH'
        """,
    )
    fun observeCashInHand(): Flow<Int>

    @Query(
        """
        SELECT COALESCE(SUM(CASE WHEN pt.direction = 'REFUND' THEN -pt.amount ELSE pt.amount END), 0)
        FROM payment_transactions pt
        INNER JOIN bills b ON b.bill_id = pt.bill_id
        WHERE b.status = 'ACTIVE' AND pt.mode = 'UPI'
        """,
    )
    fun observeUpiReceived(): Flow<Int>

    @Query(
        """
        SELECT COUNT(*) AS totalOrders,
               COALESCE(SUM(MAX(0, total - returned_total)), 0) AS totalOrderValue
        FROM bills
        WHERE status = 'ACTIVE'
        """,
    )
    fun observeOrderTotals(): Flow<OrderTotalsTuple>

    @Query(
        """
        SELECT COUNT(*) AS pendingOrders,
               COALESCE(SUM(udhaar_amt), 0) AS pendingValue,
               COALESCE(SUM(CASE WHEN due_date_epoch IS NOT NULL AND due_date_epoch < :nowEpoch THEN 1 ELSE 0 END), 0) AS overdueOrders,
               COALESCE(SUM(CASE WHEN due_date_epoch IS NOT NULL AND due_date_epoch < :nowEpoch THEN udhaar_amt ELSE 0 END), 0) AS overdueValue
        FROM bills
        WHERE status = 'ACTIVE' AND udhaar_amt > 0
        """,
    )
    fun observePendingTotals(nowEpoch: Long): Flow<PendingTotalsTuple>

    @Query("DELETE FROM payment_transactions WHERE bill_id = :billId")
    suspend fun deleteByBillId(billId: String)

    @Query("DELETE FROM payment_transactions")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM payment_transactions")
    fun observeCount(): Flow<Int>
}

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminder_logs")
    fun observeAll(): Flow<List<ReminderLogEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(log: ReminderLogEntity)

    @Query("SELECT COUNT(*) FROM reminder_logs WHERE customer_id = :customerId")
    suspend fun countForCustomer(customerId: String): Int

    @Query("DELETE FROM reminder_logs WHERE customer_id = :customerId")
    suspend fun clearForCustomer(customerId: String)

    @Query("DELETE FROM reminder_logs")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM reminder_logs")
    fun observeCount(): Flow<Int>
}

@Dao
interface BillReturnDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(billReturn: BillReturnEntity)

    @Query("DELETE FROM bill_returns")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM bill_returns")
    fun observeCount(): Flow<Int>
}

@Dao
interface AppSettingsDao {
    @Query("SELECT * FROM app_settings")
    fun observeAll(): Flow<List<AppSettingEntity>>

    @Query("SELECT setting_value FROM app_settings WHERE setting_key = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Query("SELECT EXISTS(SELECT 1 FROM app_settings WHERE setting_key = :key)")
    suspend fun exists(key: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(setting: AppSettingEntity)

    @Update
    suspend fun update(setting: AppSettingEntity)

    @Query("DELETE FROM app_settings WHERE setting_key = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM app_settings")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM app_settings")
    fun observeCount(): Flow<Int>
}

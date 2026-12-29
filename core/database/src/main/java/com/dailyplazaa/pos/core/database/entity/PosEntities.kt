package com.dailyplazaa.pos.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

data class PartyAddressEntity(
    @ColumnInfo(name = "address_line1", defaultValue = "") val line1: String = "",
    @ColumnInfo(name = "address_line2", defaultValue = "") val line2: String = "",
    @ColumnInfo(name = "address_landmark", defaultValue = "") val landmark: String = "",
    @ColumnInfo(name = "address_city", defaultValue = "") val city: String = "",
    @ColumnInfo(name = "address_state", defaultValue = "") val state: String = "",
    @ColumnInfo(name = "address_pincode", defaultValue = "") val pincode: String = "",
)

@Entity(tableName = "shops")
data class ShopEntity(
    @PrimaryKey @ColumnInfo(name = "shop_id") val shopId: String,
    @ColumnInfo(name = "name_hi") val nameHi: String,
    @ColumnInfo(name = "name_en") val nameEn: String,
    @Embedded val address: PartyAddressEntity = PartyAddressEntity(),
    val phone: String,
    @ColumnInfo(name = "photo_path") val photoPath: String? = null,
    @ColumnInfo(name = "is_registered") val isRegistered: Int,
    @ColumnInfo(name = "pending_edit_approval") val pendingEditApproval: Int = 0,
    @ColumnInfo(name = "latitude") val latitude: Double? = null,
    @ColumnInfo(name = "longitude") val longitude: Double? = null,
)

@Entity(
    tableName = "catalog_items",
    foreignKeys = [
        ForeignKey(
            entity = ShopEntity::class,
            parentColumns = ["shop_id"],
            childColumns = ["shop_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("shop_id"), Index("barcode")],
)
data class CatalogItemEntity(
    @PrimaryKey @ColumnInfo(name = "item_id") val itemId: String,
    @ColumnInfo(name = "shop_id") val shopId: String,
    val name: String,
    val variant: String?,
    val barcode: String?,
    val mrp: Int?,
    val rate: Int,
    @ColumnInfo(name = "buy_rate") val buyRate: Int?,
    val brand: String? = null,
    val category: String? = null,
    @ColumnInfo(name = "icon_key") val iconKey: String,
    @ColumnInfo(name = "image_url") val imageUrl: String? = null,
    @ColumnInfo(name = "local_image_path") val localImagePath: String? = null,
    @ColumnInfo(name = "image_source") val imageSource: String? = null,
)

@Entity(
    tableName = "customers",
    foreignKeys = [
        ForeignKey(
            entity = ShopEntity::class,
            parentColumns = ["shop_id"],
            childColumns = ["shop_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("shop_id"), Index("phone")],
)
data class CustomerEntity(
    @PrimaryKey @ColumnInfo(name = "customer_id") val customerId: String,
    @ColumnInfo(name = "shop_id") val shopId: String,
    val name: String,
    val phone: String,
    val role: String,
    @ColumnInfo(name = "age_group") val ageGroup: String,
    @Embedded val address: PartyAddressEntity = PartyAddressEntity(),
    @ColumnInfo(name = "created_at") val createdAt: Long,
    @ColumnInfo(name = "last_visit_at") val lastVisitAt: Long? = null,
    @ColumnInfo(name = "is_verified", defaultValue = "0") val isVerified: Int = 0,
    @ColumnInfo(name = "verified_at") val verifiedAt: Long? = null,
)

@Entity(
    tableName = "bills",
    foreignKeys = [
        ForeignKey(
            entity = CustomerEntity::class,
            parentColumns = ["customer_id"],
            childColumns = ["customer_id"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [Index(value = ["bill_no"], unique = true), Index("customer_id"), Index("status"), Index("created_at")],
)
data class BillEntity(
    @PrimaryKey @ColumnInfo(name = "bill_id") val billId: String,
    @ColumnInfo(name = "bill_no") val billNo: Int,
    @ColumnInfo(name = "customer_id") val customerId: String?,
    val mode: String,
    val subtotal: Int,
    val discount: Int,
    val total: Int,
    @ColumnInfo(name = "cash_amt") val cashAmt: Int,
    @ColumnInfo(name = "upi_amt") val upiAmt: Int,
    @ColumnInfo(name = "udhaar_amt") val udhaarAmt: Int,
    @ColumnInfo(name = "returned_total") val returnedTotal: Int,
    @ColumnInfo(name = "due_date_epoch") val dueDateEpoch: Long?,
    val status: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "bill_items",
    foreignKeys = [
        ForeignKey(
            entity = BillEntity::class,
            parentColumns = ["bill_id"],
            childColumns = ["bill_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bill_id"), Index("item_id")],
)
data class BillItemEntity(
    @PrimaryKey @ColumnInfo(name = "bill_item_id") val billItemId: String,
    @ColumnInfo(name = "bill_id") val billId: String,
    @ColumnInfo(name = "item_id") val itemId: String?,
    @ColumnInfo(name = "item_name") val itemName: String,
    val mrp: Int?,
    val rate: Int,
    val qty: Int,
    @ColumnInfo(name = "returned_qty") val returnedQty: Int,
    @ColumnInfo(name = "icon_key") val iconKey: String? = null,
    @ColumnInfo(name = "local_image_path") val localImagePath: String? = null,
    @ColumnInfo(name = "image_url") val imageUrl: String? = null,
)

@Entity(
    tableName = "payment_transactions",
    foreignKeys = [
        ForeignKey(
            entity = BillEntity::class,
            parentColumns = ["bill_id"],
            childColumns = ["bill_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bill_id"), Index("customer_id"), Index("mode")],
)
data class PaymentTransactionEntity(
    @PrimaryKey @ColumnInfo(name = "payment_id") val paymentId: String,
    @ColumnInfo(name = "bill_id") val billId: String,
    @ColumnInfo(name = "customer_id") val customerId: String?,
    val mode: String,
    val direction: String,
    val amount: Int,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(
    tableName = "reminder_logs",
    foreignKeys = [
        ForeignKey(
            entity = BillEntity::class,
            parentColumns = ["bill_id"],
            childColumns = ["bill_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bill_id"), Index("customer_id")],
)
data class ReminderLogEntity(
    @PrimaryKey @ColumnInfo(name = "reminder_id") val reminderId: String,
    @ColumnInfo(name = "bill_id") val billId: String,
    @ColumnInfo(name = "customer_id") val customerId: String?,
    val channel: String,
    @ColumnInfo(name = "sent_at") val sentAt: Long,
)

@Entity(
    tableName = "bill_returns",
    foreignKeys = [
        ForeignKey(
            entity = BillEntity::class,
            parentColumns = ["bill_id"],
            childColumns = ["bill_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bill_id")],
)
data class BillReturnEntity(
    @PrimaryKey @ColumnInfo(name = "return_id") val returnId: String,
    @ColumnInfo(name = "bill_id") val billId: String,
    @ColumnInfo(name = "refund_mode") val refundMode: String,
    @ColumnInfo(name = "refund_amt") val refundAmt: Int,
    @ColumnInfo(name = "items_json") val itemsJson: String,
    @ColumnInfo(name = "created_at") val createdAt: Long,
)

@Entity(tableName = "app_settings")
data class AppSettingEntity(
    @PrimaryKey @ColumnInfo(name = "setting_key") val settingKey: String,
    @ColumnInfo(name = "setting_value") val settingValue: String,
)

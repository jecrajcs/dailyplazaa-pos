package com.dailyplazaa.pos.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.dailyplazaa.pos.core.database.dao.AppSettingsDao
import com.dailyplazaa.pos.core.database.dao.BillDao
import com.dailyplazaa.pos.core.database.dao.BillReturnDao
import com.dailyplazaa.pos.core.database.dao.CatalogDao
import com.dailyplazaa.pos.core.database.dao.CustomerDao
import com.dailyplazaa.pos.core.database.dao.PaymentLedgerDao
import com.dailyplazaa.pos.core.database.dao.ReminderDao
import com.dailyplazaa.pos.core.database.dao.ShopDao
import com.dailyplazaa.pos.core.database.entity.AppSettingEntity
import com.dailyplazaa.pos.core.database.entity.BillEntity
import com.dailyplazaa.pos.core.database.entity.BillItemEntity
import com.dailyplazaa.pos.core.database.entity.BillReturnEntity
import com.dailyplazaa.pos.core.database.entity.CatalogItemEntity
import com.dailyplazaa.pos.core.database.entity.CustomerEntity
import com.dailyplazaa.pos.core.database.entity.PaymentTransactionEntity
import com.dailyplazaa.pos.core.database.entity.ReminderLogEntity
import com.dailyplazaa.pos.core.database.entity.ShopEntity

@Database(
    entities = [
        ShopEntity::class,
        CatalogItemEntity::class,
        CustomerEntity::class,
        BillEntity::class,
        BillItemEntity::class,
        PaymentTransactionEntity::class,
        ReminderLogEntity::class,
        BillReturnEntity::class,
        AppSettingEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class DailyPlazaPosDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao
    abstract fun catalogDao(): CatalogDao
    abstract fun customerDao(): CustomerDao
    abstract fun billDao(): BillDao
    abstract fun paymentLedgerDao(): PaymentLedgerDao
    abstract fun reminderDao(): ReminderDao
    abstract fun billReturnDao(): BillReturnDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        const val DB_NAME = "dailyplazaa_pos.db"
        const val SCHEMA_VERSION = 2

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `catalog_items` ADD COLUMN `image_url` TEXT")
                db.execSQL("ALTER TABLE `catalog_items` ADD COLUMN `local_image_path` TEXT")
                db.execSQL("ALTER TABLE `catalog_items` ADD COLUMN `image_source` TEXT")
                db.execSQL("ALTER TABLE `bill_items` ADD COLUMN `icon_key` TEXT")
                db.execSQL("ALTER TABLE `bill_items` ADD COLUMN `local_image_path` TEXT")
                db.execSQL("ALTER TABLE `bill_items` ADD COLUMN `image_url` TEXT")
            }
        }
    }
}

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
import com.dailyplazaa.pos.core.database.entity.AppSettingEntity
import com.dailyplazaa.pos.core.database.entity.BillEntity
import com.dailyplazaa.pos.core.database.entity.BillItemEntity
import com.dailyplazaa.pos.core.database.entity.BillReturnEntity
import com.dailyplazaa.pos.core.database.entity.CatalogItemEntity
import com.dailyplazaa.pos.core.database.entity.CustomerEntity
import com.dailyplazaa.pos.core.database.entity.PaymentTransactionEntity
import com.dailyplazaa.pos.core.database.entity.ReminderLogEntity
import com.dailyplazaa.pos.core.database.entity.ShopEntity
import com.dailyplazaa.pos.core.database.dao.ReminderDao
import com.dailyplazaa.pos.core.database.dao.ShopDao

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
    version = 5,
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
        const val SCHEMA_VERSION = 5

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Recreate shops table with structured PartyAddress columns while preserving existing data.
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `shops_new` (
                        `shop_id` TEXT NOT NULL,
                        `name_hi` TEXT NOT NULL,
                        `name_en` TEXT NOT NULL,
                        `address_line1` TEXT NOT NULL DEFAULT '',
                        `address_line2` TEXT NOT NULL DEFAULT '',
                        `address_landmark` TEXT NOT NULL DEFAULT '',
                        `address_city` TEXT NOT NULL DEFAULT '',
                        `address_state` TEXT NOT NULL DEFAULT '',
                        `address_pincode` TEXT NOT NULL DEFAULT '',
                        `phone` TEXT NOT NULL,
                        `photo_path` TEXT,
                        `is_registered` INTEGER NOT NULL,
                        `pending_edit_approval` INTEGER NOT NULL,
                        PRIMARY KEY(`shop_id`)
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    INSERT INTO `shops_new` (
                        `shop_id`, `name_hi`, `name_en`,
                        `address_line1`, `address_line2`, `address_landmark`,
                        `address_city`, `address_state`, `address_pincode`,
                        `phone`, `photo_path`, `is_registered`, `pending_edit_approval`
                    )
                    SELECT
                        `shop_id`, `name_hi`, `name_en`,
                        `colony`, '', '',
                        CASE
                            WHEN instr(`city_state`, ',') > 0 THEN trim(substr(`city_state`, 1, instr(`city_state`, ',') - 1))
                            ELSE trim(`city_state`)
                        END,
                        CASE
                            WHEN instr(`city_state`, ',') > 0 THEN trim(substr(`city_state`, instr(`city_state`, ',') + 1))
                            ELSE ''
                        END,
                        `pincode`,
                        `phone`, `photo_path`, `is_registered`, `pending_edit_approval`
                    FROM `shops`
                    """.trimIndent(),
                )
                db.execSQL("DROP TABLE `shops`")
                db.execSQL("ALTER TABLE `shops_new` RENAME TO `shops`")

                // Add structured PartyAddress columns to customers table.
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `address_line1` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `address_line2` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `address_landmark` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `address_city` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `address_state` TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `address_pincode` TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `catalog_items` ADD COLUMN `brand` TEXT")
                db.execSQL("ALTER TABLE `catalog_items` ADD COLUMN `category` TEXT")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `shops` ADD COLUMN `latitude` REAL")
                db.execSQL("ALTER TABLE `shops` ADD COLUMN `longitude` REAL")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `last_visit_at` INTEGER")
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `is_verified` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `customers` ADD COLUMN `verified_at` INTEGER")
            }
        }
    }
}

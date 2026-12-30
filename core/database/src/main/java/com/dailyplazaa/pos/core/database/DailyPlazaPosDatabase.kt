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
    version = 3,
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
        const val SCHEMA_VERSION = 3

        private fun ensureColumn(
            db: SupportSQLiteDatabase,
            table: String,
            column: String,
            definition: String,
        ) {
            val exists = db.query("PRAGMA table_info(`$table`)").use { cursor ->
                val nameIdx = cursor.getColumnIndex("name")
                var found = false
                while (cursor.moveToNext()) {
                    if (nameIdx >= 0 && cursor.getString(nameIdx) == column) {
                        found = true
                        break
                    }
                }
                found
            }
            if (!exists) {
                db.execSQL("ALTER TABLE `$table` ADD COLUMN `$column` $definition")
            }
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureColumn(db, "catalog_items", "image_url", "TEXT")
                ensureColumn(db, "catalog_items", "local_image_path", "TEXT")
                ensureColumn(db, "catalog_items", "image_source", "TEXT")
                ensureColumn(db, "bill_items", "icon_key", "TEXT")
                ensureColumn(db, "bill_items", "local_image_path", "TEXT")
                ensureColumn(db, "bill_items", "image_url", "TEXT")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                ensureColumn(db, "catalog_items", "image_url", "TEXT")
                ensureColumn(db, "catalog_items", "local_image_path", "TEXT")
                ensureColumn(db, "catalog_items", "image_source", "TEXT")
                ensureColumn(db, "bill_items", "icon_key", "TEXT")
                ensureColumn(db, "bill_items", "local_image_path", "TEXT")
                ensureColumn(db, "bill_items", "image_url", "TEXT")
            }
        }
    }
}

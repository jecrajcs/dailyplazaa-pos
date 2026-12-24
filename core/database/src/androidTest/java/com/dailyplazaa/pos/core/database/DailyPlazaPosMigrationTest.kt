package com.dailyplazaa.pos.core.database

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies the clean pre-launch v1 schema baseline.
 *
 * Schema policy:
 * - Exported `schemas/<version>.json` files are used ONLY at compile/test time (0 bytes in APK/AAB).
 * - Once Play Store production launches with `v1`, keep `1.json` locked forever and add a
 *   `MIGRATION_1_2` test here on the first production schema bump.
 */
@RunWith(AndroidJUnit4::class)
class DailyPlazaPosMigrationTest {

    private val testDb = "dailyplazaa_pos_migration_test.db"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        DailyPlazaPosDatabase::class.java,
    )

    @Test
    fun createV1Baseline_acceptsShopAndCustomerRows() {
        val db = helper.createDatabase(testDb, DailyPlazaPosDatabase.SCHEMA_VERSION)
        db.execSQL(
            """
            INSERT INTO `shops` (
                `shop_id`, `name_hi`, `name_en`, `phone`, `photo_path`,
                `is_registered`, `pending_edit_approval`, `latitude`, `longitude`,
                `address_line1`, `address_line2`, `address_landmark`,
                `address_city`, `address_state`, `address_pincode`
            ) VALUES (
                'shop-1', 'टेस्ट दुकान', 'Test Shop', '9876543210', NULL,
                1, 0, NULL, NULL,
                'Lashkar', '', '',
                'Gwalior', 'Madhya Pradesh', '474001'
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            INSERT INTO `customers` (
                `customer_id`, `shop_id`, `name`, `phone`, `role`, `age_group`, `created_at`,
                `last_visit_at`, `is_verified`, `verified_at`,
                `address_line1`, `address_line2`, `address_landmark`,
                `address_city`, `address_state`, `address_pincode`
            ) VALUES (
                'cust-1', 'shop-1', 'Ramesh', '9999900000', 'regular', 'adult', 1700000000000,
                NULL, 0, NULL,
                '', '', '',
                '', '', ''
            )
            """.trimIndent(),
        )

        db.query("SELECT `address_line1`, `address_city`, `address_state`, `address_pincode` FROM `shops` WHERE `shop_id` = 'shop-1'").use { cursor ->
            assertTrue("Shop row missing", cursor.moveToFirst())
            assertEquals("Lashkar", cursor.getString(0))
            assertEquals("Gwalior", cursor.getString(1))
            assertEquals("Madhya Pradesh", cursor.getString(2))
            assertEquals("474001", cursor.getString(3))
        }

        db.query("SELECT `name`, `is_verified`, `address_line1` FROM `customers` WHERE `customer_id` = 'cust-1'").use { cursor ->
            assertTrue("Customer row missing", cursor.moveToFirst())
            assertEquals("Ramesh", cursor.getString(0))
            assertEquals(0, cursor.getInt(1))
            assertEquals("", cursor.getString(2))
        }
        db.close()
    }
}

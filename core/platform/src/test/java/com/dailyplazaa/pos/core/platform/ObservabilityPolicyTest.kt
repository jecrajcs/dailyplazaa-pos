package com.dailyplazaa.pos.core.platform

import com.dailyplazaa.pos.core.platform.observability.FirebaseCrashlyticsAdapter
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ObservabilityPolicyTest {

    @Test
    fun crashlyticsAllowedKeysExcludeAllPiiFields() {
        val allowed = FirebaseCrashlyticsAdapter.ALLOWED_CUSTOM_KEYS
        assertTrue(allowed.contains("app_version"))
        assertTrue(allowed.contains("language"))
        assertTrue(allowed.contains("db_schema_version"))
        assertTrue(allowed.contains("shop_registered"))
        assertTrue(allowed.contains("payment_mode"))
        assertTrue(allowed.contains("is_partial_settlement"))

        assertFalse(allowed.contains("customer_name"))
        assertFalse(allowed.contains("phone"))
        assertFalse(allowed.contains("address"))
        assertFalse(allowed.contains("amount"))
        assertFalse(allowed.contains("total"))
    }
}

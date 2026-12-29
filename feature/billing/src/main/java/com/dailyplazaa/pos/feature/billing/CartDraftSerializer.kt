package com.dailyplazaa.pos.feature.billing

import com.dailyplazaa.pos.core.domain.model.CartItem
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal data class CartDraftSnapshot(
    val cart: List<CartItem>,
    val discount: Int,
    val selectedCustomerId: String?,
)

/**
 * Forward- and backward-compatible JSON serializer for the active in-progress Billing cart.
 * Uses Android's built-in org.json (no reflection/R8 issues) and defensive field defaults so
 * future app updates adding or removing Billing fields never wipe or crash an in-progress bill.
 */
internal object CartDraftSerializer {
    const val SETTING_KEY = "active_cart_draft_v1"
    private const val CURRENT_SCHEMA_VERSION = 1

    fun encode(
        cart: List<CartItem>,
        discount: Int,
        selectedCustomerId: String?,
    ): String {
        val root = JSONObject()
        root.put("schemaVersion", CURRENT_SCHEMA_VERSION)
        root.put("updatedAtEpochMs", System.currentTimeMillis())
        root.put("discount", discount.coerceAtLeast(0))
        if (!selectedCustomerId.isNullOrBlank()) {
            root.put("selectedCustomerId", selectedCustomerId)
        } else {
            root.put("selectedCustomerId", JSONObject.NULL)
        }
        val itemsArr = JSONArray()
        cart.forEach { item ->
            val obj = JSONObject()
            obj.put("lineId", item.lineId)
            obj.put("itemId", item.itemId ?: JSONObject.NULL)
            obj.put("name", item.name)
            obj.put("variant", item.variant ?: JSONObject.NULL)
            obj.put("mrp", item.mrp ?: JSONObject.NULL)
            obj.put("rate", item.rate)
            obj.put("qty", item.qty)
            obj.put("brand", item.brand ?: JSONObject.NULL)
            obj.put("category", item.category ?: JSONObject.NULL)
            obj.put("iconKey", item.iconKey)
            obj.put("imageUrl", item.imageUrl ?: JSONObject.NULL)
            obj.put("localImagePath", item.localImagePath ?: JSONObject.NULL)
            itemsArr.put(obj)
        }
        root.put("items", itemsArr)
        return root.toString()
    }

    /**
     * Decodes a persisted draft JSON string defensively.
     * Returns null ONLY if the root JSON itself is unparseable (callers should preserve storage
     * on null rather than overwriting). Unknown keys are ignored and corrupt individual items
     * are skipped without discarding the rest of the cart.
     */
    fun decode(rawJson: String): CartDraftSnapshot? {
        if (rawJson.isBlank()) return null
        return try {
            val root = JSONObject(rawJson)
            val itemsArr = root.optJSONArray("items") ?: JSONArray()
            val parsedItems = mutableListOf<CartItem>()
            for (i in 0 until itemsArr.length()) {
                val obj = itemsArr.optJSONObject(i) ?: continue
                val item = parseCartItemOrNull(obj) ?: continue
                parsedItems.add(item)
            }
            val subtotal = parsedItems.sumOf { it.lineSubtotal }
            val rawDiscount = root.optInt("discount", 0).coerceAtLeast(0)
            val clampedDiscount = if (parsedItems.isEmpty()) 0 else rawDiscount.coerceAtMost(subtotal)
            val customerId = root.optNullableString("selectedCustomerId")
            CartDraftSnapshot(
                cart = parsedItems,
                discount = clampedDiscount,
                selectedCustomerId = customerId,
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun parseCartItemOrNull(obj: JSONObject): CartItem? {
        return try {
            val name = obj.optNullableString("name") ?: return null
            val rate = obj.optInt("rate", -1)
            val qty = obj.optInt("qty", 1)
            if (rate < 0 || qty < 1) return null
            val lineId = obj.optNullableString("lineId") ?: UUID.randomUUID().toString()
            val iconKey = obj.optNullableString("iconKey") ?: "box"
            val mrp = obj.optNullableInt("mrp")?.takeIf { it >= 0 }
            CartItem(
                lineId = lineId,
                itemId = obj.optNullableString("itemId"),
                name = name,
                variant = obj.optNullableString("variant"),
                mrp = mrp,
                rate = rate,
                qty = qty,
                brand = obj.optNullableString("brand"),
                category = obj.optNullableString("category"),
                iconKey = iconKey,
                imageUrl = obj.optNullableString("imageUrl"),
                localImagePath = obj.optNullableString("localImagePath"),
            )
        } catch (_: Throwable) {
            null
        }
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        return optString(key, "").trim().takeIf { it.isNotEmpty() }
    }

    private fun JSONObject.optNullableInt(key: String): Int? {
        if (!has(key) || isNull(key)) return null
        return when (val raw = opt(key)) {
            is Number -> raw.toInt()
            is String -> raw.trim().toIntOrNull()
            else -> null
        }
    }
}

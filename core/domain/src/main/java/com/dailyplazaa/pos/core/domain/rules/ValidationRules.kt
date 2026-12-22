package com.dailyplazaa.pos.core.domain.rules

object ValidationRules {
    private val phoneRegex = Regex("^[6-9]\\d{9}$")

    fun isValidQuantity(qty: Int): Boolean = qty >= 1

    fun isValidIntegerPrice(input: String): Int? {
        val cleaned = input.trim().removePrefix("₹").trim()
        if (cleaned.isEmpty() || !cleaned.all { it.isDigit() }) return null
        val parsed = cleaned.toIntOrNull() ?: return null
        return if (parsed > 0) parsed else null
    }

    fun isValidIndianMobile(phone: String): Boolean {
        val digits = phone.filter { it.isDigit() }.takeLast(10)
        return phoneRegex.matches(digits)
    }

    fun normalizePhone(phone: String): String =
        phone.filter { it.isDigit() }.takeLast(10)

    fun isValidPurchaseRate(buyRate: Int, sellRate: Int): Boolean =
        buyRate in 1..sellRate

    fun isValidPincode(pincode: String): Boolean =
        pincode.length == 6 && pincode.all { it.isDigit() }

    /**
     * Rejects fractional Kirana UOMs to strictly enforce piece-based retail.
     */
    fun containsBlockedUom(text: String): Boolean {
        val lower = text.lowercase()
        val blocked = Regex("\\b(kg|g|gm|gram|ml|l|ltr|litre|liter)\\b")
        return blocked.containsMatchIn(lower)
    }

    /**
     * Normalizes item category/spec separators ("Modular - 1M", "Modular, 1M", "B22 / White")
     * into consistent dot-separated form ("Modular • 1M", "B22 • White").
     */
    fun formatVariantSpec(raw: String?): String? {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isEmpty()) return null
        val normalized = trimmed
            .split(Regex("""\s*(?:•|\||,|\s-\s|\s/\s)\s*"""))
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .joinToString(" • ")
        return normalized.ifBlank { null }
    }
}

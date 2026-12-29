package com.dailyplazaa.pos.core.domain.ports

data class BarcodeProductSuggestion(
    val barcode: String,
    val displayName: String,
    val brand: String? = null,
    val packSize: String? = null,
    val category: String? = null,
    val imageUrl: String? = null,
    val source: String = "open_food_facts",
)

sealed interface BarcodeLookupOutcome {
    data class Found(val suggestion: BarcodeProductSuggestion) : BarcodeLookupOutcome
    data class Miss(val reason: String) : BarcodeLookupOutcome
}

interface BarcodeProductLookupPort {
    suspend fun lookup(barcode: String): BarcodeLookupOutcome
}

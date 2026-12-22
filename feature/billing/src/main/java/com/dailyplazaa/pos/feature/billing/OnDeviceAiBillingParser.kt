package com.dailyplazaa.pos.feature.billing

import com.dailyplazaa.pos.core.domain.model.CartItem
import com.dailyplazaa.pos.core.domain.model.CatalogItem
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.prompt.Generation
import com.google.mlkit.genai.prompt.GenerativeModel
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray

enum class VoiceParserCapability {
    AI_READY,
    AI_DOWNLOADABLE,
    AI_PREPARING,
    QUICK_SMART,
}

enum class VoiceParserEngine {
    SMART_AI,
    LOCAL,
}

/**
 * On-device AI voice-to-bill parser backed by Android's built-in on-device model.
 * Stateless: reads the existing in-memory catalog as lightweight context without
 * creating any extra database tables or storing raw transcripts.
 */
class OnDeviceAiBillingParser {
    private var model: GenerativeModel? = null

    private fun getOrCreateModel(): GenerativeModel {
        val existing = model
        if (existing != null) return existing
        return Generation.getClient().also { model = it }
    }

    suspend fun checkCapability(): VoiceParserCapability = withContext(Dispatchers.IO) {
        try {
            when (getOrCreateModel().checkStatus()) {
                FeatureStatus.AVAILABLE -> VoiceParserCapability.AI_READY
                FeatureStatus.DOWNLOADABLE -> VoiceParserCapability.AI_DOWNLOADABLE
                FeatureStatus.DOWNLOADING -> VoiceParserCapability.AI_PREPARING
                else -> VoiceParserCapability.QUICK_SMART
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            VoiceParserCapability.QUICK_SMART
        }
    }

    /** Only invoked after explicit user consent from the Voice Sheet info banner. */
    suspend fun downloadModelWithUserConsent(): VoiceParserCapability = withContext(Dispatchers.IO) {
        try {
            val client = getOrCreateModel()
            val status = client.checkStatus()
            if (status == FeatureStatus.AVAILABLE) return@withContext VoiceParserCapability.AI_READY
            if (status == FeatureStatus.DOWNLOADABLE || status == FeatureStatus.DOWNLOADING) {
                runCatching { client.download().collect { /* wait for user-requested download */ } }
                return@withContext when (client.checkStatus()) {
                    FeatureStatus.AVAILABLE -> VoiceParserCapability.AI_READY
                    FeatureStatus.DOWNLOADING -> VoiceParserCapability.AI_PREPARING
                    FeatureStatus.DOWNLOADABLE -> VoiceParserCapability.AI_DOWNLOADABLE
                    else -> VoiceParserCapability.QUICK_SMART
                }
            }
            VoiceParserCapability.QUICK_SMART
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            VoiceParserCapability.QUICK_SMART
        }
    }

    suspend fun parseSpokenText(
        spokenText: String,
        catalog: List<CatalogItem>,
    ): List<CartItem> = withContext(Dispatchers.IO) {
        val clean = spokenText.trim()
        if (clean.isEmpty()) return@withContext emptyList()
        try {
            val client = getOrCreateModel()
            if (client.checkStatus() != FeatureStatus.AVAILABLE) return@withContext emptyList()

            val catalogHint = catalog
                .take(40)
                .joinToString("; ") { item ->
                    val parts = listOfNotNull(
                        item.name,
                        item.variant?.takeIf { it.isNotBlank() },
                        item.brand?.takeIf { it.isNotBlank() },
                        "₹${item.rate}",
                    )
                    parts.joinToString(" ")
                }

            val prompt = buildString {
                appendLine("Extract retail bill items from Indian Hindi/Hinglish/English speech.")
                appendLine("Reply ONLY with a valid JSON array. No markdown, no explanation.")
                appendLine("Schema: [{\"name\":\"string\",\"variant\":\"string or empty\",\"brand\":\"string or empty\",\"category\":\"string or empty\",\"rate\":integer_per_unit_inr,\"qty\":integer_min_1}]")
                appendLine("Rules:")
                appendLine("- Split multiple items or color/size variants into separate objects.")
                appendLine("- If price is missing, set rate to 0.")
                appendLine("- Keep item names concise and clean (no filler words like rupaye, ka, ki, ke, add, jodo).")
                if (catalogHint.isNotBlank()) {
                    appendLine("Shop catalog reference: $catalogHint")
                }
                append("Spoken text: ")
                append(clean)
            }

            val response = withTimeoutOrNull(8_000L) {
                client.generateContent(prompt)
            } ?: return@withContext emptyList()

            val rawOutput = response.candidates.firstOrNull()?.text.orEmpty()
            decodeItemsFromJson(rawOutput, catalog)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Throwable) {
            emptyList()
        }
    }

    fun close() {
        runCatching { model?.close() }
        model = null
    }

    private fun decodeItemsFromJson(rawOutput: String, catalog: List<CatalogItem>): List<CartItem> {
        val cleaned = rawOutput
            .replace("```json", "", ignoreCase = true)
            .replace("```", "")
            .trim()
        val start = cleaned.indexOf('[')
        val end = cleaned.lastIndexOf(']')
        if (start < 0 || end <= start) return emptyList()

        val jsonSlice = cleaned.substring(start, end + 1)
        val arr = runCatching { JSONArray(jsonSlice) }.getOrNull() ?: return emptyList()

        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val rawName = obj.optString("name").trim()
                if (rawName.isEmpty()) continue
                val variant = obj.optString("variant").trim().ifBlank { null }
                val brand = obj.optString("brand").trim().ifBlank { null }
                val category = obj.optString("category").trim().ifBlank { null }
                val rate = obj.optInt("rate", 0).coerceAtLeast(0)
                val qty = obj.optInt("qty", 1).coerceIn(1, 99)

                val matched = catalog.firstOrNull { c ->
                    c.name.equals(rawName, ignoreCase = true) &&
                        (variant == null || c.variant.equals(variant, ignoreCase = true))
                } ?: catalog.firstOrNull { c -> c.name.equals(rawName, ignoreCase = true) }

                add(
                    CartItem(
                        lineId = UUID.randomUUID().toString(),
                        itemId = matched?.itemId,
                        name = matched?.name ?: rawName.replaceFirstChar { it.uppercase() },
                        variant = variant ?: matched?.variant,
                        mrp = matched?.mrp,
                        rate = if (rate > 0) rate else (matched?.rate ?: 0),
                        qty = qty,
                        brand = brand ?: matched?.brand,
                        category = category ?: matched?.category,
                        iconKey = matched?.iconKey ?: "box",
                    ),
                )
            }
        }
    }
}

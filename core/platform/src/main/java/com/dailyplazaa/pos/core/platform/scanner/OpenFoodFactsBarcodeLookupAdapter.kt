package com.dailyplazaa.pos.core.platform.scanner

import android.util.Log
import com.dailyplazaa.pos.core.designsystem.SupportConfig
import com.dailyplazaa.pos.core.domain.ports.BarcodeLookupOutcome
import com.dailyplazaa.pos.core.domain.ports.BarcodeProductLookupPort
import com.dailyplazaa.pos.core.domain.ports.BarcodeProductSuggestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URL
import java.net.UnknownHostException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OpenFoodFactsBarcodeLookupAdapter @Inject constructor() : BarcodeProductLookupPort {

    override suspend fun lookup(barcode: String): BarcodeLookupOutcome = withContext(Dispatchers.IO) {
        val clean = barcode.trim()
        if (clean.length < 6) {
            return@withContext BarcodeLookupOutcome.Miss("invalid_barcode")
        }
        var conn: HttpURLConnection? = null
        try {
            val endpoint = "https://world.openfoodfacts.org/api/v3/product/$clean.json?fields=product_name,brands,quantity,categories,image_front_small_url,image_front_url"
            conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("User-Agent", "DailyPlazaaPOS/1.0 (${SupportConfig.SUPPORT_EMAIL})")
                setRequestProperty("Accept", "application/json")
            }
            val code = conn.responseCode
            if (code == HttpURLConnection.HTTP_NOT_FOUND) {
                Log.w(TAG, "Barcode miss (not_found): $clean")
                return@withContext BarcodeLookupOutcome.Miss("not_found")
            }
            if (code !in 200..299) {
                Log.w(TAG, "Barcode miss (http_$code): $clean")
                return@withContext BarcodeLookupOutcome.Miss("http_$code")
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(body)
            val product = root.optJSONObject("product")
            val rawName = product?.optString("product_name").orEmpty().trim()
            val brand = product?.optString("brands").orEmpty().trim().substringBefore(",").trim().ifEmpty { null }
            val packSize = product?.optString("quantity").orEmpty().trim().ifEmpty { null }
            val category = product?.optString("categories").orEmpty().trim()
                .substringBefore(",").trim().ifEmpty { null }
            val frontUrl = product?.optString("image_front_url").orEmpty().trim()
                .takeIf { isAllowedImageUrl(it) }
            val smallUrl = product?.optString("image_front_small_url").orEmpty().trim()
                .takeIf { isAllowedImageUrl(it) }
            val imageUrl = frontUrl ?: smallUrl
            if (rawName.isEmpty()) {
                Log.w(TAG, "Barcode miss (empty_name): $clean")
                return@withContext BarcodeLookupOutcome.Miss("empty_name")
            }
            val displayName = buildDisplayName(rawName, brand, packSize)
            BarcodeLookupOutcome.Found(
                BarcodeProductSuggestion(
                    barcode = clean,
                    displayName = displayName,
                    brand = brand,
                    packSize = packSize,
                    category = category,
                    imageUrl = imageUrl,
                ),
            )
        } catch (_: SocketTimeoutException) {
            Log.w(TAG, "Barcode miss (timeout): $clean")
            BarcodeLookupOutcome.Miss("timeout")
        } catch (_: UnknownHostException) {
            Log.w(TAG, "Barcode miss (offline): $clean")
            BarcodeLookupOutcome.Miss("offline")
        } catch (t: Throwable) {
            Log.w(TAG, "Barcode miss (error): $clean - ${t.javaClass.simpleName}")
            BarcodeLookupOutcome.Miss("error")
        } finally {
            conn?.disconnect()
        }
    }

    private fun buildDisplayName(name: String, brand: String?, packSize: String?): String {
        val parts = mutableListOf<String>()
        if (!brand.isNullOrBlank() && !name.contains(brand, ignoreCase = true)) {
            parts.add(brand)
        }
        parts.add(name)
        if (!packSize.isNullOrBlank() && !name.contains(packSize, ignoreCase = true)) {
            parts.add(packSize)
        }
        return parts.joinToString(" ").trim()
    }

    private fun isAllowedImageUrl(raw: String): Boolean {
        if (raw.isEmpty()) return false
        return try {
            val uri = URI(raw)
            val host = uri.host?.lowercase().orEmpty()
            uri.scheme.equals("https", ignoreCase = true) &&
                (host == "openfoodfacts.org" || host.endsWith(".openfoodfacts.org"))
        } catch (_: Throwable) {
            false
        }
    }

    private companion object {
        const val TAG = "BarcodeLookup"
        const val TIMEOUT_MS = 3500
    }
}

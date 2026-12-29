package com.dailyplazaa.pos.core.platform.scanner

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.dailyplazaa.pos.core.designsystem.SupportConfig
import com.dailyplazaa.pos.core.domain.ports.ProductImagePort
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductImageStorageAdapter @Inject constructor(
    @ApplicationContext private val context: Context,
) : ProductImagePort {

    private val imageDir: File
        get() = File(context.filesDir, IMAGE_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

    override suspend fun cacheRemoteThumbnail(key: String, remoteUrl: String): String? =
        withContext(Dispatchers.IO) {
            if (!isAllowedHost(remoteUrl)) {
                Log.w(TAG, "Rejected non-allowlisted image URL: $remoteUrl")
                return@withContext null
            }
            var conn: HttpURLConnection? = null
            try {
                conn = (URL(remoteUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = TIMEOUT_MS
                    readTimeout = TIMEOUT_MS
                    instanceFollowRedirects = false
                    setRequestProperty("User-Agent", "DailyPlazaaPOS/1.0 (${SupportConfig.SUPPORT_EMAIL})")
                }
                if (conn.responseCode !in 200..299) {
                    Log.w(TAG, "Image download HTTP ${conn.responseCode} for $key")
                    return@withContext null
                }
                val contentType = conn.contentType?.substringBefore(";")?.trim()?.lowercase().orEmpty()
                if (contentType !in ALLOWED_MIME_TYPES) {
                    Log.w(TAG, "Rejected image MIME '$contentType' for $key")
                    return@withContext null
                }
                val bytes = readCappedBytes(conn, MAX_REMOTE_BYTES) ?: run {
                    Log.w(TAG, "Rejected oversized image (>${MAX_REMOTE_BYTES}B) for $key")
                    return@withContext null
                }
                if (!hasValidImageMagicBytes(bytes)) {
                    Log.w(TAG, "Rejected spoofed image magic bytes for $key")
                    return@withContext null
                }
                reencodeAndSave(key, bytes)
            } catch (t: Throwable) {
                Log.w(TAG, "Image cache skipped for $key: ${t.javaClass.simpleName}")
                null
            } finally {
                conn?.disconnect()
            }
        }

    override suspend fun saveJpegBytes(key: String, bytes: ByteArray): String? =
        withContext(Dispatchers.IO) {
            if (bytes.isEmpty() || bytes.size > MAX_LOCAL_BYTES) return@withContext null
            try {
                reencodeAndSave(key, bytes)
            } catch (t: Throwable) {
                Log.w(TAG, "Local photo save failed for $key: ${t.javaClass.simpleName}")
                null
            }
        }

    override suspend fun deleteLocalThumbnail(localPath: String?) = withContext(Dispatchers.IO) {
        if (localPath.isNullOrBlank()) return@withContext
        try {
            val file = File(localPath)
            val root = imageDir.canonicalPath
            if (file.exists() && file.canonicalPath.startsWith(root)) {
                file.delete()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Image delete ignored: ${t.javaClass.simpleName}")
        }
    }

    private fun reencodeAndSave(key: String, rawBytes: ByteArray): String? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val sampleSize = computeInSampleSize(bounds.outWidth, bounds.outHeight, MAX_THUMB_PX)
        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts) ?: return null
        val scaled = scaleDownIfNeeded(decoded, MAX_THUMB_PX)
        return try {
            val safeName = key.lowercase().replace(Regex("[^a-z0-9_-]"), "_").take(64).ifEmpty { "item" }
            val outFile = File(imageDir, "${safeName}.jpg")
            FileOutputStream(outFile).use { fos ->
                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
            }
            outFile.absolutePath
        } finally {
            if (scaled !== decoded) decoded.recycle()
            scaled.recycle()
        }
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val maxCurrent = maxOf(bitmap.width, bitmap.height)
        if (maxCurrent <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / maxCurrent.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }

    private fun computeInSampleSize(width: Int, height: Int, reqSize: Int): Int {
        var inSampleSize = 1
        while (width / inSampleSize > reqSize * 2 || height / inSampleSize > reqSize * 2) {
            inSampleSize *= 2
        }
        return inSampleSize
    }

    private fun readCappedBytes(conn: HttpURLConnection, maxBytes: Int): ByteArray? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        conn.inputStream.use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                total += read
                if (total > maxBytes) return null
                out.write(buffer, 0, read)
            }
        }
        return out.toByteArray()
    }

    private fun isAllowedHost(raw: String): Boolean {
        return try {
            val uri = URI(raw)
            val host = uri.host?.lowercase().orEmpty()
            uri.scheme.equals("https", ignoreCase = true) &&
                (host == "openfoodfacts.org" || host.endsWith(".openfoodfacts.org"))
        } catch (_: Throwable) {
            false
        }
    }

    private fun hasValidImageMagicBytes(bytes: ByteArray): Boolean {
        if (bytes.size < 12) return false
        val isJpeg = bytes[0] == 0xFF.toByte() && bytes[1] == 0xD8.toByte() && bytes[2] == 0xFF.toByte()
        val isPng = bytes[0] == 0x89.toByte() && bytes[1] == 0x50.toByte() &&
            bytes[2] == 0x4E.toByte() && bytes[3] == 0x47.toByte()
        val isWebp = bytes[0] == 'R'.code.toByte() && bytes[1] == 'I'.code.toByte() &&
            bytes[2] == 'F'.code.toByte() && bytes[3] == 'F'.code.toByte() &&
            bytes[8] == 'W'.code.toByte() && bytes[9] == 'E'.code.toByte() &&
            bytes[10] == 'B'.code.toByte() && bytes[11] == 'P'.code.toByte()
        return isJpeg || isPng || isWebp
    }

    private companion object {
        const val TAG = "ProductImage"
        const val IMAGE_DIR_NAME = "product_images"
        const val TIMEOUT_MS = 3000
        const val MAX_REMOTE_BYTES = 500 * 1024
        const val MAX_LOCAL_BYTES = 4 * 1024 * 1024
        const val MAX_THUMB_PX = 320
        const val JPEG_QUALITY = 85
        val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")
    }
}

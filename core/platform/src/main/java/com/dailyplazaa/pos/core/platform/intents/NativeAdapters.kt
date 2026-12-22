package com.dailyplazaa.pos.core.platform.intents

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.location.Geocoder
import android.location.LocationManager
import com.dailyplazaa.pos.core.domain.ports.LocationLookupPort
import com.dailyplazaa.pos.core.domain.ports.LocationLookupStatus
import com.dailyplazaa.pos.core.domain.ports.MediaPickerPort
import com.dailyplazaa.pos.core.domain.ports.ResolvedLocation
import com.dailyplazaa.pos.core.domain.ports.ShareExportPort
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Zero-permission native Android intents:
 * - ACTION_DIAL (zero CALL_PHONE)
 * - ACTION_SENDTO smsto: (zero SEND_SMS)
 * - WhatsApp https://wa.me/ deep link
 * - ACTION_SEND text/plain share sheet
 */
@Singleton
class AndroidIntentShareAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : ShareExportPort {

    override fun dialPhone(phone: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    override fun sendSms(phone: String, message: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$phone")).apply {
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    override fun sendWhatsApp(phone: String, message: String): Boolean = runCatching {
        val digits = phone.filter { it.isDigit() }.let {
            if (it.length == 10) "91$it" else it
        }
        val uri = Uri.parse("https://wa.me/$digits?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)

    override fun shareText(title: String, body: String): Boolean = runCatching {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        true
    }.getOrDefault(false)

    override fun openEmailSupport(email: String, subject: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email")).apply {
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
        true
    }.getOrDefault(false)
}

/**
 * Ported from DailyPlazaa MVP `PhotoStorageAdapter` (app-private filesDir, zero storage permission).
 */
@Singleton
class MediaStorageAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : MediaPickerPort {

    private val photosDir: File
        get() = File(context.filesDir, "attachments/shop").apply {
            if (!exists()) mkdirs()
        }

    override fun saveImageFromUri(uriString: String): String? = runCatching {
        val uri = Uri.parse(uriString)
        val fileName = "${UUID.randomUUID()}.jpg"
        val target = File(photosDir, fileName)
        context.contentResolver.openInputStream(uri)?.use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        } ?: return null
        target.absolutePath
    }.getOrNull()
}

/**
 * Ported from DailyPlazaa MVP `LocationAdapter`, strictly using ACCESS_COARSE_LOCATION.
 */
@Singleton
class AndroidLocationAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : LocationLookupPort {

    @Suppress("MissingPermission", "DEPRECATION")
    override suspend fun lookupCurrentArea(): ResolvedLocation = withContext(Dispatchers.IO) {
        withTimeoutOrNull(5000L) {
            runCatching {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                    ?: return@runCatching ResolvedLocation("", "", LocationLookupStatus.GPS_DISABLED)

                val networkOn = runCatching { lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
                val gpsOn = runCatching { lm.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
                if (!networkOn && !gpsOn) {
                    return@runCatching ResolvedLocation("", "", LocationLookupStatus.GPS_DISABLED)
                }

                val loc = (if (networkOn) lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) else null)
                    ?: (if (gpsOn) lm.getLastKnownLocation(LocationManager.GPS_PROVIDER) else null)
                    ?: lm.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER)
                    ?: return@runCatching ResolvedLocation("", "", LocationLookupStatus.TIMEOUT)

                val addr = runCatching {
                    Geocoder(context, Locale.getDefault()).getFromLocation(loc.latitude, loc.longitude, 1)?.firstOrNull()
                }.getOrNull()

                val city = addr?.locality ?: addr?.subAdminArea.orEmpty()
                val state = addr?.adminArea.orEmpty()
                val cityState = listOf(city, state).filter { it.isNotBlank() }.joinToString(", ")
                val pin = addr?.postalCode.orEmpty()
                ResolvedLocation(
                    cityState = cityState.ifBlank { "Gwalior, MP" },
                    pincode = pin.ifBlank { "474001" },
                    status = LocationLookupStatus.CAPTURED,
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                )
            }.getOrElse { err ->
                if (err is SecurityException) {
                    ResolvedLocation("", "", LocationLookupStatus.PERMISSION_DENIED)
                } else {
                    ResolvedLocation("", "", LocationLookupStatus.GPS_DISABLED)
                }
            }
        } ?: ResolvedLocation("", "", LocationLookupStatus.TIMEOUT)
    }
}

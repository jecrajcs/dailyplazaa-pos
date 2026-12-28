package com.dailyplazaa.pos.core.platform.promo

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

internal object PromoStatusNotifier {
    private const val CHANNEL_ID = "dailyplazaa_promo_status"
    private const val CHANNEL_NAME = "App Validity & Review Alerts"
    private const val NOTIFICATION_ID = 4301

    fun notifyApproved(context: Context, approvedExpiryEpochDay: Long) {
        val formatted = formatEpochDay(approvedExpiryEpochDay, context)
        post(
            context = context,
            title = "Validity Extended!",
            body = "Your post was approved. Daily Plazaa POS is unlocked until $formatted.",
        )
    }

    fun notifyRejected(
        context: Context,
        reason: String?,
        rejectionCount: Int,
        isBlocked: Boolean,
    ) {
        val reasonText = reason?.takeIf { it.isNotBlank() } ?: "Please check tags and public link"
        val title = if (isBlocked) {
            "Promo Extension Blocked (3/3)"
        } else {
            "Submission Rejected (Warning $rejectionCount/3)"
        }
        val body = if (isBlocked) {
            "$reasonText. Contact support@dailyplaza.in for help."
        } else {
            "$reasonText. Tap to submit a fresh public post link."
        }
        post(context = context, title = title, body = body)
    }

    private fun post(context: Context, title: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }
        runCatching {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Alerts when your validity extension review is approved or needs action."
            }
            manager.createNotificationChannel(channel)

            val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            val contentIntent = launchIntent?.let {
                PendingIntent.getActivity(
                    context,
                    NOTIFICATION_ID,
                    it,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
            }

            val iconRes = context.applicationInfo.icon.takeIf { it != 0 }
                ?: android.R.drawable.ic_dialog_info

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(iconRes)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setOngoing(true)
                .setAutoCancel(true)
                .apply {
                    if (contentIntent != null) setContentIntent(contentIntent)
                }
                .build()

            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        }
    }

    private fun formatEpochDay(epochDay: Long, context: Context): String {
        val locale = context.resources.configuration.locales[0] ?: Locale.forLanguageTag("en")
        val pattern = if (locale.language.equals("hi", ignoreCase = true)) "d MMMM yyyy" else "d MMM yyyy"
        return LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}

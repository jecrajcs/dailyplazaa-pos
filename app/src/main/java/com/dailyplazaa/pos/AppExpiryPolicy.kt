package com.dailyplazaa.pos

import android.content.Context
import android.util.Log
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

sealed interface StartupGateState {
    data object Checking : StartupGateState
    data object Allowed : StartupGateState
    data class ExpiringSoon(
        val daysRemaining: Long,
        val expiryDateFormatted: String,
    ) : StartupGateState
    data class ForceUpdate(
        val minVersionCode: Long,
        val currentVersionCode: Int,
        val isForceLocked: Boolean,
    ) : StartupGateState
    data class Expired(
        val expiryDateFormatted: String,
        val isYesterday: Boolean = false,
    ) : StartupGateState
}

/**
 * Date-to-date monthly expiry policy (handles 28/29-day February, 30-day, and 31-day months).
 * Example: Jan 31 -> Feb 28/29, Mar 15 -> Apr 15, Aug 24 -> Sep 24.
 */
object AppExpiryPolicy {
    private const val PREFS_NAME = "dailyplazaa_startup_gate_prefs"
    private const val KEY_ANCHOR_EPOCH_DAY = "anchor_epoch_day"
    private const val KEY_EXPIRY_EPOCH_DAY = "expiry_epoch_day"
    private const val KEY_LAST_VERSION_CODE = "last_seen_version_code"
    const val DEFAULT_WARNING_WINDOW_DAYS = 5L

    const val OFFLINE_TIMEOUT_MS = 2000L

    fun evaluate(
        context: Context,
        currentVersionCode: Int,
        minSupportedVersionCode: Long,
        isForceLocked: Boolean,
        remoteAnchorEpochDay: Long,
        warningWindowDays: Long = DEFAULT_WARNING_WINDOW_DAYS,
        today: LocalDate = LocalDate.now(),
    ): StartupGateState {
        if (isForceLocked || minSupportedVersionCode > currentVersionCode.toLong()) {
            return StartupGateState.ForceUpdate(
                minVersionCode = minSupportedVersionCode,
                currentVersionCode = currentVersionCode,
                isForceLocked = isForceLocked,
            )
        }

        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val savedVersion = prefs.getInt(KEY_LAST_VERSION_CODE, -1)
        val savedAnchor = prefs.getLong(KEY_ANCHOR_EPOCH_DAY, -1L)
        val savedExpiry = prefs.getLong(KEY_EXPIRY_EPOCH_DAY, -1L)

        // Reset monthly anchor when a newer remote anchor or newer app version arrives
        val effectiveAnchorDay: Long = when {
            remoteAnchorEpochDay > 0L && remoteAnchorEpochDay != savedAnchor -> remoteAnchorEpochDay
            savedVersion != currentVersionCode || savedExpiry <= 0L -> today.toEpochDay()
            else -> savedAnchor.takeIf { it > 0L } ?: today.toEpochDay()
        }

        val anchorDate = LocalDate.ofEpochDay(effectiveAnchorDay)
        val expiryDate = anchorDate.plusMonths(1)

        if (
            savedVersion != currentVersionCode ||
            savedAnchor != effectiveAnchorDay ||
            savedExpiry != expiryDate.toEpochDay()
        ) {
            prefs.edit()
                .putInt(KEY_LAST_VERSION_CODE, currentVersionCode)
                .putLong(KEY_ANCHOR_EPOCH_DAY, effectiveAnchorDay)
                .putLong(KEY_EXPIRY_EPOCH_DAY, expiryDate.toEpochDay())
                .apply()
        }

        val formattedDate = formatDate(expiryDate, context)
        val daysRemaining = ChronoUnit.DAYS.between(today, expiryDate)
        val effectiveWarningDays = warningWindowDays.coerceAtLeast(0L)
        Log.d(
            "StartupGate",
            "version=$currentVersionCode minSupported=$minSupportedVersionCode forceLocked=$isForceLocked " +
                "anchor=$anchorDate expiry=$expiryDate daysRemaining=$daysRemaining warnDays=$effectiveWarningDays",
        )

        return when {
            daysRemaining < 0L -> StartupGateState.Expired(
                expiryDateFormatted = formattedDate,
                isYesterday = daysRemaining == -1L,
            )
            daysRemaining <= effectiveWarningDays -> StartupGateState.ExpiringSoon(
                daysRemaining = daysRemaining,
                expiryDateFormatted = formattedDate,
            )
            else -> StartupGateState.Allowed
        }
    }

    private fun formatDate(date: LocalDate, context: Context): String {
        val locale = context.resources.configuration.locales[0] ?: Locale.forLanguageTag("hi")
        return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
    }
}

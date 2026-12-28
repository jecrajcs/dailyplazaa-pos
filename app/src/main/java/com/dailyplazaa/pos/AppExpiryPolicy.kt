package com.dailyplazaa.pos

import android.content.Context
import android.util.Log
import com.dailyplazaa.pos.core.domain.config.AppConfig
import com.dailyplazaa.pos.core.domain.config.AppConfigEvaluator
import com.dailyplazaa.pos.core.domain.config.LifecycleDecision
import com.dailyplazaa.pos.core.domain.config.LifecyclePersistedState
import com.dailyplazaa.pos.core.domain.promo.PromoExtensionState
import com.dailyplazaa.pos.core.domain.promo.PromoSubmissionStatus
import java.time.LocalDate
import java.time.format.DateTimeFormatter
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
        val reason: ReadOnlyReason = ReadOnlyReason.FreeUsageEnded(
            endedDateFormatted = expiryDateFormatted,
            isBlocked = false,
            isManualBlock = false,
        ),
    ) : StartupGateState
}

/**
 * Separates APK version deprecation (Play Store update) from free monthly usage expiry
 * (Promo extension / Support), while both share one unified Read-Only Mode across ViewModels.
 */
sealed interface ReadOnlyReason {
    data class FreeUsageEnded(
        val endedDateFormatted: String,
        val isBlocked: Boolean,
        val isManualBlock: Boolean,
    ) : ReadOnlyReason

    data class VersionExpired(
        val expiredDateFormatted: String,
    ) : ReadOnlyReason
}

/**
 * Evaluates app startup lifecycle using the unified [AppConfig] contract:
 * - Per-version expiry & force-update policies
 * - 30-day rolling default for unlisted versions
 * - Monotonic high-water mark (`max_seen_epoch_day`) to prevent clock-rollback bypass
 */
object AppExpiryPolicy {
    private const val PREFS_NAME = "dailyplazaa_startup_gate_prefs"
    private const val KEY_ANCHOR_EPOCH_DAY = "anchor_epoch_day"
    private const val KEY_EXPIRY_EPOCH_DAY = "expiry_epoch_day"
    private const val KEY_LAST_VERSION_CODE = "last_seen_version_code"
    private const val KEY_MAX_SEEN_EPOCH_DAY = "max_seen_epoch_day"

    const val OFFLINE_TIMEOUT_MS = 2000L
    private const val PENDING_OFFLINE_SYNC_LIMIT_DAYS = 7L

    fun currentBaseExpiryEpochDay(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_EXPIRY_EPOCH_DAY, -1L)
    }

    fun evaluate(
        context: Context,
        currentVersionCode: Int,
        appConfig: AppConfig,
        legacyRemoteAnchorEpochDay: Long = 0L,
        today: LocalDate = LocalDate.now(),
        promoState: PromoExtensionState = PromoExtensionState(),
    ): StartupGateState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val persisted = LifecyclePersistedState(
            lastSeenVersionCode = prefs.getInt(KEY_LAST_VERSION_CODE, -1),
            anchorEpochDay = prefs.getLong(KEY_ANCHOR_EPOCH_DAY, -1L),
            expiryEpochDay = prefs.getLong(KEY_EXPIRY_EPOCH_DAY, -1L),
            maxSeenEpochDay = prefs.getLong(KEY_MAX_SEEN_EPOCH_DAY, -1L),
        )

        val evaluation = AppConfigEvaluator.evaluateLifecycle(
            config = appConfig,
            currentVersionCode = currentVersionCode,
            deviceTodayEpochDay = today.toEpochDay(),
            persisted = persisted,
            legacyRemoteAnchorEpochDay = legacyRemoteAnchorEpochDay,
        )

        val updated = evaluation.updatedState
        if (updated != persisted) {
            prefs.edit()
                .putInt(KEY_LAST_VERSION_CODE, updated.lastSeenVersionCode)
                .putLong(KEY_ANCHOR_EPOCH_DAY, updated.anchorEpochDay)
                .putLong(KEY_EXPIRY_EPOCH_DAY, updated.expiryEpochDay)
                .putLong(KEY_MAX_SEEN_EPOCH_DAY, updated.maxSeenEpochDay)
                .apply()
        }

        val effectiveToday = LocalDate.ofEpochDay(evaluation.effectiveTodayEpochDay)
        val expiryDate = updated.expiryEpochDay.takeIf { it > 0L }?.let { LocalDate.ofEpochDay(it) }
        Log.d(
            "StartupGate",
            "version=$currentVersionCode minSupported=${appConfig.lifecycle.minSupportedVersionCode} " +
                "forceLocked=${appConfig.lifecycle.forceLockAll} effectiveToday=$effectiveToday " +
                "expiry=$expiryDate decision=${evaluation.decision}",
        )

        val decision = evaluation.decision
        if (decision is LifecycleDecision.ForceUpdate) {
            return StartupGateState.ForceUpdate(
                minVersionCode = decision.minVersionCode,
                currentVersionCode = decision.currentVersionCode,
                isForceLocked = decision.isForceLocked,
            )
        }

        val effectiveTodayEpochDay = evaluation.effectiveTodayEpochDay
        val approvedExpiry = promoState.approvedExpiryEpochDay ?: -1L
        val effectiveExpiryEpochDay = maxOf(updated.expiryEpochDay, approvedExpiry)
        val daysRemaining = effectiveExpiryEpochDay - effectiveTodayEpochDay
        val warningWindowDays = appConfig.lifecycle.warningWindowDays.coerceAtLeast(0L)

        if (daysRemaining >= 0L) {
            return if (daysRemaining <= warningWindowDays) {
                StartupGateState.ExpiringSoon(
                    daysRemaining = daysRemaining,
                    expiryDateFormatted = formatDate(LocalDate.ofEpochDay(effectiveExpiryEpochDay), context),
                )
            } else {
                StartupGateState.Allowed
            }
        }

        // Expired: allow provisional access while PENDING (0-strike 1st submission, 7-day online sync guard)
        // or during the same calendar day a rejection arrived (never cut off mid-day billing).
        val pendingGraceActive = promoState.status == PromoSubmissionStatus.PENDING &&
            promoState.graceAllowedForPending &&
            !promoState.isBlocked &&
            (effectiveTodayEpochDay - promoState.lastSyncedEpochDay) <= PENDING_OFFLINE_SYNC_LIMIT_DAYS
        val sameDayRejectGrace = promoState.status == PromoSubmissionStatus.REJECTED &&
            promoState.graceAllowedForPending &&
            !promoState.isBlocked &&
            promoState.rejectedEffectiveEpochDay == effectiveTodayEpochDay

        if (pendingGraceActive || sameDayRejectGrace) {
            return StartupGateState.Allowed
        }

        val formattedEnd = formatDate(LocalDate.ofEpochDay(effectiveExpiryEpochDay), context)
        val hasPinnedVersionExpiry = !appConfig.lifecycle.versionPolicies[currentVersionCode]?.expiryDateIso.isNullOrBlank()
        val readOnlyReason = if (hasPinnedVersionExpiry && approvedExpiry < updated.expiryEpochDay) {
            ReadOnlyReason.VersionExpired(expiredDateFormatted = formattedEnd)
        } else {
            ReadOnlyReason.FreeUsageEnded(
                endedDateFormatted = formattedEnd,
                isBlocked = promoState.isBlocked,
                isManualBlock = promoState.isManualBlock,
            )
        }

        return StartupGateState.Expired(
            expiryDateFormatted = formattedEnd,
            isYesterday = daysRemaining == -1L,
            reason = readOnlyReason,
        )
    }

    private fun formatDate(date: LocalDate, context: Context): String {
        val locale = context.resources.configuration.locales[0] ?: Locale.forLanguageTag("hi")
        val pattern = if (locale.language.equals("hi", ignoreCase = true)) "d MMMM yyyy" else "d MMM yyyy"
        return date.format(DateTimeFormatter.ofPattern(pattern, locale))
    }
}

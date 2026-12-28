package com.dailyplazaa.pos

import android.content.Context
import android.util.Log
import com.dailyplazaa.pos.core.domain.config.AppConfig
import com.dailyplazaa.pos.core.domain.config.AppConfigEvaluator
import com.dailyplazaa.pos.core.domain.config.LifecycleDecision
import com.dailyplazaa.pos.core.domain.config.LifecyclePersistedState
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
    ) : StartupGateState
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

    fun evaluate(
        context: Context,
        currentVersionCode: Int,
        appConfig: AppConfig,
        legacyRemoteAnchorEpochDay: Long = 0L,
        today: LocalDate = LocalDate.now(),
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

        return when (val decision = evaluation.decision) {
            LifecycleDecision.Allowed -> StartupGateState.Allowed
            is LifecycleDecision.ForceUpdate -> StartupGateState.ForceUpdate(
                minVersionCode = decision.minVersionCode,
                currentVersionCode = decision.currentVersionCode,
                isForceLocked = decision.isForceLocked,
            )
            is LifecycleDecision.ExpiringSoon -> StartupGateState.ExpiringSoon(
                daysRemaining = decision.daysRemaining,
                expiryDateFormatted = formatDate(LocalDate.ofEpochDay(decision.expiryEpochDay), context),
            )
            is LifecycleDecision.Expired -> StartupGateState.Expired(
                expiryDateFormatted = formatDate(LocalDate.ofEpochDay(decision.expiryEpochDay), context),
                isYesterday = decision.isYesterday,
            )
        }
    }

    private fun formatDate(date: LocalDate, context: Context): String {
        val locale = context.resources.configuration.locales[0] ?: Locale.forLanguageTag("hi")
        return date.format(DateTimeFormatter.ofPattern("d MMM yyyy", locale))
    }
}

package com.dailyplazaa.pos.core.domain.config

import java.time.LocalDate

/**
 * Lean, versioned application configuration contract (schemaVersion = 1).
 * Designed to work identically whether backed by Firebase Remote Config JSON today
 * or a custom backend bootstrap endpoint tomorrow.
 */
data class AppConfig(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val lifecycle: LifecycleConfig = LifecycleConfig(),
    val features: Map<String, FeatureRule> = emptyMap(),
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
        val DEFAULT = AppConfig()
    }
}

data class LifecycleConfig(
    val minSupportedVersionCode: Long = 1L,
    val forceLockAll: Boolean = false,
    val warningWindowDays: Long = 5L,
    val defaultExpiryDays: Long = 30L,
    val versionPolicies: Map<Int, VersionPolicy> = emptyMap(),
)

data class VersionPolicy(
    val expiryDateIso: String? = null,
    val expiryDays: Long? = null,
    val forceUpdate: Boolean = false,
)

data class FeatureRule(
    val enabled: Boolean = false,
    val minVersionCode: Int = 1,
    val maxVersionCode: Int? = null,
    val killSwitch: Boolean = false,
)

data class LifecyclePersistedState(
    val lastSeenVersionCode: Int = -1,
    val anchorEpochDay: Long = -1L,
    val expiryEpochDay: Long = -1L,
    val maxSeenEpochDay: Long = -1L,
)

sealed interface LifecycleDecision {
    data object Allowed : LifecycleDecision
    data class ExpiringSoon(
        val daysRemaining: Long,
        val expiryEpochDay: Long,
    ) : LifecycleDecision

    data class Expired(
        val expiryEpochDay: Long,
        val isYesterday: Boolean = false,
    ) : LifecycleDecision

    data class ForceUpdate(
        val minVersionCode: Long,
        val currentVersionCode: Int,
        val isForceLocked: Boolean,
    ) : LifecycleDecision
}

data class LifecycleEvaluationResult(
    val decision: LifecycleDecision,
    val updatedState: LifecyclePersistedState,
    val effectiveTodayEpochDay: Long,
)

/**
 * Pure Kotlin rule evaluator for [AppConfig].
 * Handles per-version expiry, 30-day rolling default, monotonic clock-tamper defense,
 * and extensible conditional feature flags with zero Android/Firebase dependencies.
 */
object AppConfigEvaluator {

    fun isFeatureEnabled(
        config: AppConfig,
        featureKey: String,
        currentVersionCode: Int,
        defaultValue: Boolean = false,
    ): Boolean {
        val rule = config.features[featureKey] ?: return defaultValue
        if (rule.killSwitch || !rule.enabled) return false
        if (currentVersionCode < rule.minVersionCode) return false
        val maxVersion = rule.maxVersionCode
        if (maxVersion != null && currentVersionCode > maxVersion) return false
        return true
    }

    fun evaluateLifecycle(
        config: AppConfig,
        currentVersionCode: Int,
        deviceTodayEpochDay: Long,
        persisted: LifecyclePersistedState,
        legacyRemoteAnchorEpochDay: Long = 0L,
    ): LifecycleEvaluationResult {
        val lifecycle = config.lifecycle
        val versionPolicy = lifecycle.versionPolicies[currentVersionCode]

        // Monotonic high-water mark: rolling phone clock backwards cannot reduce effectiveToday.
        val effectiveTodayEpochDay = maxOf(deviceTodayEpochDay, persisted.maxSeenEpochDay)

        val isVersionForceLocked = versionPolicy?.forceUpdate == true
        val isHardLocked = lifecycle.forceLockAll || isVersionForceLocked
        if (isHardLocked || lifecycle.minSupportedVersionCode > currentVersionCode.toLong()) {
            val updated = persisted.copy(
                lastSeenVersionCode = currentVersionCode,
                maxSeenEpochDay = effectiveTodayEpochDay,
            )
            return LifecycleEvaluationResult(
                decision = LifecycleDecision.ForceUpdate(
                    minVersionCode = lifecycle.minSupportedVersionCode,
                    currentVersionCode = currentVersionCode,
                    isForceLocked = isHardLocked,
                ),
                updatedState = updated,
                effectiveTodayEpochDay = effectiveTodayEpochDay,
            )
        }

        val pinnedExpiryEpochDay = versionPolicy?.expiryDateIso
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { raw -> runCatching { LocalDate.parse(raw).toEpochDay() }.getOrNull() }

        val effectiveAnchorDay: Long
        val expiryEpochDay: Long

        if (pinnedExpiryEpochDay != null) {
            effectiveAnchorDay = persisted.anchorEpochDay.takeIf {
                it > 0L && persisted.lastSeenVersionCode == currentVersionCode
            } ?: effectiveTodayEpochDay
            expiryEpochDay = pinnedExpiryEpochDay
        } else {
            val rollingDays = (versionPolicy?.expiryDays ?: lifecycle.defaultExpiryDays).coerceAtLeast(1L)
            effectiveAnchorDay = if (persisted.lastSeenVersionCode != currentVersionCode || persisted.expiryEpochDay <= 0L) {
                effectiveTodayEpochDay
            } else {
                val baseAnchor = persisted.anchorEpochDay.takeIf { it > 0L } ?: effectiveTodayEpochDay
                if (legacyRemoteAnchorEpochDay > baseAnchor) legacyRemoteAnchorEpochDay else baseAnchor
            }
            expiryEpochDay = effectiveAnchorDay + rollingDays
        }

        val updatedState = LifecyclePersistedState(
            lastSeenVersionCode = currentVersionCode,
            anchorEpochDay = effectiveAnchorDay,
            expiryEpochDay = expiryEpochDay,
            maxSeenEpochDay = effectiveTodayEpochDay,
        )

        val daysRemaining = expiryEpochDay - effectiveTodayEpochDay
        val effectiveWarningDays = lifecycle.warningWindowDays.coerceAtLeast(0L)

        val decision = when {
            daysRemaining < 0L -> LifecycleDecision.Expired(
                expiryEpochDay = expiryEpochDay,
                isYesterday = daysRemaining == -1L,
            )
            daysRemaining <= effectiveWarningDays -> LifecycleDecision.ExpiringSoon(
                daysRemaining = daysRemaining,
                expiryEpochDay = expiryEpochDay,
            )
            else -> LifecycleDecision.Allowed
        }

        return LifecycleEvaluationResult(
            decision = decision,
            updatedState = updatedState,
            effectiveTodayEpochDay = effectiveTodayEpochDay,
        )
    }
}

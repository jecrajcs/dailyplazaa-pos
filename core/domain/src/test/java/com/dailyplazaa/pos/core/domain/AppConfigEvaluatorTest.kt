package com.dailyplazaa.pos.core.domain

import com.dailyplazaa.pos.core.domain.config.AppConfig
import com.dailyplazaa.pos.core.domain.config.AppConfigEvaluator
import com.dailyplazaa.pos.core.domain.config.FeatureRule
import com.dailyplazaa.pos.core.domain.config.LifecycleConfig
import com.dailyplazaa.pos.core.domain.config.LifecycleDecision
import com.dailyplazaa.pos.core.domain.config.LifecyclePersistedState
import com.dailyplazaa.pos.core.domain.config.VersionPolicy
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class AppConfigEvaluatorTest {

    @Test
    fun defaultConfigSupportsVersion1AndGrants30DayWindow() {
        val today = LocalDate.of(2026, 12, 25).toEpochDay()
        val result = AppConfigEvaluator.evaluateLifecycle(
            config = AppConfig.DEFAULT,
            currentVersionCode = 1,
            deviceTodayEpochDay = today,
            persisted = LifecyclePersistedState(),
        )

        assertTrue(result.decision is LifecycleDecision.Allowed)
        assertEquals(today + 30L, result.updatedState.expiryEpochDay)
        assertEquals(1, result.updatedState.lastSeenVersionCode)
    }

    @Test
    fun expiringVersion4DoesNotAffectVersion5() {
        val config = AppConfig(
            lifecycle = LifecycleConfig(
                minSupportedVersionCode = 1L,
                warningWindowDays = 5L,
                defaultExpiryDays = 30L,
                versionPolicies = mapOf(
                    4 to VersionPolicy(expiryDateIso = "2026-12-20"),
                ),
            ),
        )
        val today = LocalDate.of(2026, 12, 25).toEpochDay()

        val v4 = AppConfigEvaluator.evaluateLifecycle(
            config = config,
            currentVersionCode = 4,
            deviceTodayEpochDay = today,
            persisted = LifecyclePersistedState(),
        )
        val v5 = AppConfigEvaluator.evaluateLifecycle(
            config = config,
            currentVersionCode = 5,
            deviceTodayEpochDay = today,
            persisted = LifecyclePersistedState(),
        )

        assertTrue(v4.decision is LifecycleDecision.Expired)
        assertTrue(v5.decision is LifecycleDecision.Allowed)
        assertEquals(today + 30L, v5.updatedState.expiryEpochDay)
    }

    @Test
    fun perVersionForceUpdateLocksOnlyTargetVersion() {
        val config = AppConfig(
            lifecycle = LifecycleConfig(
                minSupportedVersionCode = 1L,
                versionPolicies = mapOf(
                    4 to VersionPolicy(forceUpdate = true),
                ),
            ),
        )
        val today = LocalDate.of(2026, 12, 25).toEpochDay()

        val v4 = AppConfigEvaluator.evaluateLifecycle(
            config = config,
            currentVersionCode = 4,
            deviceTodayEpochDay = today,
            persisted = LifecyclePersistedState(),
        )
        val v5 = AppConfigEvaluator.evaluateLifecycle(
            config = config,
            currentVersionCode = 5,
            deviceTodayEpochDay = today,
            persisted = LifecyclePersistedState(),
        )

        assertTrue(v4.decision is LifecycleDecision.ForceUpdate)
        assertTrue((v4.decision as LifecycleDecision.ForceUpdate).isForceLocked)
        assertTrue(v5.decision is LifecycleDecision.Allowed)
    }

    @Test
    fun clockRollbackCannotBypassExpiryOrWarning() {
        val installDay = LocalDate.of(2026, 12, 1).toEpochDay()
        val day28 = LocalDate.of(2026, 12, 29).toEpochDay() // 2 days before Dec 31 expiry
        val rolledBackDay = LocalDate.of(2026, 12, 5).toEpochDay()

        val initial = AppConfigEvaluator.evaluateLifecycle(
            config = AppConfig.DEFAULT,
            currentVersionCode = 5,
            deviceTodayEpochDay = installDay,
            persisted = LifecyclePersistedState(),
        )
        assertTrue(initial.decision is LifecycleDecision.Allowed)

        val nearExpiry = AppConfigEvaluator.evaluateLifecycle(
            config = AppConfig.DEFAULT,
            currentVersionCode = 5,
            deviceTodayEpochDay = day28,
            persisted = initial.updatedState,
        )
        assertTrue(nearExpiry.decision is LifecycleDecision.ExpiringSoon)
        assertEquals(day28, nearExpiry.updatedState.maxSeenEpochDay)

        // User rolls device clock backwards to Dec 5: high-water mark keeps effectiveToday at Dec 29.
        val tampered = AppConfigEvaluator.evaluateLifecycle(
            config = AppConfig.DEFAULT,
            currentVersionCode = 5,
            deviceTodayEpochDay = rolledBackDay,
            persisted = nearExpiry.updatedState,
        )
        assertTrue(tampered.decision is LifecycleDecision.ExpiringSoon)
        assertEquals(day28, tampered.effectiveTodayEpochDay)
        assertEquals(day28, tampered.updatedState.maxSeenEpochDay)
    }

    @Test
    fun upgradingFromV4ToV5GrantsFresh30DayWindow() {
        val v4Install = LocalDate.of(2026, 11, 20).toEpochDay()
        val upgradeDay = LocalDate.of(2026, 12, 25).toEpochDay()

        val expiredV4State = LifecyclePersistedState(
            lastSeenVersionCode = 4,
            anchorEpochDay = v4Install,
            expiryEpochDay = v4Install + 30L,
            maxSeenEpochDay = upgradeDay,
        )

        val v5 = AppConfigEvaluator.evaluateLifecycle(
            config = AppConfig.DEFAULT,
            currentVersionCode = 5,
            deviceTodayEpochDay = upgradeDay,
            persisted = expiredV4State,
        )

        assertTrue(v5.decision is LifecycleDecision.Allowed)
        assertEquals(upgradeDay, v5.updatedState.anchorEpochDay)
        assertEquals(upgradeDay + 30L, v5.updatedState.expiryEpochDay)
    }

    @Test
    fun secondLaunchOfV5DoesNotRewindAnchorToOlderLegacyAnchor() {
        val oldLegacyAnchor = LocalDate.of(2026, 12, 8).toEpochDay()
        val today = LocalDate.of(2026, 12, 25).toEpochDay()
        val v4State = LifecyclePersistedState(
            lastSeenVersionCode = 4,
            anchorEpochDay = oldLegacyAnchor,
            expiryEpochDay = oldLegacyAnchor + 30L,
            maxSeenEpochDay = today,
        )

        val launch1 = AppConfigEvaluator.evaluateLifecycle(
            config = AppConfig.DEFAULT,
            currentVersionCode = 5,
            deviceTodayEpochDay = today,
            persisted = v4State,
            legacyRemoteAnchorEpochDay = oldLegacyAnchor,
        )
        assertTrue(launch1.decision is LifecycleDecision.Allowed)
        assertEquals(today + 30L, launch1.updatedState.expiryEpochDay)

        val launch2 = AppConfigEvaluator.evaluateLifecycle(
            config = AppConfig.DEFAULT,
            currentVersionCode = 5,
            deviceTodayEpochDay = today,
            persisted = launch1.updatedState,
            legacyRemoteAnchorEpochDay = oldLegacyAnchor,
        )
        assertTrue(launch2.decision is LifecycleDecision.Allowed)
        assertEquals(today, launch2.updatedState.anchorEpochDay)
        assertEquals(today + 30L, launch2.updatedState.expiryEpochDay)
    }

    @Test
    fun featureRuleEvaluatesMinMaxAndKillSwitch() {
        val config = AppConfig(
            features = mapOf(
                "new_checkout" to FeatureRule(enabled = true, minVersionCode = 5, maxVersionCode = 7),
                "killed_feature" to FeatureRule(enabled = true, minVersionCode = 1, killSwitch = true),
            ),
        )

        assertFalse(AppConfigEvaluator.isFeatureEnabled(config, "new_checkout", currentVersionCode = 4))
        assertTrue(AppConfigEvaluator.isFeatureEnabled(config, "new_checkout", currentVersionCode = 5))
        assertFalse(AppConfigEvaluator.isFeatureEnabled(config, "new_checkout", currentVersionCode = 8))
        assertFalse(AppConfigEvaluator.isFeatureEnabled(config, "killed_feature", currentVersionCode = 5))
        assertTrue(AppConfigEvaluator.isFeatureEnabled(config, "unknown_flag", currentVersionCode = 5, defaultValue = true))
    }
}

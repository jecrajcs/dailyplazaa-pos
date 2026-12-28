package com.dailyplazaa.pos.core.platform.observability

import com.dailyplazaa.pos.core.domain.config.AppConfig
import com.dailyplazaa.pos.core.domain.config.FeatureRule
import com.dailyplazaa.pos.core.domain.config.LifecycleConfig
import com.dailyplazaa.pos.core.domain.config.VersionPolicy
import org.json.JSONObject

/**
 * Strict, forward-compatible parser for `app_config_json`.
 * Returns null on blank or malformed JSON so the adapter safely retains its
 * Last-Known-Good disk cache or falls back to legacy flat Remote Config keys.
 */
internal object AppConfigJsonParser {

    fun parse(rawJson: String?): AppConfig? {
        val trimmed = rawJson?.trim().orEmpty()
        if (trimmed.isEmpty()) return null

        return runCatching {
            val root = JSONObject(trimmed)
            val schemaVersion = root.optInt("schemaVersion", AppConfig.CURRENT_SCHEMA_VERSION)
            if (schemaVersion <= 0) return null

            val lifecycle = parseLifecycle(root.optJSONObject("lifecycle"))
            val features = parseFeatures(root.optJSONObject("features"))

            AppConfig(
                schemaVersion = schemaVersion,
                lifecycle = lifecycle,
                features = features,
            )
        }.getOrNull()
    }

    private fun parseLifecycle(obj: JSONObject?): LifecycleConfig {
        if (obj == null) return LifecycleConfig()
        val defaults = LifecycleConfig()
        val minSupported = obj.optLong("minSupportedVersionCode", defaults.minSupportedVersionCode)
            .coerceAtLeast(1L)
        val forceLockAll = obj.optBoolean("forceLockAll", defaults.forceLockAll)
        val warningWindowDays = obj.optLong("warningWindowDays", defaults.warningWindowDays)
            .coerceAtLeast(0L)
        val defaultExpiryDays = obj.optLong("defaultExpiryDays", defaults.defaultExpiryDays)
            .coerceAtLeast(1L)

        val policiesObj = obj.optJSONObject("versionPolicies")
        val policies = buildMap<Int, VersionPolicy> {
            if (policiesObj != null) {
                val keys = policiesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val versionCode = key.toIntOrNull() ?: continue
                    val policyObj = policiesObj.optJSONObject(key) ?: continue
                    val expiryDateIso = policyObj.optString("expiryDate", "")
                        .trim()
                        .takeIf { it.isNotEmpty() }
                    val expiryDays = if (policyObj.has("expiryDays") && !policyObj.isNull("expiryDays")) {
                        policyObj.optLong("expiryDays", -1L).takeIf { it > 0L }
                    } else {
                        null
                    }
                    val forceUpdate = policyObj.optBoolean("forceUpdate", false)
                    put(
                        versionCode,
                        VersionPolicy(
                            expiryDateIso = expiryDateIso,
                            expiryDays = expiryDays,
                            forceUpdate = forceUpdate,
                        ),
                    )
                }
            }
        }

        return LifecycleConfig(
            minSupportedVersionCode = minSupported,
            forceLockAll = forceLockAll,
            warningWindowDays = warningWindowDays,
            defaultExpiryDays = defaultExpiryDays,
            versionPolicies = policies,
        )
    }

    private fun parseFeatures(obj: JSONObject?): Map<String, FeatureRule> {
        if (obj == null) return emptyMap()
        return buildMap {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val ruleObj = obj.optJSONObject(key) ?: continue
                val enabled = ruleObj.optBoolean("enabled", false)
                val minVersion = ruleObj.optInt("minVersionCode", 1).coerceAtLeast(1)
                val maxVersion = if (ruleObj.has("maxVersionCode") && !ruleObj.isNull("maxVersionCode")) {
                    ruleObj.optInt("maxVersionCode", -1).takeIf { it >= 1 }
                } else {
                    null
                }
                val killSwitch = ruleObj.optBoolean("killSwitch", false)
                put(
                    key,
                    FeatureRule(
                        enabled = enabled,
                        minVersionCode = minVersion,
                        maxVersionCode = maxVersion,
                        killSwitch = killSwitch,
                    ),
                )
            }
        }
    }
}

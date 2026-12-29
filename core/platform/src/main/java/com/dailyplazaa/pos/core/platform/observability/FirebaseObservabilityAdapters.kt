package com.dailyplazaa.pos.core.platform.observability

import android.content.Context
import android.os.Bundle
import com.dailyplazaa.pos.core.domain.ports.AnalyticsPort
import com.dailyplazaa.pos.core.domain.ports.CrashReporterPort
import com.dailyplazaa.pos.core.domain.ports.PerformanceMonitorPort
import com.dailyplazaa.pos.core.domain.config.AppConfig
import com.dailyplazaa.pos.core.domain.config.LifecycleConfig
import com.dailyplazaa.pos.core.domain.ports.RemoteConfigPort
import com.dailyplazaa.pos.core.platform.BuildConfig
import com.dailyplazaa.pos.core.platform.R
import com.google.firebase.FirebaseApp
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.firebase.perf.FirebasePerformance
import android.util.Log
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.remoteConfigSettings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * Ported from Ekjahan Android `FirebaseCrashReporter` with strict PII scrubbing.
 * Only non-PII custom keys are permitted.
 */
@Singleton
class FirebaseCrashlyticsAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : CrashReporterPort {

    private val crashlytics: FirebaseCrashlytics? by lazy {
        if (isFirebaseInitialized(context)) {
            runCatching { FirebaseCrashlytics.getInstance() }.getOrNull()
        } else {
            null
        }
    }

    private var userOptIn: Boolean = true

    override fun setEnabled(enabled: Boolean) {
        userOptIn = enabled
        val active = enabled
        runCatching { crashlytics?.isCrashlyticsCollectionEnabled = active }
    }

    override fun setCustomKey(key: String, value: String) {
        if (!ALLOWED_CUSTOM_KEYS.contains(key)) return
        runCatching { crashlytics?.setCustomKey(key, value.take(64)) }
    }

    override fun recordNonFatal(throwable: Throwable, context: Map<String, String>) {
        if (!userOptIn) return
        val instance = crashlytics ?: return
        context.forEach { (key, value) ->
            if (ALLOWED_CUSTOM_KEYS.contains(key)) {
                runCatching { instance.setCustomKey(key, value.take(64)) }
            }
        }
        runCatching { instance.recordException(throwable) }
    }

    override fun log(message: String) {
        if (!userOptIn) return
        runCatching { crashlytics?.log(message.take(200)) }
    }

    companion object {
        val ALLOWED_CUSTOM_KEYS = setOf(
            "app_version",
            "language",
            "db_schema_version",
            "shop_registered",
            "payment_mode",
            "is_partial_settlement",
        )
    }
}

/**
 * Ported from Ekjahan Android `FirebaseAnalyticsTracker` with strict zero-PII enforcement:
 * never logs customer names, phones, addresses, or rupee amounts.
 */
@Singleton
class FirebaseAnalyticsAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AnalyticsPort {

    private val analytics: FirebaseAnalytics? by lazy {
        if (isFirebaseInitialized(context)) {
            runCatching { FirebaseAnalytics.getInstance(context) }.getOrNull()
        } else {
            null
        }
    }

    override fun logBillSaved(mode: String) {
        logEvent("bill_saved", mapOf("payment_mode" to mode))
    }

    override fun logDueSettled(isPartial: Boolean) {
        logEvent("due_settled", mapOf("is_partial_settlement" to if (isPartial) "true" else "false"))
    }

    override fun logBillVoided() {
        logEvent("bill_voided", emptyMap())
    }

    override fun logShopRegistered() {
        logEvent("shop_registered", emptyMap())
    }

    override fun logBarcodeScanned(found: Boolean) {
        logEvent("barcode_scanned", mapOf("found" to if (found) "true" else "false"))
    }

    override fun logBarcodeLookupResult(barcode: String, hit: Boolean, reason: String) {
        val eventName = if (hit) "barcode_lookup_hit" else "barcode_lookup_miss"
        logEvent(eventName, mapOf("barcode" to barcode.take(32), "reason" to reason.take(32)))
    }

    private fun logEvent(name: String, params: Map<String, String>) {
        if (BuildConfig.DEBUG) return
        val instance = analytics ?: return
        val bundle = if (params.isEmpty()) {
            null
        } else {
            Bundle().apply {
                params.forEach { (k, v) -> putString(k, v) }
            }
        }
        runCatching { instance.logEvent(name, bundle) }
    }
}

@Singleton
class FirebasePerfAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : PerformanceMonitorPort {

    private val perf: FirebasePerformance? by lazy {
        if (isFirebaseInitialized(context)) {
            runCatching { FirebasePerformance.getInstance() }.getOrNull()
        } else {
            null
        }
    }

    override suspend fun <T> trace(name: String, block: suspend () -> T): T {
        val trace = if (!BuildConfig.DEBUG) {
            runCatching { perf?.newTrace(name)?.apply { start() } }.getOrNull()
        } else {
            null
        }
        return try {
            block()
        } finally {
            runCatching { trace?.stop() }
        }
    }
}

@Singleton
class FirebaseRemoteConfigAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : RemoteConfigPort {

    private val remoteConfig: FirebaseRemoteConfig? by lazy {
        if (isFirebaseInitialized(context)) {
            runCatching {
                FirebaseRemoteConfig.getInstance().apply {
                    setConfigSettingsAsync(
                        remoteConfigSettings {
                            // Debug always fetches fresh automatically (no 12h cache).
                            // Production keeps Firebase's 12h cache to stay inside the 100K/day free tier.
                            minimumFetchIntervalInSeconds = if (BuildConfig.DEBUG) 0L else 43_200L
                        },
                    )
                    setDefaultsAsync(R.xml.remote_config_defaults)
                }
            }.getOrNull()
        } else {
            null
        }
    }

    override fun isReturnsV11Enabled(): Boolean =
        runCatching { remoteConfig?.getBoolean("enable_v11_returns") }.getOrNull() ?: false

    override fun isVoiceAiEnabled(): Boolean =
        runCatching { remoteConfig?.getBoolean("enable_v12_voice_ai") }.getOrNull() ?: true

    override fun minSupportedVersionCode(): Long =
        runCatching { remoteConfig?.getLong("min_supported_version_code") }.getOrNull() ?: 1L

    override fun isAppForceLocked(): Boolean =
        runCatching { remoteConfig?.getBoolean("app_force_locked") }.getOrNull() ?: false

    override fun expiryAnchorEpochDay(): Long =
        runCatching { remoteConfig?.getLong("app_expiry_anchor_epoch_day") }.getOrNull() ?: 0L

    override fun expiryWarningWindowDays(): Long =
        runCatching { remoteConfig?.getLong("expiry_warning_window_days") }
            .getOrNull()
            ?.takeIf { it >= 0L }
            ?: 5L

    private val configCachePrefs by lazy {
        context.getSharedPreferences(CONFIG_CACHE_PREFS, Context.MODE_PRIVATE)
    }

    override fun appConfig(): AppConfig {
        val remoteValue = runCatching { remoteConfig?.getValue(KEY_APP_CONFIG_JSON) }.getOrNull()
        if (remoteValue?.source == FirebaseRemoteConfig.VALUE_SOURCE_REMOTE) {
            val rawRemote = remoteValue.asString()
            val parsedRemote = AppConfigJsonParser.parse(rawRemote)
            if (parsedRemote != null) {
                persistLastKnownGoodJson(rawRemote)
                return parsedRemote
            }
            if (rawRemote.isNotBlank() && BuildConfig.DEBUG) {
                Log.w("StartupGate", "Invalid remote app_config_json; falling back to Last-Known-Good cache")
            }
        }

        val cachedRaw = runCatching { configCachePrefs.getString(KEY_LAST_KNOWN_GOOD_JSON, null) }.getOrNull()
        val parsedCached = AppConfigJsonParser.parse(cachedRaw)
        if (parsedCached != null) {
            return parsedCached
        }

        // Backward-compatible fallback to legacy flat keys when app_config_json is unset.
        return AppConfig(
            schemaVersion = AppConfig.CURRENT_SCHEMA_VERSION,
            lifecycle = LifecycleConfig(
                minSupportedVersionCode = minSupportedVersionCode().coerceAtLeast(1L),
                forceLockAll = isAppForceLocked(),
                warningWindowDays = expiryWarningWindowDays().coerceAtLeast(0L),
                defaultExpiryDays = 30L,
            ),
            features = emptyMap(),
        )
    }

    private fun persistLastKnownGoodJson(rawJson: String) {
        runCatching {
            val current = configCachePrefs.getString(KEY_LAST_KNOWN_GOOD_JSON, null)
            if (current != rawJson) {
                configCachePrefs.edit().putString(KEY_LAST_KNOWN_GOOD_JSON, rawJson).apply()
            }
        }
    }

    companion object {
        private const val KEY_APP_CONFIG_JSON = "app_config_json"
        private const val CONFIG_CACHE_PREFS = "dailyplazaa_app_config_cache"
        private const val KEY_LAST_KNOWN_GOOD_JSON = "last_known_good_app_config_json"
    }

    @Volatile
    private var lastFetchOk: Boolean = false

    override fun lastFetchSucceeded(): Boolean = lastFetchOk

    override suspend fun fetchAndActivate(): Boolean {
        val instance = remoteConfig ?: run {
            if (BuildConfig.DEBUG) {
                Log.w("StartupGate", "FirebaseRemoteConfig unavailable (Firebase not initialized)")
            }
            return false
        }
        return suspendCancellableCoroutine { cont ->
            runCatching {
                instance.fetchAndActivate()
                    .addOnSuccessListener { updated ->
                        if (BuildConfig.DEBUG) {
                            Log.d(
                                "StartupGate",
                                "fetchAndActivate ok updated=$updated minVer=${minSupportedVersionCode()} " +
                                    "forceLocked=${isAppForceLocked()} anchor=${expiryAnchorEpochDay()} warnDays=${expiryWarningWindowDays()}",
                            )
                        }
                        lastFetchOk = true
                        if (cont.isActive) cont.resume(updated)
                    }
                    .addOnFailureListener { err ->
                        if (BuildConfig.DEBUG) {
                            Log.w("StartupGate", "fetchAndActivate failed: ${err.javaClass.simpleName}: ${err.message}")
                        }
                        lastFetchOk = false
                        if (cont.isActive) cont.resume(false)
                    }
            }.onFailure { err ->
                if (BuildConfig.DEBUG) {
                    Log.w("StartupGate", "fetchAndActivate threw: ${err.javaClass.simpleName}: ${err.message}")
                }
                lastFetchOk = false
                if (cont.isActive) cont.resume(false)
            }
        }
    }
}

internal fun isFirebaseInitialized(context: Context): Boolean =
    runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

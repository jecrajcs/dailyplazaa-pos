package com.dailyplazaa.pos.core.domain.promo

import java.net.URI
import java.security.MessageDigest
import java.util.Locale

enum class PromoSubmissionStatus {
    NONE,
    PENDING,
    APPROVED,
    REJECTED,
}

data class PromoExtensionState(
    val status: PromoSubmissionStatus = PromoSubmissionStatus.NONE,
    val postUrl: String = "",
    val submittedEpochDay: Long = 0L,
    val baseExpiryEpochDay: Long = 0L,
    val approvedExpiryEpochDay: Long? = null,
    val rejectionCount: Int = 0,
    val rejectionReason: String? = null,
    val isBlocked: Boolean = false,
    val blockSource: String? = null,
    val lastSyncedEpochDay: Long = 0L,
    val graceAllowedForPending: Boolean = false,
    val rejectedEffectiveEpochDay: Long = 0L,
    val unseenNoticeType: String? = null,
) {
    val isManualBlock: Boolean
        get() = isBlocked && (blockSource.equals("MANUAL", ignoreCase = true) || rejectionCount < 3)

    fun isRenewalLocked(
        effectiveExpiryEpochDay: Long,
        todayEpochDay: Long,
        renewalWindowDays: Long,
    ): Boolean {
        if (isBlocked || status != PromoSubmissionStatus.APPROVED) return false
        if (effectiveExpiryEpochDay <= 0L) return false
        val daysRemaining = effectiveExpiryEpochDay - todayEpochDay
        return daysRemaining > renewalWindowDays.coerceAtLeast(0L)
    }
}

sealed interface PromoSubmitResult {
    data class Submitted(val state: PromoExtensionState) : PromoSubmitResult
    data object DuplicateUrl : PromoSubmitResult
    data object InvalidUrl : PromoSubmitResult
    data object UnreachableUrl : PromoSubmitResult
    data object Blocked : PromoSubmitResult
    data object AlreadyPending : PromoSubmitResult
    data class AlreadyExtended(val nextOpenEpochDay: Long) : PromoSubmitResult
    data class Failed(val message: String) : PromoSubmitResult
}

interface PromoExtensionPort {
    fun cachedState(): PromoExtensionState
    suspend fun submitPostUrl(
        rawUrl: String,
        shopName: String,
        baseExpiryEpochDay: Long,
        todayEpochDay: Long,
        renewalWindowDays: Long = 7L,
    ): PromoSubmitResult
    suspend fun syncStatus(
        todayEpochDay: Long,
        postNotificationOnChange: Boolean = false,
    ): PromoExtensionState
    fun markNoticeSeen()
    fun scheduleOvernightSyncIfPending()
    fun cancelOvernightSync()
}

object PromoUrlNormalizer {
    private val TRACKING_PARAM_PREFIXES = listOf("utm_", "fbclid", "igsh", "si", "feature", "pp", "ref", "s")
    private val BLOCKED_ROOT_PATHS = setOf("", "/", "/login", "/home", "/feed", "/explore", "/reels")

    fun isValidSocialVideoUrl(
        rawInput: String,
        validators: List<SocialPostUrlValidator> = DefaultSocialUrlValidators,
    ): Boolean = normalize(rawInput, validators) != null

    fun extractNormalizedHost(normalizedUrl: String): String? {
        return runCatching { URI(normalizedUrl).host?.lowercase(Locale.US) }.getOrNull()
    }

    fun normalize(
        rawInput: String,
        validators: List<SocialPostUrlValidator> = DefaultSocialUrlValidators,
    ): String? {
        val trimmed = rawInput.trim()
        if (trimmed.length < 12 || trimmed.length > 500 || trimmed.any { it.isWhitespace() }) {
            return null
        }
        val withScheme = if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val uri = runCatching { URI(withScheme) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase(Locale.US) ?: return null
        if (scheme != "http" && scheme != "https") return null
        val rawHost = uri.host?.lowercase(Locale.US) ?: return null
        if (!rawHost.contains('.')) return null

        val host = rawHost
            .removePrefix("www.")
            .removePrefix("m.")
            .removePrefix("mobile.")
            .removePrefix("web.")

        val path = (uri.rawPath ?: "").trimEnd('/')
        if (path.lowercase(Locale.US) in BLOCKED_ROOT_PATHS) return null

        val segments = path.split('/').filter { it.isNotBlank() }
        val queryMap = (uri.rawQuery ?: "")
            .split('&')
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx <= 0) null else part.substring(0, idx).lowercase(Locale.US) to part.substring(idx + 1)
            }
            .toMap()

        val validator = validators.firstOrNull { it.supportsHost(host) } ?: return null
        if (!validator.isValidPostPath(path, segments, queryMap)) return null

        val keptQuery = uri.rawQuery
            ?.split('&')
            ?.mapNotNull { part ->
                if (part.isBlank()) return@mapNotNull null
                val key = part.substringBefore('=').lowercase(Locale.US)
                val isTracking = TRACKING_PARAM_PREFIXES.any { prefix ->
                    key == prefix || key.startsWith(prefix)
                }
                if (isTracking) null else part
            }
            ?.sorted()
            ?.joinToString("&")
            ?.takeIf { it.isNotEmpty() }

        return buildString {
            append("https://")
            append(host)
            append(path)
            if (keptQuery != null) {
                append('?')
                append(keptQuery)
            }
        }
    }

    fun sha256Hex(normalizedUrl: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(normalizedUrl.toByteArray(Charsets.UTF_8))
        return digest.joinToString(separator = "") { b -> "%02x".format(b) }
    }
}

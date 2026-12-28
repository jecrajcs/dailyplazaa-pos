package com.dailyplazaa.pos.core.domain.promo

import java.util.Locale

/**
 * Pure domain contract for validating social post/video URL paths per provider (SRP + OCP).
 * Add a new provider by implementing this interface — no existing provider needs modification.
 */
interface SocialPostUrlValidator {
    val providerId: String
    fun supportsHost(host: String): Boolean
    fun isValidPostPath(
        path: String,
        segments: List<String>,
        queryMap: Map<String, String>,
    ): Boolean
}

/**
 * Dependency-inverted contract for live reachability checks per social provider (DIP + OCP).
 * Bound via Hilt @IntoSet so new providers plug in without editing FirebasePromoExtensionAdapter.
 */
interface SocialPostReachabilityVerifier {
    fun supportsHost(host: String): Boolean
    suspend fun verifyReachable(normalizedUrl: String): Boolean
}

object YouTubePostUrlValidator : SocialPostUrlValidator {
    override val providerId: String = "youtube"
    private val HOSTS = setOf("youtube.com", "youtu.be")
    private val PATH_TYPES = setOf("shorts", "live", "embed")

    override fun supportsHost(host: String): Boolean = host in HOSTS

    override fun isValidPostPath(
        path: String,
        segments: List<String>,
        queryMap: Map<String, String>,
    ): Boolean {
        val watchId = queryMap["v"]
        if (path.equals("/watch", ignoreCase = true) && !watchId.isNullOrBlank() && watchId.length >= 6) {
            return true
        }
        if (segments.size >= 2 && segments[0].lowercase(Locale.US) in PATH_TYPES && segments[1].length >= 6) {
            return true
        }
        // Short youtu.be/<videoId> links have a single segment
        return segments.size == 1 && segments[0].length >= 6 && !path.equals("/watch", ignoreCase = true)
    }
}

object InstagramPostUrlValidator : SocialPostUrlValidator {
    override val providerId: String = "instagram"
    private val HOSTS = setOf("instagram.com", "instagr.am")
    private val POST_TYPES = setOf("reel", "reels", "p", "tv", "share")

    override fun supportsHost(host: String): Boolean = host in HOSTS

    override fun isValidPostPath(
        path: String,
        segments: List<String>,
        queryMap: Map<String, String>,
    ): Boolean {
        val directMatch = segments.size >= 2 &&
            segments[0].lowercase(Locale.US) in POST_TYPES &&
            segments[1].length >= 3
        val profileMatch = segments.size >= 3 &&
            segments[1].lowercase(Locale.US) in POST_TYPES &&
            segments[2].length >= 3
        return directMatch || profileMatch
    }
}

object FacebookPostUrlValidator : SocialPostUrlValidator {
    override val providerId: String = "facebook"
    private val HOSTS = setOf("facebook.com", "fb.watch", "fb.com", "fb.me")
    private val DISALLOWED_FIRST = setOf("login", "reg", "recover", "help", "privacy", "policies")

    override fun supportsHost(host: String): Boolean = host in HOSTS

    override fun isValidPostPath(
        path: String,
        segments: List<String>,
        queryMap: Map<String, String>,
    ): Boolean {
        val first = segments.firstOrNull()?.lowercase(Locale.US).orEmpty()
        val isBareWatch = first == "watch" && segments.size == 1 && queryMap["v"].isNullOrBlank()
        return segments.isNotEmpty() && !isBareWatch && first !in DISALLOWED_FIRST
    }
}

object WhatsAppChannelUrlValidator : SocialPostUrlValidator {
    override val providerId: String = "whatsapp_channel"
    private val HOSTS = setOf("whatsapp.com")

    override fun supportsHost(host: String): Boolean = host in HOSTS

    override fun isValidPostPath(
        path: String,
        segments: List<String>,
        queryMap: Map<String, String>,
    ): Boolean {
        return segments.size >= 2 &&
            segments[0].equals("channel", ignoreCase = true) &&
            segments[1].length >= 8
    }
}

object XTwitterPostUrlValidator : SocialPostUrlValidator {
    override val providerId: String = "x_twitter"
    private val HOSTS = setOf("x.com", "twitter.com")

    override fun supportsHost(host: String): Boolean = host in HOSTS

    override fun isValidPostPath(
        path: String,
        segments: List<String>,
        queryMap: Map<String, String>,
    ): Boolean {
        return segments.size >= 3 &&
            segments[1].equals("status", ignoreCase = true) &&
            segments[2].all { it.isDigit() }
    }
}

val DefaultSocialUrlValidators: List<SocialPostUrlValidator> = listOf(
    InstagramPostUrlValidator,
    FacebookPostUrlValidator,
    YouTubePostUrlValidator,
    WhatsAppChannelUrlValidator,
    XTwitterPostUrlValidator,
)

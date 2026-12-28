package com.dailyplazaa.pos.core.platform.promo

import com.dailyplazaa.pos.core.domain.promo.SocialPostReachabilityVerifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

private const val VERIFY_TIMEOUT_MS = 4000
private const val VERIFY_USER_AGENT = "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36"

@Singleton
class YouTubeOEmbedReachabilityVerifier @Inject constructor() : SocialPostReachabilityVerifier {
    private val hosts = setOf("youtube.com", "youtu.be")

    override fun supportsHost(host: String): Boolean = host in hosts

    override suspend fun verifyReachable(normalizedUrl: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode(normalizedUrl, "UTF-8")
            val conn = (URL("https://www.youtube.com/oembed?url=$encoded&format=json").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = VERIFY_TIMEOUT_MS
                readTimeout = VERIFY_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", VERIFY_USER_AGENT)
            }
            try {
                conn.responseCode in 200..299
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(true)
    }
}

@Singleton
class HttpHeadSocialReachabilityVerifier @Inject constructor() : SocialPostReachabilityVerifier {
    private val hosts = setOf(
        "instagram.com",
        "instagr.am",
        "facebook.com",
        "fb.watch",
        "fb.com",
        "fb.me",
        "whatsapp.com",
        "x.com",
        "twitter.com",
    )

    override fun supportsHost(host: String): Boolean = host in hosts

    override suspend fun verifyReachable(normalizedUrl: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(normalizedUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "HEAD"
                connectTimeout = VERIFY_TIMEOUT_MS
                readTimeout = VERIFY_TIMEOUT_MS
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", VERIFY_USER_AGENT)
            }
            try {
                val code = conn.responseCode
                code != HttpURLConnection.HTTP_NOT_FOUND && code != HttpURLConnection.HTTP_GONE
            } finally {
                conn.disconnect()
            }
        }.getOrDefault(true)
    }
}

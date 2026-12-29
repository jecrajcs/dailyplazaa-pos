package com.dailyplazaa.pos.core.domain.ports

interface ProductImagePort {
    suspend fun cacheRemoteThumbnail(key: String, remoteUrl: String): String?
    suspend fun saveJpegBytes(key: String, bytes: ByteArray): String?
    suspend fun deleteLocalThumbnail(localPath: String?)
}

package com.dailyplazaa.pos.core.platform.promo

import android.content.Context
import android.util.Log
import com.dailyplazaa.pos.core.domain.promo.PromoExtensionPort
import com.dailyplazaa.pos.core.domain.promo.PromoExtensionState
import com.dailyplazaa.pos.core.domain.promo.PromoSubmissionStatus
import com.dailyplazaa.pos.core.domain.promo.PromoSubmitResult
import com.dailyplazaa.pos.core.domain.promo.PromoUrlNormalizer
import com.dailyplazaa.pos.core.domain.promo.SocialPostReachabilityVerifier
import com.dailyplazaa.pos.core.platform.BuildConfig
import com.dailyplazaa.pos.core.platform.observability.isFirebaseInitialized
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Singleton
class FirebasePromoExtensionAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val reachabilityVerifiers: Set<@JvmSuppressWildcards SocialPostReachabilityVerifier>,
) : PromoExtensionPort {
    constructor(context: Context) : this(context, emptySet())

    override fun cachedState(): PromoExtensionState = PromoLocalPrefs.load(context)

    override suspend fun submitPostUrl(
        rawUrl: String,
        shopName: String,
        baseExpiryEpochDay: Long,
        todayEpochDay: Long,
        renewalWindowDays: Long,
    ): PromoSubmitResult {
        val normalized = PromoUrlNormalizer.normalize(rawUrl) ?: return PromoSubmitResult.InvalidUrl
        val urlHash = PromoUrlNormalizer.sha256Hex(normalized)

        val local = PromoLocalPrefs.load(context)
        if (local.isBlocked) return PromoSubmitResult.Blocked
        if (local.status == PromoSubmissionStatus.PENDING) return PromoSubmitResult.AlreadyPending
        val localEffectiveExpiry = maxOf(baseExpiryEpochDay, local.approvedExpiryEpochDay ?: -1L)
        if (local.isRenewalLocked(localEffectiveExpiry, todayEpochDay, renewalWindowDays)) {
            val nextOpen = (localEffectiveExpiry - renewalWindowDays.coerceAtLeast(0L)).coerceAtLeast(todayEpochDay)
            return PromoSubmitResult.AlreadyExtended(nextOpen)
        }

        if (!isFirebaseInitialized(context)) {
            return PromoSubmitResult.Failed("Service unavailable right now. Please try again.")
        }

        if (!verifyUrlReachable(normalized)) {
            return PromoSubmitResult.UnreachableUrl
        }

        return try {
            val uid = ensureSignedInUid()
            val db = FirebaseFirestore.getInstance()
            val subRef = db.collection(COLLECTION_SUBMISSIONS).document(uid)
            val claimRef = db.collection(COLLECTION_URL_CLAIMS).document(urlHash)

            val existingSnap = subRef.get().awaitResult()
            val docExists = existingSnap.exists()
            val existingBlocked = existingSnap.getBoolean("isBlocked") == true
            val existingBlockSource = existingSnap.getString("blockSource")
            val existingStatus = existingSnap.getString("status")
            val existingStrikes = existingSnap.getLong("rejectionCount")?.toInt() ?: 0
            val existingApproved = existingSnap.getLong("approvedExpiryEpochDay")

            if (existingBlocked) {
                val synced = local.copy(isBlocked = true, blockSource = existingBlockSource, rejectionCount = existingStrikes)
                PromoLocalPrefs.save(context, synced)
                return PromoSubmitResult.Blocked
            }
            if (docExists && existingStatus == STATUS_PENDING) {
                return PromoSubmitResult.AlreadyPending
            }
            if (docExists && existingStatus == STATUS_APPROVED && existingApproved != null) {
                val remoteEffectiveExpiry = maxOf(baseExpiryEpochDay, existingApproved)
                if (remoteEffectiveExpiry - todayEpochDay > renewalWindowDays.coerceAtLeast(0L)) {
                    val synced = local.copy(
                        status = PromoSubmissionStatus.APPROVED,
                        approvedExpiryEpochDay = existingApproved,
                    )
                    PromoLocalPrefs.save(context, synced)
                    val nextOpen = (remoteEffectiveExpiry - renewalWindowDays.coerceAtLeast(0L)).coerceAtLeast(todayEpochDay)
                    return PromoSubmitResult.AlreadyExtended(nextOpen)
                }
            }

            val cleanShopName = shopName.trim().ifEmpty { "Daily Plazaa Shop" }.take(80)
            val cleanPostUrl = rawUrl.trim()
            val existingHash = existingSnap.getString("normalizedUrlHash")
            val isSameUserRetryingRejectedUrl = docExists &&
                existingStatus == STATUS_REJECTED &&
                existingHash == urlHash

            val batch = db.batch()
            if (!isSameUserRetryingRejectedUrl) {
                batch.set(
                    claimRef,
                    mapOf(
                        "claimedByUid" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }
            if (!docExists) {
                batch.set(
                    subRef,
                    mapOf(
                        "uid" to uid,
                        "shopName" to cleanShopName,
                        "postUrl" to cleanPostUrl,
                        "normalizedUrlHash" to urlHash,
                        "baseExpiryEpochDay" to baseExpiryEpochDay,
                        "submittedEpochDay" to todayEpochDay,
                        "status" to STATUS_PENDING,
                        "approvedExpiryEpochDay" to null,
                        "rejectionCount" to 0,
                        "rejectionReason" to null,
                        "isBlocked" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            } else {
                batch.update(
                    subRef,
                    mapOf(
                        "shopName" to cleanShopName,
                        "postUrl" to cleanPostUrl,
                        "normalizedUrlHash" to urlHash,
                        "baseExpiryEpochDay" to baseExpiryEpochDay,
                        "submittedEpochDay" to todayEpochDay,
                        "status" to STATUS_PENDING,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }

            batch.commit().awaitResult()

            val updated = PromoExtensionState(
                status = PromoSubmissionStatus.PENDING,
                postUrl = cleanPostUrl,
                submittedEpochDay = todayEpochDay,
                baseExpiryEpochDay = baseExpiryEpochDay,
                approvedExpiryEpochDay = existingApproved,
                rejectionCount = existingStrikes,
                rejectionReason = null,
                isBlocked = false,
                lastSyncedEpochDay = todayEpochDay,
                graceAllowedForPending = existingStrikes == 0,
                rejectedEffectiveEpochDay = 0L,
                unseenNoticeType = null,
            )
            PromoLocalPrefs.save(context, updated)
            PromoStatusSyncWorker.schedule(context)
            PromoSubmitResult.Submitted(updated)
        } catch (err: FirebaseFirestoreException) {
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "submitPostUrl firestore error code=${err.code}: ${err.message}")
            }
            if (err.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                PromoSubmitResult.DuplicateUrl
            } else {
                PromoSubmitResult.Failed(err.localizedMessage ?: "Network error. Please try again.")
            }
        } catch (err: Exception) {
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "submitPostUrl failed: ${err.javaClass.simpleName}: ${err.message}")
            }
            PromoSubmitResult.Failed(err.localizedMessage ?: "Could not submit link. Check internet.")
        }
    }

    override suspend fun syncStatus(
        todayEpochDay: Long,
        postNotificationOnChange: Boolean,
    ): PromoExtensionState {
        val local = PromoLocalPrefs.load(context)
        if (!isFirebaseInitialized(context)) return local

        val uid = runCatching { FirebaseAuth.getInstance().currentUser?.uid }.getOrNull()
        if (uid == null) {
            // User has never submitted a promo link on this install; skip network read.
            return local
        }

        return try {
            val snap = FirebaseFirestore.getInstance()
                .collection(COLLECTION_SUBMISSIONS)
                .document(uid)
                .get()
                .awaitResult()

            if (!snap.exists()) return local

            val remoteStatus = when (snap.getString("status")) {
                STATUS_PENDING -> PromoSubmissionStatus.PENDING
                STATUS_APPROVED -> PromoSubmissionStatus.APPROVED
                STATUS_REJECTED -> PromoSubmissionStatus.REJECTED
                else -> local.status
            }
            val remoteApproved = snap.getLong("approvedExpiryEpochDay")
            val remoteStrikes = snap.getLong("rejectionCount")?.toInt() ?: local.rejectionCount
            val remoteReason = snap.getString("rejectionReason")
            val remoteBlocked = snap.getBoolean("isBlocked") == true
            val remoteBlockSource = snap.getString("blockSource")
            val remoteUrl = snap.getString("postUrl") ?: local.postUrl
            val remoteSubmitted = snap.getLong("submittedEpochDay") ?: local.submittedEpochDay
            val remoteBase = snap.getLong("baseExpiryEpochDay") ?: local.baseExpiryEpochDay

            val becameApproved = remoteStatus == PromoSubmissionStatus.APPROVED &&
                (local.status != PromoSubmissionStatus.APPROVED ||
                    (remoteApproved != null && remoteApproved != local.approvedExpiryEpochDay))
            val becameRejected = remoteStatus == PromoSubmissionStatus.REJECTED &&
                local.status != PromoSubmissionStatus.REJECTED

            val nextRejectedDay = when {
                becameRejected -> todayEpochDay
                remoteStatus == PromoSubmissionStatus.REJECTED -> local.rejectedEffectiveEpochDay.takeIf { it > 0L } ?: todayEpochDay
                else -> 0L
            }
            val nextNotice = when {
                becameApproved -> NOTICE_APPROVED
                becameRejected -> NOTICE_REJECTED
                else -> local.unseenNoticeType
            }

            val updated = local.copy(
                status = remoteStatus,
                postUrl = remoteUrl,
                submittedEpochDay = remoteSubmitted,
                baseExpiryEpochDay = remoteBase,
                approvedExpiryEpochDay = remoteApproved,
                rejectionCount = remoteStrikes,
                rejectionReason = remoteReason,
                isBlocked = remoteBlocked,
                blockSource = if (remoteBlocked) remoteBlockSource else null,
                lastSyncedEpochDay = todayEpochDay,
                rejectedEffectiveEpochDay = nextRejectedDay,
                unseenNoticeType = nextNotice,
            )
            PromoLocalPrefs.save(context, updated)

            if (remoteStatus == PromoSubmissionStatus.PENDING) {
                PromoStatusSyncWorker.schedule(context)
            } else {
                PromoStatusSyncWorker.cancel(context)
            }

            if (postNotificationOnChange) {
                if (becameApproved && remoteApproved != null) {
                    PromoStatusNotifier.notifyApproved(context, remoteApproved)
                } else if (becameRejected) {
                    PromoStatusNotifier.notifyRejected(context, remoteReason, remoteStrikes, remoteBlocked)
                }
            }
            updated
        } catch (err: Exception) {
            if (BuildConfig.DEBUG) {
                Log.w(TAG, "syncStatus failed: ${err.javaClass.simpleName}: ${err.message}")
            }
            local
        }
    }

    override fun markNoticeSeen() {
        val local = PromoLocalPrefs.load(context)
        if (local.unseenNoticeType != null) {
            PromoLocalPrefs.save(context, local.copy(unseenNoticeType = null))
        }
    }

    override fun scheduleOvernightSyncIfPending() {
        val local = PromoLocalPrefs.load(context)
        if (local.status == PromoSubmissionStatus.PENDING) {
            PromoStatusSyncWorker.schedule(context)
        }
    }

    override fun cancelOvernightSync() {
        PromoStatusSyncWorker.cancel(context)
    }

    private suspend fun ensureSignedInUid(): String {
        val auth = FirebaseAuth.getInstance()
        auth.currentUser?.uid?.let { return it }
        val result = auth.signInAnonymously().awaitResult()
        return result.user?.uid ?: error("Anonymous sign-in returned null user")
    }

    private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { cont ->
        addOnSuccessListener { res ->
            if (cont.isActive) cont.resume(res)
        }.addOnFailureListener { err ->
            if (cont.isActive) cont.resumeWithException(err)
        }
    }


    private suspend fun verifyUrlReachable(normalizedUrl: String): Boolean {
        val host = PromoUrlNormalizer.extractNormalizedHost(normalizedUrl) ?: return true
        val verifier = reachabilityVerifiers.firstOrNull { it.supportsHost(host) } ?: return true
        return verifier.verifyReachable(normalizedUrl)
    }

    companion object {
        private const val TAG = "PromoExtension"
        private const val COLLECTION_SUBMISSIONS = "promo_submissions"
        private const val COLLECTION_URL_CLAIMS = "promo_url_claims"
        private const val STATUS_PENDING = "PENDING"
        private const val STATUS_APPROVED = "APPROVED"
        private const val STATUS_REJECTED = "REJECTED"
        const val NOTICE_APPROVED = "APPROVED"
        const val NOTICE_REJECTED = "REJECTED"
    }
}

package com.dailyplazaa.pos.core.platform.promo

import android.content.Context
import com.dailyplazaa.pos.core.domain.promo.PromoExtensionState
import com.dailyplazaa.pos.core.domain.promo.PromoSubmissionStatus

internal object PromoLocalPrefs {
    private const val PREFS_NAME = "dailyplazaa_promo_extension_prefs"
    private const val KEY_STATUS = "status"
    private const val KEY_POST_URL = "post_url"
    private const val KEY_SUBMITTED_DAY = "submitted_epoch_day"
    private const val KEY_BASE_EXPIRY_DAY = "base_expiry_epoch_day"
    private const val KEY_APPROVED_EXPIRY_DAY = "approved_expiry_epoch_day"
    private const val KEY_REJECTION_COUNT = "rejection_count"
    private const val KEY_REJECTION_REASON = "rejection_reason"
    private const val KEY_IS_BLOCKED = "is_blocked"
    private const val KEY_BLOCK_SOURCE = "block_source"
    private const val KEY_LAST_SYNCED_DAY = "last_synced_epoch_day"
    private const val KEY_GRACE_ALLOWED = "grace_allowed_for_pending"
    private const val KEY_REJECTED_EFFECTIVE_DAY = "rejected_effective_epoch_day"
    private const val KEY_UNSEEN_NOTICE = "unseen_notice_type"

    fun load(context: Context): PromoExtensionState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawStatus = prefs.getString(KEY_STATUS, PromoSubmissionStatus.NONE.name)
        val status = runCatching { PromoSubmissionStatus.valueOf(rawStatus ?: "NONE") }
            .getOrDefault(PromoSubmissionStatus.NONE)
        val approved = prefs.getLong(KEY_APPROVED_EXPIRY_DAY, -1L).takeIf { it > 0L }
        return PromoExtensionState(
            status = status,
            postUrl = prefs.getString(KEY_POST_URL, "") ?: "",
            submittedEpochDay = prefs.getLong(KEY_SUBMITTED_DAY, 0L),
            baseExpiryEpochDay = prefs.getLong(KEY_BASE_EXPIRY_DAY, 0L),
            approvedExpiryEpochDay = approved,
            rejectionCount = prefs.getInt(KEY_REJECTION_COUNT, 0),
            rejectionReason = prefs.getString(KEY_REJECTION_REASON, null),
            isBlocked = prefs.getBoolean(KEY_IS_BLOCKED, false),
            blockSource = prefs.getString(KEY_BLOCK_SOURCE, null),
            lastSyncedEpochDay = prefs.getLong(KEY_LAST_SYNCED_DAY, 0L),
            graceAllowedForPending = prefs.getBoolean(KEY_GRACE_ALLOWED, false),
            rejectedEffectiveEpochDay = prefs.getLong(KEY_REJECTED_EFFECTIVE_DAY, 0L),
            unseenNoticeType = prefs.getString(KEY_UNSEEN_NOTICE, null),
        )
    }

    fun save(context: Context, state: PromoExtensionState) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_STATUS, state.status.name)
            .putString(KEY_POST_URL, state.postUrl)
            .putLong(KEY_SUBMITTED_DAY, state.submittedEpochDay)
            .putLong(KEY_BASE_EXPIRY_DAY, state.baseExpiryEpochDay)
            .putLong(KEY_APPROVED_EXPIRY_DAY, state.approvedExpiryEpochDay ?: -1L)
            .putInt(KEY_REJECTION_COUNT, state.rejectionCount)
            .putString(KEY_REJECTION_REASON, state.rejectionReason)
            .putBoolean(KEY_IS_BLOCKED, state.isBlocked)
            .putString(KEY_BLOCK_SOURCE, state.blockSource)
            .putLong(KEY_LAST_SYNCED_DAY, state.lastSyncedEpochDay)
            .putBoolean(KEY_GRACE_ALLOWED, state.graceAllowedForPending)
            .putLong(KEY_REJECTED_EFFECTIVE_DAY, state.rejectedEffectiveEpochDay)
            .putString(KEY_UNSEEN_NOTICE, state.unseenNoticeType)
            .apply()
    }
}

package com.dailyplazaa.pos.core.platform.play

import android.content.Context
import com.dailyplazaa.pos.core.domain.ports.AppIntegrityPort
import com.dailyplazaa.pos.core.domain.ports.EntitlementPort
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.integrity.IntegrityManagerFactory
import com.google.android.play.core.integrity.IntegrityTokenRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

/**
 * v1.0 Free app entitlement adapter behind :core:domain/EntitlementPort.
 * Future Play Billing subscriptions swap in seamlessly without touching UI or domain.
 */
@Singleton
class FreeEntitlementAdapter @Inject constructor() : EntitlementPort {
    override fun isProActive(): Flow<Boolean> = flowOf(false)
    override fun currentPlanName(): String = "Free"
}

/**
 * Non-blocking Play Integrity check. Never interrupts offline counter billing.
 */
@Singleton
class PlayIntegrityAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AppIntegrityPort {
    override suspend fun checkIntegrityNonBlocking(): String? =
        suspendCancellableCoroutine { cont ->
            runCatching {
                val manager = IntegrityManagerFactory.create(context)
                val request = IntegrityTokenRequest.builder()
                    .setNonce(UUID.randomUUID().toString())
                    .build()
                manager.requestIntegrityToken(request)
                    .addOnSuccessListener { response ->
                        if (cont.isActive) cont.resume(response.token())
                    }
                    .addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
            }.onFailure {
                if (cont.isActive) cont.resume(null)
            }
        }
}

enum class InAppUpdateAction {
    NONE,
    FLEXIBLE,
    IMMEDIATE,
}

@Singleton
class PlayInAppUpdateAdapter @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    fun checkForUpdate(
        currentVersionCode: Long,
        minSupportedVersionCode: Long,
        onResult: (InAppUpdateAction, AppUpdateInfo?) -> Unit,
    ) {
        runCatching {
            val manager = AppUpdateManagerFactory.create(context)
            manager.appUpdateInfo
                .addOnSuccessListener { info ->
                    val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
                    val action = when {
                        !available -> InAppUpdateAction.NONE
                        currentVersionCode < minSupportedVersionCode -> InAppUpdateAction.IMMEDIATE
                        else -> InAppUpdateAction.FLEXIBLE
                    }
                    onResult(action, info)
                }
                .addOnFailureListener { onResult(InAppUpdateAction.NONE, null) }
        }.onFailure { onResult(InAppUpdateAction.NONE, null) }
    }
}

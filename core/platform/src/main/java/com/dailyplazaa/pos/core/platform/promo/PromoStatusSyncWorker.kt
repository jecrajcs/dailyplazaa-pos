package com.dailyplazaa.pos.core.platform.promo

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.dailyplazaa.pos.core.domain.promo.PromoSubmissionStatus
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class PromoStatusSyncWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val adapter = FirebasePromoExtensionAdapter(applicationContext)
        val cached = adapter.cachedState()
        if (cached.status != PromoSubmissionStatus.PENDING) {
            cancel(applicationContext)
            return Result.success()
        }
        val today = LocalDate.now(IST_ZONE).toEpochDay()
        val updated = adapter.syncStatus(
            todayEpochDay = today,
            postNotificationOnChange = true,
        )
        if (updated.status != PromoSubmissionStatus.PENDING) {
            cancel(applicationContext)
        }
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "dailyplazaa_promo_overnight_sync"
        private val IST_ZONE: ZoneId = ZoneId.of("Asia/Kolkata")

        fun schedule(context: Context) {
            runCatching {
                val nowIst = ZonedDateTime.now(IST_ZONE)
                val nextMidnightIst = nowIst.toLocalDate().plusDays(1).atStartOfDay(IST_ZONE)
                val jitterMinutes = Random.nextLong(5L, 45L)
                val initialDelayMinutes = Duration.between(nowIst, nextMidnightIst)
                    .toMinutes()
                    .coerceAtLeast(15L) + jitterMinutes

                val constraints = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

                val request = PeriodicWorkRequestBuilder<PromoStatusSyncWorker>(
                    24L,
                    TimeUnit.HOURS,
                    6L,
                    TimeUnit.HOURS,
                )
                    .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
                    .setConstraints(constraints)
                    .build()

                WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                    UNIQUE_WORK_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request,
                )
            }
        }

        fun cancel(context: Context) {
            runCatching {
                WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
            }
        }
    }
}

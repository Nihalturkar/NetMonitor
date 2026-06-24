package com.netmonitor.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.netmonitor.service.DataAlertService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/**
 * Runs daily at midnight to:
 * 1. Clear alert dedup flags so threshold alerts fire again for the new day
 * 2. Cleanup is implicit — new day gets new DB rows automatically
 */
@HiltWorker
class DailyResetWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val dataAlertService: DataAlertService
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        dataAlertService.clearAlerts()
        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "daily_reset"

        fun schedule(context: Context) {
            // Calculate initial delay to next midnight
            val now = LocalDateTime.now()
            val nextMidnight = now.toLocalDate().plusDays(1).atTime(LocalTime.MIDNIGHT)
            val delayMinutes = Duration.between(now, nextMidnight).toMinutes()

            val request = PeriodicWorkRequestBuilder<DailyResetWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(delayMinutes, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}

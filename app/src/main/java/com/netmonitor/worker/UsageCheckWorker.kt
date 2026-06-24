package com.netmonitor.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.netmonitor.data.local.dao.AppUsageDao
import com.netmonitor.data.local.dao.DailyUsageDao
import com.netmonitor.data.local.dao.UserLimitDao
import com.netmonitor.domain.repository.UsageRepository
import com.netmonitor.service.DataAlertService
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.firstOrNull
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.concurrent.TimeUnit

/**
 * Periodically checks usage against limits and sends alerts.
 * Runs every 15 minutes to balance battery with timeliness.
 */
@HiltWorker
class UsageCheckWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val usageRepository: UsageRepository,
    private val dailyUsageDao: DailyUsageDao,
    private val appUsageDao: AppUsageDao,
    private val userLimitDao: UserLimitDao,
    private val dataAlertService: DataAlertService
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        // Refresh data first
        usageRepository.refreshTodayUsage()
        usageRepository.refreshAppUsage()

        val today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

        // Check global daily limit
        val globalLimit = userLimitDao.getGlobalLimit().firstOrNull()
        if (globalLimit != null) {
            val dailyUsage = dailyUsageDao.getByDateOnce(today)
            if (dailyUsage != null) {
                val totalUsed = dailyUsage.mobileRxBytes + dailyUsage.mobileTxBytes +
                        dailyUsage.wifiRxBytes + dailyUsage.wifiTxBytes
                dataAlertService.checkAndAlert(
                    key = "global",
                    label = "Daily data",
                    usedBytes = totalUsed,
                    limitBytes = globalLimit.limitBytes,
                    date = today
                )
            }
        }

        // Check per-app limits
        val appLimits = userLimitDao.getAllAppLimits().firstOrNull() ?: emptyList()
        for (limit in appLimits) {
            val pkg = limit.packageName ?: continue
            val appUsage = appUsageDao.getByDateAndPackage(today, pkg) ?: continue
            val totalUsed = appUsage.mobileRxBytes + appUsage.mobileTxBytes +
                    appUsage.wifiRxBytes + appUsage.wifiTxBytes
            dataAlertService.checkAndAlert(
                key = pkg,
                label = appUsage.appName,
                usedBytes = totalUsed,
                limitBytes = limit.limitBytes,
                date = today
            )
        }

        return Result.success()
    }

    companion object {
        private const val WORK_NAME = "usage_check"

        fun schedule(context: Context) {
            val request = PeriodicWorkRequestBuilder<UsageCheckWorker>(15, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }
}

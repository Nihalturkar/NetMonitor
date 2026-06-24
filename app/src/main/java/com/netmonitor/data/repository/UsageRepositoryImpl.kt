package com.netmonitor.data.repository

import android.app.usage.NetworkStats
import android.app.usage.NetworkStatsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.util.Log
import com.netmonitor.data.local.dao.AppUsageDao
import com.netmonitor.data.local.dao.DailyUsageDao
import com.netmonitor.data.local.entity.AppUsageEntity
import com.netmonitor.data.local.entity.DailyUsageEntity
import com.netmonitor.domain.model.AppUsageInfo
import com.netmonitor.domain.model.DailyUsage
import com.netmonitor.domain.repository.UsageRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsageRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val dailyUsageDao: DailyUsageDao,
    private val appUsageDao: AppUsageDao
) : UsageRepository {

    companion object {
        private const val TAG = "UsageRepository"
    }

    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val networkStatsManager: NetworkStatsManager =
        context.getSystemService(Context.NETWORK_STATS_SERVICE) as NetworkStatsManager
    private val connectivityManager: ConnectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    private val usageStatsManager: UsageStatsManager =
        context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

    private fun todayString(): String = LocalDate.now().format(dateFormatter)

    private fun startOfDayMillis(): Long {
        return LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }

    override fun observeTodayUsage(): Flow<DailyUsage> {
        return dailyUsageDao.getByDate(todayString()).map { entity ->
            entity?.toDomain() ?: DailyUsage(date = todayString())
        }
    }

    override fun observeRecentUsage(days: Int): Flow<List<DailyUsage>> {
        return dailyUsageDao.getRecent(days).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeTodayAppUsage(): Flow<List<AppUsageInfo>> {
        return appUsageDao.getByDate(todayString()).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun observeTopApps(limit: Int): Flow<List<AppUsageInfo>> {
        return appUsageDao.getTopByDate(todayString(), limit).map { list ->
            list.map { it.toDomain() }
        }
    }

    // ==================== DAILY AGGREGATE USAGE ====================

    override suspend fun getTodayUsageOnce(): DailyUsage? {
        return dailyUsageDao.getByDateOnce(todayString())?.toDomain()
    }

    override suspend fun refreshTodayUsage() {
        val start = startOfDayMillis()
        val end = System.currentTimeMillis()

        // WiFi: querySummary with null subscriber works fine
        val wifiStats = queryAggregate(ConnectivityManager.TYPE_WIFI, null, start, end)

        // Mobile: use querySummaryForDevice which doesn't need subscriberId
        val mobileStats = queryMobileAggregate(start, end)

        val entity = DailyUsageEntity(
            date = todayString(),
            mobileRxBytes = mobileStats.first,
            mobileTxBytes = mobileStats.second,
            wifiRxBytes = wifiStats.first,
            wifiTxBytes = wifiStats.second
        )
        dailyUsageDao.upsert(entity)
        Log.d(TAG, "Daily usage refreshed: mobile=$mobileStats, wifi=$wifiStats")
    }

    /**
     * querySummaryForDevice doesn't need subscriberId and returns aggregate mobile data.
     * This is the reliable way to get total mobile usage on Android 10+.
     */
    private fun queryMobileAggregate(start: Long, end: Long): Pair<Long, Long> {
        try {
            val bucket = networkStatsManager.querySummaryForDevice(
                ConnectivityManager.TYPE_MOBILE, null, start, end
            )
            val rx = bucket.rxBytes
            val tx = bucket.txBytes
            if (rx > 0 || tx > 0) {
                Log.d(TAG, "Mobile aggregate via querySummaryForDevice: rx=$rx, tx=$tx")
                return rx to tx
            }
        } catch (e: Exception) {
            Log.w(TAG, "querySummaryForDevice(MOBILE) failed: ${e.message}")
        }

        // Fallback: try querySummary with null (works on some devices)
        return queryAggregate(ConnectivityManager.TYPE_MOBILE, null, start, end)
    }

    private fun queryAggregate(
        networkType: Int,
        subscriberId: String?,
        start: Long,
        end: Long
    ): Pair<Long, Long> {
        var totalRx = 0L
        var totalTx = 0L
        try {
            val summary = networkStatsManager.querySummary(networkType, subscriberId, start, end)
            val bucket = NetworkStats.Bucket()
            while (summary.hasNextBucket()) {
                summary.getNextBucket(bucket)
                totalRx += bucket.rxBytes
                totalTx += bucket.txBytes
            }
            summary.close()
        } catch (e: Exception) {
            Log.w(TAG, "queryAggregate type=$networkType failed: ${e.message}")
        }
        return totalRx to totalTx
    }

    // ==================== PER-APP USAGE ====================

    override suspend fun refreshAppUsage() {
        val start = startOfDayMillis()
        val end = System.currentTimeMillis()
        val today = todayString()
        val pm = context.packageManager

        // Get all user-visible apps (apps with a launcher icon)
        val userApps = getUserLauncherApps(pm)
        Log.d(TAG, "Found ${userApps.size} user-installed launcher apps")

        // WiFi per-UID: querySummary with null works
        val uidWifi = queryPerUid(ConnectivityManager.TYPE_WIFI, null, start, end)
        Log.d(TAG, "WiFi per-UID: ${uidWifi.size} UIDs with data")

        // Mobile per-UID: try multiple strategies
        val uidMobile = queryMobilePerUid(start, end)
        Log.d(TAG, "Mobile per-UID: ${uidMobile.size} UIDs with data")

        // Query foreground usage time for today
        val foregroundTimeMap = queryForegroundTime(start, end)
        Log.d(TAG, "Foreground time: ${foregroundTimeMap.size} apps with screen time")

        // Match user apps to their traffic data
        val entities = userApps.mapNotNull { (pkgName, appName, uid) ->
            val mobile = uidMobile[uid]
            val wifi = uidWifi[uid]
            val fgTime = foregroundTimeMap[pkgName] ?: 0L

            val totalBytes = (mobile?.first ?: 0L) + (mobile?.second ?: 0L) +
                    (wifi?.first ?: 0L) + (wifi?.second ?: 0L)
            // Include app if it has data usage OR foreground time
            if (totalBytes == 0L && fgTime == 0L) return@mapNotNull null

            AppUsageEntity(
                date = today,
                packageName = pkgName,
                appName = appName,
                mobileRxBytes = mobile?.first ?: 0L,
                mobileTxBytes = mobile?.second ?: 0L,
                wifiRxBytes = wifi?.first ?: 0L,
                wifiTxBytes = wifi?.second ?: 0L,
                foregroundTimeMs = fgTime
            )
        }

        Log.d(TAG, "Persisting ${entities.size} user app usage entries")
        if (entities.isNotEmpty()) {
            appUsageDao.upsertAll(entities)
        }
    }

    /**
     * Queries mobile per-UID data using multiple strategies:
     * 1. querySummary with null subscriberId (works on some devices)
     * 2. Query all registered cellular networks via ConnectivityManager
     * 3. querySummary for each known transport type
     */
    private fun queryMobilePerUid(start: Long, end: Long): Map<Int, Pair<Long, Long>> {
        // Strategy 1: querySummary with null (works on many devices even without subscriberId)
        var result = queryPerUid(ConnectivityManager.TYPE_MOBILE, null, start, end)
        if (result.isNotEmpty()) {
            Log.d(TAG, "Mobile per-UID: got ${result.size} UIDs via null subscriberId")
            return result
        }

        // Strategy 2: Query using tagged network callback approach
        // On Android 12+, we can query using network-specific APIs
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            try {
                val networks = connectivityManager.allNetworks
                for (network in networks) {
                    val caps = connectivityManager.getNetworkCapabilities(network) ?: continue
                    if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                        // Try querySummary for each found cellular network
                        result = queryPerUid(ConnectivityManager.TYPE_MOBILE, null, start, end)
                        if (result.isNotEmpty()) {
                            Log.d(TAG, "Mobile per-UID: got ${result.size} UIDs via network scan")
                            return result
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Network scan failed: ${e.message}")
            }
        }

        // Strategy 3: Try querySummary with empty string (some OEMs accept this)
        result = queryPerUid(ConnectivityManager.TYPE_MOBILE, "", start, end)
        if (result.isNotEmpty()) {
            Log.d(TAG, "Mobile per-UID: got ${result.size} UIDs via empty subscriberId")
            return result
        }

        Log.w(TAG, "Could not get mobile per-UID data via any strategy")
        return emptyMap()
    }

    private fun queryPerUid(
        networkType: Int,
        subscriberId: String?,
        start: Long,
        end: Long
    ): Map<Int, Pair<Long, Long>> {
        val result = mutableMapOf<Int, Pair<Long, Long>>()
        try {
            val summary = networkStatsManager.querySummary(networkType, subscriberId, start, end)
            val bucket = NetworkStats.Bucket()
            while (summary.hasNextBucket()) {
                summary.getNextBucket(bucket)
                val uid = bucket.uid
                if (uid == NetworkStats.Bucket.UID_REMOVED ||
                    uid == NetworkStats.Bucket.UID_TETHERING ||
                    uid < 0) {
                    continue
                }
                val existing = result[uid] ?: (0L to 0L)
                result[uid] = (existing.first + bucket.rxBytes) to (existing.second + bucket.txBytes)
            }
            summary.close()
        } catch (e: SecurityException) {
            Log.w(TAG, "SecurityException per-UID type=$networkType: ${e.message}")
        } catch (e: Exception) {
            Log.w(TAG, "Error per-UID type=$networkType: ${e.message}")
        }
        return result
    }

    /**
     * If per-UID mobile data is unavailable, fall back to distributing the
     * total mobile usage proportionally based on WiFi usage ratios.
     * This gives an approximation when the per-UID API doesn't cooperate.
     */
    private fun estimateMobilePerUid(
        totalMobileRx: Long,
        totalMobileTx: Long,
        uidWifi: Map<Int, Pair<Long, Long>>,
        appUids: Set<Int>
    ): Map<Int, Pair<Long, Long>> {
        if (totalMobileRx == 0L && totalMobileTx == 0L) return emptyMap()

        // Use WiFi usage proportions as a proxy for mobile distribution
        val totalWifiBytes = uidWifi.values.sumOf { it.first + it.second }.coerceAtLeast(1)
        val result = mutableMapOf<Int, Pair<Long, Long>>()

        for (uid in appUids) {
            val wifiBytes = uidWifi[uid]?.let { it.first + it.second } ?: 0L
            if (wifiBytes == 0L) continue
            val ratio = wifiBytes.toDouble() / totalWifiBytes
            result[uid] = (totalMobileRx * ratio).toLong() to (totalMobileTx * ratio).toLong()
        }
        return result
    }

    // ==================== FOREGROUND TIME ====================

    /**
     * Query UsageStatsManager for per-app foreground (screen) time within the given range.
     * Returns a map of packageName -> foregroundTimeMs.
     */
    private fun queryForegroundTime(start: Long, end: Long): Map<String, Long> {
        val result = mutableMapOf<String, Long>()
        try {
            val stats = usageStatsManager.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY, start, end
            )
            for (stat in stats) {
                val time = stat.totalTimeInForeground
                if (time > 0) {
                    result[stat.packageName] = (result[stat.packageName] ?: 0L) + time
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to query usage stats: ${e.message}")
        }
        return result
    }

    // ==================== USER APP DISCOVERY ====================

    data class AppInfo(val packageName: String, val appName: String, val uid: Int)

    private fun getUserLauncherApps(pm: PackageManager): List<AppInfo> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolvedApps = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(
                launcherIntent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_ALL.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(launcherIntent, PackageManager.MATCH_ALL)
        }

        val seen = mutableSetOf<String>()
        return resolvedApps.mapNotNull { resolveInfo ->
            val pkgName = resolveInfo.activityInfo.packageName
            if (!seen.add(pkgName)) return@mapNotNull null

            val appInfo = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.getApplicationInfo(pkgName, PackageManager.ApplicationInfoFlags.of(0))
                } else {
                    @Suppress("DEPRECATION")
                    pm.getApplicationInfo(pkgName, 0)
                }
            } catch (_: PackageManager.NameNotFoundException) { return@mapNotNull null }

            AppInfo(
                packageName = pkgName,
                appName = pm.getApplicationLabel(appInfo).toString(),
                uid = appInfo.uid
            )
        }
    }

    // ==================== MAPPERS ====================

    private fun DailyUsageEntity.toDomain() = DailyUsage(
        date = date,
        mobileRxBytes = mobileRxBytes,
        mobileTxBytes = mobileTxBytes,
        wifiRxBytes = wifiRxBytes,
        wifiTxBytes = wifiTxBytes
    )

    private fun AppUsageEntity.toDomain(): AppUsageInfo {
        val icon = try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (_: Exception) { null }

        return AppUsageInfo(
            packageName = packageName,
            appName = appName,
            icon = icon,
            mobileRxBytes = mobileRxBytes,
            mobileTxBytes = mobileTxBytes,
            wifiRxBytes = wifiRxBytes,
            wifiTxBytes = wifiTxBytes,
            foregroundTimeMs = foregroundTimeMs,
            date = date
        )
    }
}

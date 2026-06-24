package com.netmonitor.presentation.viewmodel

import android.content.Context
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.os.Build
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netmonitor.data.local.dao.AppUsageDao
import com.netmonitor.data.local.entity.AppUsageEntity
import com.netmonitor.util.NetworkUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AppDayUsage(
    val date: String,
    val mobileRx: Long,
    val mobileTx: Long,
    val wifiRx: Long,
    val wifiTx: Long,
    val foregroundTimeMs: Long = 0L
) {
    val totalMobile: Long get() = mobileRx + mobileTx
    val totalWifi: Long get() = wifiRx + wifiTx
    val totalBytes: Long get() = totalMobile + totalWifi
    val totalFormatted: String get() = NetworkUtil.formatBytes(totalBytes)
    val mobileFormatted: String get() = NetworkUtil.formatBytes(totalMobile)
    val wifiFormatted: String get() = NetworkUtil.formatBytes(totalWifi)
    val foregroundTimeFormatted: String get() {
        val totalSeconds = foregroundTimeMs / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            else -> "<1m"
        }
    }
}

@HiltViewModel
class AppDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
    appUsageDao: AppUsageDao
) : ViewModel() {

    val packageName: String = savedStateHandle.get<String>("packageName") ?: ""

    private val _appName = MutableStateFlow("")
    val appName: StateFlow<String> = _appName.asStateFlow()

    private val _appIcon = MutableStateFlow<Drawable?>(null)
    val appIcon: StateFlow<Drawable?> = _appIcon.asStateFlow()

    val history: StateFlow<List<AppDayUsage>> = appUsageDao.getHistoryForApp(packageName)
        .map { list -> list.map { it.toAppDayUsage() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalAllTime: StateFlow<String> = appUsageDao.getHistoryForApp(packageName)
        .map { list ->
            val total = list.sumOf {
                it.mobileRxBytes + it.mobileTxBytes + it.wifiRxBytes + it.wifiTxBytes
            }
            NetworkUtil.formatBytes(total)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "0 KB")

    init {
        loadAppInfo()
    }

    private fun loadAppInfo() {
        val pm = context.packageManager
        try {
            val appInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getApplicationInfo(packageName, PackageManager.ApplicationInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getApplicationInfo(packageName, 0)
            }
            _appName.value = pm.getApplicationLabel(appInfo).toString()
            _appIcon.value = pm.getApplicationIcon(appInfo)
        } catch (_: PackageManager.NameNotFoundException) {
            _appName.value = packageName
        }
    }

    private fun AppUsageEntity.toAppDayUsage() = AppDayUsage(
        date = date,
        mobileRx = mobileRxBytes,
        mobileTx = mobileTxBytes,
        wifiRx = wifiRxBytes,
        wifiTx = wifiTxBytes,
        foregroundTimeMs = foregroundTimeMs
    )
}

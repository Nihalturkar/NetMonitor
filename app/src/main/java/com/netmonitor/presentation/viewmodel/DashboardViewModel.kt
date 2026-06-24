package com.netmonitor.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netmonitor.domain.model.AppUsageInfo
import com.netmonitor.domain.model.DailyUsage
import com.netmonitor.domain.model.SpeedInfo
import com.netmonitor.domain.model.UserLimit
import com.netmonitor.domain.repository.UsageRepository
import com.netmonitor.domain.usecase.ManageLimitsUseCase
import com.netmonitor.domain.usecase.ObserveAppUsageUseCase
import com.netmonitor.domain.usecase.ObserveSpeedUseCase
import com.netmonitor.domain.usecase.ObserveTodayUsageUseCase
import com.netmonitor.service.SpeedMonitorService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    observeSpeedUseCase: ObserveSpeedUseCase,
    observeTodayUsageUseCase: ObserveTodayUsageUseCase,
    observeAppUsageUseCase: ObserveAppUsageUseCase,
    manageLimitsUseCase: ManageLimitsUseCase,
    private val usageRepository: UsageRepository
) : ViewModel() {

    val speed: StateFlow<SpeedInfo> = observeSpeedUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SpeedInfo())

    val serviceSpeed: StateFlow<SpeedInfo> = SpeedMonitorService.speedFlow

    val todayUsage: StateFlow<DailyUsage> = observeTodayUsageUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyUsage(date = ""))

    val topApps: StateFlow<List<AppUsageInfo>> = observeAppUsageUseCase.top(5)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val globalLimit: StateFlow<UserLimit?> = manageLimitsUseCase.observeGlobalLimit()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        // Immediate refresh so the dashboard isn't empty on first launch
        viewModelScope.launch {
            try {
                usageRepository.refreshTodayUsage()
                usageRepository.refreshAppUsage()
            } catch (_: Exception) { }
        }
    }
}

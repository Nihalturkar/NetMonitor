package com.netmonitor.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netmonitor.domain.model.DailyUsage
import com.netmonitor.domain.usecase.ObserveRecentUsageUseCase
import com.netmonitor.domain.usecase.ObserveTodayUsageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class AnalyticsViewModel @Inject constructor(
    observeTodayUsageUseCase: ObserveTodayUsageUseCase,
    observeRecentUsageUseCase: ObserveRecentUsageUseCase
) : ViewModel() {

    val todayUsage: StateFlow<DailyUsage> = observeTodayUsageUseCase()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyUsage(date = ""))

    val weeklyUsage: StateFlow<List<DailyUsage>> = observeRecentUsageUseCase(7)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}

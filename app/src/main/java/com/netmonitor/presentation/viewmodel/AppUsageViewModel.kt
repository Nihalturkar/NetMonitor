package com.netmonitor.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netmonitor.domain.model.AppUsageInfo
import com.netmonitor.domain.repository.UsageRepository
import com.netmonitor.domain.usecase.ObserveAppUsageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class UsageFilter { ALL, WIFI, MOBILE }

@HiltViewModel
class AppUsageViewModel @Inject constructor(
    observeAppUsageUseCase: ObserveAppUsageUseCase,
    private val usageRepository: UsageRepository
) : ViewModel() {

    val filter = MutableStateFlow(UsageFilter.ALL)

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val allApps = observeAppUsageUseCase.all()

    val apps: StateFlow<List<AppUsageInfo>> = combine(allApps, filter) { list, f ->
        when (f) {
            UsageFilter.ALL -> list
            UsageFilter.WIFI -> list.sortedByDescending { it.totalWifi }
            UsageFilter.MOBILE -> list.sortedByDescending { it.totalMobile }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        // Trigger an immediate refresh so data appears without waiting for the 30s service cycle
        refreshNow()
    }

    fun refreshNow() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                usageRepository.refreshAppUsage()
            } catch (_: Exception) { }
            _isLoading.value = false
        }
    }

    fun setFilter(f: UsageFilter) {
        filter.value = f
    }
}

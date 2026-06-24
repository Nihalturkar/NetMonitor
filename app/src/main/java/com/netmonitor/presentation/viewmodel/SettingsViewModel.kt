package com.netmonitor.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.netmonitor.domain.model.UserLimit
import com.netmonitor.domain.usecase.ManageLimitsUseCase
import com.netmonitor.service.SpeedMonitorService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val manageLimitsUseCase: ManageLimitsUseCase
) : ViewModel() {

    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    private val _serviceEnabled = MutableStateFlow(prefs.getBoolean("service_enabled", true))
    val serviceEnabled: StateFlow<Boolean> = _serviceEnabled.asStateFlow()

    val globalLimit: StateFlow<UserLimit?> = manageLimitsUseCase.observeGlobalLimit()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allLimits: StateFlow<List<UserLimit>> = manageLimitsUseCase.observeAllLimits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleService(enabled: Boolean) {
        _serviceEnabled.value = enabled
        prefs.edit().putBoolean("service_enabled", enabled).apply()
        if (enabled) {
            SpeedMonitorService.start(context)
        } else {
            SpeedMonitorService.stop(context)
        }
    }

    fun setGlobalLimit(bytes: Long) {
        viewModelScope.launch {
            val existing = globalLimit.value
            manageLimitsUseCase.setLimit(
                UserLimit(
                    id = existing?.id ?: 0L,
                    packageName = null,
                    limitBytes = bytes,
                    isEnabled = true
                )
            )
        }
    }

    fun setAppLimit(packageName: String, bytes: Long) {
        viewModelScope.launch {
            manageLimitsUseCase.setLimit(
                UserLimit(
                    packageName = packageName,
                    limitBytes = bytes,
                    isEnabled = true
                )
            )
        }
    }

    fun deleteLimit(id: Long) {
        viewModelScope.launch {
            manageLimitsUseCase.deleteLimit(id)
        }
    }
}

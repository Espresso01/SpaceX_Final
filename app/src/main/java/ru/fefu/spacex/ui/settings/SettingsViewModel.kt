package ru.fefu.spacex.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ru.fefu.spacex.data.local.prefs.SettingsManager
import ru.fefu.spacex.domain.repository.LaunchRepository
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsManager: SettingsManager,
    private val repository: LaunchRepository
) : ViewModel() {

    val isDarkTheme: StateFlow<Boolean> = settingsManager.isDarkTheme
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(3000), false)

    val isAutoSyncEnabled: StateFlow<Boolean> = settingsManager.isAutoSyncEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(3000), true)

    val cacheTtlMinutes: StateFlow<Int> = settingsManager.cacheTtlMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(3000), 15)

    val filterStatus: StateFlow<String> = settingsManager.filterStatus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(3000), "ALL")

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setDarkTheme(enabled) }
    }

    fun setAutoSync(enabled: Boolean) {
        viewModelScope.launch { settingsManager.setAutoSync(enabled) }
    }

    fun setCacheTtlMinutes(minutes: Int) {
        viewModelScope.launch { settingsManager.setCacheTtlMinutes(minutes) }
    }

    fun setFilterStatus(status: String) {
        viewModelScope.launch { settingsManager.setFilterStatus(status) }
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearCache()
        }
    }
}
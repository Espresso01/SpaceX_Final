package ru.fefu.spacex.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.state.UiState
import javax.inject.Inject

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    val state: StateFlow<UiState<List<Launch>>> = repository.observeHistory()
        .map { history ->
            if (history.isEmpty()) UiState.Empty else UiState.Content(history)
        }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Unknown Error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(3000),
            initialValue = UiState.Loading
        )

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }
}
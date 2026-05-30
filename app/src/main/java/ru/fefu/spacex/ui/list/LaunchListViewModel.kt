package ru.fefu.spacex.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.common.ErrorMapper
import ru.fefu.spacex.ui.state.UiState
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class LaunchListViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    private val searchQueryFlow = MutableStateFlow("")
    val searchQuery: StateFlow<String> = searchQueryFlow

    private val isRefreshingFlow = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = isRefreshingFlow

    val state: StateFlow<UiState<List<Launch>>> = combine(
        repository.observeLaunches(),
        searchQueryFlow.debounce(300).distinctUntilChanged()
    ) { result, query ->
        result.fold(
            onSuccess = { launches ->
                val filtered = launches.filter { launch ->
                    query.isBlank() || launch.name.contains(query, ignoreCase = true)
                }
                if (filtered.isEmpty()) UiState.Empty else UiState.Content(filtered)
            },
            onFailure = { e ->
                UiState.Error(ErrorMapper.mapErrorToString(e))
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(3000),
        initialValue = UiState.Loading
    )

    fun onSearchQueryChanged(query: String) {
        searchQueryFlow.value = query
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshingFlow.value = true
            repository.refreshLaunches()
            isRefreshingFlow.value = false
        }
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch {
            repository.toggleFavorite(id)
        }
    }
}
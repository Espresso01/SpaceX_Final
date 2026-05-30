package ru.fefu.spacex.ui.favorite

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.common.ErrorMapper
import ru.fefu.spacex.ui.state.UiState
import javax.inject.Inject

@HiltViewModel
class FavoriteLaunchesViewModel @Inject constructor(
    repository: LaunchRepository
) : ViewModel() {

    val state: StateFlow<UiState<List<Launch>>> = repository.observeFavoriteLaunches()
        .map { result ->
            result.fold(
                onSuccess = { launches ->
                    if (launches.isEmpty()) {
                        UiState.Empty
                    } else {
                        UiState.Content(launches)
                    }
                },
                onFailure = { e ->
                    UiState.Error(ErrorMapper.mapErrorToString(e))
                }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(3000),
            initialValue = UiState.Loading
        )
}
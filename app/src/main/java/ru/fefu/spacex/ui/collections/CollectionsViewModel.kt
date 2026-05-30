package ru.fefu.spacex.ui.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.UserCollection
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.state.UiState
import javax.inject.Inject

@HiltViewModel
class CollectionsViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    val state: StateFlow<UiState<List<UserCollection>>> = repository.observeCollections()
        .map { collections ->
            if (collections.isEmpty()) UiState.Empty else UiState.Content(collections)
        }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Unknown Error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(3000),
            initialValue = UiState.Loading
        )

    fun createCollection(title: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            repository.createCollection(title)
        }
    }

    fun deleteCollection(id: String) {
        viewModelScope.launch {
            repository.deleteCollection(id)
        }
    }
}
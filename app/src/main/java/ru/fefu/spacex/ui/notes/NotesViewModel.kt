package ru.fefu.spacex.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.MissionNote
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.state.UiState
import javax.inject.Inject

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    val state: StateFlow<UiState<List<MissionNote>>> = repository.observeAllNotes()
        .map { notes ->
            if (notes.isEmpty()) UiState.Empty else UiState.Content(notes)
        }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Unknown Error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(3000),
            initialValue = UiState.Loading
        )

    fun deleteNote(launchId: String) {
        viewModelScope.launch {
            repository.deleteNote(launchId)
        }
    }
}
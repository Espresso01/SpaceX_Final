package ru.fefu.spacex.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.model.MissionNote
import ru.fefu.spacex.domain.repository.LaunchRepository
import ru.fefu.spacex.ui.common.ErrorMapper
import ru.fefu.spacex.ui.state.UiState
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class LaunchDetailViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    private val launchIdFlow = MutableStateFlow<String?>(null)
    private val refreshTrigger = MutableSharedFlow<Unit>()

    val state: StateFlow<UiState<Launch>> = launchIdFlow
        .filterNotNull()
        .distinctUntilChanged()
        .flatMapLatest { id ->
            combine(
                flowOf(id),
                refreshTrigger.onStart { emit(Unit) }
            ) { currentId, _ -> currentId }
                .flatMapLatest { currentId ->
                    flow {
                        emit(UiState.Loading)
                        repository.addToHistory(currentId)

                        emit(
                            repository.getLaunchById(currentId).fold(
                                onSuccess = { launch -> UiState.Content(launch) },
                                onFailure = { e -> UiState.Error(ErrorMapper.mapErrorToString(e)) }
                            )
                        )
                    }
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(3000),
            initialValue = UiState.Loading
        )

    val noteState: StateFlow<MissionNote?> = launchIdFlow
        .filterNotNull()
        .flatMapLatest { id -> repository.observeNoteForLaunch(id) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(3000),
            initialValue = null
        )

    fun load(id: String) {
        launchIdFlow.value = id
    }

    fun toggleFavorite() {
        val id = launchIdFlow.value ?: return
        viewModelScope.launch {
            repository.toggleFavorite(id)
            refreshTrigger.emit(Unit)
        }
    }

    fun saveNote(text: String) {
        val id = launchIdFlow.value ?: return
        viewModelScope.launch {
            if (text.isBlank()) {
                repository.deleteNote(id)
            } else {
                repository.saveNote(id, text)
            }
            refreshTrigger.emit(Unit)
        }
    }

    fun deleteNote() {
        val id = launchIdFlow.value ?: return
        viewModelScope.launch {
            repository.deleteNote(id)
            refreshTrigger.emit(Unit)
        }
    }
}
package ru.fefu.spacex.ui.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CollectionDetailViewModel @Inject constructor(
    private val repository: LaunchRepository
) : ViewModel() {

    private val collectionIdFlow = MutableStateFlow<String?>(null)

    val collectionLaunches: StateFlow<List<Launch>> = collectionIdFlow
        .filterNotNull()
        .flatMapLatest { id -> repository.observeCollectionLaunches(id) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(3000), emptyList())

    val allAvailableLaunches: StateFlow<List<Launch>> = repository.observeLaunches()
        .map { result -> result.getOrDefault(emptyList()) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(3000), emptyList())

    fun loadCollection(id: String) {
        collectionIdFlow.value = id
    }

    fun addLaunchToCollection(launchId: String) {
        val collectionId = collectionIdFlow.value ?: return
        viewModelScope.launch {
            repository.addLaunchToCollection(collectionId, launchId)
        }
    }

    fun removeLaunchFromCollection(launchId: String) {
        val collectionId = collectionIdFlow.value ?: return
        viewModelScope.launch {
            repository.removeLaunchFromCollection(collectionId, launchId)
        }
    }
}
package ru.fefu.spacex.domain.repository

import kotlinx.coroutines.flow.Flow
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.model.MissionNote
import ru.fefu.spacex.domain.model.UserCollection

interface LaunchRepository {
    fun observeLaunches(): Flow<Result<List<Launch>>>
    suspend fun refreshLaunches(): Result<Unit>
    suspend fun getLaunchById(id: String): Result<Launch>

    fun observeFavoriteLaunches(): Flow<Result<List<Launch>>>
    suspend fun toggleFavorite(id: String)
    suspend fun isFavorite(id: String): Boolean

    fun observeAllNotes(): Flow<List<MissionNote>>
    fun observeNoteForLaunch(launchId: String): Flow<MissionNote?>
    suspend fun saveNote(launchId: String, text: String)
    suspend fun deleteNote(launchId: String)

    fun observeHistory(): Flow<List<Launch>>
    suspend fun addToHistory(launchId: String)
    suspend fun clearHistory()

    fun observeCollections(): Flow<List<UserCollection>>
    fun observeCollectionLaunches(collectionId: String): Flow<List<Launch>>
    suspend fun createCollection(title: String)
    suspend fun deleteCollection(collectionId: String)
    suspend fun addLaunchToCollection(collectionId: String, launchId: String)
    suspend fun removeLaunchFromCollection(collectionId: String, launchId: String)

    suspend fun clearCache()
}
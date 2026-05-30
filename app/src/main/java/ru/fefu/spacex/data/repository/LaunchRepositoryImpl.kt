package ru.fefu.spacex.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import ru.fefu.spacex.data.local.dao.SpaceXDao
import ru.fefu.spacex.data.local.entity.CollectionEntity
import ru.fefu.spacex.data.local.entity.CollectionLaunchCrossRef
import ru.fefu.spacex.data.local.entity.FavoriteLaunchEntity
import ru.fefu.spacex.data.local.entity.LaunchCacheEntity
import ru.fefu.spacex.data.local.entity.MissionNoteEntity
import ru.fefu.spacex.data.local.entity.RecentLaunchEntity
import ru.fefu.spacex.data.local.prefs.SettingsManager
import ru.fefu.spacex.data.remote.SpaceXApi
import ru.fefu.spacex.data.remote.dto.LaunchQuery
import ru.fefu.spacex.data.remote.dto.QueryOptions
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.model.MissionNote
import ru.fefu.spacex.domain.model.UserCollection
import ru.fefu.spacex.domain.repository.LaunchRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LaunchRepositoryImpl @Inject constructor(
    private val api: SpaceXApi,
    private val dao: SpaceXDao,
    private val settingsManager: SettingsManager
) : LaunchRepository {

    private fun createLaunchDomain(
        cache: LaunchCacheEntity,
        favIds: Set<String>,
        noteIds: Set<String>
    ): Launch {
        return Launch(
            id = cache.id,
            name = cache.name,
            date = cache.dateUtc,
            success = cache.success,
            isFavorite = cache.id in favIds,
            hasNotes = cache.id in noteIds
        )
    }

    override fun observeLaunches(): Flow<Result<List<Launch>>> {
        return combine(
            dao.observeLaunchCache(),
            dao.observeFavorites().map { list -> list.map { it.launchId }.toSet() },
            dao.observeAllNotes().map { list -> list.map { it.launchId }.toSet() },
            settingsManager.filterStatus
        ) { cacheList, favIds, noteIds, filterStatus ->

            if (cacheList.isEmpty()) {
                refreshLaunches()
            }

            val domainList = cacheList.map { createLaunchDomain(it, favIds, noteIds) }

            val filteredList = when (filterStatus) {
                "SUCCESS" -> domainList.filter { it.success == true }
                "FAILED" -> domainList.filter { it.success == false }
                else -> domainList
            }

            Result.success(filteredList)
        }.catch { emit(Result.failure(it)) }
    }

    override suspend fun refreshLaunches(): Result<Unit> = runCatching {
        val response = api.queryLaunches(LaunchQuery(options = QueryOptions(limit = 40)))
        val now = System.currentTimeMillis()

        val entities = response.docs.map { dto ->
            LaunchCacheEntity(
                id = dto.id,
                name = dto.name,
                dateUtc = dto.dateUtc,
                success = dto.success,
                cachedAt = now
            )
        }
        dao.insertLaunchesCache(entities)
    }

    override suspend fun getLaunchById(id: String): Result<Launch> = runCatching {
        val now = System.currentTimeMillis()
        val ttlMinutes = settingsManager.cacheTtlMinutes.first()
        val ttlMillis = ttlMinutes * 60 * 1000

        val cached = dao.getLaunchFromCacheById(id)

        val finalCached = if (cached == null || (now - cached.cachedAt) > ttlMillis) {
            try {
                val remoteDto = api.getLaunchById(id)
                val newCache = LaunchCacheEntity(
                    id = remoteDto.id,
                    name = remoteDto.name,
                    dateUtc = remoteDto.dateUtc,
                    success = remoteDto.success,
                    cachedAt = now
                )
                dao.insertLaunchesCache(listOf(newCache))
                newCache
            } catch (e: Exception) {
                cached ?: throw e
            }
        } else {
            cached
        }

        val favs = dao.getFavorites().map { it.launchId }.toSet()
        val note = dao.getNoteForLaunch(id)
        val noteIds = if (note != null) setOf(id) else emptySet()

        createLaunchDomain(finalCached, favs, noteIds)
    }

    override fun observeFavoriteLaunches(): Flow<Result<List<Launch>>> {
        return combine(
            dao.observeLaunchCache(),
            dao.observeFavorites().map { list -> list.map { it.launchId }.toSet() },
            dao.observeAllNotes().map { list -> list.map { it.launchId }.toSet() }
        ) { cacheList, favIds, noteIds ->
            val favorites = cacheList
                .filter { it.id in favIds }
                .map { createLaunchDomain(it, favIds, noteIds) }
            Result.success(favorites)
        }.catch { emit(Result.failure(it)) }
    }

    override suspend fun toggleFavorite(id: String) {
        if (dao.isFavorite(id)) {
            dao.removeFavorite(id)
        } else {
            dao.addFavorite(FavoriteLaunchEntity(id))
        }
    }

    override suspend fun isFavorite(id: String): Boolean = dao.isFavorite(id)

    override fun observeAllNotes(): Flow<List<MissionNote>> {
        return combine(
            dao.observeAllNotes(),
            dao.observeLaunchCache()
        ) { notes, cache ->
            notes.map { noteEntity ->
                val launchName = cache.find { it.id == noteEntity.launchId }?.name ?: "Unknown Mission"
                MissionNote(
                    launchId = noteEntity.launchId,
                    launchName = launchName,
                    noteText = noteEntity.noteText,
                    updatedAt = noteEntity.updatedAt
                )
            }
        }
    }

    override fun observeNoteForLaunch(launchId: String): Flow<MissionNote?> {
        return combine(
            dao.observeNoteForLaunch(launchId),
            flow { emit(dao.getLaunchFromCacheById(launchId)) }
        ) { noteEntity, cacheEntity ->
            noteEntity?.let {
                MissionNote(
                    launchId = it.launchId,
                    launchName = cacheEntity?.name ?: "Unknown Mission",
                    noteText = it.noteText,
                    updatedAt = it.updatedAt
                )
            }
        }
    }

    override suspend fun saveNote(launchId: String, text: String) {
        val note = MissionNoteEntity(
            launchId = launchId,
            noteText = text,
            updatedAt = System.currentTimeMillis()
        )
        dao.insertNote(note)
    }

    override suspend fun deleteNote(launchId: String) {
        dao.deleteNote(launchId)
    }

    override fun observeHistory(): Flow<List<Launch>> {
        return combine(
            dao.observeHistory(),
            dao.observeLaunchCache(),
            dao.observeFavorites().map { list -> list.map { it.launchId }.toSet() },
            dao.observeAllNotes().map { list -> list.map { it.launchId }.toSet() }
        ) { historyList, cacheList, favIds, noteIds ->
            historyList.mapNotNull { recentEntity ->
                cacheList.find { it.id == recentEntity.launchId }?.let { cache ->
                    createLaunchDomain(cache, favIds, noteIds)
                }
            }
        }
    }

    override suspend fun addToHistory(launchId: String) {
        dao.addToHistory(RecentLaunchEntity(launchId, System.currentTimeMillis()))
    }

    override suspend fun clearHistory() {
        dao.clearHistory()
    }

    override fun observeCollections(): Flow<List<UserCollection>> {
        return dao.observeAllCollectionsWithLaunches().map { list ->
            list.map { relation ->
                UserCollection(
                    collectionId = relation.collection.collectionId,
                    title = relation.collection.title,
                    createdAt = relation.collection.createdAt,
                    launchesCount = relation.launches.size
                )
            }
        }
    }

    override fun observeCollectionLaunches(collectionId: String): Flow<List<Launch>> {
        return combine(
            dao.observeCollectionWithLaunches(collectionId),
            dao.observeFavorites().map { list -> list.map { it.launchId }.toSet() },
            dao.observeAllNotes().map { list -> list.map { it.launchId }.toSet() }
        ) { relation, favIds, noteIds ->
            relation?.launches?.map { cacheEntity ->
                createLaunchDomain(cacheEntity, favIds, noteIds)
            } ?: emptyList()
        }
    }

    override suspend fun createCollection(title: String) {
        val collection = CollectionEntity(
            collectionId = UUID.randomUUID().toString(),
            title = title,
            createdAt = System.currentTimeMillis()
        )
        dao.insertCollection(collection)
    }

    override suspend fun deleteCollection(collectionId: String) {
        dao.deleteCollection(collectionId)
    }

    override suspend fun addLaunchToCollection(collectionId: String, launchId: String) {
        dao.insertCrossRef(CollectionLaunchCrossRef(collectionId, launchId))
    }

    override suspend fun removeLaunchFromCollection(collectionId: String, launchId: String) {
        dao.removeLaunchFromCollection(collectionId, launchId)
    }

    override suspend fun clearCache() {
        dao.clearAllCache()
    }
}
package ru.fefu.spacex.data.local.dao

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import ru.fefu.spacex.data.local.entity.*

@Dao
interface SpaceXDao {

    @Query("SELECT * FROM launch_cache ORDER BY dateUtc DESC")
    fun observeLaunchCache(): Flow<List<LaunchCacheEntity>>

    @Query("SELECT * FROM launch_cache WHERE id = :id")
    suspend fun getLaunchFromCacheById(id: String): LaunchCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLaunchesCache(launches: List<LaunchCacheEntity>)

    @Query("DELETE FROM launch_cache WHERE cachedAt < :timestamp")
    suspend fun clearOldCache(timestamp: Long)

    @Query("DELETE FROM launch_cache")
    suspend fun clearAllCache()


    @Query("SELECT * FROM favorite_launches")
    fun observeFavorites(): Flow<List<FavoriteLaunchEntity>>

    @Query("SELECT * FROM favorite_launches")
    suspend fun getFavorites(): List<FavoriteLaunchEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteLaunchEntity)

    @Query("DELETE FROM favorite_launches WHERE launchId = :id")
    suspend fun removeFavorite(id: String)

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_launches WHERE launchId = :id)")
    suspend fun isFavorite(id: String): Boolean


    @Query("SELECT * FROM mission_notes ORDER BY updatedAt DESC")
    fun observeAllNotes(): Flow<List<MissionNoteEntity>>

    @Query("SELECT * FROM mission_notes WHERE launchId = :launchId")
    fun observeNoteForLaunch(launchId: String): Flow<MissionNoteEntity?>

    @Query("SELECT * FROM mission_notes WHERE launchId = :launchId")
    suspend fun getNoteForLaunch(launchId: String): MissionNoteEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: MissionNoteEntity)

    @Query("DELETE FROM mission_notes WHERE launchId = :launchId")
    suspend fun deleteNote(launchId: String)


    @Query("SELECT * FROM recent_history ORDER BY viewedAt DESC")
    fun observeHistory(): Flow<List<RecentLaunchEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToHistory(recent: RecentLaunchEntity)

    @Query("DELETE FROM recent_history WHERE launchId = :launchId")
    suspend fun removeFromHistory(launchId: String)

    @Query("DELETE FROM recent_history")
    suspend fun clearHistory()


    @Query("SELECT * FROM user_collections ORDER BY createdAt DESC")
    fun observeCollections(): Flow<List<CollectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity)

    @Query("DELETE FROM user_collections WHERE collectionId = :collectionId")
    suspend fun deleteCollection(collectionId: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCrossRef(crossRef: CollectionLaunchCrossRef)

    @Query("DELETE FROM collection_launch_cross_ref WHERE collectionId = :collectionId AND launchId = :launchId")
    suspend fun removeLaunchFromCollection(collectionId: String, launchId: String)

    @Transaction
    @Query("SELECT * FROM user_collections WHERE collectionId = :collectionId")
    fun observeCollectionWithLaunches(collectionId: String): Flow<CollectionWithLaunches?>

    @Transaction
    @Query("SELECT * FROM user_collections")
    fun observeAllCollectionsWithLaunches(): Flow<List<CollectionWithLaunches>>
}
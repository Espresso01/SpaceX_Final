package ru.fefu.spacex.data.local.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Junction
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "launch_cache")
data class LaunchCacheEntity(
    @PrimaryKey val id: String,
    val name: String,
    val dateUtc: String,
    val success: Boolean?,
    val cachedAt: Long
)

@Entity(tableName = "mission_notes")
data class MissionNoteEntity(
    @PrimaryKey val launchId: String,
    val noteText: String,
    val updatedAt: Long
)

@Entity(tableName = "recent_history")
data class RecentLaunchEntity(
    @PrimaryKey val launchId: String,
    val viewedAt: Long
)

@Entity(tableName = "user_collections")
data class CollectionEntity(
    @PrimaryKey val collectionId: String,
    val title: String,
    val createdAt: Long
)

@Entity(
    tableName = "collection_launch_cross_ref",
    primaryKeys = ["collectionId", "launchId"]
)
data class CollectionLaunchCrossRef(
    val collectionId: String,
    val launchId: String
)

data class CollectionWithLaunches(
    @Embedded val collection: CollectionEntity,
    @Relation(
        parentColumn = "collectionId",
        entityColumn = "id",
        associateBy = Junction(
            value = CollectionLaunchCrossRef::class,
            parentColumn = "collectionId",
            entityColumn = "launchId"
        )
    )
    val launches: List<LaunchCacheEntity>
)

@Entity(tableName = "favorite_launches")
data class FavoriteLaunchEntity(
    @PrimaryKey val launchId: String
)
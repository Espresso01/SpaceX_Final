package ru.fefu.spacex.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import ru.fefu.spacex.data.local.dao.SpaceXDao
import ru.fefu.spacex.data.local.entity.*

@Database(
    entities = [
        FavoriteLaunchEntity::class,
        LaunchCacheEntity::class,
        MissionNoteEntity::class,
        RecentLaunchEntity::class,
        CollectionEntity::class,
        CollectionLaunchCrossRef::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun spaceXDao(): SpaceXDao
}
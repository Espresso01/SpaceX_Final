package ru.fefu.spacex.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ru.fefu.spacex.data.local.db.AppDatabase
import ru.fefu.spacex.data.local.entity.*

@RunWith(AndroidJUnit4::class)
class SpaceXDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: SpaceXDao

    @Before
    fun setup() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.spaceXDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndObserveLaunchCache() = runBlocking {
        val launch = LaunchCacheEntity("1", "Falcon 9", "2024-01-01", true, System.currentTimeMillis())

        dao.insertLaunchesCache(listOf(launch))
        val result = dao.observeLaunchCache().first()

        assertEquals(1, result.size)
        assertEquals("Falcon 9", result[0].name)
    }

    @Test
    fun insertAndObserveNote() = runBlocking {
        val note = MissionNoteEntity("1", "Great launch!", System.currentTimeMillis())

        dao.insertNote(note)
        val result = dao.observeNoteForLaunch("1").first()

        assertNotNull(result)
        assertEquals("Great launch!", result?.noteText)
    }

    @Test
    fun deleteNote() = runBlocking {
        val note = MissionNoteEntity("1", "Great launch!", System.currentTimeMillis())
        dao.insertNote(note)

        dao.deleteNote("1")
        val result = dao.observeNoteForLaunch("1").first()

        assertNull(result)
    }

    @Test
    fun createCollectionWithLaunches() = runBlocking {
        val collection = CollectionEntity("col_1", "My Favorites", System.currentTimeMillis())
        val launch1 = LaunchCacheEntity("1", "Falcon 9", "2024-01-01", true, System.currentTimeMillis())
        val launch2 = LaunchCacheEntity("2", "Falcon Heavy", "2024-01-02", true, System.currentTimeMillis())

        dao.insertCollection(collection)
        dao.insertLaunchesCache(listOf(launch1, launch2))
        dao.insertCrossRef(CollectionLaunchCrossRef("col_1", "1"))
        dao.insertCrossRef(CollectionLaunchCrossRef("col_1", "2"))

        val result = dao.observeCollectionWithLaunches("col_1").first()

        assertNotNull(result)
        assertEquals(2, result?.launches?.size)
        assertEquals("My Favorites", result?.collection?.title)
    }

    @Test
    fun addAndRemoveFromHistory() = runBlocking {
        val history = RecentLaunchEntity("1", System.currentTimeMillis())

        dao.addToHistory(history)
        val result = dao.observeHistory().first()

        assertEquals(1, result.size)
        assertEquals("1", result[0].launchId)

        dao.removeFromHistory("1")
        val resultAfterRemove = dao.observeHistory().first()

        assertEquals(0, resultAfterRemove.size)
    }

    @Test
    fun addAndRemoveFromFavorite() = runBlocking {
        val favorite = FavoriteLaunchEntity("1")

        dao.addFavorite(favorite)
        val isFavoriteAfterAdd = dao.isFavorite("1")

        assertTrue(isFavoriteAfterAdd)

        dao.removeFavorite("1")
        val isFavoriteAfterRemove = dao.isFavorite("1")

        assertFalse(isFavoriteAfterRemove)
    }
}
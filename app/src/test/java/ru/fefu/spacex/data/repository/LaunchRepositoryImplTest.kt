package ru.fefu.spacex.data.repository

import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import ru.fefu.spacex.data.local.dao.SpaceXDao
import ru.fefu.spacex.data.local.entity.*
import ru.fefu.spacex.data.local.prefs.SettingsManager
import ru.fefu.spacex.data.remote.SpaceXApi
import ru.fefu.spacex.data.remote.dto.LaunchDto

@OptIn(ExperimentalCoroutinesApi::class)
class LaunchRepositoryImplTest {

    @get:Rule
    val instantExecutorRule = androidx.arch.core.executor.testing.InstantTaskExecutorRule()

    private val mockApi: SpaceXApi = mockk()
    private val mockDao: SpaceXDao = mockk()
    private val mockSettingsManager: SettingsManager = mockk()

    private lateinit var repository: LaunchRepositoryImpl

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        repository = LaunchRepositoryImpl(mockApi, mockDao, mockSettingsManager)

        coEvery { mockSettingsManager.cacheTtlMinutes } returns flowOf(15)
        coEvery { mockSettingsManager.filterStatus } returns flowOf("ALL")
    }

    @After
    fun tearDown() {
        unmockkAll()
    }


    @Test
    fun cachedLaunches() = runTest {
        val cachedLaunches = listOf(
            LaunchCacheEntity("1", "Falcon 1", "2024-01-01", true, System.currentTimeMillis())
        )

        coEvery { mockDao.observeLaunchCache() } returns flowOf(cachedLaunches)
        coEvery { mockDao.observeFavorites() } returns flowOf(emptyList())
        coEvery { mockDao.observeAllNotes() } returns flowOf(emptyList())

        val result = repository.observeLaunches().first()

        assertTrue(result.isSuccess)
        val launches = result.getOrNull()
        assertEquals(1, launches?.size)
        assertEquals("Falcon 1", launches?.first()?.name)
    }

    @Test
    fun validTtlUsesCache() = runTest {
        val launchId = "test_id"
        val now = System.currentTimeMillis()
        val cachedLaunch = LaunchCacheEntity(launchId, "Falcon 9", "2024-01-01", true, now)

        coEvery { mockDao.getLaunchFromCacheById(launchId) } returns cachedLaunch
        coEvery { mockDao.getFavorites() } returns emptyList()
        coEvery { mockDao.getNoteForLaunch(launchId) } returns null

        val result = repository.getLaunchById(launchId)

        assertTrue(result.isSuccess)
        val launch = result.getOrNull()
        assertEquals("Falcon 9", launch?.name)
        coVerify(exactly = 0) { mockApi.getLaunchById(any()) }
    }

    @Test
    fun expiredTtlFetchesNetwork() = runTest {
        val launchId = "test_id"
        val now = System.currentTimeMillis()
        val expiredTime = now - (20 * 60 * 1000)
        val cachedLaunch = LaunchCacheEntity(launchId, "Old Falcon", "2024-01-01", true, expiredTime)
        val remoteLaunch = LaunchDto(launchId, "New Falcon", "2024-01-02", true)

        coEvery { mockDao.getLaunchFromCacheById(launchId) } returns cachedLaunch
        coEvery { mockApi.getLaunchById(launchId) } returns remoteLaunch
        coEvery { mockDao.getFavorites() } returns emptyList()
        coEvery { mockDao.getNoteForLaunch(launchId) } returns null
        coEvery { mockDao.insertLaunchesCache(any()) } just runs

        val result = repository.getLaunchById(launchId)

        assertTrue(result.isSuccess)
        coVerify(exactly = 1) { mockApi.getLaunchById(launchId) }
        coVerify(exactly = 1) { mockDao.insertLaunchesCache(any()) }
    }

    @Test
    fun networkErrorFallsBackToCache() = runTest {
        val launchId = "test_id"
        val now = System.currentTimeMillis()
        val expiredTime = now - (20 * 60 * 1000)
        val cachedLaunch = LaunchCacheEntity(launchId, "Cached Falcon", "2024-01-01", true, expiredTime)

        coEvery { mockDao.getLaunchFromCacheById(launchId) } returns cachedLaunch
        coEvery { mockApi.getLaunchById(launchId) } throws RuntimeException("Network error")
        coEvery { mockDao.getFavorites() } returns emptyList()
        coEvery { mockDao.getNoteForLaunch(launchId) } returns null

        val result = repository.getLaunchById(launchId)

        assertTrue(result.isSuccess)
        val launch = result.getOrNull()
        assertEquals("Cached Falcon", launch?.name)
    }

    @Test
    fun saveNote() = runTest {
        val launchId = "test_launch"
        val noteText = "This is a test note"

        coEvery { mockDao.insertNote(any()) } just runs

        repository.saveNote(launchId, noteText)

        val slot = slot<MissionNoteEntity>()
        coVerify { mockDao.insertNote(capture(slot)) }
        assertEquals(launchId, slot.captured.launchId)
        assertEquals(noteText, slot.captured.noteText)
    }

    @Test
    fun deleteNote() = runTest {
        val launchId = "test_launch"
        coEvery { mockDao.deleteNote(launchId) } just runs

        repository.deleteNote(launchId)

        coVerify(exactly = 1) { mockDao.deleteNote(launchId) }
    }

    @Test
    fun notesWithLaunchNames() = runTest {
        val notes = listOf(
            MissionNoteEntity("1", "Great launch!", System.currentTimeMillis()),
            MissionNoteEntity("2", "Amazing!", System.currentTimeMillis())
        )
        val cache = listOf(
            LaunchCacheEntity("1", "Falcon 1", "2024-01-01", true, System.currentTimeMillis()),
            LaunchCacheEntity("2", "Falcon 2", "2024-01-02", false, System.currentTimeMillis())
        )

        coEvery { mockDao.observeAllNotes() } returns flowOf(notes)
        coEvery { mockDao.observeLaunchCache() } returns flowOf(cache)

        val result = repository.observeAllNotes().first()

        assertEquals(2, result.size)
        assertEquals("Great launch!", result[0].noteText)
        assertEquals("Falcon 1", result[0].launchName)
    }

    @Test
    fun createCollection() = runTest {
        val title = "My Favorite Missions"
        coEvery { mockDao.insertCollection(any()) } just runs

        repository.createCollection(title)

        val slot = slot<CollectionEntity>()
        coVerify { mockDao.insertCollection(capture(slot)) }
        assertEquals(title, slot.captured.title)
        assertNotNull(slot.captured.collectionId)
        assertTrue(slot.captured.createdAt > 0)
    }

    @Test
    fun addLaunchToCollection() = runTest {
        val collectionId = "col_123"
        val launchId = "launch_456"
        coEvery { mockDao.insertCrossRef(any()) } just runs

        repository.addLaunchToCollection(collectionId, launchId)

        val slot = slot<CollectionLaunchCrossRef>()
        coVerify { mockDao.insertCrossRef(capture(slot)) }
        assertEquals(collectionId, slot.captured.collectionId)
        assertEquals(launchId, slot.captured.launchId)
    }

    @Test
    fun removeLaunchFromCollection() = runTest {
        val collectionId = "col_123"
        val launchId = "launch_456"
        coEvery { mockDao.removeLaunchFromCollection(collectionId, launchId) } just runs

        repository.removeLaunchFromCollection(collectionId, launchId)

        coVerify(exactly = 1) { mockDao.removeLaunchFromCollection(collectionId, launchId) }
    }

    @Test
    fun addToHistory() = runTest {
        val launchId = "test_launch"
        val beforeTime = System.currentTimeMillis()
        coEvery { mockDao.addToHistory(any()) } just runs

        repository.addToHistory(launchId)

        val slot = slot<RecentLaunchEntity>()
        coVerify { mockDao.addToHistory(capture(slot)) }
        assertEquals(launchId, slot.captured.launchId)
        assertTrue(slot.captured.viewedAt >= beforeTime)
    }

    @Test
    fun clearHistory() = runTest {
        coEvery { mockDao.clearHistory() } just runs

        repository.clearHistory()

        coVerify(exactly = 1) { mockDao.clearHistory() }
    }

    @Test
    fun addFavorite() = runTest {
        val launchId = "test_launch"
        coEvery { mockDao.isFavorite(launchId) } returns false
        coEvery { mockDao.addFavorite(any()) } just runs

        repository.toggleFavorite(launchId)

        val slot = slot<FavoriteLaunchEntity>()
        coVerify { mockDao.addFavorite(capture(slot)) }
        assertEquals(launchId, slot.captured.launchId)
        coVerify(exactly = 0) { mockDao.removeFavorite(any()) }
    }

    @Test
    fun emoveFavorite() = runTest {
        val launchId = "test_launch"
        coEvery { mockDao.isFavorite(launchId) } returns true
        coEvery { mockDao.removeFavorite(launchId) } just runs

        repository.toggleFavorite(launchId)

        coVerify(exactly = 1) { mockDao.removeFavorite(launchId) }
        coVerify(exactly = 0) { mockDao.addFavorite(any()) }
    }

    @Test
    fun filterSuccessOnly() = runTest {
        val cachedLaunches = listOf(
            LaunchCacheEntity("1", "Success Mission", "2024-01-01", true, System.currentTimeMillis()),
            LaunchCacheEntity("2", "Failed Mission", "2024-01-02", false, System.currentTimeMillis()),
            LaunchCacheEntity("3", "Another Success", "2024-01-03", true, System.currentTimeMillis())
        )

        coEvery { mockDao.observeLaunchCache() } returns flowOf(cachedLaunches)
        coEvery { mockDao.observeFavorites() } returns flowOf(emptyList())
        coEvery { mockDao.observeAllNotes() } returns flowOf(emptyList())
        coEvery { mockSettingsManager.filterStatus } returns flowOf("SUCCESS")

        val result = repository.observeLaunches().first()

        assertTrue(result.isSuccess)
        val launches = result.getOrNull()
        assertEquals(2, launches?.size)
        assertTrue(launches?.all { it.success == true } == true)
    }
}
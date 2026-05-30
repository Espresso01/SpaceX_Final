package ru.fefu.spacex.ui.detail

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import ru.fefu.spacex.domain.model.Launch
import ru.fefu.spacex.domain.repository.LaunchRepository

@OptIn(ExperimentalCoroutinesApi::class)
class LaunchDetailViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private val mockRepository: LaunchRepository = mockk()
    private lateinit var viewModel: LaunchDetailViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        MockKAnnotations.init(this)
    }

    @After
    fun tearDown() {
        unmockkAll()
        Dispatchers.resetMain()
    }

    @Test
    fun toggleFavorite() = runTest {
        val launchId = "test_id"
        val launch = Launch(launchId, "Falcon 9", "2024-01-01", true, false, false)

        coEvery { mockRepository.getLaunchById(launchId) } returns Result.success(launch)
        coEvery { mockRepository.observeNoteForLaunch(launchId) } returns flowOf(null)
        coEvery { mockRepository.toggleFavorite(launchId) } just runs
        coEvery { mockRepository.addToHistory(launchId) } just runs

        viewModel = LaunchDetailViewModel(mockRepository)
        viewModel.load(launchId)
        advanceUntilIdle()

        viewModel.toggleFavorite()
        advanceUntilIdle()

        coVerify(exactly = 1) { mockRepository.toggleFavorite(launchId) }
    }

    @Test
    fun saveNote() = runTest {
        val launchId = "test_id"
        val noteText = "This is a great launch!"
        val launch = Launch(launchId, "Falcon 9", "2024-01-01", true, false, false)

        coEvery { mockRepository.getLaunchById(launchId) } returns Result.success(launch)
        coEvery { mockRepository.observeNoteForLaunch(launchId) } returns flowOf(null)
        coEvery { mockRepository.saveNote(launchId, noteText) } just runs
        coEvery { mockRepository.addToHistory(launchId) } just runs

        viewModel = LaunchDetailViewModel(mockRepository)
        viewModel.load(launchId)
        advanceUntilIdle()

        viewModel.saveNote(noteText)

        coVerify(exactly = 1) { mockRepository.saveNote(launchId, noteText) }
    }

    @Test
    fun saveNoteBlank() = runTest {
        val launchId = "test_id"
        val blankText = ""
        val launch = Launch(launchId, "Falcon 9", "2024-01-01", true, false, false)

        coEvery { mockRepository.getLaunchById(launchId) } returns Result.success(launch)
        coEvery { mockRepository.observeNoteForLaunch(launchId) } returns flowOf(null)
        coEvery { mockRepository.deleteNote(launchId) } just runs
        coEvery { mockRepository.addToHistory(launchId) } just runs

        viewModel = LaunchDetailViewModel(mockRepository)
        viewModel.load(launchId)
        advanceUntilIdle()

        viewModel.saveNote(blankText)

        coVerify(exactly = 1) { mockRepository.deleteNote(launchId) }
    }

    @Test
    fun deleteNote() = runTest {
        val launchId = "test_id"
        val launch = Launch(launchId, "Falcon 9", "2024-01-01", true, false, false)

        coEvery { mockRepository.getLaunchById(launchId) } returns Result.success(launch)
        coEvery { mockRepository.observeNoteForLaunch(launchId) } returns flowOf(null)
        coEvery { mockRepository.deleteNote(launchId) } just runs
        coEvery { mockRepository.addToHistory(launchId) } just runs

        viewModel = LaunchDetailViewModel(mockRepository)
        viewModel.load(launchId)
        advanceUntilIdle()

        viewModel.deleteNote()

        coVerify(exactly = 1) { mockRepository.deleteNote(launchId) }
    }
}
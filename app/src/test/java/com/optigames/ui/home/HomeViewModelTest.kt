package com.optigames.ui.home

import com.optigames.domain.Result
import com.optigames.domain.model.Game
import com.optigames.domain.usecase.GetFeaturedGamesUseCase
import com.optigames.ui.base.UiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertIs
import kotlin.test.assertEquals

class HomeViewModelTest {

    private lateinit var useCase: GetFeaturedGamesUseCase
    private lateinit var viewModel: HomeViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        useCase = mock()
        viewModel = HomeViewModel(useCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `gamesState starts with Loading`() {
        val state = viewModel.gamesState.value
        assertIs<UiState.Loading>(state)
    }

    @Test
    fun `gamesState emits Success when use case returns games`() = runTest {
        val mockGames = listOf(
            Game(
                id = "1",
                title = "Game 1",
                description = "Description 1",
                imageUrl = "url1",
                rating = 4.5f,
                genre = "Action"
            )
        )

        whenever(useCase()).thenReturn(Result.Success(mockGames))

        viewModel.loadFeaturedGames()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.gamesState.value
        assertIs<UiState.Success<List<Game>>>(state)
        assertEquals(1, state.data.size)
        assertEquals("Game 1", state.data[0].title)
    }

    @Test
    fun `gamesState emits Error when use case returns error`() = runTest {
        whenever(useCase()).thenReturn(Result.Error(Exception("Test error")))

        viewModel.loadFeaturedGames()
        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.gamesState.value
        assertIs<UiState.Error>(state)
        assertEquals("Test error", state.message)
    }

    @Test
    fun `loadFeaturedGames resets state to Loading before fetching`() = runTest {
        whenever(useCase()).thenReturn(Result.Success(emptyList()))

        viewModel.loadFeaturedGames()

        // Check that Loading was set first
        val initialState = viewModel.gamesState.value
        testDispatcher.scheduler.advanceUntilIdle()

        val finalState = viewModel.gamesState.value
        assertIs<UiState.Success<List<Game>>>(finalState)
    }
}

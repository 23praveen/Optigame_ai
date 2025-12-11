package com.optigames.domain.usecase

import com.optigames.domain.Result
import com.optigames.domain.model.Game
import com.optigames.domain.repository.GameRepository
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertIs

class GetFeaturedGamesUseCaseTest {

    private lateinit var repository: GameRepository
    private lateinit var useCase: GetFeaturedGamesUseCase

    @Before
    fun setUp() {
        repository = mock()
        useCase = GetFeaturedGamesUseCase(repository)
    }

    @Test
    fun `invoke returns success with games list when repository succeeds`() = runTest {
        val mockGames = listOf(
            Game(
                id = "1",
                title = "Game 1",
                description = "Description 1",
                imageUrl = "url1",
                rating = 4.5f,
                genre = "Action"
            ),
            Game(
                id = "2",
                title = "Game 2",
                description = "Description 2",
                imageUrl = "url2",
                rating = 4.0f,
                genre = "Adventure"
            )
        )

        whenever(repository.getFeaturedGames()).thenReturn(Result.Success(mockGames))

        val result = useCase()

        assertIs<Result.Success<List<Game>>>(result)
        assertEquals(2, result.data.size)
        assertEquals("Game 1", result.data[0].title)
        assertEquals("Game 2", result.data[1].title)
    }

    @Test
    fun `invoke returns error when repository fails`() = runTest {
        val exception = Exception("Network error")
        whenever(repository.getFeaturedGames()).thenReturn(Result.Error(exception))

        val result = useCase()

        assertIs<Result.Error>(result)
        assertEquals("Network error", result.exception.message)
    }

    @Test
    fun `invoke returns empty list when repository returns empty`() = runTest {
        whenever(repository.getFeaturedGames()).thenReturn(Result.Success(emptyList()))

        val result = useCase()

        assertIs<Result.Success<List<Game>>>(result)
        assertEquals(0, result.data.size)
    }
}
